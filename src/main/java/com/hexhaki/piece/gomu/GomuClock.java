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

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Nika fruit's base form in numbers, shared by the server (server/GomuMoves), every client (client/gomu/GomuFx) and the tests: Jet
 * Pistol's reach and the arm's place through its flight, the Rocket's grapple and flight, the Gatling's hands, the Swing's rope. Pure.
 * Times are ticks (parts of one too), lengths blocks.
 */
public final class GomuClock {
    private GomuClock() {
    }

    // ------------------------------------------------------------------------------------------------------ the effects' kinds

    /** network/S2CUoFx kinds of the base form (1000 to 1019). */
    public static final int FX = 1000;
    /** Jet Pistol wound up: id the arm (0 right, 1 left), by Haki on. */
    public static final int CHARGE = FX;
    /** Jet Pistol let go: ax ay az the way, size how far the fist goes, bx the charge, by Haki, bz whether a block stops it, id the arm. */
    public static final int FIRE = FX + 1;
    /** The Rocket's hands out to a body: id the body, by Haki, ticks how long until the user flies, size how far it was. */
    public static final int GRAB = FX + 2;
    /** The user flying along the arms. */
    public static final int FLY = FX + 3;
    /** The Rocket landing: x y z, the way, by Haki. */
    public static final int LAND = FX + 4;
    /** The Gatling: size its reach now (kept up to date), by Haki. */
    public static final int GATLING = FX + 5;
    /** The Swing's hand on its grip: x y z, id the arm. */
    public static final int SWING = FX + 6;
    /** Whatever the user was doing ends: id 0 let go (the arms snap back), 1 cut off at once. */
    public static final int END = FX + 7;
    /** A body struck: x y z, the way, size, by Haki, bz the move ({@link #HIT_JET} and on). */
    public static final int HIT = FX + 8;
    /** A bullet bounced off the rubber: x y z where, ax ay az the way it goes back. */
    public static final int REFLECT = FX + 9;
    /** One's own move recharging: id the move, ticks how long (only the user is told). */
    public static final int COOL = FX + 10;
    /** Star Gun (gear/StarClock, server/StarGun): the arm drawn back: id the arm, by Haki. */
    public static final int STAR_WIND = FX + 11;
    /** Thrown: x y z the shoulder, the way, size how far, id the arm, by Haki, bz whether a block stops it. */
    public static final int STAR_FIRE = FX + 12;
    /** Pressing into a body: id the body, x y z where, the way, size how far it was, by Haki, bz 1 for one that never bends (a boss). */
    public static final int STAR_HOLD = FX + 13;
    /** Gone through: x y z where, the way, id 1 with the body flung off it, by Haki, size how far, bx 1 on a wall. */
    public static final int STAR_OFF = FX + 14;
    public static final int LAST = FX + 19;

    public static final int HIT_JET = 0;
    public static final int HIT_GATLING = 1;
    public static final int HIT_WALL = 2;

    /** The moves as {@link #COOL} and the keys name them (network/C2SNika). */
    public static final int JET = 0;
    public static final int ROCKET = 1;
    public static final int FLURRY = 2;
    public static final int ROPE = 3;
    /** Gear 5's two that rest for minutes: Star Gun and the Bajrang Gun. */
    public static final int STAR = 4;
    public static final int BAJRANG = 5;
    /** Gear 5's own: Goof Ball, Dawn Whip, Gigante, Rubber World, the Lightning Sling. */
    public static final int BALL = 6;
    public static final int DAWN = 7;
    public static final int GIANT = 8;
    public static final int WORLD = 9;
    public static final int BOLT = 10;
    public static final int MOVES = 11;

    // ------------------------------------------------------------------------------------------------------ the arm

    /** From the shoulder to the middle of the fist with the arm just held out, and pulled all the way into the shoulder. */
    public static final double REST = 0.72;
    public static final double PULLED = 0.44;
    /** The fist's radius as it is, before it swells. */
    public static final double HAND = 0.17;

    // ------------------------------------------------------------------------------------------------------ Jet Pistol

    /** Held this long the punch goes its furthest; let go at once its shortest. */
    public static final int JET_FULL = 24;
    public static final double JET_NEAR = 10.0;
    public static final double JET_FAR = 50.0;
    /** The fist rests this long where it lands. */
    public static final double JET_HOLD = 2.0;
    /** After the arm is back it is pressed into the shoulder and springs out again. */
    public static final double JET_SETTLE = 5.0;

    /** How charged a punch held for {@code ticks} is (0 to 1). */
    public static double charge(double ticks) {
        return clamp(ticks / JET_FULL, 0.0, 1.0);
    }

    public static double range(double charge) {
        return JET_NEAR + (JET_FAR - JET_NEAR) * clamp(charge, 0.0, 1.0);
    }

