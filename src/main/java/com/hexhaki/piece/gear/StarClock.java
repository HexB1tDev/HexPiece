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
package com.hexhaki.piece.gear;

import com.hexhaki.piece.gomu.GomuArm;
import com.hexhaki.piece.gomu.GomuClock;

/**
 * Star Gun in numbers (server/StarGun, client/gomu/GomuFx and the tests share them; pure, ticks and blocks): the arm drawn back behind
 * its user while the fist swells and gathers light ({@link #WIND}), thrown up to {@link #RANGE} blocks, stopped by the first body it
 * meets, which folds round it deeper and deeper ({@link #BEND}) until the fist goes through and it is flung away ({@link #THROUGH}), and
 * the arm's way back.
 */
public final class StarClock {
    public static final int WIND = 26;
    public static final double RANGE = 50.0;
    /** How long the body bends round the fist. */
    public static final int BEND = 50;
    /** How far past the body the fist goes as it lets go, how fast, and how long it rests there. */
    public static final double PAST = 3.4;
    public static final double THROUGH = 2.0;
    public static final double REST = 4.0;
    /** The fist's radius: wound up behind the shoulder, thrown, and going through. */
    public static final double WOUND = 0.46;
    public static final double FULL = 0.7;
    /** How far behind the shoulder the fist is drawn. */
    public static final double BEHIND = 2.3;
    /** How deep the fist presses into the body it bends (blocks). */
    public static final double DEEP = 1.5;
    /** The wobble left in the body once it is flung. */
    public static final double WOBBLE = 16.0;

    private StarClock() {
    }

    /** How long the fist takes from behind the shoulder past it, before it flies out. */
    public static final double SNAP = 1.4;

    /** How long the fist takes to go {@code reach} blocks out, from where it was drawn back. */
    public static double out(double reach) {
        return SNAP + 0.8 + reach / 10.0;
    }

    public static double back(double reach) {
        return 6.0 + reach / 7.0;
    }

    /** From the fist gone through (or landed on nothing) until the arm is back in its place. */
    public static double off(double reach) {
        return THROUGH + REST + back(reach) + GomuClock.JET_SETTLE;
    }

    /** How far the wind-up is (0 to 1). */
    public static double wound(double t) {
        return GomuClock.clamp(t / WIND, 0.0, 1.0);
    }

    /** The fist's place while it is wound up, from its shoulder: how far behind (negative: ahead), aside (away from the body) and up. */
    public static void drawn(double t, double[] out) {
        double u = GomuClock.clamp(t / (WIND * 0.7), 0.0, 1.0);
        double go = 1.0 - Math.pow(1.0 - u, 2.6);
        double tense = GomuClock.smooth((t - WIND * 0.45) / (WIND * 0.55));
        double last = GomuClock.smooth((t - WIND + 4.0) / 4.0);
        out[0] = -GomuClock.REST * (1.0 - go) + BEHIND * go + 0.35 * tense + 0.22 * last + 0.03 * tense * Math.sin(t * 2.7);
        out[1] = 0.62 * Math.sin(Math.PI * Math.min(1.0, u * 0.75)) + 0.03 * tense * Math.sin(t * 3.3 + 1.0);
        out[2] = 0.12 * go + 0.3 * tense + 0.03 * tense * Math.cos(t * 3.1);
    }

    /** The fist's radius while it is wound up: blown up in three breaths. */
    public static double swelling(double t) {
        double u = wound(t);
        double breaths = 3.0 * u;
        double whole = Math.floor(breaths);
        double grown = (whole + GomuClock.smooth(Math.min(1.0, (breaths - whole) * 1.6))) / 3.0;
        return GomuClock.HAND + (WOUND - GomuClock.HAND) * Math.min(1.0, grown);
    }

    /** How far ahead of the shoulder the fist is {@code t} after it was thrown {@code reach} blocks (negative: still behind it). */
    public static double fist(double t, double reach) {
        if (t < SNAP) {
            double u = GomuClock.clamp(t / SNAP, 0.0, 1.0);
            return -LET_GO[0] + (LET_GO[0] + GomuClock.PULLED) * u * u;
        }
        double u = GomuClock.clamp((t - SNAP) / (out(reach) - SNAP), 0.0, 1.0);
        return GomuClock.PULLED + (reach - GomuClock.PULLED) * (0.3 * (1.0 - (1.0 - u) * (1.0 - u)) + 0.7 * u);
    }

    /** How much of the way round from pointing back to pointing ahead the thrown fist still has (1 to 0), its place aside and up with it. */
    public static double turning(double t) {
        return 1.0 - GomuClock.smooth(t / SNAP);
    }

    /** Where the fist is as it is let go, fully drawn back ({@link #drawn}). */
    private static final double[] LET_GO = new double[3];

    static {
        drawn(WIND, LET_GO);
    }

    /** How deep the fist is in the body {@code t} after it landed on it (0 to {@link #DEEP}). */
    public static double pressed(double t) {
        double smack = 0.42 * (1.0 - Math.exp(-t / 0.9));
        double push = 0.58 * Math.pow(GomuClock.clamp(t / BEND, 0.0, 1.0), 1.35);
        return DEEP * (smack + push + trembling(t) * 0.05 * Math.sin(t * 2.6));
    }

    /** How hard everything trembles under the press (0 to 1): more and more. */
    public static double trembling(double t) {
        double u = GomuClock.clamp(t / BEND, 0.0, 1.0);
        return 0.25 * Math.exp(-t / 5.0) + u * u;
    }

