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

import com.hexhaki.piece.ruin.Carving;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Where in a find a relic's stone may stand (pure): on its floor or on the ground about it, where whoever walks in from the front can get
 * to it, near its chest or deep in it, with room to go round. The land under a find is never quite as it was drawn, so several places are
 * given, the best first; whoever sets the stone down takes the first of them that is free in the world.
 */
public final class Nook {
    /** How many are given at most, and how far apart they are. */
    static final int MOST = 24;
    static final int APART = 2;
    private static final int LOW = -14;
    private static final int HIGH = 22;

    private final Carving of;
    private final int x0;
    private final int z0;
    private final int nx;
    private final int nz;
    private final boolean[] stands;
    private final boolean[] reached;

    private Nook(Carving of) {
        this.of = of;
        this.x0 = of.x0 - 3;
        this.z0 = of.z0 - 3;
        this.nx = of.nx + 6;
        this.nz = of.nz + 6;
        this.stands = new boolean[this.nx * this.nz * (HIGH - LOW)];
        this.reached = new boolean[this.stands.length];
    }

    /** Places {x, y, z} of the find {@code of}, in its own way of counting, the best first. */
    public static List<int[]> of(Carving of) {
        Nook n = new Nook(of);
        n.walk();
        return n.best();
    }

    private int at(int x, int y, int z) {
        return x < this.x0 || z < this.z0 || y < LOW || x >= this.x0 + this.nx || z >= this.z0 + this.nz || y >= HIGH ? -1 : x - this.x0 + this.nx * (z - this.z0 + this.nz * (y - LOW));
    }

    private boolean free(int x, int y, int z) {
        String b = this.of.block(x, y, z);
        return b.isEmpty() ? y >= 0 : b.equals("#air") || soft(b);
    }

    private static boolean soft(String b) {
        return b.endsWith("carpet") || b.contains("candle") || b.contains(":grass") || b.contains(":fern") || b.contains("vine") || b.contains("glow_lichen");
    }

    /** Whether what lies there is firm and whole on top. */
    private boolean firm(int x, int y, int z) {
        String b = this.of.block(x, y, z);
        if (b.isEmpty()) {
            return y < 0;
        }
        return !b.equals("#air") && !soft(b) && !b.contains("_slab") && !b.contains("_stairs") && !b.contains("_wall") && !b.contains("fence") && !b.contains("chest") && !b.contains("lantern") && !b.contains("leaves")
            && !b.contains("chain") && !b.contains("campfire") && !b.contains("ladder") && !b.contains("water") && !b.contains("bars") && !b.contains("trapdoor") && !b.contains("torch") && !b.contains("pot") && !b.contains("bed") && !b.contains("skull");
    }

    /** Whether one can walk over what lies there: a stair and a slab too. */
    private boolean bears(int x, int y, int z) {
        return this.firm(x, y, z) || this.of.block(x, y, z).contains("_slab") || this.of.block(x, y, z).contains("_stairs");
    }

    /** All that can be walked to from outside. */
    private void walk() {
        for (int y = LOW; y < HIGH; y++) {
            for (int z = this.z0; z < this.z0 + this.nz; z++) {
                for (int x = this.x0; x < this.x0 + this.nx; x++) {
                    this.stands[this.at(x, y, z)] = this.free(x, y, z) && this.free(x, y + 1, z) && this.bears(x, y - 1, z);
                }
            }
        }
        ArrayDeque<int[]> next = new ArrayDeque<>();
        for (int x = this.x0; x < this.x0 + this.nx; x++) {
            this.step(next, x, 0, this.z0 + this.nz - 1);
        }
        while (!next.isEmpty()) {
            int[] p = next.poll();
            for (int k = 0; k < 4; k++) {
                int x = p[0] + (k == 0 ? 1 : k == 1 ? -1 : 0);
                int z = p[2] + (k == 2 ? 1 : k == 3 ? -1 : 0);
                for (int dy = 1; dy >= -3; dy--) {
                    if (dy == 1 && !this.free(p[0], p[1] + 2, p[2]) || dy < 0 && !this.free(x, p[1] + 1, z)) {
                        continue;
                    }
                    if (this.step(next, x, p[1] + dy, z)) {
                        break;
                    }
                }
            }
        }
    }

    private boolean step(ArrayDeque<int[]> next, int x, int y, int z) {
        int at = this.at(x, y, z);
        if (at < 0 || !this.stands[at]) {
            return false;
        }
        if (!this.reached[at]) {
            this.reached[at] = true;
            next.add(new int[] {x, y, z});
        }
        return true;
    }

    private List<int[]> best() {
        List<int[]> chests = new ArrayList<>();
        for (int y = LOW; y < HIGH; y++) {
            for (int z = this.z0; z < this.z0 + this.nz; z++) {
                for (int x = this.x0; x < this.x0 + this.nx; x++) {
                    if (this.of.block(x, y, z).startsWith("minecraft:chest")) {
                        chests.add(new int[] {x, y, z});
                    }
                }
            }
        }
        record Place(int[] at, double worth) {
        }
        List<Place> all = new ArrayList<>();
        double mx = this.of.x0 + this.of.nx * 0.5;
        double mz = this.of.z0 + this.of.nz * 0.5;
        for (int y = LOW + 1; y < HIGH - 3; y++) {
            for (int z = this.z0 + 1; z < this.z0 + this.nz - 1; z++) {
                for (int x = this.x0 + 1; x < this.x0 + this.nx - 1; x++) {
                    if (!this.reached[this.at(x, y, z)] || !this.firm(x, y - 1, z) || !this.free(x, y + 2, z)) {
                        continue;
                    }
                    int round = 0;
                    for (int k = 0; k < 9; k++) {
                        int q = this.at(x + k % 3 - 1, y, z + k / 3 - 1);
                        round += k != 4 && q >= 0 && this.stands[q] ? 1 : 0;
                    }
                    if (round < 5) {
                        continue; // it would stand in the way
                    }
                    double worth = -0.06 * Math.hypot(x - mx, z - mz) + (round < 8 ? 0.6 : 0.0);
                    double least = 1.0E9;
                    for (int[] c : chests) {
                        double d = Math.hypot(c[0] - x, c[2] - z) + 2.0 * Math.abs(c[1] - y);
                        least = Math.min(least, d);
                    }
                    if (least < 1.9) {
                        continue;
                    }
                    if (!chests.isEmpty()) {
                        worth -= 0.35 * Math.abs(least - 3.0);
                    }
                    for (int up = 3; up < 12; up++) {
                        if (!this.free(x, y + up, z)) {
                            worth += 1.2; // under a roof
                            break;
                        }
                    }
                    all.add(new Place(new int[] {x, y, z}, worth));
                }
            }
        }
        all.sort(Comparator.comparingDouble(p -> -p.worth));
        List<int[]> out = new ArrayList<>();
        for (Place p : all) {
            if (out.size() < MOST && out.stream().noneMatch(o -> Math.abs(o[0] - p.at[0]) + Math.abs(o[2] - p.at[2]) + Math.abs(o[1] - p.at[1]) < APART)) {
                out.add(p.at);
            }
        }
        return out;
    }
}
