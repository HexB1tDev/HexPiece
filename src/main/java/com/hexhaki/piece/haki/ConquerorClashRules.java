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

/**
 * 3.8.2: the Conqueror's Haki clash's rules, pure (the server's {@code server/ConquerorClash} and the clients follow them; tested in
 * LightningTests). A Conqueror's release held 2 seconds or more that reaches another player (or a warlord) charging their own collides
 * with it: a massive pressure wave between them, both colours' lightning flying out of the precise point of
 * collision, the two held in one spherical bubble whose wind blasts away anything coming near its skin, then a contest of wills; the
 * winner sends the loser flying.
 *
 * <p>The contest is a tug of M1 taps: {@code v} from -1 (B's colour all the way to A: B wins) to 1 (A's to B: A wins), 0 at the start.
 * Each of A's taps pushes it {@link #TAP} times A's {@link #weight}, each of B's back by B's, at most one a tick each; and the stronger
 * Haki presses on its own each tick ({@link #drift}). The bar at a side wins; time up, the side ahead wins; dead even, a draw.
 */
public final class ConquerorClashRules {
    /** Ticks G must have been held (2 seconds) for a release to clash. */
    public static final int HOLD_LEAST = 40;
    /**
     * Ticks the other must have been charging (half a second) to meet it: any will gathered on purpose meets the release rather than
     * being felled by it (server/ConquerorRelease.felled never fells a player charging their own).
     */
    public static final int CHARGE_LEAST = 10;
    /** The collision: the impact, the pressure wave, the bar filling in, before the taps count. */
    public static final int INTRO = 30;
    /** The longest the taps go on (15 s): then whoever is ahead wins (even all through: a draw). */
    public static final int GAME_MOST = 300;
    /** How far a tap at weight 1 pushes the bar (of 1 from the middle to a side). */
    public static final double TAP = 0.045;
    /** The least ticks between two taps that count (no more than 20 a second, whatever clicks faster). */
    public static final int TAP_GAP = 1;
    /** "No tap yet": a tick far in the past (never Long.MIN_VALUE: now minus that overflows and would drop every tap). */
    public static final long NEVER = Long.MIN_VALUE / 4;
    /** The stronger Haki's own press a tick, at the weights' whole difference. */
    public static final double DRIFT = 0.004;
    /** Mastery added to both sides in the weight (a fresh Conqueror still has some say against a master). */
    public static final double FLOOR = 150.0;

    /** Whether a tap at {@code now} counts after the last that did at {@code last} (NEVER: none yet). */
    public static boolean counts(long now, long last) {
        return now - last >= TAP_GAP;
    }

    /** The most a will weighs (a mastery of 1000 and its Legend ranks: progress/ProgressRules.will). */
    public static final int MOST = 4000;

    /** A side's weight in the tug (about 0.3 to 1.7; both 1 at even wills, 0 to {@link #MOST}). */
    public static double weight(int mine, int theirs) {
        double m = Math.max(0, Math.min(MOST, mine)) + FLOOR;
        double t = Math.max(0, Math.min(MOST, theirs)) + FLOOR;
        return 2.0 * m / (m + t);
    }

    /** The stronger Haki's press a tick toward its own side (A's positive). */
    public static double drift(int masteryA, int masteryB) {
        return DRIFT * (weight(masteryA, masteryB) - weight(masteryB, masteryA));
    }

    /** The bar after a tick of the game: {@code tapsA} and {@code tapsB} counted taps, the press of the stronger; within -1..1. */
    public static double step(double v, int tapsA, int tapsB, int masteryA, int masteryB) {
        double next = v + TAP * (tapsA * weight(masteryA, masteryB) - tapsB * weight(masteryB, masteryA)) + drift(masteryA, masteryB);
        return Math.max(-1.0, Math.min(1.0, next));
    }

