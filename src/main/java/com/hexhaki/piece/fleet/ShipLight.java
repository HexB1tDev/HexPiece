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

import java.util.ArrayList;
import java.util.List;

/**
 * 5.2.0 (the owner's list: "lanterns lighting the ship at night (no particles)"): her lights laid through her as Minecraft's own block
 * light lays a lantern's, in her frame. A grid of cells half a block wide over her hull (and a few blocks about it), each one open or
 * shut: shut where one of her bare hull's solids is (her strakes, decks, walls, partitions, masts; never her rails, which Minecraft's
 * fences would let light through, nor her furniture and fittings); a solid thinner than a cell shut across a whole cell, so no light
 * slips through a plank. Each light (a hull lantern, a lamp, a stove alight) floods out from its place through the open cells, one
 * level less a block gone (a face step half a block, an edge step 0.71, a corner step 0.87: rounder than Minecraft's diamond), never
 * across a shut cell nor between two that touch at a corner only: so it goes through her doors and hatches and up her stairwells, and
 * stays in its room, under its deck and inside her hull. Light is kept as Minecraft's lightmap keeps it: 16 a level (0 dark, 240 full).
 *
 * <p>Pure (no Minecraft), immutable once built; client/fleet/ShipLights builds one a ship off the render thread, the ship's own model
 * and her furniture read it at each vertex ({@link #at}), and what stands aboard her at its middle.
 */
public final class ShipLight {
    /** A cell's width (blocks). */
    public static final double CELL = 0.5;
    /** One light level in the field's units (Minecraft's lightmap: block light x 16). */
    public static final int LEVEL = 16;
    /** The most a cell holds (level 15). */
    public static final int FULL = 15 * LEVEL;
    /** What a step costs: through a face (half a block), an edge (0.71 block) and a corner (0.87 block), 16 a block. */
    static final int FACE = 8;
    static final int EDGE = 11;
    static final int CORNER = 14;
    /** How far past her solids the field reaches: to each side, above and below (blocks). */
    static final double SIDE = 4.0;
    static final double ABOVE = 6.0;
    static final double BELOW = 1.0;
    /** How far off a face its light is read (blocks): the room the face looks into, not the plank it is. */
    public static final double OFF = 0.3;
    /** The light levels: her hull's lanterns and the lamps (Minecraft's lantern: 15), a reading lamp, three candles, a stove alight. */
    public static final int LANTERN = 15;
    public static final int READING_LAMP = 14;
    public static final int CANDLES = 9;
    public static final int STOVE = 13;

    /** A light: what it is (for tests and the preview), where (her frame, blocks) and its level (0 to 15). */
    public record Source(String what, double x, double y, double z, int level) {
    }

