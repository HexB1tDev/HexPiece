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
package com.hexhaki.piece.town;

import com.hexhaki.piece.ruin.Mesh;
import com.hexhaki.piece.vault.Show;

/**
 * How a town's quest board looks (pure): two posts on stone feet under a small roof, a wall of planks between them with the word over it in
 * gold, papers nailed to it, each a little askew, and a lantern. Everything is cut from the game's own blocks, a sixteenth of a block at a
 * time, the papers finer; client/vault/QuestBoardRenderer and the pictures of it draw exactly what is said here.
 */
public final class BoardArt {
    /** The papers: how wide and high each is (in {@link #FINE}s of a block), where its nail is on the planks (blocks from the middle, from the ground), how askew it hangs (degrees). */
    static final double[][] PAPERS = {
        {16, 21, -0.80, 2.07, 3.0}, {21, 15, 0.06, 2.11, -2.0}, {13, 17, 0.84, 2.08, 4.0}, {15, 17, -0.24, 1.40, -3.5}, {17, 19, 0.52, 1.45, 2.5},
        {11, 13, -1.02, 1.13, -5.0}, {11, 11, 1.02, 1.28, -6.0}, {13, 9, -0.62, 1.12, 5.0}};
    static final int FINE = 24;
    private static final String PAPER = "minecraft:smooth_sandstone";
    private static final String WHITE = "minecraft:calcite";
    private static final String INK = "minecraft:brown_terracotta";
    private static final String BLACK = "minecraft:black_terracotta";
    private static final String RED = "minecraft:red_concrete";

    /** The word over the board, five by seven. */
    private static final String[][] LETTERS = {
        {" ### ", "#   #", "#   #", "#   #", "# # #", "#  # ", " ## #"}, {"#   #", "#   #", "#   #", "#   #", "#   #", "#   #", " ### "},
        {"#####", "#    ", "#    ", "#### ", "#    ", "#    ", "#####"}, {" ####", "#    ", "#    ", " ### ", "    #", "    #", "#### "},
        {"#####", "  #  ", "  #  ", "  #  ", "  #  ", "  #  ", "  #  "}, {" ####", "#    ", "#    ", " ### ", "    #", "    #", "#### "}};

    private BoardArt() {
    }

    /** The board that looks {@code facing} (town/BoardSpot), from the middle of its foot; {@code age}: ticks, for the papers in the wind. */
    public static void draw(int facing, double age, Show.Out out) {
        double[] whole = turned(facing);
        out.mesh("board 0 0", whole, false);
        out.mesh("boardlamp 0 0", whole, true);
        for (int i = 0; i < PAPERS.length; i++) {
            double[] p = PAPERS[i];
            double gust = Math.max(0.0, Math.sin(age * 0.021 + i * 0.35)) * (0.5 + 0.5 * Math.sin(age * 0.16 + i * 1.7));
            double lift = Math.toRadians(1.2 + 7.0 * gust);
            double roll = Math.toRadians(p[4]);
            double cr = Math.cos(roll);
            double sr = Math.sin(roll);
            double cl = Math.cos(lift);
            double sl = Math.sin(lift);
            // it hangs from its nail: turned about it on the planks, its foot off them in the wind
            double[] hung = {cr, -sr * cl, -sr * sl, p[2], sr, cr * cl, cr * sl, p[3], 0, -sl, cl, i * 0.004};
            out.mesh("boardpaper " + i + " 0", Show.then(hung, whole), false);
        }
    }

    /** What looks south looks {@code facing}. */
    static double[] turned(int facing) {
        int c = BoardSpot.Z[facing];
        int s = BoardSpot.X[facing];
        return new double[] {c, 0, s, 0, 0, 1, 0, 0, -s, 0, c, 0};
    }

    /** The sculpture {@code word} {@code i} of it (vault/Show.mesh). */
    public static Mesh made(String word, int i) {
        return switch (word) {
            case "board" -> board();
            case "boardlamp" -> lamp();
            default -> paper(i);
        };
    }

    /** A block of small stones being cut. */
    private static final class Cut {
        final int x0;
        final int y0;
        final int z0;
        final int nx;
        final int ny;
        final int nz;
        final String[] at;

        Cut(int x0, int y0, int z0, int x1, int y1, int z1) {
            this.x0 = x0;
            this.y0 = y0;
            this.z0 = z0;
            this.nx = x1 - x0;
            this.ny = y1 - y0;
            this.nz = z1 - z0;
            this.at = new String[this.nx * this.ny * this.nz];
            java.util.Arrays.fill(this.at, "");
        }

        /** From (xa, ya, za) up to, not with, (xb, yb, zb). */
        Cut box(String stone, int xa, int ya, int za, int xb, int yb, int zb) {
            for (int y = ya; y < yb; y++) {
                for (int z = za; z < zb; z++) {
                    for (int x = xa; x < xb; x++) {
                        this.at[x - this.x0 + this.nx * (z - this.z0 + this.nz * (y - this.y0))] = stone;
                    }
                }
            }
            return this;
        }

