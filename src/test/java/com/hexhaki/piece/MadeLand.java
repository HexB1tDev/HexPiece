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
package com.hexhaki.piece;

import com.hexhaki.piece.ruin.Bed;
import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.Grain;
import com.hexhaki.piece.ruin.Groundwork;
import com.hexhaki.piece.ruin.Joints;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Plot;
import com.hexhaki.piece.ruin.Surroundings;
import com.hexhaki.piece.ruin.Weather;
import com.hexhaki.piece.ruin.Woods;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.Set;

/** A piece of hilly, wooded land made up of blocks by their names, for the works of the old world to be tried and drawn on (tools/dev/lie.sh). */
public final class MadeLand implements Plot<String> {
    static final String AIR = "minecraft:air";
    private static final Set<String> GROUND = Set.of("grass_block", "dirt", "coarse_dirt", "rooted_dirt", "podzol", "sand", "red_sand", "gravel", "stone", "deepslate", "andesite", "diorite", "granite", "tuff", "sandstone", "calcite", "snow_block", "mud", "clay");
    private static final Set<String> WILD = Set.of("ice", "packed_ice", "mossy_cobblestone", "moss_block", "lily_pad", "cobweb", "glow_lichen", "obsidian", "amethyst_block");
    private static final Set<String> PLANTS = Set.of("grass", "fern", "tall_grass", "large_fern", "dead_bush", "vine", "poppy", "dandelion", "cornflower", "azure_bluet", "moss_carpet", "cactus", "hanging_roots");

    public final int x0;
    public final int y0;
    public final int z0;
    public final int nx;
    public final int ny;
    public final int nz;
    public final String[] at;
    public final Weather sky;
    private final double rise;
    private final long seed;
    private final OldWorld.Land shape;

    /** The land from (x0, z0), {@code nx} by {@code nz} and {@code ny} high, rising and falling by {@code rise} about the level 70. */
    public MadeLand(long seed, int x0, int y0, int z0, int nx, int ny, int nz, double rise, Weather sky, double woods) {
        this(seed, x0, y0, z0, nx, ny, nz, rise, sky, woods, null);
    }

    /** The same as high as {@code shape} says, the sea over whatever lies lower than it. */
    public MadeLand(long seed, int x0, int y0, int z0, int nx, int ny, int nz, double rise, Weather sky, double woods, OldWorld.Land shape) {
        this.shape = shape;
        this.seed = seed;
        this.x0 = x0;
        this.y0 = y0;
        this.z0 = z0;
        this.nx = nx;
        this.ny = ny;
        this.nz = nz;
        this.rise = rise;
        this.sky = sky;
        this.at = new String[nx * ny * nz];
        Arrays.fill(this.at, AIR);
        String turf = sky == Weather.SAND ? "minecraft:sand" : sky == Weather.SNOW ? "minecraft:grass_block[snowy=true]" : "minecraft:grass_block";
        String soil = sky == Weather.SAND ? "minecraft:sand" : "minecraft:dirt";
        for (int x = x0; x < x0 + nx; x++) {
            for (int z = z0; z < z0 + nz; z++) {
                int g = this.height(x, z) - 1;
                for (int y = y0; y <= g; y++) {
                    this.set(x, y, z, y > g - 4 && shape != null && g < 64 ? "minecraft:sand" : y == g ? turf : y > g - 4 ? soil : y > g - 7 && sky == Weather.SAND ? "minecraft:sandstone" : "minecraft:stone");
                }
                for (int y = g + 1; shape != null && y <= 62; y++) {
                    this.set(x, y, z, "minecraft:water");
                }
            }
        }
        double step = woods <= 0.0 ? 0.0 : Math.sqrt(1.0 / woods);
        for (int i = (int) Math.floor(x0 / Math.max(1.0, step)); step > 0.0 && i <= (x0 + nx) / step; i++) {
            for (int k = (int) Math.floor(z0 / step); k <= (z0 + nz) / step; k++) {
                int x = (int) Math.floor((i + 0.1 + 0.8 * Grain.at(seed + 5, i, 1, k)) * step);
                int z = (int) Math.floor((k + 0.1 + 0.8 * Grain.at(seed + 5, i, 2, k)) * step);
                if ((shape == null || this.height(x, z) > 65) && x > x0 + 6 && x < x0 + nx - 7 && z > z0 + 6 && z < z0 + nz - 7) {
                    this.tree(x, this.height(x, z) - 1, z, Grain.at(seed + 5, i, 3, k), Grain.at(seed + 5, i, 4, k));
                }
            }
        }
        for (int x = x0; x < x0 + nx; x++) {
            for (int z = z0; z < z0 + nz; z++) {
                int g = this.height(x, z) - 1;
                double k = Grain.at(seed + 77, x, 0, z);
                if ((shape == null || g >= 64) && this.at(x, g + 1, z).equals(AIR) && k < (sky == Weather.SAND ? 0.012 : sky == Weather.SNOW ? 0.0 : 0.12 + 0.1 * Grain.soft(seed + 78, x / 9.0, 0, z / 9.0))) {
                    this.set(x, g + 1, z, sky == Weather.SAND ? "minecraft:dead_bush" : k < 0.004 ? "minecraft:poppy" : k < 0.008 ? "minecraft:dandelion" : k < 0.03 ? "minecraft:fern" : "minecraft:grass");
                }
                if (sky == Weather.SNOW && this.bears(x, this.top(x, z), z)) {
                    this.set(x, this.top(x, z) + 1, z, "minecraft:snow[layers=1]");
                }
            }
        }
    }

