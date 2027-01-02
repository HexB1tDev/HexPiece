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

import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.BoltMesh;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.HakiColour;
import java.util.ArrayList;
import java.util.List;

/**
 * The Conqueror's Haki on the stolen tremor: lightning crawling over the glass of the quake and leaping off it, running through broken air,
 * bursting out of whatever bursts. It is the one Haki lightning of the release (haki/ConquerorStorm's strokes, haki/BoltMesh's round tubes) in
 * the colour of its user's will ({@link #whose}). The quake carries this and nothing else: no darkness touches it. {@link TremorArt} fills one
 * of these every frame, round the eye; the game and the previews draw what is in it. Pure: no game class.
 */
public final class TremorHaki {
    /** How long a bolt stands before another breaks out elsewhere (ticks, and how many more at most). */
    private static final double LIVES = 5.0;
    private static final double LONGER = 4.0;
    /** How far into its life a bolt is first seen: a beginning shorter than it is thick is a dot, not lightning. */
    private static final double BORN = 1.4;
    /** How thick a bolt is at its thickest, of the quake it is on. */
    private static final double THIN = 0.045;
    private static final double THICK = 0.075;
    /** How wide its light is round it, in widths of the bolt: a thread of a core in a bright light of the will's colour. */
    private static final double LIGHT = 4.6;
    /** The least such a bolt is ever drawn, of a storm's least ({@link Bolt#least}). */
    private static final double FINE = 0.35;
    /** The length a bolt's path is made at (blocks): long enough for the release's crooked runs, then brought down to its own. */
    private static final double MADE = 20.0;

    public final List<Bolt> bolts = new ArrayList<>();
    private double[] ages = new double[64];
    private int rim = HakiColour.CONQUEROR & 0xFFFFFF;

    /** Whose lightning it is that comes next: its rim's colour. */
    public TremorHaki whose(int rgb) {
        this.rim = rgb & 0xFFFFFF;
        return this;
    }

    public int rim() {
        return this.rim;
    }

    public void clear() {
        this.bolts.clear();
    }

    /** How old each of {@link #bolts} is (ticks). */
    public double[] ages() {
        return this.ages;
    }

    private static double rand(int seed, int i) {
        long h = seed * 0x9E3779B97F4A7C15L + i * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return ((h ^ h >>> 31) >>> 11) * 0x1.0p-53;
    }

    private void add(Bolt bolt, double age) {
        if (this.bolts.size() >= this.ages.length) {
            this.ages = java.util.Arrays.copyOf(this.ages, this.ages.length * 2);
        }
        this.ages[this.bolts.size()] = age + BORN;
        this.bolts.add(bolt.tinted(this.rim));
    }

    /** A unit vector any way at all. */
    private static double[] any(int seed, int i) {
        double h = rand(seed, i) * 2.0 - 1.0;
        double a = rand(seed, i + 1) * Math.PI * 2.0;
        double c = Math.sqrt(Math.max(0.0, 1.0 - h * h));
        return new double[] {Math.cos(a) * c, h, Math.sin(a) * c};
    }

