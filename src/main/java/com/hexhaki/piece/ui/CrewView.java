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
import com.hexhaki.piece.crew.CrewRules;
import com.hexhaki.piece.fleet.ShipLook;
import java.util.ArrayList;
import java.util.List;

/**
 * 5.5.5: the Crew page of the Captain's Log (P; pure, drawn inside {@link LogbookView}, previewed by tools/preview/UiPreview). The
 * owner: "/hp will now be the main and only command", so a crew is run from here, never by a command.
 *
 * <p>Out of a crew: the name of the crew to found typed straight in (Enter or Found), the invitations standing (Join, or No), and
 * what a crew is. In one: the crew (its members, their places, who is on the server) and, for its captain and officers, the players of
 * its side free to be invited, on the left; on the right, the crew's name, side and banner (the captain renames it), and what can be
 * done to the line picked (promote, demote, hand over the captaincy, put out, invite), each as {@link CrewRules#may} allows. Along the
 * bottom: Leave crew, and the captain's Disband. A press that cannot be undone asks "Sure?" first.</p>
 */
public final class CrewView {
    /** A member: their UUID, last known name, place (CrewRules.Role's ordinal) and whether they are on the server. */
    public record Member(String id, String name, int role, boolean online) {
    }

    /** A standing invitation: the crew's id and name, who sent it, the ticks it had left when the server sent it. */
    public record Invite(String crew, String crewName, String from, int left) {
    }

    /** A player the crew may invite: their UUID, name, distance (blocks; -1 in another world) and whether they are invited already. */
    public record Candidate(String id, String name, int distance, boolean invited) {
    }

    /**
     * What the page shows: the player's own UUID; their crew's id ("" for none), name, side (Faction's ordinal), their own side, their
     * place (CrewRules.Role's ordinal, -1 for none); the crew's members; the player's invitations; whom they may invite; the banner.
     */
    public record Data(String me, String id, String name, int side, int mySide, int myRole, List<Member> members, List<Invite> invites,
                       List<Candidate> candidates, byte[] banner) {
        public static Data none(int mySide) {
            return new Data("", "", "", 0, mySide, -1, List.of(), List.of(), List.of(), null);
        }

        /** The same with the player's own side as {@code mySide} (the client's profile knows it first). */
        public Data withSide(int mySide) {
            return mySide == this.mySide ? this : new Data(this.me, this.id, this.name, this.side, mySide, this.myRole, this.members,
                this.invites, this.candidates, this.banner);
        }

        public boolean in() {
            return !this.id.isEmpty() && this.myRole >= 0;
        }

        public CrewRules.Role role() {
            return this.in() ? CrewRules.Role.byOrdinal(this.myRole) : null;
        }

        public Faction crewSide() {
            return this.side >= 0 && this.side < Faction.values().length ? Faction.values()[this.side] : Faction.PIRATE;
        }

        public Faction ownSide() {
            return this.mySide >= 0 && this.mySide < Faction.values().length ? Faction.values()[this.mySide] : Faction.UNSET;
        }

        public boolean may(CrewRules.Act act, Member target) {
            return CrewRules.may(this.role(), act, target == null ? null : CrewRules.Role.byOrdinal(target.role()));
        }

        Member member(String id) {
            for (Member m : this.members) {
                if (m.id().equals(id)) {
                    return m;
                }
            }
            return null;
        }

        Candidate candidate(String id) {
            for (Candidate c : this.candidates) {
                if (c.id().equals(id)) {
                    return c;
                }
            }
            return null;
        }
    }

    /** What a press asks of the server: a CrewRules.Op and its text (a name, a crew's id, a player's UUID). */
    public record Send(int op, String text) {
    }

    /** The client's copy, as the server last sent it (network/S2CCrew), and when (System.currentTimeMillis). */
    public static volatile Data latest = Data.none(0);
    public static volatile long receivedAt;

    public static void received(Data data, long at) {
        latest = data;
        receivedAt = at;
    }

    static final int HEADING_H = 16;
    static final int ROW_H = 13;
    static final int INVITE_H = 24;
    /** How long a "Sure?" stands (the menu's seconds). */
    static final double ARMED = 3.0;
    static final int ONLINE = 0xFF3FA34D;
    static final int OFFLINE = 0xFFB8A48A;
    static final int WARN = 0xFFB8322A;
    static final int SOFT = 0xFF7A5A44;
    static final int TEXT = 0xFF5A3A28;

    static final String[] ABOUT = {
        "Up to " + CrewRules.MEMBERS_MAX + " players of one side: pirates with pirates, Marines with Marines.",
        "Crewmates never hurt one another or each other's ships, and the Conqueror's Haki spares them.",
        "Your crew's name sails with your ship, over her hull bar.",
        "The captain and officers may work on a crewmate's ship with the shipwright's hammer.",
        "One banner for the whole crew: set it and fly it from the hammer's Flag tab.",
    };

