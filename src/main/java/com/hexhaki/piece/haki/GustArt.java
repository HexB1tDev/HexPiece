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
import com.hexhaki.piece.lucci.FangArt;
import com.hexhaki.piece.matter.Matter;
import com.hexhaki.piece.suna.SandMatter;

/**
 * The Conqueror's gust, G tapped, drawn in 3D (pure: FireMesh's quads; client/haki/GustFx draws it, tools/preview/WillShots renders it): a
 * held release's own look driven one way, along the look, in the colours of the will that lets it out:
 * <ul>
 *   <li>a dark heart in a white flash before the face;</li>
 *   <li>three great smooth fronts of pressure, one behind another, filling the cone as they go: a pale one, the will's colour, its dark one;</li>
 *   <li>rings of struck air torn to pieces racing out along the cone, smeared back behind their lips by their own speed, and needles of it
 *   between;</li>
 *   <li>sparks of the will left hanging along the cone, sinking, going out one by one.</li>
 * </ul>
 * {@link #struck} is what it does to whoever it takes: the air bursting past the body. No lightning, and nothing along the ground.
 * {@link #releaseDust} is a held release's dust.
 */
public final class GustArt {
    /** The air's colours: its bright heart and its pale blue-grey edge (seen against the sky). */
    static final int AIR = 0xEEF5FB;
    static final int AIR_EDGE = 0xB4C9DA;
    static final int FRONTS = 3;
    static final int RINGS = 4;
    /** The pieces each is torn into. */
    static final int TEARS = 3;
    static final int NEEDLES = 16;
    static final int SPARKS = 22;
    /** How hard the wind is out of the mouth and how it slows ({@link #front}). */
    static final double SLOWS = 2.2;
    private static final double TURN = Math.PI * 2.0;
    private static final double[] B = new double[6];
    private static final double[] D = new double[6];
    /** The torn air's bands, hottest to last, in the will's colours. */
    private static final int[] LIT = new int[4];

    private GustArt() {
    }

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static double smooth(double v) {
        double t = clamp(v);
        return t * t * (3.0 - 2.0 * t);
    }

    /** How far the wind's front has come (0 to 1) at {@code p} (0 to 1) of its flight: fast out, slowing. */
    public static double front(double p) {
        return 1.0 - Math.pow(1.0 - clamp(p), SLOWS);
    }

    /** The bands of a will's air: {@code rgb} its colour, {@code core} its dark one. */
    private static int[] lit(int rgb, int core) {
        LIT[0] = 0xFFFFFF;
        LIT[1] = FireMesh.mix(rgb, AIR, 0.62);
        LIT[2] = rgb;
        LIT[3] = FireMesh.mix(rgb, core, 0.55);
        return LIT;
    }

    /**
     * The gust from ({@code x}, {@code y}, {@code z}) (the camera at the origin) along ({@code ux}, {@code uy}, {@code uz}) (unit):
     * {@code range} blocks, {@code half} degrees either side, {@code age} ticks old, {@code strength} 0 to 1 (the releaser's mastery: a stronger
     * will's is denser), in the will's colour {@code rgb} and its dark one {@code core}, {@code seed} its own.
     */
    public static void gust(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double range, double half,
                            double age, double strength, int rgb, int core, int seed) {
        gust(sink, x, y, z, ux, uy, uz, range, half, age, strength, rgb, core, seed, Double.POSITIVE_INFINITY);
    }

