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

import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.haki.HakiEnergy;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressRules;
import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import java.util.List;

/**
 * The log's Haki page (pure, drawn inside {@link LogbookView}, previewed by tools/preview/UiPreview): the three Haki side by side, each a
 * card with its emblem alive over it (the fist in Ryou's flames, the eye that blinks while ripples run from it, the Conqueror's lightning
 * in the colour of the player's own will), the points in it, what they do now and with more, its own spend buttons, and the two stages
 * its quests open, each a door to that quest. A Haki whose quests are not done is bound in chains and takes no points. Over the cards the
 * points to spend, and the Energy every Haki burns with how long a full bar holds. A Haki filled to its cap starts its bar over as a Legend, its
 * rank on a gold plate in the emblem's corner, gold sparks round the emblem; Visual's card says that its own ranks are for show.
 */
public final class HakiView {
    /** The spend buttons, in order ({@code put:N:count}; the last spends all that fit: {@link MasteriesView#MAX}). */
    static final int[] STEPS = {1, 5, 10};
    /** The strip over the cards. */
    static final int STRIP = 19;
    /** A card at least this high has its emblem over its name; a lower one has them side by side. */
    static final int TALL = 190;

    /**
     * What the page needs beside the progress: each Haki's second stage open or not (by {@link Attribute#HAKI}'s order), the will's
     * colours (its lightning's core and glow), the Energy now and its most.
     */
    public record Data(boolean[] advanced, int core, int glow, double energy, double most) {
        public boolean stage(int i) {
            return i < this.advanced.length && this.advanced[i];
        }
    }

    private HakiView() {
    }

    // ---------------------------------------------------------------------------------------------------------------- boxes

    /** The {@code i}th Haki's card. */
    static int[] card(LogbookView.Layout l, int i) {
        int left = l.x0() + 10;
        int gap = 6;
        int w = (l.x1() - l.x0() - 20 - 2 * gap) / 3;
        return new int[] {left + i * (w + gap), l.top() + STRIP, left + i * (w + gap) + w, l.bottom()};
    }

    static boolean tall(LogbookView.Layout l) {
        int[] b = card(l, 0);
        return b[3] - b[1] >= TALL;
    }

    /** The emblem's band at a card's head. */
    static int[] band(LogbookView.Layout l, int i) {
        int[] b = card(l, i);
        return tall(l) ? new int[] {b[0] + 1, b[1] + 1, b[2] - 1, b[1] + 1 + Math.min(82, (b[3] - b[1]) * 34 / 100)}
            : new int[] {b[0] + 1, b[1] + 1, b[0] + 39, b[1] + 33};
    }

    /** Where the points' bar runs. */
    static int[] bar(LogbookView.Layout l, int i) {
        int[] b = card(l, i);
        int[] e = band(l, i);
        int y = tall(l) ? e[3] + 27 : e[3] + 3;
        return new int[] {b[0] + 7, y, b[2] - 7, y + (tall(l) ? 7 : 5)};
    }

    /** The {@code k}th stage's door at a card's foot (0 the Haki itself, 1 its advanced form). */
    static int[] stage(LogbookView.Layout l, int i, int k) {
        int[] b = card(l, i);
        int h = tall(l) ? 16 : 12;
        int y = b[3] - 4 - (2 - k) * (h + 2);
        return new int[] {b[0] + 5, y, b[2] - 5, y + h};
    }

    /** The {@code k}th spend button of the {@code i}th Haki (0 to 3: +1, +5, +10, Max). */
    static int[] button(LogbookView.Layout l, int i, int k) {
        int[] b = card(l, i);
        int h = tall(l) ? 17 : 13;
        int y = stage(l, i, 0)[1] - (tall(l) ? 7 : 4) - h;
        int n = STEPS.length + 1;
        int w = (b[2] - b[0] - 14 - 3 * (n - 1)) / n;
        int x = b[0] + 7 + k * (w + 3);
        return new int[] {x, y, x + w, y + h};
    }

    /** The switch that puts every new point there, at a card's top right. */
    static int[] auto(LogbookView.Layout l, int i) {
        int[] b = card(l, i);
        return new int[] {b[2] - 17, b[1] + 4, b[2] - 4, b[1] + 17};
    }

