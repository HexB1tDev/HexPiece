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
import com.hexhaki.piece.mera.FlameArt;

/**
 * The Mochi fruit's Awakening (M), drawn as the house draws every fruit (pure: client/mochi/MochiFx and the previews,
 * tools/preview/MochiShots, call it with eye-relative points). Its matter is Dough's: cream dough, toast, fire and the pink light of an awakened will.
 */
public final class MochiV2 {
    private MochiV2() {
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

    // ------------------------------------------------------------------------------------------------------ M: the Awakening coming on

    /** How long the Awakening's burst lasts (ticks). */
    public static final double AWAKEN_LIFE = 18.0;

    /**
     * The Awakening coming on round the user's feet (x, y, z): a crown of dough thrown up round them, the Haki bursting out of the chest,
     * a wave of it running out through the air; {@code age} ticks in.
     */
    public static void awaken(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0 || age > AWAKEN_LIFE) {
            return;
        }
        double f = age / AWAKEN_LIFE;
        Dough.crown(sink, x, y + 0.05, z, 0, 1, 0, 1.7, age * 0.8, MochiArt.MOCHI, seed);
        Dough.will(sink, x, y + 1.15, z, 1.9, age, seed + 1);
        Dough.WILL.front(sink, x, y + 0.7, z, 0, 1, 0, 0.7 + 4.6 * ease(f * 1.3), 0.7, 0.5, 0.9 * (1.0 - f) * (1.0 - f), age, seed + 2);
        Dough.WILL.sparks(sink, x, y + 1.15, z, 26, 3.8, 0.6, age, AWAKEN_LIFE, 0.1, seed + 3);
    }

    // ------------------------------------------------------------------------------------------------------ V: Power Mochi

    /**
     * Power Mochi (the reference's Power Dough, frames 15 to 155: "two dough donuts with coated haki flaming fists for ~20 seconds that
     * will act as your new and improved M1s with increased range"): {@link #POWER_TICKS} ticks; formed by {@link #POWER_FORM} (a splash of
     * cream at each side, two fireballs, the donuts out of them); each punch's fist out in {@link #POWER_OUT}, back by
     * {@link #POWER_LIFE}; its reach.
     */
    public static final int POWER_TICKS = 400;
    public static final double POWER_FORM = 12.0;
    public static final double POWER_GONE = 8.0;
    public static final double POWER_OUT = 2.0;
    public static final double POWER_LIFE = 10.0;
    public static final double POWER_REACH = 7.5;
    /** A donut's outer radius, and where it hangs from the feet: out to the side, up, back. */
    public static final double POWER_DONUT = 0.9;
    public static final double POWER_SIDE = 1.4;
    public static final double POWER_UP = 1.75;
    public static final double POWER_BACK = 0.0;
    static final int FIRE = 0xFF7A1E;

    /**
     * Where Power Mochi's donut {@code side} (0 the right, 1 the left) hangs from the feet of a body facing {@code yaw} (the game's yaw,
     * radians), bobbing {@code age} ticks in; into out (x, y, z).
     */
    public static double[] powerAt(int side, double yaw, double age, double[] out) {
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        // the right: (-cos, -sin) of the game's yaw
        double rx = -Math.cos(yaw);
        double rz = -Math.sin(yaw);
        double s = side == 0 ? 1.0 : -1.0;
        double bob = 0.08 * Math.sin(age * 0.16 + side * 2.1);
        out[0] = rx * POWER_SIDE * s - fx * POWER_BACK;
        out[1] = POWER_UP + bob;
        out[2] = rz * POWER_SIDE * s - fz * POWER_BACK;
        return out;
    }

    /**
     * One of Power Mochi's donuts at (x, y, z) facing (wx, wy, wz) (unit: the way its fist punches), {@code age} ticks from the press,
     * {@code gone} ticks since it ended (negative while it lasts), {@code out} its fist out of it as a punch (0 resting in its hole): a
     * splash of dough and a small blast it swells out of, then the donut itself, fire licking up round its rim, its hole filled from behind
     * by the dough its Haki-black fist grows out of; going, it shrinks away and its flames flare up a last time.
     */
    public static void powerDonut(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, double gone,
                                  double out, int seed) {
        if (age < 0) {
            return;
        }
        if (age < 12.0) {
            Dough.crown(sink, x, y - 0.5, z, 0, 1, 0, 0.8, age, MochiArt.MOCHI, seed);
        }
        Dough.blast(sink, x, y, z, 0.7, age - 3.0, seed + 1);
        double form = smooth((age - 7.0) / 5.0) * (gone < 0 ? 1.0 : 1.0 - smooth(gone / POWER_GONE));
        double big = POWER_DONUT * MochiDraw.springy(form);
        if (form >= 0.02) {
            // the ring alone (its own fist drawn here, further out of the hole), the dough swelling round the hole as a punch pushes out
            MochiDraw.donut(sink, x, y, z, wx, wy, wz, POWER_DONUT, form, 0.0, 2, out > 0.0 ? Math.min(1.0, out) : 1.0, x, y, z, true, age, seed, false);
            double hole = MochiDraw.hole(big);
            double thick = big * MochiDraw.DONUT_THICK;
            if (out <= 0.0) {
                // the black Haki fist in the hole, its knuckles out of the front (the punch's bar is it while a punch is out)
                double kx = -wz;
                double kz = wx;
                double kl = Math.max(1.0E-6, Math.sqrt(kx * kx + kz * kz));
                MochiArt.fist(sink, x + wx * thick * 0.6, y + wy * thick * 0.6, z + wz * thick * 0.6, wx, wy, wz, kx / kl, 0, kz / kl, hole * 0.84, true, age,
                    seed, false);
            }
            // the dough filling its hole behind the fist (the fist grows out of it): from behind the hole reads pale, never black
            double back = thick * 1.2;
            MochiArt.ball(sink, x - wx * back, y - wy * back, z - wz * back, hole * 1.06, wx, wy, wz, 0.6, 0.25, age, seed + 9, MochiArt.MOCHI);
        }
        // fire standing on its rim, taller as its fist goes and once more as it all ends
        double flame = gone < 0 ? form * (0.75 + 0.5 * Math.min(1.0, out)) : Math.sin(Math.PI * clamp(0.35 + 0.65 * gone / POWER_GONE)) * 1.1;
        if (flame < 0.05) {
            return;
        }
        double[] b = B6;
        FireMesh.basis(wx, wy, wz, b);
        double rim = POWER_DONUT * Math.max(0.25, form);
        for (int k = 0; k < 9; k++) {
            double a = 2 * Math.PI * k / 9.0 + age * 0.045;
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
            // (small under it, tall over it)
            double tall = flame * (0.62 + 0.42 * oy + 0.25 * FireMesh.rand(seed, k)) * (0.85 + 0.25 * Math.sin(age * 0.8 + k * 2.1));
            FlameArt.lick(sink, x + ox * rim * 1.02 - wx * 0.08, y + oy * rim * 1.02 - wy * 0.08, z + oz * rim * 1.02 - wz * 0.08, ox * 0.9 - wx * 0.4, oy * 0.7 + 0.75, oz * 0.9 - wz * 0.4,
                tall * 1.25, tall * 0.55, 1.0, 0.95, age, seed + 40 + k);
        }
    }

    private static final double[] B6 = new double[6];
    private static final double[] SEAM = new double[4];
    private static final double[] SEAM2 = new double[4];

