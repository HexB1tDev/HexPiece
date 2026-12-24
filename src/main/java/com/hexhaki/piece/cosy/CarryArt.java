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

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.npc.KissArt;

/** The hearts of a kiss given in the player's arms ({@link CarryScene}): up from the cheek it lands on, a few at a time. */
public final class CarryArt {
    static final double LIFE = 34.0;
    static final int HEARTS = 5;
    static final double FROM = 13.0;
    static final double EVERY = 4.5;

    private CarryArt() {
    }

    /** Draws them {@code t} ticks into the kiss, the moment being {@code c}, seen from {@code eye} ({@code own}: the player's own eyes), all in the scene's frame. */
    public static void draw(FireMesh.Sink to, double[] c, double t, boolean own, double[] eye, int seed) {
        double[] cheek = new double[3];
        if (own) {
            cheek[0] = -0.16;
            cheek[1] = 0.62;
            cheek[2] = 1.44;
        } else {
            CosyScene.body(c, CosyScene.ME, 4.6, -3.0, -2.0, cheek);
        }
        double size = own ? 0.55 : 1.0;
        double[] turned = new double[12];
        // (the hearts stand in a frame of their own: across, up, back)
        FireMesh.Sink up = (xyz, argb) -> {
            for (int i = 0; i < 4; i++) {
                turned[i * 3] = xyz[i * 3];
                turned[i * 3 + 1] = -xyz[i * 3 + 2];
                turned[i * 3 + 2] = xyz[i * 3 + 1];
            }
            to.quad(turned, argb);
        };
        for (int i = 0; i < HEARTS; i++) {
            double age = (t - FROM - i * EVERY) / LIFE;
            if (age <= 0.0 || age >= 1.0 || t >= CarryScene.KISS) {
                continue;
            }
            double side = (i & 1) == 0 ? 1.0 : -1.0;
            double x = cheek[0] + size * (side * (0.05 + 0.16 * FireMesh.rand(seed, i * 4 + 1)) * age + 0.03 * Math.sin(age * 8.0 + i));
            double u = cheek[1] + size * (0.10 + 0.14 * FireMesh.rand(seed, i * 4 + 2));
            double h = cheek[2] + size * (0.12 + (0.42 + 0.2 * FireMesh.rand(seed, i * 4 + 3)) * (1.0 - (1.0 - age) * (1.0 - age)));
            double grown = CosyScene.smooth(age / 0.18) * (1.0 - CosyScene.smooth((age - 0.62) / 0.38));
            double face = Math.atan2(x - eye[0], -u + eye[1]);
            KissArt.heart(up, x, h, -u, size * (0.055 + 0.025 * FireMesh.rand(seed, i * 4 + 4)) * grown, face + side * 0.5 * Math.sin(1.0 + age * 5.0),
                side * 0.2 * Math.sin(age * 9.0), 1.0);
        }
    }
}
