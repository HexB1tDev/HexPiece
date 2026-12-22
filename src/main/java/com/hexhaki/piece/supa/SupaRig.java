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
package com.hexhaki.piece.supa;

import com.hexhaki.piece.style.StyleRig;
import com.hexhaki.piece.style.StyleShow;

/**
 * Where a blade is on a posed body, worked out from the pose alone (style/StyleRig: the clip's own keyframes, elbows and knees bent as the
 * game bends them): a limb's frame for {@link SupaSteel}, and where a blade's edge is at any moment of a clip, from which the swing's
 * trail is drawn ({@link SupaArt#trail}). Pure.
 */
public final class SupaRig {
    private SupaRig() {
    }

    /** A point of the right arm's frame (model px; {@code right} false: mirrored onto the left), on the forearm, in the player's frame. */
    public static double[] arm(float[][] pose, boolean right, double x, double y, double z) {
        return StyleRig.limb(pose, right ? StyleRig.RIGHT_ARM : StyleRig.LEFT_ARM, right ? x + 1.0 : -x - 1.0, (y + 2.0) / 12.0, z, true);
    }

    /** A point of the right leg's frame (or the left's mirrored), on the shin, in the player's frame. */
    public static double[] leg(float[][] pose, boolean right, double x, double y, double z) {
        return StyleRig.limb(pose, right ? StyleRig.RIGHT_LEG : StyleRig.LEFT_LEG, right ? x : -x, y / 12.0, z, true);
    }

    /** The frame of a forearm ({@code leg}: of a shin) into {@code out}: from model px to where {@code place} puts the body. */
    public static void frame(float[][] pose, boolean leg, boolean right, StyleShow.Place place, SupaSteel.Frame out) {
        double[] o = new double[3];
        double[] a = new double[3];
        place.put(at(pose, leg, right, 0, 0, 0), o);
        for (int c = 0; c < 3; c++) {
            place.put(at(pose, leg, right, c == 0 ? 1 : 0, c == 1 ? 1 : 0, c == 2 ? 1 : 0), a);
            for (int r = 0; r < 3; r++) {
                out.m[r * 4 + c] = a[r] - o[r];
                out.m[r * 4 + 3] = o[r];
            }
        }
    }

    private static double[] at(float[][] pose, boolean leg, boolean right, double x, double y, double z) {
        return leg ? leg(pose, right, x, y, z) : arm(pose, right, x, y, z);
    }

    /** A point of box {@code part} of the body ({@link SupaSteel#BOXES}, its frame), in the player's frame. */
    public static double[] skin(float[][] pose, int part, double x, double y, double z) {
        switch (part) {
            case 0:
                return StyleRig.head(pose, x, y, z);
            case 1:
            case 2:
                // a whole half turns together: which half a point belongs to is its box's, not its own height's
                return StyleRig.torso(pose, x, y, z, part == 1);
            default:
                int limb = (part - 3) / 2;
                boolean lower = (part - 3) % 2 == 1;
                boolean right = limb % 2 == 0;
                if (limb < 2) {
                    return StyleRig.limb(pose, right ? StyleRig.RIGHT_ARM : StyleRig.LEFT_ARM, right ? x + 1.0 : -x - 1.0, (y + 2.0) / 12.0, z, lower);
                }
                return StyleRig.limb(pose, right ? StyleRig.RIGHT_LEG : StyleRig.LEFT_LEG, right ? x : -x, y / 12.0, z, lower);
        }
    }
}
