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
package com.hexhaki.piece.chat;

import com.hexhaki.piece.FruitRanks.Rank;
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.treasure.TreasureMapItem;

/**
 * The little tag beside a name: how rare a thing is, by the fruits' five ranks, or what rank a pirate holds. Each is a plate with the word on
 * it, a picture in a font of its own (tools/rank_tags.py: assets/hexhaki/font/tags.json), so that it stands in any text.
 */
public final class RankTag {
    /** The font, and its first plate's character: a private one, which no language writes. */
    public static final String FONT = "tags";
    static final char FIRST = '\uE800';
    /** The plate before the name of a weapon of the lost age (ancient/AncientGun). */
    public static final String ANCIENT = "\uE808";
    /** The first pirate rank's, a grunt's; the rest follow (PieceRules' titles, to the King of the Pirates). */
    static final char PIRATES = '\uE810';
    static final int TITLES = 8;

    private RankTag() {
    }

    /** {@code rank}'s plate, a character of {@link #FONT}. */
    public static String of(Rank rank) {
        return String.valueOf((char) (FIRST + rank.ordinal()));
    }

    /** The plate of a pirate of {@code rank} (0 to 7). */
    public static String pirate(int rank) {
        return String.valueOf((char) (PIRATES + Math.max(0, Math.min(TITLES - 1, rank))));
    }

    /** Whether {@code c} is one of these plates, which stands in this font and its own colours. */
    public static boolean is(char c) {
        return c >= FIRST && c < FIRST + Rank.values().length || c == ANCIENT.charAt(0) || c >= PIRATES && c < PIRATES + TITLES;
    }

    /**
     * The one plate behind {@code name}, an item's as it is read, for its {@code rank}, or null for none: a name never has two, so one that
     * holds a plate already, or says the rank in words ("Mythical Treasure Map"), gets no other.
     */
    public static String behind(String name, Rank rank) {
        if (rank == null) {
            return null;
        }
        for (int i = 0; i < name.length(); i++) {
            if (is(name.charAt(i))) {
                return null;
            }
        }
        for (Rank any : Rank.values()) {
            if ((" " + name.toLowerCase(java.util.Locale.ROOT) + " ").contains(" " + any.label.toLowerCase(java.util.Locale.ROOT) + " ")) {
                return null;
            }
        }
        return of(rank);
    }

    /** How rare the item {@code id} ("hexhaki:...") is by its name alone, or null for one that has no rank, or that knows it better itself. */
    public static Rank rank(String id) {
        if (id == null || !id.startsWith("hexhaki:")) {
            return null;
        }
        Jewel jewel = Jewel.of(id);
        if (jewel != null) {
            return jewel.rank;
        }
        String name = id.substring(8);
        if (name.equals(com.hexhaki.piece.buster.BusterRules.ITEM)) {
            return Rank.MYTHICAL;
        }
        if (name.equals(com.hexhaki.piece.find.FindRules.CUFFS) || name.equals(com.hexhaki.piece.find.FindRules.DIAL)) {
            return Rank.LEGENDARY;
        }
        if (name.equals(com.hexhaki.piece.find.FindRules.CARD) || name.equals(com.hexhaki.piece.find.FindRules.POSE)) {
            return Rank.RARE;
        }
        for (int k = 0; k < TreasureMapItem.IDS.length; k++) {
            if (TreasureMapItem.IDS[k].equals(name)) {
                return Rank.values()[k];
            }
        }
        for (com.hexhaki.piece.gun.Gun gun : com.hexhaki.piece.gun.Gun.values()) {
            if (gun.rank() >= 0 && name.equals("gun_" + gun.key())) {
                return Rank.values()[gun.rank()];
            }
        }
        return name.startsWith("relic_") || name.equals("magical_root") ? Rank.LEGENDARY : null;
    }
}
