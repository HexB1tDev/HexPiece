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
package com.hexhaki.piece.chore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * The family's chests put in order (pure): what is in all of them together, laid out again so that things of a kind lie in the same chest, like on like, the
 * full piles first. A kind goes where most of it lies already, so that a chest stays the chest one knows it as. Nothing is ever added or lost: the layout
 * is made of the very numbers that were there, and {@link #same} says so before anything is written (server/ChoreServer).
 */
public final class Sorting {
    /** So many of {@code what} (a number of the caller's) on one slot; null is an empty slot. */
    public record Pile(int what, int many) {
    }

    /** What {@code what} is: its kind, the most on one slot, and the name it is ordered by. */
    public record Ware(Shelf shelf, int most, String name) {
    }

    private Sorting() {
    }

    /** How many of each there are in {@code chests}. */
    public static long[] count(Pile[][] chests, int wares) {
        long[] out = new long[wares];
        for (Pile[] chest : chests) {
            for (Pile pile : chest) {
                if (pile != null) {
                    out[pile.what()] += pile.many();
                }
            }
        }
        return out;
    }

    /** Whether the same things are in both, to the last one, in chests of the same size. */
    public static boolean same(Pile[][] a, Pile[][] b, int wares) {
        if (a.length != b.length) {
            return false;
        }
        for (int i = 0; i < a.length; i++) {
            if (a[i].length != b[i].length) {
                return false;
            }
        }
        return Arrays.equals(count(a, wares), count(b, wares));
    }

    /** {@code chests} (each its slots) in order; {@code meant}: the kind each is made for (a larder: food), null for any. */
    public static Pile[][] sorted(Pile[][] chests, Shelf[] meant, List<Ware> wares) {
        // no pile grows past what lay on one slot before, whatever put it there
        int[] most = new int[wares.size()];
        for (int w = 0; w < most.length; w++) {
            most[w] = Math.max(1, wares.get(w).most());
        }
        for (Pile[] chest : chests) {
            for (Pile pile : chest) {
                if (pile != null) {
                    most[pile.what()] = Math.max(most[pile.what()], pile.many());
                }
            }
        }
        long[] all = count(chests, wares.size());
        List<List<Pile>> kinds = new ArrayList<>();
        for (Shelf ignored : Shelf.values()) {
            kinds.add(new ArrayList<>());
        }
        Integer[] order = new Integer[wares.size()];
        for (int w = 0; w < order.length; w++) {
            order[w] = w;
        }
        Arrays.sort(order, Comparator.<Integer, String>comparing(w -> wares.get(w).name()).thenComparing(w -> w));
        for (int w : order) {
            for (long left = all[w]; left > 0; left -= most[w]) {
                kinds.get(wares.get(w).shelf().ordinal()).add(new Pile(w, (int) Math.min(left, most[w])));
            }
        }
        // how much of each kind lies where now
        int[][] lies = new int[chests.length][kinds.size()];
        for (int i = 0; i < chests.length; i++) {
            for (Pile pile : chests[i]) {
                if (pile != null) {
                    lies[i][wares.get(pile.what()).shelf().ordinal()]++;
                }
            }
        }
        List<List<Pile>> out = new ArrayList<>();
        for (Pile[] ignored : chests) {
            out.add(new ArrayList<>());
        }
        Integer[] largest = new Integer[kinds.size()];
        for (int k = 0; k < largest.length; k++) {
            largest[k] = k;
        }
        Arrays.sort(largest, Comparator.<Integer>comparingInt(k -> -kinds.get(k).size()).thenComparing(k -> k));
        for (int k : largest) {
            List<Pile> left = kinds.get(k);
            int next = 0;
            while (next < left.size()) {
                int to = place(chests, meant, out, lies, k, left.size() - next);
                int room = chests[to].length - out.get(to).size();
                int take = Math.min(room, left.size() - next);
                out.get(to).addAll(left.subList(next, next + take));
                next += take;
            }
        }
        Pile[][] laid = new Pile[chests.length][];
        for (int i = 0; i < laid.length; i++) {
            List<Pile> in = out.get(i);
            in.sort(Comparator.<Pile>comparingInt(p -> wares.get(p.what()).shelf().ordinal()).thenComparing(p -> wares.get(p.what()).name()).thenComparing(Pile::what)
                .thenComparing(p -> -p.many()));
            laid[i] = in.toArray(new Pile[chests[i].length]);
        }
        return laid;
    }

    /**
     * The chest {@code kind} goes on in, {@code many} piles of it: an empty one where most of it lay, one that takes all of it before one that does not; when none
     * is empty any more, one with room for it all, else the one with the most room. One made for a kind has it first, and others last.
     */
    private static int place(Pile[][] chests, Shelf[] meant, List<List<Pile>> out, int[][] lies, int kind, int many) {
        int best = -1;
        double most = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < chests.length; i++) {
            int room = chests[i].length - out.get(i).size();
            if (room <= 0) {
                continue;
            }
            boolean fits = room >= many;
            double worth = (out.get(i).isEmpty() ? 100_000.0 : 0.0) + (fits ? 10_000.0 : room) + lies[i][kind] * 10.0 - (fits ? room * 0.01 : 0.0);
            if (meant[i] != null) {
                worth += meant[i].ordinal() == kind ? 1_000_000.0 : -1_000_000.0;
            }
            if (worth > most) {
                most = worth;
                best = i;
            }
        }
        return best;
    }
}
