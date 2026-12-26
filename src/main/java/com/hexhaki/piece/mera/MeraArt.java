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
package com.hexhaki.piece.mera;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Mera Mera no Mi's fire, drawn in 3D out of {@link FlameArt}'s tongues, masses and bands of flame, shaped into the fruit's moves: the
 * burning arm and the fist of fire (Flaming Fist), the fireflies (lime green, then orange once lit), the lances of fire and the lances
 * left in a body, the pillar where the user vanished, the fire that carries them through the air and the swirl where they come back (Ace),
 * the Sun and its explosion, the fire left burning on the ground, and the hole of fire a blow opens in the Logia body. Pure:
 * client/mera/MeraFx places it, every client; tools/preview/FlameShots renders it off-game. Every position is eye-relative.
 */
public final class MeraArt {
    private MeraArt() {
    }

    /** The warm glow round the fire, its white-hot heart, the embers. */
    static final int GLOW = 0xFF7A1E;
    static final int HOT = 0xFFF2B8;
    static final int EMBER = 0xFFB43A;
    static final int LIME_GLOW = 0x8BE23A;
    static final int LIME_EMBER = 0xC8FF6A;
    private static final double TURN = Math.PI * 2.0;
    /** The golden angle: things put down one after another by it never line up. */
    private static final double GOLDEN = 2.399963;

    private static double clamp(double v) {
        return FlameArt.clamp(v);
    }

    private static double ease(double t) {
        return FlameArt.ease(t);
    }

    private static double smooth(double t) {
        return FlameArt.smooth(t);
    }

