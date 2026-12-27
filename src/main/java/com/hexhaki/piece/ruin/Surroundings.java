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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The land a find stands in or is to stand in, looked over column by column before anything is changed (pure): how high it lies, whether
 * somebody has built there, what covers it and what lies under that, what grows on it and how thick, its own trees, its weather.
 */
public final class Surroundings<S> {
    /** Of its own trees so many are kept in mind, and of its plants on one kind of ground. */
    private static final int TREES = 8;
    private static final int PLANTS = 24;
    /** What stands only by water, by a trunk or clear of everything. */
    private static final List<String> CHOOSY = List.of("cactus", "sugar_cane", "bamboo", "bamboo_sapling", "cocoa", "bee_nest", "vine", "hanging_roots", "melon", "pumpkin", "mushroom_stem", "sweet_berry_bush", "bramble");

    /** Whether the block {@code name} on the ground at (x, z) is the find's own doing: no more of the land's own than of anybody's. */
    public interface Strewn {
        boolean test(int x, int z, String name);
    }

    /** The ground in one place: its top block's level, that block, what lies under it, whether water stands on it. */
    public record Ground<S>(int x, int z, int level, S turf, S soil, boolean wet) {
    }

    /** One of its trees, and the name of the ground that stood on. */
    public record Wood<S>(Woods.Tree<S> tree, String on) {
    }

    /** What grows on one kind of ground: how many columns there are of it, how many bear a plant, and some of these. */
    private static final class Growth<S> {
        int columns;
        int planted;
        S first;
        final List<S> some = new ArrayList<>();
    }

    private final Plot<S> plot;
    private final Woods.Mine mine;
    private final Strewn strewn;
    private final Woods<S> woods;
    private final long seed;
    private final Map<String, Growth<S>> growth = new HashMap<>();
    private final List<Wood<S>> trees = new ArrayList<>();
    private final List<Ground<S>> grounds = new ArrayList<>();
    private final List<int[]> torches = new ArrayList<>();
    private int columns;
    private int dry;
    private int odd;
    private int made;
    private int snowy;
    private int sandy;
    private int stems;
    private double trunks;

    /** {@code mine}: what belongs to the find, not to the land; {@code strewn}: what of its ground does. */
    public Surroundings(Plot<S> plot, Woods.Mine mine, Strewn strewn, long seed) {
        this.plot = plot;
        this.mine = mine;
        this.strewn = strewn;
        this.woods = new Woods<>(plot, mine);
        this.seed = seed;
    }

    /** The column (x, z) looked over; the level of its ground. */
    public int look(int x, int z) {
        int y = this.plot.ground(x, z, (h, s) -> this.mine.test(x, h, z) || torch(this.plot.name(s)));
        if (torch(this.plot.name(this.plot.at(x, y + 1, z)))) {
            this.torches.add(new int[] {x, z});
        }
        S on = this.plot.at(x, y, z);
        int kind = this.plot.kind(on);
        String name = this.plot.name(on);
        this.columns++;
        if (kind != Plot.GROUND && !name.endsWith("sandstone") && !this.strewn.test(x, z, name)) {
            this.odd++;
            this.made += kind == Plot.MADE ? 1 : 0;
        }
        if (this.wall(x, y + 1, z, 1, 0) || this.wall(x, y + 1, z, 0, 1)) {
            this.made++;
        }
        S over = this.plot.at(x, y + 1, z);
        int grows = this.plot.kind(over);
        boolean wet = grows == Plot.WATER;
        if (kind == Plot.GROUND) {
            this.grounds.add(new Ground<>(x, z, y, on, this.under(name, this.plot.at(x, y - 1, z)), wet));
        }
        if (wet) {
            return y;
        }
        this.dry++;
        this.snowy += grows == Plot.SNOW || name.contains("snow") || this.plot.kind(this.plot.at(x, this.plot.top(x, z), z)) == Plot.SNOW ? 1 : 0;
        this.sandy += sand(name) ? 1 : 0;
        if (kind != Plot.GROUND) {
            return y;
        }
        Growth<S> here = this.growth.computeIfAbsent(name, n -> new Growth<>());
        here.columns++;
        here.first = here.first == null ? on : here.first;
        if (grows == Plot.TRUNK && !this.mine.test(x, y + 1, z)) {
            this.trunk(x, y, z, name);
        } else if (grows == Plot.PLANT && this.plot.kind(this.plot.at(x, y + 2, z)) != Plot.PLANT && this.easy(over) && !this.mine.test(x, y + 1, z)) {
            here.planted++;
            this.keep(here.some, over, here.planted, PLANTS, Grain.at(this.seed + 31, x, 0, z));
        }
        return y;
    }

