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

import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.dance.DanceGame;
import com.hexhaki.piece.dance.DanceMove;
import com.hexhaki.piece.dance.DanceSong;

/**
 * What the screen shows during a slow dance, in place of every other bar (pure, on any {@link UiCanvas}): a ribbon along the foot of the
 * screen on which the song's moves come in from the right, each with its key, to a ring where they are to be danced; the bars of the music
 * run with them. A held move draws its length behind it, with a golden end where it is let go. The five hearts over it fill as the dance
 * goes; at the end a card says how it was.
 */
public final class DanceHudView {
    /** How far a move comes along the ribbon in a tick (pixels). */
    static final double SPEED = 1.5;
    static final int HALF = 158;
    /** Where the ring is, from the ribbon's middle. */
    static final int RING = -104;
    static final int PATCH = 22;
    /** What it takes of the screen: to either side of the middle, and from the bottom up, three lines of theirs included. */
    public static final int WIDE = HALF + 7;
    public static final int HIGH = 124;
    /** The card stays so long (ticks). */
    public static final int CARD = 130;
    public static final int POP = 26;

    static final int INK = 0xFF1B1233;
    static final int NIGHT = 0xD0231A44;
    static final int SILK = 0xFFB9A7E8;
    static final int GOLD = 0xFFFFD166;
    static final int CREAM = 0xFFFFF4E4;
    private static final int[] COLOURS = {CREAM, 0xFF7FC4E8, 0xFFB28BEA, 0xFFE8627F, 0xFFF59AB5, 0xFFF2B24C, 0xFFB0A0A0, 0xFFE8627F};

    /** What there is to show. */
    public static final class State {
        public String name = "";
        public String[] keys = {"Z", "X", "C", "V", "B", "N", "M"};
        public DanceSong song = DanceSong.HARBOUR;
        /** Ticks into the song. */
        public double tick;
        public int next;
        public DanceMove move = DanceMove.NONE;
        public double age;
        public int end;
        public boolean holding;
        public int row;
        /** 0..1 of the five hearts. */
        public double grace;
        public String said = "";
        public double saidFor = -1.0;
        public String pop = "";
        public int popInk = GOLD;
        public double popFor = -1.0;
        /** Holding the key that stops (0..1). */
        public double leaving;
        public double time;
        /** 0..1: in and out with the dance. */
        public double shown = 1.0;
        /** The dance is over: how it went (0..1), the longest run, ticks since; negative: it is not over. */
        public double cardFor = -1.0;
        public double result;
        public int best;
    }

    private DanceHudView() {
    }

    /** What is said of {@code what} over the ring ("": nothing). */
    public static String pop(DanceGame.Event what) {
        return switch (what) {
            case PERFECT -> "Perfect!";
            case GOOD -> "Good";
            case MISSED -> "Oops!";
            case FAVOURITE -> "They love it!";
            case LANDED -> "Beautiful!";
            case DROPPED -> "Too soon";
            default -> "";
        };
    }

    public static int popInk(DanceGame.Event what) {
        return switch (what) {
            case PERFECT, LANDED -> GOLD;
            case FAVOURITE -> 0xFFFF9DB6;
            case GOOD -> CREAM;
            default -> 0xFFB6A9C8;
        };
    }

    /** What the card calls a dance that went {@code grace} (0..1) well. */
    public static String verdict(double grace) {
        return grace >= DanceGame.GRAND ? "A dance to remember" : grace >= DanceGame.LOVELY ? "A lovely dance" : "Two left feet, one happy heart";
    }

    public static void draw(UiCanvas c, int width, int height, State s) {
        if (s.cardFor >= 0.0) {
            card(c, width, height, s);
            return;
        }
        double k = CosyScene.smooth(s.shown);
        if (k <= 0.01) {
            return;
        }
        int half = Math.min(HALF, width / 2 - 8);
        int cx = width / 2;
        int y = height - 40 + (int) Math.round((1.0 - k) * 60.0);
        c.gradient(0, y - 60, width, height, 0x00120A24, 0xB0120A24);
        // nothing more to press once the last dip begins: only the two of them, and the hearts
        double last = CosyScene.smooth((s.tick - s.song.finale() - 6.0) / 16.0);
        if (last < 1.0) {
            int low = y + (int) Math.round(60.0 * last);
            ribbon(c, cx, low, half, s);
            cues(c, cx, low, half, s);
            ring(c, cx + RING, low, s);
        }
        CosyHudView.hearts(c, cx, y - 38, s.grace, s.time);
        if (s.row >= 3) {
            CosyHudView.small(c, s.row + " in a row", cx + 66, y - 34, SILK, 0.8F);
        }
        pop(c, cx + RING, y - 32, s);
        CosyHudView.said(c, width, y - 48, s.name, s.said, s.saidFor);
        if (last > 0.0) {
            return;
        }
        CosyHudView.small(c, s.keys[5] + "  Whisper", cx - 40, y + 29, 0xFFC9BBEA, 0.8F);
        CosyHudView.small(c, "Hold " + s.keys[6] + "  Stop", cx + 40, y + 29, s.leaving > 0.0 ? GOLD : 0xFFC9BBEA, 0.8F);
        if (s.leaving > 0.0) {
            c.fill(cx + 16, y + 37, cx + 16 + (int) Math.round(48 * s.leaving), y + 38, GOLD);
        }
        title(c, width, height, s);
    }

