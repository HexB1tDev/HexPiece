package com.hexhaki.piece.ship;

/**
 * 4.3.8: the legs of whoever walks aboard a ship swing as they would walking on land: one of the game's walk updates a tick, by how far
 * they stepped on the deck. Pure (no Minecraft API): client/ship/ShipClient applies it to each rider's WalkAnimationState.
 *
 * <p>Why it is needed: the game updates a walking body's legs once a tick itself (LivingEntity.calculateEntityAnimation: {@code
 * update(v, 0.4)} with v from how far the body moved in the world during its own move), and for a rider that is nothing like its walk on
 * the deck (the ship puts it in its place after that move). A second update of our own would swing the legs twice a tick and make their
 * swing jump at every tick. So, around the game's own update, whatever its v: at the tick's start the state is moved by {@link #lead}
 * (an {@code update(lead, 1)} with its speed then put back), at its end the speed is set to {@link #end}; the game's v is measured from
 * what it left ({@link #measured}) to lead the next tick by. The legs then move exactly as one {@code update(target, 0.4)} a tick, but
 * for the change of the game's v from one tick to the next (0.4 of it).
 */
public final class RiderLegs {
    private RiderLegs() {
    }

    /** The game's own easing of the walk's speed (LivingEntity.updateWalkAnimation). */
    public static final float FACTOR = 0.4F;

    /** The walk's target for a step on the deck of {@code blocks} this tick (the game's: four times it, at most 1). */
    public static float target(double blocks) {
        return (float) Math.min(1.0, Math.max(0.0, blocks * 4.0));
    }

    /** At the tick's start: how far to move the walk ahead now (an update to it with factor 1), the game's v guessed {@code guess}. */
    public static float lead(float target, float guess) {
        return FACTOR * (target - guess);
    }

    /** At the tick's end: the speed the walk ends the tick at (one update toward the target from the speed it began with). */
    public static float end(float began, float target) {
        return began + (target - began) * FACTOR;
    }

    /** At the tick's end: the v the game's own update used (from the speed it left, the speed put back at the start {@code began}). */
    public static float measured(float began, float after) {
        float v = (after - (1.0F - FACTOR) * began) / FACTOR;
        return v < 0.0F ? 0.0F : v > 1.0F ? 1.0F : v;
    }
}