    /** The power the {@code k}th stage of {@code a} is. */
    static String power(Attribute a, int k) {
        return k == 0 ? ProgressRules.lock(a) : ProgressRules.advanced(a);
    }

    /** What stands on a stage's door. */
    static String stageName(Attribute a, int k) {
        return switch (a) {
            case ARMAMENT -> k == 0 ? "Armament" : "Ryou";
            case VISUAL -> k == 0 ? "Visual Haki" : "Future Sight";
            default -> k == 0 ? "Conqueror's" : "Advanced";
        };
    }

    /**
     * "put:N:count" (points into attribute N), "auto:N" (every new point there, or no more), "goto:POWER" (its quest on the Quests page),
     * "haki:N" (a card), or null.
     */
    public static String at(LogbookView.Layout l, MasteriesView.Progress p, double x, double y) {
        for (int i = 0; i < Attribute.HAKI.size(); i++) {
            Attribute a = Attribute.HAKI.get(i);
            if (!LogbookView.inside(card(l, i), x, y)) {
                continue;
            }
            for (int k = 0; k < 2; k++) {
                if (LogbookView.inside(stage(l, i, k), x, y)) {
                    return "goto:" + power(a, k);
                }
            }
            if (!p.locked(a)) {
                if (LogbookView.inside(auto(l, i), x, y)) {
                    return "auto:" + (p.focus() == a.ordinal() ? -1 : a.ordinal());
                }
                for (int k = 0; k <= STEPS.length && p.room(a) > 0; k++) {
                    if (LogbookView.inside(button(l, i, k), x, y)) {
                        return "put:" + a.ordinal() + ":" + (k < STEPS.length ? STEPS[k] : MasteriesView.MAX);
                    }
                }
            }
            return "haki:" + a.ordinal();
        }
        return null;
    }

    /** {attribute, count} of a "put:N:count", or null for anything else. */
    public static int[] put(String at) {
        if (at == null || !at.startsWith("put:")) {
            return null;
        }
        int colon = at.indexOf(':', 4);
        return new int[] {Integer.parseInt(at.substring(4, colon)), Integer.parseInt(at.substring(colon + 1))};
    }

    // ---------------------------------------------------------------------------------------------------------------- drawing

    public static void draw(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, LogbookView.State s, String hover, double time) {
        strip(c, l, data, time);
        for (int i = 0; i < Attribute.HAKI.size(); i++) {
            haki(c, l, data, s, i, hover, time);
        }
    }

    /** Over the cards: the points to spend, and the Energy with how long a full bar holds with the coat and the eyes on. */
    static void strip(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, double time) {
        MasteriesView.Progress p = data.progress();
        Data h = data.haki();
        int x0 = l.x0() + 10;
        int x1 = l.x1() - 10;
        int y = l.top() - 1;
        int used = points(c, x0, y, p.free(), time);
        double burn = 0.0;
        if (!p.locked(Attribute.ARMAMENT)) {
            burn += HakiEnergy.coat(h.stage(0), p.points(Attribute.ARMAMENT));
        }
        if (!p.locked(Attribute.VISUAL)) {
            burn += HakiEnergy.visual(p.points(Attribute.VISUAL));
        }
        String most = Glyph.BOLT + " " + ProgressRules.fmt(h.most()) + " Energy";
        String lasts = burn <= 0.0 ? "" : "  " + Glyph.CLOCK + " " + clock(HakiEnergy.lasts(h.most(), burn)) + " with every Haki on";
        String said = c.width(most + lasts) <= x1 - used - 14 ? most + lasts : most;
        c.text(said, x1 - c.width(said), y + 3, DeckUi.TEXT, false);
    }

    /** The points to spend, glowing while there are any; where it ends is returned. */
    static int points(UiCanvas c, int x, int y, int free, double time) {
        String said = Glyph.STAR + " " + (free <= 0 ? "No points free" : PieceText.count(free, "point") + " to spend");
        int w = c.width(said) + 10;
        if (free > 0) {
            float pulse = (float) (0.5 + 0.5 * Math.sin(time * 3.0));
            DeckUi.round(c, x, y, x + w, y + 14, 2, 0xFF3A2E14);
            DeckUi.outline(c, x, y, x + w, y + 14, 2, (int) (0x70 + 0x8F * pulse) << 24 | DeckUi.BRASS_LIGHT & 0xFFFFFF);
        } else {
            DeckUi.round(c, x, y, x + w, y + 14, 2, DeckUi.CARD);
        }
        c.text(said, x + 5, y + 3, free > 0 ? DeckUi.BRASS_LIGHT : DeckUi.FAINT, false);
        return x + w;
    }

