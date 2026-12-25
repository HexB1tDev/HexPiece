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
package com.hexhaki.piece.mind;

/**
 * What thinking may cost in one tick of the game (pure): so many searches for a way, so many looks along a line of sight, so many
 * voices. Whoever finds nothing left asks again on their next beat; however large the crowd, no tick pays more than this.
 */
public final class MindBudget {
    public enum Cost {
        /** A search for a way: by far the dearest. */
        PATH(4),
        /** A look: whether one body sees another. */
        LOOK(24),
        /** A search for a place to hide, beds near by (the game's own index of them). */
        PLACE(2),
        /** Words over a head. */
        VOICE(1);

        final int perTick;

        Cost(int perTick) {
            this.perTick = perTick;
        }

        public int perTick() {
            return this.perTick;
        }
    }

    private long tick = Long.MIN_VALUE;
    private final int[] spent = new int[Cost.values().length];

    /** Whether there is one more of {@code cost} to be had in tick {@code now}: true counts as spent. */
    public boolean take(Cost cost, long now) {
        if (now != this.tick) {
            this.tick = now;
            java.util.Arrays.fill(this.spent, 0);
        }
        int i = cost.ordinal();
        if (this.spent[i] >= cost.perTick) {
            return false;
        }
        this.spent[i]++;
        return true;
    }

    public int spent(Cost cost) {
        return this.spent[cost.ordinal()];
    }
}
