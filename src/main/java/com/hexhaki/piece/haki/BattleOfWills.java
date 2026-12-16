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
package com.hexhaki.piece.haki;

import java.util.SplittableRandom;

/**
 * 6.2.6 (THE WILL OF BATTLE, stage 6): the Battle of Wills, the timing contest that replaces the Conqueror's clash's M1 tapping
 * (pure; the server, {@code server/ConquerorClash}, runs it and alone decides it; every client draws the same schedule from the same
 * seed, {@code ui/ClashBarView}; tested in LightningTests).
 *
 * <p>After the collision's introduction ({@link ConquerorClashRules#INTRO}), {@link #OPPORTUNITIES} timing opportunities follow one
 * another, {@link #SWEEP} ticks each ({@link #LENGTH}: 6 seconds). In each, an indicator crosses a lane from one end to the other; a
 * timing region sits at a place of the lane drawn from the clash's seed ({@link #target}): a Good band with a Perfect core. One M1 in
 * the opportunity is its attempt:
 * <ul>
 *   <li>{@link Grade#PERFECT} (within {@link #perfect} of the region's middle): {@link #PERFECT_PRESSURE};</li>
 *   <li>{@link Grade#GOOD} (within {@link #good}): {@link #GOOD_PRESSURE};</li>
 *   <li>{@link Grade#MISSED} (anywhere else, early or late): a small disadvantage, {@link #MISSED_PRESSURE}; no attempt at all counts 0.</li>
 * </ul>
 * Only the first press in an opportunity is taken: any press after it in the same opportunity is rejected ({@link Rejection#ALREADY}),
 * so M1 spam adds nothing (and a spammer's first press is usually early: a miss). A packet seen twice is rejected
 * ({@link Rejection#DUPLICATE}); presses before the contest or after it are rejected ({@link Rejection#EARLY}, {@link Rejection#LATE}).
 *
 * <p>Server-authoritative timing: the client says nothing about when it pressed or how well. The server takes the tick it received
 * the press, less half a tick (presses arrive anywhere within a tick) and less the player's measured round trip, never more than
 * {@link #LATENCY_MOST} ticks ({@link #pressedAt}): the moment the player saw on their screen, within a narrow bound. Inflating one's
 * latency buys nothing: it only moves where one must press.
 *
 * <p>Mastery (Conqueror's, 0 to 1000): slightly wider windows ({@link #perfect}, {@link #good}) and a little more pressure from every
 * input ({@link #weight}, up to {@link #WEIGHT_MOST} more), all bounded: equal performances go to the greater mastery, better timing
 * overcomes a reasonable gap, an extreme gap still counts. Mastery never decides before the contest begins.
 *
 * <p>The result ({@link Contest#winner}): the greater pressure; even, the more Perfects, then the fewer misses, then the closer timing
 * all told; even in all of that, a draw (both thrown apart, neither felled): never the entities' order.
 */
public final class BattleOfWills {
    public static final int OPPORTUNITIES = 6;
    public static final int SWEEP = 20;
    public static final int LENGTH = OPPORTUNITIES * SWEEP;
    /** Ticks past the contest a late (lagging) press may still arrive: the latency bound. */
    public static final int LATENCY_MOST = 6;
    /** Where an opportunity's region may sit: its middle between these shares of the lane. */
    public static final double TARGET_LEAST = 0.42;
    public static final double TARGET_SPAN = 0.33;
    /** The Perfect and the Good half widths (ticks) at no mastery, and what full mastery adds. */
    public static final double PERFECT = 1.5;
    public static final double PERFECT_MASTERY = 0.4;
    public static final double GOOD = 3.5;
    public static final double GOOD_MASTERY = 0.8;
    public static final double PERFECT_PRESSURE = 1.0;
    public static final double GOOD_PRESSURE = 0.55;
    public static final double MISSED_PRESSURE = -0.1;
    public static final double WEIGHT_MOST = 0.3;
    /** Two timings this close (ticks, all told) are even. */
    public static final double EVEN_ERROR = 0.25;
    /** Packets taken in an opportunity before the rest are dropped unread (one counts; the bound keeps a flood cheap). */
    public static final int PACKETS_MOST = 8;

    /** An opportunity's result for one side (codes 0 to 3, two bits each on the wire). */
    public enum Grade {
        NONE, MISSED, GOOD, PERFECT;

        public double pressure() {
            return switch (this) {
                case NONE -> 0.0;
                case MISSED -> MISSED_PRESSURE;
                case GOOD -> GOOD_PRESSURE;
                case PERFECT -> PERFECT_PRESSURE;
            };
        }

