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
package com.hexhaki.piece.lucci;

import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;

/**
 * The Neko Neko no Mi, Model: Leopard: its forms, the same on the server (server/LucciServer, LucciMoves) and on every client
 * (client/lucci/LucciFx). Three forms on one key: the human, the hybrid (assets/hexhaki/lucci/hybrid.sry) and the awakened form
 * (awakened.sry, its black flame ribbon a part of its rig, there in every clip). The change into the hybrid and the way back are made
 * at once inside a cloud of white smoke that hides the body, never by swelling or shrinking it; the awakening plays HexB1tDev's own
 * transformation (awaken.sry: the hybrid's body giving way to the awakened one in a blaze of animated flame, the ribbon with it), the
 * mane bursting into black fire as it roars.
 * Here: the phases and their times, the scale, the clips by name with their lengths and the moments their blows land (read off the
 * clips' pose beats, not their ends: tools/lucci_bake.py and LucciTests check them against the models), and the pose: the gait
 * (idle, walk, run) crossfaded by speed and played as fast as the body goes (the awakened form's gallop entered and left through its
 * own transitions instead), a move's clip laid over it, the head turned to the look.
 */
public final class LucciForm {
    private LucciForm() {
    }

    // ------------------------------------------------------------------------------------------------------ the phases

    public static final int HUMAN = 0;
    /** The human swelling into the hybrid. */
    public static final int SHIFT = 1;
    public static final int HYBRID = 2;
    /** The hybrid becoming the awakened form (HexB1tDev's transformation clip). */
    public static final int AWAKENING = 3;
    public static final int AWAKENED = 4;
    /** A form shrinking back into the human: from the hybrid, from the awakened form. */
    public static final int REVERT_HYBRID = 5;
    public static final int REVERT_AWAKENED = 6;

    public static final int SHIFT_TICKS = 10;
    /** The transformation clip's own length (2.4 seconds). */
    public static final int AWAKEN_TICKS = 48;
    public static final int REVERT_TICKS = 10;

    /** How long {@code phase} lasts before the next (0: it stays). */
    public static int length(int phase) {
        return switch (phase) {
            case SHIFT -> SHIFT_TICKS;
            case AWAKENING -> AWAKEN_TICKS;
            case REVERT_HYBRID, REVERT_AWAKENED -> REVERT_TICKS;
            default -> 0;
        };
    }

    /** The phase {@code phase} becomes when its time is up. */
    public static int next(int phase) {
        return switch (phase) {
            case SHIFT -> HYBRID;
            case AWAKENING -> AWAKENED;
            case REVERT_HYBRID, REVERT_AWAKENED -> HUMAN;
            default -> phase;
        };
    }

    /** Whether {@code phase} is a form (the change into it and the way back included). */
    public static boolean out(int phase) {
        return phase != HUMAN;
    }

    /** Whether the moves of the hybrid answer in {@code phase}. */
    public static boolean hybrid(int phase) {
        return phase == HYBRID;
    }

    /** Whether the moves of the awakened form answer in {@code phase}. */
    public static boolean awakened(int phase) {
        return phase == AWAKENED;
    }

    /** The model drawn in {@code phase}: {@link #MODEL_HYBRID}, {@link #MODEL_AWAKENED}, {@link #MODEL_AWAKEN} (or -1: the human). */
    public static final int MODEL_HYBRID = 0;
    public static final int MODEL_AWAKENED = 1;
    public static final int MODEL_AWAKEN = 2;

    public static int model(int phase) {
        return switch (phase) {
            case SHIFT, HYBRID, REVERT_HYBRID -> MODEL_HYBRID;
            case AWAKENING -> MODEL_AWAKEN;
            case AWAKENED, REVERT_AWAKENED -> MODEL_AWAKENED;
            default -> -1;
        };
    }

    /**
     * Blocks a model unit: the hybrid (5.5 units, its ears' tips) stands about 3 blocks, the awakened form (8.1 to the crown of its
     * flames, its rig 1.21 times the hybrid's) about 4.5: more than twice a person's height.
     */
    public static final float SCALE = 0.55F;
    /** The form's height to its shoulders (blocks): where the chest is for the moves; the awakened form's, 1.21 times its size. */
    public static final double CHEST = 2.1;
    public static final double AWAKENED_CHEST = 2.85;

