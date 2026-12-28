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
package com.hexhaki.piece.ancient;

import static com.hexhaki.piece.matter.Matter.rnd;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.matter.Matter;

/**
 * What the ancient cannons look like at work (pure): meshes of light in the world, no particles. Every place is seen from the eye, and
 * (fx, fy, fz) is the gun's own way, a unit vector.
 *
 * <ul>
 *   <li>Nature's Might: sea-green light with a white heart, bands of old gold running down it;</li>
 *   <li>the Gravitic Cannon: a bell of crushing weight, front after front, wider and wider;</li>
 *   <li>the Ice Blaster: a thin pale beam with frost turning round it, and ice standing where it strikes.</li>
 * </ul>
 */
public final class AncientArt {
    /** The green light, its gold, the pressed air of the gravitic wave, winter. */
    static final Matter DEEP = new Matter(0x02231F, 0x04463E, 0x0A7A6A, 0x12AE94, 0x28DDB8, 0x70F4D6, 0xB4FFEC, 0xE4FFF8, 0xFFFFFF);
    static final Matter GOLD = new Matter(0x2E1A04, 0x5C3606, 0x94600C, 0xC98A18, 0xF0B42E, 0xFFD25C, 0xFFE596, 0xFFF5D2, 0xFFFFFF);
    static final Matter ROAR = new Matter(0x4A4238, 0x7A6E5C, 0xA89A82, 0xCDBFA4, 0xE6DBC2, 0xF4ECD8, 0xFBF7EA, 0xFFFDF6, 0xFFFFFF);
    static final Matter COLD = new Matter(0x0A1E3C, 0x14406E, 0x2A6EA8, 0x4C9CD6, 0x7CC4F0, 0xAADFFB, 0xD0F0FF, 0xEAF9FF, 0xFFFFFF);

    private static final double TURN = Matter.TURN;
    private static final int SIDES = 14;
    /** The neck of their barrels, where the ring of their strength runs, and how wide that is (the model's sixteenths). */
    private static final double NECK = 17.4;
    private static final double NECK_WIDE = 7.0;
    private static final double[] AXES = new double[6];
    private static final double[] WAS = new double[3 * (SIDES + 1)];
    private static final int[] WAS_LIT = new int[SIDES + 1];
    private static final double[] NOW = new double[3 * (SIDES + 1)];
    private static final int[] NOW_LIT = new int[SIDES + 1];

    private AncientArt() {
    }

    static Matter of(AncientGun gun) {
        return gun == AncientGun.PLUTON ? DEEP : gun == AncientGun.GAON ? ROAR : COLD;
    }

    /** The colour an ancient cannon is known by (0xRRGGBB). */
    public static int colour(AncientGun gun) {
        return gun == AncientGun.PLUTON ? 0x28DDB8 : gun == AncientGun.GAON ? 0xF0B42E : 0x7CC4F0;
    }

