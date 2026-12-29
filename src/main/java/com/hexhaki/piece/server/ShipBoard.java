/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.server;

import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CFleetPlace;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.4.9 (the owner: "respawn point idea is removed and will be instead a command /hp board (teleports the player to their ship whereever
 * the ship is"; "the player will be capped at one ship per player"): a player's own ship, found wherever she is, and taken to.
 *
 * <p>{@code /hp board} (every player, server/PieceCommands): her loaded in any level, the player is set on her deck by her helm
 * ({@link FleetServer#deckSpot}) as a player logging back in aboard is (the server moves them, their client sets them on her deck the moment
 * it has her). Unloaded, they are taken to where she was last noted (server/ShipBerths), held still by their client while her chunk loads,
 * and set by her helm once she is there; a ship that is not there after {@link #WAIT} ticks (gone from the world some way no event told)
 * is struck off and the player brought back where they stood. Never while asleep, and never in a fight (hurt by a creature in the last
 * five seconds: Minecraft forgets the attacker after 100 ticks), so it is no escape from one; a creative player may at any time.
 *
 * <p>One ship each ({@link #oneShipBlocked}): a second is refused at the shipwright's counter and from a deed while the first is afloat
 * (loaded anywhere, or noted in her berth). A creative player may have as many as they like: {@code /hp board} takes them to the nearest
 * loaded one, else the one noted last.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ShipBoard {
    /** How long a ship may take to load where she was noted before she is taken for gone (ticks: under the client's hold, 200). */
    static final int WAIT = 160;

    private ShipBoard() {
    }

    /** One player on their way to a ship that was unloaded: her id, where they stood before, until when she may appear. */
    record Pending(ServerPlayer player, UUID ship, ServerLevel level, double[] sent, ServerLevel fromLevel, double fx, double fy, double fz,
        float yaw, float pitch, long until, boolean bed) {
    }

    static final Map<UUID, Pending> PENDING = WorldMemory.of(new HashMap<>());

    /** Whether {@code s} is one of {@code owner}'s ships afloat now (not a wreck, not sinking, not the sea's own). */
    static boolean afloat(FleetShip s, UUID owner) {
        return owner.equals(s.owner) && !s.natural && s.m_6084_() && !s.wreck && s.sinkTicks == 0;
    }

    /** {@code owner}'s ship loaded in any level: the nearest to (x, z) in {@code near}'s level first, else any; null if none. */
    static FleetShip loaded(MinecraftServer server, UUID owner, ServerLevel near, double x, double z) {
        FleetShip best = null;
        double bestD = Double.MAX_VALUE;
        for (ServerLevel level : server.m_129785_()) {
            for (FleetShip s : Decks.ships(level)) {
                if (!afloat(s, owner)) {
                    continue;
                }
                double d = level == near ? (s.m_20185_() - x) * (s.m_20185_() - x) + (s.m_20189_() - z) * (s.m_20189_() - z) : 1e18;
                if (best == null || d < bestD) {
                    best = s;
                    bestD = d;
                }
            }
        }
        return best;
    }

    /** {@code owner}'s ship as her berth last noted her, in a level the server has (null: none noted). */
    static Map.Entry<UUID, ShipBerths.Berth> noted(MinecraftServer server, UUID owner) {
        for (Map.Entry<UUID, ShipBerths.Berth> e : ShipBerths.owned(server, owner)) {
            if (ShipBerths.level(server, e.getValue().level()) != null) {
                return e;
            }
        }
        return null;
    }

    /** A ship's name for the player: her own if she was given one, else her hull's. */
    static String named(String given, String hull) {
        return given == null || given.isBlank() ? hull : given + " (" + hull + ")";
    }

    /** Why {@code player} may not have another ship now (null: they may): one ship each, a creative player excepted. */
    public static String oneShipBlocked(ServerPlayer player) {
        if (player.m_150110_().f_35937_) {
            return null;
        }
        MinecraftServer server = player.m_284548_().m_7654_();
        FleetShip ship = loaded(server, player.m_20148_(), player.m_284548_(), player.m_20185_(), player.m_20189_());
        if (ship != null) {
            return Shipwright.oneShip(named(ship.name, ship.type.bare.name));
        }
        Map.Entry<UUID, ShipBerths.Berth> berth = noted(server, player.m_20148_());
        if (berth != null) {
            ShipType t = ShipTypes.get(berth.getValue().hull());
            return Shipwright.oneShip(t == null ? "ship" : t.name);
        }
        return null;
    }

    /** {@code /hp board}: {@code player} to their ship (1 done or on the way, 0 refused). */
    public static int board(ServerPlayer player) {
        if (player.m_5803_()) {
            tell(player, "Not while asleep");
            return 0;
        }
        if (!player.m_150110_().f_35937_ && player.m_21188_() != null) {
            tell(player, "Not in the middle of a fight");
            return 0;
        }
        MinecraftServer server = player.m_284548_().m_7654_();
        FleetShip ship = loaded(server, player.m_20148_(), player.m_284548_(), player.m_20185_(), player.m_20189_());
        if (ship != null) {
            if (!ship.ready()) {
                tell(player, "The ship is still coming into the world: try again in a moment");
                return 0;
            }
            set(player, ship, FleetServer.deckSpot(ship.type));
            tell(player, "Aboard the " + named(ship.name, ship.type.bare.name));
            return 1;
        }
        Map.Entry<UUID, ShipBerths.Berth> noted = noted(server, player.m_20148_());
        if (noted == null) {
            tell(player, "No ship afloat: a shipwright builds one from its parts");
            return 0;
        }
        send(player, noted.getKey(), noted.getValue(), ShipBerths.level(server, noted.getValue().level()), null);
        tell(player, "On the way to the ship...");
        return 1;
    }

    /** {@code player}, back from a death, to {@code spot} (null: by the helm) of the ship {@code id}, wherever she is; false if she is nowhere. */
    static boolean wakes(ServerPlayer player, UUID id, double[] spot) {
        MinecraftServer server = player.m_284548_().m_7654_();
        for (ServerLevel level : server.m_129785_()) {
            if (level.m_8791_(id) instanceof FleetShip ship && ship.ready()) {
                if (!ship.solid()) {
                    return false;
                }
                set(player, ship, spot == null ? FleetServer.deckSpot(ship.type) : spot);
                return true;
            }
        }
        ShipBerths.Berth berth = ShipBerths.where(server, id);
        ServerLevel level = berth == null ? null : ShipBerths.level(server, berth.level());
        if (level == null) {
            return false;
        }
        send(player, id, berth, level, spot);
        return true;
    }

    /** {@code player} set at {@code local} of {@code ship}, here now. */
    private static void set(ServerPlayer player, FleetShip ship, double[] local) {
        if (player.m_20159_()) {
            player.m_8127_();
        }
        PENDING.remove(player.m_20148_());
        double[] w = new double[3];
        ship.frame.toWorld(local[0], local[1], local[2], w);
        Decks.state(player).saidShip = -1;
        player.m_8999_((ServerLevel) ship.m_9236_(), w[0], w[1] + 0.5, w[2], ship.yawDegrees(), player.m_146909_());
        PieceNetwork.sendTo(player, new S2CFleetPlace(ship.m_20148_(), local[0], local[1], local[2], 0.0F));
    }

    /** {@code player} on the way to {@code spot} (null: by the helm) of a ship that is not loaded, where her berth last noted her. */
    private static void send(ServerPlayer player, UUID id, ShipBerths.Berth berth, ServerLevel level, double[] spot) {
        ShipType hull = ShipTypes.get(berth.hull());
        double[] local = spot != null ? spot : hull == null ? new double[] {0.0, 0.0, 0.0} : FleetServer.deckSpot(hull);
        double[] w = new double[3];
        new Frame(berth.x(), berth.y(), berth.z(), berth.yaw()).toWorld(local[0], local[1], local[2], w);
        if (player.m_20159_()) {
            player.m_8127_();
        }
        PENDING.put(player.m_20148_(), new Pending(player, id, level, local, player.m_284548_(), player.m_20185_(),
            player.m_20186_(), player.m_20189_(), player.m_146908_(), player.m_146909_(), level.m_46467_() + WAIT, spot != null));
        Decks.state(player).saidShip = -1;
        player.m_8999_(level, w[0], w[1] + 0.5, w[2], (float) Math.toDegrees(berth.yaw()), player.m_146909_());
        PieceNetwork.sendTo(player, new S2CFleetPlace(id, local[0], local[1], local[2], 0.0F));
    }

    /** Each tick: those on their way to an unloaded ship set by her helm once she is there, or brought back if she never comes. */
    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING.isEmpty()) {
            return;
        }
        Iterator<Pending> it = PENDING.values().iterator();
        while (it.hasNext()) {
            Pending p = it.next();
            ServerPlayer player = p.player();
            if (player.m_213877_() || !player.m_6084_() || player.m_284548_() != p.level()) {
                it.remove(); // gone, dead or elsewhere: their client lets go by itself
                continue;
            }
            if (p.level().m_8791_(p.ship()) instanceof FleetShip ship && ship.ready()) {
                it.remove();
                if (!ship.solid()) {
                    back(player, p, "The ship is going down");
                    continue;
                }
                if (p.bed()) {
                    continue; // beside the bed they last slept in: they were sent to the very spot
                }
                // set where her fitted decks have room by her helm (her berth's hull was bare): told again only if it moved
                double[] local = FleetServer.deckSpot(ship.type);
                double dx = local[0] - p.sent()[0];
                double dy = local[1] - p.sent()[1];
                double dz = local[2] - p.sent()[2];
                if (dx * dx + dy * dy + dz * dz > 0.25) {
                    double[] w = new double[3];
                    ship.frame.toWorld(local[0], local[1], local[2], w);
                    player.m_6021_(w[0], w[1] + 0.5, w[2]);
                    PieceNetwork.sendTo(player, new S2CFleetPlace(ship.m_20148_(), local[0], local[1], local[2], 0.0F));
                }
                tell(player, "Aboard the " + named(ship.name, ship.type.bare.name));
                continue;
            }
            if (p.level().m_46467_() > p.until()) {
                it.remove();
                if (!looked(p)) {
                    back(player, p, "Her waters are not ready yet: try again in a moment"); // she may well lie there: still theirs
                    continue;
                }
                ShipBerths.forget(p.level().m_7654_(), p.ship());
                back(player, p, "The ship was not where she was last moored: she is struck off");
            }
        }
    }

    /**
     * Whether everything that lies round {@code p}'s ship's berth is in the world, and she is not among it: only then is she gone. Waters
     * still being read from the disk (a busy server), or a ship there whose decks are not ready, say nothing of the kind.
     */
    static boolean looked(Pending p) {
        ShipBerths.Berth berth = ShipBerths.where(p.level(), p.ship());
        if (berth == null) {
            return true; // struck off since
        }
        if (p.level().m_8791_(p.ship()) != null) {
            return false;
        }
        int cx = (int) Math.floor(berth.x()) >> 4;
        int cz = (int) Math.floor(berth.z()) >> 4;
        for (int x = cx - 1; x <= cx + 1; x++) {
            for (int z = cz - 1; z <= cz + 1; z++) {
                if (!p.level().m_143319_(new net.minecraft.world.level.ChunkPos(x, z).m_45588_())) {
                    return false;
                }
            }
        }
        return true;
    }

    /** {@code player} brought back where they stood before (their client's hold let go first). */
    static void back(ServerPlayer player, Pending p, String why) {
        PieceNetwork.sendTo(player, new S2CFleetPlace(S2CFleetPlace.NONE, 0.0, 0.0, 0.0, 0.0F));
        player.m_8999_(p.fromLevel(), p.fx(), p.fy(), p.fz(), p.yaw(), p.pitch());
        tell(player, why);
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        PENDING.remove(event.getEntity().m_20148_());
    }

    static void tell(ServerPlayer player, String text) {
        Say.to(player, Say.SEA, "", text);
    }

    /** {@code /hp ship forget <player>} (operators): every berth of theirs struck off (a ship stuck in their name). */
    public static int forget(ServerPlayer target, ServerPlayer by) {
        int n = ShipBerths.forgetOwner(target.m_284548_().m_7654_(), target.m_20148_());
        Say.to(by, Say.SEA, "", n == 0 ? target.m_36316_().getName() + " has no ship noted"
            : n + (n == 1 ? " ship" : " ships") + " of " + target.m_36316_().getName() + "'s struck off: they may have a new one");
        return n;
    }
}
