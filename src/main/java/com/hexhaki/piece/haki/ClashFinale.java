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
 * The end of a Conqueror's Haki clash: the bar shatters, the winner's picture and line cut across the screen, each by the winner's
 * Conqueror's will, then the great bubble of Haki explodes and the loser is stunned. Pure: the server (server/ConquerorClash) and every client (client/haki/ConquerorClashFx, ui/ClashBarView, ui/ClashCutInView) follow the same clock, counted from the tick the
 * bar reached a side:
 * <ul>
 * <li>0 to {@link #SHATTER}: the bar cracks from the seam and shatters, its shards flying;</li>
 * <li>{@link #CUT_IN} to {@link #CUT_OUT}: the winner's cut-in across the screen: their picture (friendly, a hand held out, for the wills that
 * protect and free: haki/ConquerorWill.friendly; dark for the rest) and their line ({@link #line});</li>
 * <li>all the while the winner's Haki swallows the bubble, which swells and burns in their colour; at {@link #EXPLODE} it explodes, the
 * winner's lightning thrown out of it, and the loser is blown away, stunned.</li>
 * </ul>
 */
public final class ClashFinale {
    private ClashFinale() {
    }

    /** Ticks after the bar reaches a side: the shatter's length, the cut-in's in and out, the bubble's explosion. */
    public static final int SHATTER = 20;
    public static final int CUT_IN = 8;
    public static final int CUT_OUT = 50;
    public static final int EXPLODE = 54;
    /** How long the explosion is drawn after it goes off (ticks). */
    public static final int BLAST = 26;
    /** How much the bubble swells before it bursts, and how far its shell is flung by the explosion (of its radius). */
    public static final double SWELL = 0.14;
    public static final double FLUNG = 1.9;

    /** The cut-in's two looks: friendly (a hand held out, warm light) and dark (shadowed, rimmed in the winner's colour). */
    public static final int FRIENDLY = 0;
    public static final int DARK = 1;

    /** The winner's picture's look by their Conqueror's will: a hand held out ({@link ConquerorWill#friendly}) or dark. */
    public static int look(ConquerorWill will) {
        return will != null && will.friendly() ? FRIENDLY : DARK;
    }

    /** The lines of a winner whose will is not found yet. */
    static final String[] UNFOUND = {
        "My will prevails.",
        "Your will isn't enough.",
        "I bow to no one.",
        "Stand down.",
        "This sea answers to me.",
    };

    /** The winner's line: one of their Conqueror's will's own, the same on every client (picked by the clash's number). */
    public static String line(ConquerorWill will, int clash) {
        String[] lines = will == null || will.lines.length == 0 ? UNFOUND : will.lines;
        return lines[Math.floorMod(clash * 7 + 3, lines.length)];
    }

    /** The winner's clip by their look, the loser's (both played the moment the bar reaches a side). */
    public static String winClip(int look) {
        return look == FRIENDLY ? "conqueror_will_friendly" : "conqueror_will_dark";
    }

    public static final String LOSE_CLIP = "conqueror_clash_overwhelmed";

    /** 0..1: the bubble's swell toward the explosion ({@code since} ticks after the bar reached a side). */
    public static double swell(double since) {
        double t = Math.max(0.0, Math.min(1.0, since / EXPLODE));
        return t * t;
    }

    /** The cut-in's slide (0 out, 1 in place) {@code since} ticks after the bar reached a side: fast in with an overshoot, out fast. */
    public static double slide(double since) {
        if (since < CUT_IN || since > CUT_OUT) {
            return 0.0;
        }
        double in = (since - CUT_IN) / 5.0;
        double out = (CUT_OUT - since) / 4.0;
        if (out < 1.0) {
            return Math.max(0.0, out);
        }
        if (in >= 1.0) {
            return 1.0;
        }
        // back-out: past its place a touch, then settled
        double c = 1.9;
        double u = in - 1.0;
        return 1.0 + (c + 1.0) * u * u * u + c * u * u;
    }
}
