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

import com.hexhaki.piece.haki.ClashFinale;

/**
 * 4.4.6: the winner's cut-in at the end of a Conqueror's Haki clash (the owner: "we add some text like "My will prevails", "I will
 * protect my friends" etc, depending on the Alignmnet of the player with a picture of the player also briefly showing in a Dark/edgy way
 * or friendly/landing a hand"). A slanted band slams across the screen from the side (haki/ClashFinale.slide), the world dimmed behind
 * it; in it the winner's picture (the game draws their own model in their clip: {@link Portrait}), head and shoulders breaking out
 * of its top edge in front of it (nothing of the band is drawn over them), and their line slammed in beside it, their name under it.
 * <ul>
 * <li>{@link ClashFinale#DARK}: a black band, slashes of the winner's colour racing across it, its edges cut in that colour; the
 * picture shadowed and rimmed in it; the line in it, white-hot.</li>
 * <li>{@link ClashFinale#FRIENDLY}: a warm band of gold light, white streaks racing across it; the picture in full light; the line in
 * warm white.</li>
 * No circle, glow or rays round the picture (the owner: "I dont want the circle around the player looks bad").
 * </ul>
 * Pure: everything from {@link State}, drawn on any {@link UiCanvas} (the game's, the previews').
 */
public final class ClashCutInView {
    private ClashCutInView() {
    }

    /** What the cut-in shows. */
    public static final class State {
        public int look = ClashFinale.DARK;
        /** The winner's Haki colour (ARGB). */
        public int color = 0xFFE0242C;
        public String name = "Winner";
        public String line = "My will prevails.";
        /** Ticks since the bar reached a side (with the partial tick). */
        public double since;
        /** 1: slides in from the left (the picture on the left), -1 from the right. */
        public int side = 1;
    }

    /**
     * The winner's picture: their model drawn standing with its feet at ({@code x}, {@code feet}), {@code scale} GUI pixels a block,
     * shown only inside ({@code x0}, {@code y0}) to ({@code x1}, {@code y1}), in the cut-in's {@code look}.
     */
    public interface Portrait {
        void draw(int x, int feet, int scale, int x0, int y0, int x1, int y1, int look, int color);
    }

    static final int INK = 0xFF07050A;
    static final int WHITE = 0xFFFFFFFF;
    static final int WARM = 0xFFFFE6B0;
    static final int GOLD = 0xFFE2B04A;

