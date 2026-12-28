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

/** A townsperson, a pirate or a Marine as someone's husband or wife: their name tag tells it (client/npc/WedTag). */
public interface Wed {
    /** The name of the player they are married to ("" none), as every client knows it. */
    String wedTo();

    /** The whole bar of health they were born with (family/Vigor: one who is married has many times that). */
    double born();

    /** Married to the player named {@code player} from now on ("": to no one), and their name tag made again. */
    void wed(String player);
}
