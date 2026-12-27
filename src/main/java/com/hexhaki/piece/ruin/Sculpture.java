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
import java.util.List;

/**
 * A sculpture of the old world (pure): shapes of stone, the later laid over the earlier, what time has broken off them, and how worn it is.
 * Asked block by block, in any order and from any chunk, and always the same for its seed: the game sets it as the land is made
 * (server and world generation alike), the previews draw it.
 */
public final class Sculpture {
    /** A block a sculpture has no say in: what is there stays. */
    public static final String NOTHING = "";
    /** Where the ground itself is dug away. */
    public static final String AIR = "#air";

    /** A part of stone, or (paint) only another stone where the parts before it are. */
    private record Part(Shape shape, Stone stone, boolean paint) {
    }

    private final List<Part> parts = new ArrayList<>();
    private final List<Shape> gone = new ArrayList<>();
    private final List<Shape> bare = new ArrayList<>();
    private final java.util.Map<Long, String> details = new java.util.LinkedHashMap<>();
    private final long seed;
    /** How far rain has eaten into its skin (blocks, 0 to about 1), and how damp the place is (0 to 1). */
    private double wear = 0.25;
    private double damp = 0.35;
    /** Nothing under this level is damp, and nothing grows there: rooms shut off from the rain. */
    private int dry = Integer.MIN_VALUE;
    private double[] box;

    public Sculpture(long seed) {
        this.seed = seed;
    }

    public Sculpture add(Stone stone, Shape... shapes) {
        for (Shape s : shapes) {
            this.parts.add(new Part(s, stone, false));
        }
        this.box = null;
        return this;
    }

    /** The parts added so far are {@code stone} wherever they lie in one of {@code shapes}: a face's features, sharp however worn the head. */
    public Sculpture paint(Stone stone, Shape... shapes) {
        for (Shape s : shapes) {
            this.parts.add(new Part(s, stone, true));
        }
        return this;
    }

    /** The same sculpture, {@code k} times as large. */
    public Sculpture sized(double k) {
        Sculpture s = new Sculpture(this.seed).worn(this.wear, this.damp);
        return s.set(this, Turn.NONE.sized(k));
    }

    /** Broken off: nothing of any part added so far or later is left inside {@code shape}. */
    public Sculpture lost(Shape... shapes) {
        this.gone.addAll(List.of(shapes));
        return this;
    }

    public Sculpture worn(double blocks, double damp) {
        this.wear = blocks;
        this.damp = damp;
        return this;
    }

    /** A whole block of the game's set at (x, y, z), its state with it: a lantern, a barrel, a chest ({@link #AIR}: dug out). */
    public Sculpture set(int x, int y, int z, String state) {
        this.details.put(key(x, y, z), state);
        return this;
    }

    /** The blocks set one by one, by {@link #key}. */
    java.util.Map<Long, String> details() {
        return this.details;
    }

    static long key(int x, int y, int z) {
        return (long) (x + 2048) | (long) (y + 2048) << 12 | (long) (z + 2048) << 24;
    }

    /** The {@code i}th (0 to 2) of a key's x, y, z. */
    static int at(long key, int i) {
        return (int) (key >> 12 * i & 4095L) - 2048;
    }

    /** Whether what time broke off took the middle of the block (x, y, z) too. */
    boolean gone(int x, int y, int z) {
        for (Shape g : this.gone) {
            if (g.near(x + 0.5, y + 0.5, z + 0.5, 1.0) && g.at(x + 0.5, y + 0.5, z + 0.5) + 0.7 * Grain.soft(this.seed + 2, (x + 0.5) / 2.6, (y + 0.5) / 2.6, (z + 0.5) / 2.6) < 0.0) {
                return true;
            }
        }
        return false;
    }

    /** All under the level {@code y} kept from the damp. */
    public Sculpture dry(int y) {
        this.dry = y;
        return this;
    }

    boolean dries(int y) {
        return y < this.dry;
    }

    /** How damp its place is (0 to 1), and its seed: what grows on it asks. */
    double damp() {
        return this.damp;
    }

    long seed() {
        return this.seed;
    }

    /** Nothing grows inside these: a face stays a face. */
    public Sculpture bare(Shape... shapes) {
        this.bare.addAll(List.of(shapes));
        return this;
    }

    boolean bare(int x, int y, int z) {
        for (Shape b : this.bare) {
            if (b.near(x + 0.5, y + 0.5, z + 0.5, 0.5) && b.at(x + 0.5, y + 0.5, z + 0.5) < 0.5) {
                return true;
            }
        }
        return false;
    }

    /** Whether moss and vines take the stone of a cell. */
    boolean takes(int cell) {
        return cell != 0 && this.parts.get((cell >> 8) - 1).stone.grows();
    }

    /** Whether the cell is painted: a face's features, where nothing grows. */
    boolean painted(int cell) {
        return cell != 0 && this.parts.get((cell >> 8) - 1).paint;
    }

