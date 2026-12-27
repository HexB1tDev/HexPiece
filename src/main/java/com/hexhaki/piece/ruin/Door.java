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

import java.util.Arrays;

/**
 * The round door of a vault, seven blocks across, carved a sixteenth of a block at a time out of the game's own stones, their textures running
 * on over it as they do over a wall. Three rings that turn by themselves: in the middle the sign of what the vault is of, round it the ring with
 * the three hollows for the relics, outermost twelve signs of the first people. All of it lies in front of the stone it is set before.
 */
public final class Door {
    /** Small blocks to a block. */
    private static final int N = 16;
    /** Where one ring ends and the next begins (blocks), and how wide the seam between them is. */
    public static final double INNER = 1.0;
    public static final double OUTER = 2.38;
    public static final double EDGE = 3.64;
    private static final double SEAM = 0.05;
    /** How far from the middle the hollows lie, and how wide each is (blocks). */
    public static final double HOLLOW = 1.69;
    private static final double PIT = 0.5;
    private static final double BEZEL = 0.615;
    /** How far out of the stone behind it each thing stands, in small blocks: the dark behind the seams, sunk ground, the face, what is raised, the rims. */
    private static final int BACK = 1;
    private static final int SUNK = 4;
    private static final int FACE = 7;
    private static final int HIGH = 8;
    private static final int RIM = 9;
    /** Where the middle of a relic lies in its hollow (blocks out of the stone behind). */
    public static final double LIES = 5.0 / N;
    /** The outermost it reaches, for the light in its seams. */
    public static final double FRONT = (double) RIM / N;

    /** What a vault's door is made of: its stones by turns, the ground of its panels, its metal, its signs, the sign in its middle. */
    private record Look(String[] body, String ground, String rim, String sign, String heart) {
    }

    private static final Look[] LOOKS = {
        new Look(new String[] {"smooth_sandstone", "cut_sandstone"}, "brown_terracotta", "gold_block", "gold_block", "gold_block"),
        new Look(new String[] {"polished_deepslate", "deepslate_bricks"}, "red_nether_bricks", "gold_block", "gold_block", "gold_block"),
        new Look(new String[] {"smooth_quartz", "calcite"}, "dark_prismarine", "waxed_oxidized_cut_copper", "smooth_quartz", "smooth_quartz")};
    private static final String NIGHT = "polished_blackstone";

    private Door() {
    }

    /** Where hollow {@code k} lies: across and up from the middle (blocks). */
    public static double[] hollow(int k) {
        double a = Math.PI * 2 * k / 3;
        return new double[] {Math.sin(a) * HOLLOW, Math.cos(a) * HOLLOW};
    }

    /** What stands at one place of it: how far out, and of what stone. */
    private static final class Spot {
        int high;
        String stone;

        void is(int high, String stone) {
            this.high = high;
            this.stone = stone;
        }
    }

    /** Ring {@code i} (0 the middle, 1 with the hollows, 2 the outer) as a skin measured in blocks, its middle on the origin, the stone behind it at z 0, its face to the south. */
    public static Mesh ring(int i, int look) {
        Look l = LOOKS[look];
        int half = (int) Math.ceil((i == 0 ? INNER : i == 1 ? OUTER : EDGE) * N);
        int n = half * 2;
        int nz = RIM;
        String[] at = new String[n * n * nz];
        Arrays.fill(at, "");
        Spot s = new Spot();
        for (int gy = 0; gy < n; gy++) {
            for (int gx = 0; gx < n; gx++) {
                double x = (gx - half + 0.5) / N;
                double y = (gy - half + 0.5) / N;
                double r = Math.hypot(x, y);
                double a = Math.atan2(x, y);
                s.high = Integer.MIN_VALUE;
                if (i == 0) {
                    middle(s, l, look, x, y, r);
                } else if (i == 1) {
                    hollows(s, l, x, y, r, a);
                } else {
                    outer(s, l, r, a);
                }
                for (int z = 0; z < s.high; z++) {
                    at[gx + n * (z + nz * gy)] = "minecraft:" + s.stone;
                }
            }
        }
        return Mesh.carved(at, -half, -half, 0, n, n, nz, 1.0F / N);
    }

    private static void middle(Spot s, Look l, int look, double x, double y, double r) {
        if (r >= INNER - SEAM) {
            return;
        }
        if (r >= 0.83) {
            s.is(r >= 0.86 ? RIM : HIGH, l.rim);
            return;
        }
        s.is(SUNK, l.ground);
        int sign = look == 0 ? sun(x, y, r) : look == 1 ? eye(x, y) : maelstrom(x, y, r);
        if (sign == 2) {
            s.is(HIGH, l.heart);
        } else if (sign == 1) {
            s.is(FACE - 1, NIGHT);
        }
    }

