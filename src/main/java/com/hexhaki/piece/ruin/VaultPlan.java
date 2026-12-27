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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * How a vault of the old world lies (pure): a sealed door in the hillside, a hall behind it, and a round shaft that goes down past three
 * floors, each of them an eye of stone that is shut. Daylight falls down the shaft onto the first eye. Beside each eye is a chamber with a
 * trial; done, its crystal sends its own light to the eye, the eye opens, and the light falls to the next. Under the third is the hall
 * where the vault's guardian sits in the dark, and behind that what was hidden. All in the vault's own place: x to the east, z to the
 * south, the door at the origin, the ground's top block on y -1. What builds it (Vaults) and what makes it work both ask here.
 */
public final class VaultPlan {
    /** The shaft's middle, the eyes' radius, the shaft's and that of what stands round it. */
    public static final int CZ = -27;
    public static final double EYE = 8.5;
    public static final double RING = 12.5;
    public static final double WALL = 14.8;
    /** The three eyes' floors (what one stands on is the block under it), the guardian's, and the hall's half breadth. */
    public static final int[] LEVEL = {-14, -27, -40};
    public static final int HALL = -58;
    public static final int HALF = 18;
    /** A chamber is this far from the shaft's middle to its door, and so wide each way, so deep, so high. */
    public static final int DOOR = 18;
    public static final int ROOM = 8;
    public static final int DEEP = 17;
    public static final int HIGH = 8;
    /** The height over a chamber's floor at which its light runs to the eye. */
    public static final int RAY = 4;
    /** The way each chamber lies from the shaft, by quarters as Mason turns: east, north, west; and the angle its landing is at along the stair. */
    static final int[] QUARTER = {1, 0, 3};
    static final double[] AT = {270.0, 540.0, 810.0};
    /** How thick an eye is. */
    static final int THICK = 2;
    /** Half a landing (degrees), and how far the floor over a stair is open for whoever goes down it. */
    static final double LANDING = 25.0;
    static final double WELL = 86.0;

    /** What a chamber asks of those who come. */
    public enum Trial {
        /** Statues turned to look where the words on the table say. */
        KINGS("The Chamber of Kings", "Read the stone in the middle. Turn each king by hand."),
        /** A melody played on bells, to be played back. */
        BELLS("The Chamber of Bells", "Strike the drum and listen. Play it back on the bells."),
        /** A path over a floor that lets go, shown once. */
        STONES("The Chamber of Steps", "Watch which stones light up. Set foot on no others."),
        /** Nine fires, each of which lights and quenches its neighbours. */
        FIRES("The Chamber of Fires", "A touch wakes or quenches a fire and those beside it. Light all nine."),
        /** A ray of light led by mirrors to its crystal. */
        MIRRORS("The Chamber of Mirrors", "Turn the mirrors. Lead the light to the far wall.");

        public final String label;
        /** What is to be done there, in few words. */
        public final String task;

        Trial(String label, String task) {
            this.label = label;
            this.task = task;
        }
    }

    public final long seed;
    /** The three chambers' trials, from the highest down. */
    public final Trial[] trials = new Trial[3];

    public VaultPlan(long seed) {
        this.seed = seed;
        List<Trial> all = new ArrayList<>(Arrays.asList(Trial.values()));
        Collections.shuffle(all, new Random(seed * 0x5DEECE66DL + 77L));
        for (int i = 0; i < 3; i++) {
            this.trials[i] = all.get(i);
        }
    }

    // ------------------------------------------------------------------------------------------------------------- places
    /** Where (x, y, z) of chamber {@code i}'s own place lies: its door on z 0, its far wall on z -{@link #DEEP}. */
    public static int[] of(int i, int x, int y, int z) {
        int t = QUARTER[i];
        int wx = OldWorld.turnX(t, x, z);
        int wz = OldWorld.turnZ(t, x, z);
        return new int[] {wx + OldWorld.turnX(t, 0, -DOOR), LEVEL[i] + y, wz + CZ + OldWorld.turnZ(t, 0, -DOOR)};
    }

    /** How the chamber of eye {@code i} is turned (quarters, as {@link OldWorld#turnX} counts them). */
    public static int quarter(int i) {
        return QUARTER[i];
    }

    /** The middle of eye {@code i}, on its floor. */
    public static int[] eye(int i) {
        return new int[] {0, LEVEL[i], CZ};
    }

