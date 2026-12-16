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
package com.hexhaki.piece.pvp;

/**
 * Guarding against another player (pure; server/StyleServer's Iron Body applies it to a PvP hit, PvE keeps the guard as it always was):
 * a guard holds best against what comes at its front, less at its flanks and little behind ({@link #kept}); its first
 * {@link #PERFECT} ticks are a perfect guard that turns a close blow from the front aside entirely (the attacker is thrown back as
 * ever), once per guard, so a guard held on and on never parries again and again. A blast, a beam from afar or anything from behind is
 * never turned aside entirely. It uses the guard move's own cooldown: no new key, no stamina.
 */
public final class GuardRules {
    /** The share of a hit a guard keeps out of: front, and what still reaches behind. */
    public static final float FRONT = 0.2F;
    public static final float BEHIND = 0.7F;
    /** Facing cosines: at least this is the front; at most this is behind. */
    public static final double FRONT_COS = 0.17;
    public static final double BEHIND_COS = -0.5;
    /** The perfect guard's window (ticks from the guard's start) and its reach (blocks). */
    public static final int PERFECT = 4;
    public static final double CLOSE = 4.5;

    private GuardRules() {
    }

    /**
     * The share of a PvP hit that lands through a guard: {@code cos} the cosine between the guard's facing and the way to where the hit
     * came from, {@code into} ticks since the guard began, {@code distance} to where it came from, {@code blast} an explosion.
     */
    public static float kept(double cos, long into, double distance, boolean blast) {
        if (!blast && cos >= FRONT_COS && into >= 0 && into < PERFECT && distance <= CLOSE) {
            return 0.0F; // the perfect guard: a close blow from the front turned aside
        }
        if (cos >= FRONT_COS) {
            return FRONT;
        }
        if (cos <= BEHIND_COS) {
            return BEHIND;
        }
        double t = (FRONT_COS - cos) / (FRONT_COS - BEHIND_COS);
        return (float) (FRONT + (BEHIND - FRONT) * t);
    }
}
