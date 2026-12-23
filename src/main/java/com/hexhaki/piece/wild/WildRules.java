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
 * 6.1.9: the wildlife's numbers. Spawns are kept thin so a server never fills with them. The sea's come by the game's own spawns: its mob
 * cap first (water creature 5 a player's area), then at most {@link #SAME_NEAR} of a species and {@link #ALL_NEAR} of them all within
 * {@link #CROWD_RADIUS} blocks ({@link #crowded}). The land's come one at a time, now and then, by server/WildServer alone: inland on dry
 * ground ({@link #inland}), at most {@link #LAND_NEAR} within the same reach and never two of a species. All leave when no player is near
 * (they are not kept as the game's own farm animals are), so the world never fills as it is explored. Pure.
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
    public static final int LAND_NEAR = 2;
    /**
     * The land's animals: how often one may come about a player (ticks), the chance then (one in two and a half minutes or so while the
     * country about them has room), how far off (blocks), and how far off at the least where the player is looking.
     */
    public static final int LAND_EVERY = 1200;
    public static final double LAND_CHANCE = 0.4;
    public static final double LAND_CLOSE = 40.0;
    public static final double LAND_FAR = 76.0;
    public static final double LAND_SEEN = 64.0;
    /** None comes this near to people (blocks): a beast out of the wild does not turn up in a street. */
    public static final double PEOPLE_CLEAR = 48.0;
    /** One is gone once every player is this far off (blocks), or half as far when it has been about for {@link #LAND_STAYS} ticks. */
    public static final double LAND_LEAVES = 112.0;
    public static final int LAND_STAYS = 18_000;
    /**
     * Inland: the country round a spot is looked at on rings of these radii ({@link #SPOKES} ways each). No sea and no beach may lie on
     * them, and of the rest at most {@link #WET_MOST} water: a brook or a pond, not a shore; in a marsh or by a river {@link #WET_MARSH}.
     */
    static final double[] RINGS = {16.0, 32.0, 48.0};
    public static final int SPOKES = 16;
    public static final double WET_MOST = 0.15;
    public static final double WET_MARSH = 0.5;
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

    /** The colossal fish of the sea (a sea body of {@link #GIANT_WEIGHT} or less): rarer still, a meeting and not a sight every swim. */
    public static final double SEA_GIANT_SPAWN = 0.2;

    /** The points looked at round a spot for {@link #inland}: {x, z} from it. */
    public static double[][] round() {
        double[][] out = new double[RINGS.length * SPOKES][];
        for (int i = 0; i < out.length; i++) {
            // each ring turned a little from the last, so a narrow river cannot slip between the same spokes
            double a = (i % SPOKES + (i / SPOKES) / 3.0) * Math.PI * 2.0 / SPOKES;
            double r = RINGS[i / SPOKES];
            out[i] = new double[] {Math.cos(a) * r, Math.sin(a) * r};
        }
        return out;
    }

    /**
     * Whether a dry spot is inland: {@code known} points of the country round it looked at, {@code wet} of them water, {@code sea} whether
     * any is the sea or its beach, {@code marsh} whether the spot itself is in a marsh or by a river. Too little known: no.
     */
    public static boolean inland(int known, int wet, boolean sea, boolean marsh) {
        return !sea && known * 3 >= RINGS.length * SPOKES * 2 && wet <= known * (marsh ? WET_MARSH : WET_MOST);
    }

    /** Which of {@code kinds} comes, the likelier the greater its spawn weight, given a roll in [0, 1); null of none. */
    public static WildKind pick(java.util.List<WildKind> kinds, double roll) {
        int total = 0;
        for (WildKind kind : kinds) {
            total += kind.weight;
        }
        double at = roll * total;
        for (WildKind kind : kinds) {
            at -= kind.weight;
            if (at < 0.0) {
                return kind;
            }
        }
        return null;
    }

    /** Whether a spawn of {@code kind} comes, given a roll in [0, 1). */
    public static boolean comes(WildKind kind, double roll) {
        return kind.weight > GIANT_WEIGHT || roll < (kind.sea ? SEA_GIANT_SPAWN : GIANT_SPAWN);
    }

    /** A giant (its body {@link #GIANT_WIDTH} wide and more) spawns only where none of its species is near. */
    public static final float GIANT_WIDTH = 2.4F;

    /** Whether a giant's body: {@link #GIANT_WIDTH} wide or more. */
    public static boolean giant(WildKind kind) {
        return kind.width >= GIANT_WIDTH;
    }

    /**
     * The colossal (the rarest giants, a spawn weight of {@link #GIANT_WEIGHT} or less: the sea's colossal fish, the mammoth, the cave
     * bear, the island tortoise, the crown crocodile): one spawns only where no other colossal body of its realm (the sea's or the
     * land's), of its species or any other, is within {@link #COLOSSAL_RADIUS}. Two of them are never met together.
     */
    public static final double COLOSSAL_RADIUS = 128.0;

    public static boolean colossal(WildKind kind) {
        return kind.weight <= GIANT_WEIGHT;
    }

    /**
     * Whether a spawn of {@code kind} here would crowd: {@code same} of its species and {@code all} wild animals of its realm within
     * {@link #CROWD_RADIUS}, {@code colossi} colossal bodies of its realm within {@link #COLOSSAL_RADIUS}.
     */
    public static boolean crowded(WildKind kind, int same, int all, int colossi) {
        if (colossal(kind) && colossi >= 1) {
            return true;
        }
        if (!kind.sea) {
            return same >= 1 || all >= LAND_NEAR;
        }
        return giant(kind) ? same >= 1 || all >= ALL_NEAR : crowded(same, all);
    }

    /**
     * The fish of the deep floor (the Lanternjaw Angler): it spawns only in water at least {@link #DEEP_WATER} blocks deep over it,
     * within {@link #FLOOR_NEAR} blocks of the floor below its body, and keeps to that floor as it wanders.
     */
    public static final int DEEP_WATER = 18;
    public static final int FLOOR_NEAR = 3;

    public static boolean bottom(WildKind kind) {
        return kind == WildKind.LANTERNJAW_ANGLER;
    }

    /** Whether a floor fish may spawn with {@code above} blocks of water over its feet and its floor {@code below} blocks under them. */
    public static boolean deepEnough(int above, int below) {
        return above >= DEEP_WATER && below >= 0 && below <= FLOOR_NEAR;
    }

    /**
     * The parts of a species' body that give their own light, as boxes of its geo's model pixels {x half width, y from, y to, z from,
     * z to} (the Lanternjaw Angler's lantern and the heart inside it, its geo's two cubes): drawn at full light whatever the dark, with a
     * glow round them (client/wild/WildRenderer).
     */
    public static double[][] glowing(WildKind kind) {
        return kind == WildKind.LANTERNJAW_ANGLER ? LANTERN : NO_GLOW;
    }

    static final double[][] LANTERN = {{24.8763, 102.6006, 161.0659, -271.5929, -222.0695},
        {18.6572, 92.9538, 170.7126, -265.6501, -228.0123}};
    static final double[][] NO_GLOW = {};

    /** Whether a point of its model (pixels) lies in one of its glowing parts {@code boxes} (a hair's tolerance). */
    public static boolean glows(double[][] boxes, double x, double y, double z) {
        for (double[] b : boxes) {
            if (Math.abs(x) <= b[0] + 0.05 && y >= b[1] - 0.05 && y <= b[2] + 0.05 && z >= b[3] - 0.05 && z <= b[4] + 0.05) {
                return true;
            }
        }
        return false;
    }

    /**
     * How strong a lantern's glow shows: full in the dark of night, a little by day; a touch softer right up close, and fading out
     * from {@link #GLOW_FADE} blocks off to nothing at {@link #GLOW_GONE}: a light in the deep, not a beacon across the sea.
     */
    public static double glowStrength(boolean day, double distance) {
        double base = day ? 0.3 : 1.0;
        double near = 0.7 + 0.3 * Math.min(1.0, distance / 12.0);
        double far = Math.max(0.0, Math.min(1.0, (GLOW_GONE - distance) / (GLOW_GONE - GLOW_FADE)));
        return base * near * far;
    }

    public static final double GLOW_FADE = 16.0;
    public static final double GLOW_GONE = 36.0;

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
