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
 * (awakened.sry, the black flame ribbon of HexB1tDev's Idle_Ribbon project skinned to it); the change into the hybrid swells the body
 * out of the human, the awakening plays HexB1tDev's own transformation (awaken.sry), the way back shrinks the form into the human.
 * Here: the phases and their times, the scale, the clips by name with their lengths and the moments their blows land (read off the
 * clips' pose beats, not their ends: tools/lucci_bake.py and LucciTests check them against the models), and the pose: the gait
 * (idle, walk, run) crossfaded by speed and played as fast as the body goes, a move's clip laid over it, the head turned to the look.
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
     * Blocks a model unit: the hybrid (5.6 units, its ears' tips) stands about 3.1 blocks, the awakened form (6.66 to the crown of its
     * flames) about 3.7: a head and a half over a person.
     */
    public static final float SCALE = 0.55F;
    /** The form's height to its shoulders (blocks): where the chest is for the moves. */
    public static final double CHEST = 2.1;

    /**
     * How big the form is drawn {@code ticks} into {@code phase} (of {@link #SCALE}): swelling out of the human's size, eased, over the
     * change, and shrinking back to it on the way back.
     */
    public static float grow(int phase, float ticks) {
        float human = 0.32F;
        return switch (phase) {
            case SHIFT -> human + (1.0F - human) * ease(ticks / SHIFT_TICKS);
            case REVERT_HYBRID, REVERT_AWAKENED -> 1.0F - (1.0F - human) * ease(ticks / REVERT_TICKS);
            case HUMAN -> 0.0F;
            default -> 1.0F;
        };
    }

    /** Whether the human is hidden {@code ticks} into {@code phase} (the form drawn instead). */
    public static boolean humanHidden(int phase, float ticks) {
        return switch (phase) {
            case SHIFT -> ticks >= 2.0F;
            case REVERT_HYBRID, REVERT_AWAKENED -> ticks < REVERT_TICKS - 2.0F;
            case HUMAN -> false;
            default -> true;
        };
    }

    static float ease(float u) {
        float t = Math.max(0.0F, Math.min(1.0F, u));
        return t * t * (3.0F - 2.0F * t);
    }

    // ------------------------------------------------------------------------------------------------------ the clips

    /** The clips by the names the bake gives them, in the order of their numbers here. */
    public static final String[] CLIPS = {"idle", "walk", "run", "look_around", "raise_guard", "guard_idle", "rankyaku_kick",
        "hit_recoil", "rokuogan", "snarl", "finger_pistol_l", "finger_pistol_r", "finger_pistol_combo", "punch_barrage", "kick_barrage",
        "pounce_grab_slam", "skid", "hunt_grab_throw", "sidestep"};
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

    /** Each clip's length in seconds, the hybrid's and the awakened form's (0: the form has none). */
    static final float[] HYBRID_SECONDS = {3.6F, 1.1F, 0.54F, 2.4F, 0.7F, 2.3F, 1.04F, 0.62F, 1.13F, 1.65F, 0.49F, 0.49F, 0.94F, 1.41F,
        1.54F, 0.75F, 0.6F, 0.0F, 0.0F};
    static final float[] AWAKENED_SECONDS = {3.6F, 1.1F, 0.5F, 2.4F, 0.7F, 2.3F, 0.92F, 0.62F, 1.02F, 1.65F, 0.42F, 0.42F, 0.8F, 1.269F,
        1.386F, 0.0F, 0.6F, 0.9F, 0.35F};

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
     * (the warning before Black Mane Breaker), the combo's two fingers, the pounce's paws down, the throw's let go, the slip's end.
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
        /** Where its user looks against the body: down (the game's pitch) and to the left of its facing (degrees). */
        public float look;
        public float turn;
        /** How much of the idle ribbon is out (0 to 1). */
        public float ribbon;
    }

    /**
     * The gaits' natural speeds (blocks a tick at {@link #SCALE}: the feet's stance speed in the clips) and where each takes over
     * (blocks a tick over the ground).
     */
    static final float WALK_NATURAL = 0.11F;
    static final float RUN_NATURAL = 0.3F;
    static final float WALK_FROM = 0.02F;
    static final float RUN_FROM = 0.2F;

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
            return Math.max(0.7F, Math.min(1.6F, speed / WALK_NATURAL));
        }
        float u = Math.min(1.0F, (speed - (RUN_FROM - 0.04F)) / 0.08F);
        out[1] = 1.0F - u;
        out[2] = u;
        return u < 0.5F ? Math.max(0.7F, Math.min(1.6F, speed / WALK_NATURAL)) : Math.max(0.75F, Math.min(1.5F, speed / RUN_NATURAL));
    }

    /** How much of a move's clip shows {@code ticks} into it: in over 2 ticks, out over its last 4. */
    public static float actionWeight(int clip, float ticks, boolean awakened) {
        int length = ticks(clip, awakened);
        if (clip < 0 || ticks < 0.0F || ticks >= length) {
            return 0.0F;
        }
        float in = Math.min(1.0F, (ticks + 1.0F) / 2.0F);
        float out = Math.min(1.0F, (length - ticks) / 4.0F);
        return Math.max(0.0F, Math.min(in, out));
    }

    /** The idle ribbon's armature (the bone its whole is grown from) and the bones of the head's look. */
    public static final String ARMATURE = "armature";

    /**
     * Its pose: the gaits crossfaded at their shared cycle (the idle on its own clock, {@code seconds}), a held clip and a move's clip
     * over them, the neck and head turned toward the look, the idle ribbon grown out of its armature by {@link Motion#ribbon}. Solved.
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
            pose.clip(m.clips.get(CLIPS[mo.hold]), mo.holdTicks / 20.0F, true, mo.holdWeight);
        }
        if (mo.action >= 0 && mo.actionWeight > 0.001F) {
            pose.clip(m.clips.get(CLIPS[mo.action]), mo.actionTicks / 20.0F, false, mo.actionWeight);
        }
        float free = 1.0F - 0.75F * Math.max(0.0F, Math.min(1.0F, Math.max(mo.actionWeight, mo.holdWeight)));
        float down = Math.max(-30.0F, Math.min(35.0F, mo.look)) * free;
        float side = Math.max(-55.0F, Math.min(55.0F, mo.turn)) * free;
        int neck = m.bone("neck");
        int head = m.bone("head");
        pose.bend(neck, side * 0.4F, 0.0F, 1.0F, 0.0F);
        pose.bend(neck, down * 0.35F, 1.0F, 0.0F, 0.0F);
        pose.bend(head, side * 0.45F, 0.0F, 1.0F, 0.0F);
        pose.bend(head, down * 0.5F, 1.0F, 0.0F, 0.0F);
        int armature = m.bone(ARMATURE);
        if (armature >= 0) {
            float r = Math.max(0.0F, Math.min(1.0F, mo.ribbon));
            float s = r < 0.001F ? 0.0F : ease(r);
            pose.s[armature * 3] = s;
            pose.s[armature * 3 + 1] = s;
            pose.s[armature * 3 + 2] = s;
        }
        pose.solve();
    }

    // ------------------------------------------------------------------------------------------------------ the head's black flame

    /** The ribbon round the awakened head: its plane this far up the head from the head's joint (model units), its least radius, its
     * clearance from anything of the body, and how thick a slice of the body is measured round its plane. */
    public static final float HALO_LIFT = 0.45F;
    public static final float HALO_LEAST = 0.75F;
    public static final float HALO_CLEAR = 0.15F;
    public static final float HALO_BAND = 0.22F;

    /**
     * The radius (model units) the head's ribbon needs to touch nothing of the body: the farthest of the skinned vertices ({@code pos},
     * model space, the parts' own order) within {@link #HALO_BAND} of the ring's plane through {@code centre} square to {@code up}
     * (unit), plus {@link #HALO_CLEAR}, never under {@link #HALO_LEAST}. The idle ribbon's parts ("ribbon:") are not body.
     */
    public static float haloRadius(DragonModel m, float[][] pos, float[] centre, float[] up) {
        float best = 0.0F;
        for (int i = 0; i < m.parts.length; i++) {
            if (pos[i] == null || m.parts[i].name.startsWith("ribbon:")) {
                continue;
            }
            float[] p = pos[i];
            for (int v = 0; v + 2 < p.length; v += 3) {
                float dx = p[v] - centre[0];
                float dy = p[v + 1] - centre[1];
                float dz = p[v + 2] - centre[2];
                float h = dx * up[0] + dy * up[1] + dz * up[2];
                if (h > HALO_BAND || h < -HALO_BAND) {
                    continue;
                }
                float rx = dx - up[0] * h;
                float ry = dy - up[1] * h;
                float rz = dz - up[2] * h;
                best = Math.max(best, rx * rx + ry * ry + rz * rz);
            }
        }
        return Math.max(HALO_LEAST, (float) Math.sqrt(best) + HALO_CLEAR);
    }

    /**
     * The ribbon's presence for the radius it needs: whole up to {@link #HALO_MOST}, gone by {@link #HALO_GONE}. When the body itself
     * fills the ribbon's plane (on all fours the back lies level with the head) it fades away rather than becoming a hoop round the body,
     * so it never touches it either way.
     */
    public static final float HALO_MOST = 1.6F;
    public static final float HALO_GONE = 2.0F;

    public static float haloAlpha(float radius) {
        return Math.max(0.0F, Math.min(1.0F, (HALO_GONE - radius) / (HALO_GONE - HALO_MOST)));
    }

    /** The ribbon's centre and up (model space) from the pose: up the head's own axis from its joint. */
    public static void haloPlace(DragonModel m, DragonPose pose, float[] centre, float[] up) {
        int h = m.bone("head");
        if (h < 0) {
            centre[0] = 0.0F;
            centre[1] = 5.8F;
            centre[2] = 0.0F;
            up[0] = 0.0F;
            up[1] = 1.0F;
            up[2] = 0.0F;
            return;
        }
        float[] g = pose.global;
        float ux = g[h * 12 + 1];
        float uy = g[h * 12 + 5];
        float uz = g[h * 12 + 9];
        float l = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (l < 1.0E-6F) {
            ux = 0.0F;
            uy = 1.0F;
            uz = 0.0F;
            l = 1.0F;
        }
        up[0] = ux / l;
        up[1] = uy / l;
        up[2] = uz / l;
        centre[0] = g[h * 12 + 3] + up[0] * HALO_LIFT;
        centre[1] = g[h * 12 + 7] + up[1] * HALO_LIFT;
        centre[2] = g[h * 12 + 11] + up[2] * HALO_LIFT;
    }

    /**
     * The idle ribbon's presence a tick on: it comes out once the form has stood idle {@link #RIBBON_AFTER} ticks (6 seconds: within
     * the five to ten the move list gives), unrolling over {@link #RIBBON_GROW}, and goes over {@link #RIBBON_FADE} once it moves or
     * fights again.
     */
    public static final int RIBBON_AFTER = 120;
    public static final float RIBBON_GROW = 40.0F;
    public static final float RIBBON_FADE = 8.0F;

    public static float ribbon(float presence, int idleTicks) {
        return idleTicks >= RIBBON_AFTER ? Math.min(1.0F, presence + 1.0F / RIBBON_GROW) : Math.max(0.0F, presence - 1.0F / RIBBON_FADE);
    }
}
