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
import com.hexhaki.piece.matter.Matter;
import com.hexhaki.piece.mera.FlameArt;
import com.hexhaki.piece.mera.MeraArt;

/**
 * What mochi does when it moves: the crown it throws up where something strikes it ({@link #crown}), the drops that fly off it on strings
 * that thin and snap ({@link #splash}), the bun that closes over somebody ({@link #bud}), the horns it grows ({@link #talon}), and how it
 * browns, cracks and glows over a fire ({@link #toast}). With it the fire on it ({@link #wreath}), its blast ({@link #blast}), the awakened
 * Haki ({@link #will}) and the wind of its swing ({@link #wake}). Every place is relative to the eye, ages are in ticks, sizes in blocks;
 * dough is solid and lit as {@link MochiArt} lights it. Pure.
 */
public final class Dough {
    private Dough() {
    }

    /** The air the dough moves, the awakened Haki, the dust of a blow on the ground, the mace's crimson Haki. */
    public static final Matter CREAM = new Matter(0x9C8F9E, 0xB9ACB8, 0xD2C7CE, 0xE4DBDD, 0xF1EAE6, 0xF9F4EC, 0xFFFBF2, 0xFFFEFA, 0xFFFFFF);
    public static final Matter WILL = new Matter(0x2A0A3C, 0x4A1266, 0x74209A, 0xA534C4, 0xD24CE0, 0xF070EE, 0xFF9CF6, 0xFFCFFB, 0xFFF6FF);
    public static final Matter DUST = new Matter(0x6E6353, 0x887C6A, 0xA09380, 0xB4A896, 0xC6BBAA, 0xD5CCBD, 0xE3DBCF, 0xEFE9E0, 0xF8F5EF);
    public static final Matter CRIMSON = new Matter(0x14040A, 0x33060F, 0x5E0A18, 0x8E1020, 0xC01A28, 0xE83A40, 0xFF6E68, 0xFFB0A4, 0xFFF0EA);

    private static final double TURN = Math.PI * 2.0;
    private static final double GOLDEN = Math.PI * (3.0 - Math.sqrt(5.0));
    /** How fast a drop falls (blocks a tick, each tick). */
    static final double FALL = 0.05;

    static double clamp(double v) {
        return Matter.clamp(v);
    }

    static double smooth(double v) {
        return Matter.smooth(v);
    }

    static double ease(double v) {
        return Matter.ease(v);
    }

