package com.hexhaki.piece.ui;

import com.hexhaki.piece.Alignment;
import com.hexhaki.piece.Faction;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.progress.ProgressRules;
import java.util.ArrayList;
import java.util.List;

/**
 * The owner's Progression list, phase 1 (the owner: "Completely overhaul the existing P menu ... Masteries ... Every level rewards +1
 * Skill Point, which can be invested into eight attributes"): the log's first page (pure, drawn inside {@link LogbookView}, previewed
 * by tools/preview/UiPreview). On the left the player's level, their XP to the next and the points still to spend, then the eight
 * attributes, each with its points and a + while any is free; on the right the attribute picked: what it does, what its points give
 * now and with one more, +1 and +5; for Fruit, the ladder of the fruit's keys and the points each needs (ProgressConfig). Nothing picked:
 * the player at a glance (their flag, title, fruit, style and Haki masteries and alignment: the old overview's lines).
 */
public final class MasteriesView {
    /** The player's progress as the page shows it: level, XP into it and to the next, each attribute's points, the points free. */
    public record Progress(int level, long xp, long toNext, int[] spent, int free) {
        public int points(Attribute a) {
            return a.ordinal() < this.spent.length ? this.spent[a.ordinal()] : 0;
        }
    }

    /** One key of the fruit's ladder: the key, the points it needs, the move on it ("" none). */
    public record Rung(String key, int needs, String move) {
    }

    static final int ROW_H = 17;
    static final int HEAD_H = 40;

    private MasteriesView() {
    }

    // ---------------------------------------------------------------------------------------------------------------- boxes

    /** A row's height: {@link #ROW_H}, less on a short screen so all eight fit above the bottom (never under 12). */
    static int rowH(LogbookView.Layout l) {
        return Math.max(12, Math.min(ROW_H, (l.bottom() - l.top() - HEAD_H) / Attribute.values().length));
    }

    static int[] row(LogbookView.Layout l, int i) {
        int[] r = l.list();
        int h = rowH(l);
        int y = l.top() + HEAD_H + i * h;
        return new int[] {r[0], y, r[1] - 4, y + h - 2};
    }

    static int[] plus(LogbookView.Layout l, int i) {
        int[] b = row(l, i);
        return new int[] {b[2] - 15, b[1] + 1, b[2] - 1, b[3] - 1};
    }

    static int[] spend(LogbookView.Layout l, int n) {
        int[] d = l.detail();
        int y = l.top() + 86;
        return n == 1 ? new int[] {d[0], y, d[0] + 38, y + 15} : new int[] {d[0] + 42, y, d[0] + 80, y + 15};
    }

    /** Phase 5: the glance's "Change" button for the title worn (when any is earned). */
    static int[] titleButton(LogbookView.Layout l) {
        int[] d = l.detail();
        int y = l.top() + 33;
        return new int[] {d[1] - 44, y - 2, d[1], y + 9};
    }

    /** "attr:N" (an attribute's row), "plus:N" (its +), "spend:1", "spend:5", "title" (the next title worn), or null. */
    public static String at(LogbookView.Layout l, Progress p, LogbookView.State s, double x, double y) {
        if ((s.picked < 0 || s.picked >= Attribute.values().length) && !QuestsView.titles.isEmpty()
            && LogbookView.inside(titleButton(l), x, y)) {
            return "title";
        }
        Attribute[] all = Attribute.values();
        for (int i = 0; i < all.length; i++) {
            if (p.free() > 0 && LogbookView.inside(plus(l, i), x, y)) {
                return "plus:" + i;
            }
            if (LogbookView.inside(row(l, i), x, y)) {
                return "attr:" + i;
            }
        }
        if (s.picked >= 0 && s.picked < all.length && p.free() > 0) {
            if (LogbookView.inside(spend(l, 1), x, y)) {
                return "spend:1";
            }
            if (p.free() >= 2 && LogbookView.inside(spend(l, 5), x, y)) {
                return "spend:5";
            }
        }
        return null;
    }

    // ---------------------------------------------------------------------------------------------------------------- drawing

