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

import com.hexhaki.piece.duo.Duo;
import com.hexhaki.piece.duo.DuoMove;

/**
 * The camera of two at a ship's decoration (pure): from the open side of them, where both faces and what is in their hands are seen; a little
 * nearer for a kiss or a word in the ear. In a cabin the walls are near, so it begins from whichever of the ways round them has the most
 * room ({@link #WAYS}, client/cosy/DuoFx measures it), and the mouse turns it from there.
 */
public final class DuoView {
    public static final double FOV = 46.0;
    static final double DISTANCE = 3.1;
    /** Nearer than this it is no view of two any more. */
    public static final double NEAREST = 1.1;

    private DuoView() {
    }

    /** The ways it can begin from, the best one first: degrees from the way the player faces, toward the partner's open side. */
    public static double[] ways(Duo scene, int side) {
        double[] out = switch (scene.stance) {
            case FACE -> new double[] {92.0, 72.0, 112.0, 55.0, 128.0, 38.0, 145.0, -90.0, -60.0, -120.0};
            case BEHIND -> new double[] {50.0, -50.0, 68.0, -68.0, 88.0, -88.0, 34.0, -34.0, 112.0, -112.0};
            default -> new double[] {16.0, -14.0, 38.0, -36.0, 58.0, -58.0, 82.0, -82.0};
        };
        for (int i = 0; i < out.length; i++) {
            out[i] *= side;
        }
        return out;
    }

    /** What a way is worth: how much of the distance is free there, less a little for every one it is after. */
    public static double worth(double free, int order) {
        return Math.min(DISTANCE, free) - 0.14 * order;
    }

    public static double distance() {
        return DISTANCE;
    }

    /**
     * Into {@code out}: the way from the two of them to the camera (degrees, turning as a player's yaw does), how far down it looks
     * (degrees), how far off it is and how high over their feet it looks at (blocks). {@code facing}: the player's yaw in the scene;
     * {@code way}: which of {@link #ways} it began from; {@code k}: how far they are in {@code move}; {@code turned}, {@code tipped}: the mouse's.
     */
    public static double[] at(Duo scene, double facing, double way, double time, DuoMove move, double k, double turned, double tipped, double[] out) {
        boolean low = scene.stance == Duo.Stance.SEATED;
        double off = low ? 2.7 : DISTANCE;
        double high = low ? 0.52 : 1.06;
        double down = low ? 13.0 : 7.0;
        if (move.near()) {
            off += k * ((low ? 2.2 : 2.3) - off);
            high += k * ((low ? 0.58 : 1.18) - high);
        }
        out[0] = facing + way + 2.5 * Math.sin(time * 0.013) + turned;
        out[1] = Math.max(-12.0, Math.min(65.0, down + tipped));
        out[2] = off;
        out[3] = high;
        return out;
    }
}
