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
package com.hexhaki.piece.phoenix;

/**
 * The half form's flight (pure; client/phoenix/PhoenixFlight steers the player with it), flown as an elytra is: the flight goes where the
 * player looks, at once and smoothly (a look down dives and gains speed, a look up climbs), forward sets the pace (sprinting faster),
 * strafing slips sideways, jump climbs and sneak comes down while they are held, back brakes; let go, it slows into a hover on its wings,
 * sinking only a little. Nothing in it fights the player: no stall, no drop, no glide to fall into. Blocks and ticks throughout; y is up.
 */
public final class SemiFlight {
    /** Its pace flapping on, and sprinting (blocks a tick). */
    public static final double CRUISE = 0.7;
    public static final double SPRINT = 1.3;
    /** How much faster a dive goes, straight down (as a share of the pace). */
    public static final double DIVE = 0.5;
    /** How quickly the flight takes the look's way and the pace (a share of the difference each tick). */
    public static final double RESPONSE = 0.2;
    /** Climbing on jump and coming down on sneak (blocks a tick, approached as the pace is). */
    public static final double RISE = 0.32;
    public static final double SINK = 0.4;
    /** Let go, the hover it slows into: its slowing each tick, back's harder braking, and its slow sink. */
    public static final double SLOW = 0.9;
    public static final double BRAKE = 0.8;
    public static final double HOVER_SINK = -0.02;
    /** Never past this. */
    public static final double FASTEST = 2.0;

    /** Blocks a tick: under {@link #STILL} it hangs (hovers); over {@link #QUICK} its wings beat quicker, over {@link #FAST_BEAT} fast. */
    public static final double STILL = 0.1;
    public static final double QUICK = 0.5;
    public static final double FAST_BEAT = 0.95;
    /** The body's lean along its flight: from this speed (blocks a tick) up to {@link #FLAT} it goes from upright to lying along it. */
    public static final double LEAN_FROM = 0.12;
    public static final double FLAT = 0.6;

    private SemiFlight() {
    }

    /** The flight clip for a speed (blocks a tick): hanging, flying on, quicker, fast (tools/phoenix_anims.py's, each beat shorter). */
    public static String clip(double speed) {
        return speed < STILL ? "phoenix_semi_hover" : speed < QUICK ? "phoenix_semi_fly" : speed < FAST_BEAT ? "phoenix_semi_quick"
            : "phoenix_semi_fast";
    }

    /**
     * How far the body leans from upright along its flight (degrees: 0 upright, 90 flat, more head first), for its velocity: lying along its
     * flight (level 90, a dive past it, a climb short of it) by how fast it goes, upright when it hangs in the air, as an elytra's flier.
     */
    public static double lean(double vx, double vy, double vz) {
        double h = Math.sqrt(vx * vx + vz * vz);
        double speed = Math.sqrt(h * h + vy * vy);
        double t = clamp((speed - LEAN_FROM) / (FLAT - LEAN_FROM), 0.0, 1.0);
        t = t * t * (3.0 - 2.0 * t);
        double along = 90.0 + Math.toDegrees(Math.atan2(-vy, Math.max(1.0E-6, h)));
        return t * clamp(along, 0.0, 160.0);
    }

    // ------------------------------------------------------------------------------------------------ the wingbeat

    /**
     * One wingbeat (ticks): hanging in the air, at the cruise, and at full speed (each faster than the last). The full phoenix's own beat,
     * so the half form flies with the same slow, heavy strokes: its hover beats once in 1.8 seconds, its slow flight once in 1.6 and its
     * fast flight twice in 1.8 (the pack's hover, slow_flight and fast_flight).
     */
    public static final double BEAT_HANG = 36.0;
    public static final double BEAT_CRUISE = 32.0;
    public static final double BEAT_FULL = 18.0;
    /** The share of a beat the downstroke takes: the power stroke is the quicker, the wings lifted back more slowly. */
    public static final double DOWNSTROKE = 0.42;
    /** The stroke (degrees above and below level): deep hanging in the air, shallower at full speed. */
    public static final double HANG_UP = 56.0;
    public static final double HANG_DOWN = 44.0;
    public static final double FULL_UP = 36.0;
    public static final double FULL_DOWN = 28.0;
    /** How far the wings reach forward of straight out (degrees): more on the downstroke, drawn back on the upstroke. */
    public static final double SWEEP = 16.0;
    public static final double SWEEP_DOWN = 8.0;
    public static final double SWEEP_UP = 10.0;
    /** The feathers' twist with the stroke (degrees): the trailing edge lifted on the downstroke and dropped on the upstroke. */
    public static final double TWIST = 12.0;

