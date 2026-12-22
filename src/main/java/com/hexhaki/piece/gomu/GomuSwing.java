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
package com.hexhaki.piece.gomu;

import com.hexhaki.piece.ito.SkyPhysics;

/**
 * How a body moves on the Swing's rubber arm, a tick at a time (client/gomu/GomuFx moves the user's own body by it; the tests check it):
 * a pendulum on ito/SkyPhysics' numbers, the arm drawing itself short enough to lift the feet off the ground; or straight to the grip (a
 * tap of the key, a grip no higher than the body); and the flight after letting go, the swing's speed kept.
 *
 * <p>The body's point is its shoulder ({@link #SHOULDER} over the feet); velocities in blocks a tick.
 */
public final class GomuSwing {
    private GomuSwing() {
    }

    public static final double SHOULDER = 1.3;
    /** The swing's lowest point keeps the feet this far off the ground. */
    public static final double CLEAR = 1.6;
    public static final double SHORTEST = 3.0;
    /** The arm shortens so much a tick by itself, and with Space held. */
    public static final double TIGHTEN = 0.32;
    public static final double REEL = 0.55;
    /** The first pull as the hand catches, along the flat way to the grip and up. */
    public static final double CATCH = 0.3;
    public static final double HOP = 0.32;
    /** A key's push a tick; without one the swing keeps itself going a little. */
    public static final double PUMP = 0.034;
    public static final double DRAG = 0.997;
    /** Straight to the grip: from this speed, gaining, to this, and how near it ends. */
    public static final double ZIP_FROM = 0.5;
    public static final double ZIP_GAIN = 0.16;
    public static final double ZIP_MOST = 1.9;
    public static final double ZIP_NEAR = 1.5;
    /** Let go: the speed kept (a little more of it) and the lift, the most there may be; pushed along in the air so much. */
    public static final double FLING = 1.15;
    public static final double FLING_UP = 0.16;
    public static final double FLING_MOST = 1.9;
    public static final double STEER = 0.028;
    public static final double FLY_GRAVITY = 0.072;
    public static final double FLY_DRAG = 0.992;

    /** Whether a grip can be swung on: higher than the shoulder by enough. */
    public static boolean swings(double shoulderY, double gripY) {
        return gripY - shoulderY > 2.0;
    }

    /** How long the arm wants to be with its grip {@code gap} away at {@code gripY}, over ground at {@code groundY} (NaN: none near). */
    public static double wanted(double gap, double gripY, double groundY) {
        double want = gap * 0.96;
        if (!Double.isNaN(groundY)) {
            want = Math.min(want, gripY - (groundY + CLEAR + SHOULDER));
        }
        return Math.max(SHORTEST, want);
    }

    /** The arm's length a tick on: drawn toward {@code want}, or in for good with {@code reel}. */
    public static double tighten(double length, double want, boolean reel) {
        if (reel) {
            return Math.max(SHORTEST * 0.7, length - REEL);
        }
        return length > want ? Math.max(want, length - TIGHTEN) : length;
    }

    /** The hand has just caught hold: the body plucked toward the grip. */
    public static void caught(double[] h, double[] v, double[] grip, boolean ground) {
        double dx = grip[0] - h[0];
        double dz = grip[2] - h[2];
        double l = Math.sqrt(dx * dx + dz * dz);
        if (l > 1.0E-6) {
            v[0] += dx / l * CATCH;
            v[2] += dz / l * CATCH;
        }
        v[1] = Math.max(v[1], ground ? HOP : v[1]);
    }

    /** One tick swinging: the flat push ({@code px}, {@code pz}) a unit way or nothing. */
    public static void swing(double[] h, double[] v, double[] grip, double length, double px, double pz, boolean sprint) {
        PUSH[0] = px * PUMP * (sprint ? 1.4 : 1.0);
        PUSH[1] = 0.0;
        PUSH[2] = pz * PUMP * (sprint ? 1.4 : 1.0);
        SkyPhysics.swing(h, v, grip, length, PUSH, DRAG, true);
    }

    private static final double[] PUSH = new double[3];

    /** One tick straight to the grip, {@code t} ticks in; whether the body has come to it. */
    public static boolean zip(double[] h, double[] v, double[] grip, int t) {
        double dx = grip[0] - h[0];
        double dy = grip[1] - h[1];
        double dz = grip[2] - h[2];
        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (d <= ZIP_NEAR) {
            return true;
        }
        double go = Math.min(d - ZIP_NEAR * 0.8, Math.min(ZIP_MOST, ZIP_FROM + ZIP_GAIN * t));
        v[0] = dx / d * go;
        v[1] = dy / d * go;
        v[2] = dz / d * go;
        return false;
    }

    /** At the grip: up and onto it. */
    public static void arrive(double[] v) {
        double l = Math.sqrt(v[0] * v[0] + v[2] * v[2]);
        double keep = l > 1.0E-6 ? Math.min(0.4, l) / l : 0.0;
        v[0] *= keep;
        v[1] = 0.52;
        v[2] *= keep;
    }

    /** Let go of the grip: the swing's speed flung on. */
    public static void fling(double[] v) {
        for (int k = 0; k < 3; k++) {
            v[k] *= FLING;
        }
        if (v[1] > -0.4) {
            v[1] += FLING_UP;
        }
        clamp(v, FLING_MOST);
    }

    /** One tick flying on after it, steered by a flat way or nothing. */
    public static void fly(double[] v, double px, double pz) {
        v[0] = v[0] * FLY_DRAG + px * STEER;
        v[2] = v[2] * FLY_DRAG + pz * STEER;
        v[1] = Math.max(-2.2, v[1] - FLY_GRAVITY);
        double flat = Math.sqrt(v[0] * v[0] + v[2] * v[2]);
        if (flat > FLING_MOST) {
            v[0] *= FLING_MOST / flat;
            v[2] *= FLING_MOST / flat;
        }
    }

    static void clamp(double[] v, double most) {
        double l = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        if (l > most) {
            for (int k = 0; k < 3; k++) {
                v[k] *= most / l;
            }
        }
    }
}
