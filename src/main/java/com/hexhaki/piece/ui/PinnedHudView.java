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

import com.hexhaki.piece.cooking.SeaBook;
import com.hexhaki.piece.cooking.SeaPlan;
import com.hexhaki.piece.cooking.Seafood;
import java.util.List;

/**
 * Sea Living's pinned shopping list on the HUD: the dish, piece or outfit pinned from its plan (and how many), then each raw thing it
 * takes with how many are held against how many are needed (green and ticked once in hand, or left out with "missing only"), then
 * how many steps of making follow. In the screen's top left corner, which no other part of the HUD uses, on the same faint dark card as
 * the tracked quests on the right. Pure; client/cooking/PinnedList draws it from the player's inventory.
 */
public final class PinnedHudView {
    public static final int WIDTH = 132;
    static final int PAD = 4;
    /** The most things listed; the rest are counted on a last line. */
    public static final int MOST = 8;
    static final int TITLE = 0xFFF4D67A;
    static final int TEXT = 0xFFE8E0C8;
    static final int DONE = 0xFF7FD87F;
    static final int ACCENT = 0x9048B3A8;

    private PinnedHudView() {
    }

    /** The pinned page's name and icon ("item:..." or "outfit:..."). */
    static String[] named(String key) {
        if (key.startsWith("outfit:")) {
            SeaBook.Outfit o = SeaBook.outfit(key.substring(7));
            return o == null ? null : new String[] {o.name(), "hexhaki:" + o.chest()};
        }
        String id = key.substring(5);
        return new String[] {Seafood.title(id), "hexhaki:" + id};
    }

    /** Draws the card for {@code key} ({@code count} of it) planned from {@code p}; nothing for no pin. Returns the card's height. */
    public static int draw(UiCanvas c, int width, int height, String key, int count, SeaPlan.Plan p, boolean missingOnly) {
        if (key == null || p == null) {
            return 0;
        }
        String[] named = named(key);
        if (named == null) {
            return 0;
        }
        List<Object[]> list = SeaPlan.shopping(p);
        int shortCount = 0;
        for (Object[] line : list) {
            shortCount += (Integer) line[1] < (Integer) line[2] ? 1 : 0;
        }
        List<Object[]> shown = missingOnly ? list.subList(0, shortCount) : list;
        // the card never takes more than half the screen's height: on a short screen fewer things are listed, the rest counted
        int fixed = 1 + (p.ready() ? 1 : 0) + (p.steps().isEmpty() ? 0 : 1);
        int room = Math.max(1, Math.max(3, (height / 2 - 10) / 10) - fixed);
        int rows = shown.size() <= Math.min(MOST, room) ? shown.size() : Math.max(0, Math.min(MOST, room - 1));
        boolean more = shown.size() > rows;
        int lines = fixed + rows + (more ? 1 : 0);
        int x0 = 4;
        int x1 = x0 + WIDTH;
        int y = 4;
        int h = PAD + 12 + (lines - 1) * 10 + PAD - 1;
        c.fill(x0, y, x1, y + h, 0x70000000);
        c.fill(x0, y, x0 + 1, y + h, ACCENT);
        y += PAD;
        // the pinned dish, piece or outfit and how many
        c.item(named[1], x0 + PAD, y - 1, 10);
        // the name trimmed on its own, so how many is always shown
        String times = count > 1 ? " x" + count : "";
        String name = c.fit(named[0], WIDTH - 2 * PAD - 13 - c.width(times));
        c.text(name + times, x0 + PAD + 13, y, TITLE, true);
        y += 12;
        if (p.ready()) {
            c.text(c.fit("Everything is in hand.", WIDTH - 2 * PAD), x0 + PAD, y, DONE, true);
            y += 10;
        }
        for (int k = 0; k < rows; k++) {
            Object[] line = shown.get(k);
            String item = (String) line[0];
            int held = (Integer) line[1];
            int need = (Integer) line[2];
            boolean ok = held >= need;
            String fraction = held + "/" + need;
            int fw = c.width(fraction);
            c.item(item.indexOf(':') >= 0 ? item : "hexhaki:" + item, x0 + PAD, y - 1, 9);
            // what is in hand is marked "+" as well as green, beside its count, so the state never rests on colour alone
            c.text(c.fit((ok ? "+ " : "") + Seafood.title(item), WIDTH - 2 * PAD - 12 - fw - 3), x0 + PAD + 12, y, ok ? DONE : TEXT, true);
            c.text(fraction, x1 - PAD - fw, y, ok ? DONE : 0xFFFFFFFF, true);
            y += 10;
        }
        if (more) {
            c.text(c.fit("and " + (shown.size() - rows) + " more in the book", WIDTH - 2 * PAD), x0 + PAD, y, TEXT, true);
            y += 10;
        }
        if (!p.steps().isEmpty()) {
            int n = p.steps().size();
            c.text(c.fit("Then " + n + (n == 1 ? " step" : " steps") + " to make it", WIDTH - 2 * PAD), x0 + PAD, y, 0xFFB8B0A0, true);
        }
        return h;
    }
}
