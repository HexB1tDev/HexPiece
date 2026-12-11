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
package com.hexhaki.piece.boss;

import java.util.List;

/**
 * The owner's legendary bosses (2026-12-10): the Kraken ("each tentacle is gonna emerge first out of the water ... slap around, and can
 * destroy ships. Although it requires a lot of like slaps ... it takes more damage from cannon fire ... the tentacles can be destroyed
 * with devil fruit powers, like explosions, sword slashes, punches. Kicks ... once all 8 tentacles are destroyed, it emerges out of the
 * water in its full form, and it has a final health bar") and the Red Dragon, Pyrrhax ("spawns on the islands. Only on islands ...
 * Breath of fire, Bite, Flies and breaths fire, Wing slap, Jumps away if the enemy gets too close"); each, beaten, drops a mythical
 * chest of great ores and foods with a mythical fruit scroll (a mythical treasure map). Their numbers, pure.
 */
public final class BossRules {
    /** Their names on the intro's letterbox (the owner: "the yellow legendary text ... and then at the bottom Kraken"). */
    public static final String LEGENDARY = "LEGENDARY";
    public static final String KRAKEN = "KRAKEN";
    public static final String KRAKEN_TITLE = "Terror of the Deep";
    public static final String DRAGON = "PYRRHAX";
    public static final String DRAGON_TITLE = "the Crimson Tyrant";
    /** The intro: how long it plays (ticks), how near it reaches (blocks); no blow struck by its boss while it plays. */
    public static final int INTRO = 110;
    public static final double INTRO_REACH = 96.0;

    /** The Kraken: tentacles, their ring round it (blocks), health (a tentacle's, its own, before difficulty). */
    public static final int TENTACLES = 8;
    public static final double RING = 10.0;
    public static final double TENTACLE_HEALTH = 1700.0;
    public static final double KRAKEN_HEALTH = 6000.0;
    /** A tentacle's reach from its root to where its slam lands (blocks), the slam's blow, its radius. */
    public static final double SLAM_RADIUS = 4.5;
    public static final float SLAM_DAMAGE = 14.0F;
    /** A slam on a ship: this share of her hull (the owner: "it requires a lot of like slaps"). */
    public static final double SLAM_HULL = 0.025;
    /**
     * 5.7.0 (the owner: "Cannon balls should deal damage to kraken and other bosses/entities each tentacle on the first phase should
     * require 3 Canon balls to take down each. Less damage to the main body but still relevant"): a ship's cannonball on a boss is its
     * own blow (fleet/FleetShot, npc/LegendBoss.cannon; the game's blast reaches only a body's feet, never a tall tentacle hit high):
     * {@link #TENTACLE_BALLS} fell a tentacle; the Kraken's body (and any other boss: Pyrrhax) loses {@link #BODY_BALL} of its health
     * to one; a sea beast hit {@link #BEAST_BALL} of its own. A ball bursting within {@link #CANNON_REACH} of a boss's box hits it.
     */
    public static final int TENTACLE_BALLS = 3;
    public static final double BODY_BALL = 0.04;
    public static final double BEAST_BALL = 0.06;
    public static final double CANNON_REACH = 2.5;

    /** What one cannonball takes off a boss whose health is {@code most} in all (a tentacle: a third and a little, so three fell it). */
    public static float cannonDamage(double most, boolean tentacle) {
        return (float) (tentacle ? most / TENTACLE_BALLS + 1.0 : most * BODY_BALL);
    }
    /** How far a tentacle looks for someone to slam, and the least time between its slams (ticks), at most two slamming at once. */
    public static final double TENTACLE_SIGHT = 18.0;
    public static final int SLAM_EVERY = 70;
    public static final int SLAMMING_AT_ONCE = 2;
    /** The Kraken risen: its beak's reach and blow, its all-arm slam's radius and blow and share of a ship's hull. */
    public static final double BEAK_REACH = 11.0;
    public static final float BEAK_DAMAGE = 22.0F;
    public static final double ARMS_RADIUS = 13.0;
    public static final float ARMS_DAMAGE = 16.0F;
    public static final double ARMS_HULL = 0.04;

