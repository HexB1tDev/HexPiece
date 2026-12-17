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
package com.hexhaki.piece.wild;

/**
 * 6.1.9: the wildlife's numbers. Spawns are kept thin so a server never fills with them: the game's own mob caps first (creature 10,
 * water creature 5 a player's area), then these on every natural spawn ({@link #crowded}): at most {@link #SAME_NEAR} of a species
 * and {@link #ALL_NEAR} wild animals within {@link #CROWD_RADIUS} blocks; and they leave when no player is near (they are not kept as
 * the game's own farm animals are), so the world never fills as it is explored. Pure.
 */
public final class WildRules {
    private WildRules() {
    }

    /** Running is this many times walking. */
    public static final double RUN = 2.1;
    /** Natural spawns: the radius looked at, the most of one species and of all wild animals in it. */
    public static final double CROWD_RADIUS = 96.0;
    public static final int SAME_NEAR = 2;
    public static final int ALL_NEAR = 6;
    /** A hunter sees prey this far; a defensive one warns a player this near (and fights them once they come within half of it). */
    public static final double HUNT_RANGE = 18.0;
    public static final double WARN_RANGE = 7.0;
    /** A hunt is given up past this far; a fight forgotten after this long without a blow (ticks). */
    public static final double GIVE_UP = 32.0;
    public static final int FORGET = 400;
    /** How long a hurt passive one runs (ticks), and how far it looks for somewhere away. */
    public static final int FLEE_TICKS = 140;
    public static final double FLEE_FAR = 14.0;
    /** Wandering: how far, how often (ticks, the least and the spread), and how often it rests doing what it does at rest. */
    public static final double ROAM_FAR = 14.0;
    public static final int ROAM_EVERY = 120;
    public static final int ROAM_SPREAD = 200;
    public static final double REST_CHANCE = 0.35;
    /** Of those pauses, the share given to its species' display (the rest to its resting clip). */
    public static final double DISPLAY_SHARE = 0.4;
    /** After a strike's clip, the least before the next (ticks); a warning at most this often. */
    public static final int STRIKE_GAP = 16;
    public static final int WARN_EVERY = 160;
    /** Its voice: at most this often, and the spread past it (ticks). */
    public static final int VOICE_EVERY = 240;
    public static final int VOICE_SPREAD = 360;

    /** How near a body must be for its blow to land: its own half width and this. */
    public static double reach(WildKind kind) {
        return kind.width * 0.5 + 1.8;
    }

    /** Whether a spawn here would crowd: {@code same} of its species and {@code all} wild animals already within {@link #CROWD_RADIUS}. */
    public static boolean crowded(int same, int all) {
        return same >= SAME_NEAR || all >= ALL_NEAR;
    }

    /**
     * The rarest giants (a spawn weight of {@link #GIANT_WEIGHT} or less: the giant fish, the mammoth, the cave bear, the island tortoise,
     * the crown crocodile): only this share of the spawns the biome would give them come, so the largest are a little rarer still.
     */
    public static final int GIANT_WEIGHT = 2;
    public static final double GIANT_SPAWN = 0.65;

    /** Whether a natural spawn of {@code kind} comes, given a roll in [0, 1). */
    public static boolean comes(WildKind kind, double roll) {
        return kind.weight > GIANT_WEIGHT || roll < GIANT_SPAWN;
    }

    /** A giant (its body {@link #GIANT_WIDTH} wide and more) spawns only where none of its species is near. */
    public static final float GIANT_WIDTH = 2.4F;

    public static boolean crowded(WildKind kind, int same, int all) {
        return kind.width >= GIANT_WIDTH ? same >= 1 || all >= ALL_NEAR : crowded(same, all);
    }

    /** {@code degrees} brought within -180 to 180. */
    public static double wrap(double degrees) {
        double d = degrees % 360.0;
        if (d >= 180.0) {
            d -= 360.0;
        }
        if (d < -180.0) {
            d += 360.0;
        }
        return d;
    }

    /** The clip's ticks: {@code seconds} rounded up. */
    public static int ticks(double seconds) {
        return (int) Math.ceil(seconds * 20.0);
    }
}
