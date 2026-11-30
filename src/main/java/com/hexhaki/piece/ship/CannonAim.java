package com.hexhaki.piece.ship;

/**
 * 4.4.3: where a cannon's shot goes. 4.4.4 (the owner: "the cannons should shoot forward from the barrel, not where the player is
 * looking"): straight out of its barrel ({@link #barrel}), raised a little ({@link #RISE}: as the barrel lies), whatever its gunner looks
 * at; aim() (turned toward the look) is kept for nothing but its old test. Pure (no Minecraft API).
 */
public final class CannonAim {
    private CannonAim() {
    }

    /** How far a cannon swings from its barrel's line, and its lowest and highest elevation (radians). */
    public static final double TURN = Math.toRadians(40.0);
    public static final double LOW = Math.toRadians(-10.0);
    public static final double HIGH = Math.toRadians(35.0);

    /** How much a barrel's shot rises out of it (radians: a gentle lift, for reach). */
    public static final double RISE = Math.toRadians(4.0);

    /** The shot's way (unit x, y, z, the world's) straight out of a barrel lying along (bx, bz, the world's level way). */
    public static double[] barrel(double bx, double bz) {
        double bl = Math.sqrt(bx * bx + bz * bz);
        return new double[] {bx / bl * Math.cos(RISE), Math.sin(RISE), bz / bl * Math.cos(RISE)};
    }

    /**
     * The shot's way (unit x, y, z, the world's) from the barrel's level way (bx, bz, the world's) and the gunner's look (lx, ly, lz:
     * ly up).
     */
    public static double[] aim(double bx, double bz, double lx, double ly, double lz) {
        double bl = Math.sqrt(bx * bx + bz * bz);
        bx /= bl;
        bz /= bl;
        double hl = Math.sqrt(lx * lx + lz * lz);
        double turn = 0.0;
        if (hl > 1.0E-6) {
            // the signed angle from the barrel to the look, level
            double cross = bx * (lz / hl) - bz * (lx / hl);
            double dot = bx * (lx / hl) + bz * (lz / hl);
            turn = Math.max(-TURN, Math.min(TURN, Math.atan2(cross, dot)));
        }
        double c = Math.cos(turn);
        double s = Math.sin(turn);
        double hx = bx * c - bz * s;
        double hz = bx * s + bz * c;
        double ll = Math.sqrt(lx * lx + ly * ly + lz * lz);
        double e = ll > 1.0E-6 ? Math.asin(Math.max(-1.0, Math.min(1.0, ly / ll))) : 0.0;
        e = Math.max(LOW, Math.min(HIGH, e));
        return new double[] {hx * Math.cos(e), Math.sin(e), hz * Math.cos(e)};
    }
}
