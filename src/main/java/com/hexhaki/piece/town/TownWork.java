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

import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.Grain;
import com.hexhaki.piece.ruin.Plot;
import com.hexhaki.piece.ruin.Sculpture;
import com.hexhaki.piece.ruin.Surroundings;
import com.hexhaki.piece.ruin.Weather;
import com.hexhaki.piece.ruin.Woods;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A town (town/TownPlan) put up on its land, column by column, in any order (pure: ruin/Plot holds the blocks). The trees in its way come down
 * whole; where another town stood, all of that goes and the land under it is as it was made. A column of the land's own beside the town is cut
 * or filled no more than a street needs, and what grew there grows there again.
 */
public final class TownWork<S> {
    /** What stood here before: the columns it takes up, and the level of the ground as it was made under it (its top block). */
    public interface Old {
        boolean within(int x, int z);

        int lies(int x, int z);

        /** How deep it was dug there. */
        int low(int x, int z);

        Old NONE = new Old() {
            @Override
            public boolean within(int x, int z) {
                return false;
            }

            @Override
            public int lies(int x, int z) {
                return 0;
            }

            @Override
            public int low(int x, int z) {
                return 0;
            }
        };
    }

    /** What is left as it lies whatever the plan has there: somebody's own works, a find of the old world. */
    public interface Keep {
        Keep NONE = (x, z) -> false;

        boolean test(int x, int z);
    }

    /** How near a street or a wall no tree of the land's own is left standing. */
    private static final int TREE_OFF = 3;
    private static final int WATER = 62;

    private final Plot<S> plot;
    private final TownPlan plan;
    private final Old old;
    private final Surroundings<S> land;
    private final Keep keep;
    private final Weather sky;
    private final Woods<S> woods;
    private final Map<String, S> states = new HashMap<>();
    private final Map<Long, List<TownPlan.Lot>> lots = new HashMap<>();
    private final List<int[]> stores = new ArrayList<>();
    private final S air;

    /** {@code land}: the land round it, looked over. */
    public TownWork(Plot<S> plot, TownPlan plan, Old old, Surroundings<S> land) {
        this(plot, plan, old, land, land.weather(), Keep.NONE);
    }

    /** The same under {@code sky}, one for the whole town however little of the land has been looked over, and but for what it is to keep. */
    public TownWork(Plot<S> plot, TownPlan plan, Old old, Surroundings<S> land, Weather sky, Keep keep) {
        this.plot = plot;
        this.plan = plan;
        this.old = old;
        this.land = land;
        this.sky = sky;
        this.keep = keep;
        this.woods = new Woods<>(plot, this::mine);
        for (TownPlan.Lot l : plan.lots) {
            if (kept(l, keep)) {
                continue;
            }
            for (int cx = l.x0 >> 4; cx <= l.x1 >> 4; cx++) {
                for (int cz = l.z0 >> 4; cz <= l.z1 >> 4; cz++) {
                    this.lots.computeIfAbsent(Plot.key(cx, cz), k -> new ArrayList<>()).add(l);
                }
            }
        }
        this.air = plot.of(Sculpture.AIR, 0);
    }

    /** How near a town's middle players' own building keeps it from being built at all (blocks), and how much of it may be left out for it. */
    private static final int SQUARE = 8;
    private static final double LEFT_OUT = 0.35;

    /** Why {@code plan} cannot stand round what players have put up ({@code keep}: those columns and the land round them); empty: it can. */
    public static String full(TownPlan plan, java.util.Set<Long> keep) {
        for (int dx = -SQUARE; dx <= SQUARE; dx++) {
            for (int dz = -SQUARE; dz <= SQUARE; dz++) {
                if (keep.contains(Plot.key(plan.midX + dx, plan.midZ + dz))) {
                    return "its square is built on";
                }
            }
        }
        long out = keep.isEmpty() ? 0 : plan.lots.stream().filter(l -> kept(l, (x, z) -> keep.contains(Plot.key(x, z)))).count();
        return out > plan.lots.size() * LEFT_OUT ? "too much has been built there" : "";
    }

