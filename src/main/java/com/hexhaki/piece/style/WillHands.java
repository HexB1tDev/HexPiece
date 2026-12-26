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
package com.hexhaki.piece.style;

/**
 * The first-person hand in the Conqueror's Haki of each will (tools/will_anims.py's clips, haki/WillClips): held, let go, tapped. Pure; the
 * tracks are {@link HandMoves}'s: rows of {tick, dx, dy, dz, pitch, yaw, roll}. A release begins where the hold left the hand.
 */
final class WillHands {
    // the holds, and how hard each trembles: a fist laid on the heart; pressed to the other fist; folded in the other arm; hung on its strings,
    // tugged up four times; gone behind the head; clutching the temple at the edge of sight; opening, palm up
    private static final double[] HEART = {-0.24, 0.05, 0.02, 6, 40, 10};
    private static final double[] PRESSED = {-0.26, 0.09, -0.1, 4, 46, 0};
    private static final double[] FOLDED = {-0.24, 0.02, 0.0, -2, 52, 8};
    private static final double[] HUNG = {0.08, 0.2, -0.08, -46, -8, -12};
    private static final double[] BEHIND = {0.9, 0.24, 0.35, 24, -40, -10};
    private static final double[] CLUTCH = {0.13, 0.2, 0.16, 38, 16, -14};
    private static final double[] OPEN = {0.2, 0.08, -0.14, 12, -36, -34};

    private static final double[][] GOOD = {at(0), at(6, HEART), at(160, HEART)};
    private static final double[][] STRENGTH = {at(0), at(8, -0.26, 0.0, -0.06, -4, 46, 0), at(160, PRESSED)};
    private static final double[][] KING = {at(0), at(9, FOLDED), at(160, FOLDED)};
    private static final double[][] CONTROL = {at(0), at(9, 0.05, -0.02, -0.02, -34, -4, -8), at(34, 0.05, -0.02, -0.02, -34, -4, -8),
        at(36, 0.06, 0.07, -0.04, -28, -4, -8), at(41, 0.06, 0.05, -0.04, -42, -5, -9), at(66, 0.06, 0.05, -0.04, -40, -5, -9),
        at(68, 0.07, 0.12, -0.06, -28, -6, -10), at(73, 0.07, 0.1, -0.06, -44, -6, -10), at(98, 0.07, 0.1, -0.06, -42, -6, -10),
        at(100, 0.07, 0.17, -0.07, -30, -7, -11), at(105, 0.07, 0.15, -0.07, -46, -7, -11), at(130, 0.07, 0.15, -0.07, -44, -7, -11),
        at(132, 0.08, 0.22, -0.08, -32, -8, -12), at(138, HUNG)};
    private static final double[][] FREEDOM = {at(0), at(5, 0.24, 0.14, -0.02, 28, -24, -14), at(12, BEHIND)};
    private static final double[][] FURY = {at(0), at(7, CLUTCH), at(160, 0.11, 0.22, 0.14, 40, 18, -14)};
    private static final double[][] AMBITION = {at(0), at(8, 0.02, -0.07, -0.1, -8, -4, -8), at(160, OPEN)};

    // let go: drawn in by 2, out at 5, held, let down
    private static final double[][] GOOD_GO = let(HEART, new double[] {0.05, -0.04, 0.1, -6, -4, 0}, new double[] {-0.16, 0.09, -0.42, 10, 12, 0});
    private static final double[][] STRENGTH_GO = let(PRESSED, new double[] {-0.28, 0.03, 0.0, -6, 48, 0}, new double[] {0.2, 0.16, 0.0, 32, -18, -16});
    private static final double[][] KING_GO = let(FOLDED, new double[] {-0.26, -0.06, 0.0, -4, 52, 6}, new double[] {0.24, 0.02, -0.2, -2, -36, -10});
    private static final double[][] CONTROL_GO = {at(0, HUNG), at(2, 0.03, 0.22, -0.02, 14, 0, -4), at(5, -0.06, 0.1, -0.3, -6, 6, 0),
        at(9, -0.06, 0.13, -0.29, 8, 6, 0), at(13, -0.06, 0.09, -0.3, -14, 6, 0), at(17, -0.05, 0.0, -0.22, -8, 6, 0),
        at(30, -0.05, -0.01, -0.21, -8, 6, 0), at(48, 0, 0, 0, 0, 0, 0)};
    private static final double[][] FREEDOM_GO = let(BEHIND, new double[] {0.34, 0.0, 0.08, 6, -24, -10}, new double[] {0.1, 0.25, -0.06, 42, -12, -16});
    private static final double[][] FURY_GO = let(CLUTCH, new double[] {0.08, 0.16, 0.08, 30, 18, -8}, new double[] {0.18, -0.24, 0.08, -26, -16, -12});
    private static final double[][] AMBITION_GO = {at(0, OPEN), at(2, 0.28, 0.06, 0.0, 4, -42, -30), at(5, -0.02, 0.24, -0.18, 40, 6, 0),
        at(13, -0.02, 0.25, -0.18, 41, 6, 0), at(17, -0.16, 0.05, -0.08, 14, 30, 0), at(34, -0.16, 0.05, -0.08, 14, 30, 0), at(50, 0, 0, 0, 0, 0, 0)};

