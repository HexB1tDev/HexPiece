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
package com.hexhaki.piece.ironfist;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * Galaxy Impact's galaxy, eye-centred and pure (client/ironfist/IronFx and tools/preview draw the very same quads), in the house's
 * style: soft banded ribbons, shells and rings of FireMesh, alpha blended, never additive, and few, large shapes rather than a cloud of
 * specks. A spiral galaxy is a bright heart in a golden bulge, two grand arms and two fainter ones wound out of it, each a ribbon of
 * light over a wider haze with a dark lane of dust along its inner edge, a few stars twinkling along them, and a thin golden ring round
 * its rim; it turns slowly about its axis.
 * <p>The move's scene ({@link #scene}): at the top of the leap the galaxy opens overhead, over the cocked fist; every key hit
 * brightens it, and streams of its light are drawn down off its arms into the fist; a perfect run gathers it into the fist, whirling,
 * and the force goes down from the fist to the ground as a white-hot beam wound with its arms; where it lands the galaxy blooms again across the
 * ground, huge, under the golden dome (IronArt.dome). A broken run lets it fade where it hangs and throws a thinner force.
 */
public final class GalaxyArt {
    private GalaxyArt() {
    }

    /** Its colours from the heart out: white, pale gold, rose, violet, indigo; its dust; its stars. */
    public static final int CORE = 0xFFFDF2;
    public static final int GOLDEN = 0xFFDC7A;
    public static final int ROSE = 0xFF5FAE;
    public static final int VIOLET = 0x7E3CFF;
    public static final int INDIGO = 0x2C1C96;
    public static final int DUST = 0x120A26;
    static final int[] STAR = {0xFFFFFF, 0xDDE8FF, 0xFFF2CC, 0xFFD6EC};
    /** Its arms: how many, how tightly wound (radians a doubling of the radius), where they start (of its radius). */
    public static final int ARMS = 4;
    public static final double WIND = 2.4;
    public static final double START = 0.07;
    /** Steps along an arm, stars in all. */
    static final int STEPS = 32;
    public static final int STARS = 34;

    static final double[] B = new double[6];
    static final double[] C = new double[3 * (STEPS + 1)];
    static final double[] R = new double[3 * (STEPS + 1)];
    static final double[] W = new double[STEPS + 1];
    static final double[] S = new double[STEPS + 1];
    /** Each step's distance from the heart: no band is wider than half of it (on the tight turns it would fold over itself). */
    static final double[] Q = new double[STEPS + 1];
    static final double[] N = new double[3];
    /** How far each layer lies over the one under it along the axis: of its radius, or of its distance from the eye if more. */
    static final double LIFT = 0.01;
    static final double LIFT_FAR = 0.002;

    static double clamp(double t) {
        return Math.max(0.0, Math.min(1.0, t));
    }

    static double smooth(double t) {
        double u = clamp(t);
        return u * u * (3.0 - 2.0 * u);
    }

    /** The colour {@code s} of the way out along an arm (0 its heart, 1 its tip): white, gold, rose, violet, indigo. */
    public static int armColour(double s) {
        double u = clamp(s);
        if (u < 0.15) {
            return FireMesh.mix(CORE, GOLDEN, u / 0.15);
        }
        if (u < 0.4) {
            return FireMesh.mix(GOLDEN, ROSE, (u - 0.15) / 0.25);
        }
        if (u < 0.7) {
            return FireMesh.mix(ROSE, VIOLET, (u - 0.4) / 0.3);
        }
        return FireMesh.mix(VIOLET, INDIGO, (u - 0.7) / 0.3);
    }

    /**
     * The angle (radians, about its axis) of arm {@code arm}'s spine {@code s} of the way out, the galaxy turned {@code spin}: a
     * logarithmic spiral, {@link #WIND} radians a doubling of the radius.
     */
    public static double armAngle(int arm, double s, double spin) {
        double r = START + (1.0 - START) * clamp(s);
        return spin + 2.0 * Math.PI * arm / ARMS + WIND * Math.log(r / START) / Math.log(2.0);
    }

    /**
     * A spiral galaxy at (x, y, z) about the axis (nx, ny, nz) (unit), {@code radius} across its arms; {@code form} 0 to 1 how far its
     * arms have wound out of its heart (and how big its heart has grown), {@code spin} its turn (radians), {@code alpha} its strength.
     */
    public static void galaxy(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double radius, double form,
                              double spin, double alpha, double time, int seed) {
        galaxy(sink, x, y, z, nx, ny, nz, radius, form, spin, alpha, time, seed, true);
    }

