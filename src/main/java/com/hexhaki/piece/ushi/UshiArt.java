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
package com.hexhaki.piece.ushi;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.lucci.DemiseArt;
import com.hexhaki.piece.lucci.FangArt;

/**
 * The Ushi Ushi no Mi's effects as 3D geometry, made of the same torn air as the Six Powers' other master fights with (lucci/FangArt): what the
 * body strikes with is lit in a giraffe's hide, white through cream into tan ({@link #HIDE}); what the legs kick off is pale-blue air
 * ({@link #AIR}, the blades themselves sixpowers/SixArt.yoru). The nose is long and square, so what it fires is square: a bullet of air with
 * four corners and frames of the same shape opening behind it ({@link #bullet}). The neck drags the wind after it in one broad sheet
 * ({@link #swing}) that flies on as a crescent ({@link #gale}); the heel breaks the ground where there is ground (gura/QuakeArt) and only the
 * air where there is none ({@link #heel}). Every point is relative to the camera, ages in ticks. Pure, so the tests count what each draws.
 */
public final class UshiArt {
    private UshiArt() {
    }

    /** Light from the hottest to the last of the afterglow: a giraffe's hide, and the air of the kicks. */
    public static final int[] HIDE = {0xFFFFFF, 0xFFF3D9, 0xEDBB72, 0x8F5E2C};
    public static final int[] AIR = FangArt.STEEL;

    /** Dust kicked up off the ground: sandy browns, darkest first (FireMesh's band order). */
    public static final int[] DUST = {0x4A3A2A, 0x5E4A36, 0x735C44, 0x8A7054, 0xA08666, 0xB59C7C, 0xC9B396, 0xDCCAB0};
    public static final int WHITE = 0xFFFFFF;
    public static final int SHOCK = 0xEAF4FF;

    public static final double PUFF_LIFE = 22.0;
    public static final double RING_LIFE = 8.0;
    public static final double SHIFT_LIFE = 18.0;
    public static final double BLOW_LIFE = 14.0;
    public static final double BULLET_LIFE = 13.0;
    public static final double GALE_LIFE = 9.0;
    public static final double EXPLOSION_LIFE = 18.0;
    public static final double HEEL_LIFE = QuakeArt.BLOW_LIFE;

    static double clamp(double v) {
        return FangArt.clamp(v);
    }

    static double ease(double u) {
        return FangArt.ease(u);
    }

    // ------------------------------------------------------------------------------------------------------ the shapes

    /** How a square front opens from its blunt point to its rim: how far out each row lies, how far behind the point, how bright it is. */
    private static final double[] OUT = {0.0, 0.42, 0.72, 0.92, 1.0, 1.07};
    private static final double[] BACK = {0.0, 0.05, 0.16, 0.36, 0.56, 0.78};
    private static final double[] GLOW = {0.10, 0.16, 0.34, 0.62, 0.55, 0.0};
    private static final int ROUND = 32;
    private static final double[] ROWS = new double[6 * (ROUND + 1) * 3];
    private static final double[] BASE = new double[6];
    private static final double[] XYZ = new double[12];
    private static final int[] ARGB = new int[4];

    private static void corner(int k, int at, int argb) {
        XYZ[k * 3] = ROWS[at];
        XYZ[k * 3 + 1] = ROWS[at + 1];
        XYZ[k * 3 + 2] = ROWS[at + 2];
        ARGB[k] = argb;
    }

