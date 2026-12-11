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
package com.hexhaki.piece.itsumade;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.mochi.MochiArt;

/**
 * After 4.8.2 (the owner: "change the mane and the flames"; asked, they chose "Remake mane and flames": their model kept as it is):
 * the Itsumade's fire remade, drawn as the house draws fire (banded 3D tubes, as the phoenix's tongues: phoenix/PhoenixFire), over the
 * owner's own flame pieces' places (ItsuForm.Shape.archBones, .flameBones: the file's pieces themselves are no longer drawn).
 *
 * <ul>
 * <li>The arch (the owner's target: "a single clean continuous ring of BLACK flames (black smoke with a dark outline, wavy tongues and
 * swirls, a faint dark purple-red glow at its edges) from behind the head on the left, up over the head and down the right side to
 * the wing: never broken"): one smooth band through the arch's bones as they are posed, never broken, its smoke rolling along it,
 * tongues of black flame licking off its outer edge and a few off its inner, some curling over at their tips; black at the heart, a
 * dark purple-red glow at its rims.</li>
 * <li>The fire (the collar round the neck's base, the flicks along the tail's back, the fire at its tip): tongues of orange fire where
 * the owner's flames were, as long as theirs and leaning the way theirs leaned, licking, curling, streaming back in the wind of the
 * flight, each one's life its own (born, grown, let go, gone, born again).</li>
 * </ul>
 * Pure (eye-relative points in, quads out): the game (client/itsumade/ItsuFx) and tools/preview/ItsuPreview draw the same.
 */
public final class ItsuFlames {
    private ItsuFlames() {
    }

    /** The black flames, heart (facing the eye) to rim: black smoke, its rims a faint dark purple-red glow. */
    public static final int[] BLACK_TUBE = {0x020103, 0x030204, 0x070309, 0x16071A, 0x3E1230};
    /** The orange fire, heart to rim: white-hot, yellow, orange, red. */
    public static final int[] FIRE_TUBE = {0xFFF4D2, 0xFFD45C, 0xFF9C26, 0xEE5E16, 0xB02C0C};
    /** The fire's hottest tongues (its tip's heart): whiter. */
    public static final int[] HOT_TUBE = {0xFFFFF4, 0xFFF0A8, 0xFFC94A, 0xFF8A1E, 0xD24A10};

    /**
     * The arch's band: its radius (blocks a block of the creature's scale), and its tongues: how many, how long. 4.8.4 (the owner: "a
     * nice ring ... it's too fucking big"): a slimmer band (was 0.4) and shorter tongues (was 1.3), the ring now close round the head
     * (ItsuForm.ring).
     */
    public static final double BAND = 0.26;
    public static final int ARCH_TONGUES = 40;
    public static final double ARCH_TONGUE = 0.7;
    /** How much longer and fatter the orange tongues are than the owner's flame pieces they stand for; a second tongue at each. */
    public static final double FIRE_SCALE = 1.35;
    /** A tongue's life (ticks) and how much of it varies. */
    public static final double LIFE = 16.0;
    static final int SAMPLES = 33;

    private static final double[] CURVE = new double[SAMPLES * 3];
    private static final double[] OUT = new double[SAMPLES * 3];
    /** A tongue's sideways axes (render thread only: no allocation a tongue a frame). */
    private static final double[] BASIS = new double[6];

    /**
     * The arch through {@code count} points (eye-relative, x y z each, in order from one end over the top to the other), at the
     * creature's {@code scale} (blocks a model unit), {@code grown} of it there (0 to 1: it grows out from its top as the change gives
     * it), {@code ticks} the clock.
     */
    public static void arch(FireMesh.Sink sink, double[] points, int count, double scale, double grown, double ticks, int seed) {
        arch(sink, points, count, scale, grown, ticks, seed, 0.12);
    }

