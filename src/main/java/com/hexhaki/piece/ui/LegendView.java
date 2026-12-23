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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.legend.Aura;
import com.hexhaki.piece.legend.AuraArt;
import com.hexhaki.piece.legend.Dread;
import com.hexhaki.piece.legend.MyLegend;
import com.hexhaki.piece.legend.Titles;
import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import java.util.ArrayList;
import java.util.List;

/**
 * The log's Legend page: what a player has to show for themselves, in three lists. The titles, each in its metal, how it is won, worn over
 * the name; the auras, shown moving about a figure, worn, or bought with skill points (a second press buys); and the Dread, how deep the
 * great foes that this player wakes come, with the marks of those beaten at each depth. Read from what the server last told
 * ({@link MyLegend}, {@link QuestsView#titles}); every press goes there (network/C2SQuest: "title:", "aura:", "buy:", "dread:"). Pure.
 */
public final class LegendView {
    static final String[] LISTS = {"Titles", "Auras", "Dread"};
    public static final int TITLES = 0;
    public static final int AURAS = 1;
    public static final int DREAD = 2;
    static final int ROW = 15;
    /** How long a press that buys stands ready for its second (seconds). */
    static final double READY = 4.0;

    private LegendView() {
    }

    // ---------------------------------------------------------------------------------------------------------------- the lists

    /** The titles, those won first, the greatest first. */
    static List<Titles.Title> titles() {
        List<Titles.Title> out = new ArrayList<>();
        for (Titles.Title t : Titles.all()) {
            if (won(t)) {
                out.add(t);
            }
        }
        for (Titles.Title t : Titles.all()) {
            if (!won(t)) {
                out.add(t);
            }
        }
        return out;
    }

    static boolean won(Titles.Title t) {
        return QuestsView.titles.contains(t.name());
    }

    static int size(int list) {
        return list == TITLES ? Titles.all().size() : list == AURAS ? Aura.values().length : Dread.DEEPEST + 1;
    }

    /** The line picked on the list shown: the one clicked, else what is worn or chosen now, else the first. */
    static int picked(LogbookView.State s) {
        int at = s.legendPick[s.legendList];
        if (at < 0) {
            if (s.legendList == DREAD) {
                at = MyLegend.depth;
            } else if (s.legendList == AURAS) {
                Aura worn = Aura.of(MyLegend.worn);
                at = worn == null ? 0 : worn.ordinal();
            } else {
                List<Titles.Title> all = titles();
                for (int i = 0; i < all.size(); i++) {
                    at = all.get(i).name().equals(QuestsView.title) ? i : at;
                }
            }
        }
        return Math.max(0, Math.min(size(s.legendList) - 1, at));
    }

    static int top(LogbookView.Layout l) {
        return l.top() + 19;
    }

    static int shown(LogbookView.Layout l) {
        return (l.bottom() - top(l)) / ROW;
    }

    public static int maxScroll(LogbookView.Layout l, LogbookView.State s) {
        return Math.max(0, size(s.legendList) - shown(l));
    }

    static int[] list(LogbookView.Layout l, int i) {
        int[] b = l.list();
        int w = (b[1] - 6 - b[0]) / LISTS.length;
        return new int[] {b[0] + i * w, l.top(), b[0] + (i + 1) * w - 3, l.top() + 14};
    }

    static int[] row(LogbookView.Layout l, int at) {
        int[] b = l.list();
        int y = top(l) + at * ROW;
        return new int[] {b[0], y, b[1] - 6, y + ROW - 2};
    }

    /** The button at the foot of what is picked. */
    static int[] button(LogbookView.Layout l) {
        int[] d = l.detail();
        return new int[] {d[0] + 7, l.bottom() - 21, d[1] - 7, l.bottom() - 5};
    }

    /** "legend:list:N", "legend:row:N", "legend:do" (what the button at the foot does), or null. */
    public static String at(LogbookView.Layout l, LogbookView.State s, double x, double y) {
        for (int i = 0; i < LISTS.length; i++) {
            if (LogbookView.inside(list(l, i), x, y)) {
                return "legend:list:" + i;
            }
        }
        int first = Math.max(0, Math.min(s.scroll, maxScroll(l, s)));
        for (int i = 0; i < Math.min(shown(l), size(s.legendList)); i++) {
            if (LogbookView.inside(row(l, i), x, y)) {
                return "legend:row:" + (first + i);
            }
        }
        return LogbookView.inside(button(l), x, y) ? "legend:do" : null;
    }

