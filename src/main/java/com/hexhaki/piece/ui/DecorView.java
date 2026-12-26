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

import java.util.ArrayList;
import java.util.List;

/**
 * The few words a ship's decorations have (pure: drawn on a {@link UiCanvas}): under the crosshair, what a right-click does with the one
 * looked at ({@link #prompt}), and in the same spot what it has to say once it is used ({@link #words}). One of the two at a time, small, and
 * gone by itself; clear of the crosshair above and of the hotbar and the bars over it below.
 */
public final class DecorView {
    /** From the middle of the screen down to the words (pixels), and a line's height. */
    public static final int DOWN = 20;
    public static final int LINE = 10;
    /** The widest a line of words is. */
    public static final int WIDE = 210;
    /** How long it takes to come and to go (ticks). */
    public static final double COMES = 3.0;
    public static final double GOES = 8.0;

    private DecorView() {
    }

    /** How long {@code text} is up for (ticks): time to read it. */
    public static int ticks(String text) {
        return Math.min(220, 34 + text.length() * 2);
    }

    /** How clearly it shows {@code since} ticks after it came, up for {@code all} (0 to 1). */
    public static double shown(double since, double all) {
        return since < 0.0 || since > all ? 0.0 : Math.min(1.0, Math.min(since / COMES, (all - since) / GOES));
    }

    private static int ink(int argb, double shown) {
        int a = (int) Math.round((argb >>> 24) * Math.max(0.0, Math.min(1.0, shown)));
        return a << 24 | argb & 0xFFFFFF;
    }

    /** A key and what it does ({@code key} empty: a plain word on it), centred on {@code cx}, {@link #DOWN} below {@code cy}. */
    public static void prompt(UiCanvas c, int cx, int cy, String key, String verb, double shown) {
        if (shown < 0.05) {
            return;
        }
        if (key.isEmpty()) {
            int wide = c.width(verb); // (nothing to press: only told)
            DeckUi.round(c, cx - wide / 2 - 5, cy + DOWN, cx + (wide + 1) / 2 + 5, cy + DOWN + 13, 2, ink(0xA80C1219, shown));
            c.centered(verb, cx, cy + DOWN + 3, ink(DeckUi.DIM, shown), false);
            return;
        }
        int cap = Math.max(13, c.width(key) + 8);
        int x = cx - (cap + 5 + c.width(verb)) / 2;
        int y = cy + DOWN;
        DeckUi.round(c, x, y, x + cap, y + 13, 2, ink(0xD0202B39, shown));
        DeckUi.outline(c, x, y, x + cap, y + 13, 2, ink(DeckUi.BRASS, shown));
        c.text(key, x + (cap - c.width(key) + 1) / 2, y + 3, ink(DeckUi.BRASS_LIGHT, shown), false);
        c.text(verb, x + cap + 5, y + 3, ink(DeckUi.TEXT, shown), true);
    }

    /**
     * A piece of furniture in hand, under the crosshair: the key and "Set the Barrel" where it {@code fits}, else why it does not, and under
     * that how it is turned.
     */
    public static void placing(UiCanvas c, int cx, int cy, String key, String text, boolean fits, String how, double shown) {
        if (shown < 0.05) {
            return;
        }
        if (fits) {
            prompt(c, cx, cy, key, text, shown);
        } else {
            int y = cy + DOWN;
            int wide = c.width(text);
            DeckUi.round(c, cx - wide / 2 - 6, y, cx + (wide + 1) / 2 + 6, y + 13, 2, ink(0xD02B1416, shown));
            DeckUi.outline(c, cx - wide / 2 - 6, y, cx + (wide + 1) / 2 + 6, y + 13, 2, ink(DeckUi.RED, shown));
            c.centered(text, cx, y + 3, ink(0xFFFFD9D4, shown), false);
        }
        if (!how.isEmpty()) {
            c.centered(how, cx, cy + DOWN + 18, ink(0xFFC4CCD6, shown), true);
        }
    }

