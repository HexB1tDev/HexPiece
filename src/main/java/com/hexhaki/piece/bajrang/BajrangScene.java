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
package com.hexhaki.piece.bajrang;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gomu.GomuArm;

/**
 * The Bajrang Gun drawn whole at one moment (pure, previewable: tools/preview/BajrangShots; client/bajrang/BajrangFx draws it in the
 * world): the stretched right arm from the shoulder and the fist ({@link BajrangArt}) along {@link BajrangPath}, in the player's own
 * skin, the Armament coat over them as it spreads, the air torn round the fist on its way down and the blast where it lands ({@link
 * BajrangBlast}). Coordinates relative to the eye ({@code ex}, {@code ey}, {@code ez}).
 */
public final class BajrangScene {
    /** Past this distance from the eye (blocks, and this many of its radii more) the fist is drawn in its coarser mesh. */
    public static final double FINE = 70.0;
    static final double FINE_RADII = 5.0;

    private BajrangScene() {
    }

    /**
     * The coat's reach {@code t} ticks in: none until the keys come up, then spreading with every key hit ({@code shown}: the keys hit,
     * eased between hits), whole once the fist is thrown (in {@link BajrangClock#SNAP} ticks).
     */
    public static double coat(BajrangPath path, double t, double shown) {
        if (path.released() && t >= path.release) {
            double from = Math.min(1.0, 0.15 + 0.85 * path.hits / (double) BajrangClock.KEYS);
            return from + (1.0 - from) * BajrangClock.smooth((t - path.release) / BajrangClock.SNAP);
        }
        if (t < BajrangClock.KEYS_FROM - 6) {
            return 0.0;
        }
        // the first touch of the Haki as the keys come up, then a tenth more of the fist with every key
        double first = 0.15 * BajrangClock.smooth((t - (BajrangClock.KEYS_FROM - 6)) / 8.0);
        return Math.min(1.0, first + 0.85 * shown / BajrangClock.KEYS);
    }

    /** What it is drawn with: the player's skin's quads and its sleeve's (each null: not drawn), and the effects' (null: not drawn). */
    public record Out(GomuArm.Skin skin, GomuArm.Skin sleeve, boolean slim, FireMesh.Sink effects) {
    }

    /**
     * Draws it {@code t} ticks in: {@code shown} keys hit (eased), {@code rim} the Ryou's colour (0: Armament alone), {@code seed} its
     * effects' seed.
     */
    public static void draw(Out out, BajrangPath path, double t, double shown, int rim, int seed, double ex, double ey, double ez) {
        double[] s = new double[3];
        double[] c = new double[3];
        double[] f = new double[3];
        double[] u = new double[3];
        double r = path.radius(t, shown);
        double a = path.angle(t);
        path.shoulder(t, s);
        path.fist(t, r, c);
        path.way(a, f);
        path.back(a, u);
        double coat = coat(path, t, shown);
        // the arm (straight, or bowed over the front) runs into the middle of the wrist's rounded end, a little thinner than the wrist so
        // it never shows through the hand
        double dx = c[0] - ex;
        double dy = c[1] - ey;
        double dz = c[2] - ez;
        boolean fine = dx * dx + dy * dy + dz * dz < (FINE + FINE_RADII * r) * (FINE + FINE_RADII * r);
        double[] curve = new double[8];
        path.curve(t, r, curve);
        double wrist = 0.88 * BajrangHand.WRIST_RADIUS * r;
        BajrangHand.Mesh mesh = BajrangHand.mesh(fine);
        for (int layer = 0; layer < 2; layer++) {
            GomuArm.Skin skin = layer == 0 ? out.skin : out.sleeve;
            if (skin != null) {
                BajrangArt.arm(null, skin, out.slim, layer == 1, s[0] - ex, s[1] - ey, s[2] - ez, path.fx, path.fz, curve, wrist, coat, 0);
                if (coat < 1.0) {
                    BajrangArt.skin(skin, dx, dy, dz, f, u, r, out.slim, layer == 1, mesh);
                }
            }
        }
        FireMesh.Sink sink = out.effects;
        if (sink == null) {
            return;
        }
        BajrangArt.arm(sink, null, false, false, s[0] - ex, s[1] - ey, s[2] - ez, path.fx, path.fz, curve, wrist, coat, rim);
        BajrangArt.coat(sink, dx, dy, dz, f, u, r, coat, rim, mesh);
        if (!path.released()) {
            return;
        }
        double age = t - path.landed();
        if (age >= 0.0) {
            if (age < BajrangBlast.LIFE) {
                double radius = BajrangClock.blast(path.size(), path.power);
                BajrangBlast.draw(sink, path.landX() - ex, path.ground - ey, path.landZ() - ez, radius, age, path.power, rim, seed, path.sea);
            }
        } else if (t > path.release + BajrangClock.windup(path.power) + BajrangClock.TURN * 0.7) {
            BajrangBlast.dive(sink, dx, dy, dz, r, t, seed);
        }
    }
}
