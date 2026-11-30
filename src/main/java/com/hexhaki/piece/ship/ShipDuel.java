package com.hexhaki.piece.ship;

/**
 * 4.5.8 (the owner: "Pirates and Marines will fight eachother if 2 ships cross paths (this has to be very careful in order to minimize
 * lag and possible bugs)"): how two ships of the two sides fight, the sums only (pure, tested in ShipTests.duels; the server's part is
 * ship/NpcShips). Within {@link #RANGE} of her foe a ship turns her broadside to it between {@link #NEAR} and {@link #FAR} (closing on it
 * at a slant when farther, opening away at a slant when nearer, so the two never ram), her cannons on that side fire one at a time
 * every {@link #SHOT_LEAST} to {@link #SHOT_MOST} ticks, each laid by the shot's own flight ({@link #elevation}: Cannonball's gravity
 * and drag), and within {@link #BOARD} her crew leap across one at a time.
 */
public final class ShipDuel {
    private ShipDuel() {
    }

    /** How near a foe must come for a duel (centre to centre, blocks), how far a duel holds before it is broken off. */
    public static final double RANGE = 64.0;
    public static final double BREAK = 96.0;
    /** The broadside's band: nearer than NEAR she opens away, farther than FAR she closes in. */
    public static final double NEAR = 17.0;
    public static final double FAR = 34.0;
    /** Ticks between two shots of one ship (at random between), the farthest she fires. */
    public static final int SHOT_LEAST = 60;
    public static final int SHOT_MOST = 100;
    public static final double FIRE_RANGE = 60.0;
    /** How far in from abeam she holds within the band (radians): slowly closing. */
    public static final double CLOSING = 0.2;
    /** How near her foe's centre her crew leap across, the ticks between two leaps, a leap's ticks and its height (blocks). */
    public static final double BOARD = 20.0;
    public static final int LEAP_EVERY = 60;
    public static final int LEAP_TICKS = 16;
    public static final double LEAP_HEIGHT = 3.5;
    /** A shot's scatter (radians: across, and in its elevation). */
    public static final double SCATTER = Math.toRadians(1.6);
    public static final double SCATTER_UP = Math.toRadians(0.6);

    /** The way to a foe {@code (dx, dz)} off as a ShipPhysics yaw (a ship of that yaw points her bow, (cos, -sin), at it). */
    public static double bearing(double dx, double dz) {
        return Math.atan2(-dz, dx);
    }

    /**
     * The course of a ship of {@code yaw} with her foe at {@code bearing}, {@code distance} off: abeam of it (a quarter turn off the
     * bearing, less {@link #CLOSING}) within the band; a slant toward it farther; nearer, bearing off as little (CLOSING the other way). Of the two sides, the one that
     * runs the way her foe is going ({@code foeWay}, a yaw; NaN when her foe lies still: then the side nearer her own heading, so she
     * turns the least): the two come to run side by side, as ships closing to board do (two ships circling each other cannot come
     * nearer than twice their turning circle, about 22 blocks).
     */
    public static double course(double bearing, double yaw, double distance, double foeWay) {
        // abeam, a little in toward her (CLOSING): the two draw in under fire until near enough to board, then hold off
        // (nearer than NEAR she bears off as little: a sharp turn away swings her stern into her foe)
        double off = distance > FAR ? Math.PI / 4.0 : distance < NEAR ? Math.PI / 2.0 + CLOSING : Math.PI / 2.0 - CLOSING;
        double left = bearing + off;
        double right = bearing - off;
        double ref = Double.isNaN(foeWay) ? yaw : foeWay;
        double dl = Math.abs(Math.IEEEremainder(left - ref, Math.PI * 2.0));
        double dr = Math.abs(Math.IEEEremainder(right - ref, Math.PI * 2.0));
        return Math.IEEEremainder(dl <= dr ? left : right, Math.PI * 2.0);
    }

    /** The way a ship moving at (vx, vz) (blocks a second) goes, as a yaw; NaN when she is all but still (under 0.5 a second). */
    public static double way(double vx, double vz) {
        return Math.hypot(vx, vz) < 0.5 ? Double.NaN : Math.atan2(-vz, vx);
    }

    /**
     * The elevation (radians, CannonAim.LOW to HIGH) that lays a shot from a muzzle on a point {@code distance} away (level) and
     * {@code rise} over the muzzle (blocks; under it, negative): the shot flown tick by tick as Cannonball flies (Cannons.SPEED out of
     * the barrel, gravity, drag), the lowest such elevation. NaN when no elevation reaches it.
     */
    public static double elevation(double distance, double rise) {
        double lo = CannonAim.LOW;
        double hi = CannonAim.HIGH;
        if (heightAt(hi, distance) < rise) {
            return Double.NaN;
        }
        if (heightAt(lo, distance) > rise) {
            return lo;
        }
        for (int i = 0; i < 40; i++) {
            double mid = (lo + hi) * 0.5;
            if (heightAt(mid, distance) < rise) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return (lo + hi) * 0.5;
    }

    /** How high over its muzzle a shot of elevation {@code e} is when it has gone {@code distance} (level); -infinity if it never does. */
    public static double heightAt(double e, double distance) {
        double vx = Cannons.SPEED * Math.cos(e);
        double vy = Cannons.SPEED * Math.sin(e);
        double x = 0.0;
        double y = 0.0;
        for (int t = 0; t < Cannonball.LIFE; t++) {
            vx *= Cannonball.DRAG;
            vy = (vy - Cannonball.GRAVITY) * Cannonball.DRAG;
            double nx = x + vx;
            double ny = y + vy;
            if (nx >= distance) {
                double f = (distance - x) / (nx - x);
                return y + (ny - y) * f;
            }
            x = nx;
            y = ny;
            if (y < -64.0) {
                break;
            }
        }
        return Double.NEGATIVE_INFINITY;
    }

    /** The ticks a shot of elevation {@code e} takes to go {@code distance} (level): to lead a moving foe. */
    public static int flight(double e, double distance) {
        double vx = Cannons.SPEED * Math.cos(e);
        double x = 0.0;
        for (int t = 1; t <= Cannonball.LIFE; t++) {
            vx *= Cannonball.DRAG;
            x += vx;
            if (x >= distance) {
                return t;
            }
        }
        return Cannonball.LIFE;
    }

    /** Where a leaper is {@code t} (0 to 1) of the way from {@code from} to {@code to} (x, y, z each): a hop {@link #LEAP_HEIGHT} high. */
    public static double[] leap(double[] from, double[] to, double t) {
        double s = Math.max(0.0, Math.min(1.0, t));
        return new double[] {from[0] + (to[0] - from[0]) * s, from[1] + (to[1] - from[1]) * s + 4.0 * LEAP_HEIGHT * s * (1.0 - s),
            from[2] + (to[2] - from[2]) * s};
    }
}
