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

import java.util.List;

/**
 * 5.0.1: lying in a ship's bed (pure; fleet/FleetServer and client/fleet/FleetClient use the same): her bed points (kind "bed": the
 * mattress's top in its middle, {@code facing} toward its head, degrees in her frame from her bow toward her starboard) and how a
 * sleeper lies there. Minecraft draws a sleeper with its head where it is and its body stretched toward its feet, turned by its body's
 * yaw (no bed block under it: client/fleet's hook has it so): so it lies at the head end, its body yaw the head's direction's as
 * Minecraft's own beds have it (90 - the head's yaw), which turns against her as she turns.
 */
public final class Beds {
    /** From the bed's middle toward its head (blocks): the sleeper's head there, its feet toward the foot. */
    public static final double HEAD = 0.5;
    /** Above the mattress (blocks), as Minecraft lays a sleeper above its own beds. */
    public static final double ABOVE = 0.12;

    /** How much of a fall is left on a bed, and how much of it one is thrown up again with; slower than this (blocks a tick) one just lands. */
    public static final float SOFT = 0.5F;
    public static final double SPRING = 0.66;
    static final double LANDS = -0.15;
    /** Half a bed's width and length about its middle (blocks), and how far under the top of its bedding its planks may hold one. */
    static final double HALF_WIDE = 0.80;
    static final double HALF_LONG = 1.05;
    static final double UNDER = 0.65;
    static final double OVER = 0.30;
    /** A ship slower than this (blocks a tick), her anchor down, lies still. */
    static final double STILL = 0.04;

    private Beds() {
    }

    /** Whether a ship lies still at anchor: only then does anyone go to bed aboard her. */
    public static boolean moored(boolean anchored, double speed) {
        return anchored && Math.abs(speed) < STILL;
    }

    /** The upward speed one is thrown off a bed with, having come down on it at {@code vy}; 0 for none. */
    public static double bounce(double vy, boolean living) {
        return vy < LANDS ? -vy * SPRING * (living ? 1.0 : 0.8) : 0.0;
    }

    /** The bed whose mattress a point of her frame is on, -1 none. */
    public static int under(List<ShipType.Point> beds, double x, double y, double z) {
        for (int i = 0; i < beds.size(); i++) {
            ShipType.Point bed = beds.get(i);
            double f = Math.toRadians(facing(bed));
            double dx = x - bed.x();
            double dz = z - bed.z();
            double along = Math.abs(dx * Math.sin(f) - dz * Math.cos(f));
            double across = Math.abs(dx * Math.cos(f) + dz * Math.sin(f));
            if (along <= HALF_LONG && across <= HALF_WIDE && y >= bed.y() - UNDER && y <= bed.y() + OVER) {
                return i;
            }
        }
        return -1;
    }

    /** The tallest a berth's shape may be (blocks) and still be what one lies on (a headboard is taller). */
    static final double FLAT = 0.5;

    /**
     * 5.0.4: the bed of an installed berth (HexB1tDev's fleet pack marks berths as outfit slots, its shapes and an anchor): the mattress is
     * its highest flat shape (the frame's if none is flat), the bed point that shape's top in its middle; its head toward the anchor's
     * end along its long side (the pack sets the anchor at the head). Named as the slot. Null if the berth has no shapes.
     */
    public static ShipType.Point ofSlot(ShipType.Slot slot) {
        return ofSlot(slot, null);
    }

    /**
     * 5.1.4: a sleeper lies on the bed, never on the floor under it: the same, the bed point raised to the top
     * of the berth's drawn bedding at its middle ({@code bare}'s fitting cubes: the sloop's mattress and blanket rise a third of a block
     * over the frame its shape is), so a sleeper lies on the blanket, not in it.
     */
    public static ShipType.Point ofSlot(ShipType.Slot slot, ShipType bare) {
        ShipType.Point point = ofShapes(slot);
        if (point == null || bare == null) {
            return point;
        }
        double top = point.y();
        for (String bone : slot.bones()) {
            for (double[] c : bare.fittingCubes.getOrDefault(bone, java.util.List.of())) {
                boolean under = point.x() >= c[0] && point.x() <= c[3] && point.z() >= c[2] && point.z() <= c[5];
                if (under && c[4] - c[1] <= BEDDING && c[1] >= point.y() - BEDDING && c[4] > top) {
                    top = c[4];
                }
            }
        }
        return new ShipType.Point(point.name(), point.kind(), point.parent(), point.x(), top, point.z(), point.facing());
    }

    /** The thickest a cube of bedding is (blocks): a mattress, a blanket; a headboard or a post is taller. */
    static final double BEDDING = 0.5;

    static ShipType.Point ofShapes(ShipType.Slot slot) {
        Prism best = null;
        Prism highest = null;
        for (Prism p : slot.solids()) {
            if (highest == null || p.maxY > highest.maxY) {
                highest = p;
            }
            if (p.maxY - p.minY <= FLAT && (best == null || p.maxY > best.maxY)) {
                best = p;
            }
        }
        Prism m = best != null ? best : highest;
        if (m == null) {
            return null;
        }
        double alongX = m.maxX - m.minX;
        double alongZ = m.maxZ - m.minZ;
        double facing;
        if (alongZ >= alongX) {
            facing = slot.anchor()[2] > m.cz + 0.05 ? 180.0 : 0.0;
        } else {
            facing = slot.anchor()[0] > m.cx + 0.05 ? 90.0 : 270.0;
        }
        return new ShipType.Point(slot.socket(), "bed", "root", m.cx, m.maxY, m.cz, facing);
    }

