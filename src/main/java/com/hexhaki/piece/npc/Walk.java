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
package com.hexhaki.piece.npc;

/**
 * How a grown-up walks (pure): what each gait adds to the game's own stride. The whole body's roll, lean, bob and the shoulders' turn, how
 * far the arms and the legs swing and where the arms are carried, the head's set. A temper has walks that suit it ({@link #of}); a run or
 * a fight has none of it ({@link #weight}).
 */
public enum Walk {
    PLAIN(0, 0, 0, 0, 1, 0, 0, 1, 0, 0, 0),
    /** Somewhere to be: long steps, the arms working. */
    BRISK(1.0F, 2.0F, 0.35F, 6.0F, 1.3F, 0, 0, 1.14F, 0, -2.0F, 0),
    /** Nowhere to be: short easy steps, the arms loose, looking about. */
    STROLL(1.6F, -1.5F, 0.3F, 3.0F, 0.7F, 2.5F, 0, 0.86F, 0, -4.0F, 3.0F),
    /** The street is his: the shoulders rolling, the arms wide, the chin up. */
    SWAGGER(3.6F, -3.5F, 0.4F, 11.0F, 0.95F, 10.0F, 0, 1.04F, 3.0F, -7.0F, 2.0F),
    /** Not to be noticed: small steps, the hands held before them, the eyes down. */
    SHY(0.6F, 2.5F, 0.15F, 1.5F, 0.12F, 0, -25.0F, 0.74F, -1.0F, 12.0F, 0),
    /** Upright, the hands behind the back. */
    PROPER(0.5F, -2.0F, 0.2F, 2.0F, 0.1F, 0, 30.0F, 0.9F, 0, -3.0F, 0),
    /** Years at sea: rolling from foot to foot, the feet wide. */
    SAILOR(4.4F, -0.5F, 0.5F, 5.0F, 0.85F, 6.0F, 0, 0.92F, 5.0F, 0, -3.0F),
    /** A spring in the step. */
    BOUNCY(1.4F, 0, 1.3F, 5.0F, 1.2F, 2.0F, 0, 0.98F, 0, -3.0F, 5.0F, 0.5F),
    /** One foot before the other, light, the arms quiet. */
    GRACEFUL(2.0F, -1.5F, 0.25F, 5.0F, 0.62F, 1.5F, 0, 0.95F, -2.5F, -2.0F, 1.0F, 0.7F),
    /** Every eye on the street hers: long crossing steps, the hips going with them, the shoulders back, the chin up. */
    STRUT(1.1F, -3.0F, 0.55F, 9.0F, 0.9F, 1.5F, 0, 1.12F, -4.5F, -7.0F, 2.0F, 1.05F),
    /** In no hurry and sure of herself: slow, the hips from side to side, the arms easy. */
    SASHAY(1.6F, -2.5F, 0.3F, 5.5F, 0.55F, 1.5F, 0, 0.98F, -5.0F, -5.0F, 3.5F, 1.25F),
    /** A stage of her own: one foot right before the other, the hips far over, the arms swinging in across her. */
    CATWALK(0.8F, -3.0F, 0.4F, 10.0F, 1.0F, 0, 0, 1.14F, -6.0F, -6.0F, 1.0F, 1.55F, 15.0F),
    /** A hand on her hip, the other arm swinging. */
    HAND_ON_HIP(new float[] {17.0F, -12.0F, 7.0F}, 0, 1.4F, -2.5F, 0.35F, 6.0F, 0.95F, 1.0F, 0, 1.02F, -4.5F, -5.0F, 3.0F, 1.35F, 6.0F),
    /** Easy and pretty: every few steps a hand goes through her hair. */
    HAIR_FLICK(new float[] {-156.0F, 0.0F, 6.0F}, 9, 1.4F, -2.0F, 0.35F, 5.0F, 0.6F, 1.0F, 0, 0.98F, -4.5F, -4.0F, 4.5F, 1.15F, 4.0F),
    /** Her hands together before her, small light steps, the head a little to a side and the other. */
    DAINTY(0.7F, -1.0F, 0.45F, 2.5F, 0.12F, 0, -24.0F, 0.78F, -3.5F, 0, 4.5F, 0.8F),
    /** Her hands behind her back, a spring in every step, the head going with it. */
    LILTING(1.6F, -2.0F, 1.25F, 4.0F, 0.12F, 0, 28.0F, 0.96F, -2.5F, -4.0F, 7.0F, 0.9F),
    /** Nearly a skip: high on her toes, the arms swinging long and close by her. */
    SKIPPING(1.2F, -1.5F, 1.55F, 7.0F, 1.4F, 0, 0, 1.06F, -2.5F, -5.0F, 6.0F, 0.7F, 8.0F),
    /** The chest out and the shoulders square, long sure steps, the chin up. */
    PROUD(1.4F, -3.5F, 0.35F, 10.0F, 1.05F, 6.0F, 0, 1.16F, 2.0F, -5.0F, 0),
    /** Heavy and ready: the shoulders swinging hard against the hips, the arms quiet by them, the eyes ahead. */
    PROWL(2.6F, -1.5F, 0.2F, 13.0F, 0.6F, 7.0F, 0, 1.02F, 2.5F, 0, 0),
    /** A hand at the belt, where a blade would hang; the other arm swinging, the back straight. */
    AT_BELT(new float[] {-15.0F, 0.0F, -9.0F}, 0, 1.8F, -2.5F, 0.3F, 7.0F, 0.95F, 5.0F, 0, 1.06F, 2.0F, -4.0F, 0),
    /** In the ranks (landing/Column): upright, the arms swinging straight and high, the eyes front; nobody's walk of their own. */
    MARCH(0, -1.0F, 0.35F, 2.0F, 1.45F, 0, 0, 1.12F, -0.5F, -2.0F, 0);

