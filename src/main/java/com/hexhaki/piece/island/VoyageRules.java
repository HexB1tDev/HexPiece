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
package com.hexhaki.piece.island;

import com.hexhaki.piece.world.IslandField;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** A voyage by ship to an island of one's own (pure): where she may come in, how long it takes and how long she rests after it. */
public final class VoyageRules {
    /** Ticks: her rest between two, the shortest crossing, how long one place is waited for, and the whole before it is given up. */
    public static final int REST = 2400;
    public static final int LEAST = 110;
    public static final int EACH = 600;
    public static final int MOST = 1300;
    /** Off the coast at first, and how much farther out she tries from there (blocks past her own reach). */
    static final double OFF = 40.0;
    public static final double[] OUT = {0.0, 24.0, 48.0, 72.0, 96.0};
    /** Nearer than this to the coast there is nowhere to sail to: she is there. */
    static final double THERE = 260.0;
    /** To either side of the way her town looks out (radians), the nearest first. */
    static final double[] ROUND = {0.0, 0.2, -0.2, 0.45, -0.45, 0.8, -0.8, 1.25, -1.25, 1.8, -1.8, 2.5, -2.5, Math.PI};

    private VoyageRules() {
    }

    /** One place to come in at: a point off the coast, and the way out to sea from it. */
    public record Place(double x, double z, double outX, double outZ) {
        /** Her heading there (Frame's: radians, 0 toward +z): her bow to the island. */
        public double yaw() {
            return Math.atan2(this.outX, -this.outZ);
        }
    }

    /** The places round {@code isle} for a ship of {@code reach} blocks from her middle, the nearest to its town first. */
    public static List<Place> places(Isle isle, double reach) {
        double first = isle.town() ? Math.atan2(isle.townZ() - isle.z(), isle.townX() - isle.x()) : 0.0;
        List<Place> out = new ArrayList<>();
        for (double turn : ROUND) {
            double a = first + turn;
            double d = IslandField.coast(isle.shape(), a) + reach + OFF;
            out.add(new Place(isle.x() + Math.cos(a) * d, isle.z() + Math.sin(a) * d, Math.cos(a), Math.sin(a)));
        }
        if (isle.town()) {
            out.sort(Comparator.comparingDouble(p -> Math.hypot(p.x() - isle.townX(), p.z() - isle.townZ())));
        }
        return out;
    }

    /** Whether a ship at (x, z) lies off {@code isle} already. */
    public static boolean there(Isle isle, double x, double z) {
        double dx = x - isle.x();
        double dz = z - isle.z();
        return Math.hypot(dx, dz) < IslandField.coast(isle.shape(), Math.atan2(dz, dx)) + THERE;
    }

    /** {@code ticks} as "m:ss". */
    public static String left(long ticks) {
        long s = Math.max(1L, (ticks + 19L) / 20L);
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }
}