        public static Grade byCode(int code) {
            Grade[] all = values();
            return all[Math.max(0, Math.min(all.length - 1, code))];
        }
    }

    /** Why a press was not taken (OK: it was). */
    public enum Rejection {
        OK, DUPLICATE, EARLY, LATE, ALREADY, SPAM
    }

    /** What became of a press: taken ({@code why} OK) in {@code opportunity} with {@code grade}, {@code offset} ticks off the middle. */
    public record Press(Rejection why, int opportunity, Grade grade, double offset) {
        public boolean taken() {
            return this.why == Rejection.OK;
        }
    }

    private BattleOfWills() {
    }

    /** Where opportunity {@code k}'s region sits (its middle, a share of the lane), the same on the server and every client. */
    public static double target(long seed, int k) {
        SplittableRandom r = new SplittableRandom(seed * 0x9E3779B97F4A7C15L + k * 0xBF58476D1CE4E5B9L);
        return TARGET_LEAST + TARGET_SPAN * r.nextDouble();
    }

    /** The Perfect half width (ticks) at {@code mastery}. */
    public static double perfect(int mastery) {
        return PERFECT + PERFECT_MASTERY * share(mastery);
    }

    /** The Good half width (ticks) at {@code mastery}. */
    public static double good(int mastery) {
        return GOOD + GOOD_MASTERY * share(mastery);
    }

    /** How much each input weighs at {@code mastery}: 1 to {@code 1 + WEIGHT_MOST}. */
    public static double weight(int mastery) {
        return 1.0 + WEIGHT_MOST * share(mastery);
    }

    /** A press {@code offset} ticks off its region's middle, at {@code mastery}. */
    public static Grade grade(double offset, int mastery) {
        double off = Math.abs(offset);
        if (off <= perfect(mastery)) {
            return Grade.PERFECT;
        }
        return off <= good(mastery) ? Grade.GOOD : Grade.MISSED;
    }

    /**
     * When (contest ticks, from its start) a press received at game tick {@code received} was made: half a tick back (it came somewhere
     * in the tick before), and the round trip back ({@code latencyMs}, the server's own measure), no more than {@link #LATENCY_MOST}.
     */
    public static double pressedAt(long received, long start, int latencyMs) {
        double trip = Math.max(0.0, Math.min(LATENCY_MOST, latencyMs / 50.0));
        return received - start - 0.5 - trip;
    }

    /** The opportunity a contest time falls in, or -1 outside the contest. */
    public static int opportunity(double t) {
        if (t < 0.0 || t >= LENGTH) {
            return -1;
        }
        return Math.min(OPPORTUNITIES - 1, (int) Math.floor(t / SWEEP));
    }

    /** The indicator's place in the lane (0 to 1) at contest time {@code t}. */
    public static double indicator(double t) {
        if (t < 0.0) {
            return 0.0;
        }
        if (t >= LENGTH) {
            return 1.0;
        }
        return (t - Math.floor(t / SWEEP) * SWEEP) / SWEEP;
    }

    /** The contest time of opportunity {@code k}'s region's middle. */
    public static double middle(long seed, int k) {
        return k * SWEEP + target(seed, k) * SWEEP;
    }

    /** Whether opportunity {@code k} can take no more presses at contest time {@code t} (its sweep and the latency bound past). */
    public static boolean closed(int k, double t) {
        return t >= (k + 1) * SWEEP + LATENCY_MOST;
    }

    static double share(int mastery) {
        return Math.max(0, Math.min(1000, mastery)) / 1000.0;
    }

    /** One contest: its schedule, each side's presses, the result. Side 0 is A, side 1 is B. */
    public static final class Contest {
        final long start;
        final long seed;
        final int[] mastery;
        final Grade[][] grades = new Grade[2][OPPORTUNITIES];
        final double[][] errors = new double[2][OPPORTUNITIES];
        final int[] lastSeq = {Integer.MIN_VALUE, Integer.MIN_VALUE};
        final int[][] packets = new int[2][OPPORTUNITIES];

        /** A contest starting at game tick {@code start} with {@code seed}, A at {@code masteryA}, B at {@code masteryB}. */
        public Contest(long start, long seed, int masteryA, int masteryB) {
            this.start = start;
            this.seed = seed;
            this.mastery = new int[] {masteryA, masteryB};
            for (Grade[] side : this.grades) {
                java.util.Arrays.fill(side, Grade.NONE);
            }
        }

        public long start() {
            return this.start;
        }

        public long seed() {
            return this.seed;
        }

        /** The game tick the contest is decided (its last opportunity and the latency bound past). */
        public long end() {
            return this.start + LENGTH + LATENCY_MOST;
        }

