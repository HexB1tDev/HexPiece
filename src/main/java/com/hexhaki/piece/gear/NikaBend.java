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
package com.hexhaki.piece.gear;

/**
 * 3.2.9 (the owner, on Star Gun: "the Star Gun is okay. It could push the entities model a bit further and make it more like rubber,
 * but it's good"): the shape of a body Star Gun strikes, at {@code t} ticks after the hit. The original (RubberBendDeformer, from
 * GearServerController.starHit's S2CRubberBend: strength = 1 - knockback resistance, at least 0.4; the way it flies; held 26 ticks,
 * let go over 17) stretched it up to 2.35 times along the way it flies, leaned it 0.55 and held it so, still, then eased it back with a
 * faint wobble. Now it is rubber (client/gear/NikaBendClient draws it):
 * <ul>
 *   <li>the smack ({@link #RAMP} ticks): yanked out to over three times its length along the blow, overshooting, the top left behind
 *       (leaning back toward the striker);</li>
 *   <li>the hold: still stretched but alive, the top whipping forward past the lean and swaying, the length quivering and pulsing;</li>
 *   <li>the let go: it snaps back past its own shape into a squash (short, wide and tall), springs out again and wobbles to rest
 *       ({@link #TAIL} more ticks).</li>
 * </ul>
 * Along the blow the body is also pushed back with its stretch (the model further away than it stands). Everything an affine change of
 * the whole model round its feet, in the blow's own frame: x across, y up, z along the blow.
 */
public final class NikaBend {
    /** The smack: the original's 120 ms ramp. */
    public static final double RAMP = 2.4;
    /** The wobble's last ticks after the let go. */
    public static final double TAIL = 14;
    /** How far along the blow at full strength: 1 + this times as long. */
    static final double STRETCH = 1.9;
    /** The lean (z moved this much per block up) at full strength, settled. */
    static final double LEAN = 0.55;
    /** Pushed back along the blow by this much per unit of stretch. */
    static final double PUSH = 0.38;

    /** The parts of {@link #shape}'s result. */
    public static final int ACROSS = 0;
    public static final int UP = 1;
    public static final int ALONG = 2;
    public static final int SHEAR = 3;
    public static final int BACK = 4;

    private NikaBend() {
    }

    /** The whole of it: the smack, the hold and the let go with its wobble. */
    public static double length(double hold, double release) {
        return RAMP + hold + release + TAIL;
    }

    /**
     * The shape {@code t} ticks after the hit into {@code out}: scales across, up and along the blow, the lean (z += lean * y), the push
     * back along the blow. False once it is over (and {@code out} the rest shape).
     */
    public static boolean shape(double t, double hold, double release, double strength, double[] out) {
        double s = Math.max(0, Math.min(1.25, strength));
        double stretch;
        double lean;
        if (t < 0 || t >= length(hold, release)) {
            rest(out);
            return false;
        }
        if (t < RAMP) {
            double u = t / RAMP;
            // out-back: past the mark and back
            double back = 1.0 + 2.2 * Math.pow(u - 1, 3) + 1.2 * Math.pow(u - 1, 2);
            stretch = STRETCH * s * back;
            lean = -0.45 * LEAN * s * u;
        } else if (t < RAMP + hold) {
            double tau = t - RAMP;
            stretch = held(tau, s);
            lean = leaned(tau, s);
        } else {
            double tau = t - RAMP - hold;
            stretch = held(hold, s) * Math.exp(-tau / 4.2) * Math.cos(tau * 0.62);
            lean = leaned(hold, s) * Math.exp(-tau / 3.8) * Math.cos(tau * 0.78);
        }
        double along = Math.max(0.42, 1 + stretch);
        out[ALONG] = along;
        out[ACROSS] = Math.pow(along, -0.55);
        out[UP] = Math.pow(along, -0.24);
        out[SHEAR] = lean;
        out[BACK] = PUSH * stretch;
        return true;
    }

    /** The stretch while held: quivering round its length (fast at first, dying away) and pulsing slowly the whole time. */
    static double held(double tau, double s) {
        return STRETCH * s * (1 + 0.16 * Math.exp(-tau / 6) * Math.sin(tau * 1.9) + 0.08 * Math.sin(tau * 0.8));
    }

    /** The lean while held: from behind (the top left back by the smack) whipping forward past the settled lean, then swaying. */
    static double leaned(double tau, double s) {
        return LEAN * s * (1 - 1.45 * Math.exp(-tau / 3.4) * Math.cos(tau * 0.95)) + 0.14 * s * Math.sin(tau * 0.62);
    }

    static void rest(double[] out) {
        out[ACROSS] = 1;
        out[UP] = 1;
        out[ALONG] = 1;
        out[SHEAR] = 0;
        out[BACK] = 0;
    }
}
