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

import java.util.Locale;

/**
 * A date with one's partner (pure; server/Hearts): which one it is comes of the moment it is asked at ({@link #of}), each has a place it
 * wants ({@link #fits}), and once the two of them stand there it is {@link #BEATS} things said, a last word and a kiss.
 */
public enum Outing {
    /** At the rail of a ship; under a clear night's stars; at sundown; dancing in the rain; down at the water; over something to eat. */
    SEA, STARS, SUNSET, RAIN, SHORE, MEAL;

    /** What is said on one, and how long each is given (ticks). */
    public static final int BEATS = 3;
    public static final int BEAT = 110;
    /** How long there is to find the place (ticks: six minutes), and how often the partner says it is not there yet. */
    public static final int FIND = 7200;
    public static final int REMIND = 500;
    /** How near the two of them are for it to begin, and how far off the player has left it (blocks). */
    public static final double NEAR = 3.6;
    public static final double LEFT = 14.0;
    /** The trust it brings. */
    public static final int REGARD = 10;

    /** What {@code moment} it is where the two of them are: a deck under them, the hour (0 to 23999), rain. */
    public static Outing of(boolean aboard, long time, boolean rain, int roll) {
        if (rain) {
            return RAIN;
        }
        if (time >= 11000L && time < 13500L) {
            return SUNSET;
        }
        if (time >= 13500L && time < 22500L) {
            return STARS;
        }
        if (aboard) {
            return SEA;
        }
        return Math.floorMod(roll, 2) == 0 ? SHORE : MEAL;
    }

    /** Whether this is the place for it: {@code sky} open over them, {@code water} close by, a deck under them, a meal shared. */
    public boolean fits(boolean sky, boolean water, boolean aboard, boolean fed) {
        return switch (this) {
            case SEA -> aboard;
            case STARS, SUNSET, RAIN -> sky;
            case SHORE -> water;
            case MEAL -> fed;
        };
    }

    /** Whether the hour or the weather it is of has passed. */
    public boolean over(long time, boolean rain) {
        return switch (this) {
            case STARS -> rain || time < 13000L || time > 23500L;
            case SUNSET -> rain || time < 10500L || time > 14500L;
            case RAIN -> !rain;
            default -> false;
        };
    }

    private String key() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    /** Its words in talk/hearts.txt. */
    public String asked() {
        return "ask_" + this.key();
    }

    public String waits() {
        return "wait_" + this.key();
    }

    public String beat(int i) {
        return this.key() + i;
    }

    public String ends() {
        return "end_" + this.key();
    }
}