    /** The same, stopped {@code stop} blocks out (another wind meets it there): nothing of it goes further. */
    public static void gust(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double range, double half,
                            double age, double strength, int rgb, int core, int seed, double stop) {
        if (age < 0.0 || age > GustRules.LIFE) {
            return;
        }
        double st = 0.75 + 0.25 * clamp(strength);
        double tan = Math.tan(Math.toRadians(half));
        // the flash, never wider than its share of the view: whoever lets it out sees past it
        double near = Math.sqrt(x * x + y * y + z * z);
        double flash = clamp(1.0 - age / 5.0);
        if (flash > 0.0) {
            double r = Math.min(0.34 * near, 0.35 + 0.62 * Math.sqrt(age));
            FireMesh.shell(sink, x, y, z, r, FireMesh.mix(rgb, AIR, 0.85), 0.85 * flash * flash, 0.0);
            FireMesh.shell(sink, x, y, z, r * 1.7, rgb, 0.45 * flash * flash, 0.0);
            FireMesh.shell(sink, x, y, z, 0.24 + 0.06 * age, core, 0.85 * flash * smooth((near - 1.2) / 1.5), 0.0); // (never over their own eyes)
        }
        // the fronts
        for (int k = 0; k < FRONTS; k++) {
            double t = (age - 1.7 * k) / (GustRules.BLOWN - 1.0 * k);
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double d = range * (1.0 - 0.09 * k) * front(t);
            double fade = Math.pow(1.0 - t, 0.75) * Math.min(1.0, t * 9.0) * st * clamp(1.0 - (d - stop));
            if (fade <= 0.0) {
                continue;
            }
            double r = 0.3 + d * tan * (0.98 - 0.13 * k);
            int crest = k == 0 ? AIR : rgb;
            int body = k == 0 ? FireMesh.mix(rgb, AIR, 0.35) : k == 1 ? rgb : core;
            FangArt.front(sink, x + ux * d, y + uy * d, z + uz * d, ux, uy, uz, r, crest, body, (k == 2 ? 0.95 : 1.15) * fade, seed + k * 5);
        }
        // the rings of air torn along with them
        int[] lit = lit(rgb, core);
        for (int k = 0; k < RINGS; k++) {
            double t = (age - 1.35 * k) / GustRules.BLOWN;
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double d = range * (0.96 - 0.1 * k) * front(t);
            double speed = SLOWS * Math.pow(1.0 - t, SLOWS - 1.0); // 2.2 at first, then less and less
            double r = 0.3 + d * tan * (0.97 - 0.2 * (k % 2) - 0.05 * k);
            double fade = Math.pow(1.0 - t, 0.7) * Math.min(1.0, t * 9.0) * st * smooth((near + d - 1.4) / 1.6) * clamp(1.0 - (d - stop));
            for (int i = 0; i < TEARS; i++) {
                int s = seed * 41 + k * 17 + i * 5;
                double turn = TURN * (i + 0.5 * FireMesh.rand(s, 1)) / TEARS + k * 1.1 + 0.25 * t;
                double sweep = TURN / TEARS * (0.45 + 0.4 * FireMesh.rand(s, 2));
                double off = r * (1.0 + 0.1 * (FireMesh.rand(s, 3) - 0.5));
                double lag = d - 0.05 * range * FireMesh.rand(s, 4) * t;
                torn(sink, x + ux * lag, y + uy * lag, z + uz * lag, ux, uy, uz, off, turn, sweep, 0.5 + d * tan * 0.55, 0.5 + 0.13 * range * speed * 0.6,
                    lit, fade, s);
            }
        }
        double ahead = near < 2.0 ? 2.6 : 0.6; // clear of the eyes of whoever lets it out
        FangArt.needles(sink, x + ux * ahead, y + uy * ahead, z + uz * ahead, ux, uy, uz, Math.toRadians(half * 0.92), NEEDLES,
            Math.min(stop, range * 0.9), 1.5, 0.05, lit, age / GustRules.BLOWN, seed + 3);
        sparks(sink, x, y, z, ux, uy, uz, Math.min(stop, range), half, age, rgb, seed);
    }

    /** A torn piece's rows, lip to tail: how far in and back each lies (shares of its depth and its smear), and how strong it is. */
    private static final double[] IN = {0.0, 0.26, 0.62, 1.0};
    private static final double[] BACK = {0.0, 0.06, 0.32, 1.0};
    private static final double[] GLOW = {0.0, 0.95, 0.55, 0.0};
    private static final int STEPS = 26;
    private static final double[] ROWS = new double[4 * (STEPS + 1) * 3];
    private static final double[] SHINE = new double[4 * (STEPS + 1)];
    private static final double[] XYZ = new double[12];
    private static final int[] ARGB = new int[4];

    /** The struck air of a will, in the nine tones the torn clouds are shaded in; the last few made are kept. */
    private static final Matter[] AIRS = new Matter[4];
    private static final int[] AIR_OF = new int[4];
    private static int airs;

