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
 * How finely the people of the world are drawn by how far off they are (pure; client/render/CurvedBody asks it): up close a woman's skin is cut
 * across at every height her figure changes and her clothes are laid over it, ten to fifteen times the faces of a plain body, which a
 * screen cannot show past {@link #NONE} blocks. From {@link #FULL} on it goes, step by step, so that nobody is seen to change.
 */
public final class FigureDetail {
    public static final double FULL = 20.0;
    public static final double NONE = 30.0;
    /** In how many steps: a shape worked out is kept as long as nothing about it changes (armor/ClothDrape.Kept). */
    public static final int STEPS = 8;

    private FigureDetail() {
    }

    /** How much of the figure is drawn at the square of a distance: 1 up close, 0 far off. */
    public static float at(double square) {
        if (!(square > FULL * FULL)) {
            return 1.0F;
        }
        if (square >= NONE * NONE) {
            return 0.0F;
        }
        return (float) (Math.ceil((NONE - Math.sqrt(square)) / (NONE - FULL) * STEPS) / STEPS);
    }
}