    /** The list turned to {@code list}. */
    public static void open(LogbookView.State s, int list) {
        s.legendList = list;
        s.scroll = 0;
        s.armed = "";
    }

    /** A press: what the server is asked, or null for one that stays here. {@code free}: the skill points not spent. */
    public static String click(LogbookView.State s, String at, int free) {
        if (at.startsWith("legend:list:")) {
            open(s, Integer.parseInt(at.substring(12)));
            return null;
        }
        if (at.startsWith("legend:row:")) {
            s.legendPick[s.legendList] = Integer.parseInt(at.substring(11));
            s.armed = "";
            return null;
        }
        int picked = picked(s);
        if (s.legendList == TITLES) {
            Titles.Title t = titles().get(picked);
            return !won(t) ? null : "title:" + (t.name().equals(QuestsView.title) ? "" : t.name());
        }
        if (s.legendList == DREAD) {
            return picked > MyLegend.open || picked == MyLegend.depth ? null : "dread:" + picked;
        }
        Aura a = Aura.values()[picked];
        if (MyLegend.has(a)) {
            return "aura:" + (a.key.equals(MyLegend.worn) ? "" : a.key);
        }
        if (!a.sold() || free < a.points) {
            return null;
        }
        if (!ready(s, a)) {
            s.armed = "aura " + a.key;
            s.armedAt = s.time;
            return null;
        }
        s.armed = "";
        return "buy:" + a.key;
    }

    private static boolean ready(LogbookView.State s, Aura a) {
        return ("aura " + a.key).equals(s.armed) && s.time - s.armedAt < READY;
    }

    /** The pick moved {@code by} lines, kept in sight. */
    public static void step(LogbookView.Layout l, LogbookView.State s, int by) {
        int at = Math.max(0, Math.min(size(s.legendList) - 1, picked(s) + by));
        s.legendPick[s.legendList] = at;
        s.armed = "";
        s.scroll = Math.max(Math.min(s.scroll, at), Math.min(maxScroll(l, s), at - shown(l) + 1));
    }

    static String hint(LogbookView.State s) {
        return s.legendList == TITLES ? "A title worn stands over the name, for everyone near." : s.legendList == AURAS
            ? "An aura worn is seen by everyone near. It changes nothing else." : "A great foe comes as deep as whoever wakes it has set.";
    }

    // ---------------------------------------------------------------------------------------------------------------- drawing

    public static void draw(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, LogbookView.State s, String hover, double time) {
        String[] counts = {QuestsView.titles.size() + "/" + size(TITLES), Integer.bitCount(MyLegend.auras) + "/" + size(AURAS), MyLegend.open == 0 ? "" : Dread.numeral(MyLegend.open)};
        for (int i = 0; i < LISTS.length; i++) {
            int[] b = list(l, i);
            LogbookView.tab(c, b, LISTS[i], counts[i], s.legendList == i, ("legend:list:" + i).equals(hover), false);
        }
        int max = maxScroll(l, s);
        int first = Math.max(0, Math.min(s.scroll, max));
        int picked = picked(s);
        int n = size(s.legendList);
        List<Titles.Title> titles = s.legendList == TITLES ? titles() : List.of();
        for (int i = 0; i < Math.min(shown(l), n - first); i++) {
            int k = first + i;
            int[] b = row(l, i);
            DeckUi.card(c, b, k == picked, ("legend:row:" + k).equals(hover));
            if (s.legendList == TITLES) {
                Titles.Title t = titles.get(k);
                line(c, b, t.metal().colour, t.name(), won(t), t.name().equals(QuestsView.title) ? "worn" : "");
            } else if (s.legendList == AURAS) {
                Aura a = Aura.values()[k];
                line(c, b, a.colour | 0xFF000000, a.label, MyLegend.has(a), a.key.equals(MyLegend.worn) ? "worn" : !MyLegend.has(a) && a.sold() ? a.points + " points" : "");
            } else {
                line(c, b, k == 0 ? DeckUi.DIM : Dread.colour(k) | 0xFF000000, k == 0 ? "No Dread" : Dread.label(k), k <= MyLegend.open, k == MyLegend.depth ? "set" : k > 0
                    && k <= MyLegend.open ? Integer.bitCount(Dread.at(MyLegend.beaten, k)) + "/" + Dread.all().size() : "");
            }
        }
        DeckUi.scrollbar(c, l.list()[1] - 3, top(l), l.bottom(), shown(l), n, first, max);
        int[] d = l.detail();
        DeckUi.card(c, new int[] {d[0], l.top(), d[1], l.bottom()}, false, false);
        int x0 = d[0] + 7;
        int x1 = d[1] - 7;
        int foot = button(l)[1] - 4;
        if (s.legendList == TITLES) {
            title(c, l, x0, x1, foot, titles.get(picked), data, hover);
        } else if (s.legendList == AURAS) {
            aura(c, l, x0, x1, foot, Aura.values()[picked], data.progress().free(), s, hover, time);
        } else {
            dread(c, l, x0, x1, foot, picked, hover);
        }
    }