    /** Seconds as "45s", "2m 05s". */
    static String clock(double seconds) {
        long s = Math.max(0, Math.round(seconds));
        return s < 60 ? s + "s" : s / 60 + "m " + (s % 60 < 10 ? "0" : "") + s % 60 + "s";
    }

    /** One Haki's card. */
    static void haki(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, LogbookView.State s, int i, String hover, double time) {
        MasteriesView.Progress p = data.progress();
        Attribute a = Attribute.HAKI.get(i);
        int[] b = card(l, i);
        boolean tall = tall(l);
        boolean locked = p.locked(a);
        int[] put = put(hover);
        boolean mine = put != null && put[0] == a.ordinal();
        boolean over = mine || ("haki:" + a.ordinal()).equals(hover);
        int n = p.points(a);
        int cap = ProgressRules.cap(a);
        int room = p.room(a);
        DeckUi.card(c, b, false, over);
        int[] band = band(l, i);
        double since = s.pulse == a.ordinal() ? time - s.pulseAt : 99.0;
        emblem(c, band, a, data.haki(), locked, over, since, time);
        // its name and its points
        int rank = ProgressRules.rank(a, n);
        int legend = locked ? 0 : ProgressRules.legend(a, n);
        int on = ProgressRules.shown(a, n);
        String at = locked ? "in chains" : legend > 0 ? "Legend " + ProgressRules.numeral(legend) + "  \u00b7  " + on + " / " + cap
            : n + " / " + cap + (rank > 0 ? "  \u00b7  Rank " + rank : "");
        if (legend > 0) {
            legend(c, b, band, legend, since, time);
        }
        if (tall) {
            int cx = (b[0] + b[2]) / 2;
            c.bigCentered(a.display, cx, band[3] + 3, locked ? DeckUi.DIM : DeckUi.TEXT, false, 1.5F);
            c.centered(at, cx, band[3] + 17, locked ? 0xFFC08C6A : DeckUi.BRASS_LIGHT, false);
        } else {
            c.text(c.fit(a.display, b[2] - band[2] - 6), band[2] + 4, b[1] + 8, locked ? DeckUi.DIM : DeckUi.TEXT, false);
            c.text(c.fit(locked ? at : (legend > 0 ? ProgressRules.numeral(legend) + " \u00b7 " : "") + on + " / " + cap, b[2] - band[2] - 6), band[2] + 4, b[1] + 20, locked ? 0xFFC08C6A : DeckUi.BRASS_LIGHT, false);
        }
        int[] bar = bar(l, i);
        int more = mine ? Math.min(put[1], room) : 0;
        if (more > 0) {
            // the points the button under the pointer would add, ghosted in ahead of the bar
            DeckUi.bar(c, bar[0], bar[1], bar[2], bar[3], (on + more) / (double) cap, 0x90FFFFFF & (0xFF000000 | MasteriesView.light(a)), 0x60FFFFFF & a.colour);
            int to = bar[0] + 1 + (int) Math.round((bar[2] - bar[0] - 2) * on / (double) cap);
            if (to > bar[0] + 1) {
                c.gradient(bar[0] + 1, bar[1] + 1, to, bar[3] - 1, MasteriesView.light(a), a.colour);
            }
        } else {
            DeckUi.bar(c, bar[0], bar[1], bar[2], bar[3], on / (double) cap, MasteriesView.light(a), a.colour);
        }
        for (int mark : new int[] {25, 50, 75}) {
            int x = bar[0] + (bar[2] - bar[0]) * mark / 100;
            c.fill(x, bar[1] + 1, x + 1, bar[3] - 1, 0x60101720);
        }
        int y = bar[3] + (tall ? 6 : 4);
        int end = button(l, i, 0)[1] - 3;
        if (locked) {
            QuestDef first = QuestBook.first(ProgressRules.lock(a));
            String how = first == null ? "" : (tall ? "Finish " : "") + "\"" + first.title() + "\" and the quests after it" + (tall
                ? " to break its chains. They begin at level " + first.level() + "." : ", from level " + first.level() + ".");
            c.wrap(how, b[0] + 7, y, b[2] - b[0] - 14, DeckUi.DIM, 10, Math.max(1, (stage(l, i, 0)[1] - 3 - y) / 10));
        } else {
            int foot = stats(c, a, n, n + more, b[0] + 7, y, b[2] - 7, end, tall ? 12 : 10);
            if (legend > 0 && !ProgressRules.grows(a) && foot + 9 <= end) {
                // said before a point is lost to it, and as long as it is so
                c.wrap(end - foot >= 20 ? "Full at " + cap + ". Points past it only raise its Legend rank, for show." : "Full. Past " + cap + ": for show.", b[0] + 7, foot,
                    b[2] - b[0] - 14, 0xFFE8A04A, 10, Math.max(1, (end - foot) / 10));
            }
            for (int k = 0; k <= STEPS.length; k++) {
                int step = k < STEPS.length ? STEPS[k] : MasteriesView.MAX;
                boolean on2 = room > 0 && (k == STEPS.length || step <= room);
                DeckUi.button(c, button(l, i, k), k < STEPS.length ? "+" + step : "Max", k == 0, on2,
                    on2 && ("put:" + a.ordinal() + ":" + step).equals(hover));
            }
            int[] q = auto(l, i);
            boolean auto = p.focus() == a.ordinal();
            boolean hot = hover != null && hover.equals("auto:" + (auto ? -1 : a.ordinal())) && !(auto && put != null);
            DeckUi.round(c, q[0], q[1], q[2], q[3], 2, auto ? 0xFF5A4316 : hot ? 0xFF2B3A52 : 0xB0101720);
            DeckUi.outline(c, q[0], q[1], q[2], q[3], 2, auto ? DeckUi.BRASS : hot ? DeckUi.BRASS_DARK : 0xFF2A3646);
            c.text(Glyph.STAR.toString(), q[0] + 2, q[1] + 3, auto || hot ? 0xFFFFFFFF : 0x80FFFFFF, false);
        }
        for (int k = 0; k < 2; k++) {
            door(c, stage(l, i, k), a, k, k == 0 ? !locked : !locked && data.haki().stage(i), ("goto:" + power(a, k)).equals(hover), tall);
        }
    }

