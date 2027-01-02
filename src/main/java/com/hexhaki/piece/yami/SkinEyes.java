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
 * Where the eyes are painted on a skin's face: every skin has them where its painter put them, one or two rows high, and a light in the wrong
 * place is a light on a cheek. Pure: client/yami/TremorEyes reads the face off the skin and keeps what is found.
 */
public final class SkinEyes {
    /** The face's side in pixels. */
    public static final int FACE = 8;
    /**
     * What {@link #of} tells of the eye on the left of the picture, in pixels from the face's left edge and from its top: its outer and its inner
     * edge, its upper and its lower one, and the left edge of its iris, a pixel wide. The other eye mirrors it.
     */
    public static final int OUTER = 0;
    public static final int INNER = 1;
    public static final int TOP = 2;
    public static final int LOW = 3;
    public static final int IRIS = 4;
    /** Where most skins have them. */
    private static final double[] MOST = {1.0, 3.0, 4.0, 5.0, 2.0};

    public static double[] usual() {
        return MOST.clone();
    }

    /** How far before the middle of the head its face is, and the brim a hat or a fringe is painted on (pixels, each a hair's breadth more). */
    public static final double BARE = 4.10;
    public static final double WORN = 4.60;

    /** How far out the light of {@code eyes} has to be to be seen: {@code over} is the hat's 8 by 8 pixels over the face, true where there is any. */
    public static double before(double[] eyes, boolean[] over) {
        for (int y = (int) eyes[TOP]; y < eyes[LOW]; y++) {
            for (int x = (int) eyes[OUTER]; x < eyes[INNER]; x++) {
                if (over[y * FACE + x] || over[y * FACE + FACE - 1 - x]) {
                    return WORN;
                }
            }
        }
        return BARE;
    }

    private SkinEyes() {
    }

    /** How much like the white of an eye {@code rgb} is (0 to 1): bright, and of hardly any colour. */
    private static double white(int rgb) {
        int r = rgb >> 16 & 255;
        int g = rgb >> 8 & 255;
        int b = rgb & 255;
        int most = Math.max(r, Math.max(g, b));
        int least = Math.min(r, Math.min(g, b));
        return most < 150 || most - least > 36 ? 0.0 : most / 255.0;
    }

    /**
     * Where the eyes are on {@code face}'s 8 by 8 pixels (rows from the top, {@code 0xRRGGBB}): the rows from the third down to the sixth where
     * both halves have a white the other mirrors, next to something darker. {@link #usual} where nothing looks like an eye.
     */
    public static double[] of(int[] face) {
        int first = -1;
        int last = -1;
        int column = -1;
        for (int y = 2; y <= 6; y++) {
            int at = -1;
            for (int x = 0; x < 4; x++) {
                double here = Math.min(white(face[y * FACE + x]), white(face[y * FACE + FACE - 1 - x]));
                boolean alone = here > 0.0 && (x < 3 && white(face[y * FACE + x + 1]) < here - 0.1 || x == 3);
                if (alone) {
                    at = x;
                }
            }
            if (at >= 0 && (first < 0 || last == y - 1 && at == column)) {
                first = first < 0 ? y : first;
                last = y;
                column = at;
            }
        }
        if (first < 0 || last - first > 2) {
            return usual();
        }
        // the white is the outer half of an eye, its pupil the inner; a white at the nose has it outside
        double outer = Math.min(2, column);
        return new double[] {outer, outer + 2.0, first, last + 1.0, column >= 3 ? 2.0 : column + 1.0};
    }
}
