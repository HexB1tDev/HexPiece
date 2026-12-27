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

import com.hexhaki.piece.clash.Attack;
import com.hexhaki.piece.clash.ClashHooks;
import com.hexhaki.piece.clash.ClashLedger;
import com.hexhaki.piece.clash.ClashMight;
import com.hexhaki.piece.clash.ClashOutcome;
import com.hexhaki.piece.clash.ClashRules;
import com.hexhaki.piece.clash.ClashStrength;
import com.hexhaki.piece.clash.ClashSweep;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CClash;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 6.2.6 (THE WILL OF BATTLE, stage 5): projectiles and beams meeting, on the same rules as blows ({@link Clashes}). A move that flies
 * something {@link #open opens} a {@link Flight} with its {@link Attack} (only explicitly clashable ones do: nothing meets a heal, a
 * dash or a blast) and, every tick before it hurts anything, {@link #sweep sweeps} the step it takes (a beam: {@link #beam} its line).
 * The step is swept against every other flight near it (a fast projectile never passes through another between two ticks: the
 * shapes are swept through the whole tick, {@link ClashSweep}) and against the strikes of foes' Armament-coated blows and blades coming
 * at it (a coated fist may intercept a clashable projectile). They meet where they actually touch; each pair once ({@link ClashLedger}).
 * <ul>
 *   <li>comparable: both dissipate at the meeting point, one shared clash;</li>
 *   <li>much stronger: it goes on only if its kind may ({@code Attack.penetrates}), with what is left of it ({@link ClashOutcome#remaining});
 *       never met by the same one again, so nothing grows by being processed twice;</li>
 *   <li>two beams that may struggle, close in strength, hold against each other at the meeting point a moment
 *       ({@link ClashOutcome#struggle}, the stronger pressing in), then resolve; no other pair struggles.</li>
 * </ul>
 * The caller acts on the {@link Met} it is given (stops there, goes on weaker, or holds its beam's end there). Bounded: at most
 * {@link #MOST} flights, a flight not swept for {@link #STALE} ticks forgotten.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ClashFlights {
    public static final int MOST = 256;
    /** Ticks a flight may go unswept before it is forgotten (its move ended without saying so). */
    static final long STALE = 3L;
    /** Flights' keys in the ledger lie above every entity's. */
    static final long KEY = 1L << 40;
    /** How far round a flight's step foes' blows are looked for (blocks). */
    static final double MELEE_LOOK = 5.0;

    /** One thing flying (or a beam's line), as the clashes see it. */
    public static final class Flight {
        final int id;
        final LivingEntity owner;
        final ServerLevel level;
        final Attack attack;
        final Predicate<LivingEntity> foe;
        /** Half its height when it stands up (a sword's flying slash); 0 for a round one. */
        final double tall;
        double[] from;
        double[] to;
        double[] step;
        long swept = Long.MIN_VALUE;
        boolean gone;
        /** What is left of it (it went on through a weaker one). */
        double left = 1.0;
        /** What it is to be told at its next sweep (the other of a pair met before it moved). */
        Met pending;
        Struggle struggle;

        Flight(int id, LivingEntity owner, ServerLevel level, Attack attack, Predicate<LivingEntity> foe, double tall, double[] at,
               double[] step) {
            this.id = id;
            this.owner = owner;
            this.level = level;
            this.attack = attack;
            this.foe = foe;
            this.tall = Math.max(0.0, tall);
            this.from = at;
            this.to = at;
            this.step = step;
        }

        /** What is left of it (1 whole): its damage from here on is times this. */
        public double left() {
            return this.left;
        }

        boolean beam() {
            return this.attack.category() == Attack.Category.BEAM;
        }

        long key() {
            return KEY + this.id;
        }
    }

    /**
     * What a flight met this tick: at {@code t} through its step, at {@code at}; {@code stopped}: it ends there (dissipated, or beaten);
     * else it goes on with {@code left} of itself; {@code held}: a beam held there by a struggle (it reaches no further this tick).
     */
    public record Met(double t, Vec3 at, boolean stopped, double left, ClashOutcome.Kind kind, boolean held) {
    }

    /** Two beams holding against each other until {@code until}. */
    static final class Struggle {
        final Flight a;
        final Flight b;
        final long start;
        final long until;
        final double ratio;
        /** 1: a presses in; -1: b does; 0: even. */
        final int presses;
        final double[] at;

        Struggle(Flight a, Flight b, long start, long until, double ratio, int presses, double[] at) {
            this.a = a;
            this.b = b;
            this.start = start;
            this.until = until;
            this.ratio = ratio;
            this.presses = presses;
            this.at = at;
        }
    }

    static final List<Flight> FLIGHTS = WorldMemory.of(new ArrayList<>());
    private static int next;

    private ClashFlights() {
    }

    /**
     * {@code owner}'s clashable projectile (or beam) sets out from {@code at}, moving {@code step} a tick (a beam: zero), described by
     * {@code attack}, hurting only those {@code foe} allows; {@code tall}: half its height if it stands up (0 round). Null when it may
     * never clash (its category does not) or there is no room.
     */
    public static Flight open(LivingEntity owner, Attack attack, Predicate<LivingEntity> foe, Vec3 at, Vec3 step, double tall) {
        if (!(owner.m_9236_() instanceof ServerLevel level) || attack == null || !attack.clashes()) {
            return null;
        }
        if (FLIGHTS.size() >= MOST) {
            prune(level.m_46467_());
            if (FLIGHTS.size() >= MOST) {
                return null;
            }
        }
        Flight flight = new Flight(++next, owner, level, attack, foe, tall, xyz(at), xyz(step));
        flight.swept = level.m_46467_() - 1;
        FLIGHTS.add(flight);
        return flight;
    }

    /**
     * A clashable projectile of {@code player}'s set out from {@code at}, moving {@code step} a tick: a fruit's (its strength from the
     * eater's fruit mastery) or, {@code style}, a plain ability's, both with the player's Strength, and with the
     * Haki truly on it (server/PvpDamage's tier, counted once), {@code hit} its damage; {@code tall} half its height if it stands up.
     * Null when it may never clash.
     */
    public static Flight shot(net.minecraft.server.level.ServerPlayer player, boolean style, Attack.Weight weight,
                              com.hexhaki.piece.clash.ClashRules.Kind kind, Attack.Look look, double reach, double radius, double charge,
                              double hit, boolean penetrates, Vec3 at, Vec3 step, double tall) {
        double mastery;
        int points = strength(player);
        if (style) {
            try {
                mastery = ProfileServer.of(player).mastery(ProfileServer.of(player).style()) / 1000.0;
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "ClashFlights.shot");
                mastery = 0.0;
            }
        } else {
            mastery = fruitMastery(player);
        }
        Attack.Haki haki = switch (PvpDamage.tier(player)) {
            case ARMAMENT -> Attack.Haki.ARMAMENT;
            case RYOU -> Attack.Haki.RYOU;
            case CONQUEROR -> Attack.Haki.CONQUEROR;
            default -> Attack.Haki.NONE;
        };
        Vec3 dir = step.m_82556_() < 1.0E-9 ? new Vec3(0.0, 0.0, 1.0) : step.m_82541_();
        Attack attack = Attack.flight(false, weight, kind, look, player.m_9236_().m_46467_(), reach, radius, dir.f_82479_, dir.f_82480_,
            dir.f_82481_, charge, mastery, points, haki, 0, hit, penetrates);
        return open(player, attack, other -> com.hexhaki.fruit.FruitUtil.foe(player, other), at, step, tall);
    }

    /** A fruit's flights' mastery (0 to 1): the eater's fruit mastery. */
    public static double fruitMastery(net.minecraft.server.level.ServerPlayer player) {
        try {
            return com.hexhaki.fruit.FruitData.mastery(player) / 1000.0;
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ClashFlights.fruitMastery");
            return 0.0;
        }
    }

    /** A flight's attribute: the player's Strength points. */
    public static int strength(net.minecraft.server.level.ServerPlayer player) {
        try {
            return ProgressServer.points(player, com.hexhaki.piece.progress.Attribute.STRENGTH);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ClashFlights.strength");
            return 0;
        }
    }

    /** {@code flight} is over (it struck, or it is spent): it meets nothing more. */
    public static void close(Flight flight) {
        if (flight != null) {
            flight.gone = true;
        }
    }

    /**
     * {@code flight} moves from {@code from} to {@code to} this tick: what it met on the way (the first thing, where), or null. Called
     * before it hurts anything, so a clash is never found after its damage was dealt.
     */
    public static Met sweep(Flight flight, Vec3 from, Vec3 to) {
        if (flight == null) {
            return null;
        }
        try {
            long now = flight.level.m_46467_();
            flight.from = xyz(from);
            flight.to = xyz(to);
            flight.step = new double[] {flight.to[0] - flight.from[0], flight.to[1] - flight.from[1], flight.to[2] - flight.from[2]};
            flight.swept = now;
            return meet(flight, now);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ClashFlights.sweep");
            return null; // a clash never stops a flight
        }
    }

    /** {@code flight}'s beam runs from {@code origin} to {@code tip} this tick: what it met (or holds against), or null. */
    public static Met beam(Flight flight, Vec3 origin, Vec3 tip) {
        if (flight == null) {
            return null;
        }
        try {
            long now = flight.level.m_46467_();
            flight.from = xyz(origin);
            flight.to = xyz(tip);
            flight.step = new double[3];
            flight.swept = now;
            if (flight.struggle != null) {
                return struggling(flight, now);
            }
            return meet(flight, now);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ClashFlights.beam");
            return null;
        }
    }

    static Met meet(Flight f, long now) {
        if (f.pending != null) {
            Met told = f.pending;
            f.pending = null;
            if (told.stopped()) {
                f.gone = true;
            }
            return told;
        }
        if (f.gone) {
            return new Met(0.0, vec(f.from), true, 0.0, ClashOutcome.Kind.EQUAL, false);
        }
        Flight best = null;
        ClashSweep.Contact first = null;
        for (Flight g : FLIGHTS) {
            if (g == f || g.gone || g.level != f.level || g.owner == f.owner || now - g.swept > STALE || g.struggle != null
                || !f.foe.test(g.owner) || !g.foe.test(f.owner) || Clashes.LEDGER.resolved(f.key(), g.key(), now)) {
                continue;
            }
            ClashSweep.Contact c = contact(f, g, now);
            if (c != null && (first == null || c.t() < first.t()) && !walled(f, c)) {
                first = c;
                best = g;
            }
        }
        LivingEntity body = null;
        ClashRules.Blow blow = null;
        ClashSweep.Contact struck = null;
        if (!f.beam()) {
            for (LivingEntity other : f.level.m_6443_(LivingEntity.class, box(f).m_82400_(MELEE_LOOK),
                e -> e != f.owner && e.m_6084_() && !e.m_5833_() && f.foe.test(e))) {
                ClashRules.Blow b = Clashes.blowOf(other, now);
                if (b == null || !ClashRules.onItsWay(b, now) || !(b.blade() || b.armed())
                    || Clashes.LEDGER.spent(ClashLedger.key(other.m_19879_(), b.lands()), now)) {
                    continue; // only a blade or an Armament-coated blow intercepts a projectile
                }
                double[] chest = Clashes.chest(other);
                double[] look = Clashes.look(other);
                if (!ClashSweep.faces(look, chest, f.from)) {
                    continue;
                }
                double[][] line = ClashSweep.strike(chest, look, b.reach());
                ClashSweep.Contact c = f.tall > 0.0 ? ClashSweep.columnCapsule(f.from, f.to, f.attack.radius(), f.tall, line[0], line[1],
                    Clashes.radius(b)) : ClashSweep.sphereCapsule(f.from, f.to, f.attack.radius(), line[0], line[1], Clashes.radius(b));
                if (c != null && (struck == null || c.t() < struck.t()) && (first == null || c.t() < first.t())
                    && !Clashes.walled(f.level, other, chest, c)) {
                    struck = c;
                    body = other;
                    blow = b;
                }
            }
        }
        if (body != null) {
            return blowMeets(f, body, blow, struck, now);
        }
        if (best == null) {
            return null;
        }
        return flightsMeet(f, best, first, now);
    }

    /** Where {@code f}'s step this tick meets {@code g}'s (its step this tick, or the one it is about to take), or null. */
    static ClashSweep.Contact contact(Flight f, Flight g, long now) {
        double[] g0;
        double[] g1;
        if (g.beam() || g.swept == now) {
            g0 = g.from;
            g1 = g.to;
        } else {
            g0 = g.to;
            g1 = new double[] {g.to[0] + g.step[0], g.to[1] + g.step[1], g.to[2] + g.step[2]};
        }
        double rf = f.attack.radius();
        double rg = g.attack.radius();
        if (!near(f.from, f.to, rf + f.tall, g0, g1, rg + g.tall)) {
            return null;
        }
        if (f.beam() && g.beam()) {
            return ClashSweep.capsules(f.from, f.to, rf, g0, g1, rg);
        }
        if (f.beam()) {
            return g.tall > 0.0 ? ClashSweep.columnCapsule(g0, g1, rg, g.tall, f.from, f.to, rf)
                : ClashSweep.sphereCapsule(g0, g1, rg, f.from, f.to, rf);
        }
        if (g.beam()) {
            return f.tall > 0.0 ? ClashSweep.columnCapsule(f.from, f.to, rf, f.tall, g0, g1, rg)
                : ClashSweep.sphereCapsule(f.from, f.to, rf, g0, g1, rg);
        }
        if (f.tall > 0.0 || g.tall > 0.0) {
            return ClashSweep.columns(f.from, f.to, rf, Math.max(f.tall, rf), g0, g1, rg, Math.max(g.tall, rg));
        }
        return ClashSweep.spheres(f.from, f.to, rf, g0, g1, rg);
    }

    /** {@code f} and {@code g} meet at {@code c}: a struggle for two close beams, else both resolved at once. */
    static Met flightsMeet(Flight f, Flight g, ClashSweep.Contact c, long now) {
        Attack af = f.attack.weakened(f.left);
        Attack ag = g.attack.weakened(g.left);
        double sf = ClashStrength.of(af, 1.0);
        double sg = ClashStrength.of(ag, 1.0);
        double ratio = ClashOutcome.ratio(sf, sg);
        ClashOutcome.Kind kind = ClashOutcome.classify(ratio);
        int winner = ClashOutcome.winner(sf, sg);
        Clashes.LEDGER.resolve(f.key(), g.key(), now, now + Clashes.REMEMBER * 10);
        Vec3 at = new Vec3(c.x(), c.y(), c.z());
        if (!ClashRules.flightsClash(af, ag)) {
            // a bare projectile without Armament against a blade's flight (neither a fruit's power): the blade comes through untouched,
            // the bare one is lost
            boolean fBlade = af.blade();
            Met lost = new Met(c.t(), at, true, 0.0, ClashOutcome.Kind.OVERWHELMING, false);
            if (fBlade) {
                g.pending = lost;
                if (g.swept == now) {
                    g.gone = true;
                }
                return null;
            }
            f.gone = true;
            return lost;
        }
        int hold = ClashOutcome.struggle(ratio, f.attack.struggles() && g.attack.struggles());
        if (hold > 0) {
            Struggle s = new Struggle(f, g, now, now + hold, ratio, winner, c.point());
            f.struggle = s;
            g.struggle = s;
            show(f, g, af, ag, at, kind, winner, true);
            return new Met(c.t(), at, false, f.left, kind, true);
        }
        return settle(f, g, af, ag, at, c.t(), ratio, kind, winner, now);
    }

    /** The outcome of two flights at {@code at}: what each is told (the first returned, the other's waiting for its sweep). */
    static Met settle(Flight f, Flight g, Attack af, Attack ag, Vec3 at, double t, double ratio, ClashOutcome.Kind kind, int winner,
                      long now) {
        double leftF = winner > 0 ? ClashOutcome.remaining(ratio, f.attack.penetrates()) : 0.0;
        double leftG = winner < 0 ? ClashOutcome.remaining(ratio, g.attack.penetrates()) : 0.0;
        f.left *= leftF;
        g.left *= leftG;
        Met forG = new Met(t, at, leftG <= 0.0, g.left, kind, false);
        g.pending = forG;
        if (leftG <= 0.0 && g.swept == now) {
            g.gone = true; // it already moved this tick: it is told at its next
        }
        show(f, g, af, ag, at, kind, winner, false);
        Met forF = new Met(t, at, leftF <= 0.0, f.left, kind, false);
        if (forF.stopped()) {
            f.gone = true;
        }
        return forF;
    }

    /** A beam in a struggle: held at the struggle's point (pressed toward the weaker), resolved when it is over. */
    static Met struggling(Flight f, long now) {
        Struggle s = f.struggle;
        Flight other = s.a == f ? s.b : s.a;
        boolean over = now >= s.until || other.gone || now - other.swept > STALE;
        double progress = (now - s.start) / (double) Math.max(1L, s.until - s.start);
        double press = ClashOutcome.press(s.ratio, progress);
        // the point slides from where they met toward the weaker one's origin
        Flight weaker = s.presses > 0 ? s.b : s.presses < 0 ? s.a : null;
        double[] p = s.at;
        if (weaker != null) {
            double[] o = weaker.from;
            p = new double[] {s.at[0] + (o[0] - s.at[0]) * press, s.at[1] + (o[1] - s.at[1]) * press, s.at[2] + (o[2] - s.at[2]) * press};
        }
        Vec3 at = vec(p);
        if (!over) {
            return new Met(0.0, at, false, f.left, ClashOutcome.classify(s.ratio), true);
        }
        s.a.struggle = null;
        s.b.struggle = null;
        if (other.gone || now - other.swept > STALE) {
            return null; // the other let go: this one burns on
        }
        Flight a = s.a;
        Flight b = s.b;
        Attack aa = a.attack.weakened(a.left);
        Attack ab = b.attack.weakened(b.left);
        Met forA = settle(a, b, aa, ab, at, 0.0, s.ratio, ClashOutcome.classify(s.ratio), s.presses, now);
        if (f == a) {
            return forA;
        }
        Met forB = b.pending;
        b.pending = null;
        a.pending = forA;
        return forB;
    }

    /**
     * {@code f} meets {@code body}'s blade or coated blow at {@code c}: the blow is spent and its move stopped; the flight dissipates
     * unless it wins and may go on (then it reaches the body as it would, weaker, and no residual is added on top of that); a flight that
     * wins and stops leaves its residual damage; the body recoils (or is launched) by the outcome.
     */
    static Met blowMeets(Flight f, LivingEntity body, ClashRules.Blow blow, ClashSweep.Contact c, long now) {
        Attack af = f.attack.weakened(f.left);
        Attack am = Clashes.attackOf(body, blow, now);
        double sf = ClashStrength.of(af, 1.0);
        double sm = ClashStrength.of(am, now);
        double ratio = ClashOutcome.ratio(sf, sm);
        ClashOutcome.Kind kind = ClashOutcome.classify(ratio);
        int winner = ClashOutcome.winner(sf, sm);
        Clashes.LEDGER.spend(ClashLedger.key(body.m_19879_(), blow.lands()), now, now + Clashes.REMEMBER);
        Clashes.LEDGER.resolve(f.key(), body.m_19879_(), now, now + Clashes.REMEMBER * 10);
        Clashes.stop(body, now, true);
        double left = winner > 0 ? ClashOutcome.remaining(ratio, f.attack.penetrates()) : 0.0;
        f.left *= left;
        Vec3 at = new Vec3(c.x(), c.y(), c.z());
        double[] way = Clashes.unit(f.step[0], f.step[1], f.step[2], Clashes.look(f.owner));
        float power = ClashOutcome.power(af.hit(), am.hit(), kind);
        float might = ClashMight.of(af, Clashes.legendary(f.owner, af), am, Clashes.legendary(body, am));
        Clashes.apply(f.level, f.owner, body, am, kind, winner <= 0, power, might, way[0], way[1], way[2], now);
        if (winner > 0 && left <= 0.0) {
            ClashHooks.residual(f.owner, body, (float) ClashOutcome.residualDamage(af, ratio));
        }
        Clashes.quake(f.level, new Vec3(at.f_82479_, body.m_20186_(), at.f_82481_), power, might, kind);
        Clashes.heard(body, at, power, might, af.blade() || blow.blade(), af.armed() && am.armed(), kind);
        int flags = S2CClash.CLASH | (af.blade() ? S2CClash.BLADE_A : 0) | (blow.blade() ? S2CClash.BLADE_B : 0)
            | (af.armed() ? S2CClash.ARMED_A : 0) | (am.armed() ? S2CClash.ARMED_B : 0)
            | (kind == ClashOutcome.Kind.OVERWHELMING ? S2CClash.OVERWHELMED : 0)
            | (winner > 0 ? S2CClash.A_WINS : winner < 0 ? S2CClash.B_WINS : 0);
        send(f.owner, body, new S2CClash(Clashes.nextId(), at.f_82479_, at.f_82480_, at.f_82481_, (float) way[0], (float) way[2], power,
            af.ryou(), am.ryou(), f.owner.m_19879_(), body.m_19879_(), flags, (float) way[1], kind.ordinal(), af.look().ordinal(),
            am.look().ordinal(), might));
        Met met = new Met(c.t(), at, left <= 0.0, f.left, kind, false);
        if (met.stopped()) {
            f.gone = true;
        }
        return met;
    }

    /** Two flights' clash heard and seen at {@code at}. */
    static void show(Flight f, Flight g, Attack af, Attack ag, Vec3 at, ClashOutcome.Kind kind, int winner, boolean held) {
        float power = ClashOutcome.power(af.hit(), ag.hit(), kind);
        float might = ClashMight.of(af, Clashes.legendary(f.owner, af), ag, Clashes.legendary(g.owner, ag));
        if (!held && ClashMight.shakes(might)) {
            Clashes.quake(f.level, at, power, might, kind);
        }
        Clashes.heard(f.owner, at, power, might, af.blade() || ag.blade(), af.armed() && ag.armed(), kind);
        double[] way = Clashes.unit(f.step[0], f.step[1], f.step[2], f.attack.dx() == 0.0 && f.attack.dz() == 0.0 ? new double[] {0, 0, 1}
            : new double[] {f.attack.dx(), f.attack.dy(), f.attack.dz()});
        int flags = S2CClash.CLASH | (af.blade() ? S2CClash.BLADE_A : 0) | (ag.blade() ? S2CClash.BLADE_B : 0)
            | (af.armed() ? S2CClash.ARMED_A : 0) | (ag.armed() ? S2CClash.ARMED_B : 0)
            | (kind == ClashOutcome.Kind.OVERWHELMING && !held ? S2CClash.OVERWHELMED : 0)
            | (winner > 0 ? S2CClash.A_WINS : winner < 0 ? S2CClash.B_WINS : 0);
        send(f.owner, g.owner, new S2CClash(Clashes.nextId(), at.f_82479_, at.f_82480_, at.f_82481_, (float) way[0], (float) way[2], power,
            af.ryou(), ag.ryou(), f.owner.m_19879_(), g.owner.m_19879_(), flags, (float) way[1], held ? 0 : kind.ordinal(),
            af.look().ordinal(), ag.look().ordinal(), held ? 0.0F : might));
    }

    static void send(LivingEntity a, LivingEntity b, S2CClash message) {
        PieceNetwork.around(a, message);
        if (b != null && b != a) {
            PieceNetwork.around(b, message);
        }
    }

    /** Whether a wall stands between where {@code f} set out this tick and the meeting point (it would have struck the wall first). */
    static boolean walled(Flight f, ClashSweep.Contact c) {
        Vec3 from = vec(f.from);
        Vec3 to = new Vec3(c.x(), c.y(), c.z());
        if (from.m_82557_(to) < 0.04) {
            return false;
        }
        BlockHitResult hit = Hulls.clip(f.level, from, to, f.owner);
        return hit != null && hit.m_6662_() == HitResult.Type.BLOCK;
    }

    /** A quick test that two swept shapes come anywhere near each other (their bounding spheres). */
    static boolean near(double[] a0, double[] a1, double ra, double[] b0, double[] b1, double rb) {
        double ax = (a0[0] + a1[0]) * 0.5 - (b0[0] + b1[0]) * 0.5;
        double ay = (a0[1] + a1[1]) * 0.5 - (b0[1] + b1[1]) * 0.5;
        double az = (a0[2] + a1[2]) * 0.5 - (b0[2] + b1[2]) * 0.5;
        double la = half(a0, a1);
        double lb = half(b0, b1);
        double reach = la + lb + ra + rb + 0.5;
        return ax * ax + ay * ay + az * az <= reach * reach;
    }

    /** Half a segment's length. */
    static double half(double[] a, double[] b) {
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double dz = b[2] - a[2];
        return 0.5 * Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    static AABB box(Flight f) {
        double r = f.attack.radius() + f.tall;
        return new AABB(Math.min(f.from[0], f.to[0]) - r, Math.min(f.from[1], f.to[1]) - r, Math.min(f.from[2], f.to[2]) - r,
            Math.max(f.from[0], f.to[0]) + r, Math.max(f.from[1], f.to[1]) + r, Math.max(f.from[2], f.to[2]) + r);
    }

    static double[] xyz(Vec3 v) {
        return new double[] {v.f_82479_, v.f_82480_, v.f_82481_};
    }

    static Vec3 vec(double[] p) {
        return new Vec3(p[0], p[1], p[2]);
    }

    static void prune(long now) {
        FLIGHTS.removeIf(f -> f.gone && f.pending == null || now - f.swept > STALE * 4 || f.owner.m_213877_());
    }

    @SubscribeEvent
    public static void clashFlightsTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || FLIGHTS.isEmpty()) {
            return;
        }
        Iterator<Flight> it = FLIGHTS.iterator();
        while (it.hasNext()) {
            Flight f = it.next();
            long now = f.level.m_46467_();
            if (f.gone && f.pending == null || now - f.swept > STALE || f.owner.m_213877_()) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void clashFlightsStopping(ServerStoppingEvent event) {
        FLIGHTS.clear();
        Clashes.LEDGER.clear();
    }
}