    /**
     * The same, its ends drawn on {@code beyond} of its length past its first and last points (0: ending on them; 5.8.5: the eater's
     * ribbon, itsumade/ItsuSash, whose long strands a share past their ends would carry far off).
     */
    public static void arch(FireMesh.Sink sink, double[] points, int count, double scale, double grown, double ticks, int seed, double beyond) {
        if (count < 3 || grown <= 0.01) {
            return;
        }
        // the curve: smooth through the points (Catmull-Rom), its ends drawn on a little past the last points
        double cx = 0;
        double cy = 0;
        double cz = 0;
        for (int i = 0; i < count; i++) {
            cx += points[i * 3] / count;
            cy += points[i * 3 + 1] / count;
            cz += points[i * 3 + 2] / count;
        }
        for (int k = 0; k < SAMPLES; k++) {
            double u = -beyond + (1.0 + 2.0 * beyond) * k / (SAMPLES - 1.0);
            catmull(points, count, u, CURVE, k);
        }
        // the outward way at each sample (from the arch's middle, square to the curve)
        for (int k = 0; k < SAMPLES; k++) {
            int a = Math.max(0, k - 1);
            int b = Math.min(SAMPLES - 1, k + 1);
            double tx = CURVE[b * 3] - CURVE[a * 3];
            double ty = CURVE[b * 3 + 1] - CURVE[a * 3 + 1];
            double tz = CURVE[b * 3 + 2] - CURVE[a * 3 + 2];
            double tl = Math.max(1.0E-9, Math.sqrt(tx * tx + ty * ty + tz * tz));
            tx /= tl;
            ty /= tl;
            tz /= tl;
            double ox = CURVE[k * 3] - cx;
            double oy = CURVE[k * 3 + 1] - cy + 0.6 * scale;
            double oz = CURVE[k * 3 + 2] - cz;
            double d = ox * tx + oy * ty + oz * tz;
            ox -= d * tx;
            oy -= d * ty;
            oz -= d * tz;
            double ol = Math.max(1.0E-9, Math.sqrt(ox * ox + oy * oy + oz * oz));
            OUT[k * 3] = ox / ol;
            OUT[k * 3 + 1] = oy / ol;
            OUT[k * 3 + 2] = oz / ol;
        }
        // grown out from its top: the samples nearer the top than the grown share drawn
        double half = (SAMPLES - 1) / 2.0;
        double reach = half * Math.min(1.0, grown) + 0.5;
        // the band: smoke rolling along it (its radius swelling and thinning in waves running along it), tapering at its ends
        MochiArt.tubeBegin();
        for (int k = 0; k < SAMPLES; k++) {
            double fromTop = Math.abs(k - half);
            if (fromTop > reach) {
                continue;
            }
            double s = k / (SAMPLES - 1.0);
            double end = Math.min(1.0, Math.min(s, 1.0 - s) / 0.14);
            double roll = 1.0 + 0.22 * Math.sin(s * 23.0 - ticks * 0.21 + seed) + 0.12 * Math.sin(s * 41.0 + ticks * 0.13);
            double r = BAND * scale * Math.sqrt(Math.max(0.0, end)) * roll;
            double wob = 0.08 * scale * Math.sin(s * 17.0 - ticks * 0.17);
            MochiArt.tubePoint(CURVE[k * 3] + OUT[k * 3] * wob, CURVE[k * 3 + 1] + OUT[k * 3 + 1] * wob, CURVE[k * 3 + 2] + OUT[k * 3 + 2] * wob,
                Math.max(0.01, r));
        }
        MochiArt.tube(sink, 8, BLACK_TUBE, 0.0, 0.0);
        // its tongues: off the outer edge (most), a few off the inner; each its own life, some curling over at the tip
        for (int i = 0; i < ARCH_TONGUES; i++) {
            boolean inner = i % 4 == 3;
            double at = (i + 0.5 * FireMesh.rand(seed, i)) / ARCH_TONGUES;
            double kf = 0.04 + 0.92 * at;
            int k = (int) Math.round(kf * (SAMPLES - 1));
            if (Math.abs(k - half) > reach - 1.0) {
                continue;
            }
            double life = LIFE + 8.0 * FireMesh.rand(seed, i + 40);
            double phase = life * FireMesh.rand(seed, i + 80);
            double age = (ticks + phase) % life;
            int born = (int) Math.floor((ticks + phase) / life);
            double out = inner ? -1.0 : 1.0;
            double ox = OUT[k * 3] * out;
            double oy = OUT[k * 3 + 1] * out;
            double oz = OUT[k * 3 + 2] * out;
            double rootR = BAND * scale * 0.8;
            double x = CURVE[k * 3] + ox * rootR;
            double y = CURVE[k * 3 + 1] + oy * rootR;
            double z = CURVE[k * 3 + 2] + oz * rootR;
            // licking out and up, leaning along the band one way and the next the other (the smoke swirling)
            int ka = Math.max(0, k - 1);
            int kb = Math.min(SAMPLES - 1, k + 1);
            double tx = CURVE[kb * 3] - CURVE[ka * 3];
            double ty = CURVE[kb * 3 + 1] - CURVE[ka * 3 + 1];
            double tz = CURVE[kb * 3 + 2] - CURVE[ka * 3 + 2];
            double tl = Math.max(1.0E-9, Math.sqrt(tx * tx + ty * ty + tz * tz));
            double lean = (i % 2 == 0 ? 0.45 : -0.45) * (0.6 + 0.8 * FireMesh.rand(seed, i + 200));
            double wx = ox * 0.75 + tx / tl * lean;
            double wy = oy * 0.75 + 0.45 + ty / tl * lean;
            double wz = oz * 0.75 + tz / tl * lean;
            double size = ARCH_TONGUE * scale * (inner ? 0.45 : 0.6 + 0.6 * FireMesh.rand(seed + born, i + 120));
            double curl = FireMesh.rand(seed + born, i + 160) < 0.45 ? 1.0 : 0.0;
            tongue(sink, x, y, z, wx, wy, wz, age, life, size, 0.36, curl, BLACK_TUBE, seed * 31 + i * 7 + born * 13, 1.6);
        }
    }

