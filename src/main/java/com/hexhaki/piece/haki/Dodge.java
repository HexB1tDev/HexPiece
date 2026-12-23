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
package com.hexhaki.piece.haki;

/**
 * Visual Haki's dodges. A shot is let by with the part it would have struck ({@link #part}: the body stays where it stands); a blow is
 * left behind, the body going {@code far} blocks (at the usual weight), as high as {@code rise}, in {@code ticks}. Each has its clip,
 * "visual_" and its name in lower case (tools/observation_anims.py). Left and right are the player's own.
 */
public enum Dodge {
    HEAD_LEFT(0, 0, 0), HEAD_RIGHT(0, 0, 0), HEAD_BACK(0, 0, 0), BOW(0, 0, 0), CHEST_LEFT(0, 0, 0), CHEST_RIGHT(0, 0, 0), LEAN(0, 0, 0),
    LEG_LEFT(0, 0, 0), LEG_RIGHT(0, 0, 0), HOP(0, 0, 0), DUCK(0, 0, 0),
    STEP_LEFT(2.6, 0, 9), STEP_RIGHT(2.6, 0, 9), SPIN_LEFT(3.0, 0, 10), SPIN_RIGHT(3.0, 0, 10), CARTWHEEL_LEFT(4.4, 0, 13),
    CARTWHEEL_RIGHT(4.4, 0, 13), SIDEFLIP_LEFT(4.6, 0.8, 12), SIDEFLIP_RIGHT(4.6, 0.8, 12), TWIST_LEFT(6.0, 0.7, 13),
    TWIST_RIGHT(6.0, 0.7, 13), BACKFLIP(4.4, 0.9, 13), BACKSPRING(7.5, 0.25, 20), OVER(4.6, 2.3, 16);

    public final double far;
    public final double rise;
    public final int ticks;

    Dodge(double far, double rise, int ticks) {
        this.far = far;
        this.rise = rise;
        this.ticks = ticks;
    }

    /** Whether it is a part of the body alone that moves. */
    public boolean part() {
        return this.ticks == 0;
    }

    public String clip() {
        return "visual_" + this.name().toLowerCase(java.util.Locale.ROOT);
    }

    /** What it is whichever side it goes to: "STEP" of both steps (the same kind is never seen twice running). */
    public String kind() {
        int cut = this.name().indexOf('_');
        return cut < 0 ? this.name() : this.name().substring(0, cut);
    }

    public boolean left() {
        return this.name().endsWith("_LEFT");
    }

    public static Dodge byCode(int code) {
        Dodge[] all = values();
        return code >= 0 && code < all.length ? all[code] : DUCK;
    }
}
