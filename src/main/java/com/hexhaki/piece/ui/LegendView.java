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
import com.hexhaki.piece.armor.ClothDrape;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.jewel.JewelMesh;
import com.hexhaki.piece.jewel.Trove;
import com.hexhaki.piece.jewel.Wear;
import com.hexhaki.piece.jewel.Worn;
import com.hexhaki.piece.jewel.WornArt;
import com.hexhaki.piece.legend.Aura;
import com.hexhaki.piece.legend.AuraArt;
import com.hexhaki.piece.legend.Crest;
import com.hexhaki.piece.legend.CrestArt;
import com.hexhaki.piece.legend.Dread;
import com.hexhaki.piece.legend.MyLegend;
import com.hexhaki.piece.legend.Sway;
import com.hexhaki.piece.legend.TitleArt;
import com.hexhaki.piece.legend.Titles;
import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The log's Legend page: what a player has to show for themselves, in five lists. The titles, each in its metal, how it is won, worn over
 * the name; the auras, shown behind a figure, worn, or bought with skill points (a second press buys); the head effects, shown about its
 * head, how each is won or found; the jewels and the named treasure worn, one line a place, on a figure in them, to be taken off;
 * and the Dread, what it is, what each step of it does and gives, and the marks of the great foes beaten at
 * each. Read from what the server last told ({@link MyLegend}, {@link QuestsView#titles}); every press goes there (network/C2SQuest:
 * "title:", "aura:", "buy:", "head:", "jewel:", "wear:", "trove:", "hoard:", "dread:"). Pure.
 */
public final class LegendView {
    static final String[] LISTS = {"Titles", "Auras", "Head", "Jewels", "Dread"};
    /** Where each list's tab begins, by how wide its word is: a small page has just the room. */
    private static final int[] FROM = {0, 30, 63, 90, 126, 159};
    public static final int TITLES = 0;
    public static final int AURAS = 1;
    public static final int CRESTS = 2;
    public static final int JEWELS = 3;
    public static final int DREAD = 4;
    static final int ROW = 15;
    /** The jewels' list: a line a place, one for the named treasure, then what is in the pack: the jewels, the treasures. */
    static final int TROVE = Wear.PLACES;
    public static final int PACKED = TROVE + 1;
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
        return list == TITLES ? Titles.all().size() : list == AURAS ? Aura.values().length : list == CRESTS ? Crest.values().length : list == JEWELS ? PACKED + MyLegend.pack.size() + MyLegend.hoard.size() : Dread.DEEPEST + 1;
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
            } else if (s.legendList == CRESTS) {
                Crest worn = Crest.of(MyLegend.head);
                at = worn == null ? 0 : worn.ordinal();
            } else if (s.legendList == JEWELS) {
                at = 0;
                for (Wear w : Wear.values()) {
                    if (Wear.at(MyLegend.jewels, w) != null) {
                        at = w.ordinal();
                        break;
                    }
                }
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
        int wide = b[1] - 6 - b[0];
        return new int[] {b[0] + wide * FROM[i] / FROM[LISTS.length], l.top(), b[0] + wide * FROM[i + 1] / FROM[LISTS.length] - 2, l.top() + 14};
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
        if (s.legendList == JEWELS) {
            if (picked == TROVE) {
                return MyLegend.trove == null ? null : "trove:";
            }
            Trove t = hoard(picked);
            if (t != null) {
                if (t == MyLegend.trove) {
                    return null;
                }
                s.legendPick[JEWELS] = TROVE;
                return "hoard:" + t.key;
            }
            if (picked >= PACKED) { // one in the pack: on with it, and the place it went to is looked at next
                Jewel j = MyLegend.pack.get(picked - PACKED);
                if (Wear.at(MyLegend.jewels, Wear.values()[goes(j)]) == j) {
                    return null; // (worn already: this is another of the same)
                }
                s.legendPick[JEWELS] = goes(j);
                return "wear:" + j.name();
            }
            Wear w = Wear.values()[picked];
            return Wear.at(MyLegend.jewels, w) == null ? null : "jewel:" + w.name();
        }
        if (s.legendList == CRESTS) {
            Crest c = Crest.values()[picked];
            return MyLegend.has(c) ? "head:" + (c.key.equals(MyLegend.head) ? "" : c.key) : null;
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

    /** The named treasure of the pack on the {@code k}th line of the jewels' list; null: that line is another thing's. */
    private static Trove hoard(int k) {
        int at = k - PACKED - MyLegend.pack.size();
        return at >= 0 && at < MyLegend.hoard.size() ? MyLegend.hoard.get(at) : null;
    }

    /** Whether what is worn at {@code place} is out of sight, a treasure over it. */
    private static boolean hidden(Wear place) {
        return MyLegend.trove != null && MyLegend.trove.spot.over == place && Wear.at(MyLegend.jewels, place) != null;
    }

    /** The place {@code j} goes to over what is worn (its number). */
    private static int goes(Jewel j) {
        String[] worn = new String[Wear.PLACES];
        for (Wear w : Wear.values()) {
            Jewel on = Wear.at(MyLegend.jewels, w);
            worn[w.ordinal()] = on == null ? "" : on.name();
        }
        return Wear.goes(j, worn).ordinal();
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

    // ---------------------------------------------------------------------------------------------------------------- drawing

    public static void draw(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, LogbookView.State s, String hover, double time) {
        String[] counts = {QuestsView.titles.size() + "/" + size(TITLES), Integer.bitCount(MyLegend.auras) + "/" + size(AURAS),
            Integer.bitCount(MyLegend.crests) + "/" + size(CRESTS), worn() + "/" + PACKED, MyLegend.open == 0 ? "" : Dread.numeral(MyLegend.open)};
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
            } else if (s.legendList == CRESTS) {
                Crest one = Crest.values()[k];
                line(c, b, one.colour | 0xFF000000, one.label, MyLegend.has(one), one.key.equals(MyLegend.head) ? "worn" : !MyLegend.has(one) && one.found() ? "luck" : "");
            } else if (s.legendList == JEWELS) {
                if (k == PACKED) { // under the places, what the pack holds
                    c.fill(b[0] + 2, b[1] - 2, b[2] - 2, b[1] - 1, 0x60D0B070);
                }
                Trove t = k == TROVE ? MyLegend.trove : hoard(k);
                if (t != null || k == TROVE) {
                    line(c, b, t == null ? DeckUi.FAINT : t.colour | 0xFF000000, t == null ? "Nothing" : t.label, true, k == TROVE ? "Treasure" : "pack");
                    continue;
                }
                Wear w = k < Wear.PLACES ? Wear.values()[k] : null;
                Jewel j = w == null ? MyLegend.pack.get(k - PACKED) : Wear.at(MyLegend.jewels, w);
                line(c, b, j == null ? DeckUi.FAINT : colour(j), j == null ? "Nothing" : j.label, true, w == null ? "pack" : w.label);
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
            title(c, l, x0, x1, foot, titles.get(picked), data, hover, time);
        } else if (s.legendList == AURAS) {
            aura(c, l, x0, x1, foot, Aura.values()[picked], data.progress().free(), s, hover, time);
        } else if (s.legendList == CRESTS) {
            crest(c, l, x0, x1, foot, Crest.values()[picked], hover, time);
        } else if (s.legendList == JEWELS && (picked == TROVE || hoard(picked) != null)) {
            trove(c, l, x0, x1, foot, hoard(picked), hover, time);
        } else if (s.legendList == JEWELS) {
            jewel(c, l, x0, x1, foot, picked < Wear.PLACES ? Wear.values()[picked] : null, picked < Wear.PLACES ? null : MyLegend.pack.get(picked - PACKED), hover, time);
        } else {
            dread(c, l, x0, x1, foot, picked, hover);
        }
    }

    /** A line of a list: its colour's gem, its name, and at its end a word, or a padlock while it is not won. */
    private static void line(UiCanvas c, int[] b, int colour, String name, boolean open, String word) {
        gem(c, b[0] + 9, (b[1] + b[3]) / 2.0F, 3.6F, open ? colour : com.hexhaki.piece.dragon.FireMesh.mix(colour, 0x1C2634, 0.68) | 0xFF000000); // what it would be, dimly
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

    private static void title(UiCanvas c, LogbookView.Layout l, int x0, int x1, int foot, Titles.Title t, LogbookView.Data data, String hover, double time) {
        boolean won = won(t);
        boolean worn = t.name().equals(QuestsView.title);
        String metal = t.metal().name();
        int y = head(c, x0, l.top() + 7, x1, t.name(), won ? t.metal().colour : DeckUi.DIM, metal.charAt(0) + metal.substring(1).toLowerCase(java.util.Locale.ROOT) + " title");
        QuestDef q = QuestBook.get(t.quest());
        DeckUi.label(c, won ? "Won" : "How it is won", x0, y, x1);
        y += 12;
        c.text(c.fit(Glyph.SCROLL + " " + (q == null ? "The Haki page" : q.title()), x1 - x0), x0, y, DeckUi.TEXT, false);
        y = c.wrap(t.how(), x0, y + 12, x1 - x0, DeckUi.DIM, 10, 3) + 5;
        // how it stands over the name
        int tall = Math.min(92, foot - y);
        if (tall >= 30) {
            int[] w = {x0, foot - tall, x1, foot};
            DeckUi.well(c, w);
            int cx = (x0 + x1) / 2;
            int mid = (w[1] + w[3]) / 2;
            String name = c.fit(data.name(), x1 - x0 - 20);
            double size = Math.min(tall >= 80 ? 1.9 : tall >= 50 ? 1.5 : 1.15, (x1 - x0 - 8) / TitleArt.wide(c.width(t.name())) / TitleArt.size(t.metal())) * TitleArt.size(t.metal());
            c.title(t.name(), cx, mid + 2 - 9 * size, size, time);
            tag(c, cx, mid + 7, name, 0xFFFFFFFF);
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
        figure(c, w, a, null, time);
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

    private static void crest(UiCanvas c, LogbookView.Layout l, int x0, int x1, int foot, Crest one, String hover, double time) {
        boolean has = MyLegend.has(one);
        boolean worn = one.key.equals(MyLegend.head);
        int y = head(c, x0, l.top() + 7, x1, one.label, one.colour | 0xFF000000, one.about);
        int low = foot - 23;
        int[] w = {x0, y, x1, low};
        DeckUi.well(c, w);
        figure(c, w, null, one, time);
        QuestDef q = QuestBook.get(one.quest);
        String how = one.found() ? Glyph.CHEST + (has ? " Found" : " Found by luck") : Glyph.SCROLL + " " + (q == null ? "" : q.title());
        c.text(c.fit(how, x1 - x0), x0, low + 4, has ? DeckUi.GREEN : DeckUi.TEXT, false);
        c.text(c.fit(one.how(), x1 - x0), x0, low + 14, DeckUi.DIM, false);
        DeckUi.button(c, button(l), worn ? "Take it off" : has ? "Wear it" : one.found() ? "Not found yet" : "Not won yet", !worn, has, "legend:do".equals(hover));
    }

    private static int worn() {
        int n = 0;
        for (Wear w : Wear.values()) {
            n += Wear.at(MyLegend.jewels, w) == null ? 0 : 1;
        }
        return n + (MyLegend.trove == null ? 0 : 1);
    }

    /** A jewel's colour in a list: its rank's. */
    private static int colour(Jewel j) {
        return switch (j.rank) {
            case COMMON -> 0xFFF4F1E8;
            case UNCOMMON -> 0xFF6FE07A;
            case RARE -> 0xFF7AA2FF;
            case LEGENDARY -> 0xFFFFC24A;
            case MYTHICAL -> 0xFFFF8CF0;
        };
    }

    /** What is worn in {@code place}, or, from the pack, {@code carried} (one of the two is null), on the figure as it is or would be. */
    private static void jewel(UiCanvas c, LogbookView.Layout l, int x0, int x1, int foot, Wear place, Jewel carried, String hover, double time) {
        Jewel j = carried != null ? carried : Wear.at(MyLegend.jewels, place);
        int y = head(c, x0, l.top() + 7, x1, j == null ? place.label : j.label, j == null ? DeckUi.DIM : colour(j), j == null ? "Here goes " + place.takes
            : j.rank.label + ", worth about " + com.hexhaki.piece.hexes.HexRules.say(j.worth));
        int low = foot - 23;
        int[] w = {x0, y, x1, low};
        DeckUi.well(c, w);
        adorned(c, w, carried == null ? MyLegend.jewels : Wear.with(MyLegend.jewels, carried), MyLegend.trove, time);
        Jewel off = carried == null ? null : Wear.at(MyLegend.jewels, Wear.values()[goes(carried)]);
        c.text(c.fit(carried == null ? hidden(place) ? "Under the treasure worn for now" : "Wear one from the pack or the hand" : off == null || off == j ? "In the pack" : "In the place of the " + off.label, x1 - x0), x0, low + 4, DeckUi.TEXT, false);
        c.text(c.fit("They fall where you fall", x1 - x0), x0, low + 14, DeckUi.DIM, false);
        DeckUi.button(c, button(l), carried != null ? off == j ? "Another one is worn" : "Wear it" : j == null ? "Nothing worn here" : "Take it off", carried != null && off != j,
            j != null && off != j, "legend:do".equals(hover));
    }

    /** The named treasure worn, or, from the pack, {@code carried} (null: the one worn), on the figure as it is or would be. */
    private static void trove(UiCanvas c, LogbookView.Layout l, int x0, int x1, int foot, Trove carried, String hover, double time) {
        Trove t = carried == null ? MyLegend.trove : carried;
        int y = head(c, x0, l.top() + 7, x1, t == null ? "Treasure" : t.label, t == null ? DeckUi.DIM : t.colour | 0xFF000000, t == null ? "Here goes one of the ten named treasures" : "From " + t.from);
        int low = foot - 23;
        int[] w = {x0, y, x1, low};
        DeckUi.well(c, w);
        adorned(c, w, MyLegend.jewels, t, time);
        c.text(c.fit(t == null ? "Each great foe and vault keeps one" : t.perk, x1 - x0), x0, low + 4, t == null ? DeckUi.TEXT : DeckUi.GREEN, false);
        c.text(c.fit(carried != null && MyLegend.trove != null && carried != MyLegend.trove ? "In the place of the other one" : "Worn, it stays on you when you fall", x1 - x0), x0, low + 14, DeckUi.DIM, false);
        boolean same = carried != null && carried == MyLegend.trove;
        DeckUi.button(c, button(l), carried != null ? same ? "Another one is worn" : "Wear it" : t == null ? "Nothing worn here" : "Take it off", carried != null && !same, t != null && !same,
            "legend:do".equals(hover));
    }

    /**
     * A figure from the hips up in {@code box}, the player's own face to the reader, in the jewels {@code worn} and {@code trove} (null: none): the very
     * faces the world is given (jewel/Worn, jewel/TroveArt).
     */
    private static void adorned(UiCanvas c, int[] box, int worn, Trove trove, double time) {
        double px = (box[3] - box[1]) / 31.0; // the page's pixels to a model's
        double cx = (box[0] + box[2]) / 2.0;
        double top = box[1] + 17.5 * px;
        List<Shape> all = new ArrayList<>();
        JewelMesh.Sink sink = (at, nx, ny, nz, rgb) -> {
            boolean shines = (rgb & JewelMesh.LIT) != 0;
            if (nz > -0.02 && !shines) {
                return; // (looks away)
            }
            float[] xs = new float[4];
            float[] ys = new float[4];
            double depth = 0.0;
            boolean in = true;
            for (int k = 0; k < 4; k++) {
                xs[k] = (float) (cx + at[k * 3] * px);
                ys[k] = (float) (top + at[k * 3 + 1] * px);
                depth += at[k * 3 + 2] / 4.0;
                in &= xs[k] > box[0] && xs[k] < box[2] && ys[k] > box[1] && ys[k] < box[3];
            }
            if (in) {
                double light = shines ? 1.0 : Math.max(0.45, Math.min(1.0, 0.8 - 0.16 * nz - 0.16 * ny - 0.06 * nx));
                int lit = 0xFF000000;
                for (int s = 16; s >= 0; s -= 8) {
                    lit |= (int) ((rgb >> s & 255) * light) << s;
                }
                all.add(new Shape(xs, ys, new int[] {lit, lit, lit, lit}, depth));
            }
        };
        // (an earring swings a little, as on somebody who breathes)
        double[] down = {0.10 * Math.sin(time * 1.3), 1.0, 0.0};
        ClothDrape.Pose still = new ClothDrape.Pose().rest(false);
        float[] skull = {0, 0, 0, 0, 0, 0, 1, 1, 1};
        Worn.lay(worn, trove == null || trove.spot.over == null ? 0 : Worn.bit(trove.spot.over), still, skull, 0.0, WornArt.Chest.SHIRT, down, sink);
        if (trove != null) {
            com.hexhaki.piece.jewel.TroveArt.lay(trove, new com.hexhaki.piece.jewel.TroveArt.Now(time, 1.0, 0.0), false, still, skull, 0.0, WornArt.Chest.SHIRT, sink);
        }
        all.sort(Comparator.comparingDouble(q -> -q.depth));
        c.batch(() -> shapes(c, all, true));
        int[][] parts = {{-4, 12, 0, 14, 0xFF2A313D}, {0, 12, 4, 14, 0xFF303847}, {-4, 0, 4, 12, 0xFF46617C}, {-8, 0, -4, 9, 0xFF3B546C}, {4, 0, 8, 9, 0xFF3B546C}, {-8, 9, -4, 12, 0xFFB98C6C},
            {4, 9, 8, 12, 0xFFB98C6C}};
        for (int[] b : parts) {
            c.fill((int) Math.round(cx + b[0] * px), (int) Math.round(top + b[1] * px), (int) Math.round(cx + b[2] * px), Math.min(box[3] - 1, (int) Math.round(top + b[3] * px)), b[4]);
        }
        int left = (int) Math.round(cx - 4 * px);
        c.face(left, (int) Math.round(top - 8 * px), (int) Math.round(cx + 4 * px) - left);
        c.batch(() -> shapes(c, all, false));
    }

    /** How far before the eye the figure stands (blocks), its face to it, and how high the eye is. */
    private static final double AWAY = 6.0;
    private static final double EYE = 1.6;
    private static final Sway STILL = new Sway();

    /** A quad of what the figure wears, on the page: across and down of each corner, its colours, how far it is behind the figure's middle. */
    private record Shape(float[] xs, float[] ys, int[] argb, double depth) {
    }

    /**
     * A figure in {@code box} with {@code aura} behind it, whole, or with {@code crest} about its head, seen from nearer: the very quads the
     * world is given, those behind it drawn before it and the others after.
     */
    private static void figure(UiCanvas c, int[] box, Aura aura, Crest crest, double time) {
        double tall = (box[3] - box[1]) / (crest == null ? 2.95 : 2.15); // pixels to a block
        double feet = crest == null ? box[3] - 5 - 0.12 * tall : box[3] + 0.95 * tall;
        double cx = (box[0] + box[2]) / 2.0;
        List<Shape> all = new ArrayList<>();
        FireMesh.Sink sink = (q, argb) -> {
            float[] xs = new float[4];
            float[] ys = new float[4];
            double depth = 0.0;
            boolean in = false;
            for (int k = 0; k < 4; k++) {
                double x = cx + q[k * 3] * tall;
                double y = feet - (q[k * 3 + 1] + EYE) * tall;
                in |= x > box[0] && x < box[2] && y > box[1] && y < box[3];
                xs[k] = (float) Math.max(box[0] + 1, Math.min(box[2] - 1, x));
                ys[k] = (float) Math.max(box[1] + 1, Math.min(box[3] - 1, y));
                depth += (q[k * 3 + 2] - AWAY) / 4;
            }
            if (in) {
                all.add(new Shape(xs, ys, argb.clone(), depth));
            }
        };
        boolean sorted = false;
        if (aura != null) {
            AuraArt.draw(sink, aura, 0.0, -EYE, AWAY, 1.8, Math.PI, time, 5, 0.8, 1.0, 1.0);
        } else if (crest != null) {
            CrestArt.draw(sink, crest, 0.0, 1.8 - EYE, AWAY, 1.0, Math.PI, 0.0, time, 5, 0.8, 1.0, STILL);
            sorted = CrestArt.sorted(crest);
        }
        if (sorted) {
            all.sort(Comparator.comparingDouble(q -> -q.depth));
        }
        c.batch(() -> shapes(c, all, true));
        double p = 1.8 / 32.0 * tall;
        int skin = 0xFFB98C6C;
        int[][] parts = {{-4, 0, 0, 12, 0xFF2A313D}, {0, 0, 4, 12, 0xFF303847}, {-4, 12, 4, 24, 0xFF46617C}, {-8, 12, -4, 24, 0xFF3B546C}, {4, 12, 8, 24, 0xFF3B546C},
            {-4, 24, 4, 32, skin}};
        for (int[] b : parts) {
            int top = Math.max(box[1] + 1, (int) Math.round(feet - b[3] * p));
            int low = Math.min(box[3] - 1, (int) Math.round(feet - b[1] * p));
            if (low > top) {
                c.fill((int) Math.round(cx + b[0] * p), top, (int) Math.round(cx + b[2] * p), low, b[4]);
            }
        }
        int head = (int) Math.round(cx + 4 * p) - (int) Math.round(cx - 4 * p);
        c.face((int) Math.round(cx - 4 * p), (int) Math.round(feet - 32 * p), head);
        c.batch(() -> shapes(c, all, false));
    }

    private static void shapes(UiCanvas c, List<Shape> all, boolean behind) {
        for (Shape q : all) {
            if (q.depth > 0.0 == behind) {
                c.shade(q.xs, q.ys, q.argb);
            }
        }
    }

    private static void dread(UiCanvas c, LogbookView.Layout l, int x0, int x1, int foot, int depth, String hover) {
        boolean open = depth <= MyLegend.open;
        int colour = depth == 0 ? DeckUi.TEXT : Dread.colour(depth) | 0xFF000000;
        int y = head(c, x0, l.top() + 7, x1, depth == 0 ? "What the Dread is" : Dread.label(depth), open ? colour : DeckUi.DIM, depth == 0
            ? "The seven great foes again: stronger, worth more" : depth == Dread.DEEPEST ? "The strongest they get" : "Step " + depth + " of " + Dread.DEEPEST);
        int wide = x1 - x0;
        List<Dread.Foe> foes = Dread.all();
        int rows = (foes.size() + 1) / 2;
        boolean listed = foot - y - 14 - rows * 9 >= 88; // a short page tells how many fell, not which
        int most = foot - y - (listed ? 14 + rows * 9 : 13); // what stands over that
        if (depth == 0) {
            int lines = Math.max(1, Math.min(3, most / 10 / Dread.HOW.size()));
            int at = 1;
            for (String step : Dread.HOW) {
                DeckUi.round(c, x0, y - 1, x0 + 9, y + 8, 2, 0xFF2C3D55);
                c.centered(String.valueOf(at), x0 + 5, y, DeckUi.BRASS_LIGHT, false);
                y = c.wrap(step, x0 + 13, y, wide - 13, at == 1 && MyLegend.open > 0 ? DeckUi.GREEN : DeckUi.TEXT, 10, lines) + (most > 100 ? 3 : 0);
                at++;
            }
        } else {
            boolean sides = wide >= 250;
            int half = sides ? wide / 2 : wide;
            int from = y;
            int low = column(c, "They come with", Dread.gets(depth), x0, y, x0 + half - (sides ? 6 : 0), open ? colour : DeckUi.FAINT, open, sides || most > 104);
            y = sides ? from : low;
            y = Math.max(low, column(c, "You win", Dread.gives(depth), sides ? x0 + half : x0, y, x1, 0xFFFFD65C, open, sides || most > 104));
        }
        y = listed ? Math.max(y + 3, foot - 12 - rows * 13) : foot - 11;
        // the seven, marked where they have fallen: once for the first page, at this step for the others
        int marks = depth == 0 ? MyLegend.first : Dread.at(MyLegend.beaten, depth);
        int have = Integer.bitCount(marks);
        String need = depth == 0 ? have >= foes.size() ? "all " + have + " beaten: Dread I is open" : have + "/" + foes.size() + " beaten once to open Dread I" : depth == Dread.DEEPEST ? "beaten here: " + have + " of "
            + foes.size() : have >= Dread.OPENS ? have + " beaten here: " + Dread.label(depth + 1) + " is open" : have + "/" + Dread.OPENS + " beaten here to open " + Dread.label(depth + 1);
        DeckUi.label(c, c.fit(need, wide - 24), x0, y, x1);
        y += 11;
        int step = Math.max(9, Math.min(13, (foot - y) / rows));
        int half = wide / 2;
        for (int i = 0; listed && i < foes.size(); i++) {
            boolean down = (marks & 1 << i) != 0;
            int x = x0 + i / rows * half;
            int yy = y + i % rows * step;
            c.text((down ? Glyph.CHECK : Glyph.SKULL).toString(), x, yy, 0xFFFFFFFF, false);
            c.text(c.fit(foes.get(i).label(), half - 16), x + 13, yy, down ? DeckUi.GREEN : DeckUi.DIM, false);
        }
        String word = depth == MyLegend.depth ? depth == 0 ? "They come as they always were" : "Set: they come at " + Dread.label(depth) : !open ? MyLegend.open == 0
            ? "Locked: beat all seven once" : "Locked: beat " + Dread.OPENS + " at " + Dread.label(depth - 1) : depth == 0 ? "Turn the Dread off" : "Set " + Dread.label(depth);
        DeckUi.button(c, button(l), c.fit(word, wide - 8), true, open && depth != MyLegend.depth, "legend:do".equals(hover));
    }

    /** Lines under a word, a gem before each; returns the y after them. */
    private static int column(UiCanvas c, String word, List<String> lines, int x0, int y, int x1, int gem, boolean open, boolean titled) {
        if (titled) {
            DeckUi.label(c, word, x0, y, x1);
            y += 11;
        }
        for (String line : lines) {
            gem(c, x0 + 3, y + 4, 2.6F, gem);
            c.text(c.fit(line, x1 - x0 - 10), x0 + 10, y, open ? DeckUi.TEXT : DeckUi.DIM, false);
            y += 10;
        }
        return y + (titled ? 4 : 0);
    }

    /** Something to show in the previews and the tests: a player well on their way. */
    public static void sample() {
        Jewel[] on = {Jewel.RUBY_CROWN, Jewel.PEARL_EARRINGS, Jewel.CORSAIR_NECKLACE, Jewel.DIAMOND_BRACELET, Jewel.DRAGON_RING, null};
        MyLegend.jewels = Wear.pack(on);
        MyLegend.trove = Trove.KRAKENLING;
        MyLegend.hoard = List.of(Trove.HALO);
        MyLegend.pack = Wear.among(List.of(Jewel.GARNET, Jewel.MOON_NECKLACE, Jewel.GOLD_HOOPS, Jewel.SAPPHIRE_RING, Jewel.MOON_NECKLACE, Jewel.DIAMOND_COLLAR));
        MyLegend.set(2, 3, 0x7F, new int[] {0x7F, 0x2B, 0x02, 0, 0}, 0x0FF | Aura.ABYSS.bit() | Aura.ECLIPSE.bit(), 0, "eclipse", Crest.BURNING.bit() | Crest.NEBULA.bit() | Crest.EMBERS.bit() | Crest.BUBBLES.bit() | Crest.TRUE_NORTH.bit(), "burning");
        QuestsView.titles(List.of("the Wayfarer", "Sea King's Bane", "the Sea Cook", "Throne Breaker", "Dreadwalker"), "Dreadwalker");
    }
}
