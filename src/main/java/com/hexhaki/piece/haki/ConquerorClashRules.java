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
 * LightningTests). Two players (or a player and Shanks) who let out and charge a Conqueror's release held 2 seconds or more within each
 * other's release range collide: a massive pressure wave between them, both colours' lightning flying out of the precise point of
 * collision, the two held in one spherical bubble whose wind blasts away anything coming near its skin, then a contest of wills; the
 * winner sends the loser flying.
 *
 * <p>6.2.6 (THE WILL OF BATTLE, stage 6): the contest is no longer M1 tapping (it rewarded clicking speed, autoclickers and hardware) but
 * the Battle of Wills, a timing contest ({@link BattleOfWills}): {@link BattleOfWills#OPPORTUNITIES} timing opportunities after the
 * {@link #INTRO}, one attempt each, server-timed. Hostile parties only ({@link #begins}); the aftermath bounded in PvP
 * ({@link #loserStun}: the loser is up within {@link #PVP_STUN} ticks, then protected from the winner's follow-ups {@link #PROTECT}
 * ticks); a draw throws both apart ({@link #DRAW_SPEED}) and fells neither.
 */
public final class ConquerorClashRules {
    /** Ticks G must have been held (2 seconds) for a release, and the other's charge, to clash. */
    public static final int HOLD_LEAST = 40;
    /** The collision: the impact, the pressure wave, the bar and the lane filling in, before the contest begins. */
    public static final int INTRO = 30;
    /** The contest itself, the latency bound included: then it is decided. */
    public static final int GAME_MOST = BattleOfWills.LENGTH + BattleOfWills.LATENCY_MOST;
    /** In PvP the loser is down no longer than this (ticks), then free; the winner's follow-ups are softened this long after. */
    public static final int PVP_STUN = 60;
    public static final int PROTECT = 40;
    /** A draw: both thrown apart this fast (blocks a tick, level, through nothing) for this long, down this long. */
    public static final double DRAW_SPEED = 1.6;
    public static final int DRAW_TICKS = 8;
    public static final int DRAW_DOWN = 20;

    /** The bubble: half the gap between them and this much more, at least {@link #BUBBLE_LEAST}. */
    public static final double BUBBLE_MARGIN = 5.0;
    public static final double BUBBLE_LEAST = 8.0;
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

    /** Whether a release held {@code releaseHeld} ticks meets a charge held {@code chargeHeld} ticks {@code distance} apart. */
    public static boolean clashes(long releaseHeld, long chargeHeld, double distance, double releaseRadius, double chargeRadius) {
        return releaseHeld >= HOLD_LEAST && chargeHeld >= HOLD_LEAST && distance <= Math.min(releaseRadius, chargeRadius);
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
     * release of the winner's alignment fells for (it was double), and the blow takes {@link #LOSER_DAMAGE} of their health.
     */
    public static final double LOSER_STUN = 1.25;
    /** The share of the loser's most health the winner's blow takes (never all of it: {@link #loserDamage}). */
    public static final float LOSER_DAMAGE = 0.3F;

    public static int loserStun(int winnerAlignment) {
        return (int) Math.round(LOSER_STUN * ConquerorStun.most(winnerAlignment));
    }

    /**
     * 6.2.6: the loser's stun, by the winner's alignment; between two players no more than {@link #PVP_STUN} (one won clash is never an
     * automatic victory: the loser gets up and fights on).
     */
    public static int loserStun(int winnerAlignment, boolean pvp) {
        int most = loserStun(winnerAlignment);
        return pvp ? Math.min(PVP_STUN, most) : most;
    }

    /** The winner's blow on a loser of {@code maxHealth} with {@code health} left: a share of their most, never below half a heart left. */
    public static float loserDamage(float maxHealth, float health) {
        return Math.max(0.0F, Math.min(LOSER_DAMAGE * maxHealth, health - 1.0F));
    }

    static double clamp(double x, double lo, double hi) {
        return Math.max(lo, Math.min(hi, x));
    }
}
