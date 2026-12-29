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
package com.hexhaki.piece.island;

import com.hexhaki.piece.chat.Glyph;
import java.util.ArrayList;
import java.util.List;

/** The marks a player leaves on their chart (pure): what one is, its signs, what it may be called, and how a world keeps them. */
public final class Marks {
    /** The most of them on one player's chart, and the longest name of one. */
    public static final int MOST = 64;
    public static final int NAME = 24;
    /** The farthest out of the world one lies. */
    public static final int EDGE = 30_000_000;

    /** What a press on the chart asks of the server: a mark made, changed or rubbed out; something led to (its {@link Mark#name} the target). */
    public static final int ADD = 0;
    public static final int SET = 1;
    public static final int REMOVE = 2;
    public static final int FOLLOW = 3;

    /** A mark's sign: its symbol and the colour of its pin. */
    public enum Sign {
        FLAG(Glyph.FLAG, 0xFFE8655C), TREASURE(Glyph.CHEST, 0xFFE3A94B), DANGER(Glyph.SKULL, 0xFFB9C2CC), HOME(Glyph.HOUSE, 0xFFD98A5B), LOVE(Glyph.HEART_RED, 0xFFF0718C),
        HARBOUR(Glyph.ANCHOR, 0xFF6FB1F0), STAR(Glyph.STAR, 0xFFFFD25A), FIGHT(Glyph.SWORDS, 0xFFA9B7C9), SEALED(Glyph.LOCK, 0xFFC08CEB), LOOK(Glyph.EYE, 0xFF77D6A6);

        public final Glyph glyph;
        public final int colour;

        Sign(Glyph glyph, int colour) {
            this.glyph = glyph;
            this.colour = colour;
        }

        public static Sign of(int i) {
            return i >= 0 && i < values().length ? values()[i] : FLAG;
        }
    }

    /** One: its number on its player's chart, where, its sign ({@link Sign}'s place) and its name ("" none). */
    public record Mark(int id, int x, int z, int sign, String name) {
        public Mark named(String to) {
            return new Mark(this.id, this.x, this.z, this.sign, clean(to));
        }

        public Mark signed(int to) {
            return new Mark(this.id, this.x, this.z, to, this.name);
        }

        /** What it is called on the screen. */
        public String title() {
            return this.name.isEmpty() ? "Marked spot" : this.name;
        }
    }

    private Marks() {
    }

    /** A new one at (x, z) for a chart that has {@code marks}; null if it holds no more. */
    public static Mark next(List<Mark> marks, double x, double z) {
        int id = 1;
        for (Mark m : marks) {
            id = Math.max(id, m.id() + 1);
        }
        return marks.size() >= MOST ? null : new Mark(id, edge(x), edge(z), 0, "");
    }

    private static int edge(double at) {
        return (int) Math.max(-EDGE, Math.min(EDGE, Math.floor(at)));
    }

    public static boolean typable(char ch) {
        return ch != '\u00a7' && !Glyph.is(ch) && !Character.isISOControl(ch) && Character.getType(ch) != Character.FORMAT && !Character.isSurrogate(ch);
    }

    /** A name as a chart keeps it: only what can be typed, no space at either end or beside another, {@link #NAME} long at most. */
    public static String clean(String raw) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; raw != null && i < raw.length() && out.length() < NAME; i++) {
            char ch = raw.charAt(i);
            if (!typable(ch) || ch == ' ' && (out.length() == 0 || out.charAt(out.length() - 1) == ' ')) {
                continue;
            }
            out.append(ch);
        }
        return out.toString().trim();
    }

    /** {@code marks} after a player's press ({@link #ADD}, {@link #SET}, {@link #REMOVE}) on {@code m}, whatever a changed client sends. */
    public static List<Mark> after(List<Mark> marks, int op, Mark m) {
        List<Mark> out = new ArrayList<>(marks);
        Mark fit = new Mark(m.id(), edge(m.x()), edge(m.z()), Sign.of(m.sign()).ordinal(), clean(m.name()));
        int at = -1;
        for (int i = 0; i < out.size(); i++) {
            at = out.get(i).id() == m.id() ? i : at;
        }
        if (op == ADD && at < 0 && m.id() > 0 && out.size() < MOST) {
            out.add(fit);
        } else if (op == SET && at >= 0) {
            // it is renamed or signed anew where it stands
            out.set(at, new Mark(fit.id(), out.get(at).x(), out.get(at).z(), fit.sign(), fit.name()));
        } else if (op == REMOVE && at >= 0) {
            out.remove(at);
        }
        return out;
    }

    /** As a world keeps them. */
    public static String text(List<Mark> marks) {
        StringBuilder out = new StringBuilder();
        for (Mark m : marks) {
            out.append(m.id()).append(' ').append(m.x()).append(' ').append(m.z()).append(' ').append(m.sign()).append(' ').append(m.name()).append('\n');
        }
        return out.toString();
    }

    public static List<Mark> read(String text) {
        List<Mark> out = new ArrayList<>();
        for (String line : text.split("\n")) {
            String[] of = line.split(" ", 5);
            try {
                if (of.length == 5 && out.size() < MOST) {
                    out.add(new Mark(Integer.parseInt(of[0]), Integer.parseInt(of[1]), Integer.parseInt(of[2]), Integer.parseInt(of[3]), clean(of[4])));
                }
            } catch (NumberFormatException spoilt) {
                // a line that is no mark: left out
            }
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------- what is led to
    /** The target of a mark, a find on an island (its key) and an island, as text. */
    public static String mark(int id) {
        return "m" + id;
    }

    public static String find(long island, String key) {
        return "f" + island + ":" + key;
    }

    public static String island(long id) {
        return "i" + id;
    }

    /** A town's quest board, by where it stands. */
    public static String board(int x, int z) {
        return "b" + x + ":" + z;
    }

    /** Whether {@code target} is one of those ("" nothing). */
    public static boolean target(String target) {
        return target.isEmpty() || target.matches("m\\d{1,9}|i-?\\d{1,19}|f-?\\d{1,19}:[a-z_]{1,24}|b-?\\d{1,8}:-?\\d{1,8}");
    }
}