    /** A line of a list: its colour's gem, its name, and at its end a word, or a padlock while it is not won. */
    private static void line(UiCanvas c, int[] b, int colour, String name, boolean open, String word) {
        gem(c, b[0] + 9, (b[1] + b[3]) / 2.0F, 3.6F, open ? colour : 0xFF3A4656);
        int right = b[2] - 5;
        if (!word.isEmpty()) {
            right -= c.width(word);
            c.text(word, right, b[1] + 3, word.equals("worn") || word.equals("set") ? DeckUi.GREEN : DeckUi.FAINT, false);
            right -= 4;
        }
        if (!open) {
            right -= 7;
            LogbookView.lock(c, right, b[1] + 3);
            right -= 4;
        }
        c.text(c.fit(name, right - b[0] - 17), b[0] + 17, b[1] + 3, open ? colour : DeckUi.FAINT, false);
    }

    private static void gem(UiCanvas c, float x, float y, float r, int argb) {
        c.shape(new float[] {x, x + r, x, x - r}, new float[] {y - r, y, y + r, y}, argb);
        c.shape(new float[] {x, x + r * 0.5F, x, x - r * 0.5F}, new float[] {y - r * 0.8F, y - r * 0.1F, y + r * 0.2F, y - r * 0.1F}, 0x50FFFFFF);
    }

    private static int head(UiCanvas c, int x0, int y, int x1, String name, int colour, String under) {
        c.bigText(c.fit(name, (int) ((x1 - x0) / 1.25F)), x0, y - 1, colour, false, 1.25F);
        c.text(c.fit(under, x1 - x0), x0, y + 12, DeckUi.FAINT, false);
        return y + 25;
    }

    private static void title(UiCanvas c, LogbookView.Layout l, int x0, int x1, int foot, Titles.Title t, LogbookView.Data data, String hover) {
        boolean won = won(t);
        boolean worn = t.name().equals(QuestsView.title);
        String metal = t.metal().name();
        int y = head(c, x0, l.top() + 7, x1, t.name(), won ? t.metal().colour : DeckUi.DIM, metal.charAt(0) + metal.substring(1).toLowerCase(java.util.Locale.ROOT) + " title");
        QuestDef q = QuestBook.get(t.quest());
        DeckUi.label(c, won ? "Won" : "How it is won", x0, y, x1);
        y += 12;
        c.text(c.fit(Glyph.SCROLL + " " + (q == null ? "" : q.title()), x1 - x0), x0, y, DeckUi.TEXT, false);
        y = c.wrap(t.how(), x0, y + 12, x1 - x0, DeckUi.DIM, 10, 3) + 5;
        // how it stands over the name
        int tall = Math.min(58, foot - y);
        if (tall >= 30) {
            int[] w = {x0, foot - tall, x1, foot};
            DeckUi.well(c, w);
            int cx = (x0 + x1) / 2;
            int mid = (w[1] + w[3]) / 2;
            String name = c.fit(data.name(), x1 - x0 - 20);
            tag(c, cx, mid - 11, t.name(), won ? t.metal().colour : DeckUi.FAINT);
            tag(c, cx, mid + 1, name, 0xFFFFFFFF);
        }
        DeckUi.button(c, button(l), worn ? "Take it off" : won ? "Wear it" : "Not won yet", won && !worn, won, "legend:do".equals(hover));
    }

    private static void tag(UiCanvas c, int cx, int y, String text, int argb) {
        int w = c.width(text);
        c.fill(cx - w / 2 - 1, y - 1, cx - w / 2 + w + 1, y + 9, 0x50000000);
        c.text(text, cx - w / 2, y, argb, false);
    }

