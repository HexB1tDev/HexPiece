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
    /**
     * 4.2.5 (the owner: "they're way too small", "seriously it needs to be super big"): 6 to 9 times the owner's model (109 to 163 blocks
     * long; 4.2.4: 1 to 1.5; a first try at 2.5 to 3.5 was not big enough). 4.4.7 (the owner: "also the lord of the coast is far too big
     * rn"): 3.5 to 5 times: 63 to 90 blocks long, its body 5 to 7 blocks thick, its head 9 to 11 blocks long.
     */
    public static final double SIZE_LEAST = 3.5;
    public static final double SIZE_MOST = 5.0;
    /**
     * 4.2.5: the point of the model at the box's middle, this far ahead of the swimming body's middle (blocks at size 1): its head and
     * neck, so the box is round the head (what is struck at, what bites) and the whole body trails behind it on the way it swam.
     */
    public static final double ANCHOR = 3.0;
    /** The colours: the owner's texture and its hue-turned variants (textures/piece/lord/lord_N.png). */
    public static final int VARIANTS = 4;
    /** Its box (blocks): round its head (4.4.7: for the smaller Lords; 4.2.5 10 by 7; 4.2.4 4.5 by 3). */
    public static final float WIDTH = 6.0F;
    public static final float HEIGHT = 4.0F;
    /** Whom it goes after: within this far, in the water or within NEAR_WATER blocks of it (4.2.5: 80, 4.2.4 48). */
    public static final double FOLLOW = 80.0;
    public static final int NEAR_WATER = 3;
    /**
     * Its speeds (blocks a tick): roaming, hunting, spooked (4.2.5: what it really swims, the water's drag made up for; 4.3.2, the owner:
     * "its too slow": 0.4, 0.9, 1.1, before 0.25, 0.55, 0.8).
     */
    public static final double ROAM = 0.4;
    public static final double HUNT = 0.9;
    public static final double FLEE = 1.1;
    /**
     * Its tightest turn (radius, blocks per size; 4.3.2, the owner: "hardly turns": 1.2, before 3): it bends round, never folds on
     * itself.
     */
    public static final double TURN_RADIUS = 1.2;
    /**
     * 4.3.2 (the owner: "horrible shit attack animation"): a strike as it swims: the head rears back (up to REAR blocks a size), the
     * owner's own head and jaw (their bite and lunge clips move only the skull and the jaw) open, then snap forward as the jaws close; the
     * front of the body (NECK blocks a size) bends with the head.
     */
    public static final double REAR = 0.6;
    public static final double NECK = 3.0;
    /**
     * 4.2.5 (the owner: "it does not usually come to the surface unless its attacking something"): roaming, its head keeps at least
     * this far under the surface (blocks, plus DEEP_PER_SIZE a size): its back and crest well under the water. Hunting, it comes up.
     */
    public static final double DEEP = 4.0; // 4.4.7: 1.5 before, as deep as it was for the smaller Lords (8.6 to 10.5 under)
    public static final double DEEP_PER_SIZE = 1.3;
    /** 4.2.5: how fast the owner's swim wave runs back along the body at size 1 (blocks a second: its wavelength over the clip's 3.2s). */
    public static final double WAVE = 6.25;
    /** 4.2.5: how far ahead along the body the wave outruns the body (an eel swims at about 0.7 of its wave). */
    public static final double SLIP = 0.7;
    /** The owner's one-shots: their ticks and the tick the jaws close on what is between them. */
    public static final int BITE_TICKS = 22;
    public static final int BITE_AT = 10;
    public static final int LUNGE_TICKS = 32;
    public static final int LUNGE_AT = 18;
    public static final int JUMP_TICKS = 48;
    /** How near the jaws must be to bite (blocks, times the size), and the lunge's reach ahead (blocks, times the size; 4.3.2: 5, its dash's). */
    public static final double BITE_REACH = 2.5;
    public static final double LUNGE_REACH = 5.0;
    /** Ticks between its strikes. */
    public static final int REST = 24;
    /** A Conqueror's Haki this strong spooks it (the releaser's Conqueror's mastery, of 1000): it swims off and leaves. */
    public static final int SPOOK_MASTERY = 600;
    /** How long it flees before it is gone (ticks), and how far from every player it may leave sooner (blocks). */
    public static final int FLEE_TICKS = 300;
    public static final double GONE = 64.0;
    /** Every other mob within this far (blocks, times the size, AVOID_MOST at most) swims away from it. */
    public static final double AVOID = 20.0;
    public static final double AVOID_MOST = 64.0;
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

    /**
     * 4.2.5: how fast the owner's swim clip plays (1 its own pace) for a Lord of {@code size} swimming {@code speed} blocks a tick: its
     * wave runs back along the body a little faster than it swims (SLIP), so the body never slides through the water; never under a
     * quarter (the wave keeps going as it drifts) nor over 1.3.
     */
    public static double swimRate(double speed, double size) {
        double rate = speed * 20.0 / (SLIP * WAVE * Math.max(0.1, size));
        return Math.max(0.45, Math.min(1.5, rate));
    }

    /** 4.2.5: the most it turns in a tick (degrees) swimming {@code speed} blocks a tick at {@code size}: never tighter than TURN_RADIUS. */
    public static float turn(double speed, double size) {
        double degrees = Math.toDegrees(Math.max(0.08, speed) / (TURN_RADIUS * Math.max(0.1, size)));
        return (float) Math.max(0.8, Math.min(8.0, degrees));
    }

    /**
     * 4.3.2: how far the head is reared (a share of REAR: up before the strike, down past level as it snaps, back to none) {@code age}
     * ticks into the strike {@code anim} (LordAnims.BITE or LUNGE; a breach rears nothing: it leaps).
     */
    public static double rear(int anim, double age) {
        double at = anim == LordAnims.BITE ? BITE_AT : anim == LordAnims.LUNGE ? LUNGE_AT : -1;
        double length = anim == LordAnims.BITE ? BITE_TICKS : anim == LordAnims.LUNGE ? LUNGE_TICKS : -1;
        if (at < 0 || age <= 0.0 || age >= length) {
            return 0.0;
        }
        double up = anim == LordAnims.LUNGE ? 1.2 : 1.0;
        double down = anim == LordAnims.LUNGE ? -0.45 : -0.3;
        double windup = at * 0.6;
        if (age < windup) {
            return up * ease(age / windup);
        }
        if (age < at) {
            return up + (down - up) * ease((age - windup) / (at - windup));
        }
        return down * (1.0 - ease((age - at) / (length - at)));
    }

    /**
     * 4.3.2: the way its head faces (fx, fy, fz) out of the water ({@code airborne}): mostly the way it is flying (its motion this tick),
     * so a breach's head leads its neck up and back down; in the water, as it is.
     */
    public static double[] flight(double fx, double fy, double fz, double dx, double dy, double dz, boolean airborne) {
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (!airborne || l < 0.05) {
            return new double[] {fx, fy, fz};
        }
        double x = fx * 0.25 + dx / l * 0.75;
        double y = fy * 0.25 + dy / l * 0.75;
        double z = fz * 0.25 + dz / l * 0.75;
        double n = Math.sqrt(x * x + y * y + z * z);
        return n < 1.0E-6 ? new double[] {fx, fy, fz} : new double[] {x / n, y / n, z / n};
    }

    static double ease(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return t * t * (3.0 - 2.0 * t);
    }

    /** 4.2.5: how far under the surface its head keeps as it roams (blocks), at {@code size}: its back and crest under the water. */
    public static double under(double size) {
        return DEEP + DEEP_PER_SIZE * size;
    }

    /** Whether a Conqueror's Haki of a releaser with this mastery spooks it. Nothing else ever stuns it. */
    public static boolean spooks(int conquerorMastery) {
        return conquerorMastery >= SPOOK_MASTERY;
    }
}
