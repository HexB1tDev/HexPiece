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

import com.hexhaki.piece.haki.RageScene;

/**
 * The picture's frame through haki/RageScene, over everything but the chat: black bars above and below, a cold dimness while nothing is
 * heard, what the lost one says once more under their name, the instant of black and the white it breaks out in.
 */
public final class RageView {
    static final int BAR = 0xFF000000;
    static final int COLD = 0x0A1018;
    static final int NAME = 0xF2D7A0;
    static final int WORDS = 0xF4F1EA;
    /** A bar's height, of the view's. */
    static final double TALL = 0.115;

    private RageView() {
    }

    static int alpha(double a, int rgb) {
        return (int) Math.round(255.0 * Math.max(0.0, Math.min(1.0, a))) << 24 | rgb & 0xFFFFFF;
    }

    public static void paint(UiCanvas canvas, int width, int height, double t, String name, String line) {
        double cold = RageScene.cold(t);
        if (cold > 0.01) {
            canvas.fill(0, 0, width, height, alpha(0.26 * cold, COLD));
            int deep = height / 3;
            canvas.gradient(0, 0, width, deep, alpha(0.55 * cold, COLD), alpha(0.0, COLD));
            canvas.gradient(0, height - deep, width, height, alpha(0.0, COLD), alpha(0.55 * cold, COLD));
        }
        double black = RageScene.black(t);
        if (black > 0.0) {
            canvas.fill(0, 0, width, height, alpha(black, 0));
        }
        double white = RageScene.white(t);
        if (white > 0.01) {
            canvas.fill(0, 0, width, height, alpha(white, 0xFFFFFF));
        }
        int bar = (int) Math.round(height * TALL * RageScene.bars(t));
        if (bar > 0) {
            canvas.fill(0, 0, width, bar, BAR);
            canvas.fill(0, height - bar, width, height, BAR);
        }
        // (the game draws a text of almost no alpha as a solid one)
        double said = RageScene.said(t);
        if (said > 0.05 && line != null && !line.isEmpty()) {
            int y = height - (int) Math.round(height * TALL) - 24;
            if (name != null && !name.isEmpty()) {
                canvas.centered(name, width / 2, y - 11, alpha(said * 0.85, NAME), true);
            }
            canvas.centered(line, width / 2, y, alpha(said, WORDS), true);
        }
    }
}
