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
package com.hexhaki.piece;

import com.hexhaki.piece.ui.LogbookView;
import com.hexhaki.piece.ui.Silhouette;
import com.hexhaki.piece.ui.UiCanvas;
import java.util.List;

/**
 * 2.2.4: the one menu (the Captain's Log: Overview, Style &amp; Haki, Devil Fruit) and the start menu's silhouettes: the pages' rows,
 * scrolling, picking, binding and hit tests; the figures' outlines and the shape fill that draws them.
 */
public final class MenuTests {
    /**
     * 2.4.6 (the owner: "100 is pure good, 0 is neutal, -100 pure evil"): the alignment's rules, the sounds evil plays by gender, and the
     * log's bar (pure evil at its left end, neutral in the middle, pure good at its right end).
     */
    static void alignment() {
        Check.that(com.hexhaki.piece.Alignment.clamp(-250) == -100 && com.hexhaki.piece.Alignment.clamp(250) == 100
            && com.hexhaki.piece.Alignment.clamp(7) == 7, "alignment runs -100..100");
        Check.that("Pure Evil".equals(com.hexhaki.piece.Alignment.label(-100)) && "Evil".equals(com.hexhaki.piece.Alignment.label(-60))
            && "Neutral".equals(com.hexhaki.piece.Alignment.label(0)) && "Good".equals(com.hexhaki.piece.Alignment.label(40))
            && "Pure Good".equals(com.hexhaki.piece.Alignment.label(100)), "its names along the bar");
        Check.that(com.hexhaki.piece.Alignment.evil(-25) && !com.hexhaki.piece.Alignment.evil(-24) && com.hexhaki.piece.Alignment.good(25)
            && !com.hexhaki.piece.Alignment.good(24) && !com.hexhaki.piece.Alignment.evil(0) && !com.hexhaki.piece.Alignment.good(0),
            "evil from -25 down, good from 25 up, neutral between");
        Check.near(com.hexhaki.piece.Alignment.along(-100), 0.0, 1e-9, "pure evil at the bar's left end");
        Check.near(com.hexhaki.piece.Alignment.along(0), 0.5, 1e-9, "neutral in its middle");
        Check.near(com.hexhaki.piece.Alignment.along(100), 1.0, 1e-9, "pure good at its right end");
        Check.that(com.hexhaki.piece.Alignment.evilVoice(Gender.FEMALE).endsWith("_female")
            && com.hexhaki.piece.Alignment.evilVoice(Gender.MALE).endsWith("_male")
            && com.hexhaki.piece.Alignment.evilVoice(Gender.UNSET).endsWith("_male")
            && com.hexhaki.piece.Alignment.evilRelease(Gender.FEMALE).endsWith("_female"), "a woman's voice for a woman, a man's otherwise");
        for (String sound : com.hexhaki.piece.Alignment.SOUNDS) {
            Check.that(java.util.Arrays.asList(com.hexhaki.piece.Alignment.SOUNDS).contains(com.hexhaki.piece.Alignment.evilVoice(Gender.FEMALE))
                && sound.startsWith("piece.conqueror.evil_"), "every alignment sound is registered (" + sound + ")");
        }
        // the log draws it on the overview: the pointer where the value is, red filled towards evil, gold towards good
        LogbookView.Data evil = LogbookView.sample(0, false);
        Check.that(evil.profile().alignment() == -60, "the preview's pirate is evil");
    }

    public static void main(String[] args) {
        rows();
        abilities();
        scrolling();
        binding();
        hits();
        nika();
        silhouettes();
        fill();
        alignment();
        Check.done("MenuTests");
    }

    /** Measures text at 6 px a letter and adds up the area it is asked to fill (in unscaled pixels). */
    static final class Measure implements UiCanvas {
        double area;
        float scale = 1;
        final java.util.ArrayDeque<Float> stack = new java.util.ArrayDeque<>();

