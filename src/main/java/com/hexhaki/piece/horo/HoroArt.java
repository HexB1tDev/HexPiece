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
package com.hexhaki.piece.horo;

import static com.hexhaki.piece.matter.Matter.GOLDEN;
import static com.hexhaki.piece.matter.Matter.TURN;
import static com.hexhaki.piece.matter.Matter.clamp;
import static com.hexhaki.piece.matter.Matter.count;
import static com.hexhaki.piece.matter.Matter.ease;
import static com.hexhaki.piece.matter.Matter.hang;
import static com.hexhaki.piece.matter.Matter.rnd;
import static com.hexhaki.piece.matter.Matter.smooth;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.matter.Matter;

/**
 * The Horo Horo no Mi's ghosts and what they do, in 3D (pure), relative to the eye. A ghost is one soft milky body: a round head with
 * two stubby arms, flowing into a tail that trails out behind as it flies and hangs down under it as it hovers; bright along its outline,
 * clearer in its middle, fading toward the tip. Its face is a cartoon's: big shining eyes that blink, rosy cheeks, a mouth. The Negative
 * Hollow looks on sleepily with its tongue out, the Mini Hollow giggles, the Toku Hollow grins and swells up before it goes off. What
 * they leave is mist, soft smoke and little ghosts.
 */
public final class HoroArt {
    private HoroArt() {
    }

    /** A ghost's own light, its deepest fold to white; and the blue that despair is made of. */
    public static final Matter PALE = new Matter(0x4E4478, 0x6E62A2, 0x9085C4, 0xAFA6DC, 0xC9C2EC, 0xDDD8F6, 0xEDEAFC, 0xF8F6FF, 0xFFFFFF);
    public static final Matter GLOOM = new Matter(0x0E1024, 0x171A36, 0x22274C, 0x303868, 0x434D86, 0x5C68A4, 0x7E8AC2, 0xA9B4DE, 0xDCE2F6);
    /** The inside of a mouth, eyes, the tongue, teeth, rosy cheeks. */
    static final int MOUTH = 0x3A1832;
    static final int EYE = 0x241C2E;
    static final int TONGUE = 0xF2919F;
    static final int TEETH = 0xFFFFF4;
    static final int BLUSH = 0xFF8FAE;

    /** The kinds of ghost. */
    public static final int NEGATIVE = 0;
    public static final int MINI = 1;
    public static final int TOKU = 2;

    /** How long these show (ticks): a small ghost gone off, the Toku Hollow's blast, a body passed through, a spirit leaving its body. */
    public static final double POP_LIFE = 20;
    public static final double BOOM_LIFE = 44;
    public static final double PASS_LIFE = 16;
    public static final double LEAVE_LIFE = 26;
    /** The Ghost Network's first look round: how long it takes to reach its end. */
    public static final double SENSE_LIFE = 26;

    // ------------------------------------------------------------------------------------------------------ the ghost's frame

    /** The way it faces, its right, its up; and the way its tail leaves its head. */
    private static final double[] F = new double[9];
    private static final double[] T = new double[3];

    static void frame(double fx, double fy, double fz, double hover) {
        double l = Math.sqrt(fx * fx + fy * fy + fz * fz);
        if (l < 1.0E-6) {
            fz = 1.0;
            l = 1.0;
        }
        fx /= l;
        fy /= l;
        fz /= l;
        double rx = -fz;
        double rz = fx;
        double rl = Math.sqrt(rx * rx + rz * rz);
        if (rl < 1.0E-4) {
            rx = 1.0;
            rz = 0.0;
            rl = 1.0;
        }
        rx /= rl;
        rz /= rl;
        F[0] = fx;
        F[1] = fy;
        F[2] = fz;
        F[3] = rx;
        F[4] = 0.0;
        F[5] = rz;
        F[6] = -rz * fy;
        F[7] = rz * fx - rx * fz;
        F[8] = rx * fy;
        double back = 1.0 - 0.72 * hover;
        double down = 0.18 + 0.82 * hover;
        double tx = -fx * back - F[6] * down;
        double ty = -fy * back - F[7] * down;
        double tz = -fz * back - F[8] * down;
        double tl = Math.max(1.0E-6, Math.sqrt(tx * tx + ty * ty + tz * tz));
        T[0] = tx / tl;
        T[1] = ty / tl;
        T[2] = tz / tl;
    }

    private static final int MOST_SIDES = 22;
    private static final int MOST_RINGS = 24;
    private static double[] ringA = new double[(MOST_SIDES + 1) * 3];
    private static double[] ringB = new double[(MOST_SIDES + 1) * 3];
    private static int[] litA = new int[MOST_SIDES + 1];
    private static int[] litB = new int[MOST_SIDES + 1];
    private static final double[] AXES = new double[6];
    /** How far round from its pole the head goes before the tail begins (radians). */
    private static final double SHOULDER = 1.95;

