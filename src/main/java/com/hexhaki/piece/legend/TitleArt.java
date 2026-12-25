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
package com.hexhaki.piece.legend;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * How a title is written: letters of its metal, lit from above and in shade below, a gleam passing over them now and then; on either side
 * the metal's mark (tools/title_marks.py: a bronze clasp, silver wings, a laurel of gold, crimson horns, the wings of a legend), its stones
 * and sparks in a colour of their own. Crimson glows from below like embers, a legend's colours drift. Pure: the game's tag
 * (client/legend/TitleTag), the log's page and the previews all ask here. Measured in the letters' own pixels, from the title's middle.
 */
public final class TitleArt {
    /** The picture of the marks: a row a metal; the mark, then its stones. */
    public static final String MARKS = "hexhaki:textures/piece/title_marks.png";
    /** A mark's size, and the room between it and the letters. */
    public static final int WIDE = 24;
    public static final int TALL = 16;
    public static final int GAP = 2;
    /** A letter's height, without what hangs below the line; and where the middle of the marks is over the letters' top. */
    public static final double LETTER = 7.0;
    public static final double MIDDLE = 3.0;
    /** The dark round the letters. */
    public static final int RIM = 0xE6100C16;

    /** The light above, the metal itself over and under its middle, the shade below. */
    private static final int[][] METAL = {{0xFFE2C0, 0xE0A06A, 0xC4824A, 0x8E5228}, {0xFFFFFF, 0xDCE6F2, 0xAFC0D6, 0x7488A6}, {0xFFFBD2, 0xFFDC62, 0xF7B42A, 0xB86A0C},
        {0xFFD9C4, 0xFF6A70, 0xEC3A56, 0xB81A3E}, {0xFFFFFF, 0xDDB8FF, 0xA67CFF, 0x7450F0}};
    private static final int[] STONE = {0xFFFFFF, 0x8CDCFF, 0xFF4654, 0xFFC04A, 0x8CF4FF};

    private TitleArt() {
    }

    /** How large it is beside the name under it. */
    public static double size(Titles.Metal m) {
        return switch (m) {
            case BRONZE, SILVER -> 1.0;
            case GOLD -> 1.08;
            case CRIMSON -> 1.14;
            case LEGEND -> 1.22;
        };
    }

    /** The seconds between two gleams, and how long one takes to pass (none for bronze). */
    private static double every(Titles.Metal m) {
        return switch (m) {
            case BRONZE -> 0.0;
            case SILVER -> 7.0;
            case GOLD -> 5.0;
            case CRIMSON -> 4.5;
            case LEGEND -> 3.6;
        };
    }

    /**
     * The colour (RGB) at {@code x} from the middle and {@code v} down (0 the letters' top, 1 their foot; a mark goes past both) of a title
     * {@code wide} with its marks, at {@code t} seconds.
     */
    public static int colour(Titles.Metal m, double x, double v, double wide, double t) {
        int[] c = METAL[m.ordinal()];
        double k = Math.max(0.0, Math.min(1.0, v));
        int rgb = k < 0.5 ? FireMesh.mix(c[0], c[1], k * 2.0) : FireMesh.mix(c[2], c[3], k * 2.0 - 1.0);
        if (m == Titles.Metal.CRIMSON) { // embers under it
            rgb = FireMesh.mix(rgb, 0xFF8A3A, k * (0.3 + 0.3 * Math.sin(t * 2.6 + x * 0.09) * Math.sin(t * 1.7 - x * 0.05)));
        } else if (m == Titles.Metal.LEGEND) { // from violet to the blue of deep ice and back
            double drift = 0.5 + 0.5 * Math.sin(t * 0.9 - x * 0.05);
            rgb = FireMesh.mix(rgb, k < 0.5 ? 0xA8F0FF : 0x4A8CFF, drift * 0.62);
        }
        double every = every(m);
        if (every > 0.0) {
            double at = (t / every - Math.floor(t / every)) * every / 0.9; // it passes in nine tenths of a second
            double off = x - v * 2.5 - (at - 0.5) * (wide + 24.0);
            rgb = FireMesh.mix(rgb, 0xFFFFFF, at > 1.0 ? 0.0 : 0.9 * Math.exp(-off * off / 40.0));
        }
        return rgb;
    }

    /** The colour (ARGB) of a mark's stones and sparks: they breathe. */
    public static int stone(Titles.Metal m, double t) {
        double beat = 0.5 + 0.5 * Math.sin(t * (m == Titles.Metal.LEGEND ? 3.1 : 1.9));
        return (int) Math.round(255 * (0.72 + 0.28 * beat)) << 24 | FireMesh.mix(STONE[m.ordinal()], 0xFFFFFF, 0.35 * beat * beat);
    }

    /** The whole title's width, {@code letters} of it words. */
    public static double wide(double letters) {
        return letters + 2 * (GAP + WIDE);
    }
}
