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
package com.hexhaki.piece.family;

/**
 * Life aboard: the rules by which a player's partner, children and close friends live on the player's ship (pure; server/ShipFamily keeps
 * who lives there, fleet/DeckHome walks them about her decks). Each has a day of its own: up in the morning, a while at one thing and
 * then another (her decks scrubbed, a seat, the rail and the sea beyond it, company by the helm, a turn about the whole of her), to bed at
 * night, the children first. A storm sends them inside her; in a fight the grown man her guns (fleet/HomeGuns) and the rest go below.
 */
public final class ShipLife {
    /** What one who lives aboard is doing. */
    public enum Doing {
        /** Asleep in one of her beds. */
        BED,
        /** Sitting on one of her seats or a piece of her furniture. */
        SEAT,
        /** At her side, looking out over the sea. */
        RAIL,
        /** Keeping the helm company. */
        HELM,
        /** Below, out of harm's way. */
        BELOW,
        /** About her, from one end to the other and below, a stop at each place. */
        STROLL,
        /** Scrubbing her decks with the long brush, spot by spot. */
        CLEAN,
        /** On a towel on her open deck, in swimwear. */
        SUN,
        /** At her decorations, one after another: a cup of tea, the fern watered, a page or two (duo/Solo). */
        USE,
        /** At her fruit trees, the captain's partner: the ripe ones picked, and brought to the captain or into a chest of hers (fleet/Harvest). */
        PICK,
        /** Up on her open deck, or on the way there, to call out land that has come into sight ({@link Landfall}). */
        HAIL,
        /** At something the captain has asked for: from chest to chest of hers, and to the captain with what they made (server/ChoreServer). */
        CHORE
    }

    /** How the voyage stands with one of them now: the time of day (0 to 23999), a thunderstorm, a hit on her hull not long ago. */
    public record Sea(long time, boolean storm, boolean battle) {
    }

    /** One spell of the day (ticks): what they are doing is chosen again at each. */
    public static final int SPELL = 700;
    /** When the first of the grown go to bed (time of day), over how long the others follow, and when the children do. */
    public static final long BEDTIME = 13200L;
    public static final long BEDTIME_SPREAD = 1800L;
    public static final long CHILD_BEDTIME = 12600L;
    /** When they get up (the time of day), each a little apart. */
    public static final long UP = 22600L;
    public static final long UP_SPREAD = 1200L;
    /** How long after the last hit on her hull a fight is over (ticks). */
    public static final int CALM_AFTER = 300;
    /** How much one must trust the player to live aboard without being their partner. */
    public static final int TRUST = com.hexhaki.piece.npc.SeaBonds.FRIEND;
    /** How far from the player's ship one may be asked aboard (blocks). */
    public static final double ASK_REACH = 96.0;
    /** How near the ship one of hers must be to be brought back aboard (blocks), and how near the player one going ashore is set down. */
    public static final double FETCH = 104.0;
    public static final double ASHORE = 48.0;
    /** The least health a blow leaves one who is aboard their home. */
    public static final float SPARED = 1.0F;

    private ShipLife() {
    }

    /** How many friends (a partner and children not counted) a ship of {@code tier} has room for. */
    public static int friends(int tier) {
        return Math.max(2, Math.min(8, 1 + tier * 2));
    }

    /** Whether it is time for one (their {@code seed}) to be in bed. */
    public static boolean night(long time, int seed, boolean child) {
        long t = Math.floorMod(time, 24000L);
        long to = child ? CHILD_BEDTIME : BEDTIME + Math.floorMod(seed * 31L, BEDTIME_SPREAD);
        long up = UP + Math.floorMod(seed * 17L, UP_SPREAD);
        return t >= to && t < up;
    }

    /** Which spell of the day it is for one (each changes at its own time). */
    public static long spell(long now, int seed) {
        return Math.floorDiv(now + Math.floorMod(seed, SPELL), SPELL);
    }

    /** What one does in spell {@code spell}, of what she has to offer. */
    public static Doing doing(Sea sea, long spell, int seed, boolean child, boolean bed, boolean seat) {
        if (sea.battle()) {
            return Doing.BELOW;
        }
        if (night(sea.time(), seed, child)) {
            return bed ? Doing.BED : seat ? Doing.SEAT : Doing.BELOW;
        }
        if (sea.storm()) {
            return Doing.BELOW;
        }
        int roll = Math.floorMod(mix(spell * 0x9E3779B97F4A7C15L + seed), 100);
        // the grown keep her clean and watch the sea; a child is seldom still, and helps now and then
        int sits = child ? 12 : 18;
        int rail = sits + (child ? 20 : 20);
        int helm = rail + (child ? 16 : 12);
        int clean = helm + (child ? 14 : 27);
        if (roll < sits) {
            return seat ? Doing.SEAT : Doing.RAIL;
        }
        return roll < rail ? Doing.RAIL : roll < helm ? Doing.HELM : roll < clean ? Doing.CLEAN : Doing.STROLL;
    }

