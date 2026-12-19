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

import java.util.List;

/**
 * 2.2.2: the abilities panel drawn on any {@link UiCanvas} (the game's GUI or the preview's image), HexGhoul's {@code AbilityHudView}.
 * 5.5.2 (the owner: "On screen hud overhaul and useability. Colors and themes: Fruit Tab - green/pink with plants Style/Combat - fists and
 * swords, red ... Small text at the bottom of every hud (very small and grey)"): each preset its own card. The Style card: dark crimson,
 * a red edge, the emblem of two crossed swords behind a wrapped fist by the red title, two faint swords in its lower corner. The Fruit
 * card: dark green, a pink edge, a sprig in flower by the pink title, a vine in leaf and flower along its top and down its side, a sprig
 * at its lower corner. Then, on either: the Haki energy as a thin gauge under the title, one line a move (the player's keys in little key
 * caps, the move's name; a move not reached yet dim, with the mastery it needs; one recharging dim, with the seconds left, its cap's
 * underline filling back up), the strip of Haki keys (G, H, J; lit while on), and the small grey line of the preset keys. Laid out once
 * per panel ({@link Layout}, the art with it), so a frame only fills and writes.
 */
public final class AbilityHudView {
    static final int PAD = 4;
    static final int LINE = 10;
    static final int CHIP_PAD = 2;
    public static final int GAP = 3;
    static final int TITLE_GAP = 4;
    /**
     * 5.7.0 (the owner: "The menus also on the HUD on the left ... too fucking big. I like the style"): the cards' size on the screen, of
     * their laid-out size (was 0.6; under 0.45 the font loses its pixels at GUI scale 2).
     */
    public static final float SCALE = 0.45F;
    /** The emblems' size (of their boxes in HudArt); 5.7.0: 1.45 to 1.05, the header with them. */
    static final float EMBLEM = 1.05F;
    /** The header's height (the emblems' boxes, {@link #EMBLEM} times, are this tall). */
    static final int HEADER = 16;
    /** The Haki strip's gap between chips. */
    static final int CHIP_GAP = 7;
    /** The grey line's text size (of the panel's): "very small". */
    public static final float FOOT_SCALE = 0.8F;
    static final int FOOT_LINE = 8;
    /** The widest recharge a line shows. */
    static final String WIDEST = "00.0s";
    /** 6.7.2: the ABILITIES heading's band inside a fruit's board (its rule, its word, the gap to the next line). */
    public static final int SECTION = 14;

    /** A card's colours. */
    record Look(int top, int bottom, int border, int edge, int bar, int chip, int chipShade, int subtitle, int rule) {
    }

    static final Look STYLE = new Look(0xE41C0B0E, 0xDA0E0507, 0xFF4E1519, 0xFFB8323A, 0xFFE0464E, 0xFF3B1518, 0xFF22090B, 0xFFB48E8C,
        0x70E0464E);
    static final Look FRUIT = new Look(0xE20E1C12, 0xD8060F09, 0xFF1F4A2A, 0xFF3F9A4A, 0xFFF27BB0, 0xFF173A21, 0xFF0B1E10, 0xFF86B08F,
        0x705DBF62);

    /**
     * Where everything goes, worked out once per panel: its size, the columns, room kept for a recharge; the art. 6.7.2: each part of a
     * fruit's board has its own keys' column ({@code keyWidth} the fruit's, {@code keyWidth2} the Abilities' under the heading), so a
     * long "Alt+N hold" never pushes the fruit's short keys across; {@code nameWidth} reaches from the wider part's keys to its longest name.
     */
    public record Layout(AbilityPanel.Panel panel, int width, int height, int keyWidth, int nameWidth, int tail, int rowsTop, int chipsTop,
                         int footTop, HudArt.Sprite emblem, HudArt.Sprite decor, HudArt.Sprite rule, int keyWidth2) {
        /** The keys' column for line {@code i}. */
        public int keys(int i) {
            return this.panel.split() >= 0 && i >= this.panel.split() ? this.keyWidth2 : this.keyWidth;
        }
    }

    private AbilityHudView() {
    }

    static Look look(AbilityPanel.Panel panel) {
        return panel.theme() == AbilityPanel.Theme.FRUIT ? FRUIT : STYLE;
    }

    static int emblemWidth(AbilityPanel.Panel panel) {
        return Math.round((panel.theme() == AbilityPanel.Theme.FRUIT ? HudArt.FRUIT_W : HudArt.STYLE_W) * EMBLEM);
    }

    /** The Haki strip's width on {@code canvas}. */
    static int chipsWidth(UiCanvas canvas, List<AbilityPanel.Chip> chips) {
        int w = 0;
        for (int i = 0; i < chips.size(); i++) {
            AbilityPanel.Chip chip = chips.get(i);
            w += canvas.width(chip.key()) + 2 * CHIP_PAD + GAP - 1 + canvas.width(chip.name()) + (i > 0 ? CHIP_GAP : 0);
        }
        return w;
    }