    /**
     * A front of air struck by something square, driven along ({@code ux}, ...) (unit) with its point at ({@code x}, ...): {@code size} from its
     * middle to a side, its corners just rounded, in the light {@code body} swelling to {@code crest} at its shoulders and to nothing at its rim;
     * {@code hollow}: the frame alone, its middle clear (what the bullet leaves behind it).
     */
    public static void square(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, int crest, int body,
                              boolean hollow, double alpha) {
        if (alpha < 0.006 || size < 0.02) {
            return;
        }
        FireMesh.basis(ux, uy, uz, BASE);
        int n = FireMesh.quality < 0.6 ? ROUND / 2 : ROUND;
        for (int k = 0; k < OUT.length; k++) {
            for (int i = 0; i <= n; i++) {
                double a = (i % n + 0.5) * Math.PI * 2.0 / n;
                double c = Math.cos(a);
                double s = Math.sin(a);
                // a rounded square: the circle pushed out to its corners
                double r = Math.pow(Math.pow(Math.abs(c), 7.0) + Math.pow(Math.abs(s), 7.0), -1.0 / 7.0) * OUT[k] * size;
                double behind = -BACK[k] * size * (hollow ? 0.22 : 1.0);
                int at = (k * (ROUND + 1) + i) * 3;
                ROWS[at] = x + ux * behind + (BASE[0] * c + BASE[3] * s) * r;
                ROWS[at + 1] = y + uy * behind + (BASE[1] * c + BASE[4] * s) * r;
                ROWS[at + 2] = z + uz * behind + (BASE[2] * c + BASE[5] * s) * r;
            }
        }
        for (int k = hollow ? 1 : 0; k + 1 < OUT.length; k++) {
            int in = FireMesh.argb(clamp(alpha * (hollow && k <= 2 ? 0.12 * (k - 1) : GLOW[k])), FireMesh.mix(body, crest, k / 4.0));
            int out = FireMesh.argb(clamp(alpha * (hollow && k + 1 <= 2 ? 0.12 * k : GLOW[k + 1])), FireMesh.mix(body, crest, Math.min(1.0, (k + 1) / 4.0)));
            for (int i = 0; i < n; i++) {
                int a = (k * (ROUND + 1) + i) * 3;
                int b = ((k + 1) * (ROUND + 1) + i) * 3;
                corner(0, a, in);
                corner(1, a + 3, in);
                corner(2, b + 3, out);
                corner(3, b, out);
                sink.quad(XYZ, ARGB);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the blows

    /** A blow of the body landing at ({@code x}, ...) along ({@code dx}, ...) (unit), {@code size} its strength; {@code heavy}: the air breaks with it. */
    public static void blow(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, boolean heavy, double age,
                            int seed) {
        if (age < 0.0 || age >= BLOW_LIFE) {
            return;
        }
        if (!heavy) {
            FangArt.pierce(sink, x, y, z, dx, dy, dz, size, age, HIDE, seed);
            return;
        }
        double u = age / BLOW_LIFE;
        FangArt.pop(sink, x, y, z, 0.7 * size, HIDE[1], age);
        for (int k = 0; k < 2; k++) {
            double t = clamp((age - 1.6 * k) / 9.0);
            if (age >= 1.6 * k && t < 1.0) {
                double out = (0.2 + 1.7 * ease(t)) * size;
                FangArt.front(sink, x + dx * out, y + dy * out, z + dz * out, dx, dy, dz, (0.5 + 1.5 * ease(t)) * size * (1.0 - 0.3 * k), HIDE[0], HIDE[2],
                    1.35 * (1.0 - t), seed + k);
            }
        }
        FangArt.gust(sink, x, y, z, dx, dy, dz, 1.1, 8, 3.0 * size, 0.3 * size, false, age, BLOW_LIFE, seed + 3);
        FangArt.needles(sink, x, y, z, dx, dy, dz, 1.35, 14, 3.4 * size, 0.9 * size, 0.06 * size, HIDE, u * 1.25, seed + 5);
    }

    /**
     * What the nose fires from ({@code x}, ...) along ({@code dx}, ...) (unit), {@code range} far, {@code size} its half width: a square bullet of
     * air with a white core, square frames opening behind it where it has passed; the muzzle's own burst as it leaves.
     */
    public static void bullet(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double range, double size, double age,
                              int seed) {
        if (age < 0.0 || age >= BULLET_LIFE) {
            return;
        }
        double run = range * clamp((age + 0.4) / flight(range));
        double gone = clamp((age - flight(range) + 0.4) / 5.0);
        double tail = run * clamp((age - 1.5) / (flight(range) + 3.0));
        double live = 1.0 - gone;
        boolean great = size > 0.75;
        FangArt.pop(sink, x, y, z, (great ? 1.7 : 1.1) * size, HIDE[1], age);
        if (run - tail > 0.3) {
            for (int k = 0; k < (great ? 2 : 1); k++) {
                DemiseArt.line(sink, x + dx * tail, y + dy * tail, z + dz * tail, x + dx * run, y + dy * run, z + dz * run, 0, 1, 0, 0.0,
                    (great ? 2.6 - 1.4 * k : 1.7) * size, k == 0 && great ? HIDE[1] : HIDE[0], HIDE[2], live * (k == 0 && great ? 0.7 : 1.0));
            }
        }
        square(sink, x + dx * run, y + dy * run, z + dz * run, dx, dy, dz, size * (0.75 + 0.35 * ease(age / 3.0) + 0.7 * ease(gone)), HIDE[0], HIDE[2], false,
            1.6 * live);
        // the frames it leaves hanging where it passed, each opening as it thins
        int frames = 2 + (int) Math.min(4.0, range / 4.0);
        for (int k = 0; k < frames; k++) {
            double at = range * (k + 0.35) / frames;
            double since = age - flight(range) * at / range;
            double t = since / 7.0;
            if (since >= 0.0 && t < 1.0) {
                square(sink, x + dx * at, y + dy * at, z + dz * at, dx, dy, dz, size * (0.5 + 1.25 * ease(t)), HIDE[0], HIDE[2], true,
                    1.3 * (1.0 - t) * (1.0 - t));
            }
        }
        FangArt.gust(sink, x, y, z, dx, dy, dz, 1.0, great ? 9 : 5, 2.6 * size + 0.8, 0.36 * size + 0.08, false, age, 9.0, seed + 1);
        if (great) { // the air split by it all down its way
            for (int k = 1; k <= 3; k++) {
                double at = range * k / 3.6;
                FangArt.gust(sink, x + dx * at, y + dy * at, z + dz * at, dx, dy, dz, 1.35, 4, 2.4 * size, 0.3 * size, false, age - flight(range) * at / range,
                    9.0, seed + 10 + k);
            }
            FangArt.front(sink, x + dx * (0.4 + 1.6 * ease(age / 6.0)), y + dy * (0.4 + 1.6 * ease(age / 6.0)), z + dz * (0.4 + 1.6 * ease(age / 6.0)), dx, dy, dz,
                (0.7 + 2.0 * ease(age / 6.0)) * size, HIDE[0], HIDE[2], 1.4 * (1.0 - clamp(age / 8.0)), seed + 4);
        }
        FangArt.needles(sink, x, y, z, dx, dy, dz, great ? 0.22 : 0.35, great ? 20 : 12, range * 0.8, 1.8 * size + 0.5, 0.05 + 0.03 * size, HIDE, age / 9.0,
            seed + 2);
    }

    /** The ticks a bullet of the nose's is seen to fly {@code range}. */
    public static double flight(double range) {
        return Math.max(1.5, range / 4.5);
    }

    /** Where the neck's cannon goes off, {@code radius} its reach: the explosion of air at the end of its shot. */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double radius, double age, int seed) {
        double life = EXPLOSION_LIFE;
        if (age < 0.0 || age >= life) {
            return;
        }
        FangArt.boom(sink, x, y, z, 1.25 * radius, age, life, HIDE, false, seed);
        double go = ease(age / 9.0);
        FangArt.front(sink, x + dx * radius * 0.9 * go, y + dy * radius * 0.9 * go, z + dz * radius * 0.9 * go, dx, dy, dz, radius * (0.5 + 0.95 * go), HIDE[0], HIDE[2],
            1.4 * (1.0 - clamp(age / 12.0)), seed + 7);
        FangArt.needles(sink, x, y, z, dx, dy, dz, 1.6, 18, 2.6 * radius, 0.7 * radius, 0.03 * radius, HIDE, age / 13.0, seed + 8);
        square(sink, x + dx * radius * go, y + dy * radius * go, z + dz * radius * go, dx, dy, dz, radius * (0.35 + 0.75 * go), HIDE[0], HIDE[2], true,
            1.4 * (1.0 - clamp(age / 11.0)));
    }

    /**
     * The neck drawn into the body: air sucked toward ({@code x}, ...) (its mouth, pointing ({@code dx}, ...) (unit)) in needles and square frames
     * closing on it, {@code charge} 0 to 1, {@code time} running.
     */
    public static void charge(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double charge, double time, int seed) {
        double c = clamp(charge);
        if (c <= 0.0) {
            return;
        }
        for (int k = 0; k < 2; k++) {
            double t = (time / 11.0 + k * 0.5) % 1.0;
            double size = (0.35 + (1.5 + 0.7 * c) * (1.0 - t)) * (0.6 + 0.4 * c);
            double ahead = 0.3 + 1.8 * (1.0 - t);
            square(sink, x + dx * ahead, y + dy * ahead, z + dz * ahead, dx, dy, dz, size, HIDE[0], HIDE[2], true, 0.9 * c * Math.sin(Math.PI * t));
        }
        FireMesh.basis(dx, dy, dz, BASE);
        int n = FangArt.many(6 + 12 * c);
        for (int i = 0; i < n; i++) {
            double t = (time / (7.0 + 3.0 * FireMesh.rand(seed, i)) + FireMesh.rand(seed, i + 40)) % 1.0;
            double a = Math.PI * 2.0 * FireMesh.rand(seed, i + 80);
            double open = 0.25 + 0.9 * FireMesh.rand(seed, i + 120);
            double vx = dx * Math.cos(open) + (BASE[0] * Math.cos(a) + BASE[3] * Math.sin(a)) * Math.sin(open);
            double vy = dy * Math.cos(open) + (BASE[1] * Math.cos(a) + BASE[4] * Math.sin(a)) * Math.sin(open);
            double vz = dz * Math.cos(open) + (BASE[2] * Math.cos(a) + BASE[5] * Math.sin(a)) * Math.sin(open);
            double out = 0.25 + (2.4 + 1.4 * c) * (1.0 - t) * (1.0 - t * 0.4);
            FireMesh.streak(sink, x + vx * out, y + vy * out, z + vz * out, -vx, -vy, -vz, (0.35 + 0.75 * c) * (0.5 + t), 0.045, HIDE[1 + i % 2],
                (0.35 + 0.5 * c) * Math.sin(Math.PI * t));
        }
    }

    /**
     * The wind the neck drags after it: a sheet through its places over the last moments, newest first, {@code outer} the muzzle's and {@code inner}
     * the middle of the neck's ({@code n} points each, x, y, z): white where the head cuts the air, thinning back and in toward the body to nothing.
     */
    public static void swing(FireMesh.Sink sink, double[] outer, double[] inner, int n, double alpha) {
        if (n < 2 || alpha < 0.006) {
            return;
        }
        for (int i = 0; i + 1 < n; i++) {
            double p = alpha * Math.pow(1.0 - i / (double) (n - 1), 1.3);
            double q = alpha * Math.pow(1.0 - (i + 1) / (double) (n - 1), 1.3);
            // four rows from the body out: nothing, the hide's tan, the white edge the head leaves, nothing again just past it
            double[] at = {0.12, 0.7, 1.0, 1.16};
            double[] glow = {0.0, 0.42, 0.95, 0.0};
            int[] rgb = {HIDE[3], HIDE[2], HIDE[0], HIDE[1]};
            for (int k = 0; k < 3; k++) {
                sheet(0, inner, outer, i, at[k], p * glow[k], rgb[k]);
                sheet(1, inner, outer, i + 1, at[k], q * glow[k], rgb[k]);
                sheet(2, inner, outer, i + 1, at[k + 1], q * glow[k + 1], rgb[k + 1]);
                sheet(3, inner, outer, i, at[k + 1], p * glow[k + 1], rgb[k + 1]);
                sink.quad(XYZ, ARGB);
            }
        }
    }

    private static void sheet(int corner, double[] inner, double[] outer, int i, double t, double alpha, int rgb) {
        for (int c = 0; c < 3; c++) {
            XYZ[corner * 3 + c] = inner[i * 3 + c] + (outer[i * 3 + c] - inner[i * 3 + c]) * t;
        }
        ARGB[corner] = FireMesh.argb(clamp(alpha), rgb);
    }

    /**
     * The wind of the sweep flying on once the neck has passed: a great crescent from ({@code x}, ...) (the height of the head) ahead along
     * ({@code dx}, {@code dz}) (flat, unit), leaning the way the neck went ({@code way} 1 to its left, -1 to its right), out to {@code reach}.
     */
    public static void gale(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, int way, double reach, double age, int seed) {
        if (age < 0.0 || age >= GALE_LIFE) {
            return;
        }
        double u = age / GALE_LIFE;
        double fade = 1.0 - u * u;
        double head = reach * (0.55 + 0.45 * ease(u * 1.2));
        double lean = -0.16 * way;
        double ax = dz * Math.cos(lean);
        double az = -dx * Math.cos(lean);
        for (int k = 0; k < 2; k++) {
            FangArt.crescent(sink, x + dx * (head - 0.9 * k), y - 0.35 * k, z + dz * (head - 0.9 * k), dx, 0.0, dz, ax, Math.sin(lean), az,
                reach * (1.25 - 0.35 * k), 0.85 - 0.3 * k, 0.12, 1.6, HIDE, fade * (1.0 - 0.35 * k), age, seed + k);
        }
        FangArt.needles(sink, x + dx * reach * 0.4, y, z + dz * reach * 0.4, dx, 0.0, dz, 1.0, 12, reach * 0.7, 1.3, 0.05, HIDE, u, seed + 4);
    }

    /**
     * The Sky Slicer in flight at ({@code x}, ...) along ({@code dx}, ...) (unit), its span along ({@code ax}, ...) (unit, square to the flight),
     * {@code width} across, {@code fade} 0 to 1 as it dies: a great crescent thick enough to be seen from behind as from above, two more leaning out of
     * its middle either way, so that it shears the air in a fan and never thins to a line.
     */
    public static void slicer(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double ax, double ay, double az, double width,
                              double age, double fade, boolean haki, int seed) {
        double live = 1.0 - clamp(fade);
        if (live < 0.02) {
            return;
        }
        FangArt.fang(sink, x, y, z, dx, dy, dz, ax, ay, az, width, age, fade, haki, false, false, seed);
        double ux = ay * dz - az * dy;
        double uy = az * dx - ax * dz;
        double uz = ax * dy - ay * dx;
        int[] lit = haki ? FangArt.COATED : AIR;
        double open = 0.35 + 0.65 * ease((age + 0.6) / 3.0);
        for (int k = -1; k <= 1; k += 2) {
            double lean = 0.24 * k;
            double c = Math.cos(lean);
            double s = Math.sin(lean);
            FangArt.crescent(sink, x - dx * 0.5, y - dy * 0.5, z - dz * 0.5, dx, dy, dz, ax * c + ux * s, ay * c + uy * s, az * c + uz * s,
                width * (0.72 + 0.06 * k) * open, 0.45 + 0.1 * width, (0.1 + 0.02 * width) * live, 1.7, lit, 0.9 * live, age, seed + 11 + k);
        }
        FangArt.crescent(sink, x + dx * 0.15, y + dy * 0.15, z + dz * 0.15, dx, dy, dz, ax, ay, az, width * 0.8 * open, 0.35 + 0.07 * width,
            (0.2 + 0.035 * width) * live, 0.6, lit, live, age, seed + 20);
    }

    /**
     * The heel brought down at ({@code x}, ...), {@code radius} its reach: the ground broken where it lies ({@code heights}, in its colours
     * {@code ground}; {@code ground} null: struck in the air, nothing to break) under a burst of struck air.
     */
    public static void heel(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed, double[] heights, int[] ground) {
        if (age < 0.0 || age >= HEEL_LIFE) {
            return;
        }
        if (ground != null) {
            QuakeArt.blow(sink, x, y, z, radius, 0.8, age, seed, heights, ground);
        }
        FangArt.boom(sink, x, y + 0.25 * radius, z, 0.8 * radius, age, 16.0, HIDE, false, seed + 1);
        for (int k = 0; k < 2; k++) {
            double t = (age - 1.5 * k) / 10.0;
            if (t >= 0.0 && t < 1.0) {
                FangArt.front(sink, x, y + (0.2 + 0.55 * k) * radius * ease(t), z, 0, 1, 0, radius * (0.45 + (1.0 - 0.3 * k) * ease(t)), HIDE[0], HIDE[2],
                    1.3 * (1.0 - t), seed + 2 + k);
            }
        }
        FangArt.needles(sink, x, y + 0.1, z, 0, 1, 0, 1.25, 16, 1.5 * radius, 0.35 * radius, 0.02 * radius, HIDE, age / 12.0, seed + 5);
    }

    /**
     * The change at ({@code x}, ...) (the feet), {@code height} the hybrid's: grown ({@code out}), the air is thrown off the body as it shoots up, a
     * front climbing with it and a burst round its chest; back in the human, it falls in over the place the hybrid stood.
     */
    public static void shift(FireMesh.Sink sink, double x, double y, double z, double height, boolean out, double age, int seed) {
        if (age < 0.0 || age >= SHIFT_LIFE) {
            return;
        }
        if (out) {
            FangArt.boom(sink, x, y + 0.45 * height, z, 0.42 * height, age - 1.0, 15.0, HIDE, false, seed);
            for (int k = 0; k < 2; k++) {
                double t = (age - 2.0 * k) / 9.0;
                if (t >= 0.0 && t < 1.0) {
                    FangArt.front(sink, x, y + 0.3 + (0.95 - 0.35 * k) * height * ease(t), z, 0, 1, 0, 1.1 + (1.7 - 0.3 * k) * ease(t), HIDE[0], HIDE[2],
                        1.2 * (1.0 - t), seed + 1 + k);
                }
            }
            FangArt.gust(sink, x, y + 0.35, z, 0, 1, 0, 1.5, 9, 3.6, 0.42, false, age, 12.0, seed + 4);
            FangArt.needles(sink, x, y + 0.4 * height, z, 0, 1, 0, 1.2, 16, 0.75 * height, 1.5, 0.07, HIDE, age / 12.0, seed + 5);
        } else {
            double t = age / 9.0;
            if (t < 1.0) {
                FangArt.front(sink, x, y + 0.9 + 0.8 * height * (1.0 - ease(t)), z, 0, -1, 0, 1.9 - 0.9 * ease(t), HIDE[0], HIDE[2], 1.2 * (1.0 - t * t), seed);
            }
            FangArt.boom(sink, x, y + 1.0, z, 1.5, age - 4.0, 12.0, HIDE, false, seed + 1);
            FangArt.gust(sink, x, y + 1.0, z, 0, 1, 0, 1.6, 6, 2.0, 0.3, false, age - 4.0, 10.0, seed + 2);
        }
    }

    // ------------------------------------------------------------------------------------------------------ dust and rings (the leopard's too)

    /** A ring of dust puffs at ({@code x}, {@code y}, {@code z}) on the ground, {@code radius} out, rising and spreading, settling away. */
    static void dustRing(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int count, double size,
                         int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        int n = (int) Math.max(3, count * FireMesh.quality);
        double u = age / life;
        for (int i = 0; i < n; i++) {
            int s = seed * 17 + i;
            double a = Math.PI * 2.0 * (i + FireMesh.rand(s, 1)) / n;
            double r = radius * (0.55 + 0.35 * FireMesh.rand(s, 2)) * (0.6 + 0.6 * ease(age / 6.0));
            double sz = size * (0.7 + 0.5 * FireMesh.rand(s, 3)) * (0.45 + 0.75 * ease(age / 7.0));
            double rise = sz * 0.45 + u * size * 0.8;
            FireMesh.puff(sink, x + Math.cos(a) * r, y + rise, z + Math.sin(a) * r, sz, Math.cos(a), 0.35, Math.sin(a), 0.3, 0.12,
                0.7 + 0.2 * FireMesh.rand(s, 4), 0.1, false, 0.6 * (1.0 - u * u), age, s);
        }
    }

    /**
     * Z: the short puff of dust at the feet as the form changes ({@code radius}: the body's size), a faint ring of shock low over the
     * ground as the body grows or shrinks.
     */
    public static void puff(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age > PUFF_LIFE) {
            return;
        }
        FireMesh.palette(DUST);
        dustRing(sink, x, y, z, radius, age, PUFF_LIFE, 6, 0.6 + 0.28 * radius, seed);
        FireMesh.palette(FireMesh.BAND);
        if (age < 7.0) {
            double u = age / 7.0;
            FireMesh.ring(sink, x, y + 0.06, z, 0, 1, 0, radius * (0.6 + 1.2 * ease(u)), 0.35, 0.2, SHOCK, 0.45 * (1.0 - u));
        }
    }

    /**
     * Where a blow lands: a small white ring of shock square to the blow ({@code dx}, {@code dy}, {@code dz}), a second behind it, and a
     * few white sparks thrown on; {@code size} its width (a heavy blow's larger).
     */
    public static void ring(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int seed) {
        if (age < 0.0 || age > RING_LIFE) {
            return;
        }
        double u = age / RING_LIFE;
        double fade = 1.0 - u * u;
        double r = size * (0.35 + 0.9 * ease(u * 1.4));
        FireMesh.ring(sink, x + dx * 0.1 * age, y + dy * 0.1 * age, z + dz * 0.1 * age, dx, dy, dz, r, 0.16 * size + 0.05, 0.12 * size, WHITE,
            0.9 * fade);
        FireMesh.ring(sink, x + dx * 0.25 * age, y + dy * 0.25 * age, z + dz * 0.25 * age, dx, dy, dz, r * 0.6, 0.1 * size + 0.04, 0.2 * size,
            SHOCK, 0.6 * fade);
        if (age < 4.0) {
            double[] b = new double[6];
            FireMesh.basis(dx, dy, dz, b);
            int n = 5;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2.0 * (i + FireMesh.rand(seed, i)) / n;
                double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
                double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
                double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
                double vx = dx * 0.7 + ox;
                double vy = dy * 0.7 + oy;
                double vz = dz * 0.7 + oz;
                double out = size * (0.3 + 0.6 * age / 4.0);
                FireMesh.streak(sink, x + vx * out, y + vy * out, z + vz * out, vx, vy, vz, 0.35 * size, 0.04, SHOCK, 0.9 * (1.0 - age / 4.0));
            }
        }
    }
}
