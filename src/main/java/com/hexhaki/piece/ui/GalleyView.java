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
package com.hexhaki.piece.ui;

import com.hexhaki.piece.cooking.Galley;
import com.hexhaki.piece.cooking.Seafood;
import java.util.List;

/**
 * 5.4.7 (the owner: "They're going to be able to be bought from a cook in a village"): a cook's menu (pure; drawn by
 * client/cooking/GalleyScreen, previewed by tools/preview/UiPreview). A chalkboard in a wooden frame: "Today's Menu" chalked over it, the
 * cook's name under that; the day's dishes (the cookbook first) in a grid on its left, the one picked on its right, large, with what it
 * fills, how it is made (as the cookbook has it) and its price; "Buy" and "Buy 5" under it, or why one cannot; the emeralds one carries at
 * its foot.
 */
public final class GalleyView {
    static final int WOOD = 0xFF6B4423;
    static final int WOOD_DARK = 0xFF3E2614;
    static final int WOOD_LIGHT = 0xFF8A5A32;
    static final int BOARD = 0xFF27322C;
    static final int BOARD_DARK = 0xFF1E2722;
    static final int CHALK = 0xFFEDEBE0;
    static final int FADED = 0xFFAEB5A8;
    static final int YELLOW = 0xFFF2D46B;
    static final int PINK = 0xFFE89A94;
    static final int GREEN = 0xFF9ED68C;
    /** A cell of the dish grid and the icon in it (GUI pixels). */
    static final int CELL = 24;
    static final int ICON = 20;
    /** How many lots the second button buys. */
    public static final int MANY = 5;

    private GalleyView() {
    }

    /** The menu as the server sent it, and what the screen keeps: the dish picked. */
    public static final class State {
        public String keeper = "";
        public List<String> menu = List.of();
        /** The emeralds one carries (-1: a creative player's: all free). */
        public int emeralds;
        public int picked;

        public State() {
        }

        public void fill(String keeper, List<String> menu, int emeralds) {
            this.keeper = keeper == null ? "" : keeper;
            this.menu = menu == null ? List.of() : List.copyOf(menu);
            this.emeralds = emeralds;
            this.picked = Math.max(0, Math.min(Math.max(0, this.menu.size() - 1), this.picked));
        }
    }

    /** Where the board lies {x0, y0, x1, y1} and its parts. */
    public record Layout(int width, int height, int x0, int y0, int x1, int y1) {
        public static Layout of(int width, int height) {
            int w = Math.min(380, width - 16);
            int h = Math.min(236, height - 12);
            int x0 = (width - w) / 2;
            int y0 = (height - h) / 2;
            return new Layout(width, height, x0, y0, x0 + w, y0 + h);
        }

        /** The chalkboard within the frame. */
        int[] board() {
            return new int[] {this.x0 + 7, this.y0 + 7, this.x1 - 7, this.y1 - 7};
        }

        /** Where the grid of dishes ends and the dish picked begins. */
        int split() {
            int[] b = this.board();
            return b[0] + (b[2] - b[0]) * 54 / 100;
        }

        /** Whether the board is short: the header and the right side drawn smaller. */
        boolean compact() {
            return this.y1 - this.y0 < 200;
        }

        /** The grid {x0, y0, x1, y1} of the dishes. */
        int[] grid() {
            int[] b = this.board();
            int x0 = b[0] + 8;
            int x1 = this.split() - 8;
            int cols = Math.max(1, (x1 - x0) / CELL);
            int gx = x0 + (x1 - x0 - cols * CELL) / 2;
            int y0 = b[1] + (this.compact() ? 30 : 40);
            int rows = Math.max(1, (b[3] - 22 - y0) / CELL);
            return new int[] {gx, y0, gx + cols * CELL, y0 + rows * CELL};
        }

        int cols() {
            int[] g = this.grid();
            return (g[2] - g[0]) / CELL;
        }

        int capacity() {
            int[] g = this.grid();
            return this.cols() * ((g[3] - g[1]) / CELL);
        }

        /** The right side {x0, y0, x1, y1}: the dish picked. */
        int[] right() {
            int[] b = this.board();
            return new int[] {this.split() + 8, b[1] + (this.compact() ? 30 : 40), b[2] - 8, b[3] - 22};
        }

