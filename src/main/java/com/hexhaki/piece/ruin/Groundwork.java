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
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A find set into its land, column by column, or taken out of it again (pure: ruin/Plot is whatever holds the blocks). Going up, the land runs
 * over into it (ruin/Bed), the trees in its way come down whole, and the land's own trees and grass come back on the ground that was worked, as
 * thick as they stood; in the sand it stands in sand, in the snow under snow. Going, the land is put back as it was made, trees and all.
 */
public final class Groundwork<S> {
    /** Put up; its own blocks alone, on ground that has been worked before; the ground round one that stands; taken down. */
    public enum What {
        RAISED, OWN, ROUND, CLEARED
    }

    /** How near a wall a tree is planted, and how near another trunk. */
    private static final double TREE_OFF = 4.0;
    private static final int TREE_APART = 2;
    /** How far from its foot the ground of a find was worked before there were hillsides round them. */
    static final int ONCE = 12;
    private static final List<String> STREWN = List.of("minecraft:cobblestone", "minecraft:mossy_cobblestone", "minecraft:gravel", "minecraft:coarse_dirt", "minecraft:rooted_dirt");
    /** The highest level of the sea's water. */
    private static final int WATER = 62;
    /** How far the land beside it tells of the land under it, and how much of what it says is believed (blocks). */
    private static final double TELLS = 14.0;
    private static final int BELIEVED = 5;
    /** The earth over the rock. */
    private static final int EARTH = 4;

    private final Plot<S> plot;
    private final Carving of;
    private final OldWorld.Site site;
    private final Surroundings<S> land;
    private final Lie lie;
    private final What what;
    private final boolean begun;
    private final Weather sky;
    private final Woods<S> woods;
    private final Map<String, S> states = new HashMap<>();
    /** Which columns are done, and which of them were worked so that nothing grows there any more. */
    private final BitSet done;
    private final BitSet bared;
    /** The columns over which a tree has been seen to stand on its own root. */
    private final BitSet stand = new BitSet();
    private final List<int[]> stores = new ArrayList<>();
    private List<Grove.Spot> spots;
    private int spot;

    /**
     * @param land  the land round it, looked over
     * @param lie   the land as it was made: only for what is taken down
     * @param begun some of it stands already
     * @param done  the columns that are done (kept as long as the work goes on)
     * @param bared those of them where nothing grows any more
     */
    public Groundwork(What what, Plot<S> plot, Carving of, OldWorld.Site site, Surroundings<S> land, Lie lie, boolean begun, BitSet done, BitSet bared) {
        this.what = what;
        this.plot = plot;
        this.of = of;
        this.site = site;
        this.land = land;
        this.lie = lie;
        this.begun = begun;
        this.sky = land.weather();
        this.done = done;
        this.bared = bared;
        this.woods = new Woods<>(plot, mine(plot, of, site));
    }

    /** What at a place is {@code of}'s own. */
    public static <S> Woods.Mine mine(Plot<S> plot, Carving of, OldWorld.Site site) {
        return (x, y, z) -> {
            String own = of.block(OldWorld.backX(site.turn, x - site.x, z - site.z), y - site.y, OldWorld.backZ(site.turn, x - site.x, z - site.z));
            if (own.isEmpty() || own.startsWith("#")) {
                // the earth on its ledges is its own too, not that of its courts
                return !own.isEmpty() && !own.equals(Sculpture.AIR) && y >= site.y && plot.kind(plot.at(x, y, z)) == Plot.GROUND;
            }
            String is = plot.name(plot.at(x, y, z));
            // one put up in gold itself, before it was only gilded, is still the find's own
            return is.equals(name(own)) || is.equals(name(Weather.SAND.of(own))) || is.equals(name(Weather.SNOW.of(own))) || Gilt.of(is).equals(name(own));
        };
    }

    /** Whether the block {@code name} on the ground at (x, z) was strewn there by the first works of {@code of}. */
    public static boolean strewn(Carving of, OldWorld.Site site, int x, int z, String name) {
        return STREWN.contains(name) && name.equals(of.strewn(OldWorld.backX(site.turn, x - site.x, z - site.z), OldWorld.backZ(site.turn, x - site.x, z - site.z)));
    }

    private static String name(String state) {
        int cut = state.indexOf('[');
        return cut < 0 ? state : state.substring(0, cut);
    }