    /** The panel's layout on {@code canvas} (text widths measured once, the art drawn up once). */
    public static Layout layout(UiCanvas canvas, AbilityPanel.Panel panel) {
        int[] keys = new int[2];
        int[] names = new int[2];
        boolean waits = false;
        List<AbilityPanel.Row> all = panel.rows();
        for (int i = 0; i < all.size(); i++) {
            AbilityPanel.Row row = all.get(i);
            int part = panel.split() >= 0 && i >= panel.split() ? 1 : 0;
            keys[part] = Math.max(keys[part], canvas.width(row.keys()) + 2 * CHIP_PAD);
            names[part] = Math.max(names[part], canvas.width(row.name() + (row.locked() ? " " + row.needs() : "")));
            waits |= row.of() > 0;
        }
        int keyWidth = keys[0];
        int keyWidth2 = keys[1];
        // the name column's right end, measured from the fruit's keys' column: the wider of the two parts
        int nameWidth = Math.max(names[0], keys[1] + names[1] - keys[0]);
        int tail = waits ? canvas.width(WIDEST) : 0;
        int body = all.isEmpty() ? 0 : keyWidth + GAP + nameWidth + (tail > 0 ? GAP + tail : 0);
        int header = emblemWidth(panel) + 3 + canvas.width(panel.title()) + 1
            + (panel.subtitle().isEmpty() ? 0 : TITLE_GAP + canvas.width(panel.subtitle()));
        if (panel.split() >= 0) {
            header = Math.max(header, canvas.width(AbilityPanel.ABILITIES) + 1 + (panel.note().isEmpty() ? 0
                : TITLE_GAP + canvas.width(panel.note())));
        }
        int chips = chipsWidth(canvas, panel.haki());
        int foot = panel.footer().isEmpty() ? 0 : (int) Math.ceil(canvas.width(panel.footer()) * FOOT_SCALE);
        int width = 2 + PAD + Math.max(Math.max(body, header), Math.max(chips, foot)) + PAD + 2;
        int rowsTop = PAD + HEADER + 5;
        int y = rowsTop + panel.rows().size() * LINE + (panel.split() >= 0 ? SECTION : 0);
        int chipsTop = -1;
        if (!panel.haki().isEmpty()) {
            chipsTop = y + 3;
            y = chipsTop + LINE;
        }
        int footTop = -1;
        if (!panel.footer().isEmpty()) {
            footTop = y + 2;
            y = footTop + FOOT_LINE;
        }
        boolean fruit = panel.theme() == AbilityPanel.Theme.FRUIT;
        int height = y + PAD - 2 + (fruit ? 2 : 0); // the Fruit card: room for the sprig at its lower corner under the grey line
        HudArt.Sprite emblem = fruit ? HudArt.fruitEmblem() : HudArt.styleEmblem();
        HudArt.Sprite decor = fruit ? HudArt.vine(width, height) : new HudArt.Sprite();
        float ruleLength = width - (2 + PAD) - PAD - 1;
        HudArt.Sprite rule = fruit ? HudArt.stemRule(ruleLength) : HudArt.swordRule(ruleLength);
        return new Layout(panel, width, height, keyWidth, nameWidth, tail, rowsTop, chipsTop, footTop, emblem, decor, rule, keyWidth2);
    }

    /** Where line {@code i} of the board starts: under the ABILITIES heading from its split on. */
    public static int rowTop(Layout layout, int i) {
        int split = layout.panel().split();
        return layout.rowsTop() + i * LINE + (split >= 0 && i >= split ? SECTION : 0);
    }

