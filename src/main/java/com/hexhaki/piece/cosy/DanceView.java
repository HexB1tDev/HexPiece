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

import com.hexhaki.piece.dance.DanceMove;

/**
 * Where a dance is seen from (pure): always from outside, going slowly round the couple while they turn, nearer when they are close, and
 * for a dip and the last kiss from the side their faces are on. The mouse turns it wherever the player likes.
 */
public final class DanceView {
    /** How fast it goes round by itself (degrees a tick). */
    static final double DRIFT = 0.16;
    /** From the way the player faces to where it stands first. */
    static final double FIRST = 62.0;
    /** ... and to where a dip is seen best from. */
    static final double DIPPED = -48.0;
    /** How much of the way to their side it goes when they are close. */
    static final double SIDE = 0.92;
    public static final double FOV = 50.0;
    static final double DISTANCE = 3.7;

    private DanceView() {
    }

    /**
     * Into {@code out}: the way from the couple to the camera (degrees, turning as a player's yaw does), how far down it looks (degrees), how
     * far off it is and how high above their feet it looks at (blocks). {@code time}: ticks into the dance; {@code start}, {@code facing}:
     * the player's yaw as it began and now; {@code k}: how far they are in {@code move}; {@code turned}, {@code tipped}: the mouse's.
     */
    public static double[] at(double time, double start, double facing, DanceMove move, double k, double turned, double tipped, double[] out) {
        double way = start + FIRST + DRIFT * time;
        double off = DISTANCE;
        double high = 0.74; // (the screen's own band is over the ground at their feet)
        double down = 9.0;
        switch (move) {
            case DIP, FINALE -> {
                way += k * Math.IEEEremainder(facing + DIPPED - way, 360.0);
                off += k * ((move == DanceMove.FINALE ? 2.8 : 3.0) - off);
                high += k * (0.80 - high);
                down += k * (14.0 - down);
            }
            case CLOSE -> {
                // both of their faces, from whichever side is nearer
                double left = Math.IEEEremainder(facing - 90.0 - way, 360.0);
                double right = Math.IEEEremainder(facing + 90.0 - way, 360.0);
                way += k * SIDE * (Math.abs(left) < Math.abs(right) ? left : right);
                off += k * (2.9 - off);
                high += k * (0.98 - high);
                down += k * (5.0 - down);
            }
            case LIFT -> {
                off += k * (4.1 - off);
                high += k * (1.0 - high);
                down += k * (2.0 - down);
            }
            default -> {
            }
        }
        out[0] = way + turned;
        out[1] = Math.max(-12.0, Math.min(65.0, down + tipped));
        out[2] = off;
        out[3] = high;
        return out;
    }
}
