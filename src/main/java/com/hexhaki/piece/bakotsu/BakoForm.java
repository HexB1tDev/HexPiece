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
package com.hexhaki.piece.bakotsu;

import com.hexhaki.piece.FormBubble;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;

/**
 * 5.8.8: the Bakotsu, a Mythical Zoan, on its own model with a labelled clip for every move (input/bakotsu). Its form, the same on
 * the server (server/BakoServer, BakoMoves) and on every client (client/bakotsu/BakoFx): its phases and their times (the change is the
 * black bubble, FormBubble, both ways), its size, its clips (tools/bakotsu_bake.py keeps their names: {@link #CLIPS}) with their lengths
 * and the ticks their moves strike on, and its pose: its gait by how fast it goes (its idle, walk, gallop and sprint, crossfaded, played
 * as fast as it moves), a move's clip over it, its skull turned toward where its rider looks.
 */
public final class BakoForm {
    /** Its phases (server/BakoServer): the human, the bubble forming, the Bakotsu, the bubble going back. */
    public static final int HUMAN = 0;
    public static final int FORMING = 1;
    public static final int BAKO = 2;
    public static final int UNFORMING = 3;
    public static final int FORM_TICKS = FormBubble.TICKS;
    public static final int UNFORM_TICKS = FormBubble.TICKS;

    /**
     * Blocks a model unit (5.9.0): the creature (8.4 units to its skull's crest, 11 nose to tail) about 10.5 blocks tall and 13.75
     * long, a giant of the underworld towering over everything on the field.
     */
    public static final float SCALE = 1.25F;
    /** The bubble round it going back, and the one it bursts out of (blocks). */
    public static final double BUBBLE = 7.5;
    /** Its height for the effects sized by a body (blocks). */
    public static final double HEIGHT = 10.5;

    /**
     * The aim's eye (5.9.0): {@link #AIM_UP} blocks over the feet (a little over the skull's crest) and {@link #AIM_AHEAD} ahead of them
     * along the look, flat. The camera sits on the look's line through this point (client/bakotsu/BakoFx.camera: on it in first person,
     * {@link #CAMERA_BACK} blocks back along it in third), and every aimed move is aimed along the same line (server/BakoMoves.aimed),
     * so the crosshair is always on what a move strikes, never on a point parallel to it, and the skull never covers it.
     */
    public static final double AIM_UP = HEIGHT + 1.4;
    public static final double AIM_AHEAD = 3.6 * SCALE;
    public static final double CAMERA_BACK = 22.0;

    /** The aim's eye for feet at ({@code x}, {@code y}, {@code z}) and a look turned {@code yaw} (the game's degrees) into {@code out}. */
    public static void aimEye(double x, double y, double z, float yaw, double[] out) {
        double a = Math.toRadians(yaw);
        out[0] = x - Math.sin(a) * AIM_AHEAD;
        out[1] = y + AIM_UP;
        out[2] = z + Math.cos(a) * AIM_AHEAD;
    }

    /** Its clips by the names the bake gives them, in the order of their numbers here. */
    public static final String[] CLIPS = {"idle", "walk", "gallop", "sprint", "transform", "revert", "teleport_out", "teleport_in",
        "absolute_zero", "deaths_gallop", "hells_stomp", "frozen_underworld", "bite", "hoof_slam", "roar", "jump", "land", "turn",
        "tail_swish", "rest_hoof", "stretch", "rear_up", "kick_front", "kick_rear", "skull_beam"};
    public static final int IDLE = 0;
    public static final int WALK = 1;
    public static final int GALLOP = 2;
    public static final int SPRINT = 3;
    public static final int TRANSFORM = 4;
    public static final int REVERT = 5;
    public static final int TELEPORT_OUT = 6;
    public static final int TELEPORT_IN = 7;
    public static final int ABSOLUTE_ZERO = 8;
    public static final int DEATHS_GALLOP = 9;
    public static final int HELLS_STOMP = 10;
    public static final int FROZEN_UNDERWORLD = 11;
    public static final int BITE = 12;
    public static final int HOOF_SLAM = 13;
    public static final int ROAR = 14;
    public static final int JUMP = 15;
    public static final int LAND = 16;
    public static final int TURN = 17;
    public static final int TAIL_SWISH = 18;
    public static final int REST_HOOF = 19;
    public static final int STRETCH = 20;
    public static final int REAR_UP = 21;
    public static final int KICK_FRONT = 22;
    public static final int KICK_REAR = 23;
    public static final int SKULL_BEAM = 24;
    /** Each clip's length (ticks: the clip's seconds x 20; BakoTests checks them against the model). */
    public static final int[] TICKS = {80, 27, 17, 14, 34, 24, 22, 26, 74, 68, 56, 92, 23, 36, 45, 24, 17, 37, 44, 88, 72, 47, 28, 27, 49};

