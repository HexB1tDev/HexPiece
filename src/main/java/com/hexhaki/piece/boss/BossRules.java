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
 * The legendary bosses: the Kraken (its eight tentacles rise from the sea one at a time, slap about and wreck ships, though a ship takes
 * many slaps; cannon fire hurts them most, and fruit moves, explosions, blades, fists and kicks fell them too; with all eight down it
 * rises in its full form with a last health bar) and the Red Dragon, Pyrrhax (found only on islands: its fire breath, bite, flight and
 * fire from the air, claws, tail, paw slam, charged fireball, a leap away from anyone too close); each, beaten, drops a mythical chest of
 * great ores and foods with a mythical fruit scroll (a mythical treasure map). Their numbers, pure.
 */
public final class BossRules {
    /** Their names on the intro's letterbox (the gold "LEGENDARY" over the boss's name). */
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
    /**
     * A tentacle's slam: the splash round where its tip lands (blocks), its blow. 6.6.0: a limb of the Kraken's (a lone tentacle's or
     * its own) strikes all along itself: whatever is within {@link #LIMB} of it across, from the sea up to {@link #LIMB_HIGH} over it
     * (a ship's deck and whoever stands on it), is struck.
     */
    public static final double SLAM_RADIUS = 4.5;
    public static final double LIMB = 2.4;
    public static final double LIMB_HIGH = 9.0;
    public static final float SLAM_DAMAGE = 14.0F;
    /** A slam on a ship: this share of her hull (a ship takes many of them). */
    public static final double SLAM_HULL = 0.025;
    /**
     * 5.7.0: a ship's cannonball on a boss is its own blow (three fell a tentacle; the Kraken's body loses less, still a real share) (fleet/FleetShot, npc/LegendBoss.cannon; the game's blast reaches only a body's feet, never a tall tentacle hit high):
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
    /**
     * How far a tentacle looks for someone to slam (6.6.0: its limb lies 28 blocks long on the sea when it slams), and the least time
     * between its slams (ticks), at most two slamming at once.
     */
    public static final double TENTACLE_SIGHT = 34.0;
    public static final int SLAM_EVERY = 70;
    public static final int SLAMMING_AT_ONCE = 2;
    /**
     * The Kraken risen: its beak's reach and blow, its all-arm slam's reach (its arms' tips land about 34 blocks out) and blow and
     * share of a ship's hull; its ripple slam's blow and hull share for each arm.
     */
    public static final double BEAK_REACH = 11.0;
    public static final float BEAK_DAMAGE = 22.0F;
    public static final double ARMS_RADIUS = 34.0;
    public static final float ARMS_DAMAGE = 16.0F;
    public static final double ARMS_HULL = 0.04;
    public static final float RIPPLE_DAMAGE = 12.0F;
    public static final double RIPPLE_HULL = 0.012;