    /** How fast it flies, 0 hanging in the air to 1 at a sprint's pace and over. */
    public static double pace(double speed) {
        return clamp((speed - STILL) / (SPRINT - STILL), 0.0, 1.0);
    }

    /** One wingbeat's length (ticks) at a speed (blocks a tick): {@link #BEAT_HANG} hanging, quicker as it goes, {@link #BEAT_FULL} at a sprint. */
    public static double beatTicks(double speed) {
        if (speed <= STILL) {
            return BEAT_HANG;
        }
        if (speed <= CRUISE) {
            return BEAT_HANG + (BEAT_CRUISE - BEAT_HANG) * (speed - STILL) / (CRUISE - STILL);
        }
        return BEAT_CRUISE + (BEAT_FULL - BEAT_CRUISE) * clamp((speed - CRUISE) / (SPRINT - CRUISE), 0.0, 1.0);
    }

    static double ease(double x) {
        double u = clamp(x, 0.0, 1.0);
        return 0.5 - 0.5 * Math.cos(Math.PI * u);
    }

    /** The share of the beat {@code u} (0 to 1) is through, wrapped. */
    static double wrap(double u) {
        return u - Math.floor(u);
    }

    /**
     * How high the wings are (degrees above level) {@code u} of the way through a beat (0 the top of the stroke): swept down in the
     * quicker downstroke to the bottom, lifted back in the upstroke; deep at {@code pace} 0, shallower at 1.
     */
    public static double elevation(double u, double pace) {
        double up = HANG_UP + (FULL_UP - HANG_UP) * pace;
        double down = HANG_DOWN + (FULL_DOWN - HANG_DOWN) * pace;
        double w = wrap(u);
        return w < DOWNSTROKE ? up - (up + down) * ease(w / DOWNSTROKE) : -down + (up + down) * ease((w - DOWNSTROKE) / (1.0 - DOWNSTROKE));
    }

    /** How far forward of straight out the wings reach (degrees) {@code u} of the way through a beat. */
    public static double sweep(double u) {
        double w = wrap(u);
        return w < DOWNSTROKE ? SWEEP + SWEEP_DOWN * Math.sin(Math.PI * w / DOWNSTROKE)
            : SWEEP - SWEEP_UP * Math.sin(Math.PI * (w - DOWNSTROKE) / (1.0 - DOWNSTROKE));
    }

    /** The feathers' twist (degrees, + the trailing edge up) {@code u} of the way through a beat. */
    public static double twist(double u) {
        double w = wrap(u);
        return w < DOWNSTROKE ? TWIST * Math.sin(Math.PI * w / DOWNSTROKE) : -TWIST * 0.8 * Math.sin(Math.PI * (w - DOWNSTROKE) / (1.0 - DOWNSTROKE));
    }

    /**
     * The right arm's turn (radians, the player model's xRot, yRot and zRot: turned z, then y, then x, as the game turns a part) that
     * holds its wing as a bird's in flight, whatever way the body leans ({@code lean} degrees, {@link #lean}: 0 upright, 90 flat): the
     * arm (the wing's leading edge, its line down the arm) out to the side and level with the world at mid-stroke, reaching forward
     * ({@link #sweep}), raised and lowered by the stroke ({@link #elevation}) about the line of flight; the feathers (laid behind the
     * arm, the arm's own +z) trailing back against the flight, flat, twisted a little with the stroke ({@link #twist}). The left arm's
     * turn is the mirror: {x, -y, -z}. Model frame: x the player's left, y down, z its back.
     */
    public static void wing(double lean, double u, double pace, double[] out) {
        double l = Math.toRadians(lean);
        // the world's up, the flight's forward and the right hand, in the body's frame
        double ux = 0.0;
        double uy = -Math.cos(l);
        double uz = Math.sin(l);
        double fx = 0.0;
        double fy = -Math.sin(l);
        double fz = -Math.cos(l);
        double rx = -1.0;
        double b = Math.toRadians(elevation(u, pace));
        double s = Math.toRadians(sweep(u));
        // the arm's line: out to the right, forward by the sweep, up by the stroke
        double dx = Math.cos(b) * (Math.cos(s) * rx + Math.sin(s) * fx) + Math.sin(b) * ux;
        double dy = Math.cos(b) * Math.sin(s) * fy + Math.sin(b) * uy;
        double dz = Math.cos(b) * Math.sin(s) * fz + Math.sin(b) * uz;
        // the feathers: back against the flight, square to the arm
        double along = fx * dx + fy * dy + fz * dz;
        double bx = -fx + along * dx;
        double by = -fy + along * dy;
        double bz = -fz + along * dz;
        double bl = Math.sqrt(bx * bx + by * by + bz * bz);
        bx /= bl;
        by /= bl;
        bz /= bl;
        // the wing's upper side (feathers x arm) and the twist toward it
        double nx = by * dz - bz * dy;
        double ny = bz * dx - bx * dz;
        double nz = bx * dy - by * dx;
        double t = Math.toRadians(twist(u));
        double gx = Math.cos(t) * bx + Math.sin(t) * nx;
        double gy = Math.cos(t) * by + Math.sin(t) * ny;
        double gz = Math.cos(t) * bz + Math.sin(t) * nz;
        // the arm's own x: its line x its back
        double xx = dy * gz - dz * gy;
        double xy = dz * gx - dx * gz;
        double xz = dx * gy - dy * gx;
        euler(xx, dx, gx, xy, dy, gy, xz, dz, gz, out);
    }