    /** How many spells in the sun one stays, and how many such whiles in a hundred one takes. */
    static final int SUN_SPELLS = 3;
    static final int SUNS = 36;

    /** Whether one of the grown lies in the sun in spell {@code spell} instead of {@code instead}, a clear day of no trouble. */
    public static boolean suns(Doing instead, long spell, int seed, boolean child, boolean sunny) {
        return sunny && !child && instead != Doing.BED && instead != Doing.BELOW
            && Math.floorMod(mix(Math.floorDiv(spell, SUN_SPELLS) * 0xD6E8FEB86659FD93L + seed * 31L), 100) < SUNS;
    }

    /** How many such spells in a hundred one of the grown is at her decorations; the captain's partner, whose home it is most of all. */
    static final int USES = 30;
    static final int PARTNER_USES = 60;

    /** Whether one of the grown goes to her decorations in spell {@code spell} instead of {@code instead}. */
    public static boolean uses(Doing instead, long spell, int seed, boolean child, boolean partner) {
        return !child && instead != Doing.BED && instead != Doing.BELOW && instead != Doing.SUN
            && Math.floorMod(mix(spell * 0x8CB92BA72F3D8DD7L + seed * 17L), 100) < (partner ? PARTNER_USES : USES);
    }

    /** How many such spells in a hundred the captain's partner picks what is ripe on her trees. */
    static final int PICKS = 55;

    /** Whether the captain's partner goes to her trees in spell {@code spell} instead of {@code instead}, with something ripe on them. */
    public static boolean picks(Doing instead, long spell, int seed) {
        return instead != Doing.BED && instead != Doing.BELOW && Math.floorMod(mix(spell * 0xA0761D6478BD642FL + seed * 23L), 100) < PICKS;
    }

    /** A blow of {@code amount} on one aboard their home with {@code health} left: never the last one. */
    public static float spared(float amount, float health) {
        return Math.max(0.0F, Math.min(amount, health - SPARED));
    }

    static int mix(long v) {
        long x = (v ^ v >>> 30) * 0xBF58476D1CE4E5B9L;
        x = (x ^ x >>> 27) * 0x94D049BB133111EBL;
        return (int) (x ^ x >>> 31);
    }

    // ------------------------------------------------------------------------------------------------------ what they notice

    /** What the voyage brings that they speak of (talk/aboard.txt's situations). */
    public enum Word {
        MOVEIN, FULL, ASHORE, DEPART, LAND, OPENSEA, FAST, STORM, CALM, BATTLE, WON, MORNING, NIGHT, IDLE, KISSED, SUNK, BACK,
        /** To her guns; no cannonball left for them; a sea beast in sight; a fish or a dolphin by her side; at the scrubbing. */
        GUNS, EMPTY, BEAST, FISH, CLEAN,
        /** Tea poured for them; the pans banged for dinner; a letter written to them; the music box wound up; pulled out of the sea (server/DecorServer). */
        TEA, DINNER, LETTER, TUNE, RESCUED,
        /** Told that the family moves to another ship of the player's (server/FamilyShip). */
        NEWSHIP,
        /** Land called out as it comes into sight, and then what land it is: one on the chart, one of the player's own ({@link Landfall}; else LAND). */
        HAIL, KNOWN, OURS;

        public String key() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** The voyage as it was looked at: under way, full sail, land in sight, a storm, a fight, daylight. */
    public record Watch(boolean sailing, boolean fast, boolean land, boolean storm, boolean battle, boolean day) {
    }

    /** What has changed from {@code was} to {@code now} worth a word, the most pressing first; null if nothing. */
    public static Word noticed(Watch was, Watch now) {
        if (was == null) {
            return null;
        }
        if (now.battle() != was.battle()) {
            return now.battle() ? Word.BATTLE : Word.WON;
        }
        if (now.battle()) {
            return null;
        }
        if (now.storm() != was.storm()) {
            return now.storm() ? Word.STORM : Word.CALM;
        }
        if (now.sailing() && !was.sailing()) {
            return Word.DEPART;
        }
        if (now.sailing() && now.land() != was.land()) {
            return now.land() ? Word.LAND : Word.OPENSEA;
        }
        if (now.fast() && !was.fast()) {
            return Word.FAST;
        }
        return now.day() == was.day() ? null : now.day() ? Word.MORNING : Word.NIGHT;
    }
}
