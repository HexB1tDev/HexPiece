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
package com.hexhaki.piece.jewel;

import com.hexhaki.piece.family.ShipLife;

/**
 * When a partner wears what jewels the player gave them, and how many of them (pure): their own mind by default, every day but not every piece;
 * asked to wear them more, all of them from getting up until they lie down; asked to wear them less, one piece on a few afternoons. Never
 * in the night. What was given today is worn today, whatever the habit.
 */
public enum Habit {
    WHATEVER, MORE, LESS;

    /** How long after bedtime those who love them all keep them on, unless they lie down first (ticks). */
    static final long LATE = 3500L;
    /** From when on after getting up, and for how long, the few are worn. */
    static final long NOON = 5000L;
    static final long HOURS = 5000L;
    /** One day in so many for the few. */
    static final int SELDOM = 4;
    private static final long DAY = 24000L;

    public static Habit byOrdinal(int ordinal) {
        return ordinal > 0 && ordinal < values().length ? values()[ordinal] : WHATEVER;
    }

    /** Which of their days it is at {@code time} (the world's day time) for one with {@code seed}: a new one begins as they get up. */
    public static long day(long time, int seed) {
        return Math.floorDiv(time - up(seed), DAY);
    }

    private static long up(int seed) {
        return ShipLife.UP + Math.floorMod(seed * 17L, ShipLife.UP_SPREAD);
    }

    /** How long their day is, from getting up to going to bed. */
    private static long awake(int seed) {
        return DAY + ShipLife.BEDTIME + Math.floorMod(seed * 31L, ShipLife.BEDTIME_SPREAD) - up(seed);
    }

    /** What of {@code packed} (Wear.pack) is on them at {@code time}; {@code given}: the day of theirs on which they last were given a piece. */
    public int worn(int packed, long time, int seed, long given) {
        long day = day(time, seed);
        long since = Math.floorMod(time - up(seed), DAY);
        if (packed == 0 || since >= awake(seed) + (this == MORE ? LATE : 0L)) {
            return 0;
        }
        if (this == MORE || day == given) {
            return packed;
        }
        if (this == LESS) {
            return Math.floorMod(mix(seed, day), SELDOM) != 0 || since < NOON || since >= NOON + HOURS ? 0 : one(packed, mix(seed + 1, day));
        }
        int out = packed;
        for (Wear place : Wear.values()) {
            if (Math.floorMod(mix(seed * 31 + place.ordinal(), day), 3) == 0) {
                out = Wear.without(out, place);
            }
        }
        return out == 0 ? one(packed, mix(seed + 1, day)) : out;
    }

    /** One of {@code packed}'s pieces alone. */
    private static int one(int packed, int roll) {
        int many = 0;
        for (Wear place : Wear.values()) {
            many += Wear.at(packed, place) == null ? 0 : 1;
        }
        int keep = Math.floorMod(roll, many);
        for (Wear place : Wear.values()) {
            if (Wear.at(packed, place) != null && keep-- != 0) {
                packed = Wear.without(packed, place);
            }
        }
        return packed;
    }

    private static int mix(int seed, long day) {
        long x = (seed * 0x9E3779B97F4A7C15L ^ day * 0xBF58476D1CE4E5B9L) * 0x94D049BB133111EBL;
        return (int) (x >>> 33);
    }
}