    /**
     * The turns (radians: x, y, z) of the rotation with rows (m00 m01 m02), (m10 m11 m12), (m20 m21 m22) as the game composes a part's
     * (z, then y, then x: Rz Ry Rx); square on the y turn (cos y near 0), the z turn is left at 0 and the x turn takes it all.
     */
    static void euler(double m00, double m01, double m02, double m10, double m11, double m12, double m20, double m21, double m22,
                      double[] out) {
        double c = Math.sqrt(m00 * m00 + m10 * m10);
        double y = Math.atan2(-m20, c);
        double x;
        double z;
        if (c > 1.0E-6) {
            x = Math.atan2(m21, m22);
            z = Math.atan2(m10, m00);
        } else {
            z = 0.0;
            x = Math.atan2(m20 < 0.0 ? m01 : -m01, m11);
        }
        out[0] = x;
        out[1] = y;
        out[2] = z;
    }

    /** One tick's controls: forward and strafe (-1 to 1), jump, sneak, sprint. */
    public record Controls(double forward, double strafe, boolean jump, boolean sneak, boolean sprint) {
    }

    static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : v > hi ? hi : v;
    }

    /**
     * The velocity a tick on from {@code v} (blocks a tick: last tick's actual travel, so walls have already stopped it), the look
     * ({@code lx}, {@code ly}, {@code lz}, unit) and {@code c}.
     */
    public static double[] step(double[] v, double lx, double ly, double lz, Controls c) {
        double vx = v[0];
        double vy = v[1];
        double vz = v[2];
        // sideways, flat: the look's right hand
        double sx = -lz;
        double sz = lx;
        double sl = Math.max(1.0E-6, Math.sqrt(sx * sx + sz * sz));
        sx /= sl;
        sz /= sl;
        if (c.forward() > 0.01) {
            // on the look's way at the pace: a look down dives faster, as an elytra's flight does
            double pace = (c.sprint() ? SPRINT : CRUISE) * c.forward() * (1.0 + DIVE * Math.max(0.0, -ly));
            double tx = lx * pace + sx * c.strafe() * pace * 0.35;
            double ty = ly * pace;
            double tz = lz * pace + sz * c.strafe() * pace * 0.35;
            vx += (tx - vx) * RESPONSE;
            vy += (ty - vy) * RESPONSE;
            vz += (tz - vz) * RESPONSE;
        } else {
            // let go (or braking): slowing into a hover, a little sideways slip on strafe, a slow sink
            double k = c.forward() < -0.01 ? BRAKE : SLOW;
            vx = vx * k + sx * c.strafe() * 0.03;
            vz = vz * k + sz * c.strafe() * 0.03;
            if (!c.jump() && !c.sneak()) {
                vy += (HOVER_SINK - vy) * (1.0 - k + 0.1);
            }
        }
        if (c.jump()) {
            vy += (Math.max(RISE, vy) - vy) * 0.35;
        } else if (c.sneak()) {
            vy += (-SINK - vy) * 0.35;
        }
        double s = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (s > FASTEST) {
            double f = FASTEST / s;
            vx *= f;
            vy *= f;
            vz *= f;
        }
        return new double[] {vx, vy, vz};
    }
}
