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
package com.hexhaki.piece.duo;

import com.hexhaki.piece.fleet.Decor;
import com.hexhaki.piece.npc.Gesture;

/**
 * What one who lives aboard does at her decorations by themselves (pure): a cup of tea, a slice of bread, the fern watered, the bonsai
 * trimmed, their hair put right at the mirror, a long look out to sea, a page or two, a flower, a love letter, the linen folded. Each goes
 * with a {@link Gesture} of its own; cosy/SoloScene poses it, fleet/DeckHome sends them there.
 */
public enum Solo {
    SIP(Decor.TEA, Gesture.TEA),
    NIBBLE(Decor.BREAD, Gesture.NIBBLE),
    WATER(Decor.FERN, Gesture.WATER),
    TRIM(Decor.BONSAI, Gesture.TRIM),
    PREEN(Decor.MIRROR, Gesture.PREEN),
    SCAN(Decor.SPYGLASS, Gesture.SCAN),
    READ(Decor.JOURNALS, Gesture.READ),
    SNIFF(Decor.FLOWERS, Gesture.SNIFF),
    WRITE(Decor.LETTER, Gesture.WRITE),
    FOLD(Decor.LINEN, Gesture.FOLD);

    public final Decor at;
    public final Gesture gesture;

    Solo(Decor at, Gesture gesture) {
        this.at = at;
        this.gesture = gesture;
    }

    /** What one does at {@code piece} by themselves, null if nothing. */
    public static Solo of(Decor piece) {
        for (Solo s : values()) {
            if (s.at == piece) {
                return s;
            }
        }
        return null;
    }

    public static Solo of(Gesture gesture) {
        for (Solo s : values()) {
            if (s.gesture == gesture) {
                return s;
            }
        }
        return null;
    }

    /** How near a piece so {@code high} over the floor they stand at the least: a high one is not reached to past their own face (blocks). */
    public static double nearest(double high) {
        return 0.50 + 0.28 * Math.max(0.0, Math.min(1.0, (high - 0.95) / 0.25));
    }

    /** ... and at the most: a low one is bent down to (blocks). */
    public static double farthest(double high) {
        return 0.95 - 0.20 * Math.max(0.0, Math.min(1.0, (0.90 - high) / 0.30));
    }

    /** How long it lasts (ticks). */
    public int ticks() {
        return this.gesture.ticks;
    }
}