    /** The laughing sun: 2 its gold, 1 what is cut into it, 0 the ground. */
    private static int sun(double x, double y, double r) {
        if (r < 0.47) {
            double ex = Math.abs(x) - 0.19;
            double lid = Math.hypot(ex, (y - 0.05) * 1.1);
            boolean eye = y > 0.06 && lid > 0.085 && lid < 0.16;
            boolean mouth = y < -0.07 && Math.hypot(x, y + 0.07) < 0.27;
            return eye || mouth ? 1 : 2;
        }
        double a = Math.atan2(x, y);
        double step = Math.PI * 2 / 16;
        int k = (int) Math.round(a / step);
        double far = (k & 1) == 0 ? 0.79 : 0.67;
        double wide = (k & 1) == 0 ? 0.088 : 0.062;
        double off = Math.abs(a - k * step) * r;
        return r > 0.56 && r < far && off < wide * (far - r) / (far - 0.56) + 0.012 ? 2 : 0;
    }

    /** A dragon's eye, slit from top to bottom under its scaled lids. */
    private static int eye(double x, double y) {
        double lids = Math.max(Math.hypot(x, y + 0.46), Math.hypot(x, y - 0.46));
        if (lids < 0.76) {
            double r = Math.hypot(x, y);
            if (Math.abs(x) < 0.085 * (1.0 - Math.abs(y) / 0.34)) {
                return 1;
            }
            return r < 0.27 ? 2 : r < 0.33 ? 1 : lids < 0.70 ? 0 : 2;
        }
        // the scales of its lids, a row over and a row under
        double up = Math.abs(y);
        double ring = Math.hypot(x, up + 0.46);
        if (ring > 0.83 && ring < 1.02 && Math.hypot(x, y) < 0.77) {
            double along = Math.atan2(x, up + 0.46) / 0.2;
            double t = Math.abs(along - Math.round(along));
            return ring < 1.02 - t * t * 0.7 && t < 0.42 ? 2 : 0;
        }
        return 0;
    }

    /** The whirlpool: three arms of water winding in. */
    private static int maelstrom(double x, double y, double r) {
        if (r < 0.09) {
            return 2;
        }
        if (r > 0.76) {
            return 0;
        }
        double turn = Math.atan2(x, y) / (Math.PI * 2) * 3 + 2.05 * Math.log(r / 0.09);
        double at = turn - Math.floor(turn);
        return at < 0.30 + 0.24 * r ? 2 : 0;
    }

    private static void hollows(Spot s, Look l, double x, double y, double r, double a) {
        if (r < INNER || r >= OUTER - SEAM) {
            return;
        }
        for (int k = 0; k < 3; k++) {
            double[] h = hollow(k);
            double d = Math.hypot(x - h[0], y - h[1]);
            if (d < PIT) {
                s.is(BACK, NIGHT);
                return;
            }
            if (d < BEZEL) {
                // four claws hold what lies in it
                double claw = Math.atan2(x - h[0], y - h[1]) - Math.PI * 2 * k / 3 + Math.PI / 4;
                boolean held = Math.abs(claw - Math.round(claw / (Math.PI / 2)) * (Math.PI / 2)) * d < 0.11;
                s.is(held ? RIM : HIGH, l.rim);
                return;
            }
            if (d < BEZEL + 0.065) {
                s.is(FACE - 2, l.body[0]);
                return;
            }
        }
        if (r < INNER + 0.10 || r >= OUTER - SEAM - 0.10) {
            s.is(HIGH, l.rim);
            return;
        }
        // between two hollows: a panel of dark ground with the vault's sign in it
        double third = Math.PI * 2 / 3;
        double b = a - Math.PI / 3 - Math.round((a - Math.PI / 3) / third) * third;
        double t = b * r;
        double c = r - (INNER + OUTER - SEAM) / 2;
        double wide = 0.86 + 0.42 * c;
        double in = Math.min(wide - Math.abs(t), 0.42 - Math.abs(c));
        if (in > 0.0) {
            if (in < 0.065) {
                s.is(HIGH, l.rim);
                return;
            }
            s.is(SUNK, l.ground);
            return;
        }
        s.is(FACE, l.body[0]);
        if (Math.abs(Math.abs(t) - wide - 0.02) < 0.02 && Math.abs(c) < 0.42) {
            s.high = FACE - 1;
        }
    }

