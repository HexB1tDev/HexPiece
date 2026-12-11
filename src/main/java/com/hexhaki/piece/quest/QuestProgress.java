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

import java.util.List;
import java.util.Set;

/**
 * The owner's Progression list, phase 2: how a deed moves a quest on (pure, so it is tested as server/Quests runs it): each objective
 * that counts the deed and is not yet met takes it (its count added, never past its own; a distinct objective counts a detail it has
 * not seen, at most {@link #DISTINCT_MOST} remembered); the quest is done once every objective is met.
 */
public final class QuestProgress {
    /** The most different details a distinct objective remembers (its count is never above this). */
    public static final int DISTINCT_MOST = 64;

    private QuestProgress() {
    }

    /**
     * {@code count} of {@code deed} ({@code detail}) on quest {@code q}, whose objectives' counts are {@code c} and the details each
     * distinct one has seen {@code seen} (both changed here); true if any objective moved.
     */
    public static boolean advance(QuestDef q, int[] c, List<Set<String>> seen, Deed deed, String detail, int count) {
        if (count <= 0) {
            return false;
        }
        boolean moved = false;
        for (int k = 0; k < q.objectives().size() && k < c.length; k++) {
            QuestDef.Objective o = q.objectives().get(k);
            if (!o.counts(deed, detail) || c[k] >= o.count()) {
                continue;
            }
            if (o.distinct()) {
                Set<String> s = seen.get(k);
                if (detail == null || s.size() >= DISTINCT_MOST || !s.add(detail)) {
                    continue;
                }
                c[k] = Math.min(o.count(), s.size());
            } else if (o.reach()) {
                if (count <= c[k]) {
                    continue; // where it stands now is no higher
                }
                c[k] = Math.min(o.count(), count);
            } else {
                c[k] = (int) Math.min(o.count(), (long) c[k] + count);
            }
            moved = true;
        }
        return moved;
    }

    /** Whether every objective of {@code q} is met by {@code c}. */
    public static boolean complete(QuestDef q, int[] c) {
        for (int k = 0; k < q.objectives().size(); k++) {
            if (k >= c.length || c[k] < q.objectives().get(k).count()) {
                return false;
            }
        }
        return true;
    }
}
