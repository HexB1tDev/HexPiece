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
import com.hexhaki.piece.island.Chart;
import java.util.ArrayList;
import java.util.List;

/**
 * The Family page of the Captain's Log (P; pure, drawn inside {@link LogbookView}, previewed by tools/preview/UiPreview): everybody of the
 * player's, their partner, their children and whoever lives aboard their ship, each with where they are now, wherever that is. The one
 * picked is called to the player, sent home, or made to glow so that they are found; along the foot, everyone at once. Under them the
 * family's home, and the button that makes it the place the player stands at.
 */
public final class FamilyView {
    /** What one of them is to the player. */
    public static final int PARTNER = 0;
    public static final int SON = 1;
    public static final int DAUGHTER = 2;
    public static final int FRIEND = 3;

    /**
     * One of them: their UUID and name, what they are to the player ({@code wed}: married), where they are in words, the spot (x, y, z,
     * {@code known}: there is one) and whether it is in the overworld; whether they are near enough to be shown, by the player's side, at home.
     */
    public record Member(String id, String name, int kind, boolean wed, String where, boolean known, int x, int y, int z, boolean overworld, boolean near,
                         boolean beside, boolean home) {
        public String relation() {
            return switch (this.kind) {
                case PARTNER -> this.wed ? "Married to you" : "Together with you";
                case SON -> "Your son";
                case DAUGHTER -> "Your daughter";
                default -> "Lives aboard your ship";
            };
        }

        Glyph glyph() {
            return this.kind == PARTNER ? Glyph.HEART_RED : this.kind == FRIEND ? Glyph.ANCHOR : Glyph.HEART_PINK;
        }
    }

    /** Everybody, where home is in words, whether the player set it, whether the world is still being searched, the answer to the last press. */
    public record Data(List<Member> members, String home, boolean set, boolean searching, String said) {
        public static final Data NONE = new Data(List.of(), "", false, false, "");

        public Member member(String id) {
            for (Member m : this.members) {
                if (m.id().equals(id)) {
                    return m;
                }
            }
            return this.members.isEmpty() ? null : this.members.get(0);
        }
    }

    /** What a press asks of the server (network/C2SFamily). */
    public static final int REFRESH = 0;
    public static final int COME = 1;
    public static final int HOME = 2;
    public static final int SHOW = 3;
    public static final int ALL_COME = 4;
    public static final int ALL_HOME = 5;
    public static final int SET = 6;

    /** A press: what it asks, and of whom ("" everyone or nobody). */
    public record Send(int act, String id) {
    }

    /** The client's copy, as the server last sent it (network/S2CFamily). */
    public static volatile Data latest = Data.NONE;

    static final int ROW_H = 25;
    /** Half the dial that points to the one picked. */
    static final int DIAL = 30;
    /** The room the home takes at the foot of the right column. */
    static final int HOME_H = 54;

    private FamilyView() {
    }

    // ---------------------------------------------------------------------------------------------------------------- where things are

    static int fitting(LogbookView.Layout l) {
        return Math.max(1, (l.bottom() - l.top()) / ROW_H);
    }

    public static int maxScroll(LogbookView.Layout l, Data d) {
        return Math.max(0, d.members().size() - fitting(l));
    }

    private static int first(LogbookView.Layout l, Data d, LogbookView.State s) {
        return Math.max(0, Math.min(maxScroll(l, d), s.scroll));
    }

    static int[] row(LogbookView.Layout l, int shown) {
        int[] list = l.list();
        int y = l.top() + shown * ROW_H;
        return new int[] {list[0], y, list[1] - 6, y + ROW_H - 2};
    }

    /** What can be done with the one picked: {id, label}. */
    static List<String[]> actions(Member m) {
        List<String[]> out = new ArrayList<>();
        if (m != null) {
            out.add(new String[] {"family:come:" + m.id(), "Call to me"});
            if (!m.home()) {
                out.add(new String[] {"family:home:" + m.id(), "Send home"});
            }
            if (m.near() && !m.beside()) {
                out.add(new String[] {"family:show:" + m.id(), "Show me"});
            }
        }
        return out;
    }

    /** The top of the home's part of the right column. */
    static int homeTop(LogbookView.Layout l) {
        return l.bottom() - HOME_H;
    }

