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

import com.hexhaki.piece.Alignment;

/**
 * 4.4.6: the end of a Conqueror's Haki clash (the owner: "at the end of the clash the bar shatters in a cool way and we add some text
 * like "My will prevails", "I will protect my friends" etc, depending on the Alignmnet of the player with a picture of the player also
 * briefly showing in a Dark/edgy way or friendly/landing a hand, after that is when the massive bubble of haki explodes stunning the
 * player who lost. this is meant to be the most epic thing in the mod, the clash of 2 wills"). Pure: the server (server/ConquerorClash)
 * and every client (client/haki/ConquerorClashFx, ui/ClashBarView, ui/ClashCutInView) follow the same clock, counted from the tick the
 * bar reached a side:
 * <ul>
 * <li>0 to {@link #SHATTER}: the bar cracks from the seam and shatters, its shards flying;</li>
 * <li>{@link #CUT_IN} to {@link #CUT_OUT}: the winner's cut-in across the screen: their picture (friendly, a hand held out, for a good
 * heart; dark and edgy for the rest) and their line, by their will (4.4.9; their alignment's without one: {@link #line});</li>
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

    /** The winner's picture's look by their alignment: a good heart's friendly, the rest dark and edgy. */
    public static int look(int alignment) {
        return Alignment.good(alignment) ? FRIENDLY : DARK;
    }

    /** The lines, by alignment: good, neutral, evil. */
    static final String[] GOOD = {
        "I will protect my friends!",
        "My friends are my strength!",
        "I won't let you hurt anyone!",
        "Get up. We're done fighting.",
        "Everyone I love stands with me!",
    };
    static final String[] NEUTRAL = {
        "My will prevails.",
        "Your will isn't enough.",
        "I bow to no one.",
        "Stand down.",
        "This sea answers to me.",
    };
    static final String[] EVIL = {
        "Kneel.",
        "Your will breaks here.",
        "Know your place.",
        "Crushed, like all the rest.",
        "Bow before your king.",
    };

    /** The winner's line: one of their alignment's, the same on every client (picked by the clash's number). */
    public static String line(int alignment, int clash) {
        String[] lines = Alignment.good(alignment) ? GOOD : Alignment.evil(alignment) ? EVIL : NEUTRAL;
        return lines[Math.floorMod(clash * 7 + 3, lines.length)];
    }

    /**
     * 4.4.9 (the owner: "each color will have their own lines during clash"): the winner's line by their Conqueror's will
     * (haki/ConquerorWill.lines: the Protector's, Strength's, a King's, the Itsumade's), by their alignment only while they have no will.
     */
    public static String line(ConquerorWill will, int alignment, int clash) {
        if (will == null || will.lines.length == 0) {
            return line(alignment, clash);
        }
        return will.lines[Math.floorMod(clash * 7 + 3, will.lines.length)];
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
