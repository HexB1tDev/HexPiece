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
 * Where the stolen tremor is drawn to, and the tiles of its one picture ({@code textures/piece/quake.png}, painted by tools/quake_art.py): glass,
 * broken air, lightning. Its colours are kept multiplied by their own alpha: a tile covers what is behind it and shines over it at once.
 * client/yami/TremorFx gives the quads to the game, after the ink ({@link Ink}) of the darkness; the previews draw them themselves. Pure:
 * no game class.
 */
public interface Glass {
    /** A quad: four corners round from the eye (x, y, z each), where each is on the picture (u, v each), its tint, and how much of it is there (0 to 1). */
    void quad(double[] xyz, float[] uv, int rgb, double alpha);

    /** The picture, and its size in pixels. */
    String PICTURE = "textures/piece/quake.png";
    double WIDE = 2048.0;
    double HIGH = 2560.0;

    /** The bubble: frames that go round; its rim is this much of a tile's half. Under it the cracks over it, from a few to crazed all over. */
    int BUBBLES = 8;
    double RIM = 0.76;
    int CRAZE_Y = 256;
    /** The air broken like a pane; the fourth nothing but cracks. */
    int WEB_Y = 512;
    int CRACKS = 3;
    /** A crack running through the air, two rows of two; white lightning, two in a row (the Conqueror's is {@link TremorHaki}'s); a wall of the sea, without end along x. */
    int BRANCH_Y = 1024;
    int BOLT_Y = 1536;
    int WAVE_Y = 1664;
    int SHARDS = 16;
    int SHARD_Y = 1792;
    /** The front of a shock, without end along x; beside it a cyan light, the red about an eye, a white light, and a pixel of an eye. */
    int RING_Y = 1920;
    int CYAN = 0;
    int LIDS = 1;
    int WHITE = 2;
    int EYE = 3;
    int FLARE_Y = 2048;
    /** What bursts out of a blow, four of them, white: the blow gives it its colour. Beside them four faces of broken ground. */
    int BURST_Y = 2304;
}
