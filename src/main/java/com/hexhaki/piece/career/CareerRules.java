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
package com.hexhaki.piece.career;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.PieceRules;
import java.util.ArrayList;
import java.util.List;

/**
 * How a pirate and a Marine rise (pure). A rank takes its bounty or honor (PieceRules' tables) and, from the fifth on, deeds: captains of
 * the other side beaten, warlords beaten, islands held. A name is worth what it has done and what it holds: a bounty alone makes no Yonko,
 * and one whose islands are lost is a Warlord again until others are taken. The two ladders ask the same of both sides, each of the other.
 */
public final class CareerRules {
    /** What a rank can ask for beside its bounty or honor. */
    public enum Kind {
        CAPTAINS, WARLORDS, ISLANDS
    }

    /** So many of one kind. */
    public record Need(Kind kind, int count) {
        /** How many of them {@code deeds} has, no more than are asked for. */
        public int have(Deeds deeds) {
            return Math.min(this.count, switch (this.kind) {
                case CAPTAINS -> deeds.captains;
                case WARLORDS -> deeds.warlords;
                case ISLANDS -> deeds.islands;
            });
        }

        public boolean met(Deeds deeds) {
            return this.have(deeds) >= this.count;
        }
    }

    /** What a player has done: captains of the other side beaten, warlords beaten (each counted once), and the islands they hold now. */
    public record Deeds(int captains, int warlords, int islands) {
        public static final Deeds NONE = new Deeds(0, 0, 0);
        public static final Deeds ALL = new Deeds(99, 99, 99);
    }

    public static final int CAPTAIN_RANK = 4;
    public static final int WARLORD_RANK = 5;
    public static final int YONKO = 6;
    public static final int KING = 7;

    /** The rank from which someone beaten counts as a captain (PieceRules' tables: a Super-Nova, a Captain). */
    public static final int COUNTS_FROM = 4;
    /** How many captains the fifth rank asks for. */
    public static final int CAPTAINS = 3;

    private static final Need[][] PIRATE = {
        {}, {}, {}, {},
        {new Need(Kind.CAPTAINS, CAPTAINS)},
        {new Need(Kind.WARLORDS, 1)},
        {new Need(Kind.ISLANDS, 2)},
        {new Need(Kind.ISLANDS, 3), new Need(Kind.WARLORDS, 5)}};
    /** The Marines' own warlord is no foe of theirs: four are left to bring down. */
    private static final Need[][] MARINE = {
        {}, {}, {}, {},
        {new Need(Kind.CAPTAINS, CAPTAINS)},
        {new Need(Kind.WARLORDS, 1)},
        {new Need(Kind.ISLANDS, 2)},
        {new Need(Kind.ISLANDS, 3), new Need(Kind.WARLORDS, 4)}};

    /** Hexes paid once for each rank, the first time it is reached. */
    private static final long[] PURSE = {0L, 250L, 1_000L, 2_500L, 8_000L, 20_000L, 60_000L, 150_000L};

    /** What a warlord is worth in bounty or honor to each who fought them, for each of their own worth (npc/WarlordRules.Who.worth). */
    public static final long WARLORD_WORTH = 30_000_000L;
    /** What an admiral, or the commander the pirates send, is worth to each who fought them. */
    public static final long ADMIRAL_WORTH = 400_000_000L;

    private CareerRules() {
    }

    /** What {@code rank} asks for beside its bounty or honor. */
    public static List<Need> needs(Faction side, int rank) {
        Need[][] table = side == Faction.MARINE ? MARINE : side == Faction.PIRATE ? PIRATE : null;
        return table == null || rank < 0 || rank >= table.length ? List.of() : List.of(table[rank]);
    }

    /** The bounty or honor {@code rank} takes. */
    public static long from(Faction side, int rank) {
        return PieceRules.from(side, rank);
    }

