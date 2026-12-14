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
package com.hexhaki.piece.sandworm;

import com.hexhaki.piece.FormBubble;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;

/**
 * The SandWorm, a Mythical Zoan, on its own model with a labelled clip for every move (input/sandworm). Its form, the same on
 * the server (server/WormServer, WormMoves) and on every client (client/sandworm/WormFx): its phases and their times (the change is the
 * black bubble, FormBubble, both ways), its size, its clips (tools/sandworm_bake.py keeps their names: {@link #CLIPS}) with their
 * lengths and the ticks their moves strike on, and its pose: its slither by how fast it goes (idle, slow and fast, crossfaded, played as
 * fast as it moves), a move's clip over it (the suction and the underground run held for as long as they last), its skull turned
 * toward where its rider looks. A giant, and the heaviest and slowest of the forms.
 */
public final class WormForm {
    /** Its phases (server/WormServer): the human, the bubble forming, the SandWorm, the bubble going back. */
    public static final int HUMAN = 0;
    public static final int FORMING = 1;
    public static final int WORM = 2;
    public static final int UNFORMING = 3;
    public static final int FORM_TICKS = FormBubble.TICKS;
    public static final int UNFORM_TICKS = FormBubble.TICKS;

    /** Blocks a model unit: a giant, its skull about 7 blocks over the ground, the whole worm about 27 long. */
    public static final float SCALE = 1.6F;
    /**
     * The model's point that stands where the player stands (model units): under its neck, so that the skull is a block and a half
     * ahead of the player and the body trails behind.
     */
    public static final float[] ANCHOR = {0.0F, 0.0F, -2.5F};
    /** The bubble round it going back, and the one it bursts out of (blocks). */
    public static final double BUBBLE = 9.5;
    /** Its height as it lies (blocks): the top of the crown of black flame over its skull, about ten blocks up. */
    public static final double HEIGHT = 12.0;
    /** Its length behind the player (blocks: from the anchor to the tail's tip). */
    public static final double TAIL = 24.2;
    /**
     * The aim's eye (the camera's line and the line every aimed move follows): over its crown, {@link #AIM_UP} over its feet and
     * {@link #AIM_AHEAD} ahead along the look's yaw, so the crosshair lies just over its skull and never on it. Third person sits
     * {@link #CAMERA_BACK} blocks back along the look from it, far enough to see the whole body.
     */
    public static final double AIM_UP = HEIGHT + 1.0;
    public static final double AIM_AHEAD = 1.5;
    public static final double CAMERA_BACK = 26.0;

    /** The aim's eye for feet at (x, y, z) looking along {@code yaw} (degrees, the game's) into {@code out}. */
    public static void aimEye(double x, double y, double z, float yaw, double[] out) {
        double a = Math.toRadians(yaw);
        out[0] = x - Math.sin(a) * AIM_AHEAD;
        out[1] = y + AIM_UP;
        out[2] = z + Math.cos(a) * AIM_AHEAD;
    }

    /** Its clips by the names the bake gives them, in the order of their numbers here. */
    public static final String[] CLIPS = {"devour_charge", "devour_loop", "devour_bite", "horror_dive", "horror_travel", "horror_erupt",
        "body_slam", "idle", "mouth_open", "slither", "slither_fast", "bite", "tail_left", "tail_right", "suction", "burrow", "rise"};
    public static final int DEVOUR_CHARGE = 0;
    public static final int DEVOUR_LOOP = 1;
    public static final int DEVOUR_BITE = 2;
    public static final int HORROR_DIVE = 3;
    public static final int HORROR_TRAVEL = 4;
    public static final int HORROR_ERUPT = 5;
    public static final int BODY_SLAM = 6;
    public static final int IDLE = 7;
    public static final int MOUTH_OPEN = 8;
    public static final int SLITHER = 9;
    public static final int SLITHER_FAST = 10;
    public static final int BITE = 11;
    public static final int TAIL_LEFT = 12;
    public static final int TAIL_RIGHT = 13;
    public static final int SUCTION = 14;
    public static final int BURROW = 15;
    public static final int RISE = 16;
    /** Each clip's length (ticks: the clip's seconds x 20; WormTests checks them against the model). */
    public static final int[] TICKS = {50, 30, 26, 44, 24, 50, 113, 70, 44, 60, 30, 32, 38, 38, 58, 34, 36};

