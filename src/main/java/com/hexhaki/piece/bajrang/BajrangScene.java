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

/**
 * The Bajrang Gun drawn whole at one moment (pure, previewable: tools/preview/BajrangShots; client/bajrang/BajrangFx draws it in the
 * world): the stretched right arm from the shoulder, the fist ({@link BajrangArt}) along {@link BajrangPath}, the air torn round it on
 * its way down and the blast where it lands ({@link BajrangBlast}). Coordinates relative to the eye ({@code ex}, {@code ey}, {@code ez}).
 */
public final class BajrangScene {
    /** Past this distance from the eye (blocks) the fist is drawn in its coarser mesh. */
    public static final double FINE = 70.0;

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

    /**
     * How far the forearm is turned in from the back of the hand facing the swing's outside (radians): a little while it is held up, so
     * the camera in front on the right sees the thumb wrapped over the fingers, and a little more by the end of the arm's turn down, so
     * the low camera on the right sees the knuckles' row and the thumb as the fist sinks.
     */
    static final double TWIST = -0.6;
    static final double TWIST_DOWN = -0.8;

    /** The forearm's turn {@code t} ticks in. */
    static double twist(BajrangPath path, double t) {
        if (!path.released()) {
            return TWIST;
        }
        double from = path.release + BajrangClock.windup(path.power);
        return TWIST + (TWIST_DOWN - TWIST) * BajrangClock.smooth((t - from) / BajrangClock.TURN);
    }

    /**
     * Draws it {@code t} ticks in: {@code shown} keys hit (eased), {@code rim} the Ryou's colour (0: Armament alone), {@code seed} its
     * effects' seed. Returns the fist's middle and radius in {@code fistOut} (x, y, z, r; world).
     */
    public static void draw(FireMesh.Sink sink, BajrangPath path, double t, double shown, int rim, int seed, double ex, double ey, double ez,
                            double[] fistOut) {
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
        // the forearm turned in a little, so the cutscene's camera (in front, on the right) sees the thumb wrapped over the fingers
        double tx = f[1] * u[2] - f[2] * u[1];
        double ty = f[2] * u[0] - f[0] * u[2];
        double tz = f[0] * u[1] - f[1] * u[0];
        double twist = twist(path, t);
        double ct = Math.cos(twist);
        double st = Math.sin(twist);
        u[0] = u[0] * ct + tx * st;
        u[1] = u[1] * ct + ty * st;
        u[2] = u[2] * ct + tz * st;
        if (fistOut != null) {
            fistOut[0] = c[0];
            fistOut[1] = c[1];
            fistOut[2] = c[2];
            fistOut[3] = r;
        }
        double coat = coat(path, t, shown);
        // the arm (straight, or arched up and over) runs into the middle of the wrist's rounded end, a little thinner than the wrist so
        // it never shows through the hand
        double dx = c[0] - ex;
        double dy = c[1] - ey;
        double dz = c[2] - ez;
        boolean fine = dx * dx + dy * dy + dz * dz < (FINE + r) * (FINE + r);
        double a0 = path.start(t);
        BajrangArt.arm(sink, s[0] - ex, s[1] - ey, s[2] - ez, path.fx, path.fz, a0, a - a0, path.length(t, r),
            0.88 * BajrangHand.WRIST_RADIUS * r, coat, rim);
        BajrangArt.fist(sink, dx, dy, dz, f, u, r, coat, rim, fine);
        if (!path.released()) {
            return;
        }
        double age = t - path.landed();
        if (age >= 0.0) {
            if (age < BajrangBlast.LIFE) {
                double radius = BajrangClock.blast(BajrangClock.size(path.hits, path.power), path.power);
                BajrangBlast.draw(sink, path.landX() - ex, path.ground - ey, path.landZ() - ez, radius, age, path.power, rim, seed);
            }
        } else if (t > path.release + BajrangClock.windup(path.power) + BajrangClock.TURN * 0.8) {
            BajrangBlast.dive(sink, dx, dy, dz, r, t, seed);
        }
    }
}