    private CrewView() {
    }

    // ---------------------------------------------------------------------------------------------------------------- rows (in a crew)

    /** One line of the left list in a crew: a heading ({@code kind} 0 the crew, 2 the invite list), a member (1), a candidate (3), a note (4). */
    public record Row(int kind, String id) {
        int height() {
            return this.kind == 0 || this.kind == 2 ? HEADING_H : ROW_H;
        }

        boolean pickable() {
            return this.kind == 1 || this.kind == 3;
        }

        String pick() {
            return (this.kind == 1 ? "m:" : "c:") + this.id;
        }
    }

    public static List<Row> rows(Data d) {
        List<Row> out = new ArrayList<>();
        out.add(new Row(0, ""));
        for (Member m : d.members()) {
            out.add(new Row(1, m.id()));
        }
        if (d.may(CrewRules.Act.INVITE, null)) {
            out.add(new Row(2, ""));
            if (d.members().size() >= CrewRules.MEMBERS_MAX) {
                out.add(new Row(4, "full"));
            } else if (d.candidates().isEmpty()) {
                out.add(new Row(4, "none"));
            } else {
                for (Candidate c : d.candidates()) {
                    out.add(new Row(3, c.id()));
                }
            }
        }
        return out;
    }

    /** How many rows from {@code first} fit the list. */
    static int fitting(LogbookView.Layout l, List<Row> rows, int first) {
        int room = l.bottom() - l.top();
        int n = 0;
        for (int i = first; i < rows.size(); i++) {
            room -= rows.get(i).height();
            if (room < 0) {
                break;
            }
            n++;
        }
        return n;
    }

    public static int maxScroll(LogbookView.Layout l, List<Row> rows) {
        int first = rows.size();
        int room = l.bottom() - l.top();
        while (first > 0 && room - rows.get(first - 1).height() >= 0) {
            room -= rows.get(first - 1).height();
            first--;
        }
        return first;
    }

    /** The invitations still standing {@code age} seconds after the server sent them. */
    public static List<Invite> standing(Data d, double age) {
        List<Invite> out = new ArrayList<>();
        for (Invite i : d.invites()) {
            if (i.left() / 20.0 - age > 0.0) {
                out.add(i);
            }
        }
        return out;
    }

    /** The invitations that fit out of a crew. */
    static int invitesFitting(LogbookView.Layout l) {
        return Math.max(0, (l.bottom() - (l.top() + 64)) / INVITE_H);
    }

    // ---------------------------------------------------------------------------------------------------------------- boxes

    static int[] field(LogbookView.Layout l, Data d) {
        if (d.in()) {
            int[] r = l.detail();
            int top = l.top();
            return new int[] {r[0], top + 1, r[1] - 92, top + 17};
        }
        int[] r = l.list();
        int top = l.top();
        return new int[] {r[0], top + 13, r[1] - 50, top + 29};
    }

    static int[] found(LogbookView.Layout l) {
        int[] r = l.list();
        int top = l.top();
        return new int[] {r[1] - 46, top + 13, r[1], top + 29};
    }

    static int[] saveBox(LogbookView.Layout l, Data d) {
        int[] f = field(l, d);
        return new int[] {f[2] + 4, f[1], f[2] + 46, f[3]};
    }

    static int[] cancelBox(LogbookView.Layout l, Data d) {
        int[] f = field(l, d);
        return new int[] {f[2] + 50, f[1], f[2] + 92, f[3]};
    }

    static int[] invite(LogbookView.Layout l, int i) {
        int[] r = l.list();
        int y = l.top() + 64 + i * INVITE_H;
        return new int[] {r[0], y, r[1], y + INVITE_H - 2};
    }

    public static int[] join(LogbookView.Layout l, int i) {
        int[] b = invite(l, i);
        return new int[] {b[2] - 52, b[1] + 4, b[2] - 20, b[3] - 4};
    }

    static int[] decline(LogbookView.Layout l, int i) {
        int[] b = invite(l, i);
        return new int[] {b[2] - 17, b[1] + 4, b[2] - 3, b[3] - 4};
    }

    /** The banner's box on the right in a crew: 2 pixels a cell. */
    static int[] banner(LogbookView.Layout l) {
        int[] r = l.detail();
        int y = l.top() + 32;
        return new int[] {r[0], y, r[0] + ShipLook.FLAG_W * 2 + 2, y + ShipLook.FLAG_H * 2 + 2};
    }

