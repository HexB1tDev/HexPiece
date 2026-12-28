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

import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressRules;
import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import java.util.ArrayList;
import java.util.List;

/**
 * Every title there is, from the quests that give them (quest/QuestBook), each in the metal its quest is worth, and from the Legend ranks of a
 * Haki ({@link #RISES}): the log's Legend page lists
 * them all, won or not, and the one worn stands over its owner's name in that metal (client/NameTitlesClient). Pure.
 */
public final class Titles {
    /** How hard a title was to come by: its colour, and the least XP its quest gives. */
    public enum Metal {
        BRONZE(0xFFD09A6A, 0), SILVER(0xFFD5DEE8, 9_000), GOLD(0xFFFFD257, 20_000), CRIMSON(0xFFFF5470, 40_000),
        LEGEND(0xFFC79BFF, 100_000);

        public final int colour;
        final long worth;

        Metal(int colour, long worth) {
            this.colour = colour;
            this.worth = worth;
        }
    }

    /** A title: its words, how it is won, and its metal. */
    public record Title(String name, String how, String quest, Metal metal) {
    }

    /** A title won with a Haki's Legend rank. */
    public record Rise(Attribute haki, int rank, String name, Metal metal) {
        String how() {
            return this.haki.display + " Haki brought to Legend " + ProgressRules.numeral(this.rank) + ".";
        }
    }

    public static final List<Rise> RISES = List.of(
        new Rise(Attribute.ARMAMENT, 1, "Black Iron", Metal.GOLD), new Rise(Attribute.ARMAMENT, 5, "The Unbroken Arm", Metal.CRIMSON),
        new Rise(Attribute.ARMAMENT, 10, "Fist of an Age", Metal.LEGEND),
        new Rise(Attribute.VISUAL, 1, "Eye of the Storm", Metal.GOLD), new Rise(Attribute.VISUAL, 5, "Seer of Tomorrow", Metal.CRIMSON),
        new Rise(Attribute.VISUAL, 10, "The Unblinking", Metal.LEGEND),
        new Rise(Attribute.CONQUEROR, 1, "Born to the Crown", Metal.GOLD), new Rise(Attribute.CONQUEROR, 5, "A Will Above Kings", Metal.CRIMSON),
        new Rise(Attribute.CONQUEROR, 10, "The Sky's Own Will", Metal.LEGEND));

    /** The title {@code haki}'s Legend rank {@code legend} has won, the greatest (null none). */
    public static Rise rise(Attribute haki, int legend) {
        Rise best = null;
        for (Rise r : RISES) {
            best = r.haki() == haki && legend >= r.rank() ? r : best;
        }
        return best;
    }

    private Titles() {
    }

    /** All of them, the greatest first: made once, the quests never change. */
    private static List<Title> all;

    public static List<Title> all() {
        List<Title> made = all;
        if (made == null) {
            all = made = List.copyOf(sorted());
        }
        return made;
    }

    private static List<Title> sorted() {
        List<Title> out = new ArrayList<>();
        for (QuestDef q : QuestBook.all()) {
            if (!q.reward().title().isEmpty()) {
                out.add(new Title(q.reward().title().replace(",", ""), q.about(), q.id(), metal(q)));
            }
        }
        for (Rise r : RISES) {
            out.add(new Title(r.name(), r.how(), "", r.metal()));
        }
        out.sort(java.util.Comparator.comparing((Title t) -> -t.metal().ordinal()).thenComparing(Title::name));
        return out;
    }

    static Metal metal(QuestDef q) {
        Metal best = Metal.BRONZE;
        for (Metal m : Metal.values()) {
            best = q.reward().xp() >= m.worth ? m : best;
        }
        return best;
    }

    /** The metal {@code title} is written in (bronze for one no quest gives any more). */
    public static Metal of(String title) {
        return METALS.computeIfAbsent(title, name -> {
            for (QuestDef q : QuestBook.all()) {
                if (name.equals(q.reward().title().replace(",", ""))) {
                    return metal(q);
                }
            }
            for (Rise r : RISES) {
                if (name.equals(r.name())) {
                    return r.metal();
                }
            }
            return Metal.BRONZE;
        });
    }

    /** Asked for by every title drawn, every frame; no more of them than there are names a player could be told to wear. */
    private static final java.util.Map<String, Metal> METALS = new java.util.LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(java.util.Map.Entry<String, Metal> eldest) {
            return this.size() > 256;
        }
    };

    /** The colour of {@code title}'s metal. */
    public static int colour(String title) {
        return of(title).colour;
    }
}
