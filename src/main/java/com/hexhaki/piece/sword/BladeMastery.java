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
package com.hexhaki.piece.sword;

/**
 * Each blade's own mastery (6.7.4; pure, tested in {@code SwordTests}). A wielder learns every blade apart: each cut landed with it and
 * each foe it fells adds to that blade's experience alone, kept for good (server/BladeServer). Its levels, 0 to {@link #MAX}, cut
 * harder with it ({@link #damage}) and open its powers in turn: the flying slash (a Kanabo's Thunder Bagua) at {@link #SLASH}, the
 * blade's own character ({@link BladeTrait}) at {@link #TRAIT}, a katana's WiFi Haki at {@link #WIFI}, the character at full strength at
 * {@link #MAX}. A finer blade asks more of its wielder ({@link #factor}). Napoleon, the Soru fruit's own blade, opens everything from
 * the start; his mastery still sharpens his cuts.
 *
 * <p>{@link #latest} is the client's copy (network/S2CBlades): plain data, each blade's experience by its ordinal.
 */
public final class BladeMastery {
    /** The top level. */
    public static final int MAX = 10;
    /** The level the flying slash opens at (with Armament on; a Kanabo's Thunder Bagua). */
    public static final int SLASH = 3;
    /** The level the blade's own character wakes at. */
    public static final int TRAIT = 5;
    /** The level WiFi Haki opens at, for a katana alone ({@link #wifi}; the Conqueror's Haki still needed). */
    public static final int WIFI = 8;
    /** Damage added a level. */
    public static final float PER_LEVEL = 0.02F;
    /** Experience for the first level of a plain blade; the n-th level costs n times as much. */
    public static final int STEP = 150;
    /** The most experience a cut gives, and a fallen foe. */
    public static final int HIT_MOST = 6;
    public static final int KILL_LEAST = 8;
    public static final int KILL_MOST = 250;

    /** The level names, 0 to {@link #MAX}. */
    static final String[] RANKS = {"Stranger", "Acquainted", "Familiar", "Trusted", "Steady", "Bonded", "Practised", "Seasoned",
        "Kindred", "Masterful", "One with the blade"};

    /** The client's copy: each blade's experience by its ordinal (none until the server's first word). */
    public static volatile int[] latest = new int[0];

    private BladeMastery() {
    }

    /** How much more a finer blade asks: a plain blade 1, the supreme grade 1.7. */
    public static double factor(Katana katana) {
        return switch (katana.learnt()) {
            case WAZAMONO -> 1.0;
            case RYO_WAZAMONO -> 1.2;
            case O_WAZAMONO -> 1.4;
            case SAIJO_O_WAZAMONO -> 1.7;
        };
    }

    /** Experience {@code katana} needs in all to reach {@code level}. */
    public static int need(Katana katana, int level) {
        int l = Math.max(0, Math.min(MAX, level));
        return (int) Math.round(STEP * (l * (l + 1) / 2.0) * factor(katana));
    }

    /** The level {@code xp} reaches with {@code katana}. */
    public static int level(Katana katana, int xp) {
        int level = 0;
        while (level < MAX && xp >= need(katana, level + 1)) {
            level++;
        }
        return level;
    }

    /** How far into its level {@code xp} is (0 to 1; 1 at the top). */
    public static float progress(Katana katana, int xp) {
        int level = level(katana, xp);
        if (level >= MAX) {
            return 1.0F;
        }
        int from = need(katana, level);
        int to = need(katana, level + 1);
        return Math.max(0.0F, Math.min(1.0F, (xp - from) / (float) Math.max(1, to - from)));
    }

    /** The level's name. */
    public static String rank(int level) {
        return RANKS[Math.max(0, Math.min(MAX, level))];
    }

    /** How much harder the blade cuts at {@code level}. */
    public static float damage(int level) {
        return 1.0F + PER_LEVEL * Math.max(0, Math.min(MAX, level));
    }

    /** Experience for a cut of {@code damage} landed. */
    public static int hit(float damage) {
        return Math.max(1, Math.min(HIT_MOST, 1 + Math.round(damage / 5.0F)));
    }

    /** Experience for felling a foe of {@code maxHealth}. */
    public static int kill(float maxHealth) {
        return Math.max(KILL_LEAST, Math.min(KILL_MOST, KILL_LEAST + Math.round(maxHealth / 10.0F)));
    }

    /** Whether WiFi Haki answers to {@code katana}: a katana's power, never a saber's, a Kanabo's, a naginata's or Yoru's. */
    public static boolean wifi(Katana katana) {
        return katana != null && katana.category() == Katana.Category.KATANA;
    }

    /** Whether {@code katana} at {@code level} has reached {@code gate} ({@link #SLASH}, {@link #TRAIT}, {@link #WIFI}, {@link #MAX}). */
    public static boolean open(Katana katana, int level, int gate) {
        return (gate != WIFI || wifi(katana)) && (katana == Katana.NAPOLEON || level >= gate);
    }

    /** What reaching {@code level} with {@code katana} brings, as a line ("" for a level that only sharpens it). */
    public static String opens(Katana katana, int level) {
        BladeTrait trait = BladeTrait.of(katana);
        return switch (level) {
            case SLASH -> katana.category() == Katana.Category.MACE ? "Thunder Bagua" : "its flying slash";
            case TRAIT -> trait == BladeTrait.PLAIN ? "" : "its character, " + trait.label;
            case WIFI -> wifi(katana) ? "WiFi Haki" : "";
            case MAX -> trait == BladeTrait.PLAIN ? "" : trait.label + " at full strength";
            default -> "";
        };
    }

    /** The next level that opens something for {@code katana}, above {@code level} ({@code MAX + 1} when none is left). */
    public static int nextGate(Katana katana, int level) {
        for (int gate : new int[] {SLASH, TRAIT, WIFI, MAX}) {
            if (level < gate && !opens(katana, gate).isEmpty()) {
                return gate;
            }
        }
        return MAX + 1;
    }

    /** The client's experience with {@code katana} (0 before the server's first word). */
    public static int xp(Katana katana) {
        int[] all = latest;
        return katana != null && katana.ordinal() < all.length ? all[katana.ordinal()] : 0;
    }
}
