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

import com.hexhaki.piece.ruin.Grain;
import com.hexhaki.piece.ruin.Mason;
import com.hexhaki.piece.ruin.Sculpture;
import com.hexhaki.piece.ruin.Stone;

/**
 * A town's house (pure), its front to the south: a stone foot, storeys of timber with the walls set back between the posts, the upper ones
 * out over the street on brackets, a steep roof with an overhang, a chimney. Its size, its storeys, which way its roof runs and what it has
 * at its front are its seed's; its stone, plaster, timber and roof are the town's ({@link Look}).
 *
 * <p>Worked in its own way: x along the front, z from the front (0) to the back, y 0 the first level over the floor.
 */
public final class House {
    /** What a whole town is built of: one stone, one plaster, one timber, one roof, one colour that stands out. */
    public enum Look {
        /** White plaster between dark timbers under roofs of brick. */
        ROSE(Stone.GREY, new String[] {"calcite", "smooth_quartz", "diorite"}, new int[] {62, 30, 8}, "dark_oak", "spruce", new String[] {"brick", "granite"}, new int[] {84, 16},
            "bricks", "warped", "red", "red_tulip"),
        /** Cream plaster between pale timbers under roofs of slate. */
        SLATE(Stone.DARK, new String[] {"smooth_sandstone", "sandstone", "end_stone"}, new int[] {80, 12, 8}, "spruce", "oak", new String[] {"deepslate_tile", "deepslate_brick", "cobbled_deepslate"},
            new int[] {68, 22, 10}, "deepslate_tiles", "mangrove", "blue", "cornflower"),
        /** Sun-bleached walls between ship's timbers under green copper. */
        COPPER(Stone.PALE, new String[] {"white_terracotta", "smooth_sandstone"}, new int[] {86, 14}, "oak", "spruce", new String[] {"waxed_weathered_cut_copper", "waxed_oxidized_cut_copper"},
            new int[] {60, 40}, "waxed_weathered_cut_copper", "dark_oak", "yellow", "dandelion");

        /** One of its roof's tiles and of its plaster, by {@code roll} (0 to 1). */
        String tile(double roll) {
            return share(this.roof, this.roofShares, roll);
        }

        String plaster(double roll) {
            return share(this.fill, this.shares, roll);
        }

        /** What its streets are paved with: their edges, then three to mix. */
        String[] paving() {
            return switch (this) {
                case ROSE -> new String[] {"minecraft:stone_bricks", "minecraft:cobblestone", "minecraft:andesite", "minecraft:stone_bricks"};
                case SLATE -> new String[] {"minecraft:polished_andesite", "minecraft:cobblestone", "minecraft:andesite", "minecraft:cobbled_deepslate"};
                case COPPER -> new String[] {"minecraft:cut_sandstone", "minecraft:smooth_sandstone", "minecraft:sandstone", "minecraft:end_stone_bricks"};
            };
        }

        /** The steps in them. */
        String step() {
            return this == COPPER ? "minecraft:sandstone_stairs" : "minecraft:cobblestone_stairs";
        }

        /** The awnings' other stripe. */
        String awning() {
            return switch (this) {
                case ROSE -> "mangrove";
                case SLATE -> "prismarine_brick";
                case COPPER -> "waxed_cut_copper";
            };
        }

        final Stone foot;
        final String[] fill;
        final int[] shares;
        final String timber;
        final String trim;
        final String[] roof;
        final int[] roofShares;
        final String ridge;
        final String shutter;
        final String cloth;
        final String flower;

        Look(Stone foot, String[] fill, int[] shares, String timber, String trim, String[] roof, int[] roofShares, String ridge, String shutter, String cloth, String flower) {
            this.foot = foot;
            this.fill = fill;
            this.shares = shares;
            this.timber = timber;
            this.trim = trim;
            this.roof = roof;
            this.roofShares = roofShares;
            this.ridge = ridge;
            this.shutter = shutter;
            this.cloth = cloth;
            this.flower = flower;
        }
    }

    /** Whose house it is: how large, how high, which way its roof runs, its front (0, null: its seed's). */
    public enum Kind {
        HOME(0, 0, 0, null, null),
        INN(15, 11, 3, false, Front.BALCONY),
        SMITHY(9, 9, 2, true, Front.PLAIN),
        STORE(11, 9, 2, false, Front.SHOP),
        DOCTOR(9, 9, 2, true, Front.ORIEL),
        BAKERY(9, 9, 2, true, Front.SHOP),
        SHIPWRIGHT(13, 11, 2, true, Front.SHOP),
        WAREHOUSE(11, 15, 2, true, Front.PLAIN),
        FARM(13, 9, 1, false, Front.PLAIN),
        MAYOR(17, 11, 2, false, Front.BALCONY),
        NOBLE(15, 11, 3, false, Front.TURRET);

        final int w;
        final int d;
        final int storeys;
        final Boolean gable;
        final Front front;

        Kind(int w, int d, int storeys, Boolean gable, Front front) {
            this.w = w;
            this.d = d;
            this.storeys = storeys;
            this.gable = gable;
            this.front = front;
        }
    }

    /** What a bay between two posts holds. */
    private enum Bay {
        BLANK, WINDOW, DOOR, SHOP, BRACED
    }

    /** What sets one front apart from the next. */
    enum Front {
        PLAIN, SHOP, BALCONY, ORIEL, TURRET
    }

    /** From one floor to the next. */
    static final int HIGH = 5;

    private final Kind kind;
    private final Look look;
    private final long seed;
    private final Mason m;
    private final int w;
    private final int d;
    private final int storeys;
    private final boolean gable;
    private final int jetty;
    private final Front front;

    private House(Kind kind, Look look, long seed, Sculpture into) {
        this.kind = kind;
        this.look = look;
        this.seed = seed;
        boolean own = kind.w == 0;
        this.w = own ? new int[] {7, 9, 9, 11}[this.pick(1, 4)] : kind.w;
        this.d = own ? new int[] {9, 9, 11}[this.pick(2, 3)] : kind.d;
        this.storeys = own ? this.pick(3, 5) < 3 ? 2 : 3 : kind.storeys;
        this.gable = own ? this.w <= 9 && this.pick(4, 5) < 3 : kind.gable;
        this.front = own ? Front.values()[this.pick(8, 5)] : kind.front;
        this.jetty = this.front == Front.BALCONY || this.front == Front.TURRET || this.storeys < 2 || kind == Kind.WAREHOUSE ? 0 : this.front == Front.SHOP || this.pick(5, 4) < 2 ? 1 : 0;
        this.m = Mason.on(into, seed, look.foot).at(this.w / 2, 0, this.d / 2, 2);
    }