    /**
     * The ticks each move's clip strikes on (read off its clips: the jaws' and the tail's tips through their bones): the lunge's jaws
     * shut, Abyssal Devourer's mouth slammed shut, the Sand Dive's head under the ground and its head out of it, Cataclysmic Body
     * Slam's charge (its coil and rise), the body down and the tail's sweep, a tail lash's sweep.
     */
    public static final int BITE_AT = 16;
    public static final int DEVOUR_AT = 5;
    public static final int UNDER_AT = 22;
    public static final int ERUPT_AT = 15;
    public static final int SLAM_CHARGE = 70;
    public static final int SLAM_AT = 77;
    public static final int SWEEP_AT = 89;
    public static final int LASH_AT = 19;

    /** The slithers' own speeds (blocks a tick at {@link #SCALE}) and where each takes over. */
    static final float[] NATURAL = {0.0F, 0.2F, 0.32F};
    static final float SLITHER_FROM = 0.02F;
    static final float FAST_FROM = 0.21F;

    private WormForm() {
    }

    /** Whether the SandWorm is drawn {@code ticks} into {@code phase}. */
    public static boolean shown(int phase, float ticks) {
        return switch (phase) {
            case WORM -> true;
            case FORMING -> FormBubble.creatureShown(true, ticks);
            case UNFORMING -> FormBubble.creatureShown(false, ticks);
            default -> false;
        };
    }

    /** Whether the human is hidden {@code ticks} into {@code phase}. */
    public static boolean humanHidden(int phase, float ticks) {
        return switch (phase) {
            case WORM -> true;
            case FORMING -> FormBubble.humanHidden(true, ticks);
            case UNFORMING -> FormBubble.humanHidden(false, ticks);
            default -> false;
        };
    }

    /** The bubble's radius {@code ticks} into {@code phase}: closing round the human and bursting round the SandWorm, or the other way. */
    public static double bubble(int phase, float ticks) {
        return phase == FORMING ? FormBubble.radius(ticks, FormBubble.HUMAN_RADIUS, BUBBLE)
            : FormBubble.radius(ticks, BUBBLE, FormBubble.HUMAN_RADIUS);
    }

    /**
     * The slithers' weights for a speed over the ground (blocks a tick) into {@code out} (idle, slow, fast: they add to 1), and how
     * fast the dominant one is played (1 its own pace) as the return.
     */
    public static float gait(float speed, float[] out) {
        java.util.Arrays.fill(out, 0.0F);
        float[] edges = {SLITHER_FROM, FAST_FROM};
        int lower = 0;
        while (lower < 2 && speed >= edges[lower]) {
            lower++;
        }
        // a band below each edge blends the two
        float band = lower == 0 ? 0.015F : 0.04F;
        if (lower < 2 && speed > edges[lower] - band) {
            float u = (speed - (edges[lower] - band)) / band;
            out[lower] = 1.0F - u;
            out[lower + 1] = u;
        } else {
            out[lower] = 1.0F;
        }
        int dominant = out[lower] >= 0.5F || lower == 2 ? lower : lower + 1;
        if (dominant == 0) {
            return 1.0F;
        }
        return Math.max(0.7F, Math.min(1.9F, speed / NATURAL[dominant]));
    }

    /** Whether a clip is held for as long as its move lasts (looped) rather than played once. */
    public static boolean held(int clip) {
        return clip == DEVOUR_LOOP || clip == HORROR_TRAVEL;
    }

    /** What a client knows of one SandWorm this frame, to pose it. */
    public static final class Motion {
        /** The slithers' weights ({@link #gait}) and the cycle they share (0 to 1). */
        public final float[] gaits = {1.0F, 0.0F, 0.0F};
        public float cycle;
        /** A clip over the slither (one of {@link #CLIPS}; -1 none), how far into it (ticks) and how much of it shows (0 to 1). */
        public int action = -1;
        public float actionTicks;
        public float actionWeight;
        /** Where the rider looks against the body: down (degrees, the game's pitch) and to the left of its facing (degrees). */
        public float look;
        public float turn;
    }

    /** The clip each slither plays (idle, slow, fast). */
    static final int[] GAITS = {IDLE, SLITHER, SLITHER_FAST};

