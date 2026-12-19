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

import java.util.ArrayList;
import java.util.List;

/**
 * Six Powers' Storm Leg (Rankyaku), charged. 6.6.1: while its key is held the user backflips and lands upside down on one arm, the
 * whole body lifted on that hand, and spins round on it, gaining speed all the while ({@link #spin}); held {@link #FULL} ticks (seven
 * seconds), the spin is a blur and the user a small white tornado ({@link #tornado}). The blade of cut air to come grows wider and
 * harder the longer it is held ({@link #charge}); let go, one sweep of the leg throws it, and it flies the faster the longer it was
 * charged ({@link #speed}). With Armament Haki on it is bigger and harder ({@link #HAKI}). It flies straight along the look and cuts
 * through soft blocks only (wood, dirt, gravel, grass, sand, leaves: whatever a pickaxe is not the tool for), which grow back in time;
 * stone and ores stop it. Bodies are cut and thrown. Pure numbers (server/SixPowers flies it, sixpowers/SixArt draws it).
 */
public final class Rankyaku {
    private Rankyaku() {
    }

    /**
     * Ticks the backflip takes to land on the hand, ticks to a full charge (the tornado), and the longest it can be held (then it goes
     * by itself).
     */
    public static final int FLIP = 12;
    public static final int FULL = 140;
    public static final int MOST = 240;
    /**
     * The spin's speed on the hand (degrees a tick): already quick as it lands (a turn in under two thirds of a second), then ten turns a
     * second at a full charge, where the body is a blur inside the tornado. The renderer turns the whole body round its hand
     * (client/sixpowers/SixFx), so no speed is too fast for the clip's keyframes.
     */
    public static final double SPIN_LEAST = 30.0;
    public static final double SPIN_MOST = 180.0;
    /**
     * The share of the body's spin the wind round it turns with: the air dragged round lags the body, and its bands, turning slower than
     * a frame's worth of their spacing, are never seen to stand still or run backward.
     */
    public static final double WIND = 0.3;
    /** The share of the charge past which the wind closes round the body into the tornado. */
    public static final double TORNADO_FROM = 0.7;
    /** The blade's span across, uncharged and fully charged (blocks), and the share it grows by with Armament Haki on. */
    public static final double WIDTH_LEAST = 2.5;
    public static final double WIDTH_MOST = 9.0;
    public static final double HAKI = 1.5;
    /** How fast it flies (blocks a tick), uncharged and fully charged, and how far. */
    public static final double SPEED = 2.2;
    public static final double SPEED_LEAST = 1.6;
    public static final double SPEED_MOST = 4.4;
    public static final double RANGE = 36.0;
    /** Its damage, uncharged and fully charged; with Armament Haki on, this much more. */
    public static final float DAMAGE_LEAST = 8.0F;
    public static final float DAMAGE_MOST = 22.0F;
    public static final float HAKI_DAMAGE = 1.3F;
    /** From letting go to the blade leaving the leg (the sweep), the release clip's length, and the cooldown's least and most. */
    public static final int KICK = 4;
    public static final int RELEASE = 16;
    public static final int COOL_LEAST = 60;
    public static final int COOL_MOST = 180;
    /** The kick's tilt: the blade rolls this far (degrees) about its flight, toward the side the leg sweeps to. */
    public static final double TILT = 4.0;
    /**
     * The blade's shape: a crescent lying flat across its flight (in the plane of its span and its flight), its rounded belly leading
     * and its tips swept back, so the belly is what meets whatever it is thrown at and the thrower, behind and above it, sees an arch
     * flying away. Its leading edge sweeps back by {@link #SWEEP} of the span at the tips, the crescent is {@link #MOON} of the span
     * deep at its middle, and its body is {@link #THICK} blocks thick (square to its plane) at its middle.
     */
    public static final double SWEEP = 0.3;
    public static final double MOON = 0.15;
    public static final double THICK = 0.32;
    /**
     * How far (degrees) the blade's belly rides up off its flight, turning its face toward the thrower behind it: a blade lying dead
     * flat is seen almost edge-on from behind, a thin line rather than an arch.
     */
    public static final double PITCH = 25.0;
    /** Where the blade leaves from: this high over the feet, the height the sweeping foot passes. */
    public static final double LAUNCH = 1.15;
    /** Ticks it takes to open from the foot to its full span. */
    public static final double OPEN = 4.0;
    /** Ticks after it is cut that a block grows back (server/Craters' own wait plus this). */
    public static final long REGROW = 400L;
    /** The clips: the backflip and the spin on one hand held, and the sweep of the leg. */
    public static final String CHARGE_CLIP = "style_six_powers_rankyaku_charge";
    /**
     * Charged in the air (no ground under the hand): how long (ticks) before its own client holds it on the air, its hand set on the air
     * itself, and how fast it sinks there at most (blocks a tick).
     */
    public static final int SPRING_TICKS = 7;
    public static final double SINK = 0.02;
    public static final String RELEASE_CLIP = "style_six_powers_rankyaku";

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    /** How charged it is after being held {@code held} ticks (0 to 1): nothing through the backflip, then steadily to a full charge. */
    public static double charge(long held) {
        return clamp((held - FLIP) / (double) (FULL - FLIP));
    }

