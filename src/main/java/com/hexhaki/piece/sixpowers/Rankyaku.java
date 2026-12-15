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
 * Six Powers' Storm Leg (Rankyaku), charged: while its key is held the user breakdances, spinning low on the hands with the legs swept
 * round, and the blade of cut air to come grows wider the longer it is held ({@link #charge}); let go, one sweep of the leg throws it.
 * With Armament Haki on it is bigger and harder ({@link #HAKI}). It flies straight along the look and cuts through what it meets:
 * blocks along its path are cut away and grow back in time, bodies are cut and thrown. Pure numbers (server/SixPowers flies it,
 * sixpowers/SixArt draws it).
 */
public final class Rankyaku {
    private Rankyaku() {
    }

    /** Ticks to a full charge, and the longest it can be held (then it goes by itself). */
    public static final int FULL = 60;
    public static final int MOST = 200;
    /** The blade's span across, uncharged and fully charged (blocks), and the share it grows by with Armament Haki on. */
    public static final double WIDTH_LEAST = 2.5;
    public static final double WIDTH_MOST = 9.0;
    public static final double HAKI = 1.5;
    /** How fast it flies (blocks a tick) and how far. */
    public static final double SPEED = 2.2;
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
    /** The clips: the breakdance held, and the sweep of the leg. */
    public static final String CHARGE_CLIP = "style_six_powers_rankyaku_charge";
    /** The spin's spring off the ground (blocks a tick up), how long it rises before it hangs (ticks), how fast it sinks at most. */
    public static final double SPRING = 0.62;
    public static final int SPRING_TICKS = 7;
    public static final double SINK = 0.02;
    public static final String RELEASE_CLIP = "style_six_powers_rankyaku";

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    /** How charged it is after being held {@code held} ticks (0 to 1, easing out: quick at first). */
    public static double charge(long held) {
        double u = clamp(held / (double) FULL);
        return 1.0 - (1.0 - u) * (1.0 - u);
    }

    /** The blade's span across. */
    public static double width(double charge, boolean haki) {
        return (WIDTH_LEAST + (WIDTH_MOST - WIDTH_LEAST) * clamp(charge)) * (haki ? HAKI : 1.0);
    }

    public static float damage(double charge, boolean haki) {
        float d = (float) (DAMAGE_LEAST + (DAMAGE_MOST - DAMAGE_LEAST) * clamp(charge));
        return haki ? d * HAKI_DAMAGE : d;
    }

    /** The ticks it flies to reach {@code distance}. */
    public static int flight(double distance) {
        return Math.max(1, (int) Math.ceil(distance / SPEED));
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
