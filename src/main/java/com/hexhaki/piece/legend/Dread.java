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
package com.hexhaki.piece.legend;

import com.hexhaki.piece.npc.WarlordRules;
import com.hexhaki.piece.progress.ProgressRules;
import java.util.ArrayList;
import java.util.List;

/**
 * The Dread: the harder versions of the seven great foes (the Kraken, Pyrrhax and the five warlords), for whoever has beaten every one of
 * them once. A player picks how deep their Dread goes on the log's Legend page; the foe they wake comes at that depth: more health, harder
 * blows, shorter rests, stars called down on everyone who fights it from the second depth on, and more to win. A depth opens once
 * {@link #OPENS} different foes were beaten at the one before. Whatever sea a dread foe stands in, it is as strong as the farthest one
 * makes it. Pure; server/LegendServer keeps what each player has beaten, server/Dreadfall calls the stars.
 */
public final class Dread {
    /** How deep it goes, and how many different foes beaten at one depth open the next. */
    public static final int DEEPEST = 5;
    public static final int OPENS = 3;

    /** By depth (0: a foe as it always is): health, blows, the rests between its moves, and its worth in Hexes. */
    static final double[] HEALTH = {1.0, 1.4, 1.8, 2.3, 3.0, 4.0};
    static final double[] BLOW = {1.0, 1.4, 2.0, 2.8, 3.8, 5.0};
    static final double[] REST = {1.0, 0.9, 0.8, 0.7, 0.6, 0.5};
    static final int[] HEXES = {0, 4_000, 8_000, 14_000, 22_000, 35_000};
    /** The share of the level they are at that each who fought it gains on top of a legend's own XP. */
    static final double[] SHARE = {0.0, 0.5, 0.8, 1.2, 1.8, 2.6};
    /** The stars: ticks from one fall to the next, how many for each who fights it, and one's blow at the first depth's strength. */
    static final int[] FALL_EVERY = {0, 0, 260, 220, 180, 140};
    static final int[] FALL_STARS = {0, 0, 1, 2, 3, 4};
    static final double FALL_BLOW = 90.0;
    /** The least a dread warlord has and strikes with, before the depth: the weakest of them stands with the strongest. */
    static final double WARLORD_HEALTH = 15_000.0;
    static final double WARLORD_BLOW = 170.0;
    /** From this depth a chest always holds a Magical Root. */
    public static final int ROOT = 3;

    /** What a player reads the moment it opens to them. */
    public static final String OPENED = "you have beaten all seven great foes. They can now come back stronger, with better rewards: choose how strong on the log's Legend page (P)";

    private static final String[] NUMERALS = {"", "I", "II", "III", "IV", "V"};
    /** What burns round a foe at each depth, and what its name is written in. */
    static final int[] COLOURS = {0xFFFFFF, 0xB05CFF, 0xE043D0, 0xFF3D7A, 0xFF4A2E, 0xFFC23A};

    /** A foe the Dread takes: its key (the quests' "boss:kraken", "warlord:sojin"), its name, and the quest of its first fall. */
    public record Foe(String key, String label, String quest) {
    }

    private static final List<Foe> FOES = foes();

    private Dread() {
    }

    private static List<Foe> foes() {
        List<Foe> out = new ArrayList<>();
        out.add(new Foe("boss:kraken", "The Kraken", "lt_kraken"));
        out.add(new Foe("boss:dragon", "Pyrrhax", "lt_dragon"));
        for (WarlordRules.Who who : WarlordRules.Who.lords()) {
            out.add(new Foe("warlord:" + who.key, who.label, "lt_warlord_" + who.key));
        }
        return List.copyOf(out);
    }

    /** The seven, in the order their marks are kept in. */
    public static List<Foe> all() {
        return FOES;
    }

    /** Its place among them, -1 for anyone else. */
    public static int place(String key) {
        for (int i = 0; i < FOES.size(); i++) {
            if (FOES.get(i).key().equals(key)) {
                return i;
            }
        }
        return -1;
    }

    public static int clamp(int depth) {
        return Math.max(0, Math.min(DEEPEST, depth));
    }

    /**
     * The deepest a player may go: 0 until every foe has been beaten once ({@code first}: a bit for each), then one deeper than the last
     * depth at which {@link #OPENS} different foes fell. {@code beaten}: the foes beaten at each depth from the first on.
     */
    public static int open(int first, int[] beaten) {
        if (Integer.bitCount(first & (1 << FOES.size()) - 1) < FOES.size()) {
            return 0;
        }
        int depth = 1;
        while (depth < DEEPEST && Integer.bitCount(at(beaten, depth)) >= OPENS) {
            depth++;
        }
        return depth;
    }