    /** How fast the body spins on its hand {@code held} ticks in (degrees a tick): faster and faster to a full charge. */
    public static double spinSpeed(double held) {
        double u = clamp((held - FLIP) / (FULL - FLIP));
        return SPIN_LEAST + (SPIN_MOST - SPIN_LEAST) * u * u;
    }

    /** How far the body has turned on its hand {@code held} ticks in (degrees): the spin's speed summed from its landing. */
    public static double spin(double held) {
        double t = Math.max(0.0, held - FLIP);
        double span = FULL - FLIP;
        if (t <= span) {
            return SPIN_LEAST * t + (SPIN_MOST - SPIN_LEAST) * t * t * t / (3.0 * span * span);
        }
        return SPIN_LEAST * span + (SPIN_MOST - SPIN_LEAST) * span / 3.0 + SPIN_MOST * (t - span);
    }

    /** How far the wind round the body has turned {@code held} ticks in (degrees): {@link #WIND} of the body's own turn. */
    public static double wind(double held) {
        return spin(held) * WIND;
    }

    /**
     * Whether the wind comes round a whole turn on the tick {@code held} ticks in (a whoosh of air each time: quicker as the spin gathers
     * speed, never so quick the whooshes run together).
     */
    public static boolean turned(long held) {
        return held > FLIP && (int) (wind(held) / 360.0) > (int) (wind(held - 1) / 360.0);
    }

    /** How much of the tornado there is at a charge (0 to 1): none until {@link #TORNADO_FROM}, whole at a full charge. */
    public static double tornado(double charge) {
        double u = clamp((charge - TORNADO_FROM) / (1.0 - TORNADO_FROM));
        return u * u * (3.0 - 2.0 * u);
    }

    /** How fast a blade thrown at {@code charge} flies (blocks a tick). */
    public static double speed(double charge) {
        return SPEED_LEAST + (SPEED_MOST - SPEED_LEAST) * clamp(charge);
    }

    /** The blade's span across. */
    public static double width(double charge, boolean haki) {
        return (WIDTH_LEAST + (WIDTH_MOST - WIDTH_LEAST) * clamp(charge)) * (haki ? HAKI : 1.0);
    }

    public static float damage(double charge, boolean haki) {
        float d = (float) (DAMAGE_LEAST + (DAMAGE_MOST - DAMAGE_LEAST) * clamp(charge));
        return haki ? d * HAKI_DAMAGE : d;
    }

    /** The ticks it flies to reach {@code distance} at {@code SPEED}. */
    public static int flight(double distance) {
        return flight(distance, SPEED);
    }