        Mesh mesh(int per) {
            return Mesh.carved(this.at, this.x0, this.y0, this.z0, this.nx, this.ny, this.nz, 1.0F / per);
        }
    }

    private static Mesh board() {
        String log = "minecraft:dark_oak_log[axis=y]";
        String beam = "minecraft:stripped_dark_oak_log[axis=x]";
        Cut c = new Cut(-30, 0, -11, 31, 58, 12);
        for (int side = -1; side <= 1; side += 2) {
            int x = side < 0 ? -24 : 20;
            c.box("minecraft:cobblestone", x - 2, 0, -5, x + 6, 3, 4).box("minecraft:stone_bricks", x - 1, 3, -4, x + 5, 5, 3);
            c.box(log, x, 5, -3, x + 4, 50, 1);
            // a brace from each post out to the eaves
            for (int k = 0; k < 6; k++) {
                c.box(beam, x + 1, 42 + k, 1 + k, x + 3, 44 + k, 3 + k);
                c.box(beam, x + 1, 42 + k, -5 - k, x + 3, 44 + k, -3 - k);
            }
        }
        c.box("minecraft:spruce_planks", -20, 10, -2, 20, 38, 0);
        c.box(beam, -20, 8, -3, 20, 10, 1).box(beam, -20, 37, -3, 20, 39, 1);
        // the word over it
        c.box("minecraft:dark_oak_planks", -20, 39, -2, 20, 50, 0);
        c.box(beam, -20, 49, -3, 20, 51, 1);
        for (int k = 0; k < LETTERS.length; k++) {
            for (int row = 0; row < 7; row++) {
                for (int col = 0; col < 5; col++) {
                    if (LETTERS[k][row].charAt(col) == '#') {
                        int x = -18 + k * 6 + col;
                        int y = 47 - row;
                        c.box("minecraft:gold_block", x, y, 0, x + 1, y + 1, 1);
                    }
                }
            }
        }
        // the roof, shingle over shingle, a ridge along it
        for (int d = 0; d <= 9; d++) {
            int y = 56 - (d * 3 + 1) / 4;
            String shingle = d % 3 == 2 ? "minecraft:dark_prismarine" : "minecraft:oxidized_cut_copper";
            c.box(shingle, -29, y - 1, -1 + d, 29, y + 1, d + 1).box(shingle, -29, y - 1, -2 - d, 29, y + 1, -d);
            if (d < 9) {
                c.box("minecraft:dark_oak_planks", -26, 49, -1 + d, -20, Math.max(50, y - 1), d + 1).box("minecraft:dark_oak_planks", 20, 49, -1 + d, 26, Math.max(50, y - 1), d + 1);
                c.box("minecraft:dark_oak_planks", -26, 49, -2 - d, -20, Math.max(50, y - 1), -d).box("minecraft:dark_oak_planks", 20, 49, -2 - d, 26, Math.max(50, y - 1), -d);
            }
        }
        c.box("minecraft:stripped_dark_oak_log[axis=x]", -30, 56, -2, 30, 58, 1);
        // the bracket the lantern hangs from
        c.box("minecraft:black_concrete", 24, 39, -2, 30, 40, -1).box("minecraft:black_concrete", 27, 37, -2, 28, 39, -1);
        c.box("minecraft:black_concrete", 25, 36, -4, 30, 37, 1).box("minecraft:black_concrete", 25, 29, -4, 30, 30, 1);
        for (int k = 0; k < 4; k++) {
            int x = (k & 1) == 0 ? 25 : 29;
            int z = (k & 2) == 0 ? -4 : 0;
            c.box("minecraft:black_concrete", x, 30, z, x + 1, 36, z + 1);
        }
        // a tub of rolled charts at its foot
        for (int x = -4; x < 4; x++) {
            for (int z = -4; z < 4; z++) {
                double r = Math.hypot(x + 0.5, z + 0.5);
                if (r < 4.2) {
                    boolean rim = r > 3.0;
                    c.box(rim ? "minecraft:spruce_planks" : "minecraft:black_concrete", x - 21, 0, z + 7, x - 20, rim ? 8 : 6, z + 8);
                    if (rim) {
                        c.box("minecraft:gray_concrete", x - 21, 2, z + 7, x - 20, 3, z + 8).box("minecraft:gray_concrete", x - 21, 5, z + 7, x - 20, 6, z + 8);
                    }
                }
            }
        }
        int[][] rolls = {{-23, 5, 13}, {-20, 7, 11}, {-22, 8, 15}, {-19, 5, 14}};
        for (int[] r : rolls) {
            c.box("minecraft:birch_planks", r[0], 6, r[1], r[0] + 2, r[2], r[1] + 2).box(INK, r[0], r[2] - 1, r[1], r[0] + 1, r[2], r[1] + 1);
        }
        return c.mesh(16);
    }