    public static void draw(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, LogbookView.State s, String hover, double time) {
        Progress p = data.progress();
        int[] list = l.list();
        int top = l.top();
        // the level, its XP, the points free
        c.bigText("Level " + p.level(), list[0], top, PirateUi.LOG_INK, false, 1.5F);
        String xp = p.toNext() <= 0 ? "the highest level" : PieceRules.berries(p.xp()) + " / " + PieceRules.berries(p.toNext()) + " XP";
        c.text(c.fit(xp, list[1] - list[0] - 4), list[1] - 4 - c.width(c.fit(xp, list[1] - list[0] - 4)), top + 3, 0xFF7A5A44, false);
        float share = p.toNext() <= 0 ? 1.0F : Math.min(1.0F, p.xp() / (float) p.toNext());
        PirateUi.bar(c, list[0], top + 15, list[1] - 4, top + 20, share, 0xFFE3B341, 0xFFEBD9B8);
        String free = p.free() == 0 ? "No skill points to spend" : p.free() + (p.free() == 1 ? " skill point" : " skill points") + " to spend";
        c.text(free, list[0], top + 25, p.free() > 0 ? 0xFFB07A10 : 0xFF7A5A44, false);
        // the eight attributes
        Attribute[] all = Attribute.values();
        for (int i = 0; i < all.length; i++) {
            Attribute a = all[i];
            int[] b = row(l, i);
            boolean picked = s.picked == i;
            boolean over = ("attr:" + i).equals(hover);
            if (picked || over) {
                c.fill(b[0], b[1], b[2], b[3], picked ? PirateUi.LOG_RED_LIGHT : 0xFFEADBBB);
            }
            c.fill(b[0] + 1, b[1] + 2, b[0] + 5, b[3] - 2, a.colour);
            int ty = b[1] + (b[3] - b[1] - 8) / 2 + 1;
            c.text(a.display, b[0] + 9, ty, PirateUi.LOG_INK, false);
            String pts = String.valueOf(p.points(a));
            int right = p.free() > 0 ? plus(l, i)[0] - 4 : b[2] - 3;
            c.text(pts, right - c.width(pts), ty, p.points(a) > 0 ? PirateUi.LOG_RED : 0xFFB09A80, false);
            if (p.free() > 0) {
                int[] q = plus(l, i);
                boolean hot = ("plus:" + i).equals(hover);
                // 5.6.7: a red wax seal to press, swelling under the pointer
                float r = (q[2] - q[0]) / 2.0F + (hot ? 1.0F : 0.0F);
                PirateUi.seal(c, (q[0] + q[2]) / 2.0F, (q[1] + q[3]) / 2.0F, r, hot, true);
                c.fill(q[0] + 3, (q[1] + q[3]) / 2, q[2] - 3, (q[1] + q[3]) / 2 + 1, 0xFFFFF3DC);
                c.fill((q[0] + q[2]) / 2, q[1] + 3, (q[0] + q[2]) / 2 + 1, q[3] - 3, 0xFFFFF3DC);
            }
        }
        // the right: the attribute picked, or the player at a glance
        if (s.picked >= 0 && s.picked < all.length) {
            detail(c, l, data, all[s.picked], s, hover);
        } else {
            glance(c, l, data, hover);
        }
    }