    /** The foes beaten at {@code depth}. */
    public static int at(int[] beaten, int depth) {
        return depth >= 1 && depth <= beaten.length ? beaten[depth - 1] : 0;
    }

    /**
     * {@code beaten} with foe {@code place} beaten at {@code depth} by someone who may go {@code open} deep: it counts at that depth, or at
     * the deepest they had opened when the foe was woken deeper by someone else. None of it counts for whoever has not opened the first.
     */
    public static int[] mark(int[] beaten, int place, int depth, int open) {
        int[] out = java.util.Arrays.copyOf(beaten, DEEPEST);
        int counts = Math.min(clamp(depth), open);
        if (counts >= 1 && place >= 0 && place < FOES.size()) {
            out[counts - 1] |= 1 << place;
        }
        return out;
    }

    // ---------------------------------------------------------------------------------------------------------------- what it does

    public static double health(int depth) {
        return HEALTH[clamp(depth)];
    }

    public static double blow(int depth) {
        return BLOW[clamp(depth)];
    }

    /** {@code ticks} of rest as short as {@code depth} makes them. */
    public static int rest(int ticks, int depth) {
        return (int) Math.round(ticks * REST[clamp(depth)]);
    }

    public static int hexes(int depth) {
        return HEXES[clamp(depth)];
    }

    /** What each who fought it gains on top of a legend's own XP, at level {@code level}. */
    public static double xp(int depth, int level) {
        return SHARE[clamp(depth)] * ProgressRules.toNext(level);
    }

    /** A warlord's health and the strength of his blows at {@code depth}. */
    public static double warlordHealth(double own, int depth) {
        return clamp(depth) == 0 ? own : Math.max(own, WARLORD_HEALTH) * health(depth);
    }

    public static double warlordBlow(double own, int depth) {
        return clamp(depth) == 0 ? own : Math.max(own, WARLORD_BLOW) * blow(depth);
    }

    /** Ticks from one fall of stars to the next (0: none fall), the stars for each who fights it, and what one does. */
    public static int fallEvery(int depth) {
        return FALL_EVERY[clamp(depth)];
    }

    public static int fallStars(int depth) {
        return FALL_STARS[clamp(depth)];
    }

    public static double fallBlow(int depth) {
        return clamp(depth) == 0 ? 0.0 : FALL_BLOW * blow(depth);
    }

    // ---------------------------------------------------------------------------------------------------------------- how it reads

    /** "Dread III"; "" for a foe as it always is. */
    public static String label(int depth) {
        return clamp(depth) == 0 ? "" : "Dread " + NUMERALS[clamp(depth)];
    }

    public static String numeral(int depth) {
        return NUMERALS[clamp(depth)];
    }

    public static int colour(int depth) {
        return COLOURS[clamp(depth)];
    }

    /** What stands under its name as it comes: its depth before the title it always has. */
    public static String title(int depth, String own) {
        return clamp(depth) == 0 ? own : label(depth).toUpperCase(java.util.Locale.ROOT) + "  \u2022  " + own;
    }

    /** How it works, in four steps (the Legend page). */
    public static final List<String> HOW = List.of("Beat each of the seven great foes once. That opens Dread I.",
        "Pick a Dread in the list, press Set: the next great foe you fight comes that strong.",
        "Beat " + OPENS + " different ones at one Dread to open the next, up to V.",
        "Too hard? Turn it off here: they are as they always were.");

    /** What a foe has at a depth, in lines. */
    public static List<String> gets(int depth) {
        int d = clamp(depth);
        List<String> out = new ArrayList<>();
        if (d == 0) {
            return out;
        }
        out.add(times(health(d)) + " health");
        out.add(times(blow(d)) + " damage");
        out.add("Attacks " + Math.round((1.0 / REST[d] - 1.0) * 100) + "% faster");
        if (fallEvery(d) > 0) {
            out.add(fallStars(d) + (fallStars(d) == 1 ? " falling star" : " falling stars") + " every " + fallEvery(d) / 20 + " s");
        }
        return out;
    }

    /** What beating one there gives everyone who fought it, in lines. */
    public static List<String> gives(int depth) {
        int d = clamp(depth);
        List<String> out = new ArrayList<>();
        if (d == 0) {
            return out;
        }
        out.add("+" + com.hexhaki.piece.hexes.HexRules.say(hexes(d)));
        out.add("+" + Math.round(SHARE[d] * 100) + "% of a level");
        out.add(Math.round(Crest.chance(d, 0) * 100) + "% for a head effect");
        if (d >= ROOT) {
            out.add("A Magical Root");
        }
        return out;
    }

    private static String times(double v) {
        return (v == Math.rint(v) ? String.valueOf((int) v) : String.valueOf(v)) + "x";
    }
}