    // tapped: gathered by 5, out at 9 (the will let out on 8), held, let down
    private static final double[][] GOOD_TAP = tap(new double[] {0.05, -0.04, 0.1, -6, -4, 0}, new double[] {-0.16, 0.1, -0.42, 12, 12, 0});
    private static final double[][] STRENGTH_TAP = tap(new double[] {0.22, 0.05, 0.0, 0, -32, -14}, new double[] {-0.27, 0.07, -0.1, 2, 46, 0});
    private static final double[][] KING_TAP = tap(new double[] {-0.22, 0.02, 0.0, 0, 46, 6}, new double[] {0.17, -0.01, -0.24, -4, -28, -8});
    private static final double[][] CONTROL_TAP = {at(0), at(5, 0.05, 0.16, -0.08, -44, -4, -8), at(7, 0.05, 0.16, -0.08, -44, -4, -8),
        at(9, -0.08, 0.1, -0.32, 18, 8, 0), at(14, -0.07, 0.07, -0.3, -12, 8, 0), at(22, -0.07, 0.07, -0.3, -12, 8, 0), at(35, 0, 0, 0, 0, 0, 0)};
    private static final double[][] FREEDOM_TAP = tap(new double[] {-0.1, 0.2, 0.06, 34, 28, 8}, new double[] {0.1, 0.2, -0.16, 30, -16, -14});
    private static final double[][] FURY_TAP = tap(new double[] {-0.26, 0.07, 0.0, 8, 44, 10}, new double[] {0.3, 0.05, -0.08, 0, -42, -26});
    private static final double[][] AMBITION_TAP = {at(0), at(5, 0.04, -0.05, 0.08, -8, 0, 0), at(7, 0.04, -0.05, 0.08, -8, 0, 0),
        at(9, -0.14, 0.09, -0.42, 10, 10, 0), at(15, -0.15, 0.05, -0.12, 16, 24, 0), at(22, -0.15, 0.05, -0.12, 16, 24, 0), at(35, 0, 0, 0, 0, 0, 0)};
    static final double[][] NOBODY_TAP = tap(new double[] {0.02, -0.05, 0.05, -6, 0, 0}, new double[] {0.09, -0.01, 0.03, -2, -12, -10});

    private WillHands() {
    }

    private static double[] at(double tick, double... six) {
        double[] row = new double[7];
        row[0] = tick;
        System.arraycopy(six, 0, row, 1, six.length);
        return row;
    }

    private static double[][] let(double[] held, double[] drawn, double[] out) {
        return new double[][] {at(0, held), at(2, drawn), at(5, out), at(26, out), at(44, 0, 0, 0, 0, 0, 0)};
    }

    private static double[][] tap(double[] ready, double[] out) {
        return new double[][] {at(0), at(5, ready), at(7, ready), at(9, out), at(22, out), at(35, 0, 0, 0, 0, 0, 0)};
    }

    static HandMoves.Move move(String clip) {
        return switch (clip) {
            case "will_good_charge" -> new HandMoves.Move(GOOD, 0.4);
            case "will_strength_charge" -> new HandMoves.Move(STRENGTH, 2.0);
            case "will_king_charge" -> new HandMoves.Move(KING, 0);
            case "will_control_charge" -> new HandMoves.Move(CONTROL, 0);
            case "will_freedom_charge" -> new HandMoves.Move(FREEDOM, 0);
            case "will_fury_charge" -> new HandMoves.Move(FURY, 2.6);
            case "will_ambition_charge" -> new HandMoves.Move(AMBITION, 0.4);
            case "will_good_release", "will_good_burst" -> new HandMoves.Move(GOOD_GO, 0);
            case "will_strength_release", "will_strength_burst" -> new HandMoves.Move(STRENGTH_GO, 0);
            case "will_king_release", "will_king_burst" -> new HandMoves.Move(KING_GO, 0);
            case "will_control_release", "will_control_burst" -> new HandMoves.Move(CONTROL_GO, 0);
            case "will_freedom_release", "will_freedom_burst" -> new HandMoves.Move(FREEDOM_GO, 0);
            case "will_fury_release", "will_fury_burst" -> new HandMoves.Move(FURY_GO, 0);
            case "will_ambition_release", "will_ambition_burst" -> new HandMoves.Move(AMBITION_GO, 0);
            case "will_good_tap" -> new HandMoves.Move(GOOD_TAP, 0);
            case "will_strength_tap" -> new HandMoves.Move(STRENGTH_TAP, 0);
            case "will_king_tap" -> new HandMoves.Move(KING_TAP, 0);
            case "will_control_tap" -> new HandMoves.Move(CONTROL_TAP, 0);
            case "will_freedom_tap" -> new HandMoves.Move(FREEDOM_TAP, 0);
            case "will_fury_tap" -> new HandMoves.Move(FURY_TAP, 0);
            case "will_ambition_tap" -> new HandMoves.Move(AMBITION_TAP, 0);
            default -> null;
        };
    }
}
