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
import java.util.BitSet;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * 5.2.1 (the owner's list: "the chart table's self-updating journey map"; they will build on this map later): her journey, drawn on
 * the chart of her chart tables (the Navigation Table's and the Mapmaker's Desk's chart: the pack's chart tile (320,192)-(416,256), 96 x
 * 64) in the tile's own style: parchment, its grid every 8 px, the land she has sailed by in its sage green with a darker edge, her
 * track in its red-brown line, where she set out a ring of it, and where she is the tile's plum cross. Pure: the server keeps one a ship
 * (her track and the land seen from her), draws it and sends its pixels; a client only paints them.
 */
public final class Chart {
    /** The chart's size (the pack's chart tile). */
    public static final int W = 96;
    public static final int H = 64;
    /** Blocks a cell of the land she has seen. */
    public static final int CELL = 8;
    /** Blocks she sees about her (the land within is charted as she sails). */
    public static final int SEE = 64;
    /** Blocks between two points of her track. */
    public static final double STEP = 16.0;
    /** A jump further than this (a ship moved by command, a new hull) starts a new line rather than drawing across. */
    public static final double JUMP = 256.0;
    /** The most points and land cells kept (the oldest points thinned, the oldest land forgotten first). */
    public static final int MOST_POINTS = 600;
    public static final int MOST_CELLS = 16384;
    /** The chart's least span across (blocks) and the margin kept about her journey (pixels: her cross and ring always whole). */
    public static final double LEAST_SPAN = 384.0;
    public static final int MARGIN = 7;

    /** What a cell is: none (sea, or not seen), land and its kinds. */
    public static final byte SEA = 0;
    public static final byte LAND = 1;
    public static final byte FOREST = 2;
    public static final byte SAND = 3;
    public static final byte ROCK = 4;
    public static final byte SNOW = 5;

    /** The chart's inks (indices into {@link #PALETTE}). */
    public static final byte PAPER = 0;
    public static final byte GRID = 1;
    public static final byte GREEN = 2;
    public static final byte EDGE = 3;
    public static final byte ROUTE = 4;
    public static final byte MARK = 5;
    public static final byte WOOD = 6;
    public static final byte SHORE = 7;
    public static final byte STONE = 8;
    public static final byte FROST = 9;
    /** RGB of each ink: the tile's own six (paper, grid, green, edge, route, cross), then its land's shades. */
    public static final int[] PALETTE = {0xD3B888, 0xC5AA7D, 0x839375, 0x637362, 0x974E42, 0x532B3C, 0x768B6A, 0xA7A57F, 0x8E8E7A,
        0xC9CBB8};

    private final List<int[]> points = new ArrayList<>();
    /** Indices of the points that start a new line (after a jump). */
    private final BitSet starts = new BitSet();
    private final LinkedHashMap<Long, Byte> land = new LinkedHashMap<>();

    /** Logs where she is: a point when she has come {@link #STEP} from the last (true: her track changed). */
    public boolean log(double x, double z) {
        int ix = (int) Math.floor(x);
        int iz = (int) Math.floor(z);
        if (!this.points.isEmpty()) {
            int[] last = this.points.get(this.points.size() - 1);
            double d = Math.hypot(ix - last[0], iz - last[1]);
            if (d < STEP) {
                return false;
            }
            if (d > JUMP) {
                this.starts.set(this.points.size());
            }
        }
        this.points.add(new int[] {ix, iz});
        if (this.points.size() > MOST_POINTS) {
            this.thin();
        }
        return true;
    }

    /** Every second point dropped but the first, the last and each line's ends (her track keeps its shape at the chart's scale). */
    void thin() {
        List<int[]> kept = new ArrayList<>();
        BitSet keptStarts = new BitSet();
        int n = this.points.size();
        for (int i = 0; i < n; i++) {
            boolean start = this.starts.get(i);
            boolean end = i + 1 < n && this.starts.get(i + 1);
            if (i == 0 || i == n - 1 || start || end || i % 2 == 0) {
                if (start) {
                    keptStarts.set(kept.size());
                }
                kept.add(this.points.get(i));
            }
        }
        this.points.clear();
        this.points.addAll(kept);
        this.starts.clear();
        this.starts.or(keptStarts);
    }

    /** What the cell holding block (x, z) was seen to be ({@link #SEA}: sea or not seen). */
    public byte at(int x, int z) {
        Byte k = this.land.get(key(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)));
        return k == null ? SEA : k;
    }

    /** Charts cell (cx, cz) as {@code kind} (sea forgets it): true when the chart changed. */
    public boolean see(int cx, int cz, byte kind) {
        long k = key(cx, cz);
        if (kind == SEA) {
            return this.land.remove(k) != null;
        }
        Byte was = this.land.remove(k);
        this.land.put(k, kind); // (put back last: the land seen longest ago is forgotten first)
        while (this.land.size() > MOST_CELLS) {
            Long eldest = this.land.keySet().iterator().next();
            this.land.remove(eldest);
        }
        return was == null || was != kind;
    }

    static long key(int cx, int cz) {
        return ((long) cx << 32) | (cz & 0xFFFFFFFFL);
    }

    /** What a block's map colour (Minecraft's MapColor id) charts as; {@code -1}: not charted (air, glass). */
    public static byte kind(int mapColour) {
        return switch (mapColour) {
            case 0 -> -1; // NONE
            case 12, 5 -> SEA; // WATER, ICE (sea ice: the sea)
            case 2 -> SAND; // SAND (sand, sandstone)
            case 7 -> FOREST; // PLANT (leaves, crops, flowers)
            case 8 -> SNOW; // SNOW
            case 11, 59 -> ROCK; // STONE, DEEPSLATE
            default -> mapColour >= 36 && mapColour <= 51 ? ROCK : LAND; // TERRACOTTA_* (mesas) rock; grass, dirt, wood, the rest land
        };
    }

    public int points() {
        return this.points.size();
    }

    public int cells() {
        return this.land.size();
    }

    /** Her track as x, z pairs, then the indices that start a new line (her saved chart). */
    public int[] track() {
        int[] out = new int[this.points.size() * 2];
        for (int i = 0; i < this.points.size(); i++) {
            out[i * 2] = this.points.get(i)[0];
            out[i * 2 + 1] = this.points.get(i)[1];
        }
        return out;
    }

    public int[] lineStarts() {
        return this.starts.stream().toArray();
    }

    /** The land she has seen: each cell's x, z (pairs) and its kinds, oldest first (her saved chart). */
    public int[] landCells() {
        int[] out = new int[this.land.size() * 2];
        int i = 0;
        for (long k : this.land.keySet()) {
            out[i++] = (int) (k >> 32);
            out[i++] = (int) k;
        }
        return out;
    }

    public byte[] landKinds() {
        byte[] out = new byte[this.land.size()];
        int i = 0;
        for (byte b : this.land.values()) {
            out[i++] = b;
        }
        return out;
    }

    /** Her saved chart read back (what {@link #track}, {@link #lineStarts}, {@link #landCells} and {@link #landKinds} gave). */
    public void load(int[] track, int[] lineStarts, int[] cells, byte[] kinds) {
        this.points.clear();
        this.starts.clear();
        this.land.clear();
        for (int i = 0; i + 1 < track.length; i += 2) {
            this.points.add(new int[] {track[i], track[i + 1]});
        }
        for (int s : lineStarts) {
            if (s > 0 && s < this.points.size()) {
                this.starts.set(s);
            }
        }
        for (int i = 0; i + 1 < cells.length && i / 2 < kinds.length; i += 2) {
            byte k = kinds[i / 2];
            if (k > SEA && k <= SNOW) {
                this.see(cells[i], cells[i + 1], k);
            }
        }
        while (this.points.size() > MOST_POINTS) {
            this.thin();
        }
    }

    /** Where the chart lies over the world for her at (x, z): {x0, z0, blocks a pixel}. */
    public double[] frame(double x, double z) {
        double minX = x;
        double maxX = x;
        double minZ = z;
        double maxZ = z;
        for (int[] p : this.points) {
            minX = Math.min(minX, p[0]);
            maxX = Math.max(maxX, p[0]);
            minZ = Math.min(minZ, p[1]);
            maxZ = Math.max(maxZ, p[1]);
        }
        double scale = Math.max(LEAST_SPAN / W, Math.max((maxX - minX) / (W - 2 * MARGIN), (maxZ - minZ) / (H - 2 * MARGIN)));
        return new double[] {(minX + maxX) * 0.5 - scale * W * 0.5, (minZ + maxZ) * 0.5 - scale * H * 0.5, scale};
    }

    /**
     * The chart drawn for her at (x, z): W x H inks, row by row from the chart's top (north, -Z) and each row from its left (west, -X).
     * The land under each pixel (a pixel wider than a cell looks at the cells it covers: an island never vanishes), edged in the sea
     * beside it; her track over it; a ring where she set out; her cross where she is.
     */
    public byte[] draw(double x, double z) {
        byte[] px = new byte[W * H];
        for (int j = 0; j < H; j++) {
            for (int i = 0; i < W; i++) {
                px[j * W + i] = (i % 8 == 2 || j % 8 == 2) ? GRID : PAPER;
            }
        }
        double[] f = this.frame(x, z);
        double scale = f[2];
        byte[] kinds = new byte[W * H];
        int sub = scale > CELL ? Math.min(4, (int) Math.ceil(scale / CELL)) : 1;
        for (int j = 0; j < H; j++) {
            for (int i = 0; i < W; i++) {
                byte best = SEA;
                int landSeen = 0;
                for (int b = 0; b < sub; b++) {
                    for (int a = 0; a < sub; a++) {
                        double wx = f[0] + (i + (a + 0.5) / sub) * scale;
                        double wz = f[1] + (j + (b + 0.5) / sub) * scale;
                        byte k = this.at((int) Math.floor(wx), (int) Math.floor(wz));
                        if (k != SEA) {
                            landSeen++;
                            best = best == SEA ? k : best;
                        }
                    }
                }
                kinds[j * W + i] = landSeen > 0 ? best : SEA;
            }
        }
        // the land in its inks, edged as the tile's islands: the sea's pixels beside it (side by side, not corner to corner) darker
        for (int j = 0; j < H; j++) {
            for (int i = 0; i < W; i++) {
                byte k = kinds[j * W + i];
                if (k != SEA) {
                    px[j * W + i] = ink(k);
                } else if (i > 0 && kinds[j * W + i - 1] != SEA || i + 1 < W && kinds[j * W + i + 1] != SEA
                    || j > 0 && kinds[(j - 1) * W + i] != SEA || j + 1 < H && kinds[(j + 1) * W + i] != SEA) {
                    px[j * W + i] = EDGE;
                }
            }
        }
        // her track: each line of it, then where she set out
        int[] last = null;
        for (int n = 0; n < this.points.size(); n++) {
            int[] p = this.pixel(this.points.get(n)[0] + 0.5, this.points.get(n)[1] + 0.5, f);
            if (last != null && !this.starts.get(n)) {
                line(px, last[0], last[1], p[0], p[1], ROUTE);
            }
            last = p;
        }
        if (last != null) {
            int[] here = this.pixel(x, z, f);
            line(px, last[0], last[1], here[0], here[1], ROUTE);
            int[] first = this.pixel(this.points.get(0)[0] + 0.5, this.points.get(0)[1] + 0.5, f);
            ring(px, first[0], first[1], ROUTE);
        }
        int[] here = this.pixel(x, z, f);
        // her cross, the tile's own (its upright longer than its bar), with a paper rim so it reads over land and line
        for (int pass = 0; pass < 2; pass++) {
            byte ink = pass == 0 ? PAPER : MARK;
            int rim = pass == 0 ? 1 : 0;
            for (int d = -3 - rim; d <= 3 + rim; d++) {
                for (int w = -rim; w <= rim; w++) {
                    set(px, here[0] + d, here[1] + w, ink);
                }
            }
            for (int d = -4 - rim; d <= 4 + rim; d++) {
                for (int w = -rim; w <= rim; w++) {
                    set(px, here[0] + w, here[1] + d, ink);
                }
            }
        }
        return px;
    }

    static byte ink(byte kind) {
        return switch (kind) {
            case FOREST -> WOOD;
            case SAND -> SHORE;
            case ROCK -> STONE;
            case SNOW -> FROST;
            default -> GREEN;
        };
    }

    /** The pixel (column, row) of world (x, z) on chart frame {@code f}. */
    public int[] pixel(double x, double z, double[] f) {
        return new int[] {(int) Math.floor((x - f[0]) / f[2]), (int) Math.floor((z - f[1]) / f[2])};
    }

    static void set(byte[] px, int i, int j, byte ink) {
        if (i >= 0 && j >= 0 && i < W && j < H) {
            px[j * W + i] = ink;
        }
    }

    /** A line of single pixels, each step to a side or a corner (as the tile's own line). */
    static void line(byte[] px, int x0, int y0, int x1, int y1, byte ink) {
        int dx = Math.abs(x1 - x0);
        int dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;
        int x = x0;
        int y = y0;
        for (int guard = 0; guard < 4 * (W + H); guard++) {
            set(px, x, y, ink);
            if (x == x1 && y == y1) {
                return;
            }
            int e2 = 2 * err;
            if (e2 >= dy) {
                err += dy;
                x += sx;
            }
            if (e2 <= dx) {
                err += dx;
                y += sy;
            }
        }
    }

    /** A ring three pixels across: where she set out. */
    static void ring(byte[] px, int i, int j, byte ink) {
        for (int d = -1; d <= 1; d++) {
            set(px, i + d, j - 2, ink);
            set(px, i + d, j + 2, ink);
            set(px, i - 2, j + d, ink);
            set(px, i + 2, j + d, ink);
        }
    }

    /** Eight inks (or land kinds) an int, four bits each (the chart sent to her watchers: 768 ints; her land saved). */
    public static int[] pack(byte[] values) {
        int[] out = new int[(values.length + 7) / 8];
        for (int i = 0; i < values.length; i++) {
            out[i / 8] |= (values[i] & 0xF) << ((i & 7) * 4);
        }
        return out;
    }

    /** The first {@code n} values {@link #pack} packed. */
    public static byte[] unpack(int[] packed, int n) {
        byte[] out = new byte[n];
        for (int i = 0; i < n && i / 8 < packed.length; i++) {
            out[i] = (byte) ((packed[i / 8] >>> ((i & 7) * 4)) & 0xF);
        }
        return out;
    }

    /** The chart's inks from what {@link #pack} sent (an ink it does not know is paper). */
    public static byte[] inks(int[] packed) {
        byte[] out = unpack(packed, W * H);
        for (int i = 0; i < out.length; i++) {
            out[i] = out[i] < PALETTE.length ? out[i] : PAPER;
        }
        return out;
    }

    /** The chart's pixels as ARGB (the client's texture), flat inks as the tile's. */
    public static int[] argb(byte[] px) {
        int[] out = new int[px.length];
        for (int i = 0; i < px.length; i++) {
            int c = PALETTE[px[i] & 0xF];
            out[i] = 0xFF000000 | c;
        }
        return out;
    }
}