    private static void aura(UiCanvas c, LogbookView.Layout l, int x0, int x1, int foot, Aura a, int free, LogbookView.State s, String hover, double time) {
        boolean has = MyLegend.has(a);
        boolean worn = a.key.equals(MyLegend.worn);
        int y = head(c, x0, l.top() + 7, x1, a.label, a.colour | 0xFF000000, a.about);
        int low = foot - 23;
        int[] w = {x0, y, x1, low};
        DeckUi.well(c, w);
        figure(c, w, a, time);
        QuestDef q = QuestBook.get(a.quest);
        String how = a.sold() ? has ? "Bought with " + a.points + " skill points" : "Bought with " + a.points + " skill points, " + free + " free now" : Glyph.SCROLL + " " + (q == null ? "" : q.title());
        c.text(c.fit(how, x1 - x0), x0, low + 4, has ? DeckUi.GREEN : DeckUi.TEXT, false);
        if (!a.sold()) {
            c.text(c.fit(a.how(), x1 - x0), x0, low + 14, DeckUi.DIM, false);
        }
        String word = worn ? "Take it off" : has ? "Wear it" : !a.sold() ? "Not won yet" : free < a.points ? "Needs " + a.points + " skill points" : ready(s, a)
            ? "Press again: " + a.points + " points" : "Buy for " + a.points + " points";
        DeckUi.button(c, button(l), word, !worn, has || a.sold() && free >= a.points, "legend:do".equals(hover));
    }

    /** A figure in {@code box} with {@code aura} about it, its shapes behind the figure drawn before it and the others after. */
    private static void figure(UiCanvas c, int[] box, Aura aura, double time) {
        double tall = (box[3] - box[1] - 8) / 2.75; // pixels to a block
        double feet = box[3] - 5 - 0.12 * tall;
        double cx = (box[0] + box[2]) / 2.0;
        List<float[]> far = new ArrayList<>();
        List<float[]> near = new ArrayList<>();
        AuraArt.draw((q, argb) -> {
            float[] xs = new float[4];
            float[] ys = new float[4];
            double depth = 0.0;
            for (int k = 0; k < 4; k++) {
                double z = q[k * 3 + 2] - AWAY;
                xs[k] = (float) Math.max(box[0] + 1, Math.min(box[2] - 1, cx + q[k * 3] * tall));
                ys[k] = (float) Math.max(box[1] + 1, Math.min(box[3] - 1, feet - q[k * 3 + 1] * tall - z * 0.18 * tall));
                depth += z / 4;
            }
            // one flat colour each; a side that fades is cut into strips from its first edge to the one across
            int strips = Math.abs((argb[0] >>> 24) - (argb[1] >>> 24)) > 40 ? 4 : 1;
            for (int i = 0; i < strips; i++) {
                float from = (float) i / strips;
                float to = (float) (i + 1) / strips;
                int colour = FireMesh.mix(argb[0] & 0xFFFFFF, argb[1] & 0xFFFFFF, (from + to) / 2.0);
                double alpha = ((argb[0] >>> 24) + (argb[3] >>> 24)) / 2.0 * (1.0 - (from + to) / 2.0) + ((argb[1] >>> 24) + (argb[2] >>> 24)) / 2.0 * (from + to) / 2.0;
                if (alpha > 4.0) {
                    (depth > 0.0 ? far : near).add(new float[] {along(xs[0], xs[1], from), along(xs[0], xs[1], to), along(xs[3], xs[2], to), along(xs[3], xs[2], from),
                        along(ys[0], ys[1], from), along(ys[0], ys[1], to), along(ys[3], ys[2], to), along(ys[3], ys[2], from), colour & 0xFFFFFF, (float) alpha});
                }
            }
        }, aura, 0.0, 0.0, AWAY, 1.8, Math.PI, time, 5, 0.7, 1.0);
        c.batch(() -> shapes(c, far));
        double p = 1.8 / 32.0 * tall;
        int skin = 0xFFB98C6C;
        int[][] parts = {{-4, 0, 0, 12, 0xFF2A313D}, {0, 0, 4, 12, 0xFF303847}, {-4, 12, 4, 24, 0xFF46617C}, {-8, 12, -4, 24, 0xFF3B546C}, {4, 12, 8, 24, 0xFF3B546C},
            {-4, 24, 4, 32, skin}};
        for (int[] b : parts) {
            c.fill((int) Math.round(cx + b[0] * p), (int) Math.round(feet - b[3] * p), (int) Math.round(cx + b[2] * p), (int) Math.round(feet - b[1] * p), b[4]);
        }
        int head = (int) Math.round(cx + 4 * p) - (int) Math.round(cx - 4 * p);
        c.face((int) Math.round(cx - 4 * p), (int) Math.round(feet - 32 * p), head);
        c.batch(() -> shapes(c, near));
    }

