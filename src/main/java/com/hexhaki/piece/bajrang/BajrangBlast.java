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
package com.hexhaki.piece.bajrang;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Bajrang Gun's air and blast (POINT ONE: 3D meshes, lit and banded; a hit reads through light, rings of shock, dust and debris, never
 * ink lines, and nothing runs along the ground). Pure, previewable (tools/preview/BajrangShots).
 * <ul>
 *   <li>The dive: the air torn past the falling fist (streaks rushing up round it) and the shock cone of air at its leading face.</li>
 *   <li>The blast: a white flash where the fist lands, a dome of shock racing out to the blast's edge (its rim in the Ryou's colour when
 *       it is on), three rings of shock out over the ground, a low skirt of dust rolling out at the dome's foot, rocks thrown out (on a
 *       sea, where no ground is broken, white spray and lumps of water).</li>
 * </ul>
 */
public final class BajrangBlast {
    /** How long the blast is drawn (ticks after the landing). */
    public static final double LIFE = 70.0;
    public static final int FLASH = 0xFFFFFF;
    public static final int SHOCK = 0xFFF2DC;
    public static final int[] ROCKS = {0x6E6258, 0x5B5048, 0x7A6A55, 0x4E463F, 0x6B4F33};
    static final int[] SPRAY = {0xE8F6FF, 0xBFE2F5, 0x8CC4E8, 0xD6EEFA, 0x6FAEDB};
    static final int DUST = 30;
    static final int THROWN = 34;

    private BajrangBlast() {
    }

    static double outCubic(double u) {
        double v = 1.0 - Math.max(0.0, Math.min(1.0, u));
        return 1.0 - v * v * v;
    }

    /**
     * The blast where the fist landed ({@code x}, {@code y}, {@code z}: the ground's point under it, relative to the eye), {@code radius}
     * its reach, {@code age} ticks after the landing, at {@code power} (1 a perfect run's), the Ryou's colour {@code rim} (0: none).
     */
    public static void draw(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double power, int rim, int seed) {
        draw(sink, x, y, z, radius, age, power, rim, seed, false);
    }

    /** As above; {@code sea}: it landed on water. */
    public static void draw(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double power, int rim, int seed,
                            boolean sea) {
        if (age < 0.0 || age > LIFE || radius < 0.5) {
            return;
        }
        boolean perfect = power >= 1.0;
        int spread = BajrangClock.spread(power);
        // the flash where it struck
        if (age < 9.0) {
            double k = 1.0 - age / 9.0;
            FireMesh.shell(sink, x, y + radius * 0.05, z, radius * (0.3 + 0.25 * Math.min(1.0, age / 3.0)), FLASH, 0.9 * k, 0.3 * k);
            FireMesh.vast(sink, x, y + radius * 0.05, z, radius * (0.45 + 0.35 * Math.min(1.0, age / 4.0)), SHOCK, 0.35 * k, 0.6 * k);
        }
        // the dome of shock racing out, its rim in the Haki's colour
        double grow = outCubic(age / spread);
        double fade = Math.max(0.0, 1.0 - age / (spread + 16.0));
        if (fade > 0.0) {
            double dome = radius * grow;
            FireMesh.vast(sink, x, y, z, dome, SHOCK, 0.05 * fade, (perfect ? 0.8 : 0.6) * fade);
            if (rim != 0) {
                FireMesh.vast(sink, x, y, z, dome * 0.97, rim, 0.0, 0.55 * fade);
            }
        }
        // rings of shock out over the ground
        for (int k = 0; k < 3; k++) {
            double a = age - k * 4.5;
            if (a < 0.0 || a > 28.0) {
                continue;
            }
            double u = a / 28.0;
            double ring = radius * (1.1 + 0.2 * k) * outCubic(u * 1.3);
            double width = Math.max(1.2, radius * 0.11) * (1.0 - 0.5 * u);
            FireMesh.ring(sink, x, y + 0.35 + k * 0.25, z, 0, 1, 0, ring, width, radius * 0.05, k == 1 && rim != 0 ? rim : FLASH,
                0.85 * Math.pow(1.0 - u, 1.5));
        }
        // a low skirt of dust rolling out at the foot of the dome, thinning away (never a wall: the fist and the user stay in sight)
        FireMesh.palette(sea ? FireMesh.AIR : FireMesh.SMOKE);
        try {
            double out = outCubic(age / (spread + 12.0));
            double thin = age < 14.0 ? 1.0 : Math.max(0.0, 1.0 - (age - 14.0) / (LIFE - 14.0));
            for (int k = 0; k < DUST; k++) {
                double a = Math.PI * 2.0 * k / DUST + 0.25 * FireMesh.rand(seed, k);
                double d = radius * (0.3 + 0.8 * out) * (0.85 + 0.25 * FireMesh.rand(seed, k + 50));
                double size = radius * (0.035 + 0.025 * FireMesh.rand(seed, k + 100)) * (1.0 + age / 22.0);
                FireMesh.puff(sink, x + Math.cos(a) * d, y + size * 0.5, z + Math.sin(a) * d, size, Math.cos(a), 0.15, Math.sin(a), 0.5, 0.2,
                    0.55 + 0.25 * FireMesh.rand(seed, k + 150), 0.35, false, 0.7 * thin, age, seed + k);
            }
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
        // rocks thrown out of the crater
        if (age < 40.0) {
            for (int k = 0; k < THROWN; k++) {
                double a = Math.PI * 2.0 * FireMesh.rand(seed, k + 500);
                double speed = radius * (0.035 + 0.04 * FireMesh.rand(seed, k + 550));
                double up = 0.9 + 0.8 * FireMesh.rand(seed, k + 600);
                double px = x + Math.cos(a) * speed * age;
                double pz = z + Math.sin(a) * speed * age;
                double py = y + up * age - 0.06 * age * age;
                if (py < y - 1.0) {
                    continue;
                }
                double size = 0.5 + radius * 0.04 * FireMesh.rand(seed, k + 650);
                FireMesh.shard(sink, px, py, pz, size, age * 0.3 + k, seed + k, (sea ? SPRAY : ROCKS)[k % ROCKS.length], Math.min(1.0, (40.0 - age) / 8.0));
            }
        }
    }

    /** The air torn past the fist falling at its middle ({@code x}, {@code y}, {@code z}, radius {@code r}), {@code time} running. */
    public static void dive(FireMesh.Sink sink, double x, double y, double z, double r, double time, int seed) {
        for (int k = 0; k < 16; k++) {
            double a = Math.PI * 2.0 * FireMesh.rand(seed, k);
            double out = r * (1.05 + 0.4 * FireMesh.rand(seed, k + 20));
            double phase = (time * 0.45 + FireMesh.rand(seed, k + 40)) % 1.0;
            double py = y - r + phase * r * 3.2;
            FireMesh.streak(sink, x + Math.cos(a) * out, py, z + Math.sin(a) * out, 0, 1, 0, r * (0.6 + 0.4 * FireMesh.rand(seed, k + 60)),
                Math.max(0.05, r * 0.025), FLASH, 0.55 * Math.sin(Math.PI * phase));
        }
        // the cone of shocked air at the fist's leading face
        FireMesh.ring(sink, x, y - r * 0.92, z, 0, -1, 0, r * 0.95, r * 0.3, -r * 0.35, FLASH, 0.5);
        FireMesh.ring(sink, x, y - r * 0.6, z, 0, -1, 0, r * 1.15, r * 0.2, -r * 0.3, FLASH, 0.3);
    }
}
