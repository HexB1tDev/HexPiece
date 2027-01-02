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
 * The darkness on the ground as quicksand (server/YamiMire does it, client/yami/MireFx shows it). Whoever stands in it goes down a little
 * every tick, from 0 (on it) to 1 (all the way under), and the deeper the slower they walk. Two things bring them up again: every pull at it
 * (a press of the jump key; a mob pulls as often as it is strong) and speed, which carries whoever has it over the darkness. Nothing but
 * going all the way under hurts: then it has them for a moment, and throws them out limp and stunned. Pure: numbers only.
 */
public final class Mire {
    /** Left alone, this long from the top to all the way under (ticks). */
    public static final int GOES_UNDER = 80;
    /** What one pull is worth, and how many a tick count at the very most over a while (twelve a second), a few of them saved up. */
    public static final double PULL = 0.065;
    public static final double PULLS = 0.6;
    public static final double SAVED = 4.0;
    /** From this pace on (blocks a tick; a sprint is 0.28, a walk 0.22) nobody sinks, and comes up the faster the faster they are. */
    public static final double FAST = 0.245;
    public static final double LIFTS = 0.02;
    public static final double LIFTS_MOST = 0.1;
    /** All the way under for this long, then out again, stunned this long; and not caught again so long after that, or after getting free. */
    public static final int UNDER = 14;
    public static final int STUN = 80;
    public static final int FREE = 40;

    private Mire() {
    }

    /** How deep somebody {@code depth} deep is a tick later, moving at {@code pace}, having pulled {@code pulls} times. */
    public static double step(double depth, double pace, int pulls) {
        double on = pace >= FAST ? -Math.min(LIFTS_MOST, LIFTS * pace / FAST) : 1.0 / GOES_UNDER;
        return Math.max(0.0, Math.min(1.0, depth + on - PULL * pulls));
    }

    /** How often a tick a body without keys pulls: the weak hardly ever, the strong nearly as fast as they sink; a boss sinks slowly. */
    public static double strength(double health, boolean boss) {
        return boss ? 0.1 : Math.min(0.24, 0.02 + Math.max(0.0, health) / 900.0);
    }

    /** How much it slows somebody that deep: the strength of the game's own slowness, or -1 while they are hardly in it. */
    public static int drags(double depth) {
        return depth < 0.1 ? -1 : Math.min(4, (int) (depth * 6.0));
    }

    /** How far down a body {@code high} tall is drawn. */
    public static double down(double depth, double high) {
        return Math.max(0.0, Math.min(1.0, depth)) * (high * 1.04 + 0.05);
    }
}
