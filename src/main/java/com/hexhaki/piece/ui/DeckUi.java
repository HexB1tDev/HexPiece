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
 * One look for every menu that uses it (rounded in 7.0.6): soft-cornered panels with a brass hairline along the top, pill tabs that carry
 * the mod's own symbols (chat/Glyph), soft cards, buttons with a lit face and a darker lip under it, item tiles and round-ended bars.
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

    /** How far each row of a soft corner is drawn in, from its first, by the corner's size (0 to 3). */
    private static final int[][] CORNERS = {{}, {1}, {2, 1}, {3, 1, 1}};

    /** A box with soft corners of size {@code r} (1 to 3), no pixel of it filled twice (so a clear colour stays even). */
    public static void round(UiCanvas c, int x0, int y0, int x1, int y1, int r, int argb) {
        round(c, x0, y0, x1, y1, r, argb, argb);
    }

    /** The same, graded from {@code top} to {@code low}. */
    public static void round(UiCanvas c, int x0, int y0, int x1, int y1, int r, int top, int low) {
        int[] in = CORNERS[Math.max(0, Math.min(Math.min(3, r), Math.min(x1 - x0, y1 - y0) / 2))];
        for (int k = 0; k < in.length; k++) {
            c.fill(x0 + in[k], y0 + k, x1 - in[k], y0 + k + 1, top);
            c.fill(x0 + in[k], y1 - k - 1, x1 - in[k], y1 - k, low);
        }
        if (y1 - y0 > 2 * in.length) {
            if (top == low) {
                c.fill(x0, y0 + in.length, x1, y1 - in.length, top);
            } else {
                c.gradient(x0, y0 + in.length, x1, y1 - in.length, top, low);
            }
        }
    }

    /** A soft-cornered outline, one pixel wide. */
    public static void outline(UiCanvas c, int x0, int y0, int x1, int y1, int r, int argb) {
        int[] in = CORNERS[Math.max(0, Math.min(Math.min(3, r), Math.min(x1 - x0, y1 - y0) / 2))];
        int first = in.length == 0 ? 0 : in[0];
        c.fill(x0 + first, y0, x1 - first, y0 + 1, argb);
        c.fill(x0 + first, y1 - 1, x1 - first, y1, argb);
        for (int k = 1; k < in.length; k++) {
            // each row from where it starts to where the row before it did
            int to = Math.max(in[k] + 1, in[k - 1]);
            c.fill(x0 + in[k], y0 + k, x0 + to, y0 + k + 1, argb);
            c.fill(x1 - to, y0 + k, x1 - in[k], y0 + k + 1, argb);
            c.fill(x0 + in[k], y1 - k - 1, x0 + to, y1 - k, argb);
            c.fill(x1 - to, y1 - k - 1, x1 - in[k], y1 - k, argb);
        }
        int from = Math.max(1, in.length);
        c.fill(x0, y0 + from, x0 + 1, y1 - from, argb);
        c.fill(x1 - 1, y0 + from, x1, y1 - from, argb);
    }

    /** One of the mod's symbols {@code size} times its own nine pixels, its top left at ({@code x}, {@code y}). */
    public static void symbol(UiCanvas c, com.hexhaki.piece.chat.Glyph g, int x, int y, int size) {
        // (a symbol stands a pixel over a letter's top)
        c.bigText(g.toString(), x, y + size, 0xFFFFFFFF, false, size);
    }

    /** A symbol on a soft square of its own colour (an attribute's, a tab's, a rumour's): the menus' badge. */
    public static void badge(UiCanvas c, com.hexhaki.piece.chat.Glyph g, int x, int y, int box, int size, int rgb) {
        int dark = 0xFF000000 | (rgb >> 2 & 0x3F3F3F) + 0x0A0E14;
        round(c, x, y, x + box, y + box, 2, dark);
        outline(c, x, y, x + box, y + box, 2, 0xFF000000 | (rgb >> 1 & 0x7F7F7F) + 0x101418);
        int in = (box - 9 * size) / 2;
        symbol(c, g, x + in, y + in, size);
    }

    /** Behind a menu: the world darkened, more toward the foot. */
    public static void scrim(UiCanvas c, int x0, int y0, int x1, int y1) {
        c.gradient(x0, y0, x1, y1, SCRIM_TOP, SCRIM_LOW);
    }

    /** A panel: navy glass with soft corners, a slate edge, a brass hairline along its top and a soft shadow under it. */
    public static void panel(UiCanvas c, int x0, int y0, int x1, int y1) {
        round(c, x0 + 3, y0 + 4, x1 + 3, y1 + 4, 3, 0x50000000);
        round(c, x0, y0, x1, y1, 3, PANEL);
        outline(c, x0, y0, x1, y1, 3, PANEL_EDGE);
        c.fill(x0 + 3, y0, x1 - 3, y0 + 1, BRASS_DARK);
        c.fill(x0 + 24, y0, x1 - 24, y0 + 1, BRASS);
    }

    /** A panel's header band (from its top to {@code y1}), ruled off under it. */
    public static void header(UiCanvas c, int x0, int y0, int x1, int y1) {
        c.fill(x0 + 2, y0 + 1, x1 - 2, y0 + 3, HEADER);
        c.gradient(x0 + 1, y0 + 3, x1 - 1, y1, HEADER, PANEL);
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

    /** A pill tab: dim, white under the mouse, a lit pill with brass words when open. Returns nothing: its box is the caller's. */
    public static void tab(UiCanvas c, int[] b, String text, boolean open, boolean hover) {
        pill(c, b, open, hover);
        c.centered(text, (b[0] + b[2]) / 2, b[1] + (b[3] - b[1] - 8) / 2 + 1, open ? BRASS_LIGHT : hover ? TEXT : DIM, false);
    }

    /** A tab's pill (none while it is neither open nor under the mouse). */
    public static void pill(UiCanvas c, int[] b, boolean open, boolean hover) {
        if (open) {
            round(c, b[0], b[1], b[2], b[3] - 1, 2, 0xFF2B3B55, 0xFF1D293B);
            outline(c, b[0], b[1], b[2], b[3] - 1, 2, BRASS_DARK);
        } else if (hover) {
            round(c, b[0], b[1], b[2], b[3] - 1, 2, 0xFF1A2432);
        }
    }

    /** A soft card: lighter under the mouse, brass-edged when chosen. */
    public static void card(UiCanvas c, int[] b, boolean chosen, boolean hover) {
        int face = chosen ? CARD_ON : hover ? CARD_HOVER : CARD;
        round(c, b[0], b[1], b[2], b[3], 2, face + 0x060809, face);
        outline(c, b[0], b[1], b[2], b[3], 2, chosen ? BRASS : hover ? 0xFF3C506A : CARD_EDGE);
    }

    /** A sunken well (behind a display, a bar, a typed field). */
    public static void well(UiCanvas c, int[] b) {
        round(c, b[0], b[1], b[2], b[3], 2, WELL);
        outline(c, b[0], b[1], b[2], b[3], 2, RULE);
    }

    /**
     * A button, soft-cornered, its face lit from above and a darker lip under it. {@code primary}: brass, dark words (the one thing a
     * panel is for: Craft, Trade up, Apply); else slate. Disabled: flat, faint words. Lit a shade under the mouse.
     */
    public static void button(UiCanvas c, int[] b, String text, boolean primary, boolean enabled, boolean hover) {
        int w = b[2] - b[0];
        String t = c.fit(text, w - 6);
        int ty = b[1] + (b[3] - b[1] - 8) / 2 + (b[3] - b[1] > 11 ? 0 : 1);
        if (!enabled) {
            round(c, b[0], b[1], b[2], b[3], 2, 0xFF161D27);
            outline(c, b[0], b[1], b[2], b[3], 2, 0xFF222C39);
            c.centered(t, (b[0] + b[2]) / 2, ty, FAINT, false);
            return;
        }
        if (primary) {
            round(c, b[0], b[1], b[2], b[3], 2, hover ? 0xFFFFE6A0 : 0xFFF6D88C, hover ? 0xFFE0B252 : 0xFFD0A03E);
            outline(c, b[0], b[1], b[2], b[3], 2, hover ? 0xFFFFF0C4 : 0xFF8A6828);
            c.fill(b[0] + 2, b[3] - 2, b[2] - 2, b[3] - 1, 0xFF9A7432);
            c.centered(t, (b[0] + b[2]) / 2, ty, BRASS_INK, false);
        } else {
            round(c, b[0], b[1], b[2], b[3], 2, hover ? 0xFF31435E : 0xFF273447, hover ? 0xFF24334A : 0xFF1B2635);
            outline(c, b[0], b[1], b[2], b[3], 2, hover ? BRASS : 0xFF41536A);
            c.fill(b[0] + 2, b[3] - 2, b[2] - 2, b[3] - 1, 0xFF131B27);
            c.centered(t, (b[0] + b[2]) / 2, ty, hover ? BRASS_LIGHT : TEXT, false);
        }
    }

    /** A small square close button (an X drawn in two strokes). */
    public static void closeButton(UiCanvas c, int[] b, boolean hover) {
        if (hover) {
            round(c, b[0], b[1], b[2], b[3], 2, 0xFF2A1A1C);
            outline(c, b[0], b[1], b[2], b[3], 2, RED);
        }
        int colour = hover ? RED : DIM;
        float m = 3.5F;
        PirateUi.line(c, b[0] + m, b[1] + m, b[2] - m, b[3] - m, 1.3F, colour);
        PirateUi.line(c, b[0] + m, b[3] - m, b[2] - m, b[1] + m, 1.3F, colour);
    }

    /** A progress bar: a round-ended well, filled from the left to {@code value} (0..1) in {@code top}/{@code low}, a light line along its top. */
    public static void bar(UiCanvas c, int x0, int y0, int x1, int y1, double value, int top, int low) {
        round(c, x0, y0, x1, y1, 1, WELL);
        outline(c, x0, y0, x1, y1, 1, 0xFF2A3646);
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
