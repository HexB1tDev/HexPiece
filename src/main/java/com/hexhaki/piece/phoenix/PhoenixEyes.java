package com.hexhaki.piece.phoenix;

/**
 * 5.6.7 (the owner: "the phoenix full form eyes, the phoenix looks retarded, fix the eyes so that they look more intimidating and
 * blink"): the full phoenix's eyes, made here in place of the model's own (its "Eye | eye line", a heavy-lidded drowsy eye, is left
 * undrawn). On each side of the head, where the model's eye sat, facing out as it did: a fierce almond narrowing toward the beak, its
 * iris all molten amber (gold at its heart, flame-orange at its rim) round a black slit pupil with a glint of white, a dark brow cut
 * hard down toward the beak above it and a dark rim under it; now and then (every four to six seconds, its own rhythm) its lids blink
 * shut and open again in a sixth of a second, a double blink now and then. Built as triangles (model frame, a colour each corner) from
 * the eye part's posed vertices, so the game (client/phoenix/PhoenixFx) and the preview (tools/preview/PhoenixPreview) draw the same.
 * Pure.
 */
public final class PhoenixEyes {
    /** Triangles at most (both eyes, every piece, the lids shut). */
    public static final int MOST = 200;
    /** The almond's pieces along it. */
    static final int ALONG = 10;
    /** How far before the head's surface they sit (model units), so nothing of the head shows through. */
    static final float OUT = 0.04F;

    static final float[] AMBER = {1.0F, 0.86F, 0.28F};
    static final float[] FLAME = {1.0F, 0.42F, 0.08F};
    static final float[] PUPIL = {0.03F, 0.02F, 0.02F};
    static final float[] BROW = {0.05F, 0.10F, 0.19F};
    static final float[] LID = {0.27F, 0.68F, 0.79F};
    static final float[] GLINT = {1.0F, 1.0F, 0.97F};

    private PhoenixEyes() {
    }

    /** How shut its eyes are at {@code seconds} (0 open, 1 shut), its own rhythm by {@code seed}. */
    public static float blink(double seconds, int seed) {
        double period = 4.2 + 1.8 * frac(Math.sin(seed * 12.9898) * 43758.5453);
        double s = seconds + seed * 0.731;
        long n = (long) Math.floor(s / period);
        double p = s - n * period;
        boolean twice = frac(Math.sin((n + seed) * 78.233) * 12345.678) < 0.25;
        float b = lid(p);
        if (twice) {
            b = Math.max(b, lid(p - 0.26));
        }
        return b;
    }

    static float lid(double p) {
        if (p < 0.0 || p > 0.19) {
            return 0.0F;
        }
        if (p < 0.07) {
            return (float) (p / 0.07);
        }
        if (p < 0.11) {
            return 1.0F;
        }
        return (float) (1.0 - (p - 0.11) / 0.08);
    }

    static double frac(double v) {
        return v - Math.floor(v);
    }