    /**
     * The galaxy, drawn light when {@code heart} is false (across the ground, under the blast's own point and dome, seen nearly edge on):
     * no heart, no lanes of dust, no stars.
     */
    public static void galaxy(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double radius, double form,
                              double spin, double alpha, double time, int seed, boolean heart) {
        double f = clamp(form);
        if (f < 0.01 || alpha < 0.01 || radius < 0.05) {
            return;
        }
        FireMesh.basis(nx, ny, nz, B);
        double e1x = B[0];
        double e1y = B[1];
        double e1z = B[2];
        double e2x = B[3];
        double e2y = B[4];
        double e2z = B[5];
        N[0] = nx;
        N[1] = ny;
        N[2] = nz;
        // each layer lifted a little further toward the eye than the one before it, so no two lie in one plane (no flicker): these quads
        // write depth, so a layer drawn later must lie nearer the eye, whichever side it is seen from, and far enough for the depth
        // buffer's precision at that distance
        double toward = -(x * nx + y * ny + z * nz);
        double lift = Math.copySign(Math.max(radius * LIFT, Math.sqrt(x * x + y * y + z * z) * LIFT_FAR), toward);
        // the golden ring round the rim (the violet haze between the arms is laid into the arms themselves: see strip)
        double rim = smooth((f - 0.6) / 0.4);
        double rl = lift * 0.35;
        FireMesh.ring(sink, x + nx * rl, y + ny * rl, z + nz * rl, nx, ny, nz, radius * 1.1 * f, radius * 0.12, 0.0, ROSE, 0.22 * alpha * rim);
        rl = lift * 0.7;
        FireMesh.ring(sink, x + nx * rl, y + ny * rl, z + nz * rl, nx, ny, nz, radius * 1.04 * f, radius * 0.035, 0.0, GOLDEN, 0.7 * alpha * rim);
        // each arm one strip, its haze, body, lane of dust and spine blended into it vertex by vertex (no band over another: these quads
        // write depth and are drawn sorted by their middles, so a band drawn over another would cut holes in it), each arm a little
        // over the one before it where they meet round the heart
        for (int arm = 0; arm < ARMS; arm++) {
            boolean grand = arm % 2 == 0;
            double reach = grand ? 1.0 : 0.82;
            double strength = (grand ? 1.0 : 0.6) * alpha;
            int n = spine(arm, x, y, z, radius, f, reach, spin, grand);
            strip(sink, n, strength, alpha, radius * f, reach, heart, lift * (1.0 + 0.25 * arm));
        }
        // the heart: a wide soft golden bulge over the arms' roots, a small white core in a rose glow (shells: round from every side)
        if (heart) {
            double core = radius * (0.025 + 0.025 * f);
            FireMesh.shell(sink, x, y, z, core * 4.5, GOLDEN, 0.14 * alpha, 0.0);
            FireMesh.shell(sink, x, y, z, core * 2.6, ROSE, 0.18 * alpha, 0.0);
            FireMesh.shell(sink, x, y, z, core * 1.6, GOLDEN, 0.42 * alpha, 0.0);
            FireMesh.shell(sink, x, y, z, core, CORE, 0.95 * alpha, 0.3 * alpha);
        }
        // the stars along the arms, twinkling
        for (int k = 0; heart && k < STARS; k++) {
            int arm = k % ARMS;
            double s = 0.15 + 0.8 * FireMesh.rand(seed, k);
            if (s > f * (arm % 2 == 0 ? 1.0 : 0.82)) {
                continue;
            }
            double a = armAngle(arm, s, spin) + (FireMesh.rand(seed, k + 50) - 0.5) * 0.5;
            double r = radius * (START + (1.0 - START) * s) * (0.9 + 0.2 * FireMesh.rand(seed, k + 90));
            double sx = x + (e1x * Math.cos(a) + e2x * Math.sin(a)) * r;
            double sy = y + (e1y * Math.cos(a) + e2y * Math.sin(a)) * r;
            double sz = z + (e1z * Math.cos(a) + e2z * Math.sin(a)) * r;
            double twinkle = 0.55 + 0.45 * Math.sin(time * (0.3 + 0.4 * FireMesh.rand(seed, k + 130)) + k * 1.7);
            star(sink, sx, sy, sz, radius * (0.016 + 0.02 * FireMesh.rand(seed, k + 170)), STAR[k % STAR.length], alpha * twinkle);
        }
    }

