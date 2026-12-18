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
package com.hexhaki.piece.fleet;

/**
 * 6.0.8: a whirlpool's rules (pure; FleetTests.whirlpools). A whirlpool forms on the open sea well ahead of a ship under sail
 * ({@link #AHEAD}, never under her), so whoever sails her sees it gather and has time to steer clear. It is {@link #RADIUS} blocks
 * across its reach. A ship inside it is carried round it ({@link #swirl}), drawn in toward its eye ({@link #pull}) and spun about
 * ({@link #spin}), and her hull is wrung ({@link #wrench}); all four grow toward the eye.
 *
 * <p>Getting out is hard but possible: a ship that sails straight in can still come about and get out under full sail in its outer
 * part ({@link #ESCAPE}); deeper, only one already heading out gets away, and near the eye none does (the pull outruns her best way
 * and the spin her best turn). The sea's ships steer round a whirlpool they see ahead (FleetShip.clearAhead); a swimmer or anything
 * afloat in it is drawn round and down.
 */
public final class WhirlRules {
    /** Its reach (blocks from its middle) and its eye's (the dark middle). */
    public static final double RADIUS = 30.0;
    public static final double EYE = 4.0;
    /** How long it takes to form (ticks), how long it lasts in all, how long it takes to die away at the end. */
    public static final int FORM = 200;
    public static final int LIFE = 3600;
    public static final int FADE = 240;
    /** Where it forms: this far ahead of the ship's middle along her heading, give or take AHEAD_SPREAD, up to SIDE to either side. */
    public static final double AHEAD = 84.0;
    public static final double AHEAD_SPREAD = 8.0;
    public static final double SIDE = 14.0;
    /** The sea under it: at least this deep everywhere across its reach (blocks). */
    public static final int DEPTH = 6;
    /**
     * How often a ship under sail is a chance for one (ticks of sailing, once a ship however many sail her), the chance by the weather,
     * none within APART blocks of another: a rare sight, about one an hour and a half of sailing in fair weather, one in twenty minutes
     * in a thunderstorm.
     */
    public static final int TRY_EVERY = 3600;
    public static final double CHANCE_CLEAR = 0.03;
    public static final double CHANCE_RAIN = 0.07;
    public static final double CHANCE_THUNDER = 0.15;
    public static final double APART = 320.0;
    /** The current at its rim and at its eye (blocks a tick): round it, and in toward the eye. */
    public static final double SWIRL_RIM = 0.04;
    public static final double SWIRL_EYE = 0.28;
    public static final double PULL_RIM = 0.02;
    public static final double PULL_EYE = 0.2;
    /** The turn it gives a ship at its rim and at its eye (radians a tick; a ship's own best turn is ShipMotion.MAX_TURN). */
    public static final double SPIN_RIM = Math.toRadians(0.25);
    public static final double SPIN_EYE = Math.toRadians(2.6);
    /** Her hull wrung each second at its rim and at its eye (shares of her whole hull). */
    public static final double WRENCH_RIM = 0.002;
    public static final double WRENCH_EYE = 0.03;
    /** How the current, the turn and the wringing grow from the rim to the eye (by the depth to this power). */
    public static final double GROWTH = 1.6;
    /**
     * How deep in a ship sailing straight into it can still turn and get out under full sail (of the way from the rim, 0, to the eye,
     * 1); deeper, only a ship already heading out gets away. FleetTests.whirlpools sails it.
     */
    public static final double ESCAPE = 0.3;

    private WhirlRules() {
    }

    /** How strong it is (0 to 1) {@code age} ticks old: gathering over FORM, full, dying away over the last FADE of LIFE. */
    public static double strength(int age) {
        if (age <= 0 || age >= LIFE) {
            return 0.0;
        }
        double form = smooth(Math.min(1.0, age / (double) FORM));
        double fade = smooth(Math.min(1.0, (LIFE - age) / (double) FADE));
        return Math.min(form, fade);
    }

    /** How deep in it (0 at its rim and beyond, 1 at its eye and within) a point {@code distance} blocks from its middle is. */
    public static double depth(double distance, double strength) {
        double reach = RADIUS * (0.35 + 0.65 * strength);
        if (distance >= reach) {
            return 0.0;
        }
        double eye = EYE * strength;
        return Math.max(0.0, Math.min(1.0, (reach - distance) / Math.max(1.0E-6, reach - eye)));
    }

    /** The current round it at depth {@code f} (blocks a tick). */
    public static double swirl(double f) {
        return f <= 0.0 ? 0.0 : SWIRL_RIM + (SWIRL_EYE - SWIRL_RIM) * Math.pow(f, GROWTH);
    }

    /** The current in toward its eye at depth {@code f} (blocks a tick). */
    public static double pull(double f) {
        return f <= 0.0 ? 0.0 : PULL_RIM + (PULL_EYE - PULL_RIM) * Math.pow(f, GROWTH);
    }

    /** The turn it gives a ship at depth {@code f} (radians a tick). */
    public static double spin(double f) {
        return f <= 0.0 ? 0.0 : SPIN_RIM + (SPIN_EYE - SPIN_RIM) * Math.pow(f, GROWTH);
    }

    /** Her hull's share wrung each second at depth {@code f}. */
    public static double wrench(double f) {
        return f <= 0.0 ? 0.0 : WRENCH_RIM + (WRENCH_EYE - WRENCH_RIM) * Math.pow(f, GROWTH);
    }

    /**
     * Its push on a ship's middle at (x, z) this tick, into {@code out}: {dx, dz, dyaw} (blocks, blocks, radians), for a whirlpool at
     * (cx, cz) turning {@code turn} (+1: as a ship's yaw grows, -1 the other way) at {@code strength}. Nothing beyond its reach.
     */
    public static void push(double cx, double cz, int turn, double strength, double x, double z, double[] out) {
        double rx = x - cx;
        double rz = z - cz;
        double d = Math.sqrt(rx * rx + rz * rz);
        double f = depth(d, strength);
        if (f <= 0.0 || d < 1.0E-6) {
            out[0] = 0.0;
            out[1] = 0.0;
            out[2] = f > 0.0 ? turn * spin(f) * strength : 0.0;
            return;
        }
        double ux = rx / d;
        double uz = rz / d;
        // round it: a yaw growing turns (-sin, cos) toward (-cos, -sin), so the way round is (-z, x)
        double tx = -uz * turn;
        double tz = ux * turn;
        double s = swirl(f) * strength;
        double p = Math.min(pull(f) * strength, d);
        out[0] = tx * s - ux * p;
        out[1] = tz * s - uz * p;
        out[2] = turn * spin(f) * strength;
    }

    /** Where it forms for a ship at (x, z) heading {@code yaw} (radians), by two rolls in [0, 1): {x, z}. */
    public static double[] ahead(double x, double z, double yaw, double roll, double roll2) {
        double d = AHEAD + (roll * 2.0 - 1.0) * AHEAD_SPREAD;
        double side = (roll2 * 2.0 - 1.0) * SIDE;
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        return new double[] {x + fx * d - fz * side, z + fz * d + fx * side};
    }

    /** The chance of one a try, by the weather. */
    public static double chance(boolean raining, boolean thundering) {
        return thundering ? CHANCE_THUNDER : raining ? CHANCE_RAIN : CHANCE_CLEAR;
    }

    static double smooth(double u) {
        return u * u * (3.0 - 2.0 * u);
    }
}
