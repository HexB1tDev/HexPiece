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
package com.hexhaki.piece.find;

import com.hexhaki.piece.FruitRanks.Rank;
import com.hexhaki.piece.treasure.FoundItem;
import java.util.List;

/** The Seastone Cuffs, used on somebody (server/FindsServer.bind): their fruit sleeps for a few breaths. Never used up. */
public final class SeastoneCuffsItem extends FoundItem {
    public SeastoneCuffsItem() {
        super(Rank.LEGENDARY);
    }

    @Override
    protected String kind() {
        return "Seastone";
    }

    @Override
    protected String label() {
        return "a pair of Seastone Cuffs";
    }

    @Override
    protected List<String> says() {
        return lines();
    }

    static List<String> lines() {
        return List.of("\u00a77Use on a foe: their fruit sleeps for \u00a7f" + FindRules.BOUND / 20 + "\u00a77 seconds",
            "\u00a77A pirate or a Marine cannot strike while they are bound",
            "\u00a78Nobody is bound twice within a minute.", "\u00a78The cuffs rest " + FindRules.CUFFS_REST / 20 + " seconds. They hold no boss.");
    }
}
