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
package com.hexhaki.piece.allo;

import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;

/**
 * The Ryu Ryu no Mi, Model: Allosaurus: its forms, the same on the server (server/AlloServer, AlloMoves) and on every client
 * (client/allo/AlloFx). Three bodies: the human, the hybrid (assets/hexhaki/allo/hybrid.sry, 3.9 blocks tall) and the full beast
 * (beast.sry, 12 blocks tall and 23.5 long). Every change between them, and Extinction Event, is HexB1tDev's own clip on the
 * transformation rig (shift.sry), which holds the player's stand-in, the hybrid and the beast at once and scales each in and out at its
 * root; the stand-in wears the player's own skin (client/allo/AlloFx).
 * Here: the phases and their times, the clips by name with their lengths and the moments they strike on (the pack's cue sheet, checked
 * against the clips by AlloTests), and the pose: the gait (idle, walk, run) crossfaded by speed and played as fast as the body goes, a
 * held clip and a move's clip laid over it, the head turned to the look.
 */
public final class AlloForm {
    private AlloForm() {
    }

    // ------------------------------------------------------------------------------------------------------ the phases

    public static final int HUMAN = 0;
    /** The human hunching, swelling and roaring into the hybrid (z_transform). */
    public static final int SHIFT = 1;
    public static final int HYBRID = 2;
    /** The hybrid shrinking back into the human (z_revert). */
    public static final int REVERT = 3;
    /** The hybrid dropping forward into the full beast (n_transform). */
    public static final int GROW = 4;
    public static final int BEAST = 5;
    /** The beast rising back into the hybrid (n_revert). */
    public static final int SHRINK = 6;
    /** The beast shrinking straight back into the human (z_beast_revert). */
    public static final int BEAST_REVERT = 7;
    /** Extinction Event from the hybrid (m_extinction: the hybrid becomes the beast at 3.025 seconds and the hybrid again at its end). */
    public static final int EXTINCTION = 8;
    /** Extinction Event from the beast (m_beast: the beast throughout). */
    public static final int EXTINCTION_BEAST = 9;

    /** The changes' clips on the transformation rig, by phase (null: none). */
    static final String[] SHIFT_CLIPS = {null, "z_transform", null, "z_revert", "n_transform", null, "n_revert", "z_beast_revert",
        "m_extinction", "m_beast"};
    /** Each phase's length in ticks (0: it stays): its clip's own length. */
    static final int[] LENGTHS = {0, 38, 0, 26, 45, 0, 32, 35, 228, 228};

    public static int length(int phase) {
        return phase < 0 || phase >= LENGTHS.length ? 0 : LENGTHS[phase];
    }

    /** The phase {@code phase} becomes when its time is up. */
    public static int next(int phase) {
        return switch (phase) {
            case SHIFT, SHRINK, EXTINCTION -> HYBRID;
            case GROW, EXTINCTION_BEAST -> BEAST;
            case REVERT, BEAST_REVERT -> HUMAN;
            default -> phase;
        };
    }

    /** The clip {@code phase} plays on the transformation rig (null: none). */
    public static String shiftClip(int phase) {
        return phase < 0 || phase >= SHIFT_CLIPS.length ? null : SHIFT_CLIPS[phase];
    }

    /** Whether {@code phase} is a form (the changes and the ultimate included). */
    public static boolean out(int phase) {
        return phase != HUMAN;
    }

    /** Whether the body is the beast's in {@code phase} (its size, its reach): the change into it on, the way out of it on. */
    public static boolean big(int phase) {
        return phase == GROW || phase == BEAST || phase == SHRINK || phase == BEAST_REVERT || phase == EXTINCTION_BEAST;
    }

    /** Whether Extinction Event is under way in {@code phase}. */
    public static boolean extinction(int phase) {
        return phase == EXTINCTION || phase == EXTINCTION_BEAST;
    }

    public static final int MODEL_HYBRID = 0;
    public static final int MODEL_BEAST = 1;
    public static final int MODEL_SHIFT = 2;

    /** The model drawn in {@code phase} (-1: the human, drawn by the game). */
    public static int model(int phase) {
        return switch (phase) {
            case HYBRID -> MODEL_HYBRID;
            case BEAST -> MODEL_BEAST;
            case HUMAN -> -1;
            default -> MODEL_SHIFT;
        };
    }

    /** Blocks a model unit: the pack's own size (16 pixels a block), the beast's doubled size built into its rigs. */
    public static final float SCALE = 1.0F;

    // ------------------------------------------------------------------------------------------------------ the clips

