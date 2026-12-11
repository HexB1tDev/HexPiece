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
 * A legendary boss's introduction on screen (the owner: "black bars, one at the top of the screen, one at the bottom, like a movie. It's
 * like the legendary, like the yellow legendary text, like saying literally legendary, and then at the bottom Kraken"): two black bars
 * sliding in from the edges, "LEGENDARY" in gold in the top one with thin gold rules either side, the boss's name large in white in the
 * bottom one and its title under it, all faded in a little after the bars and out before them. Pure; client/boss/BossFx draws it.
 */
public final class BossIntroView {
    /** Seconds the bars take to slide in and out, and the words to fade. */
    public static final double SLIDE = 0.6;
    public static final double FADE = 0.5;
    static final int GOLD = 0xF4C64A;

    private BossIntroView() {
    }

    /** How far in the bars are at {@code age} of {@code length} seconds (0 out, 1 in). */
    public static double bars(double age, double length) {
        if (age < 0.0 || age > length) {
            return 0.0;
        }
        double in = Math.min(1.0, age / SLIDE);
        double out = Math.min(1.0, (length - age) / SLIDE);
        return smooth(Math.min(in, out));
    }

    /** How clear the words are at {@code age} (they come after the bars and go before them). */
    public static double words(double age, double length) {
        double in = (age - SLIDE * 0.6) / FADE;
        double out = (length - SLIDE * 0.8 - age) / FADE;
        return smooth(Math.max(0.0, Math.min(1.0, Math.min(in, out))));
    }

    public static void draw(UiCanvas c, int width, int height, String name, String title, double age, double length) {
        double b = bars(age, length);
        if (b <= 0.0) {
            return;
        }
        int bar = (int) Math.round(height * 0.14 * b);
        c.fill(0, 0, width, bar, 0xFF000000);
        c.fill(0, height - bar, width, height, 0xFF000000);
        double w = words(age, length);
        if (w <= 0.02) {
            return;
        }
        int alpha = (int) Math.round(255 * w) << 24;
        int full = (int) Math.round(height * 0.14);
        // "LEGENDARY" in the top bar, gold, ruled either side
        float big = Math.max(1.0F, Math.min(2.2F, height / 160.0F));
        String legend = "LEGENDARY";
        int lw = Math.round(c.width(legend) * big);
        int ly = Math.max(2, (full - Math.round(8 * big)) / 2) - (full - bar);
        c.bigCentered(legend, width / 2, ly, alpha | GOLD, true, big);
        int rule = Math.max(20, width / 6);
        int ry = ly + Math.round(4 * big);
        c.fill(width / 2 - lw / 2 - 8 - rule, ry, width / 2 - lw / 2 - 8, ry + 1, alpha | GOLD);
        c.fill(width / 2 + lw / 2 + 8, ry, width / 2 + lw / 2 + 8 + rule, ry + 1, alpha | GOLD);
        // its name in the bottom bar, its title under it
        float huge = Math.max(1.5F, Math.min(3.2F, height / 110.0F));
        int ny = height - bar + Math.max(2, (full - Math.round(8 * huge) - 11) / 2);
        c.bigCentered(name, width / 2, ny, alpha | 0xFFFFFF, true, huge);
        c.centered(title, width / 2, ny + Math.round(8 * huge) + 3, alpha | 0xB8B0A0, true);
    }

    static double smooth(double t) {
        double x = Math.max(0.0, Math.min(1.0, t));
        return x * x * (3.0 - 2.0 * x);
    }
}
