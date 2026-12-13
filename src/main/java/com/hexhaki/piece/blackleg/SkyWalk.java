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
package com.hexhaki.piece.blackleg;

import com.hexhaki.piece.sixpowers.Geppo;

/**
 * Black Leg's Sky Walk as a passive: with Black Leg as the fighting style, the jump pressed again in the air runs up the air itself, a
 * stride at a time, up to {@link #STEPS} strides before the feet touch the ground again. Where the Six Powers' Moon Walk kicks the body
 * up, Sky Walk drives it on: each stride rises a little less and pushes harder along the movement keys' way, so the body runs through
 * the air toward a target. Pure numbers, moved and checked as Moon Walk is (client/sixpowers/SixFx, server/SixPowers); a stride of a
 * burning leg leaves a burst of fire under the sole ({@link LegFire#stride}).
 */
public final class SkyWalk {
    private SkyWalk() {
    }

    /** Strides up the air before landing. */
    public static final int STEPS = 5;
    /** The rise a stride gives, a little less with each later one. */
    public static final double UP = 0.56;
    public static final double FADE = 0.02;
    /** The push along the keys' way (sprinting, harder), the share of the flat speed kept, and the flat speed's ceiling. */
    public static final double PUSH = 0.4;
    public static final double PUSH_SPRINT = 0.58;
    public static final double KEEP = 0.62;
    public static final double FLAT_MOST = 1.1;
    /** The stride clips, alternating legs. */
    public static final String[] CLIPS = {"style_black_leg_skywalk", "style_black_leg_skywalk_l"};

    /** The rise the {@code step}-th stride (0 the first) gives. */
    public static double up(int step) {
        int k = Math.max(0, Math.min(STEPS - 1, step));
        return UP - FADE * k;
    }

    /** Whether a stride may be taken: in the air, strides left, the gap since the last one passed (Moon Walk's gap). */
    public static boolean ready(boolean grounded, int used, long since) {
        return !grounded && used < STEPS && since >= Geppo.GAP;
    }

    /** The velocity after the {@code step}-th stride, as {@link Geppo#kick(double, double, double, double, double, boolean, int)}. */
    public static double[] kick(double vx, double vy, double vz, double wx, double wz, boolean sprint, int step) {
        return Geppo.kick(vx, vy, vz, wx, wz, sprint ? PUSH_SPRINT : PUSH, KEEP, FLAT_MOST, up(step));
    }
}