    /** The forms' clips by the names the bake gives them, in the order of their numbers here. */
    public static final String[] CLIPS = {"idle", "walk", "run", "look_around", "alert", "sniff", "jaw_flex", "threat", "tail_flick",
        "guard_enter", "guard", "guard_exit", "hit", "m1_1", "m1_2", "m1_3", "m1_4", "x_grab", "x_carry", "x_shake", "x_throw", "x_slam",
        "x_miss", "c_sweep", "c_return", "v_inhale", "v_charge", "v_release", "v_sustain", "v_recover", "v_roar", "b_ready", "b_charge",
        "b_cross", "b_x_calibur", "x_bite", "c_double", "b_windup", "stampede", "b_toss", "b_brake"};
    public static final int IDLE = 0;
    public static final int WALK = 1;
    public static final int RUN = 2;
    public static final int LOOK_AROUND = 3;
    public static final int ALERT = 4;
    public static final int SNIFF = 5;
    public static final int JAW_FLEX = 6;
    public static final int THREAT = 7;
    public static final int TAIL_FLICK = 8;
    public static final int GUARD_ENTER = 9;
    public static final int GUARD = 10;
    public static final int GUARD_EXIT = 11;
    public static final int HIT = 12;
    public static final int M1_1 = 13;
    public static final int M1_4 = 16;
    public static final int X_GRAB = 17;
    public static final int X_CARRY = 18;
    public static final int X_SHAKE = 19;
    public static final int X_THROW = 20;
    public static final int X_SLAM = 21;
    public static final int X_MISS = 22;
    public static final int C_SWEEP = 23;
    public static final int C_RETURN = 24;
    public static final int V_INHALE = 25;
    public static final int V_CHARGE = 26;
    public static final int V_RELEASE = 27;
    public static final int V_SUSTAIN = 28;
    public static final int V_RECOVER = 29;
    public static final int V_ROAR = 30;
    public static final int B_READY = 31;
    public static final int B_CHARGE = 32;
    public static final int B_CROSS = 33;
    public static final int B_X_CALIBUR = 34;
    public static final int X_BITE = 35;
    public static final int C_DOUBLE = 36;
    public static final int B_WINDUP = 37;
    public static final int STAMPEDE = 38;
    public static final int B_TOSS = 39;
    public static final int B_BRAKE = 40;

    /** The one-shots played now and then over the idle, both forms' (a step or a move cuts them short). */
    public static final int[] EXTRAS = {LOOK_AROUND, ALERT, SNIFF, JAW_FLEX, THREAT, TAIL_FLICK};
    /** The clips held looping while a move holds them. */
    public static final int[] LOOPS = {GUARD, X_CARRY, V_CHARGE, V_SUSTAIN, B_CHARGE, STAMPEDE};
    /** The clips that end on a pose held into the loop that follows them (never faded out). */
    public static final int[] INTO_LOOPS = {GUARD_ENTER, X_GRAB, V_INHALE, V_RELEASE, B_READY, B_WINDUP};

    static boolean in(int[] list, int clip) {
        for (int c : list) {
            if (c == clip) {
                return true;
            }
        }
        return false;
    }

    public static boolean extra(int clip) {
        return in(EXTRAS, clip);
    }

    public static boolean loops(int clip) {
        return in(LOOPS, clip);
    }

    public static boolean intoLoop(int clip) {
        return in(INTO_LOOPS, clip);
    }

    /** Each clip's length in seconds, the hybrid's and the beast's (0: the form has none): the pack's clip sheet. */
    static final float[] HYBRID_SECONDS = {3.8F, 1.12F, 0.7F, 3.22F, 1.51F, 2.84F, 2.71F, 2.19F, 1.72F, 0.38F, 2.12F, 0.37F, 0.61F, 0.43F,
        0.47F, 0.57F, 0.72F, 0.86F, 1.6F, 0.95F, 0.91F, 0.88F, 0.49F, 0.86F, 0.91F, 0.77F, 1.23F, 0.34F, 1.1F, 0.72F, 2.41F, 0.43F, 1.04F,
        1.87F, 2.21F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F};
    static final float[] BEAST_SECONDS = {3.8F, 1.42F, 0.82F, 3.22F, 1.51F, 2.84F, 2.71F, 2.19F, 1.72F, 0.38F, 2.12F, 0.37F, 0.61F, 0.43F,
        0.47F, 0.57F, 0.72F, 0.86F, 1.6F, 0.95F, 0.91F, 0.88F, 0.49F, 0.86F, 0.91F, 0.77F, 1.23F, 0.34F, 1.1F, 0.72F, 2.41F, 0.0F, 0.0F,
        0.0F, 0.0F, 1.06F, 1.59F, 0.62F, 0.608F, 0.86F, 0.72F};

