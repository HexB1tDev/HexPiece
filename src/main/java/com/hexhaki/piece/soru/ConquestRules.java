package com.hexhaki.piece.soru;

/**
 * 5.3.4, Conquest of the Sea (the owner: "the right click of Napoleon upon unlocking Conqueror's Haki and Rio should become Conquest of
 * the Sea ... Becomes like a horizontal tornado, like that pushes and drags everything along with it and explodes at the end, like a
 * really thick, like mass of energy with lightning of the conquerors like crackling all along it. It's a slow move that is a huge blast,
 * causes knockback and just an explosion at the end. But it's full of colours and it's really beautiful"): its numbers (pure). The swing
 * (sword_conquest) lets it go at {@link #LAUNCH}; the tornado then rolls along the flat look at {@link #SPEED} blocks a tick for
 * {@link #LIFE} ticks (or grinds {@link #GRIND} ticks against what stops it) and bursts. Its head is {@link #radius} wide, its body
 * {@link #LENGTH} radii long behind it (soru/ConquestMesh draws the same).
 */
public final class ConquestRules {
    /** The swing: how long it lasts, and the tick the tornado leaves the blade. */
    public static final int SWING = 34;
    public static final int LAUNCH = 12;
    /** The tornado: blocks a tick, its life (ticks: about 31 blocks), how long it grinds against a wall before it bursts. */
    public static final double SPEED = 0.35;
    public static final int LIFE = 90;
    public static final int GRIND = 10;
    /** Its body behind the head, in radii (soru/ConquestMesh.LENGTH). */
    public static final double LENGTH = 2.6;
    /** Born this far ahead of the chest. */
    public static final double AHEAD = 2.5;
    /** Each one in it is hurt this often (ticks). */
    public static final int HURT_EVERY = 10;
    /** The drag: pulled to the axis (a share of the distance a tick), carried along (times its speed), spun round it (blocks a tick). */
    public static final double PULL = 0.22;
    public static final double CARRY = 1.15;
    public static final double SPIN = 0.32;
    /** The Conqueror's lightning crackles along it every few ticks (client: soru/ConquestMesh, ConquerorStorm.between). */
    public static final int CRACKLE_EVERY = 3;
    /** How long the tornado takes to fade into its burst (ticks). */
    public static final int FADE = 6;

    private ConquestRules() {
    }

    /** The head's radius (blocks) for a hold of {@code charge} (0 to 1). */
    public static double radius(double charge) {
        return 2.6 + 1.4 * clamp(charge);
    }

    /** The burst's radius (blocks). */
    public static double blast(double charge) {
        return 5.0 + 3.0 * clamp(charge);
    }

    /** What each tick of drag hurts (every {@link #HURT_EVERY} ticks), before the blade's edge and the mastery. */
    public static float hurt(double charge) {
        return (float) (3.0 + 3.0 * clamp(charge));
    }

    /** What the burst hurts at its middle (less to its edge), before the blade's edge and the mastery. */
    public static float blastHurt(double charge) {
        return (float) (18.0 + 22.0 * clamp(charge));
    }

    /** How hard the burst throws (UoMoves.explode's knock). */
    public static double knock(double charge) {
        return 2.2 + 1.2 * clamp(charge);
    }

    /** Where the head is {@code age} ticks after it left (blocks along the look), stopped at {@code stopped} (negative: not stopped). */
    public static double travelled(double age, double stopped) {
        double run = Math.max(0.0, age) * SPEED;
        return stopped >= 0.0 ? Math.min(run, stopped) : run;
    }

    /** The head's height over the feet: up to the chest and a share of its size (its lower rim just above the ground). */
    public static double height(double radius) {
        return 1.4 + 0.3 * radius;
    }

    static double clamp(double x) {
        return x < 0.0 ? 0.0 : Math.min(1.0, x);
    }
}