    /**
     * The ticks each move's clip strikes on (read off its clips: tools/bakotsu_bake.py --times): the bite's jaws shut, both front
     * hooves down on the slam, Absolute Zero's jaws open and the stream (till they close), Death's Gallop's run off and its end, Hell's
     * Stomp's hooves down, Frozen Underworld's head thrown up and its roar.
     */
    public static final int BITE_AT = 11;
    public static final int SLAM_AT = 24;
    public static final int ZERO_FROM = 18;
    public static final int ZERO_TICKS = 30;
    public static final int GALLOP_FROM = 22;
    public static final int GALLOP_TICKS = 30;
    public static final int STOMP_AT = 40;
    public static final int UNDERWORLD_AT = 57;

    /**
     * The gaits' own speeds (blocks a tick: their hooves' stance speed in its clips, 0.097, 0.323 and 0.468 model units a tick, at
     * {@link #SCALE}) and where each takes over (its +130% speed: about 0.5 a tick walking, 0.65 sprinting).
     */
    static final float[] NATURAL = {0.0F, 0.097F * SCALE, 0.323F * SCALE, 0.468F * SCALE};
    static final float WALK_FROM = 0.03F;
    static final float GALLOP_FROM_SPEED = 0.3F;
    static final float SPRINT_FROM = 0.58F;

    private BakoForm() {
    }

    /** Whether the Bakotsu is drawn {@code ticks} into {@code phase}. */
    public static boolean shown(int phase, float ticks) {
        return switch (phase) {
            case BAKO -> true;
            case FORMING -> FormBubble.creatureShown(true, ticks);
            case UNFORMING -> FormBubble.creatureShown(false, ticks);
            default -> false;
        };
    }

    /** Whether the human is hidden {@code ticks} into {@code phase}. */
    public static boolean humanHidden(int phase, float ticks) {
        return switch (phase) {
            case BAKO -> true;
            case FORMING -> FormBubble.humanHidden(true, ticks);
            case UNFORMING -> FormBubble.humanHidden(false, ticks);
            default -> false;
        };
    }

    /** The bubble's radius {@code ticks} into {@code phase}: closing round the human and bursting round the Bakotsu, or the other way. */
    public static double bubble(int phase, float ticks) {
        return phase == FORMING ? FormBubble.radius(ticks, FormBubble.HUMAN_RADIUS, BUBBLE)
            : FormBubble.radius(ticks, BUBBLE, FormBubble.HUMAN_RADIUS);
    }

    /**
     * The gaits' weights for a speed over the ground (blocks a tick) into {@code out} (idle, walk, gallop, sprint: they add to 1), and
     * how fast the dominant one is played (1 its own pace) as the return.
     */
    public static float gait(float speed, float[] out) {
        java.util.Arrays.fill(out, 0.0F);
        float[] edges = {WALK_FROM, GALLOP_FROM_SPEED, SPRINT_FROM};
        int lower = 0;
        while (lower < 3 && speed >= edges[lower]) {
            lower++;
        }
        // a band either side of each edge blends the two gaits
        float band = lower == 0 ? 0.02F : lower == 1 ? 0.08F : 0.1F;
        if (lower < 3 && speed > edges[lower] - band) {
            float u = (speed - (edges[lower] - band)) / band;
            out[lower] = 1.0F - u;
            out[lower + 1] = u;
        } else {
            out[lower] = 1.0F;
        }
        int dominant = out[lower] >= 0.5F || lower == 3 ? lower : lower + 1;
        if (dominant == IDLE) {
            return 1.0F;
        }
        return Math.max(0.7F, Math.min(1.9F, speed / NATURAL[dominant]));
    }