    private static Matter air(int rgb) {
        for (int i = 0; i < AIRS.length; i++) {
            if (AIRS[i] != null && AIR_OF[i] == rgb) {
                return AIRS[i];
            }
        }
        int[] tones = new int[9];
        for (int i = 0; i < tones.length; i++) {
            double t = i / 8.0;
            int grey = FireMesh.mix(0x6F8496, 0xFFFFFF, Math.pow(t, 0.7));
            tones[i] = FireMesh.mix(grey, rgb, 0.42 * (1.0 - t) * (1.0 - 0.3 * t));
        }
        int at = airs++ & 3;
        AIR_OF[at] = rgb;
        return AIRS[at] = new Matter(tones);
    }

    /**
     * Two gusts met ({@code x}, ...), {@code radius} round, {@code age} ticks ago, ({@code nx}, ...) (unit) from the first releaser to the second: a
     * flash, each wind's own half of a burst of torn air rolling back on itself, and both turned aside in rings that race out where they met.
     * Each side in its own will's colours ({@code rgb}, {@code core} the first's, {@code rgb2}, {@code core2} the second's).
     */
    public static void met(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double radius, double age, int rgb, int core,
                           int rgb2, int core2, int seed) {
        if (age < 0.0 || age > GustRules.MET_LIFE) {
            return;
        }
        double near = Math.sqrt(x * x + y * y + z * z);
        double flash = clamp(1.0 - age / 5.0);
        if (flash > 0.0) {
            double r = Math.min(0.3 * near, radius * (0.2 + 0.32 * Math.sqrt(age)));
            FireMesh.shell(sink, x, y, z, r, 0xFFFFFF, 0.95 * flash * flash, 0.0);
            FireMesh.shell(sink, x, y, z, r * 1.5, FireMesh.mix(rgb, rgb2, 0.5), 0.5 * flash * flash, 0.0);
        }
        double p = age / GustRules.MET_LIFE;
        double open = front(p * 1.15);
        // the burst: puffs of struck air driven apart, each wind's on its own side, going by shrinking
        FireMesh.basis(nx, ny, nz, D);
        Matter one = air(rgb);
        Matter two = air(rgb2);
        for (int i = 0; i < 20; i++) {
            int s = seed * 31 + i * 7;
            double side = (i & 1) == 0 ? -1.0 : 1.0;
            double a = i * 2.399963 + FireMesh.rand(s, 1);
            double lean = 0.15 + 0.85 * FireMesh.rand(s, 2);
            double across = Math.sqrt(1.0 - 0.55 * lean * lean);
            double d = radius * (0.4 + 0.75 * FireMesh.rand(s, 3)) * open;
            double left = clamp((0.42 + 0.34 * FireMesh.rand(s, 4) - p) / 0.4);
            double r = radius * (0.17 + 0.12 * FireMesh.rand(s, 5)) * Math.min(1.0, 0.3 + age * 0.22) * (0.75 + 0.5 * p);
            double cx = x + (nx * side * lean * 0.75 + (D[0] * Math.cos(a) + D[3] * Math.sin(a)) * across) * d;
            double cy = y + (ny * side * lean * 0.75 + (D[1] * Math.cos(a) + D[4] * Math.sin(a)) * across) * d + 0.25 * radius * p * p;
            double cz = z + (nz * side * lean * 0.75 + (D[2] * Math.cos(a) + D[5] * Math.sin(a)) * across) * d;
            r = Math.min(r, (Math.sqrt(cx * cx + cy * cy + cz * cz) - 0.7) * 0.3); // (never over the eyes of whoever stands in it)
            if (r > 0.05 && left > 0.0) {
                SandMatter.cloud(side < 0.0 ? one : two, sink, cx, cy, cz, r, 0.95, 5.4 - 1.2 * p, smooth(1.0 - left), 0.8 * Math.min(1.0, 1.6 * left),
                    age * 0.6, s);
            }
        }
        // the two winds turned aside: rings of torn air racing out where they met, each a little on its own side
        for (int k = 0; k < 4; k++) {
            double t = (age - 0.8 * (k / 2)) / 13.0;
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double side = (k & 1) == 0 ? -1.0 : 1.0;
            int[] lit = side < 0.0 ? lit(rgb, core) : lit(rgb2, core2);
            double r = 0.3 + radius * (1.75 - 0.5 * (k / 2)) * front(t);
            double off = side * (0.12 + 0.35 * radius * t * 0.4);
            for (int i = 0; i < TEARS; i++) {
                int s = seed * 43 + k * 19 + i * 5;
                torn(sink, x + nx * off, y + ny * off, z + nz * off, nx * side, ny * side, nz * side, r * (1.0 + 0.08 * (FireMesh.rand(s, 3) - 0.5)),
                    TURN * (i + 0.5 * FireMesh.rand(s, 1)) / TEARS + k * 0.9, TURN / TEARS * (0.5 + 0.4 * FireMesh.rand(s, 2)), 0.3 + r * 0.3, 0.3,
                    lit, 0.95 * Math.pow(1.0 - t, 0.8) * Math.min(1.0, t * 8.0), s);
            }
        }
        FangArt.needles(sink, x, y, z, nx, ny, nz, Math.PI, 14, radius * 1.7, 1.0, 0.045, lit(FireMesh.mix(rgb, rgb2, 0.5), core), age / 11.0, seed + 3);
    }