    /** What {@link #pose} writes: degrees, but the bob (pixels up) and the arms' and the legs' share of their swing. */
    public static final int ROLL = 0;
    public static final int LEAN = 1;
    public static final int BOB = 2;
    public static final int TWIST = 3;
    public static final int ARMS = 4;
    public static final int ARM_OUT = 5;
    public static final int ARM_SET = 6;
    public static final int LEGS = 7;
    public static final int LEG_OUT = 8;
    public static final int HEAD_DOWN = 9;
    public static final int HEAD_TILT = 10;
    /** How far the hips go to a side (pixels, + the left), over the foot on the ground. */
    public static final int HIPS = 11;
    /** How far in across the body an arm swinging ahead comes. */
    public static final int ARM_IN = 12;
    public static final int WEIGHT = 13;
    /** How far (0 to 1) one hand has something of its own to do. */
    public static final int HAND = 14;
    /** ... and that arm's turn about x, y and z (degrees, as a right arm's). */
    public static final int HAND_TURN = 15;
    public static final int CHANNELS = 18;

    /** The game's own stride: a cycle of the legs this far along the walk (LivingEntityRenderer's limb swing). */
    static final float STRIDE = 0.6662F;

    private final float[] own;
    /** Where one hand is while the other swings (the right arm's turn: degrees x, y, z), or null; with {@link #every}, only now and then. */
    private final float[] hand;
    private final int every;

    Walk(float... own) {
        this(null, 0, own);
    }

    Walk(float[] hand, int every, float... own) {
        this.own = java.util.Arrays.copyOf(own, WEIGHT);
        this.hand = hand;
        this.every = every;
    }

    /** How far the hand is there, {@code step} (radians of the stride) along: always, or for two strides of every {@link #every}. */
    private float busy(double step) {
        if (this.hand == null) {
            return 0.0F;
        }
        if (this.every == 0) {
            return 1.0F;
        }
        double stride = step / (Math.PI * 2.0);
        double at = stride - Math.floor(stride / this.every) * this.every;
        return smooth((float) (at / 0.7)) * smooth((float) ((2.6 - at) / 0.7));
    }

    /** How much of a walk shows at the game's limb swing amount: none standing, all of it at a walk, none at a run. */
    public static float weight(float amount) {
        return smooth(amount / 0.16F) * (1.0F - smooth((amount - 0.62F) / 0.28F));
    }

    static float smooth(float t) {
        float c = Math.max(0.0F, Math.min(1.0F, t));
        return c * c * (3.0F - 2.0F * c);
    }