    /**
     * Arm {@code arm}'s spine into C, R, W, Q and S, the galaxy at (x, y, z) about the axis in B, {@code radius} across, formed
     * {@code form}, the arm reaching {@code reach} of the way out, turned {@code spin}: its steps evenly in angle (geometric in radius),
     * so the tight turns round the heart stay round. Returns its last step.
     */
    static int spine(int arm, double x, double y, double z, double radius, double form, double reach, double spin, boolean grand) {
        double far = START + (1.0 - START) * reach * form;
        for (int i = 0; i <= STEPS; i++) {
            double q = START * Math.pow(far / START, i / (double) STEPS);
            double s = (q - START) / (1.0 - START);
            double r = radius * q;
            double a = armAngle(arm, s, spin);
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            // across the arm: out from the heart (a wound arm's width lies nearly along its radius)
            R[i * 3] = B[0] * ca + B[3] * sa;
            R[i * 3 + 1] = B[1] * ca + B[4] * sa;
            R[i * 3 + 2] = B[2] * ca + B[5] * sa;
            C[i * 3] = x + R[i * 3] * r;
            C[i * 3 + 1] = y + R[i * 3 + 1] * r;
            C[i * 3 + 2] = z + R[i * 3 + 2] * r;
            W[i] = radius * (0.035 + 0.16 * s / reach) * (grand ? 1.0 : 0.7);
            Q[i] = r;
            S[i] = s;
        }
        return STEPS;
    }

    /**
     * Across an arm, in its widths from its inner edge (toward the heart) to its outer one: where its bands begin, peak and end (the
     * haze 1.9 wide, the body 0.9, the lane of dust 0.18 either side of 0.55 inside, the spine 0.36).
     */
    static final double[] ACROSS = {-1.9, -0.9, -0.73, -0.55, -0.37, 0.0, 0.36, 0.9, 1.9};
    static final int COLUMNS = ACROSS.length;
    /**
     * How far an arm reaches in and out, of its distance from the heart: halfway to the arms beside it (the next arm out lies
     * 2^(2 pi / ARMS / WIND) times as far from the heart), so the arms tile the galaxy and never lie over each other.
     */
    static final double NEXT = Math.pow(2.0, 2.0 * Math.PI / ARMS / WIND);
    static final double INNER = (1.0 - 1.0 / NEXT) * 0.5;
    static final double OUTER = (NEXT - 1.0) * 0.5;
    /** Each column's position, colour and strength at the two ends of a step. */
    static final double[] PA = new double[3 * COLUMNS];
    static final double[] PB = new double[3 * COLUMNS];
    static final int[] KA = new int[COLUMNS];
    static final int[] KB = new int[COLUMNS];
    static final double[] RGBA = new double[4];

    /**
     * An arm whose spine and widths are in C, R and W (steps 0 to {@code n}) as one strip lifted {@code lift} along the axis. At each
     * step, each column of {@link #ACROSS} lays over each other there: the faint violet haze of the galaxy as a whole ({@code base}
     * strong, its disc {@code disc} across: strongest halfway out, clear at the heart and the rim), the arm's own haze, its body, its
     * lane of dust ({@code lanes}) and its spine; clear at both ends, coloured from the heart out (the haze a step further out). An
     * arm's haze reaches halfway to the arms beside it and no further ({@link #INNER}, {@link #OUTER}), the rest of its profile narrowed
     * with it only where even its body would not fit (round the heart), so no two arms ever lie over each other: these quads write depth
     * and are drawn sorted by their middles, and a band drawn over another would cut holes in it.
     */
    static void strip(FireMesh.Sink sink, int n, double strength, double base, double disc, double reach, boolean lanes, double lift) {
        double lx = N[0] * lift;
        double ly = N[1] * lift;
        double lz = N[2] * lift;
        columns(0, strength, base, disc, reach, lanes, lx, ly, lz, n, PB, KB);
        for (int i = 0; i < n; i++) {
            System.arraycopy(PB, 0, PA, 0, PB.length);
            System.arraycopy(KB, 0, KA, 0, KB.length);
            columns(i + 1, strength, base, disc, reach, lanes, lx, ly, lz, n, PB, KB);
            for (int c = 0; c + 1 < COLUMNS; c++) {
                if ((KA[c] | KA[c + 1] | KB[c] | KB[c + 1]) >>> 24 == 0) {
                    continue;
                }
                int a = c * 3;
                int b = (c + 1) * 3;
                FireMesh.quad(sink, PA[a], PA[a + 1], PA[a + 2], KA[c], PB[a], PB[a + 1], PB[a + 2], KB[c], PB[b], PB[b + 1], PB[b + 2], KB[c + 1],
                    PA[b], PA[b + 1], PA[b + 2], KA[c + 1]);
            }
        }
    }