    static int[] action(UiCanvas c, LogbookView.Layout l, List<String[]> actions, int index) {
        int[] det = l.detail();
        int x = det[0] + 7;
        int y = homeTop(l) - 24;
        for (int i = 0; i < index; i++) {
            x += c.width(actions.get(i)[1]) + 16;
        }
        return new int[] {x, y, x + c.width(actions.get(index)[1]) + 12, y + 16};
    }

    static int[] set(UiCanvas c, LogbookView.Layout l) {
        int[] det = l.detail();
        return new int[] {det[0] + 7, l.bottom() - 21, det[0] + 7 + c.width("Our home is here") + 14, l.bottom() - 5};
    }

    /** The page's buttons along the foot, right to left. */
    public static List<String[]> buttons(Data d) {
        List<String[]> out = new ArrayList<>();
        if (!d.members().isEmpty()) {
            out.add(new String[] {"family:allhome", "Everyone, go home"});
            out.add(new String[] {"family:allcome", "Everyone, come"});
        }
        return out;
    }

    // ---------------------------------------------------------------------------------------------------------------- input

    /** What is under (x, y) (not the foot's buttons), or null. */
    public static String at(UiCanvas c, LogbookView.Layout l, Data d, LogbookView.State s, double x, double y) {
        int from = first(l, d, s);
        for (int i = 0; i < fitting(l) && from + i < d.members().size(); i++) {
            if (LogbookView.inside(row(l, i), x, y)) {
                return "family:pick:" + d.members().get(from + i).id();
            }
        }
        List<String[]> actions = actions(d.member(s.familyPick));
        for (int i = 0; i < actions.size(); i++) {
            if (LogbookView.inside(action(c, l, actions, i), x, y)) {
                return actions.get(i)[0];
            }
        }
        return LogbookView.inside(set(c, l), x, y) ? "family:set" : null;
    }

    /** A click on {@code id}: the pick changed, or the press for the server (null: none). */
    public static Send click(LogbookView.State s, String id) {
        if (id.startsWith("family:pick:")) {
            s.familyPick = id.substring(12);
            return null;
        }
        if (id.startsWith("family:come:")) {
            return new Send(COME, id.substring(12));
        }
        if (id.startsWith("family:home:")) {
            return new Send(HOME, id.substring(12));
        }
        if (id.startsWith("family:show:")) {
            return new Send(SHOW, id.substring(12));
        }
        return switch (id) {
            case "family:allcome" -> new Send(ALL_COME, "");
            case "family:allhome" -> new Send(ALL_HOME, "");
            case "family:set" -> new Send(SET, "");
            default -> null;
        };
    }

    /** Up or down one of them, the list scrolled to keep them in sight. */
    public static void step(LogbookView.Layout l, Data d, LogbookView.State s, int by) {
        if (d.members().isEmpty()) {
            return;
        }
        int i = Math.max(0, Math.min(d.members().size() - 1, d.members().indexOf(d.member(s.familyPick)) + by));
        s.familyPick = d.members().get(i).id();
        s.scroll = Math.max(i - fitting(l) + 1, Math.min(i, first(l, d, s)));
    }

    /** The line along the foot: what the last press came to. */
    static String hint(Data d) {
        return d.said().isEmpty() ? d.searching() ? "Looking through the world for your family..." : "" : d.said();
    }

    // ---------------------------------------------------------------------------------------------------------------- drawing