    /**
     * A piece of a ring of struck air flying along ({@code ux}, ...) (unit), the ring's middle at ({@code x}, ...), {@code radius} round: from the
     * angle {@code start} through {@code sweep} radians, drawn to nothing at both its ends, its lip hard and bright, {@code deep} in toward
     * the middle and smeared {@code back} behind it in ragged streaks.
     */
    static void torn(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double start, double sweep,
                     double deep, double back, int[] lit, double alpha, int seed) {
        if (alpha < 0.006) {
            return;
        }
        FireMesh.basis(ux, uy, uz, B);
        int n = Math.max(8, Math.min(STEPS, (int) Math.round(STEPS * (0.35 + 0.65 * FireMesh.quality))));
        for (int i = 0; i <= n; i++) {
            double s = i / (double) n;
            double a = start + sweep * s;
            double c = Math.cos(a);
            double q = Math.sin(a);
            double ox = B[0] * c + B[3] * q;
            double oy = B[1] * c + B[4] * q;
            double oz = B[2] * c + B[5] * q;
            double full = Math.pow(Math.max(0.0, Math.sin(Math.PI * s)), 0.7);
            double streak = 0.5 + 0.5 * FireMesh.noise(a * 4.0, radius * 0.3, seed * 0.37, seed);
            double fine = 0.5 + 0.5 * FireMesh.noise(a * 11.0, 3.0, seed * 0.61, seed + 9);
            double inward = Math.min(radius * 0.8, deep * full * 0.72);
            double behind = back * full * (0.35 + 0.65 * streak);
            for (int k = 0; k < 4; k++) {
                int at = (k * (STEPS + 1) + i) * 3;
                double r = radius - inward * IN[k] * (k < 2 ? 1.0 : 0.6 + 0.7 * streak); // (its lip stays one clean sweep)
                double b = behind * BACK[k];
                ROWS[at] = x + ox * r - ux * b;
                ROWS[at + 1] = y + oy * r - uy * b;
                ROWS[at + 2] = z + oz * r - uz * b;
                SHINE[k * (STEPS + 1) + i] = clamp(alpha * GLOW[k] * full * (k == 1 ? 0.3 + 0.7 * smooth(streak * 1.5) : 0.25 + 0.75 * fine));
            }
        }
        for (int k = 0; k < 3; k++) {
            int near = k == 0 ? lit[1] : k == 1 ? lit[0] : lit[2];
            int far = k == 0 ? lit[0] : k == 1 ? lit[2] : lit[3];
            for (int i = 0; i < n; i++) {
                corner(0, k, i, near);
                corner(1, k, i + 1, near);
                corner(2, k + 1, i + 1, far);
                corner(3, k + 1, i, far);
                if ((ARGB[0] >>> 24 | ARGB[1] >>> 24 | ARGB[2] >>> 24 | ARGB[3] >>> 24) != 0) {
                    sink.quad(XYZ, ARGB);
                }
            }
        }
    }