    /** Step {@code i}'s columns: their places into {@code at}, their blended colours into {@code argb}. */
    static void columns(int i, double strength, double base, double disc, double reach, boolean lanes, double lx, double ly, double lz, int n,
                        double[] at, int[] argb) {
        double fade = end(i, n);
        int body = armColour(S[i] / reach);
        int haze = armColour(S[i] / reach + 0.2);
        double lane = lanes ? 0.42 * smooth((S[i] / reach - 0.3) / 0.15) : 0.0;
        for (int c = 0; c < COLUMNS; c++) {
            double u = ACROSS[c];
            double cap = Q[i] * (u < 0.0 ? INNER : OUTER);
            double fit = Math.min(1.0, cap / Math.max(1.0E-9, W[i] * 0.9));
            double d = Math.abs(u) <= 0.9 ? Math.abs(u) * W[i] * fit : Math.max(0.9 * W[i] * fit, Math.min(Math.abs(u) * W[i], cap));
            double off = Math.copySign(d, u);
            at[c * 3] = C[i * 3] + R[i * 3] * off + lx;
            at[c * 3 + 1] = C[i * 3 + 1] + R[i * 3 + 1] * off + ly;
            at[c * 3 + 2] = C[i * 3 + 2] + R[i * 3 + 2] * off + lz;
            double rho = Q[i] + off;
            RGBA[0] = 0.0;
            RGBA[1] = 0.0;
            RGBA[2] = 0.0;
            RGBA[3] = 0.0;
            over(VIOLET, 0.16 * base * band(rho, disc * 0.5, disc * 0.5));
            over(haze, 0.3 * strength * band(u, 0.0, 1.9));
            over(body, 0.7 * strength * band(u, 0.0, 0.9));
            over(DUST, lane * strength * band(u, -0.55, 0.18));
            over(body, strength * band(u, 0.0, 0.36));
            double alpha = RGBA[3] * fade;
            int rgb = RGBA[3] < 1.0E-6 ? body : (int) Math.round(RGBA[0] / RGBA[3] * 255.0) << 16 | (int) Math.round(RGBA[1] / RGBA[3] * 255.0) << 8
                | (int) Math.round(RGBA[2] / RGBA[3] * 255.0);
            argb[c] = FireMesh.argb(alpha, rgb);
        }
    }

    /** A band's strength at {@code u}: full at its middle {@code mid}, nothing {@code half} either side of it. */
    static double band(double u, double mid, double half) {
        return Math.max(0.0, 1.0 - Math.abs(u - mid) / half);
    }

    /** {@code rgb} at strength {@code a} laid over what RGBA holds (premultiplied). */
    static void over(int rgb, double a) {
        if (a <= 0.0) {
            return;
        }
        double keep = 1.0 - a;
        RGBA[0] = ((rgb >> 16) & 255) / 255.0 * a + RGBA[0] * keep;
        RGBA[1] = ((rgb >> 8) & 255) / 255.0 * a + RGBA[1] * keep;
        RGBA[2] = (rgb & 255) / 255.0 * a + RGBA[2] * keep;
        RGBA[3] = a + RGBA[3] * keep;
    }

    /**
     * How strong an arm's step {@code i} of {@code n} is: faded in from the heart (whose bulge covers the arms' roots) and out over its
     * last fifth.
     */
    static double end(int i, int n) {
        if (n <= 0) {
            return 0.0;
        }
        double t = i / (double) n;
        return smooth((S[i] - 0.03) / 0.14) * smooth((1.0 - t) / 0.2);
    }

    /** A star: a soft dot with four thin spikes, square to the eye (at the origin), {@code size} across. */
    public static void star(FireMesh.Sink sink, double x, double y, double z, double size, int rgb, double alpha) {
        if (alpha < 0.01) {
            return;
        }
        double el = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
        FireMesh.basis(-x / el, -y / el, -z / el, B);
        int c = FireMesh.argb(alpha, rgb);
        int clear = FireMesh.argb(0.0, rgb);
        for (int k = 0; k < 4; k++) {
            double a = Math.PI * 0.5 * k;
            double dx = B[0] * Math.cos(a) + B[3] * Math.sin(a);
            double dy = B[1] * Math.cos(a) + B[4] * Math.sin(a);
            double dz = B[2] * Math.cos(a) + B[5] * Math.sin(a);
            double px = B[0] * -Math.sin(a) + B[3] * Math.cos(a);
            double py = B[1] * -Math.sin(a) + B[4] * Math.cos(a);
            double pz = B[2] * -Math.sin(a) + B[5] * Math.cos(a);
            double len = size * 2.6;
            double w = size * 0.22;
            FireMesh.quad(sink, x + px * w, y + py * w, z + pz * w, c, x + dx * len, y + dy * len, z + dz * len, clear, x - px * w, y - py * w,
                z - pz * w, c, x, y, z, c);
        }
        FireMesh.shell(sink, x, y, z, size * 0.7, rgb, alpha, 0.0);
    }

