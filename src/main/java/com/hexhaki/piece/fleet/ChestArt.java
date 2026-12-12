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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * A chest of provisions or treasure as a 3D mesh (the fruits' meshes' way: FireMesh quads, faceted and lit), in the fruits' own ranks
 * (FruitRanks.Rank: common, uncommon, rare, legendary, mythical), its look telling what it holds, pure. Minecraft's chest's shape (14
 * pixels across, a 10 pixel body under a 4 pixel lid, its latch in front), in each rank's materials:
 * Each rank its own colour at a glance, a sailor's sea chest's way (painted):
 * <ul>
 *   <li>common: plain oak planks bound in dark iron;</li>
 *   <li>uncommon: painted sea green (the rank's green), bound in copper, an emerald on its copper latch;</li>
 *   <li>rare: painted royal blue (the rank's blue), bound in silver, silver caps on its corners, a sapphire on its latch;</li>
 *   <li>legendary: plated in gold, bound in bright gold, gold caps, a ruby on its latch, a glint sweeping over it;</li>
 *   <li>mythical: diamond, cut in facets, bound in white silver, a gem of the rank's own pink on its latch, a brighter glint, quicker.</li>
 * </ul>
 * Drawn by client/fleet/CrateRenderer in the world and client/fleet/ChestItemRenderer as an item, from its middle, turned by a rotation
 * (row-major 3 x 3) and set at a point, shaded by a fixed sun on its faces turned with it, and by the world's light. A chest in the world
 * rocks only afloat: {@link #sway} eases its rocking's share in as it comes afloat and out as it comes ashore.
 */
public final class ChestArt {
    /** How fast a chest's rocking eases in as it comes afloat, and out as it comes ashore (of the rest, a tick). */
    public static final float SWAY_EASE = 0.12F;

    /** The ranks (FruitRanks.Rank's order). */
    public static final int COMMON = 0;
    public static final int UNCOMMON = 1;
    public static final int RARE = 2;
    public static final int LEGENDARY = 3;
    public static final int MYTHICAL = 4;
    /** Its half width and half height (blocks): 14 pixels across and high, as Minecraft's chest. */
    public static final double HALF = 7.0 / 16.0;
    static final double P = 1.0 / 16.0;
    /** Where its lid starts (pixels above its middle) and how far its bands, caps, rim and latch stand proud of it (pixels). */
    static final double LID_FOOT = 3.0;
    static final double PROUD = 0.3;
    /** How far its lid swings open (degrees). */
    public static final double OPEN_MOST = 105.0;
    /** Its two bands: how far either side of its middle, and their half width (pixels). */
    static final double BAND_AT = 3.5;
    static final double BAND_HALF = 0.8;
    /**
     * Each rank's colours: planks, planks' dark, the lid's rim, bands, bands' light, latch, gem (-1: none), its glint (0: none) and the
     * glint's period (ticks).
     */
    static final int[][] PALETTE = {
        {0xA27A44, 0x7E5A2E, 0x4E3418, 0x51555C, 0x767B84, 0xB4B9C0, -1},
        {0x5C9A56, 0x467A42, 0x2C4A28, 0xB8703A, 0xE29A62, 0xC9824F, 0x5AD27E},
        {0x3F68B0, 0x2F5290, 0x1C2F55, 0xB9C3CF, 0xEEF3F8, 0xD8DEE6, 0x2F6BFF},
        {0xE0A82E, 0xB8841A, 0x7A4A0A, 0xFFD84A, 0xFFF6C8, 0xFFE070, 0xD0203A},
        {0x7EEADF, 0x3FB4C6, 0x2E7E9E, 0xF2FAFF, 0xFFFFFF, 0xE6F7FF, 0xE04BD8}};
    static final double[] GLINT = {0.0, 0.0, 0.0, 0.42, 0.6};
    static final double[] GLINT_PERIOD = {1.0, 1.0, 1.0, 90.0, 60.0};
    /** The glint's band's width (its diagonal's square: about a fifth of it). */
    static final double GLINT_WIDTH = 0.035;
    /** A glinting chest's faces are cut in cells about this wide (pixels). */
    static final double CELL = 1.75;

    private ChestArt() {
    }

    /** The rotation turning it by yaw about up, then rolling and pitching it (degrees; as Minecraft's Y, Z then X turns). */
    public static double[] rotation(double yaw, double roll, double pitch) {
        return mul(mul(axis(Y, Math.toRadians(yaw)), axis(Z, Math.toRadians(roll))), axis(X, Math.toRadians(pitch)));
    }

    /** The rotation that leaves it as it is. */
    public static double[] still() {
        return new double[] {1, 0, 0, 0, 1, 0, 0, 0, 1};
    }

    /**
     * 5.4.4: a lid's swing at {@code s} of the way (0 to 1) as {@link #chest}'s open: fast out of the latch, slowing to its stop with a
     * small settle past it (never past 1.06), shut before, open after.
     */
    public static double swing(double s) {
        if (s <= 0.0) {
            return 0.0;
        }
        if (s >= 1.0) {
            return 1.0;
        }
        double u = 1.0 - s;
        return 1.0 - u * u * u + Math.sin(s * Math.PI) * 0.06 * s;
    }

    /**
     * The chest of rank {@code rank} into {@code sink}: its middle at (cx, cy, cz), turned by {@code r}, lit by {@code light} (0 to 1)
     * and glinting at {@code time} (ticks) if its rank glints.
     */
    public static void chest(FireMesh.Sink sink, int rank, double[] r, double cx, double cy, double cz, double light, double time) {
        chest(sink, rank, r, cx, cy, cz, light, time, 0.0);
    }

    /**
     * 5.4.4: the same, its lid swung open by {@code open} (0 shut to 1 thrown back, {@link #OPEN_MOST} degrees about its hinge along its
     * back): its lid's planks, its bands' upper halves and its top caps go with it, and its dark hold shows within.
     */
    public static void chest(FireMesh.Sink sink, int rank, double[] r, double cx, double cy, double cz, double light, double time,
                             double open) {
        int k = Math.max(COMMON, Math.min(MYTHICAL, rank));
        double lid = Math.toRadians(OPEN_MOST) * Math.max(0.0, Math.min(1.1, open)); // a little past: the swing's settle (swing)
        int[] c = PALETTE[k];
        Mesh m = new Mesh(sink, r, cx, cy, cz, light, GLINT[k], time / GLINT_PERIOD[k]);
        double h = 7.0;
        // its body: three planks a side, its bottom and its lid's top in two
        int rows = k == MYTHICAL ? 4 : 3;
        for (int i = 0; i < rows; i++) {
            double y0 = -h + (LID_FOOT + h) * i / rows;
            double y1 = -h + (LID_FOOT + h) * (i + 1) / rows;
            int col = facet(c, k, i, 0);
            m.box(-h, y0, -h, h, y1, h, col, true);
        }
        m.box(-h, -h, -h, h, -h + 0.01, h, c[1], false);
        // its hold, seen only with its lid open: dark walls and a darker floor inside its planks, open at the top
        if (lid > 0.0) {
            int hold = FireMesh.mix(c[2], 0x000000, 0.45);
            m.dull = true; // no glint in its shadows
            m.box(-h + 0.5, -h + 0.5, -h + 0.5, h - 0.5, LID_FOOT, h - 0.5, hold, true);
            m.box(-h + 0.5, -h + 0.5, -h + 0.5, h - 0.5, -h + 0.55, h - 0.5, FireMesh.mix(hold, 0x000000, 0.35), false);
            m.dull = false;
        }
        // its lid, in planks across its top (on its hinge from here)
        m.lid = lid;
        for (int i = 0; i < 2; i++) {
            double x0 = -h + h * i;
            double x1 = x0 + h;
            m.box(x0, LID_FOOT, -h, x1, h, h, facet(c, k, i, 1), false);
        }
        m.lid = 0.0;
        // the lid's rim: a dark (or metal) line where it shuts, a frame round the hold's mouth (nothing over it)
        double out = h + PROUD * 0.6;
        double in = h - 0.5;
        double y0 = LID_FOOT - 0.4;
        double y1 = LID_FOOT + 0.35;
        m.box(-out, y0, -out, out, y1, -in, c[2], false);
        m.box(-out, y0, in, out, y1, out, c[2], false);
        m.box(-out, y0, -in, -in, y1, in, c[2], false);
        m.box(in, y0, -in, out, y1, in, c[2], false);
        // two bands round it, over its lid and under its body: straps (front, under, back; front, over, back on the lid), clear of its
        // mouth and of its planks' faces (each strap's inner face a little within the planks, unseen)
        double inset = 0.05;
        for (double bx : new double[] {-BAND_AT, BAND_AT}) {
            double b0 = bx - BAND_HALF;
            double b1 = bx + BAND_HALF;
            m.box(b0, -h - PROUD, -h - PROUD, b1, LID_FOOT, -h + inset, c[3], false);
            m.box(b0, -h - PROUD, -h + inset, b1, -h + inset, h - inset, c[3], false);
            m.box(b0, -h - PROUD, h - inset, b1, LID_FOOT, h + PROUD, c[3], false);
            m.box(bx - BAND_HALF * 0.45, -h + 0.5, -h - PROUD - 0.12, bx + BAND_HALF * 0.45, LID_FOOT, -h - PROUD, c[4], false);
            m.lid = lid;
            m.box(b0, LID_FOOT + inset, -h - PROUD, b1, h + PROUD, -h + inset, c[3], false);
            m.box(b0, h - inset, -h + inset, b1, h + PROUD, h - inset, c[3], false);
            m.box(b0, LID_FOOT + inset, h - inset, b1, h + PROUD, h + PROUD, c[3], false);
            // its light: a raised strip along its top and down its front, where the sun catches it
            m.box(bx - BAND_HALF * 0.45, h + PROUD, -h - PROUD + 0.3, bx + BAND_HALF * 0.45, h + PROUD + 0.12, h + PROUD - 0.3, c[4], false);
            m.box(bx - BAND_HALF * 0.45, LID_FOOT + inset, -h - PROUD - 0.12, bx + BAND_HALF * 0.45, h + PROUD - 0.3, -h - PROUD, c[4], false);
            m.lid = 0.0;
        }
        // the higher ranks' corner caps: each three plates over its corner's three faces (2 pixels each way, proud of them), nothing of
        // them inside (an open hold shows none)
        if (k >= RARE) {
            int cap = k == RARE ? c[5] : c[3];
            double in2 = h - 2.0 - PROUD;
            double skin = h - 0.45;
            double rim2 = h + PROUD;
            for (double sx : new double[] {-1.0, 1.0}) {
                for (double sy : new double[] {-1.0, 1.0}) {
                    for (double sz : new double[] {-1.0, 1.0}) {
                        m.lid = sy > 0.0 ? lid : 0.0;
                        m.box(lo(sx, skin, rim2), lo(sy, in2, rim2), lo(sz, in2, rim2), hi(sx, skin, rim2), hi(sy, in2, rim2), hi(sz, in2, rim2), cap,
                            false);
                        m.box(lo(sx, in2, rim2), lo(sy, skin, rim2), lo(sz, in2, rim2), hi(sx, in2, rim2), hi(sy, skin, rim2), hi(sz, in2, rim2), cap,
                            false);
                        m.box(lo(sx, in2, rim2), lo(sy, in2, rim2), lo(sz, skin, rim2), hi(sx, in2, rim2), hi(sy, in2, rim2), hi(sz, skin, rim2), cap,
                            false);
                        m.lid = 0.0;
                    }
                }
            }
        }
        // its latch, in front (-z), on its lid as Minecraft's is (it goes up with it), and the gem on it
        m.lid = lid;
        m.box(-1.0, LID_FOOT - 2.5, -h - 1.0, 1.0, LID_FOOT + 1.5, -h, c[5], false);
        if (c[6] >= 0) {
            m.box(-0.55, LID_FOOT - 1.3, -h - 1.45, 0.55, LID_FOOT - 0.2, -h - 1.0, c[6], false);
        }
        m.lid = 0.0;
    }

    /** The lower and upper bounds, on the side {@code sign} of an axis, of the span from {@code from} out to {@code to} (both positive). */
    static double lo(double sign, double from, double to) {
        return sign > 0.0 ? from : -to;
    }

    static double hi(double sign, double from, double to) {
        return sign > 0.0 ? to : -from;
    }

    /** A plank's (or facet's) colour: the ranks' planks in turn light and dark; the diamond's facets three ways. */
    static int facet(int[] c, int k, int i, int face) {
        if (k == MYTHICAL) {
            // its body's facets from its foot up: deep, clear, bright, clear; its lid's: bright, clear
            int[] body = {FireMesh.mix(c[0], c[1], 0.55), c[0], FireMesh.mix(c[0], 0xFFFFFF, 0.3), FireMesh.mix(c[0], c[1], 0.2)};
            int[] lid = {FireMesh.mix(c[0], 0xFFFFFF, 0.3), c[0]};
            return face == 0 ? body[i % body.length] : lid[i % lid.length];
        }
        return i % 2 == 0 ? c[0] : FireMesh.mix(c[0], c[1], 0.45);
    }

    static final int X = 0;
    static final int Y = 1;
    static final int Z = 2;

    /** A turn of {@code a} radians about an axis (right-handed, as Minecraft's Axis.XP, YP and ZP turn). */
    static double[] axis(int which, double a) {
        double cs = Math.cos(a);
        double sn = Math.sin(a);
        return switch (which) {
            case Y -> new double[] {cs, 0, sn, 0, 1, 0, -sn, 0, cs};
            case Z -> new double[] {cs, -sn, 0, sn, cs, 0, 0, 0, 1};
            default -> new double[] {1, 0, 0, 0, cs, -sn, 0, sn, cs};
        };
    }

    static double[] mul(double[] a, double[] b) {
        double[] o = new double[9];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                o[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j];
            }
        }
        return o;
    }

    /** Its boxes, in pixels about its middle, turned and set into the world's blocks, each face shaded on its own. */
    static final class Mesh {
        final FireMesh.Sink sink;
        final double[] r;
        final double cx;
        final double cy;
        final double cz;
        final double light;
        final double glint;
        final double sweep;
        final double[] q = new double[12];
        final int[] col = new int[4];
        final double[] v = new double[24];
        final double[] local = new double[24];
        /** The lid's swing (radians) for the boxes drawn now: 0 for the body's. */
        double lid;
        /** The boxes drawn now take no glint (the open hold's shadows). */
        boolean dull;

        Mesh(FireMesh.Sink sink, double[] r, double cx, double cy, double cz, double light, double glint, double phase) {
            this.sink = sink;
            this.r = r;
            this.cx = cx;
            this.cy = cy;
            this.cz = cz;
            this.light = light;
            this.glint = glint;
            // the glint's band runs corner to corner over it (-1.3 to 1.3 of its diagonal), then waits a little
            this.sweep = (phase - Math.floor(phase)) * 3.4 - 1.7;
        }

        /** A box from (x0, y0, z0) to (x1, y1, z1) (pixels); {@code sides}: its four sides only (a plank row of the body). */
        void box(double x0, double y0, double z0, double x1, double y1, double z1, int rgb, boolean sides) {
            double[] xs = {x0, x1};
            double[] ys = {y0, y1};
            double[] zs = {z0, z1};
            for (int i = 0; i < 8; i++) {
                double x = xs[i & 1];
                double y = ys[(i >> 1) & 1];
                double z = zs[(i >> 2) & 1];
                if (this.lid != 0.0) {
                    // about its hinge: along its back (z = 7) where its lid meets its body
                    double dy = y - LID_FOOT;
                    double dz = z - 7.0;
                    y = LID_FOOT + dy * Math.cos(this.lid) - dz * Math.sin(this.lid);
                    z = 7.0 + dy * Math.sin(this.lid) + dz * Math.cos(this.lid);
                }
                this.local[i * 3] = x;
                this.local[i * 3 + 1] = y;
                this.local[i * 3 + 2] = z;
                x *= P;
                y *= P;
                z *= P;
                this.v[i * 3] = this.cx + this.r[0] * x + this.r[1] * y + this.r[2] * z;
                this.v[i * 3 + 1] = this.cy + this.r[3] * x + this.r[4] * y + this.r[5] * z;
                this.v[i * 3 + 2] = this.cz + this.r[6] * x + this.r[7] * y + this.r[8] * z;
            }
            // its faces (corners as x | y << 1 | z << 2) and each one's normal: its four sides, then under and over
            this.face(0, 4, 6, 2, -1, 0, 0, rgb);
            this.face(1, 3, 7, 5, 1, 0, 0, rgb);
            this.face(0, 2, 3, 1, 0, 0, -1, rgb);
            this.face(4, 5, 7, 6, 0, 0, 1, rgb);
            if (!sides) {
                this.face(0, 1, 5, 4, 0, -1, 0, rgb);
                this.face(2, 6, 7, 3, 0, 1, 0, rgb);
            }
        }

        /**
         * One face (its corners a, b, c, d in turn), shaded by its normal (turned with it) and the world's light; on a glinting chest cut
         * in cells about {@link #CELL} pixels across, so the glint's band shows as it passes over the middle of a wide face.
         */
        void face(int a, int b, int c, int d, double nx, double ny, double nz0, int rgb) {
            double nz = nz0;
            if (this.lid != 0.0) {
                double ty = ny * Math.cos(this.lid) - nz * Math.sin(this.lid);
                nz = ny * Math.sin(this.lid) + nz * Math.cos(this.lid);
                ny = ty;
            }
            double wx = this.r[0] * nx + this.r[1] * ny + this.r[2] * nz;
            double wy = this.r[3] * nx + this.r[4] * ny + this.r[5] * nz;
            double wz = this.r[6] * nx + this.r[7] * ny + this.r[8] * nz;
            int shaded = SpearArt.lit(rgb, wx, wy, wz, this.light);
            boolean glints = this.glint > 0.0 && !this.dull;
            int su = glints ? this.cells(a, b) : 1;
            int sv = glints ? this.cells(a, d) : 1;
            for (int i = 0; i < su; i++) {
                for (int j = 0; j < sv; j++) {
                    this.corner(0, a, b, c, d, i / (double) su, j / (double) sv, shaded);
                    this.corner(1, a, b, c, d, (i + 1) / (double) su, j / (double) sv, shaded);
                    this.corner(2, a, b, c, d, (i + 1) / (double) su, (j + 1) / (double) sv, shaded);
                    this.corner(3, a, b, c, d, i / (double) su, (j + 1) / (double) sv, shaded);
                    this.sink.quad(this.q, this.col);
                }
            }
        }

        /** How many cells the edge from corner a to corner b is cut in. */
        int cells(int a, int b) {
            double dx = this.local[a * 3] - this.local[b * 3];
            double dy = this.local[a * 3 + 1] - this.local[b * 3 + 1];
            double dz = this.local[a * 3 + 2] - this.local[b * 3 + 2];
            return Math.max(1, Math.min(8, (int) Math.ceil(Math.sqrt(dx * dx + dy * dy + dz * dz) / CELL)));
        }

        /** The quad's {@code k}th corner at (u, v) over the face a, b, c, d (bilinear), its colour glinted where the band is. */
        void corner(int k, int a, int b, int c, int d, double u, double v, int shaded) {
            double wa = (1.0 - u) * (1.0 - v);
            double wb = u * (1.0 - v);
            double wc = u * v;
            double wd = (1.0 - u) * v;
            double along = 0.0;
            for (int e = 0; e < 3; e++) {
                this.q[k * 3 + e] = this.v[a * 3 + e] * wa + this.v[b * 3 + e] * wb + this.v[c * 3 + e] * wc + this.v[d * 3 + e] * wd;
                along += this.local[a * 3 + e] * wa + this.local[b * 3 + e] * wb + this.local[c * 3 + e] * wc + this.local[d * 3 + e] * wd;
            }
            int col = shaded;
            if (this.glint > 0.0 && !this.dull) {
                // the glint's band runs over it corner to corner: where this point lies along its diagonal (-1 to 1), from the band
                double off = along / 21.0 - this.sweep;
                col = FireMesh.mix(shaded, 0xFFFFFF, this.glint * Math.exp(-off * off / GLINT_WIDTH));
            }
            this.col[k] = FireMesh.argb(1.0, col);
        }
    }

    /**
     * One tick of a chest's rocking's share ({@code sway}: 0 still on the ground, 1 riding the sea) eased toward {@code afloat}'s:
     * {@link #SWAY_EASE} of the rest, settling exactly within a hundredth.
     */
    public static float sway(float sway, boolean afloat) {
        float to = afloat ? 1.0F : 0.0F;
        float next = sway + (to - sway) * SWAY_EASE;
        return Math.abs(to - next) < 0.01F ? to : next;
    }

    /** The countdown's colours over a chest in the world: yellow in its last minute, red in its last ten seconds (ticks left). */
    public static final int LAST_MINUTE = 1200;
    public static final int LAST_SECONDS = 200;

    /** The countdown over a chest in the world with {@code ticks} left (fleet/FloatingCrate.LIFE at most): m:ss, rounded up. */
    public static String countdown(int ticks) {
        int seconds = (Math.max(0, ticks) + 19) / 20;
        int s = seconds % 60;
        return seconds / 60 + (s < 10 ? ":0" : ":") + s;
    }

    /** The countdown's colour code for {@code ticks} left: white, yellow in the last minute, red in the last ten seconds. */
    public static String countdownColour(int ticks) {
        return ticks <= LAST_SECONDS ? "\u00a7c" : ticks <= LAST_MINUTE ? "\u00a7e" : "\u00a7f";
    }
}
