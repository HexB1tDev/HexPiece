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
package com.hexhaki.piece.family;

/**
 * Lying down without sleeping (pure; server/RestServer and client/RestClient go by the same): while Minecraft would not let anyone sleep,
 * whoever lies in a bed only rests in it. Nothing passes the time for them, their view stays bright and their own, and a step up ends it.
 * If night falls on them there they fall asleep as anyone does.
 */
public final class Rest {
    /** From when, and until when, beds are slept in: in clear weather and in the rain (ticks of the day; Minecraft's own). */
    static final long DUSK = 12542L;
    static final long DAWN = 23460L;
    static final long DUSK_RAIN = 12010L;
    static final long DAWN_RAIN = 23992L;

    private Rest() {
    }

    /** Whether a bed is only lain in at {@code time} of the day: not in a thunderstorm, which is slept through at any hour. */
    public static boolean byDay(long time, boolean rain, boolean thunder) {
        long t = Math.floorMod(time, 24000L);
        return !thunder && (t < (rain ? DUSK_RAIN : DUSK) || t >= (rain ? DAWN_RAIN : DAWN));
    }
}