    /**
     * 5.6.7: one tentacle up at a time (never all at once in a ring), the next rising this
     * long after the last went down (ticks), out of the sea this far from whoever it rises for (blocks), never under a ship. 6.6.0:
     * far enough that its slam's limb comes down on them (it lies on the sea from about 10 blocks out to 27).
     */
    public static final int NEXT_TENTACLE = 50;
    public static final double RISE_NEAR = 14.0;
    public static final double RISE_FAR = 22.0;
    /**
     * A tentacle's sweep: its reach (blocks from its root: its limb swung low across the sea), its blow, how often it sweeps rather
     * than slams, and how near its root a foe must be for it always to sweep (its slam comes down beyond them).
     */
    public static final double SWEEP_REACH = 28.0;
    public static final float SWEEP_DAMAGE = 12.0F;
    public static final double SWEEP_CHANCE = 0.4;
    public static final double SWEEP_CLOSE = 10.0;
    /** The Kraken's bubbles (npc/KrakenBubble): how long one drifts (ticks), its size and burst (blocks), its blow, a hull's share. */
    public static final int BUBBLE_LIFE = 140;
    public static final double BUBBLE_RADIUS = 1.1;
    public static final double BUBBLE_BLAST = 3.4;
    public static final float BUBBLE_DAMAGE = 10.0F;
    public static final double BUBBLE_HULL = 0.015;
    public static final double BUBBLE_SPEED = 0.42;
    /** While it is hidden: bubbles up out of the deep at whoever fights its tentacles, this often (ticks, and a random share more). */
    public static final int DEEP_BUBBLES = 200;
    /**
     * Its ink (6.6.0: a slow column out of the sky, boss/KrakenInk): a blow every few ticks to whoever is under it, the blindness, a
     * ship's hull share every {@link #INK_HULL_EVERY} ticks it pours on her.
     */
    public static final int INK_EVERY = 3;
    public static final float INK_DAMAGE = 3.0F;
    public static final int INK_BLIND = 60;
    public static final double INK_HULL = 0.01;
    public static final int INK_HULL_EVERY = 10;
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
    /**
     * 6.5.9: whatever living comes within {@link #CLAW_NEAR} of its forepaws in front of it is swiped by a claw (its clips claw_slap_l and
     * claw_slap_r): each body within {@link #CLAW_HIT} of the paw's sweep takes {@link #CLAW_DAMAGE} and is thrown aside. Whoever is
     * behind it within {@link #TAIL_REACH} is swept by its tail ({@link #TAIL_DAMAGE}); who comes within {@link #TOO_CLOSE} under it may
     * send it leaping away.
     */
    public static final double CLAW_NEAR = 7.5;
    public static final double CLAW_HIT = 3.2;
    public static final float CLAW_DAMAGE = 14.0F;
    public static final int CLAW_EVERY = 36;
    public static final double TAIL_REACH = 15.0;
    public static final double TAIL_HIT = 3.0;
    public static final float TAIL_DAMAGE = 12.0F;
    public static final int TAIL_EVERY = 80;
    public static final double TOO_CLOSE = 3.5;
    /**
     * Its flight: how high above the ground, round its foe how wide (blocks), how long (ticks). 5.7.0: it comes down, lowers its head and
     * bites rather than flying round and round: shorter, ended by a dive to the ground in front of its foe and a bite;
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
     * Its entrance (6.5.9: its pack's spawn, its whole flight in baked into the clip): it lands {@link #ENTER_NEAR} to
     * {@link #ENTER_FAR} blocks from its foe, facing it (clear ground before its long neck), and everyone near watches (the intro's
     * letterbox, the view turned on it as it flies in).
     */
    public static final double ENTER_NEAR = 24.0;
    public static final double ENTER_FAR = 50.0;
    /** The intro's letterbox while it comes in, lands and roars: its whole spawn clip and a little more (ticks). */
    public static final int ENTER_MOST = 170;
    /** Its flight off to strike from afar: how far from its foe it hovers, how high over the ground (blocks), how long it may take (ticks). */
    public static final double SKY_FAR = 26.0;
    public static final double SKY_HEIGHT = 11.0;
    public static final int SKY_AWAY_MOST = 160;
    /**
     * Its fireballs from the air: how many (and one more a foe beyond the first, at most VOLLEY_MOST), one every VOLLEY_EVERY ticks
     * (each its air_fireball clip, thrown as its jaws snap open); on the ground, one at a time (its fireball clip) at a foe beyond its
     * breath, now and then.
     */
    public static final int VOLLEY = 5;
    public static final int VOLLEY_MOST = 8;
    public static final int VOLLEY_EVERY = 20;
    public static final double GROUND_SHOT_FAR = 40.0;
    public static final double GROUND_SHOT = 0.35;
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

    /**
     * 6.5.9: its charged fireball, its strongest move. On its feet, now and then ({@link #CHARGE_EVERY} ticks apart at the least, a
     * {@link #CHARGE_CHANCE} chance each time it chooses) at a foe {@link #CHARGE_NEAR} to {@link #CHARGE_FAR} away, it rears and
     * gathers a fireball of the Mera Mera no Mi's fire in front of its jaws (boss/BossMotion: ten seconds, {@link #CHARGE_SMALL} to
     * {@link #CHARGE_BIG} blocks of radius, {@link #CHARGE_GAP} clear of its jaws). Struck {@link #CHARGE_HITS} times before it commits
     * ({@link #CHARGE_HITS_MORE} more for each other fighter near, {@link #CHARGE_HITS_MOST} at most; one hand's blows count once each
     * {@link #CHARGE_HIT_EVERY} ticks; a cannonball counts {@link #CHARGE_CANNON_HITS}), the fireball bursts in its face: it loses
     * {@link #CHARGE_BREAK_SHARE} of its health, whoever is within {@link #CHARGE_BREAK_REACH} of the burst takes
     * {@link #CHARGE_BREAK_DAMAGE}, and it is stunned (boss/BossMotion.STUN_SECONDS). Not broken, it is thrown at its foe at
     * {@link #CHARGE_SPEED} blocks a tick and bursts on the first body, block or water it touches (at the most after
     * {@link #CHARGE_LIFE} ticks): {@link #CHARGE_DAMAGE} at its heart, a third of it at {@link #CHARGE_BLAST}, everyone in it set
     * alight for {@link #CHARGE_FIRE} seconds.
     */
    public static final int CHARGE_EVERY = 900;
    public static final double CHARGE_CHANCE = 0.35;
    public static final double CHARGE_NEAR = 12.0;
    public static final double CHARGE_FAR = 44.0;
    public static final double CHARGE_SMALL = 0.6;
    public static final double CHARGE_BIG = 3.6;
    public static final double CHARGE_GAP = 1.0;
    public static final double CHARGE_FLAMES = 1.2;
    public static final int CHARGE_HITS = 6;
    public static final int CHARGE_HITS_MORE = 3;
    public static final int CHARGE_HITS_MOST = 15;
    public static final int CHARGE_HIT_EVERY = 4;
    public static final int CHARGE_CANNON_HITS = 2;
    public static final double CHARGE_BREAK_SHARE = 0.05;
    public static final double CHARGE_BREAK_REACH = 7.0;
    public static final float CHARGE_BREAK_DAMAGE = 8.0F;
    public static final double CHARGE_SPEED = 1.1;
    public static final int CHARGE_LIFE = 90;
    public static final double CHARGE_BLAST = 14.0;
    public static final float CHARGE_DAMAGE = 60.0F;
    public static final int CHARGE_FIRE = 10;

