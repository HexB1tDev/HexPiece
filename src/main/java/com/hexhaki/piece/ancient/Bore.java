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
package com.hexhaki.piece.ancient;

import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.ShipPose;
import com.hexhaki.piece.fleet.ShipType;

/** Where an ancient cannon set into a ship's gun lets go in the world, and which way it points (pure): the glass in the mouth of its own barrel. */
public final class Bore {
    private Bore() {
    }

    /**
     * {@code ancient} in the place of gun {@code gun} of a ship of {@code type} lying in {@code frame}, laid at {@code yaw} and {@code pitch}
     * (degrees): its glass into {@code pos}, its unit way into {@code dir}. {@code back}: how far the barrel has run back from its shot (blocks:
     * fleet/ShipPose.slid); {@code hull}: how her hull is drawn rocking (fleet/FleetShip.hullShown), or null.
     */
    public static void at(ShipType type, ShipType.Gun gun, AncientGun ancient, Frame frame, double yaw, double pitch, double back, double[] hull, double[] pos, double[] dir) {
        double[] p = new double[3];
        double[] d = new double[3];
        AncientMount.glass(type, gun, ancient, Math.toRadians(yaw), Math.toRadians(pitch), back, p, d);
        if (hull != null) {
            double[] ahead = new double[3];
            double[] from = new double[3];
            ShipPose.swayed(hull, p[0] + d[0], p[1] + d[1], p[2] + d[2], ahead);
            ShipPose.swayed(hull, p[0], p[1], p[2], from);
            p = from;
            double l = Math.max(1.0E-6, Math.sqrt((ahead[0] - from[0]) * (ahead[0] - from[0]) + (ahead[1] - from[1]) * (ahead[1] - from[1]) + (ahead[2] - from[2]) * (ahead[2] - from[2])));
            for (int k = 0; k < 3; k++) {
                d[k] = (ahead[k] - from[k]) / l;
            }
        }
        frame.toWorld(p[0], p[1], p[2], pos);
        frame.vecToWorld(d[0], d[1], d[2], dir);
    }
}
