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

/** One of the sea's people whose body plays the gestures of {@link Gesture}: a townsperson, a child, a pirate or a Marine. */
public interface Acts {
    /** What its body is doing now (NONE: nothing of its own), and since when (game ticks mod 2^30). */
    Gesture gesture();

    int gestureStart();

    /** Does {@code gesture} from {@code now} (NONE: stops). */
    void act(Gesture gesture, long now);
}
