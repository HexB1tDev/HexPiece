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
package com.hexhaki.piece.landing;

import java.util.ArrayList;
import java.util.List;

/**
 * A place for a warship along a shore (pure): her side to the land and near enough to it for her gangway, water enough under all of her,
 * and a straight run of clear water along the shore to come in on, so that nothing is ever steered round on the way. Looked for along one
 * bearing at a time ({@link #step}), so that no tick of the game pays for the whole search.
 */
public final class Berth {
    /** What the search asks of the world; a column that is not loaded is neither sea nor ground. */
    public interface Shore {
        /** The water's depth at the column (blocks; 0: none, or not loaded). */
        int depth(int x, int z);

        /** Where one stands in the column: on dry ground or wading no deeper than a block; Integer.MIN_VALUE where one cannot. */
        int ground(int x, int z);

        /** The sea's surface (the block above the topmost water). */
        int sea();
    }

    /** The ship to be berthed: half her length, half her beam at her deck, the water she needs, her deck over the sea. */
    public record Hull(double half, double beam, int draught, double deck) {
    }

    /** Her berth: where she lies and heads, which side is to the land (1 starboard, -1 port), her gangway's foot, and where her run in begins. */
    public record Place(double x, double z, double yaw, int side, double footX, double footY, double footZ, double fromX, double fromZ, double run) {
    }

    /** How far from the one she comes for the shore is looked at (blocks), and how finely. */
    static final double NEAR = 20.0;
    static final double FAR = 116.0;
    static final double STEP = 4.0;
    static final int BEARINGS = 24;
    /** How far off a shore she still finds her berth (blocks between the land and her side), and her run in, at most and at least. */
    static final int OFF = 14;
    static final double RUN = 76.0;
    static final double RUN_LEAST = 36.0;
    /** Her run begins no further than this from the one she comes for: beyond it the game lets the sea stand still. */
    static final double REACH = 124.0;
    /** The ground at the gangway's foot: no higher than this over the sea (a cliff is no landing). */
    static final int CLIFF = 4;

    private final Shore shore;
    private final Hull hull;
    private final double px;
    private final double pz;
    private final double turn;
    private int bearing;
    private final List<Place> found = new ArrayList<>();

    /** A berth for {@code hull} looked for round (px, pz), the first bearing {@code turn} (radians). */
    public Berth(Shore shore, Hull hull, double px, double pz, double turn) {
        this.shore = shore;
        this.hull = hull;
        this.px = px;
        this.pz = pz;
        this.turn = turn;
    }

    /** One more bearing looked along; true once every one has been. */
    public boolean step() {
        if (this.bearing >= BEARINGS) {
            return true;
        }
        double a = this.turn + Math.PI * 2.0 * this.bearing++ / BEARINGS;
        this.look(Math.cos(a), Math.sin(a));
        return this.bearing >= BEARINGS;
    }

    /** What has been found so far, the best first by {@code worth} (higher is better). */
    public List<Place> found(java.util.function.ToDoubleFunction<Place> worth) {
        List<Place> out = new ArrayList<>(this.found);
        out.sort(java.util.Comparator.comparingDouble(p -> -worth.applyAsDouble(p)));
        return out;
    }

    private void look(double ux, double uz) {
        boolean land = false;
        for (double d = NEAR - STEP; d <= FAR; d += STEP) {
            int x = (int) Math.floor(this.px + ux * d);
            int z = (int) Math.floor(this.pz + uz * d);
            if (this.shore.depth(x, z) < 1) {
                land = this.shore.ground(x, z) != Integer.MIN_VALUE;
                continue;
            }
            if (land) {
                this.lay(this.px + ux * (d - STEP * 0.5), this.pz + uz * (d - STEP * 0.5));
            }
            land = false;
        }
    }

