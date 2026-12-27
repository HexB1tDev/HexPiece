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
package com.hexhaki.piece.dragon;

/**
 * The Uo Uo no Mi's numbers and the plain maths of its moves, shared by the server (server/UoMoves, WindForce, DragonEmbers, DragonJaws),
 * the clients that draw them (client/dragon/UoFx) and the tests.
 */
public final class UoRules {
    private UoRules() {
    }

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double smooth(double v) {
        double u = clamp(v);
        return u * u * (3.0 - 2.0 * u);
    }

    // ------------------------------------------------------------------------------------------------------ X: Air Pressure

    /** The three palms' beats (ticks from the key), kept equal to tools/uo_anims.py's. */
    public static final int[] AIR_BEATS = {4, 7, 11};
    /** Each blast's damage, its throw, its burst's radius and its width: two that hold them there, the third that sends them off. */
    public static final float[] AIR_DAMAGE = {7.0F, 7.0F, 10.0F};
    public static final double[] AIR_KNOCK = {0.35, 0.35, 2.4};
    public static final double[] AIR_RADIUS = {2.0, 2.0, 3.2};
    public static final double[] AIR_SIZE = {0.9, 0.9, 1.25};
    public static final double AIR_SPEED = 4.2;
    /** Whom a blast is thrown at: the foe nearest the look, no farther off it than this (its cosine). */
    public static final double AIR_SEEN = Math.cos(Math.toRadians(14.0));

    // ------------------------------------------------------------------------------------------------------ V: Wind Force

    /** The tornado: how fast it runs, how far, and how long it goes on standing where it stopped (ticks). */
    public static final double WIND_SPEED = 0.55;
    public static final double WIND_RANGE = 25.0;
    public static final int WIND_RUN = (int) Math.round(WIND_RANGE / WIND_SPEED);
    public static final int WIND_STAND = 36;
    public static final int WIND_LIFE = WIND_RUN + WIND_STAND;
    /** How far it turns after the look (radians a tick): it is led, not driven. */
    public static final double WIND_TURN = Math.toRadians(3.0);
    /** Its shape: its height, its radius at the ground and at the top. */
    public static final double WIND_TALL = 10.0;
    public static final double WIND_LOW = 1.9;
    public static final double WIND_HIGH = 4.4;
    /** The wind it draws in round it: from how far, and how hard (blocks a tick, a tick). */
    public static final double WIND_REACH = 8.5;
    public static final double WIND_PULL = 0.11;
    /** Those in it: how fast they go round (radians a tick) and up. */
    public static final double WIND_SPIN = 0.42;
    public static final double WIND_RISE = 0.2;
    /** Its hurt, every so many ticks; alight it hurts more, and burns. */
    public static final int WIND_EVERY = 10;
    public static final float WIND_HURT = 2.0F;
    public static final float WIND_FIRE_HURT = 3.0F;
    /** Its burst (V again, or its end): radius, damage and throw, of wind and of fire. */
    public static final double WIND_BURST = 6.0;
    public static final float WIND_BURST_DAMAGE = 8.0F;
    public static final double WIND_FIRE_BURST = 7.5;
    public static final float WIND_FIRE_BURST_DAMAGE = 16.0F;
    /** V bursts it no sooner than this (ticks), so the key that raised it never ends it at once. */
    public static final int WIND_READY = 8;
    /** The steepest step it climbs, the deepest drop it follows at once (blocks), and how fast it sinks past that. */
    public static final int WIND_UP = 3;
    public static final int WIND_DOWN = 4;
    public static final double WIND_SINK = 0.7;

    /** The tornado's radius {@code h} blocks up it. */
    public static double windRadius(double h) {
        double u = clamp(h / WIND_TALL);
        return WIND_LOW + (WIND_HIGH - WIND_LOW) * Math.pow(u, 1.25);
    }

    /** How much of it stands {@code age} ticks after it rose, {@code left} ticks before it is gone. */
    public static double windShare(double age, double left) {
        return smooth(age / 7.0) * smooth(left / 5.0);
    }

    /** How hard it draws in somebody {@code flat} blocks from its heart (0 to 1): nothing inside it, less the farther out. */
    public static double windPull(double flat) {
        return flat < WIND_LOW || flat >= WIND_REACH ? 0.0 : 1.0 - 0.7 * (flat - WIND_LOW) / (WIND_REACH - WIND_LOW);
    }

    /** {@code yaw} (radians) turned toward {@code to} by at most {@code most}, the short way round. */
    public static double turned(double yaw, double to, double most) {
        double off = Math.IEEEremainder(to - yaw, Math.PI * 2.0);
        return yaw + Math.max(-most, Math.min(most, off));
    }

    /** The tornado's foot after a tick over ground at {@code floor} (not a number: none within reach): on it at once, or sinking after it. */
    public static double foot(double y, double floor) {
        return Double.isNaN(floor) ? y - WIND_SINK : Math.max(floor, y - WIND_SINK * 2.0);
    }

    /**
     * Whether something {@code radius} round going from (ax, ay, az) to (bx, by, bz) passes through the tornado standing at (x, y, z): at
     * the point of its way nearest the tornado's axis.
     */
    public static boolean crosses(double x, double y, double z, double ax, double ay, double az, double bx, double by, double bz, double radius) {
        double dx = bx - ax;
        double dz = bz - az;
        double flat = dx * dx + dz * dz;
        double t = flat < 1.0E-9 ? 1.0 : clamp(((x - ax) * dx + (z - az) * dz) / flat);
        double h = ay + (by - ay) * t - y;
        return h > -1.0 - radius && h < WIND_TALL + radius && Math.hypot(ax + dx * t - x, az + dz * t - z) <= windRadius(h) + radius;
    }

