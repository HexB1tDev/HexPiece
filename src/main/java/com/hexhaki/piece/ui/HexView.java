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

import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.hexes.HexRules;

/**
 * Hexes as they come and go: over the food bar, for a moment, how many more or fewer are in the purse and how many there are now (pure;
 * client/Alerts draws it). Changed again while it shows, the two are counted together.
 */
public final class HexView {
    /** How long it stays after the last change (seconds). */
    public static final double LENGTH = 2.8;

    private HexView() {
    }

    /** With its bottom right at ({@code x}, {@code y}): {@code change} Hexes, {@code purse} now. */
    public static void draw(UiCanvas c, int x, int y, long change, long purse, double age) {
        double on = age < 0.0 || age > LENGTH || change == 0L ? 0.0 : Math.min(1.0, Math.min(age / 0.12 + 0.3, (LENGTH - age) / 0.5));
        if (on <= 0.03) {
            return;
        }
        int alpha = (int) Math.round(255 * on) << 24;
        int lift = (int) Math.round(3 * Math.pow(1.0 - Math.min(1.0, age / 0.2), 2.0));
        String much = (change > 0 ? "+" : "-") + HexRules.brief(Math.abs(change));
        String now = HexRules.brief(purse);
        int left = x - c.width(now);
        c.text(now, left, y - 9 + lift, alpha | 0xC8CED8, true);
        left -= 11;
        c.text(Glyph.HEX.toString(), left, y - 9 + lift, alpha | 0xFFFFFF, false);
        left -= c.width(much) + 5;
        c.text(much, left, y - 9 + lift, alpha | (change > 0 ? 0xFFD862 : 0xE8655C), true);
    }
}
