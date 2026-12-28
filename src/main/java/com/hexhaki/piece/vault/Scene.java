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
package com.hexhaki.piece.vault;

import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.VaultPlan;
import com.hexhaki.piece.ruin.VaultPlan.Trial;
import com.hexhaki.piece.ruin.Vaults;
import java.util.ArrayList;
import java.util.List;

/**
 * What is to be seen in a vault as it stands (pure): every moving thing with its place, and every block that is no longer, or not yet, as
 * the vault was built. The server (server/VaultServer) sets the world to it, whatever moment it was last closed at.
 */
public final class Scene {
    /** One moving thing: its name, what it is (vault/Show), how it is turned in the world, its place in the vault's own, a ray's points from there. */
    public record Thing(String name, Show.Kind kind, int which, int quarters, int state, double[] at, List<double[]> points) {
        Thing(String name, Show.Kind kind, int which, int quarters, int state, double[] at) {
            this(name, kind, which, quarters, state, at, List.of());
        }
    }

    /** One block in the vault's own place; {@code state} "" for none; how it is turned there. */
    public record Block(int x, int y, int z, String state, int turn) {
    }

    /** The height the daylight comes in at. */
    static final double TOP = 20.0;

    private Scene() {
    }

    /** Where (x, y, z) of chamber {@code i} lies, whole blocks or not. */
    public static double[] room(int i, double x, double y, double z) {
        double[] a = turn(VaultPlan.quarter(i), x, z - VaultPlan.DOOR);
        return new double[] {a[0], VaultPlan.LEVEL[i] + y, a[1] + VaultPlan.CZ};
    }

    /** Where those who came along stand in a chamber while its trial is on ({x, z}), and at the foot of the stair while the guardian fights. */
    private static final double[][] DOOR = {{-2, -2}, {2, -2}, {-4, -2}, {4, -2}, {-6, -2}, {6, -2}};
    private static final double[][] STAIR = {{-1, -3}, {1, -3}, {0, -5}, {-1, -7}, {1, -7}, {0, -9}};

    /** Where the {@code k}-th of them stands, by the vault's own place: in chamber {@code part} (0 to 2), or out of the guardian's hall (3). */
    public static double[] waits(int part, int k) {
        double[] at = part < 3 ? DOOR[Math.floorMod(k, DOOR.length)] : STAIR[Math.floorMod(k, STAIR.length)];
        return part < 3 ? room(part, at[0], 0.0, at[1]) : new double[] {at[0], VaultPlan.HALL, VaultPlan.CZ - VaultPlan.HALF + at[1]};
    }

    /** Where (x, y, z) of the vault lies in chamber {@code i}'s own place. */
    public static double[] inRoom(int i, double x, double y, double z) {
        double[] a = turn(4 - VaultPlan.quarter(i) & 3, x, z - VaultPlan.CZ);
        return new double[] {a[0], y - VaultPlan.LEVEL[i], a[1] + VaultPlan.DOOR};
    }

    /** (x, z) turned by quarters, as ruin/OldWorld turns whole blocks. */
    public static double[] turn(int turn, double x, double z) {
        return turn == 0 ? new double[] {x, z} : turn == 1 ? new double[] {-z, x} : turn == 2 ? new double[] {-x, -z} : new double[] {z, -x};
    }

    // ------------------------------------------------------------------------------------------------------------- the things
    /** All of them, in a vault turned {@code turn} in the world; {@code struck}: how often each bell has been. */
    public static List<Thing> things(VaultState s, int turn, int[] struck) {
        List<Thing> out = new ArrayList<>();
        if (s.stage == VaultState.SEALED) {
            out.add(new Thing("seal", Show.Kind.SEAL, Show.asks(s.seed), turn, s.relics, new double[] {0, VaultPlan.SEAL_Y + 0.5, -0.5}));
            return out;
        }
        for (int i = 0; i < 4 && i < s.stage; i++) {
            double from = i == 0 ? TOP : VaultPlan.LEVEL[i - 1];
            double to = i == 3 ? VaultPlan.HALL + 1 : VaultPlan.LEVEL[i];
            out.add(new Thing("day " + i, Show.Kind.RAY, 2, turn, 0, new double[] {0, from, VaultPlan.CZ}, List.of(new double[] {0, 0, 0}, new double[] {0, to - from, 0})));
        }
        for (int i = 0; i < 3 && i < s.stage; i++) {
            chamber(out, s, i, turn + VaultPlan.quarter(i) & 3, struck);
        }
        if (s.stage == VaultState.OPEN) {
            out.add(new Thing("crown", Show.Kind.CROWN, 0, turn, 0, new double[] {0, VaultPlan.HALL + 2, VaultPlan.CZ + VaultPlan.HALF + 12}));
        }
        return out;
    }

