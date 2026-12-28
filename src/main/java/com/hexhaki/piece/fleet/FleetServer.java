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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.network.C2SFleet;
import com.hexhaki.piece.network.C2SFleetMove;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CFleet;
import com.hexhaki.piece.network.S2CFleetPlace;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.9.5: the fleet's server. Every tick each ship's state goes to everyone who sees her (network/S2CFleet), with everyone aboard in
 * her own frame. A player aboard is where her own client says she stands on the ship (network/C2SFleetMove, in the ship's frame):
 * Minecraft's own move of hers is read in the server's frame of that ship (mixin/ServerPacketMixin), so both sides see her on the same
 * plank, however far the ship has sailed between. Stations, the guns and the anchor are a player's words (network/C2SFleet); leaving
 * a station puts her on the deck where it was (network/S2CFleetPlace); logging out aboard keeps her place on the ship, not in the sea.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class FleetServer {
    /** 5.4.8: within this many blocks of their place on deck a returning player is left to their client (else brought to it). */
    static final double BROUGHT_NEAR = 6.0;
    /** A player's place aboard kept over a logout (her persistent data). */
    static final String SAVED = "hexpiece_fleet";
    /** How far from the station a player may take it (blocks, her feet to its point: she may click the gun from beyond it). */
    static final double STATION_REACH = 6.0;
    /** How near a bed she must be to lie in it, and how far from it she may wake on her feet (blocks). */
    static final double SLEEP_REACH = 4.5;
    static final double WAKE_REACH = 3.0;
    public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> PLANKS =
        net.minecraft.tags.ItemTags.create(new net.minecraft.resources.ResourceLocation("minecraft", "planks"));
    /** An explosion's hit on a hull, a block of its radius (TNT, radius 4, hits as a gun's shot). */
    static final double EXPLOSION_DAMAGE = 10.0;
    /** How far from where the server has her a player may say she came aboard (blocks). */
    static final double BOARD_REACH = 6.0;

    private FleetServer() {
    }

    // ---------------------------------------------------------------------------------------------------- a player's word

    /** Where a player says she stands on a ship (her frame), or that she is off every ship. */
    public static void said(ServerPlayer p, C2SFleetMove m) {
        DeckState st = Decks.state(p);
        if (st.bedShip >= 0 && st.bedShip == st.saidShip && p.m_5803_()) {
            return; // 5.2.4: asleep in her bed, her word is her bed's (fleet/FleetServer.sleep) till she wakes
        }
        if (m.ship() < 0 || p.m_20159_() || !p.m_6084_() || p.m_5833_()) {
            st.saidShip = -1;
            return;
        }
        FleetShip ship = Decks.ship(p.m_9236_(), m.ship());
        if (ship == null || !ship.solid() || !Double.isFinite(m.x()) || !Double.isFinite(m.y()) || !Double.isFinite(m.z())
            || !Float.isFinite(m.yaw())) {
            st.saidShip = -1;
            return;
        }
        ShipType t = ship.type;
        if (m.x() < t.minX - 3.0 || m.x() > t.maxX + 3.0 || m.z() < t.minZ - 3.0 || m.z() > t.maxZ + 3.0 || m.y() < t.minY - 3.0
            || m.y() > t.maxY + 8.0) {
            st.saidShip = -1;
            return;
        }
        if (st.saidShip != m.ship()) {
            // coming aboard: she must be about where the server has her
            double[] w = new double[3];
            ship.frame.toWorld(m.x(), m.y(), m.z(), w);
            double dx = w[0] - p.m_20185_();
            double dy = w[1] - p.m_20186_();
            double dz = w[2] - p.m_20189_();
            if (dx * dx + dy * dy + dz * dz > BOARD_REACH * BOARD_REACH) {
                st.saidShip = -1;
                return;
            }
        }
        st.saidShip = m.ship();
        st.saidX = m.x();
        st.saidY = m.y();
        st.saidZ = m.z();
        st.saidYaw = m.yaw();
    }

    /**
     * Minecraft's move packet of a player aboard (mixin/ServerPacketMixin): her word in the server's frame of her ship, the same for every
     * read of that packet; null when she is not aboard by her word (the packet is read as it is).
     */
    public static DeckState word(ServerPlayer p, Object packet) {
        DeckState st = Decks.state(p);
        if (st.saidShip < 0 || p.m_20159_()) {
            return null;
        }
        if (st.usedFor == packet) {
            return st;
        }
        FleetShip ship = Decks.ship(p.m_9236_(), st.saidShip);
        if (ship == null || !ship.solid()) {
            st.saidShip = -1;
            return null;
        }
        double[] w = new double[3];
        ship.frame.toWorld(st.saidX, st.saidY, st.saidZ, w);
        st.usedFor = packet;
        st.usedX = w[0];
        st.usedY = w[1];
        st.usedZ = w[2];
        st.usedYaw = st.saidYaw + ship.yawDegrees();
        return st;
    }

    /**
     * The server teleports a player (ServerGamePacketListenerImpl.teleport, mixin/ServerPacketMixin): a teleport off her ship (a command,
     * a portal) ends her word for it; one onto the place her word gives (leaving a station) keeps it.
     */
    public static void teleported(ServerPlayer p, double x, double y, double z, float yaw) {
        DeckState st = Decks.state(p);
        if (st.saidShip < 0) {
            return;
        }
        FleetShip ship = Decks.ship(p.m_9236_(), st.saidShip);
        if (ship == null || !ship.ready()) {
            st.saidShip = -1;
            return;
        }
        double[] w = new double[3];
        ship.frame.toWorld(st.saidX, st.saidY, st.saidZ, w);
        if (st.bedShip == st.saidShip && p.m_5803_()) {
            // 5.2.4: put back while asleep in her bed (Minecraft's own check of a sleeper's moves): told again as her bed, so her client
            // keeps her lying in it (told as a place on her deck, it let her go to Minecraft's own lying down: on the floor beside it)
            PieceNetwork.sendTo(p, new S2CFleetPlace(ship.m_20148_(), st.saidX, st.saidY, st.saidZ, st.saidYaw, true));
            return;
        }
        double dx = w[0] - x;
        double dy = w[1] - y;
        double dz = w[2] - z;
        if (dx * dx + dy * dy + dz * dz > 1.5 * 1.5) {
            st.saidShip = -1;
            return;
        }
        // put back on her deck by the server (left a station, a move refused): her client puts her there on its own view of the ship
        double[] l = new double[3];
        ship.frame.toLocal(x, y, z, l);
        st.saidX = l[0];
        st.saidY = l[1];
        st.saidZ = l[2];
        st.saidYaw = yaw - ship.yawDegrees();
        st.usedFor = null;
        PieceNetwork.sendTo(p, new S2CFleetPlace(ship.m_20148_(), l[0], l[1], l[2], st.saidYaw));
    }

    /** How near her chest one must stand to open it (blocks). */
    static final double CHEST_REACH = 4.5;

    /**
     * 5.0.4: opening her installed cargo chest at outfit slot {@code index} (a Minecraft chest's three rows, her own, saved with her):
     * aboard her, near it, she afloat.
     */
    static void chest(ServerPlayer p, FleetShip ship, int index) {
        if (ship == null || !ship.solid() || index < 0 || index >= ship.type.bare.slots.size()) {
            return;
        }
        ShipType.Slot slot = ship.type.bare.slots.get(index);
        Locker box = ship.chest(slot.socket());
        if (box == null) {
            return;
        }
        double[] w = new double[3];
        ship.frame.toWorld(slot.anchor()[0], slot.anchor()[1], slot.anchor()[2], w);
        double dx = p.m_20185_() - w[0];
        double dy = p.m_20188_() - w[1];
        double dz = p.m_20189_() - w[2];
        if (dx * dx + dy * dy + dz * dz > (CHEST_REACH + 1.5) * (CHEST_REACH + 1.5)) {
            return;
        }
        // 5.8.1: kept open while she is afloat, the chest still fitted and hers, and its user near it: a Locker with no rule is never
        // valid, and Minecraft shut a cargo chest's menu the tick it opened (furniture's lockers set theirs: server/FurnitureServer)
        box.near = who -> keepChest(who, ship, slot.socket(), box);
        String title = ship.type.name + " - " + Shipwright.slotName(slot.socket()) + " chest";
        p.m_5893_(new net.minecraft.world.SimpleMenuProvider((id, inventory, who) -> net.minecraft.world.inventory.ChestMenu.m_39237_(id, inventory,
            box), net.minecraft.network.chat.Component.m_237113_(title)));
    }

    /** 5.8.1: how near a ship's cargo chest one keeps its menu open (blocks, the eyes to it: Minecraft's own chests' reach). */
    static final double CHEST_KEEP = 8.0;

    /** 5.8.1: whether {@code who} may go on using her cargo chest at {@code socket} ({@code box}): its menu stays open while true. */
    static boolean keepChest(net.minecraft.world.entity.player.Player who, FleetShip ship, String socket, Locker box) {
        ShipType.Slot slot = ship.type.bare.slot(socket);
        if (slot == null || !who.m_6084_() || !ship.m_6084_() || !ship.solid() || ship.chests.get(socket) != box
            || !ship.installed.contains(socket)) {
            return false;
        }
        double[] w = new double[3];
        ship.frame.toWorld(slot.anchor()[0], slot.anchor()[1], slot.anchor()[2], w);
        double dx = who.m_20185_() - w[0];
        double dy = who.m_20188_() - w[1];
        double dz = who.m_20189_() - w[2];
        return dx * dx + dy * dy + dz * dz <= CHEST_KEEP * CHEST_KEEP;
    }

    // ---------------------------------------------------------------------------------------------------- stations, guns

    /** A player's word to a ship: take a station, fire her gun, let go or weigh the anchor. */
    public static void act(ServerPlayer p, C2SFleet m) {
        if (!p.m_6084_() || p.m_5833_()) {
            return;
        }
        // 5.3.8: the sea's own ship (FleetShip.natural): no chest, bed, gun to load, mending, helm or gun for a player; a seat is a seat
        FleetShip asked = Decks.ship(p.m_9236_(), m.ship());
        if (asked != null && asked.natural && (m.action() != C2SFleet.STATION || !asked.isSeat(m.index()))) {
            if (m.action() == C2SFleet.SLEEP || m.action() == C2SFleet.CHEST || m.action() == C2SFleet.STATION
                || m.action() == C2SFleet.LOAD || m.action() == C2SFleet.REPAIR) {
                return;
            }
        }
        if (m.action() == C2SFleet.RISE) {
            com.hexhaki.piece.server.RestServer.rise(p);
            return;
        }
        if (m.action() == C2SFleet.SLEEP) {
            sleep(p, Decks.ship(p.m_9236_(), m.ship()), m.index());
            return;
        }
        if (m.action() == C2SFleet.CHEST) {
            chest(p, Decks.ship(p.m_9236_(), m.ship()), m.index());
            return;
        }
        if (m.action() == C2SFleet.STATION) {
            FleetShip ship = Decks.ship(p.m_9236_(), m.ship());
            if (ship == null || !ship.solid() || p.m_20159_() || m.index() < 0 || m.index() >= ship.stations()) {
                return;
            }
            ShipType.Point point = ship.stationPoint(m.index());
            if (point == null) {
                return;
            }
            double[] w = new double[3];
            ship.frame.toWorld(point.x(), point.y(), point.z(), w);
            double dx = w[0] - p.m_20185_();
            double dy = w[1] - p.m_20186_();
            double dz = w[2] - p.m_20189_();
            if (dx * dx + dy * dy + dz * dz > STATION_REACH * STATION_REACH) {
                return;
            }
            if (ship.takeStation(p, m.index())) {
                if (m.index() == 0) {
                }
            }
            return;
        }
        if (m.action() == C2SFleet.REPAIR) {
            repair(p, Decks.ship(p.m_9236_(), m.ship()));
            return;
        }
        if (m.action() == C2SFleet.LOAD) {
            load(p, Decks.ship(p.m_9236_(), m.ship()), m.index());
            return;
        }
        if (!(p.m_20202_() instanceof FleetShip ship)) {
            return;
        }
        int station = ship.stationOf(p);
        if (m.action() == C2SFleet.FIRE && ship.isGun(station)) {
            ship.fire(p, station - 1);
        } else if (m.action() == C2SFleet.ANCHOR && station == 0) {
            ship.toggleAnchor();
        }
    }

    /**
     * 5.1.8: a cannonball from {@code p}'s hands (the main hand's first) into her gun at station {@code station}: its gunner at it, or anyone
     * not at a station within reach of it, she afloat; one ball a click, not past the gun's barrels (fleet/Gunnery), spent unless in
     * creative.
     */
    static void load(ServerPlayer p, FleetShip ship, int station) {
        if (ship == null || !ship.solid() || !ship.isGun(station)) {
            return;
        }
        if (p.m_20202_() == ship ? ship.stationOf(p) != station : p.m_20159_()) {
            return; // at a station of hers: only its own gun; riding anything else: none
        }
        if (p.m_20202_() != ship) {
            ShipType.Point point = ship.stationPoint(station);
            if (point == null) {
                return;
            }
            double[] w = new double[3];
            ship.frame.toWorld(point.x(), point.y(), point.z(), w);
            double dx = w[0] - p.m_20185_();
            double dy = w[1] - p.m_20186_();
            double dz = w[2] - p.m_20189_();
            if (dx * dx + dy * dy + dz * dz > STATION_REACH * STATION_REACH) {
                return;
            }
        }
        DeckState st = Decks.state(p);
        long now = p.m_9236_().m_46467_();
        if (now - st.loadAt < Gunnery.LOAD_TICKS) {
            return;
        }
        int g = station - 1;
        if (com.hexhaki.piece.server.AncientServer.hand(p, ship, g)) {
            st.loadAt = now;
            return;
        }
        int capacity = Gunnery.capacity(ship.type.guns.get(g));
        ItemStack held = cannonballs(p);
        if (held == null) {
            return;
        }
        st.loadAt = now;
        if (ship.gunLoad[g] >= capacity) {
            return;
        }
        ship.gunLoad[g]++;
        if (!p.m_150110_().f_35937_) {
            held.m_41774_(1);
        }
        ShipType.Point at = ship.stationPoint(station);
        double[] w = new double[3];
        ship.frame.toWorld(at.x(), at.y() + 1.0, at.z(), w);
        FleetSounds.at(p.m_9236_(), w[0], w[1], w[2], FleetSounds.LOAD, 1.0F, 0.9F + p.m_9236_().m_213780_().m_188501_() * 0.2F);
    }

    /** 5.1.8: the cannonballs in {@code p}'s hands (the main hand's, else the off hand's), or null. */
    static ItemStack cannonballs(Player p) {
        net.minecraft.world.item.Item ball = com.hexhaki.piece.PieceItems.CANNONBALL.get();
        if (p.m_21205_().m_41720_() == ball) {
            return p.m_21205_();
        }
        return p.m_21206_().m_41720_() == ball ? p.m_21206_() : null;
    }

    /** 5.1.8: {@code n} cannonballs into {@code p}'s inventory (what does not fit at their feet). */
    public static void giveCannonballs(Player p, int n) {
        net.minecraft.world.item.Item ball = com.hexhaki.piece.PieceItems.CANNONBALL.get();
        while (n > 0) {
            int k = Math.min(n, 64);
            ItemStack stack = new ItemStack(ball, k);
            if (!p.m_150109_().m_36054_(stack)) {
                p.m_36176_(stack, false);
            }
            n -= k;
        }
    }

    /**
     * A plank in hand mends her hull, aboard her and afloat (fleet/Mending: {@link Mending#PER_PLANK} a plank at a carpenter's pace; 5.4.1:
     * under fire half that, at her whole crew's pace of a plank a second); spent unless in creative. One of the sea's own ships is no one's
     * to mend.
     */
    static void repair(ServerPlayer p, FleetShip ship) {
        if (ship == null || !ship.solid() || ship.natural && !com.hexhaki.piece.server.WorldEvents.mendable(ship) || p.m_20159_()
            || ship.health >= ship.maxHealth) {
            return;
        }
        DeckState st = Decks.state(p);
        if (st.saidShip != ship.m_19879_() && Decks.aboard(p) != ship) {
            return;
        }
        long now = p.m_9236_().m_46467_();
        boolean fire = Mending.underFire(ship.hitAt, now);
        // the Progression rules: Expertise's points quicken a hand and stretch its planks (progress/ProgressRules)
        int expertise = com.hexhaki.piece.server.ProgressServer.points(p, com.hexhaki.piece.progress.Attribute.EXPERTISE);
        if (!Mending.ready(st.repairAt, ship.mendAt, now, fire, com.hexhaki.piece.progress.ProgressRules.workSpeed(expertise))) {
            return;
        }
        ItemStack held = p.m_21205_();
        if (held.m_41619_() || !held.m_204117_(PLANKS)) {
            return;
        }
        st.repairAt = now;
        ship.mendAt = now;
        float before = ship.health;
        ship.health = Math.min(ship.maxHealth, ship.health + Mending.perPlank(fire) * (float) com.hexhaki.piece.progress.ProgressRules.repairYield(expertise));
        com.hexhaki.piece.server.ProgressServer.repaired(p, ship.health - before); // XP by the hull mended
        com.hexhaki.piece.server.WorldEvents.mended(p, ship, ship.health - before); // phase 6: the rescue's hull
        if (!p.m_150110_().f_35937_) {
            held.m_41774_(1);
        }
        FleetSounds.repair(ship, p);
    }

    /**
     * Whether {@code ship} lies still at anchor: nobody sleeps, rests or goes to bed with anyone aboard a ship that is under way.
     */
    public static boolean moored(FleetShip ship) {
        return Beds.moored(ship.motion.anchored, ship.motion.speed);
    }

    /**
     * A ship's beds can be lain in, as Minecraft's own, while she lies at anchor: at night or in a thunderstorm to sleep (no monster about, the
     * bed not taken), by day to rest (server/RestServer). Whoever may not is told why. The night passes when everyone sleeps, as anywhere,
     * and they get up beside the bed (her walking graph's nearest floor); after a death they wake there (server/ShipBeds). If their
     * spouse waits up in it, the two go to bed together (server/Bedtime).
     */
    public static void sleep(ServerPlayer p, FleetShip ship, int bed) {
        if (ship == null || !ship.solid() || p.m_20159_() || p.m_5803_() || bed < 0 || bed >= ship.type.beds().size()) {
            return;
        }
        if (!com.hexhaki.piece.server.CrewServer.mayAboard(p, ship, com.hexhaki.piece.crew.CrewRules.Right.SLEEP)) {
            com.hexhaki.piece.server.ShipBeds.tell(p, "Only the captain and the crew sleep in the beds of this ship");
            return; // 6.0.9: a player's beds are her owner's and her crew's (crew/CrewRules.aboard)
        }
        DeckState st = Decks.state(p);
        if (st.saidShip != ship.m_19879_() && Decks.aboard(p) != ship) {
            return;
        }
        ShipType.Point point = ship.type.beds().get(bed);
        double[] lie = new double[3];
        Beds.lie(point, lie);
        double[] w = new double[3];
        ship.frame.toWorld(lie[0], lie[1], lie[2], w);
        double dx = w[0] - p.m_20185_();
        double dy = w[1] - p.m_20186_();
        double dz = w[2] - p.m_20189_();
        if (dx * dx + dy * dy + dz * dz > SLEEP_REACH * SLEEP_REACH) {
            com.hexhaki.piece.server.ShipBeds.tell(p, "The bed is too far away");
            return;
        }
        if (com.hexhaki.piece.server.Bedtime.aboard(p, ship, bed)) {
            return;
        }
        if (!moored(ship)) {
            com.hexhaki.piece.server.ShipBeds.tell(p, ship.motion.anchored ? "The anchor is down: wait till the ship lies still"
                : "Nobody sleeps on a ship under way: stop her and drop the anchor first, with the jump key at the helm");
            return;
        }
        ServerLevel level = (ServerLevel) p.m_9236_();
        boolean day = com.hexhaki.piece.server.RestServer.day(level);
        net.minecraft.world.phys.AABB around = new net.minecraft.world.phys.AABB(w[0] - 8.0, w[1] - 5.0, w[2] - 8.0, w[0] + 8.0, w[1] + 5.0,
            w[2] + 8.0);
        // (what swims in the sea under her keeps nobody awake)
        if (!day && !level.m_6443_(net.minecraft.world.entity.Mob.class, around, m -> m instanceof net.minecraft.world.entity.monster.Enemy
            && (Decks.aboard(m) == ship || !m.m_20069_())).isEmpty()) {
            com.hexhaki.piece.server.ShipBeds.tell(p, "No rest now: there are monsters nearby");
            return;
        }
        for (ServerPlayer other : level.m_6443_(ServerPlayer.class, around, o -> o != p && o.m_5803_())) {
            DeckState os = Decks.state(other);
            if (os.bedShip == ship.m_19879_() && os.bedIndex == bed) {
                com.hexhaki.piece.server.ShipBeds.tell(p, "The bed is taken");
                return;
            }
        }
        lay(p, ship, bed);
        com.hexhaki.piece.server.ShipBeds.home(p, ship, bed);
        if (!day) {
            level.m_8878_();
        }
    }

    /** Which of her beds {@code p} lies down in at {@code socket}: a bed's for two nearer half, the other if somebody has it; -1 none. */
    public static int bedAt(FleetShip ship, String socket, ServerPlayer p) {
        java.util.List<ShipType.Point> beds = ship.type.beds();
        double[] at = new double[3];
        ship.frame.toLocal(p.m_20185_(), p.m_20186_(), p.m_20189_(), at);
        int best = -1;
        double least = Double.MAX_VALUE;
        for (int i = 0; i < beds.size(); i++) {
            ShipType.Point bed = beds.get(i);
            if (!Dockyard.bedAt(bed.name()).equals(socket)) {
                continue;
            }
            double far = Math.hypot(bed.x() - at[0], bed.z() - at[2]) + (had(ship, p, i) ? 100.0 : 0.0);
            if (far < least) {
                least = far;
                best = i;
            }
        }
        return best;
    }

    /** Whether another player than {@code p} lies in her bed {@code index}. */
    private static boolean had(FleetShip ship, ServerPlayer p, int index) {
        for (Entity e : ship.aboard) {
            if (e != p && e instanceof ServerPlayer other && other.m_5803_()) {
                DeckState st = Decks.state(other);
                if (st.bedShip == ship.m_19879_() && st.bedIndex == index) {
                    return true;
                }
            }
        }
        return false;
    }

    /** {@code p} laid in her bed {@code bed}, told to their client. */
    private static void lay(ServerPlayer p, FleetShip ship, int bed) {
        ShipType.Point point = ship.type.beds().get(bed);
        double[] lie = new double[3];
        Beds.lie(point, lie);
        double[] w = new double[3];
        ship.frame.toWorld(lie[0], lie[1], lie[2], w);
        DeckState st = Decks.state(p);
        st.bedShip = ship.m_19879_();
        st.bedIndex = bed;
        st.bedX = lie[0];
        st.bedY = lie[1];
        st.bedZ = lie[2];
        p.m_5802_(net.minecraft.core.BlockPos.m_274446_(new Vec3(w[0], w[1], w[2])));
        p.m_6034_(w[0], w[1], w[2]);
        float yaw = Beds.bodyYaw(ship.yawDegrees(), point);
        p.m_146922_(yaw);
        p.m_5616_(yaw);
        p.f_20883_ = yaw;
        ((com.hexhaki.piece.mixin.PlayerAccessor) (Object) p).hexpiece$setSleepCounter(0);
        st.saidShip = ship.m_19879_();
        st.saidX = lie[0];
        st.saidY = lie[1];
        st.saidZ = lie[2];
        st.saidYaw = yaw - ship.yawDegrees();
        st.usedFor = null;
        PieceNetwork.sendTo(p, new S2CFleetPlace(ship.m_20148_(), lie[0], lie[1], lie[2], st.saidYaw, true));
    }

    /**
     * The bed of hers nearest {@code p} that has room for {@code p} and {@code npc}: two side by side (the one on the left of whoever lies there
     * first), else a single one twice; null if there is none free, or {@code p} may not sleep aboard her.
     */
    public static int[] bedForTwo(FleetShip ship, ServerPlayer p, Mob npc) {
        if (ship == null || !ship.solid() || !com.hexhaki.piece.server.CrewServer.mayAboard(p, ship, com.hexhaki.piece.crew.CrewRules.Right.SLEEP)) {
            return null;
        }
        List<ShipType.Point> beds = ship.type.beds();
        int[] pairs = ship.type.bedPairs();
        int waits = DeckHome.waits(npc);
        if (waits >= 0 && waits < beds.size()) {
            // where they sit up already: the player beside them, if that half is on their left and free
            int beside = pairs[waits];
            return new int[] {beside >= 0 && right(ship.type, beside, waits) && DeckHome.free(ship, npc, p, beside) ? beside : waits, waits};
        }
        double[] l = new double[3];
        ship.frame.toLocal(p.m_20185_(), p.m_20186_(), p.m_20189_(), l);
        int[] best = null;
        double least = Double.MAX_VALUE;
        for (int i = 0; i < beds.size(); i++) {
            int j = pairs[i] >= 0 ? pairs[i] : i;
            ShipType.Point a = beds.get(i);
            if (j != i && !right(ship.type, i, j) || !DeckHome.free(ship, npc, p, i) || !DeckHome.free(ship, npc, p, j)) {
                continue;
            }
            double cost = Math.abs(a.x() - l[0]) + 2.0 * Math.abs(a.y() - l[1]) + Math.abs(a.z() - l[2]) + (j == i ? 1000.0 : 0.0);
            if (cost < least) {
                least = cost;
                best = new int[] {i, j};
            }
        }
        return best;
    }

    /** Whether bed {@code b} is to the right of whoever lies in bed {@code a}. */
    static boolean right(ShipType type, int a, int b) {
        ShipType.Point p = type.beds().get(a);
        ShipType.Point q = type.beds().get(b);
        return com.hexhaki.piece.cosy.CosyBed.onRight(new double[] {p.x(), p.y(), p.z()}, new double[] {q.x(), q.y(), q.z()}, Beds.facing(p));
    }

    /** Whether {@code mob} waits up in her bed {@code bed}, or in the half beside it. */
    public static boolean waitsIn(FleetShip ship, Mob mob, int bed) {
        int waits = DeckHome.waits(mob);
        return waits >= 0 && (waits == bed || bed >= 0 && bed < ship.type.bedPairs().length && ship.type.bedPairs()[bed] == waits);
    }

    /** The scene's frame in the two beds {@code two} of hers ({@link #bedForTwo}), in her own frame. */
    public static com.hexhaki.piece.cosy.CosyBed bedFrame(FleetShip ship, int[] two) {
        ShipType.Point a = ship.type.beds().get(two[0]);
        ShipType.Point b = ship.type.beds().get(two[1]);
        return com.hexhaki.piece.cosy.CosyBed.berth(new double[] {a.x(), a.y(), a.z()}, new double[] {b.x(), b.y(), b.z()}, Beds.facing(a),
            com.hexhaki.piece.cosy.CosyBed.WINE);
    }

    /** {@code p} lies down in her bed {@code bed} beside someone (server/CosyServer), wherever aboard they are. */
    public static void lieWith(ServerPlayer p, FleetShip ship, int bed) {
        p.m_8127_();
        lay(p, ship, bed);
    }

    /** {@code mob} lies in her bed {@code bed}, kept there as she sails and turns: each tick. */
    public static void lies(Mob mob, FleetShip ship, int bed) {
        DeckHome.laid(ship, mob, bed);
    }

    /** {@code child} put to sleep in her bed {@code bed} (-1: whichever single one is nearest) while she lies at anchor; false if there is none, or it is taken. */
    public static boolean tucks(FleetShip ship, com.hexhaki.piece.npc.Child child, int bed) {
        return moored(ship) && DeckHome.tucks(ship, child, bed);
    }

    /** {@code mob} gets up, on her deck beside the bed. */
    public static void rises(Mob mob, FleetShip ship) {
        DeckHome.up(ship, mob, Decks.state(mob));
    }

    /** Her bed holds her while she is asleep in it on a ship afloat (there is no bed block under her: the ship's bed is hers). */
    @SubscribeEvent
    public static void bedHolds(net.minecraftforge.event.entity.player.SleepingLocationCheckEvent event) {
        net.minecraft.world.entity.LivingEntity p = event.getEntity();
        DeckState st = p instanceof Player || p instanceof net.minecraft.world.entity.Mob ? Decks.state(p) : null;
        if (st == null || st.bedShip < 0) {
            return;
        }
        FleetShip ship = Decks.ship(p.m_9236_(), st.bedShip);
        event.setResult(ship != null && ship.solid() ? net.minecraftforge.eventbus.api.Event.Result.ALLOW
            : net.minecraftforge.eventbus.api.Event.Result.DENY);
    }

    /** She wakes in a ship's bed: on her feet beside it (her walking graph's nearest floor, else the bed's own top), told to her client. */
    @SubscribeEvent
    public static void woke(net.minecraftforge.event.entity.player.PlayerWakeUpEvent event) {
        Player p = event.getEntity();
        DeckState st = Decks.state(p);
        if (st.bedShip < 0) {
            return;
        }
        int at = st.bedShip;
        st.bedShip = -1;
        if (p.m_9236_().f_46443_ || !(p instanceof ServerPlayer player)) {
            return;
        }
        FleetShip ship = Decks.ship(p.m_9236_(), at);
        if (ship == null || !ship.solid() || st.bedIndex >= ship.type.beds().size()) {
            return;
        }
        ShipType.Point bed = ship.type.beds().get(st.bedIndex);
        double x = bed.x();
        double y = bed.y();
        double z = bed.z();
        DeckNav nav = DeckNav.of(ship.type);
        int node = nav == null ? -1 : nav.nearest(bed.x(), bed.y() - 1.0, bed.z(), WAKE_REACH);
        if (node >= 0) {
            x = nav.nx[node];
            y = nav.ny[node] + 0.001;
            z = nav.nz[node];
        }
        double[] w = new double[3];
        ship.frame.toWorld(x, y, z, w);
        player.m_6034_(w[0], w[1], w[2]);
        st.saidShip = ship.m_19879_();
        st.saidX = x;
        st.saidY = y;
        st.saidZ = z;
        st.saidYaw = player.m_146908_() - ship.yawDegrees();
        st.usedFor = null;
    }

    /**
     * A player let go of a station (FleetShip.removePassenger, the server): she stands on the deck at its point, facing as she was; her
     * client is told where in the ship's frame, so it puts her there on its own view of the ship.
     */
    static void leftStation(FleetShip ship, ServerPlayer p, int station) {
        if (ship.m_213877_() || ship.sinkTicks > 0 || !p.m_6084_() || p.m_213877_()) {
            return; // gone, or sinking: she is no one's to stand on (they go to the sea)
        }
        double[] at = new double[3];
        if (!ship.leavePoint(station, at)) {
            return;
        }
        DeckState st = Decks.state(p);
        st.saidShip = ship.m_19879_();
        st.saidX = at[0];
        st.saidY = at[1];
        st.saidZ = at[2];
        st.saidYaw = p.m_146908_() - ship.yawDegrees();
        st.usedFor = null;
        // Minecraft's dismount then teleports her there (ServerPlayer.dismountTo): teleported() tells her client where on the ship
    }

    // ------------------------------------------------------------------------------------------------------- every tick

    /** Each ship's state to everyone who sees her, once her tick is done. */
    @SubscribeEvent
    public static void fleetTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        List<FleetShip> ships = Decks.ships(level);
        if (ships.isEmpty()) {
            return;
        }
        long now = level.m_46467_();
        for (FleetShip ship : new ArrayList<>(ships)) {
            if (!ship.ready() || ship.m_213877_() || (ship.wreck && now % 20 != 0)) {
                continue; // a wreck lies still: told now and then
            }
            FleetPlayback.State state = state(ship, now);
            FleetPlayback.State told = ship.told;
            if (state.riders().length == 0 && told != null && now - told.tick() >= 0 && now - told.tick() < FleetPlayback.IDLE_EVERY
                && FleetPlayback.same(told, state)) {
                // 5.7.8: no one aboard and nothing new (moored, still, untouched): told every IDLE_EVERY ticks, not every tick, which the
                // client's clock never notices (FleetPlayback.IDLE_EVERY). Anything new is told at once. (Nothing to clear: same()
                // holds only with no shot and no hit.)
                continue;
            }
            PieceNetwork.tracking(ship, new S2CFleet(ship.m_19879_(), state));
            ship.told = state;
            ship.shots.clear();
            ship.hits = 0;
        }
    }

    /** A ship's state now (her frame, helm, guns, who fired, and everyone aboard in her frame). */
    static FleetPlayback.State state(FleetShip ship, long tick) {
        int[] stations = ship.stationRider.clone();
        float[] gunYaw = ship.gunYaw.clone();
        float[] gunPitch = ship.gunPitch.clone();
        int[] shots = new int[ship.shots.size()];
        for (int i = 0; i < shots.length; i++) {
            shots[i] = ship.shots.get(i);
        }
        float yaw = ship.yawDegrees();
        List<FleetPlayback.Rider> riders = new ArrayList<>();
        double[] l = new double[3];
        for (Entity e : ship.aboard) {
            if (e.m_213877_() || e.m_20159_()) {
                continue;
            }
            float head = e.m_6080_();
            float body = e instanceof LivingEntity living ? living.f_20883_ : e.m_146908_();
            if (e instanceof ServerPlayer p) {
                DeckState st = Decks.state(p);
                if (st.saidShip != ship.m_19879_()) {
                    continue;
                }
                riders.add(new FleetPlayback.Rider(p.m_19879_(), (float) st.saidX, (float) st.saidY, (float) st.saidZ, st.saidYaw,
                    head - yaw, body - yaw, p.m_146909_()));
                continue;
            }
            ship.frame.toLocal(e.m_20185_(), e.m_20186_(), e.m_20189_(), l);
            riders.add(new FleetPlayback.Rider(e.m_19879_(), (float) l[0], (float) l[1], (float) l[2], e.m_146908_() - yaw, head - yaw,
                body - yaw, e.m_146909_()));
        }
        return new FleetPlayback.State(tick, ship.frame.x, ship.frame.y, ship.frame.z, ship.frame.yaw, (float) ship.motion.speed,
            (float) ship.motion.yawRate, (byte) ship.motion.sails, ship.motion.anchored, (float) ship.motion.rudder, stations, gunYaw,
            gunPitch, shots, riders.toArray(new FleetPlayback.Rider[0]), ship.health / ship.maxHealth, Math.min(Short.MAX_VALUE, ship.sinkTicks),
            ship.hits);
    }

    // ------------------------------------------------------------------------------------------------- logging in and out

    /** Logging out aboard: off her station first (the ship stays in the world), her place on the ship kept for her return. */
    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) {
            return;
        }
        if (p.m_20202_() instanceof FleetShip) {
            p.m_8127_();
        }
        CompoundTag data = p.getPersistentData();
        DeckState st = Decks.state(p);
        FleetShip ship = st.saidShip < 0 ? null : Decks.ship(p.m_9236_(), st.saidShip);
        if (ship == null) {
            data.m_128473_(SAVED);
            return;
        }
        CompoundTag tag = new CompoundTag();
        tag.m_128362_("ship", ship.m_20148_());
        if (ship.owner != null && p.m_9236_() instanceof net.minecraft.server.level.ServerLevel level) {
            // 5.8.2: a player's ship: where she lies noted now (she is struck off if she goes down while they are away: loggedIn)
            tag.m_128379_("owned", true);
            com.hexhaki.piece.server.ShipBerths.note(ship, level);
        }
        tag.m_128347_("x", st.saidX);
        tag.m_128347_("y", st.saidY);
        tag.m_128347_("z", st.saidZ);
        tag.m_128350_("yaw", st.saidYaw);
        data.m_128365_(SAVED, tag);
    }

    /** Back aboard: her client puts her on her ship's deck once it has the ship (holding her still till then). */
    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) {
            return;
        }
        CompoundTag data = p.getPersistentData();
        if (!data.m_128441_(SAVED)) {
            return;
        }
        CompoundTag tag = data.m_128469_(SAVED);
        data.m_128473_(SAVED);
        if (!tag.m_128441_("ship")) {
            return;
        }
        java.util.UUID was = tag.m_128342_("ship");
        double x = tag.m_128459_("x");
        double y = tag.m_128459_("y");
        double z = tag.m_128459_("z");
        float yaw = tag.m_128457_("yaw");
        // 5.4.9: she was traded up for her next hull while they were away: aboard the new one, by her helm (the old deck's place is not hers)
        java.util.UUID id = com.hexhaki.piece.server.ShipBerths.now(p.m_284548_().m_7654_(), was);
        if (!id.equals(was)) {
            ShipType hull = null;
            if (p.m_284548_().m_8791_(id) instanceof FleetShip ship) {
                hull = ship.type;
            } else {
                com.hexhaki.piece.server.ShipBerths.Berth berth = com.hexhaki.piece.server.ShipBerths.where(p.m_284548_(), id);
                hull = berth == null ? null : ShipTypes.get(berth.hull());
            }
            if (hull == null) {
                return; // her new hull not found here: they stay where they are
            }
            double[] spot = deckSpot(hull);
            x = spot[0];
            y = spot[1];
            z = spot[2];
            yaw = 0.0F;
        }
        // 5.8.2: she went down while they were away (a player's ship is struck off as she sinks), or lies a wreck: they wake where they
        // were, not held still in the air for ten seconds waiting for a ship that will never come (client/fleet/FleetClient.placePending)
        net.minecraft.world.entity.Entity loaded = p.m_284548_().m_8791_(id);
        if (loaded instanceof FleetShip ship ? !ship.solid()
            : tag.m_128471_("owned") && com.hexhaki.piece.server.ShipBerths.where(p.m_284548_().m_7654_(), id) == null) {
            return;
        }
        broughtBack(p, id, x, y, z);
        PieceNetwork.sendTo(p, new S2CFleetPlace(id, x, y, z, yaw));
    }

    /**
     * 5.4.9: where one is set on a ship's deck by her helm (her frame): the floor of her walking graph nearest her helm (her helmsman's
     * footing), else just aft of her helm on her deck while her graph is still being built. Used for {@code /hp board} (server/ShipBoard),
     * a crewmate back aboard a hull traded up while away, and everyone aboard a ship when she is traded up.
     */
    public static double[] deckSpot(ShipType type) {
        ShipType.Point helm = type.points.get("helm_control");
        double hx = helm == null ? 0.0 : helm.x();
        double hy = helm == null ? type.deckY : helm.y();
        double hz = helm == null ? 0.0 : helm.z();
        DeckNav nav = DeckNav.of(type);
        int node = nav == null ? -1 : nav.nearest(hx, hy - 1.0, hz, HELM_REACH);
        if (node >= 0) {
            return new double[] {nav.nx[node], nav.ny[node] + 0.001, nav.nz[node]};
        }
        return helm == null ? new double[] {0.0, type.deckY + 0.05, 0.0} : new double[] {hx, hy + 0.05, hz + 1.0};
    }

    /** 5.4.9: how far from her helm her nearest walkable floor may be for {@link #deckSpot} (blocks). */
    static final double HELM_REACH = 4.0;

    /**
     * 5.4.8: a player who logs out aboard comes back aboard, even if the ship was moved meanwhile: logging back in where their ship no longer is, the player is brought to
     * her place on deck as she lies now (loaded: her frame; else where she was last noted, server/ShipBerths), so her chunk loads round
     * them and their client sets them on deck (client/fleet/FleetClient.place). A ship that sank is not followed: they wake where they were.
     */
    static void broughtBack(ServerPlayer p, java.util.UUID id, double lx, double ly, double lz) {
        net.minecraft.server.level.ServerLevel level = p.m_284548_();
        double[] w = new double[3];
        if (level.m_8791_(id) instanceof FleetShip ship) {
            if (!ship.solid()) {
                return;
            }
            ship.frame.toWorld(lx, ly, lz, w);
        } else {
            com.hexhaki.piece.server.ShipBerths.Berth berth = com.hexhaki.piece.server.ShipBerths.where(level, id);
            if (berth == null) {
                return;
            }
            new Frame(berth.x(), berth.y(), berth.z(), berth.yaw()).toWorld(lx, ly, lz, w);
        }
        double dx = w[0] - p.m_20185_();
        double dz = w[2] - p.m_20189_();
        if (dx * dx + dz * dz < BROUGHT_NEAR * BROUGHT_NEAR && Math.abs(w[1] - p.m_20186_()) < BROUGHT_NEAR) {
            return; // where she is: the client sets them on deck as ever
        }
        p.m_6021_(w[0], w[1] + 0.5, w[2]);
    }

    /**
     * Nothing of the world's own spawns inside a ship's hull (the sea's blocks are there, under her deck and in her hold: no fish, squid
     * or drowned in her dry hold); a spawn egg, a command or a spawner still may.
     */
    @SubscribeEvent
    public static void spawning(MobSpawnEvent.FinalizeSpawn event) {
        MobSpawnType why = event.getSpawnType();
        if (why != MobSpawnType.NATURAL && why != MobSpawnType.CHUNK_GENERATION && why != MobSpawnType.PATROL
            && why != MobSpawnType.REINFORCEMENT && why != MobSpawnType.EVENT) {
            return;
        }
        Entity mob = event.getEntity();
        if (mob != null && Decks.inHull(mob.m_9236_(), event.getX(), event.getY() + 0.1, event.getZ())) {
            event.setSpawnCancelled(true);
        }
    }

    /**
     * An explosion near a ship's hull (TNT, a creeper, a fruit's move) hits her by its size, the nearer the harder: at her hull, ten a
     * block of its radius (TNT 40, as a gun's shot). Her own guns' shots are not counted twice (FleetShot hits her itself).
     */
    @SubscribeEvent
    public static void exploded(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (level.f_46443_ || Decks.ships(level).isEmpty() && !(event.getExplosion().getExploder() instanceof FleetShot)) {
            return;
        }
        Explosion explosion = event.getExplosion();
        Entity source = explosion.getExploder();
        if (source instanceof FleetShot shot) {
            event.getAffectedEntities().removeIf(e -> !FleetShot.hurts(shot, e));
            return;
        }
        float radius = ((com.hexhaki.piece.mixin.ExplosionAccessor) (Object) explosion).hexpiece$radius();
        if (!(radius > 0.0F)) {
            return;
        }
        Vec3 at = explosion.getPosition();
        double[] l = new double[3];
        for (FleetShip ship : new ArrayList<>(Decks.ships(level))) {
            if (!ship.solid()) {
                continue;
            }
            ship.frame.toLocal(at.f_82479_, at.f_82480_, at.f_82481_, l);
            double near = -1.0;
            for (int i = 0; i <= 4; i++) {
                double margin = radius * i / 4.0;
                if (ship.type.inside(l[0], l[1], l[2], margin) && l[1] <= ship.type.deckY + ShipType.BAND_ABOVE + margin) {
                    near = margin;
                    break;
                }
            }
            if (near >= 0.0) {
                ship.damage((float) (EXPLOSION_DAMAGE * radius * (1.0 - near / (radius + 1.0))), source);
            }
        }
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        Decks.state(event.getEntity()).saidShip = -1;
        event.getEntity().getPersistentData().m_128473_(SAVED);
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        Decks.state(event.getEntity()).saidShip = -1;
    }
}