    /** The first free level over (x, z) as this land was made. */
    public int height(int x, int z) {
        if (this.shape != null) {
            return this.shape.height(x, z);
        }
        double a = (this.seed % 97) * 0.21;
        return 70 + (int) Math.floor(this.rise * (0.5 * Math.sin(x * 0.041 + a) * Math.cos(z * 0.035 - a) + 0.22 * Math.sin(x * 0.11 + z * 0.09 + a)) + 0.9 * Grain.soft(this.seed + 9, x / 11.0, 0, z / 11.0));
    }

    private void leaf(int x, int y, int z, String leaves) {
        if (this.at(x, y, z).equals(AIR)) {
            this.set(x, y, z, leaves);
        }
    }

    /** One tree on the ground block (x, g, z), of the kinds that stand in such weather. */
    private void tree(int x, int g, int z, double kind, double size) {
        if (this.sky == Weather.SNOW) {
            int h = 7 + (int) (size * 5.0);
            for (int y = 1; y <= h; y++) {
                this.set(x, g + y, z, "minecraft:spruce_log");
                int r = y < 3 ? 0 : (h - y) % 2 == 0 ? Math.min(3, (h - y) / 2 + 1) : Math.min(2, (h - y) / 3);
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.abs(dx) + Math.abs(dz) <= r + (r > 2 ? 1 : 0)) {
                            this.leaf(x + dx, g + y, z + dz, "minecraft:spruce_leaves");
                        }
                    }
                }
            }
            this.leaf(x, g + h + 1, z, "minecraft:spruce_leaves");
            return;
        }
        boolean birch = kind > 0.72;
        boolean great = kind < 0.18;
        String log = birch ? "minecraft:birch_log" : "minecraft:oak_log";
        String leaves = birch ? "minecraft:birch_leaves" : "minecraft:oak_leaves";
        int h = great ? 8 + (int) (size * 4.0) : (birch ? 5 : 4) + (int) (size * 3.0);
        for (int y = 1; y <= h; y++) {
            this.set(x, g + y, z, log);
        }
        this.crown(x, g + h, z, leaves);
        for (int b = 0; great && b < 3; b++) {
            int bx = x;
            int bz = z;
            int by = g + h - 4 + b;
            for (int k = 0; k < 3; k++, by += k % 2) {
                bx += b == 0 ? 1 : b == 1 ? -1 : 0;
                bz += b == 2 ? 1 : b == 1 ? -1 : 0;
                this.set(bx, by, bz, log);
            }
            this.crown(bx, by, bz, leaves);
        }
    }

    private void crown(int x, int y, int z, String leaves) {
        for (int dy = -2; dy <= 1; dy++) {
            int r = dy < 0 ? 2 : 1;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) < (dy < 0 ? 4 : dy == 0 ? 3 : 2)) {
                        this.leaf(x + dx, y + dy, z + dz, leaves);
                    }
                }
            }
        }
    }

    private int index(int x, int y, int z) {
        return y - this.y0 + this.ny * (z - this.z0 + this.nz * (x - this.x0));
    }

    public boolean in(int x, int y, int z) {
        return x >= this.x0 && y >= this.y0 && z >= this.z0 && x < this.x0 + this.nx && y < this.y0 + this.ny && z < this.z0 + this.nz;
    }

    @Override
    public String at(int x, int y, int z) {
        return this.in(x, y, z) ? this.at[this.index(x, y, z)] : y < this.y0 ? "minecraft:stone" : AIR;
    }

    @Override
    public void set(int x, int y, int z, String to) {
        if (this.in(x, y, z)) {
            this.at[this.index(x, y, z)] = to;
        }
    }

    @Override
    public int top(int x, int z) {
        int y = this.y0 + this.ny - 1;
        while (y > this.y0 && this.at(x, y, z).equals(AIR)) {
            y--;
        }
        return y;
    }

    @Override
    public String name(String state) {
        int cut = state.indexOf('[');
        return cut < 0 ? state : state.substring(0, cut);
    }

    @Override
    public boolean placed(String state) {
        return state.contains("persistent=true");
    }

    @Override
    public int kind(String state) {
        String n = this.name(state).substring(10);
        return n.equals("air") ? AIR_KIND : n.equals("water") ? WATER : n.equals("snow") ? SNOW : n.endsWith("_leaves") ? LEAVES : n.endsWith("_log") || n.endsWith("_wood") ? TRUNK
            : PLANTS.contains(n) ? PLANT : GROUND.contains(n) ? Plot.GROUND : WILD.contains(n) ? Plot.WILD : MADE;
    }

    private static final int AIR_KIND = Plot.AIR;

    @Override
    public String of(String text, int turn) {
        return text.equals("#air") ? AIR : this.turned(text, turn);
    }

    /** As the game turns a state: its sides, its axis, a banner's sixteenths. */
    @Override
    public String turned(String state, int turn) {
        int cut = state.indexOf('[');
        if (cut < 0 || (turn & 3) == 0) {
            return state;
        }
        List<String> sides = List.of("south", "west", "north", "east");
        List<String> out = new ArrayList<>();
        for (String one : state.substring(cut + 1, state.length() - 1).split(",")) {
            String[] w = one.split("=");
            if (sides.contains(w[0])) {
                w[0] = sides.get(sides.indexOf(w[0]) + turn & 3);
            } else if (w[0].equals("facing") && sides.contains(w[1])) {
                w[1] = sides.get(sides.indexOf(w[1]) + turn & 3);
            } else if (w[0].equals("axis") && (turn & 1) == 1 && !w[1].equals("y")) {
                w[1] = w[1].equals("x") ? "z" : "x";
            } else if (w[0].equals("rotation")) {
                w[1] = String.valueOf(Integer.parseInt(w[1]) + turn * 4 & 15);
            }
            out.add(w[0] + "=" + w[1]);
        }
        java.util.Collections.sort(out);
        return state.substring(0, cut) + "[" + String.join(",", out) + "]";
    }

    @Override
    public boolean bears(int x, int y, int z) {
        String s = this.at(x, y, z);
        String n = this.name(s);
        return n.endsWith("_slab") ? !s.contains("type=bottom") : n.endsWith("_stairs") ? s.contains("half=top") : n.endsWith("_leaves") || Joints.whole(n) && !n.endsWith("dirt_path");
    }

    // ------------------------------------------------------------------------------------------------------------------ a find on it
    /** {@code find} where it is to stand on this land, its middle over (0, 0): on the level the ground there has, for the most part. */
    public OldWorld.Site site(Find find, Carving of) {
        List<Integer> levels = new ArrayList<>();
        for (int x = of.x0; x < of.x0 + of.nx; x += 2) {
            for (int z = of.z0; z < of.z0 + of.nz; z += 2) {
                levels.add(this.height(x, z));
            }
        }
        java.util.Collections.sort(levels);
        return new OldWorld.Site(find, this.seed, 0, levels.get(levels.size() / 2), 0, 0, new int[] {of.x0, of.z0, of.x0 + of.nx - 1, of.z0 + of.nz - 1}, OldWorld.RISES);
    }

    /** A land with room for {@code of} on it. */
    public static MadeLand under(Carving of, long seed, double rise, Weather sky, double woods, int margin) {
        int low = 70 + Math.min(of.y0, 0) - (int) rise - 12;
        return new MadeLand(seed, of.x0 - margin, low, of.z0 - margin, of.nx + margin * 2, 70 + Math.max(of.y0 + of.ny, 18) + (int) rise + 14 - low, of.nz + margin * 2, rise, sky, woods);
    }

    /** The land round {@code site} looked over as the server does it: every other column of untouched land, every one where somebody may have built. */
    public Surroundings<String> looked(Groundwork.What what, Carving of, OldWorld.Site site) {
        Woods.Mine mine = what != Groundwork.What.RAISED ? Groundwork.mine(this, of, site) : (x, y, z) -> false;
        Surroundings<String> land = new Surroundings<>(this, mine, (x, z, name) -> what != Groundwork.What.RAISED && Groundwork.strewn(of, site, x, z, name), site.seed);
        int step = what == Groundwork.What.RAISED ? 2 : 1;
        for (int x = site.x0 - Carving.YARD; x <= site.x1 + Carving.YARD; x += step) {
            for (int z = site.z0 - Carving.YARD; z <= site.z1 + Carving.YARD; z += step) {
                if (Groundwork.tells(what, false, of, site, x, z)) {
                    land.look(x, z);
                }
            }
        }
        return land;
    }

    /** {@code what} done from end to end. */
    public Groundwork<String> work(Groundwork.What what, Carving of, OldWorld.Site site) {
        boolean stands = what != Groundwork.What.RAISED;
        Groundwork.Lie lie = what == Groundwork.What.CLEARED ? Groundwork.Lie.of(this::height, site) : null;
        Groundwork<String> work = new Groundwork<>(what, this, of, site, this.looked(what, of, site), lie, stands, new BitSet(), new BitSet());
        for (int x = site.x0 - Carving.YARD; x <= site.x1 + Carving.YARD; x++) {
            for (int z = site.z0 - Carving.YARD; z <= site.z1 + Carving.YARD; z++) {
                work.column(x, z);
            }
        }
        while (work.grow()) {
            continue;
        }
        return work;
    }

    /** The ground round a find and under it as it was worked in the first releases that had them: sloped a block with every block away, twelve far, strewn with stones. */
    public void once(Carving of, OldWorld.Site site) {
        for (int x = site.x0 - 13; x <= site.x1 + 13; x++) {
            for (int z = site.z0 - 13; z <= site.z1 + 13; z++) {
                int away = (int) of.away(x, z);
                int ground = this.ground(x, z) - site.y;
                int want = away == 0 ? -1 : Math.max(-away, Math.min(away - 2, ground));
                if (away > 12) {
                    continue;
                }
                String turf = this.sky == Weather.SAND ? "minecraft:sand" : "minecraft:grass_block";
                for (int y = Math.min(of.y0, Math.min(ground, want)) - 1; y < Math.max(of.y0 + of.ny, this.top(x, z) - site.y + 1); y++) {
                    String own = of.block(x, y, z);
                    String carried = away == 0 && y > ground ? new Bed(of, x, z, ground).carried(y) : "";
                    String to = !own.isEmpty() ? own.equals("#turf") ? turf : own : !carried.isEmpty() ? carried : y > want ? y <= ground || ground > want || away <= 2 ? AIR : "" : y == want && y != ground ? turf : y >= ground && y < want || away == 0 && y >= -6 && this.at(x, site.y + y, z).equals(AIR) ? "minecraft:dirt" : "";
                    if (!to.isEmpty()) {
                        this.set(x, site.y + y, z, this.of(to, 0));
                    }
                }
                if (!of.strewn(x, z).isEmpty() && of.block(x, want, z).isEmpty()) {
                    this.set(x, site.y + want, z, of.strewn(x, z));
                }
            }
        }
    }

    /** The leaves gone that no trunk holds any more, as the game lets them go. */
    public void withered() {
        java.util.ArrayDeque<int[]> next = new java.util.ArrayDeque<>();
        BitSet held = new BitSet();
        for (int i = 0; i < this.at.length; i++) {
            if (this.kind(this.at[i]) == TRUNK) {
                next.add(new int[] {i, 0});
            }
        }
        int[] step = {1, -1, this.ny, -this.ny, this.ny * this.nz, -this.ny * this.nz};
        while (!next.isEmpty()) {
            int[] c = next.poll();
            for (int k : step) {
                int i = c[0] + k;
                if (c[1] < 6 && i >= 0 && i < this.at.length && !held.get(i) && this.kind(this.at[i]) == LEAVES) {
                    held.set(i);
                    next.add(new int[] {i, c[1] + 1});
                }
            }
        }
        for (int i = 0; i < this.at.length; i++) {
            if (!held.get(i) && this.kind(this.at[i]) == LEAVES && !this.at[i].contains("persistent")) {
                this.at[i] = AIR;
            }
        }
    }
}