    /** A bed's facing (degrees), 0 (her bow) where none is given. */
    public static double facing(ShipType.Point bed) {
        return Double.isNaN(bed.facing()) ? 0.0 : bed.facing();
    }

    /** Where a sleeper lies in a bed (her frame: feet's middle as Minecraft has a sleeper's position), into out[0..2]. */
    public static void lie(ShipType.Point bed, double[] out) {
        double f = Math.toRadians(facing(bed));
        out[0] = bed.x() + Math.sin(f) * HEAD;
        out[1] = bed.y() + ABOVE;
        out[2] = bed.z() - Math.cos(f) * HEAD;
    }

    /** A sleeper's body yaw in a bed of a ship heading {@code shipYawDegrees} (Minecraft's degrees). */
    public static float bodyYaw(double shipYawDegrees, ShipType.Point bed) {
        double yaw = 90.0 - (shipYawDegrees + facing(bed));
        yaw = yaw % 360.0;
        return (float) (yaw < -180.0 ? yaw + 360.0 : yaw >= 180.0 ? yaw - 360.0 : yaw);
    }

    /**
     * Two single beds are a couple's bed when they stand right beside each other: middles no farther apart than this across them (blocks: a bed
     * is 1.52 wide, and less than one of her squares is left between them), nor nearer, their heads this level with each other, on one
     * floor, facing one way.
     */
    static final double PAIR = 2.02;
    static final double PAIR_LEAST = 0.6;
    static final double PAIR_LEVEL = 0.6;

    /** For each of {@code beds} the one it makes a couple's bed with, -1 for a single one; the closest two first, none in two pairs. */
    public static int[] pairs(List<ShipType.Point> beds) {
        int n = beds.size();
        int[] out = new int[n];
        java.util.Arrays.fill(out, -1);
        while (true) {
            int a = -1;
            int b = -1;
            double least = Double.MAX_VALUE;
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    double d = out[i] >= 0 || out[j] >= 0 ? Double.NaN : beside(beds.get(i), beds.get(j));
                    if (d < least) {
                        least = d;
                        a = i;
                        b = j;
                    }
                }
            }
            if (a < 0) {
                return out;
            }
            out[a] = b;
            out[b] = a;
        }
    }

    /** How far {@code b}'s middle is from {@code a}'s if the two stand side by side, else NaN. */
    static double beside(ShipType.Point a, ShipType.Point b) {
        if (Math.abs(a.y() - b.y()) > 0.3 || Math.abs(Math.IEEEremainder(facing(a) - facing(b), 360.0)) > 5.0) {
            return Double.NaN;
        }
        double f = Math.toRadians(facing(a));
        double dx = b.x() - a.x();
        double dz = b.z() - a.z();
        double along = Math.abs(dx * Math.sin(f) - dz * Math.cos(f));
        double across = Math.abs(dx * Math.cos(f) + dz * Math.sin(f));
        return along <= PAIR_LEVEL && across >= PAIR_LEAST && across <= PAIR ? across : Double.NaN;
    }

    /** Whose bed is looked for: a child's, the captain's own partner's, anyone else's. */
    public enum Who {
        CHILD, PARTNER, FRIEND
    }

    /**
     * The bed one goes to, of those {@code free} (their way there in {@code way}, blocks), -1 none: a partner to the half beside the captain
     * lying in the other ({@code captain}: the bed they lie in, -1 none), else to a couple's bed neither half of which another has, else to a
     * single one; a child to a single one and no other; everyone else to a single one, and into a couple's bed only while no partner of the
     * captain's is at home ({@code couple}).
     */
    public static int choose(Who who, boolean[] free, double[] way, int[] pairs, int captain, boolean couple) {
        if (who == Who.PARTNER && captain >= 0 && captain < pairs.length && pairs[captain] >= 0 && free[pairs[captain]]) {
            return pairs[captain];
        }
        int best = -1;
        double least = Double.MAX_VALUE;
        for (int i = 0; i < free.length; i++) {
            if (!free[i]) {
                continue;
            }
            boolean twin = pairs[i] >= 0;
            double cost = way[i];
            if (who == Who.PARTNER) {
                cost += twin && free[pairs[i]] ? 0.0 : twin ? 2000.0 : 1000.0;
            } else if (twin) {
                if (couple || who == Who.CHILD) {
                    continue;
                }
                cost += 1000.0;
            }
            if (cost < least) {
                least = cost;
                best = i;
            }
        }
        return best;
    }

    /** The bed nearest a point of her frame within {@code reach} blocks, -1 none. */
    public static int nearest(ShipType t, double x, double y, double z, double reach) {
        List<ShipType.Point> beds = t.beds();
        int best = -1;
        double bestD = reach * reach;
        double[] at = new double[3];
        for (int i = 0; i < beds.size(); i++) {
            lie(beds.get(i), at);
            double d = (at[0] - x) * (at[0] - x) + (at[1] - y) * (at[1] - y) + (at[2] - z) * (at[2] - z);
            if (d <= bestD) {
                bestD = d;
                best = i;
            }
        }
        return best;
    }
}