    static void detail(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, Attribute a, LogbookView.State s, String hover) {
        Progress p = data.progress();
        int[] d = l.detail();
        int top = l.top();
        int w = d[1] - d[0];
        c.fill(d[0], top + 2, d[0] + 4, top + 14, a.colour);
        c.bigText(a.display, d[0] + 8, top, PirateUi.LOG_INK, false, 1.5F);
        c.wrap(a.blurb, d[0], top + 18, w, 0xFF5A3A28, 10, 2);
        int n = p.points(a);
        c.wrap("Now (" + n + "): " + ProgressRules.effect(a, n), d[0], top + 40, w, PirateUi.LOG_RED, 10, 2);
        c.wrap("One more: " + ProgressRules.effect(a, n + 1), d[0], top + 62, w, 0xFF7A5A44, 10, 2);
        if (p.free() > 0) {
            for (int k : new int[] {1, 5}) {
                if (k == 5 && p.free() < 2) {
                    continue;
                }
                int[] b = spend(l, k);
                boolean over = ("spend:" + k).equals(hover);
                c.fill(b[0] + 1, b[1] + 1, b[2] + 1, b[3] + 1, 0x50000000);
                c.fill(b[0], b[1], b[2], b[3], over ? 0xFFB02A22 : PirateUi.LOG_RED);
                c.fill(b[0], b[1], b[2], b[1] + 1, 0x60FFFFFF);
                PirateUi.border(c, b[0], b[1], b[2], b[3], over ? 0xFFE3B341 : PirateUi.LOG_RED_DARK);
                c.centered("+" + Math.min(k, p.free()), (b[0] + b[2]) / 2, b[1] + 4, 0xFFFFF3DC, false);
            }
        }
        int y = top + 106;
        if (a == Attribute.FRUIT) {
            c.text("THE FRUIT'S KEYS", d[0], y, PirateUi.LOG_RED, false);
            c.fill(d[0], y + 10, d[1], y + 11, PirateUi.LOG_RED_LIGHT);
            y += 14;
            for (Rung r : ladder(data)) {
                if (y + 10 > l.bottom()) {
                    break;
                }
                boolean open = n >= r.needs();
                c.fill(d[0], y, d[0] + 12, y + 10, open ? 0xFF3FA34D : 0xFFC9B49A);
                c.centered(r.key(), d[0] + 6, y + 1, 0xFFFFFFFF, false);
                String needs = r.needs() == 0 ? "open" : r.needs() + " points";
                c.text(needs, d[1] - c.width(needs), y + 1, open ? 0xFF3FA34D : 0xFF7A5A44, false);
                c.text(c.fit(r.move().isEmpty() ? "-" : r.move(), d[1] - d[0] - 22 - c.width(needs)), d[0] + 16, y + 1,
                    open ? PirateUi.LOG_INK : 0xFF8A7460, false);
                y += 12;
            }
        } else {
            c.wrap(note(a), d[0], y, w, 0xFF7A5A44, 10, Math.max(1, (l.bottom() - y) / 10));
        }
    }

    /** Where each attribute's points tell (the page's last lines). */
    static String note(Attribute a) {
        return switch (a) {
            case VITALITY -> "Your health is one bar now, by your hotbar, with your level on it.";
            case ENDURANCE -> "Every blow, shot and fall softened; harder to knock back.";
            case COMBAT -> "Your style's moves, your punches and kicks and your blades.";
            case ARMAMENT -> "Coated hits and a coated body, and the coat drains slower. Ryou too.";
            case VISUAL -> "Observation dodges and catches more, and senses further.";
            case CONQUEROR -> "The release and the gust reach further, fell longer and push harder. They never hurt.";
            case FRUIT -> "";
            case EXPERTISE -> "A plank laid in a hull goes further and faster; luck on the line.";
        };
    }

    /** The fruit's keys, Z to M: the points each needs and the move on it (the log's Devil Fruit page's moves, by their key). */
    static List<Rung> ladder(LogbookView.Data data) {
        ProgressConfig cfg = ProgressConfig.get();
        List<Rung> out = new ArrayList<>();
        for (String key : cfg.keyOrder()) {
            String move = "";
            int needs = cfg.keys.getOrDefault(key, 0);
            for (LogbookView.Section section : data.fruitPage()) {
                for (LogbookView.Entry e : section.entries()) {
                    if (key.equals(ProgressConfig.key(e.key())) && move.isEmpty()) {
                        move = e.name();
                    }
                }
            }
            out.add(new Rung(key, needs, move));
        }
        return out;
    }

