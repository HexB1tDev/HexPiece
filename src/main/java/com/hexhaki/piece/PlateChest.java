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
package com.hexhaki.piece;

/**
 * The front of a chestplate on a woman (pure): hammered out over her bust, so that iron, gold, diamond, netherite or leather keeps the figure
 * it is worn on. The plate stays the game's own flat box; only the faces of its front are cut where the bust's shape changes and stand out
 * from it there. A face of the front is known by its paint on an armour's sheet (64 by 32), and is moved along its own facing, so it is right
 * in every pose and on a bent torso.
 */
public final class PlateChest {
    /** How much of the bust's own depth the plate stands out: metal lies closer than cloth. */
    public static final float FULL = 0.85F;
    /** The chestplate's box stands this far out of the body (model pixels). */
    static final double GROWN = 1.01;
    /** Where on an armour's sheet the front of the torso is painted (texels): its left edge, its top, its breadth, its height. */
    private static final int LEFT = 20;
    private static final int TOP = 20;
    private static final int WIDE = 8;
    private static final int TALL = 12;

    private PlateChest() {
    }

    /** How far out (of the bust's depth) the plate is at {@code across} (texels from its middle) and {@code down} (texels from its top): 0 along its edges. */
    public static double out(double across, double down) {
        double y = down * (12.0 + 2.0 * GROWN) / 12.0 - GROWN;
        double edge = FemaleBody.BUST_ACROSS[0][1];
        return FemaleBody.bustAt((float) y, 0.0F) * Math.max(0.0, (FemaleBody.bustAcross((float) across) - edge) / (1.0 - edge));
    }

    /** ... in model pixels, on a woman with a bust {@code size} full. */
    public static double pixels(double across, double down, double size) {
        return out(across, down) * (FemaleBody.BUST_FRONT - FemaleBody.BUST_OUT) * size * FULL;
    }

    /** Where on the plate's front the corners painted from {@code uv} (0 to 1 over the sheet) are: across, down (texels) of each; null: not on its front. */
    public static double[][] front(double[][] uv) {
        double[][] at = new double[4][2];
        for (int i = 0; i < 4; i++) {
            double u = uv[i][0] * 64.0 - LEFT;
            double v = uv[i][1] * 32.0 - TOP;
            if (u < -0.01 || u > WIDE + 0.01 || v < -0.01 || v > TALL + 0.01) {
                return null;
            }
            at[i][0] = u - WIDE / 2.0;
            at[i][1] = v;
        }
        // (a face seen edge on the sheet's row or column has no breadth or no height there: one of another side that only ends at the front's edge)
        double breadth = Math.max(Math.abs(at[1][0] - at[0][0]), Math.abs(at[3][0] - at[0][0]));
        double height = Math.max(Math.abs(at[1][1] - at[0][1]), Math.abs(at[3][1] - at[0][1]));
        return breadth < 0.01 || height < 0.01 ? null : at;
    }

    /**
     * How far along a face from its first corner to its second ({@code second} true) or to its last, both {@code at} on the plate, it is cut:
     * wherever the shape changes between them, and at both ends (0 and 1).
     */
    public static double[] cuts(double[][] at, boolean second) {
        double[] from = at[0];
        double[] to = at[second ? 1 : 3];
        boolean across = Math.abs(to[0] - from[0]) >= Math.abs(to[1] - from[1]);
        float[][] shape = across ? FemaleBody.BUST_ACROSS : FemaleBody.bustProfile(0.0F);
        double begin = across ? from[0] : from[1];
        double span = (across ? to[0] : to[1]) - begin;
        double[] out = new double[shape.length + 2];
        int n = 1;
        for (int k = 0; k < shape.length; k++) {
            double y = shape[span > 0 ? k : shape.length - 1 - k][0];
            double t = ((across ? y : (y + GROWN) * 12.0 / (12.0 + 2.0 * GROWN)) - begin) / span;
            if (t > out[n - 1] + 1.0E-3 && t < 1.0 - 1.0E-3) {
                out[n++] = t;
            }
        }
        out[n++] = 1.0;
        return java.util.Arrays.copyOf(out, n);
    }

    /** Whether any of the face at {@code at} stands out at all. */
    public static boolean rises(double[][] at) {
        double low = Double.MAX_VALUE;
        double high = -Double.MAX_VALUE;
        for (double[] c : at) {
            double y = c[1] * (12.0 + 2.0 * GROWN) / 12.0 - GROWN;
            low = Math.min(low, y);
            high = Math.max(high, y);
        }
        return high > FemaleBody.BUST_TOP && low < FemaleBody.BUST_BOTTOM;
    }
}
