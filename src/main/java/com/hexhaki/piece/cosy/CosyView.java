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
package com.hexhaki.piece.cosy;

/** What the player's own eyes do in the scenes in bed (pure): their view as the game's camera has it, and their lids. */
public final class CosyView {
    /** The two lamps the pair of them are lit by (r, u, h; the game's shine from above, and a face on a pillow is turned from both): low, one from either one's side. */
    public static final double[][] LAMPS = {{-0.74, 0.48, -0.47}, {0.30, 0.62, -0.72}};

    /** The place looked at from beside the bed (r, u, h), how far off, and how wide the view is there and out of one's own eyes (degrees). */
    public static final double[] MIDDLE = {0.0, 0.36, -0.30};
    public static final double OFF = 2.35;
    public static final double BESIDE = 45.0;
    public static final double WITHIN = 70.0;

    private CosyView() {
    }

    /**
     * Where the two of them are seen from outside: from over the spouse's side of the foot ({@code front}: over the player's), turned by the
     * player's own look ({@code yaw}, {@code pitch}, degrees); into {@code out} (r, u, h).
     */
    public static double[] beside(boolean front, double yaw, double pitch, double[] out) {
        double a = Math.toRadians((front ? -45.0 : 45.0) + yaw);
        double b = Math.toRadians(Math.max(4.0, Math.min(84.0, 38.0 + pitch)));
        out[0] = MIDDLE[0] + Math.sin(a) * Math.cos(b) * OFF;
        out[1] = MIDDLE[1] + Math.sin(b) * OFF;
        out[2] = MIDDLE[2] - Math.cos(a) * Math.cos(b) * OFF;
        return out;
    }

    /** ... the whole bed, with the two of them somewhere under the blanket (cosy/CosyCovers): the place looked at, and from where. */
    public static final double[] BED = {0.0, 0.18, -0.52};

    public static double[] over(double yaw, double pitch, double[] out) {
        beside(false, yaw + 14.0, pitch + 4.0, out);
        for (int i = 0; i < 3; i++) {
            out[i] = BED[i] + (out[i] - MIDDLE[i]) * 1.38;
        }
        return out;
    }

    /**
     * A view ({@link CosyScene#sight}) as the game's camera has it: yaw, pitch and roll (degrees), the frame it is given in turned so that its
     * second axis is the world's up.
     */
    public static double[] angles(double[] sight) {
        double dx = sight[6];
        double dy = sight[7];
        double dz = sight[8];
        double yaw = Math.atan2(-dx, dz);
        double pitch = Math.atan2(-dy, Math.hypot(dx, dz));
        // the right and the up of a view that is level; how far this one's own right is turned from it
        double[] right = {-Math.cos(yaw), 0.0, -Math.sin(yaw)};
        double[] up = {-Math.sin(yaw) * Math.sin(pitch), Math.cos(pitch), Math.cos(yaw) * Math.sin(pitch)};
        double cos = sight[0] * right[0] + sight[1] * right[1] + sight[2] * right[2];
        double sin = sight[0] * up[0] + sight[1] * up[1] + sight[2] * up[2];
        return new double[] {Math.toDegrees(yaw), Math.toDegrees(pitch), -Math.toDegrees(Math.atan2(sin, cos))};
    }

    /** Where the upper lid ends and the lower one begins at {@code x} across the view (0..1 down it), the eyes {@code k} shut. */
    public static double[] lids(double x, double k) {
        double bow = (2.0 * x - 1.0) * (2.0 * x - 1.0);
        double shut = Math.max(0.0, Math.min(1.0, k));
        double up = -0.12 + shut * 0.70 + 0.10 * bow * (1.0 - shut * 0.5);
        double low = 1.12 - shut * 0.48 - 0.10 * bow * (1.0 - shut * 0.5);
        return new double[] {up, low};
    }
}