    static int[] rename(LogbookView.Layout l) {
        int[] b = banner(l);
        int[] r = l.detail();
        return new int[] {b[2] + 8, b[3] - 14, Math.min(r[1], b[2] + 8 + 56), b[3]};
    }

    /** Where the picked line's detail starts on the right. */
    static int detailTop(LogbookView.Layout l) {
        return banner(l)[3] + 10;
    }

    /** The picked line's action buttons: {id, label}. */
    public static List<String[]> actions(Data d, LogbookView.State s) {
        List<String[]> out = new ArrayList<>();
        if (!d.in()) {
            return out;
        }
        if (s.crewPick.startsWith("m:")) {
            Member m = d.member(s.crewPick.substring(2));
            if (m == null || m.id().equals(d.me())) {
                return out;
            }
            if (d.may(CrewRules.Act.PROMOTE, m)) {
                out.add(new String[] {"crew:promote:" + m.id(), "Make Officer"});
            }
            if (d.may(CrewRules.Act.DEMOTE, m)) {
                out.add(new String[] {"crew:demote:" + m.id(), "Make Deckhand"});
            }
            if (d.may(CrewRules.Act.CAPTAINCY, m)) {
                out.add(new String[] {"crew:captaincy:" + m.id(), "Make Captain"});
            }
            if (d.may(CrewRules.Act.KICK, m)) {
                out.add(new String[] {"crew:kick:" + m.id(), "Put out"});
            }
        } else if (s.crewPick.startsWith("c:")) {
            Candidate c = d.candidate(s.crewPick.substring(2));
            if (c != null && !c.invited() && d.may(CrewRules.Act.INVITE, null) && d.members().size() < CrewRules.MEMBERS_MAX) {
                out.add(new String[] {"crew:invite:" + c.id(), "Invite aboard"});
            }
        }
        return out;
    }

    /** The action buttons' boxes, flowing in rows under the picked line's words. */
    static int[] action(UiCanvas c, LogbookView.Layout l, List<String[]> actions, int index) {
        int[] r = l.detail();
        int x = r[0];
        int y = detailTop(l) + 36;
        for (int i = 0; i <= index; i++) {
            int w = c.width(actions.get(i)[1]) + 14;
            if (x + w > r[1] && x > r[0]) {
                x = r[0];
                y += 19;
            }
            if (i == index) {
                return new int[] {x, y, x + w, y + 16};
            }
            x += w + 5;
        }
        return new int[] {x, y, x, y};
    }

    /** The page's buttons along the bottom, right to left after Close: {id, label}. */
    public static List<String[]> buttons(Data d) {
        List<String[]> out = new ArrayList<>();
        if (d.in()) {
            if (d.role() == CrewRules.Role.CAPTAIN) {
                out.add(new String[] {"crew:disband", "Disband"});
            }
            out.add(new String[] {"crew:leave", "Leave crew"});
        }
        return out;
    }

    /** A button's label, "Sure?" while it stands armed. */
    public static String label(LogbookView.State s, String id, String label) {
        return armed(s, id) ? "Sure?" : label;
    }

    static boolean armed(LogbookView.State s, String id) {
        return id.equals(s.armed) && s.time - s.armedAt <= ARMED;
    }

    static boolean dear(String id) {
        return id.startsWith("crew:captaincy:") || id.startsWith("crew:kick:") || id.equals("crew:leave") || id.equals("crew:disband");
    }

    // ---------------------------------------------------------------------------------------------------------------- input

    /** Whether the page is taking typed letters now (out of a crew: the name to found; a captain renaming). */
    public static boolean typing(Data d, LogbookView.State s) {
        return d.in() ? s.renaming && d.role() == CrewRules.Role.CAPTAIN : d.ownSide().choice();
    }

    /** A letter typed: taken (true) or not. */
    public static boolean typed(Data d, LogbookView.State s, char ch) {
        if (!typing(d, s) || !CrewRules.typable(ch)) {
            return false;
        }
        if (s.typed.length() < CrewRules.NAME_MAX && !(ch == ' ' && (s.typed.isEmpty() || s.typed.endsWith(" ")))) {
            s.typed += ch;
        }
        return true;
    }

    /**
     * A key: backspace rubs out, Enter founds or saves, Escape stops a rename. Returns the press for the server (or null), and sets
     * {@code s.keyTaken} when the key was the page's.
     */
    public static Send key(Data d, LogbookView.State s, int key) {
        s.keyTaken = false;
        if (!typing(d, s)) {
            return null;
        }
        switch (key) {
            case 259 -> { // backspace
                if (!s.typed.isEmpty()) {
                    s.typed = s.typed.substring(0, s.typed.length() - 1);
                }
                s.keyTaken = true;
                return null;
            }
            case 257, 335 -> { // enter
                s.keyTaken = true;
                return submit(d, s);
            }
            case 256 -> { // escape: a rename stopped (out of a crew it closes the log)
                if (d.in()) {
                    s.renaming = false;
                    s.typed = "";
                    s.keyTaken = true;
                }
                return null;
            }
            default -> {
                return null;
            }
        }
    }

