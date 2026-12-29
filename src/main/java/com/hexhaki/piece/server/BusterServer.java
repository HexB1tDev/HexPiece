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

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.buster.BusterRules;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.FleetShot;
import com.hexhaki.piece.fleet.FleetSounds;
import com.hexhaki.piece.fleet.SeaShips;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.landing.BlockadeRules;
import com.hexhaki.piece.landing.Shelling;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAlert;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.LegendBoss;
import com.hexhaki.piece.npc.SeaBeast;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.Warlord;
import com.hexhaki.piece.ui.AlertView;
import com.hexhaki.piece.wanted.WantedRules;
import com.hexhaki.piece.world.IslandField;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A Buster Call (buster/BusterRules): the siren over the island it was called on, the two Marine warships that come up off its shore and fire
 * their own guns over the horizon, the shells that come down round everyone on the island, and the ships' leaving. Whoever boards the ships or
 * sinks them ends it. No shell breaks a block; it spares every player's family, crew, tame and farm animals, children, and the warlords and
 * the beasts, whom nobody beats this way.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BusterServer {
    /** The water where a ship is to lie, kept loaded while she does. */
    private static final TicketType<Integer> SEA = TicketType.m_9465_("hexpiece_buster", Integer::compare, 100);
    private static final int ROOM = 6;

    /** One of the two ships: where along the shore, how far out it has been looked, and she herself once she is there. */
    private static final class Post {
        final double bearing;
        final double side;
        int step;
        FleetShip ship;

        Post(double bearing, double side) {
            this.bearing = bearing;
            this.side = side;
        }

        boolean stands() {
            return this.ship != null && !this.ship.m_213877_() && this.ship.solid();
        }
    }

    private static final class Call {
        final long island;
        final double[] is;
        final UUID by;
        /** Whether players may harm one another here, for when the caller is gone. */
        final boolean pvp;
        final long at;
        final List<Post> posts = new ArrayList<>();
        double owed;
        int turn;
        int shells;

        Call(long island, double[] is, ServerPlayer by, long at) {
            this.island = island;
            this.is = is;
            this.by = by.m_20148_();
            this.pvp = by.m_7099_(by);
            this.at = at;
        }
    }

    private static final List<Call> CALLS = WorldMemory.of(new ArrayList<>());

    private BusterServer() {
    }

    // ------------------------------------------------------------------------------------------------------------------ called

    /** Whether {@code p} can call one down where they stand (told why not). */
    private static boolean may(ServerPlayer p) {
        String no = refused(p);
        if (no != null) {
            Say.hint(p, Say.Look.EVENT, no);
        }
        return no == null;
    }

    private static String refused(ServerPlayer p) {
        if (!(p.m_9236_() instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return "Nobody answers here.";
        }
        long island = WantedRules.island(p.m_20185_(), p.m_20189_());
        if (!on(WantedServer.shape(level, island), p.m_20185_(), p.m_20189_())) {
            return "There is no island here to call it down on.";
        }
        for (Call c : CALLS) {
            if (c.island == island) {
                return "This island is being shelled already.";
            }
        }
        return null;
    }

    /** Whether (x, z) lies on the island {@code is}, or in the shallows round it. */
    private static boolean on(double[] is, double x, double z) {
        return is != null && Math.hypot(x - is[0], z - is[1]) < IslandField.coast(is, Math.atan2(z - is[1], x - is[0])) + BusterRules.SHORE;
    }

    /** {@code p} has held the button down: false if nobody answered after all. */
    public static boolean call(ServerPlayer p) {
        if (!may(p) || !(p.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        long island = WantedRules.island(p.m_20185_(), p.m_20189_());
        double[] is = WantedServer.shape(level, island);
        Call c = new Call(island, is, p, level.m_46467_());
        double angle = Math.atan2(p.m_20189_() - is[1], p.m_20185_() - is[0]);
        for (int i = 0; i < BusterRules.SHIPS; i++) {
            c.posts.add(new Post(BusterRules.bearing(angle, i, IslandField.coast(is, angle)), i % 2 == 0 ? -1.0 : 1.0));
        }
        CALLS.add(c);
        String name = IslandServer.name(level, island);
        String who = p.m_7755_().getString();
        for (ServerPlayer each : level.m_7654_().m_6846_().m_11314_()) {
            Say.to(each, Say.Look.EVENT, "Buster Call", who + " has called one down on " + name);
        }
        for (ServerPlayer each : level.m_6907_()) {
            if (hears(is, each)) {
                PieceNetwork.sendTo(each, S2CAlert.of(AlertView.Kind.LEGEND, "BUSTER CALL", name, "The guns open in " + BusterRules.OPENS / 20 + " seconds",
                    "Leave the island, or get under a roof"));
            }
        }
        return true;
    }

    private static boolean hears(double[] is, ServerPlayer p) {
        return Math.hypot(p.m_20185_() - is[0], p.m_20189_() - is[1]) < IslandField.coast(is, Math.atan2(p.m_20189_() - is[1], p.m_20185_() - is[0])) + BusterRules.HEARD;
    }

    // ------------------------------------------------------------------------------------------------------------------ its course

    @SubscribeEvent
    public static void busterTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || CALLS.isEmpty() || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        for (Call c : new ArrayList<>(CALLS)) {
            try {
                if (!tick(level, c, now)) {
                    CALLS.remove(c);
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "BusterServer.tick");
                CALLS.remove(c);
            }
        }
    }

    private static boolean tick(ServerLevel level, Call c, long now) {
        long into = now - c.at;
        BusterRules.Phase phase = BusterRules.phase(into);
        if (phase == BusterRules.Phase.OVER || into < 0L) {
            for (Post p : c.posts) {
                if (p.stands()) {
                    fades(level, p.ship);
                }
            }
            return false;
        }
        if (into % 5L == 0L) {
            for (Post p : c.posts) {
                comes(level, c, p, into, phase);
            }
        }
        if (into < BusterRules.CLOSES && into % BusterRules.ALARM_EVERY == 0L) {
            alarm(level, c, now);
        }
        if (phase == BusterRules.Phase.SIREN) {
            if (into % BusterRules.SIREN_EVERY == 0L) {
                siren(level, c);
            }
        } else if (phase == BusterRules.Phase.GUNS) {
            shells(level, c, into - BusterRules.OPENS);
        } else if (into == BusterRules.CLOSES) {
            for (Post p : c.posts) {
                if (p.stands()) {
                    p.ship.lift(); // they stand out to sea
                }
            }
        }
        return true;
    }

    /** The siren over everybody it is meant for, one for those who stand together; the ships' bells with it. */
    private static void siren(ServerLevel level, Call c) {
        List<double[]> all = new ArrayList<>();
        for (ServerPlayer p : level.m_6907_()) {
            if (hears(c.is, p)) {
                all.add(new double[] {p.m_20185_(), p.m_20189_(), p.m_20186_()});
            }
        }
        for (double[] at : BusterRules.places(all)) {
            FleetSounds.siren(level, at[0], Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(at[0]), (int) Math.floor(at[1])) + 14.0, at[1]);
        }
        for (Post p : c.posts) {
            if (p.stands()) {
                FleetSounds.alarm(level, p.ship.frame.x, p.ship.frame.y + p.ship.type.deckY + 2.0, p.ship.frame.z);
            }
        }
    }

    /**
     * Everybody on the island, townsfolk, children, pirates and Marines alike, runs for their life, from the first siren to the last shell, whether the ships are seen or not and
     * wherever on it the players are: asked anew every {@link BusterRules#ALARM_EVERY} ticks, so whoever comes to it later does too. Those
     * beside a player who is theirs keep to them.
     */
    private static void alarm(ServerLevel level, Call c, long now) {
        double r = 0.0;
        for (int i = 0; i < 32; i++) {
            r = Math.max(r, IslandField.coast(c.is, i * Math.PI / 16.0));
        }
        r += BusterRules.SHORE + 8.0;
        AABB box = new AABB(c.is[0] - r, level.m_141937_(), c.is[1] - r, c.is[0] + r, level.m_151558_(), c.is[1] + r);
        double gx = c.is[0] + Math.cos(c.posts.get(0).bearing) * (r + BusterRules.OFF);
        double gz = c.is[1] + Math.sin(c.posts.get(0).bearing) * (r + BusterRules.OFF);
        for (PathfinderMob body : level.m_6443_(PathfinderMob.class, box, b -> b.m_6084_() && (b instanceof SeaFighter || Minds.fear(b) != null) && on(c.is, b.m_20185_(), b.m_20189_()))) {
            long until = c.at + BusterRules.CLOSES + 20L;
            long when = now + 1L + body.m_217043_().m_188503_(BusterRules.TAKES_IN);
            if (Bonds.beside(body, level)) {
                Minds.voice(body, "buster", 0.25, now);
            } else if (body instanceof SeaFighter fighter) {
                fighter.doom(until, when);
            } else {
                Minds.fear(body).dooms(gx, gz, until, when);
            }
        }
    }

    /** Where the players on the island are (x, z). */
    private static List<double[]> people(ServerLevel level, Call c) {
        List<double[]> out = new ArrayList<>();
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_6084_() && !p.m_5833_() && on(c.is, p.m_20185_(), p.m_20189_())) {
                out.add(new double[] {p.m_20185_(), p.m_20189_()});
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------------------------ the ships

    /**
     * The ship of {@code p}, one step on: the sea off her stretch of shore loaded, looked over for room, further out where there is none, and
     * she put on it; once there, kept in the world, and her guns let loose when it is time.
     */
    private static void comes(ServerLevel level, Call c, Post p, long into, BusterRules.Phase phase) {
        if (p.ship != null) {
            if (p.stands()) {
                hold(level, p.ship.frame.x, p.ship.frame.z);
                if (phase == BusterRules.Phase.GUNS && into - 5L < BusterRules.OPENS) {
                    p.ship.shelling(Shelling.beyond(c.is[0], level.m_5736_() + 8.0, c.is[1], level.m_46467_(), BusterRules.FIRES));
                }
            }
            return;
        }
        if (p.step >= BusterRules.STEPS || into >= BusterRules.OPENS + BusterRules.FIRES / 2) {
            return; // no room off this shore: her shells come from beyond the horizon all the same
        }
        String hull = SeaShipsServer.hull(false, BusterRules.TIER);
        ShipType bare = hull == null ? null : ShipTypes.get(hull);
        if (bare == null) {
            return;
        }
        double ux = Math.cos(p.bearing);
        double uz = Math.sin(p.bearing);
        double out = IslandField.coast(c.is, p.bearing) + BusterRules.OFF + p.step * BusterRules.STEP;
        double x = c.is[0] + ux * out;
        double z = c.is[1] + uz * out;
        hold(level, x, z);
        if (!loaded(level, x, z)) {
            return; // the sea there is still being made
        }
        if (SeaShipsServer.depth(level, x, z) < SeaShips.DEPTH || !SeaShipsServer.open(level, bare, x, z)) {
            p.step++;
            return;
        }
        // she comes up along the shore from the far side of her place and heaves to there, her broadside on the island
        double sx = -uz * p.side;
        double sz = ux * p.side;
        double run = 0.0;
        while (run < BusterRules.RUN && SeaShipsServer.open(level, bare, x + sx * (run + 12.0), z + sz * (run + 12.0))) {
            run += 12.0;
        }
        double ax = x + sx * run;
        double az = z + sz * run;
        double y = SeaShipsServer.surface(level, ax, az);
        FleetShip s = Double.isNaN(y) ? null : SeaShipsServer.launch(level, hull, ax, y, az, run > 0.0 ? BlockadeRules.course(ax, az, x, z) : BlockadeRules.course(x, z, x + sx, z + sz), false,
            SeaShips.HUNTING, level.m_213780_());
        if (s == null) {
            p.step++;
            return;
        }
        s.called = true;
        s.crewWanted = BusterRules.CREW;
        s.crewAll = BusterRules.CREW;
        s.beat(ax, az, x, z);
        p.ship = s;
        if (phase == BusterRules.Phase.GUNS) {
            s.shelling(Shelling.beyond(c.is[0], level.m_5736_() + 8.0, c.is[1], level.m_46467_(), (int) (BusterRules.CLOSES - into)));
        }
    }

    private static void hold(ServerLevel level, double x, double z) {
        level.m_7726_().m_8387_(SEA, new ChunkPos((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4), ROOM, 1);
    }

    /** Whether the world is there within a ship's length and her way round (x, z). */
    private static boolean loaded(ServerLevel level, double x, double z) {
        for (int dx = -64; dx <= 64; dx += 16) {
            for (int dz = -64; dz <= 64; dz += 16) {
                if (!Loaded.at(level, BlockPos.m_274561_(x + dx, level.m_5736_(), z + dz))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** She is gone in her own powder smoke, her crew with her. */
    private static void fades(ServerLevel level, FleetShip s) {
        double r = s.radius();
        level.m_8767_(ParticleTypes.f_123796_, s.frame.x, s.frame.y + s.type.deckY, s.frame.z, 140, r * 0.5, 3.0, r * 0.5, 0.04);
        s.vanish(level);
    }

    // ------------------------------------------------------------------------------------------------------------------ the shells

    /** This tick's share of the shells: as many as there are places to shell and ships to do it, each at the next place in turn. */
    private static void shells(ServerLevel level, Call c, long open) {
        int here = 0;
        int standing = 0;
        FleetShip from = null;
        for (Post p : c.posts) {
            here += p.ship != null ? 1 : 0;
            if (p.stands() && (!p.ship.mustered || p.ship.hand(level) != null)) {
                standing++;
                from = from == null || (c.shells & 1) == 1 ? p.ship : from;
            }
        }
        List<double[]> places = BusterRules.places(people(level, c));
        c.owed += BusterRules.rate(places.size(), here == 0 ? 1.0 : (double) standing / here);
        while (c.owed >= 1.0 && !places.isEmpty()) {
            c.owed -= 1.0;
            c.shells++;
            shell(level, c, places.get(c.turn++ % places.size()), from, open);
        }
    }

    private static void shell(ServerLevel level, Call c, double[] place, FleetShip from, long open) {
        RandomSource r = level.m_213780_();
        double x = 0.0;
        double z = 0.0;
        double y = Double.NaN;
        FleetShip hull = c.shells % BusterRules.AT_SHIPS == 0 ? moored(level, place, r) : null;
        if (hull != null) {
            x = hull.frame.x + (r.m_188500_() - 0.5) * hull.radius() * 0.6;
            z = hull.frame.z + (r.m_188500_() - 0.5) * hull.radius() * 0.6;
            y = hull.frame.y + hull.type.deckY;
        }
        for (int i = 0; i < 4 && Double.isNaN(y); i++) {
            double[] at = BusterRules.falls(r.m_188500_(), r.m_188500_(), open);
            x = place[0] + at[0];
            z = place[1] + at[1];
            if (on(c.is, x, z) && Loaded.at(level, BlockPos.m_274561_(x, level.m_5736_(), z))) {
                y = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
            }
        }
        if (Double.isNaN(y)) {
            return;
        }
        // in from the ship that threw it, or from the open sea
        double dx = (from == null ? c.is[0] + Math.cos(c.posts.get(0).bearing) * 4000.0 : from.frame.x) - x;
        double dz = (from == null ? c.is[1] + Math.sin(c.posts.get(0).bearing) * 4000.0 : from.frame.z) - z;
        double far = Math.max(1.0, Math.hypot(dx, dz));
        double sx = x + dx / far * BusterRules.ACROSS;
        double sz = z + dz / far * BusterRules.ACROSS;
        double sy = y + BusterRules.HIGH;
        double[] v = BusterRules.thrown(x - sx, y - sy, z - sz);
        FleetShot shot = new FleetShot(PieceEntities.FLEET_SHOT.get(), level);
        shot.launch(null, from, sx, sy, sz, v[0], v[1], v[2]);
        shot.called(c.by, c.pvp, x, y, z, BusterRules.FALLS);
        level.m_7967_(shot);
        if (c.shells % 3 == 0 && far > BlockadeRules.FAR) {
            FleetSounds.far(level, place[0] + dx / far * 40.0, y + 10.0, place[1] + dz / far * 40.0); // the guns, over the horizon
        }
    }

    /** A ship lying within the shelling of {@code place}, or null: never one of the two, nor one whose owner is away. */
    private static FleetShip moored(ServerLevel level, double[] place, RandomSource r) {
        List<FleetShip> near = new ArrayList<>();
        for (FleetShip s : Decks.ships(level)) {
            if (!s.called && s.solid() && !s.immortal() && Math.hypot(s.frame.x - place[0], s.frame.z - place[1]) < BusterRules.WIDE + s.radius()) {
                near.add(s);
            }
        }
        return near.isEmpty() ? null : near.get(r.m_188503_(near.size()));
    }

    /** A shell of the call of {@code by} bursts at {@code at}: whoever it may harm and can see within its reach is hurt and thrown off, the nearer the worse. */
    public static void strikes(ServerLevel level, FleetShot shot, UUID by, boolean pvp, Vec3 at) {
        double reach = BusterRules.REACH;
        Vec3 from = at.m_82520_(0.0, 1.2, 0.0); // (a step in the ground hides nobody)
        for (LivingEntity e : level.m_6443_(LivingEntity.class, new net.minecraft.world.phys.AABB(at.f_82479_ - reach, at.f_82480_ - reach, at.f_82481_ - reach,
            at.f_82479_ + reach, at.f_82480_ + reach, at.f_82481_ + reach), b -> b.m_6084_() && harms(level, by, pvp, b))) {
            Vec3 off = e.m_20182_().m_82520_(0.0, e.m_20206_() * 0.5, 0.0).m_82546_(from);
            double away = off.m_82553_();
            if (away >= reach) {
                continue;
            }
            double seen = net.minecraft.world.level.Explosion.m_46064_(from, e);
            double harm = BusterRules.harm(away, seen);
            if (harm > 0.0 && e.m_6469_(e.m_269291_().m_269036_(shot, null), (float) harm)) {
                double push = 1.3 * seen * (1.0 - away / reach) / Math.max(0.6, away);
                e.m_20256_(e.m_20184_().m_82520_(off.f_82479_ * push, 0.25 * seen + Math.max(0.0, off.f_82480_) * push * 0.5, off.f_82481_ * push));
                e.f_19864_ = true;
            }
        }
    }

    /** Whether the burst of a Buster Call's shell harms {@code e}: {@code by} called it, and {@code pvp} says whether players may be harmed if they are gone. */
    public static boolean harms(ServerLevel level, UUID by, boolean pvp, Entity e) {
        if (e instanceof Player p) {
            return p.m_20148_().equals(by) || (level.m_46003_(by) instanceof ServerPlayer caller ? caller.m_7099_(p) : pvp);
        }
        if (!(e instanceof Mob body) || body instanceof Animal || body instanceof Child || body instanceof LegendBoss || body instanceof Warlord || body instanceof SeaBeast
            || ((LivingEntity) body).m_6162_()) {
            return false; // (no picture, stand, boat or thing dropped comes to harm either)
        }
        return !(body instanceof SeaFighter f && !f.leader().isEmpty()) && ShipFamily.homeOf(body).isEmpty() && FamilyServer.partnerOf(body).isEmpty();
    }
}