    /** What the points do now, and with {@code then} of them; where it ends is returned. */
    static int stats(UiCanvas c, Attribute a, int n, int then, int x0, int y, int x1, int end, int step) {
        List<ProgressRules.Stat> now = ProgressRules.stats(a, n);
        List<ProgressRules.Stat> after = ProgressRules.stats(a, then);
        for (int k = 0; k < now.size() && y + 8 <= end; k++) {
            String value = now.get(k).value();
            boolean grows = !after.get(k).value().equals(value);
            String more = grows ? " > " + after.get(k).value() : "";
            if (grows && c.width(value + more) > x1 - x0 - 40) {
                value = ""; // a narrow card: where it goes to alone
            }
            int w = c.width(value + more);
            c.text(sign(a, k).toString(), x0, y, 0xFFFFFFFF, false);
            c.text(c.fit(now.get(k).label(), x1 - x0 - 14 - w), x0 + 12, y, DeckUi.DIM, false);
            c.text(value, x1 - w, y, DeckUi.TEXT, false);
            if (grows) {
                c.text(more, x1 - c.width(more), y, DeckUi.GREEN, false);
            }
            y += step;
        }
        return y;
    }

    /** A Legend's card: its rank on a gold plate in the emblem's corner, a gold edge that glints, sparks of gold going round the emblem. */
    static void legend(UiCanvas c, int[] b, int[] r, int legend, double since, double time) {
        float pulse = (float) (0.5 + 0.5 * Math.sin(time * 1.6));
        DeckUi.outline(c, b[0], b[1], b[2], b[3], 2, (int) (0x90 + 0x60 * pulse) << 24 | 0xE8BE62);
        boolean roomy = r[2] - r[0] > 60;
        float cx = (r[0] + r[2]) / 2.0F;
        float cy = (r[1] + r[3]) / 2.0F;
        float wide = (r[2] - r[0]) * (roomy ? 0.36F : 0.42F);
        float high = (r[3] - r[1]) * 0.4F;
        int sparks = Math.min(12, 4 + legend);
        for (int k = 0; k < sparks; k++) {
            double a = time * 0.7 + Math.PI * 2.0 * k / sparks;
            int x = Math.round(cx + (float) Math.cos(a) * wide);
            int y = Math.round(cy + (float) Math.sin(a) * high);
            int alpha = (int) (0x70 + 0x8F * (0.5 + 0.5 * Math.sin(time * 5.0 + k * 2.1)));
            c.fill(x, y - 1, x + 1, y + 2, alpha << 24 | 0xFFD257);
            c.fill(x - 1, y, x + 2, y + 1, alpha << 24 | 0xFFE9A8);
        }
        if (roomy) {
            String plate = com.hexhaki.piece.chat.Glyph.CROWN + " " + ProgressRules.numeral(legend);
            int w = c.width(plate) + 8;
            int lift = since < 0.4 ? (int) Math.round(3 * Math.sin(Math.PI * since / 0.4)) : 0;
            DeckUi.round(c, r[0] + 3, r[1] + 3 - lift, r[0] + 3 + w, r[1] + 16 - lift, 2, 0xE6231A08);
            DeckUi.outline(c, r[0] + 3, r[1] + 3 - lift, r[0] + 3 + w, r[1] + 16 - lift, 2, 0xFFE8BE62);
            c.text(plate, r[0] + 7, r[1] + 5 - lift, 0xFFFFE08A, false);
        }
    }

