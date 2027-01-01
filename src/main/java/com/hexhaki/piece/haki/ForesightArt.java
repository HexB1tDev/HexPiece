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
package com.hexhaki.piece.haki;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * How Visual Haki's foresight looks (client/haki/ForesightFx draws it into the level): a fixed circle on whoever is about to strike and a
 * ring closing in on it, the two meeting as the blow lands; a broken ring turning for a shot held back, which may come at any moment; and a
 * fine line along which a shot in the air will fly. Calm blue while there is time, red as it runs out, pale for a blow that will fall short. Everything is
 * made of light and drawn at its place in the level: a wall in front of it hides it, as it hides whoever it is on.
 *
 * <p>Points are relative to the eye.
 */
public final class ForesightArt {
    public static final int CALM = 0x6FC3FF;
    public static final int DANGER = 0xFF3B2E;
    public static final int SHORT = 0xC9D6E2;
    /** How much wider than its circle the ring is for every tick left: the same pace for everybody, so its timing can be learnt. */
    public static final double CLOSES = 0.065;
    /** From this many ticks before the blow the blue turns, and by this many it is all red. */
    static final double WARMS = 13.0;
    static final double HOT = 4.0;
    private static final int ROUND = 56;

    private ForesightArt() {
    }

    /** The circle's radius on a body {@code height} tall and {@code wide} across (blocks). */
    public static double radius(double wide, double height) {
        return Math.max(0.5, Math.min(4.5, Math.max(wide * 0.75, height * 0.36)));
    }

    /** The radius of the circle where a shot will arrive, {@code distance} blocks from the eye: small, however near that is. */
    public static double met(double distance) {
        return Math.max(0.08, Math.min(0.3, distance * 0.055));
    }

    /** The colour {@code left} ticks before the blow; {@code danger} (0 to 1): how surely it will reach. */
    public static int tint(double left, double danger) {
        double heat = Math.max(0.0, Math.min(1.0, (WARMS - left) / (WARMS - HOT)));
        return mix(SHORT, mix(CALM, DANGER, heat), danger);
    }

    /**
     * A blow on its way: {@code left} ticks until it lands, {@code danger} how surely it reaches, {@code shown} how far it has faded in
     * (0 to 1), {@code held}: nobody can tell when. {@code right} and {@code up}: the eye's own.
     */
    public static void blow(FireMesh.Sink sink, double[] at, double[] right, double[] up, double radius, double left, double danger, boolean held,
                            double shown, double seconds) {
        double distance = Math.sqrt(at[0] * at[0] + at[1] * at[1] + at[2] * at[2]);
        double fine = Math.max(0.028, distance * 0.0036);
        double alpha = shown * (0.45 + 0.55 * danger);
        if (held) {
            int colour = mix(SHORT, mix(CALM, DANGER, 0.45 + 0.25 * Math.sin(seconds * 7.0)), danger);
            ring(sink, at, right, up, radius, fine * 0.8, colour, alpha * 0.55, 0.0, 1.0);
            for (int k = 0; k < 3; k++) {
                ring(sink, at, right, up, radius * 1.35, fine * 1.5, colour, alpha, seconds * 0.35 + k / 3.0, 0.2);
            }
            return;
        }
        double ticks = Math.max(0.0, left);
        int colour = tint(ticks, danger);
        ring(sink, at, right, up, radius, fine * 0.8, colour, alpha * 0.5, 0.0, 1.0);
        // it comes in from afar faintly, and strong as it arrives
        double near = Math.max(0.0, 1.0 - ticks / 30.0);
        ring(sink, at, right, up, radius * (1.0 + CLOSES * ticks), fine * (1.0 + 1.1 * near * danger), colour, alpha * (0.45 + 0.55 * near), 0.0, 1.0);
    }

    /**
     * How much of an image of somebody is shown (0 to 1): {@code body} is where they are, {@code image} where they will be, both from the
     * eye. One right in front of the eye would fill the view, and one between the eye and its own body would hide it: both are let through.
     */
    public static double seen(double[] body, double[] image) {
        double a = Math.sqrt(body[0] * body[0] + body[1] * body[1] + body[2] * body[2]);
        double b = Math.sqrt(image[0] * image[0] + image[1] * image[1] + image[2] * image[2]);
        double near = Math.max(0.0, Math.min(1.0, (b - 1.8) / 2.0));
        if (a < 1.0E-6 || b < 1.0E-6 || b >= a) {
            return near;
        }
        double apart = Math.acos(Math.max(-1.0, Math.min(1.0, (body[0] * image[0] + body[1] * image[1] + body[2] * image[2]) / (a * b))));
        double wide = Math.atan2(0.9, b);
        return near * (0.55 + 0.45 * Math.min(1.0, apart / wide));
    }

    /** The two rings met: a flash thrown out of them, {@code since} ticks ago (gone after {@link #FLASH}). */
    public static final double FLASH = 5.0;

    public static void landed(FireMesh.Sink sink, double[] at, double[] right, double[] up, double radius, double since, double danger) {
        double k = since / FLASH;
        if (k < 0.0 || k >= 1.0) {
            return;
        }
        double distance = Math.sqrt(at[0] * at[0] + at[1] * at[1] + at[2] * at[2]);
        double fine = Math.max(0.05, distance * 0.006) * (1.0 - 0.6 * k);
        int colour = mix(SHORT, mix(0xFFF3EC, DANGER, Math.min(1.0, k * 2.0)), danger);
        ring(sink, at, right, up, radius * (1.0 + 0.45 * Math.sqrt(k)), fine, colour, (1.0 - k) * (0.35 + 0.65 * danger), 0.0, 1.0);
    }

