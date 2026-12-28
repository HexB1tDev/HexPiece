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

import java.util.Arrays;
import java.util.List;

/**
 * Whether something can be made of what there is, and what that takes (pure): every place of the recipe filled with one of the things that may go there, no
 * thing used twice; what is missing made first where a simple recipe makes it (planks of a log, sticks of planks). What it comes to is one change of the
 * stock, taken and given in one go (server/ChoreServer), so that a thing half made never is.
 */
public final class Making {
    /** Something to make: for each place what may go there (numbers of the caller's stock), and what comes of it. */
    public record Recipe(int[][] places, int makes, int many) {
    }

    /** How often a simple recipe is helped out with for one thing. */
    static final int HELPED = 16;

    private Making() {
    }

    /**
     * What making {@code wanted} {@code times} over changes of {@code stock} (less than nothing: used up), {@code helpers} made first where something is missing, or null: it
     * cannot be made. {@code back}: what each leaves behind in its place (a bucket), -1 nothing.
     */
    public static int[] change(Recipe wanted, int times, List<Recipe> helpers, int[] stock, int[] back) {
        int[] now = stock.clone();
        for (int t = 0; t < times; t++) {
            int helped = 0;
            while (!make(wanted, now, back)) {
                if (helped++ >= HELPED || !help(wanted, helpers, now, back)) {
                    return null;
                }
            }
        }
        for (int w = 0; w < now.length; w++) {
            now[w] -= stock[w];
        }
        return now;
    }

    /** How often it can be made, {@code most} times at the most. */
    public static int times(Recipe wanted, int most, List<Recipe> helpers, int[] stock, int[] back) {
        int times = 0;
        while (times < most && change(wanted, times + 1, helpers, stock, back) != null) {
            times++;
        }
        return times;
    }

    private static boolean make(Recipe recipe, int[] now, int[] back) {
        int[] used = fill(recipe.places(), now);
        if (used == null) {
            return false;
        }
        for (int what : used) {
            now[what]--;
            if (back[what] >= 0) {
                now[back[what]]++;
            }
        }
        now[recipe.makes()] += recipe.many();
        return true;
    }

    /** One of {@code helpers} made that brings {@code wanted} nearer: something for a place that nothing is there for. */
    private static boolean help(Recipe wanted, List<Recipe> helpers, int[] now, int[] back) {
        int open = missing(wanted, now);
        for (Recipe helper : helpers) {
            if (!goes(wanted, helper.makes())) {
                continue;
            }
            int[] then = now.clone();
            if (make(helper, then, back) && missing(wanted, then) < open) {
                System.arraycopy(then, 0, now, 0, now.length);
                return true;
            }
        }
        // one step further back: planks of a log, for the sticks
        for (Recipe helper : helpers) {
            if (!goes(wanted, helper.makes()) || fill(helper.places(), now) != null) {
                continue;
            }
            for (Recipe first : helpers) {
                int[] then = now.clone();
                if (first != helper && goes(helper, first.makes()) && make(first, then, back) && missing(helper, then) < missing(helper, now)) {
                    System.arraycopy(then, 0, now, 0, now.length);
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean goes(Recipe in, int what) {
        for (int[] place : in.places()) {
            for (int one : place) {
                if (one == what) {
                    return true;
                }
            }
        }
        return false;
    }

    /** How many places nothing is there for. */
    private static int missing(Recipe recipe, int[] now) {
        int open = 0;
        for (int what : match(recipe.places(), now)) {
            open += what < 0 ? 1 : 0;
        }
        return open;
    }

    /** What goes into each place, or null if there is not enough for all of them. */
    static int[] fill(int[][] places, int[] now) {
        int[] in = match(places, now);
        for (int what : in) {
            if (what < 0) {
                return null;
            }
        }
        return in;
    }

    /** As many places filled as can be (each place in turn, those before it moved over to something else where that makes room for it); -1 an empty one. */
    private static int[] match(int[][] places, int[] now) {
        int[] in = new int[places.length];
        Arrays.fill(in, -1);
        int[] left = now.clone();
        for (int p = 0; p < places.length; p++) {
            seat(p, places, in, left, new boolean[now.length]);
        }
        return in;
    }

    private static boolean seat(int p, int[][] places, int[] in, int[] left, boolean[] seen) {
        // of what there is most first: the last log of a kind is left where there is another
        int best = -1;
        for (int what : places[p]) {
            if (!seen[what] && left[what] > 0 && (best < 0 || left[what] > left[best])) {
                best = what;
            }
        }
        if (best >= 0) {
            left[best]--;
            in[p] = best;
            return true;
        }
        for (int what : places[p]) {
            if (seen[what]) {
                continue;
            }
            seen[what] = true;
            for (int q = 0; q < p; q++) {
                if (in[q] == what && seat(q, places, in, left, seen)) {
                    in[p] = what;
                    return true;
                }
            }
        }
        return false;
    }
}