    /**
     * Tongues of orange fire at {@code count} roots (eye-relative x y z each), each leaning along its own way {@code ways} (unit), as
     * long as {@code sizes} (blocks), {@code grown} of them there, streaming back in the wind (blocks a tick, eye-relative: the body's
     * own going reversed); {@code hot} those drawn white-hot (the tail's tip; else one in eight).
     */
    public static void fire(FireMesh.Sink sink, double[] roots, double[] ways, double[] sizes, boolean[] hot, int count, double grown,
                            double wx, double wy, double wz, double ticks, int seed) {
        if (grown <= 0.01) {
            return;
        }
        for (int j = 0; j < count * 2; j++) {
            int i = j % count;
            boolean second = j >= count;
            int id = j * 7 + 1;
            double life = LIFE * 0.8 + 7.0 * FireMesh.rand(seed, id);
            double phase = life * FireMesh.rand(seed, id + 300);
            double age = (ticks + phase) % life;
            int born = (int) Math.floor((ticks + phase) / life);
            // its way: the owner's flame's lean, rising, blown back by the wind; the second a little apart
            double spread = second ? 0.35 : 0.0;
            double ux = ways[i * 3] + wx * 2.2 + spread * (FireMesh.rand(seed + born, id + 40) - 0.5);
            double uy = ways[i * 3 + 1] + 0.45 + wy * 2.2;
            double uz = ways[i * 3 + 2] + wz * 2.2 + spread * (FireMesh.rand(seed + born, id + 60) - 0.5);
            double size = sizes[i] * FIRE_SCALE * grown * (second ? 0.6 : 0.8 + 0.4 * FireMesh.rand(seed + born, id + 500));
            double curl = FireMesh.rand(seed + born, id + 700) < 0.3 ? 1.0 : 0.0;
            int[] bands = hot[i] || FireMesh.rand(seed + born, id + 900) < 0.12 ? HOT_TUBE : FIRE_TUBE;
            tongue(sink, roots[i * 3], roots[i * 3 + 1], roots[i * 3 + 2], ux, uy, uz, age, life, size, 0.28, curl, bands,
                seed * 17 + id * 5 + born * 11, 1.0);
        }
    }

