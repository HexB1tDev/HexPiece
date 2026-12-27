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

    /** What a bay between two posts holds. */
    private enum Bay {
        BLANK, WINDOW, DOOR, SHOP, BRACED
    }

    /** What sets one front apart from the next. */
    private enum Front {
        PLAIN, SHOP, BALCONY, ORIEL, TURRET
    }

    private final Look look;
    private final long seed;
    private final Mason m;
    private final int w;
    private final int d;
    private final int storeys;
    private final boolean gable;
    private final int jetty;
    private final Front front;

    private House(Look look, long seed, Sculpture into) {
        this.look = look;
        this.seed = seed;
        this.w = new int[] {7, 9, 9, 11}[this.pick(1, 4)];
        this.d = new int[] {9, 9, 11}[this.pick(2, 3)];
        this.storeys = this.pick(3, 5) < 3 ? 2 : 3;
        this.gable = this.w <= 9 && this.pick(4, 5) < 3;
        this.front = Front.values()[this.pick(8, 5)];
        this.jetty = this.front == Front.BALCONY || this.front == Front.TURRET ? 0 : this.front == Front.SHOP || this.pick(5, 4) < 2 ? 1 : 0;
        this.m = Mason.on(into, seed, look.foot).at(this.w / 2, 0, this.d / 2, 2);
    }

    /** A house of {@code look}, no two alike. */
    public static Sculpture of(Look look, long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.0);
        new House(look, seed, s).build();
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
            int h = storey == 0 ? 5 : 4;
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
    }

    private int doorBay(int bays) {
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
        boolean deep = storey == 0;
        for (int i = 0; i < bays; i++) {
            int a = posts[i];
            int b = posts[i + 1];
            for (int x = a + 1; x < b; x++) {
                for (int y = 0; y < h - 1; y++) {
                    if (deep && y == 0) {
                        f.b(x, y, 1).st(x, y, 0, Mason.SOUTH, false);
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
                if (storey > 0) { // set into the wall, a box of flowers before it
                    f.clear(x, 1, 0, x, 2, 0).raw(x, 0, -1, this.trap("north", true, false));
                    if (f.luck(x, 1, 0, 31) < 0.6) {
                        f.raw(x, 1, -1, "potted_" + this.look.flower);
                    }
                }
            }
            for (int y = 1; y <= 2; y++) {
                f.raw(from - 1, y, storey > 0 ? -1 : 0, wide >= 3 ? this.shutter() : "").raw(to + 1, y, storey > 0 ? -1 : 0, wide >= 3 ? this.shutter() : "");
            }
            if (h > 4) { // a hood over it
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
            for (int y = 1; y + 1 < top; y += 4) { // tall narrow windows, a sill under each, a stone hood over it
                g.raw(0, y + (y > 4 ? 1 : 0), -2, "glass_pane").raw(0, y + 1 + (y > 4 ? 1 : 0), -2, "glass_pane").raw(0, y - 1 + (y > 4 ? 1 : 0), -3, this.trap("north", true, false));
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
        int[] at = this.w >= 11 ? new int[] {3, this.w - 4} : new int[] {this.w / 2};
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

    // ------------------------------------------------------------------------------------------------------------------- inside
    /**
     * Its rooms, every one lit and lived in: below the hearth, a table laid, stores; over it the beds; under the roof what is kept there. Worked from
     * the hearth's side (x 0 its wall) whichever side that is.
     */
    private void inside(int front) {
        boolean left = this.hearthLeft();
        int y = 0;
        for (int storey = 0; storey <= this.storeys; storey++) {
            int h = storey == 0 ? 5 : 4;
            Room r = new Room(left, y, 2, storey == 0 ? 2 : front + 2, this.w - 3, this.d - 3);
            if (storey == 0) {
                this.hearth();
                this.stair(r, h);
                this.kitchen(r);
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

    private void kitchen(Room r) {
        int back = r.deep() - 1;
        int mid = r.wide() >= 5 ? 2 : 1;
        r.put(mid, 3, r.deep() / 2, "lantern[hanging=true,waterlogged=false]");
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