    /**
     * Both eyes from the eye part's posed vertices ({@code pos}, {@code nrm}: x, y, z each, {@code n} of them, model frame), the beak's
     * tip ({@code beak}: x, y, z; the inner corner points to it), shut by {@code blink}: into {@code tris} (9 a triangle) and {@code cols}
     * (9 a triangle: r, g, b at each corner). Returns how many triangles.
     */
    public static int build(float[] pos, float[] nrm, int n, float[] beak, float blink, float[] tris, float[] cols) {
        int count = 0;
        for (int side = -1; side <= 1; side += 2) {
            double cx = 0;
            double cy = 0;
            double cz = 0;
            double nx = 0;
            double ny = 0;
            double nz = 0;
            int k = 0;
            for (int v = 0; v < n; v++) {
                if (Math.signum(pos[v * 3]) != side) {
                    continue;
                }
                cx += pos[v * 3];
                cy += pos[v * 3 + 1];
                cz += pos[v * 3 + 2];
                nx += nrm[v * 3];
                ny += nrm[v * 3 + 1];
                nz += nrm[v * 3 + 2];
                k++;
            }
            if (k < 3) {
                continue;
            }
            cx /= k;
            cy /= k;
            cz /= k;
            double nl = Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (nl < 1.0E-6) {
                nx = side;
                ny = 0;
                nz = 0;
                nl = 1.0;
            }
            nx /= nl;
            ny /= nl;
            nz /= nl;
            // along it: toward the beak, laid on the head's face
            double fx = beak[0] - cx;
            double fy = beak[1] - cy;
            double fz = beak[2] - cz;
            double d = fx * nx + fy * ny + fz * nz;
            fx -= nx * d;
            fy -= ny * d;
            fz -= nz * d;
            double fl = Math.sqrt(fx * fx + fy * fy + fz * fz);
            if (fl < 1.0E-6) {
                continue;
            }
            fx /= fl;
            fy /= fl;
            fz /= fl;
            // up it: across, toward the head's top
            double ux = ny * fz - nz * fy;
            double uy = nz * fx - nx * fz;
            double uz = nx * fy - ny * fx;
            if (uy < 0) {
                ux = -ux;
                uy = -uy;
                uz = -uz;
            }
            // its size: the model's eye's own
            double half = 0;
            double high = 0;
            for (int v = 0; v < n; v++) {
                if (Math.signum(pos[v * 3]) != side) {
                    continue;
                }
                double px = pos[v * 3] - cx;
                double py = pos[v * 3 + 1] - cy;
                double pz = pos[v * 3 + 2] - cz;
                half = Math.max(half, Math.abs(px * fx + py * fy + pz * fz));
                high = Math.max(high, Math.abs(px * ux + py * uy + pz * uz));
            }
            double len = half * 1.05;
            double tall = Math.min(high * 0.8, len * 0.52);
            Frame f = new Frame(cx + nx * OUT, cy + ny * OUT, cz + nz * OUT, fx * len, fy * len, fz * len, ux * tall, uy * tall, uz * tall,
                nx * OUT, ny * OUT, nz * OUT);
            count = eye(f, blink, tris, cols, count);
        }
        return count;
    }

    /** One eye's frame: its middle, its half-length toward the beak, its half-height up, and a hair out from the head. */
    record Frame(double cx, double cy, double cz, double ax, double ay, double az, double bx, double by, double bz, double ox, double oy,
                 double oz) {
        void at(double s, double t, double out, double[] p) {
            p[0] = this.cx + this.ax * s + this.bx * t + this.ox * out;
            p[1] = this.cy + this.ay * s + this.by * t + this.oy * out;
            p[2] = this.cz + this.az * s + this.bz * t + this.oz * out;
        }
    }

    /** Its top edge at {@code s} (-1 the outer corner, 1 the inner, by the beak): high outside, cut hard down toward the beak. */
    static double top(double s) {
        double c = Math.max(0.0, 1.0 - s * s);
        return Math.pow(c, 0.6) * (0.9 - 0.45 * (s + 1.0) / 2.0) - 0.3 * s;
    }

    /** Its bottom edge at {@code s}: a shallow curve, rising to the inner corner. */
    static double bottom(double s) {
        double c = Math.max(0.0, 1.0 - s * s);
        return -0.6 * Math.pow(c, 0.8) + 0.12 * s;
    }