    /** The typed name as it would be sent, and what is wrong with it here (the server checks the other crews' names). */
    public static String problem(String typed) {
        String clean = CrewRules.cleanName(typed);
        if (clean.isEmpty()) {
            return null;
        }
        return CrewRules.nameProblem(clean, List.of());
    }

    static Send submit(Data d, LogbookView.State s) {
        String clean = CrewRules.cleanName(s.typed);
        if (clean.isEmpty() || problem(clean) != null) {
            return null;
        }
        if (d.in()) {
            s.renaming = false;
            s.typed = "";
            return clean.equals(d.name()) ? null : new Send(CrewRules.Op.RENAME, clean);
        }
        s.typed = "";
        return new Send(CrewRules.Op.FOUND, clean);
    }

    /** A click on {@code id} (from {@link #at}): the page's own state changed, and the press for the server (or null). */
    public static Send click(Data d, LogbookView.State s, String id) {
        if (dear(id) && !armed(s, id)) {
            s.armed = id;
            s.armedAt = s.time;
            return null;
        }
        s.armed = "";
        if (id.startsWith("crew:pick:")) {
            s.crewPick = id.substring(10);
            return null;
        }
        if (id.startsWith("crew:join:")) {
            return new Send(CrewRules.Op.ACCEPT, id.substring(10));
        }
        if (id.startsWith("crew:decline:")) {
            return new Send(CrewRules.Op.DECLINE, id.substring(13));
        }
        if (id.startsWith("crew:promote:")) {
            return new Send(CrewRules.Op.PROMOTE, id.substring(13));
        }
        if (id.startsWith("crew:demote:")) {
            return new Send(CrewRules.Op.DEMOTE, id.substring(12));
        }
        if (id.startsWith("crew:captaincy:")) {
            return new Send(CrewRules.Op.CAPTAINCY, id.substring(15));
        }
        if (id.startsWith("crew:kick:")) {
            s.crewPick = "";
            return new Send(CrewRules.Op.KICK, id.substring(10));
        }
        if (id.startsWith("crew:invite:")) {
            return new Send(CrewRules.Op.INVITE, id.substring(12));
        }
        switch (id) {
            case "crew:found", "crew:save" -> {
                return submit(d, s);
            }
            case "crew:rename" -> {
                s.renaming = true;
                s.typed = d.name();
                return null;
            }
            case "crew:cancel" -> {
                s.renaming = false;
                s.typed = "";
                return null;
            }
            case "crew:leave" -> {
                s.crewPick = "";
                return new Send(CrewRules.Op.LEAVE, "");
            }
            case "crew:disband" -> {
                s.crewPick = "";
                return new Send(CrewRules.Op.DISBAND, "");
            }
            default -> {
                return null;
            }
        }
    }

