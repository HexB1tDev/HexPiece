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
package com.hexhaki.piece.yami;

/**
 * The cloth thrown over the two of the theft's scene ({@link TremorScenes}): a sheet of points held together by threads that do not stretch,
 * in the scene's own frame (pure; every client works its own out, the previews the same one). It bursts out of the thief's hand and opens over
 * them ({@link #opens}), then it is nothing but cloth: it falls, lies over their heads and shoulders, heaps on the ground, is struck from
 * beneath and blown off.
 */
public final class Blanket {
    public static final String PICTURE = "textures/piece/blanket.png";
    /** Points a side, and how long a side is. */
    static final int N = 27;
    static final double SIDE = 5.5;
    private static final double GAP = SIDE / (N - 1);
    private static final int STEPS = 4;
    private static final int ROUNDS = 7;
    private static final double FALLS = 0.062;
    /** How long it takes to open over them. */
    private static final int OPENS = 17;
    /** Gone this long after it was blown off. */
    static final int GONE = 17;

    /** How high the ground is at x, z of the scene. */
    public interface Ground {
        double at(double x, double z);
    }

    /** A piece of it: four corners (x, y, z), where each is on the picture, their colours and how much light is in each (0 to 1). */
    public interface Sink {
        void quad(double[] xyz, float[] uv, int[] rgb, double[] lit, double alpha);
    }

    private final double[] now = new double[N * N * 3];
    private final double[] was = new double[N * N * 3];
    /** As it was the tick before, for the frames between. */
    private final double[] before = new double[N * N * 3];
    private final double[] floor = new double[N * N];
    private final Ground ground;
    private int age = -1;

    public Blanket(Ground ground) {
        this.ground = ground;
    }

    public int age() {
        return this.age;
    }

    public boolean there(double t) {
        return this.age >= 0 && t >= TremorScenes.THROW && t < TremorScenes.OFF + GONE;
    }

    /** On to tick {@code t} of the scene. */
    public void to(int t) {
        if (t < TremorScenes.THROW) {
            return;
        }
        if (this.age < 0) {
            this.age = TremorScenes.THROW;
            opens(0.0, this.now);
            System.arraycopy(this.now, 0, this.was, 0, this.now.length);
            System.arraycopy(this.now, 0, this.before, 0, this.now.length);
        }
        for (; this.age < t; this.age++) {
            System.arraycopy(this.now, 0, this.before, 0, this.now.length);
            this.step(this.age + 1);
        }
    }

    // ------------------------------------------------------------------------------------------------------ out of the hand

