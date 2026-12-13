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
package com.hexhaki.piece;

/**
 * The view kept steady through the moves. The game widens and narrows the field of view with the body's speed, so every move that slows
 * its user or its target (a stun, a guard, a charge held in place) zoomed the view in hard, and every burst of speed (a dash, a spurt)
 * zoomed it far out. The movement's part of the field of view is held between standing still and the game's own sprint while no item is
 * drawn (a bow's or a spyglass's zoom is the player's own and is left alone). The player's FOV Effects setting still scales it. Pure.
 */
public final class ViewCalm {
    /** The widest the movement opens the view: the game's own sprint. */
    public static final double WIDEST = 1.15;

    private ViewCalm() {
    }

    /** The field of view's movement factor to use for {@code modifier} (FOV Effects {@code scale} applied), {@code using} an item. */
    public static float modifier(float modifier, double scale, boolean using) {
        if (using || !Float.isFinite(modifier)) {
            return modifier;
        }
        float widest = (float) (1.0 + (WIDEST - 1.0) * Math.max(0.0, Math.min(1.0, scale)));
        return Math.max(1.0F, Math.min(widest, modifier));
    }
}
