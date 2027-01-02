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
 * Where the darkness of the Yami Yami no Mi is drawn to, and the tiles of its one picture ({@code textures/piece/ink.png}, painted by
 * tools/ink_art.py): black ink with a flowing torn edge that breaks up into sprayed grain. client/yami/YamiFx gives the quads to the game;
 * the previews draw them themselves. Pure: no game class.
 */
public interface Ink {
    /** A quad: four corners round from the eye (x, y, z each), where each is on the picture (u, v each), and how much of it is there (0 to 1). */
    void quad(double[] xyz, float[] uv, double alpha);

    /** The same for a soft shade that fades to nothing at its rim: laid over the ink, and never cut off where it is faint. */
    default void soft(double[] xyz, float[] uv, double alpha) {
        this.quad(xyz, uv, alpha);
    }

    /** The picture, and its size in pixels. */
    String PICTURE = "textures/piece/ink.png";
    double WIDE = 2048.0;
    double HIGH = 3328.0;

    /** A mass of it: frames that go round, and as many in which it tears away. */
    int PUFFS = 8;
    /** The vortex: from bolts to blades. */
    int WHEELS = 8;
    int WHEEL_Y = 512;
    /** A tongue of black fire. */
    int FLAMES = 16;
    int FLAME_Y = 768;
    /** Rows without end along x. */
    int STROKE_Y = 1024;
    int SHORE_Y = 1280;
    int SWELL_Y = 1536;
    int TWIST_Y = 1792;
    int SCRAPS = 8;
    int SCRAP_Y = 2048;
    /** Its surface from over it, whole: a square. */
    int WHIRL_Y = 2304;
    double WHIRL = 1024.0;
}