    public static void draw(UiCanvas c, LogbookView.Layout l, Data d, LogbookView.State s, String hover) {
        int[] list = l.list();
        int[] det = l.detail();
        if (d.members().isEmpty()) {
            c.wrap(d.searching() ? "Looking through the world for your family..."
                : "Nobody yet. A partner, your children and whoever lives aboard your ship stand here, wherever in the world they are.",
                list[0] + 2, l.top() + 4, list[1] - list[0] - 10, DeckUi.DIM, 10, 6);
        }
        Member picked = d.member(s.familyPick);
        int from = first(l, d, s);
        int shown = fitting(l);
        for (int i = 0; i < shown && from + i < d.members().size(); i++) {
            Member m = d.members().get(from + i);
            int[] b = row(l, i);
            DeckUi.card(c, b, m == picked, ("family:pick:" + m.id()).equals(hover));
            c.text(m.glyph().toString(), b[0] + 6, b[1] + 7, 0xFFFFFFFF, false);
            c.text(c.fit(m.name(), b[2] - b[0] - 28), b[0] + 20, b[1] + 3, DeckUi.TEXT, false);
            c.text(c.fit(m.where(), b[2] - b[0] - 28), b[0] + 20, b[1] + 13, m.beside() || m.home() ? DeckUi.GREEN : DeckUi.DIM, false);
        }
        DeckUi.scrollbar(c, list[1] - 3, l.top(), l.bottom(), shown, d.members().size(), from, maxScroll(l, d));
        int top = homeTop(l);
        DeckUi.card(c, new int[] {det[0], l.top(), det[1], top - 4}, false, false);
        int x0 = det[0] + 7;
        int x1 = det[1] - 7;
        if (picked != null) {
            int y = l.top() + 7;
            c.bigText(c.fit(picked.name(), (int) ((x1 - x0) / 1.5F)), x0, y, DeckUi.TEXT, true, 1.5F);
            c.text(c.fit(picked.relation(), x1 - x0), x0, y + 15, picked.kind() == FRIEND ? DeckUi.BRASS_LIGHT : SeaTalkView.ROSE, false);
            int buttons = top - 24;
            if (y + 40 < buttons) {
                c.wrap(cap(picked.where()), x0, y + 29, x1 - x0, picked.beside() || picked.home() ? DeckUi.GREEN : DeckUi.TEXT, 10, Math.max(1, (buttons - y - 40) / 10));
            }
            if (picked.known() && picked.overworld() && !picked.beside() && Chart.here && buttons - 18 - (y + 50) >= 2 * DIAL) {
                dial(c, (x0 + x1) / 2, (y + 50 + buttons - 18) / 2, picked);
            }
            if (picked.known() && y + 62 < buttons) {
                c.text(c.fit("X " + picked.x() + "   Y " + picked.y() + "   Z " + picked.z(), x1 - x0), x0, buttons - 13, DeckUi.FAINT, false);
            }
            List<String[]> actions = actions(picked);
            for (int i = 0; i < actions.size(); i++) {
                DeckUi.button(c, action(c, l, actions, i), actions.get(i)[1], false, true, actions.get(i)[0].equals(hover));
            }
        } else {
            c.wrap("Call them to you, send them home, or have them glow to be found.", x0, l.top() + 7, x1 - x0, DeckUi.DIM, 10, 4);
        }
        DeckUi.card(c, new int[] {det[0], top, det[1], l.bottom()}, false, false);
        c.text(Glyph.HOUSE + " Home", x0, top + 6, DeckUi.BRASS_LIGHT, false);
        c.text(c.fit(d.home().isEmpty() ? "None yet: stand where it should be" : d.home(), x1 - x0), x0, top + 18, DeckUi.DIM, false);
        DeckUi.button(c, set(c, l), "Our home is here", false, true, "family:set".equals(hover));
    }

    /** Which way {@code m} is from where the player looks: up is straight ahead. */
    static void dial(UiCanvas c, int x, int y, Member m) {
        double dx = m.x() + 0.5 - Chart.x;
        double dz = m.z() + 0.5 - Chart.z;
        int[] box = {x - DIAL, y - DIAL, x + DIAL, y + DIAL};
        DeckUi.round(c, box[0], box[1], box[2], box[3], 6, 0xFF0C1420);
        for (int k = 0; k < 24; k++) { // the rim's ticks, a longer one each quarter
            double a = Math.PI / 12 * k;
            for (double r = DIAL - (k % 6 == 0 ? 7 : 4); r < DIAL - 2; r += 1.0) {
                int px = (int) Math.round(x + Math.sin(a) * r);
                int py = (int) Math.round(y - Math.cos(a) * r);
                c.fill(px, py, px + 1, py + 1, k % 6 == 0 ? DeckUi.BRASS : 0xFF4A5C74);
            }
        }
        ChartView.arrow(c, box, x, y, turned(dx, dz, Chart.yaw), 13.0, 0xFFFF6F91, 0xFF3A0E1C);
    }

    /** The way (dx, dz) lies on the dial for a player facing {@code yaw}: 180 straight ahead, 270 to their right (ChartView.arrow). */
    static float turned(double dx, double dz, float yaw) {
        return (float) Math.toDegrees(Math.atan2(-dx, dz)) - yaw + 180.0F;
    }

    private static String cap(String words) {
        return words.isEmpty() ? words : Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }
}