    /** Nothing picked: the player at a glance (their flag, title, fruit, style, Haki and alignment). */
    static void glance(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, String hover) {
        PieceProfile p = data.profile();
        int[] d = l.detail();
        int left = d[0];
        int right = d[1];
        int y = l.top();
        String worn = QuestsView.title;
        String earned = QuestsView.titles.isEmpty() ? "None earned yet" : worn.isEmpty() ? "None worn (" + QuestsView.titles.size() + " earned)" : worn;
        String[][] facts = {{"Flag", p.faction().choice() ? p.faction().display() : "None yet"}, {"Title", p.title()},
            {"Fruit", data.fruit() == null || data.fruit().isEmpty() ? "None" : data.fruit()}, {"Known as", earned}};
        for (int i = 0; i < facts.length; i++) {
            String[] fact = facts[i];
            LogbookView.label(c, fact[0], left, y);
            int room = right - left - 52 - (i == 3 && !QuestsView.titles.isEmpty() ? 48 : 0);
            c.text(c.fit(fact[1], room), left + 52, y, i == 3 && !worn.isEmpty() ? 0xFF8A6410 : PirateUi.LOG_INK, false);
            y += 11;
        }
        if (!QuestsView.titles.isEmpty()) {
            int[] b = titleButton(l);
            c.fill(b[0], b[1], b[2], b[3], "title".equals(hover) ? 0xFFB02A22 : PirateUi.LOG_RED);
            c.fill(b[0], b[1], b[2], b[1] + 1, 0x60FFFFFF);
            PirateUi.border(c, b[0], b[1], b[2], b[3], "title".equals(hover) ? 0xFFE3B341 : PirateUi.LOG_RED_DARK);
            c.centered("Change", (b[0] + b[2]) / 2, b[1] + 2, 0xFFFFF3DC, false);
        }
        y += 4;
        FightingStyle style = p.style();
        LogbookView.label(c, style.choice() ? style.display() : "Style", left, y);
        String sm = p.styleMastery() + "/" + PieceRules.MAX_MASTERY;
        c.text(sm, right - c.width(sm), y, PirateUi.LOG_INK, false);
        PirateUi.bar(c, left, y + 10, right, y + 14, p.styleMastery() / (float) PieceRules.MAX_MASTERY,
            style.choice() ? style.colour() | 0xFF000000 : PirateUi.LOG_RED, 0xFFEBD9B8);
        y += 18;
        for (int i = 0; i < 3; i++) {
            LogbookView.label(c, LogbookView.HAKI[i], left, y);
            String rank = data.hakiRanks()[i];
            c.text(c.fit(rank, 70), right - c.width(c.fit(rank, 70)), y, PirateUi.LOG_INK, false);
            PirateUi.bar(c, left, y + 10, right, y + 14, data.haki()[i] / 1000F, i == 2 ? 0xFF8A2030 : 0xFF5A1A12, 0xFFEBD9B8);
            y += 18;
        }
        if (y + 14 <= l.bottom()) {
            int a = p.alignment();
            LogbookView.label(c, "Alignment", left, y);
            String said = Alignment.label(a) + " " + (a > 0 ? "+" + a : String.valueOf(a));
            c.text(said, right - c.width(said), y, Alignment.evil(a) ? PirateUi.EVIL : Alignment.good(a) ? 0xFF8A6410 : PirateUi.LOG_INK, false);
            PirateUi.alignment(c, left, y + 10, right, y + 14, a);
            y += 18;
        }
        long next = PieceRules.nextTitle(p.faction(), p.renown());
        if (p.faction().choice() && next > 0 && y + 10 <= l.bottom()) {
            String goal = p.faction() == Faction.PIRATE ? "Next title at " + PieceRules.berries(next) + " berries"
                : "Next rank at " + PieceRules.berries(next) + " honor";
            c.text(c.fit(goal, right - left), left, y + 2, PirateUi.LOG_RED, false);
        }
    }

    /** A sample: level 23, part way to 24, 4 points free, the rest spent. */
    public static Progress sample() {
        int[] spent = {6, 2, 4, 1, 0, 0, 5, 0};
        return new Progress(23, 312, ProgressRules.toNext(23), spent, ProgressRules.points(23) - 18);
    }
}
