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
 * Which blade lies in which chest, pure: a chest holds the blades of its own rank (fleet/ChestArt's five: common to mythical). A graded
 * katana's rank is its grade's (Wazamono common, Ryo Wazamono uncommon, O Wazamono rare, Saijo O Wazamono legendary); the blades set above
 * every grade (Gryphon, Yoru, the Kanabo, Murakumogiri, Yakuza Kasen) are mythical. Those the warlords guard (npc/WarlordRules: Yoru, the
 * Kanabo, Murakumogiri, Yakuza Kasen, Dragonbone) are won from them alone, so that Gryphon is the one mythical blade of the chests: one in
 * {@link #MYTHICALS} of a mythical chest's hundred, the others legendary. Napoleon is in no chest: he is born on the head of the Soru Soru
 * no Mi's eater and lives nowhere else (server/NapoleonServer).
 * <ul>
 *   <li>A sunk ship's chest ({@link #CARGO}, fleet/CrateLoot): likelier the finer the chest is.</li>
 *   <li>A buried chest ({@link #BURIED}): beside its Devil Fruit.</li>
 *   <li>A legendary beast's chest: always one, mythical or legendary ({@link #beast}).</li>
 * </ul>
 */
public final class TreasureBlades {
    /** The chance (percent) of a blade in a sunk ship's chest and beside a buried fruit, by the chest's rank (common to mythical). */
    public static final int[] CARGO = {12, 16, 22, 35, 50};
    public static final int[] BURIED = {25, 30, 35, 45, 60};
    /** Of the blades in mythical chests, how many in a hundred are mythical; the others are legendary. */
    public static final int MYTHICALS = 25;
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
        return blade.rare() ? MYTHICAL : blade.grade().rarity();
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

    /** One of a chest of {@code rank}'s blades, each as likely as the next; three in four in a mythical chest are legendary. */
    public static Katana pick(int rank, IntUnaryOperator rand) {
        int r = Math.max(0, Math.min(MYTHICAL, rank));
        List<Katana> open = of(r == MYTHICAL && rand.applyAsInt(100) >= MYTHICALS ? LEGENDARY : r);
        return open.get(rand.applyAsInt(open.size()));
    }

    /** The blade in a chest of {@code rank} whose chances by rank are {@code chances} ({@link #CARGO}, {@link #BURIED}); null: none. */
    public static Katana draw(int[] chances, int rank, IntUnaryOperator rand) {
        int r = Math.max(0, Math.min(MYTHICAL, rank));
        return rand.applyAsInt(100) < chances[r] ? pick(r, rand) : null;
    }

    /** The blade a legendary beast guarded. */
    public static Katana beast(IntUnaryOperator rand) {
        return pick(MYTHICAL, rand);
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
        return "In " + chests + (rank >= LEGENDARY ? " and those of legendary beasts" : ": cargo and buried treasure");
    }
}