    /**
     * A ghost of {@code kind}, its head's middle at (x, y, z) and {@code size} across, facing (fx, fy, fz). {@code hover}: 0 it flies, its
     * tail streaming behind, to 1 it hangs in the air, its tail under it. {@code swell} (0 to 1): filled up, about to go off. {@code alpha}
     * of it there.
     */
    public static void ghost(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double size, int kind, double hover, double swell, double age,
        double alpha, int seed) {
        double el = Math.sqrt(x * x + y * y + z * z);
        if (alpha < 0.02 || size < el * 0.003) {
            return;
        }
        // (right at the eye it is not there: nobody looks out through a face)
        alpha *= smooth((el - size * 0.4) / Math.max(0.2, size * 0.7));
        frame(fx, fy, fz, hover);
        double puff = swell * (0.9 + 0.1 * Math.sin(age * 2.2));
        double r = size * 0.5 * (1.0 + 0.36 * puff);
        double beat = age * 0.17 + seed * 1.7;
        double seen = size / Math.max(0.5, el) * FireMesh.quality;
        int sides = seen > 0.25 ? MOST_SIDES : seen > 0.1 ? 16 : seen > 0.04 ? 11 : 8;
        int head = seen > 0.25 ? 10 : seen > 0.1 ? 7 : 5;
        int tail = seen > 0.25 ? 14 : seen > 0.1 ? 10 : seen > 0.04 ? 7 : 5;
        PALE.flare(sink, x + x / el * r * 1.2, y + y / el * r * 1.2, z + z / el * r * 1.2, r * 2.3, 5.4, 0.26 * alpha);
        FireMesh.basis(T[0], T[1], T[2], AXES);
        double long1 = r * (kind == TOKU ? 2.1 : 2.7) * (1.0 - 0.4 * puff);
        double neck = -Math.cos(SHOULDER) * r;
        double wide = Math.sin(SHOULDER) * r;
        for (int i = 0; i <= head + tail; i++) {
            double cx;
            double cy;
            double cz;
            double rad;
            double fade;
            double t = 0.0;
            if (i <= head) {
                double th = SHOULDER * i / head;
                double on = -Math.cos(th) * r;
                cx = x + T[0] * on;
                cy = y + T[1] * on;
                cz = z + T[2] * on;
                rad = Math.sin(th) * r;
                fade = 1.0;
            } else {
                t = (i - head) / (double) tail;
                double on = neck + long1 * t;
                // a wave runs down it, wider toward the tip, which curls
                double wave = r * 0.62 * t * Math.sin(4.4 * t - beat * 1.6);
                double lift = r * 0.4 * t * Math.sin(3.6 * t - beat * 1.1 + 1.0) - r * 0.5 * t * t * (1.0 - hover);
                cx = x + T[0] * on + F[3] * wave + F[6] * lift;
                cy = y + T[1] * on + F[7] * lift;
                cz = z + T[2] * on + F[5] * wave + F[8] * lift;
                rad = wide * (0.86 * Math.pow(1.0 - t, 1.35) + 0.14 * (1.0 - t)) * (1.0 + 0.07 * Math.sin(9.0 * t - beat * 2.2)) + 0.002;
                fade = 1.0 - smooth((t - 0.35) / 0.65) * 0.94;
            }
            for (int k = 0; k <= sides; k++) {
                double a = TURN * (k % sides) / sides;
                double ca = Math.cos(a);
                double sa = Math.sin(a);
                double ox = AXES[0] * ca + AXES[3] * sa;
                double oy = AXES[1] * ca + AXES[4] * sa;
                double oz = AXES[2] * ca + AXES[5] * sa;
                double px = cx + ox * rad;
                double py = cy + oy * rad;
                double pz = cz + oz * rad;
                double nx = ox;
                double ny = oy;
                double nz = oz;
                if (i <= head) {
                    nx = (px - x) / r;
                    ny = (py - y) / r;
                    nz = (pz - z) / r;
                }
                double pl = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double facing = -(nx * px + ny * py + nz * pz) / pl;
                double edge = 1.0 - clamp(facing);
                double tone = 5.2 + 1.5 * ny + 2.4 * edge * edge - 1.6 * t;
                ringB[k * 3] = px;
                ringB[k * 3 + 1] = py;
                ringB[k * 3 + 2] = pz;
                litB[k] = PALE.light(tone, alpha * fade * (0.68 + 0.29 * edge) * smooth((facing + 0.1) / 0.3));
            }
            if (i > 0) {
                for (int k = 0; k < sides; k++) {
                    if ((litA[k] | litA[k + 1] | litB[k] | litB[k + 1]) >>> 24 < 3) {
                        continue;
                    }
                    int p = k * 3;
                    FireMesh.quad(sink, ringA[p], ringA[p + 1], ringA[p + 2], litA[k], ringA[p + 3], ringA[p + 4], ringA[p + 5], litA[k + 1], ringB[p + 3], ringB[p + 4], ringB[p + 5], litB[k + 1],
                        ringB[p], ringB[p + 1], ringB[p + 2], litB[k]);
                }
            }
            double[] swap = ringA;
            ringA = ringB;
            ringB = swap;
            int[] lit = litA;
            litA = litB;
            litB = lit;
        }
        if (seen < 0.025) {
            return;
        }
        arms(sink, x, y, z, r, kind, hover, age, alpha, seed, seen);
        if (F[0] * x + F[1] * y + F[2] * z < 0.35 * el) {
            face(sink, x, y, z, r, kind, puff, age, alpha, seed, seen);
        }
    }

    /** Its two stubby arms: held out and waving as it flies, hanging as it hovers, hugging whom a small one clings to, raised on the giant. */
    private static void arms(FireMesh.Sink sink, double x, double y, double z, double r, int kind, double hover, double age, double alpha, int seed, double seen) {
        for (int side = -1; side <= 1; side += 2) {
            double flap = Math.sin(age * 0.31 + seed + (side > 0 ? 1.2 : 0.0));
            double out = side * (kind == TOKU ? 0.9 : 0.72);
            double up = kind == TOKU ? 0.75 + 0.25 * flap : -0.35 + 0.35 * flap;
            double on = kind == TOKU ? 0.35 : kind == MINI ? 0.85 : 0.2 - 0.3 * (1.0 - hover);
            double bx = x + (F[3] * side * 0.74 + T[0] * 0.62) * r;
            double by = y + (F[4] * side * 0.74 + T[1] * 0.62) * r;
            double bz = z + (F[5] * side * 0.74 + T[2] * 0.62) * r;
            lobe(sink, bx, by, bz, F[3] * out + F[6] * up + F[0] * on, F[7] * up + F[1] * on, F[5] * out + F[8] * up + F[2] * on, r * (kind == TOKU ? 0.78 : 0.62), r * 0.2, alpha, seen);
        }
    }

    private static final double[] LOBE_ON = {0.0, 0.35, 0.7, 0.92, 1.0};
    private static final double[] LOBE_R = {0.7, 0.95, 1.0, 0.66, 0.0};
    private static final double[] LOBE = new double[5 * 9 * 3];
    private static final int[] LOBE_C = new int[5 * 9];