    /** A band of light round {@code at}: from {@code from} turns (0 to 1) on for {@code part} of the way round, soft at both edges. */
    static void ring(FireMesh.Sink sink, double[] at, double[] right, double[] up, double radius, double wide, int rgb, double alpha, double from,
                     double part) {
        int n = Math.max(6, (int) Math.round(ROUND * part));
        int core = argb(mix(rgb, 0xFFFFFF, 0.2), alpha);
        int edge = argb(rgb, 0.0);
        int glow = argb(rgb, alpha * 0.28);
        double[][] was = null;
        for (int i = 0; i <= n; i++) {
            double a = (from + part * i / n) * Math.PI * 2.0;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double[][] now = new double[5][];
            double[] radii = {radius - wide * 3.2, radius - wide, radius, radius + wide, radius + wide * 3.2};
            for (int j = 0; j < 5; j++) {
                now[j] = new double[] {at[0] + (right[0] * c + up[0] * s) * radii[j], at[1] + (right[1] * c + up[1] * s) * radii[j],
                    at[2] + (right[2] * c + up[2] * s) * radii[j]};
            }
            if (was != null) {
                int[] colours = {edge, glow, core, glow, edge};
                // an open band ends softly too
                double e0 = part >= 1.0 ? 1.0 : ends((i - 1) / (double) n);
                double e1 = part >= 1.0 ? 1.0 : ends(i / (double) n);
                for (int j = 0; j < 4; j++) {
                    quad(sink, was[j], was[j + 1], now[j + 1], now[j], dim(colours[j], e0), dim(colours[j + 1], e0), dim(colours[j + 1], e1),
                        dim(colours[j], e1));
                }
            }
            was = now;
        }
    }

    private static double ends(double k) {
        return Math.max(0.0, Math.min(1.0, Math.min(k, 1.0 - k) * 5.0));
    }

    /**
     * Where a shot will fly: a fine line of light through {@code points} (relative to the eye), faint where it starts and bright where it
     * ends.
     */
    public static void line(FireMesh.Sink sink, double[][] points, int rgb, double alpha) {
        int n = points.length - 1;
        double[][] was = null;
        for (int i = 0; i <= n; i++) {
            double[] p = points[i];
            double[] a = points[Math.max(0, i - 1)];
            double[] b = points[Math.min(n, i + 1)];
            double[] along = {b[0] - a[0], b[1] - a[1], b[2] - a[2]};
            // across the line and across the look: a ribbon that always faces the eye
            double[] side = {along[1] * p[2] - along[2] * p[1], along[2] * p[0] - along[0] * p[2], along[0] * p[1] - along[1] * p[0]};
            double length = Math.sqrt(side[0] * side[0] + side[1] * side[1] + side[2] * side[2]);
            double distance = Math.sqrt(p[0] * p[0] + p[1] * p[1] + p[2] * p[2]);
            double wide = length < 1.0E-6 ? 0.0 : Math.max(0.012, distance * 0.0022) / length;
            double k = i / (double) n;
            // it fades out before the eye, so that it never hides what is in front of it
            double shown = alpha * (0.35 + 0.65 * k) * Math.max(0.0, Math.min(1.0, (distance - 0.9) / 1.6));
            double[][] now = new double[3][];
            for (int j = 0; j < 3; j++) {
                double w = (j - 1) * wide * 2.4;
                now[j] = new double[] {p[0] + side[0] * w, p[1] + side[1] * w, p[2] + side[2] * w, shown};
            }
            if (was != null) {
                for (int j = 0; j < 2; j++) {
                    int c0 = argb(mix(rgb, 0xFFFFFF, 0.3), j == 0 ? 0.0 : was[j][3]);
                    int c1 = argb(mix(rgb, 0xFFFFFF, 0.3), j == 0 ? was[j][3] : 0.0);
                    int c2 = argb(mix(rgb, 0xFFFFFF, 0.3), j == 0 ? now[j][3] : 0.0);
                    int c3 = argb(mix(rgb, 0xFFFFFF, 0.3), j == 0 ? 0.0 : now[j][3]);
                    quad(sink, was[j], was[j + 1], now[j + 1], now[j], c0, c1, c2, c3);
                }
            }
            was = now;
        }
    }

    private static void quad(FireMesh.Sink sink, double[] a, double[] b, double[] c, double[] d, int ca, int cb, int cc, int cd) {
        sink.quad(new double[] {a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2], d[0], d[1], d[2]}, new int[] {ca, cb, cc, cd});
    }

    static int argb(int rgb, double alpha) {
        return (int) Math.round(255.0 * Math.max(0.0, Math.min(1.0, alpha))) << 24 | rgb & 0xFFFFFF;
    }

    private static int dim(int argb, double k) {
        return (int) ((argb >>> 24) * k) << 24 | argb & 0xFFFFFF;
    }

    public static int mix(int a, int b, double k) {
        double t = Math.max(0.0, Math.min(1.0, k));
        int out = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            out |= (int) Math.round((a >> shift & 255) + ((b >> shift & 255) - (a >> shift & 255)) * t) << shift;
        }
        return out;
    }
}
