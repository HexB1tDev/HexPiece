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
package com.hexhaki.piece.fleet;

import java.util.List;
import java.util.Set;

/**
 * Banner sails backed in leather. A flagship's square sails, and a design's, carry her drawn flag across her atlas's flag tiles, and a
 * sail's two faces both sample those tiles, so the flag showed from behind as well, reading against its front. On those
 * ships the back face of every sail that samples a flag tile is drawn instead in warm brown leather (textures/piece/fleet/sail_leather.png,
 * tools/sail_leather.py), one image across the whole sail: the face's place in its tile is its place on the leather. The front is
 * untouched. Pure (the game's renderer, client/fleet/LitGeo, asks it face by face).
 */
public final class SailBacks {
    private SailBacks() {
    }

    /** The ships whose banner sails are backed: the two flagships, and every hull built to a design of her own. */
    public static final Set<String> SHIPS = Set.of("vermilion_wyrm", "g8_breakwater");

    /**
     * The backed side: the z step of the face (her frame, the bow toward -z) that is leather. Her sails belly forward, and the flag is
     * shown on that belly, the face toward her bow, as a ship shows her colours; the face toward her stern, the sail's hollow, is the
     * leather.
     */
    public static final int BACK_Z = 1;

    public static boolean backed(String type, boolean design) {
        return type != null && (design || SHIPS.contains(type));
    }

    /** The index in {@code tiles} (x0, y0, x1, y1 each, atlas pixels) of the tile holding the point (u, v), or -1. */
    public static int tile(List<int[]> tiles, double u, double v) {
        for (int i = 0; i < tiles.size(); i++) {
            int[] t = tiles.get(i);
            if (u >= t[0] && u <= t[2] && v >= t[1] && v <= t[3]) {
                return i;
            }
        }
        return -1;
    }

    /** {@code at} (atlas pixels) from a tile's start {@code from} to its end {@code to}, as a share of the leather (0 to 1). */
    public static float across(double at, int from, int to) {
        return to > from ? (float) Math.max(0.0, Math.min(1.0, (at - from) / (to - from))) : 0.0F;
    }
}