    /** What a client knows of one Bakotsu this frame, to pose it. */
    public static final class Motion {
        /** The gaits' weights ({@link #gait}) and the cycle they all share (0 to 1). */
        public final float[] gaits = {1.0F, 0.0F, 0.0F, 0.0F};
        public float cycle;
        /** A clip over the gait (one of {@link #CLIPS}; -1 none), how far into it (ticks) and how much of it shows (0 to 1). */
        public int action = -1;
        public float actionTicks;
        public float actionWeight;
        /** Where the rider looks against the body: down (degrees, the game's pitch) and to the left of its facing (degrees). */
        public float look;
        public float turn;
    }

    /** The clip a gait plays (idle, walk, gallop, sprint). */
    static final int[] GAITS = {IDLE, WALK, GALLOP, SPRINT};

    /**
     * Its pose: the gaits crossfaded at the shared cycle (the idle on its own clock, {@code seconds}), the move's clip over them, the
     * skull and the upper neck turned to the look. Solved.
     */
    public static void pose(DragonModel m, DragonPose pose, Motion mo, float seconds) {
        pose.rest();
        boolean first = true;
        for (int g = 0; g < 4; g++) {
            float w = mo.gaits[g];
            if (w <= 0.001F) {
                continue;
            }
            DragonModel.Clip clip = m.clips.get(CLIPS[GAITS[g]]);
            if (clip == null) {
                continue;
            }
            float at = g == 0 ? seconds : mo.cycle * clip.seconds();
            // the first laid at full weight, each other blended in by its share of what is there so far
            pose.clip(clip, at, true, first ? 1.0F : w / Math.max(1.0E-3F, sum(mo.gaits, g)));
            first = false;
        }
        if (mo.action >= 0 && mo.actionWeight > 0.001F) {
            DragonModel.Clip clip = m.clips.get(CLIPS[mo.action]);
            if (clip != null) {
                pose.clip(clip, mo.actionTicks / 20.0F, false, mo.actionWeight);
            }
        }
        // the look: the upper neck and the skull share it, less while a move's clip holds the head
        float free = 1.0F - 0.7F * Math.max(0.0F, Math.min(1.0F, mo.actionWeight));
        float down = Math.max(-35.0F, Math.min(40.0F, mo.look)) * free;
        float side = Math.max(-50.0F, Math.min(50.0F, mo.turn)) * free;
        int neck = m.bone("Neck_06");
        int skull = m.bone("Skull");
        pose.bend(neck, side * 0.45F, 0.0F, 1.0F, 0.0F);
        pose.bend(neck, -down * 0.4F, 1.0F, 0.0F, 0.0F);
        pose.bend(skull, side * 0.35F, 0.0F, 1.0F, 0.0F);
        pose.bend(skull, -down * 0.5F, 1.0F, 0.0F, 0.0F);
        pose.solve();
    }

    static float sum(float[] w, int upTo) {
        float s = 0.0F;
        for (int i = 0; i <= upTo; i++) {
            s += w[i];
        }
        return s;
    }

    /** How much of a move's clip shows {@code ticks} into it: in over 3 ticks, out over its last 5. */
    public static float actionWeight(int clip, float ticks) {
        if (clip < 0 || ticks < 0.0F || ticks >= TICKS[clip]) {
            return 0.0F;
        }
        float in = Math.min(1.0F, ticks / 3.0F);
        float out = Math.min(1.0F, (TICKS[clip] - ticks) / 5.0F);
        return Math.max(0.0F, Math.min(in, out));
    }
}
