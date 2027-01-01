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
package com.hexhaki.piece.wanted;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.PieceRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * What a pirate's bounty was earned with since their last poster (pure, tested in WorldTests): so many of each kind of deed, so that the
 * poster can say what it is for and no bounty rises without a reason given (server/BountyPosters keeps and tells it).
 */
public final class BountyTally {
    /** Kinds of deed beside Marines beaten (those go by their rank, {@link #rank}). */
    public static final String WARLORD = "warlord";
    public static final String ADMIRAL = "admiral";
    public static final String HEAD = "head";
    public static final String FOLK = "folk";
    /** How many kinds a poster names; the rest are "and more". */
    static final int NAMED = 4;
    private static final String OLDER = "older deeds";

    /** So many of one kind of deed, and what they were worth in all (berries). */
    public record Sum(int count, long worth) {
        public Sum plus(long more) {
            return new Sum(this.count + 1, this.worth + more);
        }
    }

    private BountyTally() {
    }

    /** The kind of a Marine of {@code rank} beaten (PieceRules' ranks). */
    public static String rank(int rank) {
        return "rank" + Math.max(0, Math.min(PieceRules.RANKS - 1, rank));
    }

    /** {@code count} of {@code kind} in words: "a captain", "12 recruits"; "" for a kind nobody knows. */
    static String words(String kind, int count) {
        String one = switch (kind) {
            case WARLORD -> "warlord";
            case ADMIRAL -> "admiral beaten back";
            case HEAD -> "wanted pirate brought in";
            case FOLK -> "townsperson saved";
            default -> {
                int rank = kind.startsWith("rank") && kind.length() == 5 ? kind.charAt(4) - '0' : -1;
                yield rank < 0 || rank >= PieceRules.RANKS ? "" : PieceRules.rankName(Faction.MARINE, rank).toLowerCase(java.util.Locale.ROOT);
            }
        };
        if (one.isEmpty()) {
            return "";
        }
        if (count == 1) {
            return ("aeiou".indexOf(one.charAt(0)) >= 0 ? "an " : "a ") + one;
        }
        String many = switch (kind) {
            case ADMIRAL -> "admirals beaten back";
            case HEAD -> "wanted pirates brought in";
            case FOLK -> "townspeople saved";
            default -> one.endsWith("man") ? one.substring(0, one.length() - 2) + "en" : one + "s";
        };
        return count + " " + many;
    }

    /**
     * What the deeds of {@code tally} were, those worth most first: "for 2 captains, 31 recruits and a warlord"; "" for none. Where the bounty
     * rose by more ({@code rise}) than they are worth, the rest was earned before deeds were counted, and is said to be.
     */
    public static String told(Map<String, Sum> tally, long rise) {
        long known = 0L;
        for (Sum sum : tally.values()) {
            known += sum.worth;
        }
        boolean older = rise > known;
        List<Map.Entry<String, Sum>> by = new ArrayList<>(tally.entrySet());
        by.removeIf(e -> e.getValue().count <= 0 || words(e.getKey(), e.getValue().count).isEmpty());
        by.sort((a, b) -> a.getValue().worth != b.getValue().worth ? Long.compare(b.getValue().worth, a.getValue().worth)
            : a.getKey().compareTo(b.getKey()));
        if (by.isEmpty()) {
            return older ? "for " + OLDER : "";
        }
        List<String> said = new ArrayList<>();
        for (int i = 0; i < Math.min(NAMED, by.size()); i++) {
            said.add(words(by.get(i).getKey(), by.get(i).getValue().count));
        }
        if (older) {
            said.add(OLDER);
        } else if (by.size() > NAMED) {
            said.add("more");
        }
        String last = said.remove(said.size() - 1);
        return "for " + (said.isEmpty() ? last : String.join(", ", said) + " and " + last);
    }
}
