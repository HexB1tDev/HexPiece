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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * A whirlpool drawn (pure; client/fleet/WhirlpoolRenderer draws it, tools/preview/WhirlPreview renders it off-game), made as the
 * fruits' effects are: 3D geometry in flat colours, every quad its own. Its parts:
 * <ul>
 *   <li>the basin: the sea's face falling away from a raised, churning ridge into the eye, deep blue darkening to near black,
 *       white water pouring over the eye's lip, streaked with the flow (noise drawn out round it, the inner rings turning faster
 *       than the outer) and with the foam of its arms; past the ridge it slopes down under the sea's own surface, so the sea covers
 *       its edge;</li>
 *   <li>the foam arms: {@link #ARMS} crests standing up off the basin, wound in a spiral and turning with it, broken into runs of
 *       foam, their flanks the basin's own colour so they rise out of it;</li>
 *   <li>the flecks: foam carried round and in, each spiralling toward the eye and gone, others coming in from the rim.</li>
 * </ul>
 * Every quad is opaque. The game draws the sea after its entities and tests it against their depth, so a see-through quad over the
 * sea would show the sea floor through it; opaque, the whirlpool hides the water under it and the water covers what of it dips
 * below its surface. Coordinates are the eye's own: its middle is at (ox, oy, oz) from the eye, oy at the sea's surface.
 */
public final class WhirlArt {
    /** Rings of the basin (the outer {@link #OUTER} of them over its ridge and edge), its segments, the rings across its eye. */
    static final int RINGS = 34;
    static final int OUTER = 12;
    static final int SEGMENTS = 72;
    static final int EYE_RINGS = 4;
    /** How high its ridge of churned water stands over the sea at full strength (blocks), where it stands (of its reach), how wide. */
    public static final double RIDGE = 1.1;
    static final double RIDGE_AT = 0.88;
    static final double RIDGE_WIDTH = 0.08;
    /** How far its face lies over the sea's surface at the eye, how far it slopes up from there to the ridge, how far under the sea its edge goes. */
    static final double LIFT = 0.12;
    static final double SLOPE = 0.45;
    static final double UNDER = 0.35;
    /** Its foam arms, how tightly they wind (radians per e-fold in toward the eye), how fast its face turns (radians a tick at the rim). */
    public static final int ARMS = 5;
    static final double TWIST = 1.6;
    static final double TURN_RATE = 0.012;
    /** Steps along each arm, how high an arm's crest stands at the rim (blocks). */
    static final int ARM_STEPS = 48;
    static final double CREST = 0.32;
    /** Foam flecks carried round. */
    static final int FLECKS = 56;

    /** The sea's colours from its rim to the bottom of its funnel, and its foam's. */
    static final int RIM_SEA = 0x5C9DB3;
    static final int MID_SEA = 0x2A5F83;
    static final int DEEP_SEA = 0x123553;
    static final int EYE_SEA = 0x050E1A;
    static final int PIT = 0x010408;
    static final int FOAM = 0xDDEFF4;

    private WhirlArt() {
    }

    /**
     * The height of its face (blocks over the sea's surface) {@code u} of its reach out from its middle, at {@code strength}, its ridge
     * churned by {@code chop} (1 for its mean): rising from the eye to a ridge of churned water by its rim, then falling away under the
     * sea; a whirlpool still forming or fading lies under the sea's surface, coming up out of it.
     */
    public static double height(double u, double strength, double chop) {
        double ridge = RIDGE * strength * chop * Math.exp(-Math.pow((u - RIDGE_AT) / RIDGE_WIDTH, 2.0));
        double slope = SLOPE * strength * smooth(Math.min(1.0, u / RIDGE_AT)) * (u > RIDGE_AT ? Math.max(0.0, 1.0 - (u - RIDGE_AT) / 0.1) : 1.0);
        double face = LIFT + Math.max(ridge, slope + ridge * 0.6);
        double edge = smooth((u - 0.93) / 0.07);
        double sunk = (1.0 - smooth(strength / 0.35)) * (LIFT + RIDGE + UNDER);
        return face * (1.0 - edge) - UNDER * edge - sunk;
    }

    /** The ways out to the basin's segments, and the turn its ridge's churn has made ({@link #draw} sets it for the whole drawing). */
    private static final double[] COS = new double[SEGMENTS + 1];
    private static final double[] SIN = new double[SEGMENTS + 1];
    private static double churnCos = 1.0;
    private static double churnSin;
    /** The basin's face at the point asked last ({@link #face}): its height over the sea's surface and its colour. */
    private static double faceY;
    private static int faceC;

    static {
        for (int j = 0; j <= SEGMENTS; j++) {
            COS[j] = Math.cos(j * Math.PI * 2.0 / SEGMENTS);
            SIN[j] = Math.sin(j * Math.PI * 2.0 / SEGMENTS);
        }
    }

    /** How churned its ridge is toward ({@code cos}, {@code sin}), {@code t} ticks old (about 0.7 to 1.3). */
    static double chop(double cos, double sin, double t, int seed) {
        double x = cos * churnCos + sin * churnSin;
        double z = sin * churnCos - cos * churnSin;
        return 0.7 + 0.6 * smooth((FireMesh.noise(x * 3.2, z * 3.2, t * 0.035, seed + 11) + 0.55) / 1.1);
    }

    /** How far round its face has turned {@code u} of its reach out at {@code t} ticks (radians, inner rings faster). */
    static double turned(double u, double t, int turn) {
        return turn * t * TURN_RATE * Math.pow(1.0 / Math.max(0.15, u), 0.7);
    }

    /** The whole whirlpool at {@code strength} (WhirlRules.strength), {@code t} ticks old, turning {@code turn}, at {@code light} (0 to 1). */
    public static void draw(FireMesh.Sink out, double ox, double oy, double oz, double strength, double t, int turn, int seed, double light) {
        if (strength <= 0.01) {
            return;
        }
        FireMesh.Sink sink = light >= 0.999 ? out : dim(out, light);
        double reach = WhirlRules.RADIUS * (0.35 + 0.65 * strength);
        double eye = WhirlRules.EYE * strength / reach;
        double churn = turn * t * TURN_RATE * 1.15;
        churnCos = Math.cos(churn);
        churnSin = Math.sin(churn);
        basin(sink, ox, oy, oz, reach, eye, strength, t, turn, seed);
        arms(sink, ox, oy, oz, reach, eye, strength, t, turn, seed);
        flecks(sink, ox, oy, oz, reach, eye, strength, t, turn, seed);
    }

    /** The ring {@code k} of the basin's radius (of its reach): close together over its ridge and edge, then closing in on the eye. */
    static double ring(int k, double eye) {
        if (k <= OUTER) {
            return 1.0 - 0.2 * k / OUTER;
        }
        double s = (k - OUTER) / (double) (RINGS - OUTER);
        return eye + (0.8 - eye) * Math.pow(1.0 - s, 1.35);
    }

    private static void basin(FireMesh.Sink sink, double ox, double oy, double oz, double reach, double eye, double strength, double t, int turn,
                      int seed) {
        int n = RINGS + 1 + EYE_RINGS;
        double[] us = new double[n];
        for (int k = 0; k <= RINGS; k++) {
            us[k] = ring(k, eye);
        }
        for (int k = 1; k <= EYE_RINGS; k++) {
            us[RINGS + k] = eye * (1.0 - k / (double) EYE_RINGS);
        }
        double[] chops = new double[SEGMENTS + 1];
        for (int j = 0; j <= SEGMENTS; j++) {
            chops[j] = chop(COS[j], SIN[j], t, seed);
        }
        double[] px = new double[(SEGMENTS + 1) * 2];
        double[] py = new double[(SEGMENTS + 1) * 2];
        double[] pz = new double[(SEGMENTS + 1) * 2];
        int[] pc = new int[(SEGMENTS + 1) * 2];
        for (int k = 0; k < n; k++) {
            int row = (k & 1) * (SEGMENTS + 1);
            double u = us[k];
            double r = u * reach;
            ring(u, eye, t, turn);
            for (int j = 0; j <= SEGMENTS; j++) {
                px[row + j] = ox + COS[j] * r;
                py[row + j] = oy + height(u, strength, chops[j]);
                pz[row + j] = oz + SIN[j] * r;
                pc[row + j] = shade(u, eye, COS[j], SIN[j], strength, t, seed, chops[j]);
            }
            if (k == 0) {
                continue;
            }
            int prev = ((k - 1) & 1) * (SEGMENTS + 1);
            for (int j = 0; j < SEGMENTS; j++) {
                FireMesh.quad(sink, px[prev + j], py[prev + j], pz[prev + j], pc[prev + j], px[prev + j + 1], py[prev + j + 1], pz[prev + j + 1],
                    pc[prev + j + 1], px[row + j + 1], py[row + j + 1], pz[row + j + 1], pc[row + j + 1], px[row + j], py[row + j],
                    pz[row + j], pc[row + j]);
            }
        }
    }

    /** Where its foam arms stand {@code u} out at {@code t}: the angle of the first. */
    static double armPhase(double u, double t, int turn) {
        return turn * (t * TURN_RATE * 1.6 + TWIST * Math.log(1.0 / Math.max(0.05, u)));
    }

    /** What a whole ring of the basin shares ({@link #ring}): the sea's colour there, how far its flow and its arms have turned, its foams. */
    private static int ringSea;
    private static double flowCos;
    private static double flowSin;
    private static double armCos;
    private static double armSin;
    private static double armFoam;
    private static double crestFoam;
    private static double rimFoam;
    private static double lipFoam;

    /** Sets what the ring {@code u} out shares, for {@link #shade}. */
    private static void ring(double u, double eye, double t, int turn) {
        if (u > 0.85) {
            ringSea = FireMesh.mix(MID_SEA, RIM_SEA, (u - 0.85) / 0.15);
        } else if (u > 0.55) {
            ringSea = FireMesh.mix(DEEP_SEA, MID_SEA, (u - 0.55) / 0.3);
        } else if (u > eye) {
            ringSea = FireMesh.mix(EYE_SEA, DEEP_SEA, (u - eye) / Math.max(1.0E-6, 0.55 - eye));
        } else {
            ringSea = FireMesh.mix(PIT, EYE_SEA, u / Math.max(1.0E-6, eye));
        }
        double spin = turned(u, t, turn);
        flowCos = Math.cos(spin);
        flowSin = Math.sin(spin);
        double arm = armPhase(u, t, turn);
        armCos = Math.cos(arm);
        armSin = Math.sin(arm);
        armFoam = smooth((0.9 - u) / 0.1) * smooth((u - eye - 0.03) / 0.12);
        crestFoam = 0.4 * smooth((u - 0.4) / 0.3);
        double rim = (u - RIDGE_AT) / RIDGE_WIDTH;
        rimFoam = Math.exp(-rim * rim);
        double lip = (u - eye - 0.035) / 0.025;
        lipFoam = Math.exp(-lip * lip);
    }

    /** The basin's colour {@code u} out toward ({@code cos}, {@code sin}) (opaque), its ridge churned by {@code chop}; its ring is set. */
    private static int shade(double u, double eye, double cos, double sin, double strength, double t, int seed, double chop) {
        // the flow: noise drawn out round it, turning with its ring
        double fx = cos * flowCos + sin * flowSin;
        double fz = sin * flowCos - cos * flowSin;
        double flow = FireMesh.noise(fx * 2.2, fz * 2.2, u * 16.0 - t * 0.01, seed);
        // its arms' foam on its face: the cosine of ARMS (five) times the angle from the first
        double foam = 0.0;
        if (armFoam > 0.0) {
            double c1 = cos * armCos + sin * armSin;
            double c2 = c1 * c1;
            foam = smooth((c1 * (c2 * (16.0 * c2 - 20.0) + 5.0) - 0.72) / 0.26) * armFoam;
        }
        int c = FireMesh.mix(ringSea, flow > 0 ? RIM_SEA : PIT, Math.abs(flow) * 0.35);
        c = FireMesh.mix(c, FOAM, foam * 0.55 + Math.max(0.0, flow - 0.45) * crestFoam);
        // its ridge's churned water whiter where it stands highest, and the white water pouring over the eye's lip
        c = FireMesh.mix(c, FOAM, rimFoam * (0.25 + 0.45 * smooth((chop - 0.8) / 0.4)) * (0.6 + 0.4 * flow));
        if (lipFoam > 1.0E-3) {
            c = FireMesh.mix(c, FOAM, lipFoam * 0.75 * smooth((FireMesh.noise(fx * 4.0, fz * 4.0, t * 0.03, seed + 5) + 0.2) / 0.5));
        }
        // still forming or fading: the sea's own colour
        c = FireMesh.mix(RIM_SEA, c, smooth(strength / 0.5));
        return 0xFF000000 | c;
    }

    /** The basin's face at the point ({@code x}, {@code z}) from its middle, into {@link #faceY} and {@link #faceC}. */
    private static void face(double x, double z, double reach, double eye, double strength, double t, int turn, int seed) {
        double r = Math.sqrt(x * x + z * z);
        double u = r / reach;
        double cos = r > 1.0E-9 ? x / r : 1.0;
        double sin = r > 1.0E-9 ? z / r : 0.0;
        double chop = chop(cos, sin, t, seed);
        ring(u, eye, t, turn);
        faceY = height(u, strength, chop);
        faceC = shade(u, eye, cos, sin, strength, t, seed, chop);
    }

    private static void arms(FireMesh.Sink sink, double ox, double oy, double oz, double reach, double eye, double strength, double t, int turn,
                     int seed) {
        int n = ARM_STEPS + 1;
        double[] cx = new double[n];
        double[] cz = new double[n];
        double[] us = new double[n];
        double[][] v = new double[3][];
        for (int k = 0; k < ARMS; k++) {
            double base = k * Math.PI * 2.0 / ARMS;
            for (int i = 0; i < n; i++) {
                double u = 0.86 - (0.86 - eye - 0.04) * i / (double) ARM_STEPS;
                double a = base + armPhase(u, t, turn);
                us[i] = u;
                cx[i] = Math.cos(a) * u * reach;
                cz[i] = Math.sin(a) * u * reach;
            }
            double[] last = null;
            int[] lastC = null;
            for (int i = 0; i < n; i++) {
                double u = us[i];
                double tx = cx[Math.min(n - 1, i + 1)] - cx[Math.max(0, i - 1)];
                double tz = cz[Math.min(n - 1, i + 1)] - cz[Math.max(0, i - 1)];
                double tl = Math.max(1.0E-6, Math.sqrt(tx * tx + tz * tz));
                double nx = -tz / tl;
                double nz = tx / tl;
                double breakup = FireMesh.noise(k * 7.1, u * 9.0 - t * 0.02 * turn, 3.3, seed + k);
                double on = smooth((breakup + 0.15) / 0.5) * smooth((0.86 - u) / 0.1) * smooth((u - eye) / 0.15) * smooth(strength / 0.6);
                double w = (0.5 + 1.6 * u) * 0.55;
                double crest = CREST * (0.35 + 0.65 * u) * on;
                double lx = cx[i] - nx * w;
                double lz = cz[i] - nz * w;
                double rx = cx[i] + nx * w;
                double rz = cz[i] + nz * w;
                face(lx, lz, reach, eye, strength, t, turn, seed);
                double lift = faceY + 0.02;
                int edgeL = faceC;
                face(rx, rz, reach, eye, strength, t, turn, seed);
                double liftR = faceY + 0.02;
                int edgeR = faceC;
                face(cx[i], cz[i], reach, eye, strength, t, turn, seed);
                double[] row = {lx, lift, lz, cx[i], faceY + 0.02 + crest, cz[i], rx, liftR, rz};
                int[] cols = {edgeL, 0xFF000000 | FireMesh.mix(faceC, FOAM, 0.9 * on), edgeR};
                if (last != null) {
                    for (int side = 0; side < 2; side++) {
                        int p = side * 3;
                        int q = p + 3;
                        FireMesh.quad(sink, ox + last[p], oy + last[p + 1], oz + last[p + 2], lastC[side],
                            ox + last[q], oy + last[q + 1], oz + last[q + 2], lastC[side + 1],
                            ox + row[q], oy + row[q + 1], oz + row[q + 2], cols[side + 1],
                            ox + row[p], oy + row[p + 1], oz + row[p + 2], cols[side]);
                    }
                }
                last = row;
                lastC = cols;
            }
        }
    }

    private static void flecks(FireMesh.Sink sink, double ox, double oy, double oz, double reach, double eye, double strength, double t, int turn,
                       int seed) {
        for (int i = 0; i < FLECKS; i++) {
            double life = 140.0 + FireMesh.rand(seed, i * 5) * 120.0;
            double age = (t + FireMesh.rand(seed, i * 5 + 1) * life) % life;
            double s = age / life;
            double u0 = 0.5 + 0.35 * FireMesh.rand(seed, i * 5 + 2);
            double u = Math.max(eye + 0.02, u0 * (1.0 - 0.7 * s * s));
            double a = FireMesh.rand(seed, i * 5 + 3) * Math.PI * 2.0 + turn * age * 0.03 / Math.max(0.2, u);
            double on = smooth(s / 0.15) * smooth((1.0 - s) / 0.25) * smooth(strength / 0.6);
            if (on < 0.03) {
                continue;
            }
            double r = u * reach;
            double len = (1.0 + 2.0 * u) / Math.max(1.0, r);
            double w = 0.1 + 0.08 * FireMesh.rand(seed, i * 5 + 4);
            double a0 = a - turn * len;
            double am = a - turn * len * 0.35;
            double[] xs = {Math.cos(a0) * r, Math.cos(am) * (r - w), Math.cos(a) * r, Math.cos(am) * (r + w)};
            double[] zs = {Math.sin(a0) * r, Math.sin(am) * (r - w), Math.sin(a) * r, Math.sin(am) * (r + w)};
            double lift = oy + 0.05;
            face(xs[0], zs[0], reach, eye, strength, t, turn, seed);
            double y0 = faceY + lift;
            int tail = faceC;
            face(xs[1], zs[1], reach, eye, strength, t, turn, seed);
            double y1 = faceY + lift;
            int side = 0xFF000000 | FireMesh.mix(faceC, FOAM, 0.6 * on);
            face(xs[2], zs[2], reach, eye, strength, t, turn, seed);
            double y2 = faceY + lift;
            int head = 0xFF000000 | FireMesh.mix(faceC, FOAM, 0.85 * on);
            face(xs[3], zs[3], reach, eye, strength, t, turn, seed);
            FireMesh.quad(sink, ox + xs[0], y0, oz + zs[0], tail, ox + xs[1], y1, oz + zs[1], side, ox + xs[2], y2, oz + zs[2], head,
                ox + xs[3], faceY + lift, oz + zs[3], side);
        }
    }

    static double smooth(double u) {
        double v = Math.max(0.0, Math.min(1.0, u));
        return v * v * (3.0 - 2.0 * v);
    }

    /** The sink {@code out} with every colour darkened to {@code light} (the night, a storm's gloom), its alpha kept. */
    static FireMesh.Sink dim(FireMesh.Sink out, double light) {
        int[] c = new int[4];
        double l = Math.max(0.05, Math.min(1.0, light));
        return (xyz, argb) -> {
            for (int k = 0; k < 4; k++) {
                int v = argb[k];
                int r = (int) (((v >> 16) & 255) * l);
                int g = (int) (((v >> 8) & 255) * l);
                int b = (int) ((v & 255) * l);
                c[k] = v & 0xFF000000 | r << 16 | g << 8 | b;
            }
            out.quad(xyz, c);
        };
    }
}
