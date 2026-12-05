package com.hexhaki.piece.lesser;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.0.8: what the lesser fruits draw beyond Minecraft's own particles (pure: client/lesser/LesserFx draws it in the world, tools/preview
 * LesserShots on paper): the Beri Beri no Mi's body as a cluster of berry-blue spheres (together as a figure, or apart and floating),
 * a single sphere flying, and the Shari Shari no Mi's spinning wheels. Every ball lit from above and in front, so it reads as solid.
 */
public final class LesserArt {
    /** The Beri Beri fruit's blue (its logo's berries) and the Shari Shari's steel. */
    public static final int BERRY = 0x3B5BC4;
    public static final int STEEL = 0x8A9AA8;
    public static final int RIM = 0x3A3F45;

    /** The body's spheres: x (right), y (up from the feet), z (forward), radius. */
    static final double[][] PARTS = {
        {0, 1.60, 0, 0.27}, {0, 1.22, 0, 0.30}, {0, 0.92, 0, 0.26},
        {-0.40, 1.28, 0, 0.15}, {-0.42, 0.98, 0.02, 0.14}, {0.40, 1.28, 0, 0.15}, {0.42, 0.98, 0.02, 0.14},
        {-0.13, 0.60, 0, 0.16}, {-0.13, 0.24, 0.02, 0.15}, {0.13, 0.60, 0, 0.16}, {0.13, 0.24, 0.02, 0.15},
    };
    static final int RINGS = 8;
    static final int SEGMENTS = 12;
    private static final double[] Q = new double[12];
    private static final int[] C = new int[4];

    private LesserArt() {
    }

    /** One ball, lit: {@code rgb} its colour, {@code alpha} 0 to 1. */
    public static void berry(FireMesh.Sink sink, double x, double y, double z, double r, int rgb, double alpha) {
        if (r < 0.01 || alpha <= 0.0) {
            return;
        }
        for (int i = 0; i < RINGS; i++) {
            double t0 = Math.PI * i / RINGS;
            double t1 = Math.PI * (i + 1) / RINGS;
            for (int j = 0; j < SEGMENTS; j++) {
                double p0 = 2 * Math.PI * j / SEGMENTS;
                double p1 = 2 * Math.PI * (j + 1) / SEGMENTS;
                vertex(0, t0, p0, x, y, z, r, rgb, alpha);
                vertex(1, t0, p1, x, y, z, r, rgb, alpha);
                vertex(2, t1, p1, x, y, z, r, rgb, alpha);
                vertex(3, t1, p0, x, y, z, r, rgb, alpha);
                sink.quad(Q, C);
            }
        }
    }

    private static void vertex(int k, double theta, double phi, double x, double y, double z, double r, int rgb, double alpha) {
        double nx = Math.sin(theta) * Math.cos(phi);
        double ny = Math.cos(theta);
        double nz = Math.sin(theta) * Math.sin(phi);
        Q[k * 3] = x + nx * r;
        Q[k * 3 + 1] = y + ny * r;
        Q[k * 3 + 2] = z + nz * r;
        // a light up and to one side: a soft side, a bright top and a small shine
        double lx = 0.32;
        double ly = 0.78;
        double lz = 0.54;
        double d = Math.max(0.0, nx * lx + ny * ly + nz * lz);
        double light = 0.42 + 0.85 * d;
        double shine = Math.pow(d, 9) * 0.7;
        int cr = (int) Math.min(255, (rgb >> 16 & 0xFF) * light + 255 * shine);
        int cg = (int) Math.min(255, (rgb >> 8 & 0xFF) * light + 255 * shine);
        int cb = (int) Math.min(255, (rgb & 0xFF) * light + 255 * shine);
        C[k] = (int) Math.round(Math.max(0, Math.min(1, alpha)) * 255) << 24 | cr << 16 | cg << 8 | cb;
    }