    /** The tick of a change its swap is made at: inside the cloud of smoke, once it hides the body whole. */
    public static final float SWAP = 3.0F;

    /**
     * Whether the form is drawn {@code ticks} into {@code phase}, 1 or 0: a form never swells or shrinks; it is swapped for the human (and
     * back) at once, at {@link #SWAP}, inside the cloud of smoke the change bursts in.
     */
    public static float grow(int phase, float ticks) {
        return switch (phase) {
            case SHIFT -> ticks >= SWAP ? 1.0F : 0.0F;
            case REVERT_HYBRID, REVERT_AWAKENED -> ticks < SWAP ? 1.0F : 0.0F;
            case HUMAN -> 0.0F;
            default -> 1.0F;
        };
    }

    /** How far the camera has drawn back for the form {@code ticks} into {@code phase} (0 the human's, 1 the form's): eased, never a jump. */
    public static float camera(int phase, float ticks) {
        return switch (phase) {
            case SHIFT -> ease(ticks / SHIFT_TICKS);
            case REVERT_HYBRID, REVERT_AWAKENED -> 1.0F - ease(ticks / REVERT_TICKS);
            case HUMAN -> 0.0F;
            default -> 1.0F;
        };
    }

    /** Whether the human is hidden {@code ticks} into {@code phase} (the form drawn instead). */
    public static boolean humanHidden(int phase, float ticks) {
        return grow(phase, ticks) > 0.5F;
    }

    static float ease(float u) {
        float t = Math.max(0.0F, Math.min(1.0F, u));
        return t * t * (3.0F - 2.0F * t);
    }

    // ------------------------------------------------------------------------------------------------------ the clips

    /** The clips by the names the bake gives them, in the order of their numbers here. */
    public static final String[] CLIPS = {"idle", "walk", "run", "look_around", "raise_guard", "guard_idle", "rankyaku_kick",
        "hit_recoil", "rokuogan", "snarl", "finger_pistol_l", "finger_pistol_r", "finger_pistol_combo", "punch_barrage", "kick_barrage",
        "pounce_grab_slam", "skid", "hunt_grab_throw", "sidestep",
        // 6.3.0: HexB1tDev's awakened moves (input/neko_v3): the M1 chain, the held finger barrage, the finger pistol, Infinity Drive and
        // the ultimate, Heaven's Demise
        "m1_1_rising_r", "m1_2_cross_l", "m1_3_sweep_r", "m1_4_falling_l", "m1_5_launcher", "x_start", "x_hold", "x_release",
        "c_finger_pistol", "v_infinity_drive", "b_heavens_demise",
        // 6.6.6: the idle's occasional one-shots, the awakened form's wider guard, its gallop's way in and out, its guard lowered
        "scent_air", "ear_flick", "shoulder_roll", "stalk", "ribbon_idle", "run_start", "run_stop", "lower_guard"};
    public static final int IDLE = 0;
    public static final int WALK = 1;
    public static final int RUN = 2;
    public static final int LOOK_AROUND = 3;
    public static final int RAISE_GUARD = 4;
    public static final int GUARD_IDLE = 5;
    public static final int RANKYAKU_KICK = 6;
    public static final int HIT_RECOIL = 7;
    public static final int ROKUOGAN = 8;
    public static final int SNARL = 9;
    public static final int FINGER_L = 10;
    public static final int FINGER_R = 11;
    public static final int FINGER_COMBO = 12;
    public static final int PUNCH_BARRAGE = 13;
    public static final int KICK_BARRAGE = 14;
    /** The clips the move list asks to be new (keyed by tools/lucci_bake.py). */
    public static final int POUNCE_GRAB_SLAM = 15;
    public static final int SKID = 16;
    public static final int HUNT_GRAB_THROW = 17;
    public static final int SIDESTEP = 18;
    /** 6.3.0: the awakened form's own move clips (HexB1tDev's). */
    public static final int M1_1 = 19;
    public static final int M1_5 = 23;
    public static final int X_START = 24;
    public static final int X_HOLD = 25;
    public static final int X_RELEASE = 26;
    public static final int C_FINGER = 27;
    public static final int INFINITY = 28;
    public static final int DEMISE = 29;
    public static final int SCENT_AIR = 30;
    public static final int EAR_FLICK = 31;
    public static final int SHOULDER_ROLL = 32;
    public static final int STALK = 33;
    /** The awakened form's own: a wider, uneven guard, played now and then at rest. */
    public static final int RIBBON_IDLE = 34;
    /** The awakened form's way into its gallop (from the upright stance) and back out of it (from the gallop's cycle boundary). */
    public static final int RUN_START = 35;
    public static final int RUN_STOP = 36;
    public static final int LOWER_GUARD = 37;

