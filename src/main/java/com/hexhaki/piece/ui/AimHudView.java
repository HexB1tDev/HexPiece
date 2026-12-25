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

import com.hexhaki.piece.aim.Lesson;
import com.hexhaki.piece.aim.Marksman;

/**
 * A shooting lesson on the teacher's screen (client/gun/AimFx): over their own bars what there is to do, which part of the stance they look at
 * beside the sight, the five shots and the breath, and at the end of it the points and what was learned.
 */
public final class AimHudView {
    public static final class State {
        public String name = "";
        public Lesson.Phase phase = Lesson.Phase.STANCE;
        /** What is still wrong with how they stand (aim/Lesson.Fault's bits), and the part under the sight (null: none). */
        public int faults;
        public Lesson.Fault under;
        /** What each shot so far counted. */
        public int[] scores = new int[0];
        /** The breath: how full of air, how much of one held is left (1 to 0), whether it is held now, whether they are out of it. */
        public double lungs;
        public double left = 1.0;
        public boolean holds;
        public boolean spent;
        public int points;
        public int skill;
        public int after;
        public String hold = "Shift";
        public String fire = "LMB";
        /** Seconds since this part of it began; 0..1 in and out with all of it. */
        public double time;
        public double shown = 1.0;
        /** How high the player's own bars stand (GUI pixels from the bottom). */
        public int bars = 50;
    }

    static final int WIDE = 216;
    static final int TALL = 34;
    static final int BOX = 17;
    /** The strip's half and its height over the bars, for the chat (ui/ChatPlace). */
    public static final int HALF = WIDE / 2 + 2;
    public static final int HIGH = TALL + 14;
    static final int AIR = 0xFF7FC8E8;

    private AimHudView() {
    }

    /** What a part of the stance is called. */
    public static String part(Lesson.Fault fault) {
        return switch (fault) {
            case FEET -> "Feet";
            case HIPS -> "Hips";
            case ARMS -> "Arms";
            case HEAD -> "Eyes";
        };
    }

    private static int fade(int colour, float k) {
        return Math.round((colour >>> 24) * k) << 24 | colour & 0xFFFFFF;
    }

    private static int ink(int colour, float k) {
        return Math.max(8, Math.round(255 * k)) << 24 | colour & 0xFFFFFF;
    }

    public static void draw(UiCanvas c, int width, int height, State s) {
        float in = (float) Math.max(0.0, Math.min(1.0, s.shown));
        if (in < 0.04F) {
            return;
        }
        int x0 = (width - WIDE) / 2;
        int y1 = height - s.bars - 4;
        int y0 = y1 - TALL + Math.round((1.0F - in) * 5.0F);
        DeckUi.round(c, x0 + 1, y0 + 2, x0 + WIDE + 1, y1 + 2, 3, fade(0x50000000, in));
        DeckUi.round(c, x0, y0, x0 + WIDE, y1, 3, fade(0xE6131B27, in), fade(0xE60C121A, in));
        DeckUi.outline(c, x0, y0, x0 + WIDE, y1, 3, fade(DeckUi.PANEL_EDGE, in));
        c.fill(x0 + 18, y0, x0 + WIDE - 18, y0 + 1, fade(DeckUi.BRASS, in));
        int tag = c.width(s.name) + 10;
        DeckUi.round(c, x0 + 8, y0 - 8, x0 + 8 + tag, y0 + 4, 2, fade(0xFF0C1219, in));
        DeckUi.outline(c, x0 + 8, y0 - 8, x0 + 8 + tag, y0 + 4, 2, fade(DeckUi.BRASS_DARK, in));
        c.text(s.name, x0 + 13, y0 - 6, ink(DeckUi.TEXT, in), false);
        switch (s.phase) {
            case STANCE -> stance(c, width, height, x0, y0, s, in);
            case DONE -> done(c, x0, y0, s, in);
            default -> shots(c, x0, y0, s, in);
        }
    }

    private static void stance(UiCanvas c, int width, int height, int x0, int y0, State s, float in) {
        int left = Integer.bitCount(s.faults);
        c.text("What is wrong with how they stand?", x0 + 9, y0 + 8, ink(DeckUi.TEXT, in), false);
        c.text("Look at it, then " + s.fire + ".", x0 + 9, y0 + 19, ink(DeckUi.TEXT, in), false);
        String more = left == 1 ? "1 left" : left + " left";
        c.text(more, x0 + WIDE - 9 - c.width(more), y0 + 19, ink(DeckUi.BRASS_LIGHT, in), false);
        if (s.under != null) {
            // beside the sight: the part looked at
            String part = part(s.under);
            int x = width / 2 + 11;
            int y = height / 2 - 6;
            int wide = c.width(part) + 10;
            DeckUi.round(c, x, y, x + wide, y + 13, 2, fade(0xD0131B27, in));
            c.fill(x, y + 2, x + 1, y + 11, fade(DeckUi.BRASS, in));
            c.text(part, x + 6, y + 3, ink(DeckUi.TEXT, in), false);
        }
    }