    private static void corner(int c, int row, int i, int rgb) {
        int at = row * (STEPS + 1) + i;
        System.arraycopy(ROWS, at * 3, XYZ, c * 3, 3);
        ARGB[c] = FireMesh.argb(SHINE[at], rgb);
    }

    /** A direction within {@code half} degrees of ({@code ux}, {@code uy}, {@code uz}): round it by {@code phi} (radians), out by {@code out} (0 to 1). */
    private static void direction(double ux, double uy, double uz, double half, double phi, double share, double[] out) {
        FireMesh.basis(ux, uy, uz, B);
        double theta = Math.sqrt(share) * Math.toRadians(half);
        double s = Math.sin(theta);
        double c = Math.cos(theta);
        out[0] = ux * c + (B[0] * Math.cos(phi) + B[3] * Math.sin(phi)) * s;
        out[1] = uy * c + (B[1] * Math.cos(phi) + B[4] * Math.sin(phi)) * s;
        out[2] = uz * c + (B[2] * Math.cos(phi) + B[5] * Math.sin(phi)) * s;
    }

    /** What is left of the will in the air of the cone: small sparks carried out with the wind, hanging, sinking, going out one by one. */
    private static void sparks(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double range, double half,
                               double age, int rgb, int seed) {
        int n = FangArt.many(SPARKS);
        double quality = FireMesh.quality;
        FireMesh.quality = quality * 0.5; // specks: round enough with the fewest faces
        try {
            for (int i = 0; i < n; i++) {
                int s = seed * 13 + 900 + i;
                double ends = GustRules.LIFE * (0.5 + 0.5 * FireMesh.rand(s, 1));
                double left = clamp((ends - age) / (ends * 0.55)) * Math.min(1.0, age / 2.0);
                if (left <= 0.0) {
                    continue;
                }
                direction(ux, uy, uz, half * 0.95, i * 2.399963, FireMesh.rand(s, 3), D);
                double d = 0.9 + range * (0.12 + 0.75 * FireMesh.rand(s, 4)) * (1.0 - Math.exp(-age * 0.2));
                double px = x + D[0] * d + 0.1 * Math.sin(age * 0.16 + i);
                double py = y + D[1] * d - 0.0014 * age * age;
                double pz = z + D[2] * d + 0.1 * Math.cos(age * 0.13 + i);
                double flicker = 0.75 + 0.25 * Math.sin(age * 1.1 + i * 2.0);
                FireMesh.shell(sink, px, py, pz, 0.13 * flicker, rgb, 0.75 * left, 0.0);
                FireMesh.shell(sink, px, py, pz, 0.05, AIR, 0.9 * left, 0.2 * left);
            }
        } finally {
            FireMesh.quality = quality;
        }
    }

    /**
     * Whoever the wind takes, {@code age} ticks after it reached them: at the middle of the body ({@code x}, ...), {@code tall} blocks high, the air
     * bursting past them along ({@code ux}, ...) (unit) in the will's colours.
     */
    public static void struck(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double tall, double age, int rgb,
                              int core, int seed) {
        double t = age / GustRules.STRUCK;
        if (t < 0.0 || t >= 1.0) {
            return;
        }
        double size = Math.max(0.6, Math.min(3.0, tall * 0.5));
        double fade = Math.pow(1.0 - t, 0.9);
        double go = smooth(Math.min(1.0, t * 1.6));
        FireMesh.shell(sink, x, y, z, size * (0.35 + 0.5 * go), FireMesh.mix(rgb, AIR, 0.7), 0.6 * fade * fade, 0.0);
        FangArt.front(sink, x + ux * size * go, y + uy * size * go, z + uz * size * go, ux, uy, uz, size * (0.5 + 1.1 * go), AIR, rgb, 1.1 * fade, seed);
        int[] lit = lit(rgb, core);
        double out = size * (0.45 + 0.8 * go);
        double on = size * 1.5 * go;
        for (int i = 0; i < 3; i++) {
            torn(sink, x + ux * on, y + uy * on, z + uz * on, ux, uy, uz, out * (0.9 + 0.2 * FireMesh.rand(seed, i)), TURN * (i + 0.5 * FireMesh.rand(seed, i + 5)) / 3.0,
                TURN * 0.28, size * 0.8, size * (1.6 - t), lit, fade, seed + i);
        }
        FangArt.needles(sink, x, y, z, ux, uy, uz, 1.0, 7, size * 3.2, 0.7, 0.04, lit, t, seed + 11);
    }