    /** The ticks it flies to reach {@code distance} at {@code speed} blocks a tick. */
    public static int flight(double distance, double speed) {
        return Math.max(1, (int) Math.ceil(distance / speed));
    }

    public static int cooldown(double charge) {
        return (int) Math.round(COOL_LEAST + (COOL_MOST - COOL_LEAST) * clamp(charge));
    }

    /** The share of its span the blade has opened to {@code age} ticks after leaving the foot. */
    public static double open(double age) {
        double u = clamp(age / OPEN);
        return 0.3 + 0.7 * u * (2.0 - u);
    }

    /**
     * How far the leading (cutting) edge at {@code s} (-1 one tip, 1 the other) is ahead of the blade's centre along its flight: its
     * belly first, its tips swept back.
     */
    public static double lead(double s, double width) {
        double u = Math.max(-1.0, Math.min(1.0, s));
        return SWEEP * width * (0.4 - u * u);
    }

    /** The crescent's depth at {@code s}, back from its leading edge: full at its middle, nothing at its tips. */
    public static double moon(double s, double width) {
        double u = Math.max(-1.0, Math.min(1.0, s));
        return MOON * width * Math.pow(Math.max(0.0, 1.0 - u * u), 0.8);
    }

    /** The blade's body's thickness square to its plane at {@code s}: full at its middle, nothing at its tips. */
    public static double thickness(double s) {
        double u = Math.max(-1.0, Math.min(1.0, s));
        return THICK * Math.pow(Math.max(0.0, 1.0 - u * u), 0.7);
    }

    /**
     * The blade's frame for a flight along (dx, dy, dz) (unit): {span x, y, z, belly x, y, z}. The span is the thrower's right rising by
     * {@link #TILT}; the belly's way is the flight leaned up by {@link #PITCH} (square to the span).
     */
    public static double[] frame(double dx, double dy, double dz) {
        double rx = -dz;
        double rz = dx;
        double r = Math.sqrt(rx * rx + rz * rz);
        if (r < 1.0E-4) {
            rx = -1.0;
            rz = 0.0;
        } else {
            rx /= r;
            rz /= r;
        }
        // up: the right crossed with the flight
        double ux = -dy * rz;
        double uy = rz * dx - rx * dz;
        double uz = rx * dy;
        double tilt = Math.toRadians(TILT);
        double ax = rx * Math.cos(tilt) + ux * Math.sin(tilt);
        double ay = uy * Math.sin(tilt);
        double az = rz * Math.cos(tilt) + uz * Math.sin(tilt);
        double nx = ay * dz - az * dy;
        double ny = az * dx - ax * dz;
        double nz = ax * dy - ay * dx;
        double lean = Math.toRadians(PITCH);
        return new double[] {ax, ay, az, dx * Math.cos(lean) + nx * Math.sin(lean), dy * Math.cos(lean) + ny * Math.sin(lean),
            dz * Math.cos(lean) + nz * Math.sin(lean)};
    }

    /**
     * Points on the blade's body, {across, along} in its plane (across the span from its middle, along its belly's way from its centre):
     * its leading edge, its middle and its trailing edge, every {@code spacing} blocks across. What it cuts and whom it strikes is
     * measured on these.
     */
    public static List<double[]> body(double width, double spacing) {
        List<double[]> out = new ArrayList<>();
        int n = Math.max(2, (int) Math.ceil(width / Math.max(0.1, spacing)));
        for (int i = 0; i <= n; i++) {
            double s = -1.0 + 2.0 * i / n;
            double lead = lead(s, width);
            double m = moon(s, width);
            out.add(new double[] {s * width * 0.5, lead});
            if (m > spacing * 0.5) {
                out.add(new double[] {s * width * 0.5, lead - m * 0.5});
                out.add(new double[] {s * width * 0.5, lead - m});
            }
        }
        return out;
    }
}