    /** The fist's radius thrown ({@code t} since), pressing, going through. */
    public static double thrown(double t, double reach) {
        return WOUND + (FULL - WOUND) * GomuClock.smooth(t / (out(reach) * 0.6));
    }

    /** How far beyond the place it struck the fist is {@code t} after it went through, or on its way back (negative: from the shoulder). */
    public static double gone(double t, double reach, double past) {
        double from = reach;
        if (t < THROUGH) {
            double u = t / THROUGH;
            return from + past * (1.0 - (1.0 - u) * (1.0 - u) * (1.0 - u));
        }
        double a = t - THROUGH;
        if (a < REST) {
            return from + past;
        }
        double u = (a - REST) / back(reach);
        if (u < 1.0) {
            return GomuClock.PULLED + (from + past - GomuClock.PULLED) * (1.0 - Math.pow(u, 2.2));
        }
        return GomuClock.settle(a - REST - back(reach));
    }

    /** Its radius then: bulging as it goes through, small again as it comes home. */
    public static double shrinking(double t, double reach) {
        if (t < THROUGH + REST) {
            return FULL * (1.0 + 0.28 * Math.sin(Math.PI * GomuClock.clamp(t / (THROUGH + REST), 0.0, 1.0)));
        }
        double u = (t - THROUGH - REST) / (back(reach) * 0.8);
        return GomuClock.HAND + (FULL - GomuClock.HAND) * (1.0 - GomuClock.smooth(u));
    }

    /** How the arm hangs while the fist presses: taut, shivering. */
    public static void taut(double t, double reach, GomuArm.Shape shape) {
        shape.clear();
        shape.wave = 0.03 * trembling(t) + 0.12 * Math.exp(-t / 2.5);
        shape.waves = Math.max(2.0, Math.min(9.0, reach / 4.0));
        shape.phase = t * 2.9;
    }

    /** How it hangs once the fist is through and on its way back: slack, waving. */
    public static void slack(double t, double reach, double past, GomuArm.Shape shape) {
        shape.clear();
        double u = GomuClock.clamp((t - THROUGH - REST) / back(reach), 0.0, 1.0);
        double far = gone(t, reach, past);
        shape.wave = (0.04 + 0.42 * Math.sin(Math.PI * Math.min(1.0, u * 1.1))) * Math.min(1.0, far / 14.0);
        shape.by = -0.018 * far * Math.sin(Math.PI * u);
        shape.waves = Math.max(1.0, Math.min(5.0, far / 6.0));
        shape.phase = t * 1.9;
    }

    // ------------------------------------------------------------------------------------------------------ the body

    /**
     * Where a point of the body goes, {@code t} after the fist landed on it, in place: {@code p} right, up, ahead (along the blow) of its
     * feet; {@code at} how high the fist struck, {@code tall} the body's height. It folds over the fist as a rubber sheet over a ball:
     * what is near the blow is pushed along with it, and the rest, head and legs, lies round the fist and is left behind, trailing back
     * toward the striker, further the deeper the fist goes; the whole stretches as it does.
     */
    public static void fold(double t, double at, double tall, double[] p) {
        if (t < 0.0) {
            return;
        }
        double deep = pressed(t);
        double k = deep / DEEP;
        double size = GomuClock.clamp(tall / 1.8, 0.35, 3.0);
        double shake = trembling(t);
        double ball = FULL * 1.05 * Math.max(0.6, Math.min(1.0, size)) + 0.05 * size;
        double most = (1.5 + 0.12 * shake * Math.sin(t * 1.9)) * Math.min(1.0, k * 1.15) / Math.max(1.0, Math.sqrt(size));
        double x = p[0];
        double y = p[1] - at;
        double off = Math.sqrt(x * x * 0.5 + y * y);
        // everything squashed flat against the fist, and a little longer for it
        double z = p[2] * (1.0 - 0.45 * k);
        double along = off * (1.0 + 0.3 * k);
        double angle = Math.min(most, along / ball);
        double out = ball * Math.sin(angle);
        double lag = ball * (1.0 - Math.cos(angle));
        double rest = Math.max(0.0, along - ball * most);
        out += rest * Math.cos(most);
        lag += rest * Math.sin(most);
        // the ends whip about while the middle holds
        double whip = Math.min(1.0, rest / (0.6 * size)) * (0.1 * shake + 0.16 * Math.exp(-t / 5.0)) * size;
        double scale = off < 1.0E-6 ? 1.0 : out / off;
        // the thickness of what lies on the ball points away from its middle
        double nx = off < 1.0E-6 ? 0.0 : x * 0.7 / off;
        double ny = off < 1.0E-6 ? 0.0 : y / off;
        p[0] = x * (0.5 + 0.5 * scale) + nx * z * Math.sin(angle) + whip * 0.5 * Math.sin(t * 2.3 + y * 3.0);
        p[1] = at + y * scale + ny * z * Math.sin(angle) + whip * Math.sin(t * 2.9 + y * 2.0) * 0.5;
        p[2] = deep * Math.min(1.4, 0.7 + 0.3 * size) - lag + z * Math.cos(angle);
    }

    /** The body flung off the fist, {@code t} after: drawn out along its way, snapping short and long again until it is itself. */
    public static void wobble(double t, double tall, double[] p) {
        if (t < 0.0 || t >= WOBBLE) {
            return;
        }
        double k = Math.exp(-t / 4.0) * Math.cos(t * 0.95) * (1.0 - t / WOBBLE);
        double along = 1.0 + 0.9 * k;
        double across = 1.0 / Math.sqrt(Math.max(0.35, along));
        double mid = tall * 0.5;
        p[0] *= across;
        p[1] = mid + (p[1] - mid) * across;
        p[2] *= along;
    }
}
