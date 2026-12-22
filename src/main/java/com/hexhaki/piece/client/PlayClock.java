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
package com.hexhaki.piece.client;

import net.minecraft.client.Minecraft;

/**
 * The real clock with the pauses left out. The original forgets another body's Gear 5, Haki coat or bent rubber when the server has not
 * spoken of it for three or four seconds; a paused game's server says nothing at all, so its bodies lost them behind the pause menu and
 * got them back a moment after. patch/PiecePatch.pausedClock makes those tables read this clock in place of the computer's.
 */
public final class PlayClock {
    /** The real time last seen, whether the game stood still then, and all the time it has stood still (milliseconds). */
    private static long last;
    private static boolean still;
    private static long left;

    private PlayClock() {
    }

    public static synchronized long millis() {
        long real = System.currentTimeMillis();
        boolean paused = Minecraft.m_91087_().m_91104_();
        long out = step(real, paused);
        return out;
    }

    /** The clock at the real time {@code real}, the game standing still or not: what passed since a look that saw it still is left out. */
    static long step(long real, boolean paused) {
        if (still) {
            left += Math.max(0L, real - last);
        }
        last = real;
        still = paused;
        return real - left;
    }
}
