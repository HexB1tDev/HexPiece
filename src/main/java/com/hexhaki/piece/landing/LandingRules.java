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
package com.hexhaki.piece.landing;

/**
 * The Navy's answer to heat (pure): the hotter an island is for a player (wanted/WantedRules), the likelier a Marine warship sails for it,
 * the bigger she is and the more Marines she sets ashore. She comes in along the shore, lays herself beside it (landing/Berth), puts her
 * gangway down (landing/Gangway) and her Marines file down it, fall in and march on the village in two files (landing/Column), search it,
 * and go back aboard once there is nobody left to look for. server/LandingServer plays it.
 */
public final class LandingRules {
    /** Nobody sends a ship for a blow or two: from this much heat on. */
    public static final int LEAST = 120;
    /** How often it is asked whether a ship sets out (ticks), and how long after the last one left before the next may. */
    public static final int TRY_EVERY = 400;
    public static final int AGAIN_COOL = 12000;
    public static final int AGAIN_HOT = 6000;
    /** The most landings under way in a world at once: ships with whole crews are the dearest thing on the sea. */
    public static final int MOST = 2;
    /** How long each part may take before it is given up (ticks): coming in, setting everybody ashore, falling in, going back aboard. */
    public static final int SAILS_IN = 2400;
    public static final int FILES_OFF = 1200;
    public static final int FALLS_IN = 240;
    public static final int GOES_BACK = 2400;
    /** The longest they stay ashore (ticks), and how long they search one place before they march on to the next. */
    public static final int STAYS = 9600;
    public static final int SEARCHES = 700;
    /** A squad: this many, its leader with them. */
    public static final int SQUAD = 4;

    /** Where a landing stands. */
    public enum Phase { LOOKING, COMING, LOWERING, FILING, ASHORE, RETURNING, LEAVING, OVER }

    /** What the heat gauge tells its player of the ship sent for them. */
    public static final int NONE = 0;
    public static final int SIGHTED = 1;
    public static final int ASHORE = 2;
    /** Added to it while ships lie off the shore for them, and while their guns are about to shell it, or do. */
    public static final int RINGED = 4;
    public static final int SHELLED = 8;

    private LandingRules() {
    }

    /** The chance a try that a ship sets out at {@code heat} (0 to WantedRules.MOST). */
    public static double chance(int heat) {
        if (heat < LEAST) {
            return 0.0;
        }
        double h = Math.min(1.0, heat / (double) com.hexhaki.piece.wanted.WantedRules.MOST);
        return 0.03 + 0.34 * Math.pow(h, 1.5);
    }

    /** How long after one landing before the next (ticks): the hotter the sooner. */
    public static int again(int heat) {
        double h = Math.max(0.0, Math.min(1.0, heat / (double) com.hexhaki.piece.wanted.WantedRules.MOST));
        return (int) Math.round(AGAIN_COOL + (AGAIN_HOT - AGAIN_COOL) * h);
    }

    /** The ship by the level (1 to 5): a cutter, a brig, the flagship (her hull's tier). */
    public static int tier(int level) {
        return level <= 2 ? 1 : level <= 4 ? 2 : 3;
    }

    /** How many march ashore at {@code level}, besides the crew who stay aboard. */
    public static int party(int level) {
        return new int[] {0, 2, 3, 3, 5, 7}[Math.max(0, Math.min(5, level))];
    }

    /**
     * Who sails her there, by her hull's tier: her helmsman, an officer and a hand or two. She is no man-of-war on this errand, and those
     * she sets ashore stay in her hold until her gangway is down: at sea there is hardly anybody to be moved with her deck.
     */
    public static int hands(int tier) {
        return tier <= 1 ? 2 : 4;
    }

    /** How far under her deck one stands out of sight in her hold (blocks), and how far in from the foot of her stairs they wait. */
    public static final double BELOW = 1.9;
    public static final double WAITS_IN = 2.5;

    /** The rank of the {@code i}th of the party: each squad's leader an officer, the first a captain from the fourth level on. */
    public static int rank(int level, int i) {
        if (i % SQUAD != 0) {
            return 0;
        }
        return i == 0 && level >= 4 ? 2 : level >= 2 ? 1 : 0;
    }

    /** What the gauge shows for {@code phase}. */
    public static int shown(Phase phase) {
        return switch (phase) {
            case COMING, LOWERING, FILING -> SIGHTED;
            case ASHORE -> ASHORE;
            default -> NONE;
        };
    }
}
