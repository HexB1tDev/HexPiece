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
package com.hexhaki.piece.blackleg;

import com.hexhaki.piece.style.StyleMove;

/**
 * Black Leg's Diable Jambe in words: N's line on the panel, and a move's name while the leg burns. A move keeps its own name alight (the
 * show calls them "Diable Jambe: Concassé", "Diable Jambe: Party Table Kick Course"; the panel's N line already says Diable Jambe), but
 * for the moves the show gives a fire form of their own: Collier Shoot burns as Collier Strike. Pure.
 */
public final class Diable {
    /** N's line while the leg is cold. */
    public static final String LIGHT = "Diable Jambe";
    /** N's line while it burns. */
    public static final String PUT_OUT = "Put the fire out";
    /** The combo's line while it burns. */
    public static final String COMBO = "Burning combo";

    private Diable() {
    }

    /** {@code move}'s name, the fire move's while the leg burns (the panel's N line already says Diable Jambe is lit). */
    public static String name(StyleMove move, boolean burning) {
        if (!burning) {
            return move.display();
        }
        return switch (move) {
            case BL_COLLIER -> "Collier Strike";
            default -> move.display();
        };
    }
}