    /** {@code clip}'s length in ticks in the hybrid or ({@code beast}) the beast (0: the form has none). */
    public static int ticks(int clip, boolean beast) {
        float[] s = beast ? BEAST_SECONDS : HYBRID_SECONDS;
        return clip < 0 || clip >= s.length ? 0 : Math.round(s[clip] * 20.0F);
    }

    /** Whether the form has {@code clip}. */
    public static boolean has(int clip, boolean beast) {
        return ticks(clip, beast) > 0;
    }

    // ------------------------------------------------------------------------------------------------------ the beats

    /** The bites' jaws closing (ticks from each bite's start; the pack's cue sheet: 0.185, 0.205, 0.28, 0.36 seconds). */
    public static final int[] BITES = {4, 4, 6, 7};
    /** Predator's Grasp: the jaw closing on the one seized, the throw's let go, the slam's low point. */
    public static final int GRAB_AT = 8;
    public static final int THROW_AT = 10;
    public static final int SLAM_AT = 10;
    /** The beast's extra snap (x_bite): its jaws closing. */
    public static final int BITE_AT = 9;
    /** Cretaceous Whiplash: the tail across the front, the upward return; the beast's double sweep's two turns. */
    public static final int SWEEP_AT = 8;
    public static final int RETURN_AT = 9;
    public static final int[] DOUBLE_AT = {8, 23};
    /** Tyrant's Roar: the whole roar's full extension (v_roar). */
    public static final int ROAR_AT = 15;
    /** X Calibur's blows (b_x_calibur: the two diagonals, the descending cross) and the beast's toss out of the stampede. */
    public static final int[] CALIBUR_AT = {12, 19, 35};
    public static final int TOSS_AT = 8;
    /** The changes' roars: the jaws opening into the hybrid's (z_transform) and the beast's (n_transform) roar, measured off the jaw. */
    public static final int SHIFT_ROAR = 19;
    public static final int GROW_ROAR = 22;
    /** And the ticks the new body bursts out of the old one: the ground feels its weight. */
    public static final int SHIFT_BURST = 11;
    public static final int GROW_BURST = 15;

    /** Extinction Event's moments (ticks from its start; the cue sheet's seconds times 20, rounded). */
    public static final int EX_RISING = 29;
    public static final int EX_CATCH = 36;
    public static final int EX_RELEASE = 46;
    public static final int EX_LANDING = 53;
    public static final int EX_BEAST = 61;
    public static final int[] EX_RUSHES = {75, 95, 118};
    public static final int EX_SCOOP = 137;
    public static final int EX_TOSS = 143;
    public static final int EX_LEAP = 152;
    public static final int EX_AERIAL = 164;
    public static final int EX_IMPACT = 182;
    public static final int EX_ROAR = 201;
    public static final int EX_RETURN = 222;

    // ------------------------------------------------------------------------------------------------------ the pose

    /** What a client knows of one form this frame, to pose it. */
    public static final class Motion {
        /** The gaits' weights (idle, walk, run: they add to 1) and the cycle they share (0 to 1). */
        public final float[] gaits = {1.0F, 0.0F, 0.0F};
        public float cycle;
        /** A clip over the gait ({@link #CLIPS}; -1 none), how far into it (ticks) and how much of it shows. */
        public int action = -1;
        public float actionTicks;
        public float actionWeight;
        /** A clip held looping over the gait while a move holds it, its ticks and weight. */
        public int hold = -1;
        public float holdTicks;
        public float holdWeight;
        /** Where its user looks against the body: down (the game's pitch) and to the right of its facing (degrees). */
        public float look;
        public float turn;
    }

    /**
     * The gaits' natural speeds (blocks a tick: the planted foot's speed in the clips, tools/preview/AlloPreview --beats), the hybrid's
     * and the beast's, and where each form's run takes over (blocks a tick over the ground): the hybrid stalks on its walk (a crouched
     * player's pace) and jogs on its run from a walking player's; the beast strides on its walk up to a sprint and charges past it.
     */
    static final float[] WALK_NATURAL = {0.063F, 0.182F};
    static final float[] RUN_NATURAL = {0.24F, 0.76F};
    static final float WALK_FROM = 0.02F;
    static final float[] RUN_FROM = {0.2F, 0.34F};

