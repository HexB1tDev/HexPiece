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

/**
 * 5.2.8 (the owner's input/soru: "Soul bar: a custom bar ... 7 segments ... deep purple ... opposite the energy bar"): the Soru Soru no
 * Mi's souls, drawn over the health side (client/soru/SoulBar) as the energy bar is over the food side (ui/EnergyBarView), its mirror:
 * a slanted bar of seven cells filling rightward from a round soul emblem at its left end (a pale pink-white wisp with two eyes, Big
 * Mom's souls' colour). A held soul is a cell of deep purple, cel-lit (a light band on top, a dark one under), a pale wisp of soul
 * curling inside it, breathing; an empty one is the dark track. A soul just taken flashes its cell white and settles; a soul just spent
 * fades out of its cell. Pure: GUI pixels into a {@link UiCanvas}, previewed off-game by tools/preview/UiPreview as the game draws it.
 */
public final class SoulBarView {
    private SoulBarView() {
    }

    /** As the energy bar: as wide as the hearts' row, as tall, as slanted. */
    public static final int WIDTH = EnergyBarView.WIDTH;
    public static final int HEIGHT = EnergyBarView.HEIGHT;
    public static final int SLANT = EnergyBarView.SLANT;
    public static final int EMBLEM = EnergyBarView.EMBLEM;
    public static final int CELLS = 7;
    /** Deep purple (the owner's), its light and its dark. */
    public static final int COLOUR = 0x5B17B8;
    static final int LIGHT = 0x9A5CF0;
    static final int DARK = 0x330A6E;
    /** The soul's own pale pink-white (soru/SoruArt.SOUL). */
    static final int SOUL = 0xF6DDF2;

    static int argb(int alpha, int rgb) {
        return EnergyBarView.argb(alpha, rgb);
    }

    static int mix(int a, int b, double t) {
        return EnergyBarView.mix(a, b, t);
    }

    /**
     * The bar with its left end (the emblem's middle) at ({@code left}, {@code top}): {@code shown} 0 to {@link #CELLS} the souls drawn
     * (a fraction while one comes or goes: that cell fades), {@code gained} 0 to 1 a soul just taken (its cell, the {@code souls}-th,
     * flashes), {@code time} in ticks (the wisps' curl and the breathing).
     */
    public static void draw(UiCanvas c, int left, int top, double shown, int souls, double gained, double time) {
        float x0 = left + EMBLEM / 2.0F;
        float x1 = left + WIDTH;
        float y0 = top;
        float y1 = top + HEIGHT;
        int frame = 0x120A1E;
        EnergyBarView.band(c, x0 - 1, x1 + 1, y0 - 1, y1 + 1, y0, argb(235, frame));
        float span = x1 - x0;
        float cell = span / CELLS;
        for (int k = 0; k < CELLS; k++) {
            float a = x0 + k * cell + (k == 0 ? 0.0F : 0.5F);
            float b = x0 + (k + 1) * cell - 0.5F;
            // the dark track
            EnergyBarView.band(c, a, b, y0, y1, y0, argb(220, 0x1A1328));
            EnergyBarView.band(c, a, b, y0, y0 + 1, y0, argb(220, 0x241A38));
            double fill = Math.max(0.0, Math.min(1.0, shown - k));
            if (fill <= 0.02) {
                continue;
            }
            int alpha = (int) Math.round(255 * fill);
            double breathe = 0.5 + 0.5 * Math.sin(time * 0.12 + k * 0.9);
            int base = mix(COLOUR, LIGHT, 0.15 * breathe);
            boolean flash = k == souls - 1 && gained > 0.0;
            if (flash) {
                base = mix(base, 0xFFFFFF, gained * 0.85);
            }
            EnergyBarView.band(c, a, b, y0, y1, y0, argb(alpha, base));
            EnergyBarView.band(c, a, b, y0, y0 + 2, y0, argb(alpha, mix(base, LIGHT, 0.7)));
            EnergyBarView.band(c, a, b, y1 - 2, y1, y0, argb(alpha, mix(base, DARK, 0.8)));
            // the soul's wisp curling in it: a pale dot and its tail drifting across, each cell's at its own pace
            double u = (time * 0.04 + k * 0.37) % 1.0;
            float wx = (float) (a + 1.5 + (b - a - 4.0) * u);
            float wy = y0 + 2 + Math.round(1.2 * Math.sin(time * 0.2 + k));
            int wisp = (int) Math.round(alpha * (0.55 + 0.35 * breathe));
            EnergyBarView.band(c, wx, wx + 2.0F, wy, wy + 2, y0, argb(wisp, SOUL));
            EnergyBarView.band(c, wx - 2.0F, wx, wy + 1, wy + 2, y0, argb(wisp / 2, SOUL));
        }
        emblem(c, left, top + HEIGHT / 2, time, frame, shown >= CELLS - 0.01);
    }

    /** The round soul emblem ({@link #EMBLEM} across) at ({@code cx}, {@code cy}): a pale soul with two eyes on deep purple, its tail curled. */
    static void emblem(UiCanvas c, int cx, int cy, double time, int frame, boolean full) {
        int r = EMBLEM / 2;
        double glow = full ? 0.5 + 0.5 * Math.sin(time * 0.25) : 0.0;
        for (int dy = -r - 1; dy <= r + 1; dy++) {
            for (int dx = -r - 1; dx <= r + 1; dx++) {
                double d = Math.sqrt(dx * dx + dy * dy);
                if (d > r + 0.6) {
                    if (d <= r + 1.5) {
                        c.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, argb(235, full ? mix(frame, LIGHT, glow) : frame));
                    }
                    continue;
                }
                double lit = (-dx - dy) / (double) r;
                int col = lit > 0.35 ? mix(COLOUR, LIGHT, 0.55) : lit < -0.45 ? DARK : COLOUR;
                c.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, argb(255, col));
            }
        }
        // the soul: a round head, its tail curling down to the right, swaying
        int sway = (int) Math.round(Math.sin(time * 0.15));
        int pale = mix(SOUL, 0xFFFFFF, glow * 0.5);
        c.fill(cx - 2, cy - 3, cx + 2, cy + 1, argb(255, pale));
        c.fill(cx - 3, cy - 2, cx + 3, cy, argb(255, pale));
        c.fill(cx - 1 + sway, cy + 1, cx + 2 + sway, cy + 2, argb(255, pale));
        c.fill(cx + 1 + sway, cy + 2, cx + 3 + sway, cy + 3, argb(230, pale));
        // its eyes
        c.fill(cx - 2, cy - 2, cx - 1, cy, argb(255, DARK));
        c.fill(cx + 1, cy - 2, cx + 2, cy, argb(255, DARK));
    }
}