    /**
     * A Power Mochi punch: from the donut at (x, y, z) its fist shoots out onto (tx, ty, tz) as a long thick black square Haki bar (as wide
     * as the donut's hole) with seams of fire glowing along it and flames blown back off it, fire bursting out of the donut as it goes, dough
     * splashing off the fist and fire thrown back round it where it lands; {@code age} ticks in.
     */
    public static void powerPunch(FireMesh.Sink sink, double x, double y, double z, double tx, double ty, double tz, double age, int seed) {
        if (age < 0 || age > POWER_LIFE) {
            return;
        }
        double dx = tx - x;
        double dy = ty - y;
        double dz = tz - z;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.3) {
            return;
        }
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        double out = powerOut(age);
        double d = len * out;
        // the bar as wide as the donut's hole (frame 72), the fist a little wider
        double r = MochiDraw.hole(POWER_DONUT);
        double size = r * 1.2;
        double ex = x + ux * d;
        double ey = y + uy * d;
        double ez = z + uz * d;
        double[] b = B6;
        FireMesh.basis(ux, uy, uz, b);
        if (d > 0.2) {
            MochiDraw.arm(sink, x, y, z, ex, ey, ez, r, size, 0.0, true, age, seed, false);
            // seams of fire glowing along the bar (frames 68 to 76): one along each face by its edge, broken and kinked, white-hot to
            // orange, riding its wobble; a few cracks across it
            double glow = age < POWER_OUT + 3.0 ? 1.0 : out;
            double across = -uz;
            double acrossZ = ux;
            double al = Math.max(1.0E-6, Math.sqrt(across * across + acrossZ * acrossZ));
            across /= al;
            acrossZ /= al;
            double vx = -acrossZ * uy;
            double vy = acrossZ * ux - across * uz;
            double vz = across * uy;
            for (int k = 0; k < 7; k++) {
                int face = k % 4;
                double fa = face == 0 ? 1 : face == 2 ? -1 : 0;
                double fv = face == 1 ? 1 : face == 3 ? -1 : 0;
                boolean cross = k >= 4;
                double edge = (FireMesh.rand(seed, k + 60) < 0.5 ? -1.0 : 1.0) * (0.45 + 0.2 * FireMesh.rand(seed, k + 65));
                double t0 = cross ? 0.15 + 0.7 * FireMesh.rand(seed, k + 70) : 0.04 + 0.08 * FireMesh.rand(seed, k + 70);
                double t1 = cross ? t0 + 0.03 : 0.9 + 0.07 * FireMesh.rand(seed, k + 80);
                int dashes = cross ? 1 : 5;
                for (int j = 0; j < dashes; j++) {
                    double ta = t0 + (t1 - t0) * (j + (cross ? 0.0 : 0.08)) / dashes;
                    double tb = t0 + (t1 - t0) * (j + (cross ? 1.0 : 0.92)) / dashes;
                    MochiDraw.armAt(x, y, z, ex, ey, ez, r, size, 0.0, true, age, seed, ta, SEAM);
                    MochiDraw.armAt(x, y, z, ex, ey, ez, r, size, 0.0, true, age, seed, tb, SEAM2);
                    double oa = cross ? -0.65 : edge + (FireMesh.rand(seed, k * 7 + j) - 0.5) * 0.3;
                    double ob = cross ? 0.65 : edge + (FireMesh.rand(seed, k * 7 + j + 1) - 0.5) * 0.3;
                    // on the face (its normal n = a fa + v fv) at r, across it (t = a fv + v fa) by o r
                    double ra = SEAM[3] * 1.04;
                    double rb = SEAM2[3] * 1.04;
                    double nx = across * fa + vx * fv;
                    double ny = vy * fv;
                    double nz = acrossZ * fa + vz * fv;
                    double gx = across * fv + vx * fa;
                    double gy = vy * fa;
                    double gz = acrossZ * fv + vz * fa;
                    double px = SEAM[0] + (nx + gx * oa) * ra;
                    double py = SEAM[1] + (ny + gy * oa) * ra;
                    double pz = SEAM[2] + (nz + gz * oa) * ra;
                    double qx = SEAM2[0] + (nx + gx * ob) * rb;
                    double qy = SEAM2[1] + (ny + gy * ob) * rb;
                    double qz = SEAM2[2] + (nz + gz * ob) * rb;
                    double sl = Math.sqrt((qx - px) * (qx - px) + (qy - py) * (qy - py) + (qz - pz) * (qz - pz));
                    // a streak's head is a quarter of its length past its point: put its point there so it runs p to q
                    FireMesh.streak(sink, px + (qx - px) * 0.75, py + (qy - py) * 0.75, pz + (qz - pz) * 0.75, qx - px, qy - py, qz - pz, sl, 0.04,
                        j % 2 == 0 ? FIRE : 0xFFB020, 0.95 * glow);
                }
            }
            // flames off the bar near the donut, streaming back
            int n = Math.min(7, 3 + (int) (d * 0.8));
            for (int k = 0; k < n; k++) {
                double t = 0.04 + 0.5 * (k + 0.5) / n;
                MochiDraw.armAt(x, y, z, ex, ey, ez, r, size, 0.0, true, age, seed, t, SEAM);
                double a = k * 2.4 + seed;
                double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
                double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
                double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
                double rr = SEAM[3];
                FlameArt.lick(sink, SEAM[0] + ox * rr, SEAM[1] + oy * rr, SEAM[2] + oz * rr, -ux * 1.2 + ox * 0.7, -uy * 1.2 + oy * 0.7 + 0.3,
                    -uz * 1.2 + oz * 0.7, 0.9 * glow * (1.1 - t), 0.32 * glow, 1.0, 1.0 - 0.5 * t, age, seed + k);
            }
        }
        // right by the eye (one's own first person) the burst is drawn smaller, so it never buries the view on every punch
        double near = 0.45 + 0.55 * Math.max(0.0, Math.min(1.0, (Math.sqrt(x * x + y * y + z * z) - 1.5) / 4.0));
        // fire bursting out of the donut the way the fist goes, a wave of air round it, embers with it
        if (age < 7.0) {
            double f = age / 7.0;
            double left = 1.0 - smooth((f - 0.25) / 0.75);
            for (int k = 0; k < 9; k++) {
                double a = 2 * Math.PI * k / 9.0 + seed;
                double cone = 0.35 + 0.45 * FireMesh.rand(seed, k + 31);
                double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * cone;
                double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * cone;
                double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * cone;
                double off = POWER_DONUT * (0.55 + 1.3 * smooth((f - 0.15) / 0.85)) * near;
                FlameArt.lick(sink, x + (ox * 1.2 + ux * 0.6) * off, y + (oy * 1.2 + uy * 0.6) * off, z + (oz * 1.2 + uz * 0.6) * off, ux + ox, uy + oy + 0.35 * f, uz + oz,
                    (1.5 + 1.0 * FireMesh.rand(seed, k + 41)) * ease(f * 3.0) * left * near, 0.55 * left * near, 1.0, 1.0 - 0.7 * f, smooth(f * 2.5), age, seed + 50 + k);
            }
            Dough.CREAM.front(sink, x + ux * (0.4 + 1.4 * f), y + uy * (0.4 + 1.4 * f), z + uz * (0.4 + 1.4 * f), ux, uy, uz, POWER_DONUT * (0.9 + 1.5 * ease(f)) * near, 0.4 * near, -0.9,
                0.8 * (1.0 - f) * (1.0 - f), age, seed + 21);
        }
        // the blow: dough splashing off the fist where it lands, fire thrown back round it, a wave of air
        double hit = age - POWER_OUT;
        if (hit >= 0.0) {
            double f = hit / (POWER_LIFE - POWER_OUT);
            Dough.slap(sink, tx - ux * 0.2, ty - uy * 0.2, tz - uz * 0.2, -ux, -uy, -uz, 0.95, Double.NaN, hit, POWER_LIFE - POWER_OUT, MochiArt.MOCHI, seed + 30);
            Dough.CREAM.front(sink, tx, ty, tz, ux, uy, uz, 0.4 + 1.9 * ease(f * 1.3), 0.35, 0.6, 0.85 * (1.0 - f) * (1.0 - f), age, seed + 31);
            double left = 1.0 - smooth((f - 0.2) / 0.7);
            for (int k = 0; k < 7; k++) {
                double a = 2 * Math.PI * k / 7.0 + seed * 0.7;
                double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
                double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
                double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
                double off = 0.25 + 0.9 * smooth(f * 1.4);
                FlameArt.lick(sink, tx + ox * off, ty + oy * off, tz + oz * off, ox - ux * 0.5, oy - uy * 0.5 + 0.45, oz - uz * 0.5, 1.15 * ease(f * 4.0) * left, 0.42 * left, 1.0,
                    1.0 - 0.8 * f, smooth(f * 2.5), age, seed + 70 + k);
            }
        }
    }

    /** How far a Power Mochi punch's fist is out {@code age} ticks in (0 to 1, past 1 as it springs past its reach). */
    public static double powerOut(double age) {
        if (age < 0 || age > POWER_LIFE) {
            return 0.0;
        }
        return age < POWER_OUT ? MochiDraw.elastic(age / POWER_OUT) : age < POWER_OUT + 2.0 ? 1.0 + 0.05 * Math.sin((age - POWER_OUT) * 3.0)
            * Math.exp(-(age - POWER_OUT)) : 1.0 - smooth((age - POWER_OUT - 2.0) / (POWER_LIFE - POWER_OUT - 2.0));
    }

    // ------------------------------------------------------------------------------------------------------ Z: Grilled Lance

    /**
     * Grilled Lance (the reference's 1205.gif, a tick a frame from its frame 14; docs/handoff/next-ai-3.6.3.md P): held, ticks from the
     * press: a white puff of mochi at the hand (to {@link #LANCE_SPIN}), a magenta ring of Haki spinning round the arm (to
     * {@link #LANCE_INK}), a burst of black ink with magenta star flares, the arm swollen into a great smooth ball of cream mochi with
     * magenta sparkles round it and fire at its base (full at {@link #LANCE_FULL}); held at most {@link #LANCE_MOST}. Let go: launched at
     * {@link #LANCE_SPEED} blocks a tick. Where it strikes, ticks from the strike: it melts into fire burning in them, the first blast
     * at {@link #LANCE_BOOM} (Grilled Mochi's rings of fire, rocks thrown), black Haki spikes standing in them with star flares, the
     * second blast far bigger at {@link #LANCE_BOOM2} (a white-hot flash, long rays, great swirls of fire, rocks and embers flung out).
     */
    public static final double LANCE_SPIN = 4.0;
    public static final double LANCE_INK = 11.0;
    public static final double LANCE_FULL = 16.0;
    public static final int LANCE_MOST = 60;
    /** The lance's flight: blocks a tick, how far. */
    public static final double LANCE_SPEED = 2.4;
    public static final double LANCE_RANGE = 36.0;
    public static final double LANCE_BALL = 0.75;
    public static final double LANCE_BOOM = 22.0;
    public static final double LANCE_BOOM2 = 46.0;
    public static final double LANCE_LIFE = LANCE_BOOM2 + 48.0;
    /** The first blast's size (MochiDraw.boom), the second's reach. */
    /** 4.8.2: both blasts bigger (were 3.6 and 5.5). */
    public static final double LANCE_BOOM_SIZE = 5.4;
    public static final double LANCE_BOOM2_SIZE = 8.5;
    /** The charge drawn at this share of its size about the hand (the arm a little bigger, never a great ball in the face). */
    public static final double CHARGE_SCALE = 0.5;

    /**
     * Grilled Lance held, {@code age} ticks from the press: the hand at (x, y, z), the arm's way (wx, wy, wz) (unit, the look).
     */
    public static void lanceCharge(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, int seed) {
        lanceCharge(sink, x, y, z, wx, wy, wz, age, seed, CHARGE_SCALE);
    }

    /** As {@link #lanceCharge}, the whole of it drawn at {@code scale} about the hand (x, y, z). */
    public static void lanceCharge(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, int seed,
                                   double scale) {
        if (age < 0) {
            return;
        }
        SCALED.to = sink;
        SCALED.cx = x;
        SCALED.cy = y;
        SCALED.cz = z;
        SCALED.k = scale;
        lanceChargeFull(SCALED, x, y, z, wx, wy, wz, age, seed);
        SCALED.to = null;
    }

    /** A sink drawing every quad scaled by k about (cx, cy, cz) (the render thread only). */
    static final class Scaled implements FireMesh.Sink {
        FireMesh.Sink to;
        double cx;
        double cy;
        double cz;
        double k;
        final double[] at = new double[12];

        @Override
        public void quad(double[] xyz, int[] argb) {
            for (int i = 0; i < 4; i++) {
                this.at[i * 3] = this.cx + (xyz[i * 3] - this.cx) * this.k;
                this.at[i * 3 + 1] = this.cy + (xyz[i * 3 + 1] - this.cy) * this.k;
                this.at[i * 3 + 2] = this.cz + (xyz[i * 3 + 2] - this.cz) * this.k;
            }
            this.to.quad(this.at, argb);
        }
    }

    private static final Scaled SCALED = new Scaled();

    static void lanceChargeFull(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, int seed) {
        // the dough swelling round the hand, a little past its size, and settling into the forearm
        double puff = MochiDraw.springy(age / LANCE_SPIN);
        double grow = smooth((age - LANCE_INK) / (LANCE_FULL - LANCE_INK));
        double ball = LANCE_BALL * MochiDraw.springy((age - LANCE_INK + 1.0) / (LANCE_FULL - LANCE_INK + 1.0));
        double cx = x + wx * (0.25 + 0.35 * grow);
        double cy = y + wy * (0.25 + 0.35 * grow);
        double cz = z + wz * (0.25 + 0.35 * grow);
        // breathing once it is full, quicker the longer it is held
        double held = clamp((age - LANCE_FULL) / 30.0);
        double r = Math.max(0.32 * puff, ball) * (1.0 + 0.05 * Math.sin(age * (0.5 + 0.35 * held) + seed) * grow);
        if (r > 0.03) {
            Dough.toast(sink, cx, cy, cz, r, wx, wy, wz, 1.0 + 0.2 * grow, grow * (0.45 + 0.4 * held), grow * (0.45 + 0.4 * held), age, seed);
            // the forearm into it: a tapered tube of mochi from behind the hand
            MochiArt.tubeBegin();
            MochiArt.tubePoint(x - wx * 0.55, y - wy * 0.55, z - wz * 0.55, 0.09);
            MochiArt.tubePoint(x - wx * 0.1, y - wy * 0.1, z - wz * 0.1, 0.12 + 0.1 * puff);
            MochiArt.tubePoint(cx, cy, cz, r * 0.7);
            MochiArt.tube(sink, 10, MochiArt.MOCHI, 0.0, age * 0.2);
        }
        // the Haki drawn round the arm: three bands of it that whirl in and close on the dough
        double spin = smooth((age - 1.0) / 2.0) * (1.0 - smooth((age - LANCE_INK) / 2.0));
        if (spin > 0.02) {
            double close = 1.0 - 0.55 * smooth((age - 2.0) / (LANCE_INK - 2.0));
            for (int k = 0; k < 3; k++) {
                double off = 0.05 + 0.24 * k;
                double from = age * (0.9 + 0.12 * k) + k * 2.1;
                Dough.WILL.front(sink, x + wx * off, y + wy * off, z + wz * off, wx, wy, wz, (0.75 + 0.14 * k) * close, 0.2, 0.0, 0.95 * spin, from, from + 4.0, age, seed + k);
            }
        }
        // it soaks in: a burst of it
        Dough.will(sink, cx, cy, cz, 1.25, age - LANCE_INK, seed + 5);
        if (grow > 0.02) {
            // flames streaming back off it up the arm, sparks of Haki that circle it
            Dough.wreath(sink, cx, cy, cz, r * 0.92, -wx * 0.7, -wy * 0.7 + 0.35, -wz * 0.7, r * (1.0 + 0.5 * held) * grow, 9, 1.0, age, seed + 40);
            for (int k = 0; k < 6; k++) {
                double a = 2 * Math.PI * k / 6.0 + age * 0.14;
                double tilt = 0.8 * Math.sin(k * 1.9 + age * 0.05);
                double tw = 0.5 + 0.5 * Math.sin(age * 0.6 + k * 1.7);
                Dough.WILL.mote(sink, cx + Math.cos(a) * r * 1.5, cy + tilt * r, cz + Math.sin(a) * r * 1.5, 0.07 + 0.07 * tw, 6.6, 0.95 * grow * tw);
            }
        }
    }

    /**
     * Grilled Lance in flight at (x, y, z) going (wx, wy, wz) (unit), {@code age} ticks since it was let go: the ball of grilled mochi drawn
     * out along its way, fire blown back off it, bands of Haki left behind it in the air, the wave it leaves with.
     */
    public static void lanceFly(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, int seed) {
        if (age < 0) {
            return;
        }
        double r = LANCE_BALL * (1.0 + 0.06 * Math.sin(age * 0.8));
        Dough.toast(sink, x, y, z, r, wx, wy, wz, 1.45, 0.8, 0.85, age, seed);
        Dough.wreath(sink, x - wx * r * 0.3, y - wy * r * 0.3, z - wz * r * 0.3, r * 0.95, -wx * 2.2, -wy * 2.2, -wz * 2.2, r * 3.0, 12, 1.0, age, seed + 40);
        Dough.CREAM.front(sink, x + wx * r * 1.1, y + wy * r * 1.1, z + wz * r * 1.1, wx, wy, wz, r * 1.15, 0.5, -1.3, 0.55, age, seed + 60);
        for (int k = 0; k < 3; k++) {
            double back = Math.min(age * LANCE_SPEED, 1.4 + 1.5 * k);
            double from = age * 0.7 + k * 2.0;
            Dough.WILL.front(sink, x - wx * back, y - wy * back, z - wz * back, wx, wy, wz, r * (1.35 + 0.32 * k), 0.22, 0.0, 0.8 - 0.22 * k, from, from + 4.4, age, seed + 61 + k);
        }
        if (age < 7.0) {
            double f = age / 7.0;
            double back = age * LANCE_SPEED;
            Dough.CREAM.front(sink, x - wx * back, y - wy * back, z - wz * back, wx, wy, wz, r * (1.0 + 2.6 * ease(f)), 0.5, -0.6, 0.85 * (1.0 - f) * (1.0 - f), age, seed + 65);
        }
    }

    /**
     * What Grilled Lance does where it strikes (x, y, z), the ground under it at {@code ground} (eye-relative y), {@code age} ticks from the
     * strike: it splashes over them and closes round them, grilling browner and hotter until it bursts ({@link #LANCE_BOOM}); the dough
     * flung out by that is drawn back together, bigger, Haki soaking into it, and bursts a second time far harder ({@link #LANCE_BOOM2}).
     */
    public static void lanceHit(FireMesh.Sink sink, double x, double y, double z, double ground, double age, int seed) {
        if (age < 0 || age > LANCE_LIFE) {
            return;
        }
        if (age < 12.0) {
            Dough.slap(sink, x, y, z, 0, 1, 0, 1.5, ground, age, 12.0, MochiArt.MOCHI, seed + 1);
            double f = age / 12.0;
            Dough.CREAM.front(sink, x, y, z, 0, 1, 0, 0.8 + 2.8 * ease(f * 1.2), 0.5, 0.8, 0.8 * (1.0 - f) * (1.0 - f), age, seed + 2);
        }
        if (age < LANCE_BOOM) {
            double t = age / LANCE_BOOM;
            // swelling by jerks that come quicker and quicker
            double jerk = 0.06 * Math.sin(age * (0.6 + 1.3 * t)) * t;
            double r = (0.55 + 0.75 * smooth(t * 1.15) + jerk) * MochiDraw.springy(age / 4.0);
            grill(sink, x, y, z, ground, r, 0.15 + 0.85 * t, 0.2 + 0.8 * t + 0.6 * smooth((t - 0.86) / 0.14), age, seed + 3);
        }
        double b1 = age - LANCE_BOOM;
        if (b1 >= 0.0) {
            MochiDraw.boom(sink, x, y, z, LANCE_BOOM_SIZE, b1, seed + 50);
        }
        double second = LANCE_BOOM2 - LANCE_BOOM;
        if (b1 >= 3.0 && b1 < second) {
            double t = (b1 - 3.0) / (second - 3.0);
            double pull = 1.0 - smooth(t / 0.45);
            // the dough flung out comes back in on its strings
            if (pull > 0.02) {
                for (int k = 0; k < 9; k++) {
                    double a = 2 * Math.PI * (k + 0.6 * FireMesh.rand(seed, k + 400)) / 9.0;
                    double up = 0.15 + 0.9 * FireMesh.rand(seed, k + 410);
                    double d = (1.2 + 2.6 * FireMesh.rand(seed, k + 420)) * pull;
                    double px = x + Math.cos(a) * d;
                    double py = Math.max(ground + 0.1, y + up * d * 0.8);
                    double pz = z + Math.sin(a) * d;
                    Dough.drop(sink, px, py, pz, -Math.cos(a), -up * 0.8, -Math.sin(a), 0.16 + 0.12 * FireMesh.rand(seed, k + 430), 2.2, MochiArt.MOCHI);
                }
            }
            double jerk = 0.07 * Math.sin(b1 * (0.7 + 1.6 * t)) * t;
            double r = (0.5 + 1.25 * smooth(t * 1.1) + jerk) * smooth(t * 5.0);
            grill(sink, x, y, z, ground, r, 0.4 + 0.6 * t, 0.4 + 0.6 * t + 0.8 * smooth((t - 0.84) / 0.16), age, seed + 7);
            // the Haki round it, closing in
            for (int k = 0; k < 3; k++) {
                double ph = (t * 3.2 + k / 3.0) % 1.0;
                double lean = 0.5 + 0.35 * k;
                Dough.WILL.front(sink, x, y, z, Math.sin(lean) * Math.cos(k * 2.1), Math.cos(lean), Math.sin(lean) * Math.sin(k * 2.1), r * (1.15 + 1.6 * (1.0 - ph)), 0.3, 0.3,
                    0.95 * Math.sin(Math.PI * ph) * smooth(t * 3.0), age, seed + 80 + k);
            }
        }
        double b2 = age - LANCE_BOOM2;
        if (b2 >= 0.0) {
            MochiDraw.boom(sink, x, y, z, LANCE_BOOM2_SIZE, b2, seed + 90);
            double f = b2 / 18.0;
            if (f < 1.0) {
                Dough.WILL.front(sink, x, y + 0.4, z, 0, 1, 0, LANCE_BOOM2_SIZE * (0.3 + 1.7 * ease(f)), 1.2, 0.7, (1.0 - f) * (1.0 - f), age, seed + 91);
                Dough.WILL.sparks(sink, x, y + 0.5, z, 40, LANCE_BOOM2_SIZE * 1.7, 0.6, b2, 18.0, 0.2, seed + 92);
            }
        }
    }

    /** The dough grilling round whoever it holds at (x, y, z), {@code r} round, never under the ground: {@link Dough#toast} with its flames. */
    private static void grill(FireMesh.Sink sink, double x, double y, double z, double ground, double r, double brown, double glow, double age, int seed) {
        double mid = Math.max(y, ground + r * 0.8);
        Dough.toast(sink, x, mid, z, r, 0, 1, 0, 1.12, brown, glow, age, seed);
        Dough.wreath(sink, x, mid, z, r * 0.95, 0, 0.5, 0, r * (0.7 + 0.7 * clamp(glow)), 12, 0.7 + 0.3 * clamp(glow), age, seed + 20);
    }

    // ------------------------------------------------------------------------------------------------------ X: Elastic Lasso

    /**
     * Elastic Lasso (the reference's Elastic_Lasso.gif, a tick a frame from its frame 12): ticks from the press: a lasso of mochi whirled
     * round the user inside white wind and magenta rings (to {@link #LASSO_THROW}), thrown in a burst of pink and black; its band shoots
     * out in {@link #LASSO_SHOOT} ticks to whom it catches (a zig-zag kink by its end, as elastic), holds {@link #LASSO_HOLD}, yanks them
     * back to the user in {@link #LASSO_PULL} (a burst of pink, black and white shards as they arrive) and goes back into the hand; a
     * miss springs back.
     */
    public static final double LASSO_THROW = 8.0;
    public static final double LASSO_SHOOT = 3.0;
    public static final double LASSO_HOLD = 2.0;
    public static final double LASSO_PULL = 7.0;
    public static final double LASSO_REACH = 14.0;
    /**
     * Held, the reach grows from {@link #LASSO_REACH} to {@link #LASSO_REACH_MOST} by {@link #LASSO_FULL} ticks; thrown by itself at {@link
     * #LASSO_MOST}; its band shoots out at {@link #LASSO_SPEED} blocks a tick (never quicker than {@link #LASSO_SHOOT}); the loop whirls
     * {@link #LASSO_SPIN} radians a tick over the head.
     */
    public static final double LASSO_REACH_MOST = 100.0;
    public static final double LASSO_FULL = 80.0;
    public static final int LASSO_MOST = 120;
    public static final double LASSO_SPEED = 8.0;
    public static final double LASSO_SPIN = 0.62;

    /** How far the lasso reaches after {@code held} ticks of whirling. */
    public static double lassoReach(double held) {
        return LASSO_REACH + (LASSO_REACH_MOST - LASSO_REACH) * smooth(held / LASSO_FULL);
    }

    /** How long its band takes to shoot out {@code dist} blocks. */
    public static double lassoShoot(double dist) {
        return Math.max(LASSO_SHOOT, dist / LASSO_SPEED);
    }
    public static final double LASSO_BACK = 3.0;
    public static final double LASSO_LIFE = LASSO_THROW + LASSO_SHOOT + LASSO_HOLD + LASSO_PULL + LASSO_BACK;
    /** The bursts' life. */
    public static final double BURST_LIFE = Dough.WILL_LIFE;

    /** When the lasso's band has its end out to where it goes (0 to 1 and past it, springing), {@code age} ticks from the throw. */
    public static double lassoOut(double age, boolean caught) {
        return lassoOut(age, caught, LASSO_SHOOT);
    }

    /** As {@link #lassoOut(double, boolean)}, its band {@code shoot} ticks reaching out (MochiV2.lassoShoot). */
    public static double lassoOut(double age, boolean caught, double shoot) {
        if (age < 0) {
            return 0.0;
        }
        if (age < shoot) {
            return MochiDraw.elastic(age / shoot);
        }
        if (caught) {
            return 1.0;
        }
        // a miss: held a beat, then it springs back into the hand
        return 1.0 - smooth((age - shoot - 1.0) / (4.0 + shoot * 0.4));
    }

    /**
     * The lasso whirled over the head (4.8.2: "on top of the player, like the arm like pointed up"): the user's feet at (x, y, z), the
     * raised hand at (hx, hy, hz), {@code age} ticks from the press, {@code charge} (0 to 1) how far it has been whirled up, {@code off}
     * 0 to 1 as it goes once thrown: a loop of mochi spinning level over the hand (wider the more it is whirled), the band from the hand
     * out to it, white wind and magenta rings whirling round it.
     */
    public static void lassoWhirl(FireMesh.Sink sink, double x, double y, double z, double hx, double hy, double hz, double age, double charge,
                                  double off, int seed) {
        lassoWhirl(sink, x, y, z, hx, hy, hz, age, charge, off, seed, 1.0, 0.0);
    }

    /**
     * As above, the user's right (rx, 0, rz) (level, unit): the loop turns in the body's own frame, out to the right and round to the
     * front. (hx, hy, hz) is the right shoulder, and the arm itself is the lasso (client/mochi/MochiFx hides the real one): one band of
     * mochi rising out of the shoulder as the arm, up over the head, into the loop and round it.
     */
    public static void lassoWhirl(FireMesh.Sink sink, double x, double y, double z, double hx, double hy, double hz, double age, double charge,
                                  double off, int seed, double rx, double rz) {
        if (age < 0 || off < 0.02) {
            return;
        }
        double on = smooth(age / 4.0) * off;
        double spin = age * LASSO_SPIN;
        double loop = (0.7 + 0.9 * charge) * on + 0.05;
        // the way the loop leads at angle a: (right cos a + front sin a), the front (rz, -rx)
        double lx = rx * Math.cos(spin) + rz * Math.sin(spin);
        double lz = rz * Math.cos(spin) - rx * Math.sin(spin);
        // the arm's top (where the hand would be): straight up from the shoulder, swaying round a little with the loop
        double tx = hx + lx * 0.14;
        double ty = hy + 0.8;
        double tz = hz + lz * 0.14;
        // the loop over it, its middle a little out from the top the way the band leads it
        double cx = tx + lx * loop * 0.55;
        double cy = ty + 0.5 + 0.1 * charge;
        double cz = tz + lz * loop * 0.55;
        double ex = cx + lx * loop;
        double ez = cz + lz * loop;
        double arm = 0.12;
        double rope = 0.075 + 0.02 * charge;
        MochiArt.tubeBegin();
        // the arm: out of the shoulder (an arm's thickness), straight up, thinning as it is drawn out into the band
        MochiArt.tubePoint(hx, hy - 0.08, hz, arm);
        MochiArt.tubePoint(hx + (tx - hx) * 0.5, hy + 0.4, hz + (tz - hz) * 0.5, arm * 0.95);
        MochiArt.tubePoint(tx, ty, tz, arm * 0.8);
        // on up and out into the loop where it joins it (the honda), then round the loop once back to it
        MochiArt.tubePoint(tx + (ex - tx) * 0.5, ty + (cy - 0.14 - ty) * 0.6 + 0.08, tz + (ez - tz) * 0.5, (arm * 0.8 + rope) * 0.5);
        int n = 20;
        for (int k = 0; k <= n; k++) {
            double a = spin + 2 * Math.PI * k / n;
            // dipping a little where the band pulls it, as a spun rope does
            double dip = 0.14 * Math.cos(a - spin) - 0.04 * Math.sin(2 * a + age * 0.5);
            MochiArt.tubePoint(cx + (rx * Math.cos(a) + rz * Math.sin(a)) * loop, cy - dip, cz + (rz * Math.cos(a) - rx * Math.sin(a)) * loop, rope);
        }
        MochiArt.bar(sink, MochiArt.MOCHI, 1.0);
        // the air bent behind it, faint, and the Haki it gathers, brighter the longer it is whirled
        double at = Math.atan2(lz, lx);
        for (int k = 0; k < 2; k++) {
            Dough.wake(Dough.CREAM, sink, cx, cy + 0.08 * k, cz, at - k * 2.6, loop * (1.2 + 0.24 * k), -(1.9 + 0.5 * charge), 0.34 + 0.2 * charge, 7.2, 0.6 * on);
        }
        Dough.wake(Dough.WILL, sink, cx, cy - 0.06, cz, at, loop * 1.02, -(1.2 + 3.2 * charge), 0.3 + 0.35 * charge, 5.4, 0.9 * on * (0.25 + 0.75 * charge));
        Dough.wake(Dough.WILL, sink, cx, cy + 0.12, cz, at - 3.0, loop * 1.45, -(1.0 + 1.8 * charge), 0.16, 6.6, 0.85 * on * charge);
        for (int k = 0; k < 7; k++) {
            double ph = (age * 0.09 + k / 7.0) % 1.0;
            double a = at + 0.6 + k * 1.7;
            double d = loop * (1.0 + 0.8 * ph);
            Dough.WILL.mote(sink, cx + Math.cos(a) * d, cy + 0.5 * ph * (k % 2 == 0 ? 1.0 : -0.5), cz + Math.sin(a) * d, 0.09 * (1.0 - ph) + 0.03, 6.8, on * charge * Math.sin(Math.PI * ph));
        }
    }

    /**
     * The lasso's band from the hand (hx, hy, hz) to its end (ex, ey, ez) (who it caught, or where it reached), {@code age} ticks from
     * the throw: shot out (elastic, past its reach and back), a wave running down it, a zig-zag kink near its end as elastic bunches
     * (frames 25 to 36); its end a loop round them when {@code caught}; going back into the hand after they arrive ({@code back} ticks
     * since, or negative).
     */
    public static void lassoBand(FireMesh.Sink sink, double hx, double hy, double hz, double ex, double ey, double ez, double age, boolean caught,
                                 double back, int seed) {
        lassoBand(sink, hx, hy, hz, ex, ey, ez, age, caught, back, seed, LASSO_SHOOT);
    }

    /** As above, its band {@code shoot} ticks reaching out (lassoShoot of its length). */
    public static void lassoBand(FireMesh.Sink sink, double hx, double hy, double hz, double ex, double ey, double ez, double age, boolean caught,
                                 double back, int seed, double shoot) {
        if (age < 0) {
            return;
        }
        double out = lassoOut(age, caught, shoot);
        if (back >= 0) {
            out *= 1.0 - smooth(back / LASSO_BACK);
        }
        double dx = ex - hx;
        double dy = ey - hy;
        double dz = ez - hz;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.2 || out < 0.02) {
            return;
        }
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        // across the way, level, and the up square to both
        double ax = -uz;
        double az = ux;
        double al = Math.max(1.0E-6, Math.sqrt(ax * ax + az * az));
        ax /= al;
        az /= al;
        double vx = -az * uy;
        double vy = az * ux - ax * uz;
        double vz = ax * uy;
        double reach = len * out;
        double wave = 0.3 * Math.exp(-Math.max(0.0, age - shoot) * 0.25) + 0.05;
        double thin = Math.min(0.4, reach / 30.0);
        MochiArt.tubeBegin();
        int n = 18;
        for (int k = 0; k <= n; k++) {
            double t = k / (double) n;
            double belly = Math.sin(Math.PI * t);
            double side = wave * belly * Math.sin(2 * Math.PI * 1.5 * t - age * 1.3 + seed);
            double rise = 0.5 * wave * belly * Math.cos(2 * Math.PI * 1.1 * t - age * 1.1 + seed);
            // no zig-zag kink by its end: a band of dough stretched taut, its wave dying away once it has reached them
            double kink = 0.0;
            double along = reach * t;
            MochiArt.tubePoint(hx + ux * along + ax * (side + kink) + vx * rise, hy + uy * along + vy * rise + 0.6 * kink, hz + uz * along
                + az * (side + kink) + vz * rise, 0.2 * (1.0 - thin * belly));
        }
        MochiArt.bar(sink, MochiArt.MOCHI, 1.0);
        double tx = hx + ux * reach;
        double ty = hy + uy * reach;
        double tz = hz + uz * reach;
        if (caught && age >= shoot) {
            // a loop of the band round them
            MochiArt.torus(sink, tx, ty, tz, 0, 1, 0, 0.5, 0.14, 1.0, MochiArt.MOCHI);
        } else {
            MochiArt.ball(sink, tx, ty, tz, 0.2, ux, uy, uz, 1.3, 0.3, age, seed, MochiArt.MOCHI);
        }
    }

    /** A burst of the awakened Haki at (x, y, z), {@code size} across, {@code age} ticks in (Elastic Lasso's throw and its arrival): {@link Dough#will}. */
    public static void pinkBurst(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        Dough.will(sink, x, y, z, size, age, seed);
    }

    // ------------------------------------------------------------------------------------------------------ C: Oblivion

    /**
     * Oblivion (the reference's Oblivion.gif, a tick a frame from its frame 14): ticks from the press: the user stomps
     * ({@link #OBL_STOMP}), a surge of cream mochi erupts along the ground from their feet to whom is aimed at (to {@link #OBL_GRAB}), a
     * burst of pink and black and the mochi rises into jagged walls all round them, a basin holding them (to {@link #OBL_BREAK}); the
     * walls sag and break, black Haki spikes and pink streaks stand in them, then a star burst of black and magenta
     * ({@link #OBL_BURST}) blows cream shards out everywhere.
     */
    public static final double OBL_STOMP = 3.0;
    public static final double OBL_SURGE = 5.0;
    public static final double OBL_GRAB = 10.0;
    public static final double OBL_BREAK = 31.0;
    public static final double OBL_BURST = 43.0;
    public static final double OBL_LIFE = OBL_BURST + 22.0;
    /** How far the surge reaches ("low range"), the walls' radius round the one held and their height. */
    public static final double OBL_RANGE = 8.0;
    public static final double OBL_WALL = 2.8;
    public static final double OBL_TALL = 1.7;

    /**
     * Oblivion from the user's feet (x, y, z) to the feet of the one it holds (tx, ty, tz), {@code age} ticks from the press: the stomp, a
     * splash of dough at the foot and a wave through the air; under them the dough wells up out of the ground, leaps in folds all round
     * them ({@link #OBL_GRAB}) and closes over their head like a bun; it is wrung tighter and tighter, the Haki in it shining out between its
     * folds (from {@link #OBL_BREAK}), and bursts ({@link #OBL_BURST}).
     */
    public static void oblivion(FireMesh.Sink sink, double x, double y, double z, double tx, double ty, double tz, double age, int seed) {
        oblivion(sink, x, y, z, tx, ty, tz, Dough.Lie.FLAT, age, seed);
    }

    /** As above, the ground round them lying as {@code lie}. */
    public static void oblivion(FireMesh.Sink sink, double x, double y, double z, double tx, double ty, double tz, Dough.Lie lie, double age, int seed) {
        if (age < 0 || age > OBL_LIFE) {
            return;
        }
        double st = age - OBL_STOMP;
        if (st >= 0.0 && st < 14.0) {
            Dough.crown(sink, x, y + 0.03, z, 0, 1, 0, 0.75, st, MochiArt.MOCHI, seed);
            double f = st / 14.0;
            Dough.CREAM.front(sink, x, y + 0.35, z, 0, 1, 0, 0.5 + 3.2 * ease(f), 0.45, 0.8, 0.8 * (1.0 - f) * (1.0 - f), age, seed + 1);
            Dough.WILL.front(sink, x, y + 0.5, z, 0, 1, 0, 0.4 + 2.2 * ease(f), 0.3, 0.8, 0.85 * (1.0 - f) * (1.0 - f), age, seed + 2);
        }
        double up = age - OBL_SURGE;
        double bu = age - OBL_BURST;
        if (up >= 0.0 && bu < 2.0) {
            // the ground under them giving way to it: a pool that wells up, then what stands out of it
            double well = smooth(up / 5.0) * (1.0 - smooth(bu / 2.0));
            Dough.puddle(sink, tx, ty, tz, OBL_WALL * (0.55 + 0.65 * well), 0.16 * well + 0.02, lie, 0.05 * well, age, seed + 3);
        }
        double gr = age - OBL_GRAB;
        double leap = age - OBL_GRAB + 2.5;
        if (leap >= 0.0 && bu < 0.0) {
            Dough.crown(sink, tx, ty + 0.1, tz, 0, 1, 0, OBL_WALL * 0.95, leap * 0.8, MochiArt.MOCHI, seed + 4);
            Dough.splash(sink, tx, ty + 0.4, tz, 0, 1, 0, 1.6, 14, ty, leap, 18.0, MochiArt.MOCHI, seed + 5);
            double rise = MochiDraw.springy(leap / 5.0);
            double shut = smooth((gr - 1.0) / 8.0);
            double squeeze = clamp((age - OBL_BREAK + 4.0) / (OBL_BURST - OBL_BREAK + 4.0));
            Dough.bud(sink, tx, ty, tz, OBL_WALL * (0.62 - 0.12 * shut), OBL_TALL * 1.9, rise, shut, squeeze, age, seed + 6);
            // as it shuts, a clap of air off its top
            double clap = gr - 8.0;
            if (clap >= 0.0 && clap < 10.0) {
                double f = clap / 10.0;
                Dough.CREAM.front(sink, tx, ty + OBL_TALL * 1.5, tz, 0, 1, 0, 0.6 + 3.0 * ease(f), 0.4, 0.9, 0.8 * (1.0 - f) * (1.0 - f), age, seed + 7);
            }
            // the Haki drawn in round it while it is wrung
            if (squeeze > 0.05) {
                for (int k = 0; k < 3; k++) {
                    double ph = (squeeze * 3.4 + k / 3.0) % 1.0;
                    double lean = 0.25 + 0.3 * k;
                    Dough.WILL.front(sink, tx, ty + OBL_TALL * 0.9, tz, Math.sin(lean) * Math.cos(k * 2.1), Math.cos(lean), Math.sin(lean) * Math.sin(k * 2.1),
                        OBL_WALL * (0.62 + 0.95 * (1.0 - ph)), 0.32, 0.3, Math.sin(Math.PI * ph) * smooth(squeeze * 3.0), age, seed + 8 + k);
                }
            }
        }
        if (bu >= 0.0) {
            Dough.crown(sink, tx, ty + 0.1, tz, 0, 1, 0, OBL_WALL * 1.15, bu * 0.75, MochiArt.MOCHI, seed + 20);
            Dough.splash(sink, tx, ty + 1.2, tz, 0, 1, 0, 2.6, 26, ty, bu, 22.0, MochiArt.MOCHI, seed + 21);
            Dough.will(sink, tx, ty + 1.3, tz, 3.6, bu * 0.85, seed + 22);
            double f = bu / 18.0;
            if (f < 1.0) {
                Dough.WILL.front(sink, tx, ty + 0.9, tz, 0, 1, 0, 1.0 + 7.5 * ease(f), 1.0, 0.7, (1.0 - f) * (1.0 - f), age, seed + 23);
                Dough.CREAM.front(sink, tx, ty + 0.5, tz, 0, 1, 0, 0.8 + 6.0 * ease(f), 0.8, 0.9, 0.9 * (1.0 - f) * (1.0 - f), age, seed + 24);
                Dough.WILL.sparks(sink, tx, ty + 1.2, tz, 34, 6.5, 0.6, bu, 18.0, 0.14, seed + 25);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ B: Blazing Storm

    /**
     * Blazing Storm (the reference's Blazing_Storm.gif, a tick a frame from its frame 16): ticks from the press: six arms of mochi sprout
     * curling out of the user and a burst of fire and dough (to {@link #STORM_FORM}); the six black Haki arms jab out of white puffs at
     * the user onto the point aimed at, over and over, wrapped in fire (to {@link #STORM_BARRAGE}); the last strike, all six fully out at
     * once ({@link #STORM_LAST}), held; an explosion of fire where they meet ({@link #STORM_BOOM}); the arms drawn back.
     */
    public static final double STORM_FORM = 8.0;
    public static final double STORM_BARRAGE = 80.0;
    public static final double STORM_LAST = 84.0;
    public static final double STORM_BOOM = 94.0;
    /** The blocks its explosion is across. */
    public static final double STORM_BLAST = 4.2;
    public static final double STORM_LIFE = STORM_BOOM + 38.0;
    /** One arm's jab (ticks), how far the barrage reaches. */
    public static final double STORM_JAB = 5.0;
    public static final double STORM_RANGE = 11.0;
    public static final int STORM_ARMS = 6;
    private static final double[] STORM_ROOT = new double[3];

    /**
     * Where Blazing Storm's arm {@code i} leaves its puff: round the user's back at the shoulders, three a side one over another,
     * from the feet (x, y, z) of a body facing (fx, fz) (flat, unit), {@code age} ticks in (they bob); into out.
     */
    public static double[] stormRoot(int i, double x, double y, double z, double fx, double fz, double age, double[] out) {
        double side = i % 2 == 0 ? 1.0 : -1.0;
        int row = i / 2;
        // the right: (-fz, fx)
        double rx = -fz * side;
        double rz = fx * side;
        double outw = 0.75 + 0.2 * row;
        double back = 0.15 + 0.15 * row;
        double bob = 0.05 * Math.sin(age * 0.3 + i * 1.3);
        out[0] = x + rx * outw - fx * back;
        out[1] = y + 1.95 - 0.42 * row + bob;
        out[2] = z + rz * outw - fz * back;
        return out;
    }

    /** How far Blazing Storm's arm {@code i} is out {@code age} ticks in (0 at its puff to 1 on the point aimed at, springing past it). */
    public static double stormOut(int i, double age) {
        if (age < STORM_FORM || age > STORM_BOOM + 8.0) {
            return 0.0;
        }
        if (age >= STORM_LAST) {
            double t = age - STORM_LAST;
            return t < 2.0 ? MochiDraw.elastic(t / 2.0) : age < STORM_BOOM + 2.0 ? 1.0 : 1.0 - smooth((age - STORM_BOOM - 2.0) / 6.0);
        }
        if (age > STORM_BARRAGE) {
            return 0.0;
        }
        double p = ((age - STORM_FORM) + i * STORM_JAB / STORM_ARMS * 1.7) % STORM_JAB / STORM_JAB;
        return p < 0.35 ? MochiDraw.elastic(p / 0.35) : 1.0 - smooth((p - 0.35) / 0.6);
    }

    /**
     * Blazing Storm from the feet (x, y, z) of a user facing (fx, fz) (flat, unit) onto the point aimed at (ax, ay, az), {@code age} ticks
     * from the press.
     */
    public static void storm(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double ax, double ay, double az, double age,
                             int seed) {
        if (age < 0 || age > STORM_LIFE) {
            return;
        }
        double[] r = STORM_ROOT;
        double gone = 1.0 - smooth((age - STORM_BOOM - 6.0) / 8.0);
        // ---- the six arms of mochi sprouting out of the user, curling (frame 16), and their puffs
        for (int i = 0; i < STORM_ARMS; i++) {
            stormRoot(i, x, y, z, fx, fz, age, r);
            double grow = MochiDraw.springy((age - i * 0.4) / 5.0) * gone;
            if (grow < 0.03) {
                continue;
            }
            if (age < STORM_FORM + 4.0) {
                // a tendril from the back out to the puff, curling as it forms
                double curl = 1.0 - smooth((age - 4.0) / 6.0);
                MochiArt.tubeBegin();
                for (int k = 0; k <= 6; k++) {
                    double t = k / 6.0;
                    double cx = x - fx * 0.25 + (r[0] - x + fx * 0.25) * t;
                    double cy = y + 1.4 + (r[1] - y - 1.4) * t + curl * 0.5 * Math.sin(Math.PI * t * 1.5 + i);
                    double cz = z - fz * 0.25 + (r[2] - z + fz * 0.25) * t;
                    MochiArt.tubePoint(cx - fx * curl * 0.6 * Math.sin(Math.PI * t), cy, cz - fz * curl * 0.6 * Math.sin(Math.PI * t), 0.08 * grow + 0.02);
                }
                MochiArt.tube(sink, 8, MochiArt.MOCHI, 0.0, age * 0.2);
            }
            // the puff: a lumpy white ball the arm comes out of, breathing, swelling as its arm drives out
            double out = stormOut(i, age);
            double pr = 0.26 * grow * (1.0 + 0.06 * Math.sin(age * 0.6 + i) + 0.15 * Math.min(1.0, out));
            Dough.toast(sink, r[0], r[1], r[2], pr * 1.1, fx, 0, fz, 1.1, 0.0, 0.0, age, seed + i);
        }
        // ---- the burst of fire and dough as they form
        Dough.crown(sink, x, y + 0.05, z, 0, 1, 0, 1.3, age - 2.0, MochiArt.MOCHI, seed + 31);
        Dough.blast(sink, x - fx * 0.35, y + 1.4, z - fz * 0.35, 0.9, age - 3.0, seed + 30);
        // ---- the arms: black Haki bars out of the puffs onto the point aimed at, fire blown back off them
        for (int i = 0; i < STORM_ARMS; i++) {
            double out = stormOut(i, age);
            if (out < 0.04) {
                continue;
            }
            stormRoot(i, x, y, z, fx, fz, age, r);
            // each arm aims a little off the point (they converge on it, not all into one spot)
            double sx = (FireMesh.rand(seed, i + 1600) - 0.5) * 0.7;
            double sy = (FireMesh.rand(seed, i + 1610) - 0.5) * 0.6;
            double tx = ax + sx * fz;
            double ty = ay + sy;
            double tz = az - sx * fx;
            double dx = tx - r[0];
            double dy = ty - r[1];
            double dz = tz - r[2];
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len < 0.3) {
                continue;
            }
            double ux = dx / len;
            double uy = dy / len;
            double uz = dz / len;
            double d = len * out;
            double ex = r[0] + ux * d;
            double ey = r[1] + uy * d;
            double ez = r[2] + uz * d;
            boolean last = age >= STORM_LAST;
            double rad = last ? 0.3 : 0.2;
            MochiDraw.arm(sink, r[0], r[1], r[2], ex, ey, ez, rad, rad * 1.3, 0.0, true, age, seed + i, i % 2 == 1);
            double drive = Math.min(1.0, out) * gone;
            int n = last ? 5 : 3;
            for (int k = 0; k < n; k++) {
                double t = (k + 0.6) / n;
                double a = k * 2.4 + i * 1.1;
                double ox = Math.cos(a) * uz;
                double oy = Math.sin(a);
                double oz = -Math.cos(a) * ux;
                FlameArt.lick(sink, r[0] + ux * d * t + ox * rad, r[1] + uy * d * t + oy * rad, r[2] + uz * d * t + oz * rad, -ux * 1.3 + ox * 0.6, -uy * 1.3 + oy * 0.6 + 0.35,
                    -uz * 1.3 + oz * 0.6, (last ? 1.5 : 1.15) * drive * (0.55 + 0.6 * t), rad * 1.7 * drive, 1.0, 0.45 + 0.55 * t, age, seed + i * 7 + k);
            }
            // where the fist lands: a wave off it, fire thrown back round it, a splash of dough
            double since = last ? age - STORM_LAST - 1.6 : ((age - STORM_FORM) + i * STORM_JAB / STORM_ARMS * 1.7) % STORM_JAB - 1.4;
            if (since >= 0.0 && since < 4.0) {
                double f = since / 4.0;
                Dough.CREAM.front(sink, ex, ey, ez, ux, uy, uz, (last ? 0.5 : 0.35) + (last ? 1.8 : 1.1) * ease(f), last ? 0.4 : 0.26, 0.7, 0.85 * (1.0 - f) * (1.0 - f), age, seed + 50 + i);
                for (int k = 0; k < 3; k++) {
                    double a = 2 * Math.PI * k / 3.0 + i * 1.7;
                    FlameArt.lick(sink, ex, ey, ez, Math.cos(a) * uz - ux * 0.6, Math.sin(a) + 0.2 - uy * 0.6, -Math.cos(a) * ux - uz * 0.6, 0.95 * ease(f * 3.0) * (1.0 - 0.7 * f), 0.36 * (1.0 - f), 1.0,
                        1.0 - 0.5 * f, f, age, seed + 60 + 3 * i + k);
                }
            }
        }
        // ---- the explosion where they meet, a wave of Haki through it
        double bo = age - STORM_BOOM;
        if (bo >= 0.0) {
            MochiDraw.boom(sink, ax, ay, az, STORM_BLAST, bo, seed + 90);
            double f = bo / 16.0;
            if (f < 1.0) {
                Dough.WILL.front(sink, ax, ay, az, fx, 0.0, fz, 0.8 + 6.5 * ease(f), 0.9, 0.5, 0.9 * (1.0 - f) * (1.0 - f), age, seed + 91);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ N: Scorching Buzz Cut

    /*
     * Scorching Buzz Cut: Buzz Cut Mochi's machinery (MochiDraw.buzz*, server MochiMoves Wheel and Whirl, client MochiFx Buzz) with fire over
     * it: the wheel studded with Haki and burning, fire bent behind the ball and the arm as they whirl, a column of it as the arm rises, the
     * mace itself on fire, and an explosion where it comes down.
     */

    /** The burning studs over Buzz Cut's wheel (MochiDraw.buzzWheel): its middle (x, y, z), rolling along (wx, wz), as that one. */
    public static void scorchWheel(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double rolled, double speed, double form,
                                   double age, int seed) {
        if (form < 0.02) {
            return;
        }
        double r = MochiDraw.BUZZ_WHEEL;
        double turn = -rolled / r;
        // black spikes round its rim, turning with it
        for (int k = 0; k < 12; k++) {
            double a = turn + 2 * Math.PI * k / 12.0;
            double fx = Math.cos(a);
            double fy = Math.sin(a);
            double l = r + 0.45 * form;
            MochiArt.cone(sink, x + wx * fx * r * 0.88, y + fy * r * 0.88, z + wz * fx * r * 0.88, x + wx * fx * l, y + fy * l, z + wz * fx * l, 0.14 * form, MochiArt.HAKI);
        }
        // fire all round its rim, blown back over the top of it by its rolling
        int n = com.hexhaki.piece.matter.Matter.count(16, 8);
        for (int k = 0; k < n; k++) {
            double a = 2 * Math.PI * (k + 0.5) / n;
            double fx = Math.cos(a);
            double fy = Math.sin(a);
            double side = (k % 3 - 1) * r * MochiDraw.DONUT_THICK * 0.7;
            FlameArt.lick(sink, x + wx * fx * r - wz * side, y + fy * r, z + wz * fx * r + wx * side, wx * (fx * 0.7 - 1.3 * speed), fy * 0.7 + 0.45, wz * (fx * 0.7 - 1.3 * speed),
                form * (0.9 + 0.8 * speed) * (0.7 + 0.5 * FireMesh.rand(seed, k)) * (0.85 + 0.25 * Math.sin(age * 0.9 + k * 2.1)), 0.42 * form, 1.0, 1.0, age, seed + 20 + k);
        }
        if (speed < 0.05) {
            return;
        }
        // tongues torn off it that burn out in the air behind, and embers
        for (int k = 0; k < 6; k++) {
            double ph = (age * 0.13 + k / 6.0) % 1.0;
            int s = seed + 13 * k + 97 * (int) (age * 0.13 + k / 6.0);
            double side = (FireMesh.rand(s, 1) - 0.5) * 1.3;
            double back = r * 0.9 + 3.4 * ph * speed;
            FlameArt.lick(sink, x - wx * back - wz * side, y + r * (0.7 * (FireMesh.rand(s, 2) - 0.25)) + 0.9 * ph, z - wz * back + wx * side, -wx, 0.45, -wz, 1.35 * (1.0 - ph) * speed * form,
                0.5 * (1.0 - ph) * form, 1.0, 1.0 - ph, 1.0, age, seed + 60 + k);
        }
        EMBERS.sparks(sink, x - wx * r, y, z - wz * r, 9, 3.0, 0.8, age % 12.0, 12.0, 0.09, seed + (int) (age / 12.0));
    }

    /** What flies out of the fire. */
    private static final com.hexhaki.piece.matter.Matter EMBERS = new com.hexhaki.piece.matter.Matter(0x2A0A04, 0x5E1406, 0x9C2608, 0xD84A10, 0xF97A1C, 0xFFA834, 0xFFD062, 0xFFEBA6, 0xFFFBE8);

    /**
     * The whirl's fire and Haki in the air round the feet (x, y, z): fire bent behind the ball (at {@code turn} radians, {@code reach} out) and
     * behind the arm along its length, a band of Haki round the outside; {@code alpha} its strength.
     */
    public static void scorchWhirl(FireMesh.Sink sink, double x, double y, double z, double turn, double reach, double alpha, double age, int seed) {
        if (alpha < 0.02) {
            return;
        }
        double high = y + 1.35;
        Dough.wake(EMBERS, sink, x, high, z, turn, reach, 2.2, 3.4, 5.2, 0.8 * alpha);
        Dough.wake(EMBERS, sink, x, high, z, turn, reach, 1.5, 1.3, 7.2, 0.85 * alpha);
        Dough.blaze(sink, x, high, z, turn, reach, 1.7, 3.8, 24, alpha, age, seed);
        for (int k = 0; k < 3; k++) {
            double f = (k + 0.6) / 3.4;
            Dough.blaze(sink, x, high + 0.3 * Math.sin(k * 2.4), z, turn - 0.05, 1.0 + (reach - 2.6) * f, 0.8 + 0.2 * k, 1.1 + 1.0 * f, 6, alpha, age, seed + 30 + 20 * k);
        }
        Dough.wake(Dough.WILL, sink, x, high, z, turn, reach + 2.4, 3.2, 1.1, 5.0, 0.85 * alpha);
        for (int k = 0; k < 9; k++) {
            double ph = (age * 0.07 + k / 9.0) % 1.0;
            double a = turn - 0.3 - 3.4 * ph;
            double d = reach * (0.75 + 0.5 * FireMesh.rand(seed, k + 90)) * (1.0 + 0.15 * ph);
            (k % 3 == 0 ? Dough.WILL : EMBERS).mote(sink, x + Math.cos(a) * d, high + 2.2 * ph * (FireMesh.rand(seed, k + 95) - 0.2), z + Math.sin(a) * d, 0.17 * (1.0 - ph) + 0.03, 6.4,
                alpha * Math.sin(Math.PI * Math.min(1.0, ph + 0.15)));
        }
    }

    /** How strong the column of fire is {@code t} ticks from the catch: from late in the whirl to just after the arm is raised. */
    public static double scorchColumnAlpha(double t) {
        return smooth((t - MochiDraw.BUZZ_WHIRL + 10.0) / 4.0) * (1.0 - smooth((t - MochiDraw.BUZZ_RAISED - 2.0) / 4.0));
    }

    /** Fire climbing after the arm as it rises: tongues winding up from (x, y, z), {@code top} high; {@code alpha} its strength. */
    public static void scorchColumn(FireMesh.Sink sink, double x, double y, double z, double top, double alpha, double age, int seed) {
        if (alpha < 0.02) {
            return;
        }
        int n = com.hexhaki.piece.matter.Matter.count(18, 9);
        for (int k = 0; k < n; k++) {
            double ph = (age * 0.075 + (double) k / n) % 1.0;
            double a = k * 2.4 + age * 0.32;
            double wide = 1.5 * (1.0 - 0.45 * ph);
            double size = Math.sin(Math.PI * Math.min(1.0, ph * 0.9 + 0.12)) * alpha;
            FlameArt.lick(sink, x + Math.cos(a) * wide, y + 0.4 + top * ph, z + Math.sin(a) * wide, -Math.sin(a) * 0.8, 1.2, Math.cos(a) * 0.8, 2.3 * size, 0.85 * size, 1.0, 1.0 - 0.7 * ph,
                0.6 * ph, age, seed + k);
        }
    }

    /** The mace on fire (the whole swing): flames all over the head at (x, y, z), {@code r} its radius. */
    public static void scorchBall(FireMesh.Sink sink, double x, double y, double z, double r, double age, int seed) {
        Dough.wreath(sink, x, y, z, r, 0, 0.35, 0, r * 1.25, 14, 1.0, age, seed + 40);
    }

    /**
     * The slam's fire at the ground (x, y, z), {@code age} ticks from it, over its explosion (MochiDraw.boom): two waves of Haki one after
     * the other, sparks of it that hang, tongues of fire standing up all round, one after another, and burning down.
     */
    public static void scorchCrater(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0 || age > 46.0) {
            return;
        }
        double s = MochiDraw.SCORCH_CRATER_SCALE;
        for (int k = 0; k < 2; k++) {
            double f = (age - 3.0 * k) / 20.0;
            if (f > 0.0 && f < 1.0) {
                Dough.WILL.front(sink, x, y + s * (0.7 + 0.8 * k), z, 0, 1, 0, s * (1.0 + (9.0 - 2.5 * k) * ease(f)), s * 0.8, 0.6, (1.0 - f) * (1.0 - f), age, seed + k);
            }
        }
        if (age < 26.0) {
            Dough.WILL.sparks(sink, x, y + s, z, 44, s * 9.0, 0.6, age, 26.0, 0.16 * s, seed + 3);
        }
        int n = com.hexhaki.piece.matter.Matter.count(16, 8);
        for (int k = 0; k < n; k++) {
            double t = (age - 3.0 - 5.0 * FireMesh.rand(seed, k + 10)) / (26.0 + 10.0 * FireMesh.rand(seed, k + 30));
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double a = k * 2.399963 + seed;
            double d = s * (1.6 + 3.4 * Math.sqrt((k + 0.5) / n));
            double tall = s * (1.3 + 1.1 * FireMesh.rand(seed, k + 50)) * ease(t * 5.0) * (1.0 - smooth((t - 0.35) / 0.65));
            FlameArt.lick(sink, x + Math.cos(a) * d, y - 0.05, z + Math.sin(a) * d, Math.cos(a) * 0.2, 1.0, Math.sin(a) * 0.2, tall, tall * 0.42, 1.0, 1.0 - 0.8 * t, age, seed + 70 + k);
        }
    }
}
