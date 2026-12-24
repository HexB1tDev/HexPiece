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
package com.hexhaki.piece.npc;

/**
 * Written by tools/face_table.py (never by hand): where the bare cheeks of every look are, as its pictures have them. A row a look: how far
 * down the face its eyes end (the model's pixels, 0 its top, 8 its chin), then where the cheek on its right begins and ends (from the middle
 * of the face, -4 to 4) and the one on its left; nothing where hair hangs over it.
 */
public final class FaceTable {
    private static final float[][] CIVILIAN = {
        {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {5.5F, 0.0F, 0.0F, 0.0F, 0.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {5.5F, 0.0F, 0.0F, 0.0F, 0.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {5.5F, -3.0F, -1.0F, 1.0F, 3.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {5.5F, -3.0F, -1.0F, 1.0F, 3.0F}, {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {5.5F, -3.5F, -1.5F, 1.5F, 3.5F},
        {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {5.5F, 0.0F, 0.0F, 0.0F, 0.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {5.5F, 0.0F, 0.0F, 0.0F, 0.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.5F, -0.5F, 0.5F, 2.5F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -3.0F, -1.0F, 1.0F, 3.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.5F, -0.5F, 0.5F, 2.5F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {7.0F, -2.0F, -0.5F, 0.5F, 2.0F},
    };
    private static final float[][] MARINE = {
        {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {5.5F, -3.0F, -1.0F, 1.0F, 3.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {5.5F, 0.0F, 0.0F, 0.0F, 0.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {5.5F, -3.5F, -1.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
    };
    private static final float[][] PIRATE = {
        {5.5F, -3.5F, -1.5F, 0.5F, 2.0F}, {5.5F, -3.5F, -1.5F, 1.5F, 3.5F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {5.5F, -3.0F, -1.0F, 1.0F, 3.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {5.5F, 0.0F, 0.0F, 0.0F, 0.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
        {5.5F, 0.0F, 0.0F, 1.5F, 3.5F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F}, {5.5F, 0.0F, 0.0F, 0.0F, 0.0F}, {6.5F, -2.0F, -0.5F, 0.5F, 2.0F},
    };
    /** Of a face that is none of these. */
    public static final float[] PLAIN = {6.0F, -3.5F, -1.5F, 1.5F, 3.5F};

    private FaceTable() {
    }

    /** The cheeks of a townsperson's look. */
    public static float[] civilian(int look) {
        return CIVILIAN[Math.floorMod(look, CIVILIAN.length)];
    }

    /** ... and of a fighter's. */
    public static float[] fighter(boolean marine, int look) {
        float[][] own = marine ? MARINE : PIRATE;
        return own[Math.floorMod(look, own.length)];
    }
}
