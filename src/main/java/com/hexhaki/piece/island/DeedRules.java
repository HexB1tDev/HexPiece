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
 * What an island brings whoever holds it (pure), and what it costs to come by one: its people pay tax every day by what they earn, more in the
 * farther seas; and whoever raises a flag over it lays out a war chest first, sixty days of that tax, half as much again for each island they
 * hold already. The island itself is still taken by force (siege/SiegeRules). Beaten back, a quarter of the chest is spent; an owner who loses
 * their island to another player is left half of it.
 */
public final class DeedRules {
    /** A town's tax is kept for its owner so many days while they are away, and no longer. */
    public static final int KEPT = 7;

    /** A war chest: so many days of the island's tax, never less than this, and how much more of it for each island held already. */
    static final int DAYS = 60;
    static final long LEAST = 50_000L;
    static final double MORE = 0.5;

    private DeedRules() {
    }

    /** What a flag costs over an island whose people, all of them alive, pay {@code tax} a day, for someone who holds {@code held}. */
    public static long price(int tax, int held) {
        double sum = Math.max(LEAST, (double) DAYS * tax) * (1.0 + MORE * Math.max(0, held));
        return Math.round(sum / 1000.0) * 1000L;
    }

    /** What is left of a war chest once the flag has been struck. */
    public static long saved(long price) {
        return price - price / 4;
    }

    /** What an owner gets of the chest of the player who took their island. */
    public static long consoled(long price) {
        return price / 2;
    }

    /** What one of {@code trade} pays a day. */
    public static int tax(SeaTalk.Trade trade) {
        return switch (trade) {
            case NOBLE -> 450;
            case MERCHANT, SHIPWRIGHT, DEALER, JEWELER -> 240;
            case INNKEEPER, DOCTOR -> 200;
            case COOK -> 165;
            case FARMER, FISHER, DOCKHAND -> 120;
            case MAYOR -> 0; // the owner's own servant now
            default -> 90;
        };
    }

    /** The days' tax due to an owner who was last paid on {@code paid}: at most {@link #KEPT}. */
    public static int due(int paid, int today) {
        return Math.max(0, Math.min(KEPT, today - paid));
    }
}
