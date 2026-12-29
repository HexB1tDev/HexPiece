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
package com.hexhaki.piece.sword;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * What a katana's or a saber's blow throws where it lands, and what its right click gathers (drawn by client/sword/SwordFx): sparks and a
 * ring on whoever is cut, the air a dash breaks, the air drawn in to the saya's mouth while the iai is held. Nothing is drawn after the
 * blade itself: a swing is read from the swordsman. Pure: every point is worked out here from the age and a seed.
 */
public final class BladeSparks {
    static final int STEEL = 0xCFE2F8;
    static final int DEEP = 0x7FA6DC;
    static final int WHITE = 0xFFFFFF;

    /** The colours of a blade's sparks: bright, and what they cool to. */
    public record Look(int body, int deep) {
    }

    /** Where the wielder stands from the eye, and which way they face (radians, the game's yaw). */
    public record Stand(double x, double y, double z, double yaw) {
    }

    private BladeSparks() {
    }

    /** {@code katana}'s sparks: steel's with its own character's colour in them, or {@code haki}'s colour (0: none). */
    public static Look look(Katana katana, int haki) {
        if (haki != 0) {
            int c = haki & 0xFFFFFF;
            return new Look(FireMesh.mix(c, WHITE, 0.35), c);
        }
        if (katana == null || BladeTrait.of(katana) == BladeTrait.PLAIN) {
            return new Look(STEEL, DEEP);
        }
        int own = BladeTrait.of(katana).colour & 0xFFFFFF;
        return new Look(FireMesh.mix(STEEL, own, 0.6), FireMesh.mix(DEEP, own, 0.8));
    }

    /** The sparks of {@code colour} alone (what a packet carries: {@link Look#body}). */
    public static Look lit(int colour) {
        int c = colour & 0xFFFFFF;
        return new Look(c, FireMesh.mix(c, DEEP, 0.4));
    }

    /** The blade's place {@code along} it (0 its heel) at {@code ticks} of the clip {@code name}, from the eye; null for a clip with no path. */
    public static double[] mouth(String name, double ticks, double along, Stand at) {
        float[] path = BladePaths.of(name);
        if (path == null) {
            return null;
        }
        double[] b = new double[7];
        blade(path, ticks, b);
        double r = along * b[6];
        double[] p = new double[3];
        place(p, 0, b[0] + b[3] * r, b[1] + b[4] * r, b[2] + b[5] * r, Math.cos(at.yaw()), Math.sin(at.yaw()), at);
        return p;
    }

    /** The blade at {@code time} ticks of {@code path}: its heel (0 to 2), the way it points (3 to 5) and its length (6); turned evenly between two points of the path. */
    static void blade(float[] path, double time, double[] out) {
        int samples = path.length / 6;
        double h = Math.max(0.0, Math.min(samples - 1, time * 2.0));
        int a = (int) Math.floor(h) * 6;
        int b = Math.min(samples - 1, (int) Math.floor(h) + 1) * 6;
        double u = h - Math.floor(h);
        double ax = path[a + 3] - path[a];
        double ay = path[a + 4] - path[a + 1];
        double az = path[a + 5] - path[a + 2];
        double bx = path[b + 3] - path[b];
        double by = path[b + 4] - path[b + 1];
        double bz = path[b + 5] - path[b + 2];
        double la = Math.max(1.0E-6, Math.sqrt(ax * ax + ay * ay + az * az));
        double lb = Math.max(1.0E-6, Math.sqrt(bx * bx + by * by + bz * bz));
        double dot = Math.max(-1.0, Math.min(1.0, (ax * bx + ay * by + az * bz) / (la * lb)));
        double turn = Math.acos(dot);
        double p = 1.0 - u;
        double q = u;
        if (turn > 1.0E-3 && turn < Math.PI - 1.0E-3) {
            p = Math.sin((1.0 - u) * turn) / Math.sin(turn);
            q = Math.sin(u * turn) / Math.sin(turn);
        }
        out[0] = path[a] + (path[b] - path[a]) * u;
        out[1] = path[a + 1] + (path[b + 1] - path[a + 1]) * u;
        out[2] = path[a + 2] + (path[b + 2] - path[a + 2]) * u;
        double x = ax / la * p + bx / lb * q;
        double y = ay / la * p + by / lb * q;
        double z = az / la * p + bz / lb * q;
        double l = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
        out[3] = x / l;
        out[4] = y / l;
        out[5] = z / l;
        out[6] = la + (lb - la) * u;
    }

