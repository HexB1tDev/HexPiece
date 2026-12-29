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
package com.hexhaki.piece.server;

/** What a townsperson's own legs can do, and what only a throw or a pull does (pure; server/Kin, KinTests). */
public final class KinMotion {
    /** Faster than this along the ground, or up, nobody goes by themselves (blocks a tick). */
    static final double THROWN = 0.45;
    static final double LIFTED = 0.6;

    private KinMotion() {
    }

    /** Whether a body going this way ({@code x}, {@code y}, {@code z} a tick) is thrown or pulled: nobody walks, runs or jumps so fast. */
    public static boolean thrown(double x, double y, double z) {
        return x * x + z * z > THROWN * THROWN || y > LIFTED;
    }
}
