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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.FleetSounds;
import com.hexhaki.piece.fleet.SeaShips;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.landing.BlockadeRules;
import com.hexhaki.piece.landing.LandingRules;
import com.hexhaki.piece.landing.Shelling;
import com.hexhaki.piece.mind.Fright;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.wanted.WantedRules;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The warships that close round an island too hot for a player (the rules: landing/BlockadeRules). They come up out at sea off the shore
 * where the player is, sail to and fro along it, and follow the player round the island; whoever it is hot for and puts to sea, in a ship
 * of any kind, in a boat, swimming or over the water, is hailed and then fired on by the gunners at the guns. From the fourth level on the
 * ships in reach, the one that landed her Marines too, shell the place where the player was last seen: the alarm bell first, the town
 * running for its houses, then the shells, each nearer than the last, and none while a Marine stands near the place.
 *
 * <p>Two ships at most for a player, each there only while the player is near the shore; the search for a place for her is paid for out of
 * the budget all thinking shares ({@link MindBudget}). Nothing of it is saved.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BlockadeServer {
    /** What lies round an island for one player. */
    private static final class Ring {
        final long island;
        final List<FleetShip> ships = new ArrayList<>();
        long next;
        int tries;
        Shelling shelling;
        long rang;
        int strokes;
        long nextShelling;
        List<FleetShip> guns = List.of();
        int afloat;

        Ring(long island, long now) {
            this.island = island;
            this.next = now + BlockadeRules.SENDS_EVERY;
            this.nextShelling = now + BlockadeRules.SENDS_EVERY * 3L;
        }
    }

    private static final Map<UUID, Ring> RINGS = WorldMemory.of(new HashMap<>());

    private BlockadeServer() {
    }

    /** What {@code player}'s gauge shows of them (landing/LandingRules.RINGED, SHELLED). */
    static int shown(ServerPlayer player) {
        Ring ring = RINGS.get(player.m_20148_());
        return ring == null ? 0 : (ring.ships.isEmpty() ? 0 : LandingRules.RINGED) + (ring.shelling == null ? 0 : LandingRules.SHELLED);
    }

    /** The island of {@code player} is as hot as {@code heat}: the ships close in once it is hot enough. */
    static void consider(ServerPlayer player, long island, int heat, long now) {
        Ring ring = RINGS.get(player.m_20148_());
        if (BlockadeRules.ships(WantedRules.level(heat)) == 0 || ring != null && ring.island == island) {
            return;
        }
        if (ring != null) {
            lift(ring); // they are on another island now
        }
        RINGS.put(player.m_20148_(), new Ring(island, now));
    }

    /** {@code /hp shell}: the place where they were last seen shelled now: what keeps the guns from it, or "". */
    static String order(ServerPlayer player) {
        Ring ring = RINGS.get(player.m_20148_());
        if (!(player.m_9236_() instanceof ServerLevel level) || ring == null) {
            return "No warship lies off this shore: the island is not hot enough (/hp heat 90).";
        }
        ring.nextShelling = 0L;
        return begins(level, player, ring, BlockadeRules.SHELLS_FROM, level.m_46467_()) ? "" : "No gun of theirs reaches where you were last seen.";
    }

    @SubscribeEvent
    public static void blockadeTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || RINGS.isEmpty() || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        for (Map.Entry<UUID, Ring> entry : new ArrayList<>(RINGS.entrySet())) {
            Ring ring = entry.getValue();
            if (ring.shelling != null && ring.strokes < BlockadeRules.STROKES && now >= ring.rang) {
                ring.rang = now + BlockadeRules.STROKE_EVERY;
                ring.strokes++;
                for (FleetShip s : ring.guns) {
                    FleetSounds.alarm(level, s.frame.x, s.frame.y + s.type.deckY + 2.0, s.frame.z);
                }
            }
            if (now % 10L != 0L) {
                continue;
            }
            ServerPlayer player = level.m_46003_(entry.getKey()) instanceof ServerPlayer p && p.m_6084_() ? p : null;
            int heat = player == null ? 0 : WantedServer.heat(player, ring.island);
            int want = !level.m_46469_().m_46207_(GameRules.f_46134_) ? 0 : BlockadeRules.ships(WantedRules.level(heat));
            if (want == 0) {
                lift(ring);
                RINGS.remove(entry.getKey());
                continue;
            }
            tick(level, player, ring, WantedRules.level(heat), want, now);
        }
    }

    private static void lift(Ring ring) {
        for (FleetShip s : ring.ships) {
            if (!s.m_213877_()) {
                s.lift();
            }
        }
        over(ring, 0L);
    }

    private static void over(Ring ring, long next) {
        for (FleetShip s : ring.guns) {
            s.shelling(null);
        }
        ring.guns = List.of();
        ring.shelling = null;
        ring.nextShelling = next;
    }

    private static void tick(ServerLevel level, ServerPlayer player, Ring ring, int heat, int want, long now) {
        for (FleetShip s : new ArrayList<>(ring.ships)) {
            if (s.m_213877_() || !s.solid()) {
                ring.ships.remove(s);
                // sunk, or her crew dead: the way is open a while; only left behind: another comes up where they are now
                ring.next = Math.max(ring.next, now + (s.sinkTicks == 0 ? BlockadeRules.SENDS_EVERY : BlockadeRules.AGAIN));
            }
        }
        FleetShip aboard = Decks.aboard(player);
        // at sea: under way on a ship, or afloat, swimming or in the air over deep water a while
        ring.afloat = aboard == null && (player.m_20159_() || !player.m_20096_()) && SeaShipsServer.atSea(level, player.m_20185_(), player.m_20189_())
            ? ring.afloat + 1 : 0;
        boolean away = aboard != null ? Activity.under(aboard) : ring.afloat >= BlockadeRules.AFLOAT;
        boolean hunted = WantedServer.hunted(player);
        for (int i = 0; i < ring.ships.size(); i++) {
            FleetShip s = ring.ships.get(i);
            double d = Math.hypot(player.m_20185_() - s.frame.x, player.m_20189_() - s.frame.z);
            boolean sighted = away && hunted && aboard != s && d < BlockadeRules.sight(!level.m_46461_(), s.sights());
            if (s.quarry(sighted && aboard == null ? player : null, sighted)) {
                Mob hand = s.hand(level);
                FleetSounds.alarm(level, s.frame.x, s.frame.y + s.type.deckY + 2.0, s.frame.z);
                if (hand != null) {
                    Minds.voice(hand, "heave", 1.0, now);
                }
            }
            if (sighted) {
                WantedServer.watched(player, ring.island, now);
            } else if ((now / 10L + i * 5L) % 12L == 0L && Minds.take(MindBudget.Cost.PLACE, now)) {
                double[] at = lies(level, s.type, player, ring, i, want);
                if (at != null) {
                    s.beat(at[0], at[1], at[2], at[3]);
                }
            }
        }
        if (hunted && ring.ships.size() < want && now >= ring.next && Activity.active(player)
            && SeaShipsServer.warships(level, player) < WantedRules.warships(heat) && Minds.take(MindBudget.Cost.PLACE, now)) {
            ring.next = now + BlockadeRules.SENDS_EVERY / 2;
            sends(level, player, ring, heat, want);
        }
        if (ring.shelling != null) {
            shells(level, player, ring, heat, now);
        } else if (hunted && heat >= BlockadeRules.SHELLS_FROM && now >= ring.nextShelling && !away) {
            ring.nextShelling = now + BlockadeRules.SENDS_EVERY;
            begins(level, player, ring, heat, now);
        }
    }

    /** One more ship, out at sea off where the player is, out of their sight if there is such a place. */
    private static void sends(ServerLevel level, ServerPlayer player, Ring ring, int heat, int want) {
        int i = ring.ships.size();
        String hull = SeaShipsServer.hull(false, BlockadeRules.tier(heat, i));
        ShipType bare = hull == null ? null : ShipTypes.get(hull);
        double[] at = bare == null ? null : lies(level, bare, player, ring, i, want);
        if (at == null) {
            return; // no sea near them
        }
        double x = (at[0] + at[2]) * 0.5;
        double z = (at[1] + at[3]) * 0.5;
        if (!Arrivals.unseen(level, x, z, SeaShips.NEAR) && (ring.tries++ < 4 || SeaShipsServer.seen(level, x, z))) {
            return; // (looked at: she waits for them to look away, not for ever)
        }
        double y = SeaShipsServer.surface(level, x, z);
        FleetShip s = Double.isNaN(y) ? null : SeaShipsServer.launch(level, hull, x, y, z, BlockadeRules.course(at[0], at[1], at[2], at[3]), false,
            SeaShips.HUNTING, level.m_213780_());
        if (s != null) {
            s.beat(at[0], at[1], at[2], at[3]);
            ring.ships.add(s);
            ring.tries = 0;
            SeaShipsServer.makeRoom(level, x, z);
        }
    }

    /**
     * The two ends (x, z, x, z) of the {@code i}th ship's beat: out from the player, away from the island's middle, past the first water wide
     * and deep enough for her, along the shore either way; null where no such water lies within reach.
     */
    private static double[] lies(ServerLevel level, ShipType type, ServerPlayer player, Ring ring, int i, int want) {
        double[] shape = WantedServer.shape(level, ring.island);
        double cx = shape == null ? player.m_20185_() : shape[0];
        double cz = shape == null ? player.m_20189_() : shape[1];
        double out = Math.atan2(player.m_20189_() - cz, player.m_20185_() - cx) + Math.toRadians(BlockadeRules.aside(i, want));
        double ux = Math.cos(out);
        double uz = Math.sin(out);
        for (double d = BlockadeRules.LEAST; d <= BlockadeRules.MOST; d += 8.0) {
            double x = player.m_20185_() + ux * d;
            double z = player.m_20189_() + uz * d;
            if (SeaShipsServer.depth(level, x, z) < SeaShips.DEPTH || !SeaShipsServer.open(level, type, x, z)) {
                continue;
            }
            double far = SeaShipsServer.open(level, type, x + ux * BlockadeRules.OFF, z + uz * BlockadeRules.OFF) ? BlockadeRules.OFF : 0.0;
            x += ux * far;
            z += uz * far;
            double[] ends = new double[4];
            for (int e = 0; e < 2; e++) {
                double side = e == 0 ? -1.0 : 1.0;
                double reach = 0.0;
                while (reach < BlockadeRules.BEAT && SeaShipsServer.depth(level, x - uz * side * (reach + 10.0), z + ux * side * (reach + 10.0)) >= SeaShips.DEPTH) {
                    reach += 10.0;
                }
                ends[e * 2] = x - uz * side * reach;
                ends[e * 2 + 1] = z + ux * side * reach;
            }
            return ends;
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------------ the shelling

    /** The ships whose guns reach the place where the player was last seen beat to quarters and ring their bells; false: none reaches it. */
    private static boolean begins(ServerLevel level, ServerPlayer player, Ring ring, int heat, long now) {
        double[] seen = WantedServer.seenAt(player, ring.island);
        if (seen == null || ring.shelling != null) {
            return false;
        }
        List<FleetShip> guns = new ArrayList<>();
        List<FleetShip> all = new ArrayList<>(ring.ships);
        FleetShip landed = LandingServer.lying(player);
        if (landed != null) {
            all.add(landed);
        }
        for (FleetShip s : all) {
            if (s.mustered && BlockadeRules.reaches(Math.hypot(s.frame.x - seen[0], s.frame.z - seen[1])) && s.turns(seen[0], seen[1])) {
                guns.add(s);
            }
        }
        if (guns.isEmpty()) {
            return false;
        }
        int y = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(seen[0]), (int) Math.floor(seen[1]));
        ring.shelling = new Shelling(seen[0], y, seen[1], BlockadeRules.shells(heat), now);
        ring.shelling.held = held(level, ring.shelling);
        ring.guns = guns;
        ring.strokes = 0;
        ring.rang = now;
        for (FleetShip s : guns) {
            s.shelling(ring.shelling);
        }
        frightens(level, seen[0], y, seen[1], guns.get(0).hand(level), Fright.BLOWS, now);
        LandingServer.warns(player, now);
        return true;
    }

    private static void shells(ServerLevel level, ServerPlayer player, Ring ring, int heat, long now) {
        Shelling s = ring.shelling;
        ring.guns.stream().filter(g -> !g.m_213877_() && g.solid()).findAny().ifPresentOrElse(g -> {
        }, () -> over(ring, now + BlockadeRules.every(heat)));
        if (ring.shelling == null) {
            return;
        }
        if (s.over(now)) {
            over(ring, now + (s.fired() == 0 ? BlockadeRules.SENDS_EVERY * 3L : BlockadeRules.every(heat)));
            return;
        }
        double[] seen = WantedServer.seenAt(player, ring.island);
        if (seen != null && Math.hypot(seen[0] - s.x, seen[1] - s.z) < BlockadeRules.FRIGHTENS) {
            s.x = seen[0]; // seen again meanwhile: the guns follow
            s.z = seen[1];
        }
        s.held = held(level, s);
    }

    /** Whether one of their own stands too near the place. */
    private static boolean held(ServerLevel level, Shelling s) {
        double r = BlockadeRules.SPARES;
        return !level.m_6443_(SeaFighter.class, new AABB(s.x - r, s.y - 12.0, s.z - r, s.x + r, s.y + 16.0, s.z + r), f -> f.m_6084_()
            && f.faction() == Faction.MARINE && f.leader().isEmpty()).isEmpty();
    }

    /** The town about (x, z) hears it and runs for its houses, from {@code by}. */
    static void frightens(ServerLevel level, double x, double y, double z, Mob by, int how, long now) {
        if (by == null) {
            return;
        }
        double r = BlockadeRules.FRIGHTENS;
        double[] at = {x, y, z};
        for (PathfinderMob body : level.m_6443_(PathfinderMob.class, new AABB(x - r, y - 12.0, z - r, x + r, y + 16.0, z + r), b -> b.m_6084_()
            && Minds.fear(b) != null)) {
            Minds.fear(body).hear(by, how, at, false, now + 2 + body.m_217043_().m_188503_(18));
        }
    }

    /** A shell comes down at (x, y, z), thrown from {@code ship}: whoever of the town is out of doors near it runs, if they do not already. */
    public static void lands(ServerLevel level, double x, double y, double z, FleetShip ship) {
        frightens(level, x, y, z, ship == null ? null : ship.hand(level), Fright.BLOWS, level.m_46467_());
    }

    /** Whether {@code other}, whoever's she is, is under way with somebody aboard whom the island is hot for. */
    static boolean carries(FleetShip other) {
        if (!Activity.under(other) || !(other.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        for (ServerPlayer p : level.m_6907_()) {
            if (WantedServer.hunted(p) && Decks.aboard(p) == other) {
                return true;
            }
        }
        return false;
    }
}