    /** A point of the player's frame (right, up, ahead) from the eye. */
    private static void place(double[] to, int i, double x, double y, double z, double cos, double sin, Stand at) {
        to[i] = at.x() - cos * x - sin * z;
        to[i + 1] = at.y() + y;
        to[i + 2] = at.z() - sin * x + cos * z;
    }

    private static double smooth(double t) {
        double u = Math.max(0.0, Math.min(1.0, t));
        return u * u * (3.0 - 2.0 * u);
    }

    /** How long what a landed cut throws is seen (ticks), a light one and the heaviest. */
    public static double landed(int weight) {
        return 6.0 + weight;
    }

    /**
     * A cut landed at (x, y, z) (from the eye), {@code age} ticks ago, by one facing ({@code dx}, {@code dz}), as heavy as {@code weight}: a
     * star at the point of contact, sparks burst out of it past the body and falling, a ring of air (two for the heaviest).
     */
    public static void landed(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, int weight, double age, Look look, int seed) {
        double life = landed(weight);
        if (age < 0.0 || age >= life) {
            return;
        }
        double u = age / life;
        star(sink, x, y, z, Math.max(0.0, 1.0 - age / 3.0) * (0.7 + 0.18 * weight), look);
        int sparks = (int) Math.round((8 + 4 * weight) * Math.max(0.3, FireMesh.quality));
        for (int i = 0; i < sparks; i++) {
            double side = (FireMesh.rand(seed, 20 + i) - 0.5) * 2.4;
            double up = (FireMesh.rand(seed, 60 + i) - 0.3) * 1.6;
            double on = 0.2 + 1.0 * FireMesh.rand(seed, 100 + i);
            double vx = dx * on - dz * side;
            double vz = dz * on + dx * side;
            double speed = (0.24 + 0.24 * FireMesh.rand(seed, 140 + i)) * (1.0 + 0.14 * weight);
            double run = speed * (1.0 - Math.pow(0.78, age)) / 0.22;
            double fall = -0.018 * age * age;
            double alpha = 1.0 - smooth((u - 0.35 - 0.3 * FireMesh.rand(seed, 180 + i)) / 0.35);
            FireMesh.streak(sink, x + vx * run, y + up * run + fall, z + vz * run, vx, up - 0.03 * age, vz, 0.24 * (1.0 - 0.6 * u), 0.022 * (1.0 - 0.5 * u),
                FireMesh.mix(look.body(), look.deep(), u), alpha);
        }
        for (int k = 0; k < (weight >= 3 ? 2 : 1); k++) {
            double out = 1.0 - (1.0 - u) * (1.0 - u);
            FireMesh.ring(sink, x, y, z, dx, 0.0, dz, 0.14 + (0.55 + 0.22 * weight) * out * (1.0 + 0.5 * k), 0.12 + 0.05 * weight, 0.06, look.body(), (1.0 - u * u) * 0.5);
        }
    }

    /** How long the air a dash breaks is seen. */
    public static final double BURST = 7.0;

