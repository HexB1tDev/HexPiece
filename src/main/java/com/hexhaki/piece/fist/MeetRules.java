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
package com.hexhaki.piece.fist;

/**
 * Two fists meeting (pure, tested; server/FistClash and client/fist/MeetFx follow the same clock). Two Kingbreakers thrown at each other
 * never pass each other: both gather a fist, run at one another, and the fists meet in the middle. Then it is a tug of M1: {@code v} from -1
 * (B's win) to 1 (A's), 0 at the start, each tap pushing it by its fighter's {@link #weight}. A side's strength is its Armament Haki: what
 * it has of it (none, the coat, Ryou, the Conqueror's over it), its mastery and its Legend ranks. The clash brings out the strongest Haki
 * each of them has, whatever was on the fist. With none at all a side still has a say ({@link #LEAST}), a small one.
 *
 * <p>The clock, in ticks from the meeting: 0 to {@link #GATHER} both stand (or are thrown back to {@link #APART} blocks from each other,
 * where there is room) and gather the fist; they run for {@link #run} ticks; the fists meet at {@link #meets}; the taps count from
 * {@link #TELLS} ticks after that for {@link #GAME_MOST}.
 */
public final class MeetRules {
    /** Two punches let go within this many ticks of each other meet, each turned to the other within {@link #HALF} degrees. */
    public static final int MEET = 12;
    public static final double HALF = 40.0;
    /** The furthest apart two of them can meet (blocks), whatever their reach. */
    public static final double FURTHEST = 26.0;

    public static final int GATHER = 26;
    /** How long the leap back takes, within the gathering. */
    public static final int BACK = 9;
    /** How far apart they are before the run (blocks), where there is room, and how fast they run (blocks a tick, each). */
    public static final double APART = 8.0;
    public static final double SPEED = 0.42;
    public static final int RUN_LEAST = 7;
    public static final int RUN_MOST = 26;
    /** How far apart their feet are with the fists together (blocks). */
    public static final double REACH = 1.56;
    /** The shock of the meeting before the taps count. */
    public static final int TELLS = 12;
    public static final int GAME_MOST = 240;
    /** From the bar at a side to the fist going through, and to the end of the scene. */
    public static final int BREAKS = 16;
    public static final int AFTER = 24;
    /** How far the pair is pushed toward the loser with the bar at a side (blocks). */
    public static final double GIVES = 1.1;

    /** How far a tap at weight 1 pushes the bar, and the stronger Haki's own press a tick at the weights' whole difference. */
    public static final double TAP = 0.045;
    public static final double DRIFT = 0.004;
    /** Added to both sides' strength (somebody with none still has a say), and the least a side weighs. */
    public static final double FLOOR = 1000.0;
    public static final double LEAST = 0.45;
    /** The most a side's strength counts. */
    public static final int MOST = 5200;

    /** The loser: down this long (ticks), this share of the winner's full punch taken, never the last of their health. */
    public static final int DOWN = 50;
    public static final double THROWN = 2.4;
    public static final double DRAWN = 1.3;

    /** What of Armament's Haki a side brings: the strongest it has. */
    public static final int NONE = 0;
    public static final int ARMAMENT = 1;
    public static final int RYOU = 2;
    public static final int CONQUEROR = 3;

    private MeetRules() {
    }

    /**
     * A side's strength: nothing without Haki; else its {@code tier}'s own (Ryou far over the plain coat), its Armament {@code mastery}
     * (0 to 1000) and its Legend ranks' {@code legendary} (progress/ProgressRules.legendary).
     */
    public static int strength(int tier, int mastery, double legendary) {
        if (tier <= NONE) {
            return 0;
        }
        double own = tier == ARMAMENT ? 300.0 : tier == RYOU ? 900.0 : 1200.0;
        double v = own + Math.max(0, Math.min(1000, mastery)) + 200.0 * Math.max(0.0, legendary);
        return (int) Math.min(MOST, Math.round(v));
    }

    /** A side's weight in the tug: both 1 at even strengths, together always 2, never under {@link #LEAST}. */
    public static double weight(int mine, int theirs) {
        double m = Math.max(0, Math.min(MOST, mine)) + FLOOR;
        double t = Math.max(0, Math.min(MOST, theirs)) + FLOOR;
        return Math.max(LEAST, Math.min(2.0 - LEAST, 2.0 * m / (m + t)));
    }

