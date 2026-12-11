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
package com.hexhaki.piece.beast;

import java.util.ArrayList;
import java.util.List;

/**
 * 5.4.6: the giant sea beasts' shared rules (the Lord of the Coast's, kept from 4.2.4 to 4.9.2 and made new for the owner's new models:
 * npc/SeaBeast). Pure, tested (BeastTests).
 */
public final class BeastRules {
    /** Whom it goes after: within this far (blocks), in the water or within NEAR_WATER blocks of it ("they only attack in water or
     * people close to it"). */
    public static final double FOLLOW = 80.0;
    public static final int NEAR_WATER = 3;
    /** Ticks between its strikes. */
    public static final int REST = 24;
    /** Spooked, it flees this long (ticks) before it is gone, sooner when no player is within GONE blocks. */
    public static final int FLEE_TICKS = 300;
    /** 5.4.8: how long it hunts prey that stays aboard a ship before it gives up (ticks), and how long it then leaves ships be. */
    public static final int CAMP_TICKS = 240;
    public static final int ALOOF_TICKS = 2400;
    public static final double GONE = 64.0;
    /** Every other mob within this share of its length (AVOID_MOST blocks at most) swims away from it ("all mobs openly avoid it"). */
    public static final double AVOID = 1.6;
    public static final double AVOID_MOST = 64.0;
    public static final double AVOID_PUSH = 0.05;
    /** No player within LONELY blocks for LONELY_TICKS: it leaves. Ashore (on the ground, out of the water) STRANDED ticks: it leaves. */
    public static final double LONELY = 192.0;
    public static final int LONELY_TICKS = 1200;
    public static final int STRANDED = 80;
    /** The sea's people run from it within SCARES blocks of its head near the surface, SCARES_CLOSE at any depth (4.2.8). */
    public static final double SCARES = 48.0;
    public static final double SCARES_CLOSE = 24.0;
    /**
     * It rises to show itself (surface, surface_idle, its roar, dive) when it first finds its prey, at most once in DISPLAY_EVERY ticks,
     * DISPLAY_CHANCE of the times, its prey DISPLAY_NEAR to DISPLAY_FAR blocks off (far enough to watch it come up, near enough to see).
     */
    public static final int DISPLAY_EVERY = 1200;
    public static final double DISPLAY_CHANCE = 0.6;
    public static final double DISPLAY_NEAR = 14.0;
    public static final double DISPLAY_FAR = 56.0;
    /** How long it lies at the surface without a roar of its own (seconds) before it dives. */
    public static final double LIE = 2.4;
    /** Its tightest turn: a circle of this share of its length about (it bends round, never folds on itself). */
    public static final double TURN_RADIUS = 0.3;
    /** The jaws' reach at contact (a share of its length), and how far ahead it lunges from (a share of its length). */
    public static final double BITE_REACH = 0.07;
    public static final double LUNGE_REACH = 0.4;
    /** A breach: at prey this high or more over the water (blocks) within BREACH_REACH of its length, it rears out at them. */
    public static final double BREACH_ABOVE = 1.5;
    public static final double BREACH_REACH = 0.45;
    /** How hard its horn ram throws (blocks a tick, along its heading) and its head toss throws up. */
    public static final double RAM_THROW = 2.2;
    public static final double TOSS_THROW = 1.3;
    /** Its pace as its clips blend it: 0 still, 1 swimming, 2 chasing. */
    public static final int STILL = 0;
    public static final int SWIM = 1;
    public static final int CHASE = 2;
    /** The sound names, every kind's: piece.&lt;kind's prefix&gt;.&lt;one of these&gt;. */
    public static final String[] CRIES = {"ambient", "hurt", "death", "roar", "snap", "bite", "splash", "spooked"};

    private BeastRules() {
    }

    /** Every sea beast sound (tools/vanilla_sounds.py BEASTS; PieceSounds registers them). */
    public static List<String> sounds() {
        List<String> out = new ArrayList<>();
        for (BeastKind kind : BeastKind.values()) {
            for (String cry : CRIES) {
                out.add("piece." + kind.sounds() + "." + cry);
            }
        }
        return out;
    }