    /** The charged fireball's radius {@code seconds} after it began to gather (0 before; growing to {@link #CHARGE_BIG} at the end). */
    public static double chargeRadius(double seconds) {
        if (seconds <= 0.0) {
            return 0.0;
        }
        double u = Math.min(1.0, seconds / com.hexhaki.piece.boss.BossMotion.CHARGE_SECONDS);
        double born = Math.min(1.0, seconds / 0.4); // it flares up out of nothing
        return (CHARGE_SMALL + (CHARGE_BIG - CHARGE_SMALL) * Math.pow(u, 0.7)) * born * (2.0 - born);
    }

    /**
     * Where the charged fireball's middle is: out of its fire socket along its snout (its head to its socket), the reach of its fire
     * ({@link #CHARGE_FLAMES} times its radius: its tongues of flame, mera/MeraArt.sun) and {@link #CHARGE_GAP} beyond the socket, so it
     * never touches its jaws. {@code socket} and {@code head} in any one frame; out in it.
     */
    public static void chargeCentre(double[] socket, double[] head, double radius, double[] out) {
        double x = socket[0] - head[0];
        double y = socket[1] - head[1];
        double z = socket[2] - head[2];
        double l = Math.sqrt(x * x + y * y + z * z);
        if (l < 1.0E-6) {
            x = 0.0;
            y = 0.0;
            z = -1.0;
            l = 1.0;
        }
        double ahead = radius * CHARGE_FLAMES + CHARGE_GAP;
        out[0] = socket[0] + x / l * ahead;
        out[1] = socket[1] + y / l * ahead;
        out[2] = socket[2] + z / l * ahead;
    }

    /** How many hits break the charged fireball with {@code fighters} fighting it. */
    public static int chargeHits(int fighters) {
        return Math.min(CHARGE_HITS_MOST, CHARGE_HITS + CHARGE_HITS_MORE * Math.max(0, fighters - 1));
    }

    /** How rare (a little rare, never impossible to find): a chance each look, a look every so often (ticks), never two at once. */
    public static final double KRAKEN_CHANCE = 0.012;
    public static final double DRAGON_CHANCE = 0.015;
    public static final int LOOK_EVERY = 2400;
    /** After one is beaten or gone, none again for this long (ticks). */
    public static final long REST = 72_000L;

    /**
     * Their health is astronomical, at least 1700 each. Minecraft holds a creature's health at most 1024, so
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

    /**
     * The riches of the mythical chest: {item id, count}. Beside them it holds a legendary or mythical blade, dishes and clothes
     * (fleet/CrateLoot.beast), its scroll and, at times, a Magical Root (treasure/TreasureRules.ROOT_BEAST).
     */
    public static final List<String[]> CHEST = List.of(
        new String[] {"minecraft:diamond", "8"},
        new String[] {"minecraft:netherite_ingot", "2"},
        new String[] {com.hexhaki.piece.hexes.HexRules.ITEM, String.valueOf(com.hexhaki.piece.hexes.HexRules.LEGEND)},
        new String[] {"minecraft:enchanted_golden_apple", "1"},
        new String[] {"minecraft:golden_apple", "6"},
        new String[] {"minecraft:gold_block", "4"});
    /** The scroll's rank (treasure/TreasureMapItem: mythical) and the chest's (fleet/ChestArt.MYTHICAL). */
    public static final int SCROLL_RANK = 4;
    public static final int CHEST_RANK = 4;

    private BossRules() {
    }
}
