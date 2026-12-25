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
package com.hexhaki.piece.landing;

import com.hexhaki.piece.fleet.SeaBattle;

/**
 * A blockaded island (pure; BlockadeTests): from {@link #FROM} on, Marine warships lie off the shore where the player is and follow them round
 * it; whoever the island is hot for and puts to sea is hailed and, if they sail on, fired on. From {@link #SHELLS_FROM} on, every warship in
 * reach shells the place where the player was last seen, after her alarm bell, the first shells wide and each nearer than the last. Shells
 * are lobbed: a small charge at a steep angle, so that they come down over hills and roofs, seconds after the boom. They break no block and
 * hurt nobody of the town: only who they are meant for, and pirates and monsters.
 *
 * <p>Sinking the ships opens the way for a while. The dark hides a boat better than the day.
 */
public final class BlockadeRules {
    /** The levels of heat from which ships close in, and from which they shell the shore. */
    public static final int FROM = 3;
    public static final int SHELLS_FROM = 4;
    /** How often a ship is sent for while one is wanting, and how long the way stays open after one is sunk (ticks). */
    public static final int SENDS_EVERY = 200;
    public static final int AGAIN = 4800;
    /** Where she lies: this far out from the player at least and at most, and this far off the first water deep enough for her (blocks). */
    public static final double LEAST = 40.0;
    public static final double MOST = 136.0;
    public static final double OFF = 20.0;
    /** She sails to and fro along the shore this far either way, and turns this near the end of it (blocks). */
    public static final double BEAT = 30.0;
    public static final double TURNS = 9.0;
    /** How far to either side of the straight way out two of them lie (degrees). */
    static final double APART = 40.0;
    /** How far her lookout makes out somebody at sea, by day and by night (blocks), and how much further one already sighted. */
    public static final double DAY = 96.0;
    public static final double NIGHT = 48.0;
    public static final double KEEPS = 1.25;
    /** From her hail to her first shot (ticks). */
    public static final int HAILS = 120;
    /** Out of her sight, or hove to, this long (ticks), and the next time she hails them again before she fires. */
    public static final int FORGETS = 1200;
    /** Afloat in this many looks in a row (one every half second), somebody is at sea, and not only jumping about on a pier. */
    public static final int AFLOAT = 4;

    /** From her alarm bell to the first shell's shot (ticks), the bell's strokes and the time between them. */
    public static final int ALARM = 70;
    public static final int STROKES = 6;
    public static final int STROKE_EVERY = 8;
    /** The longest a shelling lasts, whatever holds her guns (ticks). */
    public static final int LASTS = 700;
    /** The angle a shell leaves at (degrees), and how near and how far it can be thrown (blocks). */
    public static final double LOB = 50.0;
    public static final double NEAR = 44.0;
    public static final double FAR = 150.0;
    /** Never a shell while one of their own is this near the place (blocks). */
    public static final double SPARES = 13.0;
    /** How far from it the first shells come down, and the last (blocks). */
    static final double WIDE = 17.0;
    static final double CLOSE = 5.0;
    /** A shell is heard coming this long before it lands (ticks). */
    public static final int WHISTLE = 26;
    /** How far round the place the town takes fright at the bell (blocks). */
    public static final double FRIGHTENS = 36.0;

    private BlockadeRules() {
    }

    /** How many ships lie off the shore at {@code level}. */
    public static int ships(int level) {
        return level < FROM ? 0 : level == FROM ? 1 : 2;
    }

    /** The size of the {@code i}th of them (her hull's tier): cutters, with a brig among them from the fourth level on, two at the fifth. */
    public static int tier(int level, int i) {
        return level >= 5 || level == 4 && i == 0 ? 2 : 1;
    }

    /** The way (degrees off the straight way out to sea) of the {@code i}th of {@code of} ships. */
    public static double aside(int i, int of) {
        return of <= 1 ? 0.0 : (i % 2 == 0 ? -1.0 : 1.0) * APART;
    }

    /** How far a lookout sees somebody at sea. */
    public static double sight(boolean dark, boolean sighted) {
        return (dark ? NIGHT : DAY) * (sighted ? KEEPS : 1.0);
    }

    /** How long after one shelling before the next (ticks). */
    public static int every(int level) {
        return level >= 5 ? 1500 : 2400;
    }

    /** The shells of one. */
    public static int shells(int level) {
        return level < SHELLS_FROM ? 0 : level >= 5 ? 9 : 6;
    }

    /** How far from the place shell {@code i} of {@code of} may come down (blocks): each nearer than the last. */
    public static double wide(int i, int of) {
        double u = of <= 1 ? 1.0 : Math.max(0.0, Math.min(1.0, i / (double) (of - 1)));
        return WIDE + (CLOSE - WIDE) * u;
    }

    /** Whether a gun {@code across} blocks from the place can throw a shell there. */
    public static boolean reaches(double across) {
        return across >= NEAR && across <= FAR;
    }

    /**
     * The charge: the speed (blocks a tick) at which a shell sent off at {@link #LOB} comes down {@code across} blocks away, {@code up}
     * blocks above the muzzle, on the ball's own flight; NaN where none does.
     */
    public static double charge(double across, double up) {
        double lo = 0.5;
        double hi = 3.6;
        if (!(SeaBattle.height(across, LOB, hi) >= up)) {
            return Double.NaN;
        }
        for (int i = 0; i < 32; i++) {
            double mid = (lo + hi) * 0.5;
            if (SeaBattle.height(across, LOB, mid) >= up) {
                hi = mid;
            } else {
                lo = mid;
            }
        }
        return hi;
    }

    /** The course (radians, Minecraft's yaw) of a ship at (x, z) for (tx, tz). */
    public static double course(double x, double z, double tx, double tz) {
        return Math.atan2(-(tx - x), tz - z);
    }
}
