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

import com.hexhaki.piece.Faction;

/** 2.1.1: an NPC of the sea's two sides: its side and rank (0 grunt, 1 officer, 2 captain). */
public interface SeaNpc {
    Faction faction();

    int rank();

    /** 4.5.3: its rank in the players' tables (PieceRules: 0 to 5); the tier's lower one if it has none of its own. */
    default int seaRank() {
        return this.rank() * 2;
    }
}