    // ------------------------------------------------------------------------------------------------------ B: Dragon Embers

    /** The fireballs: at least, at most, and how many to each foe near. */
    public static final int EMBERS_LEAST = 8;
    public static final int EMBERS_MOST = 14;
    /** Their flight (ticks): up, hanging over the sky, down (each with a little of its own added). */
    public static final int EMBER_RISE = 12;
    public static final int EMBER_HANG = 9;
    public static final int EMBER_FALL = 10;
    /** How long before it lands an ember stops following its mark (ticks): that much of a dodge is left to them. */
    public static final int EMBER_LOCK = 5;
    public static final double EMBER_RADIUS = 3.2;
    public static final float EMBER_DAMAGE = 7.0F;
    /** B again sends every ember still up onto the one place aimed at, spread this far (blocks) round it. */
    public static final double EMBER_SPREAD = 2.6;
    public static final double EMBER_AIM = 48.0;

    public static int embers(int foes) {
        return Math.max(EMBERS_LEAST, Math.min(EMBERS_MOST, foes * 2 + 4));
    }

    /** One ember's flight packed into one number: its delay, its way up and its way down (ticks). */
    public static int flight(int delay, int rise, int fall) {
        return delay << 16 | rise << 8 | fall;
    }

    /**
     * Where an ember thrown from {@code from} over {@code top} onto {@code to} (3 numbers each) is {@code age} ticks after it left: up
     * easing out, hanging there turning slowly, then down faster and faster.
     */
    public static double[] ember(double[] from, double[] top, double[] to, double rise, double fall, double age, double[] out) {
        double up = clamp(age / rise);
        double hang = clamp((age - rise) / EMBER_HANG);
        double down = clamp((age - rise - EMBER_HANG) / fall);
        if (down <= 0.0) {
            double u = 1.0 - (1.0 - up) * (1.0 - up);
            double drift = 0.35 * Math.sin(Math.PI * hang);
            for (int k = 0; k < 3; k++) {
                double bend = (from[k] + top[k]) * 0.5 + (k == 1 ? (top[1] - from[1]) * 0.35 : 0.0);
                out[k] = (1.0 - u) * (1.0 - u) * from[k] + 2.0 * u * (1.0 - u) * bend + u * u * top[k];
            }
            out[1] += drift;
            return out;
        }
        double u = down * down;
        for (int k = 0; k < 3; k++) {
            double bend = k == 1 ? top[1] : top[k] + (to[k] - top[k]) * 0.75;
            out[k] = (1.0 - u) * (1.0 - u) * top[k] + 2.0 * u * (1.0 - u) * bend + u * u * to[k];
        }
        return out;
    }

    /** How far a mark can lead its embers from where it stood when they were thrown (blocks). */
    public static final double EMBER_LED = 12.0;

    /** An ember's landing place led after its mark at (x, y, z), no farther than {@link #EMBER_LED} from its {@code first}. */
    public static void follow(double[] land, double[] first, double x, double y, double z) {
        double dx = x - first[0];
        double dy = y - first[1];
        double dz = z - first[2];
        double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double k = far > EMBER_LED ? EMBER_LED / far : 1.0;
        land[0] = first[0] + dx * k;
        land[1] = first[1] + dy * k;
        land[2] = first[2] + dz * k;
    }

    /** How long after it left an ember lands (ticks). */
    public static int landing(int rise, int fall) {
        return rise + EMBER_HANG + fall;
    }

    // ------------------------------------------------------------------------------------------------------ C (dragon): Gigantic Bite

    /** The lunge's speed (blocks a tick), the ticks the jaws are open to whom they pass over, and the tick they shut. */
    public static final double LUNGE = 2.2;
    /** How far off the bite goes for the foe under the crosshair (blocks). */
    public static final double BITE_SEEN = 32.0;
    /**
     * The nearest a mouth turns its fire to (blocks), and how far round from the look it may turn (the cosine): the human's, and the
     * dragon's, which aims from over its own crown.
     */
    public static final double NEAREST = 6.0;
    public static final double ROUND = 0.5;
    public static final double NEAREST_DRAGON = 2.0;
    public static final double ROUND_DRAGON = 0.0;
    public static final int BITE_OPEN = 3;
    public static final int BITE_SHUT = 7;
    public static final double BITE_REACH = 5.5;
    public static final float BITE_DAMAGE = 20.0F;
    /** The one caught: held in the jaws this long at most (ticks), ground every so many. */
    public static final int HOLD_MOST = 60;
    public static final int GRIND_EVERY = 12;
    public static final float GRIND = 2.0F;
    /** Spat out (C again, or M1): the blast in the jaws, and how fast they fly from it (blocks a tick). */
    public static final int SPIT_READY = 5;
    public static final double SPIT_RADIUS = 4.5;
    public static final float SPIT_DAMAGE = 12.0F;
    public static final double SPIT_SPEED = 2.6;
    public static final int SPIT_FIRE = 6;
    /** Let go at the end instead: tossed aside. */
    public static final double DROP_SPEED = 1.1;

    // ------------------------------------------------------------------------------------------------------ Z: the change

    /** The dragon breaking out: who stands this near is thrown back this hard (blocks a tick), unhurt. */
    public static final double FORM_RADIUS = 7.0;
    public static final double FORM_PUSH = 1.1;
    /** The whirlwind it climbs out of (ticks it stands), and the one it goes back into. */
    public static final int FORM_WIND = 24;
    public static final int UNFORM_WIND = 16;
}