    /**
     * Whether {@code name} is of the light down the middle of the vault and out of its crystals: it goes out once the last trial is over, before
     * the last eye opens; after the guardian has fallen it stands in the hall alone, the way out.
     */
    public static boolean dims(String name, int stage) {
        return stage >= VaultState.GUARDIAN && (name.startsWith("day ") || name.startsWith("crystal ")) && !(stage == VaultState.OPEN && name.equals("day 3"));
    }

    private static void chamber(List<Thing> out, VaultState s, int i, int quarters, int[] struck) {
        int[] d = s.done[i];
        String name = "room " + i + " ";
        switch (s.of(i)) {
            case KINGS -> {
                for (int k = 0; k < 4; k++) {
                    out.add(new Thing(name + k, Show.Kind.KING, k, quarters, d[k], room(i, Trials.Kings.AT[k][0], 1, Trials.Kings.AT[k][1])));
                }
            }
            case BELLS -> {
                for (int k = 0; k < 4; k++) {
                    out.add(new Thing(name + k, Show.Kind.BELL, k, quarters, struck[k], room(i, Trials.Bells.AT[k][0], 4, Trials.Bells.AT[k][1])));
                }
            }
            case MIRRORS -> {
                Trials.Mirrors m = Trials.Mirrors.of(s.roll);
                for (int k = 0; k < m.mirrors.length; k++) {
                    int[] at = Trials.Mirrors.at(m.mirrors[k] % Trials.Mirrors.N, m.mirrors[k] / Trials.Mirrors.N);
                    out.add(new Thing(name + k, Show.Kind.MIRROR, k, quarters, d[0] >> k & 1, room(i, at[0], 1.5, at[1])));
                }
                Trials.Mirrors.Ray ray = m.ray(d[0]);
                List<double[]> points = new ArrayList<>();
                for (int[] p : ray.points()) {
                    int[] at = Trials.Mirrors.at(p[0], p[1]);
                    points.add(new double[] {Math.max(-8.4, Math.min(8.4, at[0])), 0, Math.min(-0.6, at[1]) + 9});
                }
                if (ray.out()) {
                    points.set(points.size() - 1, new double[] {0, 0, -VaultPlan.DEEP - 1.5 + 9});
                }
                out.add(new Thing(name + "ray", Show.Kind.RAY, 0, quarters, 0, room(i, 0, 1.5, -9), points));
            }
            default -> {
                // its fires and its plates are blocks of the game's
            }
        }
        if (s.over(i)) {
            // the crystal's own light: out over the heads of all, and down onto the eye
            double far = VaultPlan.DOOR + VaultPlan.DEEP + 1.4;
            out.add(new Thing("crystal " + i, Show.Kind.RAY, 1, quarters, 0, room(i, 0, VaultPlan.RAY + 0.5, -VaultPlan.DEEP - 1.4),
                List.of(new double[] {0, 0, 0}, new double[] {0, 0, far}, new double[] {0, -VaultPlan.RAY - 0.4, far})));
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the blocks
    private static void none(List<Block> out, List<int[]> all) {
        for (int[] at : all) {
            out.add(new Block(at[0], at[1], at[2], "", 0));
        }
    }

    /** The rows of the round door behind its stone, the highest first. */
    public static List<List<int[]>> rows() {
        List<List<int[]>> out = new ArrayList<>();
        for (int y = 6; y >= 0; y--) {
            List<int[]> row = new ArrayList<>();
            for (int[] at : VaultPlan.seal()) {
                if (at[1] == y) {
                    row.add(at);
                }
            }
            out.add(row);
        }
        return out;
    }

    /** What the window in chamber {@code i}'s far wall is made of once its trial is over. */
    public static List<Block> window(int i, int look) {
        List<Block> out = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int y = 3; y <= 5; y++) {
                if ((x + y & 1) != 0 || x == 0) {
                    int[] at = VaultPlan.of(i, x, y, -VaultPlan.DEEP - 2);
                    out.add(new Block(at[0], at[1], at[2], Vaults.glow(look), 0));
                }
            }
        }
        return out;
    }

