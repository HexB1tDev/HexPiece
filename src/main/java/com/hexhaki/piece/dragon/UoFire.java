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
package com.hexhaki.piece.dragon;

/**
 * The dragon's fire as 3D shapes ({@link FireMesh}'s pieces put together) that other powers of fire draw too: the ball held in the jaws,
 * a fireball in flight, a beam, an explosion, the bomb; the dragon's own moves are {@link WyrmArt}'s. Each is worked out from where and when it
 * started, so the client keeps no particle state for them and every viewer sees the same fire. Positions are eye-centred.
 */
public final class UoFire {
    private UoFire() {
    }

    /**
     * Where a breath's mouth was and where it aimed {@code ago} ticks before now: {@code out} gets the inside of the mouth (x, y, z),
     * the aim (a unit direction: where the move strikes), then the mouth's own way out (unit: DragonForm.mouth).
     */
    public interface Aim {
        void at(double ago, double[] out);
    }

    static final double[] AIM = new double[9];
    static final double[] AT = new double[3];

    /** How far (blocks) the fire runs out of the mouth along the mouth's own way before it has turned onto the aim. */
    public static final double TURN = 4.0;

    // ------------------------------------------------------------------------------------------------------ the breath (M1)

    /** How long a flame of the breath lives (ticks) to reach the end of its range. */
    public static final double BREATH_LIFE = 13.0;

    /** How far a puff born {@code age} ticks ago has gone of {@code range}: fast out of the mouth, slowing to a stop at the end. */
    public static double reach(double age, double range) {
        double u = Math.max(0.0, Math.min(1.0, age / BREATH_LIFE));
        return range * (1.0 - Math.pow(1.0 - u, 1.6));
    }

    static final double[] BB = new double[6];

    static double ease(double t) {
        double u = clamp(t);
        return 1.0 - (1.0 - u) * (1.0 - u) * (1.0 - u);
    }

    /** A unit direction for {@code i} under {@code seed}, leaning up by {@code up} (0 any way, 1 well up). */
    static void direction(int seed, int i, double up, double[] out) {
        double a = FireMesh.rand(seed, i * 3) * Math.PI * 2.0;
        double y = FireMesh.rand(seed, i * 3 + 1) * 2.0 - 1.0;
        y = y + (1.0 - y) * up * 0.5;
        double r = Math.sqrt(Math.max(0.0, 1.0 - y * y));
        out[0] = Math.cos(a) * r;
        out[1] = y;
        out[2] = Math.sin(a) * r;
    }

    static final double[] DIR = new double[3];

    // ------------------------------------------------------------------------------------------------------ the charged ball (X held)

