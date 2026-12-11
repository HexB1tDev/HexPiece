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
package com.hexhaki.piece.soru;

/**
 * 5.3.7: the soul-infused Block Homies (the owner's spec, docs/handoff/soru-spec-5.2.8.md section 9: "The player can use the existing
 * Soul Sword to grant life to Minecraft blocks by interacting with them. Each successful infusion consumes one stored soul. The targeted
 * Minecraft block temporarily transforms into a living Block Homie"), pure: which blocks may live, how long, how hard they hit, and every
 * pose of their body (the owner: "Block Homies ... must still be highly expressive, detailed and properly animated"). The server
 * (server/BlockHomieServer) lives by the numbers, every client draws by the poses (client/soru/BlockHomieRenderer), the tests check both
 * and the preview (tools/block_homie_preview.py) draws them.
 * <p>
 * The body: the block itself, standing ({@link #BODY} pixels a side, a little smaller than the block it was), on two stubby legs, with
 * two arms at its sides, all of its own material (its block's texture), and a face on its front. Model space here: pixels (16 a block),
 * x to the homie's left, y up, z forward (its face looks along +z), from the middle of its feet.
 */
public final class BlockHomieRules {
    private BlockHomieRules() {
    }

    // ------------------------------------------------------------------------------------------------------ its life

    /** It lives exactly 60 seconds (the owner: "Remain alive for exactly 60 seconds"). */
    public static final int LIFE = 1200;
    /** It costs one soul, taken only once it stands (the owner: "Consume one soul only upon successful creation"). */
    public static final int SOULS = 1;
    /** The most one player has at once (the souls bar's own size). */
    public static final int MOST = SoruRules.MOST_SOULS;
    /** Ticks the soul takes to fly from the sword into the block: till then it is only the block, faceless. */
    public static final int INFUSE = 6;
    /** Then it trembles (the soul taking hold) until this age... */
    public static final int TREMBLE = INFUSE + 5;
    /** ...and stands up on its legs, its arms pop out, its eyes open, by this one. */
    public static final int WAKE = TREMBLE + 11;
    /** Its last ticks: it squares up into its cell (the server slides it there) and sits back down into a block. */
    public static final int SETTLE = 20;
    /** Of those, the last ones: its legs and arms go back in, and it is a block again, exactly where it will be put. */
    public static final int SIT = 10;
    /** Its last three seconds it is sleepy (a warning to its owner: it is about to turn back). */
    public static final int DROWSY = 60;

    // ------------------------------------------------------------------------------------------------------ the blocks that may live

    /**
     * Whether a block may be infused (the owner: "Exclude containers, bedrock and protected blocks"): a whole block ({@code fullCube}: its
     * collision a full cube, so never half of a door, a bed or a tall plant), drawn as a model ({@code drawn}), with an item to drop it as
     * ({@code item}: never lost if it cannot be put back), never air or a fluid, never one holding data ({@code blockEntity}: chests,
     * furnaces, signs, spawners), never unbreakable ({@code destroySpeed} below zero: bedrock, barriers, portal frames), never a block a move
     * put there for a while ({@code held}: it would come back twice). Protection (claims, spawn protection) is the server's check.
     */
    public static boolean eligible(boolean air, boolean fluid, boolean blockEntity, float destroySpeed, boolean fullCube, boolean drawn,
                                   boolean item, boolean held) {
        return !air && !fluid && !blockEntity && destroySpeed >= 0.0F && fullCube && drawn && item && !held;
    }

    /** Its health by its block's hardness (dirt and sand 14.5, stone 19.5, logs 22, ores 27, obsidian 40): the harder, the tougher. */
    public static float health(float hardness) {
        return 12.0F + 5.0F * clamp(hardness, 0.0F, 5.6F);
    }

    /** Its punch by its block's hardness (dirt and sand 3.5, stone 4.5, logs 5, obsidian 7). */
    public static float punch(float hardness) {
        return 3.0F + clamp(hardness, 0.0F, 4.0F);
    }

    static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    // ------------------------------------------------------------------------------------------------------ its mind

    /** How far from it a hostile creature is noticed, how far from its owner it may wander, and how far is lost (it comes back). */
    public static final double SEEK = 12.0;
    public static final double STRAY = 4.0;
    public static final double LOST = 28.0;
    /** How far its fist reaches past the two bodies' edges. */
    public static final double REACH = 1.1;
    /** A punch's ticks, the tick its fist lands, and the least between two. */
    public static final int PUNCH = 12;
    public static final int PUNCH_HIT = 4;
    public static final int PUNCH_EVERY = 15;
    /** Its walk (the attribute) and how much faster it runs at a foe or after its owner. */
    public static final double SPEED = 0.3;
    public static final double RUN = 1.3;