        /** The buttons {x0, y0, x1, y1}: "Buy" ({@code many} false) and "Buy 5"; "Buy" {@code alone} the width of both (the cookbook). */
        int[] button(boolean many, boolean alone) {
            int[] r = this.right();
            int gap = 6;
            int w = (r[2] - r[0] - gap) / 2;
            int y1 = r[3];
            int y0 = y1 - 18;
            if (alone) {
                return new int[] {r[0] + w / 2, y0, r[2] - w / 2, y1};
            }
            int x0 = many ? r[0] + w + gap : r[0];
            return new int[] {x0, y0, x0 + w, y1};
        }

        int[] close() {
            return new int[] {this.x1 - 20, this.y0 + 9, this.x1 - 8, this.y0 + 21};
        }
    }

    static boolean in(int[] r, double x, double y) {
        return x >= r[0] && x < r[2] && y >= r[1] && y < r[3];
    }

    /** What lies under the mouse: "close", "dish:i", "buy:1", "buy:5", or null. */
    public static String at(Layout layout, State state, double x, double y) {
        if (in(layout.close(), x, y)) {
            return "close";
        }
        int[] g = layout.grid();
        if (in(g, x, y)) {
            int i = (int) ((y - g[1]) / CELL) * layout.cols() + (int) ((x - g[0]) / CELL);
            if (i >= 0 && i < Math.min(state.menu.size(), layout.capacity())) {
                return "dish:" + i;
            }
        }
        if (!state.menu.isEmpty()) {
            String pickedId = picked(state);
            if (pickedId != null && Seafood.of(pickedId) != null && in(picture(layout), x, y)) {
                return "book"; // the dish's picture: read it in Sea Living
            }
            boolean book = pickedId != null && Galley.times(pickedId, MANY) == 1; // one at a time (as drawn)
            if (in(layout.button(false, book), x, y)) {
                return "buy:1";
            }
            if (!book && in(layout.button(true, false), x, y)) {
                return "buy:" + MANY;
            }
        }
        return null;
    }

    /** The picked dish's picture {x0, y0, x1, y1} (as drawPicked lays it). */
    public static int[] picture(Layout layout) {
        int[] r = layout.right();
        int cx = (r[0] + r[2]) / 2;
        int big = layout.compact() ? 28 : 48;
        return new int[] {cx - big / 2, r[1] + 2, cx + big / 2, r[1] + 2 + big};
    }

    /** The dish picked (its id), or null. */
    public static String picked(State state) {
        return state.menu.isEmpty() ? null : state.menu.get(Math.max(0, Math.min(state.menu.size() - 1, state.picked)));
    }

    /** How many lots {@code times} costs in emeralds, or -1 if the dish is unknown. */
    static int cost(String id, int times) {
        int[] price = Galley.price(id);
        return price == null ? -1 : price[0] * Galley.times(id, times);
    }

    /** Why one cannot buy {@code times} lots of the dish picked ("" when one can). */
    public static String blocked(State state, int times) {
        String id = picked(state);
        if (id == null || cost(id, times) < 0) {
            return "Nothing on the menu";
        }
        if (state.emeralds < 0) {
            return "";
        }
        int need = cost(id, times) - state.emeralds;
        return need > 0 ? "Need " + need + " more " + (need == 1 ? "emerald" : "emeralds") : "";
    }

    /** A click on {@code at}: the screen's own part (a dish picked: true); a purchase is the screen's to send. */
    public static boolean click(State state, String at) {
        if (at != null && at.startsWith("dish:")) {
            state.picked = Integer.parseInt(at.substring(5));
            return true;
        }
        return false;
    }

    /** A dish's name as the menu writes it. */
    /** The board's heading: a cook's "Today's Menu", a merchant of the merchant fleet's "Rare Goods" (her wares on it). */
    static String board(State state) {
        for (String id : state.menu) {
            if (Galley.ware(id) != null) {
                return "Rare Goods";
            }
        }
        return "Today's Menu";
    }

    /** The item a line of the menu shows (a dish's, the cookbook's, a merchant's ware's). */
    static String icon(String id) {
        Galley.Ware ware = Galley.ware(id);
        return ware != null ? ware.item() : "hexhaki:" + id;
    }

    static String name(String id) {
        Galley.Ware ware = Galley.ware(id);
        return Galley.COOKBOOK.equals(id) ? "Sea Living" : ware != null ? ware.name() : Seafood.title(id);
    }

    /** The price as the menu chalks it ("4 for 1 emerald", "3 emeralds"). */
    static String price(String id) {
        int[] p = Galley.price(id);
        if (p == null) {
            return "";
        }
        return (p[1] > 1 ? p[1] + " for " : "") + p[0] + (p[0] == 1 ? " emerald" : " emeralds");
    }