    /**
     * The galaxy's light drawn into a fist at (fx, fy, fz) while it charges, from the galaxy at (x, y, z) about (nx, ny, nz),
     * {@code radius} across: {@code streams} ribbons leave its arms, curve through the air and pour into the fist, a bright pulse
     * running up each; {@code power} 0 to 1 how strong.
     */
    public static void siphon(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double radius, double fx,
                              double fy, double fz, double spin, double power, double time, int seed) {
        if (power < 0.02) {
            return;
        }
        FireMesh.basis(nx, ny, nz, B);
        double e1x = B[0];
        double e1y = B[1];
        double e1z = B[2];
        double e2x = B[3];
        double e2y = B[4];
        double e2z = B[5];
        int streams = 6;
        for (int k = 0; k < streams; k++) {
            int arm = k % ARMS;
            double s = 0.55 + 0.35 * FireMesh.rand(seed, k + 300);
            double a = armAngle(arm, s, spin);
            double r = radius * (START + (1.0 - START) * s);
            double ax = x + (e1x * Math.cos(a) + e2x * Math.sin(a)) * r;
            double ay = y + (e1y * Math.cos(a) + e2y * Math.sin(a)) * r;
            double az = z + (e1z * Math.cos(a) + e2z * Math.sin(a)) * r;
            // the bend: up off the galaxy toward the fist, halfway between them and pushed out round the axis
            double mx = (ax + fx) * 0.5 + (ax - x) * 0.35;
            double my = (ay + fy) * 0.5 + (ay - y) * 0.35;
            double mz = (az + fz) * 0.5 + (az - z) * 0.35;
            double pulse = ((time / 9.0 + FireMesh.rand(seed, k + 330)) % 1.0 + 1.0) % 1.0;
            stream(sink, ax, ay, az, mx, my, mz, fx, fy, fz, radius * 0.02, pulse, power);
        }
    }

    static final int STREAM_STEPS = 16;
    static final double[] P = new double[3 * (STREAM_STEPS + 1)];

    /** One stream: a ribbon along the curve a, m, b (quadratic), square to the eye, thinning into b, a bright pulse at {@code pulse}. */
    static void stream(FireMesh.Sink sink, double ax, double ay, double az, double mx, double my, double mz, double bx, double by, double bz,
                       double width, double pulse, double power) {
        for (int i = 0; i <= STREAM_STEPS; i++) {
            double t = i / (double) STREAM_STEPS;
            double u = 1.0 - t;
            P[i * 3] = u * u * ax + 2 * u * t * mx + t * t * bx;
            P[i * 3 + 1] = u * u * ay + 2 * u * t * my + t * t * by;
            P[i * 3 + 2] = u * u * az + 2 * u * t * mz + t * t * bz;
        }
        for (int i = 0; i < STREAM_STEPS; i++) {
            int j = i + 1;
            double ti = i / (double) STREAM_STEPS;
            double tj = j / (double) STREAM_STEPS;
            double dx = P[j * 3] - P[i * 3];
            double dy = P[j * 3 + 1] - P[i * 3 + 1];
            double dz = P[j * 3 + 2] - P[i * 3 + 2];
            // across: square to the stream and to the eye
            double ex = (P[i * 3] + P[j * 3]) * 0.5;
            double ey = (P[i * 3 + 1] + P[j * 3 + 1]) * 0.5;
            double ez = (P[i * 3 + 2] + P[j * 3 + 2]) * 0.5;
            double sx = dy * ez - dz * ey;
            double sy = dz * ex - dx * ez;
            double sz = dx * ey - dy * ex;
            double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
            if (sl < 1.0E-9) {
                continue;
            }
            sx /= sl;
            sy /= sl;
            sz /= sl;
            double wi = width * (1.0 - 0.75 * ti);
            double wj = width * (1.0 - 0.75 * tj);
            double bi = 0.35 + 0.65 * Math.exp(-Math.pow((ti - pulse) / 0.09, 2));
            double bj = 0.35 + 0.65 * Math.exp(-Math.pow((tj - pulse) / 0.09, 2));
            double fade = smooth(ti / 0.15);
            double fadeJ = smooth(tj / 0.15);
            int ci = FireMesh.mix(ROSE, CORE, ti);
            int cj = FireMesh.mix(ROSE, CORE, tj);
            int mi = FireMesh.argb(power * bi * fade, ci);
            int mj = FireMesh.argb(power * bj * fadeJ, cj);
            for (int side = -1; side <= 1; side += 2) {
                FireMesh.quad(sink, P[i * 3], P[i * 3 + 1], P[i * 3 + 2], mi, P[j * 3], P[j * 3 + 1], P[j * 3 + 2], mj,
                    P[j * 3] + sx * wj * side, P[j * 3 + 1] + sy * wj * side, P[j * 3 + 2] + sz * wj * side, FireMesh.argb(0.0, cj),
                    P[i * 3] + sx * wi * side, P[i * 3 + 1] + sy * wi * side, P[i * 3 + 2] + sz * wi * side, FireMesh.argb(0.0, ci));
            }
        }
    }