    /** A stubby arm from (x, y, z) along (dx, dy, dz), rounded at its end. */
    private static void lobe(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double length, double radius, double alpha, double seen) {
        double dl = Math.max(1.0E-6, Math.sqrt(dx * dx + dy * dy + dz * dz));
        dx /= dl;
        dy /= dl;
        dz /= dl;
        FireMesh.basis(dx, dy, dz, AXES);
        int sides = seen > 0.15 ? 8 : 5;
        for (int j = 0; j < 5; j++) {
            double rad = radius * LOBE_R[j];
            for (int k = 0; k <= sides; k++) {
                double a = TURN * k / sides;
                double nx = AXES[0] * Math.cos(a) + AXES[3] * Math.sin(a);
                double ny = AXES[1] * Math.cos(a) + AXES[4] * Math.sin(a);
                double nz = AXES[2] * Math.cos(a) + AXES[5] * Math.sin(a);
                double px = x + dx * length * LOBE_ON[j] + nx * rad;
                double py = y + dy * length * LOBE_ON[j] + ny * rad;
                double pz = z + dz * length * LOBE_ON[j] + nz * rad;
                double facing = j == 4 ? 0.5 : -(nx * px + ny * py + nz * pz) / Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double edge = 1.0 - clamp(facing);
                int at = j * 9 + k;
                LOBE[at * 3] = px;
                LOBE[at * 3 + 1] = py;
                LOBE[at * 3 + 2] = pz;
                LOBE_C[at] = PALE.light(5.4 + 1.4 * ny + 2.2 * edge * edge, alpha * (0.62 + 0.36 * edge) * smooth((facing + 0.1) / 0.3) * (j == 0 ? 0.25 : 1.0));
            }
        }
        for (int j = 0; j < 4; j++) {
            for (int k = 0; k < sides; k++) {
                int a = j * 9 + k;
                int b = a + 9;
                if ((LOBE_C[a] | LOBE_C[a + 1] | LOBE_C[b] | LOBE_C[b + 1]) >>> 24 < 3) {
                    continue;
                }
                FireMesh.quad(sink, LOBE[a * 3], LOBE[a * 3 + 1], LOBE[a * 3 + 2], LOBE_C[a], LOBE[a * 3 + 3], LOBE[a * 3 + 4], LOBE[a * 3 + 5], LOBE_C[a + 1], LOBE[b * 3 + 3], LOBE[b * 3 + 4],
                    LOBE[b * 3 + 5], LOBE_C[b + 1], LOBE[b * 3], LOBE[b * 3 + 1], LOBE[b * 3 + 2], LOBE_C[b]);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the face

    private static final double[] P = new double[3];

    /** A point on the head by angles right {@code h} and up {@code v} of its face, {@code out} radii from its middle. */
    private static void on(double x, double y, double z, double r, double h, double v, double out) {
        double th = Math.tan(h);
        double tv = Math.tan(v);
        double dx = F[0] + F[3] * th + F[6] * tv;
        double dy = F[1] + F[4] * th + F[7] * tv;
        double dz = F[2] + F[5] * th + F[8] * tv;
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        P[0] = x + dx / l * r * out;
        P[1] = y + dy / l * r * out;
        P[2] = z + dz / l * r * out;
    }

    private static final int FAN = 12;
    private static final double[] FAN_XYZ = new double[(FAN + 1) * 3];

    /** A flat shape on the head: an ellipse {@code w} by {@code t} (radians) from {@code from} to {@code to} of its turn, at (h, v). */
    private static void patch(FireMesh.Sink sink, double x, double y, double z, double r, double h, double v, double w, double t, double from, double to, int argb, double out, int pieces) {
        on(x, y, z, r, h, v, out);
        double mx = P[0];
        double my = P[1];
        double mz = P[2];
        for (int k = 0; k <= pieces; k++) {
            double a = from + (to - from) * k / pieces;
            on(x, y, z, r, h + w * Math.cos(a), v + t * Math.sin(a), out);
            FAN_XYZ[k * 3] = P[0];
            FAN_XYZ[k * 3 + 1] = P[1];
            FAN_XYZ[k * 3 + 2] = P[2];
        }
        for (int k = 0; k + 1 < pieces; k += 2) {
            FireMesh.quad(sink, mx, my, mz, argb, FAN_XYZ[k * 3], FAN_XYZ[k * 3 + 1], FAN_XYZ[k * 3 + 2], argb, FAN_XYZ[k * 3 + 3], FAN_XYZ[k * 3 + 4], FAN_XYZ[k * 3 + 5], argb,
                FAN_XYZ[k * 3 + 6], FAN_XYZ[k * 3 + 7], FAN_XYZ[k * 3 + 8], argb);
        }
    }

    /** An eye shut in a laugh: a bow, its middle up. */
    private static void shut(FireMesh.Sink sink, double x, double y, double z, double r, double h, double v, double w, double t, int argb) {
        double[] last = FAN_XYZ;
        for (int k = 0; k <= 6; k++) {
            double u = k / 3.0 - 1.0;
            double thick = 0.034 * (1.0 - 0.55 * u * u);
            double top = v + t * (1.0 - u * u);
            on(x, y, z, r, h + w * u, top + thick, 1.045);
            double ax = P[0];
            double ay = P[1];
            double az = P[2];
            on(x, y, z, r, h + w * u, top - thick, 1.045);
            if (k > 0) {
                FireMesh.quad(sink, last[0], last[1], last[2], argb, ax, ay, az, argb, P[0], P[1], P[2], argb, last[3], last[4], last[5], argb);
            }
            last[0] = ax;
            last[1] = ay;
            last[2] = az;
            last[3] = P[0];
            last[4] = P[1];
            last[5] = P[2];
        }
    }

    private static void eye(FireMesh.Sink sink, double x, double y, double z, double r, double h, double v, double w, double t, double open, int argb, double alpha, int pieces) {
        if (open < 0.3) {
            shut(sink, x, y, z, r, h, v - 0.02, w, t * 0.35, argb);
            return;
        }
        patch(sink, x, y, z, r, h, v, w, t * open, 0.0, TURN, argb, 1.045, pieces);
        patch(sink, x, y, z, r, h + w * 0.34, v + t * 0.4 * open, w * 0.34, w * 0.34 * open, 0.0, TURN, FireMesh.argb(0.95 * alpha, 0xFFFFFF), 1.07, 8);
    }

    private static void face(FireMesh.Sink sink, double x, double y, double z, double r, int kind, double swell, double age, double alpha, int seed, double seen) {
        // (its face fades as it turns away)
        int eye = FireMesh.argb(0.95 * alpha, EYE);
        int mouth = FireMesh.argb(0.92 * alpha, MOUTH);
        int n = seen > 0.12 ? FAN : 8;
        double wink = (age + seed * 23.0) % 74.0;
        double open = wink < 4.0 ? Math.abs(wink - 2.0) / 2.0 : 1.0;
        if (kind == NEGATIVE) {
            for (int side = -1; side <= 1; side += 2) {
                // big sleepy eyes under a heavy lid
                double h = side * 0.33;
                if (open < 0.3) {
                    shut(sink, x, y, z, r, h, 0.06, 0.16, -0.05, eye);
                } else {
                    patch(sink, x, y, z, r, h, 0.12, 0.165, 0.17 * open, Math.PI, TURN, eye, 1.045, n);
                    patch(sink, x, y, z, r, h, 0.12, 0.175, 0.036, 0.0, TURN, eye, 1.05, n);
                    patch(sink, x, y, z, r, h + 0.055, 0.05, 0.045, 0.045 * open, 0.0, TURN, FireMesh.argb(0.95 * alpha, 0xFFFFFF), 1.07, 8);
                }
            }
            double gape = 0.13 + 0.025 * Math.sin(age * 0.21 + seed);
            patch(sink, x, y, z, r, 0.0, -0.19, 0.16, gape, Math.PI, TURN, mouth, 1.045, n);
            patch(sink, x, y, z, r, 0.0, -0.19, 0.16, 0.03, 0.0, Math.PI, mouth, 1.045, n);
            on(x, y, z, r, 0.0, -0.26, 1.0);
            double flap = 0.28 * Math.sin(age * 0.42 + seed);
            double tx = P[0];
            double ty = P[1];
            double tz = P[2];
            tongue(sink, tx, ty, tz, F[0] * 0.55 - F[6] * 0.8 + F[3] * flap, F[1] * 0.55 - F[7] * 0.8 + F[4] * flap, F[2] * 0.55 - F[8] * 0.8 + F[5] * flap, r * 0.46, r * 0.13, alpha);
        } else if (kind == MINI) {
            // it giggles now and then, its eyes shut
            double laugh = (age * 0.5 + seed * 11.0) % 30.0 < 11.0 ? 1.0 : 0.0;
            for (int side = -1; side <= 1; side += 2) {
                eye(sink, x, y, z, r, side * 0.31, 0.1, 0.135, 0.175, laugh > 0.0 ? 0.0 : open, eye, alpha, n);
            }
            double gape = laugh > 0.0 ? 0.13 + 0.05 * Math.sin(age * 1.3) : 0.085;
            patch(sink, x, y, z, r, 0.0, -0.15, 0.15, gape, Math.PI, TURN, mouth, 1.045, n);
            if (laugh > 0.0 && seen > 0.06) {
                patch(sink, x, y, z, r, 0.0, -0.15 - gape * 0.62, 0.08, gape * 0.3, 0.0, TURN, FireMesh.argb(0.95 * alpha, TONGUE), 1.075, 8);
            }
        } else {
            // round eyes and a wide grin with two little fangs; filled up, the eyes screw shut and the cheeks glow
            for (int side = -1; side <= 1; side += 2) {
                eye(sink, x, y, z, r, side * 0.28, 0.2, 0.125, 0.16, swell > 0.25 ? 0.0 : open, eye, alpha, n);
            }
            double wide = 0.44 * (1.0 - 0.45 * swell);
            double gape = (0.28 + 0.02 * Math.sin(age * 0.9)) * (1.0 - 0.6 * swell);
            patch(sink, x, y, z, r, 0.0, -0.1, wide, gape, Math.PI, TURN, mouth, 1.045, FAN);
            patch(sink, x, y, z, r, 0.0, -0.1, wide, 0.03, 0.0, Math.PI, mouth, 1.045, FAN);
            if (swell < 0.5) {
                patch(sink, x, y, z, r, 0.0, -0.1 - gape * 0.74, 0.2, 0.065, 0.0, TURN, FireMesh.argb(0.95 * alpha, TONGUE), 1.075, 10);
                int teeth = FireMesh.argb(0.97 * alpha, TEETH);
                for (int side = -1; side <= 1; side += 2) {
                    patch(sink, x, y, z, r, side * 0.18, -0.118, 0.052, 0.08, Math.PI, TURN, teeth, 1.09, 6);
                }
            }
        }
        double red = kind == TOKU ? 0.42 + 0.4 * swell : 0.46;
        for (int side = -1; side <= 1; side += 2) {
            patch(sink, x, y, z, r, side * (kind == TOKU ? 0.5 : 0.52), kind == TOKU ? 0.0 : -0.07, 0.11 + 0.05 * swell, 0.062 + 0.04 * swell, 0.0, TURN, FireMesh.argb(red * alpha, BLUSH), 1.035, 8);
        }
    }

    private static final int TONGUE_SIDES = 8;
    private static final double[] T_RING = new double[4 * (TONGUE_SIDES + 1) * 3];
    private static final double[] T_ALONG = {0.0, 0.45, 0.85, 1.0};
    private static final double[] T_ROUND = {0.75, 1.0, 0.85, 0.25};

    /** The tongue: a soft pink lobe from (x, y, z) along (wx, wy, wz). */
    private static void tongue(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double length, double radius, double alpha) {
        double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
        wx /= wl;
        wy /= wl;
        wz /= wl;
        FireMesh.basis(wx, wy, wz, AXES);
        for (int i = 0; i < 4; i++) {
            for (int k = 0; k <= TONGUE_SIDES; k++) {
                double a = TURN * k / TONGUE_SIDES;
                // (wide across, thin through)
                double ca = Math.cos(a) * 1.3 * radius * T_ROUND[i];
                double sa = Math.sin(a) * 0.55 * radius * T_ROUND[i];
                int v = i * (TONGUE_SIDES + 1) + k;
                T_RING[v * 3] = x + wx * length * T_ALONG[i] + AXES[0] * ca + AXES[3] * sa;
                T_RING[v * 3 + 1] = y + wy * length * T_ALONG[i] + AXES[1] * ca + AXES[4] * sa;
                T_RING[v * 3 + 2] = z + wz * length * T_ALONG[i] + AXES[2] * ca + AXES[5] * sa;
            }
        }
        int light = FireMesh.argb(0.95 * alpha, TONGUE);
        int dark = FireMesh.argb(0.95 * alpha, FireMesh.mix(TONGUE, 0x9A3A5A, 0.45));
        for (int i = 0; i < 3; i++) {
            for (int k = 0; k < TONGUE_SIDES; k++) {
                int a = i * (TONGUE_SIDES + 1) + k;
                int b = a + TONGUE_SIDES + 1;
                int c = k < TONGUE_SIDES / 2 ? light : dark;
                FireMesh.quad(sink, T_RING[a * 3], T_RING[a * 3 + 1], T_RING[a * 3 + 2], c, T_RING[a * 3 + 3], T_RING[a * 3 + 4], T_RING[a * 3 + 5], c, T_RING[b * 3 + 3], T_RING[b * 3 + 4],
                    T_RING[b * 3 + 5], c, T_RING[b * 3], T_RING[b * 3 + 1], T_RING[b * 3 + 2], c);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ what they leave

    /** Mist hanging where a ghost has flown: {@code path} its last places (x, y, z each, the newest first, eye-relative), {@code n} of them. */
    public static void mist(FireMesh.Sink sink, double[] path, int n, double size, double age, double alpha, int seed) {
        for (int k = 1; k < n; k++) {
            double f = k / (double) n;
            double drift = 0.12 * size * k;
            double a = seed + k * GOLDEN;
            PALE.flare(sink, path[k * 3] + Math.cos(a) * drift, path[k * 3 + 1] + 0.05 * k * size, path[k * 3 + 2] + Math.sin(a) * drift, size * (0.42 + 0.5 * f), 4.6 - 1.4 * f, 0.34 * alpha * (1.0 - f));
        }
        for (int k = 1; k + 2 < n; k += 2) {
            double sx = 0.2 * size * Math.sin(age * 0.4 + k);
            PALE.streak(sink, path[k * 3 + 6] + sx, path[k * 3 + 7] - size * 0.2, path[k * 3 + 8] - sx, path[k * 3] - sx, path[k * 3 + 1] - size * 0.16, path[k * 3 + 2] + sx, size * 0.05, 5.6,
                0.5 * alpha * (1.0 - k / (double) n));
        }
    }

    /**
     * Somebody a ghost has just gone through, their middle at (x, y, z), the ghost's way u: the chill rings out of them before and behind,
     * and what heart they had is drawn out after the ghost in blue threads.
     */
    public static void pass(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double age, int seed) {
        double u = age / PASS_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double fade = 1.0 - smooth((u - 0.4) / 0.6);
        double go = ease(u * 1.4);
        PALE.flare(sink, x, y, z, size * (0.9 + 0.5 * go), 6.4, 0.75 * (1.0 - smooth(u * 3.0)));
        PALE.front(sink, x + ux * size * 0.7 * go, y + uy * size * 0.7 * go, z + uz * size * 0.7 * go, ux, uy, uz, size * (0.3 + 0.85 * go), size * 0.3, 1.3, 0.85 * fade, age, seed);
        GLOOM.front(sink, x - ux * size * 0.3 * go, y - uy * size * 0.3 * go, z - uz * size * 0.3 * go, ux, uy, uz, size * (0.2 + 0.6 * go), size * 0.22, -0.8, 0.7 * fade, age, seed + 3);
        FireMesh.basis(ux, uy, uz, AXES);
        int n = count(9, 4);
        for (int k = 0; k < n; k++) {
            double a = k * GOLDEN + seed;
            double off = size * (0.18 + 0.3 * rnd(seed, k));
            double ox = (AXES[0] * Math.cos(a) + AXES[3] * Math.sin(a)) * off;
            double oy = (AXES[1] * Math.cos(a) + AXES[4] * Math.sin(a)) * off;
            double oz = (AXES[2] * Math.cos(a) + AXES[5] * Math.sin(a)) * off;
            double tip = size * (0.5 + 1.7 * rnd(seed, 20 + k)) * ease(u * 2.0);
            double root = tip * smooth((u - 0.15) / 0.6);
            GLOOM.streak(sink, x + ox + ux * root, y + oy + uy * root, z + oz + uz * root, x + ox * 0.6 + ux * tip, y + oy * 0.6 + uy * tip + size * 0.2 * u, z + oz * 0.6 + uz * tip, size * 0.06, 6.4,
                0.9 * fade);
        }
    }

    /** A small ghost going off at (x, y, z), about {@code size} across from its middle: a soft poof, and its own little ghost off to heaven. */
    public static void pop(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        double u = age / POP_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        PALE.flare(sink, x, y, z, size * (1.0 + 0.6 * ease(age / 3.0)), 7.4, 1.0 - smooth(age / 5.0));
        PALE.front(sink, x, y, z, 0.0, 1.0, 0.0, size * (0.3 + 1.25 * ease(age / 8.0)), size * 0.3, 0.5, 0.9 * (1.0 - smooth(age / 9.0)), age, seed);
        for (int k = 0; k < 4; k++) {
            double a = k * GOLDEN + seed;
            double out = size * 0.55 * hang(u);
            PALE.billow(sink, x + Math.cos(a) * out, y + size * (0.28 * (k % 2) - 0.05 + 0.35 * u), z + Math.sin(a) * out, size * (0.3 + 0.24 * ease(u * 2.0)), 3.6, 1.0 - smooth(u * 2.4),
                0.8 * (1.0 - smooth((u - 0.4) / 0.6)), clamp((u - 0.3) / 0.7), age, seed + k);
        }
        PALE.sparks(sink, x, y, z, 12, size * 1.7, 0.8, age, 13.0, size * 0.07, seed + 5);
        spirit(sink, x, y + size * 0.2, z, 0.0, 0.0, size * 0.34, size * 2.0, 0.0, u, age, seed);
    }

    /** One of the little ghosts a burst lets out: out along (dx, dz) and up, turning as it goes, fading away. */
    private static void spirit(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double size, double rise, double out, double u, double age, int seed) {
        double go = ease(u * 1.15);
        double turn = seed * 1.3 + age * 0.16;
        double swing = 0.3 * rise * 0.4 * Math.sin(age * 0.33 + seed);
        double px = x + dx * out * go - dz * swing;
        double pz = z + dz * out * go + dx * swing + (dx == 0.0 && dz == 0.0 ? swing : 0.0);
        double py = y + rise * (0.25 * go + 0.75 * u);
        double l = Math.max(1.0E-6, Math.sqrt(px * px + pz * pz));
        // (they look back at who looks at them)
        ghost(sink, px, py, pz, -px / l + 0.5 * Math.cos(turn), 0.0, -pz / l + 0.5 * Math.sin(turn), size * smooth(u * 6.0), MINI, 1.0, 0.0, age + seed * 9.0, 0.95 * (1.0 - smooth((u - 0.5) / 0.5)), seed);
    }

    /**
     * The Toku Hollow going off at (x, y, z), {@code size} across from its middle: a white flash, two wavefronts crossing, great soft smoke
     * that tears open, its grin left hanging in the middle of it for a moment, and a crowd of little ghosts let out every way.
     */
    public static void boom(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        double u = age / BOOM_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double el = Math.max(0.5, Math.sqrt(x * x + y * y + z * z));
        PALE.flare(sink, x, y, z, size * (1.1 + 0.7 * ease(age / 4.0)), 7.6, 1.0 - smooth(age / 7.0));
        PALE.front(sink, x, y, z, 0.0, 1.0, 0.0, size * (0.2 + 1.5 * ease(age / 13.0)), size * 0.3, 0.5, 0.95 * (1.0 - smooth(age / 15.0)), age, seed);
        PALE.front(sink, x, y, z, 0.62, 0.35, 0.7, size * (0.15 + 1.1 * ease(age / 10.0)), size * 0.2, 0.2, 0.7 * (1.0 - smooth(age / 11.0)), age, seed + 4);
        int puffs = count(9, 5);
        for (int k = 0; k < puffs; k++) {
            double b = Math.asin(1.5 * (k + 0.5) / puffs - 0.6);
            double a = k * GOLDEN + seed;
            double out = size * (0.5 + 0.2 * rnd(seed, k)) * hang(age / 26.0);
            double big = size * (0.27 + 0.16 * rnd(seed, 10 + k)) * (0.6 + 0.75 * ease(age / 12.0));
            PALE.billow(sink, x + Math.cos(a) * Math.cos(b) * out, y + Math.sin(b) * out + size * 0.22 * u, z + Math.sin(a) * Math.cos(b) * out, big, 2.4 + 1.2 * rnd(seed, 30 + k),
                1.0 - smooth(age / 9.0), 1.1 * (1.0 - smooth((u - 0.5) / 0.45)), clamp((u - 0.24) / 0.74), age * 0.8, seed + k);
        }
        // the grin
        double left = smooth(age / 4.0) * (1.0 - smooth((age - 13.0) / 9.0));
        if (left > 0.02 && el > size * 0.6) {
            frame(-x / el, -y / el, -z / el, 1.0);
            double far = size * 0.5 / el;
            face(sink, x - x * far, y - y * far + size * 0.05, z - z * far, size * (0.5 + 0.012 * age), TOKU, 0.0, age * 1.4 + 6.0, left, 0, 1.0);
        }
        PALE.sparks(sink, x, y, z, 26, size * 1.9, 0.8, age, 24.0, size * 0.035, seed + 9);
        int out = count(9, 5);
        for (int k = 0; k < out; k++) {
            double a = k * GOLDEN + seed * 0.7;
            double late = clamp((age - 1.5 - 0.4 * k) / (BOOM_LIFE - 6.0));
            if (late > 0.0) {
                spirit(sink, x, y - size * 0.1, z, Math.cos(a), Math.sin(a), size * (0.12 + 0.05 * rnd(seed, 50 + k)), size * (0.35 + 0.8 * rnd(seed, 60 + k)), size * (1.0 + 0.5 * rnd(seed, 70 + k)), late,
                    age, seed + k * 5);
            }
        }
    }

    /**
     * Despair over somebody (the top of their head at (x, y, z), {@code width} across, {@code height} tall), {@code age} ticks in, {@code left}
     * (0 to 1) of it left: a low blue cloud of their own that rains on them alone, dark strokes hanging behind it.
     */
    public static void gloom(FireMesh.Sink sink, double x, double y, double z, double width, double height, double age, double left) {
        double a = smooth(age / 8.0) * smooth(left * 7.0);
        double el = Math.sqrt(x * x + y * y + z * z);
        if (a < 0.02 || el > 70.0) {
            return;
        }
        double w = Math.max(0.5, Math.min(2.6, width));
        double over = y + 0.42 + w * 0.32;
        int puffs = el > 26.0 ? 2 : 4;
        for (int k = 0; k < puffs; k++) {
            double c = (k - (puffs - 1) * 0.5) / Math.max(1.0, puffs - 1.0);
            double bob = 0.03 * Math.sin(age * 0.13 + k * 1.9);
            GLOOM.billow(sink, x + c * w * 1.05, over + bob + w * (0.1 - 0.42 * c * c), z + 0.12 * w * Math.sin(k * 2.4), w * (0.42 - 0.18 * Math.abs(c)), 2.2, 0.06, 1.42 * a, 0.0, age * 0.7, 11 + k);
        }
        int drops = count(el > 26.0 ? 5 : 12, 4);
        for (int k = 0; k < drops; k++) {
            double way = k * GOLDEN;
            double rr = w * 0.62 * Math.sqrt((k + 0.5) / drops);
            double fall = (age * 0.085 + k * 0.618034) % 1.0;
            double px = x + Math.cos(way) * rr;
            double pz = z + Math.sin(way) * rr;
            double run = height + 0.35 + w * 0.2;
            double top = over - w * 0.15 - run * fall * fall;
            GLOOM.streak(sink, px, Math.min(over - w * 0.1, top + 0.34), pz, px, top, pz, 0.028, 6.0, 0.85 * a * (1.0 - smooth((fall - 0.8) / 0.2)));
        }
        if (el < 26.0) {
            for (int k = 0; k < 5; k++) {
                double way = k * TURN / 5.0 + 0.5;
                double px = x + Math.cos(way) * w * 0.72;
                double pz = z + Math.sin(way) * w * 0.72;
                double sway = 0.03 * Math.sin(age * 0.17 + k);
                GLOOM.streak(sink, px + sway, over - w * 0.1 - height * (0.42 + 0.1 * (k % 2)), pz, px, over + 0.06 - w * 0.1, pz, 0.05, 1.6, 0.8 * a);
            }
        }
        FireMesh.shell(sink, x, y - height * 0.45, z, height * 0.62, 0x22274C, 0.16 * a, 0.0);
    }

    // ------------------------------------------------------------------------------------------------------ the spirit and its body

    /** A spirit leaving its body, the body's middle at (x, y, z): light rises out of it in slow threads and a ring opens round it. */
    public static void leave(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        double u = age / LEAVE_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double fade = 1.0 - smooth((u - 0.45) / 0.55);
        PALE.flare(sink, x, y + 0.3, z, 1.5 + 0.8 * ease(u * 2.0), 6.6, 0.8 * (1.0 - smooth(u * 2.2)));
        PALE.front(sink, x, y + 0.9 * ease(u), z, 0.0, 1.0, 0.0, 0.3 + 1.5 * ease(u * 1.3), 0.4, -0.7, 0.85 * fade, age, seed);
        PALE.front(sink, x, y - 0.2 + 0.4 * u, z, 0.0, 1.0, 0.0, 0.2 + 1.0 * ease(u), 0.26, 0.6, 0.6 * fade, age, seed + 2);
        int n = count(12, 6);
        for (int k = 0; k < n; k++) {
            double t = clamp(u * 1.35 - 0.35 * rnd(seed, k));
            double a = k * GOLDEN;
            double r = 0.42 - 0.2 * t;
            double h = -0.7 + 1.1 * rnd(seed, 20 + k) + 2.1 * ease(t);
            PALE.streak(sink, x + Math.cos(a) * (r + 0.1), y + h - 0.7 * (1.0 - t), z + Math.sin(a) * (r + 0.1), x + Math.cos(a) * r, y + h, z + Math.sin(a) * r, 0.05, 6.4, Math.sin(Math.PI * t));
        }
    }

    /** A spirit back in its body at (x, y, z): light drawn in to it from every side, then a soft beat outward. */
    public static void home(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        double u = age / POP_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double in = clamp(age / 4.0);
        if (in < 1.0) {
            for (int k = 0; k < 10; k++) {
                double b = Math.asin(1.7 * (k + 0.5) / 10.0 - 0.85);
                double a = k * GOLDEN + seed;
                double r = 2.6 * (1.0 - in);
                double q = r + 0.9 * (1.0 - in);
                double dx = Math.cos(a) * Math.cos(b);
                double dy = Math.sin(b);
                double dz = Math.sin(a) * Math.cos(b);
                PALE.streak(sink, x + dx * q, y + dy * q, z + dz * q, x + dx * r, y + dy * r, z + dz * r, 0.07, 6.6, 0.95);
            }
        }
        double t = clamp((age - 2.5) / (POP_LIFE - 2.5));
        PALE.flare(sink, x, y, z, 0.6 + 1.5 * ease(t * 2.0), 7.0, smooth(age / 3.0) * (1.0 - smooth(t * 1.8)));
        PALE.front(sink, x, y, z, 0.0, 1.0, 0.0, 0.3 + 1.5 * ease(t * 1.4), 0.36, 0.5, 0.85 * smooth(age / 3.0) * (1.0 - smooth(t * 1.3)), age, seed);
        PALE.sparks(sink, x, y, z, 10, 1.7, 0.8, Math.max(0.0, age - 2.5), 14.0, 0.07, seed);
    }

    /**
     * The thread between a spirit and its body, from the body's chest (ax, ay, az) to the spirit's back (bx, by, bz), eye-relative: thin,
     * slack, light running along it toward the spirit; it shows most near its two ends.
     */
    public static void cord(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double age, double alpha, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double long1 = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (alpha < 0.02 || long1 < 0.3) {
            return;
        }
        int n = long1 > 24.0 ? 26 : 18;
        double slack = Math.min(1.3, long1 * 0.09);
        double px = 0.0;
        double py = 0.0;
        double pz = 0.0;
        double pw = 0.0;
        double sx = 0.0;
        double sy = 0.0;
        double sz = 0.0;
        int pc = 0;
        int pe = 0;
        for (int j = 0; j <= n; j++) {
            double f = j / (double) n;
            double belly = Math.sin(Math.PI * f);
            double x = ax + dx * f + 0.12 * belly * Math.sin(f * 11.0 - age * 0.13 + seed);
            double y = ay + dy * f - slack * belly * (0.8 + 0.2 * Math.sin(age * 0.07)) + 0.08 * belly * Math.sin(f * 7.0 + age * 0.11);
            double z = az + dz * f + 0.12 * belly * Math.cos(f * 9.0 - age * 0.1 + seed);
            double el = Math.max(0.05, Math.sqrt(x * x + y * y + z * z));
            double run = Math.pow(0.5 + 0.5 * Math.cos(f * long1 * 1.1 - age * 0.45), 8.0);
            double here = alpha * (0.3 + 0.45 * (1.0 - belly) + 0.5 * run) * smooth((el - 0.6) / 1.2);
            double w = Math.max(0.018 + 0.02 * run, el * 0.0016);
            // square to the thread and to the sight
            double cx = dy * z - dz * y;
            double cy = dz * x - dx * z;
            double cz = dx * y - dy * x;
            double cl = Math.max(1.0E-6, Math.sqrt(cx * cx + cy * cy + cz * cz));
            cx /= cl;
            cy /= cl;
            cz /= cl;
            int c = PALE.light(6.0 + 2.0 * run, Math.min(1.0, here * 1.3));
            int e = PALE.light(4.6, 0.0);
            if (j > 0) {
                double hw = w * 2.6;
                FireMesh.quad(sink, px, py, pz, pc, x, y, z, c, x + cx * hw, y + cy * hw, z + cz * hw, e, px + sx * pw, py + sy * pw, pz + sz * pw, pe);
                FireMesh.quad(sink, px, py, pz, pc, x, y, z, c, x - cx * hw, y - cy * hw, z - cz * hw, e, px - sx * pw, py - sy * pw, pz - sz * pw, pe);
                pw = hw;
            } else {
                pw = w * 2.6;
            }
            px = x;
            py = y;
            pz = z;
            sx = cx;
            sy = cy;
            sz = cz;
            pc = c;
            pe = e;
        }
    }

    // ------------------------------------------------------------------------------------------------------ where they go

    /** How long a Mini Hollow takes to fly from its user to whom it clings (ticks). */
    public static final double MINI_FLY = 10.0;

    /**
     * Where Mini Hollow {@code seed} clings round a body {@code width} across and {@code height} tall, {@code age} ticks old: into
     * {@code out} its head's place from the body's feet (x, y, z) and the way it faces (in toward the body), bobbing as it holds on.
     */
    public static void cling(int seed, double age, double width, double height, double[] out) {
        double a = seed * GOLDEN + 0.25 * Math.sin(age * 0.07 + seed);
        double r = width * 0.5 + 0.3;
        double up = height * (0.42 + 0.4 * ((seed * 0.618034) % 1.0)) + 0.07 * Math.sin(age * 0.2 + seed * 1.3);
        out[0] = Math.cos(a) * r;
        out[1] = up;
        out[2] = Math.sin(a) * r;
        // (turned a little outward again, so that its face is seen)
        double b = a + Math.PI * (seed % 2 == 0 ? 0.4 : -0.4);
        out[3] = Math.cos(b);
        out[4] = 0.1;
        out[5] = Math.sin(b);
    }

    /**
     * A Negative Hollow's next step: {@code step} (its way, blocks a tick) turned at most {@code most} radians toward the middle of whom it is
     * after, {@code d} away; the same on the server and on every client, so that all of them see it go through the same people.
     */
    public static void turn(double[] step, double dx, double dy, double dz, double most) {
        double speed = Math.sqrt(step[0] * step[0] + step[1] * step[1] + step[2] * step[2]);
        double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (speed < 1.0E-6 || far < 0.7) {
            return;
        }
        double ux = step[0] / speed;
        double uy = step[1] / speed;
        double uz = step[2] / speed;
        double dot = (ux * dx + uy * dy + uz * dz) / far;
        if (dot <= 0.0) {
            return; // (gone through, or missed: it does not come about)
        }
        double sx = dx / far - ux * dot;
        double sy = dy / far - uy * dot;
        double sz = dz / far - uz * dot;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (sl < 1.0E-6) {
            return;
        }
        double by = Math.min(most, Math.atan2(sl, dot));
        double c = Math.cos(by);
        double s = Math.sin(by) / sl;
        step[0] = (ux * c + sx * s) * speed;
        step[1] = (uy * c + sy * s) * speed;
        step[2] = (uz * c + sz * s) * speed;
    }

    /** Ghost Network: how many ghosts keep watch, how big their heads are. */
    public static final int WATCHERS = 6;
    public static final double WATCHER_SIZE = 0.6;

    /**
     * Where Ghost Network's watcher {@code k} floats round its user {@code age} ticks in: into {@code out} its head's place from the user's
     * feet (x, y, z) and the way it faces (outward: it keeps watch). They spread out over the first 16 ticks and circle slowly.
     */
    public static void watch(int k, double age, double[] out) {
        double spread = smooth(age / 16.0);
        double a = k * TURN / WATCHERS + age * 0.022;
        double r = (0.6 + 2.2 * spread) * (1.0 + 0.16 * Math.sin(age * 0.05 + k * 1.3));
        out[0] = Math.cos(a) * r;
        out[1] = 1.2 + 0.6 * spread + 0.3 * Math.sin(age * 0.1 + k);
        out[2] = Math.sin(a) * r;
        out[3] = Math.cos(a);
        out[4] = 0.0;
        out[5] = Math.sin(a);
    }

    /** The Ghost Network's first look: a soft ring of light running out from its user's middle at (x, y, z) to {@code reach} blocks. */
    public static void sense(FireMesh.Sink sink, double x, double y, double z, double reach, double age, int seed) {
        double u = age / SENSE_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double r = reach * u;
        PALE.front(sink, x, y, z, 0.0, 1.0, 0.0, 0.8 + r, 0.7 + 1.6 * u, 0.5, 0.7 * (1.0 - smooth((u - 0.3) / 0.7)), age, seed);
        PALE.flare(sink, x, y, z, 1.6 + 1.6 * ease(u * 3.0), 6.6, 0.7 * (1.0 - smooth(u * 3.0)));
    }
}
