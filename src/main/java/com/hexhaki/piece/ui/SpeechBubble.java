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

import java.util.ArrayList;
import java.util.List;

/**
 * 4.6.9 (the owner: Shanks "gets a speech bubble, just like in Hex Kagune or Hex Ghoul"): a comic speech bubble over a head, pure: its
 * text wrapped to lines in Minecraft's font (wanted/PosterSheet's widths), a white rounded box with a dark outline and a tail pointing
 * down at the speaker, as rectangles in font pixels (x across, y down, the tail's tip at 0, 0, the box above it), so the game
 * (client/npc/BubbleDraw) and the preview draw the same. It pops in and fades out.
 */
public final class SpeechBubble {
    /** A filled rectangle (font pixels) in a colour (ARGB). */
    public record Rect(float x0, float y0, float x1, float y1, int argb) {
    }

    /** One line of text: its left edge and its top (font pixels). */
    public record Line(String text, float x, float y) {
    }

    public static final int MAX_WIDTH = 116;
    public static final int LINE = 10;
    public static final int PAD_X = 5;
    public static final int PAD_Y = 4;
    public static final int TAIL = 5;
    public static final int PAPER = 0xFFFFFFFF;
    public static final int INK = 0xFF1A1A1A;
    public static final int TEXT = 0xFF202020;
    /** Pop in over these ticks (overshooting a little), fade out over the last of them. */
    public static final float POP = 5.0F;
    public static final float FADE = 10.0F;

    private SpeechBubble() {
    }

    /** 4.7.2: a long line's width (font pixels): more than two lines at {@link #MAX_WIDTH} is wrapped this wide. */
    public static final int LONG_WIDTH = 170;
    /** 4.7.2: the most lines a bubble shows (a longer speech is cut with an ellipsis). */
    public static final int MOST_LINES = 7;

    /** 4.7.2: how long {@code text} stays up (ticks): long enough to read it, by its length. */
    public static int ticks(String text) {
        int n = text == null ? 0 : text.length();
        return Math.max(60, Math.min(260, 40 + Math.round(n * 2.4F)));
    }

    /**
     * {@code text} wrapped at word breaks to lines no wider than {@link #MAX_WIDTH} font pixels; 4.7.2: a longer speech (more than two
     * lines) wrapped {@link #LONG_WIDTH} wide, at most {@link #MOST_LINES} lines.
     */
    public static List<String> wrap(String text) {
        List<String> narrow = wrap(text, MAX_WIDTH);
        if (narrow.size() <= 2) {
            return narrow;
        }
        List<String> wide = wrap(text, LONG_WIDTH);
        if (wide.size() > MOST_LINES) {
            List<String> cut = new ArrayList<>(wide.subList(0, MOST_LINES));
            cut.set(MOST_LINES - 1, cut.get(MOST_LINES - 1) + "...");
            return cut;
        }
        return wide;
    }

    static List<String> wrap(String text, int maxWidth) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String tried = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && com.hexhaki.piece.wanted.PosterSheet.width(tried) > maxWidth) {
                out.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(tried);
            }
        }
        if (line.length() > 0) {
            out.add(line.toString());
        }
        if (out.size() == 2) {
            // two lines balanced (no word left alone on the second): the break that makes the longer line the shortest
            String[] words = text.split(" ");
            float best = Float.MAX_VALUE;
            int at = -1;
            for (int k = 1; k < words.length; k++) {
                String a = String.join(" ", java.util.Arrays.copyOfRange(words, 0, k));
                String b = String.join(" ", java.util.Arrays.copyOfRange(words, k, words.length));
                float worst = Math.max(com.hexhaki.piece.wanted.PosterSheet.width(a), com.hexhaki.piece.wanted.PosterSheet.width(b));
                if (worst <= maxWidth && worst < best) {
                    best = worst;
                    at = k;
                }
            }
            if (at > 0) {
                out.clear();
                out.add(String.join(" ", java.util.Arrays.copyOfRange(words, 0, at)));
                out.add(String.join(" ", java.util.Arrays.copyOfRange(words, at, words.length)));
            }
        }
        return out;
    }

    /** The bubble round {@code lines}: its rectangles (outline first, then the paper) and where each line of text goes. */
    public static void shape(List<String> lines, List<Rect> rects, List<Line> texts) {
        float w = 0;
        for (String l : lines) {
            w = Math.max(w, com.hexhaki.piece.wanted.PosterSheet.width(l));
        }
        float half = (float) Math.ceil(w / 2.0F) + PAD_X;
        float bottom = -TAIL;
        float top = bottom - (lines.size() * LINE - 1 + 2 * PAD_Y);
        // the outline: the box one pixel out, its corners stepped round (2 px), and the tail's outline
        box(rects, -half - 1, top - 1, half + 1, bottom + 1, 3, INK);
        tail(rects, 1.0F, INK);
        // the paper
        box(rects, -half, top, half, bottom, 2, PAPER);
        tail(rects, 0.0F, PAPER);
        for (int i = 0; i < lines.size(); i++) {
            String l = lines.get(i);
            float lw = com.hexhaki.piece.wanted.PosterSheet.width(l);
            texts.add(new Line(l, -lw / 2.0F, top + PAD_Y + i * LINE));
        }
    }

    /** A box with its corners stepped in {@code r} pixels (a rounded look in pixels). */
    static void box(List<Rect> out, float x0, float y0, float x1, float y1, int r, int argb) {
        out.add(new Rect(x0 + r, y0, x1 - r, y1, argb));
        for (int k = 0; k < r; k++) {
            float in = r - k - (k == r - 1 ? 0 : 0);
            float inset = (float) Math.max(0, Math.round(r - Math.sqrt(r * r - (r - k - 0.5) * (r - k - 0.5))));
            out.add(new Rect(x0 + k, y0 + inset, x0 + k + 1, y1 - inset, argb));
            out.add(new Rect(x1 - k - 1, y0 + inset, x1 - k, y1 - inset, argb));
        }
    }

    /** The tail: a stepped triangle from the box's bottom down to its tip at (0, 0), {@code grow} pixels out for the outline. */
    static void tail(List<Rect> out, float grow, int argb) {
        for (int k = 0; k < TAIL; k++) {
            float half = (TAIL - k) * 0.8F + grow;
            float y = -TAIL + k;
            out.add(new Rect(-half, y - (k == 0 ? 1 : 0), half, y + 1 + (k == TAIL - 1 ? grow : 0), argb));
        }
    }

    /** The bubble's scale {@code age} ticks after it began: popped in with a small overshoot. */
    public static float pop(float age) {
        if (age >= POP) {
            return 1.0F;
        }
        float t = Math.max(0.0F, age / POP);
        float c = 1.7F;
        float u = t - 1.0F;
        return Math.max(0.0F, 1.0F + (c + 1.0F) * u * u * u + c * u * u);
    }

    /** Its opacity {@code age} ticks after it began, shown for {@code ticks}: 1, then out over the last {@link #FADE}. */
    public static float alpha(float age, float ticks) {
        if (age < 0 || age > ticks) {
            return 0.0F;
        }
        return Math.min(1.0F, (ticks - age) / FADE);
    }
}
