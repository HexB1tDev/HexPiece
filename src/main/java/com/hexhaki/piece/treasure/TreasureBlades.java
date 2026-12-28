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
package com.hexhaki.piece.treasure;

import com.hexhaki.piece.npc.WarlordRules;
import com.hexhaki.piece.sword.Katana;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * Which blade lies in which chest, pure: a chest holds the blades of its own rank (fleet/ChestArt's five: common to mythical; a blade's is
 * {@link Katana#rank}), but the two highest are treasure of a lifetime: even in a chest of that rank most blades are rare ones ({@link #HIGH}).
 * Those the warlords guard (npc/WarlordRules: Yoru, the Kanabo, Murakumogiri, Yakuza Kasen, Dragonbone) are won from them alone. Napoleon is
 * in no chest: he is born on the head of the Soru Soru no Mi's eater and lives nowhere else (server/NapoleonServer).
 * <ul>
 *   <li>A sunk ship's chest ({@link #CARGO}, fleet/CrateLoot): likelier the finer the chest is.</li>
 *   <li>A buried chest ({@link #BURIED}): beside its Devil Fruit.</li>
 *   <li>A legendary beast's chest and a vault's ({@link #beast}): a rare one at the least.</li>
 *   <li>A warlord's chest without the blade he guards ({@link #LORD}).</li>
 * </ul>
 */
public final class TreasureBlades {
    /** The chance (percent) of a blade in a sunk ship's chest and beside a buried fruit, by the chest's rank (common to mythical). */
    public static final int[] CARGO = {12, 16, 22, 35, 50};
    public static final int[] BURIED = {25, 30, 35, 45, 60};
    /** The chance (percent) of a blade beside a beaten warlord's riches when the one he guards is not among them. */
    public static final int[] LORD = {0, 0, 10, 15, 20};
    /** Of a hundred blades in a legendary chest, a mythical one, and a legendary beast's or a vault's: how many are mythical, how many legendary; the others are rare. */
    static final int[][] HIGH = {{0, 15}, {5, 25}, {8, 37}};
    static final int RARE = 2;
    static final int LEGENDARY = 3;
    static final int MYTHICAL = 4;

    private TreasureBlades() {
    }

    /** Whether {@code blade} is ever found in a chest: not Napoleon, nor those the warlords guard ({@link WarlordRules.Who#guards}). */
    public static boolean found(Katana blade) {
        return blade != Katana.NAPOLEON && WarlordRules.Who.guards(blade) == null;
    }

    /** The rank of the chests {@code blade} is found in (0 common to 4 mythical). */
    public static int rank(Katana blade) {
        return blade.rank();
    }

    /** The blades a chest of {@code rank} may hold. */
    public static List<Katana> of(int rank) {
        List<Katana> out = new ArrayList<>();
        for (Katana blade : Katana.values()) {
            if (found(blade) && rank(blade) == rank) {
                out.add(blade);
            }
        }
        return out;
    }

    /** One of a chest of {@code rank}'s blades, each of its rank as likely as the next. */
    public static Katana pick(int rank, IntUnaryOperator rand) {
        int r = Math.max(0, Math.min(MYTHICAL, rank));
        return any(r < LEGENDARY ? r : high(HIGH[r - LEGENDARY], rand), rand);
    }

    private static int high(int[] odds, IntUnaryOperator rand) {
        int roll = rand.applyAsInt(100);
        return roll < odds[0] ? MYTHICAL : roll < odds[0] + odds[1] ? LEGENDARY : RARE;
    }

    private static Katana any(int rank, IntUnaryOperator rand) {
        List<Katana> open = of(rank);
        return open.get(rand.applyAsInt(open.size()));
    }

    /** The blade in a chest of {@code rank} whose chances by rank are {@code chances} ({@link #CARGO}, {@link #BURIED}); null: none. */
    public static Katana draw(int[] chances, int rank, IntUnaryOperator rand) {
        int r = Math.max(0, Math.min(MYTHICAL, rank));
        return rand.applyAsInt(100) < chances[r] ? pick(r, rand) : null;
    }

    /** The blade a legendary beast guarded. */
    public static Katana beast(IntUnaryOperator rand) {
        return any(high(HIGH[2], rand), rand);
    }

    /** {@code blade}'s item id. */
    public static String item(Katana blade) {
        return "hexhaki:" + (blade == Katana.NAPOLEON ? "napoleon" : "katana_" + blade.key());
    }

    /** Where {@code blade} is found, for its tooltip; null for one in no chest. */
    public static String where(Katana blade) {
        WarlordRules.Who lord = WarlordRules.Who.guards(blade);
        if (lord != null) {
            return "Guarded by " + lord.label + ", in the stronghold the map marks";
        }
        if (!found(blade)) {
            return null;
        }
        int rank = rank(blade);
        String chests = com.hexhaki.piece.FruitRanks.Rank.values()[rank].label.toLowerCase(java.util.Locale.ROOT) + " chests";
        return rank >= LEGENDARY ? (rank == MYTHICAL ? "Once in a lifetime: in " : "Very seldom: in ") + chests + ", vaults and the hoards of legendary beasts"
            : "In " + chests + ": cargo, ruins and buried treasure";
    }
}
