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

/**
 * 6.6.3: the deck theme, HexPiece's dark menu style (pure: drawn on a {@link UiCanvas}): deep navy glass panels over the world, thin
 * slate rules, warm white text, brass for what is chosen and what can be pressed, red for what is missing and green for what is had.
 * One look for every menu that uses it: a panel with a brass hairline along its top, a header, text tabs underlined in brass, flat cards,
 * brass buttons, item tiles and progress bars.
 */
public final class DeckUi {
    private DeckUi() {
    }

    public static final int SCRIM_TOP = 0xB8070B11;
    public static final int SCRIM_LOW = 0xD8060910;
    public static final int PANEL = 0xF2101720;
    public static final int PANEL_EDGE = 0xFF263242;
    public static final int HEADER = 0xFF131C27;
    public static final int CARD = 0xFF172030;
    public static final int CARD_HOVER = 0xFF1E2A3B;
    public static final int CARD_ON = 0xFF233149;
    public static final int CARD_EDGE = 0xFF243042;
    public static final int WELL = 0xFF0C1219;
    public static final int RULE = 0xFF233040;
    public static final int TEXT = 0xFFEDE6D6;
    public static final int DIM = 0xFF96A0AD;
    public static final int FAINT = 0xFF5F6B7A;
    public static final int BRASS = 0xFFDDB257;
    public static final int BRASS_LIGHT = 0xFFF0CF7E;
    public static final int BRASS_DARK = 0xFF9A7432;
    public static final int BRASS_INK = 0xFF1C1408;
    public static final int RED = 0xFFE8655C;
    public static final int GREEN = 0xFF7FCF8E;
    public static final int SEA = 0xFF3FA2B4;

    /** Behind a menu: the world darkened, more toward the foot. */
    public static void scrim(UiCanvas c, int x0, int y0, int x1, int y1) {
        c.gradient(x0, y0, x1, y1, SCRIM_TOP, SCRIM_LOW);
    }

    /** A panel: navy glass, a slate edge, a brass hairline along its top and a soft shadow under it. */
    public static void panel(UiCanvas c, int x0, int y0, int x1, int y1) {
        c.fill(x0 + 3, y0 + 4, x1 + 3, y1 + 4, 0x50000000);
        c.fill(x0, y0, x1, y1, PANEL);
        border(c, x0, y0, x1, y1, PANEL_EDGE);
        c.fill(x0 + 1, y0, x1 - 1, y0 + 1, BRASS_DARK);
        c.fill(x0 + 24, y0, x1 - 24, y0 + 1, BRASS);
    }

    /** A panel's header band (from its top to {@code y1}), ruled off under it. */
    public static void header(UiCanvas c, int x0, int y0, int x1, int y1) {
        c.gradient(x0 + 1, y0 + 1, x1 - 1, y1, HEADER, PANEL);
        c.fill(x0 + 1, y1, x1 - 1, y1 + 1, RULE);
    }

    public static void border(UiCanvas c, int x0, int y0, int x1, int y1, int argb) {
        c.fill(x0, y0, x1, y0 + 1, argb);
        c.fill(x0, y1 - 1, x1, y1, argb);
        c.fill(x0, y0 + 1, x0 + 1, y1 - 1, argb);
        c.fill(x1 - 1, y0 + 1, x1, y1 - 1, argb);
    }

    /** A horizontal rule. */
    public static void rule(UiCanvas c, int x0, int y, int x1) {
        c.fill(x0, y, x1, y + 1, RULE);
    }

    /** A section's label: its words in brass-grey capitals, a rule running on after them to {@code x1}. */
    public static void label(UiCanvas c, String text, int x, int y, int x1) {
        String t = text.toUpperCase(java.util.Locale.ROOT);
        c.text(t, x, y, BRASS_DARK, false);
        int after = x + c.width(t) + 5;
        if (after < x1) {
            c.fill(after, y + 4, x1, y + 5, RULE);
        }
    }