        public boolean over(long now) {
            return now >= this.end();
        }

        /**
         * {@code side}'s press, packet number {@code seq}, received at game tick {@code received}, the player's measured round trip
         * {@code latencyMs}: taken once per opportunity and graded here, or rejected.
         */
        public Press press(int side, long received, int latencyMs, int seq) {
            if (seq <= this.lastSeq[side]) {
                return new Press(Rejection.DUPLICATE, -1, Grade.NONE, 0.0);
            }
            this.lastSeq[side] = seq;
            double t = pressedAt(received, this.start, latencyMs);
            int k = opportunity(t);
            if (k < 0) {
                return new Press(t < 0.0 ? Rejection.EARLY : Rejection.LATE, -1, Grade.NONE, 0.0);
            }
            if (++this.packets[side][k] > PACKETS_MOST) {
                return new Press(Rejection.SPAM, k, Grade.NONE, 0.0);
            }
            if (this.grades[side][k] != Grade.NONE) {
                return new Press(Rejection.ALREADY, k, this.grades[side][k], 0.0);
            }
            double offset = t - middle(this.seed, k);
            Grade g = BattleOfWills.grade(offset, this.mastery[side]);
            this.grades[side][k] = g;
            this.errors[side][k] = Math.abs(offset);
            return new Press(Rejection.OK, k, g, offset);
        }

        /** An NPC side's attempt at opportunity {@code k}, by its own rule (never through packets). */
        public void npc(int side, int k, Grade grade, double error) {
            if (k >= 0 && k < OPPORTUNITIES && this.grades[side][k] == Grade.NONE) {
                this.grades[side][k] = grade;
                this.errors[side][k] = Math.abs(error);
            }
        }

        public Grade grade(int side, int k) {
            return this.grades[side][k];
        }

        /** {@code side}'s pressure all told: every grade's, times its mastery's weight. */
        public double score(int side) {
            double sum = 0.0;
            for (Grade g : this.grades[side]) {
                sum += g.pressure();
            }
            return sum * weight(this.mastery[side]);
        }

        public int perfects(int side) {
            return count(side, Grade.PERFECT);
        }

        public int misses(int side) {
            return count(side, Grade.MISSED) + count(side, Grade.NONE);
        }

        /** How far off all of {@code side}'s graded presses were, all told (ticks; an opportunity without one counts a whole sweep). */
        public double error(int side) {
            double sum = 0.0;
            for (int k = 0; k < OPPORTUNITIES; k++) {
                sum += this.grades[side][k] == Grade.NONE ? SWEEP : this.errors[side][k];
            }
            return sum;
        }

        int count(int side, Grade grade) {
            int n = 0;
            for (Grade g : this.grades[side]) {
                if (g == grade) {
                    n++;
                }
            }
            return n;
        }

        /** The result: 1 A won, -1 B won, 0 a draw (fair ties: pressure, Perfects, misses, timing; never who is A). */
        public int winner() {
            double a = this.score(0);
            double b = this.score(1);
            if (Math.abs(a - b) > 1.0E-9) {
                return a > b ? 1 : -1;
            }
            if (this.perfects(0) != this.perfects(1)) {
                return this.perfects(0) > this.perfects(1) ? 1 : -1;
            }
            if (this.misses(0) != this.misses(1)) {
                return this.misses(0) < this.misses(1) ? 1 : -1;
            }
            double ea = this.error(0);
            double eb = this.error(1);
            if (Math.abs(ea - eb) > EVEN_ERROR) {
                return ea < eb ? 1 : -1;
            }
            return 0;
        }

        /** The bar as it shows: -1 (all B's) to 1 (all A's), half the opportunities' Perfects ahead fills it. */
        public double bar() {
            double d = (this.score(0) - this.score(1)) / (OPPORTUNITIES * 0.5 * PERFECT_PRESSURE);
            return Math.max(-1.0, Math.min(1.0, d));
        }

        /** Both sides' grades packed for the clients: two bits an opportunity, A's in the low twelve bits, B's above them. */
        public int bits() {
            int out = 0;
            for (int side = 0; side < 2; side++) {
                for (int k = 0; k < OPPORTUNITIES; k++) {
                    out |= this.grades[side][k].ordinal() << (side * OPPORTUNITIES * 2 + k * 2);
                }
            }
            return out;
        }
    }

    /** One grade out of {@link Contest#bits}: {@code side} 0 A, 1 B. */
    public static Grade unpack(int bits, int side, int k) {
        return Grade.byCode(bits >>> (side * OPPORTUNITIES * 2 + k * 2) & 3);
    }
}