    /** Whether a punch begun {@code since} ticks ago lands now. */
    public static boolean lands(long since) {
        return since == PUNCH_HIT;
    }

    // ------------------------------------------------------------------------------------------------------ its body (pixels)

    /** Its block standing, a side (pixels); the block it was is 16. */
    public static final double BODY = 14.0;
    /** Its legs: wide, tall, and how far each is out from the middle. */
    public static final double LEG_W = 4.0;
    public static final double LEG_H = 6.0;
    public static final double LEG_X = 3.5;
    /** Its arms: wide, long, how far under the top of the body they hang from, and how much they sink into its sides. */
    public static final double ARM_W = 3.0;
    public static final double ARM_H = 9.0;
    public static final double SHOULDER_DROP = 4.0;
    public static final double ARM_IN = 0.0;
    /** Its height standing (the hitbox's), pixels. */
    public static final double HEIGHT = LEG_H + BODY;

    /** The faces it makes: a frame each in textures/piece/soru/block_homie_face.png (4 across, 16 pixels each; the first two rows in
     * dark ink, the next two the same faces in pale ink, {@link #PALE} on, for dark blocks). */
    public static final int OPEN = 0;
    public static final int BLINK = 1;
    public static final int LAUGH = 2;
    public static final int ANGRY = 3;
    public static final int HURT = 4;
    public static final int SLEEPY = 5;
    public static final int GRIN = 6;
    public static final int DOZE = 7;
    public static final int FACES = 8;
    /** Added to a face for its pale-ink frame (a dark block: obsidian, coal, blackstone). */
    public static final int PALE = 8;
    /** No face yet (the soul still on its way in). */
    public static final int NONE = -1;

    /** A pose: everything the renderer and the preview need, in pixels and degrees. */
    public static final class Pose {
        /** 0 sitting as a block, 1 standing on its legs. */
        public double rise;
        /** The height of its body's bottom over the ground (pixels). */
        public double bodyY;
        /** Its body's side in blocks (1: the block it was; {@link #BODY}/16 standing). */
        public double size;
        /** Squash and stretch: across, up. */
        public double sx = 1.0;
        public double sy = 1.0;
        /** Its body's turn (degrees, + to its left), lean (+ forward) and roll (+ to its right side down). */
        public double yaw;
        public double pitch;
        public double roll;
        /** Arms: forward swing (degrees, + forward), and out from the side (+ outward); right then left. */
        public double armR;
        public double armL;
        public double armOutR;
        public double armOutL;
        /** 0 the arms are in the block, 1 out. */
        public double arms;
        /** Legs: forward swing (degrees). */
        public double legR;
        public double legL;
        /** Which face (one of {@link #OPEN} to {@link #DOZE}). */
        public int face;
    }

    /** Whether a block of map colour {@code rgb} is dark enough for the pale-ink face. */
    public static boolean dark(int rgb) {
        int r = rgb >> 16 & 255;
        int g = rgb >> 8 & 255;
        int b = rgb & 255;
        return 0.2126 * r + 0.7152 * g + 0.0722 * b < 58.0;
    }

