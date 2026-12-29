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
package com.hexhaki.piece.boss;

/**
 * A foe with more health than Minecraft holds ({@link BossRules#REAL_MOST}): the game keeps a part of it and every blow is divided by
 * {@link #scale} before the game sees it. Whatever is added to a blow after that, rather than multiplied, is divided by it as well, and
 * such a foe wears no armour: armour stops the greatest share of the smallest blows, and divided ones are all small.
 */
public interface Vast {
    /** How many times its health is what the game holds of it (1 at least). */
    double scale();
}