    /** {@code text} in lines no wider than {@code wide}. */
    public static List<String> lines(UiCanvas c, String text, int wide) {
        List<String> out = new ArrayList<>();
        String line = "";
        for (String word : text.split(" ")) {
            String tried = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && c.width(tried) > wide) {
                out.add(line);
                line = word;
            } else {
                line = tried;
            }
        }
        if (!line.isEmpty()) {
            out.add(line);
        }
        return out;
    }

    /** Under {@link #prompt}: {@code verb} done together, the key held for it ({@code held}: 0..1 of the way). {@code second}: there is a prompt over it. */
    public static void together(UiCanvas c, int cx, int cy, String key, String verb, double shown, double held, boolean second) {
        if (shown < 0.05) {
            return;
        }
        String cap = "Hold " + key;
        int w = c.width(cap) + 8;
        int x = cx - (w + 5 + c.width(verb)) / 2;
        int y = cy + DOWN + (second ? 17 : 0);
        DeckUi.round(c, x, y, x + w, y + 13, 2, ink(0xD04A2030, shown));
        if (held > 0.0) {
            c.fill(x + 1, y + 1, x + 1 + (int) Math.round((w - 2) * Math.min(1.0, held)), y + 12, ink(0xFFD9566E, shown));
        }
        DeckUi.outline(c, x, y, x + w, y + 13, 2, ink(0xFFFF9DB0, shown));
        c.text(cap, x + 4, y + 3, ink(0xFFFFE3E4, shown), false);
        c.text(verb, x + w + 5, y + 3, ink(0xFFFFD6DC, shown), true);
    }

    /** What it says, on a soft dark ground so that it reads over the sea and the sky alike. */
    public static void words(UiCanvas c, int cx, int cy, String text, double shown) {
        if (shown < 0.05 || text.isEmpty()) {
            return;
        }
        List<String> lines = lines(c, text, WIDE);
        int wide = 0;
        for (String line : lines) {
            wide = Math.max(wide, c.width(line));
        }
        int y = cy + DOWN;
        DeckUi.round(c, cx - wide / 2 - 6, y - 4, cx + (wide + 1) / 2 + 6, y + lines.size() * LINE + 2, 3, ink(0xA80C1219, shown));
        for (int i = 0; i < lines.size(); i++) {
            c.centered(lines.get(i), cx, y + i * LINE, ink(DeckUi.TEXT, shown), false);
        }
    }

    /** The spyglass: all but its round is dark ({@code size}: its picture's side, in the middle); what it is on, and how far, under it. */
    public static void spyglass(UiCanvas c, int width, int height, int size, String name, String far) {
        int x = (width - size) / 2;
        int y = (height - size) / 2;
        c.fill(0, 0, width, y, 0xFF000000);
        c.fill(0, y + size, width, height, 0xFF000000);
        c.fill(0, y, x, y + size, 0xFF000000);
        c.fill(x + size, y, width, y + size, 0xFF000000);
        if (!name.isEmpty()) {
            int at = y + size * 4 / 5;
            c.centered(name, width / 2, at, DeckUi.TEXT, true);
            c.centered(far, width / 2, at + LINE + 1, DeckUi.BRASS_LIGHT, true);
        }
    }

    /** The mirror's frame about what is drawn in it: a gilt oval in square steps, its glass, and a word under it. */
    public static final int GLASS_WIDE = 118;
    public static final int GLASS_HIGH = 190;

    public static void mirror(UiCanvas c, int width, int height) {
        int x0 = (width - GLASS_WIDE) / 2;
        int y0 = (height - GLASS_HIGH) / 2;
        int x1 = x0 + GLASS_WIDE;
        int y1 = y0 + GLASS_HIGH;
        c.gradient(0, 0, width, height, DeckUi.SCRIM_TOP, DeckUi.SCRIM_LOW);
        DeckUi.round(c, x0 - 9, y0 - 9, x1 + 9, y1 + 9, 3, 0xFF7A5524, 0xFF553813);
        DeckUi.round(c, x0 - 6, y0 - 6, x1 + 6, y1 + 6, 3, DeckUi.BRASS, DeckUi.BRASS_DARK);
        DeckUi.round(c, x0 - 2, y0 - 2, x1 + 2, y1 + 2, 2, 0xFF3A2710);
        c.gradient(x0, y0, x1, y1, 0xFF9FC0CC, 0xFF5E7F90);
    }

    /** The light across its glass, over what it shows. */
    public static void shine(UiCanvas c, int width, int height) {
        int x0 = (width - GLASS_WIDE) / 2;
        int y0 = (height - GLASS_HIGH) / 2;
        for (int row = 0; row < GLASS_HIGH; row += 2) {
            for (int[] band : new int[][] {{84, 16}, {110, 6}}) {
                int from = band[0] - row * 2 / 3;
                int a = Math.max(0, from);
                int b = Math.min(GLASS_WIDE, from + band[1]);
                if (b > a) {
                    c.fill(x0 + a, y0 + row, x0 + b, y0 + Math.min(GLASS_HIGH, row + 2), 0x1EFFFFFF);
                }
            }
        }
    }
}