    /**
     * The punch's force going down from the fist (fx, fy, fz) to the ground {@code drop} under it, {@code age} ticks since the punch,
     * {@code fall} blocks a tick: a white-hot beam in a golden sheath from the fist to its front, the galaxy's
     * arms wound round it in two strands (rose and violet) as it is carried down, rings of shocked air left along it, and at its front a
     * blazing head; all of it fades from the top once the front has landed.
     */
    public static void force(FireMesh.Sink sink, double fx, double fy, double fz, double drop, double age, double fall, double scale, double time,
                             int seed) {
        if (age < 0.0) {
            return;
        }
        double front = Math.min(drop, age * fall);
        double gone = clamp((age * fall - drop) / (fall * 6.0));
        double fade = 1.0 - gone;
        if (fade <= 0.01 || front < 0.2) {
            return;
        }
        // the beam: a thin white core, a golden sheath, a faint violet haze, all widening toward the front
        FireMesh.tube(sink, fx, fy, fz, fx, fy - front, fz, 0.4 * scale, 1.4 * scale, CORE, CORE, GOLDEN, 0.3, 0.95 * fade, 0.02, time, seed);
        FireMesh.tube(sink, fx, fy, fz, fx, fy - front, fz, 0.9 * scale, 3.2 * scale, GOLDEN, GOLDEN, ROSE, 0.2, 0.35 * fade, 0.04, time,
            seed + 1);
        // the galaxy's arms wound round it: two strands spiralling down, turning as they go
        for (int k = 0; k < 2; k++) {
            int n = STREAM_STEPS;
            for (int i = 0; i <= n; i++) {
                double d = front * i / n;
                double a = Math.PI * k - time * 0.45 + d * 0.22;
                double r = (1.5 + 2.5 * d / Math.max(1.0, drop)) * scale;
                P[i * 3] = fx + Math.cos(a) * r;
                P[i * 3 + 1] = fy - d;
                P[i * 3 + 2] = fz + Math.sin(a) * r;
            }
            strand(sink, n, 0.6 * scale, k == 0 ? ROSE : VIOLET, CORE, 0.9 * fade, clamp(age * fall / Math.max(1.0, drop)));
        }
        // rings of shocked air left behind the front, widening
        for (int k = 0; k < 4; k++) {
            double d = front - k * Math.max(3.0, drop / 5.0);
            if (d < 0.0) {
                break;
            }
            double since = (front - d) / Math.max(0.5, fall);
            FireMesh.ring(sink, fx, fy - d, fz, 0, 1, 0, (1.6 + 1.0 * since) * scale, 0.6 * scale, 0.3, 0xFFFFFF,
                0.5 * fade * Math.max(0.0, 1.0 - since / 6.0));
        }
        // the blazing head at the front, until it lands
        if (age * fall < drop + fall) {
            double hy = fy - front;
            FireMesh.shell(sink, fx, hy, fz, 3.6 * scale, GOLDEN, 0.12, 0.45);
            FireMesh.shell(sink, fx, hy, fz, 2.4 * scale, CORE, 0.95, 0.3);
            FireMesh.ring(sink, fx, hy + scale, fz, 0, 1, 0, 3.6 * scale, 1.6 * scale, 0.9 * scale, GOLDEN, 0.6);
        }
    }