    /** Draws the panel with its bottom-left corner at ({@code left}, {@code bottom}), {@code scale} times its size. */
    public static void draw(UiCanvas c, Layout layout, int left, int bottom, float scale) {
        AbilityPanel.Panel panel = layout.panel();
        Look look = look(panel);
        boolean fruit = panel.theme() == AbilityPanel.Theme.FRUIT;
        int w = layout.width();
        int h = layout.height();
        c.push();
        c.translate(left, bottom - h * scale);
        c.scale(scale);
        c.batch(() -> {
            // the card, its corners cut, its border, its lit top edge and its preset's colour down the left
            c.gradient(1, 1, w - 1, h - 1, look.top(), look.bottom());
            c.fill(1, 0, w - 1, 1, look.edge());
            c.fill(0, 1, 1, h - 1, look.border());
            c.fill(w - 1, 1, w, h - 1, look.border());
            c.fill(1, h - 1, w - 1, h, look.border());
            c.fill(1, 1, 3, h - 1, look.bar());
            layout.emblem().draw(c, 2 + PAD - 1, PAD - 1, 1.0F, EMBLEM);
            layout.decor().draw(c, 0, 0, 1.0F, 1.0F); // the Fruit card's vine over its edge
        });
        int x = 2 + PAD;
        int titleX = x + emblemWidth(panel) + 2;
        int titleY = PAD + (HEADER - 8) / 2;
        c.text(panel.title(), titleX, titleY, panel.accent(), true);
        if (!panel.subtitle().isEmpty()) {
            c.text(panel.subtitle(), titleX + c.width(panel.title()) + 1 + TITLE_GAP, titleY, look.subtitle(), false);
        }
        // under the title: the preset's rule (the Style card's sword, the Fruit card's stem), the Haki energy filling it
        int ruleY = PAD + HEADER + 1;
        int right = w - PAD - 1;
        int from = fruit ? x : x + Math.round(HudArt.BLADE_FROM);
        if (panel.energy() >= 0.0) {
            int to = from + (int) Math.round((right - 3 - from) * panel.energy());
            c.fill(from, ruleY, to, ruleY + 2, AbilityPanel.ENERGY);
        }
        c.batch(() -> layout.rule().draw(c, x, ruleY, 1.0F, 1.0F));
        List<AbilityPanel.Row> rows = panel.rows();
        if (panel.split() >= 0) {
            // 6.7.2: the second part of a fruit's board, the powers that are not the fruit's: a faint red rule, the word ABILITIES in the
            // Abilities' red with the blade's state beside it, and the card's left bar red down that part
            int head = layout.rowsTop() + panel.split() * LINE;
            int end = rowTop(layout, rows.size() - 1) + LINE - 1;
            c.fill(1, head + 1, 3, Math.min(h - 1, end), STYLE.bar());
            c.fill(x, head + 1, right, head + 2, STYLE.rule());
            c.text(AbilityPanel.ABILITIES, x, head + 4, AbilityPanel.STYLE_RED, true);
            if (!panel.note().isEmpty()) {
                c.text(panel.note(), x + c.width(AbilityPanel.ABILITIES) + 1 + TITLE_GAP, head + 4, STYLE.subtitle(), false);
            }
        }
        for (int i = 0; i < rows.size(); i++) {
            AbilityPanel.Row row = rows.get(i);
            int top = rowTop(layout, i);
            int chip = c.width(row.keys()) + 2 * CHIP_PAD;
            double share = row.ready();
            boolean waiting = share < 1.0;
            boolean dim = row.locked() || waiting;
            // the key cap, right-aligned in the keys' column so the names line up; the move's colour as its underline
            int chipLeft = x + layout.keys(i) - chip;
            c.fill(chipLeft, top - 1, chipLeft + chip, top + 8, row.locked() ? look.chipShade() : look.chip());
            c.fill(chipLeft, top + 8, chipLeft + chip, top + 9, dim ? look.chipShade() : (row.colour() & 0x00FFFFFF) | 0xA0000000);
            if (waiting && !row.locked()) {
                c.fill(chipLeft, top + 8, chipLeft + (int) Math.round(chip * share), top + 9, (row.colour() & 0x00FFFFFF) | 0x70000000);
            }
            c.text(row.keys(), chipLeft + CHIP_PAD, top, dim ? AbilityPanel.DIM : AbilityPanel.TEXT, false);
            int nameX = x + layout.keys(i) + GAP;
            c.text(row.name(), nameX, top, dim ? AbilityPanel.DIM : row.colour(), false);
            if (row.locked()) {
                c.text(" " + row.needs(), nameX + c.width(row.name()), top, 0xFF5A5260, false);
            }
            if (waiting && layout.tail() > 0) {
                String tail = AbilityPanel.seconds(row.left());
                c.text(tail, x + layout.keyWidth() + GAP + layout.nameWidth() + GAP + layout.tail() - c.width(tail), top, AbilityPanel.DIM, false);
            }
        }
        if (layout.chipsTop() >= 0) {
            int top = layout.chipsTop();
            c.fill(x, top - 3, right, top - 2, (look.rule() & 0x00FFFFFF) | 0x38000000);
            int cx = x;
            for (AbilityPanel.Chip chip : panel.haki()) {
                int cap = c.width(chip.key()) + 2 * CHIP_PAD;
                c.fill(cx, top - 1, cx + cap, top + 8, look.chip());
                c.fill(cx, top + 8, cx + cap, top + 9, chip.on() ? chip.colour() : (chip.colour() & 0x00FFFFFF) | 0x50000000);
                c.text(chip.key(), cx + CHIP_PAD, top, AbilityPanel.TEXT, false);
                int nameX = cx + cap + GAP - 1;
                c.text(chip.name(), nameX, top, chip.on() ? chip.colour() : 0xFFB4ACB6, chip.on());
                cx = nameX + c.width(chip.name()) + CHIP_GAP;
            }
        }
        if (layout.footTop() >= 0) {
            c.push();
            c.translate(x, layout.footTop());
            c.scale(FOOT_SCALE);
            c.text(panel.footer(), 0, 0, AbilityPanel.FOOT, false);
            c.pop();
        }
        c.pop();
    }
}
