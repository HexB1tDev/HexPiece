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
package com.hexhaki.piece.mochi;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 4.8.2: Lotus Mochi Combo, redone (the owner: "this move just has to be redone ... It's super buggy to use. It has barely any range. It
 * should be more. The arm should also be more realistic. And it should engage with, as soon as you press that move, regardless if the
 * entity is stunned or not, they are still locked into that action"; the reference: "User summons an armored dough fist and punches and
 * whoever is hit will be launched up in the air and then thrown back down"). No donuts nor ribbon any more: the user's own right arm is
 * the move. Ticks from the press:
 * <ol>
 *   <li>drawn back ({@link #WIND}), the arm shot out as armored dough at whom was aimed at on the press, up to {@link #REACH} blocks,
 *       the fist landing on {@link #PUNCH} wherever they have got to;</li>
 *   <li>an uppercut carries them {@link #HIGH} up ({@link #LAUNCH});</li>
 *   <li>three blows in the air ({@link #AIR}), each from another side, knocking them across like a rag doll, the fist on them;</li>
 *   <li>the fist rises over them swelling into a giant fist ({@link #OVER} to {@link #DOWN}) and drives them straight down into the
 *       ground ({@link #GROUND});</li>
 *   <li>the arm hauled back into the shoulder by {@link #LIFE}.</li>
 * </ol>
 * The server moves the one caught along {@link #body} from the punch to the ground, whatever else held them; every client draws the arm
 * from the user's shoulder to {@link #fist} the same way. White dough without Armament, Haki black with it.
 */
public final class LotusArm {
    public static final double REACH = 20.0;
    public static final int WIND = 3;
    public static final int PUNCH = 7;
    public static final int LAUNCH = 15;
    public static final int[] AIR = {18, 23, 28};
    public static final int OVER = 32;
    public static final int DOWN = 37;
    public static final int GROUND = 41;
    public static final int LIFE = 53;
    public static final double HIGH = 9.0;
    /** How long a blow carries them across. */
    public static final double CARRY = 3.0;
    /** The arm's half thickness and its fist's half size (armored: a heavier arm than the punches'), the giant fist's swell. */
    public static final double ARM = 0.22;
    public static final double FIST = 0.4;
    public static final double GIANT = 2.6;

    private LotusArm() {
    }

    static double clamp(double t) {
        return Math.max(0.0, Math.min(1.0, t));
    }

    static double ease(double t) {
        t = clamp(t);
        return 1.0 - (1.0 - t) * (1.0 - t);
    }

    static double smooth(double t) {
        t = clamp(t);
        return t * t * (3.0 - 2.0 * t);
    }

    /**
     * Each blow in the air (its way, in the frame of (fx, fz) the way from the user to them and (sx, sz) its left, plus up): it knocks them
     * this far over {@link #CARRY} ticks. From their left, from their right, then up and away.
     */
    static final double[][] BLOWS = {{0.0, 1.9, 0.5}, {0.4, -3.4, 0.3}, {1.8, 1.2, 1.0}};

    /**
     * Where the one caught has their feet {@code t} ticks from the press (t from {@link #PUNCH} on), from where they stood on the ground
     * when the fist landed, (fx, fz) the way from the user to them (flat, unit): into out (x, y, z) offsets.
     */
    public static double[] body(double t, double fx, double fz, double[] out) {
        double sx = -fz;
        double sz = fx;
        double x = 0.0;
        double y = 0.0;
        double z = 0.0;
        if (t > PUNCH) {
            // the uppercut: up and a little away
            double u = ease((t - PUNCH) / (LAUNCH - PUNCH));
            x += fx * 0.8 * u;
            z += fz * 0.8 * u;
            y += HIGH * u;
            // each blow: knocked across, the fist carrying them
            for (int k = 0; k < AIR.length; k++) {
                if (t <= AIR[k]) {
                    continue;
                }
                double c = ease((t - AIR[k]) / CARRY);
                double[] b = BLOWS[k];
                x += (fx * b[0] + sx * b[1]) * c;
                z += (fz * b[0] + sz * b[1]) * c;
                y += b[2] * c;
            }
            // hanging there between the blows, a little bob
            if (t > LAUNCH && t < DOWN) {
                y += 0.15 * Math.sin((t - LAUNCH) * 0.5);
            }
            // driven straight down into the ground
            if (t > DOWN) {
                double top = y;
                double d = clamp((t - DOWN) / (GROUND - DOWN));
                y = top * (1.0 - d * d);
            }
        }
        out[0] = x;
        out[1] = y;
        out[2] = z;
        return out;
    }

    /**
     * Where the fist is {@code t} ticks from the press, the shoulder at (ox, oy, oz), the one aimed at's middle at (mx, my, mz) (where
     * they are now: before the punch the fist flies to them), and their height {@code tall}; (fx, fz) the way to them: into out (x, y,
     * z, the fist's size, its way x, y, z (unit)).
     */
    public static double[] fist(double t, double ox, double oy, double oz, double mx, double my, double mz, double tall, double fx, double fz,
                                double[] out) {
        double sx = -fz;
        double sz = fx;
        double px;
        double py;
        double pz;
        // where it presses on them: under them in the uppercut, on the side each blow came from, over them from the rise to the ground
        double ux = 0.0;
        double uy = -1.0;
        double uz = 0.0;
        double size = FIST;
        if (t < WIND) {
            // drawn back a little by the shoulder
            double w = smooth(t / WIND);
            out[0] = ox - fx * 0.15 * w;
            out[1] = oy - 0.1 * w;
            out[2] = oz - fz * 0.15 * w;
            out[3] = FIST * (1.0 + 0.15 * w);
            way(fx, 0.0, fz, out);
            return out;
        }
        if (t < PUNCH) {
            // shot out at them, a little past and springing back as it lands
            double u = MochiDraw.elastic((t - WIND) / (PUNCH - WIND));
            out[0] = ox + (mx - ox) * u;
            out[1] = oy + (my - oy) * u;
            out[2] = oz + (mz - oz) * u;
            out[3] = FIST;
            way(mx - ox, my - oy, mz - oz, out);
            return out;
        }
        if (t >= GROUND) {
            // hauled back into the shoulder from where it struck the ground
            double b = smooth((t - GROUND - 2.0) / (LIFE - GROUND - 2.0));
            double gx = mx;
            double gy = my - tall * 0.5 + FIST * GIANT * 0.6;
            double gz = mz;
            out[0] = gx + (ox - gx) * b;
            out[1] = gy + (oy - gy) * b;
            out[2] = gz + (oz - gz) * b;
            out[3] = FIST * (1.0 + (GIANT - 1.0) * (1.0 - b));
            way(gx - ox, gy - oy, gz - oz, out);
            return out;
        }
        int last = -1;
        for (int k = 0; k < AIR.length; k++) {
            if (t > AIR[k] - 1.5) {
                last = k;
            }
        }
        if (t >= OVER) {
            // risen over them, swelling into the giant fist, then driving them down
            double r = smooth((t - OVER) / (DOWN - OVER));
            size = FIST * (1.0 + (GIANT - 1.0) * r);
            ux = 0.0;
            uy = 1.0;
            uz = 0.0;
        } else if (last >= 0) {
            // on the side the latest blow came from (against the way it knocks them)
            double[] b = BLOWS[last];
            ux = -(fx * b[0] + sx * b[1]);
            uy = -b[2];
            uz = -(fz * b[0] + sz * b[1]);
            double l = Math.max(1.0E-6, Math.sqrt(ux * ux + uy * uy + uz * uz));
            ux /= l;
            uy /= l;
            uz /= l;
        }
        double off = tall * 0.5 + size * 0.9;
        if (uy < 0.5) {
            off = 0.35 + size;
        }
        px = mx + ux * off;
        py = my + uy * off;
        pz = mz + uz * off;
        out[0] = px;
        out[1] = py;
        out[2] = pz;
        out[3] = size;
        way(-ux, -uy, -uz, out);
        return out;
    }

    static void way(double x, double y, double z, double[] out) {
        double l = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
        out[4] = x / l;
        out[5] = y / l;
        out[6] = z / l;
    }

    /**
     * The arm and its fist {@code t} ticks from the press: from the shoulder (ox, oy, oz) to the fist (out of {@link #fist}): a heavy rope
     * of dough (calm, taut), the fist at its end facing the way it strikes; white, or Haki black with Armament ({@code coat}).
     */
    public static void draw(FireMesh.Sink sink, double ox, double oy, double oz, double[] f, double t, boolean coat, int seed) {
        if (t < 0 || t > LIFE) {
            return;
        }
        // the bar runs straight into the back of the fist: its end set back from the fist's middle along the way it faces
        double bx = f[0] - f[4] * f[3] * 0.4;
        double by = f[1] - f[5] * f[3] * 0.4;
        double bz = f[2] - f[6] * f[3] * 0.4;
        // a long rope of dough: it hangs a little under its own weight and gives as it is swung (never a straight pole)
        MochiDraw.wave = 0.2;
        MochiDraw.thinning = 0.45;
        MochiDraw.sagging = 1.6;
        try {
            double dx = bx - ox;
            double dy = by - oy;
            double dz = bz - oz;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len > 0.05) {
                double[] at = new double[4];
                MochiArt.tubeBegin();
                int n = len > 1.2 ? 10 : 3;
                for (int k = 0; k <= n; k++) {
                    MochiDraw.armAt(ox, oy, oz, bx, by, bz, ARM, f[3], 0.0, coat, t, seed, k / (double) n, at);
                    MochiArt.tubePoint(at[0], at[1], at[2], at[3]);
                }
                MochiArt.bar(sink, coat ? MochiArt.HAKI : MochiArt.MOCHI, 1.0);
            }
        } finally {
            MochiDraw.wave = 1.0;
            MochiDraw.thinning = 1.0;
            MochiDraw.sagging = 1.0;
        }
        // the fist, its knuckles across its way (level across it)
        double kx = -f[6];
        double kz = f[4];
        double kl = Math.sqrt(kx * kx + kz * kz);
        if (kl < 1.0E-4) {
            kx = 1.0;
            kz = 0.0;
            kl = 1.0;
        }
        MochiArt.fist(sink, f[0], f[1], f[2], f[4], f[5], f[6], kx / kl, 0.0, kz / kl, f[3], coat, t, seed);
    }

    /**
     * The one caught's tumble {@code t} ticks from the press, as turns about level axes (radians): (axis x, axis z, angle) for the
     * uppercut and each blow, the latest last: thrown over backward, then spun over the way each blow drives them.
     */
    public static int tumble(double t, double fx, double fz, double[] out) {
        int n = 0;
        if (t <= PUNCH || t >= GROUND) {
            return 0;
        }
        double sx = -fz;
        double sz = fx;
        // the uppercut throws them over backward (about their left)
        out[n++] = sx;
        out[n++] = sz;
        out[n++] = -1.2 * ease((t - PUNCH) / (LAUNCH - PUNCH));
        for (int k = 0; k < AIR.length; k++) {
            if (t <= AIR[k]) {
                continue;
            }
            double[] b = BLOWS[k];
            double dx = fx * b[0] + sx * b[1];
            double dz = fz * b[0] + sz * b[1];
            double l = Math.max(1.0E-6, Math.hypot(dx, dz));
            // about up x the drive
            out[n++] = dz / l;
            out[n++] = -dx / l;
            out[n++] = 2.6 * ease((t - AIR[k]) / (CARRY + 2.0));
        }
        return n / 3;
    }
}