    /** This walk {@code swing} along its way, at the limb swing amount {@code amount}, into {@code out}. */
    public void pose(float swing, float amount, float[] out) {
        float w = this == PLAIN ? 0.0F : weight(amount);
        double step = swing * STRIDE;
        // the weight goes over the foot on the ground: with the legs' swing a quarter behind it
        out[ROLL] = (float) Math.sin(step) * this.own[ROLL] * w;
        out[LEAN] = this.own[LEAN] * w;
        out[BOB] = (float) Math.abs(Math.sin(step)) * this.own[BOB] * w;
        out[TWIST] = -(float) Math.cos(step) * this.own[TWIST] * w; // the shoulder forward over the leg that is back
        out[ARMS] = 1.0F + (this.own[ARMS] - 1.0F) * w;
        out[ARM_OUT] = this.own[ARM_OUT] * w;
        out[ARM_SET] = this.own[ARM_SET] * w;
        out[LEGS] = 1.0F + (this.own[LEGS] - 1.0F) * w;
        out[LEG_OUT] = this.own[LEG_OUT] * w;
        out[HEAD_DOWN] = this.own[HEAD_DOWN] * w;
        out[HEAD_TILT] = (float) Math.sin(step * 0.5) * this.own[HEAD_TILT] * w;
        out[HIPS] = -(float) Math.sin(step) * this.own[HIPS] * w;
        out[ARM_IN] = this.own[ARM_IN] * w;
        out[WEIGHT] = w;
        out[HAND] = this.busy(step) * w;
        for (int i = 0; i < 3; i++) {
            out[HAND_TURN + i] = this.hand == null ? 0.0F : this.hand[i];
        }
    }

    /** The walk of one of {@code temper}, a woman or a man, the {@code seed} their own. */
    public static Walk of(SeaTalk.Temper temper, int seed, boolean woman) {
        Walk[] some = woman ? hers(temper) : his(temper);
        return some[Math.floorMod(seed * 0x9E3779B1 >>> 9, some.length)];
    }

    /** Hers are light and close by the body, the hips in them, the arms never held off her; the timid keep their hands before them. */
    private static Walk[] hers(SeaTalk.Temper temper) {
        return switch (temper) {
            case ROWDY -> new Walk[] {STRUT, CATWALK, HAND_ON_HIP, SKIPPING};
            case CUNNING, SHREWD -> new Walk[] {SASHAY, CATWALK, HAIR_FLICK, HAND_ON_HIP};
            case LOYAL -> new Walk[] {STRUT, LILTING, SASHAY, BOUNCY};
            case DUTIFUL -> new Walk[] {STRUT, PROPER, DAINTY};
            case STERN -> new Walk[] {STRUT, CATWALK, PROPER};
            case EASY -> new Walk[] {SASHAY, HAIR_FLICK, GRACEFUL, LILTING};
            case KIND -> new Walk[] {GRACEFUL, DAINTY, SASHAY, LILTING};
            case TIMID -> new Walk[] {DAINTY, SHY, GRACEFUL};
            case GRUFF -> new Walk[] {STRUT, HAND_ON_HIP, CATWALK};
            case CHATTY -> new Walk[] {SKIPPING, LILTING, HAIR_FLICK, SASHAY};
            default -> new Walk[] {PLAIN};
        };
    }

    /** His are upright and sure, whatever his temper: the chest out, long steps, the eyes ahead; nobody creeps, dawdles for want of nerve or minces. */
    private static Walk[] his(SeaTalk.Temper temper) {
        return switch (temper) {
            case ROWDY -> new Walk[] {SWAGGER, SAILOR, PROWL};
            case CUNNING -> new Walk[] {PROWL, STROLL, AT_BELT};
            case LOYAL -> new Walk[] {PROUD, SAILOR, BRISK};
            case DUTIFUL -> new Walk[] {BRISK, PROPER, PROUD};
            case STERN -> new Walk[] {PROUD, PROPER, AT_BELT};
            case EASY -> new Walk[] {STROLL, SAILOR, AT_BELT};
            case KIND -> new Walk[] {PROUD, BRISK, AT_BELT};
            case TIMID -> new Walk[] {BRISK, PROUD};
            case GRUFF -> new Walk[] {SWAGGER, SAILOR, PROWL};
            case CHATTY -> new Walk[] {SWAGGER, BRISK, PROUD};
            case SHREWD -> new Walk[] {PROPER, PROUD, AT_BELT};
            default -> new Walk[] {PLAIN};
        };
    }
}