    public static String sound(BeastKind kind, String cry) {
        return "piece." + kind.sounds() + "." + cry;
    }

    /** The most it turns in a tick (degrees) swimming {@code speed} blocks a tick: never tighter than TURN_RADIUS of its length. */
    public static float turn(double speed, double length) {
        double radius = Math.max(4.0, TURN_RADIUS * length);
        double degrees = Math.toDegrees(Math.max(0.1, speed) / radius);
        return (float) Math.max(1.0, Math.min(12.0, degrees));
    }

    /** Its turning now as its clips lean it (-1 hard left .. 1 hard right) for a turn of {@code degrees} this tick. */
    public static double lean(double degrees, double length) {
        double most = turn(1.0, length);
        return Math.max(-1.0, Math.min(1.0, degrees / most));
    }

    /**
     * 5.5.1 (the owner: "They should attack ships"): what a strike does to a ship's hull at its jaws: its bite's (or its ram's, toss's)
     * damage times HULL_SHARE (a sloop's hull takes about ten bites, a flagship's several times that).
     */
    public static float hullBite(BeastKind kind, boolean special) {
        return (special ? kind.specialHit : kind.bite) * HULL_SHARE;
    }

    public static final float HULL_SHARE = 1.0F;

    public static double biteReach(BeastKind kind) {
        return BITE_REACH * kind.length;
    }

    public static double lungeReach(BeastKind kind) {
        return LUNGE_REACH * kind.length;
    }

    /** How far every other mob keeps from it. */
    public static double avoid(BeastKind kind) {
        return Math.min(AVOID_MOST, AVOID * kind.length);
    }

    /**
     * Which strike it makes now at prey {@code distance} blocks from its head, {@code ahead} within 50 degrees of its heading, {@code
     * over} out of the water above it ({@code above} blocks over the surface), its jaws {@code jaws} blocks from them as a bite would
     * close; {@code roll} 0..1: BeastPose.ACTIONS' number, or -1 (none: on it swims).
     */
    public static int strike(BeastKind kind, double distance, boolean ahead, boolean over, double above, double jaws, double roll) {
        if (jaws < biteReach(kind) * 1.6) {
            return 0; // bite
        }
        if (over && above >= BREACH_ABOVE && distance < BREACH_REACH * kind.length) {
            return 2; // breach: it rears out at them
        }
        if (ahead && distance < lungeReach(kind)) {
            if (kind.specialStrikes() && roll < 0.45) {
                return kind.ram ? 4 : 5; // the Sea Cow's horn ram, the Sea Zebra's head toss
            }
            return 1; // lunge
        }
        return -1;
    }

    /** When its strike {@code action} lands (seconds into its clip): the pack's contacts; the breach's at its height (half its clip). */
    public static double contact(BeastKind kind, int action, double length) {
        return switch (action) {
            case 0 -> kind.biteAt;
            case 1 -> kind.lungeAt;
            case 4, 5 -> kind.specialAt;
            case 2 -> length * 0.5;
            default -> -1.0;
        };
    }

    /** Whether it should rise to show itself now: its prey just found, far enough to watch, its last show long enough ago. */
    public static boolean display(long now, long lastShown, double distance, double roll) {
        return now - lastShown >= DISPLAY_EVERY && distance >= DISPLAY_NEAR && distance <= DISPLAY_FAR && roll < DISPLAY_CHANCE;
    }

    /** The surfacing's lift (0 at its start, 1 at its end): slow out of the deep, the most of it through its middle, eased in at the top. */
    public static double rise(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return t * t * (3.0 - 2.0 * t);
    }

    /** The breach's lift (blocks over where it began) {@code t} of the way through it: up to {@code height} at its middle and back down. */
    public static double breach(double t, double height) {
        t = Math.max(0.0, Math.min(1.0, t));
        return height * Math.sin(Math.PI * t);
    }
}