    /** The symbol of each thing a Haki's points do. */
    static Glyph sign(Attribute a, int k) {
        return switch (a) {
            case VISUAL -> k == 0 ? Glyph.EYE : k == 1 ? Glyph.WIND : Glyph.BOLT;
            case CONQUEROR -> k == 0 ? Glyph.RINGS : k == 1 ? Glyph.CLOCK : Glyph.HAKI;
            default -> k == 0 ? Glyph.BOLT : k == 1 ? Glyph.GAUNTLET : Glyph.SHIELD;
        };
    }

    /** A stage's door: open with a check, or shut with the level its quests begin at. */
    static void door(UiCanvas c, int[] b, Attribute a, int k, boolean open, boolean hover, boolean tall) {
        DeckUi.round(c, b[0], b[1], b[2], b[3], 2, hover ? 0xFF24344A : open ? 0xFF1A2B2A : 0xFF121924);
        DeckUi.outline(c, b[0], b[1], b[2], b[3], 2, hover ? DeckUi.BRASS : open ? 0xFF2F5A46 : 0xFF222D3B);
        int y = b[1] + (b[3] - b[1] - 8) / 2;
        c.text((open ? Glyph.CHECK : Glyph.LOCK).toString(), b[0] + 3, y, open ? 0xFFFFFFFF : 0xC0FFFFFF, false);
        QuestDef first = QuestBook.first(power(a, k));
        String right = open ? tall ? "open" : "" : first == null ? "" : (tall ? "level " : "Lv ") + first.level();
        c.text(right, b[2] - 4 - c.width(right), y, open ? DeckUi.GREEN : DeckUi.FAINT, false);
        c.text(c.fit(stageName(a, k), b[2] - b[0] - 24 - c.width(right)), b[0] + 15, y, open ? DeckUi.TEXT : hover ? DeckUi.BRASS_LIGHT : DeckUi.DIM, false);
    }

    // ---------------------------------------------------------------------------------------------------------------- the emblems