    /** How long the fist takes to go {@code reach} blocks out. */
    public static double out(double reach) {
        return 1.5 + reach / 11.0;
    }

    /** How long the arm takes to come back from {@code reach} blocks. */
    public static double back(double reach) {
        return 5.0 + reach / 8.0;
    }

    /** From the punch let go until the arm is back in its place (the user stands still and throws nothing until then). */
    public static double jet(double reach) {
        return out(reach) + JET_HOLD + back(reach) + JET_SETTLE;
    }

    /** How far the middle of the fist is from the shoulder with the punch wound up for {@code t}: pulled in, quivering. */
    public static double pulled(double t) {
        double in = smooth(t / 5.0);
        double quiver = 0.018 * Math.sin(t * 2.9) * in * (0.4 + 0.6 * charge(t));
        return REST + (PULLED - REST) * in + quiver;
    }

    /** How far the middle of the fist is from the shoulder {@code t} after a punch of {@code reach} blocks was let go. */
    public static double fist(double t, double reach) {
        double out = out(reach);
        if (t <= 0.0) {
            return PULLED;
        }
        if (t < out) {
            double u = t / out;
            return PULLED + (reach - PULLED) * (0.35 * (1.0 - (1.0 - u) * (1.0 - u)) + 0.65 * u);
        }
        double a = t - out;
        if (a < JET_HOLD) {
            return reach;
        }
        double back = back(reach);
        double u = (a - JET_HOLD) / back;
        if (u < 1.0) {
            // the rubber tears itself back: slow for a moment, then all at once
            return PULLED + (reach - PULLED) * (1.0 - Math.pow(u, 2.2));
        }
        return settle(a - JET_HOLD - back);
    }

    /** The arm back in the shoulder with a jolt, springing out to its rest. */
    public static double settle(double a) {
        double u = clamp(a / JET_SETTLE, 0.0, 1.0);
        return REST + (PULLED - REST) * Math.exp(-3.4 * u) * Math.cos(u * 7.5) * (1.0 - u);
    }

    /** Which part of the punch {@code t} is in: 0 going out, 1 landed, 2 coming back, 3 settling, 4 over. */
    public static int phase(double t, double reach) {
        double out = out(reach);
        return t < out ? 0 : t < out + JET_HOLD ? 1 : t < out + JET_HOLD + back(reach) ? 2 : t < jet(reach) ? 3 : 4;
    }

    /**
     * How the arm hangs {@code t} after a punch of {@code reach} blocks was let go, into {@code shape}: dead straight as it flies, a shudder
     * running down it from the blow, slack rubber waving as it comes back.
     */
    public static void shape(double t, double reach, GomuArm.Shape shape) {
        shape.clear();
        double out = out(reach);
        if (t < out) {
            return;
        }
        double a = t - out;
        double back = back(reach);
        if (a < JET_HOLD) {
            shape.wave = 0.05 * a / JET_HOLD * Math.min(1.0, reach / 20.0);
        } else {
            double u = clamp((a - JET_HOLD) / back, 0.0, 1.0);
            shape.wave = (0.05 + 0.4 * Math.sin(Math.PI * Math.min(1.0, u * 1.1))) * Math.min(1.0, fist(t, reach) / 14.0);
            shape.by = -0.018 * fist(t, reach) * Math.sin(Math.PI * u);
        }
        shape.waves = Math.max(1.0, Math.min(5.0, fist(t, reach) / 6.0));
        shape.phase = t * 1.9;
    }

    /** How far the fist is turned round its way: thumb up while it is wound up, screwed over as it lands, back again (radians). */
    public static double twist(double t, double reach) {
        double out = out(reach);
        double over = smooth(t / out);
        double u = clamp((t - out - JET_HOLD) / back(reach), 0.0, 1.0);
        return -1.4 + 1.4 * over * (1.0 - smooth(u));
    }

    /** The full fist of a punch charged {@code charge}. */
    public static double size(double charge) {
        return 0.36 + 0.36 * clamp(charge, 0.0, 1.0);
    }

    /** The fist's radius {@code t} after a punch charged {@code charge} was let go: swelling as it flies, bulging as it lands. */
    public static double radius(double t, double reach, double charge) {
        double full = size(charge);
        double out = out(reach);
        if (t < out) {
            return HAND + (full - HAND) * smooth(t / (out * 0.55));
        }
        double a = t - out;
        if (a < JET_HOLD) {
            return full * (1.0 + 0.2 * Math.sin(Math.PI * a / JET_HOLD));
        }
        double u = clamp((a - JET_HOLD) / (back(reach) * 0.8), 0.0, 1.0);
        return HAND + (full - HAND) * (1.0 - smooth(u));
    }

    /** The fist wound up for {@code t}: a little swollen with the charge. */
    public static double woundRadius(double t) {
        return HAND * (1.0 + 0.3 * charge(t));
    }