    private static Mesh lamp() {
        return new Cut(25, 29, -6, 30, 37, 2).box("minecraft:glowstone", 26, 30, -3, 29, 35, 0).mesh(16);
    }

    /** A paper, its nail at its origin. */
    private static Mesh paper(int i) {
        int w = (int) PAPERS[i][0];
        int h = (int) PAPERS[i][1];
        int left = -w / 2;
        Cut c = new Cut(left, -h + 2, -1, left + w, 3, 4);
        String sheet = i == 1 || i == 4 ? PAPER : i % 2 == 0 ? PAPER : WHITE;
        c.box(sheet, left, -h + 2, 0, left + w, 2, 1);
        int top = 1;
        int foot = -h + 2;
        int right = left + w;
        switch (i) {
            case 0 -> { // a contract: its heading, a skull, its lines, a seal
                c.box(BLACK, left + 2, top - 2, 0, right - 2, top - 1, 1);
                skull(c, left + w / 2 - 3, top - 10);
                lines(c, left + 2, right - 2, top - 13, 3);
                c.box(RED, right - 5, foot + 1, 0, right - 1, foot + 4, 2);
            }
            case 1 -> { // a chart: a coast, a course over the water, the place marked
                c.box("minecraft:prismarine_bricks", left + 1, foot + 1, 0, right - 1, top, 1);
                c.box("minecraft:moss_block", left + 1, foot + 1, 0, left + 6, foot + 6, 1).box("minecraft:moss_block", left + 1, foot + 6, 0, left + 4, foot + 8, 1);
                c.box("minecraft:moss_block", right - 8, top - 6, 0, right - 2, top - 2, 1).box("minecraft:yellow_terracotta", right - 7, top - 7, 0, right - 3, top - 6, 1);
                for (int k = 0; k < 4; k++) {
                    c.box(BLACK, left + 7 + k * 2, foot + 5 + (k + 1) / 2, 0, left + 8 + k * 2, foot + 6 + (k + 1) / 2, 1);
                }
                cross(c, right - 7, top - 5);
            }
            case 2 -> {
                anchor(c, left + w / 2, top - 8);
                lines(c, left + 2, right - 2, top - 10, 2);
            }
            case 3 -> {
                blades(c, left + w / 2, top - 8);
                lines(c, left + 2, right - 2, top - 10, 2);
            }
            case 4 -> { // wanted: a face in its frame, the sum under it
                c.box(BLACK, left + 2, top - 2, 0, right - 2, top - 1, 1);
                c.box(INK, left + 3, top - 11, 0, right - 3, top - 3, 1).box("minecraft:white_terracotta", left + 6, top - 8, 0, right - 6, top - 4, 1);
                c.box("minecraft:red_terracotta", left + 5, top - 11, 0, right - 5, top - 9, 1).box(BLACK, left + 5, top - 5, 0, right - 5, top - 3, 1);
                c.box(BLACK, left + 3, foot + 2, 0, right - 3, foot + 4, 1);
            }
            default -> lines(c, left + 2, right - 2, top - 3, Math.max(1, (h - 5) / 2));
        }
        // the foot of it curls off the planks
        for (int x = left; x < right; x++) {
            c.box(c.at[x - c.x0 + c.nx * (1 + c.nz * 0)], x, foot, 1, x + 1, foot + 1, 2);
        }
        c.box("minecraft:gold_block", -1, 0, 1, 1, 2, 3);
        return c.mesh(FINE);
    }

    private static void lines(Cut c, int left, int right, int top, int n) {
        for (int k = 0; k < n; k++) {
            c.box(INK, left, top - k * 2, 0, right - (k * 5 + 3) % 4, top - k * 2 + 1, 1);
        }
    }

    private static void rows(Cut c, String stone, int x, int y, String... rows) {
        for (int r = 0; r < rows.length; r++) {
            for (int k = 0; k < rows[r].length(); k++) {
                if (rows[r].charAt(k) == '#') {
                    c.box(stone, x + k, y - r, 0, x + k + 1, y - r + 1, 1);
                }
            }
        }
    }

    private static void skull(Cut c, int x, int y) {
        rows(c, BLACK, x, y + 6, " ##### ", "#######", "#  #  #", "#  #  #", "### ###", " ##### ", " # # # ");
    }

    private static void cross(Cut c, int x, int y) {
        rows(c, RED, x, y + 2, "# #", " # ", "# #");
    }

    private static void anchor(Cut c, int x, int y) {
        rows(c, BLACK, x - 3, y + 7, "   #   ", "  # #  ", "   #   ", " ##### ", "   #   ", "#  #  #", "## # ##", " ##### ");
    }

    private static void blades(Cut c, int x, int y) {
        rows(c, BLACK, x - 3, y + 7, "#     #", " #   # ", "  # #  ", "   #   ", "# # # #", " #   # ", "# # # #", "#     #");
    }
}
