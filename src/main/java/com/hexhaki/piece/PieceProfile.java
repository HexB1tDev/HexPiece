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

import com.hexhaki.piece.career.CareerRules;
import com.hexhaki.piece.style.FightingStyle;

/**
 * 2.1.1: what HexPiece keeps about a player (pure value): gender, side, fighting style, whether the start menu was completed, the
 * mastery of every style (by ordinal), their renown (a pirate's bounty in berries, a marine's honor), the rank they stand at and the deeds
 * it was earned with (career/CareerRules).
 */
public record PieceProfile(Gender gender, Faction faction, FightingStyle style, boolean chosen, int[] mastery, long renown, int rank,
                           CareerRules.Deeds deeds) {
    public static final PieceProfile EMPTY = new PieceProfile(Gender.UNSET, Faction.UNSET, FightingStyle.NONE, false,
        new int[FightingStyle.values().length], 0L);

    /** With the rank the renown gives where every deed is done. */
    public PieceProfile(Gender gender, Faction faction, FightingStyle style, boolean chosen, int[] mastery, long renown) {
        this(gender, faction, style, chosen, mastery, renown, PieceRules.rank(faction, renown), CareerRules.Deeds.ALL);
    }

    public int mastery(FightingStyle of) {
        int index = of.ordinal();
        return index < this.mastery.length ? this.mastery[index] : 0;
    }

    /** Where they stand in the world, as the sea's people see it. */
    public Standing standing() {
        return new Standing(this.faction, this.renown, this.rank);
    }

    public String title() {
        return this.faction.choice() ? PieceRules.rankName(this.faction, this.rank) : PieceRules.title(this.faction, 0L);
    }
}
