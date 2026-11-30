package com.hexhaki.piece.ship;

/**
 * 4.4.2 (the owner, of 4.3.8's "no sails and wind": "fucking fix it"): the wind over the sea, the same on the server and every client
 * (the world's seed and its game time only): where it blows (it backs and veers slowly over the minutes) and how hard (a breeze rising
 * and falling, with gusts). And what it gives a ship on each point of sail: nothing straight into it (in irons), the most with it on her
 * beam, a little less running before it. Pure (no Minecraft API).
 */
public final class Wind {
    private Wind() {
    }

    /** The share of her top speed she makes rowing (no sail, or sails furled into the wind). */
    public static final double ROW = 0.3;
    /** How much sail (wool blocks, ShipBlocks.sail) a ship needs for her full speed, per block of water of her mass. */
    public static final double SAIL_PER_MASS = 0.12;

    /** Where the wind blows TO at game time {@code t} (ticks), as a yaw in her physics' frame (radians, + turns +Z toward +X). */
    public static double angle(long seed, long t) {
        double base = (seed % 6283L) / 1000.0;
        double s = t / 20.0;
        return base + 0.9 * Math.sin(2.0 * Math.PI * s / 1500.0) + 0.35 * Math.sin(2.0 * Math.PI * s / 410.0 + 1.3);
    }

    /** How hard it blows at game time {@code t} (0.15 to 1: a breeze to a gale), gusts in it. */
    public static double strength(long seed, long t) {
        double s = t / 20.0;
        double phase = ((seed >> 13) % 1000L) / 159.0;
        double w = 0.58 + 0.28 * Math.sin(2.0 * Math.PI * s / 1900.0 + phase) + 0.1 * Math.sin(2.0 * Math.PI * s / 23.0 + 2.0 * phase)
            + 0.05 * Math.sin(2.0 * Math.PI * s / 7.3);
        return Math.max(0.15, Math.min(1.0, w));
    }

    /**
     * What the wind gives her sails by the angle between where it blows and where her bow points ({@code off}: 0 running straight
     * before it, pi straight into it): 0.75 running, 1 on the beam (~100 degrees), nothing past 150 (in irons).
     */
    public static double polar(double off) {
        double d = Math.toDegrees(Math.abs(off));
        double[][] points = {{0, 0.75}, {60, 0.9}, {100, 1.0}, {130, 0.6}, {150, 0.0}, {180, 0.0}};
        for (int k = 1; k < points.length; k++) {
            if (d <= points[k][0]) {
                double f = (d - points[k - 1][0]) / (points[k][0] - points[k - 1][0]);
                return points[k - 1][1] + (points[k][1] - points[k - 1][1]) * f;
            }
        }
        return 0.0;
    }

    /** The point of sail's name for an angle off the wind (as polar's). */
    public static String point(double off) {
        double d = Math.toDegrees(Math.abs(off));
        return d < 30 ? "running before it" : d < 70 ? "on a broad reach" : d < 115 ? "on the beam" : d < 150 ? "close-hauled" : "in irons";
    }

    /** The wind's strength by name (the Beaufort scale's, loosely). */
    public static String force(double strength) {
        return strength < 0.3 ? "a light breeze" : strength < 0.5 ? "a gentle breeze" : strength < 0.7 ? "a fresh breeze" : strength < 0.88
            ? "a strong wind" : "a gale";
    }

    /** Where the wind blows FROM, as a compass point (yaw as angle()'s: 0 blows toward +Z, south; so from the north). */
    public static String from(double angle) {
        // the way it blows toward, as a world direction (+Z south, +X east), turned to where it comes from
        double x = -Math.sin(angle);
        double z = -Math.cos(angle);
        double deg = Math.toDegrees(Math.atan2(x, -z)); // 0 north, 90 east
        String[] names = {"north", "north-east", "east", "south-east", "south", "south-west", "west", "north-west"};
        int i = (int) Math.floorMod(Math.round(deg / 45.0), 8L);
        return names[i];
    }

    /**
     * Her drive (the share of her top speed her sails and oars give her) at {@code throttle} (her sails set: -1/3 astern to 1 full),
     * {@code cover} (her sail against what she needs, 0 to 1), the wind's {@code strength}, {@code off} its angle off her bow.
     * Astern and with sails furled she is rowed.
     */
    public static double drive(double throttle, double cover, double strength, double off) {
        if (throttle <= 0.0) {
            return throttle * ROW;
        }
        return throttle * (ROW + (1.0 - ROW) * Math.min(1.0, cover) * strength * polar(off));
    }
}