    /** How far (x, z) is from the shaft's middle line. */
    public static double away(double x, double z) {
        return Math.hypot(x, z - CZ);
    }

    /** The angle of (x, z) about the shaft: 0 to the south, 90 to the west, up to 360. */
    static double angle(double x, double z) {
        double a = Math.toDegrees(Math.atan2(-x, z - CZ));
        return a < 0 ? a + 360.0 : a;
    }

    /** The stair's height (blocks, in halves) at the angle {@code c} counted on from the door, or NaN where it does not run. */
    static double stair(double c) {
        double from = -LANDING - 14;
        double y = 0.0;
        if (c < from) {
            return Double.NaN;
        }
        double at = LANDING + 4;
        for (int i = 0; i < 3; i++) {
            double to = AT[i] - LANDING;
            if (c <= at) {
                return y;
            }
            if (c < to) {
                return Math.round((y + (LEVEL[i] - y) * (c - at) / (to - at)) * 2.0) / 2.0;
            }
            y = LEVEL[i];
            at = AT[i] + LANDING;
        }
        return c <= at ? y : Double.NaN;
    }

    /** Whether the floor of eye {@code i} is open over the stair that goes on down from it at (x, z), once the eye is. */
    static boolean well(int i, double x, double z) {
        double r = away(x, z);
        if (i > 1 || r < EYE || r >= RING) {
            return false;
        }
        double a = angle(x, z) - (AT[i] + LANDING) % 360.0;
        a = a < 0 ? a + 360.0 : a;
        return a > 0.0 && a < WELL;
    }

    /** How often the stair has gone round where it goes on down from eye {@code i} at (x, z). */
    private static int turns(int i, double x, double z) {
        double from = AT[i] + LANDING;
        double a = angle(x, z);
        int n = 0;
        while (a + 360.0 * n < from - 1.0E-6) {
            n++;
        }
        return n;
    }

    /**
     * What goes when eye {@code i} opens, one ring after another from its middle outwards, then the floor over the stair: blocks of its own
     * floor ({x, y, z}).
     */
    public static List<List<int[]>> opening(int i) {
        List<List<int[]>> out = new ArrayList<>();
        for (int k = 0; k <= 9; k++) {
            out.add(new ArrayList<>());
        }
        for (int x = -13; x <= 13; x++) {
            for (int dz = -13; dz <= 13; dz++) {
                double r = Math.hypot(x, dz);
                double h = well(i, x, CZ + dz) ? stair(angle(x, CZ + dz) + 360.0 * turns(i, x, CZ + dz)) : Double.NaN;
                for (int y = LEVEL[i] - 1; y >= LEVEL[i] - THICK; y--) {
                    if (r < EYE - 1.0) {
                        out.get(Math.min(8, (int) Math.round(r))).add(new int[] {x, y, CZ + dz});
                    } else if (h <= y) {
                        out.get(9).add(new int[] {x, y, CZ + dz});
                    }
                }
            }
        }
        out.removeIf(List::isEmpty);
        return out;
    }

    /** The least level of anything of a vault's. */
    public static final int BOTTOM = HALL - 5;

    /** The sealed door's own half breadth: a round stone, its middle this high. */
    public static final double SEAL = 3.7;
    public static final int SEAL_Y = 3;

    /** The blocks that stand in the sealed doorway while it is shut. */
    public static List<int[]> seal() {
        List<int[]> out = new ArrayList<>();
        for (int x = -3; x <= 3; x++) {
            for (int y = 0; y <= 6; y++) {
                if (Math.hypot(x, y - SEAL_Y) < SEAL) {
                    out.add(new int[] {x, y, -1});
                    out.add(new int[] {x, y, -2});
                }
            }
        }
        return out;
    }

    /** The blocks of the door between the lowest eye and the stair to the guardian, from the top row down. */
    public static List<List<int[]>> gate() {
        List<List<int[]>> out = new ArrayList<>();
        for (int y = 3; y >= 0; y--) {
            List<int[]> row = new ArrayList<>();
            for (int x = -1; x <= 1; x++) {
                row.add(new int[] {x, LEVEL[2] + y, CZ - 14});
            }
            out.add(row);
        }
        return out;
    }

