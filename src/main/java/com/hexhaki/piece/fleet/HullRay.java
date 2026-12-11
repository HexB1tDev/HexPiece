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
package com.hexhaki.piece.fleet;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 4.9.5: whether a ship's hull stands between two points (a player's eyes and what the crosshair found beyond): her shell and her weather
 * deck are crossed (her solid below the deck's top, entered or left), so no block of the sea floor under her keel, nor of the world past
 * her sides, is reached through her planks.
 */
public final class HullRay {
    static final double STEP = 0.1;

    private HullRay() {
    }

    public static boolean blocks(Level level, Vec3 from, Vec3 to) {
        java.util.List<FleetShip> ships = Decks.ships(level);
        if (ships.isEmpty()) {
            return false;
        }
        double dx = to.f_82479_ - from.f_82479_;
        double dy = to.f_82480_ - from.f_82480_;
        double dz = to.f_82481_ - from.f_82481_;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1e-6) {
            return false;
        }
        double[] l = new double[3];
        for (FleetShip ship : ships) {
            if (!ship.solid()) {
                continue;
            }
            double r = ship.radius() + length + 1.0;
            double cx = from.f_82479_ - ship.frame.x;
            double cz = from.f_82481_ - ship.frame.z;
            if (cx * cx + cz * cz > r * r) {
                continue;
            }
            if (crosses(ship, from.f_82479_, from.f_82480_, from.f_82481_, dx, dy, dz, length, l)) {
                return true;
            }
        }
        return false;
    }

    /** Whether the segment enters or leaves her solid (shell and weather deck) short of its end. */
    static boolean crosses(FleetShip ship, double x, double y, double z, double dx, double dy, double dz, double length, double[] l) {
        int steps = (int) Math.ceil(length / STEP);
        boolean was = solid(ship, x, y, z, l);
        for (int i = 1; i <= steps; i++) {
            double u = Math.min(1.0, (double) i / steps);
            if ((1.0 - u) * length < 0.15) {
                break; // at the target itself: what was hit is what it is
            }
            boolean now = solid(ship, x + dx * u, y + dy * u, z + dz * u, l);
            if (now != was) {
                return true;
            }
        }
        return false;
    }

    static boolean solid(FleetShip ship, double x, double y, double z, double[] l) {
        ship.frame.toLocal(x, y, z, l);
        return l[1] <= ship.type.deckY && ship.type.inside(l[0], l[1], l[2], 0.0);
    }
}
