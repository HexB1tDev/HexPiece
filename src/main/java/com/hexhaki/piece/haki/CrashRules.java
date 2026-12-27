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
 * A body thrown by a clash (server/ConquerorClash): how it goes, what it goes over and what stops it. It flies level and goes through
 * nothing: a step no higher than a block it skims over, losing a little of its speed; anything higher is a wall, and it crashes into it
 * (server/Crashes: dust, rubble and a shake as hard as it came). Pure: how a body moves in the world is a {@link Body}.
 */
public final class CrashRules {
    /** S2CUoFx's kind: {@code user} came to a wall at x, y, z; a: the way out of it; by: its feet's height below y; size: the cloud (0: none). */
    public static final int FX = 1070;

    /** The highest step it goes over (blocks), and the speed each one costs it (blocks a tick). */
    public static final double CLIMB = 1.05;
    public static final double CLIMB_COST = 0.12;
    /** It is moved this far at a time (blocks), and has met something where it came less than {@link #MET} of the way. */
    static final double STEP = 0.9;
    static final double MET = 0.6;

    /** Slower than {@link #SOFT} (blocks a tick) it only comes to a stop; from {@link #HARD} on it crashes as hard as anybody can. */
    public static final double SOFT = 0.4;
    public static final double HARD = 3.0;

    private CrashRules() {
    }

    /** A body in the world: moved as far as what is about it lets it go. */
    public interface Body {
        void move(double x, double y, double z);

        /** Put back where it was. */
        void back(double x, double y, double z);

        double x();

        double y();

        double z();
    }

    /** How a tick of a throw went: the steps it went over, and whether a wall stopped it. */
    public record Went(int climbed, boolean crashed) {
    }

    /** {@code body} goes {@code far} blocks along the level way ({@code ux}, {@code uz}) (one long), over steps, up to a wall. */
    public static Went go(Body body, double ux, double uz, double far) {
        int climbed = 0;
        for (double gone = 0.0; gone < far - 1.0E-6; ) {
            double step = Math.min(STEP, far - gone);
            double came = along(body, ux, uz, step);
            if (came < step * MET) {
                double left = step - Math.max(0.0, came);
                double x = body.x();
                double y = body.y();
                double z = body.z();
                body.move(0.0, CLIMB, 0.0);
                if (body.y() - y < 0.05 || along(body, ux, uz, left) < left * MET) {
                    body.back(x, y, z);
                    return new Went(climbed, true);
                }
                body.move(0.0, y - body.y(), 0.0); // down onto what it went over
                climbed++;
            }
            gone += step;
        }
        return new Went(climbed, false);
    }

    /** {@code body} moved {@code step} along the way: how far it came. */
    private static double along(Body body, double ux, double uz, double step) {
        double x = body.x();
        double z = body.z();
        body.move(ux * step, 0.0, uz * step);
        return (body.x() - x) * ux + (body.z() - z) * uz;
    }

    /** How hard a body going {@code speed} crashes: 0 (it only stops) to 1. */
    public static double force(double speed) {
        return Math.max(0.0, Math.min(1.0, (speed - SOFT) / (HARD - SOFT)));
    }

    /** The cloud of dust it knocks out of the wall (its radius, blocks). */
    public static double cloud(double force) {
        return 1.6 + 2.6 * force;
    }

    /** How far off the shake is felt (blocks, fading with the distance), how hard, and how long (ticks). */
    public static double shakeReach(double force) {
        return 14.0 + 22.0 * force;
    }

    public static float shake(double force) {
        return (float) (0.4 + 0.8 * force);
    }

    public static int shakeTicks(double force) {
        return 8 + (int) Math.round(12.0 * force);
    }
}