    private static int ring(int score) {
        return score == Lesson.RINGS ? DeckUi.BRASS_LIGHT : score >= 7 ? DeckUi.GREEN : score > 0 ? DeckUi.TEXT : DeckUi.RED;
    }

    private static void shots(UiCanvas c, int x0, int y0, State s, float in) {
        int x = x0 + 9;
        for (int i = 0; i < Lesson.SHOTS; i++) {
            boolean fired = i < s.scores.length;
            boolean now = i == s.scores.length && s.phase == Lesson.Phase.AIM;
            float pop = fired && i == s.scores.length - 1 && s.phase == Lesson.Phase.LOADS ? (float) Math.max(0.0, 1.0 - s.time / 0.35) : 0.0F;
            int y = y0 + 9 - Math.round(3.0F * pop);
            DeckUi.round(c, x, y, x + BOX, y + BOX, 2, fade(fired ? DeckUi.CARD_ON : DeckUi.WELL, in));
            DeckUi.outline(c, x, y, x + BOX, y + BOX, 2, fade(now ? DeckUi.BRASS : DeckUi.CARD_EDGE, in));
            if (fired) {
                String n = s.scores[i] == 0 ? "-" : String.valueOf(s.scores[i]);
                c.text(n, x + (BOX - c.width(n) + 1) / 2, y + 5, ink(ring(s.scores[i]), in), false);
            }
            x += BOX + 3;
        }
        // the breath: it fills and empties as they breathe; held, what is left of it
        int bx = x0 + 9 + Lesson.SHOTS * (BOX + 3) + 6;
        int end = x0 + WIDE - 9;
        boolean aims = s.phase == Lesson.Phase.AIM;
        String word = !aims ? "Loading" : s.spent ? "Out of breath" : s.holds ? "Holding" : s.lungs < 0.14 ? "Now, hold it" : "Breathing";
        c.text(word, bx, y0 + 7, ink(!aims ? DeckUi.DIM : s.spent ? DeckUi.RED : !s.holds && s.lungs < 0.14 ? DeckUi.BRASS_LIGHT : DeckUi.TEXT, in), false);
        double full = !aims ? Math.min(1.0, s.time / 2.3) : s.spent ? 0.0 : s.holds ? Math.max(0.0, s.left) : s.lungs;
        int by = y0 + 18;
        DeckUi.round(c, bx, by, end, by + 4, 1, fade(DeckUi.WELL, in));
        int to = bx + (int) Math.round((end - bx) * full);
        if (to > bx) {
            c.fill(bx, by, to, by + 4, fade(!aims ? DeckUi.FAINT : s.holds && s.left < 0.3 ? DeckUi.RED : s.holds ? DeckUi.BRASS : AIR, in));
        }
        String keys = s.hold + " hold   " + s.fire + " fire";
        c.push();
        c.translate(bx, y0 + 25);
        c.scale(0.75F);
        c.text(keys, 0, 0, ink(DeckUi.DIM, in), false);
        c.pop();
    }

    private static void done(UiCanvas c, int x0, int y0, State s, float in) {
        double t = Math.max(0.0, Math.min(1.0, (s.time - 0.25) / 1.1));
        double ease = t * t * (3.0 - 2.0 * t);
        String points = String.valueOf((int) Math.round(s.points * Math.min(1.0, s.time / 0.6)));
        c.bigText(points, x0 + 10, y0 + 9, ink(DeckUi.BRASS_LIGHT, in), false, 2.0F);
        c.text("of " + Lesson.SHOTS * Lesson.RINGS, x0 + 14 + c.width(points) * 2, y0 + 16, ink(DeckUi.DIM, in), false);
        int bx = x0 + 84;
        int end = x0 + WIDE - 9;
        double at = s.skill + (s.after - s.skill) * ease;
        boolean up = Marksman.rank(s.after) > Marksman.rank(s.skill) && t >= 1.0;
        c.text(Marksman.name(t >= 1.0 ? s.after : s.skill), bx, y0 + 8, ink(up ? DeckUi.BRASS_LIGHT : DeckUi.TEXT, in), false);
        String more = "+" + (s.after - s.skill);
        c.text(more, end - c.width(more), y0 + 8, ink(s.after > s.skill ? DeckUi.GREEN : DeckUi.DIM, in * (float) t), false);
        int by = y0 + 21;
        DeckUi.round(c, bx, by, end, by + 5, 1, fade(DeckUi.WELL, in));
        int was = bx + (int) Math.round((end - bx) * s.skill / (double) Marksman.BEST);
        int is = bx + (int) Math.round((end - bx) * at / Marksman.BEST);
        if (was > bx) {
            c.fill(bx, by, was, by + 5, fade(DeckUi.BRASS_DARK, in));
        }
        if (is > was) {
            c.fill(was, by, is, by + 5, fade(DeckUi.BRASS_LIGHT, in));
        }
    }
}