    /** A text tab: dim, white under the mouse, brass and underlined when open. Returns nothing: its box is the caller's. */
    public static void tab(UiCanvas c, int[] b, String text, boolean open, boolean hover) {
        int colour = open ? BRASS_LIGHT : hover ? TEXT : DIM;
        c.centered(text, (b[0] + b[2]) / 2, b[1] + (b[3] - b[1] - 8) / 2 + 1, colour, false);
        if (open) {
            c.fill(b[0] + 1, b[3] - 2, b[2] - 1, b[3], BRASS);
        } else if (hover) {
            c.fill(b[0] + 3, b[3] - 1, b[2] - 3, b[3], FAINT);
        }
    }

    /** A flat card: lighter under the mouse, brass-edged when chosen. */
    public static void card(UiCanvas c, int[] b, boolean chosen, boolean hover) {
        c.fill(b[0], b[1], b[2], b[3], chosen ? CARD_ON : hover ? CARD_HOVER : CARD);
        border(c, b[0], b[1], b[2], b[3], chosen ? BRASS : hover ? 0xFF33445A : CARD_EDGE);
    }

    /** A sunken well (behind a display, a bar, a typed field). */
    public static void well(UiCanvas c, int[] b) {
        c.fill(b[0], b[1], b[2], b[3], WELL);
        border(c, b[0], b[1], b[2], b[3], RULE);
    }

    /**
     * A button. {@code primary}: brass, dark words (the one thing a panel is for: Craft, Trade up, Apply); else an outlined one.
     * Disabled: flat slate, faint words. Lit a shade under the mouse.
     */
    public static void button(UiCanvas c, int[] b, String text, boolean primary, boolean enabled, boolean hover) {
        int w = b[2] - b[0];
        String t = c.fit(text, w - 6);
        int ty = b[1] + (b[3] - b[1] - 8) / 2 + 1;
        if (!enabled) {
            c.fill(b[0], b[1], b[2], b[3], 0xFF161D27);
            border(c, b[0], b[1], b[2], b[3], 0xFF222C39);
            c.centered(t, (b[0] + b[2]) / 2, ty, FAINT, false);
            return;
        }
        if (primary) {
            c.gradient(b[0], b[1], b[2], b[3], hover ? 0xFFF5D687 : BRASS_LIGHT, hover ? 0xFFD3A447 : 0xFFC29438);
            border(c, b[0], b[1], b[2], b[3], hover ? 0xFFFFE7A8 : 0xFF7E5E24);
            c.fill(b[0] + 1, b[1] + 1, b[2] - 1, b[1] + 2, 0x40FFFFFF);
            c.centered(t, (b[0] + b[2]) / 2, ty, BRASS_INK, false);
        } else {
            c.fill(b[0], b[1], b[2], b[3], hover ? 0xFF223044 : 0xFF19222F);
            border(c, b[0], b[1], b[2], b[3], hover ? BRASS : 0xFF3A4A5E);
            c.centered(t, (b[0] + b[2]) / 2, ty, hover ? BRASS_LIGHT : TEXT, false);
        }
    }

    /** A small square close button (an X drawn in two strokes). */
    public static void closeButton(UiCanvas c, int[] b, boolean hover) {
        if (hover) {
            c.fill(b[0], b[1], b[2], b[3], 0xFF2A1A1C);
            border(c, b[0], b[1], b[2], b[3], RED);
        }
        int colour = hover ? RED : DIM;
        float m = 3.5F;
        PirateUi.line(c, b[0] + m, b[1] + m, b[2] - m, b[3] - m, 1.3F, colour);
        PirateUi.line(c, b[0] + m, b[3] - m, b[2] - m, b[1] + m, 1.3F, colour);
    }

    /** A progress bar: a well, filled from the left to {@code value} (0..1) in {@code top}/{@code low}, a light line along its top. */
    public static void bar(UiCanvas c, int x0, int y0, int x1, int y1, double value, int top, int low) {
        c.fill(x0, y0, x1, y1, WELL);
        border(c, x0, y0, x1, y1, 0xFF26313F);
        int fill = x0 + 1 + (int) Math.round((x1 - x0 - 2) * Math.max(0.0, Math.min(1.0, value)));
        if (fill > x0 + 1) {
            c.gradient(x0 + 1, y0 + 1, fill, y1 - 1, top, low);
            if (y1 - y0 > 4) {
                c.fill(x0 + 1, y0 + 1, fill, y0 + 2, 0x50FFFFFF);
            }
        }
    }