    private static double rnd(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    private static final double[] Q = new double[4 * 3];
    private static final double[] B = new double[6];

    /** Embers flung out from ({@code x}, {@code y}, {@code z}) on arcs, {@code reach} blocks out and {@code lift} up at most, burning out over {@code life} ticks. */
    private static void embers(FireMesh.Sink sink, double x, double y, double z, double reach, double lift, int count, double age, double life, int seed) {
        double t = age / life;
        if (t < 0.0 || t >= 1.0) {
            return;
        }
        double out = 1.0 - (1.0 - t) * (1.0 - t);
        for (int i = 0; i < FlameArt.count(count, 3); i++) {
            double a = GOLDEN * i + rnd(seed, i) * 1.4;
            double far = reach * (0.35 + 0.65 * rnd(seed, 40 + i));
            double up = lift * (0.4 + 0.6 * rnd(seed, 80 + i));
            double curl = 0.5 * Math.sin(age * 0.24 + i * 1.9);
            double cx = Math.cos(a + curl * t);
            double cz = Math.sin(a + curl * t);
            double size = (0.09 + 0.035 * Math.min(6.0, reach)) * (0.6 + 0.8 * rnd(seed, 120 + i)) * (1.0 - 0.6 * t);
            FlameArt.ember(sink, x + cx * far * out, y + up * (2.6 * t - 1.9 * t * t), z + cz * far * out, cx * far * (1.0 - t), up * (2.6 - 3.8 * t) * 0.6, cz * far * (1.0 - t),
                size * (2.4 - 1.2 * t), size * 0.42, FireMesh.mix(EMBER, 0xE04410, t), 1.0 - t * t * t);
        }
    }

    // ------------------------------------------------------------------------------------------------------ Flaming Fist

    /**
     * The arm from the shoulder (sx, sy, sz) to the hand (hx, hy, hz) burning at {@code power} (0 to 1): tongues of fire all along it, small
     * at the shoulder and tall at the fist, blown back and up off it; as the fist gets ready ({@code ready} 0 to 1) the fire wraps it, embers
     * are drawn in round it and it glows white-hot.
     */
    public static void arm(FireMesh.Sink sink, double sx, double sy, double sz, double hx, double hy, double hz, double power, double ready, double time, int seed) {
        arm(sink, sx, sy, sz, hx, hy, hz, power, ready, 1.0, time, seed);
    }

    /** The same with its flames {@code slim} times as big: one's own arm right before the eye, where they must not hide what lies ahead. */
    public static void arm(FireMesh.Sink sink, double sx, double sy, double sz, double hx, double hy, double hz, double power, double ready, double slim, double time, int seed) {
        double ax = hx - sx;
        double ay = hy - sy;
        double az = hz - sz;
        double length = Math.sqrt(ax * ax + ay * ay + az * az);
        if (power < 0.02 || length < 1.0E-3) {
            return;
        }
        ax /= length;
        ay /= length;
        az /= length;
        FireMesh.basis(ax, ay, az, B);
        double b0 = B[0];
        double b1 = B[1];
        double b2 = B[2];
        double b3 = B[3];
        double b4 = B[4];
        double b5 = B[5];
        int n = FlameArt.count(13, 7);
        for (int i = 0; i < n; i++) {
            double t = (i + 0.6) / n;
            double turn = GOLDEN * i + 0.05 * time;
            double off = (0.11 + 0.02 * ready) * slim;
            double ox = (b0 * Math.cos(turn) + b3 * Math.sin(turn)) * off;
            double oy = (b1 * Math.cos(turn) + b4 * Math.sin(turn)) * off;
            double oz = (b2 * Math.cos(turn) + b5 * Math.sin(turn)) * off;
            double tall = length * power * (0.3 + 0.4 * t * t + 0.3 * ready * t) * (0.75 + 0.5 * rnd(seed, 150 + i)) * slim;
            FlameArt.lick(sink, sx + ax * length * t + ox, sy + ay * length * t + oy, sz + az * length * t + oz, ox * 3.0 - ax * 0.55, oy * 3.0 - ay * 0.55 + 0.8,
                oz * 3.0 - az * 0.55, tall, (0.17 + 0.13 * t + 0.06 * ready * t) * slim, 1.0, 0.35 + 0.5 * t, time, seed + 7 * i);
        }
        // the fist wrapped in fire: a burning heart, and flames off every side of it blown back over the arm
        double r = (0.13 + 0.04 * power + 0.04 * ready) * (0.95 + 0.05 * Math.sin(time * 1.3)) * slim;
        FlameArt.ball(sink, hx, hy, hz, r, 1.0, 0.56 + 0.3 * ready, 0.0, 1.0, time * 2.5, seed + 90);
        int wraps = FlameArt.count(9, 5);
        for (int i = 0; i < wraps; i++) {
            double turn = TURN * (i + 0.5 * rnd(seed, 170 + i)) / wraps - 0.08 * time;
            double c = Math.cos(turn);
            double s = Math.sin(turn);
            double ox = b0 * c + b3 * s;
            double oy = b1 * c + b4 * s;
            double oz = b2 * c + b5 * s;
            FlameArt.lick(sink, hx + ox * r * 0.7 + ax * 0.06, hy + oy * r * 0.7 + ay * 0.06, hz + oz * r * 0.7 + az * 0.06, ox * 0.6 - ax * 0.75, oy * 0.6 - ay * 0.75 + 0.65,
                oz * 0.6 - az * 0.75, (0.34 + 0.2 * rnd(seed, 190 + i)) * power * (1.0 + 0.6 * ready) * slim, (0.21 + 0.07 * ready) * slim, 1.0, 0.7 + 0.3 * ready, time * 1.1, seed + 210 + i);
        }
        FireMesh.shell(sink, hx, hy, hz, (0.34 + 0.3 * ready) * slim, GLOW, (0.16 + 0.2 * ready) * power, 0.0);
        if (ready > 0.02) {
            FireMesh.shell(sink, hx, hy, hz, (0.2 + 0.12 * ready) * slim, HOT, 0.4 * ready, 0.0);
            // embers drawn in round the fist, faster the nearer it is to ready
            for (int e = 0; e < FlameArt.count(8, 4); e++) {
                double in = (time * (0.05 + 0.05 * ready) + rnd(seed, 200 + e)) % 1.0;
                double turn = GOLDEN * e + in * 3.0;
                double far = (0.75 - 0.6 * in) * ready * slim;
                double c = Math.cos(turn) * far;
                double s = Math.sin(turn) * far;
                double ex = b0 * c + b3 * s;
                double ey = b1 * c + b4 * s;
                double ez = b2 * c + b5 * s;
                FlameArt.ember(sink, hx + ex, hy + ey, hz + ez, -ex - b3 * c + b0 * s, -ey - b4 * c + b1 * s, -ez - b5 * c + b2 * s, 0.13 * slim, 0.018 * slim, EMBER, in * ready);
            }
        }
    }

    /**
     * The fist of fire at (x, y, z) flying along (ux, uy, uz) (unit), {@code size} from its middle to its knuckles: a clenched fist, its
     * knuckles and fingers white-hot with deep red between them, wrapped in fire that streams off it far behind, never farther than the
     * {@code gone} blocks it has flown (what is behind that is the one who threw it).
     */
    public static void fist(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double gone, double time, int seed) {
        FlameArt.frame(x, y, z, ux, uy, uz, size);
        FireMesh.shell(sink, x, y, z, size * 1.9, GLOW, 0.24, 0.0);
        // the fire behind it: long tongues out of the wrist, one inside a ring of others
        int tails = FlameArt.count(9, 5);
        for (int k = 0; k < tails; k++) {
            double a = GOLDEN * k + time * 0.09;
            double wide = k == 0 ? 0.0 : 0.42;
            double c = Math.cos(a);
            double s = Math.sin(a);
            FlameArt.at(-0.75, c * wide, s * wide, Q, 0);
            FlameArt.at(-1.75, c * wide * 1.35, s * wide * 1.35, Q, 1);
            double length = Math.min(Math.max(0.0, gone * 0.75 - size * 0.4), size * (k == 0 ? 6.2 : 3.2 + 2.2 * rnd(seed, 30 + k)));
            FlameArt.lick(sink, Q[0], Q[1], Q[2], Q[3] - Q[0], Q[4] - Q[1], Q[5] - Q[2], length, size * (k == 0 ? 1.5 : 0.85), 1.0, k == 0 ? 1.0 : 0.35 + 0.5 * rnd(seed, 40 + k),
                time * 1.6, seed + 50 + k);
        }
        hand(sink, 0.9, time, seed);
        // the fire that wraps it, torn back off its knuckles, its back and its sides
        int wraps = FlameArt.count(10, 6);
        for (int k = 0; k < wraps; k++) {
            double a = TURN * (k + 0.5 * rnd(seed, 60 + k)) / wraps;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double from = 0.25 - 0.55 * rnd(seed, 70 + k);
            FlameArt.at(from, c * 0.54, s * 0.66, Q, 0);
            FlameArt.at(from - 1.0, c * 0.86, s * 0.98, Q, 1);
            FlameArt.lick(sink, Q[0], Q[1], Q[2], Q[3] - Q[0], Q[4] - Q[1], Q[5] - Q[2], Math.min(0.3 + gone, size * (1.5 + 0.8 * rnd(seed, 80 + k))), size * 0.42, 1.0, 0.75, time * 1.5, seed + 90 + k);
        }
        // embers shed far behind
        for (int e = 0; e < FlameArt.count(9, 4); e++) {
            double shed = (time * 0.11 + rnd(seed, 300 + e)) % 1.0;
            double a = GOLDEN * e;
            if ((1.2 + 6.0 * shed) * size > gone) {
                continue;
            }
            FlameArt.at(-1.2 - 6.0 * shed, Math.cos(a) * (0.4 + 0.7 * shed) + 0.3 * shed, Math.sin(a) * (0.4 + 0.7 * shed), Q, 0);
            FlameArt.ember(sink, Q[0], Q[1], Q[2], ux, uy, uz, size * 0.34, size * 0.045, EMBER, 1.0 - shed * shed);
        }
    }

    /** The clenched hand in the frame: its wrist, back, four knuckles over four folded fingers, and the thumb across them. */
    private static void hand(FireMesh.Sink sink, double heat, double time, int seed) {
        FlameArt.solid(sink, -0.62, 0.0, 0.0, 0.42, 0.36, 0.44, heat - 0.12, time, seed + 1);
        FlameArt.solid(sink, -0.08, 0.06, 0.0, 0.48, 0.48, 0.62, heat - 0.06, time, seed + 2);
        for (int k = 0; k < 4; k++) {
            double r = (k - 1.5) * 0.325;
            double less = k == 3 ? 0.08 : k == 0 ? 0.03 : 0.0;
            FlameArt.solid(sink, 0.44 - less, 0.3 - less * 0.8, r, 0.32, 0.24, 0.175, heat + 0.04, time, seed + 10 + k);
            FlameArt.solid(sink, 0.64 - less, -0.12, r, 0.22, 0.32 - less, 0.17, heat, time, seed + 20 + k);
        }
        FlameArt.solid(sink, 0.12, -0.22, -0.68, 0.42, 0.18, 0.16, heat - 0.02, time, seed + 30);
        FlameArt.solid(sink, 0.82, -0.25, -0.34, 0.13, 0.14, 0.4, heat + 0.02, time, seed + 31);
    }

    // ------------------------------------------------------------------------------------------------------ fire bursting

    /** How long a burst of fire {@code radius} across lasts. */
    public static double burstLife(double radius) {
        return 26.0 + radius * 2.5;
    }

    /**
     * Fire bursting at (x, y, z), {@code radius} blocks: a white flash, fire thrown out to every side in long tongues that tear loose and burn
     * out, masses of flame that roll up, cool to red and go to smoke, one ring of shock through the air, and embers on arcs.
     */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        double life = burstLife(radius);
        if (age < 0.0 || age > life) {
            return;
        }
        double rr = Math.max(0.6, radius);
        double u = age / life;
        flash(sink, x, y, z, rr, age);
        if (age < 9.0) {
            double f = age / 9.0;
            FireMesh.ring(sink, x, y + 0.1, z, 0, 1, 0, rr * 2.0 * ease(f), 0.2 + rr * 0.07, rr * 0.05, 0xFFD48A, 0.7 * (1.0 - f) * (1.0 - f));
        }
        masses(sink, x, y, z, rr, rr > 1.5 ? 7 : 3, age, life, seed);
        bloom(sink, x, y, z, rr * 1.5, rr * 0.44, rr > 1.5 ? 16 : 8, age, 13.0 + rr, -0.12, seed + 100);
        embers(sink, x, y, z, rr * 2.0, rr * 1.3, (int) (8 + 3 * rr), age, Math.min(life, 26.0), seed + 200);
    }