    /**
     * 5.6.7 (the owner: "spawn tentacles 1 by 1 not all at the same time in a circle"): one tentacle up at a time, the next rising this
     * long after the last went down (ticks), out of the sea this far from whoever it rises for (blocks), never under a ship.
     */
    public static final int NEXT_TENTACLE = 50;
    public static final double RISE_NEAR = 6.0;
    public static final double RISE_FAR = 11.0;
    /** A tentacle's sweep: its reach (blocks from its root), its blow, and how often it sweeps rather than slams. */
    public static final double SWEEP_REACH = 15.0;
    public static final float SWEEP_DAMAGE = 12.0F;
    public static final double SWEEP_CHANCE = 0.4;
    /** The Kraken's bubbles (npc/KrakenBubble): how long one drifts (ticks), its size and burst (blocks), its blow, a hull's share. */
    public static final int BUBBLE_LIFE = 140;
    public static final double BUBBLE_RADIUS = 1.1;
    public static final double BUBBLE_BLAST = 3.4;
    public static final float BUBBLE_DAMAGE = 10.0F;
    public static final double BUBBLE_HULL = 0.015;
    public static final double BUBBLE_SPEED = 0.42;
    /** While it is hidden: bubbles up out of the deep at whoever fights its tentacles, this often (ticks, and a random share more). */
    public static final int DEEP_BUBBLES = 200;
    /** Its ink beam (the owner: "shooting a ink beam out of the beak"): its reach, width, a blow every few ticks, the blindness. */
    public static final double INK_REACH = 46.0;
    public static final double INK_WIDTH = 1.8;
    public static final int INK_EVERY = 3;
    public static final float INK_DAMAGE = 3.0F;
    public static final int INK_BLIND = 60;
    /** How far the risen Kraken looks for a foe for its beam and bubbles, and how fast it turns to face one (degrees a tick). */
    public static final double KRAKEN_SIGHT = 52.0;
    public static final float KRAKEN_TURN = 2.5F;

    /** The dragon: health, its bite, its breath (a cone: length, half-angle in degrees, a blow every few ticks, the fire it leaves). */
    public static final double DRAGON_HEALTH = 6000.0;
    /**
     * 5.6.8: it bites whoever stands within {@link #BITE_SLACK} of where its bite clip closes its jaws (npc/RedDragon.biteAhead: its neck
     * is long), and its jaws take whoever is within {@link #BITE_HIT} of them across, under them.
     */
    public static final double BITE_SLACK = 3.0;
    public static final double BITE_HIT = 3.4;
    public static final float BITE_DAMAGE = 22.0F;
    public static final double BREATH_LENGTH = 22.0;
    public static final double BREATH_ANGLE = 32.0;
    public static final int BREATH_EVERY = 5;
    public static final float BREATH_DAMAGE = 4.0F;
    public static final int BREATH_FIRE = 5;
    /** Its wing slap's reach and blow; who comes within {@link #TOO_CLOSE} sends it leaping away. */
    public static final double SLAP_REACH = 6.5;
    public static final float SLAP_DAMAGE = 12.0F;
    public static final double TOO_CLOSE = 3.5;
    /**
     * Its flight: how high above the ground, round its foe how wide (blocks), how long (ticks). 5.7.0 (the owner: "comes down, lowers
     * its head and bites the player, not flying over and over"): shorter, ended by a dive to the ground in front of its foe and a bite;
     * it takes off only when its foe is far, on the water or out of its reach, or now and then ({@link #TAKE_OFF}) after
     * {@link #GROUNDED} ticks on its feet.
     */
    public static final double FLY_HEIGHT = 12.0;
    public static final double FLY_RADIUS = 14.0;
    public static final int FLY_TIME = 150;
    public static final int GROUNDED = 400;
    public static final double TAKE_OFF = 0.04;
    /** Its dive: how fast it comes down (blocks a tick), and how long it may take before it lets itself fall. */
    public static final double DIVE_SPEED = 0.95;
    public static final int DIVE_TIME = 90;