    /** The one-shots played now and then over a form's idle: each form's (the awakened form's ends with its wider guard). */
    public static final int[] HYBRID_EXTRAS = {LOOK_AROUND, SCENT_AIR, EAR_FLICK, SHOULDER_ROLL, STALK, SNARL};
    public static final int[] AWAKENED_EXTRAS = {LOOK_AROUND, SCENT_AIR, EAR_FLICK, SHOULDER_ROLL, STALK, SNARL, RIBBON_IDLE};

    /** Whether {@code clip} is one of the idle's one-shots (any move or flinch cuts it short). */
    public static boolean extra(int clip) {
        for (int c : AWAKENED_EXTRAS) {
            if (c == clip) {
                return true;
            }
        }
        return false;
    }

    /** Each clip's length in seconds, the hybrid's and the awakened form's (0: the form has none). */
    static final float[] HYBRID_SECONDS = {3.6F, 1.1F, 0.54F, 2.4F, 0.7F, 2.3F, 1.04F, 0.62F, 1.13F, 1.65F, 0.49F, 0.49F, 0.94F, 1.41F,
        1.54F, 0.75F, 0.6F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.3F, 1.8F, 2.8F, 3.4F, 0.0F,
        0.0F, 0.0F, 0.0F};
    static final float[] AWAKENED_SECONDS = {3.6F, 1.1F, 0.5F, 2.4F, 0.7F, 2.3F, 0.92F, 0.62F, 1.02F, 1.65F, 0.42F, 0.42F, 0.8F, 1.269F,
        1.386F, 0.0F, 0.6F, 0.9F, 0.35F, 0.45F, 0.45F, 0.5F, 0.55F, 0.7F, 0.45F, 0.6F, 0.7F, 4.5F, 3.9F, 9.4F, 3.3F, 1.8F, 2.8F, 3.4F, 5.6F,
        0.35F, 0.4F, 0.4F};

    /** {@code clip}'s length in ticks in the hybrid ({@code awakened} false) or the awakened form. */
    public static int ticks(int clip, boolean awakened) {
        float[] s = awakened ? AWAKENED_SECONDS : HYBRID_SECONDS;
        return clip < 0 || clip >= s.length ? 0 : Math.round(s[clip] * 20.0F);
    }

    /**
     * The barrages' pose beats (seconds from the clip's start, the Animation Guide's): every punch and every kick seen. Their blows are
     * grouped into a few pulses ({@link #pulses}) with a final hit of their own.
     */
    public static final float[] HYBRID_PUNCHES = {0.130F, 0.224F, 0.315F, 0.397F, 0.493F, 0.588F, 0.670F, 0.777F, 0.870F, 0.948F,
        1.027F, 1.151F};
    public static final float[] AWAKENED_PUNCHES = {0.117F, 0.202F, 0.284F, 0.357F, 0.444F, 0.529F, 0.603F, 0.699F, 0.783F, 0.853F,
        0.924F, 1.036F};
    public static final float[] HYBRID_KICKS = {0.197F, 0.403F, 0.596F, 0.795F, 0.975F, 1.224F};
    public static final float[] AWAKENED_KICKS = {0.177F, 0.363F, 0.536F, 0.716F, 0.877F, 1.102F};

    /**
     * The ticks the blows of a barrage land on: the beats but the last grouped by {@code per} into one pulse each (on the group's last
     * beat), the last beat its own final hit. Twelve punches by four: three pulses and the final.
     */
    public static int[] pulses(float[] beats, int per) {
        int body = beats.length - 1;
        int groups = (body + per - 1) / per;
        int[] out = new int[groups + 1];
        for (int g = 0; g < groups; g++) {
            int last = Math.min(body, (g + 1) * per) - 1;
            out[g] = Math.round(beats[last] * 20.0F);
        }
        out[groups] = Math.round(beats[body] * 20.0F);
        return out;
    }