    public static void draw(UiCanvas c, int width, int height, State s, Portrait portrait) {
        double slide = ClashFinale.slide(s.since);
        if (slide <= 0.0) {
            return;
        }
        boolean dark = s.look == ClashFinale.DARK;
        double t = s.since - ClashFinale.CUT_IN; // ticks since it began to come in
        int shift = (int) Math.round((1.0 - slide) * (width + 80) * -s.side);
        double cy = height * 0.38;
        double bh = Math.max(30.0, height * 0.16);
        double tilt = -0.075 * s.side;
        int picX = (int) (s.side > 0 ? width * 0.2 : width * 0.8) + shift;
        int textX = (int) (s.side > 0 ? width * 0.61 : width * 0.39) + shift;
        // the band's edges at an x: its top and bottom
        java.util.function.DoubleUnaryOperator topAt = x -> cy - bh + (x - width / 2.0) * tilt;
        java.util.function.DoubleUnaryOperator bottomAt = x -> cy + bh + (x - width / 2.0) * tilt;
        float l = shift - 40;
        float r = shift + width + 40;
        double dim = Math.min(1.0, slide);
        c.batch(() -> {
            // the world dimmed behind it
            c.fill(0, 0, width, height, (int) (0x70 * dim) << 24);
            // the band: its shadow, its ground
            float[] bx = {l, r, r, l};
            float[] by = {(float) topAt.applyAsDouble(l) - 4, (float) topAt.applyAsDouble(r) - 4, (float) bottomAt.applyAsDouble(r) + 4,
                (float) bottomAt.applyAsDouble(l) + 4};
            c.shape(bx, by, 0xC0000000);
            float[] gy = {(float) topAt.applyAsDouble(l), (float) topAt.applyAsDouble(r), (float) bottomAt.applyAsDouble(r),
                (float) bottomAt.applyAsDouble(l)};
            if (dark) {
                c.shape(bx, gy, 0xF4070409);
            } else {
                // warm gold light: bright at the top of the band, deepening to amber at its foot
                int strips = 12;
                for (int k = 0; k < strips; k++) {
                    int col = ClashBarView.mix(0xF8FFE9B0, 0xF8C8761C, k / (double) (strips - 1));
                    band(c, l, r, topAt, bottomAt, k / (double) strips, (k + 1) / (double) strips + 0.002, col);
                }
            }
            // 4.4.6 (the owner: "I dont want the circle around the player looks bad"): nothing round the picture, the band's own ground
            // speed lines racing along the band (dark slashes, or white streaks)
            java.util.SplittableRandom random = new java.util.SplittableRandom(0x4355_5449L);
            for (int k = 0; k < 26; k++) {
                double row = random.nextDouble();
                double speed = 14 + random.nextDouble() * 18;
                double len = 30 + random.nextDouble() * 90;
                double span = width + len + 80;
                double x = ((random.nextDouble() * span + t * speed * s.side) % span + span) % span - len - 40 + shift;
                double y0 = topAt.applyAsDouble(x) + (bottomAt.applyAsDouble(x) - topAt.applyAsDouble(x)) * row;
                double y1 = y0 + len * tilt;
                int col = dark ? (k % 3 == 0 ? withAlpha(scale(s.color, 0.8), 140) : 0x2AFFFFFF)
                    : (k % 3 == 0 ? 0x70FFFFFF : 0x40FFF0C0);
                ClashBarView.line(c, (float) x, (float) y0, (float) (x + len), (float) y1, k % 4 == 0 ? 1.6F : 0.9F, col);
            }
        });
        c.batch(() -> {
            // the band's edges: cut in the winner's colour (dark) or gold (friendly), a white hairline on them; under the picture (the
            // owner: "the line should not be over the head, the player pointing overules the lines")
            int edge = dark ? s.color : GOLD;
            edgeLine(c, l, r, topAt, -1, edge, t);
            edgeLine(c, l, r, bottomAt, 1, edge, t + 9);
            // the flash as it lands
            if (t >= 0 && t < 6) {
                double f = 1.0 - t / 6.0;
                band(c, l, r, topAt, bottomAt, 0.0, 1.0, withAlpha(WHITE, (int) (170 * f * f)));
            }
        });
        // the picture, head and shoulders breaking out of the band's top, in front of its edges

        int scale = (int) Math.round(bh * 1.95);
        double headTop = topAt.applyAsDouble(picX) - bh * 0.5;
        int feet = (int) Math.round(headTop + scale * 1.86);
        int clipTop = (int) Math.round(headTop - 6);
        int clipBottom = (int) Math.round(bottomAt.applyAsDouble(picX) - 1);
        portrait.draw(picX, feet, scale, picX - scale, clipTop, picX + scale, clipBottom, s.look, s.color);
        // the line, slammed in a moment after the band, and the winner's name under it. 4.8.2 (the owner, item 27: "I want like the letters
        // to be more detailed. I didn't want a Minecraft font. I wanted like the letters to appear ... following the same direction as that
        // thing"; then, item 29: "just forget the fire ... just keep that font you have"): in a display lettering (ui/ClashFont), rimmed,
        // along the band's slant; slammed in whole as before, no fire
        double since = t - 3.0;
        if (since >= 0) {
            int avail = (int) (width * 0.62);
            double fit = Math.max(14.0, bh * 0.58);
            double lineW = ClashFont.width(s.line) * fit / ClashFont.CAP;
            double capH = lineW > avail ? fit * avail / lineW : fit;
            // the slam: a quarter bigger at first, never wider than the room beside the picture (at 1.6 it ran over the picture's head)
            double room = avail * 1.08 / Math.max(1.0, ClashFont.width(s.line) * capH / ClashFont.CAP);
            double slam = since < 3.0 ? Math.min(Math.max(1.0, room), 1.0 + 0.25 * Math.pow(1.0 - since / 3.0, 2.0)) : 1.0;
            double baseY = cy + (textX - width / 2.0) * tilt + capH * 0.42;
            int ink = dark ? ClashBarView.mix(s.color, WHITE, 0.72) : WARM;
            int rim = dark ? 0xFF0A0306 : 0xFF3A1404;
            if (since < 3.0) {
                // the slam's flash: a slanted streak of light behind the words, gone in three ticks
                double f = 1.0 - since / 3.0;
                float tw = (float) (ClashFont.width(s.line) * capH / ClashFont.CAP * slam / 2) + 14;
                float ty0 = (float) (baseY - capH * 1.25);
                float ty1 = (float) (baseY + capH * 0.35);
                float lean = 10;
                c.shape(new float[] {textX - tw + lean, textX + tw + lean, textX + tw - lean, textX - tw - lean},
                    new float[] {ty0, ty0, ty1, ty1}, withAlpha(dark ? ClashBarView.mix(s.color, WHITE, 0.6) : WHITE, (int) (150 * f)));
            }
            letters(c, s.line, textX, baseY + capH * (slam - 1.0) * 0.5, capH * slam, tilt, ink, rim); // grown about its middle
            double nameH = Math.max(8.0, capH * 0.42);
            int nameInk = dark ? ClashBarView.mix(s.color, WHITE, 0.45) : 0xFFFFF4DC;
            letters(c, "\u2014 " + s.name, textX, baseY + capH * 0.5 + nameH * 1.05, nameH, tilt, nameInk, rim);
        }
    }

