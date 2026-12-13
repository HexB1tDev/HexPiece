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
package com.hexhaki.piece.sixpowers;

/**
 * Six Powers' Moon Walk as a passive: with Six Powers as the fighting style, the jump pressed again in the air kicks off the air itself,
 * up to {@link #STEPS} times before the feet touch the ground again. Pure numbers: client/sixpowers/SixFx moves one's own body by them
 * at once (the game then moves it with its collisions, as the spider movement is moved), server/SixPowers checks the count, keeps the
 * fall from hurting, and shows the kick to everyone near.
 *
 * <p>Velocities in blocks a tick. A kick sets the rise to at least {@link #up} (a plain jump's is 0.42; the first kick's lifts the body
 * about four and a half blocks), keeps part of the flat speed and adds a push along the movement keys' way, so the body can be steered
 * from kick to kick. Each kick is a whole-body stamp, the arms thrown up for the lift, and the body floats in balance after it until the
 * feet land.
 */
public final class Geppo {
    private Geppo() {
    }

    /** Kicks off the air before landing. */
    public static final int STEPS = 6;
    /** The rise a kick gives, a little less with each later kick, never under the last one's. */
    public static final double UP = 0.86;
    public static final double FADE = 0.03;
    /** The push along the keys' way (sprinting, harder), the share of the flat speed kept, and the flat speed's ceiling. */
    public static final double PUSH = 0.32;
    public static final double PUSH_SPRINT = 0.48;
    public static final double KEEP = 0.55;
    public static final double FLAT_MOST = 0.95;
    /** Ticks between two kicks at least (a fresh press each time: holding the key does nothing more). */
    public static final int GAP = 4;
    /** The fall forgiven after the air steps (blocks): about what the first kick lifts, so a kick never hurts on the way down. */
    public static final float CUSHION = 5.0F;
    /** Ticks the float after a kick is held at most (the clips' length); it ends the moment the feet land (client/sixpowers/SixFx). */
    public static final int FLOAT = 100;
    /** Ticks the kick itself takes in its clip, before the float: the legs drawn in the first person this long. */
    public static final int KICK = 9;
    /** How long a kick's ring of air lasts (ticks). */
    public static final int LIFE = 10;
    /** The kick clips, alternating legs. */
    public static final String[] CLIPS = {"style_six_powers_geppo", "style_six_powers_geppo_l"};

    /** The rise the {@code step}-th kick (0 the first) gives. */
    public static double up(int step) {
        int k = Math.max(0, Math.min(STEPS - 1, step));
        return UP - FADE * k;
    }

    /** Whether a kick may be thrown: in the air, kicks left, the gap since the last one passed. */
    public static boolean ready(boolean grounded, int used, long since) {
        return !grounded && used < STEPS && since >= GAP;
    }

    /**
     * The velocity after the {@code step}-th kick, from ({@code vx}, {@code vy}, {@code vz}), the movement keys' way ({@code wx},
     * {@code wz}: unit, or both 0 for none) and whether sprinting.
     */
    public static double[] kick(double vx, double vy, double vz, double wx, double wz, boolean sprint, int step) {
        return kick(vx, vy, vz, wx, wz, sprint ? PUSH_SPRINT : PUSH, KEEP, FLAT_MOST, up(step));
    }

    /**
     * Any kick off the air (Moon Walk's, Black Leg's Sky Walk): the flat speed kept by {@code keep}, pushed by {@code push} along the
     * keys' way and held under {@code most}; the rise at least {@code up}.
     */
    public static double[] kick(double vx, double vy, double vz, double wx, double wz, double push, double keep, double most, double up) {
        double fx = vx * keep + wx * push;
        double fz = vz * keep + wz * push;
        double flat = Math.sqrt(fx * fx + fz * fz);
        if (flat > most) {
            fx *= most / flat;
            fz *= most / flat;
        }
        return new double[] {fx, Math.max(vy, up), fz};
    }

    /**
     * The movement keys' way in the world: {@code forward} and {@code left} as the game's input holds them (-1 to 1), the body turned
     * {@code yawDegrees} (the game's yaw: 0 faces +z, 90 faces -x). Unit, or (0, 0) with no key held.
     */
    public static double[] way(double forward, double left, double yawDegrees) {
        double length = Math.sqrt(forward * forward + left * left);
        if (length < 1.0E-3) {
            return new double[] {0.0, 0.0};
        }
        double f = forward / length;
        double l = left / length;
        double yaw = Math.toRadians(yawDegrees);
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        // the game's own: x = left * cos - forward * sin, z = forward * cos + left * sin
        return new double[] {l * cos - f * sin, f * cos + l * sin};
    }
}