    /**
     * A strand along the points in P (steps 0 to {@code n}), square to the eye, {@code width} wide, from {@code from} at its start to
     * {@code to} at its end, faded in at its start and out at its end, bright where it has got to ({@code reach} 0 to 1).
     */
    static void strand(FireMesh.Sink sink, int n, double width, int from, int to, double alpha, double reach) {
        for (int i = 0; i < n; i++) {
            int j = i + 1;
            double ti = i / (double) n;
            double tj = j / (double) n;
            double dx = P[j * 3] - P[i * 3];
            double dy = P[j * 3 + 1] - P[i * 3 + 1];
            double dz = P[j * 3 + 2] - P[i * 3 + 2];
            double ex = (P[i * 3] + P[j * 3]) * 0.5;
            double ey = (P[i * 3 + 1] + P[j * 3 + 1]) * 0.5;
            double ez = (P[i * 3 + 2] + P[j * 3 + 2]) * 0.5;
            double sx = dy * ez - dz * ey;
            double sy = dz * ex - dx * ez;
            double sz = dx * ey - dy * ex;
            double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
            if (sl < 1.0E-9) {
                continue;
            }
            sx /= sl;
            sy /= sl;
            sz /= sl;
            double ai = alpha * smooth(ti / 0.2) * smooth((1.0 - ti) / 0.1) * (0.5 + 0.5 * reach);
            double aj = alpha * smooth(tj / 0.2) * smooth((1.0 - tj) / 0.1) * (0.5 + 0.5 * reach);
            int ci = FireMesh.mix(from, to, ti * ti);
            int cj = FireMesh.mix(from, to, tj * tj);
            for (int side = -1; side <= 1; side += 2) {
                FireMesh.quad(sink, P[i * 3], P[i * 3 + 1], P[i * 3 + 2], FireMesh.argb(ai, ci), P[j * 3], P[j * 3 + 1], P[j * 3 + 2],
                    FireMesh.argb(aj, cj), P[j * 3] + sx * width * side, P[j * 3 + 1] + sy * width * side, P[j * 3 + 2] + sz * width * side,
                    FireMesh.argb(0.0, cj), P[i * 3] + sx * width * side, P[i * 3 + 1] + sy * width * side, P[i * 3 + 2] + sz * width * side,
                    FireMesh.argb(0.0, ci));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the move's scene

    /** Where the galaxy opens: this far over the user's feet at the top (over the raised fist), this wide; when it forms, how long it takes. */
    public static final double ABOVE = 9.0;
    public static final double RADIUS = 15.0;
    public static final int FORM_FROM = IronMove.IMPACT_TOP + 2;
    public static final int FORM_TICKS = 18;
    /** When its light starts pouring into the fist (ticks into the move). */
    public static final int SIPHON_FROM = FORM_FROM + 12;
    /** How fast it turns (radians a tick) as it hangs there. */
    public static final double SPIN = 0.035;
    /** The galaxy across the ground where the force lands: how wide (of the dome), how long it grows, how long it lasts. */
    public static final double BLOOM = 0.9;
    public static final int BLOOM_GROW = 22;
    public static final int BLOOM_LIFE = 70;

    /** A key's hit seen in the galaxy: a ring of gold running out from its heart over so many ticks. */
    public static final int PULSE = 9;

    /**
     * Where Galaxy Impact is, as {@link #scene} reads it: {@code t} ticks into the move; when the keys' run ended ({@code release},
     * ticks into the move, NaN while it runs) and the windup after it; when the punch came ({@code punch}, NaN until it has); its
     * {@code power} (1 a perfect run, ironfist/IronMove.impactPower); how full the fist is ({@code charge}, 0 to 1, the keys hit so
     * far); ticks since the last key was hit.
     */
    public static final class Beat {
        public double t;
        public double release = Double.NaN;
        public double windup = IronMove.IMPACT_GATHER;
        public double punch = Double.NaN;
        public double power = 1.0;
        public double charge;
        public double sinceHit = 1.0E9;

        public boolean perfect() {
            return this.power >= 1.0;
        }

        /** Ticks since the punch, or a negative number before it. */
        public double sincePunch() {
            return Double.isNaN(this.punch) ? -1.0E9 : this.t - this.punch;
        }
    }

    /**
     * How far the galaxy has gone into the fist (0 to 1): nothing while the keys run, then over the windup (a perfect run gathers it,
     * a broken one throws it at once), all of it from the punch on.
     */
    public static double collapse(Beat b) {
        if (!Double.isNaN(b.punch) && b.t >= b.punch) {
            return 1.0;
        }
        if (Double.isNaN(b.release)) {
            return 0.0;
        }
        return smooth((b.t - b.release) / Math.max(1.0, b.windup));
    }

    /** Its turn: slow as it hangs, whirling faster and faster as a perfect run gathers it. */
    public static double spin(Beat b) {
        double c = collapse(b);
        return SPIN * Math.max(0.0, b.t - FORM_FROM) + (b.perfect() ? 3.0 : 0.8) * c * c;
    }

    /** How strong the force is drawn (1 a perfect run's; a broken run's thinner and shorter-lived). */
    public static double scale(double power) {
        return power >= 1.0 ? 1.0 : 0.4 + 0.4 * power;
    }

    /**
     * Galaxy Impact's galaxy and force at the beat {@code b}: the user's feet at the top at (x, y, z) (eye-centred), the fist at (fx, fy,
     * fz), the ground {@code drop} under it. The galaxy forms overhead, brighter with every key hit (a ring of
     * gold runs out of its heart at each), its light pours into the fist; a perfect run gathers it into the fist, whirling, a broken one
     * lets it fade where it hangs; from the punch the force goes down to the ground.
     */
    public static void scene(FireMesh.Sink sink, Beat b, double x, double y, double z, double fx, double fy, double fz, double drop,
                             double time, int seed) {
        double t = b.t;
        if (t < FORM_FROM) {
            return;
        }
        double form = smooth((t - FORM_FROM) / FORM_TICKS);
        double c = collapse(b);
        double spin = spin(b);
        double charge = clamp(b.charge);
        boolean perfect = b.perfect();
        if (c < 1.0) {
            double gx;
            double gy;
            double gz;
            double radius;
            double alpha;
            if (perfect) {
                gx = x + (fx - x) * c;
                gy = y + ABOVE + (fy - (y + ABOVE)) * c;
                gz = z + (fz - z) * c;
                radius = RADIUS * (1.0 - c) * (1.0 - c) + 0.4 * c;
                alpha = (0.75 + 0.25 * charge) * (1.0 - 0.3 * c);
            } else {
                gx = x;
                gy = y + ABOVE;
                gz = z;
                radius = RADIUS * (1.0 - 0.3 * c);
                alpha = (0.75 + 0.25 * charge) * (1.0 - c) * (1.0 - c);
            }
            galaxy(sink, gx, gy, gz, 0, 1, 0, radius, form, spin, alpha, time, seed);
            double power = smooth((t - SIPHON_FROM) / 10.0) * (0.3 + 0.7 * charge) * (1.0 - c);
            siphon(sink, gx, gy, gz, 0, 1, 0, radius, fx, fy, fz, spin, power, time, seed);
            if (b.sinceHit >= 0.0 && b.sinceHit < PULSE && c < 0.5) {
                double u = b.sinceHit / PULSE;
                double lift = Math.max(radius * LIFT, Math.sqrt(gx * gx + gy * gy + gz * gz) * LIFT_FAR) * 6.0;
                lift = Math.copySign(lift, -gy);
                FireMesh.ring(sink, gx, gy + lift, gz, 0, 1, 0, radius * (0.08 + 0.95 * (1.0 - (1.0 - u) * (1.0 - u))), 0.7 + 1.6 * u, 0.0,
                    GOLDEN, 0.75 * (1.0 - u) * alpha);
            }
        }
        double a = b.sincePunch();
        if (a >= 0.0) {
            double scale = scale(b.power);
            force(sink, fx, fy, fz, drop, a, IronMove.IMPACT_FALL, scale, time, seed);
            burst(sink, fx, fy, fz, a, scale);
        }
    }

    /** How long the punch's flash and its ring across the sky last (ticks), and how wide that ring grows. */
    public static final int BURST_LIFE = 14;
    public static final double BURST_REACH = 46.0;

    /**
     * The punch's burst at the fist (fx, fy, fz), {@code age} ticks after it: a white flash swelling and gone in a few ticks, and the
     * galaxy's light thrown back out as one flat ring racing across the sky (gold on a rose haze), fading as it goes.
     */
    public static void burst(FireMesh.Sink sink, double fx, double fy, double fz, double age, double scale) {
        if (age < 0.0 || age > BURST_LIFE) {
            return;
        }
        if (age < 4.0) {
            double u = age / 4.0;
            FireMesh.shell(sink, fx, fy, fz, (0.8 + 2.2 * u) * scale, CORE, 0.85 * (1.0 - u) * (1.0 - u), 0.5 * (1.0 - u));
        }
        double u = age / BURST_LIFE;
        double out = 1.0 - (1.0 - u) * (1.0 - u) * (1.0 - u);
        double fade = 1.0 - u * u;
        double reach = BURST_REACH * scale * scale;
        FireMesh.ring(sink, fx, fy, fz, 0, 1, 0, 2.0 + reach * out, (3.0 + 6.0 * u) * scale, 0.0, ROSE, 0.35 * fade);
        FireMesh.ring(sink, fx, fy + 0.05, fz, 0, 1, 0, 2.0 + reach * out, (0.9 + 1.2 * u) * scale, 0.0, GOLDEN, 0.85 * fade);
        FireMesh.ring(sink, fx, fy + 0.1, fz, 0, 1, 0, 1.0 + reach * 0.6 * out, 0.5 * scale, 0.0, CORE, 0.6 * fade);
    }

    /** The galaxy blooming across the ground at (x, y, z) where the force landed, {@code age} ticks after. */
    public static void bloom(FireMesh.Sink sink, double x, double y, double z, double age, double time, int seed) {
        if (age < 0.0 || age > BLOOM_LIFE) {
            return;
        }
        double grow = 1.0 - Math.pow(1.0 - clamp(age / BLOOM_GROW), 3.0);
        double fade = 1.0 - smooth((age - BLOOM_LIFE * 0.45) / (BLOOM_LIFE * 0.55));
        double spin = 1.2 * (1.0 - Math.exp(-age / 10.0)) + 0.01 * age;
        galaxy(sink, x, y + 0.4, z, 0, 1, 0, IronMove.IMPACT_DOME * BLOOM * Math.max(0.05, grow), 1.0, spin, fade, time, seed, false);
    }
}