    /** How far before the eye the figure stands (blocks): its back is away from it. */
    private static final double AWAY = 6.0;

    private static float along(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static void shapes(UiCanvas c, List<float[]> all) {
        float[] xs = new float[4];
        float[] ys = new float[4];
        for (float[] f : all) {
            System.arraycopy(f, 0, xs, 0, 4);
            System.arraycopy(f, 4, ys, 0, 4);
            c.polygon(xs, ys, (int) f[9] << 24 | (int) f[8]);
        }
    }

    private static void dread(UiCanvas c, LogbookView.Layout l, int x0, int x1, int foot, int depth, String hover) {
        boolean open = depth <= MyLegend.open;
        int colour = depth == 0 ? DeckUi.TEXT : Dread.colour(depth) | 0xFF000000;
        int y = head(c, x0, l.top() + 7, x1, depth == 0 ? "No Dread" : Dread.label(depth), open ? colour : DeckUi.DIM, l.guide() ? "How the great foes this player wakes will come" : "")
            - (l.guide() ? 0 : 11);
        for (String line : Dread.says(depth)) {
            gem(c, x0 + 3, y + 4, 2.6F, open ? colour : DeckUi.FAINT);
            c.text(c.fit(line, x1 - x0 - 10), x0 + 10, y, open ? DeckUi.TEXT : DeckUi.DIM, false);
            y += 10;
        }
        y += l.guide() ? 5 : 3;
        // the seven, marked where they have fallen: once for the first page, at this depth for the others
        int marks = depth == 0 ? MyLegend.first : Dread.at(MyLegend.beaten, depth);
        List<Dread.Foe> foes = Dread.all();
        int have = Integer.bitCount(marks);
        String need = depth == 0 ? have >= foes.size() ? "all beaten: the Dread is open" : "all seven open the Dread" : depth == Dread.DEEPEST ? "the deepest there is"
            : have >= Dread.OPENS ? Dread.label(depth + 1) + " is open" : "any " + Dread.OPENS + " open " + Dread.label(depth + 1);
        String head = (depth == 0 ? "Beaten once" : "Beaten here") + ": " + have + " of " + foes.size();
        boolean room = c.width(head.toUpperCase(java.util.Locale.ROOT)) + c.width(need) + 12 < x1 - x0;
        DeckUi.label(c, head, x0, y, room ? x1 - c.width(need) - 6 : x1);
        if (room) {
            c.text(need, x1 - c.width(need), y, DeckUi.FAINT, false);
        }
        y += l.guide() ? 12 : 10;
        int rows = (foes.size() + 1) / 2;
        int step = Math.max(10, Math.min(16, (foot - y) / rows));
        int half = (x1 - x0) / 2;
        for (int i = 0; i < foes.size(); i++) {
            boolean down = (marks & 1 << i) != 0;
            int x = x0 + i / rows * half;
            int yy = y + i % rows * step;
            c.text((down ? Glyph.CHECK : Glyph.SKULL).toString(), x, yy, 0xFFFFFFFF, false);
            c.text(c.fit(foes.get(i).label(), half - 16), x + 13, yy, down ? DeckUi.GREEN : DeckUi.DIM, false);
        }
        String word = depth == MyLegend.depth ? depth == 0 ? "No Dread is set" : Dread.label(depth) + " is set" : !open ? MyLegend.open == 0
            ? "Opens once all seven have been beaten" : "Opens with " + Dread.OPENS + " foes beaten at " + Dread.label(depth - 1) : depth == 0 ? "Let them come as they are" : "Set " + Dread.label(depth);
        DeckUi.button(c, button(l), word, true, open && depth != MyLegend.depth, "legend:do".equals(hover));
    }

    /** Something to show in the previews and the tests: a player well on their way. */
    public static void sample() {
        MyLegend.set(2, 3, 0x7F, new int[] {0x7F, 0x2B, 0x02, 0, 0}, 0x0FF | Aura.ABYSS.bit() | Aura.ECLIPSE.bit(), 0, "eclipse");
        QuestsView.titles(List.of("the Wayfarer", "Sea King's Bane", "the Sea Cook", "Throne Breaker", "Dreadwalker"), "Dreadwalker");
    }
}
