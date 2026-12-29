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

import com.hexhaki.piece.cosy.DuoScene;
import com.hexhaki.piece.cosy.LoveSounds;
import com.hexhaki.piece.duo.Duo;
import com.hexhaki.piece.duo.DuoGame;
import com.hexhaki.piece.duo.DuoLines;
import com.hexhaki.piece.duo.DuoMove;
import com.hexhaki.piece.duo.DuoSpot;
import com.hexhaki.piece.duo.Solo;
import com.hexhaki.piece.family.Longing;
import com.hexhaki.piece.fleet.DeckNav;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.Decor;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.network.C2SDuo;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CDuo;
import com.hexhaki.piece.network.S2CDuoWord;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaFighter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Something done by two at a ship's decoration ({@link Duo}): a player and their partner over a cup of tea, a slice of bread, a flower, a
 * clean towel, before the mirror, at the spyglass, on a rug. The player asks by holding the key on the piece; the partner walks over
 * from wherever aboard they are near, both take their places at it (duo/DuoSpot), and what they do there is a game of the player's keys
 * ({@link DuoGame}), told to everyone near (S2CDuo) and drawn by client/cosy/DuoFx. No power works meanwhile. It ends when the player
 * leaves it, and when anything hurts either of them or takes them away from there.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class DuoServer {
    /** Everyone near is told how it stands at least so often (ticks). */
    static final int KEYFRAME = 20;
    /** From how far off the partner is asked over (blocks), how near they come before it begins, and how long they are waited for (ticks). */
    static final double HEARS = 14.0;
    static final double COME = 2.1;
    static final int WAITS = 240;
    /** How far the player may go from the piece while the partner comes, and be from their place once it has begun. */
    static final double STAYS = 3.4;
    static final double STRAYS = 2.8;
    /** After any word before the next that can wait (ticks). */
    static final int QUIET = 90;
    static final int REGARD = 6;
    /** How often who is near is looked for (ticks). */
    static final int LOOKS = 10;
    /** At something by themselves with the player near, they speak of it so seldom (one time in), and not again for so long (ticks). */
    static final int SPEAKS = 3;
    static final int SPOKEN = 20 * 60 * 3;
    /** In a player's own data while their powers are held off. */
    private static final String HELD = "HexPieceDuo";
    private static final String DAY = "DuoDay";

    /** The partner on their way over. */
    private record Asked(UUID partner, int ship, String socket, long since) {
    }

    /** One scene. */
    private static final class Scene {
        final UUID player;
        final UUID partner;
        final int npc;
        final int ship;
        final DuoGame game;
        final float x;
        final float y;
        final float z;
        final float yaw;
        final long began;
        long told;
        long spoke;

        Scene(ServerPlayer player, Mob npc, FleetShip ship, DuoGame game, double[] at, float yaw, long now) {
            this.player = player.m_20148_();
            this.partner = npc.m_20148_();
            this.npc = npc.m_19879_();
            this.ship = ship.m_19879_();
            this.game = game;
            this.x = (float) at[0];
            this.y = (float) at[1];
            this.z = (float) at[2];
            this.yaw = yaw;
            this.began = now;
            this.spoke = now;
        }
    }

    private static final Map<UUID, Asked> ASKED = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Scene> SCENES = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Scene> PARTNERS = WorldMemory.of(new HashMap<>());
    private static final Set<UUID> BUSY = WorldMemory.of(ConcurrentHashMap.newKeySet());
    /** Whom each player was last told is near (an entity's id), and when a partner last spoke of something of their own. */
    private static final Map<UUID, Integer> NEAR = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> SPOKE = WorldMemory.times(new HashMap<>());

    private DuoServer() {
    }

    /** Whether {@code player} is in the middle of one: none of their powers' keys is heard. */
    public static boolean busy(Player player) {
        return player != null && BUSY.contains(player.m_20148_());
    }

    /** Whether {@code npc} is: nothing else moves it. */
    public static boolean with(LivingEntity npc) {
        return !PARTNERS.isEmpty() && PARTNERS.containsKey(npc.m_20148_());
    }

    // ------------------------------------------------------------------------------------------------------ asked over

    /** {@code player}'s word (C2SDuo). */
    public static void hear(ServerPlayer player, int what, int value, String socket) {
        if (!(player.m_9236_() instanceof ServerLevel level) || !player.m_6084_() || player.m_5833_()) {
            return;
        }
        if (what == C2SDuo.ASK) {
            if (level.m_6815_(value) instanceof FleetShip ship) {
                ask(player, level, ship, socket);
            }
            return;
        }
        Scene s = SCENES.get(player.m_20148_());
        if (s == null || !(level.m_6815_(s.npc) instanceof Mob npc)) {
            return;
        }
        switch (what) {
            case C2SDuo.PRESS -> s.game.press(DuoMove.byOrdinal(value));
            case C2SDuo.LET -> s.game.let(DuoMove.byOrdinal(value));
            case C2SDuo.LEAVE -> {
                if (s.game.gone() < 0) {
                    s.game.leave();
                    say(s, player, npc, "left", level.m_46467_());
                }
            }
            default -> {
                return;
            }
        }
        tell(s, player, level.m_46467_());
    }

    private static void ask(ServerPlayer player, ServerLevel level, FleetShip ship, String socket) {
        String id = ship.furniture.get(socket);
        if (id == null || Duo.with(id) == null || ship.natural || busy(player) || !FurnitureServer.near(player, ship, socket, id) || Decks.aboard(player) != ship) {
            return;
        }
        long now = level.m_46467_();
        Mob npc = Hearts.partner(player, HEARS);
        if (npc == null || Decks.aboard(npc) != ship) {
            DecorServer.say(player, "They're not close enough to share this");
            return;
        }
        if (!willing(player, npc, ship, now)) {
            Bubbles.say(npc, line(npc, player, "notnow"));
            return;
        }
        ASKED.put(player.m_20148_(), new Asked(npc.m_20148_(), ship.m_19879_(), socket, now));
        if (npc.m_20280_(player) > COME * COME) {
            Decks.called(ship, npc, player.m_20185_(), player.m_20186_(), player.m_20189_(), level);
            Bubbles.say(npc, line(npc, player, "coming"));
        }
    }

    /** Whether nothing keeps either of them. */
    private static boolean willing(ServerPlayer player, Mob npc, FleetShip ship, long now) {
        return npc.m_6084_() && !npc.m_5803_() && FamilyServer.stage(player, npc) >= FamilyServer.PARTNER && !with(npc) && !busy(player)
            && !DanceServer.dancing(player) && !DanceServer.dances(npc) && !StareServer.staring(player) && !StareServer.stares(npc) && !CosyServer.lies(npc)
            && !CarryServer.carrying(player) && !CarryServer.taken(player) && !CarryServer.carried(npc) && !RomanceActs.held(player) && !RomanceActs.holds(npc)
            && npc.f_20916_ <= 0 && player.f_20916_ <= 0 && !(npc instanceof SeaFighter fighter && fighter.fighting()) && !Transformed.zoan(player) && !player.m_20159_()
            && !(ship.threatened() || ship.hitAt != Long.MIN_VALUE && now - ship.hitAt < com.hexhaki.piece.family.ShipLife.CALM_AFTER);
    }

    /** The partner on their way: here, or given up on. */
    private static void waits(ServerPlayer player, ServerLevel level, Asked a) {
        long now = level.m_46467_();
        FleetShip ship = level.m_6815_(a.ship) instanceof FleetShip s && s.m_6084_() ? s : null;
        Mob npc = level.m_8791_(a.partner) instanceof Mob mob ? mob : null;
        double[] w = ship == null ? null : ship.pieceWorld(a.socket);
        if (w == null || npc == null || Decks.aboard(player) != ship || Decks.aboard(npc) != ship || !willing(player, npc, ship, now)
            || Math.hypot(w[0] - player.m_20185_(), w[2] - player.m_20189_()) > STAYS) {
            ASKED.remove(player.m_20148_());
            return;
        }
        double off = Math.hypot(npc.m_20185_() - player.m_20185_(), npc.m_20189_() - player.m_20189_());
        boolean even = Math.abs(npc.m_20186_() - player.m_20186_()) < 0.8;
        if (off <= COME && even || now - a.since > WAITS) {
            ASKED.remove(player.m_20148_());
            if (off <= COME * 2.0 && even) {
                begin(player, level, npc, ship, a.socket, w, now);
            } else {
                Bubbles.say(npc, line(npc, player, "notnow"));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ begun, and over

    private static void begin(ServerPlayer player, ServerLevel level, Mob npc, FleetShip ship, String socket, double[] w, long now) {
        String id = ship.furniture.get(socket);
        Duo scene = Duo.of(id);
        if (scene == null) {
            // another thing for two that has a game of its own
            Decor what = Decor.of(id);
            Hearts.glance(npc, player);
            String word = what == Decor.MUSIC ? DanceServer.start(player, npc) : what == Decor.SANDGLASS ? StareServer.start(player, npc)
                : what == Decor.SEXTANT ? StarServer.start(player, npc) : null;
            if (word != null) {
                Bubbles.say(npc, line(npc, player, "noroom".equals(word) ? "noroom" : "notnow"));
            }
            return;
        }
        DeckNav nav = DeckNav.of(ship.type);
        double floor = player.m_20186_();
        double[] l = new double[3];
        double[] off = DuoScene.partner(scene);
        DuoSpot spot = nav == null ? null : DuoSpot.find(scene, w[0], w[2], player.m_20185_(), player.m_20189_(), player.m_146908_(), npc.m_20185_(), npc.m_20189_(), off,
            new DuoSpot.Floor() {
                @Override
                public boolean at(double x, double z) {
                    return stands(ship, nav, x, floor, z, l);
                }

                @Override
                public boolean sees(double x, double z) {
                    return seen(ship, x, floor + 1.35, z, w);
                }
            });
        if (spot == null) {
            Bubbles.say(npc, line(npc, player, "noroom"));
            return;
        }
        FleetServer.rises(npc, ship);
        npc.m_8127_();
        Bedtime.ends(npc);
        RomanceActs.end(npc, player, now);
        DuoGame game = new DuoGame(scene, npc.m_20148_().hashCode() ^ (int) now * 31, spot.side);
        game.high = Math.max(0.70, Math.min(1.40, w[1] + 0.10 - floor));
        double[] at = new double[3];
        ship.frame.toLocal(spot.x, floor, spot.z, at);
        Scene s = new Scene(player, npc, ship, game, at, (float) Math.IEEEremainder(spot.yaw - ship.yawDegrees(), 360.0), now);
        SCENES.put(s.player, s);
        PARTNERS.put(s.partner, s);
        BUSY.add(s.player);
        if (!Powers.off(player)) {
            player.getPersistentData().m_128379_(HELD, true);
            Powers.set(player, true);
        }
        RomanceActs.gesture(npc, Gesture.CARRIED, now); // (with the player: nobody pushes them)
        tell(s, player, now);
        player.m_8127_();
        player.m_6021_(spot.x, floor + 0.005, spot.z); // (told first: the client knows where they come from)
        player.f_19789_ = 0.0F;
        say(s, player, npc, DuoLines.word(scene), now);
        LongingServer.teach(player, "duo", "Tap a key for a moment together, or hold it to stay in it. A golden key is what they wish for.");
    }

    /** Whether there is her floor to stand on at (x, y, z) in the world. */
    private static boolean stands(FleetShip ship, DeckNav nav, double x, double y, double z, double[] l) {
        ship.frame.toLocal(x, y, z, l);
        int node = nav.nearest(l[0], l[1], l[2], 0.3);
        return node >= 0 && Math.hypot(nav.nx[node] - l[0], nav.nz[node] - l[2]) < 0.24 && Math.abs(nav.ny[node] - l[1]) < 0.2;
    }

    /** Whether nothing of hers is between (x, y, z) and what is at {@code w} (the piece's own end of the way, against its wall, does not count). */
    private static boolean seen(FleetShip ship, double x, double y, double z, double[] w) {
        double[] a = new double[3];
        double[] b = new double[3];
        ship.frame.toLocal(x, y, z, a);
        ship.frame.toLocal(w[0], w[1] + 0.12, w[2], b);
        double met = ship.met().wallMet(a[0], a[1], a[2], b[0], b[1], b[2], 0.02);
        return met < 0.0 || met > 0.7;
    }

    private static void end(Scene s, ServerPlayer player, Mob npc, FleetShip ship) {
        SCENES.remove(s.player, s);
        PARTNERS.remove(s.partner, s);
        BUSY.remove(s.player);
        if (npc != null) {
            RomanceActs.gesture(npc, Gesture.NONE, npc.m_9236_().m_46467_());
            if (ship != null) {
                sets(s, player, npc, ship);
            } else if (player != null) {
                CarryServer.place(player, npc);
            }
        }
        if (player != null) {
            PieceNetwork.around(player, S2CDuo.over(player.m_19879_(), s.npc));
            free(player);
        }
    }

    /** The partner on their own feet where they stand in the scene; off a rug the player as well, on their own side of it. */
    private static void sets(Scene s, ServerPlayer player, Mob npc, FleetShip ship) {
        double[] w = new double[3];
        ship.frame.toWorld(s.x, s.y, s.z, w);
        double yaw = s.yaw + ship.yawDegrees();
        double[] off = DuoScene.partner(s.game.scene);
        double[] at = new DuoSpot(w[0], w[2], yaw, s.game.side).partner(off);
        npc.m_6034_(at[0], w[1], at[1]);
        float faces = (float) (s.game.scene.stance == Duo.Stance.FACE ? yaw + 180.0 : yaw);
        npc.m_146922_(faces);
        npc.f_20883_ = faces;
        npc.m_5616_(faces);
        npc.m_20334_(0.0, 0.0, 0.0);
        npc.f_19789_ = 0.0F;
        if (s.game.scene.stance == Duo.Stance.SEATED && player != null && player.m_6084_() && Decks.aboard(player) == ship) {
            player.m_6021_(2.0 * w[0] - at[0], w[1] + 0.005, 2.0 * w[2] - at[1]);
        }
    }

    /** The powers it held off given back. */
    private static void free(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (data.m_128471_(HELD)) {
            data.m_128473_(HELD);
            Powers.set(player, false);
        }
    }

    // ------------------------------------------------------------------------------------------------------ as it goes on

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (player.f_19797_ % LOOKS == 0) {
            near(player, level);
        }
        Asked a = ASKED.get(player.m_20148_());
        if (a != null) {
            waits(player, level, a);
        }
        Scene s = SCENES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        Mob npc = level.m_6815_(s.npc) instanceof Mob body && body.m_20148_().equals(s.partner) ? body : null;
        FleetShip ship = level.m_6815_(s.ship) instanceof FleetShip there && there.m_6084_() ? there : null;
        double[] w = new double[3];
        if (ship != null) {
            ship.frame.toWorld(s.x, s.y, s.z, w);
        }
        long now = level.m_46467_();
        if (npc == null || ship == null || !npc.m_6084_() || !player.m_6084_() || CarryServer.taken(player) || npc.f_20916_ > 0 || player.f_20916_ > 0
            || Decks.aboard(player) != ship || Math.hypot(w[0] - player.m_20185_(), w[2] - player.m_20189_()) > STRAYS) {
            end(s, player, npc, ship);
            return;
        }
        npc.m_21573_().m_26573_();
        npc.m_6034_(player.m_20185_(), player.m_20186_(), player.m_20189_());
        npc.m_20334_(0.0, 0.0, 0.0);
        npc.f_19789_ = 0.0F;
        if ((now - s.began) % (Gesture.CARRIED.ticks / 2) == Gesture.CARRIED.ticks / 2 - 1) {
            RomanceActs.gesture(npc, Gesture.CARRIED, now); // (it never runs out)
        }
        s.game.tick();
        if (came(s, player, npc, ship, now)) {
            return;
        }
        if (now - s.told >= KEYFRAME) {
            tell(s, player, now);
        }
    }

    /** What has come of it: a word, a little more trust; true if it is over. */
    private static boolean came(Scene s, ServerPlayer player, Mob npc, FleetShip ship, long now) {
        boolean any = false;
        for (DuoGame.Event what : s.game.events()) {
            any = true;
            switch (what) {
                case WARMED -> {
                    LongingServer.eases(player, npc, Longing.TALKED / 3);
                    if (now - s.spoke > QUIET && s.game.move() != DuoMove.NONE) {
                        say(s, player, npc, DuoLines.word(s.game.move()), now);
                    }
                }
                case GRANTED -> {
                    LoveTunes.play(npc, LoveSounds.Tune.GRANTED);
                    LongingServer.eases(player, npc, Longing.TALKED);
                    say(s, player, npc, "granted", now);
                }
                case FULL -> {
                    LoveTunes.play(npc, LoveSounds.Tune.FULL);
                    LongingServer.eases(player, npc, Longing.EVENING / 3);
                    say(s, player, npc, "full", now);
                    CompoundTag mine = FamilyServer.family(player);
                    long day = SeaTalkServer.day(player);
                    if (!mine.m_128441_(DAY) || mine.m_128454_(DAY) != day) {
                        mine.m_128356_(DAY, day);
                        Hearts.regard(player, npc, REGARD);
                    }
                }
                case OVER -> {
                    end(s, player, npc, ship);
                    return true;
                }
                default -> {
                }
            }
        }
        if (any) {
            tell(s, player, now);
        }
        return false;
    }

    static String line(LivingEntity npc, ServerPlayer player, String word) {
        return DuoLines.get().pick(word, RomanceActs.temper(npc).name(), npc.m_217043_().m_188503_(1 << 20), player.m_36316_().getName(), 0);
    }

    private static void say(Scene s, ServerPlayer player, LivingEntity npc, String word, long now) {
        s.spoke = now;
        PieceNetwork.sendTo(player, new S2CDuoWord(S2CDuoWord.SAID, line(npc, player, word)));
    }

    private static void tell(Scene s, ServerPlayer player, long now) {
        s.told = now;
        DuoGame g = s.game;
        PieceNetwork.around(player, new S2CDuo(player.m_19879_(), s.npc, true, g.scene.ordinal(), s.ship, s.x, s.y, s.z, s.yaw, (float) g.high, g.side, g.seed, g.since(), g.gone(),
            g.move().ordinal(), g.age(), g.end(), g.flags(), (float) g.warmth(), g.wish().ordinal(), g.waited()));
    }

    // ------------------------------------------------------------------------------------------------------ who is near, and at things of their own

    /** The player told whether their partner is near enough aboard to do something together with (the prompt under the crosshair). */
    private static void near(ServerPlayer player, ServerLevel level) {
        FleetShip ship = Decks.aboard(player);
        Mob npc = ship == null || ship.natural || busy(player) ? null : Hearts.partner(player, HEARS);
        int id = npc != null && Decks.aboard(npc) == ship && willing(player, npc, ship, level.m_46467_()) ? npc.m_19879_() : -1;
        Integer was = NEAR.put(player.m_20148_(), id);
        if (was == null ? id >= 0 : was != id) {
            PieceNetwork.sendTo(player, new S2CDuoWord(id, ""));
        }
    }

    /** {@code npc} begins something of their own at a decoration (fleet/DeckHome): now and then they speak of it to the player whose partner they are. */
    public static void own(Mob npc, Solo what, ServerLevel level) {
        for (ServerPlayer player : level.m_6907_()) {
            if (player.m_6084_() && player.m_20280_(npc) < 81.0 && FamilyServer.stage(player, npc) >= FamilyServer.PARTNER) {
                long now = level.m_46467_();
                Long last = SPOKE.get(npc.m_20148_());
                if ((last == null || now - last > SPOKEN || now < last || what == Solo.OFFER) && (what == Solo.OFFER || npc.m_217043_().m_188503_(SPEAKS) == 0)) {
                    SPOKE.put(npc.m_20148_(), now);
                    NpcBarks.quiet(npc);
                    Bubbles.say(npc, line(npc, player, DuoLines.word(what)));
                }
                return;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the world's comings and goings

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void left(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            stops(player);
            ASKED.remove(player.m_20148_());
            NEAR.remove(player.m_20148_());
        }
    }

    @SubscribeEvent
    public static void came(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            free(player);
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        for (Scene s : new ArrayList<>(SCENES.values())) {
            ServerPlayer player = event.getServer().m_6846_().m_11259_(s.player);
            if (player != null) {
                stops(player);
            }
        }
        SCENES.clear();
        PARTNERS.clear();
        BUSY.clear();
        ASKED.clear();
    }

    private static void stops(ServerPlayer player) {
        Scene s = SCENES.get(player.m_20148_());
        if (s != null) {
            end(s, player, player.m_9236_().m_6815_(s.npc) instanceof Mob mob ? mob : null, player.m_9236_().m_6815_(s.ship) instanceof FleetShip ship ? ship : null);
        }
    }
}