    private static void outer(Spot s, Look l, double r, double a) {
        if (r >= EDGE) {
            return;
        }
        if (r < OUTER) {
            // the dark behind the seams and behind the inner rings
            s.is(BACK, NIGHT);
            return;
        }
        double twelfth = Math.PI * 2 / 12;
        int k = (int) Math.round(a / twelfth);
        double t = (a - k * twelfth) * r;
        if (r >= EDGE - 0.16) {
            // its rim, notched where two stones meet
            double side = (Math.abs(a - k * twelfth) - twelfth / 2) * r;
            s.is(Math.abs(side) < 0.05 ? FACE : RIM, l.rim);
            return;
        }
        if (r < OUTER + 0.10) {
            s.is(HIGH, l.rim);
            return;
        }
        double c = r - (OUTER + 0.10 + EDGE - 0.16) / 2;
        double wide = 0.545 + 0.17 * c;
        double in = Math.min(wide - Math.abs(t), 0.40 - Math.abs(c));
        if (in > 0.03) {
            s.is(SUNK, l.ground);
            return;
        }
        // the stones between the panels, by turns, a groove down where two meet and a stud on it
        double gap = (twelfth / 2 - Math.abs(a - k * twelfth)) * r;
        if (Math.hypot(gap, c) < 0.095) {
            s.is(HIGH, l.rim);
            return;
        }
        s.is(gap < 0.032 ? FACE - 1 : FACE, l.body[Math.floorMod(k, 2)]);
    }

    // ------------------------------------------------------------------------------------------------------------- the signs
    /** How many signs the outer ring bears; those after them are the vaults' own, one to a look, in the middle ring's three panels. */
    public static final int SIGNS = 12;
    /** How far from the middle the outer ring's signs and the middle ring's stand (blocks), and how far out of the stone behind. */
    public static final double SIGNED = (OUTER + 0.10 + EDGE - 0.16) / 2;
    public static final double OWN = (INNER + OUTER - SEAM) / 2;
    public static final double RAISED = (double) SUNK / N;

    private static final String[] DRAWN = {
        // the sun, the stair, the sea, the mountain
        "....#..../.#.....#./...###.../..#####../#.#####.#/..#####../...###.../.#.....#./....#....",
        ".........###/.........###/......######/......###.../...######.../...###....../######....../###........./###.........",
        "..###....###./.##.##..##.##/##...####...#/............./..###....###./.##.##..##.##/##...####...#",
        "......#....../.....###...../....##.##..../...##...##.#./..##.....###./.##.......##./##.........##/#############",
        // the moon, the ship, the eye, the gate
        "...####../.###...../.##....../##......./##......./##......#/.##....##/.#######./...####..",
        "......#....../......##...../......####.../......#####../......######./......#....../#############/.###########./..#########..",
        "....#####..../..###...###../.##..###..##./##..#####..##/.##..###..##./..###...###../....#####....",
        "#############/.###########./..##.....##../.###########./..##.....##../..##.....##../..##.....##../..##.....##../.###.....###.",
        // the crown, the lightning, the anchor, the bird
        "#.....#.....#/##...###...##/###.#####.###/#############/#############/............./#############",
        ".....#####/....#####./...#####../..########/.....####./....###.../...###..../..##....../.#........",
        ".....###...../.....#.#...../.....###...../...#######.../......#....../#.....#.....#/##....#....##/.###..#..###./...#######...",
        "##.........##/.###.....###./..####.####../...#######.../.....###...../....#####..../...##.#.##.../..##..#..##../......#......",
        // the vaults' own: the sun over the sea, a claw's cuts, a trident between the waves
        "..........#........../....#.....#.....#..../.....#.........#...../........#####......../.#....#########....#./..#..###########..#../.....###########...../....#############..../...................../..###.#####.#####.##./......###...###......",
        "......#....#....#..../.....##...##...##..#./....###..###..###.##./....##...##...##..##./...###..###..###.###./...##...##...##..##../..###..###..###.###../..##...##...##..##.../.###..###..###..##.../.##...##...##...#..../.#....#....#.........",
        ".....#.....#.....#...../.....##...###...##...../.....##....#....##...../.....##....#....##...../......##...#...##....../.......#########......./..##.......#.......##../.####......#......####./##..##....###....##..##/...........#.........../...........#..........."};

    /** How wide and high sign {@code k} is (blocks). */
    public static double[] size(int k) {
        String[] rows = DRAWN[k].split("/");
        return new double[] {(double) rows[0].length() / N, (double) rows.length / N};
    }

    /** Sign {@code k} of a door of {@code look}, upright, its lower left corner on the origin: set in its panel and turned as a whole, it is as clear there as here. */
    public static Mesh sign(int k, int look) {
        String[] rows = DRAWN[k].split("/");
        int nx = rows[0].length();
        int ny = rows.length;
        int nz = FACE - SUNK;
        String[] at = new String[nx * ny * nz];
        Arrays.fill(at, "");
        for (int y = 0; y < ny; y++) {
            for (int x = 0; x < nx; x++) {
                for (int z = 0; z < nz && rows[ny - 1 - y].charAt(x) == '#'; z++) {
                    at[x + nx * (z + nz * y)] = "minecraft:" + LOOKS[look].sign;
                }
            }
        }
        return Mesh.carved(at, 0, 0, 0, nx, ny, nz, 1.0F / N);
    }
}