    /** A brass progress bar (work under way). */
    public static void brassBar(UiCanvas c, int x0, int y0, int x1, int y1, double value) {
        bar(c, x0, y0, x1, y1, value, 0xFFEBC56E, 0xFFB5852F);
    }

    /** A health bar: green when whole, amber when worn, red when holed. */
    public static void healthBar(UiCanvas c, int x0, int y0, int x1, int y1, double value) {
        int top = value >= 0.66 ? 0xFF8FD89A : value >= 0.35 ? 0xFFF0C063 : 0xFFF07A6E;
        int low = value >= 0.66 ? 0xFF4E9E5C : value >= 0.35 ? 0xFFB98330 : 0xFFAE3B33;
        bar(c, x0, y0, x1, y1, value, top, low);
    }

    /** A scroll bar's place: a thin track, its thumb {@code shown} of {@code total} long at {@code at} of {@code max}. */
    public static void scrollbar(UiCanvas c, int x0, int y0, int y1, int shown, int total, int at, int max) {
        if (max <= 0 || total <= 0) {
            return;
        }
        int h = y1 - y0;
        int thumb = Math.max(10, h * Math.min(shown, total) / total);
        int y = y0 + (h - thumb) * Math.max(0, Math.min(max, at)) / max;
        c.fill(x0, y0, x0 + 3, y1, 0xFF151D28);
        c.fill(x0, y, x0 + 3, y + thumb, 0xFF52637A);
    }

    /**
     * A display: an item shown large on a lit plinth (a well, a soft brass glow behind the item, a lighter floor), as the menus show
     * what is chosen. {@code item} "namespace:path".
     */
    public static void display(UiCanvas c, int[] b, String item) {
        well(c, b);
        int cx = (b[0] + b[2]) / 2;
        int cy = (b[1] + b[3]) / 2;
        int r = Math.min(b[2] - b[0], b[3] - b[1]) / 2;
        // the glow: rings fading out from the centre
        for (int k = 6; k >= 1; k--) {
            float rr = r * (0.35F + 0.11F * k);
            int alpha = 10 + (6 - k) * 6;
            PirateUi.circle(c, cx, cy, rr, alpha << 24 | 0xC8963C);
        }
        c.gradient(b[0] + 1, b[3] - (b[3] - b[1]) / 5, b[2] - 1, b[3] - 1, 0x00000000, 0x40000000);
        int size = Math.max(16, (int) (Math.min(b[2] - b[0], b[3] - b[1]) * 0.72F) / 16 * 16);
        if (item != null) {
            c.item(item, cx - size / 2, cy - size / 2, size);
        }
    }

    /**
     * An item tile: a card with the item's icon in its middle; {@code note} (a count) in its lower right corner; {@code ready} marks one
     * that can be had now (a green corner).
     */
    public static void tile(UiCanvas c, int[] b, String item, boolean chosen, boolean hover, boolean ready, String note) {
        card(c, b, chosen, hover);
        int w = b[2] - b[0];
        int h = b[3] - b[1];
        int size = Math.max(8, Math.min(w, h) - 8);
        c.item(item, b[0] + (w - size) / 2, b[1] + (h - size) / 2, size);
        if (ready) {
            PirateUi.triangle(c, b[2] - 1, b[1] + 1, b[2] - 7, b[1] + 1, b[2] - 1, b[1] + 7, GREEN);
        }
        if (note != null && !note.isEmpty()) {
            int nw = c.width(note);
            c.fill(b[2] - nw - 3, b[3] - 10, b[2] - 1, b[3] - 1, 0xC0000000);
            c.text(note, b[2] - nw - 2, b[3] - 9, TEXT, false);
        }
    }

    /** The icon an inventory material is shown by ("#minecraft:planks": oak planks; wool: white wool; logs: an oak log). */
    public static String materialIcon(String material) {
        return switch (material) {
            case "#minecraft:planks" -> "minecraft:oak_planks";
            case "#minecraft:wool" -> "minecraft:white_wool";
            case "#minecraft:logs" -> "minecraft:oak_log";
            default -> material.startsWith("#") ? "minecraft:barrier" : material;
        };
    }
}