    /** Whether {@code l} would stand on any of what is to be kept: it is left out whole then. */
    public static boolean kept(TownPlan.Lot l, Keep keep) {
        if (keep == Keep.NONE) {
            return false;
        }
        for (int x = l.x0; x <= l.x1; x++) {
            for (int z = l.z0; z <= l.z1; z++) {
                if (keep.test(x, z)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Whether what the plan has in the chunk (cx, cz) stands there already: 1, 0 if it does not, -1 if the plan has nothing to tell it by there. */
    public int stands(int cx, int cz) {
        int all = 0;
        int same = 0;
        for (int x = cx * 16; x < cx * 16 + 16; x++) {
            for (int z = cz * 16; z < cz * 16 + 16; z++) {
                boolean over = false;
                for (TownPlan.Lot l : this.lots.getOrDefault(Plot.key(cx, cz), List.of())) {
                    for (int y = l.y + l.of.y0; l.over(x, z) && y < l.y + l.of.y0 + l.of.ny; y++) {
                        String s = l.block(x, y, z);
                        if (!s.isEmpty() && !s.equals(Sculpture.AIR) && !s.startsWith("#")) {
                            over = true;
                            all++;
                            same += this.plot.name(this.plot.at(x, y, z)).equals(this.plot.name(this.state(s, l.turn))) ? 1 : 0;
                        }
                    }
                }
                byte what = this.plan.what(x, z);
                String of = over || what == TownPlan.WILD || what == TownPlan.BRIDGE || this.keep.test(x, z) ? "" : this.plan.paving(x, z);
                if (!of.isEmpty()) {
                    all++;
                    same += this.plot.name(this.plot.at(x, this.plan.level(x, z), z)).equals(this.plot.name(this.state(of, 0))) ? 1 : 0;
                }
            }
        }
        return all < 8 ? -1 : same * 2 > all ? 1 : 0;
    }

    /** What of the timber at a place is the town's. */
    private boolean mine(int x, int y, int z) {
        for (TownPlan.Lot l : this.lots.getOrDefault(Plot.key(x >> 4, z >> 4), List.of())) {
            if (l.over(x, z) && !l.block(x, y, z).isEmpty() && !l.block(x, y, z).equals(Sculpture.AIR)) {
                return true;
            }
        }
        return this.old.within(x, z);
    }

    /** The chests and barrels set since the last time it was asked. */
    public List<int[]> stores() {
        List<int[]> out = new ArrayList<>(this.stores);
        this.stores.clear();
        return out;
    }

    private S state(String text, int turn) {
        return this.states.computeIfAbsent(text + turn, t -> {
            String here = this.sky.of(text);
            return here.isEmpty() ? this.air : this.plot.of(here, turn);
        });
    }

    private void set(int x, int y, int z, S to) {
        S is = this.plot.at(x, y, z);
        if (is.equals(to)) {
            return;
        }
        if (this.plot.kind(is) == Plot.TRUNK && !this.mine(x, y, z)) {
            this.woods.fell(x, y, z);
        }
        this.plot.set(x, y, z, to);
    }

    /** The column (x, z) as it is to be; true if anything of it changed. */
    public boolean column(int x, int z) {
        if (this.keep.test(x, z)) {
            return false;
        }
        byte what = this.plan.what(x, z);
        boolean was = this.old.within(x, z);
        List<TownPlan.Lot> over = new ArrayList<>(2);
        for (TownPlan.Lot l : this.lots.getOrDefault(Plot.key(x >> 4, z >> 4), List.of())) {
            if (l.over(x, z)) {
                over.add(l);
            }
        }
        int lies = was ? this.old.lies(x, z) : this.plot.ground(x, z);
        boolean wet = this.plot.kind(this.plot.at(x, lies + 1, z)) == Plot.WATER;
        boolean laid = what != TownPlan.WILD && what != TownPlan.BRIDGE;
        int want = laid ? this.plan.level(x, z) : wet ? lies : this.plan.bank(x, z, lies);
        boolean near = laid || this.plan.by(x, z, TREE_OFF);
        if (!was && !near && want == lies && over.isEmpty()) {
            return false;
        }
        S top = this.plot.at(x, lies, z);
        boolean plain = !was && this.plot.kind(top) == Plot.GROUND && !wet;
        S turf = plain ? top : this.land.turf();
        S soil = plain ? this.land.under(this.plot.name(top), this.plot.at(x, lies - 1, z)) : this.land.soil();
        this.clear(x, z, lies, want, was, laid || !over.isEmpty() || what == TownPlan.BRIDGE, near, wet && !laid);
        this.ground(x, z, lies, want, was, what, wet, turf, soil);
        if (what == TownPlan.BRIDGE) {
            this.bridge(x, z, lies);
        } else if (laid) {
            this.pave(x, z, want);
        }
        boolean built = false;
        for (TownPlan.Lot l : over) {
            built |= this.raise(l, x, z, want, lies, turf);
        }
        if (what == TownPlan.WILD && !wet && !built && (was || want != lies || near) && this.plot.kind(this.plot.at(x, want + 1, z)) == Plot.AIR) {
            S own = this.land.plant(this.plot.name(this.plot.at(x, want, z)), Grain.at(this.plan.seed + 71, x, 0, z), Grain.at(this.plan.seed + 71, x, 1, z));
            if (own != null) {
                this.plot.set(x, want + 1, z, own);
            }
        }
        this.snow(x, z);
        return true;
    }

    /** What stands over the level {@code want} gone: all of it where the town is to stand, else what is cut away and the trees too near. */
    private void clear(int x, int z, int lies, int want, boolean was, boolean all, boolean near, boolean wet) {
        int top = this.plot.top(x, z);
        if (was || all) {
            for (int y = top; y > want; y--) {
                S is = this.plot.at(x, y, z);
                int kind = this.plot.kind(is);
                if (was && (kind == Plot.TRUNK || kind == Plot.LEAVES)) {
                    this.beside(x, y, z);
                }
                if (kind != Plot.AIR && !(wet && kind == Plot.WATER)) {
                    this.set(x, y, z, this.air);
                }
            }
            return;
        }
        if (near || want != lies) {
            for (int y = lies + 1; y <= lies + 3; y++) {
                int kind = this.plot.kind(this.plot.at(x, y, z));
                if (kind == Plot.TRUNK && !this.mine(x, y, z)) {
                    this.woods.fell(x, y, z);
                } else if (want != lies && (kind == Plot.PLANT || kind == Plot.SNOW)) {
                    this.plot.set(x, y, z, this.air);
                }
            }
        }
        for (int y = lies; y > want; y--) {
            this.set(x, y, z, this.air);
        }
    }

    /** A tree of the land's own that reaches in among what stood here comes down whole, as any other in the way. */
    private void beside(int x, int y, int z) {
        for (int k = 0; k < 27; k++) {
            int px = x + k % 3 - 1;
            int py = y + k / 3 % 3 - 1;
            int pz = z + k / 9 - 1;
            if (!this.old.within(px, pz) && this.plot.kind(this.plot.at(px, py, pz)) == Plot.TRUNK && !this.mine(px, py, pz)) {
                this.woods.fell(px, py, pz);
            }
        }
    }

    /** The ground up to the level {@code want}: earth, or stone where a quay stands in the sea; no hollow left under it. */
    private void ground(int x, int z, int lies, int want, boolean was, byte what, boolean wet, S turf, S soil) {
        if (what == TownPlan.BRIDGE) {
            return;
        }
        boolean stone = what == TownPlan.QUAY && (wet || this.plan.edge(x, z)) || what == TownPlan.PAD && wet;
        S fill = stone ? this.state(this.plan.look.paving()[0], 0) : soil;
        int low = was ? Math.min(want, this.old.low(x, z)) : Math.min(lies + 1, what == TownPlan.WILD ? want + 1 : want - 3);
        for (int y = low; y <= want; y++) {
            int kind = this.plot.kind(this.plot.at(x, y, z));
            if (y > lies || kind != Plot.GROUND && kind != Plot.WILD) {
                if (y < want || !wet) {
                    this.set(x, y, z, y == want && !stone ? turf : fill);
                } else if (what != TownPlan.WILD) {
                    this.set(x, y, z, fill);
                }
            }
        }
        if (want < lies || was) {
            this.set(x, want, z, turf);
        }
    }

    private void pave(int x, int z, int want) {
        String of = this.plan.paving(x, z);
        if (of.isEmpty()) {
            return;
        }
        this.set(x, want, z, this.state(of, 0));
        String step = this.plan.step(x, z);
        if (!step.isEmpty()) {
            this.set(x, want + 1, z, this.state(step, 0));
        }
    }

    private boolean rail(int x, int z, int y) {
        return this.plan.what(x, z) == TownPlan.BRIDGE && this.plan.edge(x, z) && this.plan.level(x, z) == y;
    }

    /** The road's own bridge: planks on posts, a rail at both sides. */
    private void bridge(int x, int z, int lies) {
        int y = this.plan.level(x, z);
        String t = "minecraft:" + this.plan.look.timber;
        boolean edge = this.plan.edge(x, z);
        this.set(x, y, z, this.state(edge ? "minecraft:stripped_" + this.plan.look.timber + "_wood[axis=y]" : "minecraft:" + this.plan.look.trim + "_planks", 0));
        String step = this.plan.step(x, z);
        if (edge) {
            this.set(x, y + 1, z, this.state(t + "_fence[east=" + this.rail(x + 1, z, y) + ",north=" + this.rail(x, z - 1, y) + ",south=" + this.rail(x, z + 1, y)
                + ",west=" + this.rail(x - 1, z, y) + "]", 0));
            if (Math.floorMod(x + z, 6) == 0) {
                for (int d = y - 1; d > lies; d--) {
                    this.set(x, d, z, this.state(t + "_log[axis=y]", 0));
                }
            }
        } else if (!step.isEmpty()) {
            this.set(x, y + 1, z, this.state(step, 0));
        }
    }

    /** What {@code l} has in the column, its lowest block carried down to the ground. */
    private boolean raise(TownPlan.Lot l, int x, int z, int want, int lies, S turf) {
        Carving of = l.of;
        boolean foot = l.foot(x, z);
        String under = "";
        int first = Integer.MAX_VALUE;
        boolean any = false;
        for (int y = l.y + of.y0; y < l.y + of.y0 + of.ny; y++) {
            String s = l.block(x, y, z);
            if (s.isEmpty()) {
                continue;
            }
            if (s.equals(Sculpture.AIR)) {
                if (y > want || foot) {
                    this.set(x, y, z, this.air);
                }
                continue;
            }
            if (s.startsWith("#")) {
                this.set(x, y, z, turf);
                continue;
            }
            any = true;
            if (first == Integer.MAX_VALUE) {
                first = y;
                under = s;
            }
            this.set(x, y, z, this.state(s, l.turn));
            if (s.startsWith("minecraft:chest") || s.startsWith("minecraft:barrel")) {
                this.stores.add(new int[] {x, y, z});
            }
        }
        if (foot && first != Integer.MAX_VALUE && first > lies + 1 && (l.wet || first > want + 1)) {
            boolean post = under.contains("_log") || under.indexOf('[') < 0;
            S down = this.state(post ? under : this.plan.look.paving()[1], l.turn);
            for (int y = first - 1; y > (l.wet ? lies : want); y--) {
                this.set(x, y, z, down);
            }
        }
        return any;
    }

    /** Snow on whatever has the sky over it, where it lies on the land. */
    private void snow(int x, int z) {
        if (this.sky != Weather.SNOW) {
            return;
        }
        int y = this.plot.top(x, z);
        S s = this.plot.at(x, y, z);
        int kind = this.plot.kind(s);
        if (kind == Plot.SNOW || kind == Plot.WATER || kind == Plot.AIR || y < WATER || !this.plot.bears(x, y, z)) {
            return;
        }
        this.plot.set(x, y + 1, z, this.plot.of("minecraft:snow[layers=1]", 0));
        if (this.plot.name(s).equals("minecraft:grass_block")) {
            this.plot.set(x, y, z, this.plot.of("minecraft:grass_block[snowy=true]", 0));
        }
    }
}