    /** A Haki's emblem in its band: alive while it is open, grey and in chains before; a ring runs from it as points go in. */
    static void emblem(UiCanvas c, int[] r, Attribute a, Data h, boolean locked, boolean over, double since, double time) {
        int cx = (r[0] + r[2]) / 2;
        int cy = (r[1] + r[3]) / 2;
        int size = Math.max(2, (r[3] - r[1] - 14) / 15);
        int rgb = a == Attribute.CONQUEROR ? h.glow() & 0xFFFFFF : MasteriesView.light(a) & 0xFFFFFF;
        c.gradient(r[0], r[1], r[2], r[3], 0xFF0C1219, locked ? 0xFF141B26 : 0xFF000000 | mix(0x141B26, rgb, 0.22));
        if (!locked) {
            float reach = (r[3] - r[1]) * 0.5F;
            for (int k = 3; k > 0; k--) {
                PirateUi.circle(c, cx, cy, reach * (0.35F + 0.2F * k), (int) (0x16 + 6 * Math.sin(time * 2.0 + k)) << 24 | rgb);
            }
            switch (a) {
                case ARMAMENT -> flames(c, r, cx, cy, size, over, time);
                case VISUAL -> ripples(c, r, cx, cy, over, time);
                default -> lightning(c, r, cx, cy, h, over, time);
            }
        }
        int gx = cx - 9 * size / 2;
        int gy = cy - 9 * size / 2;
        if (!locked && a == Attribute.VISUAL) {
            // it slips aside: two ghosts of itself left and right of it, further out while the pointer is on the card
            double sway = Math.sin(time * 2.4);
            int out = (int) Math.round((over ? 7 : 4) * size / 2.0 * Math.abs(sway));
            c.bigText(MasteriesView.symbol(a).toString(), gx - out, gy + size, 0x46FFFFFF, false, size);
            c.bigText(MasteriesView.symbol(a).toString(), gx + out, gy + size, 0x46FFFFFF, false, size);
        }
        int lift = locked ? 0 : (int) Math.round(Math.sin(time * 1.8 + a.ordinal()) * 1.4);
        c.bigText(MasteriesView.symbol(a).toString(), gx, gy + size + lift, locked ? 0xFF4A5260 : 0xFFFFFFFF, false, size);
        if (!locked && a == Attribute.VISUAL) {
            lids(c, gx, gy + lift, size, time);
        }
        if (since < 0.7) {
            float t = (float) (since / 0.7);
            ring(c, r, cx, cy, 4 + t * (r[2] - r[0]) * 0.55F, (int) (0xE0 * (1 - t)) << 24 | rgb, 2);
            ring(c, r, cx, cy, 2 + t * (r[2] - r[0]) * 0.38F, (int) (0xC0 * (1 - t)) << 24 | 0xFFF3B0, 1);
        }
        if (locked) {
            QuestsView.chained(c, cx, cy, (r[2] - r[0]) * 0.36F, (r[3] - r[1]) * 0.34F, over);
        }
    }

    /** Ryou's flames up from the fist: narrow violet tongues, rising, thinning and gone. */
    static void flames(UiCanvas c, int[] r, int cx, int cy, int size, boolean over, double time) {
        int half = 9 * size / 2 + 3;
        for (int k = 0; k < 22; k++) {
            double seed = k * 0.618 % 1.0;
            double t = (time * (over ? 1.0 : 0.65) + seed) % 1.0;
            int x = cx - half + (int) Math.round(2 * half * (k * 0.382 % 1.0) + Math.sin(time * 4 + k) * 1.5);
            int y = cy + half - (int) Math.round(t * (half + (r[3] - r[1]) * 0.5));
            int tall = (int) Math.round(size * 2.2 * (1 - t)) + 1;
            int alpha = (int) (0xB0 * (1 - t) * Math.min(1.0, t * 6));
            int colour = alpha << 24 | (k % 3 == 0 ? 0xE0CCFF : k % 3 == 1 ? 0x9A6CFF : 0x5A2FB0);
            c.fill(x, Math.max(r[1], y - tall), x + 1 + (k % 4 == 0 ? 1 : 0), Math.max(r[1], Math.min(r[3], y)), colour);
        }
    }

    /** Ripples running out from the eye. */
    static void ripples(UiCanvas c, int[] r, int cx, int cy, boolean over, double time) {
        float most = (r[2] - r[0]) * 0.5F;
        for (int k = 0; k < 3; k++) {
            double t = (time * (over ? 0.75 : 0.4) + k / 3.0) % 1.0;
            ring(c, r, cx, cy, 5 + (float) t * most, (int) (0x90 * (1 - t)) << 24 | 0x5AA5FF, 1);
        }
    }

    /** The eye shuts for a moment every few seconds. */
    static void lids(UiCanvas c, int x, int y, int size, double time) {
        double t = time % 4.2;
        if (t > 0.22) {
            return;
        }
        double shut = 1.0 - Math.abs(t - 0.11) / 0.11;
        int h = (int) Math.round(shut * 3.5 * size);
        c.fill(x + 2 * size, y + size, x + 7 * size, y + size + h, 0xFF2C66C9);
        c.fill(x + 2 * size, y + 8 * size - h, x + 7 * size, y + 8 * size, 0xFF2C66C9);
    }

