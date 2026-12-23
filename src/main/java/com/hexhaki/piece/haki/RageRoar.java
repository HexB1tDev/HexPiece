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

import com.hexhaki.piece.Gender;

/** The roar let out as a player's Rage breaks loose (server/Rage), a man's or a woman's (tools/rage_roar.py). Pure. */
public final class RageRoar {
    private RageRoar() {
    }

    /** Every roar's sound event. */
    public static final String[] SOUNDS = {"piece.conqueror.rage_roar_male", "piece.conqueror.rage_roar_female"};

    /** The roar for {@code gender}: a woman's for a woman, a man's otherwise. */
    public static String of(Gender gender) {
        return SOUNDS[gender.female() ? 1 : 0];
    }
}
