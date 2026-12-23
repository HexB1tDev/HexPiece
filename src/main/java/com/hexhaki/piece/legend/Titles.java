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

import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import java.util.ArrayList;
import java.util.List;

/**
 * Every title there is, from the quests that give them (quest/QuestBook), each in the metal its quest is worth: the log's Legend page lists
 * them all, won or not, and the one worn stands over its owner's name in that metal (client/NameTitlesClient). Pure.
 */
public final class Titles {
    /** How hard a title was to come by: its colour, and the least XP its quest gives. */
    public enum Metal {
        BRONZE(0xFFD09A6A, 0), SILVER(0xFFD5DEE8, 9_000), GOLD(0xFFFFD257, 20_000), CRIMSON(0xFFFF5470, 40_000);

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

    private Titles() {
    }

    /** All of them, the greatest first. */
    public static List<Title> all() {
        List<Title> out = new ArrayList<>();
        for (QuestDef q : QuestBook.all()) {
            if (!q.reward().title().isEmpty()) {
                out.add(new Title(q.reward().title().replace(",", ""), q.about(), q.id(), metal(q)));
            }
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

    /** What {@code title} is written in: its metal's colour (bronze for one no quest gives any more). */
    public static int colour(String title) {
        for (QuestDef q : QuestBook.all()) {
            if (title.equals(q.reward().title().replace(",", ""))) {
                return metal(q).colour;
            }
        }
        return Metal.BRONZE.colour;
    }
}