    /** The nine fires of chamber {@code i}, those of {@code bits} burning. */
    public static List<Block> fires(int i, int bits) {
        List<Block> out = new ArrayList<>();
        for (int k = 0; k < 9; k++) {
            int[] at = VaultPlan.of(i, Trials.Fires.at(k)[0], 1, Trials.Fires.at(k)[1]);
            out.add(new Block(at[0], at[1], at[2], Vaults.fire((bits >> k & 1) != 0), VaultPlan.quarter(i)));
        }
        return out;
    }

    /** Plate {@code p} of chamber {@code i} as it lies, its middle first; {@code lit}: it glows. */
    public static List<Block> plate(int i, int look, int p, boolean lit) {
        List<Block> out = new ArrayList<>();
        int[] c = Trials.Stones.corner(p);
        int[][] order = {{1, 1}, {0, 0}, {1, 0}, {2, 0}, {0, 1}, {2, 1}, {0, 2}, {1, 2}, {2, 2}};
        for (int[] o : order) {
            int[] at = VaultPlan.of(i, c[0] + o[0], -1, c[1] - o[1]);
            out.add(new Block(at[0], at[1], at[2], Vaults.laid(look, p, o[0] == 1 && o[1] == 1, lit), 0));
        }
        return out;
    }

    /** The middle of plate {@code p}'s top, in the chamber's own place. */
    public static double[] middle(int p) {
        int[] c = Trials.Stones.corner(p);
        return new double[] {c[0] + 1, 0, c[1] - 1};
    }

    /** Every block that must be as said, for all that has been done to the vault: those that are gone, lit, laid. */
    public static List<Block> blocks(VaultState s, int look) {
        List<Block> out = new ArrayList<>();
        if (s.stage == VaultState.SEALED) {
            return out;
        }
        none(out, VaultPlan.seal());
        for (int i = 0; i < 3; i++) {
            if (s.over(i)) {
                VaultPlan.opening(i).forEach(ring -> none(out, ring));
                out.addAll(window(i, look));
            }
            if (s.of(i) == Trial.FIRES) {
                out.addAll(fires(i, s.done[i][0]));
            } else if (s.of(i) == Trial.STONES) {
                int[] way = Trials.Stones.path(s.roll);
                for (int p = 0; p < Trials.Stones.COLUMNS * Trials.Stones.ROWS; p++) {
                    out.addAll(plate(i, look, p, bears(way, s.done[i][0], p)));
                }
            }
        }
        if (s.stage >= VaultState.GUARDIAN) {
            VaultPlan.gate().forEach(row -> none(out, row));
        }
        if (s.stage == VaultState.OPEN) {
            VaultPlan.hoard().forEach(row -> none(out, row));
        }
        return out;
    }

    /** Whether plate {@code p} is among the first {@code n} of the way. */
    public static boolean bears(int[] way, int n, int p) {
        for (int k = 0; k < n && k < way.length; k++) {
            if (way[k] == p) {
                return true;
            }
        }
        return false;
    }

    /** The block of the vault at (x, z) of the world seen from its place, back from how it was turned. */
    public static double[] back(OldWorld.Site s, double x, double y, double z) {
        double[] a = turn(4 - s.turn & 3, x - s.x - 0.5, z - s.z - 0.5);
        return new double[] {a[0], y - s.y, a[1]};
    }
}