    /** The blocks of the door between the guardian's hall and what he guards, from the top row down. */
    public static List<List<int[]>> hoard() {
        List<List<int[]>> out = new ArrayList<>();
        for (int y = 4; y >= 0; y--) {
            List<int[]> row = new ArrayList<>();
            for (int x = -2; x <= 2; x++) {
                row.add(new int[] {x, HALL + y, CZ + HALF + 2});
            }
            out.add(row);
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------------------- who may be where
    /** Where a place lies: outside, behind the door (0), then what eye after eye shuts off (1, 2), the way to the guardian and his hall (3), what he guards (4). */
    public static final int OUTSIDE = -1;

    /** Which part of the vault (x, y, z) lies in, {@link #OUTSIDE} for none: rooms and the walls about them. */
    public static int part(double x, double y, double z) {
        double r = away(x, z);
        if (y >= HALL - 3 && y < LEVEL[2] - THICK && z > CZ + HALF + 1.0 && z < CZ + HALF + 22 && Math.abs(x) < 12) {
            return 4;
        }
        if (y >= LEVEL[2] - 9 && y < LEVEL[2] - 0.5 && Math.abs(turnBackX(2, x, z - CZ)) <= ROOM + 1 && turnBackZ(2, x, z - CZ) < -DOOR - 2 && turnBackZ(2, x, z - CZ) >= -DOOR - DEEP - 4) {
            return 2; // the pit of the lowest chamber, beside the top of the hall
        }
        if (y >= HALL - 3 && y < LEVEL[2] - 0.5 && Math.max(Math.abs(x), Math.abs(z - CZ)) <= HALF + 3 || y >= HALL - 3 && y < LEVEL[2] + 7 && z < CZ - 13.5 && z > CZ - 31 && x > -4 && x < 17) {
            return 3;
        }
        for (int i = 0; i < 3; i++) {
            int dx = turnBackX(i, x, z - CZ);
            int dz = turnBackZ(i, x, z - CZ);
            if (Math.abs(dx) <= ROOM + 3 && dz < -WALL + 1 && dz >= -DOOR - DEEP - 4 && y >= LEVEL[i] - 9 && y < LEVEL[i] + HIGH + 3) {
                return i;
            }
        }
        if (r < (y < 0 ? WALL + 1.5 : VaultHalls.room((int) Math.floor(y)) + 0.8) && y < 22) {
            return y >= LEVEL[0] - 0.6 ? 0 : y >= LEVEL[1] - 0.6 ? 1 : 2;
        }
        return Math.abs(x) <= 6.5 && y >= -2 && y < 8 && z < -2.5 && z > CZ ? 0 : OUTSIDE;
    }

    private static int turnBackX(int i, double x, double z) {
        return (int) Math.round(QUARTER[i] == 1 ? z : QUARTER[i] == 3 ? -z : x);
    }

    private static int turnBackZ(int i, double x, double z) {
        return (int) Math.round(QUARTER[i] == 1 ? -x : QUARTER[i] == 3 ? x : z);
    }

    /** Whether the stone at (x, y, z) is the vault's, and holds against every hand. */
    public static boolean holds(int x, int y, int z) {
        return part(x, y, z) != OUTSIDE || part(x, y + 2, z) != OUTSIDE || Math.abs(x) <= 6 && y >= -2 && y <= 9 && z >= CZ && z <= 3;
    }

    /** How deep whoever comes may go at a stage of it (vault/VaultState): the greatest part that is open to them. */
    public static int open(int stage) {
        return stage <= 0 ? OUTSIDE : stage >= 5 ? 4 : stage - 1;
    }

    /** Where whoever is deeper than they may be is set back to, at a stage of the vault. */
    public static double[] back(int stage) {
        int i = open(stage);
        return i < 0 ? new double[] {0.5, 0.0, 6.5} : i == 4 ? new double[] {0.5, HALL, CZ + 10.5} : i == 3 ? new double[] {0.5, HALL, CZ - HALF - 2.5} : new double[] {0.5 + turnedLanding(i)[0], LEVEL[i], CZ + 0.5 + turnedLanding(i)[1]};
    }

    /** Before the door of the chamber of eye {@code i}, on the landing. */
    private static double[] turnedLanding(int i) {
        return new double[] {OldWorld.turnX(QUARTER[i], 0, -10), OldWorld.turnZ(QUARTER[i], 0, -10)};
    }
}