    public static void draw(UiCanvas c, Layout layout, State state, String hover, double seconds) {
        // the shadow, the frame, its grain, the board
        c.fill(layout.x0 + 3, layout.y0 + 4, layout.x1 + 3, layout.y1 + 4, 0x66000000);
        c.fill(layout.x0, layout.y0, layout.x1, layout.y1, WOOD_DARK);
        c.fill(layout.x0 + 1, layout.y0 + 1, layout.x1 - 1, layout.y1 - 1, WOOD);
        c.fill(layout.x0 + 1, layout.y0 + 1, layout.x1 - 1, layout.y0 + 2, WOOD_LIGHT);
        c.fill(layout.x0 + 1, layout.y0 + 1, layout.x0 + 2, layout.y1 - 1, WOOD_LIGHT);
        for (int y = layout.y0 + 4; y < layout.y1 - 3; y += 5) {
            int len = 18 + Math.floorMod(y * 37, 40);
            int x = layout.x0 + 3 + Math.floorMod(y * 53, Math.max(1, layout.x1 - layout.x0 - 60));
            c.fill(x, y, Math.min(layout.x1 - 2, x + len), y + 1, 0x30000000);
        }
        int[] b = layout.board();
        c.fill(b[0] - 1, b[1] - 1, b[2] + 1, b[3] + 1, WOOD_DARK);
        c.gradient(b[0], b[1], b[2], b[3], BOARD, BOARD_DARK);
        // the header: today's menu and who cooks it
        int mid = (b[0] + b[2]) / 2;
        if (layout.compact()) {
            c.centered(board(state), mid, b[1] + 6, CHALK, false);
            c.centered(c.fit(state.keeper, b[2] - b[0] - 40), mid, b[1] + 17, FADED, false);
        } else {
            c.bigCentered(board(state), mid, b[1] + 6, CHALK, false, 1.35F);
            c.centered(c.fit(state.keeper, b[2] - b[0] - 40), mid, b[1] + 23, FADED, false);
        }
        int lineY = b[1] + (layout.compact() ? 27 : 35);
        chalkLine(c, b[0] + 14, b[2] - 14, lineY);
        // the line between the grid and the dish picked
        int split = layout.split();
        for (int y = lineY + 6; y < b[3] - 24; y += 4) {
            c.fill(split, y, split + 1, y + 2, 0x40EDEBE0);
        }
        drawGrid(c, layout, state, hover);
        drawPicked(c, layout, state, hover);
        // the foot: one's emeralds
        int footY = b[3] - 14;
        c.item(Galley.EMERALD, b[0] + 8, footY - 4, 14);
        String purse = state.emeralds < 0 ? "Creative: on the house" : "You have " + state.emeralds
            + (state.emeralds == 1 ? " emerald" : " emeralds");
        c.text(c.fit(purse, split - b[0] - 30), b[0] + 26, footY, state.emeralds == 0 ? PINK : CHALK, false);
        int[] x = layout.close();
        c.centered("x", (x[0] + x[2]) / 2, x[1] + 2, "close".equals(hover) ? PINK : FADED, false);
    }

    /** A line of chalk, its strokes broken here and there. */
    static void chalkLine(UiCanvas c, int x0, int x1, int y) {
        for (int x = x0; x < x1; x += 9) {
            c.fill(x, y, Math.min(x1, x + 7), y + 1, 0x90EDEBE0);
        }
    }