    /** The bar after a tick: each side's counted taps, and the stronger Haki's press; within -1..1. */
    public static double step(double v, int tapsA, int tapsB, int a, int b) {
        double wa = weight(a, b);
        double wb = weight(b, a);
        return Math.max(-1.0, Math.min(1.0, v + TAP * (tapsA * wa - tapsB * wb) + DRIFT * (wa - wb)));
    }

    /** 1 A won, -1 B, 0 none yet or, time up with the bar dead even, a draw. */
    public static int winner(double v, boolean over) {
        return v >= 1.0 ? 1 : v <= -1.0 ? -1 : over ? (int) Math.signum(v) : 0;
    }

    /** How mighty the meeting is (clash/ClashMight's scale: 0 beginners, 1 masters, at most 1.6): the weaker of the two counts as much. */
    public static double might(int a, int b) {
        double x = Math.max(0, Math.min(MOST, a)) / 2200.0;
        double y = Math.max(0, Math.min(MOST, b)) / 2200.0;
        return Math.min(1.6, Math.max(0.25, Math.sqrt(x * y)));
    }

    /** How long they run from {@code gap} blocks apart (each half of the way). */
    public static int run(double gap) {
        double each = Math.max(0.0, gap - REACH) / 2.0;
        return Math.max(RUN_LEAST, Math.min(RUN_MOST, (int) Math.ceil(each / SPEED)));
    }

    /** When the fists meet (ticks from the start), from {@code gap} blocks apart at the run's start. */
    public static int meets(double gap) {
        return GATHER + run(gap);
    }

    /** Whether they strike each other: whichever way each looks, ({@code dx}, ...) from A's eyes to B's. */
    public static boolean faces(double dx, double dy, double dz, double lx, double ly, double lz) {
        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return d > 1.0E-6 && (dx * lx + dy * ly + dz * lz) / d >= Math.cos(Math.toRadians(HALF));
    }

    /**
     * How far a side stands from the middle along the line between them (blocks), {@code age} ticks in: {@code from} at the start, leaping
     * back to {@code back}, running in to half {@link #REACH}, there while the fists hold.
     */
    public static double out(double age, double from, double back, int run) {
        return out(age, from, back, run, REACH / 2.0);
    }

    /** The same for a body whose fist reaches {@code rest} blocks out before its feet (a commander's is longer than a player's). */
    public static double out(double age, double from, double back, int run, double rest) {
        if (age <= BACK) {
            double u = Math.max(0.0, age / BACK);
            return from + (back - from) * (1.0 - (1.0 - u) * (1.0 - u));
        }
        if (age <= GATHER) {
            return back;
        }
        double u = Math.min(1.0, (age - GATHER) / Math.max(1, run));
        double e = u * u * (1.6 - 0.6 * u); // from a standstill, faster and faster into it
        return back + (rest - back) * e;
    }

    /** How high the leap back carries them (blocks over the line), {@code far} blocks of it. */
    public static double leap(double age, double far) {
        if (age <= 0.0 || age >= BACK || far < 0.3) {
            return 0.0;
        }
        double u = age / BACK;
        return Math.min(0.7, 0.18 * far) * 4.0 * u * (1.0 - u);
    }

    /** The ground torn out as it ends: how wide (blocks), and how far past the fists its middle is, so the winner stands at its edge. */
    public static double crater(double might) {
        return 2.0 + 1.6 * might;
    }

    public static double beyond(double might) {
        return crater(might) * 1.1 - 0.4;
    }

    /** How hard the legs of either are running (0 standing, 1 flat out), {@code age} ticks in, the fists touching at {@code meets}. */
    public static double stride(double age, int meets) {
        if (age <= GATHER || age >= meets + 3.0) {
            return 0.0;
        }
        return age <= meets ? Math.min(1.0, (age - GATHER) / 4.0) : 1.0 - (age - meets) / 3.0;
    }

    /** How far the pair has been pushed toward B's side (A ahead) or A's (negative) with the bar at {@code v}. */
    public static double given(double v) {
        return GIVES * Math.max(-1.0, Math.min(1.0, v));
    }

    /** What the winner's punch deals, {@code full} their held punch at full: never the last of the loser's {@code health}. */
    public static float blow(double full, float health) {
        return (float) Math.max(0.0, Math.min(full, health - 1.0));
    }
}