    public final double x0;
    public final double y0;
    public final double z0;
    public final int nx;
    public final int ny;
    public final int nz;
    final boolean[] shut;
    final short[] light;
    public final List<Source> sources;
    /** The lit cells' extent (min x, y, z, max x, y, z; her frame), widened by a cell; empty (inverted) when nothing is lit. */
    public final double[] litBox = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};

    private ShipLight(double x0, double y0, double z0, int nx, int ny, int nz, List<Source> sources) {
        this.x0 = x0;
        this.y0 = y0;
        this.z0 = z0;
        this.nx = nx;
        this.ny = ny;
        this.nz = nz;
        this.shut = new boolean[nx * ny * nz];
        this.light = new short[nx * ny * nz];
        this.sources = List.copyOf(sources);
    }

    /** The level a lamp piece gives (0: not a lamp). */
    public static int lampLevel(String piece) {
        if (piece == null) {
            return 0;
        }
        return switch (piece) {
            case "reading_lamp" -> READING_LAMP;
            case "three_candle_stand" -> CANDLES;
            default -> LANTERN;
        };
    }

    /**
     * Her lights now: her hull's lanterns (the model's lantern bones, always alight), each lamp of her furniture not put out
     * ({@code dark}), each stove alight ({@code lit}); a piece's light at the middle of its bounds over its place.
     */
    public static List<Source> sources(ShipType type, java.util.Map<String, String> furniture, java.util.Set<String> lit,
                                       java.util.Set<String> dark, Dockyard.Rooms rooms) {
        List<Source> out = new ArrayList<>();
        int n = 0;
        for (double[] p : type.bare.lanterns) {
            out.add(new Source("lantern_" + n++, p[0], p[1], p[2], LANTERN));
        }
        if (rooms != null) {
            for (java.util.Map.Entry<String, String> e : furniture.entrySet()) {
                Dockyard.Piece piece = Dockyard.piece(e.getValue());
                Dockyard.Socket at = piece == null ? null : Dockyard.hung(rooms.socket(furniture, e.getKey()), piece);
                if (at == null) {
                    continue;
                }
                int level = 0;
                if (Dockyard.LAMP.equals(piece.behavior()) && !dark.contains(e.getKey())) {
                    level = lampLevel(piece.id());
                } else if (piece.stove() && lit.contains(e.getKey())) {
                    level = STOVE;
                }
                if (level > 0) {
                    double[] b = piece.bounds();
                    out.add(new Source(e.getKey(), at.x(), at.y() + (b[1] + b[4]) * 0.5, at.z(), level));
                }
            }
        }
        return out;
    }

    /** What tells two fields apart: her bare type and her lights (a field is built again when this changes). */
    public static String key(ShipType type, List<Source> sources) {
        StringBuilder k = new StringBuilder(type.bare.id);
        for (Source s : sources) {
            k.append(';').append(s.what()).append('@').append(Math.round(s.x() * 100)).append(',').append(Math.round(s.y() * 100)).append(',')
                .append(Math.round(s.z() * 100)).append('=').append(s.level());
        }
        return k.toString();
    }

    /** Her field built: her bare hull's solids shut their cells, then every light floods out. */
    public static ShipLight of(ShipType type, List<Source> sources) {
        return of(type, sources, Double.NaN);
    }

    /**
     * Her field with every cell whose middle is above {@code lid} shut as well (NaN: none): the tests' way to prove her skin holds the
     * light of a lamp below decks, with her hatches and companionways (the light's honest way out) closed over.
     */
    public static ShipLight of(ShipType type, List<Source> sources, double lid) {
        ShipType bare = type.bare;
        double minX = bare.minX - SIDE;
        double minY = bare.minY - BELOW;
        double minZ = bare.minZ - SIDE;
        int nx = (int) Math.ceil((bare.maxX + SIDE - minX) / CELL);
        int ny = (int) Math.ceil((bare.maxY + ABOVE - minY) / CELL);
        int nz = (int) Math.ceil((bare.maxZ + SIDE - minZ) / CELL);
        ShipLight f = new ShipLight(minX, minY, minZ, nx, ny, nz, sources);
        for (Prism p : bare.solids) {
            if (!p.rail) {
                f.close(p);
            }
        }
        f.seal(bare);
        f.mendFloors(bare);
        if (!Double.isNaN(lid)) {
            for (int j = Math.max(0, (int) Math.ceil((lid - minY) / CELL - 0.5)); j < ny; j++) {
                for (int k = 0; k < nz; k++) {
                    for (int i = 0; i < nx; i++) {
                        f.shut[f.index(i, j, k)] = true;
                    }
                }
            }
        }
        f.flood();
        return f;
    }

    /** How far into her hull and out past its skin the seal reaches (blocks). */
    static final double SKIN_IN = 0.45;
    static final double SKIN_OUT = 0.3;

    /**
     * Her hull's skin shut whole below her bulwarks (ShipType.halfWidth: her outline, the outermost of her solids at each station and
     * height): her strakes are stepped boxes (one plank's top a little in from the next one's foot), and the ledge between two is open
     * in her solids though her model's planks close it. At each height the skin is shut from just inside her outline out past the
     * widest of hers a cell above and below it (so no step between two heights is left open), and across the whole width where she ends
     * (her keel's foot, her stem and her stern).
     */
    void seal(ShipType bare) {
        double top = bare.deckY - ShipType.BAND_BELOW;
        for (int k = 0; k < this.nz; k++) {
            double z = this.z0 + (k + 0.5) * CELL;
            for (int j = 0; j < this.ny; j++) {
                double y = this.y0 + (j + 0.5) * CELL;
                if (y >= top) {
                    break;
                }
                double hw = bare.halfWidth(z, y);
                if (hw < 0.0) {
                    continue;
                }
                double below = bare.halfWidth(z, y - CELL);
                double above = y + CELL < top ? bare.halfWidth(z, y + CELL) : hw;
                double widest = Math.max(hw, Math.max(below, above));
                boolean end = below < 0.0 || bare.halfWidth(z - CELL, y) < 0.0 || bare.halfWidth(z + CELL, y) < 0.0;
                double from = end ? 0.0 : hw - SKIN_IN;
                for (int i = 0; i < this.nx; i++) {
                    double ax = Math.abs(this.x0 + (i + 0.5) * CELL);
                    if (ax >= from && ax <= widest + SKIN_OUT) {
                        this.shut[this.index(i, j, k)] = true;
                    }
                }
            }
        }
    }

    int index(int i, int j, int k) {
        return (k * this.ny + j) * this.nx + i;
    }

    /** The cells a solid covers shut (a centre inside it, its thin sides widened to half a cell). */
    void close(Prism p) {
        double half = CELL * 0.5 + 1e-4;
        double midY = (p.minY + p.maxY) * 0.5;
        double hy = Math.max((p.maxY - p.minY) * 0.5, half);
        double a = Math.max(p.a, half);
        double b = Math.max(p.b, half);
        double ex = Math.abs(p.ux) * a + Math.abs(p.uz) * b;
        double ez = Math.abs(p.uz) * a + Math.abs(p.ux) * b;
        int i0 = Math.max(0, (int) Math.floor((p.cx - ex - this.x0) / CELL));
        int i1 = Math.min(this.nx - 1, (int) Math.floor((p.cx + ex - this.x0) / CELL));
        int j0 = Math.max(0, (int) Math.floor((midY - hy - this.y0) / CELL));
        int j1 = Math.min(this.ny - 1, (int) Math.floor((midY + hy - this.y0) / CELL));
        int k0 = Math.max(0, (int) Math.floor((p.cz - ez - this.z0) / CELL));
        int k1 = Math.min(this.nz - 1, (int) Math.floor((p.cz + ez - this.z0) / CELL));
        for (int k = k0; k <= k1; k++) {
            double dz = this.z0 + (k + 0.5) * CELL - p.cz;
            for (int i = i0; i <= i1; i++) {
                double dx = this.x0 + (i + 0.5) * CELL - p.cx;
                if (Math.abs(dx * p.ux + dz * p.uz) > a || Math.abs(-dx * p.uz + dz * p.ux) > b) {
                    continue;
                }
                for (int j = j0; j <= j1; j++) {
                    double y = this.y0 + (j + 0.5) * CELL;
                    if (Math.abs(y - midY) <= hy) {
                        this.shut[this.index(i, j, k)] = true;
                    }
                }
            }
        }
    }

    /**
     * Her floors' cracks shut: in a row of cells that is mostly shut inside her outline (a deck or a floor), an open cell between two shut
     * ones across or along her (a slit between two planks' solids, or between a deck's last plank and her bow's strake, which her model's
     * planks close) is shut. A hatch or a stairwell is wider than a cell: left open.
     */
    void mendFloors(ShipType bare) {
        java.util.List<Integer> mend = new java.util.ArrayList<>();
        for (int j = 0; j < this.ny; j++) {
            double y = this.y0 + (j + 0.5) * CELL;
            int in = 0;
            int closed = 0;
            for (int k = 0; k < this.nz; k++) {
                double hw = bare.halfWidth(this.z0 + (k + 0.5) * CELL, y);
                if (hw < 0.0) {
                    continue;
                }
                for (int i = 0; i < this.nx; i++) {
                    if (Math.abs(this.x0 + (i + 0.5) * CELL) < hw) {
                        in++;
                        closed += this.shut[this.index(i, j, k)] ? 1 : 0;
                    }
                }
            }
            if (in == 0 || closed * 2 < in) {
                continue;
            }
            for (int k = 1; k + 1 < this.nz; k++) {
                for (int i = 1; i + 1 < this.nx; i++) {
                    int at = this.index(i, j, k);
                    if (!this.shut[at] && (this.shut[at - 1] && this.shut[at + 1] || this.shut[at - this.nx * this.ny] && this.shut[at + this.nx * this.ny])) {
                        mend.add(at);
                    }
                }
            }
        }
        for (int at : mend) {
            this.shut[at] = true;
        }
    }

    /** Every light flooded out at once, brightest first (a bucket a value: each cell settled once, at its brightest). */
    void flood() {
        int[][] bucket = new int[FULL + 1][];
        int[] count = new int[FULL + 1];
        for (Source s : this.sources) {
            int i = (int) Math.floor((s.x() - this.x0) / CELL);
            int j = (int) Math.floor((s.y() - this.y0) / CELL);
            int k = (int) Math.floor((s.z() - this.z0) / CELL);
            if (i < 0 || j < 0 || k < 0 || i >= this.nx || j >= this.ny || k >= this.nz) {
                continue;
            }
            int v = Math.max(0, Math.min(15, s.level())) * LEVEL;
            int at = this.index(i, j, k);
            // a light set in a shut cell (a lamp against a wall, a lantern over a rail's cell) lights its open neighbours
            this.shut[at] = false;
            if (v > this.light[at]) {
                this.light[at] = (short) v;
                push(bucket, count, v, at);
            }
        }
        int[] step = new int[26 * 4];
        int n = 0;
        for (int dk = -1; dk <= 1; dk++) {
            for (int dj = -1; dj <= 1; dj++) {
                for (int di = -1; di <= 1; di++) {
                    int axes = Math.abs(di) + Math.abs(dj) + Math.abs(dk);
                    if (axes == 0) {
                        continue;
                    }
                    step[n * 4] = di;
                    step[n * 4 + 1] = dj;
                    step[n * 4 + 2] = dk;
                    step[n * 4 + 3] = axes == 1 ? FACE : axes == 2 ? EDGE : CORNER;
                    n++;
                }
            }
        }
        int sx = 1;
        int sy = this.nx;
        int sz = this.nx * this.ny;
        for (int v = FULL; v > 0; v--) {
            for (int q = 0; q < count[v]; q++) {
                int at = bucket[v][q];
                if (this.light[at] != v) {
                    continue; // (settled brighter since)
                }
                int i = at % this.nx;
                int j = (at / this.nx) % this.ny;
                int k = at / sz;
                for (int s = 0; s < 26; s++) {
                    int di = step[s * 4];
                    int dj = step[s * 4 + 1];
                    int dk = step[s * 4 + 2];
                    int nv = v - step[s * 4 + 3];
                    if (nv <= 0) {
                        continue;
                    }
                    int ii = i + di;
                    int jj = j + dj;
                    int kk = k + dk;
                    if (ii < 0 || jj < 0 || kk < 0 || ii >= this.nx || jj >= this.ny || kk >= this.nz) {
                        continue;
                    }
                    int to = at + di * sx + dj * sy + dk * sz;
                    if (this.shut[to] || nv <= this.light[to]) {
                        continue;
                    }
                    // never between two cells that touch at an edge or a corner only: each face it crosses on the way is open
                    if (di != 0 && (dj != 0 || dk != 0) && this.shut[at + di * sx]) {
                        continue;
                    }
                    if (dj != 0 && (di != 0 || dk != 0) && this.shut[at + dj * sy]) {
                        continue;
                    }
                    if (dk != 0 && (di != 0 || dj != 0) && this.shut[at + dk * sz]) {
                        continue;
                    }
                    this.light[to] = (short) nv;
                    push(bucket, count, nv, to);
                }
            }
            bucket[v] = null;
        }
        for (int at = 0; at < this.light.length; at++) {
            if (this.light[at] > 0) {
                int i = at % this.nx;
                int j = (at / this.nx) % this.ny;
                int k = at / sz;
                this.litBox[0] = Math.min(this.litBox[0], this.x0 + (i - 1) * CELL);
                this.litBox[1] = Math.min(this.litBox[1], this.y0 + (j - 1) * CELL);
                this.litBox[2] = Math.min(this.litBox[2], this.z0 + (k - 1) * CELL);
                this.litBox[3] = Math.max(this.litBox[3], this.x0 + (i + 2) * CELL);
                this.litBox[4] = Math.max(this.litBox[4], this.y0 + (j + 2) * CELL);
                this.litBox[5] = Math.max(this.litBox[5], this.z0 + (k + 2) * CELL);
            }
        }
    }

    private static void push(int[][] bucket, int[] count, int v, int at) {
        if (bucket[v] == null) {
            bucket[v] = new int[64];
        } else if (count[v] == bucket[v].length) {
            bucket[v] = java.util.Arrays.copyOf(bucket[v], count[v] * 2);
        }
        bucket[v][count[v]++] = at;
    }

    /** Whether anything in this box (her frame) may be lit. */
    public boolean reaches(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        double[] b = this.litBox;
        return maxX >= b[0] && minX <= b[3] && maxY >= b[1] && minY <= b[4] && maxZ >= b[2] && minZ <= b[5];
    }

    /** One cell's light (0 outside the field or shut). */
    public int cell(int i, int j, int k) {
        if (i < 0 || j < 0 || k < 0 || i >= this.nx || j >= this.ny || k >= this.nz) {
            return 0;
        }
        return this.light[this.index(i, j, k)];
    }

    /** Whether a cell is shut (outside the field: open). */
    public boolean shut(int i, int j, int k) {
        return i >= 0 && j >= 0 && k >= 0 && i < this.nx && j < this.ny && k < this.nz && this.shut[this.index(i, j, k)];
    }

    /**
     * The light at a point of her frame (0 to 240): the eight cells about it blended by nearness, a shut cell left out (so a face against
     * her wall takes its room's light, never the wall's dark), 0 when all eight are shut.
     */
    public double at(double x, double y, double z) {
        double gx = (x - this.x0) / CELL - 0.5;
        double gy = (y - this.y0) / CELL - 0.5;
        double gz = (z - this.z0) / CELL - 0.5;
        int i0 = (int) Math.floor(gx);
        int j0 = (int) Math.floor(gy);
        int k0 = (int) Math.floor(gz);
        if (i0 < -1 || j0 < -1 || k0 < -1 || i0 >= this.nx || j0 >= this.ny || k0 >= this.nz) {
            return 0.0;
        }
        double fx = gx - i0;
        double fy = gy - j0;
        double fz = gz - k0;
        double sum = 0.0;
        double weight = 0.0;
        for (int c = 0; c < 8; c++) {
            int di = c & 1;
            int dj = (c >> 1) & 1;
            int dk = (c >> 2) & 1;
            int i = i0 + di;
            int j = j0 + dj;
            int k = k0 + dk;
            if (this.shut(i, j, k)) {
                continue;
            }
            double w = (di == 1 ? fx : 1.0 - fx) * (dj == 1 ? fy : 1.0 - fy) * (dk == 1 ? fz : 1.0 - fz);
            sum += w * this.cell(i, j, k);
            weight += w;
        }
        return weight < 1e-6 ? 0.0 : sum / weight;
    }

    /** The light a face at {@code (x, y, z)} facing {@code (nx, ny, nz)} (a unit normal, her frame) takes: read just off it. */
    public double at(double x, double y, double z, double nx, double ny, double nz) {
        return this.at(x + nx * OFF, y + ny * OFF, z + nz * OFF);
    }

    /** The block light (0 to 15) Minecraft is given for what stands with its middle here. */
    public int level(double x, double y, double z) {
        return (int) Math.round(this.at(x, y, z) / LEVEL);
    }
}