    /** The start of a dash along ({@code dx}, {@code dz}) from (x, y, z), {@code age} ticks ago: the air burst where the body stood, two rings of it and the sparks. */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double age, Look look, int seed) {
        double u = age / BURST;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double out = 1.0 - (1.0 - u) * (1.0 - u);
        for (int k = 0; k < 2; k++) {
            FireMesh.ring(sink, x + dx * 0.7 * k, y + 1.0, z + dz * 0.7 * k, dx, 0.0, dz, 0.3 + (1.5 - 0.5 * k) * out, 0.2, -0.1, look.body(), (1.0 - u * u) * 0.55);
        }
        int n = (int) Math.round(12 * Math.max(0.3, FireMesh.quality));
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + FireMesh.rand(seed, i)) / n;
            double r = 0.3 + (1.0 + 0.8 * FireMesh.rand(seed, 30 + i)) * out;
            double side = Math.cos(a);
            double up = Math.sin(a);
            FireMesh.streak(sink, x - dz * side * r, y + 1.0 + up * r, z + dx * side * r, -dz * side, up, dx * side, 0.3 * (1.0 - u), 0.02, look.body(), 1.0 - u * u);
        }
    }

    /** A long thin double pyramid from {@code near} to {@code far} along (ux, uy, uz): white in its middle, the blade's own colour out to its points. */
    static void needle(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double near, double far, double wide,
                       Look look, double alpha) {
        if (alpha < 0.004 || far - near < 0.02) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        for (int layer = 0; layer < 2; layer++) {
            double w = layer == 0 ? wide * 2.3 : wide * 0.8;
            double mid = near + (far - near) * (layer == 0 ? 0.6 : 0.68);
            int core = FireMesh.argb(alpha * (layer == 0 ? 0.42 : 0.95), layer == 0 ? look.body() : WHITE);
            int end = FireMesh.argb(0.0, layer == 0 ? look.deep() : look.body());
            int point = FireMesh.argb(alpha * (layer == 0 ? 0.0 : 0.8), WHITE);
            for (int k = 0; k < 4; k++) {
                double c0 = k == 0 ? w : k == 2 ? -w : 0.0;
                double s0 = k == 1 ? w : k == 3 ? -w : 0.0;
                double c1 = k == 3 ? w : k == 1 ? -w : 0.0;
                double s1 = k == 0 ? w : k == 2 ? -w : 0.0;
                double ax = x + ux * mid + b[0] * c0 + b[3] * s0;
                double ay = y + uy * mid + b[1] * c0 + b[4] * s0;
                double az = z + uz * mid + b[2] * c0 + b[5] * s0;
                double bx = x + ux * mid + b[0] * c1 + b[3] * s1;
                double by = y + uy * mid + b[1] * c1 + b[4] * s1;
                double bz = z + uz * mid + b[2] * c1 + b[5] * s1;
                FireMesh.quad(sink, x + ux * near, y + uy * near, z + uz * near, end, bx, by, bz, core, ax, ay, az, core, ax, ay, az, core);
                FireMesh.quad(sink, x + ux * far, y + uy * far, z + uz * far, point, ax, ay, az, core, bx, by, bz, core, bx, by, bz, core);
            }
        }
    }

    /**
     * The iai held, {@code held} ticks: air drawn in to the saya's mouth at (x, y, z) (from the eye) and a star of light that opens there, once as
     * the thumb frees the guard and once more when the hold is full.
     */
    public static void gather(FireMesh.Sink sink, double x, double y, double z, double held, double full, Look look, int seed) {
        double much = Math.min(1.0, held / full);
        int n = (int) Math.round(9 * Math.max(0.35, FireMesh.quality));
        for (int i = 0; i < n; i++) {
            double t = held / 9.0 + i / (double) n;
            int turn = (int) Math.floor(t);
            double u = t - turn;
            double a = Math.PI * 2.0 * FireMesh.rand(seed + turn, i);
            double lift = (FireMesh.rand(seed + turn, 50 + i) - 0.4) * 1.4;
            double r = (0.95 + 0.35 * much) * (1.0 - u) * (1.0 - u) + 0.05;
            double px = Math.cos(a + 1.1 * u) * r;
            double pz = Math.sin(a + 1.1 * u) * r;
            double py = lift * r;
            FireMesh.streak(sink, x + px, y + py, z + pz, -px, -py, -pz, 0.10 + 0.26 * (1.0 - u), 0.012, look.body(),
                Math.sin(Math.PI * u) * (0.35 + 0.5 * much));
        }
        star(sink, x, y, z, Math.max(pulse(held - 5.0), pulse(held - full)), look);
    }

    /** A star that opens and closes within eight ticks. */
    private static double pulse(double since) {
        return since < 0.0 || since > 8.0 ? 0.0 : Math.pow(Math.sin(Math.PI * Math.pow(since / 8.0, 0.6)), 1.5);
    }

    private static void star(FireMesh.Sink sink, double x, double y, double z, double open, Look look) {
        if (open < 0.03) {
            return;
        }
        double[][] ways = {{0, 1, 0, 0.62}, {1, 0, 0, 0.4}, {0, 0, 1, 0.4}};
        for (double[] w : ways) {
            double half = w[3] * open;
            needle(sink, x - w[0] * half, y - w[1] * half, z - w[2] * half, w[0], w[1], w[2], 0.0, half * 2.0, 0.03 * open, look, open);
        }
    }
}