    /** The white flash a blast begins with. */
    private static void flash(FireMesh.Sink sink, double x, double y, double z, double radius, double age) {
        if (age < 5.0) {
            double f = age / 5.0;
            FireMesh.shell(sink, x, y, z, radius * (0.6 + 0.9 * ease(f)), HOT, 0.75 * (1.0 - f), 0.0);
        }
        if (age < 12.0) {
            double f = age / 12.0;
            FireMesh.shell(sink, x, y, z, radius * (1.1 + 1.2 * ease(f)), GLOW, 0.3 * (1.0 - f), 0.0);
        }
    }

    /**
     * Fire thrown out from the middle: {@code count} tongues, {@code length} long and {@code width} across, to every side and up (none lower
     * than {@code low}, the sine of its slope); each shoots out, tears loose at its root and flies on, burning out over {@code life} ticks.
     */
    private static void bloom(FireMesh.Sink sink, double x, double y, double z, double length, double width, int count, double age, double life, double low, int seed) {
        int n = FlameArt.count(count, 6);
        for (int i = 0; i < n; i++) {
            double t = age / (life * (0.72 + 0.28 * rnd(seed, i)));
            if (t >= 1.0) {
                continue;
            }
            double up = low + (0.97 - low) * (i + 0.5) / n;
            double flat = Math.sqrt(1.0 - up * up);
            double a = GOLDEN * i + 0.5 * rnd(seed, 30 + i);
            double dx = Math.cos(a) * flat;
            double dz = Math.sin(a) * flat;
            double far = length * (0.75 + 0.45 * rnd(seed, 60 + i));
            double tip = far * ease(t * 1.7);
            double root = far * 0.92 * smooth((t - 0.16) / 0.84);
            // (it bends up as it burns, as fire does)
            FlameArt.lick(sink, x + dx * root, y + up * root + 0.25 * length * t * t, z + dz * root, dx, up + 0.7 * t, dz, Math.max(0.05, tip - root) * 1.1,
                width * (0.75 + 0.5 * rnd(seed, 90 + i)) * (1.0 - 0.55 * t), 1.0, 1.0 - 0.9 * t, smooth(t * 3.0), age, seed + 120 + i);
        }
    }

