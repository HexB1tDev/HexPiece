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
package com.hexhaki.piece.gear;

import com.hexhaki.devilfruit.data.GearCloudShape;
import java.util.List;

/**
 * Gear 5's cloud ribbon: the one great arch over the shoulders and behind the head. The original's shape held a second, thinner strand
 * inside it, down the middle of the back; patch/PiecePatch has the ribbon's drawing (GearCloudLayer) take its strands from here, without it.
 */
public final class NikaRibbon {
    private NikaRibbon() {
    }

    public static List<GearCloudShape.Strand> build(float presence, float flow, float driftX, float driftY, float driftZ) {
        List<GearCloudShape.Strand> all = GearCloudShape.build(presence, flow, driftX, driftY, driftZ);
        return all.size() > 1 ? all.subList(0, 1) : all;
    }
}