    /**
     * The ball gathering in the open mouth ({@code charge} 0 to 1, {@code age} ticks since the charge began; the reference's first
     * frame): a yellow ball with a pale heart, a red corona round it, dashed beams of light out of it, fire licking up round the jaws,
     * sparks rushing into it, and its light.
     */
    public static void orb(FireMesh.Sink sink, Aim aim, double age, double charge, int seed) {
        aim.at(0.0, AIM);
        double c = clamp(charge);
        double r = 0.4 + 1.5 * c;
        double pulse = 1.0 + 0.07 * Math.sin(age * 1.9);
        double sit = 0.2 + r * 0.6;
        double x = AIM[0] + AIM[6] * sit;
        double y = AIM[1] + AIM[7] * sit;
        double z = AIM[2] + AIM[8] * sit;
        FireMesh.basis(AIM[6], AIM[7], AIM[8], BB);
        double bx0 = BB[0];
        double by0 = BB[1];
        double bz0 = BB[2];
        double bx1 = BB[3];
        double by1 = BB[4];
        double bz1 = BB[5];
        glow(sink, x, y, z, r * (2.4 + 0.8 * c) * pulse, 0xFFC850, 0.4 + 0.15 * c);
        // the red corona, a little to one side (the reference's red crescent)
        FireMesh.shell(sink, x + bx0 * r * 0.12, y + by0 * r * 0.12, z + bz0 * r * 0.12, r * 1.3 * pulse, 0xE8301A, 0.0, 0.95);
        FireMesh.puff(sink, x, y, z, r * pulse, 0.0, 1.0, 0.0, 0.1, 0.06, 0.84, 0.7, false, 1.0, age * 2.2, seed);
        // the beams: dashed, turning slowly, longer with the charge
        for (int k = 0; k < 6; k++) {
            double a = k * Math.PI / 3.0 + age * 0.035 + FireMesh.rand(seed, 40 + k) * 0.5;
            double out = 0.25 + 0.3 * FireMesh.rand(seed, 50 + k);
            double dx = AIM[6] * out + bx0 * Math.cos(a) + bx1 * Math.sin(a);
            double dy = AIM[7] * out + by0 * Math.cos(a) + by1 * Math.sin(a);
            double dz = AIM[8] * out + bz0 * Math.cos(a) + bz1 * Math.sin(a);
            double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double flicker = 0.75 + 0.25 * Math.sin(age * 2.3 + k * 1.7);
            FireMesh.ray(sink, x, y, z, dx / l, dy / l, dz / l, (2.0 + 9.0 * c) * (0.7 + 0.3 * FireMesh.rand(seed, 60 + k)), 0.07 + 0.09 * c, 5,
                age * 0.12 + k * 0.3, 0xFFF6C0, flicker);
        }
        // fire licking up round the jaws (the reference's yellow flames at the sides)
        for (int k = 0; k < 5; k++) {
            double life = 9.0;
            double t = ((age + k * life / 5.0) % life) / life;
            double a = k * Math.PI * 2.0 / 5.0 + FireMesh.rand(seed, 70 + k);
            double fx = x + (bx0 * Math.cos(a) + bx1 * Math.sin(a)) * r * 1.15;
            double fy = y + (by0 * Math.cos(a) + by1 * Math.sin(a)) * r * 1.15 + t * (0.8 + 1.4 * c);
            double fz = z + (bz0 * Math.cos(a) + bz1 * Math.sin(a)) * r * 1.15;
            double size = r * (0.26 + 0.12 * c) * Math.sin(Math.PI * t);
            FireMesh.puff(sink, fx, fy, fz, size, 0.0, -1.0, 0.0, 1.6, 0.1, 0.8 - 0.3 * t, 0.6, true, 1.0, age * 2.0, seed + 80 + k);
        }
        // sparks rushing in
        for (int k = 0; k < 10; k++) {
            double life = 7.0;
            double t = ((age + k * 0.7) % life) / life;
            direction(seed + 90, k + (int) ((age + k * 0.7) / life) * 10, 0.0, DIR);
            double from = (2.0 + 3.0 * c) * (1.0 - t);
            double sx = x + DIR[0] * from;
            double sy = y + DIR[1] * from;
            double sz = z + DIR[2] * from;
            FireMesh.streak(sink, sx, sy, sz, -DIR[0], -DIR[1], -DIR[2], 0.4 + 0.6 * c, 0.035, 0xFFB43A, Math.sin(Math.PI * t));
        }
    }

    // ------------------------------------------------------------------------------------------------------ a fireball in flight

