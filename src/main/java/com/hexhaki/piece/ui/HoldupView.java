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

import com.hexhaki.piece.mind.Holdup.Word;
import java.util.ArrayList;
import java.util.List;

/**
 * Somebody held up (server/HoldupServer): what they say in a strip of dark glass over the player's own bars, and what can be said to them
 * beside the sight, each with its key, while the gun is on them. Nothing of it lies over the sight or the bars.
 */
public final class HoldupView {
    /** What there is to show. */
    public static final class State {
        public String name = "";
        public String said = "";
        public List<Word> words = List.of();
        public String[] keys = {"Z", "X", "C", "V", "B"};
        /** Seconds since this was said; since the first of it; since a word was picked (-1: none), and which. */
        public double time;
        public double all;
        public double picked = -1.0;
        public Word pick;
        /** 0..1: in and out with it. */
        public double shown = 1.0;
        /** How high the player's own bars stand (GUI pixels from the bottom). */
        public int bars = 50;
    }

    static final int WIDE = 252;
    static final int HALF_WIDE = WIDE / 2;
    static final int LINE = 10;
    static final int ROW = 13;
    static final int ASIDE = 44;
    static final int COLUMN = 104;
    static final double PER_SECOND = 48.0;
    /** The strip's half and its height over the bars, for the chat (ui/ChatPlace). */
    public static final int HALF = HALF_WIDE + 2;
    public static final int HIGH = 36;

    private HoldupView() {
    }

    /** What is written beside a word's key. */
    public static String text(Word word) {
        return switch (word) {
            case VALUABLES -> "Your valuables";
            case MORE -> "That's not all";
            case KNEEL -> "On your knees";
            case RICH -> "Who has money?";
            case GO -> "Get out of here";
            case JOKE -> "Just kidding";
        };
    }

    public static void draw(UiCanvas c, int width, int height, State s) {
        float in = (float) Math.max(0.0, Math.min(1.0, s.shown));
        if (in < 0.04F || s.said.isEmpty()) {
            return;
        }
        int top = strip(c, width, height, s, in);
        words(c, width, height, top, s, in);
    }

    private static int fade(int colour, float k) {
        return Math.round((colour >>> 24) * k) << 24 | colour & 0xFFFFFF;
    }

    /** The strip with what they say; where it begins, its tag with it. */
    private static int strip(UiCanvas c, int width, int height, State s, float in) {
        int wide = Math.min(WIDE, width - 12);
        List<String> lines = lines(c, s.said, wide - 16);
        int high = 9 + LINE * Math.max(1, lines.size());
        int x0 = (width - wide) / 2;
        int y1 = height - s.bars - 4;
        int y0 = y1 - high + Math.round((1.0F - in) * 5.0F);
        DeckUi.round(c, x0 + 1, y0 + 2, x0 + wide + 1, y1 + 2, 3, fade(0x50000000, in));
        DeckUi.round(c, x0, y0, x0 + wide, y1, 3, fade(0xE6131B27, in), fade(0xE60C121A, in));
        DeckUi.outline(c, x0, y0, x0 + wide, y1, 3, fade(DeckUi.PANEL_EDGE, in));
        c.fill(x0 + 18, y0, x0 + wide - 18, y0 + 1, fade(DeckUi.RED, in));
        // the name on a tag over the strip's edge
        int tag = c.width(s.name) + 10;
        DeckUi.round(c, x0 + 8, y0 - 8, x0 + 8 + tag, y0 + 4, 2, fade(0xFF0C1219, in));
        DeckUi.outline(c, x0 + 8, y0 - 8, x0 + 8 + tag, y0 + 4, 2, fade(DeckUi.RED, in));
        int alpha = Math.max(8, Math.round(255 * in));
        c.text(s.name, x0 + 13, y0 - 6, alpha << 24 | DeckUi.TEXT & 0xFFFFFF, false);
        int left = (int) (s.time * PER_SECOND);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String shown = line.substring(0, Math.max(0, Math.min(line.length(), left)));
            left -= line.length();
            // a voice that shakes: the words tremble a little as they come
            int shake = s.time < 0.9 && !shown.isEmpty() ? (int) Math.round(Math.sin(s.all * 61.0 + i) * 0.6) : 0;
            c.text(shown, x0 + 8 + shake, y0 + 6 + i * LINE, alpha << 24 | 0xF3EBDC, true);
        }
        return y1 - high - 8;
    }

    /** {@code text} in at most three lines no wider than {@code room}. */
    static List<String> lines(UiCanvas c, String text, int room) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && c.width(line + " " + word) > room && out.size() < 2) {
                out.add(line.toString());
                line.setLength(0);
            }
            line.append(line.length() == 0 ? "" : " ").append(word);
        }
        out.add(line.toString());
        return out;
    }

    private static void words(UiCanvas c, int width, int height, int strip, State s, float in) {
        int n = s.words.size();
        int x = Math.min(width / 2 + ASIDE, width - COLUMN - 4);
        int y = Math.max(2, Math.min(height / 2 - n * ROW / 2, strip - 5 - n * ROW));
        for (int i = 0; i < n; i++) {
            Word word = s.words.get(i);
            float k = in * (float) Math.max(0.0, Math.min(1.0, (s.all - 0.9 - i * 0.06) / 0.18));
            if (k < 0.04F) {
                continue;
            }
            boolean on = word == s.pick && s.picked >= 0.0 && s.picked < 0.35;
            int accent = word == Word.JOKE || word == Word.GO ? DeckUi.BRASS : DeckUi.RED;
            int dx = Math.round((1.0F - k) * 8.0F);
            int top = y + i * ROW;
            DeckUi.round(c, x + dx, top, x + dx + COLUMN, top + ROW - 2, 2, fade(on ? 0xF0384A66 : 0xC0131B27, k));
            c.fill(x + dx, top + 2, x + dx + 1, top + ROW - 4, fade(accent, k));
            int alpha = Math.max(8, Math.round(255 * k));
            String key = i < s.keys.length ? s.keys[i] : "";
            int cap = Math.max(11, c.width(key) + 5);
            DeckUi.round(c, x + dx + 4, top + 1, x + dx + 4 + cap, top + ROW - 3, 1, fade(on ? accent : 0xFF35445A, k));
            c.text(key, x + dx + 4 + (cap - c.width(key) + 1) / 2, top + 2, alpha << 24 | (on ? 0x1A1208 : 0xE8E2D2), false);
            c.text(text(word), x + dx + 8 + cap, top + 2, alpha << 24 | (on ? 0xFFF8E8 : 0xE4DCCB), true);
        }
    }
}
