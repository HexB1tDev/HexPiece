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
package com.hexhaki.piece.haki;

/**
 * A blow somebody has on its way, as Visual Haki sees it: when it lands (the game tick; {@link #UNKNOWN}: held back, nobody can tell when),
 * how far from its thrower's middle it reaches (blocks), and whether it flies along a line (a bow, a gun, a beam) or is struck by hand.
 */
public record Strike(long lands, double reach, boolean flies) {
    public static final long UNKNOWN = -1L;

    public static Strike blow(long lands, double reach) {
        return new Strike(lands, reach, false);
    }

    public static Strike shot(long lands, double reach) {
        return new Strike(lands, reach, true);
    }

    public boolean held() {
        return this.lands == UNKNOWN;
    }

    /** Whoever throws blows on a clock of their own, and can tell which comes next. */
    public interface Thrower {
        /** Whether it fights {@code who} now. */
        boolean after(net.minecraft.world.entity.LivingEntity who);

        /**
         * The next blow that may strike {@code at}, seen at game tick {@code now}, or null; {@code closing}: how fast (blocks a tick) the
         * two are coming together.
         */
        Strike next(net.minecraft.world.entity.LivingEntity at, long now, double closing);
    }
}
