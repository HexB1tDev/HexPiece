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
package com.hexhaki.piece.wayside;

import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Plot;
import com.hexhaki.piece.ruin.Sculpture;
import com.hexhaki.piece.ruin.Weather;
import java.util.ArrayList;
import java.util.List;

/** The works that set a tiny thing by the way on the land as it lies, and bury a chest (pure): nothing of anybody's is ever touched, and no tree felled. */
public final class Placing<S> {
    public static final int REFUSED = Integer.MIN_VALUE;
    /** How far from it nothing may stand that a hand has made. */
    public static final int CLEAR = 6;
    /** How far it may be set beside the place it was meant for, if a tree or a slope is in the way there: under half of what is kept to a find's land. */
    public static final int ASIDE = 12;
    /** The places looked at, in that order: its own, then round it. */
    private static final int[][] STEPS = {{0, 0}, {4, 0}, {0, 4}, {-4, 0}, {0, -4}, {5, 5}, {-5, 5}, {-5, -5}, {5, -5}, {8, 0}, {0, 8}, {-8, 0}, {0, -8}, {10, 5}, {-5, 10}, {-10, -5}, {5, -10}, {12, 0}, {0, 12},
        {-12, 0}, {0, -12}, {9, 9}, {-9, 9}, {-9, -9}, {9, -9}, {12, 6}, {-6, 12}, {-12, -6}, {6, -12}};
    /** What does not grow in the sand. */
    private static final java.util.Set<String> FLOWERS = java.util.Set.of("minecraft:cornflower", "minecraft:oxeye_daisy", "minecraft:dandelion", "minecraft:allium", "minecraft:pink_petals");
    /** How much its ground may rise and fall. */
    private static final int RISE = 2;

    private final Plot<S> plot;
    private final Waysides.Spot spot;
    private final Carving of;

    public Placing(Plot<S> plot, Waysides.Spot spot) {
        this.plot = plot;
        this.spot = spot;
        this.of = spot.what.carve(spot.seed);
    }

    private String cell(int x, int y, int z) {
        return this.of.block(OldWorld.backX(this.spot.turn, x - this.spot.x, z - this.spot.z), y, OldWorld.backZ(this.spot.turn, x - this.spot.x, z - this.spot.z));
    }

    /** Whether it has anything in the column. */
    private boolean own(int x, int z) {
        for (int y = this.of.y0; y < this.of.y0 + this.of.ny; y++) {
            String s = this.cell(x, y, z);
            if (!s.isEmpty() && !s.startsWith("#")) {
                return true;
            }
        }
        return false;
    }

    /**
     * The first level over the ground it is to stand on, or {@link #REFUSED}: somebody's work near the place it was meant for, or a tree, water or a
     * slope wherever it was looked. What was meant for a place that will not have it is moved a few steps to one that does, if possible to one where
     * its chest finds ground too.
     */
    public int level() {
        int x = this.spot.x;
        int z = this.spot.z;
        int level = REFUSED;
        int[] at = {0, 0};
        if (this.wild()) {
            for (int[] step : STEPS) {
                this.spot.x = x + step[0];
                this.spot.z = z + step[1];
                int here = this.here();
                if (here == REFUSED || step != STEPS[0] && !this.wild()) {
                    continue;
                }
                boolean all = this.spot.paces == 0 || grave(this.plot, this.spot.chestX(), this.spot.chestZ()) != REFUSED;
                if (all || level == REFUSED) {
                    level = here;
                    at = step;
                }
                if (all) {
                    break;
                }
            }
        }
        this.spot.x = x + at[0];
        this.spot.z = z + at[1];
        return level;
    }