    /**
     * 5.8.7 (the owner, with Pyrrhax's rework: "he always spawns flying and then crash landing on the floor by the player and roar
     * (cutscene) even with the command ... flies to gain distance and then shoots a bunch of fire balls (slow that can be dodged ...) or a
     * breath of fire ... slam his front paws on the ground to make an earthquake (shakes the player (s) cameras a ton)").
     * Its entrance: it comes in from {@link #ENTER_BACK} blocks beyond where it lands and {@link #ENTER_UP} up, at {@link #ENTER_SPEED}
     * blocks a tick, by {@link #ENTER_NEAR} blocks of its foe; everyone near watches (the intro's letterbox, the view turned on it).
     */
    public static final double ENTER_BACK = 56.0;
    public static final double ENTER_UP = 36.0;
    public static final double ENTER_SPEED = 1.15;
    public static final double ENTER_NEAR = 15.0;
    /** The intro's letterbox while it comes in, lands and roars: as long as its flight, its landing and its roar (ticks, at most). */
    public static final int ENTER_MOST = 260;
    /** Its flight off to strike from afar: how far from its foe it hovers, how high over the ground (blocks), how long it may take (ticks). */
    public static final double SKY_FAR = 26.0;
    public static final double SKY_HEIGHT = 11.0;
    public static final int SKY_AWAY_MOST = 160;
    /** Its fireballs: how many (and one more a foe beyond the first, at most VOLLEY_MOST), one every VOLLEY_EVERY ticks. */
    public static final int VOLLEY = 5;
    public static final int VOLLEY_MOST = 9;
    public static final int VOLLEY_EVERY = 9;
    /** A fireball: blocks a tick (slow: one sees it come and steps aside), how near it burns a body, its burst's reach, its blows. */
    public static final double FIREBALL_SPEED = 0.6;
    public static final double FIREBALL_SIZE = 1.8;
    public static final double FIREBALL_HIT = 1.6;
    public static final double FIREBALL_BURST = 3.5;
    public static final float FIREBALL_DAMAGE = 12.0F;
    public static final float FIREBALL_SPLASH = 6.0F;
    public static final int FIREBALL_FIRE = 4;
    public static final int FIREBALL_LIFE = 100;
    /** Its breath from the air: as far as it reaches (blocks). */
    public static final double SKY_BREATH_LENGTH = 32.0;
    /** Its paw slam: how far its quake reaches along the ground (blocks), its blow (at its paws; less further off), its throw. */
    public static final double QUAKE_REACH = 15.0;
    public static final float QUAKE_DAMAGE = 16.0F;
    public static final double QUAKE_THROW = 0.75;
    /** How hard the slam shakes the view (S2CBossShake: degrees of roll at its height), how long (ticks), how far. */
    public static final double QUAKE_SHAKE = 6.0;
    public static final int QUAKE_SHAKE_TICKS = 55;
    public static final double QUAKE_SHAKE_REACH = 80.0;
    /** How high it springs for its slam (blocks) and how often at most (ticks). */
    public static final double SLAM_HOP = 2.4;
    public static final int PAW_SLAM_EVERY = 200;

    /** How rare (the owner: "a bit rare, just a little bit"): a chance each look, a look every so often (ticks), never two at once. */
    public static final double KRAKEN_CHANCE = 0.012;
    public static final double DRAGON_CHANCE = 0.015;
    public static final int LOOK_EVERY = 2400;
    /** After one is beaten or gone, none again for this long (ticks). */
    public static final long REST = 72_000L;

    /**
     * The owner: "their health has to be astronomical, like at least 1700 HP each". Minecraft holds a creature's health at most 1024, so
     * a boss keeps at most {@link #REAL_MOST} of its own and takes every blow divided by its health's share over that ({@link #scale}):
     * the health fought through is the whole of it, as its bar shows.
     */
    public static final double REAL_MOST = 1000.0;

    /** How much a boss of {@code health} divides each blow by (1: none). */
    public static double scale(double health) {
        return Math.max(1.0, health / REAL_MOST);
    }

    /** Its toughness for {@code players} near: half again for each beyond the first, at most four times. */
    public static double toughness(int players) {
        return Math.min(4.0, 1.0 + 0.5 * Math.max(0, players - 1));
    }

    /** Whether (dx, dz) lies within the breath's cone ahead along yaw {@code yawDeg} (Minecraft's yaw), within {@code length}. */
    public static boolean inCone(double dx, double dz, double yawDeg, double length, double halfAngle) {
        double d = Math.hypot(dx, dz);
        if (d > length || d < 0.5) {
            return d < 0.5;
        }
        double fx = -Math.sin(Math.toRadians(yawDeg));
        double fz = Math.cos(Math.toRadians(yawDeg));
        double cos = (dx * fx + dz * fz) / d;
        return cos >= Math.cos(Math.toRadians(halfAngle));
    }

    /** What the mythical chest holds beside its scroll: {item id, count}, at most six stacks (a crate holds seven). */
    public static final List<String[]> CHEST = List.of(
        new String[] {"minecraft:diamond", "8"},
        new String[] {"minecraft:netherite_ingot", "2"},
        new String[] {"minecraft:emerald", "32"},
        new String[] {"minecraft:enchanted_golden_apple", "1"},
        new String[] {"minecraft:golden_apple", "6"},
        new String[] {"minecraft:gold_block", "4"});
    /** The scroll's rank (treasure/TreasureMapItem: mythical) and the chest's (fleet/ChestArt.MYTHICAL). */
    public static final int SCROLL_RANK = 4;
    public static final int CHEST_RANK = 4;

    private BossRules() {
    }
}
