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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.island.DeedRules;
import com.hexhaki.piece.island.Isle;
import com.hexhaki.piece.network.S2CDeed;
import com.hexhaki.piece.siege.SiegeRules;
import com.hexhaki.piece.world.IslandSide;

/**
 * An island's deed as its mayor lays it out (pure), in the look of the Captain's Log: the island drawn at the left as the chart draws it,
 * what it is and what holding it brings at the right, and under them what it takes to raise one's flag over it. One already held says
 * whose it is; one's own, what it has paid so far.
 */
public final class DeedView {
    static final int GOLD = 0xFFFFD862;
    static final int HEAD = 40;

    public record Layout(int x0, int y0, int x1, int y1) {
        public static Layout of(int width, int height) {
            int w = Math.min(404, width - 12);
            int h = Math.min(218, height - 12);
            return new Layout((width - w) / 2, (height - h) / 2, (width - w) / 2 + w, (height - h) / 2 + h);
        }

        int[] close() {
            return new int[] {this.x1 - 17, this.y0 + 6, this.x1 - 6, this.y0 + 17};
        }

        int foot() {
            return this.y1 - 30;
        }

        /** The island's picture. */
        int[] map() {
            int side = Math.min(this.foot() - this.y0 - HEAD - 14, (this.x1 - this.x0) * 42 / 100);
            return new int[] {this.x0 + 9, this.y0 + HEAD + 7, this.x0 + 9 + side, this.foot() - 7};
        }

        int[] raise() {
            return new int[] {this.x1 - 9 - Math.min(150, (this.x1 - this.x0) / 2 - 20), this.y1 - 24, this.x1 - 9, this.y1 - 6};
        }
    }

    private DeedView() {
    }

    /** Whether a flag can be raised over it: not one's own yet, and nothing keeps this player from it. */
    public static boolean ready(S2CDeed d) {
        return !d.isle().mine() && d.refused().isEmpty();
    }

    /** "close", "raise", or null. */
    public static String at(Layout l, S2CDeed d, double x, double y) {
        if (LogbookView.inside(l.close(), x, y)) {
            return "close";
        }
        return !d.isle().mine() && LogbookView.inside(l.raise(), x, y) ? "raise" : null;
    }

    public static void draw(UiCanvas c, Layout l, S2CDeed d, String hover, double time) {
        Isle i = d.isle();
        DeckUi.panel(c, l.x0, l.y0, l.x1, l.y1);
        DeckUi.header(c, l.x0 + 1, l.y0 + 1, l.x1 - 1, l.y0 + HEAD);
        DeckUi.badge(c, i.owner().isEmpty() ? Glyph.ISLAND : Glyph.CROWN, l.x0 + 9, l.y0 + 9, 22, 2, 0xDDB257);
        String over = i.mine() ? "Your territory" : !i.owner().isEmpty() ? "Held by " + i.owner() : "Under nobody's flag";
        c.bigText(c.fit(i.name(), (l.x1 - l.x0 - 150) * 2 / 3), l.x0 + 37, l.y0 + 7, i.mine() ? GOLD : DeckUi.TEXT, true, 1.5F);
        c.text(over, l.x0 + 37, l.y0 + 24, DeckUi.DIM, false);
        String label = i.mine() ? "PAID SO FAR" : "WHO COMES FOR IT";
        String sum = i.mine() ? Glyph.HEX + HexRules.brief(d.earned()) : d.foes() == Faction.MARINE ? "The Marines" : "Pirates";
        int right = l.x1 - 24;
        c.text(label, right - c.width(label), l.y0 + 9, DeckUi.BRASS_DARK, false);
        c.text(sum, right - c.width(sum), l.y0 + 20, i.mine() ? GOLD : DeckUi.TEXT, false);
        DeckUi.closeButton(c, l.close(), "close".equals(hover));

        int[] b = l.map();
        c.gradient(b[0], b[1], b[2], b[3], 0xFF16405C, 0xFF0D2A42);
        double k = Math.max(i.radius() * 2.75 / Math.min(b[2] - b[0], b[3] - b[1]), 1.0);
        ChartView.isle(c, b, i, (b[0] + b[2]) / 2.0, (b[1] + b[3]) / 2.0, k, false, time);
        DeckUi.border(c, b[0], b[1], b[2], b[3], i.mine() ? GOLD : DeckUi.BRASS_DARK);

        int x = b[2] + 11;
        int w = l.x1 - 10 - x;
        int y = b[1];
        y = ChartView.fact(c, "Land", i.mine() ? "Yours" : !i.owner().isEmpty() ? "Private" : i.side() == IslandSide.MARINE ? "Marines"
            : i.side() == IslandSide.PIRATE ? "Pirates" : "Free", x, y, w);
        y = ChartView.fact(c, "Across", count(Math.round(i.radius() * 2 / 10.0) * 10) + " blocks", x, y, w);
        y = ChartView.fact(c, "People", String.valueOf(i.people()), x, y, w);
        y = ChartView.fact(c, "Tax a day", count(i.tax()) + " Hexes", x, y, w);
        if (!i.mine()) {
            y = ChartView.fact(c, "War chest", count(d.price()) + " Hexes", x, y, w);
        }
        y += 3;
        DeckUi.rule(c, x, y, l.x1 - 10);
        y += 6;
        Object[][] brings = i.mine() ? new Object[][] {{Glyph.HEX, "Everyone who lives there pays tax each day, into the bank"},
            {Glyph.CROWN, "Its people treat whoever holds it as royalty"}, {Glyph.SHIELD, "No Marines and no pirates come ashore"},
            {Glyph.POSTER, "No heat on its soil, for its owner and their crew"}}
            : new Object[][] {{Glyph.ISLAND, "Hold the ground round your flag for " + SiegeRules.HOLD / 1200 + " minutes"},
                {Glyph.SWORDS, "Beat the " + SiegeRules.WAVES + " waves that land"},
                {Glyph.SKULL, d.foes() == Faction.MARINE ? "Then beat the admiral they send" : "Then beat the captain they send"},
                {Glyph.HEX, "It pays tax each day, and counts toward your rank"}};
        for (Object[] one : brings) {
            if (y + 9 > l.foot() - 3) {
                break;
            }
            DeckUi.symbol(c, (Glyph) one[0], x, y - 1, 1);
            y = c.wrap((String) one[1], x + 14, y, w - 14, DeckUi.TEXT, 10, y + 20 > l.foot() - 3 ? 1 : 2) + 3;
        }

        DeckUi.rule(c, l.x0 + 1, l.foot(), l.x1 - 1);
        int foot = l.y1 - 19;
        if (!i.mine()) {
            boolean ready = ready(d);
            int room = l.raise()[0] - l.x0 - 16;
            String word = ready ? "If the flag falls, a quarter of it is lost" : d.refused();
            c.wrap(word, l.x0 + 10, c.width(word) > room ? foot - 5 : foot, room, ready ? DeckUi.DIM : DeckUi.RED, 10, 2);
            DeckUi.button(c, l.raise(), "Raise your flag: " + HexRules.brief(d.price()), true, ready, "raise".equals(hover));
        } else {
            c.text(c.fit("Tax comes in every day, and waits " + DeedRules.KEPT + " days for an owner who is away.", l.x1 - l.x0 - 20), l.x0 + 10, foot,
                DeckUi.DIM, false);
        }
    }

    static String count(long n) {
        return ChartView.count(n);
    }
}
