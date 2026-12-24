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
package com.hexhaki.piece.island;

import com.hexhaki.piece.npc.SeaTalk;

/**
 * What an island brings whoever holds it (pure): its people pay tax every day by what they earn. No island is for sale: it is taken
 * (siege/SiegeRules).
 */
public final class DeedRules {
    /** A town's tax is kept for its owner so many days while they are away, and no longer. */
    public static final int KEPT = 7;

    private DeedRules() {
    }

    /** What one of {@code trade} pays a day. */
    public static int tax(SeaTalk.Trade trade) {
        return switch (trade) {
            case NOBLE -> 150;
            case MERCHANT, SHIPWRIGHT, DEALER -> 80;
            case INNKEEPER, DOCTOR -> 65;
            case COOK -> 55;
            case FARMER, FISHER, DOCKHAND -> 40;
            case MAYOR -> 0; // the owner's own servant now
            default -> 30;
        };
    }

    /** The days' tax due to an owner who was last paid on {@code paid}: at most {@link #KEPT}. */
    public static int due(int paid, int today) {
        return Math.max(0, Math.min(KEPT, today - paid));
    }
}