    /**
     * The Beri Beri body at its feet ({@code x}, {@code y}, {@code z}), facing {@code yaw} (Minecraft's, degrees): {@code spread} 0 its
     * spheres together in a person's shape, 1 each floated out from its middle and bobbing; {@code time} in ticks.
     */
    public static void body(FireMesh.Sink sink, double x, double y, double z, double yaw, double spread, double time, double alpha) {
        double a = Math.toRadians(yaw);
        double fx = -Math.sin(a);
        double fz = Math.cos(a);
        double rx = -Math.cos(a);
        double rz = -Math.sin(a);
        for (int i = 0; i < PARTS.length; i++) {
            double[] p = PARTS[i];
            double ox = p[0];
            double oy = p[1] - 1.0;
            double oz = p[2];
            double len = Math.max(0.15, Math.sqrt(ox * ox + oy * oy + oz * oz));
            double out = spread * 0.45;
            double bob = Math.sin(time * 0.2 + i * 1.7) * 0.07 * spread;
            double lx = ox + ox / len * out;
            double ly = 1.0 + oy + oy / len * out + bob;
            double lz = oz + oz / len * out;
            berry(sink, x + rx * lx + fx * lz, y + ly, z + rz * lx + fz * lz, p[3], BERRY, alpha);
        }
    }

    /**
     * A spinning wheel at ({@code x}, {@code y}, {@code z}) turning about the flat axis ({@code ax}, {@code az}) (unit): its rim a
     * thick band, its hub and four spokes, turned {@code angle} radians.
     */
    public static void wheel(FireMesh.Sink sink, double x, double y, double z, double ax, double az, double radius, double angle) {
        // the wheel's plane: up and the way it rolls (square to its axis)
        double wx = -az;
        double wz = ax;
        int n = 14;
        double half = radius * 0.22;
        for (int i = 0; i < n; i++) {
            double a0 = angle + 2 * Math.PI * i / n;
            double a1 = angle + 2 * Math.PI * (i + 1) / n;
            for (int side = 0; side < 2; side++) {
                double r0 = side == 0 ? radius : radius * 0.78;
                put(0, x, y, z, wx, wz, ax, az, r0, a0, -half);
                put(1, x, y, z, wx, wz, ax, az, r0, a1, -half);
                put(2, x, y, z, wx, wz, ax, az, r0, a1, half);
                put(3, x, y, z, wx, wz, ax, az, r0, a0, half);
                int c = side == 0 ? STEEL : RIM;
                double shade = 0.7 + 0.3 * Math.cos(a0 - angle);
                int sc = 0xFF000000 | (int) ((c >> 16 & 0xFF) * shade) << 16 | (int) ((c >> 8 & 0xFF) * shade) << 8 | (int) ((c & 0xFF) * shade);
                C[0] = sc;
                C[1] = sc;
                C[2] = sc;
                C[3] = sc;
                sink.quad(Q, C);
            }
        }
        for (int s = 0; s < 4; s++) {
            double a0 = angle + Math.PI / 2 * s;
            put(0, x, y, z, wx, wz, ax, az, radius * 0.12, a0 - 0.25, 0);
            put(1, x, y, z, wx, wz, ax, az, radius * 0.8, a0 - 0.06, 0);
            put(2, x, y, z, wx, wz, ax, az, radius * 0.8, a0 + 0.06, 0);
            put(3, x, y, z, wx, wz, ax, az, radius * 0.12, a0 + 0.25, 0);
            C[0] = 0xFF000000 | STEEL;
            C[1] = 0xFF000000 | STEEL;
            C[2] = 0xFF000000 | STEEL;
            C[3] = 0xFF000000 | STEEL;
            sink.quad(Q, C);
        }
        berry(sink, x, y, z, radius * 0.16, RIM, 1.0);
    }

    private static void put(int k, double x, double y, double z, double wx, double wz, double ax, double az, double r, double a,
        double across) {
        double c = Math.cos(a) * r;
        double s = Math.sin(a) * r;
        Q[k * 3] = x + wx * c + ax * across;
        Q[k * 3 + 1] = y + s;
        Q[k * 3 + 2] = z + wz * c + az * across;
    }
}