    /** She is laid along the shore at (x, z), if she can be: heading either way along it, as near the land as there is water. */
    private void lay(double x, double z) {
        // which way the sea lies: every wet column round the spot pulls that way, every dry one the other
        double nx = 0.0;
        double nz = 0.0;
        for (int k = 0; k < 16; k++) {
            double a = Math.PI * 2.0 * k / 16.0;
            for (double r : new double[] {5.0, 10.0}) {
                boolean wet = this.shore.depth((int) Math.floor(x + Math.cos(a) * r), (int) Math.floor(z + Math.sin(a) * r)) > 0;
                nx += Math.cos(a) * (wet ? 1.0 : -1.0);
                nz += Math.sin(a) * (wet ? 1.0 : -1.0);
            }
        }
        double l = Math.hypot(nx, nz);
        if (l < 4.0) {
            return; // no shore to speak of: a pond, a sandbank, a river's mouth
        }
        nx /= l;
        nz /= l;
        for (int way = -1; way <= 1; way += 2) {
            // her bow along (tx, tz)
            double tx = -nz * way;
            double tz = nx * way;
            Place p = this.along(x, z, nx, nz, tx, tz);
            if (p != null) {
                this.found.add(p);
            }
        }
    }

    private Place along(double x, double z, double nx, double nz, double tx, double tz) {
        for (int off = 1; off <= OFF; off++) {
            double cx = x + nx * (this.hull.beam + off);
            double cz = z + nz * (this.hull.beam + off);
            if (!this.floats(cx, cz, nx, nz, tx, tz)) {
                continue;
            }
            // her yaw: her bow along (-sin yaw, cos yaw)
            double yaw = Math.atan2(-tx, tz);
            // starboard is (-cos yaw, -sin yaw); the land lies along (-nx, -nz)
            int side = -Math.cos(yaw) * -nx + -Math.sin(yaw) * -nz > 0.0 ? 1 : -1;
            double[] foot = this.foot(cx, cz, nx, nz);
            if (foot == null) {
                continue;
            }
            double run = 0.0;
            while (run + STEP <= RUN && this.clear(cx - tx * (run + STEP), cz - tz * (run + STEP), nx, nz, tx, tz)
                && Math.hypot(cx - tx * (run + STEP) - this.px, cz - tz * (run + STEP) - this.pz) <= REACH) {
                run += STEP;
            }
            return run < RUN_LEAST ? null : new Place(cx, cz, yaw, side, foot[0], foot[1], foot[2], cx - tx * run, cz - tz * run, run);
        }
        return null;
    }

    /** The gangway's foot from her side at (cx, cz) toward the land ({@link Gangway#footing}), or null. */
    private double[] foot(double cx, double cz, double nx, double nz) {
        double[] at = Gangway.footing(d -> {
            int y = this.shore.ground((int) Math.floor(cx - nx * (this.hull.beam + d)), (int) Math.floor(cz - nz * (this.hull.beam + d)));
            return y == Integer.MIN_VALUE ? Double.NaN : y;
        }, this.shore.sea() + this.hull.deck, this.shore.sea() + CLIFF, this.shore.sea());
        return at == null ? null : new double[] {cx - nx * (this.hull.beam + at[0]), at[1], cz - nz * (this.hull.beam + at[0])};
    }

    /** Water enough under all of her, lying at (cx, cz). */
    private boolean floats(double cx, double cz, double nx, double nz, double tx, double tz) {
        for (double s = -this.hull.half - 1.0; s <= this.hull.half + 1.0 + 1e-6; s += 2.0) {
            for (double b = -this.hull.beam; b <= this.hull.beam + 1e-6; b += Math.max(1.0, this.hull.beam * 0.5)) {
                if (this.shore.depth((int) Math.floor(cx + tx * s + nx * b), (int) Math.floor(cz + tz * s + nz * b)) < this.hull.draught) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Water enough for her on her run in, her stern at (cx, cz) less half her length: her middle and both her sides. */
    private boolean clear(double cx, double cz, double nx, double nz, double tx, double tz) {
        double sx = cx - tx * this.hull.half;
        double sz = cz - tz * this.hull.half;
        for (double b : new double[] {-this.hull.beam - 0.5, 0.0, this.hull.beam + 0.5}) {
            for (double s : new double[] {0.0, this.hull.half}) {
                if (this.shore.depth((int) Math.floor(sx + tx * s + nx * b), (int) Math.floor(sz + tz * s + nz * b)) < this.hull.draught) {
                    return false;
                }
            }
        }
        return true;
    }
}