    /** How long a held release's dust is drawn (ticks). */
    public static final int DUST_LIFE = 27;
    /** The furthest it rolls (blocks). */
    public static final double DUST_REACH = 12.0;
    /** Its colours, lit, in half light and in shade. */
    static final int DUST_LIGHT = 0xE2D7BF;
    static final int DUST_MID = 0xBFB092;
    static final int DUST_SHADE = 0x8E7F65;
    /** Drawn at this share of the effects' detail. */
    static final double DUST_DETAIL = 0.18;
    /** A cloud of it is never wider than this share of how far it is from the eyes: one beside them never fills the view. */
    static final double DUST_WIDE = 0.2;

    /**
     * A held release's dust off the ground under the releaser ({@code x}, {@code gy}, {@code z}: the camera at the origin), {@code radius}
     * the release's, {@code power} its charge (a fuller one throws more), {@code age} ticks old: a bank of billowing clouds driven out
     * low round them, solid and lit from above as smoke is drawn everywhere else (FireMesh.cloud), so close that they are one; then the whole
     * bank settles, sinking into the ground it came off, before its clouds have spread far enough to be seen apart.
     */
    public static void releaseDust(FireMesh.Sink sink, double x, double gy, double z, double radius, double power, double age, int seed) {
        double p = age / DUST_LIFE;
        if (p <= 0.0 || p >= 1.0) {
            return;
        }
        double pw = clamp(power);
        double reach = Math.max(3.0, Math.min(DUST_REACH, radius * 0.4)) * (0.6 + 0.4 * pw);
        double quality = FireMesh.quality;
        FireMesh.quality = quality * DUST_DETAIL;
        try {
            bank(sink, x, gy, z, reach, pw, (int) Math.round(11 + 8 * pw), p, age, seed);
            if (pw > 0.45) {
                bank(sink, x, gy, z, reach * 0.62, pw, 9, p, age, seed + 57);
            }
        } finally {
            FireMesh.quality = quality;
        }
    }

    /** One bank of it: {@code n} clouds {@code reach} blocks out by its end, {@code p} of its time gone. */
    private static void bank(FireMesh.Sink sink, double x, double gy, double z, double reach, double pw, int n, double p, double age, int seed) {
        double out = 0.7 + (reach - 0.7) * front(p);
        double swell = Math.min(1.0, 0.3 + p * 6.0);
        for (int i = 0; i < n; i++) {
            int s = seed * 29 + i;
            double a = (i + 0.6 * FireMesh.rand(s, 1)) * Math.PI * 2.0 / n;
            double d = out * (0.84 + 0.3 * FireMesh.rand(s, 2));
            double lasts = 0.48 + 0.14 * FireMesh.rand(s, 4);
            double left = clamp((lasts - p) / (lasts * 0.7));
            // as wide as its share of the ring needs, so the bank stays whole while it goes out
            double r = Math.min(1.45, 0.35 + 3.3 * out / n) * (0.7 + 0.6 * FireMesh.rand(s, 3)) * (0.65 + 0.5 * pw) * swell * (0.35 + 0.65 * left * (2.0 - left));
            double cx = x + Math.cos(a) * d;
            double cy = gy + (0.42 - 1.9 * (1.0 - left) * (1.0 - left)) * r + 0.35 * p * FireMesh.rand(s, 5) * left;
            double cz = z + Math.sin(a) * d;
            r = Math.min(r, (Math.sqrt(cx * cx + cy * cy + cz * cz) - 0.6) * DUST_WIDE);
            if (r >= 0.05 && left > 0.0) {
                FireMesh.cloud(sink, cx, cy, cz, r, 0.42, DUST_LIGHT, DUST_MID, DUST_SHADE, 1.0, age, s);
            }
        }
    }
}
