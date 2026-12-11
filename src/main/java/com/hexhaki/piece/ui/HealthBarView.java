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
 * The owner's Progression list, phase 1 (Vitality: "Use a single numerical health bar instead of multiple heart rows"): the player's
 * health as one bar where the hearts' first row was (pure; client/HealthBar draws it in place of the game's hearts), whatever their
 * Vitality makes it: their level in a gold chip at its left, the bar red (green poisoned, black withered, pale blue frozen), its
 * absorption a gold band over it, the numbers "34 / 40" on it, a white flash as a blow lands and a red pulse at a quarter or less.
 */
public final class HealthBarView {
    /** The hearts' row's width and a heart's height (the game's). */
    public static final int WIDTH = 81;
    public static final int HEIGHT = 9;
    /** The level chip's least width (it grows with the level's digits). */
    static final int CHIP = 13;
    public static final int NORMAL = 0;
    public static final int POISON = 1;
    public static final int WITHER = 2;
    public static final int FROZEN = 3;

    private HealthBarView() {
    }

    static int fillColour(int state) {
        return switch (state) {
            case POISON -> 0xFF5C9A2E;
            case WITHER -> 0xFF2A2A2A;
            case FROZEN -> 0xFF8EC8E8;
            default -> 0xFFC8302A;
        };
    }

    /**
     * The bar with its top-left at (x, y): {@code health} of {@code most}, {@code absorption} over it, {@code level}, the colour
     * {@code state}, {@code hit} (1 just struck, fading to 0) and {@code time} (seconds, for the low-health pulse).
     */
    public static void draw(UiCanvas c, int x, int y, float health, float most, float absorption, int level, int state, double hit,
                            double time) {
        float max = Math.max(1.0F, most);
        float h = Math.max(0.0F, Math.min(max, health));
        // the level chip, as wide as its digits
        String lv = String.valueOf(Math.max(1, Math.min(9999, level)));
        int chip = Math.max(CHIP, c.width(lv) + 4);
        c.fill(x, y, x + chip, y + HEIGHT, 0xFF3A2A10);
        c.fill(x + 1, y + 1, x + chip - 1, y + HEIGHT - 1, 0xFFE3B341);
        c.fill(x + 1, y + 1, x + chip - 1, y + 2, 0xFFF4D67A);
        c.text(lv, x + (chip - c.width(lv) + 1) / 2, y + 1, 0xFF3A2A10, false);
        // the bar
        int bx = x + chip + 1;
        int bw = WIDTH - chip - 1;
        c.fill(bx, y, bx + bw, y + HEIGHT, 0xFF1A0A0A);
        c.fill(bx + 1, y + 1, bx + bw - 1, y + HEIGHT - 1, 0xFF4A1414);
        int inner = bw - 2;
        int fill = Math.round(inner * h / max);
        int colour = fillColour(state);
        if (fill > 0) {
            c.gradient(bx + 1, y + 1, bx + 1 + fill, y + HEIGHT - 1, lighten(colour, 0.25), colour);
            c.fill(bx + 1, y + 1, bx + 1 + fill, y + 2, 0x50FFFFFF);
        }
        // a quarter or less: the bar pulses
        if (h <= max * 0.25F && h > 0.0F && state == NORMAL) {
            int a = (int) Math.round(60 + 60 * Math.sin(time * 6.0));
            c.fill(bx + 1, y + 1, bx + 1 + Math.max(1, fill), y + HEIGHT - 1, a << 24 | 0xFF6040);
        }
        // the absorption: a gold band over the bar's top half, from the left
        if (absorption > 0.0F) {
            int band = Math.round(inner * Math.min(1.0F, absorption / max));
            c.fill(bx + 1, y + 1, bx + 1 + Math.max(1, band), y + 4, 0xE0E8C040);
        }
        if (hit > 0.0) {
            c.fill(bx + 1, y + 1, bx + bw - 1, y + HEIGHT - 1, (int) Math.round(Math.min(1.0, hit) * 120) << 24 | 0xFFFFFF);
        }
        // the numbers, the game's own font at its own size (a shrunk pixel font does not read); "/" without spaces if it is tight
        long now = Math.round(Math.ceil(h));
        String text = now + " / " + Math.round(max) + (absorption > 0.0F ? " +" + Math.round(Math.ceil(absorption)) : "");
        if (c.width(text) > bw - 4) {
            text = now + "/" + Math.round(max) + (absorption > 0.0F ? "+" + Math.round(Math.ceil(absorption)) : "");
        }
        if (c.width(text) > bw - 4) {
            text = String.valueOf(now);
        }
        int tx = bx + (bw - c.width(text)) / 2;
        c.text(text, tx + 1, y + 1, 0xA0000000, false);
        c.text(text, tx, y + 1, 0xFFFFF4E8, false);
    }

    static int lighten(int argb, double t) {
        int r = (argb >> 16) & 255;
        int g = (argb >> 8) & 255;
        int b = argb & 255;
        r = (int) Math.round(r + (255 - r) * t);
        g = (int) Math.round(g + (255 - g) * t);
        b = (int) Math.round(b + (255 - b) * t);
        return (argb & 0xFF000000) | r << 16 | g << 8 | b;
    }
}
