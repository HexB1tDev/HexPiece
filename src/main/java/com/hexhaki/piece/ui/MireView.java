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
 * What somebody sinking into the darkness has on the screen: the black climbing it from below, its edge torn and never still, and the key
 * that gets them out, going down and up, over a bar of how deep they are. Pure: client/yami/MireFx draws it in the game,
 * tools/preview/UiPreview to a picture.
 */
public final class MireView {
    private static final int BLACK = 0xFF040406;
    private static final int STEP = 3;
    private static final int BAR = 110;

    private MireView() {
    }

    /** How far up the screen the black stands (0 to 1); less of it when one sees oneself from outside. */
    public static double black(double depth, boolean own) {
        double d = Math.max(0.0, Math.min(1.0, depth));
        return d >= 1.0 ? 1.0 : own ? 0.06 * Math.min(1.0, d * 12.0) + 0.66 * d * d : 0.05 * Math.min(1.0, d * 12.0) + 0.13 * d;
    }

    /** {@code key}: the jump key's name; {@code pressed} 1 just now to 0: how long ago it was pressed; {@code time} in ticks. */
    public static void draw(UiCanvas to, int width, int height, double depth, boolean own, String key, double pressed, double time) {
        if (depth <= 0.0) {
            return;
        }
        if (depth >= 1.0) {
            to.fill(0, 0, width, height, BLACK);
            return;
        }
        double stands = black(depth, own) * height;
        for (int x = 0; x < width; x += STEP) {
            double torn = 5.0 * Math.sin(x * 0.045 + time * 0.06) + 4.0 * Math.sin(x * 0.13 - time * 0.11) + 3.0 * Math.sin(x * 0.61 + time * 0.23) * Math.sin(x * 0.37);
            int top = height - (int) Math.round(Math.max(0.0, stands + torn * Math.min(1.0, stands / 18.0)));
            to.fill(x, top, x + STEP, height, BLACK);
            // flecks come off it and go up
            double up = (time * (0.5 + 0.35 * hash(x)) + 40.0 * hash(x + 7)) % 26.0;
            if (hash(x + 3) > 0.62 && up < 22.0) {
                to.fill(x, top - 2 - (int) up, x + (up < 9.0 ? 2 : 1), top - (int) up, BLACK);
            }
        }
        int middle = width / 2;
        int y = height * 58 / 100;
        boolean down = pressed > 0.5 || (time * 0.22) % 1.0 < 0.35;
        int wide = Math.max(46, to.width(key) + 22);
        int cap = y + (down ? 2 : 0);
        to.fill(middle - wide / 2 - 1, y - 1, middle + wide / 2 + 1, y + 19, 0xFF0B0B10);
        to.fill(middle - wide / 2, cap, middle + wide / 2, y + 18, 0xFF6E7282);
        to.gradient(middle - wide / 2, cap, middle + wide / 2, cap + 14, pressed > 0.5 ? 0xFFFFFFFF : 0xFFE4E6EE, pressed > 0.5 ? 0xFFE4E6EE : 0xFFB6BAC8);
        to.centered(key, middle, cap + 3, 0xFF101016, false);
        int left = middle - BAR / 2;
        int top = y + 24;
        to.fill(left - 2, top - 2, left + BAR + 2, top + 7, 0xFF0B0B10);
        to.fill(left - 1, top - 1, left + BAR + 1, top + 6, 0xFF8A8FA0); // a pale edge: seen on the black as well
        to.gradient(left, top, left + BAR, top + 5, 0xFFC8CBD6, 0xFF9A9EAE);
        for (int row = 0; row < 5; row++) {
            int end = (int) Math.round(Math.max(0.0, Math.min(BAR, depth * BAR + 2.2 * Math.sin(time * 0.31 + row * 2.1))));
            to.fill(left, top + row, left + end, top + row + 1, BLACK);
        }
    }

    private static double hash(int i) {
        int h = i * 374761393 + 668265263;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 0xFFFF) / 65536.0;
    }
}