    /** Someone's home of {@code look}, no two alike. */
    public static Sculpture of(Look look, long seed) {
        return of(Kind.HOME, look, seed);
    }

    public static Sculpture of(Kind kind, Look look, long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.0);
        new House(kind, look, seed, s).build();
        return s;
    }

    private int pick(int what, int of) {
        return (int) (Grain.at(this.seed, 71 * what, 5, 9) * of);
    }

    /** One of {@code of} by its share, laid in patches. */
    private static String share(String[] of, int[] shares, double roll) {
        int total = 0;
        for (int s : shares) {
            total += s;
        }
        double at = roll * total;
        for (int i = 0; i < of.length; i++) {
            at -= shares[i];
            if (at < 0) {
                return of[i];
            }
        }
        return of[0];
    }

    private String plaster(Mason f, int x, int y) {
        return share(this.look.fill, this.look.shares, f.luck(x, y, 1, 21));
    }

    private String log(char axis) {
        return "stripped_" + this.look.timber + "_log[axis=" + axis + "]";
    }

    private String trap(String facing, boolean top, boolean open) {
        return this.look.trim + "_trapdoor[facing=" + facing + ",half=" + (top ? "top" : "bottom") + ",open=" + open + "]";
    }

    private String shutter() {
        return this.look.shutter + "_trapdoor[facing=north,half=bottom,open=true]";
    }

    private String stairs(String of, String facing, boolean top) {
        return of + "_stairs[facing=" + facing + ",half=" + (top ? "top" : "bottom") + "]";
    }

    /** The posts of a side {@code n} long: one at each end, the rest three or four apart. */
    static int[] posts(int n) {
        int bays = Math.max(1, (int) Math.round((n - 1) / 3.7));
        int[] at = new int[bays + 1];
        for (int i = 0; i <= bays; i++) {
            at[i] = (int) Math.round(i * (n - 1) / (double) bays);
        }
        return at;
    }

    private void build() {
        int w1 = this.w - 1;
        int d1 = this.d - 1;
        // under it: down to whatever the ground is, and a plinth to stand on
        this.m.box(0, -5, 0, w1, -2, d1).walls(0, -1, 0, w1, -1, d1);
        for (int x = 1; x < w1; x++) {
            for (int z = 1; z < d1; z++) {
                this.m.raw(x, -1, z, this.m.luck(x, 0, z, 3) < 0.7 ? this.look.trim + "_planks" : "oak_planks");
            }
        }
        int y = 0;
        int front = 0;
        for (int storey = 0; storey < this.storeys; storey++) {
            int h = HIGH;
            if (storey == 1) {
                front -= this.jetty;
            }
            this.storey(storey, y, h, front);
            y += h;
        }
        if (this.gable) {
            this.roof(this.m.at(0, y, front, 0), this.w, this.d - front);
        } else {
            this.roof(this.m.at(w1, y, front, 1), this.d - front, this.w);
            this.dormers(y, front);
        }
        this.chimney(y);
        this.step();
        if (this.front == Front.TURRET) {
            this.turret(y);
        }
        this.inside(front);
        this.trade(y);
    }

    private int doorBay(int bays) {
        if (this.kind == Kind.INN || this.kind == Kind.MAYOR || this.kind == Kind.SHIPWRIGHT || this.kind == Kind.NOBLE) {
            return (bays - 1) / 2;
        }
        return this.pick(6, bays);
    }

    /** Where along the front its door is: never against a side wall. */
    private int door() {
        int[] posts = posts(this.w);
        int bay = this.doorBay(posts.length - 1);
        return Math.max(2, Math.min(this.w - 3, posts[bay] + 1 + (posts[bay + 1] - posts[bay] - 2) / 2));
    }

    /** The hearth is on the door's side of the house, the stair on the other. */
    private boolean hearthLeft() {
        return this.door() == this.w / 2 ? this.pick(7, 2) == 0 : this.door() < this.w / 2;
    }

    private void storey(int storey, int y, int h, int front) {
        int w1 = this.w - 1;
        int d1 = this.d - 1;
        this.m.clear(1, y, front + 1, w1 - 1, y + h - 2, d1 - 1);
        for (int x = 1; x < w1; x++) {
            for (int z = front + 1; z < d1; z++) {
                this.m.raw(x, y + h - 1, z, this.m.luck(x, y, z, 3) < 0.75 ? this.look.trim + "_planks" : "oak_planks");
            }
        }
        this.side(this.m.at(0, y, front, 0), this.w, h, storey, 0);
        this.side(this.m.at(w1, y, front, 1), this.d - front, h, storey, 1);
        this.side(this.m.at(w1, y, d1, 2), this.w, h, storey, 2);
        this.side(this.m.at(0, y, d1, 3), this.d - front, h, storey, 3);
        if (storey == 1 && this.jetty > 0) { // the brackets it leans out on, and the ends of its beams between them
            for (int x = 0; x < this.w; x++) {
                boolean post = java.util.Arrays.binarySearch(posts(this.w), x) >= 0;
                this.m.raw(x, y - 1, front, post ? this.log('z') : this.look.timber + "_slab[type=top]");
                if (post) {
                    this.m.raw(x, y - 2, front, this.stairs(this.look.timber, "south", true));
                }
            }
        }
    }

    /**
     * One side of a storey as one stands before it: posts, beam and sill in front (z 0), the wall set back between them (z 1), whatever hangs
     * on it before them (z -1).
     */
    private void side(Mason f, int n, int h, int storey, int side) {
        int[] posts = posts(n);
        int bays = posts.length - 1;
        int door = side == 0 && storey == 0 ? this.doorBay(bays) : -1;
        for (int x = 0; x < n; x++) {
            f.raw(x, h - 1, 0, this.log('x'));
        }
        for (int p : posts) {
            for (int y = 0; y < h - 1; y++) {
                f.raw(p, y, 0, this.log('y'));
                f.raw(p, y, 1, this.plaster(f, p, y));
            }
            if (storey == 0) {
                f.b(p, 0, 0);
            }
            f.raw(p, h - 1, 0, this.log('z'));
        }
        boolean deep = storey == 0 && this.look != Look.ROSE;
        for (int i = 0; i < bays; i++) {
            int a = posts[i];
            int b = posts[i + 1];
            for (int x = a + 1; x < b; x++) {
                for (int y = 0; y < h - 1; y++) {
                    if (storey == 0 && y == 0) {
                        f.b(x, y, 1);
                        if (deep) {
                            f.st(x, y, 0, Mason.SOUTH, false);
                        } else {
                            f.b(x, y, 0);
                        }
                    } else {
                        f.raw(x, y, 1, this.plaster(f, x, y));
                        if (!deep) {
                            f.raw(x, y, 0, this.plaster(f, x, y));
                        }
                    }
                }
            }
            boolean own = side == 0 && i == this.doorBay(bays);
            this.fill(f, a, b, h, i == door ? Bay.DOOR : side == 0 && storey == 0 && this.front == Front.SHOP ? Bay.SHOP : this.bay(f, i, side, storey), storey);
            if (own && storey == 1 && this.front == Front.BALCONY) {
                this.balcony(f, a, b);
            } else if (own && storey == 1 && this.front == Front.ORIEL) {
                this.oriel(f, a, b, h);
            }
        }
    }

    private Bay bay(Mason f, int i, int side, int storey) {
        double roll = Grain.at(this.seed, 13 * i + side, 40 + storey, 3);
        if (side == 0) {
            return Bay.WINDOW;
        }
        return roll < 0.55 ? Bay.WINDOW : roll < 0.8 ? Bay.BRACED : Bay.BLANK;
    }

    /** A bay's own: from the post {@code a} to the post {@code b}. */
    private void fill(Mason f, int a, int b, int h, Bay bay, int storey) {
        int wide = b - a - 1;
        String t = this.look.timber;
        int head = h - 2;
        if (bay == Bay.WINDOW) {
            int from = wide >= 3 ? a + 2 : a + 1;
            int to = wide >= 3 ? b - 2 : b - 1;
            for (int x = from; x <= to; x++) {
                f.raw(x, 1, 1, "glass_pane").raw(x, 2, 1, "glass_pane");
                if (storey > 0 || this.look == Look.ROSE) { // set into the wall, a box of flowers before it
                    f.clear(x, 1, 0, x, 2, 0).raw(x, 0, -1, this.trap("north", true, false));
                    if (f.luck(x, 1, 0, 31) < 0.6) {
                        f.raw(x, 1, -1, "potted_" + this.look.flower);
                    }
                }
            }
            for (int y = 1; y <= 2; y++) {
                int out = storey > 0 || this.look == Look.ROSE ? -1 : 0;
                f.raw(from - 1, y, out, wide >= 3 ? this.shutter() : "").raw(to + 1, y, out, wide >= 3 ? this.shutter() : "");
            }
            if (storey == 0 && this.look != Look.ROSE) { // a hood over it
                for (int x = a + 1; x < b; x++) {
                    f.raw(x, 3, 0, x == a + 1 ? this.stairs(t, "west", true) : x == b - 1 ? this.stairs(t, "east", true) : t + "_slab[type=top]");
                }
            }
        } else if (bay == Bay.BRACED) {
            for (int k = 0; k < 2; k++) { // two braces from the feet of the posts to the middle of the beam
                int x = k == 0 ? a + 1 : b - 1;
                f.raw(x, head, 0, this.stairs(t, k == 0 ? "west" : "east", true));
                if (storey > 0) {
                    f.raw(x, 0, 0, this.stairs(t, k == 0 ? "west" : "east", false));
                }
            }
        } else if (bay == Bay.SHOP) {
            for (int x = a + 1; x < b; x++) { // a counter open to the street, a striped awning over it
                f.clear(x, 1, 0, x, 2, 1).raw(x, 0, 0, this.look.trim + "_planks").raw(x, 1, 0, x == a + 1 ? "potted_" + this.look.flower : "").raw(x, 3, 0, this.log('x'));
            }
            for (int x = a; x <= b; x++) {
                String of = (x & 1) == 0 ? "smooth_quartz" : this.look.awning();
                f.raw(x, 3, -1, this.stairs(of, "south", false)).raw(x, 2, -2, this.stairs(of, "south", false));
            }
        } else if (bay == Bay.DOOR) {
            int x = this.door();
            f.clear(a + 1, 0, 0, b - 1, h - 2, 0);
            for (int k = a + 1; k < b; k++) {
                if (k != x) {
                    f.b(k, 0, 1).raw(k, 1, 1, this.log('y')).raw(k, 2, 1, "glass_pane").st(k, 0, 0, Mason.SOUTH, false);
                }
                f.raw(k, 3, 1, this.log('x')).raw(k, 3, 0, k == a + 1 ? this.stairs(t, "west", true) : k == b - 1 ? this.stairs(t, "east", true) : t + "_slab[type=top]");
            }
            f.raw(x, 0, 1, this.look.trim + "_door[facing=south,half=lower,hinge=left,open=false]").raw(x, 1, 1, this.look.trim + "_door[facing=south,half=upper,hinge=left,open=false]")
                .raw(x, 2, 1, "glass_pane");
        }
    }

    /** A balcony on brackets over the door: a floor two deep, its rail, a glazed door out to it. */
    private void balcony(Mason f, int a, int b) {
        String t = this.look.timber;
        for (int x = a; x <= b; x++) {
            for (int z = -2; z <= -1; z++) {
                f.raw(x, -1, z, t + "_slab[type=top]");
                if (z == -2 || x == a || x == b) {
                    f.raw(x, 0, z, t + "_fence");
                }
            }
        }
        for (int x = a; x <= b; x += b - a) {
            f.raw(x, -2, -1, this.stairs(t, "south", true)).raw(x, 1, -2, "potted_" + this.look.flower);
        }
        int x = a + 1 + (b - a - 2) / 2;
        f.clear(a + 1, 0, -1, b - 1, 2, -1).clear(x, 0, 0, x, 2, 0).raw(x, 0, 1, this.look.trim + "_door[facing=south,half=lower,hinge=left,open=false]")
            .raw(x, 1, 1, this.look.trim + "_door[facing=south,half=upper,hinge=left,open=false]").raw(x, 2, 1, "glass_pane").raw(x, 2, 0, t + "_slab[type=top]");
        f.raw(x - 1, 1, -1, this.shutter()).raw(x + 1, 1, -1, this.shutter()).raw(x - 1, 0, -1, this.shutter()).raw(x + 1, 0, -1, this.shutter());
    }

    /** A window built out over the street: glass on three sides between posts, a corbel under it, a small roof over it. */
    private void oriel(Mason f, int a, int b, int h) {
        String t = this.look.timber;
        for (int x = a; x <= b; x++) {
            boolean end = x == a || x == b;
            f.raw(x, -1, -1, this.stairs(t, "south", true)).raw(x, 0, -1, end ? this.log('y') : this.look.trim + "_planks");
            for (int y = 1; y <= 2; y++) {
                f.raw(x, y, -1, end ? this.log('y') : "glass_pane");
                if (!end) {
                    f.clear(x, y, 0, x, y, 1);
                }
            }
            f.raw(x, 3, -1, this.log('x')).raw(x, 3, -2, this.stairs(this.look.roof[0], "south", false)).raw(x, 4, -1, this.stairs(this.look.roof[0], "south", false));
            f.raw(x, 0, -2, end ? "" : this.trap("north", true, false)).raw(x, 1, -2, end ? "" : "potted_" + this.look.flower);
        }
        f.raw(a - 1, 3, -1, this.stairs(this.look.roof[0], "west", false)).raw(b + 1, 3, -1, this.stairs(this.look.roof[0], "east", false));
    }

    /** A round tower on the corner away from the door, from the ground to over the roof, under a pointed cap. */
    private void turret(int eaves) {
        boolean right = this.hearthLeft();
        Mason f = this.m.at(right ? this.w - 1 : 0, 0, 0, 0);
        int top = eaves + 2;
        for (int y = -5; y <= top; y++) {
            boolean band = y == 4 || y == eaves - 1 || y == top;
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    if (Math.abs(x) == 2 && Math.abs(z) == 2) {
                        continue;
                    }
                    boolean wall = Math.abs(x) == 2 || Math.abs(z) == 2;
                    if (!wall) {
                        if (y >= 0) {
                            f.clear(x, y, z, x, y, z);
                        } else {
                            f.b(x, y, z);
                        }
                    } else if (y < 4 || band) {
                        f.b(x, y, z);
                    } else {
                        f.raw(x, y, z, Math.abs(x) == 2 && z == 0 || x == 0 ? this.plaster(f, x, y) : this.plaster(f, x, y + z));
                    }
                }
            }
        }
        for (int side = 0; side < 4; side++) {
            Mason g = f.at(0, 0, 0, side);
            for (int y = 1; y + 1 < top; y += HIGH) { // tall narrow windows, a sill under each
                g.raw(0, y, -2, "glass_pane").raw(0, y + 1, -2, "glass_pane").raw(0, y - 1, -3, this.trap("north", true, false));
            }
            for (int x = -1; x <= 1; x++) {
                g.st(x, top, -3, Mason.SOUTH, true).st(x, 4, -3, Mason.SOUTH, true).st(x, -1, -3, Mason.SOUTH, false);
            }
        }
        // the cap: eight-sided, drawn in a step at a time to a point
        int y = top + 1;
        for (int r = 3; r >= 1; r--, y++) {
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    int ax = Math.abs(x);
                    int az = Math.abs(z);
                    if (r > 1 && ax + az > r + 1) {
                        continue;
                    }
                    boolean edge = Math.max(ax, az) == r || r > 1 && ax + az == r + 1;
                    String of = share(this.look.roof, this.look.roofShares, f.luck(x, y, z, 23));
                    f.raw(x, y, z, edge ? this.stairs(of, ax >= az ? x < 0 ? "east" : "west" : z < 0 ? "south" : "north", false) : this.look.ridge);
                }
            }
        }
        f.raw(0, y, 0, this.look.ridge).raw(0, y + 1, 0, this.look.timber + "_fence").raw(0, y + 2, 0, "lightning_rod[facing=up]");
    }

    /**
     * A steep roof over {@code n} by {@code l}, its ridge along z, its ends open to the front and the back: rows of the roof's own, the edges
     * of timber, the eaves well out over the wall.
     */
    private void roof(Mason f, int n, int l) {
        String t = this.look.timber;
        int half = (n - 1) / 2;
        // the walls under its ends
        for (int end = 0; end < 2; end++) {
            Mason g = end == 0 ? f : f.at(n - 1, 0, l - 1, 2);
            for (int x = 1; x < n - 1; x++) {
                int up = Math.min(x, n - 1 - x);
                for (int y = 0; y < up; y++) {
                    g.raw(x, y, 1, this.plaster(g, x, y));
                }
            }
            for (int y = 0; y < half; y++) {
                g.raw(half, y, 0, this.log('y'));
            }
            if (half >= 4) {
                for (int x = 3; x < n - 3; x++) {
                    g.raw(x, 2, 0, this.log('x'));
                }
                g.raw(half, 2, 0, this.log('z'));
            }
            for (int k = -1; k <= 1; k += 2) { // a small window each side of the king post
                g.raw(half + k, 0, 1, "glass_pane").raw(half + k, 1, 1, "glass_pane").raw(half + 2 * k, 0, 0, this.trap("north", false, true));
            }
        }
        for (int z = -1; z <= l; z++) {
            boolean verge = z == -1 || z == l;
            for (int i = -2; i <= half; i++) {
                int y = i;
                for (int s = 0; s < 2; s++) {
                    int x = s == 0 ? i : n - 1 - i;
                    String to = s == 0 ? "east" : "west";
                    String of = verge ? t : share(this.look.roof, this.look.roofShares, f.luck(x, y, z, 23));
                    if (i == half && (n & 1) == 1) {
                        f.raw(x, y - 1, z, verge ? t + "_planks" : this.look.ridge).raw(x, y, z, (verge ? t : this.look.roof[0]) + "_slab[type=bottom]");
                        continue;
                    }
                    f.raw(x, y, z, this.stairs(of, to, false));
                    if (verge) { // the edge, two deep
                        f.raw(x, y - 1, z, this.stairs(t, s == 0 ? "west" : "east", true));
                    }
                }
            }
        }
    }

    /** Windows in the slope to the street, each under a small roof of its own. */
    private void dormers(int y, int front) {
        int n = Math.max(1, (this.w - 1) / 5);
        int[] at = new int[n];
        for (int i = 0; i < n; i++) {
            at[i] = (int) Math.round((i + 0.5) * (this.w - 1) / n);
        }
        String t = this.look.timber;
        for (int c : at) {
            Mason f = this.m.at(c, y - 1, front - 1, 0); // flush with the wall under it, its ridge no higher than the roof's
            for (int x = -1; x <= 1; x++) {
                for (int z = 1; z <= 3; z++) {
                    for (int k = z == 1 ? 1 : z; k <= 3; k++) {
                        if (x == 0) {
                            f.clear(x, k, z, x, k, z);
                        } else {
                            f.raw(x, k, z, z == 1 ? this.log('y') : this.plaster(f, x, k));
                        }
                    }
                }
            }
            f.raw(0, 1, 1, this.log('x')).raw(0, 2, 1, "glass_pane").raw(0, 3, 1, "glass_pane").raw(0, 1, 0, this.trap("north", true, false));
            for (int z = 0; z <= 5; z++) {
                String of = z == 0 ? t : this.look.roof[0];
                if (z <= 3) {
                    f.raw(-2, 3, z, this.stairs(of, "east", false)).raw(2, 3, z, this.stairs(of, "west", false));
                }
                if (z <= 4) {
                    f.raw(-1, 4, z, this.stairs(of, "east", false)).raw(1, 4, z, this.stairs(of, "west", false));
                }
                f.raw(0, 4, z, z == 0 ? t + "_slab[type=top]" : t + "_planks").raw(0, 5, z, of + "_slab[type=bottom]");
            }
        }
    }

    /** The chimney on the wall away from the door: wide at the hearth, drawn in over it, two pots at the top. */
    private void chimney(int eaves) {
        boolean left = this.hearthLeft();
        Mason f = left ? this.m.at(0, 0, this.d - 1, 3) : this.m.at(this.w - 1, 0, 0, 1);
        int c = this.d / 2;
        int top = eaves + (this.gable ? 4 : (this.d + this.jetty) / 2 + 1);
        f.box(c - 1, -4, -1, c + 2, 3, -1).box(c, 4, -1, c + 1, top, -1).st(c - 1, 4, -1, Mason.EAST, false).st(c + 2, 4, -1, Mason.WEST, false);
        for (int x = c - 1; x <= c + 2; x++) {
            f.st(x, -1, -2, Mason.SOUTH, false);
        }
        for (int x = c; x <= c + 1; x++) {
            f.raw(x, top, -1, "bricks").raw(x, top + 1, -1, "flower_pot");
        }
    }

    /** The step before the door and what stands by it. */
    private void step() {
        int[] posts = posts(this.w);
        int bay = this.doorBay(posts.length - 1);
        int a = posts[bay];
        int b = posts[bay + 1];
        for (int x = a; x <= b; x++) {
            this.m.st(x, -1, -1, Mason.SOUTH, false);
        }
        this.m.raw(b, 2, -1, "lantern[hanging=true]").raw(b, 3, -1, this.look.timber + "_fence");
        int free = bay == 0 ? this.w - 2 : 1;
        this.m.raw(free, 0, -1, "barrel[facing=up]").raw(free + (bay == 0 ? -1 : 1), 0, -1, "composter").raw(free, 1, -1, "potted_" + this.look.flower);
    }

    // ------------------------------------------------------------------------------------------------------- what tells a trade from outside
    private void trade(int eaves) {
        switch (this.kind) {
            case SMITHY -> this.forge();
            case WAREHOUSE -> this.hoist(eaves);
            case MAYOR -> this.clock(eaves);
            default -> {
            }
        }
    }

    /** The smith's open forge along the wall of the hearth: a roof on posts, the fire under a hood, the anvil, the trough, iron on its hooks. */
    private void forge() {
        boolean left = this.hearthLeft();
        // x 0 the house's wall, counted outward; z from the front
        Mason f = left ? this.m.at(-1, 0, 0, 0) : this.m.at(this.w, 0, 0, 0);
        int k = left ? -1 : 1;
        String t = this.look.timber;
        String out = left ? "west" : "east";
        String in = left ? "east" : "west";
        for (int z = 0; z < this.d; z++) {
            for (int x = 0; x < 5; x++) {
                f.box(k * x, -4, z, k * x, -2, z).raw(k * x, -1, z, f.luck(x, 0, z, 5) < 0.6 ? "cobblestone" : f.luck(x, 0, z, 6) < 0.6 ? "stone_bricks" : "andesite");
            }
            for (int x = 0; x < 6; x++) { // the roof, one down for every two out
                String of = z == 0 || z == this.d - 1 ? t : share(this.look.roof, this.look.roofShares, f.luck(x, 4, z, 23));
                f.raw(k * x, 4 - (x + 1) / 2, z, of + "_slab[type=" + (x % 2 == 0 ? "bottom" : "top") + "]");
            }
        }
        for (int z = 0; z < this.d; z += (this.d - 1) / 2) {
            for (int y = 0; y < 2; y++) {
                f.raw(k * 4, y, z, this.log('y'));
            }
            f.raw(k * 3, 1, z, this.stairs(t, out, true)).b(k * 4, -1, z);
        }
        int c = this.d / 2;
        f.raw(k * 2, 0, c, "campfire[facing=" + out + ",lit=true,signal_fire=false,waterlogged=false]").b(k * 2, 0, c - 1).b(k * 2, 0, c + 1);
        f.raw(k * 3, 0, 1, "anvil[facing=north]").raw(k * 1, 0, 1, "cauldron").raw(0, 0, 1, "barrel[facing=up,open=false]").raw(0, 0, this.d - 2, "blast_furnace[facing=" + out + ",lit=true]")
            .raw(k, 0, this.d - 2, "smithing_table").raw(k * 3, 0, this.d - 2, "grindstone[face=floor,facing=" + in + "]");
        for (int z = 2; z < this.d - 1; z += 3) {
            f.raw(k * 2, 2, z, "chain[axis=y,waterlogged=false]");
        }
        f.raw(k * 4, 0, 1, "stripped_" + t + "_log[axis=z]").raw(k * 4, 0, 2, "stripped_" + t + "_log[axis=z]");
    }

    /** The warehouse's front: a gate a cart goes through, a loading door over it, the beam and the hook that lift a crate to it. */
    private void hoist(int eaves) {
        int c = this.w / 2;
        String t = this.look.timber;
        for (int y = 0; y < 4; y++) {
            for (int x = c - 1; x <= c + 1; x++) {
                this.m.clear(x, y, 0, x, y, 1);
            }
            for (int s = -1; s <= 1; s += 2) {
                this.m.raw(c + 2 * s, y, 0, this.log('y')).raw(c + 2 * s, y, 1, this.log('y')).raw(c + 2 * s, y, -1, y < 3 ? this.trap("north", false, true) : "");
            }
        }
        this.m.raw(c - 1, 3, 0, this.stairs(t, "west", true)).raw(c + 1, 3, 0, this.stairs(t, "east", true)).raw(c - 1, 3, 1, this.stairs(t, "west", true)).raw(c + 1, 3, 1, this.stairs(t, "east", true));
        for (int y = 5; y <= 7; y++) { // the loading door over it
            for (int x = c - 1; x <= c + 1; x++) {
                this.m.clear(x, y, -1, x, y, 1);
            }
            this.m.raw(c - 2, y, 0, this.log('y')).raw(c + 2, y, 0, this.log('y')).raw(c - 2, y, 1, this.log('y')).raw(c + 2, y, 1, this.log('y'));
        }
        for (int x = c - 1; x <= c + 1; x++) {
            this.m.raw(x, 5, 0, t + "_fence").raw(x, 8, 0, this.log('x'));
        }
        this.m.raw(c, eaves + 1, 0, this.log('z')).raw(c, eaves + 1, -1, this.log('z')).raw(c, eaves + 1, -2, this.log('z')).raw(c, eaves + 1, -3, this.log('z'));
        for (int y = eaves; y > 3; y--) {
            this.m.raw(c, y, -3, "chain[axis=y,waterlogged=false]");
        }
        this.m.raw(c, 3, -3, "barrel[facing=up,open=false]").raw(1, 0, -1, "barrel[facing=up,open=false]").raw(this.w - 2, 0, -1, "hay_block[axis=x]").raw(this.w - 3, 0, -1, "").raw(this.w - 2, 1, -1, "barrel[facing=north,open=false]");
    }

    /** The town's own tower, over the mayor's door: a clock to every side, the bell over it in an open lantern, a tall cap one sees from the sea. */
    private void clock(int eaves) {
        int c = this.w / 2;
        String t = this.look.timber;
        Mason f = this.m.at(c, 0, 3, 0);
        int base = eaves - 1;
        int top = eaves + 13;
        for (int y = base; y <= top; y++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    int far = Math.max(Math.abs(x), Math.abs(z));
                    boolean corner = Math.abs(x) == 3 && Math.abs(z) == 3;
                    if (far < 3) {
                        if (y > base) {
                            f.clear(x, y, z, x, y, z);
                        }
                    } else if (corner) {
                        f.b(x, y, z);
                    } else {
                        f.raw(x, y, z, this.plaster(f, x + z, y));
                    }
                }
            }
        }
        for (int side = 0; side < 4; side++) {
            Mason g = f.at(0, 0, 0, side);
            for (int x = -3; x <= 3; x++) { // a course under the clock, a cornice over it
                g.b(x, eaves + 5, -3).st(x, eaves + 5, -4, Mason.SOUTH, true).b(x, top, -3).st(x, top, -4, Mason.SOUTH, true);
            }
            g.st(4, eaves + 5, -4, Mason.SOUTH, true).st(4, top, -4, Mason.SOUTH, true);
            for (int y = eaves + 1; y <= eaves + 3; y++) {
                g.raw(0, y, -3, "glass_pane");
            }
            g.raw(-1, eaves + 2, -4, this.shutter()).raw(1, eaves + 2, -4, this.shutter()).raw(-1, eaves + 1, -4, this.shutter()).raw(1, eaves + 1, -4, this.shutter())
                .raw(0, eaves, -4, this.trap("north", true, false));
            // the dial: five across, its rim dark, its hands at the hour
            int dy = eaves + 9;
            for (int x = -2; x <= 2; x++) {
                for (int y = -2; y <= 2; y++) {
                    if (Math.abs(x) == 2 && Math.abs(y) == 2) {
                        g.raw(x, dy + y, -3, t + "_planks");
                        continue;
                    }
                    boolean rim = Math.max(Math.abs(x), Math.abs(y)) == 2;
                    boolean hand = x == 0 && y >= 0 && y < 2 || y == 0 && x == -1;
                    g.raw(x, dy + y, -3, rim ? this.look.ridge : hand ? "black_concrete" : "smooth_quartz");
                }
            }
        }
        // the bell's lantern: four posts, a rail, the cap over it
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                f.b(x, top, z);
                boolean post = Math.abs(x) == 2 && Math.abs(z) == 2;
                boolean rail = Math.max(Math.abs(x), Math.abs(z)) == 2;
                for (int y = 1; y <= 3; y++) {
                    if (post) {
                        f.raw(x, top + y, z, this.log('y'));
                    }
                }
                if (rail && !post) {
                    f.raw(x, top + 1, z, t + "_fence");
                }
                f.raw(x, top + 4, z, rail ? this.log(Math.abs(x) == 2 ? 'z' : 'x') : t + "_planks");
            }
        }
        f.raw(0, top + 3, 0, "bell[attachment=ceiling,facing=north,powered=false]");
        int y = top + 4;
        for (int r = 3; r >= 1; r--) {
            for (int k = 0; k < (r == 3 ? 1 : 2); k++, y++) {
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        boolean edge = Math.max(Math.abs(x), Math.abs(z)) == r;
                        if (edge) {
                            String of = share(this.look.roof, this.look.roofShares, f.luck(x, y, z, 23));
                            String to = Math.abs(x) >= Math.abs(z) ? x < 0 ? "east" : "west" : z < 0 ? "south" : "north";
                            f.raw(x, y, z, k == 0 && r < 3 ? this.look.ridge : this.stairs(of, to, false));
                        } else if (r < 3 || y > top + 4) {
                            f.raw(x, y, z, this.look.ridge);
                        }
                    }
                }
            }
        }
        f.raw(0, y, 0, this.look.ridge).raw(0, y + 1, 0, this.look.ridge).raw(0, y + 2, 0, t + "_fence").raw(0, y + 3, 0, "gold_block").raw(0, y + 4, 0, "lightning_rod[facing=up,powered=false,waterlogged=false]");
    }

    // ------------------------------------------------------------------------------------------------------------------- inside
    /**
     * Its rooms, every one lit and lived in: below the hearth, a table laid, stores; over it the beds; under the roof what is kept there. Worked from
     * the hearth's side (x 0 its wall) whichever side that is.
     */
    private void inside(int front) {
        boolean left = this.hearthLeft();
        int y = 0;
        for (int storey = 0; storey <= this.storeys; storey++) {
            int h = HIGH;
            Room r = new Room(left, y, 2, storey == 0 ? 2 : front + 2, this.w - 3, this.d - 3);
            if (storey == 0) {
                this.hearth();
                this.stair(r, h);
                this.ground(r);
            } else if (storey < this.storeys) {
                this.ladder(r, h, storey);
                this.bedroom(r, storey);
            } else {
                this.attic(r);
            }
            y += h;
        }
    }

    /** One storey's room: its cells from (x0, z0) to (x1, z1), its floor's level; {@link #put} counts x from the hearth's wall. */
    private final class Room {
        final boolean left;
        final int y;
        final int x0;
        final int z0;
        final int x1;
        final int z1;

        Room(boolean left, int y, int x0, int z0, int x1, int z1) {
            this.left = left;
            this.y = y;
            this.x0 = x0;
            this.z0 = z0;
            this.x1 = x1;
            this.z1 = z1;
        }

        int wide() {
            return this.x1 - this.x0 + 1;
        }

        int deep() {
            return this.z1 - this.z0 + 1;
        }

        /** {@code state} at x from the hearth's wall, z from the front: facings to "hearth" and "stair" are that wall's and the one across. */
        void put(int x, int up, int z, String state) {
            String s = state.replace("=hearth", this.left ? "=west" : "=east").replace("=stair", this.left ? "=east" : "=west");
            int at = this.left ? this.x0 + x : this.x1 - x;
            if (s.equals(Sculpture.AIR)) {
                House.this.m.clear(at, this.y + up, this.z0 + z, at, this.y + up, this.z0 + z);
            } else {
                House.this.m.raw(at, this.y + up, this.z0 + z, s);
            }
        }
    }

    /** The fire in the chimney's foot, a stone breast round it, a shelf over it. */
    private void hearth() {
        boolean left = this.hearthLeft();
        Mason f = left ? this.m.at(0, 0, this.d - 1, 3) : this.m.at(this.w - 1, 0, 0, 1);
        int c = this.d / 2;
        f.box(c - 1, 0, 0, c + 2, 3, 1).clear(c, 0, 1, c + 1, 1, 1);
        f.raw(c, 0, 0, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]").raw(c + 1, 0, 0, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]");
        f.clear(c, 1, 0, c + 1, 2, 0).st(c - 1, 2, 2, Mason.NORTH, true).st(c, 2, 2, Mason.NORTH, true).st(c + 1, 2, 2, Mason.NORTH, true).st(c + 2, 2, 2, Mason.NORTH, true);
        f.raw(c - 1, 3, 2, "candle[candles=3,lit=true,waterlogged=false]").raw(c + 2, 3, 2, "potted_" + this.look.flower);
    }

    /** The stair up from the ground floor, along the wall across from the hearth, from the front to the back; its rail over the well. */
    private void stair(Room r, int h) {
        int x = r.wide() - 1;
        String t = this.look.trim;
        for (int i = 0; i < h; i++) {
            r.put(x, i, i, t + "_stairs[facing=south,half=bottom]");
            if (i > 0) {
                r.put(x, i - 1, i, t + "_stairs[facing=north,half=top]");
            }
            for (int k = i + 1; k <= Math.min(i + 3, h + 1); k++) {
                r.put(x, k, i, Sculpture.AIR);
            }
        }
        for (int z = 0; z < h - 1; z++) {
            r.put(x - 1, h, z, z < h - 3 ? "" : this.look.timber + "_fence");
        }
        r.put(x, 0, h - 1, "barrel[facing=up,open=false]");
    }

    /** From an upper storey on to the next: a ladder in the back corner by the hearth's wall. */
    private void ladder(Room r, int h, int storey) {
        for (int k = 0; k < h; k++) {
            r.put(0, k, r.deep() - 1, "ladder[facing=north,waterlogged=false]");
        }
        r.put(0, h, r.deep() - 1, Sculpture.AIR);
    }

    /** What the ground floor is for. */
    private void ground(Room r) {
        String t = this.look.trim;
        int back = r.deep() - 1;
        int far = r.wide() - 1; // the stair's column
        for (int x = 2; x < far; x += 4) {
            r.put(x, 3, r.deep() / 2, "lantern[hanging=true,waterlogged=false]");
        }
        switch (this.kind) {
            case INN -> {
                for (int x = 3; x <= far - 3; x++) { // the bar, its kegs behind it, stools before it
                    r.put(x, 0, back - 2, t + "_planks");
                    r.put(x, 1, back - 2, x == 4 ? "brewing_stand[has_bottle_0=true,has_bottle_1=false,has_bottle_2=true]" : x == far - 4 ? "candle[candles=2,lit=true,waterlogged=false]" : "");
                    r.put(x, 0, back, "barrel[facing=north,open=false]");
                    r.put(x, 1, back, x % 2 == 0 ? "barrel[facing=north,open=false]" : "bookshelf");
                    if (x % 2 == 1) {
                        r.put(x, 0, back - 3, t + "_slab[type=bottom,waterlogged=false]");
                    }
                }
                for (int x = 2; x <= far - 3; x += 5) {
                    this.table(r, x, 1);
                }
            }
            case SMITHY -> {
                r.put(0, 0, back, "blast_furnace[facing=north,lit=true]");
                r.put(1, 0, back, "smithing_table");
                r.put(2, 0, back, "grindstone[face=floor,facing=north]");
                r.put(2, 0, 2, "anvil[facing=north]");
                r.put(3, 0, back, "barrel[facing=up,open=false]");
            }
            case STORE, BAKERY, SHIPWRIGHT -> {
                boolean bread = this.kind == Kind.BAKERY;
                boolean ships = this.kind == Kind.SHIPWRIGHT;
                r.put(0, 0, back, bread ? "smoker[facing=north,lit=true]" : ships ? "cartography_table" : "barrel[facing=up,open=false]");
                r.put(1, 0, back, bread ? "furnace[facing=north,lit=true]" : ships ? "fletching_table" : "bookshelf");
                r.put(1, 1, back, bread ? "" : ships ? "lantern[hanging=false,waterlogged=false]" : "decorated_pot[facing=north,cracked=false,waterlogged=false]");
                r.put(0, 1, back, bread ? "" : ships ? "" : "barrel[facing=north,open=false]");
                r.put(2, 0, back, bread ? "hay_block[axis=y]" : ships ? "white_wool" : "hay_block[axis=x]");
                for (int x = 1; x < far - 1; x++) { // the counter one is served at
                    r.put(x, 0, 2, x == 1 || !ships ? t + "_planks" : "stripped_spruce_log[axis=x]");
                }
                r.put(2, 1, 2, bread ? "cake[bites=0]" : ships ? "" : "potted_" + this.look.flower);
                for (int x = 3; x < far - 1; x++) {
                    r.put(x, 0, back, ships ? "stripped_spruce_log[axis=x]" : "barrel[facing=up,open=false]");
                    r.put(x, 1, back, ships ? "stripped_spruce_log[axis=x]" : bread ? "cake[bites=0]" : "bookshelf");
                }
            }
            case DOCTOR -> {
                r.put(1, 0, back, "white_bed[facing=hearth,occupied=false,part=foot]");
                r.put(0, 0, back, "white_bed[facing=hearth,occupied=false,part=head]");
                r.put(2, 0, back, "cauldron");
                r.put(3, 0, back, "bookshelf");
                r.put(3, 1, back, "potted_azalea_bush");
                r.put(1, 0, 2, t + "_planks");
                r.put(2, 0, 2, t + "_planks");
                r.put(1, 1, 2, "brewing_stand[has_bottle_0=true,has_bottle_1=true,has_bottle_2=false]");
                r.put(2, 1, 2, "candle[candles=1,lit=true,waterlogged=false]");
            }
            case WAREHOUSE -> {
                for (int z = 1; z <= back; z++) { // crates and bales, higher at the walls, a lane between them
                    for (int x = 0; x < far; x++) {
                        double luck = this.m.luck(x, 1, z, 61);
                        if (x == far / 2 || x == far / 2 - 1 && z > 1 || z >= this.d / 2 - 3 && z <= this.d / 2 + 1 && x < 2 || x == far - 1) {
                            continue;
                        }
                        int up = luck < 0.3 ? 0 : luck < 0.65 ? 1 : 2;
                        for (int y = 0; y < up; y++) {
                            r.put(x, y, z, this.m.luck(x, y, z, 62) < 0.6 ? "barrel[facing=up,open=false]" : this.m.luck(x, y, z, 63) < 0.5 ? "hay_block[axis=x]" : "stripped_spruce_log[axis=z]");
                        }
                    }
                }
            }
            case MAYOR, NOBLE -> {
                boolean mayor = this.kind == Kind.MAYOR;
                for (int x = 2; x <= far - 3; x++) { // a long table, or the desk with the town's books behind it
                    for (int z = 1; z <= 4; z++) {
                        r.put(x, 0, z, this.look.cloth + "_carpet");
                    }
                    if (x > 2 && x < far - 3) {
                        r.put(x, 0, 2, this.look.timber + "_planks");
                        r.put(x, 1, 2, x % 3 == 0 ? "candle[candles=3,lit=true,waterlogged=false]" : "");
                        r.put(x, 0, 3, x % 2 == 0 ? t + "_stairs[facing=south,half=bottom]" : this.look.cloth + "_carpet");
                        r.put(x, 0, 1, x % 2 == 0 && !mayor ? t + "_stairs[facing=north,half=bottom]" : this.look.cloth + "_carpet");
                    }
                    r.put(x, 0, back, mayor || x % 3 == 0 ? "bookshelf" : "decorated_pot[facing=north,cracked=false,waterlogged=false]");
                    r.put(x, 1, back, mayor ? "bookshelf" : x % 3 == 0 ? "candle[candles=2,lit=true,waterlogged=false]" : "");
                }
                r.put(1, 0, back, "lectern[facing=north,has_book=false,powered=false]");
            }
            default -> this.kitchen(r);
        }
    }

    /** A table laid, a chair each side of it. */
    private void table(Room r, int x, int z) {
        r.put(x, 0, z, this.look.timber + "_fence");
        r.put(x, 1, z, this.look.cloth + "_carpet");
        r.put(x - 1, 0, z, this.look.trim + "_stairs[facing=hearth,half=bottom]");
        r.put(x + 1, 0, z, this.look.trim + "_stairs[facing=stair,half=bottom]");
    }

    private void kitchen(Room r) {
        int back = r.deep() - 1;
        if (r.wide() < 5) {
            r.put(1, 3, r.deep() / 2, "lantern[hanging=true,waterlogged=false]");
        }
        r.put(0, 0, back, "smoker[facing=north,lit=false]");
        r.put(1, 0, back, "crafting_table");
        r.put(0, 2, back, this.look.trim + "_slab[type=top,waterlogged=false]");
        r.put(1, 2, back, this.look.trim + "_slab[type=top,waterlogged=false]");
        if (r.wide() >= 5) {
            // a table laid for two in the middle of the room, on a rug
            for (int x = 1; x <= 3; x++) {
                r.put(x, 0, 1, this.look.cloth + "_carpet");
                r.put(x, 0, 3, x == 2 || r.deep() < 6 ? "" : this.look.cloth + "_carpet");
            }
            r.put(2, 0, 2, this.look.timber + "_fence");
            r.put(2, 1, 2, this.look.cloth + "_carpet");
            r.put(3, 0, 2, this.look.trim + "_stairs[facing=stair,half=bottom]");
            r.put(1, 0, 2, this.look.trim + "_stairs[facing=hearth,half=bottom]");
            r.put(2, 0, back, "cauldron");
            r.put(3, 0, back, "bookshelf");
            r.put(3, 1, back, "decorated_pot[facing=north,cracked=false,waterlogged=false]");
        }
    }

    private void bedroom(Room r, int storey) {
        int back = r.deep() - 1;
        String bed = this.look.cloth + "_bed[facing=hearth,occupied=false,part=";
        r.put(0, 0, 0, bed + "head]");
        r.put(1, 0, 0, bed + "foot]");
        r.put(0, 0, 1, "barrel[facing=up,open=false]");
        r.put(0, 1, 1, "lantern[hanging=false,waterlogged=false]");
        if (r.wide() >= 5) {
            r.put(1, 0, 2, this.look.cloth + "_carpet");
            r.put(2, 0, 2, this.look.cloth + "_carpet");
            r.put(1, 0, 3, this.look.cloth + "_carpet");
            r.put(2, 0, 3, this.look.cloth + "_carpet");
            r.put(2, 0, back, "chest[facing=north,type=single,waterlogged=false]");
            if (r.wide() >= 7) { // (where the stair comes up the corner is left free)
                r.put(3, 0, back, storey == 1 ? "loom[facing=north]" : "bookshelf");
            }
        }
        r.put(r.wide() / 2, 2, r.deep() / 2, "lantern[hanging=true,waterlogged=false]");
    }

    /** Under the roof: what is kept for the winter. */
    private void attic(Room r) {
        int mid = r.wide() / 2;
        r.put(mid, 0, 1, "barrel[facing=up,open=false]");
        r.put(mid, 1, 1, "lantern[hanging=false,waterlogged=false]");
        r.put(mid + 1, 0, 1, "hay_block[axis=x]");
        r.put(mid - 1, 0, 1, "chest[facing=south,type=single,waterlogged=false]");
    }
}