    /**
     * The masses of flame in a blast, rolling out and up from the middle: white-hot at first, tearing open as they cool, each ending in
     * tongues of fire that leap up off it while it burns out, and in a puff of smoke that rises, spreads and thins away.
     */
    private static void masses(FireMesh.Sink sink, double x, double y, double z, double radius, int count, double age, double life, int seed) {
        int n = FlameArt.count(count, 3);
        for (int i = 0; i < n; i++) {
            double t = clamp((age - 0.6 * i) / (life * (0.8 + 0.2 * rnd(seed, i)) - 0.6 * n));
            if (t <= 0.0 && age > 0.0 || t >= 1.0) {
                continue;
            }
            double a = GOLDEN * i + rnd(seed, 20);
            double up = i == 0 ? 0.0 : 0.1 + 0.85 * rnd(seed, 30 + i);
            double out = i == 0 ? 0.0 : radius * (0.45 + 0.32 * rnd(seed, 40 + i)) * ease(age / 9.0);
            double flat = Math.sqrt(1.0 - up * up * 0.8);
            double r = radius * (i == 0 ? 0.62 : 0.36 + 0.16 * rnd(seed, 50 + i)) * (0.35 + 0.65 * ease(age / 6.0));
            double px = x + Math.cos(a) * flat * out;
            double py = y + up * out + radius * 0.6 * t * (0.5 + up);
            double pz = z + Math.sin(a) * flat * out;
            FlameArt.ball(sink, px, py, pz, r * (1.0 + 0.3 * t), 1.0, 1.04 - 1.3 * t, smooth((t - 0.08) / 0.5), 1.0, age * 1.5, seed + 60 + i);
            // the tongues that leap off it as it burns out
            double tall = smooth(t / 0.16) * (1.0 - smooth((t - 0.3) / 0.45));
            if (tall > 0.03) {
                for (int k = 0; k < (i == 0 ? 4 : 3); k++) {
                    double b = a + GOLDEN * k + 0.7;
                    double off = r * (0.25 + 0.4 * rnd(seed, 200 + 4 * i + k));
                    FlameArt.lick(sink, px + Math.cos(b) * off, py - r * (0.35 - 1.1 * t), pz + Math.sin(b) * off, Math.cos(b) * 0.4 + Math.cos(a) * 0.25 * flat, 1.0,
                        Math.sin(b) * 0.4 + Math.sin(a) * 0.25 * flat, r * (2.1 + 0.9 * rnd(seed, 240 + 4 * i + k)) * tall, r * 0.95 * (1.0 - 0.5 * t), 1.0, 1.0 - 1.1 * t, smooth((t - 0.1) * 4.0), age, seed + 280 + 4 * i + k);
                }
            }
            double burnt = clamp((t - 0.16) / 0.84);
            if (burnt > 0.0) {
                FlameArt.smoke(sink, px + Math.cos(a) * r * 0.4 * burnt, py + radius * (0.25 + 0.75 * burnt), pz + Math.sin(a) * r * 0.4 * burnt, r * (0.8 + 0.75 * burnt),
                    1.0 - smooth(burnt * 2.0), 0.62 * smooth(burnt * 6.0) * Math.pow(1.0 - burnt, 1.2), age, seed + 340 + i);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ Fireflies

    /**
     * One firefly at (x, y, z) moving at (vx, vy, vz) blocks a tick: a small flame of lime-green fire with a white heart and a soft glow
     * round it, bobbing where it hangs, blown out long behind it as it flies; as it lights ({@code lit} 0 to 1) a flash, and it burns on
     * orange.
     */
    public static void firefly(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double lit, double time, int seed) {
        boolean orange = lit >= 0.5;
        double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double hangs = 1.0 - clamp(speed / 0.2);
        // where it hangs it wanders a little, as they do
        x += (Math.sin(time * 0.071 + seed * 2.9) * 0.2 + Math.sin(time * 0.16 + seed) * 0.05) * hangs;
        y += (Math.sin(time * 0.093 + seed * 1.7) * 0.16 + Math.sin(time * 0.23 + seed) * 0.04) * hangs;
        z += Math.cos(time * 0.079 + seed * 2.1) * 0.2 * hangs;
        double flash = lit > 0.0 && lit < 1.0 ? Math.sin(Math.PI * lit) : 0.0;
        double breath = 0.5 + 0.5 * Math.sin(time * 0.21 + seed);
        FireMesh.shell(sink, x, y + 0.1, z, 0.5 + 0.1 * breath + 0.35 * flash, orange ? GLOW : LIME_GLOW, 0.2 + 0.12 * breath + 0.15 * flash, 0.0);
        FireMesh.shell(sink, x, y + 0.04, z, 0.2, HOT, 0.45 + 0.35 * breath, 0.0);
        if (flash > 0.0) {
            FireMesh.shell(sink, x, y, z, 0.18 + 0.2 * flash, HOT, 0.7 * flash, 0.0);
        }
        int[] colours = orange ? FlameArt.FIRE : FlameArt.LIME;
        double tall = 0.74 + 0.3 * flash + Math.min(1.2, speed * 1.1);
        FlameArt.lick(sink, x, y - 0.06, z, -vx * 3.0, 0.4 * hangs + 0.06 - vy * 3.0, -vz * 3.0, tall, 0.36 + 0.08 * flash, 1.0, 1.0, 0.0, colours, time * 1.2, seed);
        for (int e = 0; e < 3; e++) {
            double gone = (time * 0.045 + rnd(seed, 10 + e)) % 1.0;
            double a = GOLDEN * (e + seed) + gone * 2.4;
            double far = 0.16 + 0.12 * gone;
            FlameArt.ember(sink, x + Math.cos(a) * far - vx * 2.4 * gone, y + 0.5 * gone * hangs - vy * 2.4 * gone, z + Math.sin(a) * far - vz * 2.4 * gone, -vx * 2.0, 0.2 - vy * 2.0,
                -vz * 2.0, 0.07, 0.016, orange ? EMBER : LIME_EMBER, 1.0 - gone);
        }
    }

    // ------------------------------------------------------------------------------------------------------ Flaming Lances

    /** A lance's outline from its tip (0) to its end (1): the point, the spearhead's barbs, the shaft, and the fire it ends in. */
    private static final double[] LANCE_AT = {0.0, 0.07, 0.16, 0.25, 0.31, 0.5, 0.7, 0.86, 1.0};
    private static final double[] LANCE_WIDE = {0.0, 0.5, 1.0, 1.24, 0.5, 0.46, 0.56, 0.74, 0.0};

    /**
     * A lance of fire, its tip at (x, y, z) pointing along (ux, uy, uz) (unit), {@code length} of it showing: a long barbed spearhead and a
     * white-hot shaft with fire wound round it, blown back in tongues while it {@code flies}. {@code heat} 0 to 1 makes it swell, throb
     * and glow (a lance in a body near its burst).
     */
    public static void lance(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, boolean flies, double heat, double time, int seed) {
        double throb = heat > 0.0 ? 0.5 + 0.5 * Math.sin(time * (0.4 + 1.6 * heat)) : 0.0;
        double thick = 0.34 * (1.0 + 0.45 * heat * throb);
        FireMesh.basis(ux, uy, uz, B);
        double b0 = B[0];
        double b1 = B[1];
        double b2 = B[2];
        double b3 = B[3];
        double b4 = B[4];
        double b5 = B[5];
        double mid = length * 0.45;
        FireMesh.shell(sink, x - ux * mid, y - uy * mid, z - uz * mid, length * 0.3 + 0.5 * heat * throb, GLOW, 0.14 + 0.34 * heat * throb, 0.0);
        for (int i = 0; i < LANCE_AT.length; i++) {
            double back = length * LANCE_AT[i];
            double sway = i < 5 ? 0.0 : 0.05 * (i - 4) * Math.sin(time * 0.9 - i * 1.1 + seed);
            FlameArt.PATH[i * 3] = x - ux * back + b0 * sway;
            FlameArt.PATH[i * 3 + 1] = y - uy * back + b1 * sway;
            FlameArt.PATH[i * 3 + 2] = z - uz * back + b2 * sway;
            FlameArt.BREADTH[i] = thick * LANCE_WIDE[i];
        }
        FlameArt.band(sink, LANCE_AT.length, 1.0, 1.0);
        // the fire wound round its shaft
        int turns = FireMesh.quality > 0.6 ? 14 : 9;
        for (int i = 0; i < turns; i++) {
            double t = (double) i / (turns - 1);
            double back = length * (0.3 + 0.66 * t);
            double a = t * 9.0 - time * 0.7 + seed;
            double off = thick * (0.42 + 0.2 * t);
            FlameArt.PATH[i * 3] = x - ux * back + (b0 * Math.cos(a) + b3 * Math.sin(a)) * off;
            FlameArt.PATH[i * 3 + 1] = y - uy * back + (b1 * Math.cos(a) + b4 * Math.sin(a)) * off;
            FlameArt.PATH[i * 3 + 2] = z - uz * back + (b2 * Math.cos(a) + b5 * Math.sin(a)) * off;
            FlameArt.BREADTH[i] = thick * 0.42 * Math.sin(Math.PI * Math.min(1.0, 0.04 + t));
        }
        FlameArt.band(sink, turns, 1.0, 0.55);
        int n = FlameArt.count(flies ? 7 : 5, 3);
        for (int k = 0; k < n; k++) {
            double t = 0.32 + 0.62 * (k + 0.5) / n;
            double back = length * t;
            double a = GOLDEN * k + 0.2 * time;
            double ox = b0 * Math.cos(a) + b3 * Math.sin(a);
            double oy = b1 * Math.cos(a) + b4 * Math.sin(a);
            double oz = b2 * Math.cos(a) + b5 * Math.sin(a);
            double blown = flies ? 1.0 : 0.15;
            FlameArt.lick(sink, x - ux * back + ox * 0.05, y - uy * back + oy * 0.05, z - uz * back + oz * 0.05, ox * 0.3 - ux * blown, oy * 0.3 - uy * blown + (flies ? 0.1 : 1.0),
                oz * 0.3 - uz * blown, flies ? (0.7 + 1.1 * t) * Math.min(1.0, length * 0.4) : 0.34 + 0.2 * heat, flies ? 0.22 : 0.13, 1.0, 0.7, time * 1.4, seed + 20 + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------ Ace

    /** How long the pillar where the user vanished, and the swirl where they came back, last (ticks). */
    public static final double ACE_LIFE = 18.0;

    /** Where the user vanished, their feet at (x, y, z): the body gone up in fire, tongues as tall as it was closing over where it stood and burning out upward. */
    public static void vanish(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        double u = age / ACE_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        if (age < 4.0) {
            FireMesh.shell(sink, x, y + 1.0, z, 0.9 + 0.9 * ease(age / 4.0), HOT, 0.7 * (1.0 - age / 4.0), 0.0);
        }
        int n = FlameArt.count(12, 7);
        for (int i = 0; i < n; i++) {
            double a = GOLDEN * i;
            double ring = i < 3 ? 0.08 : 0.42 * (1.0 - 0.7 * smooth(u * 1.6));
            double up = i < 3 ? 0.0 : 1.5 * smooth((u - 0.3) / 0.7);
            double turn = a + 0.12 * age;
            FlameArt.lick(sink, x + Math.cos(turn) * ring, y + up, z + Math.sin(turn) * ring, -Math.sin(turn) * 0.35 - Math.cos(turn) * 0.12, 1.0, Math.cos(turn) * 0.35 - Math.sin(turn) * 0.12,
                (i < 3 ? 2.5 : 1.5 + 0.8 * rnd(seed, i)) * ease(age / 3.0 + 0.3) * (1.0 - smooth((u - 0.35) / 0.65)), (i < 3 ? 0.62 : 0.46) * (1.0 - 0.6 * u), 1.0, 1.0 - 0.8 * u, smooth((u - 0.25) * 3.0), age * 1.4, seed + i);
        }
        embers(sink, x, y + 0.8, z, 1.1, 1.9, 14, age, ACE_LIFE, seed + 40);
    }

    /**
     * The fire that carries the user from (ax, ay, az) to (bx, by, bz), at chest height, through the air: sheets of flame blown out along the
     * way, tongues torn back off them, all of it drawn in after the user.
     */
    public static void streak(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double age, int seed) {
        double life = 10.0;
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.5) {
            return;
        }
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        FireMesh.basis(ux, uy, uz, B);
        double b0 = B[0];
        double b1 = B[1];
        double b2 = B[2];
        double b3 = B[3];
        double b4 = B[4];
        double b5 = B[5];
        double from = smooth(u);
        int n = (int) Math.min(24, 10 + len * 0.35);
        for (int k = 0; k < 4; k++) {
            double begin = from + (1.0 - from) * 0.16 * k * rnd(seed, k);
            for (int i = 0; i < n; i++) {
                double t = (double) i / (n - 1);
                double way = begin + (1.0 - begin) * t;
                // it blows about as a flame in the wind does, held together where the user is
                double loose = 0.55 * Math.sin(Math.PI * Math.min(1.0, t * 1.05)) * (0.5 + 0.5 * u);
                double side = loose * FireMesh.noise(way * len * 0.24 - age * 0.35, k * 3.1, 0.4, seed + k) + 0.13 * (k - 1.5) * (1.0 - t);
                double lift = loose * FireMesh.noise(way * len * 0.24 - age * 0.35, k * 3.1, 7.4, seed + k) + 0.5 * u * (1.0 - t);
                FlameArt.PATH[i * 3] = ax + dx * way + b0 * side + b3 * lift;
                FlameArt.PATH[i * 3 + 1] = ay + dy * way + b1 * side + b4 * lift + 0.3 * u * (1.0 - t);
                FlameArt.PATH[i * 3 + 2] = az + dz * way + b2 * side + b5 * lift;
                FlameArt.BREADTH[i] = (k == 1 ? 0.95 : 0.6) * Math.sqrt(t) * Math.pow(1.0 - t, 0.3) * 1.3 * (1.0 - 0.75 * u) * (0.8 + 0.4 * rnd(seed + k, 60 + i));
            }
            FlameArt.band(sink, n, 1.0, 1.0 - 0.8 * u - 0.12 * k);
        }
        int tongues = FlameArt.count((int) Math.min(18, 6 + len / 2.2), 6);
        for (int i = 0; i < tongues; i++) {
            double t = from + (1.0 - from) * (i + 0.5) / tongues;
            double a = GOLDEN * i;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double ox = b0 * c + b3 * s;
            double oy = b1 * c + b4 * s;
            double oz = b2 * c + b5 * s;
            FlameArt.lick(sink, ax + dx * t + ox * 0.15, ay + dy * t + oy * 0.15, az + dz * t + oz * 0.15, ox * 0.55 - ux, oy * 0.55 - uy + 0.35, oz * 0.55 - uz,
                (1.3 + 0.9 * rnd(seed, 90 + i)) * (1.0 - 0.7 * u), 0.42 * (1.0 - 0.5 * u), 1.0, 0.85 - 0.75 * u, 0.5 * u, age * 1.6, seed + 30 + i);
        }
    }

    /**
     * Where the user came back, their feet at (x, y, z): flames as tall as the body standing close round it as it takes shape, that part, sink
     * away from the head down and leave its feet last; embers going up.
     */
    public static void appear(FireMesh.Sink sink, double x, double y, double z, double age, double time, int seed) {
        double u = age / ACE_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        if (age < 4.0) {
            FireMesh.shell(sink, x, y + 1.0, z, 1.0 + 0.7 * ease(age / 4.0), HOT, 0.6 * (1.0 - age / 4.0), 0.0);
        }
        FireMesh.shell(sink, x, y + 0.9, z, 1.6, GLOW, 0.26 * (1.0 - u), 0.0);
        int n = FlameArt.count(15, 8);
        double part = 0.34 + 0.5 * ease(u * 1.3);
        for (int i = 0; i < n; i++) {
            double a = TURN * (i + 0.6 * rnd(seed, i)) / n;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double tall = (1.5 + 1.1 * rnd(seed, 20 + i)) * Math.pow(1.0 - smooth(u * (0.8 + 0.35 * rnd(seed, 40 + i))), 1.2);
            FlameArt.lick(sink, x + c * part, y + 0.02, z + s * part, c * (0.1 + 0.5 * u), 1.0, s * (0.1 + 0.5 * u), tall, 0.5 * (1.0 - 0.35 * u), 1.0, 1.0 - 0.85 * u, time * 1.3, seed + 60 + i);
        }
        embers(sink, x, y + 0.8, z, 1.2, 2.1, 16, age, ACE_LIFE, seed + 80);
    }

    // ------------------------------------------------------------------------------------------------------ The Sun

    /**
     * The Sun at (x, y, z), {@code radius} blocks: a star of fire, white-hot veins streaming round it between darker folds, flames leaping
     * off all round its edge, arches of fire standing on it and falling back in, a warm glow far out round it.
     */
    public static void sun(FireMesh.Sink sink, double x, double y, double z, double radius, double time, int seed) {
        double dist = Math.sqrt(x * x + y * y + z * z);
        if (radius < 0.05 || dist < 1.0E-3) {
            return;
        }
        FireMesh.shell(sink, x, y, z, radius * 1.75, GLOW, 0.34, 0.0);
        FlameArt.star(sink, x, y, z, radius, time, seed);
        if (dist < radius * 1.06) {
            return;
        }
        // its edge as the eye sees it: flames leaping off it all round, overlapping, swept along by its turning
        FireMesh.basis(x / dist, y / dist, z / dist, B);
        double b0 = B[0];
        double b1 = B[1];
        double b2 = B[2];
        double b3 = B[3];
        double b4 = B[4];
        double b5 = B[5];
        double seen = Math.sqrt(Math.max(0.0, 1.0 - radius * radius / (dist * dist)));
        double in = radius * radius / dist;
        double ex = x - x / dist * in;
        double ey = y - y / dist * in;
        double ez = z - z / dist * in;
        int n = FlameArt.count((int) Math.max(18, Math.min(34, 18 + 3 * radius)), 12);
        for (int i = 0; i < n; i++) {
            double a = TURN * (i + 0.9 * rnd(seed, 20 + i)) / n + time * 0.01;
            double ox = b0 * Math.cos(a) + b3 * Math.sin(a);
            double oy = b1 * Math.cos(a) + b4 * Math.sin(a);
            double oz = b2 * Math.cos(a) + b5 * Math.sin(a);
            double tx = -b0 * Math.sin(a) + b3 * Math.cos(a);
            double ty = -b1 * Math.sin(a) + b4 * Math.cos(a);
            double tz = -b2 * Math.sin(a) + b5 * Math.cos(a);
            double beat = 0.5 + 0.5 * Math.sin(time * (0.09 + 0.09 * rnd(seed, 60 + i)) + i * 2.3);
            double tall = 0.42 + (0.5 * beat + 0.25) * rnd(seed, 100 + i) * (i % 3 == 0 ? 1.0 : 0.55);
            double r = radius * seen * 0.86;
            double swept = 0.35 + 0.5 * rnd(seed, 140 + i);
            FlameArt.lick(sink, ex + ox * r, ey + oy * r, ez + oz * r, ox + tx * swept, oy + ty * swept + 0.15, oz + tz * swept, radius * tall + 0.1, radius * (0.36 + 0.14 * rnd(seed, 180 + i)), 1.0,
                0.25 + 0.6 * beat, time * 0.8, seed + 220 + i);
        }
        // arches of fire standing on its edge: out of the surface, over and back into it
        int arches = radius > 1.0 ? 3 : 1;
        int m = 12;
        for (int k = 0; k < arches; k++) {
            double life = 38.0 + 11.0 * k;
            double at = time / life + rnd(seed, 300 + k);
            double t = at - Math.floor(at);
            int round = seed + 13 * k + 31 * (int) Math.floor(at);
            double a = TURN * (rnd(round, 1) + (double) k / arches);
            double span = 0.26 + 0.2 * rnd(round, 2);
            double lean = 0.5 * rnd(round, 3) - 0.25;
            double high = Math.sin(Math.PI * Math.min(1.0, t * 1.08));
            for (int i = 0; i < m; i++) {
                double s = (double) i / (m - 1);
                double b = a + span * (2.0 * s - 1.0);
                double r = radius * (seen * 0.93 + (0.2 + 0.32 * rnd(round, 4)) * high * Math.pow(Math.sin(Math.PI * s), 0.8));
                double front = -lean * radius * high * Math.sin(Math.PI * s);
                FlameArt.PATH[i * 3] = ex + (b0 * Math.cos(b) + b3 * Math.sin(b)) * r + x / dist * front;
                FlameArt.PATH[i * 3 + 1] = ey + (b1 * Math.cos(b) + b4 * Math.sin(b)) * r + y / dist * front;
                FlameArt.PATH[i * 3 + 2] = ez + (b2 * Math.cos(b) + b5 * Math.sin(b)) * r + z / dist * front;
                FlameArt.BREADTH[i] = radius * (0.1 + 0.05 * Math.sin(i * 1.9 + time * 0.4)) * Math.min(1.0, high * 2.0) * (1.0 - smooth((t - 0.75) / 0.25));
            }
            FlameArt.band(sink, m, 1.0, 0.45 + 0.5 * high);
        }
        for (int e = 0; e < FlameArt.count(12, 5); e++) {
            double gone = (time * 0.03 + rnd(seed, 400 + e)) % 1.0;
            double a = GOLDEN * e + gone * 1.5;
            double out = radius * (1.02 + 0.55 * gone);
            double up = radius * (1.6 * rnd(seed, 420 + e) - 0.8 + 1.1 * gone);
            FlameArt.ember(sink, x + Math.cos(a) * out, y + up, z + Math.sin(a) * out, -Math.sin(a), 1.2, Math.cos(a), 0.12 + radius * 0.07, 0.02 + radius * 0.01, EMBER, 1.0 - gone * gone);
        }
    }

    /**
     * What feeds the Sun while it gathers: fire torn from the air all round, winding in to it from {@code reach} times its size, and embers
     * rising to it from the raised hand (hx, hy, hz).
     */
    public static void gather(FireMesh.Sink sink, double x, double y, double z, double radius, double hx, double hy, double hz, double time, int seed) {
        int n = 12;
        int most = 9;
        for (int k = 0; k < FlameArt.count(most, 4); k++) {
            double at = time * 0.05 + (double) k / most;
            double t = at - Math.floor(at);
            int round = seed + 17 * k + 5 * (int) Math.floor(at);
            double turn = TURN * ((double) k / most + 0.1 * rnd(round, 1));
            double slope = 1.3 * rnd(round, 2) - 0.65;
            double level = Math.sqrt(1.0 - slope * slope);
            for (int i = 0; i < n; i++) {
                double s = (double) i / (n - 1);
                double way = clamp(t * 1.5 - 0.5 * (1.0 - s));
                double off = radius * (0.9 + 0.75 * (1.0 - way) * (1.0 - way)) + 0.5 * (1.0 - way);
                double a = turn + 3.6 * way;
                FlameArt.PATH[i * 3] = x + Math.cos(a) * off * level;
                FlameArt.PATH[i * 3 + 1] = y + slope * off;
                FlameArt.PATH[i * 3 + 2] = z + Math.sin(a) * off * level;
                FlameArt.BREADTH[i] = (0.07 + radius * 0.055) * Math.sqrt(s) * Math.pow(1.0 - s, 0.35) * 1.5 * Math.sin(Math.PI * Math.min(1.0, t * 1.1));
            }
            FlameArt.band(sink, n, 0.9, 0.2 + 0.6 * t);
        }
        for (int e = 0; e < FlameArt.count(8, 4); e++) {
            double t = (time * 0.06 + rnd(seed, 500 + e)) % 1.0;
            double a = GOLDEN * e + 5.0 * t;
            double off = 0.1 + 0.35 * Math.sin(Math.PI * t);
            double way = t * Math.max(0.0, 1.0 - radius / Math.max(radius, Math.sqrt((x - hx) * (x - hx) + (y - hy) * (y - hy) + (z - hz) * (z - hz))));
            FlameArt.ember(sink, hx + (x - hx) * way + Math.cos(a) * off, hy + (y - hy) * way, hz + (z - hz) * way + Math.sin(a) * off, -Math.sin(a) * 0.4, 1.0, Math.cos(a) * 0.4, 0.16, 0.022,
                EMBER, Math.sin(Math.PI * t));
        }
    }

    /** How long the Sun's explosion lasts (its fire settling onto the ground). */
    public static double novaLife(double radius) {
        return 40.0 + radius * 2.0;
    }

    /**
     * The Sun bursting at (x, y, z), {@code radius} blocks: a blinding flash, a dome of fire swelling to the blast's edge and tearing open,
     * tongues thrown far out through it, two rings of shock, a pillar of flames as tall as a tower whose top curls over and goes to smoke,
     * embers raining.
     */
    public static void nova(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        double life = novaLife(radius);
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        flash(sink, x, y, z, radius * 1.05, age * 0.7);
        for (int k = 0; k < 2; k++) {
            double f = (age - 1.0 - 5.0 * k) / 15.0;
            if (f > 0.0 && f < 1.0) {
                FireMesh.ring(sink, x, y + 0.3 + k, z, 0, 1, 0, radius * (1.9 - 0.5 * k) * ease(f), 0.35 + radius * 0.06, radius * 0.05, k == 0 ? 0xFFE2A8 : 0xFFA04A, 0.75 * (1.0 - f) * (1.0 - f));
            }
        }
        // the dome
        FlameArt.ball(sink, x, y, z, radius * (0.25 + 0.72 * ease(age / 9.0)), 0.92, 1.1 - 1.0 * smooth(age / (life * 0.45)), smooth((age - 4.0) / (life * 0.3)), 1.0, age * 1.6, seed + 5);
        masses(sink, x, y, z, radius * 0.95, 8, age, life, seed + 20);
        bloom(sink, x, y, z, radius * 1.5, radius * 0.42, 24, age, 22.0 + radius * 0.5, -0.05, seed + 200);
        // the pillar: flames as tall as a tower leaping out of the middle, one ring inside another, leaving the ground as they burn out
        double climb = radius * 2.0 * ease(age / (life * 0.55));
        double burns = 1.0 - smooth((u - 0.38) / 0.42);
        double lifts = climb * 0.75 * smooth((u - 0.25) / 0.6);
        if (burns > 0.02) {
            int pillar = FlameArt.count(11, 7);
            for (int k = 0; k < pillar; k++) {
                double a = GOLDEN * k + age * 0.03;
                double off = radius * (k < 4 ? 0.1 : 0.32) * (1.0 + 0.4 * u);
                double lean = k < 4 ? 0.04 : 0.16;
                double c = Math.cos(a);
                double s = Math.sin(a);
                FlameArt.lick(sink, x + c * off, y - radius * 0.1 + lifts * (0.7 + 0.5 * rnd(seed, 400 + k)), z + s * off, c * lean - s * 0.14, 1.0, s * lean + c * 0.14,
                    climb * (k < 4 ? 1.15 : 0.6 + 0.35 * rnd(seed, 420 + k)) * burns, radius * (k < 4 ? 0.72 : 0.5) * (0.4 + 0.6 * burns), 1.0, 1.05 - 1.2 * u, smooth((u - 0.2) * 5.0), age * 0.8, seed + 440 + k);
            }
        }
        // its cap, rolling over: flames curling out of the pillar's top, smoke over them
        double t = clamp((age - 6.0) / (life - 6.0));
        if (t > 0.0 && t < 1.0) {
            int cap = FlameArt.count(9, 5);
            double head = y + climb * (0.86 + 0.25 * t);
            for (int i = 0; i < cap; i++) {
                double a = TURN * i / cap + seed;
                double c = Math.cos(a);
                double s = Math.sin(a);
                double tall = smooth(t / 0.15) * (1.0 - smooth((t - 0.3) / 0.35));
                FlameArt.lick(sink, x + c * radius * 0.12, head - radius * 0.35, z + s * radius * 0.12, c, 0.55, s, radius * (0.95 + 0.4 * rnd(seed, 460 + i)) * tall, radius * 0.5, 1.0, 0.95 - 1.2 * t,
                    smooth(t * 3.0), age, seed + 480 + i);
                double out = radius * (0.35 + 0.5 * ease(t * 1.4));
                FlameArt.smoke(sink, x + c * out, head + radius * 0.35 * t, z + s * out, radius * (0.36 + 0.24 * t), 1.0 - smooth(t * 1.8), 0.6 * smooth((t - 0.1) * 6.0) * Math.pow(1.0 - t, 1.1), age,
                    seed + 500 + i);
            }
            FlameArt.ball(sink, x, head, z, radius * 0.55 * ease(t * 4.0), 0.85, 1.0 - 1.4 * t, smooth((t - 0.05) / 0.45), 1.0, age * 1.3, seed + 70);
        }
        embers(sink, x, y + radius * 0.3, z, radius * 2.4, radius * 1.7, 34, age, Math.min(life, 48.0), seed + 300);
    }

    // ------------------------------------------------------------------------------------------------------ fire left burning

    /** How many places fire left burning {@code radius} blocks round stands at. */
    public static int fieldPlaces(double radius) {
        return (int) Math.max(6, Math.min(18, 5 + radius * 1.6));
    }

    /** Where the {@code k}th of them is: the way round and how far out. */
    public static double[] fieldPlace(int seed, int k, double radius) {
        return new double[] {GOLDEN * k + 0.6 * rnd(seed, k), radius * Math.sqrt((k + 0.35) / fieldPlaces(radius))};
    }

    /** Fire left burning on level ground. */
    public static void field(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, double time, int seed) {
        field(sink, x, y, z, radius, age, life, time, seed, null);
    }

    /**
     * Fire left burning over the ground round (x, y, z), {@code radius} blocks, {@code age} ticks of {@code life}: a tall flame and two small
     * ones at each of its places, on the ground there ({@code heights} off y; none where that is no number), catching as it begins and
     * dying down before it ends. Only where the blast was: never a trail.
     */
    public static void field(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, double time, int seed, double[] heights) {
        if (age < 0.0 || age > life) {
            return;
        }
        int places = fieldPlaces(radius);
        int n = FlameArt.count(places, 5);
        for (int k = 0; k < n; k++) {
            double high = heights == null ? 0.0 : heights[k];
            // each catches and dies in its own time, the outer ones first out
            double power = smooth((age - 5.0 * rnd(seed, 40 + k)) / 8.0) * (1.0 - smooth((age - life * (0.5 + 0.32 * rnd(seed, 60 + k))) / (life * 0.18)));
            if (Double.isNaN(high) || power < 0.03) {
                continue;
            }
            double turn = GOLDEN * k + 0.6 * rnd(seed, k);
            double out = radius * Math.sqrt((k + 0.35) / places);
            double px = x + Math.cos(turn) * out;
            double pz = z + Math.sin(turn) * out;
            double py = y + high;
            double tall = Math.min(2.3, 0.75 + radius * 0.11) * (0.7 + 0.6 * rnd(seed, 80 + k)) * power;
            FireMesh.shell(sink, px, py + 0.15, pz, tall * 0.7, GLOW, 0.2 * power, 0.0);
            FlameArt.lick(sink, px, py, pz, 0.0, 1.0, 0.0, tall, tall * 0.42, 1.0, 0.55 + 0.45 * power, time, seed + 100 + 3 * k);
            for (int s = 0; s < 2; s++) {
                double a = turn + 2.1 + 3.0 * s;
                double off = tall * 0.24;
                FlameArt.lick(sink, px + Math.cos(a) * off, py, pz + Math.sin(a) * off, Math.cos(a) * 0.3, 1.0, Math.sin(a) * 0.3, tall * 0.55, tall * 0.28, 1.0, 0.3 + 0.4 * power, time * 1.15,
                    seed + 101 + 3 * k + s);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the Logia body

    /** How long a hole of fire in the body stays open (ticks). */
    public static final double HOLE_LIFE = 16.0;

    /**
     * A blow passing through the body of fire at (x, y, z), its face toward (nx, ny, nz) (unit, toward the attacker): a hole opening
     * {@code radius} across, its inside burning a deep ember red, tongues of fire licking in from its rim and closing it again as the body
     * comes back together, fire knocked out of it by the blow.
     */
    public static void hole(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double radius, double age, double time, int seed) {
        double u = age / HOLE_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double open = ease(age / 3.0) * (1.0 - smooth((age - 7.0) / 9.0));
        double r = radius * open;
        if (r < 0.03) {
            return;
        }
        FireMesh.basis(nx, ny, nz, B);
        double b0 = B[0];
        double b1 = B[1];
        double b2 = B[2];
        double b3 = B[3];
        double b4 = B[4];
        double b5 = B[5];
        double cx = x + nx * 0.02;
        double cy = y + ny * 0.02;
        double cz = z + nz * 0.02;
        int heart = FireMesh.argb(0.97, 0x3A0C05);
        int ember = FireMesh.argb(1.0, 0xA82A08);
        int edge = FireMesh.argb(1.0, 0xFFB444);
        int n = 16;
        for (int i = 0; i < n; i++) {
            double a0 = TURN * i / n;
            double a1 = TURN * (i + 1) / n;
            // (its rim burns: it never holds still)
            double r0 = r * (0.86 + 0.28 * FireMesh.noise(Math.cos(a0) * 2.3, Math.sin(a0) * 2.3, time * 0.2, seed));
            double r1 = r * (0.86 + 0.28 * FireMesh.noise(Math.cos(a1) * 2.3, Math.sin(a1) * 2.3, time * 0.2, seed));
            double ox = b0 * Math.cos(a0) + b3 * Math.sin(a0);
            double oy = b1 * Math.cos(a0) + b4 * Math.sin(a0);
            double oz = b2 * Math.cos(a0) + b5 * Math.sin(a0);
            double qx = b0 * Math.cos(a1) + b3 * Math.sin(a1);
            double qy = b1 * Math.cos(a1) + b4 * Math.sin(a1);
            double qz = b2 * Math.cos(a1) + b5 * Math.sin(a1);
            double i0 = r0 * 0.8;
            double i1 = r1 * 0.8;
            FireMesh.quad(sink, cx, cy, cz, heart, cx + ox * i0, cy + oy * i0, cz + oz * i0, ember, cx + qx * i1, cy + qy * i1, cz + qz * i1, ember, cx, cy, cz, heart);
            FireMesh.quad(sink, cx + ox * i0, cy + oy * i0, cz + oz * i0, ember, cx + ox * r0, cy + oy * r0, cz + oz * r0, edge, cx + qx * r1, cy + qy * r1, cz + qz * r1, edge, cx + qx * i1,
                cy + qy * i1, cz + qz * i1, ember);
        }
        // the fire that closes it: flames standing up off its rim and out of its foot, all blowing the way fire does
        int rim = FlameArt.count(11, 7);
        for (int i = 0; i < rim; i++) {
            double a = TURN * (i + 0.7 * rnd(seed, 20 + i)) / rim;
            double ox = b0 * Math.cos(a) + b3 * Math.sin(a);
            double oy = b1 * Math.cos(a) + b4 * Math.sin(a);
            double oz = b2 * Math.cos(a) + b5 * Math.sin(a);
            double off = r * (0.72 + 0.25 * rnd(seed, 50 + i));
            FlameArt.lick(sink, cx + ox * off + nx * 0.03, cy + oy * off + ny * 0.03, cz + oz * off + nz * 0.03, ox * 0.22 + nx * 0.3, 1.0, oz * 0.22 + nz * 0.3,
                (0.12 + r * (0.55 + 0.9 * rnd(seed, 80 + i))) * (oy > 0.0 ? 1.0 : 0.8), 0.07 + r * 0.36, 1.0, 1.0 - 0.6 * u, time * 1.3, seed + 40 + i);
        }
        if (age < 9.0) {
            double f = age / 9.0;
            for (int k = 0; k < 6; k++) {
                double a = GOLDEN * k + seed;
                double ox = b0 * Math.cos(a) + b3 * Math.sin(a);
                double oy = b1 * Math.cos(a) + b4 * Math.sin(a);
                double oz = b2 * Math.cos(a) + b5 * Math.sin(a);
                double out = 0.1 + 0.9 * ease(f);
                FlameArt.ember(sink, cx + (nx + ox * 0.6) * out, cy + (ny + oy * 0.6) * out - 0.25 * f * f, cz + (nz + oz * 0.6) * out, nx + ox * 0.6, ny + oy * 0.6 - 0.5 * f, nz + oz * 0.6, 0.22 * (1.0 - f) + 0.05,
                    0.035 * (1.0 - f) + 0.01, EMBER, 1.0 - f * f);
            }
        }
    }
}
