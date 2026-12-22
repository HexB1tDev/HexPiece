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
package com.hexhaki.piece.npc;

/**
 * How big the people of the sea are (pure): a man as big as a player is drawn, a woman smaller and a little slenderer, about a head under
 * most men. The renderers draw them so, their boxes (and with them their eyes and name tags) follow, and the scenes for two are posed for
 * both sizes (tools/kiss_anims.py reads these numbers).
 */
public final class Stature {
    /** Drawn heights, of Minecraft's own two-block body: a man's is the player's own scale. */
    public static final float MAN = 0.9375F;
    public static final float WOMAN = 0.86F;
    /** A woman's width and depth, of what her height alone would make them. */
    public static final float SLENDER = 0.94F;

    private Stature() {
    }

    /** How tall one is drawn. */
    public static float height(boolean woman) {
        return woman ? WOMAN : MAN;
    }

    /** How wide and deep one is drawn. */
    public static float width(boolean woman) {
        return woman ? WOMAN * SLENDER : MAN;
    }

    /** One's box, of the entity type's (a player's). */
    public static float box(boolean woman) {
        return woman ? WOMAN : 1.0F;
    }
}
