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

import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.chat.Glyph;

/**
 * XP as it is earned: over the health bar, for a moment, how much and a thin bar with what it just added lit (pure; client/XpHud draws
 * it). Earned again while it shows, the two are counted together.
 */
public final class XpView {
    /** How long it stays after the last XP (seconds). */
    public static final double LENGTH = 2.6;
    public static final int WIDTH = HealthBarView.WIDTH;

    private XpView() {
    }

    /** With its bottom left at ({@code x}, {@code y}): {@code gained} XP, the bar from {@code from} to {@code to} (0 to 1). */
    public static void draw(UiCanvas c, int x, int y, long gained, double from, double to, double age) {
        double on = age < 0.0 || age > LENGTH ? 0.0 : Math.min(1.0, Math.min(age / 0.12 + 0.3, (LENGTH - age) / 0.5));
        if (on <= 0.03) {
            return;
        }
        int alpha = (int) Math.round(255 * on) << 24;
        String text = "+" + PieceRules.berries(gained) + " XP";
        int lift = (int) Math.round(3 * Math.pow(1.0 - Math.min(1.0, age / 0.2), 2.0));
        c.text(Glyph.STAR.toString(), x, y - 13 + lift, alpha | 0xFFFFFF, false);
        c.text(text, x + 11, y - 13 + lift, alpha | 0xFFD862, true);
        c.fill(x, y - 3, x + WIDTH, y, (int) Math.round(0xB0 * on) << 24 | 0x10151E);
        int a = x + 1 + (int) Math.round((WIDTH - 2) * Math.max(0.0, Math.min(1.0, from)));
        int b = x + 1 + (int) Math.round((WIDTH - 2) * Math.max(0.0, Math.min(1.0, to)));
        c.fill(x + 1, y - 2, a, y - 1, alpha | 0xD9A53C);
        if (b > a) {
            c.fill(a, y - 2, b, y - 1, alpha | 0xFFF3B8);
        }
    }
}
