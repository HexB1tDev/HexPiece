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

    private Beds() {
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
