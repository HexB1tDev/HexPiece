package com.hexhaki.piece.fleet;

/**
 * 5.0.2 (the owner: "Whenever ... the ship is traveling, just make sure, like, when it starts to travel, the sound gently appears, not
 * just pops out of nowhere ... It has to be really smooth"): how loud her sailing sound is (pure; client/fleet/SailingSound plays it,
 * FleetTests). Its loudness wants her way: none at a standstill, {@link #LEAST} as soon as she moves, all of it at full sail; and it
 * only ever eases toward that, {@link #RISE} a tick up (from nothing to all of it in {@link #RISE_TICKS} ticks) and {@link #FALL} a tick
 * down, so it swells in as she gathers way and dies away as she loses it, never a jump.
 */
public final class Sailing {
    /** Her way under which she is still (blocks a tick), and her full sail's (ShipMotion.SAIL_SPEED's last). */
    public static final double STILL = 0.004;
    public static final double FULL = 0.36;
    /** Its loudness once she moves at all, of all of it. */
    public static final double LEAST = 0.35;
    /** Up from nothing to all of it in so many ticks; down from all of it to nothing in so many. */
    public static final int RISE_TICKS = 80;
    public static final int FALL_TICKS = 50;
    public static final double RISE = 1.0 / RISE_TICKS;
    public static final double FALL = 1.0 / FALL_TICKS;
    /** Its loudness at the most (sounds.json's levels it), and its pitch from a crawl to full sail. */
    public static final float VOLUME = 0.9F;
    public static final float PITCH_LOW = 0.94F;
    public static final float PITCH_HIGH = 1.04F;

    private Sailing() {
    }

    /** How loud it wants to be (0..1) for her way {@code speed} (blocks a tick, signed), none while she sinks. */
    public static double target(double speed, boolean sinking) {
        double way = Math.abs(speed);
        if (sinking || way < STILL) {
            return 0.0;
        }
        return LEAST + (1.0 - LEAST) * Math.min(1.0, way / FULL);
    }

    /** One tick of its loudness {@code level} easing toward {@code target}. */
    public static double step(double level, double target) {
        if (target > level) {
            return Math.min(target, level + RISE);
        }
        return Math.max(target, level - FALL);
    }

    /** Its pitch for her way. */
    public static float pitch(double speed) {
        return (float) (PITCH_LOW + (PITCH_HIGH - PITCH_LOW) * Math.min(1.0, Math.abs(speed) / FULL));
    }

    /**
     * Where it comes from for a listener at (lx, lz) in her frame: the nearest point of her keel line (her length, amidships), so she is
     * heard from her near side, not from her middle 20 blocks off; into out[0..2], her frame, at her waterline.
     */
    public static void source(ShipType t, double lx, double lz, double[] out) {
        out[0] = 0.0;
        out[1] = 0.0;
        out[2] = Math.max(t.minZ, Math.min(t.maxZ, lz));
    }
}