    /** The band the moves come along, the music's bars on it. */
    private static void ribbon(UiCanvas c, int cx, int y, int half, State s) {
        c.batch(() -> {
            c.fill(cx - half, y - 13, cx + half, y + 13, NIGHT);
            c.fill(cx - half, y - 14, cx + half, y - 13, SILK);
            c.fill(cx - half, y + 13, cx + half, y + 14, SILK);
            // a swallow's tail at either end
            for (int i = 0; i < 7; i++) {
                c.fill(cx - half - 7 + i, y - 13 + i * 2, cx - half, y - 11 + i * 2, 0xD0382B66);
                c.fill(cx - half - 7 + i, y + 11 - i * 2, cx - half, y + 13 - i * 2, 0xD0382B66);
                c.fill(cx + half, y - 13 + i * 2, cx + half + 7 - i, y - 11 + i * 2, 0xD0382B66);
                c.fill(cx + half, y + 11 - i * 2, cx + half + 7 - i, y + 13 - i * 2, 0xD0382B66);
            }
            int beat = s.song.beat;
            for (int b = (int) Math.floor((s.tick - 40) / beat); b <= (s.tick + half * 2 / SPEED) / beat; b++) {
                int x = (int) Math.round(cx + RING + (b * beat - s.tick) * SPEED);
                if (b >= 0 && b <= s.song.beats() && x > cx - half + 1 && x < cx + half - 1) {
                    boolean bar = b % 3 == 0;
                    c.fill(x, y - (bar ? 12 : 4), x + 1, y + (bar ? 12 : 4), bar ? 0x70B9A7E8 : 0x48B9A7E8);
                }
            }
        });
    }

    private static void cues(UiCanvas c, int cx, int y, int half, State s) {
        int left = cx + RING;
        // the held one, its end coming to the ring
        if (s.holding && s.move.held) {
            tail(c, left, left + (int) Math.round((s.end - s.age) * SPEED), y, cx + half, COLOURS[s.move.ordinal()]);
        }
        for (int i = s.song.cues.size() - 1; i >= s.next; i--) {
            DanceSong.Cue cue = s.song.cues.get(i);
            double x = left + (cue.beat() * s.song.beat - s.tick) * SPEED;
            if (x > cx + half - PATCH / 2.0) {
                continue;
            }
            DanceMove move = cue.move();
            int ink = move == null ? GOLD : COLOURS[move.ordinal()];
            if (move != null && move.held) {
                tail(c, (int) Math.round(x), (int) Math.round(x + move.until(s.song.beat) * SPEED), y, cx + half, ink);
            }
            double in = CosyScene.smooth((cx + half - PATCH / 2.0 - x) / 14.0);
            patch(c, (float) x, y, ink, move == null ? "?" : s.keys[move.key()], move == null ? "Your lead" : move.title, in, move == null, i == s.next, s);
        }
    }

    private static void tail(UiCanvas c, int from, int to, int y, int most, int ink) {
        int end = Math.min(to, most - 2);
        if (end <= from) {
            return;
        }
        c.fill(from, y - 5, end, y + 5, INK);
        c.fill(from, y - 4, end, y + 4, ink & 0xFFFFFF | 0xB0000000);
        c.fill(from, y - 4, end, y - 2, 0x40FFFFFF);
        if (to == end) {
            c.polygon(new float[] {to - 6, to, to + 6, to}, new float[] {y, y - 8, y, y + 8}, INK);
            c.polygon(new float[] {to - 4, to, to + 4, to}, new float[] {y, y - 6, y, y + 6}, GOLD);
        }
    }

    private static void patch(UiCanvas c, float x, int y, int ink, String key, String text, double in, boolean lead, boolean next, State s) {
        c.push();
        c.translate(x, y);
        c.scale((float) (in * (next ? 1.0 + 0.04 * Math.sin(s.time * 0.3) : 0.94)));
        PirateUi.circle(c, 0.0F, 1.0F, PATCH / 2.0F + 1.0F, 0x80100820);
        PirateUi.circle(c, 0.0F, 0.0F, PATCH / 2.0F, INK);
        PirateUi.circle(c, 0.0F, 0.0F, PATCH / 2.0F - 1.0F, lead ? CREAM : ink);
        PirateUi.circle(c, 0.0F, 0.0F, PATCH / 2.0F - 3.0F, lead ? GOLD : 0xFFFFF4E4);
        c.bigCentered(key, 0, -5, INK, false, 1.2F);
        c.pop();
        if (in > 0.6) {
            CosyHudView.small(c, text, Math.round(x), y + 17, next ? CREAM : 0xFFC9BBEA, 0.8F);
        }
    }

