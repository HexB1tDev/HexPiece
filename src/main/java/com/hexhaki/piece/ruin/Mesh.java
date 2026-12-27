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
package com.hexhaki.piece.ruin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A sculpture as a skin of small faces (pure): what moves in a vault is built like all else of the old world, of the same stones, only its
 * blocks are small. Every face knows its stone (a block state, its texture the game's own) and which piece of that stone's texture it shows.
 */
public final class Mesh {
    /** The six ways a face looks: down, up, north, south, west, east, as the game counts them. */
    public static final int[][] NORMAL = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};

    /** The stones it is made of. */
    public final String[] stones;
    /** How many faces it has. */
    public final int faces;
    /** Each face's stone and way. */
    public final short[] stone;
    public final byte[] way;
    /** Each face's box: least x, y, z, most x, y, z (in its own small blocks, from the sculpture's origin). */
    public final float[] box;
    /** How light each of its four corners is (1: open, less in a nook), in the order {@link #corners} gives them. */
    public final float[] open;

    private Mesh(String[] stones, List<float[]> all) {
        this.stones = stones;
        this.faces = all.size();
        this.stone = new short[this.faces];
        this.way = new byte[this.faces];
        this.box = new float[this.faces * 6];
        this.open = new float[this.faces * 4];
        for (int i = 0; i < this.faces; i++) {
            float[] f = all.get(i);
            this.stone[i] = (short) f[0];
            this.way[i] = (byte) f[1];
            System.arraycopy(f, 2, this.box, i * 6, 6);
            System.arraycopy(f, 8, this.open, i * 4, 4);
        }
    }

    /** The skin of {@code s}, its origin where the sculpture's is (the lower north-west corner of its block 0, 0, 0). */
    public static Mesh of(Sculpture s) {
        Carving c = Carving.of(s, -999);
        String[] at = new String[c.nx * c.ny * c.nz];
        for (int y = 0; y < c.ny; y++) {
            for (int z = 0; z < c.nz; z++) {
                for (int x = 0; x < c.nx; x++) {
                    String b = c.block(x + c.x0, y + c.y0, z + c.z0);
                    at[x + c.nx * (z + c.nz * y)] = b.startsWith("#") ? "" : b;
                }
            }
        }
        return of(at, c.x0, c.y0, c.z0, c.nx, c.ny, c.nz);
    }

    /** The skin of the states {@code at}, "" for none, by {@code x + nx * (z + nz * y)}, the first of them at (x0, y0, z0). */
    public static Mesh of(String[] at, int x0, int y0, int z0, int nx, int ny, int nz) {
        Map<String, Integer> stones = new LinkedHashMap<>();
        List<float[]> out = new ArrayList<>();
        for (int y = 0; y < ny; y++) {
            for (int z = 0; z < nz; z++) {
                for (int x = 0; x < nx; x++) {
                    String b = at[x + nx * (z + nz * y)];
                    if (b.isEmpty()) {
                        continue;
                    }
                    int stone = stones.computeIfAbsent(plain(b), k -> stones.size());
                    for (float[] box : boxes(b)) {
                        for (int w = 0; w < 6; w++) {
                            int[] n = NORMAL[w];
                            boolean edge = w == 0 ? box[1] == 0 : w == 1 ? box[4] == 1 : w == 2 ? box[2] == 0 : w == 3 ? box[5] == 1 : w == 4 ? box[0] == 0 : box[3] == 1;
                            int tx = x + n[0];
                            int ty = y + n[1];
                            int tz = z + n[2];
                            boolean hidden = edge && tx >= 0 && ty >= 0 && tz >= 0 && tx < nx && ty < ny && tz < nz && whole(at[tx + nx * (tz + nz * ty)]);
                            if (hidden || w == 0 && box[6] == 1) {
                                continue;
                            }
                            float[] f = {stone, w, x + x0 + box[0], y + y0 + box[1], z + z0 + box[2], x + x0 + box[3], y + y0 + box[4], z + z0 + box[5], 1, 1, 1, 1};
                            nooks(at, nx, ny, nz, tx, ty, tz, w, f);
                            out.add(f);
                        }
                    }
                }
            }
        }
        return new Mesh(stones.keySet().toArray(new String[0]), out);
    }

    /**
     * The skin of whole stones cut {@code small} of a block each, measured in blocks: a stone's texture runs on over them as over a wall, and
     * faces that lie on in one plane of one block, and are as light, are one. It is set before a wall: what of it would look into that (to the
     * north, at its back) is left out. A sculpture in relief, its face to the south.
     */
    public static Mesh carved(String[] at, int x0, int y0, int z0, int nx, int ny, int nz, float small) {
        Mesh cut = of(at, x0, y0, z0, nx, ny, nz);
        int per = Math.round(1.0F / small);
        Map<Long, float[]> left = new LinkedHashMap<>();
        for (int i = 0; i < cut.faces; i++) {
            if (cut.way[i] == 2 && cut.box[i * 6 + 2] == z0) {
                continue;
            }
            float[] f = new float[12];
            f[0] = cut.stone[i];
            f[1] = cut.way[i];
            System.arraycopy(cut.box, i * 6, f, 2, 6);
            // the thin sides of what is raised are as light from foot to edge
            for (int k = 0; k < 4; k++) {
                f[8 + k] = cut.way[i] == 3 ? cut.open[i * 4 + k] : 0.92F;
            }
            left.put(place(f, 0, 0, 0), f);
        }
        // along the face's width first, then up: only what is as light at both ends may be drawn out
        for (int up = 0; up < 2; up++) {
            for (float[] f : List.copyOf(left.values())) {
                int way = (int) f[1];
                int axis = up == 0 ? (way >= 4 ? 2 : 0) : way < 2 ? 2 : 1;
                long own = place(f, 0, 0, 0);
                if (left.get(own) != f || !even(f, up)) {
                    continue;
                }
                while (Math.floorMod(Math.round(f[5 + axis]), per) != 0) {
                    float step = f[5 + axis] - f[2 + axis];
                    float[] next = left.get(place(f, axis == 0 ? step : 0, axis == 1 ? step : 0, axis == 2 ? step : 0));
                    if (next == null || next[0] != f[0] || !same(f, next, axis)) {
                        break;
                    }
                    left.remove(place(next, 0, 0, 0));
                    f[5 + axis] = next[5 + axis];
                }
            }
        }
        List<float[]> out = new ArrayList<>(left.values());
        for (float[] f : out) {
            for (int k = 2; k < 8; k++) {
                f[k] *= small;
            }
        }
        return new Mesh(cut.stones, out);
    }

    /** Whether a face is as light at one end as at the other, across (0) or upward (1), as {@link #ROUND} goes round it. */
    private static boolean even(float[] f, int up) {
        return up == 0 ? f[8] == f[9] && f[11] == f[10] : f[8] == f[11] && f[9] == f[10];
    }

    /** Whether {@code b} goes on where {@code a} ends: as wide, as light. */
    private static boolean same(float[] a, float[] b, int axis) {
        for (int k = 0; k < 3; k++) {
            if (k != axis && (a[2 + k] != b[2 + k] || a[5 + k] != b[5 + k])) {
                return false;
            }
        }
        return a[8] == b[8] && a[9] == b[9] && a[10] == b[10] && a[11] == b[11];
    }

    private static long place(float[] f, float dx, float dy, float dz) {
        return (long) f[1] << 60 | (long) (Math.round(f[2] + dx) + 4096) << 40 | (long) (Math.round(f[3] + dy) + 4096) << 20 | Math.round(f[4] + dz) + 4096;
    }

    /** The corners of a face, as {@link #corners} goes round them: which side of the face each lies on, along x, y, z. */
    private static final int[][][] ROUND = {{{-1, 0, -1}, {1, 0, -1}, {1, 0, 1}, {-1, 0, 1}}, {{-1, 0, 1}, {1, 0, 1}, {1, 0, -1}, {-1, 0, -1}}, {{1, -1, 0}, {-1, -1, 0}, {-1, 1, 0}, {1, 1, 0}},
        {{-1, -1, 0}, {1, -1, 0}, {1, 1, 0}, {-1, 1, 0}}, {{0, -1, -1}, {0, -1, 1}, {0, 1, 1}, {0, 1, -1}}, {{0, -1, 1}, {0, -1, -1}, {0, 1, -1}, {0, 1, 1}}};

    /** Dims the corners of the face that looks into the cell (x, y, z) by the stones beside that cell, as the game shades its own blocks. */
    private static void nooks(String[] at, int nx, int ny, int nz, int x, int y, int z, int way, float[] f) {
        for (int k = 0; k < 4; k++) {
            int[] c = ROUND[way][k];
            boolean[] side = new boolean[2];
            int found = 0;
            for (int a = 0; a < 3; a++) {
                if (c[a] == 0) {
                    continue;
                }
                side[found++] = there(at, nx, ny, nz, x + (a == 0 ? c[0] : 0), y + (a == 1 ? c[1] : 0), z + (a == 2 ? c[2] : 0));
            }
            int n = side[0] && side[1] ? 3 : (side[0] ? 1 : 0) + (side[1] ? 1 : 0) + (there(at, nx, ny, nz, x + c[0], y + c[1], z + c[2]) ? 1 : 0);
            f[8 + k] = 1.0F - 0.17F * n;
        }
    }

    private static boolean there(String[] at, int nx, int ny, int nz, int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < nx && y < ny && z < nz && whole(at[x + nx * (z + nz * y)]);
    }

    private static boolean whole(String b) {
        return !b.isEmpty() && !b.contains("_slab") && !b.contains("_stairs");
    }

    /** The state whose texture a cut stone shows: its own, whichever way it is laid. */
    private static String plain(String b) {
        int i = b.indexOf('[');
        return i >= 0 && !b.contains("axis=") ? b.substring(0, i) : b;
    }

    /** The boxes a state fills of its block: {x0, y0, z0, x1, y1, z1, 1 when its foot is hidden by the box under it}. */
    private static List<float[]> boxes(String b) {
        if (b.contains("_slab")) {
            return b.contains("type=top") ? List.of(new float[] {0, 0.5F, 0, 1, 1, 1, 0}) : List.of(new float[] {0, 0, 0, 1, 0.5F, 1, 0});
        }
        if (b.contains("_stairs")) {
            boolean top = b.contains("half=top");
            float y0 = top ? 0 : 0.5F;
            float[] back = b.contains("facing=north") ? new float[] {0, y0, 0, 1, y0 + 0.5F, 0.5F, top ? 0 : 1} : b.contains("facing=south") ? new float[] {0, y0, 0.5F, 1, y0 + 0.5F, 1, top ? 0 : 1}
                : b.contains("facing=west") ? new float[] {0, y0, 0, 0.5F, y0 + 0.5F, 1, top ? 0 : 1} : new float[] {0.5F, y0, 0, 1, y0 + 0.5F, 1, top ? 0 : 1};
            return List.of(new float[] {0, top ? 0.5F : 0, 0, 1, top ? 1 : 0.5F, 1, 0}, back);
        }
        return List.of(new float[] {0, 0, 0, 1, 1, 1, 0});
    }

    /** Takes the four corners of a face, counter-clockwise from outside: the corner's place and its place on the stone's texture (0 to 1). */
    public interface Corner {
        void at(double x, double y, double z, double u, double v);
    }

    /** The corners of face {@code i}. */
    public void corners(int i, Corner to) {
        int k = i * 6;
        double x0 = this.box[k];
        double y0 = this.box[k + 1];
        double z0 = this.box[k + 2];
        double x1 = this.box[k + 3];
        double y1 = this.box[k + 4];
        double z1 = this.box[k + 5];
        double bx = Math.floor(x0);
        double by = Math.floor(y0);
        double bz = Math.floor(z0);
        switch (this.way[i]) {
            case 0 -> {
                to.at(x0, y0, z0, x0 - bx, z0 - bz);
                to.at(x1, y0, z0, x1 - bx, z0 - bz);
                to.at(x1, y0, z1, x1 - bx, z1 - bz);
                to.at(x0, y0, z1, x0 - bx, z1 - bz);
            }
            case 1 -> {
                to.at(x0, y1, z1, x0 - bx, z1 - bz);
                to.at(x1, y1, z1, x1 - bx, z1 - bz);
                to.at(x1, y1, z0, x1 - bx, z0 - bz);
                to.at(x0, y1, z0, x0 - bx, z0 - bz);
            }
            case 2 -> {
                to.at(x1, y0, z0, x1 - bx, by + 1 - y0);
                to.at(x0, y0, z0, x0 - bx, by + 1 - y0);
                to.at(x0, y1, z0, x0 - bx, by + 1 - y1);
                to.at(x1, y1, z0, x1 - bx, by + 1 - y1);
            }
            case 3 -> {
                to.at(x0, y0, z1, x0 - bx, by + 1 - y0);
                to.at(x1, y0, z1, x1 - bx, by + 1 - y0);
                to.at(x1, y1, z1, x1 - bx, by + 1 - y1);
                to.at(x0, y1, z1, x0 - bx, by + 1 - y1);
            }
            case 4 -> {
                to.at(x0, y0, z0, z0 - bz, by + 1 - y0);
                to.at(x0, y0, z1, z1 - bz, by + 1 - y0);
                to.at(x0, y1, z1, z1 - bz, by + 1 - y1);
                to.at(x0, y1, z0, z0 - bz, by + 1 - y1);
            }
            default -> {
                to.at(x1, y0, z1, z1 - bz, by + 1 - y0);
                to.at(x1, y0, z0, z0 - bz, by + 1 - y0);
                to.at(x1, y1, z0, z0 - bz, by + 1 - y1);
                to.at(x1, y1, z1, z1 - bz, by + 1 - y1);
            }
        }
    }
}
