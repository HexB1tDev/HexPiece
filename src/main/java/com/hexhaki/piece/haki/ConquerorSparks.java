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
package com.hexhaki.piece.haki;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

/**
 * The Conqueror's lightning sparking off its user (pure; client/haki/ConquerorSparksClient lets it go through client/haki/HakiBolts, the
 * same 3D lightning as the release's): bolts leaping off the body as they move, a burst tearing off a drawn blade. They are the release's own
 * bolts cut short: as thick as a release bolt is where it leaves the body ({@link ConquerorStorm#width}), racing out as fast and burning as
 * long, a black body with the rim in the colour of the user's Haki. Every point is relative to the body's feet (blocks).
 */
public final class ConquerorSparks {
    /** The rim's colour (the storm's red). */
    public static final int RED = 0xFF1433;
    /** How fast a bolt races out (blocks a tick): the release's. */
    static final double SPEED = ConquerorStorm.RAGING.speed();
    /** How long one burns: the release's own burn, as {@link ConquerorStorm#RAGING} has it. */
    static final int BURN = ConquerorStorm.RAGING.burnLeast();
    /** How thick one is, of a release bolt where it leaves the body: least, and how much more at most. */
    static final double THICK = 1.15;
    static final double THICKER = 0.55;

    private ConquerorSparks() {
    }

    /** {@code count} bolts off a body {@code height} tall and {@code width} wide, from about its feet (x, y, z: blocks from them). */
    public static List<Bolt> body(int count, double height, double width, long seed) {
        SplittableRandom random = new SplittableRandom(seed ^ 0x5350_4152_4BL);
        List<Bolt> out = new ArrayList<>(count * 4);
        double r = Math.max(0.25, width * 0.5);
        double turn = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < count; i++) {
            // spread round the body, off it below the eyes: its own first person keeps its view
            double a = turn + (i + 0.7 * random.nextDouble()) * Math.PI * 2.0 / count;
            double y = height * (0.2 + 0.5 * random.nextDouble());
            double[] from = {Math.cos(a) * r, y, Math.sin(a) * r};
            double[] dir = ConquerorStorm.normalise(new double[] {Math.cos(a), random.nextDouble(-0.25, 0.9), Math.sin(a)});
            arc(out, random, from, dir, 1.7 + 1.9 * random.nextDouble(), (float) (random.nextDouble() * 3.0));
        }
        return out;
    }

    /**
     * A burst of {@code count} bolts tearing off a blade from {@code base} to {@code tip} (blocks from the feet): out of points all along
     * it, every way, the longest down to the ground ({@code floor}: the ground's height under the feet, usually 0).
     */
    public static List<Bolt> blade(double[] base, double[] tip, int count, double floor, long seed) {
        SplittableRandom random = new SplittableRandom(seed ^ 0x424C_4144_45L);
        List<Bolt> out = new ArrayList<>(count * 2);
        for (int i = 0; i < count; i++) {
            double t = random.nextDouble();
            double[] from = {base[0] + (tip[0] - base[0]) * t, base[1] + (tip[1] - base[1]) * t, base[2] + (tip[2] - base[2]) * t};
            double[] dir = Sphere.unit(random);
            double length = 1.2 + 2.4 * random.nextDouble();
            if (i % 4 == 0) {
                // down to the ground: lightning grounding off the blade
                dir = ConquerorStorm.normalise(new double[] {dir[0] * 0.5, -1.0, dir[2] * 0.5});
                length = Math.max(length, from[1] - floor + 0.6);
            }
            arc(out, random, from, dir, length, (float) (random.nextDouble() * 2.0));
        }
        return out;
    }

    /**
     * 3.6.5 (the owner: "I also found traces of the old Haki in the wifi haki, it should use our latest one"): WiFi Haki's strike on the
     * one Haki lightning, from {@code from} (where it leaves the blade) to {@code to} (blocks from the feet): one crooked stroke racing
     * out to it, thicker the more {@code power} (0 to 1), with two or three forks breaking off along the way; its tips sharp.
     */
    public static List<Bolt> wifi(double[] from, double[] to, double power, int travel, long seed) {
        SplittableRandom random = new SplittableRandom(seed ^ 0x5749_4649L);
        List<Bolt> out = new ArrayList<>();
        double dx = to[0] - from[0];
        double dy = to[1] - from[1];
        double dz = to[2] - from[2];
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 0.2) {
            return out;
        }
        float width = (float) (0.06 + 0.05 * Math.max(0.0, Math.min(1.0, power)));
        float crawl = (float) Math.max(1.0, travel);
        int life = Math.max(6, travel + 6);
        out.addAll(ConquerorStorm.strike(from, to, width, 0.3F, RED, 0.0F, life, crawl, random.nextLong()));
        int forks = 2 + random.nextInt(2);
        for (int i = 0; i < forks; i++) {
            double t = 0.2 + 0.6 * random.nextDouble();
            double[] mid = {from[0] + dx * t, from[1] + dy * t, from[2] + dz * t};
            double[] fork = ConquerorStorm.normalise(new double[] {dx / length + random.nextDouble(-0.9, 0.9), dy / length + random.nextDouble(-0.9, 0.9),
                dz / length + random.nextDouble(-0.9, 0.9)});
            double l = length * (0.15 + 0.2 * random.nextDouble());
            double[] end = {mid[0] + fork[0] * l, mid[1] + fork[1] * l, mid[2] + fork[2] * l};
            out.addAll(ConquerorStorm.strike(mid, end, width * 0.55F, 0.2F, RED, (float) (crawl * t), life - 2, (float) (crawl * l / length),
                random.nextLong()));
        }
        return out;
    }

    /** One bolt from {@code from} along {@code dir}, {@code length} blocks: the release's, cut short; now and then a branch off its middle. */
    static void arc(List<Bolt> out, SplittableRandom random, double[] from, double[] dir, double length, float delay) {
        double[] to = {from[0] + dir[0] * length, from[1] + dir[1] * length, from[2] + dir[2] * length};
        float width = (float) (ConquerorStorm.width(0.0, 1.0) * (THICK + THICKER * random.nextDouble()));
        int burn = BURN + random.nextInt(ConquerorStorm.RAGING.burnSpread());
        out.addAll(ConquerorStorm.strike(from, to, width, 0.25F, RED, delay, burn, (float) (length / SPEED), random.nextLong()));
        if (random.nextDouble() < 0.6) {
            double t = 0.35 + 0.3 * random.nextDouble();
            double[] mid = {from[0] + (to[0] - from[0]) * t, from[1] + (to[1] - from[1]) * t, from[2] + (to[2] - from[2]) * t};
            double[] fork = ConquerorStorm.normalise(new double[] {dir[0] + random.nextDouble(-1, 1), dir[1] + random.nextDouble(-1, 1),
                dir[2] + random.nextDouble(-1, 1)});
            double l = length * (0.35 + 0.3 * random.nextDouble());
            double[] end = {mid[0] + fork[0] * l, mid[1] + fork[1] * l, mid[2] + fork[2] * l};
            float d = delay + (float) (t * length / SPEED);
            out.addAll(ConquerorStorm.strike(mid, end, width * 0.6F, 0.2F, RED, d, burn - 1, (float) (l / SPEED), random.nextLong()));
        }
    }
}