    /** The place of a column in the sets of them. */
    public static int index(OldWorld.Site site, int x, int z) {
        return x - site.x0 + Carving.YARD + (z - site.z0 + Carving.YARD) * (site.x1 - site.x0 + 1 + Carving.YARD * 2);
    }

    private int index(int x, int z) {
        return index(this.site, x, z);
    }

    /** The chests and barrels set since the last time it was asked. */
    public List<int[]> stores() {
        List<int[]> out = new ArrayList<>(this.stores);
        this.stores.clear();
        return out;
    }

    /** Whether the column (x, z) is one of the land's own, by which the rest is judged: not under what stands, nor on ground that was worked for it. */
    public static boolean tells(What what, boolean begun, Carving of, OldWorld.Site site, int x, int z) {
        double away = what == What.RAISED && !begun ? 100.0 : of.away(OldWorld.backX(site.turn, x - site.x, z - site.z), OldWorld.backZ(site.turn, x - site.x, z - site.z));
        return away > (what == What.CLEARED ? ONCE : 0.0);
    }

    /** The column (x, z) as it is to be, once. */
    public void column(int x, int z) {
        int k = this.index(x, z);
        if (this.done.get(k)) {
            return;
        }
        this.done.set(k);
        int lx = OldWorld.backX(this.site.turn, x - this.site.x, z - this.site.z);
        int lz = OldWorld.backZ(this.site.turn, x - this.site.x, z - this.site.z);
        if (this.what == What.CLEARED) {
            this.clear(x, z, lx, lz);
        } else {
            this.raise(x, z, lx, lz);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ going up
    /** A state of the find's in this land's weather, turned as it is; null: nothing stands there in this weather. */
    private S state(String text) {
        return this.states.computeIfAbsent(text, t -> {
            String here = this.sky.of(t);
            if (here.equals("minecraft:smooth_sandstone") && !here.equals(t)) {
                return this.land.stone(this.plot.name(this.land.turf()), "smooth_");
            }
            return this.plot.of(here.isEmpty() ? Sculpture.AIR : here, this.site.turn);
        });
    }

    /** The tree there gone; on land nobody has seen yet with what the walls had cut out of its crown before its trunk was come to. */
    private void fell(int x, int y, int z) {
        Woods.Tree<S> tree = this.woods.fell(x, y, z);
        if (this.what == What.RAISED) {
            this.woods.sweep(tree, x, y, z);
        }
    }

    private boolean set(int x, int y, int z, S to) {
        S is = this.plot.at(x, y, z);
        if (is.equals(to)) {
            return false;
        }
        if (this.plot.kind(is) == Plot.TRUNK && !this.woods.mine().test(x, y, z)) {
            this.fell(x, y, z); // a trunk in the way: the whole of its tree goes, nothing of it is left hanging
        }
        this.plot.set(x, y, z, to);
        return true;
    }

    private void raise(int x, int z, int lx, int lz) {
        Woods.Mine mine = this.woods.mine();
        int base = this.site.y;
        int ground = this.plot.ground(x, z, (y, s) -> (this.begun || this.what != What.RAISED) && y >= base && mine.test(x, y, z)
            && (this.what != What.RAISED || !this.of.block(lx, y - base, lz).startsWith("#"))); // no ledge of it is there before its column is done
        boolean tree = this.plot.kind(this.plot.at(x, ground + 1, z)) == Plot.TRUNK && !mine.test(x, ground + 1, z);
        Bed bed = new Bed(this.of, lx, lz, ground - base, tree);
        boolean own = this.what == What.OWN && bed.away() > 0.0;
        if (!bed.touched() || this.what == What.ROUND && bed.away() == 0.0) {
            return;
        }
        S top = this.plot.at(x, ground, z);
        String name = this.plot.name(top);
        boolean strewn = this.what == What.ROUND && strewn(this.of, this.site, x, z, name);
        if (this.what == What.ROUND && this.plot.kind(top) == Plot.MADE && !strewn) {
            return; // somebody's
        }
        boolean plain = this.plot.kind(top) == Plot.GROUND && !strewn;
        S turf = plain ? top : this.land.turf();
        S soil = plain ? this.land.under(name, this.plot.at(x, ground - 1, z)) : this.land.soil();
        if (!own && bed.bared()) {
            this.bare(x, ground + 1, z);
            this.bared.set(this.index(x, z), bed.away() > 0.0);
        }
        S air = this.state(Sculpture.AIR);
        int over = this.plot.top(x, z) - base;
        for (int y = bed.least(); y <= bed.most(over); y++) {
            String cell = this.of.block(lx, y, lz);
            if (own ? cell.isEmpty() : this.what == What.ROUND && !cell.isEmpty()) {
                continue;
            }
            String what = bed.at(y);
            S to;
            if (what.isEmpty()) {
                int is = this.plot.kind(this.plot.at(x, base + y, z));
                if (!bed.firm(y) || is != Plot.AIR && is != Plot.WATER) {
                    continue;
                }
                to = soil;
            } else if (what.startsWith("#")) {
                to = what.equals(Bed.AIR) ? air : what.equals(Bed.TURF) && this.plot.kind(this.plot.at(x, base + y + 1, z)) != Plot.WATER ? turf : soil;
            } else {
                to = this.state(what);
                if (what.startsWith("minecraft:chest") || what.startsWith("minecraft:barrel")) {
                    this.stores.add(new int[] {x, base + y, z});
                }
            }
            this.set(x, base + y, z, to);
        }
        if (own) {
            this.snow(x, z, 0.0);
            return;
        }
        int want = base + bed.want();
        if (!plain && this.what == What.ROUND && bed.want() == ground - base) {
            this.set(x, want, z, turf); // what was strewn there once
        }
        this.floor(x, want, z, bed);
        if (this.what == What.ROUND) {
            this.loose(x, z);
        }
        this.snow(x, z, this.of.wall(lx, lz) >= 3 ? Grain.at(this.site.seed + 41, x, 0, z) : 0.0);
    }

    /** The top of the ground trodden or strewn with stones, and what grows on it again: beside the walls, and as the land has it. */
    private void floor(int x, int y, int z, Bed bed) {
        String floor = bed.floor();
        S at = this.plot.at(x, y, z);
        if (this.plot.kind(at) != Plot.GROUND) {
            return;
        }
        if (!floor.isEmpty() && this.plot.kind(this.plot.at(x, y + 1, z)) != Plot.WATER) {
            S to = this.state(floor);
            if (this.plot.kind(to) != Plot.AIR) {
                if (this.plot.kind(this.plot.at(x, y + 1, z)) == Plot.PLANT) {
                    this.set(x, y + 1, z, this.state(Sculpture.AIR));
                }
                this.set(x, y, z, to);
            }
        }
        if (this.plot.kind(this.plot.at(x, y + 1, z)) != Plot.AIR || !floor.isEmpty() && !floor.endsWith("dirt")) {
            return;
        }
        String plant = bed.plant();
        if (!plant.isEmpty()) {
            this.set(x, y + 1, z, this.state(plant));
        } else if (floor.isEmpty() && bed.away() > 0.5 && bed.bared()) {
            this.sprout(x, y, z);
        }
    }

    /** One of the land's own plants on the ground block (x, y, z), as seldom as they grow there. */
    private void sprout(int x, int y, int z) {
        long seed = this.site.seed + 77;
        S own = this.land.plant(this.plot.name(this.plot.at(x, y, z)), Grain.at(seed, x, 0, z), Grain.at(seed, x, 1, z));
        if (own != null && this.plot.kind(this.plot.at(x, y + 1, z)) == Plot.AIR) {
            this.plot.set(x, y + 1, z, own);
        }
    }

    /** What grows from the level {@code y} up in the column gone: a tree whole, a plant, snow. */
    private void bare(int x, int y, int z) {
        for (int k = 0; k < 6; k++, y++) {
            S s = this.plot.at(x, y, z);
            int kind = this.plot.kind(s);
            if (this.woods.mine().test(x, y, z)) {
                return;
            }
            if (kind == Plot.TRUNK) {
                this.fell(x, y, z);
            } else if (kind == Plot.PLANT || kind == Plot.SNOW || kind == Plot.LEAVES && k == 0) {
                this.plot.set(x, y, z, this.state(Sculpture.AIR));
            } else {
                return;
            }
        }
    }

    /** What hangs over the column of trees that were cut in half once, gone. */
    private void loose(int x, int z) {
        int y = this.plot.top(x, z);
        for (int k = 0; k < 40; k++, y--) {
            int kind = this.plot.kind(this.plot.at(x, y, z));
            if (kind == Plot.GROUND || kind == Plot.WILD) {
                return;
            }
            if (kind == Plot.TRUNK && !this.woods.mine().test(x, y, z) && !this.stand.get(this.index(x, z))) {
                Woods.Tree<S> tree = this.woods.tree(x, y, z, y);
                boolean held = !tree.whole();
                for (int i = 0; i < tree.trunks() && !held; i++) {
                    int[] c = tree.at().get(i);
                    int under = this.plot.kind(this.plot.at(x + c[0], y + c[1] - 1, z + c[2]));
                    held = under != Plot.AIR && under != Plot.LEAVES && under != Plot.PLANT && under != Plot.SNOW && under != Plot.TRUNK;
                }
                if (!held) {
                    this.woods.fell(x, y, z);
                    continue;
                }
                for (int i = 0; i < tree.trunks(); i++) {
                    int[] c = tree.at().get(i);
                    int at = this.index(x + c[0], z + c[2]);
                    if (at >= 0) {
                        this.stand.set(at);
                    }
                }
            }
        }
    }

    /** Snow on whatever has the sky over it, where it lies on the land; {@code drift}: how much more of it, against a wall (0 to 1). */
    private void snow(int x, int z, double drift) {
        if (this.sky != Weather.SNOW) {
            return;
        }
        int y = this.plot.top(x, z);
        S s = this.plot.at(x, y, z);
        int kind = this.plot.kind(s);
        if (kind == Plot.SNOW || kind == Plot.WATER || kind == Plot.AIR || !this.plot.bears(x, y, z)) {
            return;
        }
        this.plot.set(x, y + 1, z, this.plot.of("minecraft:snow[layers=" + (1 + (int) (drift * 3.4)) + "]", 0));
        if (this.plot.name(s).equals("minecraft:grass_block")) {
            this.plot.set(x, y, z, this.plot.of("minecraft:grass_block[snowy=true]", 0));
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the trees again
    /** The next place for a tree tried; false once there are none left. */
    public boolean grow() {
        if (this.what == What.OWN || this.land.trees().isEmpty()) {
            return false;
        }
        if (this.spots == null) {
            int more = this.what == What.CLEARED ? ONCE : Carving.YARD;
            this.spots = Grove.spots(this.site.seed + 6, this.site.x0 - more, this.site.z0 - more, this.site.x1 + more, this.site.z1 + more, this.land.thick());
        }
        if (this.spot >= this.spots.size()) {
            return false;
        }
        Grove.Spot at = this.spots.get(this.spot++);
        int x = at.x();
        int z = at.z();
        if (!this.bared.get(this.index(x, z))) {
            return true;
        }
        int y = this.plot.ground(x, z, (h, s) -> this.what != What.CLEARED && this.woods.mine().test(x, h, z));
        if (this.what != What.CLEARED) {
            Bed bed = new Bed(this.of, OldWorld.backX(this.site.turn, x - this.site.x, z - this.site.z), OldWorld.backZ(this.site.turn, x - this.site.x, z - this.site.z), y - this.site.y);
            if (bed.away() < TREE_OFF || bed.way()) {
                return true;
            }
        }
        for (int dx = -TREE_APART; dx <= TREE_APART; dx++) {
            for (int dz = -TREE_APART; dz <= TREE_APART; dz++) {
                for (int up = 0; up <= 3; up++) {
                    if (this.plot.kind(this.plot.at(x + dx, y + up, z + dz)) == Plot.TRUNK) {
                        return true;
                    }
                }
            }
        }
        String on = this.plot.name(this.plot.at(x, y, z));
        List<Surroundings.Wood<S>> fit = new ArrayList<>(this.land.trees());
        fit.removeIf(w -> !w.on().equals(on));
        if (fit.isEmpty() || this.plot.kind(this.plot.at(x, y + 1, z)) == Plot.WATER) {
            return true;
        }
        Woods.Tree<S> tree = fit.get((int) (at.which() * fit.size())).tree();
        if (this.woods.plant(tree, x, y, z, at.turn()) && this.sky == Weather.SNOW) {
            BitSet seen = new BitSet();
            for (int[] c : tree.at()) {
                if (!seen.get((c[0] + 32) * 64 + c[2] + 32)) {
                    seen.set((c[0] + 32) * 64 + c[2] + 32);
                    this.snow(x + OldWorld.turnX(at.turn(), c[0], c[2]), z + OldWorld.turnZ(at.turn(), c[0], c[2]), 0.0);
                }
            }
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------------------------ taken down
    /** How many blocks of the column (x, z) are neither the find's nor the land's: somebody's. A torch left in it is not counted. */
    public static <S> int foreign(Plot<S> plot, Carving of, OldWorld.Site site, int x, int z) {
        int lx = OldWorld.backX(site.turn, x - site.x, z - site.z);
        int lz = OldWorld.backZ(site.turn, x - site.x, z - site.z);
        Bed bed = of.away(lx, lz) == 0.0 ? new Bed(of, lx, lz, Bed.LEVEL) : null;
        Woods.Mine mine = mine(plot, of, site);
        int n = 0;
        for (int y = plot.top(x, z); y >= site.y + of.y0; y--) {
            S s = plot.at(x, y, z);
            if (plot.kind(s) != Plot.MADE || mine.test(x, y, z) || Surroundings.torch(plot.name(s))) {
                continue;
            }
            // but for the stones strewn on the ground, its path, and what the walls stand on
            String name = plot.name(s);
            boolean its = bed != null ? weathered(bed.carried(y - site.y), name) : strewn(of, site, x, z, name) || weathered(new Bed(of, lx, lz, y - site.y).floor(), name);
            n += its ? 0 : 1;
        }
        return n;
    }

    /** Whether the block {@code name} is what became of {@code own}, a state of the find's ("": none), in any weather. */
    private static boolean weathered(String own, String name) {
        if (own.isEmpty()) {
            return false;
        }
        String dry = name(Weather.SAND.of(own));
        return name.equals(name(own)) || Gilt.of(name).equals(name(own)) || name.equals(name(Weather.SNOW.of(own))) || name.equals(dry) || dry.endsWith("smooth_sandstone") && name.contains("smooth_") && name.endsWith("sandstone");
    }

    /** The ground beside the find nearest to (x, z), a little at random, so that what covers it runs into one another. */
    private Surroundings.Ground<S> beside(int x, int z) {
        Surroundings.Ground<S> best = null;
        double least = Double.MAX_VALUE;
        for (Surroundings.Ground<S> g : this.land.grounds()) {
            double d = Math.hypot(g.x() - x, g.z() - z) + 5.0 * Grain.at(this.site.seed + 51, g.x() * 31L + x, 0, g.z() * 31L + z);
            if (d < least) {
                least = d;
                best = g;
            }
        }
        return best;
    }

    /** The level the ground's top block has of nature at (x, z): as the land was made, set right by how it lies beside the find. */
    private int natural(int x, int z) {
        double off = 0.0;
        double all = 1.0 / (TELLS * TELLS);
        for (Surroundings.Ground<S> g : this.land.grounds()) {
            double d = (g.x() - x) * (double) (g.x() - x) + (g.z() - z) * (double) (g.z() - z);
            if (d < TELLS * TELLS) {
                double is = Math.max(-BELIEVED, Math.min(BELIEVED, g.level() - this.lie.at(g.x(), g.z())));
                off += is / (d + 0.5);
                all += 1.0 / (d + 0.5);
            }
        }
        return (int) Math.round(this.lie.at(x, z) + off / all);
    }

    /** What the land is made of at height {@code y} under its ground at {@code ground}: earth, then rock. */
    private S under(int x, int z, int ground, int y) {
        if (y <= ground - EARTH) {
            return this.rock(y);
        }
        Surroundings.Ground<S> beside = this.beside(x, z);
        return beside == null ? this.land.soil() : beside.soil();
    }

    private S rock(int y) {
        return this.plot.of(y < 0 ? "minecraft:deepslate" : "minecraft:stone", 0);
    }

    private void clear(int x, int z, int lx, int lz) {
        double away = this.of.away(lx, lz);
        Woods.Mine mine = this.woods.mine();
        int base = this.site.y;
        if (away > ONCE) {
            // what reaches out over the untouched land, and what was dug out under it
            int ground = this.plot.ground(x, z, (y, s) -> mine.test(x, y, z));
            for (int y = base + this.of.y0 + this.of.ny; y >= base + this.of.y0; y--) {
                if (this.of.block(lx, y - base, lz).isEmpty()) {
                    continue;
                }
                if (y > ground && mine.test(x, y, z)) {
                    this.plot.set(x, y, z, this.plot.of(Sculpture.AIR, 0));
                } else if (y < ground) {
                    this.set(x, y, z, this.under(x, z, ground, y));
                }
            }
            return;
        }
        boolean foot = away == 0.0;
        int now = this.plot.ground(x, z, (y, s) -> mine.test(x, y, z) || foot && this.plot.kind(s) == Plot.MADE);
        int to = this.natural(x, z);
        // the slopes round it went up or down a block with every block away: what lies between them was never touched, nor is it now
        if (!foot && (Math.abs(now - base - Bed.LEVEL) < (int) away - 1 || Math.abs(now - to) <= 1)) {
            to = now;
        }
        String was = this.plot.name(this.plot.at(x, now, z));
        boolean strewn = !foot && strewn(this.of, this.site, x, z, was);
        boolean moved = foot || now != to;
        if (moved) {
            this.bare(x, now + 1, z);
            this.bared.set(this.index(x, z));
        }
        Surroundings.Ground<S> beside = this.beside(x, z);
        S turf = beside == null ? this.land.turf() : beside.turf();
        S soil = beside == null ? this.land.soil() : beside.soil();
        boolean wet = beside != null && beside.wet();
        S air = this.plot.of(Sculpture.AIR, 0);
        int low = Math.min(Math.min(now, to), base + this.of.y0) - 1;
        for (int y = Math.max(this.plot.top(x, z), to); y >= low; y--) {
            S s = this.plot.at(x, y, z);
            int kind = this.plot.kind(s);
            boolean own = mine.test(x, y, z) || foot && kind == Plot.MADE;
            if (y > to) {
                boolean lands = !own && (kind == Plot.TRUNK || kind == Plot.LEAVES || kind == Plot.SNOW || kind == Plot.PLANT && !moved);
                S next = y <= WATER && wet ? this.plot.of("minecraft:water", 0) : air;
                if (kind != Plot.AIR && !lands || y <= WATER && wet) {
                    this.set(x, y, z, next);
                }
            } else if (y == to) {
                if (moved || strewn || own) {
                    this.set(x, y, z, turf);
                }
            } else if (own || y > now || strewn && y == now || !this.of.block(lx, y - base, lz).isEmpty()) {
                this.set(x, y, z, y > to - EARTH ? soil : this.rock(y));
            }
        }
        this.loose(x, z);
        if ((moved || strewn) && this.plot.kind(this.plot.at(x, to + 1, z)) == Plot.AIR) {
            this.sprout(x, to, z);
        }
        this.snow(x, z, 0.0);
    }

    /** The land's heights as it was made, every few blocks and evenly between them (the level of its top block). */
    public static final class Lie {
        private static final int STEP = 4;
        private final int x0;
        private final int z0;
        private final int nx;
        private final int[] top;

        private Lie(int x0, int z0, int nx, int[] top) {
            this.x0 = x0;
            this.z0 = z0;
            this.nx = nx;
            this.top = top;
        }

        /** Of the land {@code site} stands on and round it: hundreds of heights, each dear to work out. */
        public static Lie of(OldWorld.Land land, OldWorld.Site site) {
            int x0 = Math.floorDiv(site.x0 - Carving.YARD, STEP);
            int z0 = Math.floorDiv(site.z0 - Carving.YARD, STEP);
            int nx = Math.floorDiv(site.x1 + Carving.YARD, STEP) + 2 - x0;
            int nz = Math.floorDiv(site.z1 + Carving.YARD, STEP) + 2 - z0;
            int[] top = new int[nx * nz];
            for (int i = 0; i < top.length; i++) {
                top[i] = land.height((x0 + i % nx) * STEP, (z0 + i / nx) * STEP) - 1;
            }
            return new Lie(x0, z0, nx, top);
        }

        double at(int x, int z) {
            int i = Math.max(0, Math.min(this.nx - 2, Math.floorDiv(x, STEP) - this.x0));
            int k = Math.max(0, Math.min(this.top.length / this.nx - 2, Math.floorDiv(z, STEP) - this.z0));
            double u = x / (double) STEP - this.x0 - i;
            double v = z / (double) STEP - this.z0 - k;
            int a = i + this.nx * k;
            return (this.top[a] * (1.0 - u) + this.top[a + 1] * u) * (1.0 - v) + (this.top[a + this.nx] * (1.0 - u) + this.top[a + this.nx + 1] * u) * v;
        }
    }
}