    /**
     * One skin of a beam {@code len} long from (x, y, z), {@code from} blocks out of the gun's glass: {@code near} wide there but for the
     * glass's own narrowness ({@code bore}), and {@code far} at its end. The heart is solid where
     * it is looked through, the skin round it bright at its outline.
     */
    private static void skin(FireMesh.Sink sink, Matter light, double x, double y, double z, double fx, double fy, double fz, double from, double bore, double len, double near, double far,
        boolean heart, boolean blunt, double alpha, double time, int seed) {
        FireMesh.basis(fx, fy, fz, AXES);
        double ax = AXES[0];
        double ay = AXES[1];
        double az = AXES[2];
        double bx = AXES[3];
        double by = AXES[4];
        double bz = AXES[5];
        double open = Math.min(len * 0.5, spread(near) - from);
        int mouth = open > 0.0 ? 10 : 0; // (rounded where it opens before the gun, which is seen from near)
        int rings = mouth + Math.max(6, Math.min(26, (int) Math.ceil(len / (near * 1.8))));
        for (int j = 0; j <= rings; j++) {
            double k = j < mouth ? open * j / mouth : mouth == 0 ? len * j / rings : open + (len - open) * (j - mouth) / (rings - mouth);
            double cx = x + fx * k;
            double cy = y + fy * k;
            double cz = z + fz * k;
            double away = Math.max(0.5, Math.sqrt(cx * cx + cy * cy + cz * cz));
            double end = blunt ? 1.0 : Matter.smooth((len - k) / (near * 5.0));
            double wide = opening(near + (far - near) * k / len, from + k, bore) * (0.04 + 0.96 * end)
                * (1.0 + 0.05 * Math.sin(k * 1.1 - time * 2.2));
            double clear = Matter.smooth((away - 0.7) / 2.0); // never a wall of light before the gunner's own eye
            double veil = Matter.smooth((from + k) / spread(near)); // (heart and skin lie one on the other in the mouth: only its outline there)
            double born = from > 0.0 ? alpha * Matter.smooth(k / (len * 0.45)) : alpha; // (what has left the gun thins out behind)
            for (int i = 0; i <= SIDES; i++) {
                double a = TURN * (i % SIDES) / SIDES;
                double c = Math.cos(a);
                double s = Math.sin(a);
                double nx = ax * c + bx * s;
                double ny = ay * c + by * s;
                double nz = az * c + bz * s;
                double rough = FireMesh.noise(c * 1.5 + seed, s * 1.5, k * 0.4 - time * 0.9, seed);
                double r = wide * (1.0 + (heart ? 0.10 : 0.22) * rough);
                double px = cx + nx * r;
                double py = cy + ny * r;
                double pz = cz + nz * r;
                double face = Math.min(1.0, Math.abs(nx * px + ny * py + nz * pz) / Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz)));
                double edge = 1.0 - face;
                NOW[i * 3] = px;
                NOW[i * 3 + 1] = py;
                NOW[i * 3 + 2] = pz;
                NOW_LIT[i] = heart ? light.light(8.0 - 1.6 * edge + 0.4 * rough, born * Matter.smooth(face * 2.8) * (0.35 + 0.65 * clear))
                    : light.light(3.2 + 2.4 * edge + 1.3 * rough * veil, born * (0.66 * edge * edge + veil * (0.10 + 0.24 * Math.max(0.0, rough))) * clear);
            }
            for (int i = 0; j > 0 && i < SIDES; i++) {
                int p = i * 3;
                FireMesh.quad(sink, WAS[p], WAS[p + 1], WAS[p + 2], WAS_LIT[i], WAS[p + 3], WAS[p + 4], WAS[p + 5], WAS_LIT[i + 1], NOW[p + 3], NOW[p + 4], NOW[p + 5], NOW_LIT[i + 1],
                    NOW[p], NOW[p + 1], NOW[p + 2], NOW_LIT[i]);
            }
            System.arraycopy(NOW, 0, WAS, 0, NOW.length);
            System.arraycopy(NOW_LIT, 0, WAS_LIT, 0, NOW_LIT.length);
        }
    }

    /** How wide what is {@code wide} further out still is {@code k} blocks from the mouth of the gun: the bore's own width there, opening after. */
    public static double opening(double wide, double k, double bore) {
        double least = Math.min(bore, wide);
        return least + (wide - least) * Matter.smooth(k / spread(wide));
    }

    /** How far in front of the gun what is {@code wide} has opened to all its width (blocks). */
    private static double spread(double wide) {
        return 1.2 + wide * 1.8;
    }

    /** The gun gathering itself, {@code u} of the way (0 to 1): light drawn into its mouth from all round, a knot of it that swells there. */
    public static void gather(FireMesh.Sink sink, AncientGun gun, double x, double y, double z, double fx, double fy, double fz, double u, double time, int seed) {
        Matter light = of(gun);
        double k = Matter.clamp(u);
        double r = gun.near * (0.25 + 0.75 * Matter.ease(k));
        double cx = x + fx * r * 0.6;
        double cy = y + fy * r * 0.6;
        double cz = z + fz * r * 0.6;
        int lines = Matter.count(26, 10);
        for (int i = 0; i < lines; i++) {
            double in = (rnd(seed, i) + time * (0.045 + 0.03 * k)) % 1.0;
            double b = Math.asin(1.9 * (i + 0.5) / lines - 0.95);
            double a = i * Matter.GOLDEN + in * 1.4;
            double c = Math.cos(b);
            double out = r * (4.2 * (1.0 - in) * (1.0 - in) + 0.4);
            double tail = out + r * 1.1 * (1.0 - in);
            double wx = Math.cos(a) * c;
            double wy = Math.sin(b);
            double wz = Math.sin(a) * c;
            light.streak(sink, cx + wx * tail, cy + wy * tail, cz + wz * tail, cx + wx * out, cy + wy * out, cz + wz * out, r * 0.09, 6.2, Matter.smooth(in * 5.0) * (0.35 + 0.65 * k));
        }
        for (int i = 0; i < 2; i++) {
            double in = 1.0 - (time * 0.06 + i * 0.5) % 1.0;
            light.front(sink, cx + fx * r * 1.8 * in, cy + fy * r * 1.8 * in, cz + fz * r * 1.8 * in, fx, fy, fz, r * (0.8 + 2.0 * in), r * 0.3, 0.4, 0.75 * k * (1.0 - in), time, seed + i);
        }
        light.flare(sink, cx, cy, cz, r * (0.9 + 0.12 * Math.sin(time * 1.9)), 7.4, 0.35 + 0.6 * k);
    }

    /**
     * The shot {@code t} ticks into it, {@code len} blocks long: as far as it goes, or to what stands in its way ({@code stopped}). It comes
     * up in a tick or two and thins away at its end.
     */
    public static void shot(FireMesh.Sink sink, AncientGun gun, double x, double y, double z, double fx, double fy, double fz, double len, boolean stopped, double t, double time,
        int seed) {
        double left = Matter.smooth((gun.lasts - t) / 8.0);
        if (t < 0.0 || left < 0.02 || len < 0.5) {
            return;
        }
        double up = Matter.ease(Matter.clamp(t / 3.0));
        double reach = Math.min(len, gun.reach * Matter.ease(Matter.clamp((t + 1.0) / 5.0)));
        boolean met = stopped && reach >= len - 0.01;
        if (gun == AncientGun.GAON) {
            roar(sink, x, y, z, fx, fy, fz, len, t, time, seed);
            return;
        }
        Matter light = of(gun);
        double bore = gun.bore / 16.0; // (every shot leaves the barrel as narrow as its glass, and only opens in front of it)
        double near = gun.near * (0.35 + 0.65 * up) * (0.2 + 0.8 * left);
        double far = gun.wide(reach) * (0.35 + 0.65 * up) * (0.2 + 0.8 * left);
        skin(sink, light, x, y, z, fx, fy, fz, 0.0, bore * 0.6, reach, near * 0.48, far * 0.48, true, met, left, time, seed);
        skin(sink, light, x, y, z, fx, fy, fz, 0.0, bore, reach, near, far, false, met, left, time, seed + 7);
        double away = Math.max(0.5, Math.sqrt(x * x + y * y + z * z));
        double seen = Matter.clamp((away - 1.5) / 3.0);
        double before = 1.0 - Math.min(near * 2.6, away * 0.5) / away; // (its glow wholly before the beam, never sorted in among its faces)
        light.flare(sink, x * before, y * before, z * before, near * before * (1.5 + 0.2 * Math.sin(time * 2.3)), 6.4, left * (0.3 + 0.6 * seen));
        if (gun == AncientGun.PLUTON) {
            // the bands of gold that run down it, one after another
            int bands = Matter.count(10, 5);
            for (int i = 0; i < bands; i++) {
                double u = ((i + 0.5) / bands + time * 0.045) % 1.0;
                double k = reach * u;
                double w = near + (far - near) * u;
                GOLD.front(sink, x + fx * k, y + fy * k, z + fz * k, fx, fy, fz, w * (1.25 + 0.3 * u), w * 0.34, 0.8, 0.9 * left * Matter.smooth(k / 3.0) * Matter.smooth((1.0 - u) * 6.0), time, seed + i);
            }
        }
        frost(sink, gun, x, y, z, fx, fy, fz, reach, near, left, time, seed);
        if (met) {
            splash(sink, gun, x + fx * reach, y + fy * reach, z + fz * reach, -fx, -fy, -fz, far, left, t, time, seed);
        }
    }

    /** What is carried round a beam as it goes: splinters of ice, or drops of the green light itself. */
    private static void frost(FireMesh.Sink sink, AncientGun gun, double x, double y, double z, double fx, double fy, double fz, double len, double wide, double left, double time, int seed) {
        FireMesh.basis(fx, fy, fz, AXES);
        double[] axes = AXES.clone();
        int bits = Matter.count(gun == AncientGun.FROST ? 44 : 22, 10);
        for (int i = 0; i < bits; i++) {
            double u = (rnd(seed, i + 300) + time * (0.02 + 0.02 * rnd(seed, i + 400))) % 1.0;
            double a = i * Matter.GOLDEN + time * 0.16;
            double r = wide * (1.3 + 0.9 * rnd(seed, i + 500)) * Matter.smooth(u * 9.0);
            double c = Math.cos(a) * r;
            double s = Math.sin(a) * r;
            double px = x + fx * len * u + axes[0] * c + axes[3] * s;
            double py = y + fy * len * u + axes[1] * c + axes[4] * s;
            double pz = z + fz * len * u + axes[2] * c + axes[5] * s;
            double shine = left * Math.sin(Math.PI * u);
            if (gun == AncientGun.FROST) {
                FireMesh.shard(sink, px, py, pz, 0.16 + 0.2 * rnd(seed, i + 600), time * 0.3 + i, seed + i, i % 3 == 0 ? 0xEAF9FF : 0x9AD8F8, 0.9 * shine);
            } else {
                DEEP.streak(sink, px - fx * 1.6, py - fy * 1.6, pz - fz * 1.6, px, py, pz, 0.07, 6.6, shine);
            }
        }
    }

    /** Where a beam is stopped: its light thrown back, and with winter's the ice that grows there. */
    private static void splash(FireMesh.Sink sink, AncientGun gun, double x, double y, double z, double bx, double by, double bz, double wide, double left, double t, double time, int seed) {
        Matter light = of(gun);
        light.flare(sink, x + bx * 0.3, y + by * 0.3, z + bz * 0.3, wide * (3.0 + 0.4 * Math.sin(time * 1.7)), 6.6, 0.95 * left);
        for (int i = 0; i < 3; i++) {
            double u = (time * 0.09 + i / 3.0) % 1.0;
            light.front(sink, x + bx * 0.3, y + by * 0.3, z + bz * 0.3, bx, by, bz, wide * (0.8 + 3.2 * u), wide * 0.5, 0.9, 0.85 * left * (1.0 - u), time, seed + i);
        }
        light.sparks(sink, x, y, z, Matter.count(26, 10), wide * 5.0, 0.6, time * 1.4 % 14.0, 14.0, 0.16, seed + (int) (time * 0.1));
        if (gun != AncientGun.FROST) {
            return;
        }
        FireMesh.basis(bx, by, bz, AXES);
        double[] axes = AXES.clone();
        double grown = Matter.ease(Matter.clamp(t / 14.0));
        int spikes = Matter.count(18, 9);
        for (int i = 0; i < spikes; i++) {
            double a = i * Matter.GOLDEN;
            double out = wide * (0.4 + 1.9 * Math.sqrt((i + 0.5) / spikes));
            double c = Math.cos(a);
            double s = Math.sin(a);
            double rx = axes[0] * c + axes[3] * s;
            double ry = axes[1] * c + axes[4] * s;
            double rz = axes[2] * c + axes[5] * s;
            double tall = wide * (0.7 + 1.2 * rnd(seed, i + 700)) * grown;
            double px = x + rx * out;
            double py = y + ry * out;
            double pz = z + rz * out;
            FireMesh.tube(sink, px, py, pz, px + (bx + rx * 0.7) * tall, py + (by + ry * 0.7) * tall, pz + (bz + rz * 0.7) * tall, wide * 0.17, 0.01,
                0x6FB8EA, 0xEAF9FF, 0xBFE8FF, 0.5, 0.94 * left, 0.0, 0.0, seed + i);
        }
    }

    /** The Gravitic Cannon's one wave: fronts of pressed air that open like a bell as they run out, the dust and the spray they tear along. */
    private static void roar(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double len, double t, double time, int seed) {
        AncientGun gun = AncientGun.GAON;
        double life = gun.lasts;
        double bore = gun.bore / 16.0;
        FireMesh.basis(fx, fy, fz, AXES);
        double[] axes = AXES.clone();
        double flash = Matter.smooth(1.0 - t / 6.0);
        double seen = Matter.clamp((Math.sqrt(x * x + y * y + z * z) - 2.0) / 9.0); // (its flash is for those far off: the gun stays to be seen)
        GOLD.flare(sink, x + fx * 0.5, y + fy * 0.5, z + fz * 0.5, gun.near * (0.8 + 0.5 * flash) * (1.0 + 1.6 * seen), 7.2, (0.4 + 0.55 * seen) * flash);
        // the pressed air itself: a slug of it with a hard round face, everything behind it torn open like a bell
        double slug = Matter.clamp((t + 0.8) / (life - 5.0));
        if (slug < 1.0) {
            double head = len * Matter.ease(slug);
            double from = Math.max(0.0, head - 16.0 - 8.0 * slug) * Matter.smooth((slug - 0.3) / 0.3); // (out of the barrel itself before it lets go of it)
            double w0 = gun.wide(from) * 0.55;
            double w1 = opening(gun.wide(head), head, bore);
            double fade = Matter.smooth((1.0 - slug) * 2.6);
            skin(sink, ROAR, x + fx * from, y + fy * from, z + fz * from, fx, fy, fz, from, bore, head - from, w0, w1, false, true, 0.95 * fade, time, seed + 3);
            skin(sink, GOLD, x + fx * from, y + fy * from, z + fz * from, fx, fy, fz, from, bore, head - from, w0 * 0.5, w1 * 0.45, false, true, 0.9 * fade, time, seed + 9);
            for (int i = 0; i < 4; i++) {
                double in = 1.0 - i * 0.24;
                ROAR.front(sink, x + fx * (head + w1 * 0.16 * i), y + fy * (head + w1 * 0.16 * i), z + fz * (head + w1 * 0.16 * i), fx, fy, fz, w1 * in, w1 * 0.3, 0.7, fade, time, seed + 20 + i);
            }
            FireMesh.basis(fx, fy, fz, AXES);
        }
        int fronts = 9;
        for (int i = 0; i < fronts; i++) {
            double u = Matter.clamp((t - i * 1.1) / (life - 6.0));
            if (u <= 0.0 || u >= 1.0) {
                continue;
            }
            double k = len * Matter.ease(u);
            double w = opening(gun.wide(k), k, bore) * (1.0 - 0.06 * i);
            double alpha = Matter.smooth((1.0 - u) * 2.2) * (1.0 - 0.06 * i) * Matter.smooth(u * 8.0);
            (i % 2 == 0 ? GOLD : ROAR).front(sink, x + fx * k, y + fy * k, z + fz * k, fx, fy, fz, w, w * 0.4, 1.7, 0.95 * alpha, time, seed + i);
        }
        int lines = Matter.count(90, 30);
        for (int i = 0; i < lines; i++) {
            double u = Matter.clamp((t - 6.0 * rnd(seed, i)) / (life - 2.0));
            if (u <= 0.0 || u >= 1.0) {
                continue;
            }
            double k = len * Matter.ease(u);
            double a = i * Matter.GOLDEN + 0.5 * u;
            double off = 0.25 + 0.75 * Math.sqrt(rnd(seed, i + 60));
            double r = opening(gun.wide(k), k, bore) * off;
            double back = Math.min(k, 3.0 + 4.0 * rnd(seed, i + 90));
            double r0 = opening(gun.wide(k - back), k - back, bore) * off; // (each line runs out of the mouth itself)
            double c = Math.cos(a);
            double s = Math.sin(a);
            double ox = axes[0] * c + axes[3] * s;
            double oy = axes[1] * c + axes[4] * s;
            double oz = axes[2] * c + axes[5] * s;
            ROAR.streak(sink, x + fx * (k - back) + ox * r0, y + fy * (k - back) + oy * r0, z + fz * (k - back) + oz * r0, x + fx * k + ox * r, y + fy * k + oy * r, z + fz * k + oz * r, 0.16,
                6.8, Matter.smooth((1.0 - u) * 2.0));
        }
    }

    /**
     * How much of its strength is back, to be read from behind it and from before: a ring of light round the neck of its barrel that closes as it
     * fills ({@code full}, 0 to 1), a broken one turning the other way behind it, and its glass, lit once it is ready. (x, y, z): its glass;
     * {@code size}: the size its model stands at (ancient/AncientMount).
     */
    public static void collar(FireMesh.Sink sink, AncientGun gun, double x, double y, double z, double fx, double fy, double fz, double size, double full, double time, int seed) {
        Matter light = gun == AncientGun.GAON ? GOLD : of(gun);
        double k = Matter.clamp(full);
        double shine = 0.35 + 0.6 * k;
        double wide = NECK_WIDE / 16.0 * size;
        double back = (gun.glass - NECK) / 16.0 * size;
        double nx = x - fx * back;
        double ny = y - fy * back;
        double nz = z - fz * back;
        light.front(sink, nx, ny, nz, fx, fy, fz, wide, wide * 0.24, 0.5, shine, 0.0, Math.max(0.06, k), time * 0.5, seed);
        for (int i = 0; i < 3; i++) {
            double from = (i / 3.0 - time * 0.006) % 1.0 + 1.0;
            light.front(sink, nx - fx * wide * 0.5, ny - fy * wide * 0.5, nz - fz * wide * 0.5, fx, fy, fz, wide * 1.12, wide * 0.18, 0.4, shine * 0.8, from, from + 0.2, time * 0.4, seed + i);
        }
        if (k >= 1.0) {
            light.flare(sink, x + fx * 0.05, y + fy * 0.05, z + fz * 0.05, gun.bore / 16.0 * size * (2.2 + 0.2 * Math.sin(time * 0.2)), 6.0, 0.5);
        }
    }
}
