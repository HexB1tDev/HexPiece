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
package com.hexhaki.piece.yami;

/**
 * Where the darkness stands before its eater's own eyes in first person: clear of the middle of the view, so that they see whom they aim at
 * through it. Each place is {ahead, to the right, up} in blocks from the eye. Pure: client/yami/YamiFx and the previews read it.
 */
public final class OwnView {
    private OwnView() {
    }

    /** The hand, for what is drawn in the world from it. */
    public static final double[] HAND = {0.8, 0.36, -0.34};
    /** The vortex's mouth, and its size. */
    public static final double[] VORTEX = {2.7, 1.0, -0.85};
    public static final double VORTEX_SIZE = 1.15;
    /** The maw, and its size. */
    public static final double[] MAW = {2.2, 0.0, -0.75};
    public static final double MAW_SIZE = YamiClock.MAW_SIZE * 0.6;
    /** The ball between the hands. */
    public static final double[] BALL = {1.7, 0.0, -0.6};
    /** How far over the feet the Hoard gathers. */
    public static final double CALL_HIGH = 2.1;
    /** How far ahead and to the side whoever is held by the neck hangs, and how much lower: a body, not a wall. */
    public static final double ARM = 1.35;
    public static final double SIDE = 0.38;
    public static final double LOWER = 0.16;
    /** A torrent trails no nearer to the eye it left than this. */
    public static final double CLEAR = 4.5;

    /** How much of a torrent's {@code body} is seen by the one who threw it, its head {@code off} blocks before their eye. */
    public static double trails(double body, double off) {
        return Math.min(body, Math.max(0.0, off - CLEAR));
    }
}