    /**
     * Its pose: the slithers crossfaded at the shared cycle (the idle on its own clock, {@code seconds}), the move's clip over them, the
     * skull turned to the look. Solved.
     */
    public static void pose(DragonModel m, DragonPose pose, Motion mo, float seconds) {
        pose.rest();
        boolean first = true;
        float sum = 0.0F;
        for (int g = 0; g < 3; g++) {
            float w = mo.gaits[g];
            sum += Math.max(0.0F, w);
            if (w <= 0.001F) {
                continue;
            }
            DragonModel.Clip clip = m.clips.get(CLIPS[GAITS[g]]);
            if (clip == null) {
                continue;
            }
            float at = g == 0 ? seconds : mo.cycle * clip.seconds();
            // the first laid at full weight, each other blended in by its share of what is there so far
            pose.clip(clip, at, true, first ? 1.0F : w / Math.max(1.0E-3F, sum));
            first = false;
        }
        if (mo.action >= 0 && mo.actionWeight > 0.001F) {
            DragonModel.Clip clip = m.clips.get(CLIPS[mo.action]);
            if (clip != null) {
                boolean loop = held(mo.action);
                float at = mo.actionTicks / 20.0F;
                pose.clip(clip, loop ? at % clip.seconds() : at, loop, mo.actionWeight);
            }
        }
        // the look: the skull alone turns to it (the spine is one chain from the head to the tail), less while a move's clip holds it
        float free = 1.0F - 0.75F * Math.max(0.0F, Math.min(1.0F, mo.actionWeight));
        float down = Math.max(-30.0F, Math.min(35.0F, mo.look)) * free;
        float side = Math.max(-40.0F, Math.min(40.0F, mo.turn)) * free;
        int skull = m.bone("Skull");
        if (skull >= 0) {
            pose.bend(skull, side * 0.6F, 0.0F, 1.0F, 0.0F);
            pose.bend(skull, (-down * 0.6F + strike(mo.action, mo.actionTicks) * Math.max(0.0F, Math.min(1.0F, mo.actionWeight))), 1.0F,
                0.0F, 0.0F);
        }
        pose.solve();
    }

    /**
     * The skull's pitch a bite adds over its clip (degrees, up positive), {@code ticks} into it, so the strike reads from behind the
     * SandWorm where its maw cannot be seen: the lunge bite rears the head up while the maw gapes and drives it down onto the bite;
     * Abyssal Devourer's maw slams down as it shuts.
     */
    public static float strike(int clip, float ticks) {
        if (clip == BITE) {
            if (ticks < 6.0F) {
                return 0.0F;
            }
            if (ticks < 13.0F) {
                float u = (ticks - 6.0F) / 7.0F;
                return 22.0F * u * u * (3.0F - 2.0F * u);
            }
            if (ticks < BITE_AT) {
                float u = (ticks - 13.0F) / (BITE_AT - 13.0F);
                return 22.0F - 40.0F * u * u;
            }
            float u = Math.min(1.0F, (ticks - BITE_AT) / 10.0F);
            return -18.0F * (1.0F - u * u * (3.0F - 2.0F * u));
        }
        if (clip == DEVOUR_BITE) {
            if (ticks < DEVOUR_AT) {
                float u = ticks / DEVOUR_AT;
                return -14.0F * u * u;
            }
            float u = Math.min(1.0F, (ticks - DEVOUR_AT) / 12.0F);
            return -14.0F * (1.0F - u * u * (3.0F - 2.0F * u));
        }
        return 0.0F;
    }

    /**
     * Whether a clip carries straight on from the one before it in its move (the suction from the charge, the bite from the suction,
     * the run under the ground from the dive, the eruption from the run): those start where the one before ended, at full weight.
     */
    public static boolean follows(int clip) {
        return clip == DEVOUR_LOOP || clip == DEVOUR_BITE || clip == HORROR_TRAVEL || clip == HORROR_ERUPT;
    }

    /**
     * How much of a move's clip shows {@code ticks} into it: in over 3 ticks (at once for one that carries on from the one before it),
     * out over its last 5 (a held clip never runs out).
     */
    public static float actionWeight(int clip, float ticks) {
        if (clip < 0 || ticks < 0.0F) {
            return 0.0F;
        }
        float in = follows(clip) ? 1.0F : Math.min(1.0F, ticks / 3.0F);
        if (held(clip)) {
            return in;
        }
        if (ticks >= TICKS[clip]) {
            return 0.0F;
        }
        float out = Math.min(1.0F, (TICKS[clip] - ticks) / 5.0F);
        return Math.max(0.0F, Math.min(in, out));
    }
}