    /**
     * One tongue at (x, y, z) leaning along (wx, wy, wz), {@code age} of its {@code life} ticks in: grown out, a wave running up it, let
     * go of its root past the middle of its life and lifted away thinning; {@code fat} its thickness at the root (of its length);
     * {@code curl} 1 to roll its tip over into a swirl; {@code waves} how far it snakes (1 the fire's, more the smoke's).
     */
    static void tongue(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, double life, double size,
                       double fat, double curl, int[] bands, int seed, double waves) {
        double f = age / life;
        double grow = Math.min(1.0, f * 2.4);
        double go = Math.max(0.0, (f - 0.55) / 0.45);
        double len = size * (0.4 + 0.6 * grow) * (1.0 - 0.35 * go);
        double thick = size * fat * (1.0 - go * go);
        if (thick < 0.01 || len < 0.05) {
            return;
        }
        double ul = Math.max(1.0E-9, Math.sqrt(wx * wx + wy * wy + wz * wz));
        double ux = wx / ul;
        double uy = wy / ul;
        double uz = wz / ul;
        // two sideways axes square to its way, for its wave and its curl
        double[] b = BASIS;
        FireMesh.basis(ux, uy, uz, b);
        double phase = FireMesh.rand(seed, 3) * 6.283;
        double lift = size * 0.5 * go * go;
        double bx = x + ux * lift;
        double by = y + uy * lift;
        double bz = z + uz * lift;
        MochiArt.tubeBegin();
        int n = 9;
        for (int k = 0; k <= n; k++) {
            double t = k / (double) n;
            double wave = Math.sin(t * 4.0 - age * 0.85 + phase) * t * size * 0.26 * waves;
            double wave2 = Math.cos(t * 3.0 - age * 0.65 + phase) * t * size * 0.14 * waves;
            // the curl: its last third rolled over, round toward its first sideways axis
            double c = curl * Math.max(0.0, (t - 0.55) / 0.45);
            double roll = c * c * 2.2;
            double along = len * t;
            double back = c * c * len * 0.22;
            double px = bx + ux * (along - back * Math.sin(roll)) + b[0] * (wave + len * 0.25 * (1.0 - Math.cos(roll))) + b[3] * wave2;
            double py = by + uy * (along - back * Math.sin(roll)) + b[1] * (wave + len * 0.25 * (1.0 - Math.cos(roll))) + b[4] * wave2;
            double pz = bz + uz * (along - back * Math.sin(roll)) + b[2] * (wave + len * 0.25 * (1.0 - Math.cos(roll))) + b[5] * wave2;
            double r = thick * Math.pow(1.0 - t, 1.25) * (0.7 + 0.3 * Math.sin(Math.PI * Math.min(1.0, t * 2.5)));
            MochiArt.tubePoint(px, py, pz, Math.max(0.006, r));
        }
        MochiArt.tube(sink, 6, bands, 0.0, 0.0);
    }

    /** The Catmull-Rom point {@code u} (0 the first point, 1 the last; beyond them carried on straight) into {@code out} at {@code k}. */
    static void catmull(double[] p, int n, double u, double[] out, int k) {
        double f = u * (n - 1);
        int i = (int) Math.floor(f);
        i = Math.max(0, Math.min(n - 2, i));
        double t = f - i;
        for (int c = 0; c < 3; c++) {
            double p1 = p[i * 3 + c];
            double p2 = p[(i + 1) * 3 + c];
            double p0 = i > 0 ? p[(i - 1) * 3 + c] : 2 * p1 - p2;
            double p3 = i + 2 < n ? p[(i + 2) * 3 + c] : 2 * p2 - p1;
            out[k * 3 + c] = 0.5 * ((2 * p1) + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t + (-p0 + 3 * p1 - 3 * p2 + p3) * t * t * t);
        }
    }
}