    static double rnd(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    // ------------------------------------------------------------------------------------------------------ a sheet of dough

    private static final int ROWS = 52;
    private static final int COLS = 64;
    private static final double[] P = new double[(ROWS + 1) * (COLS + 1) * 3];
    private static final int[] C = new int[(ROWS + 1) * (COLS + 1)];
    /** Each corner's unit normal, and whether it is lit yet (only what is drawn is). */
    private static final double[] N = new double[(ROWS + 1) * (COLS + 1) * 3];
    private static final boolean[] LIT = new boolean[(ROWS + 1) * (COLS + 1)];
    private static final boolean[] AWAY = new boolean[(ROWS + 1) * (COLS + 1)];

    /** How the sheet in {@link #P} is coloured at the corner {@code at} on top of the light on it. */
    @FunctionalInterface
    interface Tint {
        int at(int row, int col, int rgb);
    }

    static void put(int cols, int row, int col, double x, double y, double z) {
        int at = (row * (cols + 1) + col) * 3;
        P[at] = x;
        P[at + 1] = y;
        P[at + 2] = z;
    }

    /**
     * The points in {@link #P} ({@code rows} by {@code cols} cells) as one smooth skin of dough, each corner lit by the lie of the skin round
     * it; {@code round}: its last column is its first again.
     */
    static void skin(FireMesh.Sink sink, int rows, int cols, boolean round, int[] bands, Tint tint) {
        skin(sink, rows, cols, round, bands, tint, 1.0);
    }

    /** As above, its slopes lit {@code relief} times as steep as they are: a sheet lying on the ground still shows every fold and lip of it. */
    static void skin(FireMesh.Sink sink, int rows, int cols, boolean round, int[] bands, Tint tint, double relief) {
        skin(sink, rows, cols, round, bands, tint, relief, 0);
    }

    /**
     * As above; {@code out} not 0: a closed body, whose far side is never seen and never drawn (1: the lie of its skin, row over column, points
     * out of it, -1: into it).
     */
    static void skin(FireMesh.Sink sink, int rows, int cols, boolean round, int[] bands, Tint tint, double relief, int out) {
        int w = cols + 1;
        for (int j = 0; j <= rows; j++) {
            for (int i = 0; i <= cols; i++) {
                int up = (Math.min(rows, j + 1) * w + i) * 3;
                int down = (Math.max(0, j - 1) * w + i) * 3;
                int next = (j * w + (i < cols ? i + 1 : round ? 1 : cols)) * 3;
                int back = (j * w + (i > 0 ? i - 1 : round ? cols - 1 : 0)) * 3;
                double ax = P[up] - P[down];
                double ay = P[up + 1] - P[down + 1];
                double az = P[up + 2] - P[down + 2];
                double bx = P[next] - P[back];
                double by = P[next + 1] - P[back + 1];
                double bz = P[next + 2] - P[back + 2];
                double nx = ay * bz - az * by;
                double ny = az * bx - ax * bz;
                double nz = ax * by - ay * bx;
                nx *= relief;
                nz *= relief;
                double nl = Math.sqrt(nx * nx + ny * ny + nz * nz);
                int at = j * w + i;
                double x = P[at * 3];
                double y = P[at * 3 + 1];
                double z = P[at * 3 + 2];
                if (nl < 1.0E-9) {
                    nx = 0.0;
                    ny = 1.0;
                    nz = 0.0;
                    nl = 1.0;
                }
                AWAY[at] = out != 0 && (nx * x + ny * y + nz * z) * out > nl * 0.02;
                LIT[at] = false;
                N[at * 3] = nx / nl;
                N[at * 3 + 1] = ny / nl;
                N[at * 3 + 2] = nz / nl;
            }
        }
        for (int j = 0; j < rows; j++) {
            for (int i = 0; i < cols; i++) {
                int a = j * w + i;
                int d = a + w;
                if (AWAY[a] && AWAY[a + 1] && AWAY[d] && AWAY[d + 1]) {
                    continue;
                }
                light(a, j, i, bands, tint);
                light(a + 1, j, i + 1, bands, tint);
                light(d, j + 1, i, bands, tint);
                light(d + 1, j + 1, i + 1, bands, tint);
                FireMesh.quad(sink, P[a * 3], P[a * 3 + 1], P[a * 3 + 2], C[a], P[a * 3 + 3], P[a * 3 + 4], P[a * 3 + 5], C[a + 1], P[d * 3 + 3], P[d * 3 + 4], P[d * 3 + 5], C[d + 1],
                    P[d * 3], P[d * 3 + 1], P[d * 3 + 2], C[d]);
            }
        }
    }

    private static void light(int at, int row, int col, int[] bands, Tint tint) {
        if (LIT[at]) {
            return;
        }
        LIT[at] = true;
        int c = MochiArt.shade(P[at * 3], P[at * 3 + 1], P[at * 3 + 2], N[at * 3], N[at * 3 + 1], N[at * 3 + 2], bands, 1.0);
        C[at] = tint == null ? c : FireMesh.argb(1.0, tint.at(row, col, c & 0xFFFFFF));
    }

    // ------------------------------------------------------------------------------------------------------ drops and splashes

    private static final double[] AXES = new double[6];

    /** A drop of dough {@code r} across at (x, y, z), flying along (dx, dy, dz): round in front, drawn out {@code tail} times as long behind. */
    static void drop(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double r, double tail, int[] bands) {
        double far = Math.sqrt(x * x + y * y + z * z);
        double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (r < 0.012 || r < far * 0.0012 || dl < 1.0E-9) {
            return;
        }
        dx /= dl;
        dy /= dl;
        dz /= dl;
        FireMesh.basis(dx, dy, dz, AXES);
        double seen = r / Math.max(0.5, far) * FireMesh.quality;
        int cols = seen > 0.05 ? 10 : seen > 0.015 ? 7 : 5;
        int rows = seen > 0.05 ? 8 : 5;
        for (int j = 0; j <= rows; j++) {
            double t = (double) j / rows;
            double turn = Math.PI * t;
            double along = -Math.cos(turn) * r;
            double wide = Math.sin(turn) * r;
            if (t < 0.5) {
                along *= 1.0 + tail * 2.0 * Math.pow(1.0 - t * 2.0, 1.4);
                wide *= 0.4 + 0.6 * t * 2.0;
            }
            for (int i = 0; i <= cols; i++) {
                double a = TURN * i / cols;
                double c = Math.cos(a) * wide;
                double s = Math.sin(a) * wide;
                put(cols, j, i, x + dx * along + AXES[0] * c + AXES[3] * s, y + dy * along + AXES[1] * c + AXES[4] * s, z + dz * along + AXES[2] * c + AXES[5] * s);
            }
        }
        skin(sink, rows, cols, true, bands, null, 1.0, -1);
    }

    /**
     * Drops thrown off (x, y, z) round the unit way (nx, ny, nz), {@code size} the blow's: each on its own arc, drawn out along its flight and
     * strung to where it came from until the string snaps, falling onto the ground at {@code ground} (not a number: none near), where it lies
     * flat a moment; {@code life} ticks.
     */
    public static void splash(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double size, int most, double ground, double age, double life, int[] bands,
        int seed) {
        double u = age / life;
        if (u < 0.0 || u >= 1.0 || size < 0.02) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(nx, ny, nz, b);
        int n = Matter.count(most, Math.max(3, most / 2));
        double left = 1.0 - smooth((u - 0.6) / 0.4);
        for (int i = 0; i < n; i++) {
            double a = TURN * (i + 0.7 * rnd(seed, i)) / n;
            double open = 0.45 + 0.75 * rnd(seed, i + 40);
            double c = Math.cos(a) * open;
            double s = Math.sin(a) * open;
            double speed = (0.08 + 0.1 * rnd(seed, i + 80)) * Math.sqrt(size) * 1.6;
            double vx = (nx + b[0] * c + b[3] * s) * speed;
            double vy = (ny + b[1] * c + b[4] * s) * speed + 0.03;
            double vz = (nz + b[2] * c + b[5] * s) * speed;
            double r = size * (0.07 + 0.08 * rnd(seed, i + 120) * rnd(seed, i + 121)) * left;
            double t = age;
            if (!Double.isNaN(ground) && y > ground) {
                double land = (vy + Math.sqrt(vy * vy + 2.0 * FALL * (y - ground))) / FALL;
                if (t > land) {
                    // (landed: a round of dough on the ground, sinking away)
                    double flat = 1.0 + 0.8 * ease((t - land) / 3.0);
                    double lx = x + vx * land;
                    double lz = z + vz * land;
                    MochiArt.blob(sink, lx, ground + 0.02, lz, 1, 0, 0, 0, 1, 0, r * flat * 1.2, r * 0.4 / flat, r * flat, 0.95, 0.12, 0.0, seed + i, bands, 1.0);
                    continue;
                }
            }
            double px = x + vx * t;
            double py = y + vy * t - 0.5 * FALL * t * t;
            double pz = z + vz * t;
            double wy = vy - FALL * t;
            double fast = Math.sqrt(vx * vx + wy * wy + vz * vz);
            drop(sink, px, py, pz, vx, wy, vz, r, Math.min(1.6, fast * 6.0), bands);
            double thread = 1.0 - u / 0.32;
            if (i % 2 == 0 && thread > 0.05) {
                MochiArt.tubeBegin();
                for (int k = 0; k <= 4; k++) {
                    double f = k / 4.0;
                    double back = t * f;
                    double thin = Math.abs(f - 0.45) * 1.5 + 0.12;
                    MochiArt.tubePoint(x + vx * back, y + vy * back - 0.5 * FALL * back * back, z + vz * back, r * 0.7 * thin * Math.sqrt(thread) + 0.004);
                }
                MochiArt.tube(sink, 6, bands, 0.0, 0.0);
            }
        }
    }

    /** How long a crown stands. */
    public static final double CROWN_LIFE = 11.0;

    /**
     * The crown dough throws up where something strikes it at (x, y, z): a ring of it leaping up round the unit way (nx, ny, nz), its lip drawn
     * out into points, opening as it falls back; {@code size} across.
     */
    public static void crown(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double size, double age, int[] bands, int seed) {
        double u = age / CROWN_LIFE;
        double far = Math.sqrt(x * x + y * y + z * z);
        if (u <= 0.0 || u >= 1.0 || size < far * 0.004) {
            return;
        }
        double seen = size / Math.max(0.6, far) * FireMesh.quality;
        int points = 7 + (int) (rnd(seed, 1) * 3.0);
        int cols = points * (seen > 0.2 ? 7 : seen > 0.06 ? 5 : 3);
        int half = seen > 0.2 ? 7 : 4;
        double leap = u < 0.3 ? ease(u / 0.3) : 1.0 - smooth((u - 0.3) / 0.7);
        double wide = size * (0.28 + 0.5 * ease(u * 1.5));
        double high = size * 0.8 * leap;
        double thick = size * 0.085 * (1.0 - 0.75 * u) * Math.min(1.0, leap * 3.0) + 0.004;
        FireMesh.basis(nx, ny, nz, AXES);
        double[] way = {AXES[0], AXES[1], AXES[2], AXES[3], AXES[4], AXES[5]};
        int rows = half * 2;
        for (int i = 0; i <= cols; i++) {
            double f = (double) (i % cols) / cols * points;
            int k = (int) Math.round(f) % points;
            double a = TURN * f / points;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double ox = way[0] * c + way[3] * s;
            double oy = way[1] * c + way[4] * s;
            double oz = way[2] * c + way[5] * s;
            double beat = 0.5 + 0.5 * Math.cos(TURN * f);
            double tooth = beat * beat * beat * (0.6 + 0.7 * rnd(seed, 10 + k));
            for (int j = 0; j <= rows; j++) {
                double t = 1.0 - Math.abs(j - half) / (double) half;
                double side = j <= half ? 1.0 : -1.0;
                double tall = high * t * (0.55 + 0.85 * tooth * t);
                double out = wide * (0.9 + 0.1 * t + 0.42 * t * t * (0.45 + 0.7 * tooth)) + side * thick * (1.0 - 0.4 * t) * Math.sqrt(Math.max(0.0, 1.0 - t * t * t * t));
                put(cols, j, i, x + ox * out + nx * tall, y + oy * out + ny * tall, z + oz * out + nz * tall);
            }
        }
        // (darker down inside it, where little light reaches)
        skin(sink, rows, cols, true, bands, (row, col, rgb) -> FireMesh.mix(rgb, 0xA89CB2, 0.45 * (row > half ? (double) (row - half) / half : 0.35 * (half - row) / half)), 1.0, -1);
        // a drop about to leave each point
        for (int k = 0; k < points; k++) {
            double a = TURN * k / points;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double tooth = 0.6 + 0.7 * rnd(seed, 10 + k);
            double tall = high * (0.55 + 0.85 * tooth) + size * 0.02;
            double out = wide * (1.0 + 0.42 * (0.45 + 0.7 * tooth));
            drop(sink, x + (way[0] * c + way[3] * s) * out + nx * tall, y + (way[1] * c + way[4] * s) * out + ny * tall, z + (way[2] * c + way[5] * s) * out + nz * tall,
                nx + (way[0] * c + way[3] * s) * 0.7, ny + (way[1] * c + way[4] * s) * 0.7, nz + (way[2] * c + way[5] * s) * 0.7, size * 0.055 * (0.7 + 0.5 * tooth) * Math.min(1.0, leap * 2.0), 0.5, bands);
        }
    }

    /** Something soft landing hard: the crown, the drops off it, a ring of air; {@code size} the blow's. */
    public static void slap(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double size, double ground, double age, double life, int[] bands, int seed) {
        crown(sink, x, y, z, nx, ny, nz, size, age, bands, seed);
        splash(sink, x + nx * size * 0.15, y + ny * size * 0.15, z + nz * size * 0.15, nx, ny, nz, size, 9, ground, age, life, bands, seed + 1);
        double f = age / 8.0;
        if (f < 1.0) {
            CREAM.front(sink, x, y, z, nx, ny, nz, size * (0.4 + 1.5 * ease(f)), size * 0.16, 0.6, 0.75 * (1.0 - f) * (1.0 - f), age, seed);
        }
    }

    // ------------------------------------------------------------------------------------------------------ on the ground

    /** The lie of the ground round a place: read once when something is laid on it, its steps eased into slopes as dough drapes over them. */
    public static final class Lie {
        static final double STEP = 0.5;
        /** The deepest dough hangs over an edge. */
        static final double DROP = -2.5;
        public static final Lie FLAT = new Lie(0.0, (dx, dz) -> 0.0);
        private final int n;
        private final double[] heights;

        /** {@code radius} blocks round the place, {@code floor} the ground's height over it at an offset from it (not a number: none there). */
        public Lie(double radius, java.util.function.DoubleBinaryOperator floor) {
            this.n = (int) Math.ceil(Math.min(16.0, radius) / STEP);
            int w = this.n * 2 + 1;
            this.heights = new double[w * w];
            for (int i = 0; i < w; i++) {
                for (int j = 0; j < w; j++) {
                    double h = floor.applyAsDouble((i - this.n) * STEP + 0.01, (j - this.n) * STEP + 0.01);
                    this.heights[i * w + j] = Double.isNaN(h) ? DROP : Math.max(DROP, h);
                }
            }
        }

        /** The ground's height over the place at ({@code dx}, {@code dz}) from it; past what was read, that of the nearest read. */
        public double at(double dx, double dz) {
            int w = this.n * 2 + 1;
            double i = Math.max(0.0, Math.min(w - 1.0, dx / STEP + this.n));
            double j = Math.max(0.0, Math.min(w - 1.0, dz / STEP + this.n));
            int i0 = (int) Math.min(Math.max(0, w - 2), Math.floor(i));
            int j0 = (int) Math.min(Math.max(0, w - 2), Math.floor(j));
            int i1 = Math.min(w - 1, i0 + 1);
            int j1 = Math.min(w - 1, j0 + 1);
            double a = i - i0;
            double b = j - j0;
            double low = this.heights[i0 * w + j0] * (1.0 - b) + this.heights[i0 * w + j1] * b;
            double high = this.heights[i1 * w + j0] * (1.0 - b) + this.heights[i1 * w + j1] * b;
            return low * (1.0 - a) + high * a;
        }
    }

    /**
     * A puddle of dough on the ground round (x, y, z), {@code radius} round and {@code thick} deep: heaped in its middle, a full rounded lip,
     * its edge never quite round; {@code wave} ticks since something broke through it (negative: nothing did), rings running out over it.
     */
    static void puddle(FireMesh.Sink sink, double x, double y, double z, double radius, double thick, Lie lie, double wave, double age, int seed) {
        double far = Math.sqrt(x * x + y * y + z * z);
        if (radius < 0.05 || thick < 0.004) {
            return;
        }
        double seen = radius / Math.max(1.0, far) * FireMesh.quality;
        int rows = seen > 0.25 ? 12 : 8;
        int cols = seen > 0.25 ? 40 : 24;
        double swell = wave < 0.0 || wave > 26.0 ? 0.0 : (1.0 - wave / 26.0) * Math.min(1.0, wave / 1.5);
        for (int j = 0; j <= rows; j++) {
            double f = 1.0 - Math.pow(1.0 - (double) j / rows, 1.35);
            for (int i = 0; i <= cols; i++) {
                double a = TURN * (i % cols) / cols;
                double edge = radius * (1.0 + 0.09 * Math.sin(3 * a + seed) + 0.05 * Math.sin(7 * a + seed * 1.3 + age * 0.03) + 0.03 * Math.sin(11 * a + seed * 2.1));
                double q = edge * f;
                double cut = Math.sqrt(Math.max(0.0, 1.0 - f * f * f * f));
                double lip = Math.exp(-Math.pow((f - 0.86) / 0.13, 2.0));
                double h = thick * cut * (0.42 + 0.58 * Math.exp(-f * f * 5.0) + 0.3 * lip);
                h += thick * cut * swell * 0.75 * Math.sin(q * 2.6 - wave * 1.1) * Math.exp(-0.18 * Math.abs(q - wave * 0.42));
                double dx = Math.cos(a) * q;
                double dz = Math.sin(a) * q;
                put(cols, j, i, x + dx, y + lie.at(dx, dz) + 0.015 + Math.max(0.4 * thick * cut, h), z + dz);
            }
        }
        skin(sink, rows, cols, true, MochiArt.MOCHI, (row, col, rgb) -> soft(rgb, (row * (cols + 1) + col) * 3, x, z, seed), 2.6);
    }

    /** The point of the sheet at {@code at} in {@link #P} a little darker where the dough lies thinner: soft uneven patches, never one flat white. */
    static int soft(int rgb, int at, double x, double z, int seed) {
        double dx = P[at] - x;
        double dz = P[at + 2] - z;
        double n = 0.5 + 0.5 * FireMesh.noise(dx * 0.55, 0.0, dz * 0.55, seed) + 0.28 * FireMesh.noise(dx * 1.7 + 5.0, 1.0, dz * 1.7, seed + 1);
        return FireMesh.mix(rgb, 0xCBC1D1, 0.62 * smooth(n * 1.25 - 0.35));
    }

    /**
     * Dough climbing somebody held in it at (x, y, z), {@code height} theirs: spread round their feet, drawn up their legs in uneven tongues
     * that cling to them, heaving slowly; {@code there} 0 to 1 how much of it.
     */
    static void cling(FireMesh.Sink sink, double x, double y, double z, double height, double there, double age, int seed) {
        double far = Math.sqrt(x * x + y * y + z * z);
        double seen = 1.0 / Math.max(1.0, far) * FireMesh.quality;
        int rows = seen > 0.08 ? 9 : 6;
        int cols = seen > 0.08 ? 24 : 14;
        double wide = Math.max(0.6, height * 0.36);
        for (int i = 0; i <= cols; i++) {
            double a = TURN * (i % cols) / cols;
            double tongue = 0.5 + 0.5 * Math.sin(a * 5.0 + seed) * (0.6 + 0.4 * Math.sin(a * 2.0 + seed * 1.7));
            double top = height * there * (0.36 + 0.26 * tongue * tongue + 0.02 * Math.sin(age * 0.25 + a * 3.0));
            for (int j = 0; j <= rows; j++) {
                double t = (double) j / rows;
                double foot = Math.pow(1.0 - t, 2.6);
                double r = wide * (0.62 - 0.1 * t + 0.95 * there * foot) * (1.0 + 0.05 * Math.sin(a * 5.0 + seed + 0.6) * (1.0 - t) + 0.03 * Math.sin(age * 0.3 + t * 5.0));
                // (its top edge rolled in against them)
                r *= t > 0.86 ? 1.0 - 0.35 * Math.pow((t - 0.86) / 0.14, 2.0) : 1.0;
                double h = top * Math.pow(t, 1.35);
                put(cols, j, i, x + Math.cos(a) * r, y + 0.02 + h, z + Math.sin(a) * r);
            }
        }
        skin(sink, rows, cols, true, MochiArt.MOCHI, (row, col, rgb) -> FireMesh.mix(rgb, 0xB9AEC2, 0.4 * (0.5 - 0.5 * Math.sin(TURN * 5.0 * (col % cols) / cols + seed)) * (1.0 - 0.6 * row / rows)));
    }

    /** Strings of dough drawn out between (x, y, z) + the places in {@code ends} (six numbers a string: from, to), {@code pull} 0 slack to 1 snapped. */
    static void strings(FireMesh.Sink sink, double x, double y, double z, double[] ends, int count, double thick, double pull) {
        if (pull >= 1.0) {
            return;
        }
        for (int k = 0; k < count; k++) {
            int o = k * 6;
            MochiArt.tubeBegin();
            for (int i = 0; i <= 8; i++) {
                double t = i / 8.0;
                double mid = 4.0 * t * (1.0 - t);
                double sag = 0.35 * mid * (1.0 - pull);
                double r = thick * (1.0 - 0.45 * pull) * (1.0 - mid * (0.55 + 0.42 * pull)) + 0.004;
                MochiArt.tubePoint(x + ends[o] + (ends[o + 3] - ends[o]) * t, y + ends[o + 1] + (ends[o + 4] - ends[o + 1]) * t - sag, z + ends[o + 2] + (ends[o + 5] - ends[o + 2]) * t, r);
            }
            MochiArt.tube(sink, 8, MochiArt.MOCHI, 0.0, 0.0);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the bun

    /** How many folds of dough close over whoever a bun takes. */
    static final int FOLDS = 6;
    private static final double[] AT = new double[2];

    /** A fold's middle line at {@code v} (0 its foot, 1 its tip): how far out and how high, {@code shut} 0 wide open to 1 closed over the top. */
    private static void fold(double v, double radius, double tall, double shut) {
        double openOut = radius * (1.0 + 0.3 * v + 0.35 * v * v);
        double openUp = tall * 0.95 * Math.sin(v * 1.45);
        double a = v * Math.PI * 0.5;
        double shutOut = radius * 1.08 * Math.pow(Math.max(0.0, Math.cos(a)), 0.72) * (1.0 + 0.16 * Math.sin(a * 2.0));
        double shutUp = tall * (Math.pow(Math.sin(a), 0.92) + 0.16 * Math.pow(v, 7.0));
        AT[0] = openOut + (shutOut - openOut) * shut;
        AT[1] = openUp + (shutUp - openUp) * shut;
    }

    /**
     * A bun of dough closing over whoever stands at (x, y, z), {@code radius} round and {@code tall} high: folds that leap out of the ground
     * ({@code rise} 0 to 1 and a little past it), lean in ({@code shut} 0 to 1) and twist together at the top; {@code squeeze} (0 to 1) wrings
     * it, the Haki in it glowing out between its folds.
     */
    public static void bud(FireMesh.Sink sink, double x, double y, double z, double radius, double tall, double rise, double shut, double squeeze, double time, int seed) {
        if (rise < 0.02) {
            return;
        }
        double far = Math.sqrt(x * x + y * y + z * z);
        double seen = radius / Math.max(0.6, far) * FireMesh.quality;
        int rows = seen > 0.15 ? 12 : 8;
        int cols = seen > 0.15 ? 8 : 6;
        double heave = 0.03 * Math.sin(time * 0.7) * (1.0 - squeeze) + 0.05 * squeeze * Math.sin(time * 2.6);
        double r = radius * (1.0 + heave - 0.18 * squeeze);
        double h = tall * (1.0 - 0.6 * heave + 0.06 * squeeze) * rise;
        double glow = smooth(squeeze * 1.2);
        for (int k = 0; k < FOLDS; k++) {
            double own = 0.93 + 0.14 * rnd(seed, k);
            double mid = TURN * k / FOLDS + 0.12 * (rnd(seed, k + 10) - 0.5);
            for (int j = 0; j <= rows; j++) {
                double v = (double) j / rows;
                fold(v, r, h * own, shut);
                double out = AT[0];
                double up = AT[1];
                double open = Math.sqrt(Math.max(0.0, 1.0 - Math.pow(v, 3.2)));
                double half = Math.PI / FOLDS * (1.18 * shut + 1.05 * open * (1.0 - shut));
                double twist = (0.9 + 1.5 * squeeze) * shut * v * v;
                for (int i = 0; i <= cols; i++) {
                    double s = 2.0 * i / cols - 1.0;
                    double a = mid + half * s + twist;
                    // (full in its middle, one edge tucked under the next fold)
                    double full = 0.11 * radius * (1.0 - s * s) * Math.sin(Math.PI * Math.min(1.0, v * 0.86 + 0.14)) - 0.07 * radius * (s > 0.0 ? s * s : 0.0) * shut;
                    double lump = 0.035 * radius * FireMesh.noise(Math.cos(a) * 2.2 + k, v * 3.0 - time * 0.03, Math.sin(a) * 2.2, seed + k);
                    double q = Math.max(0.0, out + full + lump);
                    put(cols, j, i, x + Math.cos(a) * q, y + up - 0.06 * radius, z + Math.sin(a) * q);
                }
            }
            skin(sink, rows, cols, false, MochiArt.MOCHI, glow < 0.02 ? null : (row, col, rgb) -> {
                double s = Math.abs(2.0 * col / cols - 1.0);
                double lit = glow * smooth((s - 0.45) / 0.55);
                return FireMesh.mix(FireMesh.mix(rgb, 0xFFB4F4, 0.35 * glow), 0xF64CEB, 0.85 * lit);
            });
        }
        // the light that comes out between the folds and out of the knot at the top
        if (glow > 0.05 && shut > 0.6) {
            for (int k = 0; k < FOLDS; k++) {
                double mid = TURN * (k + 0.5) / FOLDS;
                double px = 0.0;
                double py = 0.0;
                double pz = 0.0;
                for (int j = 1; j <= 7; j++) {
                    double v = j / 7.0;
                    fold(v, r, h, shut);
                    double a = mid + (0.9 + 1.5 * squeeze) * shut * v * v;
                    double q = AT[0] + 0.09 * radius * Math.sin(Math.PI * v);
                    double qx = x + Math.cos(a) * q;
                    double qy = y + AT[1];
                    double qz = z + Math.sin(a) * q;
                    if (j > 1) {
                        WILL.streak(sink, px, py, pz, qx, qy, qz, 0.1 + 0.1 * glow, 6.2, 0.9 * glow);
                    }
                    px = qx;
                    py = qy;
                    pz = qz;
                }
            }
            double fl = 1.0 - 0.06 / Math.max(0.1, far);
            WILL.flare(sink, x * fl, (y + h * 1.12) * fl, z * fl, radius * (0.4 + 0.5 * glow), 6.0, 0.7 * glow);
        }
    }

    // ------------------------------------------------------------------------------------------------------ horns

    /**
     * A horn of dough: from its foot over its bend to its point (three places each x, y, z in {@code g} from {@code o} on), {@code wide} and
     * {@code thick} its halves at the foot, flat across (ax, ay, az): smooth, with an edge down each side, flowing out of the ground at its
     * foot. {@code black} 0 to 1: how much of it, from its point down, is coated in Haki.
     */
    static void talon(FireMesh.Sink sink, double[] g, double wide, double thick, double ax, double ay, double az, double black, double time, int seed) {
        double far = Math.sqrt(g[0] * g[0] + g[1] * g[1] + g[2] * g[2]);
        double seen = wide / Math.max(0.6, far) * FireMesh.quality;
        int rows = seen > 0.03 ? 18 : 11;
        int cols = seen > 0.03 ? 14 : 9;
        for (int j = 0; j <= rows; j++) {
            double t = Math.pow((double) j / rows, 0.9);
            double a0 = (1.0 - t) * (1.0 - t);
            double a1 = 2.0 * t * (1.0 - t);
            double a2 = t * t;
            double cx = g[0] * a0 + g[3] * a1 + g[6] * a2;
            double cy = g[1] * a0 + g[4] * a1 + g[7] * a2;
            double cz = g[2] * a0 + g[5] * a1 + g[8] * a2;
            double tx = (1.0 - t) * (g[3] - g[0]) + t * (g[6] - g[3]);
            double ty = (1.0 - t) * (g[4] - g[1]) + t * (g[7] - g[4]);
            double tz = (1.0 - t) * (g[5] - g[2]) + t * (g[8] - g[5]);
            double tl = Math.max(1.0E-6, Math.sqrt(tx * tx + ty * ty + tz * tz));
            tx /= tl;
            ty /= tl;
            tz /= tl;
            double d = ax * tx + ay * ty + az * tz;
            double ux = ax - d * tx;
            double uy = ay - d * ty;
            double uz = az - d * tz;
            double ul = Math.max(1.0E-6, Math.sqrt(ux * ux + uy * uy + uz * uz));
            ux /= ul;
            uy /= ul;
            uz /= ul;
            double vx = ty * uz - tz * uy;
            double vy = tz * ux - tx * uz;
            double vz = tx * uy - ty * ux;
            double body = j == rows ? 0.0 : Math.pow(1.0 - t, 0.8) * (1.0 + 0.55 * Math.pow(1.0 - t, 9.0)) * (1.0 + 0.05 * FireMesh.noise(t * 5.0, seed, time * 0.02, seed));
            for (int i = 0; i <= cols; i++) {
                double a = TURN * i / cols;
                double c = Math.cos(a);
                double s = Math.sin(a);
                double u = wide * body * c;
                double v = thick * body * Math.copySign(Math.pow(Math.abs(s), 1.35), s);
                put(cols, j, i, cx + ux * u + vx * v, cy + uy * u + vy * v, cz + uz * u + vz * v);
            }
        }
        double from = 1.0 - black;
        skin(sink, rows, cols, true, MochiArt.MOCHI, (row, col, raw) -> {
            double t = Math.pow((double) row / rows, 0.9);
            // (less light low down between the horns; faint folds drawn up along them)
            double fold = 0.5 + 0.5 * Math.sin(TURN * 4.0 * col / cols + 5.0 * t + seed);
            int rgb = FireMesh.mix(raw, 0xA89CB2, 0.5 * Math.pow(1.0 - t, 3.0) + 0.16 * fold * fold * (1.0 - t));
            if (black <= 0.0) {
                return rgb;
            }
            double coat = smooth((t - from + 0.07 * Math.sin(TURN * 3.0 * col / cols + seed)) / 0.1);
            if (coat <= 0.0) {
                return rgb;
            }
            int lit = (rgb >> 8) & 0xFF;
            return FireMesh.mix(rgb, FireMesh.mix(0x0C0C12, 0x565B7C, Math.pow(clamp((lit - 176) / 79.0), 2.2)), coat);
        }, 1.0, -1);
    }

    // ------------------------------------------------------------------------------------------------------ over the fire

    /**
     * A ball of mochi over a fire, {@code r} round at (x, y, z), {@code long} times as long along (ux, uy, uz): {@code brown} 0 raw to 1
     * grilled through (golden first, then burnt in patches), {@code glow} the fire inside it showing in its cracks (past 1 the whole of it
     * goes white-hot).
     */
    public static void toast(FireMesh.Sink sink, double x, double y, double z, double r, double ux, double uy, double uz, double stretch, double brown, double glow, double time, int seed) {
        double far = Math.sqrt(x * x + y * y + z * z);
        if (r < 0.02 || r < far * 0.002) {
            return;
        }
        double seen = r / Math.max(0.5, far) * FireMesh.quality;
        int cols = seen > 0.12 ? 30 : seen > 0.05 ? 20 : 14;
        int rows = cols / 2;
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        for (int j = 0; j <= rows; j++) {
            double lat = Math.PI * j / rows;
            double al = -Math.cos(lat);
            double rr = Math.sin(lat);
            for (int i = 0; i <= cols; i++) {
                double a = TURN * (i % cols) / cols;
                double c = Math.cos(a) * rr;
                double s = Math.sin(a) * rr;
                double lump = 1.0 + 0.09 * FireMesh.noise(al * 1.8 + seed, c * 1.8, s * 1.8 + time * 0.07, seed) - (glow > 0.0 ? 0.05 * clamp(glow) * crack(al, c, s, time, seed) : 0.0);
                double q = r * lump;
                double l = al * q * stretch;
                put(cols, j, i, x + ux * l + (b[0] * c + b[3] * s) * q, y + uy * l + (b[1] * c + b[4] * s) * q, z + uz * l + (b[2] * c + b[5] * s) * q);
            }
        }
        skin(sink, rows, cols, true, MochiArt.MOCHI, brown <= 0.0 && glow <= 0.0 ? null : (row, col, rgb) -> {
            double lat = Math.PI * row / rows;
            double al = -Math.cos(lat);
            double c = Math.cos(TURN * (col % cols) / cols) * Math.sin(lat);
            double s = Math.sin(TURN * (col % cols) / cols) * Math.sin(lat);
            int dough = rgb;
            if (brown > 0.0) {
                double patch = FireMesh.noise(al * 2.6 + 9.0, c * 2.6, s * 2.6, seed + 3);
                double light = 0.55 + 0.45 * ((rgb >> 8) & 0xFF) / 255.0;
                double gold = smooth((brown * 1.9 - 0.35 + 0.8 * patch) / 0.7);
                double burnt = smooth((brown * 1.7 - 1.05 + 1.1 * patch) / 0.45);
                dough = FireMesh.mix(dough, FireMesh.mix(0x000000, 0xF0B45C, light), 0.92 * gold);
                dough = FireMesh.mix(dough, FireMesh.mix(0x000000, 0x7A3A16, light), 0.9 * burnt);
            }
            double hot = clamp(glow) * crack(al, c, s, time, seed);
            double all = clamp(glow - 1.0);
            return FireMesh.mix(FireMesh.mix(dough, FlameArt.burn(0.5 + 0.5 * hot), smooth(hot * 1.7)), 0xFFF6D8, all);
        }, 1.0, -1);
    }

    /** How much of a crack the grilled skin has at (a, b, c) of a unit ball: 1 in its middle, 0 between. */
    private static double crack(double a, double b, double c, double time, int seed) {
        double n = FireMesh.noise(a * 2.3 + seed * 0.31, b * 2.3, c * 2.3 + time * 0.01, seed + 7);
        return Math.max(0.0, 1.0 - Math.abs(n) * 7.0);
    }

    /**
     * Flames all over something round, {@code r} across from its middle (x, y, z): {@code most} tongues rooted on it that stream along
     * (wx, wy, wz) (its length how hard: 0 they stand straight off it and up), {@code tall} long.
     */
    public static void wreath(FireMesh.Sink sink, double x, double y, double z, double r, double wx, double wy, double wz, double tall, int most, double heat, double time, int seed) {
        if (r < 0.02 || tall < 0.03) {
            return;
        }
        int n = Matter.count(most, Math.max(3, most / 2));
        for (int i = 0; i < n; i++) {
            double up = 1.0 - 2.0 * (i + 0.5) / n;
            double flat = Math.sqrt(1.0 - up * up);
            double a = GOLDEN * i + time * 0.05 + seed;
            double nx = Math.cos(a) * flat;
            double nz = Math.sin(a) * flat;
            double flick = 0.75 + 0.35 * Math.sin(time * 0.9 + i * 2.4);
            FlameArt.lick(sink, x + nx * r * 0.86, y + up * r * 0.86, z + nz * r * 0.86, nx * 0.7 + wx, up * 0.6 + 0.45 + wy, nz * 0.7 + wz, tall * (0.7 + 0.5 * rnd(seed, i)) * flick,
                r * (0.75 + 0.35 * rnd(seed, i + 30)), 1.0, heat, time, seed + 10 + i);
        }
    }

    /** How long a blast {@code radius} blocks across burns. */
    public static double blastLife(double radius) {
        return MeraArt.burstLife(radius);
    }

    /** Grilled mochi bursting at (x, y, z), {@code radius} blocks: fire thrown out through a crown of dough, drops of it flung through the flames. */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        double life = blastLife(radius);
        if (age < 0.0 || age > life) {
            return;
        }
        MeraArt.burst(sink, x, y, z, radius, age, seed);
        double f = age / 11.0;
        if (f < 1.0) {
            CREAM.front(sink, x, y, z, 0, 1, 0, radius * (0.4 + 1.7 * ease(f)), radius * 0.16, 0.8, 0.8 * (1.0 - f) * (1.0 - f), age, seed);
        }
        splash(sink, x, y, z, 0, 1, 0, Math.min(2.4, radius * 0.6), 14, Double.NaN, age, 20.0, MochiArt.MOCHI, seed + 40);
    }

    /** How long a {@link #bang} {@code radius} blocks across lasts. */
    public static double bangLife(double radius) {
        return 20.0 + 2.2 * Math.min(8.0, radius);
    }

    /**
     * Dough blowing up at (x, y, z), {@code radius} blocks, with no fire in it: a white flash, crowns of dough leaping out every way, drops
     * flung out on their strings, a cloud of flour rolling off it, a wave of air and one of the awakened Haki. Every blast of the fruit but
     * the grilled ones (Z) is this one: only grilled mochi burns.
     */
    public static void bang(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        double life = bangLife(radius);
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        if (age < 6.0) {
            CREAM.flare(sink, x, y, z, radius * (0.9 + 0.12 * age), 7.8, Math.pow(1.0 - age / 6.0, 1.4));
        }
        double pace = CROWN_LIFE / (13.0 + radius);
        for (int k = 0; k < 4; k++) {
            double a = GOLDEN * k + seed;
            double lean = k == 0 ? 0.0 : 1.05;
            crown(sink, x, y, z, Math.sin(lean) * Math.cos(a), Math.cos(lean), Math.sin(lean) * Math.sin(a), radius * (k == 0 ? 0.95 : 0.7), (age - 0.5 * k) * pace, MochiArt.MOCHI, seed + k);
        }
        double out = ease(u * 1.6);
        int n = Matter.count(7, 4);
        for (int i = 0; i < n; i++) {
            double a = GOLDEN * i + seed * 1.7;
            double up = 0.75 - 1.1 * (i + 0.5) / n;
            double flat = Math.sqrt(1.0 - up * up);
            double d = radius * (0.2 + 0.75 * out);
            double r = radius * (0.2 + 0.2 * out) * (0.8 + 0.4 * rnd(seed, i + 20));
            com.hexhaki.piece.suna.SandMatter.cloud(CREAM, sink, x + Math.cos(a) * flat * d, y + up * d + radius * 0.15 * u, z + Math.sin(a) * flat * d, r, 0.95, 4.6, smooth((u - 0.18 - 0.12 * rnd(seed, i)) / 0.6),
                0.92 * Math.min(1.0, age / 2.0), age * 0.7, seed + 30 + i);
        }
        double f = age / 13.0;
        if (f < 1.0) {
            CREAM.front(sink, x, y, z, 0, 1, 0, radius * (0.4 + 1.8 * ease(f)), radius * 0.16, 0.8, 0.85 * (1.0 - f) * (1.0 - f), age, seed);
        }
        double g = (age - 1.5) / 12.0;
        if (g > 0.0 && g < 1.0) {
            double a = seed * 1.3;
            WILL.front(sink, x, y, z, 0.6 * Math.cos(a), 0.8, 0.6 * Math.sin(a), radius * (0.3 + 1.45 * ease(g)), radius * 0.13, 0.4, 0.8 * (1.0 - g) * (1.0 - g), age, seed + 9);
        }
        WILL.sparks(sink, x, y, z, 14, radius * 1.6, 0.8, age, Math.min(life, 20.0), 0.05 + radius * 0.03, seed + 11);
        splash(sink, x, y, z, 0, 1, 0, Math.min(2.6, radius * 0.65), 16, Double.NaN, age, 22.0, MochiArt.MOCHI, seed + 40);
    }

    // ------------------------------------------------------------------------------------------------------ Haki and wind

    /** How long a burst of the awakened Haki lasts. */
    public static final double WILL_LIFE = 16.0;

    /** The awakened Haki bursting at (x, y, z), {@code size} blocks: rolling light, two waves off it, sparks that hang, a splash of dough. */
    public static void will(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        double u = age / WILL_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        if (age < 5.0) {
            WILL.flare(sink, x, y, z, size * (0.8 + 0.8 * ease(age / 5.0)), 7.4, 0.95 * (1.0 - age / 5.0));
        }
        double out = ease(u * 1.5);
        for (int i = 0; i < 4; i++) {
            double a = GOLDEN * i + seed;
            double up = i == 0 ? 0.0 : -0.3 + 0.35 * i;
            double off = i == 0 ? 0.0 : size * 0.42 * out;
            WILL.billow(sink, x + Math.cos(a) * off, y + up * off, z + Math.sin(a) * off, size * (i == 0 ? 0.55 : 0.36) * (0.4 + 0.6 * out), 2.0, 1.0 - smooth(u * 1.5), 0.95,
                smooth((u - 0.15) / 0.75), age, seed + i);
        }
        for (int k = 0; k < 2; k++) {
            double f = (age - 2.0 * k) / 11.0;
            if (f > 0.0 && f < 1.0) {
                double lean = k == 0 ? 0.0 : 0.7;
                double a = seed * 1.3;
                WILL.front(sink, x, y, z, Math.sin(lean) * Math.cos(a), Math.cos(lean), Math.sin(lean) * Math.sin(a), size * (0.3 + 1.15 * ease(f)), size * 0.15, 0.4, 0.9 * (1.0 - f) * (1.0 - f), age,
                    seed + 7 + k);
            }
        }
        WILL.sparks(sink, x, y, z, 16, size * 1.5, 0.8, age, WILL_LIFE, 0.05 + size * 0.05, seed + 11);
        splash(sink, x, y, z, 0, 1, 0, Math.min(1.8, size * 0.8), 6, Double.NaN, age, WILL_LIFE, MochiArt.MOCHI, seed + 13);
    }

    /**
     * The wind behind something swung round (x, y, z) at {@code reach} blocks, now at the angle {@code turn}: a band of air {@code width}
     * across bent along the last {@code sweep} radians of its way (negative: it turns the other way round), thinning to nothing at its tail; one lying and one standing, so it shows
     * from every side.
     */
    public static void wake(Matter air, FireMesh.Sink sink, double x, double y, double z, double turn, double reach, double sweep, double width, double tone, double alpha) {
        if (alpha < 0.03 || Math.abs(sweep) < 0.05 || reach < 0.1) {
            return;
        }
        int n = Matter.count((int) Math.min(26.0, 6.0 + Math.abs(sweep) * 5.0), 6);
        double[] p = WAKE;
        for (int way = 0; way < 2; way++) {
            for (int k = 0; k <= n; k++) {
                double f = (double) k / n;
                double a = turn - sweep * (1.0 - f);
                double c = Math.cos(a);
                double s = Math.sin(a);
                double w = width * 0.5 * Math.pow(Math.sin(Math.PI * Math.min(1.0, 0.04 + f * 0.72)), 0.8);
                int heart = air.light(tone, alpha * f * f);
                int edge = air.light(tone - 2.5, 0.0);
                double ox = way == 0 ? c * w : 0.0;
                double oy = way == 0 ? 0.0 : w;
                double oz = way == 0 ? s * w : 0.0;
                double px = x + c * reach;
                double pz = z + s * reach;
                if (k > 0) {
                    FireMesh.quad(sink, p[0] - p[3], p[1] - p[4], p[2] - p[5], LAST[1], p[0], p[1], p[2], LAST[0], px, y, pz, heart, px - ox, y - oy, pz - oz, edge);
                    FireMesh.quad(sink, p[0], p[1], p[2], LAST[0], p[0] + p[3], p[1] + p[4], p[2] + p[5], LAST[1], px + ox, y + oy, pz + oz, edge, px, y, pz, heart);
                }
                p[0] = px;
                p[1] = y;
                p[2] = pz;
                p[3] = ox;
                p[4] = oy;
                p[5] = oz;
                LAST[0] = heart;
                LAST[1] = edge;
            }
        }
    }

    private static final double[] WAKE = new double[6];
    private static final int[] LAST = new int[2];

    /** Dust knocked off the ground at (x, y, z) by a blow {@code size} blocks across: it rolls out low all round, climbs in the middle, tears and thins. */
    public static void dust(FireMesh.Sink sink, double x, double y, double z, double size, double age, double life, int seed) {
        double u = age / life;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        com.hexhaki.piece.gura.QuakeArt.dust(sink, x, y, z, size * 1.15, size * 0.24, 0.55, age, life * 0.8, seed);
        double out = ease(age / 20.0);
        double there = Math.min(1.0, age / 2.0);
        int n = Matter.count(12, 7);
        for (int i = 0; i < n; i++) {
            double a = TURN * (i + 0.6 * rnd(seed, i)) / n;
            double d = size * (0.14 + 0.72 * out * (0.75 + 0.35 * rnd(seed, i + 20)));
            double r = size * (0.11 + 0.14 * out + 0.06 * u) * (0.75 + 0.5 * rnd(seed, i + 40));
            double torn = smooth((u - 0.2 - 0.15 * rnd(seed, i + 60)) / 0.62);
            com.hexhaki.piece.suna.SandMatter.cloud(DUST, sink, x + Math.cos(a) * d, y + r * 0.42 + size * 0.08 * u, z + Math.sin(a) * d, r, 0.72, 4.4, torn, 0.95 * there, age * 0.7, seed + i);
        }
        for (int i = 0; i < 6; i++) {
            double a = GOLDEN * i + seed;
            double h = size * (0.1 + 0.15 * i) * ease(age / 28.0);
            double r = size * (0.24 - 0.018 * i) * (0.45 + 0.55 * out) * (1.0 + 0.3 * u);
            double torn = smooth((u - 0.34 + 0.03 * i) / 0.58);
            com.hexhaki.piece.suna.SandMatter.cloud(DUST, sink, x + Math.cos(a) * size * 0.09 * i, y + r * 0.6 + h, z + Math.sin(a) * size * 0.09 * i, r, 0.95, 4.8, torn, 0.95 * there, age * 0.7,
                seed + 60 + i);
        }
    }
}