    // ------------------------------------------------------------------------------------------------------ Rocket

    public static final double ROCKET_RANGE = 25.0;
    /** The arms stay taut this long once they hold the body, before they pull. */
    public static final int ROCKET_TAUT = 5;
    /** Blocks a tick along the arms, and how near the body the flight ends. */
    public static final double ROCKET_SPEED = 2.6;
    public static final double ROCKET_MEET = 1.9;
    /** The longest the flight may last. */
    public static final int ROCKET_MOST = 24;
    public static final double ROCKET_BACK = 7.0;
    public static final double ROCKET_FIST = 0.27;

    /** How long the hands take to reach a body {@code reach} blocks away. */
    public static double grab(double reach) {
        return 1.5 + reach / 9.0;
    }

    /** How far along the way to the body the hands are {@code t} into the grab (0 to 1). */
    public static double reached(double t, double reach) {
        double u = clamp(t / grab(reach), 0.0, 1.0);
        return 1.0 - (1.0 - u) * (1.0 - u);
    }

    // ------------------------------------------------------------------------------------------------------ Gatling

    public static final double GATLING_RANGE = 10.0;
    /** The longest it can be held, and how many hands fly at once. */
    public static final int GATLING_MOST = 100;
    public static final int FISTS = 16;
    /** One hand out and back, and how much of that it takes to get out, and is held out until. */
    public static final double BEAT = 4.0;
    static final double OUT = 0.36;
    static final double HELD = 0.46;
    /** How far from the look's line a hand lands at full reach, and how long the first and last hands take to come and go. */
    public static final double SPREAD = 1.3;
    /** A Gatling blow's radius at full reach. */
    public static final double FIST = 0.42;
    public static final double RAMP = 5.0;
    public static final double GATLING_BACK = 5.0;
    /** What {@link #flurry} fills in. */
    public static final int FLURRY_SIZE = 8;

    /**
     * Hand {@code i} of the Gatling {@code t} in, reaching {@code reach}, into {@code out} ({@link #FLURRY_SIZE}): how far along the look, how
     * far aside and up, its blow's radius, how much it is there (0 not at all), how far it is screwed round (radians), how far out it is (0
     * to 1), and how long it has been all the way out (ticks, negative: not yet). {@code ending}: how long ago it was let go, or negative.
     * One after another they land evenly all over the storm's round (each the golden angle on from the last), never twice in one place.
     */
    public static void flurry(int i, double t, double reach, int seed, double ending, double[] out) {
        double at = t + i * BEAT / FISTS;
        int round = (int) Math.floor(at / BEAT);
        double u = at / BEAT - round;
        // which punch of the whole storm it is
        int nth = round * FISTS + (FISTS - i);
        double along;
        if (u < OUT) {
            double v = 1.0 - u / OUT;
            along = 1.0 - v * v * v;
        } else {
            double v = clamp((u - HELD) / (1.0 - HELD), 0.0, 1.0);
            along = 1.0 - v * v;
        }
        double far = reach * (0.88 + 0.12 * FireMesh.rand(seed + nth, 1));
        double a = (seed & 63) + nth * 2.399963229728653;
        double off = SPREAD * Math.sqrt(0.06 + 0.94 * ((nth * 0.6180339887498949) % 1.0)) * (0.3 + 0.7 * reach / GATLING_RANGE);
        double grown = clamp((t - i * RAMP / FISTS) / 2.0, 0.0, 1.0);
        double gone = ending < 0.0 ? 1.0 : clamp(1.0 - (ending - i * 0.09) / (GATLING_BACK - 1.5), 0.0, 1.0);
        double there = Math.min(grown, gone);
        out[0] = PULLED + (far - PULLED) * along * there;
        out[1] = Math.cos(a) * off * along;
        out[2] = Math.sin(a) * off * 0.8 * along;
        out[3] = HAND + (FIST - HAND) * along;
        out[4] = there;
        out[5] = ((i & 1) == 1 ? 1.5 : -1.5) * (1.0 - along) + ((i & 1) == 1 ? 0.2 : -0.2);
        out[6] = along * there;
        out[7] = (u - OUT) * BEAT;
    }

    // ------------------------------------------------------------------------------------------------------ Swing

    /** How far a grip may be. */
    public static final double SWING_RANGE = 48.0;
    public static final double SWING_BACK = 5.0;

    /** How long the hand takes to reach a grip {@code reach} blocks away. */
    public static double rope(double reach) {
        return 1.0 + reach / 14.0;
    }

    // ------------------------------------------------------------------------------------------------------ the rest

    public static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : Math.min(v, hi);
    }

    public static double smooth(double t) {
        double u = clamp(t, 0.0, 1.0);
        return u * u * (3.0 - 2.0 * u);
    }
}