    /**
     * A fireball at ({@code x}, {@code y}, {@code z}) flying ({@code vx}, {@code vy}, {@code vz}) blocks a tick, {@code size} round,
     * {@code travelled} blocks from where it left (its tail never reaches back past that): a white-hot head, a tail of fire burning down
     * behind it, sparks shed, and for a {@code big} one (the charged blast) a red corona and shock crescents spinning round it.
     */
    public static void fireball(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double size, double age,
                                double travelled, boolean big, int seed) {
        double vl = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
        double ux = vx / vl;
        double uy = vy / vl;
        double uz = vz / vl;
        FireMesh.basis(ux, uy, uz, BB);
        glow(sink, x, y, z, size * 2.6, 0xFFC850, 0.45);
        if (big) {
            FireMesh.shell(sink, x, y, z, size * 1.28, 0xE8301A, 0.0, 0.8);
        }
        FireMesh.puff(sink, x, y, z, size, ux, uy, uz, 0.7, 0.14, 0.98, 0.55, false, 1.0, age * 2.0, seed);
        int tail = big ? 11 : 7;
        double spacing = size * 0.75;
        for (int j = 1; j <= tail; j++) {
            double back = j * spacing;
            if (back > travelled + size) {
                break;
            }
            int s = seed * 7 + j;
            double jit = size * 0.35 * (0.3 + 0.7 * j / (double) tail);
            double a = FireMesh.rand(s, 0) * Math.PI * 2.0 + age * 0.3;
            double px = x - ux * back + (BB[0] * Math.cos(a) + BB[3] * Math.sin(a)) * jit;
            double py = y - uy * back + (BB[1] * Math.cos(a) + BB[4] * Math.sin(a)) * jit + j * 0.04 * size;
            double pz = z - uz * back + (BB[2] * Math.cos(a) + BB[5] * Math.sin(a)) * jit;
            double t = j / (double) tail;
            double radius = size * (1.0 - 0.6 * t) * (0.8 + 0.4 * FireMesh.rand(s, 1));
            FireMesh.puff(sink, px, py, pz, radius, ux, uy, uz, 1.1, 0.16, 0.9 - 0.62 * t, 0.7, t > 0.4, 1.0, age * 1.6 + j, s);
        }
        for (int k = 0; k < (big ? 8 : 4); k++) {
            double life = 5.0;
            double t = ((age + k * 0.6) % life) / life;
            direction(seed + 30, k + (int) ((age + k * 0.6) / life) * 8, 0.0, DIR);
            double back = t * size * 4.0;
            double out = size * (0.6 + 1.2 * t);
            FireMesh.streak(sink, x - ux * back + DIR[0] * out, y - uy * back + DIR[1] * out + 0.5 * t, z - uz * back + DIR[2] * out,
                DIR[0] - ux, DIR[1] - uy + 0.3, DIR[2] - uz, size * 0.7, 0.04 + 0.02 * size, 0xFFB43A, 1.0 - t);
        }
        if (big) {
            for (int k = 0; k < 2; k++) {
                double life = 6.0;
                double t = ((age + k * 3.0) % life) / life;
                FireMesh.arc(sink, x - ux * t * size * 3.0, y - uy * t * size * 3.0, z - uz * t * size * 3.0, ux, uy, uz, size * (1.3 + 1.6 * t),
                    0.3 + 0.2 * size, age * 0.5 + k * Math.PI, 3.4, -size * t, 0xFFFFFF, 0.85 * (1.0 - t));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the beams (Blast Breath)

    /** How fast a beam's front races out (blocks a tick). */
    public static final double BEAM_SPEED = 30.0;

    /**
     * A beam of fire out of the mouth ({@code aim}: the inside of the mouth, the aim, the
     * mouth's own way), {@code width} its radius, {@code reach} how far it goes (to the first block), {@code age} ticks into its
     * {@code life}: its front races out at {@link #BEAM_SPEED}, it swells in 4 ticks and thins away over the last 6; a white-hot core
     * the whole way, a sheath of fire flowing out along it (white at the mouth, yellow, orange licks at its skin), shock crescents
     * racing along it, its light, and fire billowing where it strikes.
     */
    public static void fireBeam(FireMesh.Sink sink, Aim aim, double age, double life, double width, double reach, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        aim.at(0.0, AIM);
        double env = ease(age / 4.0) * clamp((life - age) / 6.0);
        double w = width * env;
        if (w < 0.03) {
            return;
        }
        // one straight line from the mouth onto the aim
        double mx = AIM[0];
        double my = AIM[1];
        double mz = AIM[2];
        double ux = AIM[3];
        double uy = AIM[4];
        double uz = AIM[5];
        double front = Math.min(reach, age * BEAM_SPEED + 2.0);
        // the core and the beam's body, thin out of the mouth and widening ("thinner close to the mouth")
        double[] cut = {0.0, 1.5, 3.5, 7.0, 12.0, 20.0, 32.0, 50.0, 75.0, 110.0, 160.0, 240.0};
        for (int i = 1; i < cut.length && cut[i - 1] < front; i++) {
            double d0 = cut[i - 1];
            double d1 = Math.min(cut[i], front);
            double r0 = w * taper(d0, width);
            double r1 = w * taper(d1, width);
            FireMesh.tube(sink, mx + ux * d0, my + uy * d0, mz + uz * d0, mx + ux * d1, my + uy * d1, mz + uz * d1, r0 * 0.36, r1 * 0.36,
                0xFFFDF2, 0xFFF29A, 0xFFD52B, 0.3, 1.0, 0.1, age, seed + i);
            FireMesh.tube(sink, mx + ux * d0, my + uy * d0, mz + uz * d0, mx + ux * d1, my + uy * d1, mz + uz * d1, r0 * 0.72, r1 * 0.72,
                0xFFF29A, 0xFFD52B, 0xFFA215, 0.35, 1.0, 0.16, age * 1.3, seed + 20 + i);
        }
        // the sheath: puffs flowing out along the beam
        int n = (int) Math.max(6, Math.min(w > 6.0 ? 26 : 44, front / (w * 0.5 + 0.4)));
        double spacing = front / n;
        double flow = (age * 1.6) % 1.0;
        FireMesh.basis(ux, uy, uz, BB);
        for (int j = 0; j < n; j++) {
            double d = (j + flow) * spacing;
            if (d > front) {
                continue;
            }
            int s = seed * 41 + j + (int) Math.floor(age * 1.6) * 7;
            double u = d / Math.max(1.0, front);
            double t = taper(d, width);
            double jx = (FireMesh.rand(s, 1) * 2.0 - 1.0) * w * t * 0.1;
            double jy = (FireMesh.rand(s, 2) * 2.0 - 1.0) * w * t * 0.1;
            double px = mx + ux * d + BB[0] * jx + BB[3] * jy;
            double py = my + uy * d + BB[1] * jx + BB[4] * jy;
            double pz = mz + uz * d + BB[2] * jx + BB[5] * jy;
            double radius = w * (0.8 + 0.25 * FireMesh.rand(s, 3)) * t;
            double heat = 0.98 - 0.32 * u + 0.08 * FireMesh.rand(s, 4);
            FireMesh.puff(sink, px, py, pz, radius, ux, uy, uz, 0.6, 0.22, heat, 0.75, u > 0.5, 1.0, age * 2.0 + j, s);
            if (FireMesh.rand(s, 5) < (w > 6.0 ? 0.25 : 0.45)) {
                double a = FireMesh.rand(s, 6) * Math.PI * 2.0;
                double out = radius * 0.95;
                FireMesh.puff(sink, px + (BB[0] * Math.cos(a) + BB[3] * Math.sin(a)) * out, py + (BB[1] * Math.cos(a) + BB[4] * Math.sin(a)) * out,
                    pz + (BB[2] * Math.cos(a) + BB[5] * Math.sin(a)) * out, radius * 0.45, -ux, -uy, -uz, 1.2, 0.2, 0.62 - 0.2 * u, 0.6, true, 1.0,
                    age * 2.0 + j * 3, s + 9);
            }
        }
        // shock crescents racing along it
        for (int k = 0; k < 4; k++) {
            double d = ((age * BEAM_SPEED * 0.5 + k * front / 4.0) % Math.max(1.0, front));
            double fade = Math.sin(Math.PI * d / Math.max(1.0, front));
            double rr = w * taper(d, width);
            FireMesh.arc(sink, mx + ux * d, my + uy * d, mz + uz * d, ux, uy, uz, rr * (1.5 + 0.4 * FireMesh.rand(seed, 60 + k)), rr * 0.18 + 0.1,
                FireMesh.rand(seed + (int) (age / 3.0), 70 + k) * Math.PI * 2.0, 3.6, -rr * 0.6, 0xFFFFFF, 0.85 * fade * env);
        }
        // its light
        for (int k = 0; k < 5; k++) {
            double d = front * (k + 0.5) / 5.0;
            glow(sink, mx + ux * d, my + uy * d, mz + uz * d, w * taper(d, width) * 2.0, k < 2 ? 0xFFE27A : 0xFFB84A, 0.28 * env);
        }
        glow(sink, mx, my, mz, Math.min(w * 0.5, 4.0) + 0.6, 0xFFF6C8, 0.6 * env);
        // where it strikes: fire billowing out of the end, over and over
        if (front >= reach - 0.5) {
            double ex = mx + ux * reach;
            double ey = my + uy * reach;
            double ez = mz + uz * reach;
            double we = w * taper(reach, width);
            glow(sink, ex, ey, ez, we * 4.0, 0xFFD470, 0.55 * env);
            for (int k = 0; k < 6; k++) {
                double cycle = 8.0;
                double t = ((age + k * cycle / 6.0) % cycle) / cycle;
                int s = seed * 97 + k + (int) ((age + k * cycle / 6.0) / cycle) * 6;
                direction(s, 0, 0.5, DIR);
                double out = we * (0.6 + 1.6 * t);
                FireMesh.puff(sink, ex + DIR[0] * out, ey + DIR[1] * out + t * we, ez + DIR[2] * out, we * (0.9 + 0.5 * t) * (1.0 - t * t) * env, DIR[0],
                    DIR[1], DIR[2], 0.5, 0.2, 1.0 - 0.7 * t, 0.65, t > 0.4, 1.0, age * 1.5 + k, s);
            }
        }
    }

    /**
     * How wide a beam of {@code width} is {@code d} blocks out of the mouth, of its full width: thin where it leaves the mouth, full
     * {@code 6 x width + 4} blocks out.
     */
    public static double taper(double d, double width) {
        double u = Math.min(1.0, Math.max(0.0, d) / (width * 6.0 + 4.0));
        return 0.12 + 0.88 * Math.pow(u, 0.8);
    }

    // ------------------------------------------------------------------------------------------------------ an explosion

    /** How long an explosion lasts (ticks). */
    public static final double BURST_LIFE = 30.0;

    /**
     * An explosion of {@code radius} at ({@code x}, {@code y}, {@code z}), {@code age} ticks old: a white flash, a ball of fire puffs
     * thrown out and up that burn from white to red and go to smoke, a shock shell and a ring racing over the ground, shock crescents,
     * 3D sparks and rock shards thrown out on arcs, and its light.
     */
    public static void explosion(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age > BURST_LIFE) {
            return;
        }
        double rr = Math.max(0.8, radius);
        double k = Math.sqrt(rr);
        // the light and the flash
        glow(sink, x, y, z, rr * 2.6 * (0.7 + 0.3 * ease(age / 3.0)), 0xFFD470, 0.75 * Math.max(0.0, 1.0 - age / 12.0));
        if (age < 5.0) {
            double f = Math.sin(Math.PI * Math.min(1.0, age / 5.0 + 0.15));
            FireMesh.puff(sink, x, y, z, rr * 0.75 * f, 0.0, 1.0, 0.0, 0.2, 0.1, 1.0, 0.0, false, 1.0, age, seed + 1);
        }
        // the fire, then the smoke: each puff burns down at its own pace, so fire and smoke mix
        int n = Math.min(18, 9 + (int) rr); // fewer, bigger puffs as it grows: a phone draws it
        for (int i = 0; i < n; i++) {
            int s = seed * 13 + i;
            direction(s, 0, 0.5, DIR);
            double r0 = FireMesh.rand(s, 5);
            double burn = 12.0 + 10.0 * FireMesh.rand(s, 8); // ticks to burn out
            double t = clamp((age - burn) / (BURST_LIFE - burn));
            double out = rr * (0.35 + 0.7 * r0) * ease(age / 6.0) * (1.0 + 0.5 * t);
            double rise = age * 0.03 * rr * (0.5 + FireMesh.rand(s, 6)) + t * t * rr * 1.4;
            double px = x + DIR[0] * out;
            double py = y + DIR[1] * out + rise;
            double pz = z + DIR[2] * out;
            double size = rr * (0.48 + 0.28 * FireMesh.rand(s, 7)) * (0.5 + 0.5 * ease(age / 4.0));
            double heat = 1.1 - 0.85 * age / burn;
            if (age < burn) {
                FireMesh.puff(sink, px, py, pz, size, DIR[0], DIR[1] + 0.3, DIR[2], 0.6, 0.18, heat, 0.65, heat < 0.6, 1.0, age * 1.5, s);
            } else {
                FireMesh.palette(FireMesh.SMOKE);
                FireMesh.puff(sink, px, py, pz, size * (0.95 + 0.45 * t), 0.0, 1.0, 0.0, 0.4, 0.1, 0.62 - 0.3 * t, 0.45, false,
                    0.7 * (1.0 - t) * (1.0 - t), age, s);
                FireMesh.palette(FireMesh.BAND);
            }
        }
        // the shock: a shell and a ring over the ground, and crescents
        if (age < 9.0) {
            double t = age / 9.0;
            FireMesh.shell(sink, x, y, z, rr * (0.5 + 2.0 * Math.sqrt(t)), 0xFFFFFF, 0.0, 0.8 * (1.0 - t));
            for (int i = 0; i < 3; i++) {
                direction(seed + 40, i, 0.2, DIR);
                FireMesh.arc(sink, x, y, z, DIR[0], DIR[1], DIR[2], rr * (0.9 + 2.2 * Math.sqrt(t)), 0.25 + 0.25 * rr * (1.0 - t),
                    FireMesh.rand(seed, 50 + i) * 6.28, 3.8, 0.0, 0xFFFFFF, 0.9 * (1.0 - t));
            }
        }
        if (age < 14.0) {
            double t = age / 14.0;
            FireMesh.ring(sink, x, y - rr * 0.3, z, 0.0, 1.0, 0.0, rr * (0.7 + 3.2 * Math.sqrt(t)), rr * 0.7 * (1.0 - t) + 0.4, rr * 0.25,
                0xFFF2D8, 0.75 * (1.0 - t));
        }
        // sparks and rocks on arcs
        for (int i = 0; i < 28; i++) {
            double life = 10.0 + 6.0 * FireMesh.rand(seed + 60, i);
            if (age > life) {
                continue;
            }
            direction(seed + 61, i, 0.6, DIR);
            double speed = (0.6 + 1.0 * FireMesh.rand(seed + 62, i)) * k * 0.6;
            double px = x + DIR[0] * speed * age;
            double py = y + DIR[1] * speed * age - 0.025 * age * age;
            double pz = z + DIR[2] * speed * age;
            FireMesh.streak(sink, px, py, pz, DIR[0] * speed, DIR[1] * speed - 0.05 * age, DIR[2] * speed, 1.4 + rr * 0.3, 0.1 + 0.04 * k,
                0xFFA72E, 1.0 - age / life);
        }
        for (int i = 0; i < 8 + (int) (rr * 1.5); i++) {
            double life = 18.0 + 6.0 * FireMesh.rand(seed + 70, i);
            if (age > life) {
                continue;
            }
            direction(seed + 71, i, 0.75, DIR);
            double speed = (0.35 + 0.5 * FireMesh.rand(seed + 72, i)) * k * 0.5;
            double px = x + DIR[0] * speed * age;
            double py = y + (DIR[1] * 1.6 + 0.4) * speed * age - 0.03 * age * age;
            double pz = z + DIR[2] * speed * age;
            double fade = clamp((life - age) / 4.0);
            FireMesh.shard(sink, px, py, pz, (0.35 + 0.45 * FireMesh.rand(seed + 73, i)) * Math.min(2.2, k) * fade, age * 0.35, seed + i,
                0x5A463A, 1.0);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the bomb (Blast Breath's end)

    /** How long Blast Breath's last explosion and what it leaves behind last (ticks): 9 seconds. */
    public static final double BOMB_LIFE = 180.0;

    /**
     * Blast Breath's last explosion of {@code radius} (its crater's) on the ground at ({@code x}, {@code y}, {@code z}),
     * {@code age} ticks old. A blinding flash; a fireball that climbs on a column of fire and rolls out into a mushroom cloud, burning
     * from white to red and going to smoke over seconds; a shock shell and a ring of dust racing far over the ground; rocks and sparks
     * on arcs; then the ground round the crater left burning, embers rising out of it and the smoke drifting up and thinning till it
     * is gone. Some 25 puffs at most at once.
     */
    public static void bomb(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age > BOMB_LIFE) {
            return;
        }
        double rr = Math.max(2.0, radius);
        double fb = rr * 1.05; // the fireball's size
        double k = Math.sqrt(rr);
        double life = BOMB_LIFE;
        // the flash and the fire's light (warm, long)
        if (age < 7.0) {
            double t = age / 7.0;
            glow(sink, x, y + fb * 0.4, z, rr * (3.2 + 2.0 * t), 0xFFF6E0, 0.9 * (1.0 - t));
            FireMesh.puff(sink, x, y + fb * 0.35, z, fb * (0.55 + 0.45 * ease(age / 2.5)), 0.0, 1.0, 0.0, 0.2, 0.1, 1.05, 0.0, false,
                1.0 - 0.6 * t, age, seed + 1);
        }
        double top = fb * (0.7 + 2.0 * ease(age / 55.0)); // how high the cloud has climbed
        glow(sink, x, y + top * 0.55, z, rr * 2.6, 0xFFB050, 0.55 * clamp(1.0 - age / 120.0));
        // the stem: a column of fire, then of smoke, under the cloud
        if (age > 4.0) {
            int stem = 4;
            for (int i = 0; i < stem; i++) {
                double u = (i + 0.5) / stem;
                double born = 4.0 + i * 1.5;
                double a = age - born;
                if (a < 0.0) {
                    continue;
                }
                double h = top * u * 0.92;
                double wob = 0.12 * fb * FireMesh.noise(i * 0.7, age * 0.03, 0.0, seed + 5);
                double size = fb * (0.42 - 0.14 * u) * (0.6 + 0.4 * ease(a / 8.0)) * (1.0 + 0.25 * clamp((age - 60.0) / 100.0));
                double heat = 1.05 - a / (55.0 + 35.0 * (1.0 - u));
                double fade = clamp((life - age) / 50.0) * clamp(a / 3.0);
                if (heat > 0.25) {
                    FireMesh.puff(sink, x + wob, y + h, z - wob, size, 0.0, 1.0, 0.0, 0.8, 0.2, heat, 0.6, heat < 0.6, fade, age * 1.2 + i,
                        seed * 7 + i);
                } else {
                    FireMesh.palette(FireMesh.SMOKE);
                    double t = clamp((0.25 - heat) * 1.6);
                    FireMesh.puff(sink, x + wob, y + h, z - wob, size * (1.0 + 0.3 * t), 0.0, 1.0, 0.0, 0.5, 0.12, 0.6 - 0.35 * t, 0.4, false,
                        0.85 * fade, age, seed * 7 + i);
                    FireMesh.palette(FireMesh.BAND);
                }
            }
        }
        // the cloud: a ball of fire that climbs and rolls out into the mushroom's head, then smoke
        int n = 10;
        for (int i = 0; i < n; i++) {
            int s = seed * 13 + i;
            double around = (i + FireMesh.rand(s, 1) * 0.6) / n * Math.PI * 2.0;
            double spread = ease((age - 8.0) / 55.0); // 0 a ball, 1 the mushroom's ring
            double ball = fb * (0.25 + 0.45 * FireMesh.rand(s, 2)) * ease(age / 5.0);
            double ringR = fb * (0.55 + 0.75 * spread) * (1.0 + 0.2 * clamp((age - 60.0) / 110.0));
            double roll = around + age * 0.004;
            double dy = (FireMesh.rand(s, 3) - 0.4) * ball;
            double out = ball + (ringR - ball) * spread;
            double px = x + Math.cos(roll) * out;
            double py = y + top + dy * (1.0 - 0.5 * spread) - fb * 0.15 * spread * FireMesh.rand(s, 4);
            double pz = z + Math.sin(roll) * out;
            double size = fb * (0.5 + 0.22 * FireMesh.rand(s, 5)) * (0.55 + 0.45 * ease(age / 4.0)) * (1.0 + 0.35 * spread);
            double burn = 40.0 + 25.0 * FireMesh.rand(s, 6);
            double heat = 1.1 - 0.8 * age / burn;
            double fade = clamp((life - age) / 60.0);
            if (age < burn) {
                FireMesh.puff(sink, px, py, pz, size, Math.cos(roll), 0.6, Math.sin(roll), 0.5, 0.18, heat, 0.65, heat < 0.6, 1.0, age * 1.3, s);
            } else {
                double t = clamp((age - burn) / 40.0);
                FireMesh.palette(FireMesh.SMOKE);
                FireMesh.puff(sink, px, py, pz, size * (1.0 + 0.25 * t), 0.0, 1.0, 0.0, 0.35, 0.1, 0.7 - 0.4 * t, 0.45, false, 0.92 * fade, age,
                    s);
                FireMesh.palette(FireMesh.BAND);
                // its underside still lit by the fire for a while: a smaller ball of embers inside it, going out
                if (t < 1.0) {
                    FireMesh.puff(sink, px, py - size * 0.35, pz, size * 0.72 * (1.0 - 0.4 * t), 0.0, 1.0, 0.0, 0.3, 0.15, 0.55 - 0.3 * t, 0.5,
                        true, 1.0 - t, age * 1.3, s + 7);
                }
            }
        }
        // the shock: a shell, a ring of dust racing far out over the ground, crescents
        if (age < 12.0) {
            double t = age / 12.0;
            FireMesh.shell(sink, x, y + rr * 0.2, z, rr * (0.6 + 3.6 * Math.sqrt(t)), 0xFFFFFF, 0.0, 0.85 * (1.0 - t));
            for (int i = 0; i < 4; i++) {
                direction(seed + 40, i, 0.3, DIR);
                FireMesh.arc(sink, x, y + rr * 0.3, z, DIR[0], DIR[1], DIR[2], rr * (1.0 + 3.0 * Math.sqrt(t)), 0.3 + 0.3 * rr * (1.0 - t),
                    FireMesh.rand(seed, 50 + i) * 6.28, 3.8, 0.0, 0xFFFFFF, 0.85 * (1.0 - t));
            }
        }
        if (age < 30.0) {
            double t = age / 30.0;
            FireMesh.ring(sink, x, y + 0.2, z, 0.0, 1.0, 0.0, rr * (0.9 + 5.0 * Math.sqrt(t)), rr * 0.9 * (1.0 - t) + 0.6, rr * 0.35 * (1.0 - t),
                0xE8D6BC, 0.7 * (1.0 - t));
            FireMesh.ring(sink, x, y + 0.3, z, 0.0, 1.0, 0.0, rr * (0.7 + 3.2 * Math.sqrt(t)), rr * 0.5 * (1.0 - t) + 0.4, rr * 0.2,
                0xFFE2A8, 0.8 * (1.0 - t));
        }
        // rocks and sparks on arcs
        for (int i = 0; i < 26; i++) {
            double l = 12.0 + 8.0 * FireMesh.rand(seed + 60, i);
            if (age > l) {
                continue;
            }
            direction(seed + 61, i, 0.7, DIR);
            double speed = (0.6 + 1.0 * FireMesh.rand(seed + 62, i)) * k * 0.7;
            FireMesh.streak(sink, x + DIR[0] * speed * age, y + DIR[1] * speed * age - 0.025 * age * age, z + DIR[2] * speed * age,
                DIR[0] * speed, DIR[1] * speed - 0.05 * age, DIR[2] * speed, 1.6 + rr * 0.3, 0.12 + 0.04 * k, 0xFFA72E, 1.0 - age / l);
        }
        int rocks = 10 + (int) (rr * 1.2);
        for (int i = 0; i < rocks; i++) {
            double l = 24.0 + 10.0 * FireMesh.rand(seed + 70, i);
            if (age > l) {
                continue;
            }
            direction(seed + 71, i, 0.8, DIR);
            double speed = (0.35 + 0.55 * FireMesh.rand(seed + 72, i)) * k * 0.55;
            FireMesh.shard(sink, x + DIR[0] * speed * age, y + (DIR[1] * 1.6 + 0.5) * speed * age - 0.03 * age * age, z + DIR[2] * speed * age,
                (0.35 + 0.5 * FireMesh.rand(seed + 73, i)) * Math.min(2.4, k) * clamp((l - age) / 4.0), age * 0.35, seed + i, 0x5A463A, 1.0);
        }
        // what it leaves: the ground round the crater burning, embers rising, for seconds
        int fires = 9;
        for (int i = 0; i < fires; i++) {
            double start = 6.0 + 6.0 * FireMesh.rand(seed + 80, i);
            double end = life - 10.0 - 40.0 * FireMesh.rand(seed + 81, i);
            if (age < start || age > end) {
                continue;
            }
            double a = (i + FireMesh.rand(seed + 82, i) * 0.7) / fires * Math.PI * 2.0;
            double d = rr * (0.85 + 0.35 * FireMesh.rand(seed + 83, i));
            double fx = x + Math.cos(a) * d;
            double fz = z + Math.sin(a) * d;
            double flick = 0.85 + 0.15 * Math.sin(age * 0.9 + i * 2.1) + 0.1 * FireMesh.noise(i, age * 0.2, 0.0, seed + 84);
            double grow = clamp((age - start) / 6.0) * clamp((end - age) / 25.0);
            double size = (1.0 + 0.35 * k) * flick * grow;
            FireMesh.puff(sink, fx, y + size * 0.8, fz, size, 0.0, 1.0, 0.0, 2.2, 0.45, 0.95 - 0.1 * flick, 0.7, true, 1.0, age * 2.0 + i,
                seed + 85 + i);
            if (grow > 0.5) {
                FireMesh.palette(FireMesh.SMOKE);
                double rise = (age * 0.09 + i) % 3.0;
                FireMesh.puff(sink, fx, y + size * 1.6 + rise * size, fz, size * (0.7 + 0.4 * rise), 0.0, 1.0, 0.0, 0.3, 0.1, 0.45, 0.4, false,
                    0.5 * grow * (1.0 - rise / 3.0), age, seed + 90 + i);
                FireMesh.palette(FireMesh.BAND);
            }
        }
        if (age > 10.0) {
            for (int i = 0; i < 18; i++) {
                double cycle = 30.0 + 14.0 * FireMesh.rand(seed + 100, i);
                double t = ((age + FireMesh.rand(seed + 101, i) * cycle) % cycle) / cycle;
                double fade = clamp((life - 20.0 - age) / 40.0);
                double a = FireMesh.rand(seed + 102, i) * Math.PI * 2.0;
                double d = rr * 1.1 * Math.sqrt(FireMesh.rand(seed + 103, i));
                double ex = x + Math.cos(a) * d + 0.6 * Math.sin(t * 6.0 + i);
                double ey = y + 0.5 + t * (3.0 + rr * 0.4);
                double ez = z + Math.sin(a) * d;
                FireMesh.streak(sink, ex, ey, ez, 0.0, 0.08, 0.0, 0.35, 0.07, 0xFFC040, fade * Math.sin(Math.PI * t));
            }
        }
    }

    /** A ball of light: warm, densest in its middle, gone at its edge (alpha blended). */
    public static void glow(FireMesh.Sink sink, double x, double y, double z, double radius, int rgb, double alpha) {
        // never round the eye (a glow the eye is in would tint the whole view): at most just short of it
        double eye = Math.sqrt(x * x + y * y + z * z);
        FireMesh.shell(sink, x, y, z, Math.min(radius, eye * 0.9), rgb, alpha, 0.0);
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