    /**
     * Its pose at {@code age} ticks old (with the partial tick), walking ({@code walk} the game's own walk cycle, {@code speed} 0 to 1),
     * {@code punch} ticks into a punch (negative: none) with its {@code left} or right fist, {@code hurt} 0 to 1 (just struck), {@code seed}
     * its own (its blinks and laughs its own).
     */
    public static Pose pose(double age, double walk, double speed, double punch, boolean left, double hurt, int seed, Pose out) {
        Pose p = out == null ? new Pose() : out;
        double still = 1.0 - clamp(speed * 1.6, 0.0, 1.0);
        // ---- standing up and sitting down
        double rise = rise(age);
        double standing = BODY / 16.0;
        p.rise = rise;
        p.size = 1.0 + (standing - 1.0) * clamp(rise * 1.15, 0.0, 1.0);
        p.arms = arms(age);
        p.sx = 1.0;
        p.sy = 1.0;
        p.yaw = 0.0;
        p.pitch = 0.0;
        p.roll = 0.0;
        p.armR = 0.0;
        p.armL = 0.0;
        p.armOutR = 6.0;
        p.armOutL = 6.0;
        p.legR = 0.0;
        p.legL = 0.0;
        double bob = 0.0;
        if (age >= INFUSE && age < TREMBLE + 2) {
            // the soul goes in: the block trembles where it sits
            double k = clamp((age - INFUSE) / 1.5, 0.0, 1.0) * (1.0 - clamp((age - TREMBLE) / 2.0, 0.0, 1.0));
            p.yaw += 5.0 * Math.sin(age * 3.1) * k;
            p.roll += 3.0 * Math.sin(age * 4.3 + 1.0) * k;
            p.sy += 0.04 * Math.sin(age * 5.0) * k;
        }
        // ---- walking: stubby legs, swinging arms, a waddle
        double phase = walk * 0.6662;
        double stride = clamp(speed * 1.5, 0.0, 1.0) * rise;
        p.legR = 42.0 * Math.sin(phase) * stride;
        p.legL = -42.0 * Math.sin(phase) * stride;
        p.armR = -34.0 * Math.sin(phase) * stride;
        p.armL = 34.0 * Math.sin(phase) * stride;
        p.roll += 3.5 * Math.sin(phase) * stride;
        p.pitch += 5.0 * stride;
        bob += 0.6 * Math.abs(Math.cos(phase)) * stride;
        // ---- standing still: it breathes, its arms sway, it looks round
        double b = Math.sin(age * 0.11 + seed * 0.7);
        p.sy += 0.028 * b * still * rise;
        p.sx -= 0.014 * b * still * rise;
        p.armOutR += 3.0 * Math.sin(age * 0.083 + seed) * still;
        p.armOutL += 3.0 * Math.sin(age * 0.083 + seed + 1.9) * still;
        p.yaw += 14.0 * look(age, seed) * still * rise;
        // ---- laughing (the owner: "make them laugh"): it hops, leans back and holds its belly
        double laugh = laughing(age, seed) * still;
        if (laugh > 0.0) {
            double hop = Math.abs(Math.sin(age * 0.95));
            bob += 1.6 * hop * laugh;
            p.pitch -= 9.0 * laugh;
            p.roll += 4.0 * Math.sin(age * 0.95) * laugh;
            p.armR += 38.0 * laugh;
            p.armL += 38.0 * laugh;
            p.armOutR -= 14.0 * laugh;
            p.armOutL -= 14.0 * laugh;
            p.sy += 0.05 * (hop - 0.5) * laugh;
        }
        // ---- a punch: wind up, strike, hold, back
        if (punch >= 0.0 && punch < PUNCH) {
            double wind = punch < 3.0 ? ease(punch / 3.0) : 1.0 - ease(clamp((punch - 3.0) / 1.5, 0.0, 1.0));
            double strike = punch < 3.0 ? 0.0 : punch < 4.5 ? ease((punch - 3.0) / 1.5) : punch < 7.0 ? 1.0
                : 1.0 - ease((punch - 7.0) / (PUNCH - 7.0));
            double arm = -55.0 * wind + 100.0 * strike;
            double other = -28.0 * strike;
            if (left) {
                p.armL = arm;
                p.armR = other;
                p.armOutL = 6.0 - 8.0 * strike;
            } else {
                p.armR = arm;
                p.armL = other;
                p.armOutR = 6.0 - 8.0 * strike;
            }
            double twist = 16.0 * wind - 12.0 * strike;
            p.yaw += left ? -twist : twist;
            p.pitch += -6.0 * wind + 13.0 * strike;
            double squash = punch >= 3.5 && punch < 7.0 ? 1.0 : 0.0;
            p.sx += 0.06 * squash;
            p.sy -= 0.06 * squash;
        }
        // ---- struck: it flinches back
        if (hurt > 0.0) {
            p.pitch -= 15.0 * hurt;
            p.sy -= 0.05 * hurt;
            p.sx += 0.03 * hurt;
        }
        // the arms come out of the block, and go back in
        p.armR *= p.arms;
        p.armL *= p.arms;
        p.armOutR *= p.arms;
        p.armOutL *= p.arms;
        // its feet stay on the ground: a leg swung out lowers the hips by its cosine (the body dips mid-stride, rises as the legs pass),
        // and its foot's leading edge, tipped down by the swing, lifts them by half a foot's width times its sine (never into the ground)
        double swing = Math.toRadians(Math.max(Math.abs(p.legR), Math.abs(p.legL)));
        p.bodyY = (LEG_H * Math.cos(swing) + LEG_W * 0.5 * Math.sin(swing)) * rise + bob * rise;
        p.face = face(age, punch, hurt, laugh, seed);
        return p;
    }