    /** The gaits' weights for a speed over the ground (idle, walk, run) into {@code out}, and how fast the leading one is played. */
    public static float gait(float speed, boolean beast, float[] out) {
        java.util.Arrays.fill(out, 0.0F);
        int f = beast ? 1 : 0;
        if (speed < WALK_FROM) {
            float u = Math.max(0.0F, speed / WALK_FROM);
            out[0] = 1.0F - u * 0.5F;
            out[1] = u * 0.5F;
            return 1.0F;
        }
        float walk = Math.max(0.6F, Math.min(2.2F, speed / WALK_NATURAL[f]));
        if (speed < RUN_FROM[f] - 0.04F) {
            out[1] = 1.0F;
            return walk;
        }
        float u = Math.min(1.0F, (speed - (RUN_FROM[f] - 0.04F)) / 0.08F);
        out[1] = 1.0F - u;
        out[2] = u;
        return u < 0.5F ? walk : Math.max(0.5F, Math.min(2.2F, speed / RUN_NATURAL[f]));
    }

    /**
     * How much of a move's clip shows {@code ticks} into it: in over 2 ticks, out over its last 4, but a clip that leads into a loop
     * ({@link #INTO_LOOPS}) is held whole to its end, the loop taking over from its last pose.
     */
    public static float actionWeight(int clip, float ticks, boolean beast) {
        int length = ticks(clip, beast);
        if (clip < 0 || ticks < 0.0F || ticks >= length) {
            return 0.0F;
        }
        float in = Math.min(1.0F, (ticks + 1.0F) / 2.0F);
        float out = intoLoop(clip) ? 1.0F : Math.min(1.0F, (length - ticks) / 4.0F);
        return Math.max(0.0F, Math.min(in, out));
    }

    /**
     * Its pose: the gaits crossfaded at their shared cycle (the idle on its own clock, {@code seconds}), a held clip and a move's clip
     * over them, the neck and skull turned toward the look. Solved.
     */
    public static void pose(DragonModel m, DragonPose pose, Motion mo, float seconds) {
        pose.rest();
        float total = 0.0F;
        for (int g = 0; g < 3; g++) {
            float w = mo.gaits[g];
            if (w <= 0.001F) {
                continue;
            }
            DragonModel.Clip clip = m.clips.get(CLIPS[g]);
            if (clip == null) {
                continue;
            }
            float at = g == IDLE ? seconds : mo.cycle * clip.seconds();
            total += w;
            pose.clip(clip, at, true, w / total);
        }
        if (mo.hold >= 0 && mo.holdWeight > 0.001F) {
            DragonModel.Clip clip = m.clips.get(CLIPS[mo.hold]);
            if (clip != null) {
                pose.clip(clip, mo.holdTicks / 20.0F, true, mo.holdWeight);
            }
        }
        if (mo.action >= 0 && mo.actionWeight > 0.001F) {
            DragonModel.Clip clip = m.clips.get(CLIPS[mo.action]);
            if (clip != null) {
                pose.clip(clip, mo.actionTicks / 20.0F, false, mo.actionWeight);
            }
        }
        float free = 1.0F - 0.75F * Math.max(0.0F, Math.min(1.0F, Math.max(mo.actionWeight, mo.holdWeight)));
        float down = Math.max(-30.0F, Math.min(35.0F, mo.look)) * free;
        float side = Math.max(-50.0F, Math.min(50.0F, mo.turn)) * free;
        // the forms face -z in their models (as Blockbench builds them): a look down (a positive pitch) turns the snout down about -x,
        // a look to the right (a positive turn) about -y
        int neck = m.bone("neck");
        int skull = m.bone("skull");
        if (neck >= 0) {
            pose.bend(neck, -side * 0.45F, 0.0F, 1.0F, 0.0F);
            pose.bend(neck, -down * 0.35F, 1.0F, 0.0F, 0.0F);
        }
        if (skull >= 0) {
            pose.bend(skull, -side * 0.4F, 0.0F, 1.0F, 0.0F);
            pose.bend(skull, -down * 0.45F, 1.0F, 0.0F, 0.0F);
        }
        pose.solve();
    }

    /** The transformation rig posed {@code ticks} into {@code phase}'s clip (the rest pose if it has none). Solved. */
    public static void shift(DragonModel m, DragonPose pose, int phase, float ticks) {
        pose.rest();
        String name = shiftClip(phase);
        DragonModel.Clip clip = name == null ? null : m.clips.get(name);
        if (clip != null) {
            pose.clip(clip, Math.max(0.0F, Math.min(clip.seconds(), ticks / 20.0F)), false, 1.0F);
        }
        pose.solve();
    }
}
