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
 * The half form's flight (pure; client/phoenix/PhoenixFlight steers the player with it): a bird's, not a hovering creative flight. Its
 * speed builds and carries; its way swings round to the look the faster it goes, so turns are swept arcs; it is held up by its speed
 * (slowing, it sinks into a glide) and by its wing-beats; looking down it dives and gains speed, looking up it climbs and loses it.
 * Forward flaps it on (sprinting harder), back brakes it into a hover, jump beats the wings for height, sneak folds them into a dive.
 * Blocks and ticks throughout; y is up.
 */
public final class SemiFlight {
    /** The pull down (blocks a tick, each tick), lighter than a stone's: a bird glides. */
    public static final double GRAVITY = 0.035;
    /** The speed at which its wings hold it level with no beat (blocks a tick). */
    public static final double CRUISE = 0.62;
    /** A wing-beat forward's push, and sprinting's. */
    public static final double THRUST = 0.042;
    public static final double SPRINT_THRUST = 0.07;
    /** Air's drag kept each tick, and its harder drag past {@link #FASTEST_FLAP} (only a dive goes past it). */
    public static final double DRAG = 0.988;
    public static final double FASTEST_FLAP = 1.25;
    public static final double FASTEST = 2.4;
    /** How quickly the way swings round to the look (at full speed). */
    public static final double TURN = 0.16;
    /** Under this speed it hovers on its wings when nothing is pressed (sinking a little), and back brakes it there. */
    public static final double HOVER = 0.22;
    public static final double HOVER_SINK = -0.025;
    public static final double BRAKE = 0.86;
    /** A jump's wing-beat: the lift it gives and the ticks before the next. */
    public static final double BEAT = 0.34;
    public static final int BEAT_REST = 7;

    private SemiFlight() {
    }

    /** One tick's controls: forward and strafe (-1 to 1), jump, sneak, sprint. */
    public record Controls(double forward, double strafe, boolean jump, boolean sneak, boolean sprint) {
    }

    static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : v > hi ? hi : v;
    }

    /**
     * The velocity a tick on from {@code v} (blocks a tick: last tick's actual travel, so walls have already stopped it), the look
     * ({@code lx}, {@code ly}, {@code lz}, unit) and {@code c}; {@code beat} true if the wings may beat for height now (its rest over).
     */
    public static double[] step(double[] v, double lx, double ly, double lz, Controls c, boolean beat) {
        double vx = v[0];
        double vy = v[1];
        double vz = v[2];
        double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        // the way swings round to the look, the more the faster it flies (a slow bird turns on the spot, a fast one sweeps)
        if (speed > 1.0E-3 && !c.sneak()) {
            double turn = TURN * clamp(speed / CRUISE, 0.35, 1.0);
            double ax = lx * speed;
            double ay = ly * speed;
            double az = lz * speed;
            vx += (ax - vx) * turn;
            vy += (ay - vy) * turn;
            vz += (az - vz) * turn;
        }
        // gravity along the way: diving gains speed, climbing gives it up
        if (!c.sneak() && speed > HOVER) {
            double along = -GRAVITY * ly * 1.3;
            vx += lx * along;
            vy += ly * along;
            vz += lz * along;
        }
        // the beats forward, and a little sideways slip on strafe
        if (c.forward() > 0.01) {
            double push = (c.sprint() ? SPRINT_THRUST : THRUST) * c.forward();
            vx += lx * push;
            vy += ly * push;
            vz += lz * push;
        }
        if (Math.abs(c.strafe()) > 0.01) {
            double sx = lz;
            double sz = -lx;
            double sl = Math.max(1.0E-6, Math.sqrt(sx * sx + sz * sz));
            vx += sx / sl * 0.02 * c.strafe();
            vz += sz / sl * 0.02 * c.strafe();
        }
        double flat = Math.sqrt(vx * vx + vz * vz);
        if (c.forward() < -0.01) {
            // back: the wings thrown wide, braking to a hover
            vx *= BRAKE;
            vz *= BRAKE;
            vy *= BRAKE;
        }
        if (c.sneak()) {
            // wings folded: no lift, falling into a dive
            vy -= GRAVITY * 1.6;
        } else if (flat < HOVER && c.forward() <= 0.01) {
            // hanging on its wings: a slow sink, the beats holding it
            vy += (HOVER_SINK - vy) * 0.25;
        } else {
            // held up by its speed: level at cruise, sinking slower than it falls below it
            double lift = GRAVITY * Math.min(1.06, (flat / CRUISE) * (flat / CRUISE));
            vy += lift - GRAVITY;
        }
        if (c.jump() && beat) {
            vy = Math.max(vy, 0.0) + BEAT;
        }
        // drag, harder past what beats alone reach (only a dive gets past it), and never past the fastest
        double drag = DRAG;
        double s2 = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (s2 > FASTEST_FLAP && ly > -0.3) {
            drag *= 0.97;
        }
        vx *= drag;
        vy *= drag;
        vz *= drag;
        s2 = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (s2 > FASTEST) {
            double k = FASTEST / s2;
            vx *= k;
            vy *= k;
            vz *= k;
        }
        return new double[] {vx, vy, vz};
    }
}
