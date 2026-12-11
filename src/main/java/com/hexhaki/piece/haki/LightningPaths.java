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
package com.hexhaki.piece.haki;

import com.hexhaki.gameplay.ConquerorLightningPath;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

/**
 * 2.1.1: the body of {@code ConquerorLightningPath.generate} (the patch makes the original a straight call here). Used by the server for
 * the charge's contact stuns and by every client for the bolts it draws; the shapes are {@link ConquerorBolts}'.
 */
public final class LightningPaths {
    private LightningPaths() {
    }

    public static List<ConquerorLightningPath.Bolt> generate(float charge, int mastery, long seed, boolean dome) {
        double radius = ConquerorLightningPath.radius(mastery, ConquerorBolts.clampCharge(charge));
        List<double[]> shapes = ConquerorBolts.generate(charge, mastery, seed, dome, radius);
        List<ConquerorLightningPath.Bolt> bolts = new ArrayList<>(shapes.size());
        for (double[] shape : shapes) {
            List<Vec3> points = new ArrayList<>(shape.length / 3);
            for (int i = 0; i + 2 < shape.length; i += 3) {
                points.add(new Vec3(shape[i], shape[i + 1], shape[i + 2]));
            }
            bolts.add(new ConquerorLightningPath.Bolt(points));
        }
        return bolts;
    }
}
