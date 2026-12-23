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

/**
 * When an NPC blinks (pure, tested), as HexGhoul's do: a short shut once every {@link #EVERY} ticks or so, now and then twice, each on
 * its own clock ({@code seed}), so no two blink together. The shut eyes themselves are one dark line each ("- -": tools/blink_lines.py).
 */
public final class Blinks {
    /** About this often (ticks), for this long. */
    public static final int EVERY = 72;
    public static final int TICKS = 4;

    private Blinks() {
    }

    /** True while the eyes are shut, {@code ticks} into its life. */
    public static boolean shut(int seed, double ticks) {
        long cycle = (long) Math.floor(ticks / EVERY);
        double into = ticks - cycle * EVERY;
        int hash = (int) ((cycle * 0x9E3779B1L + seed * 0x85EBCA6BL) >>> 7);
        int at = Math.floorMod(hash, EVERY - 2 * TICKS - 4);
        boolean twice = Math.floorMod(hash >>> 11, 5) == 0;
        return into >= at && into < at + TICKS || twice && into >= at + TICKS + 2 && into < at + 2 * TICKS + 2;
    }
}
