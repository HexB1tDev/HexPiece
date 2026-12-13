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
 * Black Leg's Diable Jambe in words: N's line on the panel, and every Black Leg move's name while the leg burns (the fire moves, named
 * for cuts of meat as the style's kicks are). Pure.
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
            case BL_SNAP -> "Flanchet Shoot";
            case BL_HOOK -> "Épaule Shoot";
            case BL_SWEEP -> "Jarret Sweep";
            case BL_MUTTON -> "Mouton Shot";
            case BL_NECK -> "Collier Strike";
            case BL_FLAME -> "Flambage Shot";
            case BL_SKY -> "Bœuf Burst";
            case BL_PARTY -> "Poêle à Frire: Spectre";
            case BL_ANTI -> "Venaison Shoot";
            default -> move.display();
        };
    }
}