    /** One of all that came by so far is given up for the {@code n}th, so that each is as likely to be kept as any other. */
    private <T> void keep(List<T> of, T one, int n, int most, double luck) {
        if (of.size() < most) {
            of.add(one);
        } else if (luck * n < most) {
            of.set((int) (luck * n), one);
        }
    }

    private boolean easy(S plant) {
        String name = this.plot.name(plant);
        name = name.substring(name.indexOf(':') + 1);
        return !CHOOSY.contains(name) && !name.endsWith("_block");
    }

    private void trunk(int x, int y, int z, String on) {
        int foot = 0;
        for (int k = 0; k < 9; k++) {
            foot += this.plot.kind(this.plot.at(x + k % 3 - 1, y + 1, z + k / 3 - 1)) == Plot.TRUNK ? 1 : 0;
        }
        this.trunks += 1.0 / foot;
        this.stems++;
        double luck = Grain.at(this.seed + 32, x, 0, z);
        if (this.trees.size() < TREES || luck * this.stems < TREES) {
            Woods.Tree<S> tree = this.woods.tree(x, y + 1, z, y);
            if (tree.fit()) {
                this.keep(this.trees, new Wood<>(tree, on), this.stems, TREES, luck);
            }
        }
    }

    /** Whether logs stand three in a row and two high, one thick: no trunk does, a cabin's wall does. */
    private boolean wall(int x, int y, int z, int dx, int dz) {
        for (int k = 0; k < 3; k++) {
            if (!this.log(x + k * dx, y, z + k * dz) || !this.log(x + k * dx, y + 1, z + k * dz)) {
                return false;
            }
        }
        return !this.log(x + dx + dz, y, z + dz + dx) && !this.log(x + dx - dz, y, z + dz - dx);
    }

    private boolean log(int x, int y, int z) {
        return this.plot.kind(this.plot.at(x, y, z)) == Plot.TRUNK && !this.mine.test(x, y, z);
    }

    /** A torch somebody left on the way through: no building. */
    static boolean torch(String name) {
        return name.endsWith("torch");
    }

    static boolean sand(String name) {
        return name.endsWith("sand") || name.endsWith("sandstone");
    }

    /** What lies under a block of ground: sandstone of its colour under sand, that it holds; else what lies there now, or dirt. */
    public S under(String name, S below) {
        if (sand(name)) {
            return this.stone(name, "");
        }
        String under = this.plot.name(below);
        return this.plot.kind(below) == Plot.GROUND && !sand(under) && !under.endsWith("gravel") && !under.equals("minecraft:grass_block") ? below : this.plot.of("minecraft:dirt", 0);
    }

    /** The sandstone of a sand's own colour, {@code how} it is cut ("smooth_"); the pale one where the game has none of it. */
    S stone(String sand, String how) {
        int cut = sand.indexOf(':');
        String colour = sand.substring(cut + 1).replace("sandstone", "").replace("sand", "").replace("smooth_", "").replace("cut_", "");
        S own = this.plot.of(sand.substring(0, cut + 1) + how + colour + "sandstone", 0);
        return this.plot.kind(own) == Plot.AIR ? this.plot.of("minecraft:" + how + "sandstone", 0) : own;
    }

    /** How many columns were looked over, on how many of them lies what is no plain ground, on how many what somebody made. */
    public int columns() {
        return this.columns;
    }

    public int odd() {
        return this.odd;
    }

    public int made() {
        return this.made;
    }

    /** The columns with a torch on their ground. */
    public List<int[]> torches() {
        return this.torches;
    }

    /** How many trees stand on a square block of it, and some of them. */
    public double thick() {
        return this.dry == 0 ? 0.0 : this.trunks / this.dry;
    }

    public List<Wood<S>> trees() {
        return this.trees;
    }

    public Weather weather() {
        return this.snowy * 2 > this.dry ? Weather.SNOW : this.sandy * 2 > this.dry ? Weather.SAND : Weather.GREEN;
    }

    /** What covers most of it, and what lies under that. */
    public S turf() {
        Growth<S> most = null;
        for (Growth<S> one : this.growth.values()) {
            most = most == null || one.columns > most.columns ? one : most;
        }
        return most == null ? this.plot.of("minecraft:grass_block", 0) : most.first;
    }

    public S soil() {
        return this.under(this.plot.name(this.turf()), this.plot.of("minecraft:dirt", 0));
    }

    /** A plant of its own for ground of that name, as seldom as they grow there; null: none this time. {@code luck}, {@code which}: 0 to 1. */
    public S plant(String on, double luck, double which) {
        Growth<S> here = this.growth.get(on);
        return here == null || here.some.isEmpty() || luck * here.columns >= here.planted ? null : here.some.get((int) (which * here.some.size()));
    }

    /** The ground of every column looked over. */
    List<Ground<S>> grounds() {
        return this.grounds;
    }
}