    /** All of {@code other} set into this, moved by {@code m} (its own losses with it). */
    public Sculpture set(Sculpture other, Turn m) {
        Shape[] lost = new Shape[other.gone.size()];
        for (int i = 0; i < lost.length; i++) {
            lost[i] = other.gone.get(i).placed(m);
        }
        for (Part p : other.parts) {
            Shape s = p.shape.placed(m);
            this.parts.add(new Part(lost.length == 0 || p.paint ? s : s.cut(0.0, lost), p.stone, p.paint));
        }
        for (Shape b : other.bare) {
            this.bare.add(b.placed(m));
        }
        this.box = null;
        return this;
    }

    /** The blocks it lies in: least x, y, z, then most (whole numbers). */
    public int[] bounds() {
        double[] b = this.box();
        return new int[] {(int) Math.floor(b[0]) - 1, (int) Math.floor(b[1]) - 1, (int) Math.floor(b[2]) - 1, (int) Math.ceil(b[3]) + 1, (int) Math.ceil(b[4]) + 1,
            (int) Math.ceil(b[5]) + 1};
    }

    /** {@link #bounds} with the blocks set one by one: all that can be of it. */
    public int[] reach() {
        int[] b = this.bounds();
        for (long d : this.details.keySet()) {
            for (int i = 0; i < 3; i++) {
                b[i] = Math.min(b[i], at(d, i));
                b[i + 3] = Math.max(b[i + 3], at(d, i));
            }
        }
        return b;
    }

    private double[] box() {
        if (this.box == null) {
            double[] b = {1.0E9, 1.0E9, 1.0E9, -1.0E9, -1.0E9, -1.0E9};
            for (Part p : this.parts) {
                if (p.paint) {
                    continue;
                }
                for (int i = 0; i < 3; i++) {
                    b[i] = Math.min(b[i], p.shape.box[i]);
                    b[i + 3] = Math.max(b[i + 3], p.shape.box[i + 3]);
                }
            }
            if (b[0] > b[3]) {
                b = new double[6]; // nothing but blocks set one by one
            }
            this.box = b;
        }
        return this.box;
    }

    /** Which parts and which losses reach into the box (blocks): the parts' numbers in order, then the losses' as -1 - n. A cell in it need ask no other. */
    int[] near(double x0, double y0, double z0, double x1, double y1, double z1) {
        int[] out = new int[this.parts.size() + this.gone.size()];
        int n = 0;
        for (int i = 0; i < this.parts.size(); i++) {
            if (reaches(this.parts.get(i).shape.box, x0, y0, z0, x1, y1, z1)) {
                out[n++] = i;
            }
        }
        if (n > 0) {
            for (int i = 0; i < this.gone.size(); i++) {
                if (reaches(this.gone.get(i).box, x0, y0, z0, x1, y1, z1)) {
                    out[n++] = -1 - i;
                }
            }
        }
        return java.util.Arrays.copyOf(out, n);
    }

    private static boolean reaches(double[] b, double x0, double y0, double z0, double x1, double y1, double z1) {
        return b[0] < x1 + 1.5 && b[3] > x0 - 1.5 && b[1] < y1 + 1.5 && b[4] > y0 - 1.5 && b[2] < z1 + 1.5 && b[5] > z0 - 1.5;
    }

    /** Which part of {@code near} fills (x, y, z) (-1: none). */
    private int part(double x, double y, double z, int[] near) {
        double eaten = 0.0;
        boolean asked = this.wear <= 0.0;
        int found = -1;
        int painted = -1;
        for (int k = near.length - 1; k >= 0; k--) {
            if (near[k] < 0) {
                continue;
            }
            Part p = this.parts.get(near[k]);
            if (p.paint) {
                if (painted < 0 && p.shape.near(x, y, z, 0.1) && p.shape.at(x, y, z) <= 0.0) {
                    painted = near[k];
                }
                continue;
            }
            if (!p.shape.near(x, y, z, 0.6)) {
                continue;
            }
            double d = p.shape.at(x, y, z);
            if (d > 1.2 || !asked && d > this.wear) {
                continue;
            }
            if (!asked && d > -1.2 * this.wear) {
                eaten = this.wear * (0.78 * Grain.soft(this.seed, x / 5.5, y / 5.5, z / 5.5) + 0.22 * Grain.soft(this.seed + 1, x / 2.3, y / 2.3, z / 2.3) + 0.15);
                asked = true;
            }
            if (d + eaten <= 0.0) {
                found = near[k];
                break;
            }
        }
        if (found < 0) {
            return -1;
        }
        double rough = 9.0;
        for (int k = near.length - 1; k >= 0 && near[k] < 0; k--) {
            Shape g = this.gone.get(-1 - near[k]);
            if (g.near(x, y, z, 1.0)) {
                if (rough > 8.0) {
                    rough = 0.7 * Grain.soft(this.seed + 2, x / 2.6, y / 2.6, z / 2.6);
                }
                if (g.at(x, y, z) + rough < 0.0) {
                    return -1;
                }
            }
        }
        return Math.max(found, painted);
    }

