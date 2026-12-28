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

/** One of the grown people of the sea who goes in swimwear now and then ({@link Swim}): a townsperson, a pirate or a Marine, never a child. */
public interface Bathes extends Acts {
    /** What they wear for the water now ({@link Swim#outfit}), 0: their own clothes. */
    int swimwear();

    void swimwear(int outfit);

    /** The jewels they wear, seen by everyone (jewel/Wear.pack). */
    int jewels();

    void jewels(int packed);

    boolean female();

    /** What their body is made from (npc/Build, npc/Swim). */
    int seed();
}