    /** The Conqueror's lightning out of the emblem, in the will's own colours: a glowing rim round its core, new bolts ten times a second. */
    static void lightning(UiCanvas c, int[] r, int cx, int cy, Data h, boolean over, double time) {
        long beat = (long) (time * 10);
        int bolts = over ? 6 : 3;
        float reach = Math.min((r[2] - r[0]) * 0.46F, (r[3] - r[1]) * 1.1F);
        for (int k = 0; k < bolts; k++) {
            java.util.Random random = new java.util.Random((beat + k * 3L) / 3 * 7919L + k * 104729L);
            double angle = Math.PI * 2 * (k + random.nextDouble() * 0.9) / bolts;
            float x = cx;
            float y = cy;
            float ex = (float) Math.cos(angle);
            float ey = (float) Math.sin(angle) * 0.55F;
            int steps = 6;
            float[] xs = new float[steps + 1];
            float[] ys = new float[steps + 1];
            xs[0] = x;
            ys[0] = y;
            for (int j = 1; j <= steps; j++) {
                float out = reach * j / steps;
                float off = (random.nextFloat() - 0.5F) * 11;
                xs[j] = Math.max(r[0] + 1, Math.min(r[2] - 1, cx + ex * out - ey * off));
                ys[j] = Math.max(r[1] + 1, Math.min(r[3] - 1, cy + ey * out + ex * off));
            }
            for (int pass = 0; pass < 3; pass++) {
                for (int j = 0; j < steps; j++) {
                    float thin = 1.0F - 0.6F * j / steps;
                    int colour = pass == 0 ? 0x50000000 | h.glow() & 0xFFFFFF : pass == 1 ? 0xFF000000 | h.glow() & 0xFFFFFF : 0xFF000000 | h.core() & 0xFFFFFF;
                    PirateUi.line(c, xs[j], ys[j], xs[j + 1], ys[j + 1], (pass == 0 ? 5.0F : pass == 1 ? 2.6F : 1.2F) * thin, colour);
                }
            }
        }
    }

    /** A ring of radius {@code radius}, only where it lies inside {@code r}. */
    static void ring(UiCanvas c, int[] r, float cx, float cy, float radius, int argb, int width) {
        int n = Math.max(16, Math.round(radius * 5));
        int lastX = Integer.MIN_VALUE;
        int lastY = Integer.MIN_VALUE;
        for (int k = 0; k < n; k++) {
            double a = Math.PI * 2 * k / n;
            int x = Math.round(cx + (float) Math.cos(a) * radius);
            int y = Math.round(cy + (float) Math.sin(a) * radius);
            if ((x != lastX || y != lastY) && x >= r[0] && y >= r[1] && x + width <= r[2] && y + width <= r[3]) {
                c.fill(x, y, x + width, y + width, argb);
            }
            lastX = x;
            lastY = y;
        }
    }

    /** {@code a} with {@code t} of {@code b} in it. */
    static int mix(int a, int b, double t) {
        int out = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            out |= (int) Math.round((a >> shift & 255) * (1 - t) + (b >> shift & 255) * t) << shift;
        }
        return out;
    }

    /** The line at the page's foot. */
    static String hint(LogbookView.Data data, String hover) {
        if (hover != null && hover.startsWith("goto:")) {
            return "Its quest";
        }
        if (hover != null && hover.startsWith("auto:")) {
            return hover.equals("auto:-1") ? "New points stop coming here" : "Every new point comes here";
        }
        int[] put = put(hover);
        Attribute a = put == null ? null : Attribute.byOrdinal(put[0]);
        if (a != null && data.progress().room(a) > 0) {
            if (ProgressRules.grows(a)) {
                return "Every " + ProgressRules.cap(a) + " points a Legend rank, without end";
            }
            return ProgressRules.legend(a, data.progress().points(a)) > 0 ? "It adds nothing more: its Legend rank is for show" : "Full at " + ProgressRules.cap(a);
        }
        return "";
    }

    /** A sample: Armament well on its way with Ryou open, Visual begun, the Conqueror's still in chains when {@code locked}. */
    public static Data sample() {
        return new Data(new boolean[] {true, false, false}, 0x000000, 0xFF1A2E, 310, 440);
    }
}
