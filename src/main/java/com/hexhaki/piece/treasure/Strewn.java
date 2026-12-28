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

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * How things lie in a chest nobody has tidied (pure): each kind in a few uneven piles, the piles anywhere in it and in no order. Random draws
 * come from {@code rand} (bound: a value in 0..bound-1).
 */
public final class Strewn {
    /** {@code count} of the {@code of}th thing in {@code slot}. */
    public record Pile(int of, int count, int slot) {
    }

    /** The most piles one kind lies in. */
    static final int PILES = 4;

    private Strewn() {
    }

    /**
     * {@code counts} of things strewn over {@code slots}: nothing lost but what has no slot left, two piles never in one slot, and a third of
     * the slots left empty as far as there are not more things than that.
     */
    public static List<Pile> over(int[] counts, int slots, IntUnaryOperator rand) {
        int kinds = Math.min(counts.length, slots);
        int spare = Math.max(0, slots * 2 / 3 - kinds);
        List<int[]> piles = new ArrayList<>();
        int[] turns = new int[kinds];
        for (int k = 0; k < kinds; k++) {
            turns[k] = k;
        }
        shuffle(turns, rand); // (the room for more piles goes to none of them first)
        for (int k : turns) {
            int left = counts[k];
            int more = Math.min(spare, rand.applyAsInt(Math.max(1, Math.min(PILES, left))));
            spare -= more;
            for (; more > 0; more--) {
                int some = 1 + rand.applyAsInt(Math.max(1, (left - more) * 2 / (more + 1)));
                some = Math.min(some, left - more);
                piles.add(new int[] {k, some});
                left -= some;
            }
            piles.add(new int[] {k, left});
        }
        int[] free = new int[slots];
        for (int s = 0; s < slots; s++) {
            free[s] = s;
        }
        shuffle(free, rand);
        List<Pile> out = new ArrayList<>();
        for (int i = 0; i < piles.size(); i++) {
            out.add(new Pile(piles.get(i)[0], piles.get(i)[1], free[i]));
        }
        return out;
    }

    private static void shuffle(int[] of, IntUnaryOperator rand) {
        for (int i = of.length - 1; i > 0; i--) {
            int j = rand.applyAsInt(i + 1);
            int was = of[i];
            of[i] = of[j];
            of[j] = was;
        }
    }
}
