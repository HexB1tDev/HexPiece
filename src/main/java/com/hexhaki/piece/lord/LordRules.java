package com.hexhaki.piece.lord;

/**
 * 4.2.4: the Lord of the Coast's rules (pure, tested: LordTests). The owner: "Add this new mob into our oceans, only 1 spawns at a time
 * name is hexhaki:lordofthecoast, all mobs openly avoid it, fish, squids, guardians, etc, they have 750 HP and each bite deals 15
 * hearts, they only attack in water or people close to it, they never get stunned but can be spooked by strong conquerors haki and swim
 * off, they are big and thick at least 15 blocks of length, size van vary and colors too".
 */
public final class LordRules {
    public static final double HEALTH = 750.0;
    /** 15 hearts a bite. */
    public static final float BITE = 30.0F;
    /** The owner's model swimming is this long at its own size (blocks: tools/lord_bake.py, 18.1); each one is SIZE_LEAST to SIZE_MOST of it. */
    public static final double LENGTH = 18.1;
    public static final double SIZE_LEAST = 1.0;
    public static final double SIZE_MOST = 1.5;
    /** The colours: the owner's texture and its hue-turned variants (textures/piece/lord/lord_N.png). */
    public static final int VARIANTS = 4;
    /** Its box (blocks, at size 1): round the body's middle; the head reaches past it. */
    public static final float WIDTH = 4.5F;
    public static final float HEIGHT = 3.0F;
    /** Whom it goes after: within this far, in the water or within NEAR_WATER blocks of it. */
    public static final double FOLLOW = 48.0;
    public static final int NEAR_WATER = 3;
    /** Its speeds (blocks a tick): roaming, hunting, spooked. */
    public static final double ROAM = 0.12;
    public static final double HUNT = 0.32;
    public static final double FLEE = 0.55;
    /** The owner's one-shots: their ticks and the tick the jaws close on what is between them. */
    public static final int BITE_TICKS = 22;
    public static final int BITE_AT = 10;
    public static final int LUNGE_TICKS = 32;
    public static final int LUNGE_AT = 18;
    public static final int JUMP_TICKS = 48;
    /** How near the jaws must be to bite (blocks, times the size), and the lunge's reach ahead (blocks, times the size). */
    public static final double BITE_REACH = 2.5;
    public static final double LUNGE_REACH = 9.0;
    /** Ticks between its strikes. */
    public static final int REST = 30;
    /** A Conqueror's Haki this strong spooks it (the releaser's Conqueror's mastery, of 1000): it swims off and leaves. */
    public static final int SPOOK_MASTERY = 600;
    /** How long it flees before it is gone (ticks), and how far from every player it may leave sooner (blocks). */
    public static final int FLEE_TICKS = 300;
    public static final double GONE = 64.0;
    /** Every other mob within this far (blocks, times the size) swims away from it. */
    public static final double AVOID = 20.0;
    public static final double AVOID_PUSH = 0.05;

    /** Its sounds (Minecraft's own: tools/vanilla_sounds.py LORD). */
    public static final String[] SOUNDS = {"piece.lord.ambient", "piece.lord.hurt", "piece.lord.death", "piece.lord.roar", "piece.lord.snap",
        "piece.lord.bite", "piece.lord.splash", "piece.lord.spooked"};

    private LordRules() {
    }

    /** Its size for a seed (SIZE_LEAST to SIZE_MOST). */
    public static double size(long seed) {
        double u = (((seed * 0x9E3779B97F4A7C15L) >>> 11) & ((1L << 53) - 1)) / (double) (1L << 53);
        return SIZE_LEAST + (SIZE_MOST - SIZE_LEAST) * u;
    }

    /** Its colour for a seed (0 to VARIANTS - 1). */
    public static int variant(long seed) {
        return (int) Math.floorMod((seed * 0xC2B2AE3D27D4EB4FL) >>> 40, (long) VARIANTS);
    }

    /** How long it is (blocks) at {@code size}. */
    public static double length(double size) {
        return LENGTH * size;
    }

    /** Whether a Conqueror's Haki of a releaser with this mastery spooks it. Nothing else ever stuns it. */
    public static boolean spooks(int conquerorMastery) {
        return conquerorMastery >= SPOOK_MASTERY;
    }
}
