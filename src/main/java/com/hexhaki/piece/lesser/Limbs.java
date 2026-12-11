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
package com.hexhaki.piece.lesser;

/**
 * 5.8.6: where the Bane Bane and Shari Shari fruits' limbs go on a body and how they move (pure: client/lesser/LesserLimbs draws them,
 * lesser/LimbArt is their art). A player's model, at its own scale (0.9375 of its model's pixels), has its hips 0.704 over the soles and
 * 0.111 to either side, its shoulders 1.29 up and 0.293 out.
 *
 * <p>The spring legs are a real spring: their length (hip to sole) follows a damped spring toward where it is pushed (squeezed as the
 * body coils, stretched in the air, back at rest on the ground), so a landing squashes them and they bounce back with a wobble.
 */
public final class Limbs {
    private Limbs() {
    }

    /** The hips over the soles and to either side, the shoulders up and out (blocks). */
    public static final double HIP = 0.704;
    public static final double HIP_X = 0.111;
    public static final double SHOULDER = 1.29;
    public static final double SHOULDER_X = 0.31;

    /** The spring legs' length at rest (hip to sole), coiled tight, stretched in the air. */
    public static final double REST = HIP;
    public static final double COILED = 0.42;
    public static final double STRETCHED = 0.98;
    /** Their spring: how hard it pulls toward its length (of the way a tick) and how much of its speed it keeps a tick. */
    public static final double PULL = 0.32;
    public static final double KEEP = 0.62;
    /** How much a landing squeezes them (blocks a tick of their speed, per block a tick the body fell). */
    public static final double LANDING = 0.55;

    /** The wheels' radii: a leg's (the Wheel Drive), the punching arm's (the Wheel Strike), the whole body's (the Wheel Charge). */
    public static final double LEG_WHEEL = 0.3;
    public static final double ARM_WHEEL = 0.34;
    public static final double BALL_WHEEL = 0.95;
    /** The leg wheels: how far out from the middle (a gap between them as wide as a hand) and how wide. */
    public static final double WHEEL_X = 0.17;
    public static final double WHEEL_WIDTH = 0.14;

    /**
     * The spring legs a tick on: {@code spring[0]} their length, {@code spring[1]} its speed, pulled toward {@code target}; within
     * {@link #COILED} and 1.6 of {@link #REST}.
     */
    public static void spring(double[] spring, double target) {
        spring[1] = (spring[1] + (target - spring[0]) * PULL) * KEEP;
        spring[0] = Math.max(COILED, Math.min(REST * 1.6, spring[0] + spring[1]));
    }

    /** The spring legs landing at {@code fall} blocks a tick (down, positive): squeezed by it. */
    public static void land(double[] spring, double fall) {
        spring[1] -= Math.min(0.4, Math.max(0.0, fall) * LANDING);
    }

    /**
     * How far the body is let down (blocks) for legs {@code length} long: on the ground as far as they are shorter than at rest (raised
     * as they bounce back past it); in the air never raised (they hang).
     */
    public static double drop(double length, boolean grounded) {
        double d = REST - length;
        return grounded ? d : Math.max(0.0, d);
    }

    /** A wheel's turn (radians) after rolling {@code distance} blocks: as far round as it rolled. */
    public static double roll(double angle, double distance, double radius) {
        return angle + distance / radius;
    }

    /** How blurred a wheel turning {@code perTick} radians a tick is (0 still, 1 its spokes a disc). */
    public static double blur(double perTick) {
        return Math.max(0.0, Math.min(1.0, (Math.abs(perTick) - 0.15) / 0.6));
    }
}