    /** The winner when the bar stands at {@code v}: 1 A, -1 B, 0 none yet or, time up with the bar dead even, a draw. */
    public static int winner(double v, boolean over) {
        if (v >= 1.0) {
            return 1;
        }
        if (v <= -1.0) {
            return -1;
        }
        return over && v != 0.0 ? (v > 0.0 ? 1 : -1) : 0;
    }

    /** A player who loses is down no longer than this (ticks), then free; another player's follow-ups are softened this long after. */
    public static final int PVP_STUN = 60;
    public static final int PROTECT = 40;
    /** A draw: both thrown apart this fast (blocks a tick, level, through nothing) for this long, down this long. */
    public static final double DRAW_SPEED = 1.6;
    public static final int DRAW_TICKS = 8;
    public static final int DRAW_DOWN = 20;

    /**
     * The storm between them beats: once as they meet, then every {@code BEAT} ticks from the end of the introduction on, and everything
     * drawn round them with it.
     */
    public static final int BEAT = 20;

    /** How many ticks ago the storm last beat. */
    public static double beat(double age) {
        return age < INTRO ? Math.max(0.0, age) : (age - INTRO) % BEAT;
    }

    /** How hard the storm still beats {@code age} ticks into the clash: 1 on a beat, dying away before the next. */
    public static double pulse(double age) {
        double since = beat(age);
        return Math.min(1.0, 0.4 + since * 0.6) * Math.exp(-Math.max(0.0, since - 1.0) / 4.5);
    }

    /** How strong the lightning is that tears out of the heart at tick {@code age} (0: none then): as they meet, on every beat, a little between them; {@code won}: the winner's alone, thicker and thicker. */
    public static double bolts(long age, boolean won) {
        if (age == 0) {
            return 3.0;
        }
        if (age < INTRO) {
            return age == 14 ? 1.7 : 0.0;
        }
        long since = (age - INTRO) % BEAT;
        return since == 0 ? 2.6 : since == 11 ? 1.1 : won && since % 5 == 0 ? 1.7 : 0.0;
    }

    /** How far the day darkens over a clash of {@code might}, {@code age} ticks in; {@code burst} ticks since it burst (below 0: not yet). */
    public static double gloom(double age, double might, double burst) {
        double falls = Math.min(1.0, Math.max(0.0, age) / 20.0);
        double lifts = burst < 0.0 ? 1.0 : Math.max(0.0, 1.0 - burst / 22.0);
        return Math.min(0.5, 0.2 + 0.2 * Math.max(0.0, might)) * falls * lifts;
    }

    /** The bubble: half the gap between them and this much more, at least {@link #BUBBLE_LEAST}. */
    public static final double BUBBLE_MARGIN = 8.0;
    public static final double BUBBLE_LEAST = 14.0;
    /** How near the bubble's skin a body must come to be blasted (inside it, or within this of it). */
    public static final double SKIN = 2.0;
    /** A body the wind blasts: its speed (blocks a tick, level) and how long it flies through everything. */
    public static final double BLAST_SPEED = 2.6;
    public static final int BLAST_TICKS = 14;
    /** How long a blasted body lies (ticks). */
    public static final int BLAST_DOWN = 70;
    /** The loser, sent flying: speed and flight. */
    public static final double THROW_SPEED = 3.2;
    /**
     * 4.8.1: a thrown body ploughs level through the blocks in its way: its
     * speed (blocks a tick) is kept by {@link #PLOUGH_DRAG} a tick and loses {@link #breakCost} for each block it smashes; at
     * {@link #PLOUGH_STOP} it is down, in its crater (server/ConquerorClash.plough). At most {@link #PLOUGH_MOST} ticks.
     */
    public static final double PLOUGH_DRAG = 0.93;
    public static final double PLOUGH_STOP = 0.3;
    public static final int PLOUGH_MOST = 80;

    /** The speed a smashed block of {@code hardness} takes from the body (dirt 0.035, stone 0.065, obsidian-hard ones at most 0.17). */
    public static double breakCost(double hardness) {
        return 0.02 + 0.03 * Math.max(0.0, Math.min(5.0, hardness));
    }