    /** Every part and every loss, for a cell asked alone. */
    private int[] all() {
        double[] b = this.box();
        return this.near(b[0], b[1], b[2], b[3], b[4], b[5]);
    }

    /** The eighths (Chisel) of the cell (x, y, z) it fills, and in the bits over them the part that fills most (0: nothing there). */
    public int cell(int x, int y, int z) {
        return this.cell(x, y, z, this.all());
    }

    /** {@link #cell} from the parts {@link #near} it. */
    int cell(int x, int y, int z, int[] near) {
        double[] b = this.box();
        if (near.length == 0 || x + 1 < b[0] || x > b[3] || y + 1 < b[1] || y > b[4] || z + 1 < b[2] || z > b[5]) {
            return 0;
        }
        // deep inside one part and nothing painted or lost near: whole, and no more need be asked
        int whole = this.whole(x + 0.5, y + 0.5, z + 0.5, near);
        if (whole != -2) {
            return whole < 0 ? 0 : 255 | whole + 1 << 8;
        }
        int mask = 0;
        int of = -1;
        for (int i = 0; i < 8; i++) {
            int p = this.part(x + 0.25 + 0.5 * (i & 1), y + 0.25 + 0.5 * (i >> 2), z + 0.25 + 0.5 * (i >> 1 & 1), near);
            if (p >= 0) {
                mask |= 1 << i;
                of = Math.max(of, p);
            }
        }
        return mask == 0 ? 0 : mask | (of + 1) << 8;
    }

    /** The part all of the cell about (x, y, z) is made of; -1 when none comes near it; -2 when its eighths must be asked one by one. */
    private int whole(double x, double y, double z, int[] near) {
        boolean lost = false;
        for (int k = near.length - 1; k >= 0 && near[k] < 0 && !lost; k--) {
            lost = this.gone.get(-1 - near[k]).near(x, y, z, 1.5);
        }
        for (int k = near.length - 1; k >= 0; k--) {
            if (near[k] < 0) {
                continue;
            }
            Part p = this.parts.get(near[k]);
            if (!p.shape.near(x, y, z, 0.75)) {
                continue;
            }
            if (p.paint) {
                return -2;
            }
            double d = p.shape.at(x, y, z);
            if (d < -1.1 - 1.2 * this.wear) {
                return lost ? -2 : near[k];
            }
            if (d < 1.3) {
                return -2;
            }
        }
        return -1;
    }

    /** The block at (x, y, z), its state with it ({@link #NOTHING}: none of the sculpture's). */
    public String block(int x, int y, int z) {
        int[] near = this.all();
        return this.block(x, y, z, this.cell(x, y, z, near), near);
    }

    /** Whether a {@link #cell} comes out as a block at all. */
    public boolean filled(int cell) {
        return cell != 0 && (this.parts.get((cell >> 8) - 1).stone.worked() ? Chisel.kind(cell & 255) != Chisel.AIR : Integer.bitCount(cell & 255) >= 4);
    }

    /** The block of a cell known already ({@link #cell}). */
    String block(int x, int y, int z, int cell, int[] near) {
        if (cell == 0) {
            return NOTHING;
        }
        Stone stone = this.parts.get((cell >> 8) - 1).stone;
        int mask = cell & 255;
        int kind = stone.worked() ? Chisel.kind(mask) : Integer.bitCount(mask) >= 4 ? Chisel.FULL : Chisel.AIR;
        if (kind == Chisel.AIR) {
            return NOTHING;
        }
        // damp gathers low down, in soft patches, and where the stone lies open to the rain
        double low = Math.max(0.0, 1.0 - (y - this.box()[1]) / 16.0);
        double wet = Grain.soft(this.seed + 3, x / 6.0, y / 9.0, z / 6.0) * 0.5 + 0.5 + low * 0.25;
        boolean open = kind != Chisel.FULL || (this.part(x + 0.5, y + 1.25, z + 0.5, near) < 0);
        if (stone.overgrown() && kind == Chisel.FULL && this.part(x + 0.5, y + 1.25, z + 0.5, near) < 0 && this.part(x + 0.5, y + 2.5, z + 0.5, near) < 0) {
            return Stone.TURF;
        }
        double patch = 0.65 * (Grain.soft(this.seed + 4, x / 3.0, y / 3.0, z / 3.0) * 0.8 + 0.5) + 0.35 * Grain.at(this.seed + 5, x, y, z);
        return stone.block(kind, patch, !this.dries(y) && wet + (open ? 0.12 : 0.0) > 1.12 - 0.62 * this.damp);
    }
}