    static void drawGrid(UiCanvas c, Layout layout, State state, String hover) {
        int[] g = layout.grid();
        int cols = layout.cols();
        int shown = Math.min(state.menu.size(), layout.capacity());
        for (int i = 0; i < shown; i++) {
            int x = g[0] + (i % cols) * CELL;
            int y = g[1] + (i / cols) * CELL;
            boolean picked = i == state.picked;
            boolean over = ("dish:" + i).equals(hover);
            if (picked) {
                // a chalk ring round the dish picked
                c.fill(x, y, x + CELL, y + 1, YELLOW);
                c.fill(x, y + CELL - 1, x + CELL, y + CELL, YELLOW);
                c.fill(x, y, x + 1, y + CELL, YELLOW);
                c.fill(x + CELL - 1, y, x + CELL, y + CELL, YELLOW);
                c.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, 0x22F2D46B);
            } else if (over) {
                c.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, 0x22FFFFFF);
            }
            String id = state.menu.get(i);
            c.item(icon(id), x + (CELL - ICON) / 2, y + (CELL - ICON) / 2, ICON);
        }
        if (state.menu.size() > shown) {
            c.centered("+" + (state.menu.size() - shown) + " more", (g[0] + g[2]) / 2, g[3] + 2, FADED, false);
        }
    }

    static void drawPicked(UiCanvas c, Layout layout, State state, String hover) {
        String id = picked(state);
        int[] r = layout.right();
        int cx = (r[0] + r[2]) / 2;
        int width = r[2] - r[0];
        if (id == null) {
            c.centered("The kitchen is closed", cx, r[1] + 20, FADED, false);
            return;
        }
        boolean compact = layout.compact();
        int big = compact ? 28 : 48;
        int y = r[1] + 2;
        if ("book".equals(hover)) {
            c.fill(cx - big / 2 - 2, y - 2, cx + big / 2 + 2, y + big + 2, 0x40F2D27A);
        }
        c.item(icon(id), cx - big / 2, y, big);
        if ("book".equals(hover)) {
            String read = "Read it in Sea Living";
            c.fill(cx - c.width(read) / 2 - 3, y + big - 10, cx + c.width(read) / 2 + 3, y + big + 1, 0xE0100A08);
            c.centered(read, cx, y + big - 8, CHALK, false);
        }
        y += big + 4;
        c.centered(c.fit(name(id), width), cx, y, CHALK, false);
        y += 11;
        Seafood.Food food = Seafood.of(id);
        Galley.Ware ware = Galley.ware(id);
        String about = ware != null ? ware.about() : food == null ? "Every dish, and how it is made" : "Fills " + food.hunger() + " hunger";
        c.centered(c.fit(about, width), cx, y, FADED, false);
        y += 11;
        if (food != null && !compact) {
            String from = Seafood.sourceName(food.source());
            String made = Seafood.CATCH.equals(food.method()) ? (from == null ? "Hunted in the wild" : "Dropped by the " + from)
                : "Made at the " + (Seafood.CRAFT.equals(food.method()) ? "crafting table" : Seafood.COOK.equals(food.method())
                ? "furnace or campfire" : "smoker");
            c.centered(c.fit(made, width), cx, y, FADED, false);
            y += 11;
        }
        // its price, then the buttons (or why one cannot)
        boolean book = Galley.times(id, MANY) == 1; // one at a time: the cookbook, a merchant's map, a fitting, a piece
        int[] one = layout.button(false, book);
        int priceY = Math.max(y + 2, one[1] - (compact ? 22 : 26));
        c.centered(c.fit(price(id), width), cx, priceY, YELLOW, false);
        String whyOne = blocked(state, 1);
        String whyMany = book ? "" : blocked(state, MANY);
        button(c, one, "Buy", whyOne.isEmpty(), "buy:1".equals(hover));
        if (!book) {
            button(c, layout.button(true, false), "Buy " + MANY, whyMany.isEmpty(), ("buy:" + MANY).equals(hover));
        }
        boolean overMany = ("buy:" + MANY).equals(hover);
        String why = !whyOne.isEmpty() ? whyOne : overMany && !whyMany.isEmpty() ? whyMany : "";
        int[] p = Galley.price(id);
        if (!why.isEmpty()) {
            c.centered(c.fit(why, width), cx, priceY + 11, PINK, false);
        } else if (!book && overMany && p != null) {
            int times = Galley.times(id, MANY);
            c.centered(c.fit(p[1] * times + " for " + p[0] * times + " emeralds", width), cx, priceY + 11, GREEN, false);
        }
    }

    /** A button chalked on the board: a box, its word; dim when it cannot be pressed. */
    static void button(UiCanvas c, int[] r, String word, boolean live, boolean over) {
        int edge = !live ? 0x50EDEBE0 : over ? YELLOW : CHALK;
        if (live && over) {
            c.fill(r[0] + 1, r[1] + 1, r[2] - 1, r[3] - 1, 0x30F2D46B);
        }
        c.fill(r[0], r[1], r[2], r[1] + 1, edge);
        c.fill(r[0], r[3] - 1, r[2], r[3], edge);
        c.fill(r[0], r[1], r[0] + 1, r[3], edge);
        c.fill(r[2] - 1, r[1], r[2], r[3], edge);
        c.centered(word, (r[0] + r[2]) / 2, r[1] + 5, !live ? 0x80EDEBE0 : over ? YELLOW : CHALK, false);
    }
}