    /** Where a move is danced: it beats with the music. */
    private static void ring(UiCanvas c, int x, int y, State s) {
        double beat = s.tick / s.song.beat;
        double pulse = Math.exp(-(beat - Math.floor(beat)) * 4.0) * (Math.floorMod((long) Math.floor(beat), 3) == 0 ? 1.6 : 0.8);
        CosyHudView.arc(c, x, y, 14.0 + pulse, 0.0, 1.0, 3.4F, INK);
        CosyHudView.arc(c, x, y, 14.0 + pulse, 0.0, 1.0, 1.8F, s.holding ? 0xFFFFFFFF : GOLD);
        if (s.holding && s.move.held) {
            PirateUi.circle(c, x, y, 9.0F, COLOURS[s.move.ordinal()]);
            c.bigCentered(s.keys[s.move.key()], x, y - 5, INK, false, 1.2F);
        }
        if (s.popFor >= 0.0 && s.popFor < 12.0) {
            double k = s.popFor / 12.0;
            CosyHudView.arc(c, x, y, 15.0 + 12.0 * CosyScene.smooth(k), 0.0, 1.0, 1.4F, (int) (220 * (1.0 - k)) << 24 | s.popInk & 0xFFFFFF);
        }
    }

    private static void pop(UiCanvas c, int x, int y, State s) {
        if (s.popFor < 0.0 || s.popFor >= POP) {
            return;
        }
        double k = s.popFor / POP;
        int alpha = (int) (255 * (1.0 - CosyScene.smooth((k - 0.55) / 0.45)));
        if (alpha > 8) {
            c.bigCentered(s.pop, x, (int) (y + 2 - 8 * CosyScene.smooth(k * 2.0)), alpha << 24 | s.popInk & 0xFFFFFF, true, 1.0F);
        }
    }

    /** The song's name, as it begins. */
    private static void title(UiCanvas c, int width, int height, State s) {
        double k = CosyScene.smooth((s.time - 14.0) / 14.0) * (1.0 - CosyScene.smooth((s.time - 74.0) / 18.0));
        int alpha = (int) (255 * k);
        if (alpha < 10) {
            return;
        }
        int y = height / 9;
        c.bigCentered(s.song.title, width / 2, y, alpha << 24 | 0xFFF4E4, true, 2.0F);
        CosyHudView.small(c, "a slow dance with " + s.name, width / 2, y + 22, alpha << 24 | SILK & 0xFFFFFF, 1.0F);
        int w = (int) (70 * k);
        c.fill(width / 2 - w, y - 6, width / 2 + w, y - 5, alpha << 24 | GOLD & 0xFFFFFF);
    }

    /** How it was. */
    private static void card(UiCanvas c, int width, int height, State s) {
        if (s.cardFor > CARD) {
            return;
        }
        double k = CosyScene.smooth(s.cardFor / 10.0) * CosyScene.smooth((CARD - s.cardFor) / 14.0);
        if (k < 0.02) {
            return;
        }
        String verdict = verdict(s.result);
        int half = Math.max(96, (int) (c.width(verdict) * 1.3F / 2.0F) + 16);
        c.push();
        c.translate(width / 2.0F, height * 0.32F + (float) ((1.0 - k) * -24.0));
        c.scale((float) (0.8 + 0.2 * k));
        int a = (int) (255 * k);
        c.fill(-half - 2, -34, half + 2, 38, a << 24 | INK & 0xFFFFFF);
        c.fill(-half - 1, -33, half + 1, 37, a << 24 | SILK & 0xFFFFFF);
        c.fill(-half, -32, half, 36, (int) (0xF4 * k) << 24 | 0x231A44);
        if (a > 40) {
            c.bigCentered(verdict, 0, -25, a << 24 | (s.result >= DanceGame.GRAND ? GOLD & 0xFFFFFF : 0xFFF4E4), true, 1.3F);
            CosyHudView.small(c, s.song.title, 0, -10, a << 24 | SILK & 0xFFFFFF, 0.9F);
            double filled = s.result * CosyScene.smooth((s.cardFor - 8.0) / 26.0);
            CosyHudView.hearts(c, 0, 1, filled, s.time);
            CosyHudView.small(c, "Longest run: " + s.best, 0, 21, a << 24 | 0xE4D8FF, 0.9F);
        }
        c.pop();
        CosyHudView.said(c, width, (int) (height * 0.32F) + 74, s.name, s.said, s.saidFor);
    }
}