    static int eye(Frame f, float blink, float[] tris, float[] cols, int count) {
        double[] a = new double[3];
        double[] b = new double[3];
        double[] c = new double[3];
        double[] e = new double[3];
        // the iris: molten amber, gold at its heart and flame-orange to its rim
        for (int i = 0; i < ALONG; i++) {
            double s0 = -1.0 + 2.0 * i / ALONG;
            double s1 = -1.0 + 2.0 * (i + 1) / ALONG;
            f.at(s0, bottom(s0), 1.0, a);
            f.at(s1, bottom(s1), 1.0, b);
            f.at(s1, top(s1), 1.0, c);
            f.at(s0, top(s0), 1.0, e);
            float[] c0 = mix(AMBER, FLAME, (float) Math.min(1.0, Math.abs(s0 + 0.05) * 1.1));
            float[] c1 = mix(AMBER, FLAME, (float) Math.min(1.0, Math.abs(s1 + 0.05) * 1.1));
            count = quad(tris, cols, count, a, b, c, e, c0, c1, c1, c0);
        }
        // its slit pupil, a hair before the iris
        double mid = -0.06;
        double pt = top(mid) * 0.92;
        double pb = bottom(mid) * 0.92;
        double w = 0.085;
        f.at(mid, pt, 1.5, a);
        f.at(mid + w, (pt + pb) / 2, 1.5, b);
        f.at(mid, pb, 1.5, c);
        f.at(mid - w, (pt + pb) / 2, 1.5, e);
        count = quad(tris, cols, count, a, b, c, e, PUPIL, PUPIL, PUPIL, PUPIL);
        // a glint up and out from the pupil
        f.at(-0.32, top(-0.32) * 0.62, 2.0, a);
        f.at(-0.24, top(-0.24) * 0.5, 2.0, b);
        f.at(-0.32, top(-0.32) * 0.38, 2.0, c);
        f.at(-0.4, top(-0.4) * 0.5, 2.0, e);
        count = quad(tris, cols, count, a, b, c, e, GLINT, GLINT, GLINT, GLINT);
        // the lids: shut from the top down as it blinks
        if (blink > 0.0F) {
            for (int i = 0; i < ALONG; i++) {
                double s0 = -1.0 + 2.0 * i / ALONG;
                double s1 = -1.0 + 2.0 * (i + 1) / ALONG;
                double l0 = top(s0) - (top(s0) - bottom(s0)) * blink;
                double l1 = top(s1) - (top(s1) - bottom(s1)) * blink;
                f.at(s0, l0 - 0.02, 2.5, a);
                f.at(s1, l1 - 0.02, 2.5, b);
                f.at(s1, top(s1) + 0.02, 2.5, c);
                f.at(s0, top(s0) + 0.02, 2.5, e);
                count = quad(tris, cols, count, a, b, c, e, LID, LID, LID, LID);
            }
        }
        // the brow: a dark wedge along the top, thick toward the beak and running on past the inner corner, down
        for (int i = 0; i < ALONG + 3; i++) {
            double s0 = -1.1 + 2.5 * i / (ALONG + 3);
            double s1 = -1.1 + 2.5 * (i + 1) / (ALONG + 3);
            double t0 = top(Math.max(-1.0, Math.min(1.0, s0))) - (s0 > 1.0 ? (s0 - 1.0) * 1.1 : 0.0);
            double t1 = top(Math.max(-1.0, Math.min(1.0, s1))) - (s1 > 1.0 ? (s1 - 1.0) * 1.1 : 0.0);
            double k0 = 0.14 + 0.5 * Math.max(0.0, Math.min(1.2, (s0 + 1.0) / 2.0));
            double k1 = 0.14 + 0.5 * Math.max(0.0, Math.min(1.2, (s1 + 1.0) / 2.0));
            f.at(s0, t0 - 0.03, 3.0, a);
            f.at(s1, t1 - 0.03, 3.0, b);
            f.at(s1, t1 + k1, 3.0, c);
            f.at(s0, t0 + k0, 3.0, e);
            count = quad(tris, cols, count, a, b, c, e, BROW, BROW, BROW, BROW);
        }
        // a dark rim under it
        for (int i = 0; i < ALONG; i++) {
            double s0 = -1.0 + 2.0 * i / ALONG;
            double s1 = -1.0 + 2.0 * (i + 1) / ALONG;
            f.at(s0, bottom(s0) - 0.09, 3.0, a);
            f.at(s1, bottom(s1) - 0.09, 3.0, b);
            f.at(s1, bottom(s1) + 0.02, 3.0, c);
            f.at(s0, bottom(s0) + 0.02, 3.0, e);
            count = quad(tris, cols, count, a, b, c, e, BROW, BROW, BROW, BROW);
        }
        return count;
    }

    static float[] mix(float[] a, float[] b, float t) {
        return new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    /** Two triangles of a quad a, b, c, d (its corners' colours). */
    static int quad(float[] tris, float[] cols, int count, double[] a, double[] b, double[] c, double[] d, float[] ca, float[] cb, float[] cc,
                    float[] cd) {
        count = tri(tris, cols, count, a, b, c, ca, cb, cc);
        return tri(tris, cols, count, a, c, d, ca, cc, cd);
    }

    static int tri(float[] tris, float[] cols, int count, double[] a, double[] b, double[] c, float[] ca, float[] cb, float[] cc) {
        if (count >= MOST) {
            return count;
        }
        int o = count * 9;
        double[][] p = {a, b, c};
        float[][] col = {ca, cb, cc};
        for (int k = 0; k < 3; k++) {
            for (int r = 0; r < 3; r++) {
                tris[o + k * 3 + r] = (float) p[k][r];
                cols[o + k * 3 + r] = col[k][r];
            }
        }
        return count + 1;
    }
}