    /** Out of the thief's hand, the edge that goes over the other one first, the rest after it, rippling, to a roof over the two. */
    private static void opens(double t, double[] out) {
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                double u = 2.0 * j / (N - 1) - 1.0;
                double v = 2.0 * i / (N - 1) - 1.0;
                double k = Math.max(0.0, Math.min(1.0, (t - 5.5 * (v + 1.0) * 0.5 - 1.2 * Math.abs(u)) / (OPENS - 6.7)));
                double e = 1.0 - Math.pow(1.0 - k, 2.4);
                double over = Math.sin(Math.PI * k);
                double ripple = (0.16 * Math.sin(v * 7.0 - t * 0.9 + u * 2.0) + 0.1 * Math.sin(u * 8.0 + t * 0.7)) * (0.3 + 0.7 * e);
                double tx = u * SIDE * 0.47;
                double ty = 2.95 - 0.35 * (u * u + v * v) + ripple;
                double tz = 0.55 + v * SIDE * 0.47;
                double hx = -0.55 + 0.25 * u;
                double hy = 1.1 + 0.1 * v + 0.05 * Math.sin(u * 20.0);
                double hz = TremorScenes.THIEF - 0.35 + 0.12 * v;
                int at = (i * N + j) * 3;
                out[at] = hx + (tx - hx) * e;
                out[at + 1] = hy + (ty - hy) * e + 0.75 * over * (1.0 - 0.35 * (v + 1.0));
                out[at + 2] = hz + (tz - hz) * e;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ cloth

    private void step(int t) {
        if (t <= TremorScenes.THROW + OPENS) {
            System.arraycopy(this.now, 0, this.was, 0, this.now.length);
            opens(t - TremorScenes.THROW, this.now);
            if (t == TremorScenes.THROW + OPENS) {
                for (int i = 0; i < N * N; i++) {
                    this.floor[i] = this.ground.at(this.now[i * 3], this.now[i * 3 + 2]);
                    for (int k = 0; k < 3; k++) { // (a step of the cloth is a part of a tick)
                        this.was[i * 3 + k] = this.now[i * 3 + k] - (this.now[i * 3 + k] - this.was[i * 3 + k]) / STEPS * (k == 1 ? 0.3 : 0.6);
                    }
                }
            }
            return;
        }
        if (t == TremorScenes.OFF) {
            this.blown();
        }
        boolean loose = t >= TremorScenes.OFF;
        for (int s = 1; s <= STEPS; s++) {
            double at = t - 1 + (double) s / STEPS;
            double drag = loose ? 0.985 : 0.965;
            for (int i = 0; i < N * N; i++) {
                int a = i * 3;
                for (int k = 0; k < 3; k++) {
                    double p = this.now[a + k];
                    this.now[a + k] = p + (p - this.was[a + k]) * drag - (k == 1 ? (loose ? 0.5 : 1.0) * FALLS / (STEPS * STEPS) : 0.0);
                    this.was[a + k] = p;
                }
            }
            this.beneath(at);
            for (int round = 0; round < ROUNDS; round++) {
                this.threads((round & 1) == 1);
                this.lies(loose, round == ROUNDS - 1);
            }
        }
        if ((t & 1) == 0) {
            for (int i = 0; i < N * N; i++) {
                this.floor[i] = this.ground.at(this.now[i * 3], this.now[i * 3 + 2]);
            }
        }
    }

    /** Blown off them: up and out from the one who stands there. */
    private void blown() {
        for (int i = 0; i < N * N; i++) {
            int a = i * 3;
            double x = this.now[a];
            double y = this.now[a + 1] - 0.4;
            double z = this.now[a + 2] - TremorScenes.STANDS;
            double l = Math.max(0.5, Math.sqrt(x * x + y * y + z * z));
            double push = 0.30 / Math.sqrt(l);
            this.was[a] = this.now[a] - x / l * push;
            this.was[a + 1] = this.now[a + 1] - (0.24 + 0.18 * Math.max(0.0, y) / l + 0.05 * Math.sin(i * 1.7));
            this.was[a + 2] = this.now[a + 2] - (z / l * push - 0.10);
        }
    }

    /** Every thread once, from one corner or from the other. */
    private void threads(boolean back) {
        for (int m = 0; m < N; m++) {
            for (int n = 0; n < N; n++) {
                int i = back ? N - 1 - m : m;
                int j = back ? N - 1 - n : n;
                int a = i * N + j;
                if (j + 1 < N) {
                    this.thread(a, a + 1, GAP, 0.5);
                }
                if (i + 1 < N) {
                    this.thread(a, a + N, GAP, 0.5);
                    if (j + 1 < N) {
                        this.thread(a, a + N + 1, GAP * Math.sqrt(2.0), 0.2);
                        this.thread(a + 1, a + N, GAP * Math.sqrt(2.0), 0.2);
                    }
                }
                if (j + 2 < N) { // (it does not fold sharper than cloth does)
                    this.stiff(a, a + 2, GAP * 1.35);
                }
                if (i + 2 < N) {
                    this.stiff(a, a + 2 * N, GAP * 1.35);
                }
            }
        }
    }

    private void thread(int i, int j, double rest, double give) {
        int a = i * 3;
        int b = j * 3;
        double dx = this.now[b] - this.now[a];
        double dy = this.now[b + 1] - this.now[a + 1];
        double dz = this.now[b + 2] - this.now[a + 2];
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1.0E-9) {
            return;
        }
        double k = (l - rest) / l * give;
        this.now[a] += dx * k;
        this.now[a + 1] += dy * k;
        this.now[a + 2] += dz * k;
        this.now[b] -= dx * k;
        this.now[b + 1] -= dy * k;
        this.now[b + 2] -= dz * k;
    }