    /** A crooked stroke from {@code a} to {@code b}, {@code thick} at its thickest as it is seen from {@code far} off, kinked as finely as a bolt of the release is; {@code light} how wide its light is, in widths of it (0: the release's own). */
    private List<Bolt> crooked(double[] a, double[] b, double thick, double far, double tip, double lives, double races, double light, int seed) {
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double dz = b[2] - a[2];
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1.0E-3) {
            return List.of();
        }
        double g = Math.max(1.0, MADE * (0.8 + 0.4 * rand(seed, 70)) / l);
        float wide = wide(thick, far);
        double halo = light <= 0.0 ? 1.0 : Math.min(1.0, light * thick / (4.2 * thick + 0.2)); // (BoltMesh's own light is made for bolts as thick as an arm)
        List<Bolt> out = new ArrayList<>(2);
        for (Bolt stroke : ConquerorStorm.strike(new double[3], new double[] {dx * g, dy * g, dz * g}, (float) (wide * g), (float) tip, this.rim, 0.0F, (int) Math.ceil(lives + BORN),
            (float) (lives * races), seed)) {
            double[] p = stroke.points.clone();
            for (int i = 0; i < p.length; i++) {
                p[i] = a[i % 3] + p[i] / g;
            }
            float[] w = stroke.widths.clone();
            for (int i = 0; i < w.length; i++) {
                w[i] /= (float) g;
            }
            out.add(new Bolt(p, w, stroke.color, stroke.kind, stroke.delay, stroke.duration, stroke.crawl, stroke.seed, stroke.dance, halo, light <= 0.0 ? 1.0 : FINE));
        }
        return out;
    }

    /** As thick as {@code wide} blocks would be seen at {@code far}: lightning close to the eye is drawn thinner (BoltMesh.near), a quake on a fist is always close. */
    private static float wide(double wide, double far) {
        return (float) (wide / BoltMesh.near(far));
    }

    /**
     * The quake at ({@code x}, {@code y}, {@code z}), {@code r} from its middle to its glass: bolts crawl over it from one place to another, lifted
     * off the glass in their middle; {@code charge} 0 to 1: more of them, thicker, and more and more that leap away from it.
     */
    public void around(double x, double y, double z, double r, double charge, double time, int seed) {
        if (r < 0.05) {
            return;
        }
        double far = Math.sqrt(x * x + y * y + z * z);
        double thick = r * (THIN + (THICK - THIN) * charge);
        int crawl = 4 + (int) Math.round(4.0 * charge);
        for (int i = 0; i < crawl; i++) {
            int slot = seed + i * 101;
            double lives = LIVES + LONGER * rand(slot, 1);
            double t = time + 11.0 * rand(slot, 2);
            int own = slot * 31 + (int) Math.floor(t / lives) * 977;
            this.crawling(x, y, z, r, thick * (0.7 + 0.5 * rand(own, 3)), 0.9 + 1.5 * rand(own, 4), 0.06 + (0.10 + 0.22 * charge) * rand(own, 5), t % lives, lives, far, own);
        }
        int leap = 1 + (int) Math.round(4.0 * charge);
        for (int i = 0; i < leap; i++) {
            int slot = seed + 5000 + i * 103;
            double lives = LIVES - 1.0 + LONGER * rand(slot, 1);
            double t = time + 11.0 * rand(slot, 2);
            int own = slot * 31 + (int) Math.floor(t / lives) * 977;
            if (rand(own, 9) < 0.25) {
                continue;
            }
            double[] d = any(own, 3);
            double at = (d[0] * x + d[1] * y + d[2] * z) / Math.max(1.0E-6, far);
            if (at < -0.3) { // none of them straight into the eye: off to the side of it
                d = DarkArt.unit(d[0] - 1.6 * at * x / far, d[1] - 1.6 * at * y / far, d[2] - 1.6 * at * z / far);
            }
            this.leaping(x, y, z, d, r * 0.96, r * (0.55 + (0.45 + 0.75 * charge) * rand(own, 6)), thick * 1.1, t % lives, lives, far, LIGHT, own);
        }
    }

    /** One bolt along the glass: written flat, its kinks across it and off it, then laid over the sphere. */
    private void crawling(double x, double y, double z, double r, double thick, double span, double lift, double age, double lives, double far, int seed) {
        double[] from = any(seed, 20);
        double[] n = any(seed, 30);
        double k = n[0] * from[0] + n[1] * from[1] + n[2] * from[2];
        double tx = n[0] - from[0] * k;
        double ty = n[1] - from[1] * k;
        double tz = n[2] - from[2] * k;
        double l = Math.sqrt(tx * tx + ty * ty + tz * tz);
        if (l < 0.1) {
            return;
        }
        tx /= l;
        ty /= l;
        tz /= l;
        double sx = from[1] * tz - from[2] * ty;
        double sy = from[2] * tx - from[0] * tz;
        double sz = from[0] * ty - from[1] * tx;
        double whole = r * span;
        List<Bolt> flat = this.crooked(new double[3], new double[] {whole, 0.0, 0.0}, thick, far, 0.35, lives, 0.35, LIGHT, seed);
        if (flat.isEmpty()) {
            return;
        }
        double[] p = flat.get(0).points;
        float[] w = flat.get(0).widths.clone();
        double[] over = new double[p.length];
        for (int i = 0; i < w.length; i++) {
            double u = Math.max(0.0, Math.min(1.0, p[i * 3] / whole));
            double a = p[i * 3] / r;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double off = r * (1.0 + 0.02 + lift * Math.sin(Math.PI * u)) + Math.abs(p[i * 3 + 1]) * 0.6;
            double side = p[i * 3 + 2];
            over[i * 3] = x + (from[0] * c + tx * s) * off + sx * side;
            over[i * 3 + 1] = y + (from[1] * c + ty * s) * off + sy * side;
            over[i * 3 + 2] = z + (from[2] * c + tz * s) * off + sz * side;
            w[i] *= (float) Math.min(1.0, 0.1 + u / 0.22);
        }
        for (Bolt stroke : flat) {
            this.add(new Bolt(over, w, stroke.color, stroke.kind, stroke.delay, stroke.duration, stroke.crawl, stroke.seed, stroke.dance, stroke.halo, stroke.least), age);
        }
    }

    /** One bolt off the glass along {@code d}, {@code length} out, and a fork off it. */
    private void leaping(double x, double y, double z, double[] d, double from, double length, double thick, double age, double lives, double far, double light, int seed) {
        double[] a = {x + d[0] * from, y + d[1] * from, z + d[2] * from};
        double[] bend = any(seed, 40);
        double[] b = {a[0] + (d[0] + bend[0] * 0.35) * length, a[1] + (d[1] + bend[1] * 0.35) * length, a[2] + (d[2] + bend[2] * 0.35) * length};
        this.stroke(a, b, thick, far, age, lives, light, seed);
        if (rand(seed, 50) < 0.7) {
            double k = 0.35 + 0.3 * rand(seed, 51);
            double[] m = {a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k, a[2] + (b[2] - a[2]) * k};
            double[] f = any(seed, 52);
            double out = length * (0.35 + 0.25 * rand(seed, 54));
            double[] e = {m[0] + (d[0] + f[0]) * 0.7 * out, m[1] + (d[1] + f[1]) * 0.7 * out, m[2] + (d[2] + f[2]) * 0.7 * out};
            this.stroke(m, e, thick * 0.6, far, age, lives, light, seed + 7);
        }
    }

    private void stroke(double[] a, double[] b, double thick, double far, double age, double lives, double light, int seed) {
        for (Bolt stroke : this.crooked(a, b, thick, far, 0.3, lives, 0.25, light, seed)) {
            this.add(stroke, age);
        }
    }

    /** A bolt from one point to another, {@code wide} at its thickest, breaking out afresh every few ticks; {@code there} 0 to 1 of it left. */
    public void strike(double x, double y, double z, double tx, double ty, double tz, double wide, double there, double time, int seed) {
        if (there < 0.05) {
            return;
        }
        double lives = LIVES + 1.0;
        double t = time + lives * rand(seed, 1);
        int own = seed * 31 + (int) Math.floor(t / lives) * 977;
        this.stroke(new double[] {x, y, z}, new double[] {tx, ty, tz}, wide * Math.sqrt(there), BoltMesh.NEAR, t % lives, lives, 0.0, own);
    }

    /** What bursts at ({@code x}, {@code y}, {@code z}), {@code r} across, {@code age} ticks ago: {@code many} bolts out of it every way, {@code reach} times as far as it was wide. */
    public void burst(double x, double y, double z, double r, double reach, int many, double age, int seed) {
        double lives = LIVES + LONGER;
        if (age < 0.0 || age > lives + 3.0) {
            return;
        }
        for (int i = 0; i < many; i++) {
            int own = seed + 9000 + i * 107;
            double late = 3.0 * rand(own, 1);
            if (age < late || age - late > lives) {
                continue;
            }
            double h = 1.0 - 2.0 * (i + 0.5) / many;
            double c = Math.sqrt(1.0 - h * h);
            double a = i * 2.39996 + rand(own, 2);
            double[] d = {Math.cos(a) * c, h, Math.sin(a) * c};
            this.leaping(x, y, z, d, r * 0.25, r * reach * (0.6 + 0.4 * rand(own, 6)), r * 0.16, age - late, lives, BoltMesh.NEAR, 3.9, own);
        }
    }
}
