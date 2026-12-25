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
package com.hexhaki.piece.aim;

/**
 * What somebody does with the gun of their own, in one number every client has (npc/Civilian, client/npc/GunArms), pure: put away, or in the hand
 * since a moment (game ticks mod 2^30), up or lowered.
 */
public final class Holding {
    public static final int AWAY = -1;
    static final int LOW = 0x40000000;
    static final int TICKS = 0x3FFFFFFF;

    private Holding() {
    }

    public static int up(long now) {
        return (int) (now & TICKS);
    }

    public static int low(long now) {
        return (int) (now & TICKS) | LOW;
    }

    public static boolean raised(int held) {
        return held != AWAY && (held & LOW) == 0;
    }

    /** Since when it is as it is (ticks). */
    public static int since(int held, long now) {
        return (int) ((now - (held & TICKS)) & TICKS);
    }

    /** How far up it is (0 to 1). */
    public static float up(int held, long now, float partial) {
        if (held == AWAY) {
            return 0.0F;
        }
        int since = since(held, now);
        float up = Stances.raised(since > 1000 ? 1000.0 : since + partial);
        return raised(held) ? up : 1.0F - up;
    }
}