    /**
     * 4.8.2: {@code text} centred on ({@code cx}, its baseline at {@code baseY} there) {@code height} GUI pixels a capital, along the slant
     * {@code tilt}, each letter rimmed in {@code rim} and filled {@code ink} (ui/ClashFont).
     */
    static void letters(UiCanvas c, String text, double cx, double baseY, double height, double tilt, int ink, int rim) {
        double k = height / ClashFont.CAP;
        double angle = Math.atan(tilt);
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double pen = -ClashFont.width(text) * k / 2.0;
        for (int i = 0; i < text.length(); i++) {
            int g = ClashFont.index(text.charAt(i));
            if (text.charAt(i) != ' ') {
                c.push();
                c.translate((float) (cx + pen * cos), (float) (baseY + pen * sin));
                c.rotate((float) Math.toDegrees(angle));
                c.scale((float) k);
                c.translate(ClashFont.x(g), ClashFont.y(g));
                c.tinted(ClashFont.TEXTURE, ClashFont.u(g), ClashFont.v(g), ClashFont.w(g), ClashFont.h(g), ClashFont.ATLAS, ClashFont.ATLAS, rim);
                c.tinted(ClashFont.TEXTURE, ClashFont.u(g), ClashFont.v(g) + ClashFont.FILL_V, ClashFont.w(g), ClashFont.h(g), ClashFont.ATLAS,
                    ClashFont.ATLAS, ink);
                c.pop();
            }
            pen += ClashFont.advance(g) * k;
        }
    }

    /** A strip of the band between fractions {@code from} and {@code to} of its height. */
    static void band(UiCanvas c, float l, float r, java.util.function.DoubleUnaryOperator topAt, java.util.function.DoubleUnaryOperator bottomAt,
                     double from, double to, int argb) {
        float tl = (float) (topAt.applyAsDouble(l) + (bottomAt.applyAsDouble(l) - topAt.applyAsDouble(l)) * from);
        float tr = (float) (topAt.applyAsDouble(r) + (bottomAt.applyAsDouble(r) - topAt.applyAsDouble(r)) * from);
        float bl = (float) (topAt.applyAsDouble(l) + (bottomAt.applyAsDouble(l) - topAt.applyAsDouble(l)) * to);
        float br = (float) (topAt.applyAsDouble(r) + (bottomAt.applyAsDouble(r) - topAt.applyAsDouble(r)) * to);
        c.shape(new float[] {l, r, r, l}, new float[] {tl, tr, br, bl}, argb);
    }

    /** An edge of the band: a stripe of {@code color}, jagged teeth of it pointing out ({@code out}: -1 up, 1 down), a white hairline. */
    static void edgeLine(UiCanvas c, float l, float r, java.util.function.DoubleUnaryOperator at, int out, int color, double t) {
        int solid = color | 0xFF000000;
        float yl = (float) at.applyAsDouble(l);
        float yr = (float) at.applyAsDouble(r);
        c.shape(new float[] {l, r, r, l}, new float[] {yl - 1.5F, yr - 1.5F, yr + 1.5F, yl + 1.5F}, solid);
        float step = 11;
        for (float x = l; x < r; x += step) {
            long h = (long) Math.floor((x - l) / step) * 0x9E3779B97F4A7C15L + (long) Math.floor(t / 3.0) * 0xC2B2AE3D27D4EB4FL;
            h ^= h >>> 29;
            h *= 0xBF58476D1CE4E5B9L;
            if (((h >>> 3) & 3) == 0) {
                continue;
            }
            float len = 2 + ((h >>> 9) & 7);
            float tip = x + step * (0.3F + 0.4F * ((h >>> 17) & 7) / 7.0F);
            c.shape(new float[] {x + 1, x + step - 1, tip}, new float[] {(float) at.applyAsDouble(x + 1), (float) at.applyAsDouble(x + step - 1),
                (float) at.applyAsDouble(tip) + out * len}, solid);
        }
        ClashBarView.line(c, l, yl, r, yr, 0.8F, 0xD0FFFFFF);
    }

    static int withAlpha(int argb, int alpha) {
        return ClashBarView.withAlpha(argb, alpha);
    }

    static int scale(int argb, double k) {
        return ClashBarView.scale(argb, k);
    }
}