        public void fill(int x0, int y0, int x1, int y1, int argb) {
            this.area += Math.abs((double) (x1 - x0) * (y1 - y0)) * this.scale * this.scale;
        }

        public void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
        }

        public void text(String text, int x, int y, int argb, boolean shadow) {
        }

        public int width(String text) {
            return text.length() * 6;
        }

        public void face(int x, int y, int size) {
        }

        public void push() {
            this.stack.push(this.scale);
        }

        public void translate(float x, float y) {
        }

        public void scale(float factor) {
            this.scale *= factor;
        }

        public void pop() {
            this.scale = this.stack.pop();
        }
    }

    /**
     * 6.7.2: the log's Abilities page, its second part (ui/AbilitiesPage): every power that is not the fruit's, each with the key as it
     * is pressed (behind the modifier when a fruit holds the keys), WiFi Haki with the Conqueror's Haki, Galaxy Impact with its quest.
     */
    static void abilities() {
        com.hexhaki.piece.ui.AbilitiesPage.Keys kit = new com.hexhaki.piece.ui.AbilitiesPage.Keys("LMB", "RMB", "N", "M", "Alt");
        LogbookView.Section none = com.hexhaki.piece.ui.AbilitiesPage.section(kit, false, false);
        Check.that(none.title().equals("Abilities") && none.entries().size() == 5 && none.status().equals("3 of 5 open"),
            "the blade's three lines open to anyone, WiFi Haki and Galaxy Impact locked: " + none.status());
        LogbookView.Entry galaxy = none.entries().get(4);
        Check.that(galaxy.name().equals("Galaxy Impact") && galaxy.key().equals("Alt+M") && !galaxy.open()
            && galaxy.lock().contains("level 200") && galaxy.lock().contains("Ryou"), "Galaxy Impact behind Alt with a fruit, its quest the lock");
        Check.that(none.entries().get(3).key().equals("Alt+N hold") && none.entries().get(0).key().equals("LMB")
            && none.entries().get(2).key().equals("Ctrl+LMB"), "behind Alt only N and M: the mouse stays the blade's");
        LogbookView.Section all = com.hexhaki.piece.ui.AbilitiesPage.section(
            new com.hexhaki.piece.ui.AbilitiesPage.Keys("LMB", "RMB", "N", "M", ""), true, true);
        Check.that(all.status().equals("5 of 5 open") && all.entries().get(4).key().equals("M") && all.entries().get(3).key().equals("N hold"),
            "no fruit: the second page on the keys themselves, everything open");
        Check.that(all.about().get(1).startsWith("No Devil Fruit yet") && none.about().get(1).contains("hold Alt"),
            "the heading says how the keys reach it, with a fruit or without");
        Check.that(!all.about().get(1).contains("tap of R") && !none.about().get(1).contains("mode"), "no mode to switch, for any fruit");
        for (LogbookView.Entry e : all.entries()) {
            Check.that(e.ability() < 0 && !e.description().isEmpty() && e.description().length() < 700,
                "no quick slot, a description that fits the detail: " + e.name());
        }
        Check.that(LogbookView.sample(2, false).page(LogbookView.ABILITIES).get(0).title().equals("Abilities"), "the sample page: the Abilities first");
    }

    static void rows() {
        LogbookView.Data data = LogbookView.sample(0, false);
        Check.that(String.join(" ", LogbookView.TABS).equals("Masteries Haki Fruit Quests Legend Abilities Crew Bank Map")
            && LogbookView.TABS[LogbookView.HAKI].equals("Haki") && LogbookView.TABS[LogbookView.FRUIT].equals("Fruit")
            && LogbookView.TABS[LogbookView.ABILITIES].equals("Abilities") && LogbookView.TABS[LogbookView.BANK].equals("Bank")
            && LogbookView.TABS[LogbookView.MAP].equals("Map"), "the log's pages, the Haki before the Fruit");
        Check.that(data.page(LogbookView.OVERVIEW).isEmpty(), "the overview has no list");
    }

    /** 5.7.2: a list page of 40 lines, for the scrolling (no real page is that long since the Style & Haki page went in 5.7.0). */
    static final List<LogbookView.Section> LONG = long40();

    static List<LogbookView.Section> long40() {
        List<LogbookView.Entry> entries = new java.util.ArrayList<>();
        for (int i = 0; i < 40; i++) {
            entries.add(LogbookView.Entry.of("Move " + i, "Z", "tap", "A move.", true, ""));
        }
        return List.of(new LogbookView.Section("A long page", "", 0xFF8A2030, 0.5F, List.of("Forty moves."), entries));
    }

    static void scrolling() {
        LogbookView.Data data = LogbookView.sample(0, false);
        for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}}) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1]);
            Check.that(l.x0() >= 0 && l.x1() <= size[0] && l.y0() >= 0 && l.y1() <= size[1], "the panel fits a " + size[0] + "x" + size[1] + " screen");
            List<LogbookView.Row> rows = LogbookView.rows(LONG); // 5.7.2: a page longer than any screen (the Style & Haki page's gone)
            int max = LogbookView.maxScroll(l, rows);
            Check.that(max >= 0 && max < rows.size(), "scrolling stops with the last rows filling the list");
            LogbookView.State state = new LogbookView.State(LogbookView.FRUIT);
            state.picked = rows.size() - 1;
            LogbookView.reveal(l, rows, state);
            Check.that(state.scroll == max, "picking the last row scrolls to the end");
            state.picked = 0;
            LogbookView.reveal(l, rows, state);
            Check.that(state.scroll == 0, "picking the first row scrolls back to the top");
        }
    }

    static void binding() {
        LogbookView.Data data = LogbookView.sample(0, false);
        // the original's Haki Projection (103) and Haki Grip (101): no page offers them
        for (LogbookView.Section section : data.page(LogbookView.ABILITIES)) {
            for (LogbookView.Entry e : section.entries()) {
                Check.that(e.ability() != 103 && e.ability() != 101, "no page offers the Galaxy Fist or the Haki Grip (" + section.title() + ")");
            }
        }
        LogbookView.State state = new LogbookView.State(LogbookView.FRUIT);
        int bound = 0;
        for (com.hexhaki.piece.ui.FruitView.Card card : data.shop().cards()) {
            state.movePick = card.offer().id();
            int slot = LogbookView.bindable(data, state);
            Check.that(slot == (data.shop().open(card) ? card.ability() : -1), "a kit fruit's open move can be a quick one: " + card.offer().name());
            bound += slot >= 0 ? 1 : 0;
        }
        Check.that(bound > 0, "one of them at least");
        state.tab = LogbookView.OVERVIEW;
        Check.that(LogbookView.bindable(data, state) == -1, "a mastery cannot");
    }

    static void hits() {
        Measure c = new Measure();
        LogbookView.Data data = LogbookView.sample(2, false);
        LogbookView.Layout l = LogbookView.Layout.of(640, 360, LogbookView.ABILITIES);
        LogbookView.State state = new LogbookView.State(LogbookView.ABILITIES);
        int listX = l.list()[0] + 10;
        Check.that(("row:0").equals(LogbookView.at(c, l, data, state, listX, l.top() + 4)), "the list's first row is under the pointer at its top");
        state.scroll = 3;
        Check.that(("row:3").equals(LogbookView.at(c, l, data, state, listX, l.top() + 4)), "scrolled, the top row is the first shown");
        int[] tab = l.tab(LogbookView.FRUIT);
        Check.that(("tab:" + LogbookView.FRUIT).equals(LogbookView.at(c, l, data, state, (tab[0] + tab[2]) / 2, (tab[1] + tab[3]) / 2)),
            "the Fruit tab where it is drawn");
        int[] close = l.close();
        Check.that(("close").equals(LogbookView.at(c, l, data, state, (close[0] + close[2]) / 2, (close[1] + close[3]) / 2)),
            "the X closes it, top right");
        for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}, {1920, 1080}}) {
            for (int page = 0; page < LogbookView.TABS.length; page++) {
                LogbookView.Layout s = LogbookView.Layout.of(size[0], size[1], page);
                Check.that(s.top() < s.bottom() - 100 && s.list()[1] < s.detail()[0], "a body with room in its two columns at " + size[0]);
                for (int t = 0; t < LogbookView.TABS.length; t++) {
                    int[] box = s.tab(t);
                    Check.that((box[2] < s.close()[0] || box[1] > s.close()[3]) && box[2] <= s.x1() - 4, "the tabs clear of the X, inside the log at "
                        + size[0]);
                    Check.that(t == 0 || box[0] >= s.tab(t - 1)[2], "no tab over another at " + size[0]);
                }
            }
        }
    }

    /** The Fruit tab: every move picked where its card is drawn, bought with its button (a dear one asked twice), the Nika's upgrades. */
    static void nika() {
        for (boolean nika : new boolean[] {false, true}) {
            LogbookView.Data data = LogbookView.sample(2, nika);
            com.hexhaki.piece.ui.FruitView.Data shop = data.shop();
            for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}}) {
                LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1], LogbookView.FRUIT);
                LogbookView.State state = new LogbookView.State(LogbookView.FRUIT);
                java.util.Set<String> found = new java.util.HashSet<>();
                for (int s = 0; s <= com.hexhaki.piece.ui.FruitView.maxScroll(l, shop); s++) {
                    state.scroll = s;
                    for (int y = l.top(); y < l.bottom(); y += 5) {
                        for (int x = l.x0(); x < l.x1(); x += 9) {
                            String at = LogbookView.at(new Measure(), l, data, state, x, y);
                            if (at != null) {
                                found.add(at);
                            }
                        }
                    }
                }
                for (com.hexhaki.piece.ui.FruitView.Card card : shop.cards()) {
                    Check.that(found.contains("move:" + card.offer().id()), card.offer().name() + " can be reached at " + size[0]);
                }
                Check.that(!nika || found.contains("move:up:0") && found.contains("move:up:2"), "the Nika fruit's upgrades under its moves");
                Check.that(nika || found.contains("slot:8"), "the nine quick slots with a kit fruit");
            }
            LogbookView.State s = new LogbookView.State(LogbookView.FRUIT);
            shop = new com.hexhaki.piece.ui.FruitView.Data(shop.fruit(), shop.name(), shop.colour(), shop.item(), shop.cards(), shop.bought(), 200,
                shop.upgrades(), shop.upgradePoints());
            int asked = 0;
            for (com.hexhaki.piece.ui.FruitView.Card card : shop.cards()) {
                s.movePick = card.offer().id();
                boolean can = !shop.open(card) && shop.refusal(card).isEmpty();
                String first = com.hexhaki.piece.ui.FruitView.press(shop, s, 10.0);
                String second = first != null ? first : com.hexhaki.piece.ui.FruitView.press(shop, s, 11.0);
                Check.that(can ? card.offer().id().equals(second) : second == null, card.offer().name() + ": its button buys it only when it can be bought");
                asked += can && first == null ? 1 : 0;
            }
            Check.that(asked > 0, "a dear move is asked about twice");
        }
    }

    /** The figures: closed, mirrored, eight heads tall, the man broad in the shoulders, the woman narrow in the waist. */
    static void silhouettes() {
        for (boolean woman : new boolean[] {false, true}) {
            float[][] o = Silhouette.outline(woman);
            float[] xs = o[0];
            float[] ys = o[1];
            float top = Float.MAX_VALUE;
            float bottom = -Float.MAX_VALUE;
            float wide = 0;
            for (int i = 0; i < xs.length; i++) {
                top = Math.min(top, ys[i]);
                bottom = Math.max(bottom, ys[i]);
                wide = Math.max(wide, Math.abs(xs[i]));
            }
            String who = woman ? "the woman" : "the man";
            Check.near(top, 0, 0.02, who + "'s crown at the top");
            Check.near(bottom, Silhouette.HEADS, 0.02, who + "'s soles eight heads down");
            Check.that(wide < 1.45F, who + " fits a card (arms out at most 1.45 heads)");
            Check.near(area(xs, ys, 1), area(xs, ys, -1), 0.02, who + " is mirrored left to right");
            for (int i = 0; i < xs.length; i++) {
                int j = (i + 1) % xs.length;
                Check.that(Math.hypot(xs[j] - xs[i], ys[j] - ys[i]) < 0.12, who + "'s outline is smooth (no long straight jumps)");
            }
        }
        Check.that(halfWidth(false, 1.62F) > halfWidth(true, 1.62F) + 0.15F, "the man's shoulders are broader");
        Check.that(halfWidth(true, 3.95F) > halfWidth(true, 3.1F) * 1.3F, "the woman's hips are well wider than her waist");
        Check.that(halfWidth(true, 3.1F) < halfWidth(false, 3.1F), "her waist is narrower than his");
    }

    /** Twice the area of the outline's half on one side of the middle line ({@code side} 1 right, -1 left), clipped at x = 0. */
    static double area(float[] xs, float[] ys, int side) {
        double sum = 0;
        for (int i = 0; i < xs.length; i++) {
            int j = (i + 1) % xs.length;
            double x0 = Math.max(0, side * xs[i]);
            double x1 = Math.max(0, side * xs[j]);
            sum += (x0 + x1) * (ys[j] - ys[i]) / 2;
        }
        return Math.abs(sum);
    }

    /** The body's half width at height y (its outermost edge left of the arms: the first crossing out from the middle). */
    static float halfWidth(boolean woman, float y) {
        float[][] o = Silhouette.outline(woman);
        float best = Float.MAX_VALUE;
        for (int i = 0; i < o[0].length; i++) {
            int j = (i + 1) % o[0].length;
            float y0 = o[1][i];
            float y1 = o[1][j];
            if ((y0 <= y && y1 > y || y1 <= y && y0 > y)) {
                float x = o[0][i] + (y - y0) / (y1 - y0) * (o[0][j] - o[0][i]);
                if (x > 0.01F) {
                    best = Math.min(best, x);
                }
            }
        }
        return best;
    }

    /** The shape fill covers what the outline encloses (to within its quarter-pixel rows), concave parts and gaps left empty. */
    static void fill() {
        for (boolean woman : new boolean[] {false, true}) {
            float[][] o = Silhouette.outline(woman);
            float height = 120;
            float unit = height / Silhouette.HEADS;
            float[] xs = new float[o[0].length];
            float[] ys = new float[o[0].length];
            for (int i = 0; i < xs.length; i++) {
                xs[i] = 100 + o[0][i] * unit;
                ys[i] = 10 + o[1][i] * unit;
            }
            double exact = 0;
            for (int i = 0; i < xs.length; i++) {
                int j = (i + 1) % xs.length;
                exact += (xs[i] * ys[j] - xs[j] * ys[i]) / 2.0;
            }
            Measure c = new Measure();
            c.shape(xs, ys, 0xFF000000);
            Check.near(c.area / Math.abs(exact), 1.0, 0.03, (woman ? "the woman" : "the man") + " is filled as drawn");
            Check.that(c.scale == 1, "the fill leaves the canvas's scale as it found it");
        }
        // an L: the notch stays empty (a convex fill would close it)
        Measure c = new Measure();
        c.shape(new float[] {0, 10, 10, 4, 4, 0}, new float[] {0, 0, 4, 4, 10, 10}, 0xFF000000);
        Check.near(c.area, 10 * 4 + 4 * 6, 0.5, "a concave shape keeps its notch");
    }
}
