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

import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressConfig;

/**
 * Visual Haki's foresight: what is seen of a fight before it happens. A blow is seen on its way, and when it lands; whoever means the
 * player harm is seen where they will stand in a moment. Nobody is ever seen through a wall: the sight needs a clear line to them
 * (server/Foreseer works it out, client/haki/ForesightFx and Echoes show it).
 *
 * <p>All of it grows with every point in Visual, in a straight line to its value at the attribute's cap; Future Sight takes it further.
 */
public final class Foresight {
    /** How long before it lands a blow is seen (ticks): with the first point, at the cap, and with Future Sight at the cap. */
    public static final int AHEAD_LEAST = 10;
    public static final int AHEAD_MOST = 24;
    public static final int AHEAD_FUTURE = 12;
    /** How far off anybody is seen (blocks). */
    public static final double RANGE_LEAST = 14.0;
    public static final double RANGE_MOST = 32.0;
    public static final double RANGE_FUTURE = 10.0;
    /** How far ahead of somebody their echo walks (ticks). */
    public static final int ECHO_LEAST = 6;
    public static final int ECHO_MOST = 14;
    public static final int ECHO_FUTURE = 8;
    /** How many are seen at once. */
    public static final int MOST_LEAST = 3;
    public static final int MOST_MOST = 8;
    public static final int MOST_FUTURE = 4;
    /** An echo nearer its body than this is not worth showing (blocks). */
    public static final double STIRS = 0.8;
    /** The sharpest a walk is thought to bend (radians a tick), and how much of its bend is left a tick later. */
    static final double BEND = Math.toRadians(11.0);
    static final double STRAIGHTENS = 0.97;
    /** What the air leaves of a body's speed every tick. */
    static final double AIR = 0.91;
    /** Somebody further off than this many ticks' walk may yet be outrun: no blow of theirs is told of. */
    static final double COMING = 12.0;
    /** Past a blow's reach a body is still caught by it (blocks): half its own width and the blow's own thickness. */
    public static final double EDGE = 0.35;

    private Foresight() {
    }

    /** How far {@code points} are toward the cap (0 to 1). */
    public static double share(int points) {
        return Math.max(0.0, Math.min(1.0, points / (double) ProgressConfig.get().cap(Attribute.VISUAL)));
    }

    public static int ahead(int points, boolean future) {
        return (int) Math.round(grown(AHEAD_LEAST, AHEAD_MOST, points)) + (future ? AHEAD_FUTURE : 0);
    }

    public static double range(int points, boolean future) {
        return grown(RANGE_LEAST, RANGE_MOST, points) + (future ? RANGE_FUTURE : 0.0);
    }

    public static int echo(int points, boolean future) {
        return (int) Math.round(grown(ECHO_LEAST, ECHO_MOST, points)) + (future ? ECHO_FUTURE : 0);
    }

    public static int most(int points, boolean future) {
        return (int) Math.round(grown(MOST_LEAST, MOST_MOST, points)) + (future ? MOST_FUTURE : 0);
    }

    private static double grown(double least, double most, int points) {
        return least + (most - least) * share(points);
    }

    /**
     * A walk carried on: whoever went {@code (vx, vz)} a tick lately and {@code (wx, wz)} a tick just before that, {@code span} ticks
     * between the two, {@code ticks} from now. Someone circling goes on round, less and less sharply; someone on a line goes on along it.
     */
    public static double[] steer(double vx, double vz, double wx, double wz, double span, double ticks) {
        double pace = Math.hypot(vx, vz);
        if (pace < 1.0E-4) {
            return new double[] {0.0, 0.0};
        }
        double turn = 0.0;
        if (Math.hypot(wx, wz) > pace * 0.4) {
            turn = Math.atan2(wx * vz - wz * vx, wx * vx + wz * vz) / Math.max(1.0, span);
            // a sudden about-turn is a new line, not the start of a circle
            turn = Math.abs(turn) > BEND * 2.0 ? 0.0 : Math.max(-BEND, Math.min(BEND, turn));
        }
        double way = Math.atan2(vz, vx) + turn * span * 0.5;
        double x = 0.0;
        double z = 0.0;
        for (double t = 0.0; t < ticks - 1.0E-6; t += 1.0) {
            double step = Math.min(1.0, ticks - t);
            way += turn * step;
            turn *= STRAIGHTENS;
            x += Math.cos(way) * pace * step;
            z += Math.sin(way) * pace * step;
        }
        return new double[] {x, z};
    }

    /** A throw or a leap carried on: {@code (vx, vz)} a tick, slowed by the air, {@code ticks} from now. */
    public static double[] drift(double vx, double vz, double ticks) {
        double way = (1.0 - Math.pow(AIR, Math.max(0.0, ticks))) / (1.0 - AIR);
        return new double[] {vx * way, vz * way};
    }

    /**
     * When (ticks from now) a body {@code distance} off, the gap closing by {@code closing} blocks a tick, strikes: once it is within
     * {@code reach} and its arm is ready again in {@code ready} ticks. Below zero: it is not coming, or is still too far to tell ({@link #COMING}).
     */
    public static double strikes(double distance, double reach, double closing, double ready) {
        double gap = distance - reach;
        if (gap <= 0.0) {
            return Math.max(0.0, ready);
        }
        double comes = closing < 0.03 ? Double.MAX_VALUE : gap / closing;
        return comes > COMING ? -1.0 : Math.max(comes, ready);
    }

    /** Whether a blow reaching {@code reach} blocks catches a body {@code distance} off. */
    public static boolean caught(double distance, double reach) {
        return distance <= reach + EDGE;
    }

    /** The seconds {@code ticks} are, as the log tells them. */
    public static String seconds(int ticks) {
        return String.format(java.util.Locale.ROOT, "%.1f s", ticks / 20.0);
    }
}
