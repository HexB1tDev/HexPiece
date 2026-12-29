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
package com.hexhaki.piece.quest;

import com.hexhaki.piece.quest.QuestDef.Category;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * A town's quest board (pure): the only place a quest is taken from. Every town's board has papers of its own, the same for whoever reads
 * it: {@link #JOBS} jobs, new each day, and {@link #CONTRACTS} contracts, new each week, less what does not suit the reader, for which the
 * next paper that does is read instead. Beside them hangs every training of the reader's level. A paper torn off stays with its taker until
 * it is done or given up, whatever hangs there by then; what is done is not given out again anywhere before its day or its week is over.
 */
public final class Board {
    public static final int JOBS = 5;
    public static final int CONTRACTS = 4;
    /** The jobs and contracts one player carries at a time; training is not counted. */
    public static final int CARRY = 5;
    /** How near a board one stands to take a paper from it (blocks). */
    public static final double REACH = 8.0;
    /** The most papers of one kind (combat, naval, ...) among a board's jobs, and among its contracts. */
    static final int ALIKE = 2;

    /** What a paper is to its reader. */
    public enum State {
        /** To be taken. */
        FREE,
        /** Carried already. */
        TAKEN,
        /** Done, until its day or its week is over. */
        DONE,
        /** Not for the reader now: wanted on this island, only pirates' work is given to them. */
        SHUT
    }

    /** A paper on the board. */
    public record Paper(String id, State state) {
        public QuestDef quest() {
            return QuestBook.get(this.id);
        }
    }

    private Board() {
    }

    /** The jobs on the board of {@code town} on {@code day}, as {@code who} reads it. */
    public static List<String> jobs(long town, long day, Dailies.Who who) {
        return draw(Dailies.ALL, town * 0x9E3779B97F4A7C15L ^ day * 0xC2B2AE3D27D4EB4FL, JOBS, who);
    }

    /** The contracts on the board of {@code town} in {@code week}, as {@code who} reads it. */
    public static List<String> contracts(long town, long week, Dailies.Who who) {
        return draw(Contracts.ALL, town * 0xD6E8FEB86659FD93L ^ week * 0xA0761D6478BD642FL, CONTRACTS, who);
    }

    /** The first {@code n} that suit, in an order of the board's own, no more than {@link #ALIKE} of a kind while there are others. */
    private static List<String> draw(List<Dailies.Template> of, long seed, int n, Dailies.Who who) {
        List<Dailies.Template> order = new ArrayList<>(of);
        Collections.shuffle(order, new Random(seed));
        List<String> out = new ArrayList<>();
        List<String> more = new ArrayList<>();
        Map<Category, Integer> kinds = new EnumMap<>(Category.class);
        for (Dailies.Template t : order) {
            if (!t.suits(who)) {
                continue;
            }
            if (kinds.merge(t.quest().category(), 1, Integer::sum) <= ALIKE) {
                out.add(t.quest().id());
            } else {
                more.add(t.quest().id());
            }
        }
        out.addAll(more);
        return List.copyOf(out.subList(0, Math.min(n, out.size())));
    }

    /** Whether {@code q} counts toward {@link #CARRY}. */
    public static boolean carried(QuestDef q) {
        return q.kind() == QuestDef.Kind.DAILY || q.kind() == QuestDef.Kind.FACTION;
    }
}