    /** Whether {@code rank} itself is earned, whatever the ones below it ask. */
    public static boolean earned(Faction side, int rank, long renown, Deeds deeds) {
        if (renown < from(side, rank)) {
            return false;
        }
        for (Need need : needs(side, rank)) {
            if (!need.met(deeds)) {
                return false;
            }
        }
        return true;
    }

    /** The rank someone of {@code side} stands at: the last one before the first they have not earned (0 for a drifter). */
    public static int rank(Faction side, long renown, Deeds deeds) {
        if (!side.choice()) {
            return 0;
        }
        int rank = 0;
        while (rank + 1 < PieceRules.RANKS && earned(side, rank + 1, renown, deeds)) {
            rank++;
        }
        return rank;
    }

    /** What the next rank asks for, one line each: its text, how far along it is, whether it is done. */
    public record Step(String text, String count, double share, boolean done) {
    }

    /** The steps to the rank after {@code rank}: its bounty or honor, then its deeds (none at the top or for a drifter). */
    public static List<Step> steps(Faction side, int rank, long renown, Deeds deeds) {
        List<Step> out = new ArrayList<>();
        if (!side.choice() || rank + 1 >= PieceRules.RANKS) {
            return out;
        }
        long from = from(side, rank + 1);
        out.add(new Step(side == Faction.MARINE ? "Honor" : "Bounty", brief(Math.min(renown, from)) + " / " + brief(from),
            Math.min(1.0, renown / (double) from), renown >= from));
        for (Need need : needs(side, rank + 1)) {
            int have = need.have(deeds);
            out.add(new Step(words(side, need), have + " / " + need.count, have / (double) need.count, have >= need.count));
        }
        return out;
    }

    /** A deed in words. */
    static String words(Faction side, Need need) {
        boolean marine = side == Faction.MARINE;
        return switch (need.kind) {
            case CAPTAINS -> marine ? "Pirate captains brought down" : "Marine captains beaten";
            case WARLORDS -> marine ? "Pirate warlords brought down" : "Warlords beaten";
            case ISLANDS -> marine ? "Islands under your guard" : "Islands under your flag";
        };
    }

    /** What is said of a new rank, under its name. */
    public static String word(Faction side, int rank) {
        String[] words = side == Faction.MARINE
            ? new String[] {"", "The first stripe", "Men look to you now", "A ship's officer", "A ship and a crew to command", "The fleet knows your name",
                "One of the Marines' great powers", "All the seas' justice answers to you"}
            : new String[] {"", "The first poster", "Somebody has noticed", "The Marines keep a file on you", "The new age has your face on it",
                "Whole fleets give you room", "One of the great powers of the sea", "There is no one above you on any sea"};
        return words[Math.max(0, Math.min(words.length - 1, rank))];
    }

    /** "a Yonko", "the King Of The Pirates": the one of a kind goes by "the". */
    public static String called(Faction side, int rank) {
        String name = PieceRules.rankName(side, rank);
        return (rank >= KING ? "the " : "AEIOU".indexOf(name.charAt(0)) >= 0 ? "an " : "a ") + name;
    }

    /** 2,500,000,000 as "2.5B". */
    public static String brief(long n) {
        if (n >= 1_000_000_000L) {
            return trimmed(n / 1.0e9) + "B";
        }
        if (n >= 1_000_000L) {
            return trimmed(n / 1.0e6) + "M";
        }
        return n >= 1_000L ? trimmed(n / 1.0e3) + "K" : String.valueOf(n);
    }

    private static String trimmed(double v) {
        double down = Math.floor(v * 10.0 + 1.0e-6) / 10.0; // never rounded up to a sum that is not there yet
        return down == Math.floor(down) ? String.valueOf((long) down) : String.valueOf(down);
    }

    public static long purse(int rank) {
        return PURSE[Math.max(0, Math.min(PURSE.length - 1, rank))];
    }

    /** What the people of an island pay a lord of {@code rank}, as a share of their tax: a great name is paid more. */
    public static double tribute(int rank) {
        return rank >= KING ? 2.0 : rank >= YONKO ? 1.5 : 1.0;
    }
}