    /**
     * How far (blocks) a body thrown at {@code speed} ploughs through ground of {@code hardness} where it smashes {@code perBlock} blocks
     * for each block it goes (0: open air).
     */
    public static double ploughed(double speed, double hardness, double perBlock) {
        double v = speed;
        double went = 0.0;
        for (int tick = 0; tick < PLOUGH_MOST && v > PLOUGH_STOP; tick++) {
            double moved = 0.0;
            while (moved < v && v > PLOUGH_STOP) {
                double step = Math.min(0.5, v - moved);
                v -= breakCost(hardness) * perBlock * step;
                moved += step;
            }
            went += moved;
            v *= PLOUGH_DRAG;
        }
        return went;
    }
    // 4.4.6: what follows the bar reaching a side (the shatter, the winner's cut-in, the bubble's explosion) is haki/ClashFinale's

    private ConquerorClashRules() {
    }

    /**
     * Whether a release held {@code releaseHeld} ticks meets a charge held {@code chargeHeld} ticks {@code distance} apart: the release
     * reaches the one charging (within its own radius; the charge, however small, is a will set against it).
     */
    public static boolean clashes(long releaseHeld, long chargeHeld, double distance, double releaseRadius, double chargeRadius) {
        return releaseHeld >= HOLD_LEAST && chargeHeld >= CHARGE_LEAST && distance <= releaseRadius;
    }

    /**
     * Whether a release and a charge begin a clash: {@link #clashes}, the two hostile to each other (crewmates and allies never clash
     * their wills), neither already in a clash.
     */
    public static boolean begins(long releaseHeld, long chargeHeld, double distance, double releaseRadius, double chargeRadius,
                                 boolean hostile, boolean eitherBusy) {
        return hostile && !eitherBusy && clashes(releaseHeld, chargeHeld, distance, releaseRadius, chargeRadius);
    }

    /**
     * Where the two Haki meet along A to B (0 at A, 1 at B). 4.7.1: always the middle, however the two stand (it slid toward the one
     * losing; the bar shows who is winning). {@code v} is kept for the callers.
     */
    public static double meeting(double v) {
        return 0.5;
    }

    /** The bubble's radius round the middle of the two, {@code gap} apart. */
    public static double bubble(double gap) {
        return Math.max(BUBBLE_LEAST, gap / 2.0 + BUBBLE_MARGIN);
    }

    /** Whether a body {@code distance} from the bubble's middle is caught by its wind. */
    public static boolean caught(double distance, double radius) {
        return distance <= radius + SKIN;
    }

    /**
     * 4.6.9: the loser's stun is a quarter more than the most a Conqueror's
     * release fells for (it was double), and the blow takes {@link #LOSER_DAMAGE} of their health.
     */
    public static final double LOSER_STUN = 1.25;
    /** The share of the loser's most health the winner's blow takes (never all of it: {@link #loserDamage}). */
    public static final float LOSER_DAMAGE = 0.3F;

    public static int loserStun() {
        return (int) Math.round(LOSER_STUN * ConquerorStun.HOLD_MAX);
    }

    /**
     * The loser's stun; a player beaten by another player or by a warlord ({@code fair}) lies no longer than
     * {@link #PVP_STUN}: one lost clash is never the end of the fight, the loser gets up and fights on.
     */
    public static int loserStun(boolean fair) {
        int most = loserStun();
        return fair ? Math.min(PVP_STUN, most) : most;
    }

    /** The winner's blow on a loser of {@code maxHealth} with {@code health} left: a share of their most, never below half a heart left. */
    public static float loserDamage(float maxHealth, float health) {
        return Math.max(0.0F, Math.min(LOSER_DAMAGE * maxHealth, health - 1.0F));
    }

    static double clamp(double x, double lo, double hi) {
        return Math.max(lo, Math.min(hi, x));
    }
}