    private void stiff(int i, int j, double least) {
        int a = i * 3;
        int b = j * 3;
        double dx = this.now[b] - this.now[a];
        double dy = this.now[b + 1] - this.now[a + 1];
        double dz = this.now[b + 2] - this.now[a + 2];
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < least && l > 1.0E-9) {
            this.thread(i, j, least, 0.12);
        }
    }

    // ------------------------------------------------------------------------------------------------------ what is under it

    /** How hard something beneath it strikes it from within at {@code t}, and where from: {x, y, z, radius}, or radius 0. */
    private static void struck(double t, int which, double[] out) {
        out[3] = 0.0;
        if (t < TremorScenes.COVERED || t >= TremorScenes.STILL) {
            return;
        }
        // fists and elbows, one after another, here and there
        double every = 7.0;
        double own = t + which * every * 0.5;
        int n = (int) Math.floor(own / every);
        double k = own / every - n;
        double a = (n * 2.39996 + which * 1.7) % (Math.PI * 2.0);
        double out1 = Math.sin(Math.PI * Math.min(1.0, k * 1.5));
        double far = 0.28 + 0.42 * out1;
        out[0] = Math.cos(a) * far;
        out[1] = 1.0 + 0.6 * Math.sin(n * 1.3 + which);
        out[2] = (n % 2 == 0 ? 0.0 : 0.95) + Math.sin(a) * far;
        out[3] = 0.30;
    }

    private final double[] hit = new double[4];
    private final double[] other = new double[4];
    private double swell;
    private double leansX;
    private double leansZ;
    private double thief;

    /** What is beneath it at {@code t}, and how it moves there. */
    private void beneath(double t) {
        struck(t, 0, this.hit);
        struck(t, 1, this.other);
        this.swell = 0.0;
        for (int i = 0; i < TremorScenes.BEATS.length; i++) {
            double since = t - TremorScenes.BEATS[i];
            if (since >= 0.0 && since < 5.0) {
                this.swell = Math.max(this.swell, (0.38 + 0.13 * i) * Math.sin(Math.PI * Math.min(1.0, since / 5.0)));
            }
        }
        double alive = t >= TremorScenes.COVERED && t < TremorScenes.STILL ? 1.0 : 0.0;
        this.leansX = 0.10 * alive * Math.sin(t * 1.9);
        this.leansZ = 0.08 * alive * Math.sin(t * 1.3 + 1.0);
        this.thief = TremorScenes.thief(t);
    }

    private void lies(boolean loose, boolean last) {
        for (int i = 0; i < N * N; i++) {
            int a = i * 3;
            if (!loose) {
                this.round(a, this.leansX, this.leansZ, last);
                this.round(a, -this.leansX, this.thief - this.leansZ, last);
                if (this.hit[3] > 0.0) {
                    this.ball(a, this.hit[0], this.hit[1], this.hit[2], this.hit[3], last);
                }
                if (this.other[3] > 0.0) {
                    this.ball(a, this.other[0], this.other[1], this.other[2], this.other[3], last);
                }
                if (this.swell > 0.0) {
                    this.ball(a, 0.0, 1.05, 0.5, 0.9 + this.swell, last);
                }
            }
            double low = this.floor[i] + 0.05;
            if (this.now[a + 1] < low) {
                this.now[a + 1] = low;
                if (last) {
                    this.was[a] += (this.now[a] - this.was[a]) * 0.7;
                    this.was[a + 2] += (this.now[a + 2] - this.was[a + 2]) * 0.7;
                    this.was[a + 1] = low;
                }
            }
        }
    }

    /** Kept off somebody who stands at {@code x}, {@code z}: their head, and their body under it. */
    private void round(int a, double x, double z, boolean last) {
        this.ball(a, x, 1.60, z, 0.38, last);
        double dx = this.now[a] - x;
        double dz = this.now[a + 2] - z;
        double y = this.now[a + 1];
        double r = y > 1.15 ? 0.40 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow((y - 1.15) / 0.34, 2))) : 0.40;
        double l = Math.sqrt(dx * dx + dz * dz);
        if (y < 1.49 && l < r && l > 1.0E-9) {
            this.now[a] = x + dx / l * r;
            this.now[a + 2] = z + dz / l * r;
        }
    }

    private void ball(int a, double x, double y, double z, double r, boolean last) {
        double dx = this.now[a] - x;
        double dy = this.now[a + 1] - y;
        double dz = this.now[a + 2] - z;
        double l2 = dx * dx + dy * dy + dz * dz;
        if (l2 >= r * r || l2 < 1.0E-12) {
            return;
        }
        double k = r / Math.sqrt(l2);
        this.now[a] = x + dx * k;
        this.now[a + 1] = y + dy * k;
        this.now[a + 2] = z + dz * k;
        for (int i = 0; last && i < 3; i++) { // it clings to what it lies on
            this.was[a + i] += (this.now[a + i] - this.was[a + i]) * 0.8;
        }
    }

    // ------------------------------------------------------------------------------------------------------ seen

    private static final int DEEP = 0x0D0A12;
    private static final int CLOTH = 0x322B3D;
    private static final int SHEEN = 0x766D8C;
    private static final int LIGHT = 0xC8F4FF;

    /**
     * {@code t} ticks into the scene ({@code partial} of it past the last whole one), {@code alpha} as it goes. {@code light}: how much light
     * is beneath it ({@link TremorScenes#light}), seen through the weave.
     */
    public void draw(Sink sink, double partial, double light, double alpha) {
        int n = N * N;
        double[] p = new double[n * 3];
        for (int i = 0; i < p.length; i++) {
            p[i] = this.before[i] + (this.now[i] - this.before[i]) * partial;
        }
        int[] rgb = new int[n];
        double[] lit = new double[n];
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                int a = i * N + j;
                int l = (i * N + Math.max(0, j - 1)) * 3;
                int r = (i * N + Math.min(N - 1, j + 1)) * 3;
                int u = (Math.max(0, i - 1) * N + j) * 3;
                int d = (Math.min(N - 1, i + 1) * N + j) * 3;
                double ax = p[r] - p[l];
                double ay = p[r + 1] - p[l + 1];
                double az = p[r + 2] - p[l + 2];
                double bx = p[d] - p[u];
                double by = p[d + 1] - p[u + 1];
                double bz = p[d + 2] - p[u + 2];
                double nx = by * az - bz * ay;
                double ny = bz * ax - bx * az;
                double nz = bx * ay - by * ax;
                double m = Math.max(1.0E-9, Math.sqrt(nx * nx + ny * ny + nz * nz));
                nx /= m;
                ny /= m;
                nz /= m;
                // a hollow in the cloth is darker than a ridge: how far the point lies under its neighbours, along the way it faces
                double hx = (p[l] + p[r] + p[u] + p[d]) * 0.25 - p[a * 3];
                double hy = (p[l + 1] + p[r + 1] + p[u + 1] + p[d + 1]) * 0.25 - p[a * 3 + 1];
                double hz = (p[l + 2] + p[r + 2] + p[u + 2] + p[d + 2]) * 0.25 - p[a * 3 + 2];
                double hollow = (hx * nx + hy * ny + hz * nz) / GAP;
                double lamp = Math.max(0.0, 0.30 * nx + 0.80 * ny + 0.52 * nz);
                double back = Math.max(0.0, -0.55 * nx + 0.35 * ny - 0.75 * nz);
                double shade = 0.16 + 0.66 * lamp + 0.22 * back - 1.5 * hollow;
                shade = Math.max(0.0, Math.min(1.0, shade));
                int c = shade < 0.6 ? mix(DEEP, CLOTH, shade / 0.6) : mix(CLOTH, SHEEN, (shade - 0.6) / 0.4 * 0.75);
                if (light > 0.0) {
                    double x = p[a * 3];
                    double y = p[a * 3 + 1] - 1.0;
                    double z = p[a * 3 + 2] - 0.5;
                    double near = Math.exp(-(x * x + y * y * 0.8 + z * z) * 0.42);
                    double k = Math.min(1.0, light * near * (0.75 + 0.9 * Math.max(0.0, hollow) + 0.25 * Math.sin(i * 1.9 + j * 2.7)));
                    c = mix(c, LIGHT, k * 0.8);
                    lit[a] = k;
                }
                rgb[a] = c;
            }
        }
        double[] xyz = new double[12];
        float[] uv = new float[8];
        int[] of = new int[4];
        double[] glow = new double[4];
        for (int i = 0; i + 1 < N; i++) {
            for (int j = 0; j + 1 < N; j++) {
                int[] at = {i * N + j, i * N + j + 1, (i + 1) * N + j + 1, (i + 1) * N + j};
                for (int k = 0; k < 4; k++) {
                    System.arraycopy(p, at[k] * 3, xyz, k * 3, 3);
                    uv[k * 2] = (float) (at[k] % N) / (N - 1);
                    uv[k * 2 + 1] = (float) (at[k] / N) / (N - 1);
                    of[k] = rgb[at[k]];
                    glow[k] = lit[at[k]];
                }
                sink.quad(xyz, uv, of, glow, alpha);
            }
        }
    }

    /** How much of it is left {@code t} ticks into the scene. */
    public static double left(double t) {
        return Math.max(0.0, Math.min(1.0, (TremorScenes.OFF + GONE - t) / 7.0));
    }

    private static int mix(int a, int b, double k) {
        int out = 0;
        for (int s = 0; s < 24; s += 8) {
            out |= (int) Math.round((a >> s & 255) + ((b >> s & 255) - (a >> s & 255)) * Math.max(0.0, Math.min(1.0, k))) << s;
        }
        return out;
    }
}
