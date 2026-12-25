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

import com.hexhaki.piece.npc.SeaTalk;

/**
 * How one of the sea's people takes a fright, by their temper (pure): no two crowds scatter alike. A timid one stands rooted, then hides
 * for the longest and hardly dares look; a gruff one is barely startled and is first out again; a chatty one screams, and cannot help
 * peeking; a shrewd one is gone before anyone else has moved.
 *
 * @param freeze how long they stand rooted before they run (ticks)
 * @param looks how long they run between one look back and the next
 * @param hides how long they keep down before the first peek, after somebody was killed before them
 * @param peeks how many peeks must be quiet before they dare come out
 * @param flails how likely they are to run with their arms in the air
 * @param warns how likely they are to shout to the others
 * @param fetches how likely they are to run for a Marine
 * @param mourns whether they go to the place afterwards
 * @param yields how likely they are to give themselves up when there is nowhere to run
 */
public record Nature(int freeze, int looks, int hides, int peeks, double flails, double warns, double fetches, boolean mourns, double yields) {
    /** The nature of one of {@code temper}. */
    public static Nature of(SeaTalk.Temper temper) {
        return switch (temper) {
            case KIND -> new Nature(12, 60, 420, 2, 0.25, 0.9, 0.35, true, 0.5);
            case TIMID -> new Nature(26, 130, 900, 4, 0.7, 0.15, 0.1, true, 0.95);
            case GRUFF -> new Nature(5, 45, 240, 1, 0.0, 0.5, 0.25, true, 0.15);
            case CHATTY -> new Nature(10, 40, 300, 3, 0.8, 1.0, 0.5, false, 0.7);
            case SHREWD -> new Nature(4, 80, 600, 3, 0.05, 0.3, 0.3, false, 0.6);
            case CHEERFUL -> new Nature(16, 70, 500, 3, 0.8, 0.8, 0.0, false, 1.0);
            case SHY -> new Nature(24, 140, 900, 4, 0.5, 0.2, 0.0, false, 1.0);
            case CHEEKY -> new Nature(8, 40, 260, 2, 0.6, 0.7, 0.0, false, 0.8);
            // the fighters: they run from what they cannot beat, and seldom hide from it
            case ROWDY -> new Nature(2, 60, 200, 1, 0.1, 0.8, 0.0, false, 0.1);
            case CUNNING -> new Nature(2, 40, 300, 2, 0.0, 0.3, 0.0, false, 0.7);
            case LOYAL -> new Nature(3, 50, 200, 1, 0.0, 1.0, 0.0, true, 0.15);
            case DUTIFUL -> new Nature(2, 50, 200, 1, 0.0, 1.0, 0.0, true, 0.2);
            case STERN -> new Nature(1, 60, 160, 1, 0.0, 0.7, 0.0, false, 0.02);
            case EASY -> new Nature(4, 40, 260, 2, 0.1, 0.8, 0.0, true, 0.6);
        };
    }
}