    /** 0 a block sitting, 1 standing: up with a little overshoot as it wakes, down as it settles. */
    public static double rise(double age) {
        if (age <= TREMBLE) {
            return 0.0;
        }
        if (age < WAKE) {
            return back((age - TREMBLE) / (WAKE - TREMBLE));
        }
        double left = LIFE - age;
        if (left <= 0.0) {
            return 0.0;
        }
        if (left < SIT) {
            return ease(left / SIT);
        }
        return 1.0;
    }

    /** 0 its arms in the block, 1 out: they pop out late in the wake, go in early in the sit. */
    public static double arms(double age) {
        double out = clamp((age - (TREMBLE + 4.0)) / (WAKE - TREMBLE - 4.0), 0.0, 1.0);
        double in = clamp((LIFE - age - 2.0) / (SIT - 2.0), 0.0, 1.0);
        return back(Math.min(out, 1.0)) * ease(in);
    }

    /** Its face at {@code age}: waking it blinks, then grins hello; then hurt, angry, laughing, blinking or sleepy, as it is. */
    static int face(double age, double punch, double hurt, double laugh, int seed) {
        double left = LIFE - age;
        if (age < INFUSE || left < 2.0) {
            return NONE; // the soul not in yet, or already gone: only its block (the block it turns back into has no face)
        }
        if (age < TREMBLE + (WAKE - TREMBLE) * 0.6 || left < SIT) {
            return left < SIT ? DOZE : BLINK;
        }
        if (age < WAKE + 24) {
            return GRIN;
        }
        if (hurt > 0.25) {
            return HURT;
        }
        if (punch >= 0.0 && punch < PUNCH + 10) {
            return ANGRY;
        }
        if (laugh > 0.2) {
            return LAUGH;
        }
        boolean blink = blinking(age, seed);
        if (left < DROWSY) {
            return blink || Math.floorMod((long) Math.floor(age / 9.0), 4L) == 0 ? DOZE : SLEEPY;
        }
        if (blink) {
            return BLINK;
        }
        return Math.floorMod((long) Math.floor(age / 100.0) + seed, 5L) == 0 ? GRIN : OPEN;
    }

    /** Whether it blinks at {@code age} (three ticks, every three to five seconds, its own rhythm). */
    public static boolean blinking(double age, int seed) {
        long every = 62L + Math.floorMod(seed * 31L, 41L);
        return Math.floorMod((long) Math.floor(age) + seed * 17L, every) < 3L;
    }

    /** How much it laughs at {@code age}, 0 to 1: a burst of about two seconds every twelve to sixteen, its own, never waking or sleepy. */
    public static double laughing(double age, int seed) {
        if (age < WAKE + 40.0 || age > LIFE - DROWSY) {
            return 0.0;
        }
        double every = 240.0 + Math.floorMod(seed * 7L, 5L) * 20.0;
        double into = (age + Math.floorMod(seed * 53L, 240L)) % every;
        double length = 38.0;
        double start = every - length;
        if (into < start) {
            return 0.0;
        }
        double t = (into - start) / length;
        return Math.min(1.0, Math.min(t / 0.15, (1.0 - t) / 0.2));
    }

    /** Where it looks, -1 to 1 (a slow wander of its own). */
    static double look(double age, int seed) {
        double a = age * 0.021 + seed * 1.3;
        return clamp(0.7 * Math.sin(a) + 0.45 * Math.sin(a * 2.3 + 0.8), -1.0, 1.0) * clamp(Math.abs(Math.sin(a * 0.37)) * 1.6, 0.0, 1.0);
    }

    static double ease(double t) {
        t = clamp(t, 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    /** Up past one and back (a spring). */
    static double back(double t) {
        t = clamp(t, 0.0, 1.0);
        double c = 1.9;
        double u = t - 1.0;
        return 1.0 + (c + 1.0) * u * u * u + c * u * u;
    }

    /** The yaw a block's face turned to {@code yaw} squares to (the nearest quarter turn): as it wakes and as it settles. */
    public static float square(float yaw) {
        return (float) (Math.round(yaw / 90.0) * 90.0);
    }

    /**
     * Quarter turns (clockwise seen from above, 0 to 3) a homie facing {@code yaw} turns its block by: its block is kept as it would stand
     * facing south (yaw 0, its face on its south side), so the block a homie stands up from and the block it sits back down into look
     * exactly as it is drawn (a log lying east-west stays so, whichever way it faces).
     */
    public static int quarters(float yaw) {
        return (int) Math.floorMod(Math.round(yaw / 90.0), 4L);
    }

    /** {@code from} turned {@code t} of the way to {@code to} the short way round (degrees). */
    public static float turn(float from, float to, float t) {
        float d = ((to - from) % 360.0F + 540.0F) % 360.0F - 180.0F;
        return from + d * t;
    }
}