    /** Up or down a line among the crew's pickable lines (the list scrolled to keep it in sight). */
    public static void step(LogbookView.Layout l, Data d, LogbookView.State s, int by) {
        if (!d.in()) {
            return;
        }
        List<Row> rows = rows(d);
        int at = -1;
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).pickable() && rows.get(i).pick().equals(s.crewPick)) {
                at = i;
            }
        }
        int i = at < 0 ? (by > 0 ? -1 : rows.size()) : at;
        do {
            i += by;
        } while (i >= 0 && i < rows.size() && !rows.get(i).pickable());
        if (i < 0 || i >= rows.size()) {
            return;
        }
        s.crewPick = rows.get(i).pick();
        if (i < s.scroll) {
            s.scroll = i;
        }
        while (s.scroll < i && i >= s.scroll + fitting(l, rows, s.scroll)) {
            s.scroll++;
        }
        s.scroll = Math.max(0, Math.min(maxScroll(l, rows), s.scroll));
    }

    /** What is under (x, y) on the page (not its bottom buttons: LogbookView finds those), or null. */
    public static String at(UiCanvas c, LogbookView.Layout l, Data d, LogbookView.State s, double x, double y, double age) {
        if (!d.in()) {
            if (d.ownSide().choice() && LogbookView.inside(found(l), x, y)) {
                return "crew:found";
            }
            List<Invite> invites = standing(d, age);
            int n = Math.min(invites.size(), invitesFitting(l));
            for (int i = 0; i < n; i++) {
                Invite inv = invites.get(i);
                if (LogbookView.inside(join(l, i), x, y)) {
                    return "crew:join:" + inv.crew();
                }
                if (LogbookView.inside(decline(l, i), x, y)) {
                    return "crew:decline:" + inv.crew();
                }
            }
            return null;
        }
        if (s.renaming && d.role() == CrewRules.Role.CAPTAIN) {
            if (LogbookView.inside(saveBox(l, d), x, y)) {
                return "crew:save";
            }
            if (LogbookView.inside(cancelBox(l, d), x, y)) {
                return "crew:cancel";
            }
        } else if (d.may(CrewRules.Act.RENAME, null) && LogbookView.inside(rename(l), x, y)) {
            return "crew:rename";
        }
        List<Row> rows = rows(d);
        int[] list = l.list();
        int top = l.top();
        int first = Math.max(0, Math.min(s.scroll, maxScroll(l, rows)));
        int shown = fitting(l, rows, first);
        for (int i = first; i < first + shown; i++) {
            Row row = rows.get(i);
            if (row.pickable() && x >= list[0] && x < list[1] - 4 && y >= top && y < top + row.height()) {
                return "crew:pick:" + row.pick();
            }
            top += row.height();
        }
        List<String[]> actions = actions(d, s);
        for (int i = 0; i < actions.size(); i++) {
            if (LogbookView.inside(action(c, l, actions, i), x, y)) {
                return actions.get(i)[0];
            }
        }
        return null;
    }

    // ---------------------------------------------------------------------------------------------------------------- drawing

    static void heading(UiCanvas c, String text, int x0, int x1, int y) {
        c.text(text, x0, y + 3, PirateUi.LOG_RED, false);
        c.fill(x0, y + 13, x1, y + 14, PirateUi.LOG_RED_LIGHT);
    }

    static void button(UiCanvas c, int[] b, String label, boolean over, boolean enabled) {
        c.fill(b[0], b[1], b[2], b[3], !enabled ? 0xFFC9B49A : over ? 0xFFB02A22 : PirateUi.LOG_RED);
        c.fill(b[0], b[1], b[2], b[1] + 1, 0x60FFFFFF);
        c.centered(c.fit(label, b[2] - b[0] - 4), (b[0] + b[2]) / 2, b[1] + (b[3] - b[1] - 8) / 2, enabled ? 0xFFFFFFFF : 0xFFF1E4C7, false);
    }

    static void field(UiCanvas c, int[] f, String typed, String placeholder, double time) {
        c.fill(f[0], f[1], f[2], f[3], 0xFFFFFFFF);
        PirateUi.border(c, f[0], f[1], f[2], f[3], PirateUi.LOG_RED);
        int w = f[2] - f[0] - 8;
        String shown = typed;
        while (!shown.isEmpty() && c.width(shown + "_") > w) {
            shown = shown.substring(1); // the end of a long name in sight
        }
        int ty = f[1] + (f[3] - f[1] - 8) / 2;
        if (typed.isEmpty()) {
            c.text(c.fit(placeholder, w), f[0] + 4, ty, 0xFFB09A80, false);
        } else {
            c.text(shown, f[0] + 4, ty, PirateUi.LOG_INK, false);
        }
        if ((int) (time * 2) % 2 == 0) {
            int cx = f[0] + 4 + (typed.isEmpty() ? 0 : c.width(shown));
            c.fill(cx, ty - 1, cx + 1, ty + 9, PirateUi.LOG_INK);
        }
    }

    /** A role's tag: its letter and colour. */
    static int roleColour(int role) {
        return role == 0 ? 0xFFC8962A : role == 1 ? PirateUi.LOG_RED : 0xFF8E7560;
    }

    static void tag(UiCanvas c, int role, int x, int y) {
        c.fill(x, y, x + 10, y + 10, roleColour(role));
        c.centered(role == 0 ? "C" : role == 1 ? "O" : "D", x + 5, y + 1, 0xFFFFFFFF, false);
    }

    static String time(int seconds) {
        int s = Math.max(0, seconds);
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    static void flag(UiCanvas c, int[] b, byte[] flag) {
        c.fill(b[0], b[1], b[2], b[3], PirateUi.LOG_INK);
        c.fill(b[0] + 1, b[1] + 1, b[2] - 1, b[3] - 1, 0xFFE9E1CC);
        if (flag == null) {
            c.centered("No banner", (b[0] + b[2]) / 2, (b[1] + b[3]) / 2 - 4, 0xFFB09A80, false);
            return;
        }
        for (int y = 0; y < ShipLook.FLAG_H; y++) {
            for (int x = 0; x < ShipLook.FLAG_W; x++) {
                int rgb = ShipLook.cellColour(flag[y * ShipLook.FLAG_W + x]);
                if (rgb >= 0) {
                    int px = b[0] + 1 + x * 2;
                    int py = b[1] + 1 + y * 2;
                    c.fill(px, py, px + 2, py + 2, 0xFF000000 | rgb);
                }
            }
        }
    }

    /** The page, between the log's tabs and its bottom buttons ({@code age}: seconds since the server sent it). */
    public static void draw(UiCanvas c, LogbookView.Layout l, Data d, LogbookView.State s, String hover, double time, double age) {
        if (d.in()) {
            crew(c, l, d, s, hover, time);
        } else {
            free(c, l, d, s, hover, time, age);
        }
    }

    static void free(UiCanvas c, LogbookView.Layout l, Data d, LogbookView.State s, String hover, double time, double age) {
        int[] list = l.list();
        int[] det = l.detail();
        int top = l.top();
        heading(c, "FOUND YOUR CREW", list[0], list[1], top - 3);
        if (d.ownSide().choice()) {
            field(c, field(l, d), s.typed, "Your crew's name", time);
            String problem = problem(s.typed);
            boolean ready = !CrewRules.cleanName(s.typed).isEmpty() && problem == null;
            button(c, found(l), "Found", "crew:found".equals(hover) && ready, ready);
            c.text(c.fit(problem != null ? problem : CrewRules.NAME_MIN + " to " + CrewRules.NAME_MAX + " letters, then Enter", list[1] - list[0]),
                list[0], top + 33, problem != null ? WARN : SOFT, false);
        } else {
            c.wrap("Choose your side first: a crew sails for the pirates or the Marines.", list[0], top + 14, list[1] - list[0], WARN, 10, 2);
        }
        heading(c, "INVITATIONS", list[0], list[1], top + 46);
        List<Invite> invites = standing(d, age);
        int n = Math.min(invites.size(), invitesFitting(l));
        if (n == 0) {
            c.wrap("None yet. A crew's captain or officers invite you from their log.", list[0], top + 66, list[1] - list[0], TEXT, 10, 3);
        }
        for (int i = 0; i < n; i++) {
            Invite inv = invites.get(i);
            int[] b = invite(l, i);
            c.fill(b[0], b[1], b[2], b[3], 0xFFF0E4C8);
            PirateUi.border(c, b[0], b[1], b[2], b[3], PirateUi.LOG_RED_LIGHT);
            int[] j = join(l, i);
            c.text(c.fit(inv.crewName(), j[0] - b[0] - 8), b[0] + 4, b[1] + 3, PirateUi.LOG_INK, false);
            int left = (int) Math.ceil(inv.left() / 20.0 - age);
            c.text(c.fit("from " + inv.from() + " - " + time(left), j[0] - b[0] - 8), b[0] + 4, b[1] + 12, SOFT, false);
            button(c, j, "Join", ("crew:join:" + inv.crew()).equals(hover), true);
            button(c, decline(l, i), "x", ("crew:decline:" + inv.crew()).equals(hover), true);
        }
        if (invites.size() > n) {
            c.text("+" + (invites.size() - n) + " more", list[0], l.bottom() - 9, SOFT, false);
        }
        heading(c, "A CREW", det[0], det[1], top - 3);
        int y = top + 14;
        Faction side = d.ownSide();
        if (side.choice()) {
            y = c.wrap("You sail for the " + (side == Faction.MARINE ? "Marines" : "pirates") + ": yours will be a "
                + CrewRules.kind(side) + ", and you its captain.", det[0], y, det[1] - det[0], PirateUi.LOG_INK, 10, 3) + 4;
        }
        for (String line : ABOUT) {
            c.fill(det[0] + 1, y + 3, det[0] + 4, y + 6, PirateUi.LOG_RED);
            y = c.wrap(line, det[0] + 8, y, det[1] - det[0] - 8, TEXT, 10, 3) + 3;
            if (y > l.bottom() - 10) {
                break;
            }
        }
    }

    static void crew(UiCanvas c, LogbookView.Layout l, Data d, LogbookView.State s, String hover, double time) {
        int[] list = l.list();
        int[] det = l.detail();
        int top = l.top();
        // the left: the crew and whom to invite
        List<Row> rows = rows(d);
        int first = Math.max(0, Math.min(s.scroll, maxScroll(l, rows)));
        int shown = fitting(l, rows, first);
        int y = top;
        for (int i = first; i < first + shown; i++) {
            Row row = rows.get(i);
            int x0 = list[0];
            int x1 = list[1] - 4;
            boolean picked = row.pickable() && row.pick().equals(s.crewPick);
            boolean over = row.pickable() && ("crew:pick:" + row.pick()).equals(hover);
            switch (row.kind()) {
                case 0 -> heading(c, "THE CREW  " + d.members().size() + "/" + CrewRules.MEMBERS_MAX, x0, x1, y - 2);
                case 2 -> heading(c, "INVITE A PLAYER", x0, x1, y - 2);
                case 4 -> c.text(c.fit(row.id().equals("full") ? "The crew is full." : "No one of your side is free to invite now.", x1 - x0),
                    x0 + 2, y + 2, SOFT, false);
                case 1 -> {
                    Member m = d.member(row.id());
                    if (picked || over) {
                        c.fill(x0, y, x1, y + ROW_H, picked ? PirateUi.LOG_RED_LIGHT : 0xFFEADBBB);
                    }
                    tag(c, m.role(), x0 + 1, y + 1);
                    String name = m.name() + (m.id().equals(d.me()) ? " (you)" : "");
                    c.text(c.fit(name, x1 - x0 - 26), x0 + 14, y + 2, PirateUi.LOG_INK, false);
                    c.fill(x1 - 8, y + 4, x1 - 3, y + 9, m.online() ? ONLINE : OFFLINE);
                }
                case 3 -> {
                    Candidate cand = d.candidate(row.id());
                    if (picked || over) {
                        c.fill(x0, y, x1, y + ROW_H, picked ? PirateUi.LOG_RED_LIGHT : 0xFFEADBBB);
                    }
                    String where = cand.invited() ? "invited" : cand.distance() < 0 ? "far" : cand.distance() + " m";
                    int ww = c.width(where);
                    c.text(c.fit(cand.name(), x1 - x0 - ww - 10), x0 + 3, y + 2, PirateUi.LOG_INK, false);
                    c.text(where, x1 - 2 - ww, y + 2, cand.invited() ? ONLINE : SOFT, false);
                }
                default -> {
                }
            }
            y += row.height();
        }
        if (first + shown < rows.size()) {
            c.fill(list[1] - 3, l.bottom() - 4, list[1] - 1, l.bottom() - 2, SOFT);
        }
        // the right: the crew's name, side and banner
        if (s.renaming && d.role() == CrewRules.Role.CAPTAIN) {
            field(c, field(l, d), s.typed, "The crew's new name", time);
            String problem = problem(s.typed);
            boolean ready = !CrewRules.cleanName(s.typed).isEmpty() && problem == null;
            button(c, saveBox(l, d), "Save", "crew:save".equals(hover) && ready, ready);
            button(c, cancelBox(l, d), "Cancel", "crew:cancel".equals(hover), true);
            if (problem != null) {
                c.text(c.fit(problem, det[1] - det[0]), det[0], top + 20, WARN, false);
            }
        } else {
            String name = d.name();
            float big = c.width(name) * 1.5F <= det[1] - det[0] ? 1.5F : 1.0F;
            c.bigText(c.fit(name, det[1] - det[0]), det[0], top + 2, PirateUi.LOG_INK, false, big);
            CrewRules.Role role = d.role();
            c.text(c.fit(cap(CrewRules.kind(d.crewSide())) + " - you are its " + role.title, det[1] - det[0]), det[0], top + 18, SOFT, false);
        }
        int[] b = banner(l);
        flag(c, b, d.banner());
        int tx = b[2] + 8;
        c.wrap(d.banner() == null ? (d.may(CrewRules.Act.BANNER, null) ? "Set the crew's banner from the hammer's Flag tab." : "No banner yet: the captain or an officer sets it.")
            : "Fly it from the hammer's Flag tab.", tx, b[1], det[1] - tx, TEXT, 10, d.may(CrewRules.Act.RENAME, null) ? 2 : 3);
        if (d.may(CrewRules.Act.RENAME, null) && !s.renaming) {
            button(c, rename(l), "Rename", "crew:rename".equals(hover), true);
        }
        int dy = detailTop(l);
        c.fill(det[0], dy - 5, det[1], dy - 4, PirateUi.LOG_RED_LIGHT);
        // the picked line
        List<String[]> actions = actions(d, s);
        Member m = s.crewPick.startsWith("m:") ? d.member(s.crewPick.substring(2)) : null;
        Candidate cand = s.crewPick.startsWith("c:") ? d.candidate(s.crewPick.substring(2)) : null;
        if (m != null) {
            tag(c, m.role(), det[0], dy);
            c.text(c.fit(m.name(), det[1] - det[0] - 14), det[0] + 14, dy + 1, PirateUi.LOG_INK, false);
            c.text(CrewRules.Role.byOrdinal(m.role()).title + " - " + (m.online() ? "on the server" : "away"), det[0], dy + 14,
                m.online() ? ONLINE : SOFT, false);
            if (m.id().equals(d.me())) {
                c.wrap(d.role() == CrewRules.Role.CAPTAIN ? "You lead this crew. Leaving hands it to your first officer."
                    : "You sail with this crew. Leave it with the button below.", det[0], dy + 36, det[1] - det[0], TEXT, 10, 3);
            } else if (actions.isEmpty()) {
                c.wrap("Only the captain, or an officer for a deckhand, can change their place.", det[0], dy + 36, det[1] - det[0], TEXT, 10, 3);
            }
        } else if (cand != null) {
            c.text(c.fit(cand.name(), det[1] - det[0]), det[0], dy + 1, PirateUi.LOG_INK, false);
            c.text(cand.invited() ? "Invited: waiting for their answer" : cand.distance() < 0 ? "In another world" : cand.distance() + " blocks away",
                det[0], dy + 14, cand.invited() ? ONLINE : SOFT, false);
        } else {
            c.wrap(d.may(CrewRules.Act.INVITE, null)
                    ? "Pick a crewmate to change their place, or a player under Invite to ask them aboard."
                    : "Your captain and officers run the crew. Crewmates never hurt one another or each other's ships.",
                det[0], dy, det[1] - det[0], TEXT, 10, 4);
        }
        for (int i = 0; i < actions.size(); i++) {
            String[] a = actions.get(i);
            int[] q = action(c, l, actions, i);
            boolean sure = armed(s, a[0]);
            c.fill(q[0], q[1], q[2], q[3], sure ? WARN : a[0].equals(hover) ? 0xFFB02A22 : PirateUi.LOG_RED);
            c.fill(q[0], q[1], q[2], q[1] + 1, 0x60FFFFFF);
            c.centered(sure ? "Sure?" : a[1], (q[0] + q[2]) / 2, q[1] + 4, 0xFFFFFFFF, false);
        }
    }

    static String cap(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** The hint along the bottom. */
    public static String hint(Data d, LogbookView.State s) {
        if (!d.in()) {
            return d.ownSide().choice() ? "Type a name to found your crew." : "";
        }
        if (s.renaming) {
            return "Enter saves it; Escape keeps the old name.";
        }
        return d.may(CrewRules.Act.INVITE, null) ? "Pick a line on the left." : "The crew sails together.";
    }

    // ---------------------------------------------------------------------------------------------------------------- samples

    /** A sample page: {@code who} 0 the captain, 1 an officer, 2 a deckhand; or out of a crew with two invitations. */
    public static Data sample(int who, boolean in) {
        if (!in) {
            return new Data("me", "", "", 0, Faction.PIRATE.ordinal(), -1, List.of(), List.of(
                new Invite("c1", "Red Tide Pirates", "Morgan", 1800),
                new Invite("c2", "The Gilded Gulls", "Sable", 400)), List.of(), null);
        }
        List<Member> members = new ArrayList<>();
        members.add(new Member(who == 0 ? "me" : "cap", who == 0 ? "HexB1t" : "Morgan", 0, true));
        members.add(new Member(who == 1 ? "me" : "o1", who == 1 ? "HexB1t" : "Sable", 1, true));
        members.add(new Member("o2", "Ivory Jack", 1, false));
        members.add(new Member(who == 2 ? "me" : "h1", who == 2 ? "HexB1t" : "Pike", 2, true));
        members.add(new Member("h2", "Marlowe", 2, false));
        members.add(new Member("h3", "Nell Brine", 2, true));
        List<Candidate> candidates = who == 2 ? List.of() : List.of(new Candidate("p1", "Salt Wren", 12, false),
            new Candidate("p2", "Ostrander", 140, true), new Candidate("p3", "Kit Galley", -1, false));
        byte[] banner = ShipLook.blankFlag();
        for (int y = 0; y < ShipLook.FLAG_H; y++) {
            for (int x = 0; x < ShipLook.FLAG_W; x++) {
                double dx = (x - 15.5) / 5.5;
                double dy = (y - 6.5) / 4.5;
                boolean skull = dx * dx + dy * dy < 1.0 && !(y == 6 && (x == 13 || x == 18)) && !(y == 9 && x >= 14 && x <= 17 && x % 2 == 0);
                boolean bones = Math.abs((x - 16) - (y - 8) * 2) <= 1 && y >= 11 || Math.abs((x - 16) + (y - 8) * 2) <= 1 && y >= 11;
                banner[y * ShipLook.FLAG_W + x] = (byte) (skull || bones ? 1 : 4); // white on black
            }
        }
        return new Data("me", "crew1", "Red Tide Pirates", Faction.PIRATE.ordinal(), Faction.PIRATE.ordinal(), who, members, List.of(),
            candidates, banner);
    }
}
