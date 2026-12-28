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
package com.hexhaki.piece.jewel;

import com.hexhaki.piece.armor.ClothDrape;
import com.hexhaki.piece.armor.ClothGeo;

/**
 * All that somebody wears, laid on them as they are posed this frame (pure): the game (client/jewel/JewelLayer), the previews and the tests lay it
 * with this. A part that is left out of the frame, because a power has taken its place, takes its jewels with it.
 */
public final class Worn {
    /** How far a helmet stands off the head, and Grand Fleet cloth off the chest (model pixels). */
    public static final double HELMET = 0.7;
    public static final double CLOTH = 1.0;

    private Worn() {
    }

    /** The bit of {@code place} in what {@link #lay} is told to leave out. */
    public static int bit(Wear place) {
        return 1 << place.ordinal();
    }

    /**
     * {@code worn} ({@link Wear#pack}) into {@code to}, in the model's own frame (model pixels), without the places of {@code but}: on a body posed
     * {@code pose}, its head posed {@code head} (as ClothDrape.Pose.part has a part; null: not in the frame) with something {@code hat} thick on it,
     * the necklace on {@code chest}; {@code down}: which way is down, in the model's frame.
     */
    public static void lay(int worn, int but, ClothDrape.Pose pose, float[] head, double hat, WornArt.Chest chest, double[] down, JewelMesh.Sink to) {
        ClothDrape.Way skull = null;
        for (Wear place : Wear.values()) {
            Jewel jewel = (but & bit(place)) != 0 ? null : Wear.at(worn, place);
            if (jewel == null) {
                continue;
            }
            switch (place) {
                case HEAD, EARS -> {
                    if (head == null) {
                        continue;
                    }
                    skull = skull == null ? new ClothDrape.Way(pose, head) : skull;
                    (place == Wear.HEAD ? JewelMesh.head(jewel, hat) : JewelMesh.ears(jewel, skull.into(down[0], down[1], down[2]), hat)).lay(skull, to);
                }
                case NECK -> {
                    if (!pose.hidden[ClothGeo.BODY]) {
                        JewelMesh.neck(jewel, chest).lay(new ClothDrape.Way(pose, ClothGeo.BODY), to);
                    }
                }
                default -> {
                    boolean right = place != Wear.LEFT_HAND;
                    int arm = right ? ClothGeo.RIGHT_ARM : ClothGeo.LEFT_ARM;
                    if (!pose.hidden[arm]) {
                        JewelMesh.arm(jewel, place, right, pose.slim).lay(new ClothDrape.Way(pose, arm), to);
                    }
                }
            }
        }
    }
}