    /**
     * The moments the other clips strike on (ticks from their start: read off their poses, tools/preview/LucciPreview --beats): the
     * finger at full reach, the kicking leg's snap across the body, both fists driven forward in the Six King Gun, the snarl's peak
     * (a warning before a burst), the combo's two fingers, the pounce's paws down, the throw's let go, the slip's end.
     */
    public static int fingerAt(boolean awakened) {
        return awakened ? 4 : 5;
    }

    public static int kickAt(boolean awakened) {
        return awakened ? 8 : 9;
    }

    public static int kingAt(boolean awakened) {
        return awakened ? 9 : 10;
    }

    public static int comboFirst(boolean awakened) {
        return 4;
    }

    public static int comboSecond(boolean awakened) {
        return awakened ? 12 : 13;
    }

    public static final int SNARL_PEAK = 14;
    public static final int SLAM_AT = 6;
    public static final int THROW_AT = 12;
    public static final int SIDESTEP_AT = 5;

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
        /** A clip held looping over the gait while a move holds it (the guard), its ticks and weight. */
        public int hold = -1;
        public float holdTicks;
        public float holdWeight;
        /** The awakened form's gallop transition (run_start or run_stop; -1 none) played whole over the gait, and how far into it. */
        public int transition = -1;
        public float transitionTicks;
        /** Where its user looks against the body: down (the game's pitch) and to the right of its facing (degrees). */
        public float look;
        public float turn;
    }

    /**
     * The gaits' natural speeds (blocks a tick at {@link #SCALE}: the feet's stance speed in the clips) and where each takes over
     * (blocks a tick over the ground).
     */
    static final float WALK_NATURAL = 0.11F;
    static final float RUN_NATURAL = 0.3F;
    static final float WALK_FROM = 0.02F;
    static final float RUN_FROM = 0.2F;

    /**
     * The awakened form's gallop: begun once the body goes this fast (blocks a tick, the run's own threshold) and left once it slows
     * under {@link #GALLOP_OFF}, each way through its own transition, never crossfaded with the upright gaits.
     */
    public static final float GALLOP_ON = RUN_FROM;
    public static final float GALLOP_OFF = RUN_FROM - 0.06F;

    /**
     * The awakened form's gaits for a speed (idle, walk, run) into {@code out}, and how fast the leading one is played: the gallop
     * whole while {@code galloping}, else the upright idle and walk crossfaded (never the run under them).
     */
    public static float awakenedGait(float speed, boolean galloping, float[] out) {
        java.util.Arrays.fill(out, 0.0F);
        if (galloping) {
            out[2] = 1.0F;
            return Math.max(0.75F, Math.min(2.4F, speed / RUN_NATURAL));
        }
        float rate = gait(speed, out);
        out[1] += out[2];
        out[2] = 0.0F;
        return speed < WALK_FROM ? rate : Math.max(0.7F, Math.min(2.0F, speed / WALK_NATURAL));
    }

    /** The gaits' weights for a speed over the ground (idle, walk, run) into {@code out}, and how fast the leading one is played. */
    public static float gait(float speed, float[] out) {
        java.util.Arrays.fill(out, 0.0F);
        if (speed < WALK_FROM) {
            float u = Math.max(0.0F, speed / WALK_FROM);
            out[0] = 1.0F - u * 0.5F;
            out[1] = u * 0.5F;
            return 1.0F;
        }
        if (speed < RUN_FROM - 0.04F) {
            out[1] = 1.0F;
            return Math.max(0.7F, Math.min(2.0F, speed / WALK_NATURAL));
        }
        float u = Math.min(1.0F, (speed - (RUN_FROM - 0.04F)) / 0.08F);
        out[1] = 1.0F - u;
        out[2] = u;
        return u < 0.5F ? Math.max(0.7F, Math.min(2.0F, speed / WALK_NATURAL)) : Math.max(0.75F, Math.min(2.4F, speed / RUN_NATURAL));
    }

    /**
     * How much of a move's clip shows {@code ticks} into it: in over 2 ticks, out over its last 4. The awakened form's clips cut to
     * their first pose at once (its ribbon is posed by each clip: a blend in from another pose could pass a limb through it).
     */
    public static float actionWeight(int clip, float ticks, boolean awakened) {
        int length = ticks(clip, awakened);
        if (clip < 0 || ticks < 0.0F || ticks >= length) {
            return 0.0F;
        }
        float in = awakened ? 1.0F : Math.min(1.0F, (ticks + 1.0F) / 2.0F);
        float out = Math.min(1.0F, (length - ticks) / 4.0F);
        return Math.max(0.0F, Math.min(in, out));
    }

    /**
     * Its pose: the gaits crossfaded at their shared cycle (the idle on its own clock, {@code seconds}), the gallop's transition whole
     * over them, a held clip and a move's clip over that, the neck and head turned toward the look. Solved.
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
        if (mo.transition >= 0) {
            DragonModel.Clip clip = m.clips.get(CLIPS[mo.transition]);
            if (clip != null) {
                pose.clip(clip, Math.min(clip.seconds(), mo.transitionTicks / 20.0F), false, 1.0F);
            }
        }
        if (mo.hold >= 0 && mo.holdWeight > 0.001F) {
            pose.clip(m.clips.get(CLIPS[mo.hold]), mo.holdTicks / 20.0F, true, mo.holdWeight);
        }
        if (mo.action >= 0 && mo.actionWeight > 0.001F) {
            pose.clip(m.clips.get(CLIPS[mo.action]), mo.actionTicks / 20.0F, false, mo.actionWeight);
        }
        float free = 1.0F - 0.75F * Math.max(0.0F, Math.min(1.0F, Math.max(mo.actionWeight, mo.holdWeight)));
        float down = Math.max(-30.0F, Math.min(35.0F, mo.look)) * free;
        float side = Math.max(-55.0F, Math.min(55.0F, mo.turn)) * free;
        // the forms face -z in their models (as Blockbench builds them): a look down (a positive pitch) turns the face down about -x,
        // a look to the right (a positive turn) about -y
        int neck = m.bone("neck");
        int head = m.bone("head");
        pose.bend(neck, -side * 0.4F, 0.0F, 1.0F, 0.0F);
        pose.bend(neck, -down * 0.35F, 1.0F, 0.0F, 0.0F);
        pose.bend(head, -side * 0.45F, 0.0F, 1.0F, 0.0F);
        pose.bend(head, -down * 0.5F, 1.0F, 0.0F, 0.0F);
        pose.solve();
    }

    /** How many points the ribbon's fire burns at, spread evenly over its whole length. */
    public static final int RIBBON_FIRE_POINTS = 48;
    private static final java.util.Map<DragonModel, int[]> SAMPLES = new java.util.IdentityHashMap<>();

    /**
     * The quads the ribbon's fire burns at (part index, quad index, in pairs): {@link #RIBBON_FIRE_POINTS} of them spread evenly over every
     * ribbon part together, so the fire runs the ribbon's whole length rather than gathering on its first pieces.
     */
    public static synchronized int[] ribbonFire(DragonModel m) {
        int[] out = SAMPLES.get(m);
        if (out != null) {
            return out;
        }
        int total = 0;
        for (DragonModel.Part part : m.parts) {
            if (part.name.startsWith("ribbon:")) {
                total += part.quads.length / 4;
            }
        }
        int count = Math.min(RIBBON_FIRE_POINTS, total);
        out = new int[count * 2];
        double step = total / (double) Math.max(1, count);
        int k = 0;
        int seen = 0;
        for (int i = 0; i < m.parts.length && k < count; i++) {
            DragonModel.Part part = m.parts[i];
            if (!part.name.startsWith("ribbon:")) {
                continue;
            }
            int quads = part.quads.length / 4;
            while (k < count && (int) ((k + 0.5) * step) < seen + quads) {
                out[k * 2] = i;
                out[k * 2 + 1] = (int) ((k + 0.5) * step) - seen;
                k++;
            }
            seen += quads;
        }
        out = java.util.Arrays.copyOf(out, k * 2);
        SAMPLES.put(m, out);
        return out;
    }
}
