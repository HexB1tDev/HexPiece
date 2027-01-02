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
package com.hexhaki.piece.style;

/**
 * Which moves turn the body under a head that goes on looking ahead (pure; client/GazeAhead does it). A blow is wound up with the hips and the
 * shoulders: the whole body is turned aside in the clip, and the head, which the clip leaves alone, would be turned aside with it. The eyes stay on
 * whoever the blow is for. A clip that moves the head itself has it look where it wants it.
 */
public final class Gaze {
    private static final String TREMOR = "yami_quake_";
    /** Of the tremor's clips those that have the head as well: the scenes, the fall out of the sky, and the idle. */
    private static final java.util.Set<String> OWN = java.util.Set.of("rise", "smite", "borne", "ruin", "sky_ruin", "idle");

    private Gaze() {
    }

    public static boolean ahead(String clip) {
        return clip != null && clip.startsWith(TREMOR) && !OWN.contains(clip.substring(TREMOR.length()));
    }

    /** The head's own turn with the body turned {@code body} under it: what of the two the eyes see is {@code head} again. */
    public static float over(float head, float body) {
        return head + body;
    }
}