    /** Whether nothing a hand has made is near. */
    private boolean wild() {
        int wide = Wayside.WIDE + CLEAR;
        for (int x = this.spot.x - wide; x <= this.spot.x + wide; x++) {
            for (int z = this.spot.z - wide; z <= this.spot.z + wide; z++) {
                if (!this.plot.known(x, z)) {
                    return false;
                }
                int g = this.plot.ground(x, z);
                for (int y = g - 2; y <= g + Wayside.TALL; y++) {
                    if (this.plot.kind(this.plot.at(x, y, z)) == Plot.MADE) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** The level its own columns would have it on, or {@link #REFUSED}. */
    private int here() {
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        int[] many = new int[8];
        List<Integer> levels = new ArrayList<>();
        for (int x = this.spot.x - Wayside.WIDE; x <= this.spot.x + Wayside.WIDE; x++) {
            for (int z = this.spot.z - Wayside.WIDE; z <= this.spot.z + Wayside.WIDE; z++) {
                if (!this.own(x, z)) {
                    continue;
                }
                if (!this.plot.known(x, z)) {
                    return REFUSED;
                }
                int g = this.plot.ground(x, z);
                int over = this.plot.kind(this.plot.at(x, g + 1, z));
                if (over == Plot.WATER || over == Plot.WILD || this.plot.kind(this.plot.at(x, g, z)) != Plot.GROUND) {
                    return REFUSED;
                }
                for (int y = g + 1; y <= g + 1 + this.of.y0 + this.of.ny; y++) {
                    int kind = this.plot.kind(this.plot.at(x, y, z));
                    if (kind == Plot.TRUNK || kind == Plot.LEAVES) {
                        return REFUSED;
                    }
                }
                low = Math.min(low, g + 1);
                high = Math.max(high, g + 1);
                levels.add(g + 1);
            }
        }
        if (levels.isEmpty() || high - low > RISE) {
            return REFUSED;
        }
        for (int l : levels) {
            many[l - low]++;
        }
        int best = 0;
        for (int k = 1; k <= high - low; k++) {
            best = many[k] > many[best] ? k : best;
        }
        return low + best;
    }

    /** What the weather there makes of it: snow on the ground, sand inland, or nothing. */
    private Weather sky() {
        int g = this.plot.ground(this.spot.x, this.spot.z);
        String on = this.plot.name(this.plot.at(this.spot.x, g, this.spot.z));
        return this.plot.kind(this.plot.at(this.spot.x, g + 1, this.spot.z)) == Plot.SNOW || on.endsWith("snow_block") ? Weather.SNOW : !this.spot.what.beach && on.endsWith("sand") ? Weather.SAND : Weather.GREEN;
    }

    /** It is set on the ground whose first level is {@code level}, that levelled under it; its chests and barrels. */
    public List<int[]> build(int level) {
        Weather sky = this.sky();
        List<int[]> stores = new ArrayList<>();
        S air = this.plot.of(Sculpture.AIR, 0);
        for (int x = this.spot.x - Wayside.WIDE; x <= this.spot.x + Wayside.WIDE; x++) {
            for (int z = this.spot.z - Wayside.WIDE; z <= this.spot.z + Wayside.WIDE; z++) {
                if (!this.own(x, z)) {
                    continue;
                }
                int g = this.plot.ground(x, z);
                S turf = this.plot.at(x, g, z);
                S soil = this.plot.at(x, g - 1, z);
                for (int y = g + 1; y <= Math.max(g, level) + 3; y++) {
                    int kind = this.plot.kind(this.plot.at(x, y, z));
                    if (kind == Plot.PLANT || kind == Plot.SNOW) {
                        this.plot.set(x, y, z, air);
                    }
                }
                for (int y = level; y <= g; y++) {
                    this.plot.set(x, y, z, air);
                }
                for (int y = g; y < level - 1; y++) {
                    this.plot.set(x, y, z, this.plot.kind(soil) == Plot.GROUND ? soil : turf);
                }
                this.plot.set(x, level - 1, z, turf);
                for (int y = this.of.y0; y < this.of.y0 + this.of.ny; y++) {
                    String text = this.cell(x, y, z);
                    String here = text.isEmpty() || text.startsWith("#") || sky == Weather.SAND && FLOWERS.contains(text.replaceAll("\\[.*", "")) ? "" : sky.of(text);
                    if (here.isEmpty()) {
                        continue;
                    }
                    this.plot.set(x, level + y, z, this.plot.of(here, this.spot.turn));
                    if (here.startsWith("minecraft:barrel") || here.startsWith("minecraft:chest")) {
                        stores.add(new int[] {x, level + y, z});
                    }
                }
            }
        }
        return stores;
    }

    // ------------------------------------------------------------------------------------------------------------------ what is buried
    /** The level a chest can lie on at (x, z), {@link Waysides#SPADES} blocks of ground over it, or {@link #REFUSED}. */
    public static <S> int grave(Plot<S> plot, int x, int z) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (!plot.known(x + dx, z + dz)) {
                    return REFUSED;
                }
                int g = plot.ground(x + dx, z + dz);
                for (int y = g - 4; y <= g + 3; y++) {
                    int kind = plot.kind(plot.at(x + dx, y, z + dz));
                    if (kind == Plot.MADE || kind == Plot.WATER || kind == Plot.TRUNK) {
                        return REFUSED;
                    }
                }
            }
        }
        int g = plot.ground(x, z);
        for (int y = g - Waysides.SPADES - 1; y <= g; y++) {
            if (plot.kind(plot.at(x, y, z)) != Plot.GROUND) {
                return REFUSED;
            }
        }
        return g - Waysides.SPADES;
    }

    /** A chest set there, and the earth over it as a spade has left it: a cross, for whoever looks twice. */
    public static <S> void bury(Plot<S> plot, int x, int y, int z, int turn) {
        plot.set(x, y, z, plot.of("minecraft:chest[facing=north,type=single,waterlogged=false]", turn));
        for (int k = 0; k < 5; k++) {
            int cx = x + (k == 0 ? 0 : (k & 1) * 2 - 1);
            int cz = z + (k == 0 ? 0 : (k - 1 >> 1) * 2 - 1);
            int g = plot.ground(cx, cz);
            String on = plot.name(plot.at(cx, g, cz));
            if (Math.abs(g - y - Waysides.SPADES) > 1 || plot.kind(plot.at(cx, g, cz)) != Plot.GROUND) {
                continue;
            }
            int over = plot.kind(plot.at(cx, g + 1, cz));
            for (int up = 1; up <= 2 && (over == Plot.PLANT || over == Plot.SNOW); up++) {
                int kind = plot.kind(plot.at(cx, g + up, cz));
                if (kind == Plot.PLANT || kind == Plot.SNOW) {
                    plot.set(cx, g + up, cz, plot.of(Sculpture.AIR, 0));
                }
            }
            plot.set(cx, g, cz, plot.of(on.endsWith("red_sand") ? "minecraft:sandstone" : on.endsWith("sand") ? "minecraft:packed_mud" : "minecraft:coarse_dirt", 0));
        }
    }
}
