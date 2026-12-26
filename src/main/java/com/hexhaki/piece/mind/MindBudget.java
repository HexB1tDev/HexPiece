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
package com.hexhaki.piece.mind;

/**
 * What thinking may cost in one tick of the game (pure): so many searches for a way, so many looks along a line of sight, so many
 * voices. Whoever finds nothing left asks again on their next beat; however large the crowd, no tick pays more than this.
 *
 * <p>One search for a way may cost fifty times another (no way at all is the dearest: every block in reach is tried), and a slow machine
 * takes longer over each. So the searches of a tick are also timed as they are made ({@link #begins}, {@link #ends}), and once they have
 * taken {@link #MOST_NANOS} no more are begun in it.
 */
public final class MindBudget {
    public enum Cost {
        /** A search for a way: by far the dearest. */
        PATH(4),
        /**
         * The same for whoever is after somebody (npc/PathPace): a share of its own, so that a fight and a fleeing street never wait for each
         * other. Most of these are short and cheap: what holds them back is the time they take ({@link #MOST_NANOS}).
         */
        CHASE(8),
        /** A look: whether one body sees another. */
        LOOK(24),
        /** A search for a place to hide, beds near by (the game's own index of them). */
        PLACE(2),
        /** Words over a head. */
        VOICE(1);

        final int perTick;

        Cost(int perTick) {
            this.perTick = perTick;
        }

        public int perTick() {
            return this.perTick;
        }
    }

    /** How long the searches of one kind may take in one tick (nanoseconds, of the tick's fifty million) before the next waits for another tick. */
    public static final long MOST_NANOS = 2_000_000L;

    private long tick = Long.MIN_VALUE;
    private final int[] spent = new int[Cost.values().length];
    private final long[] nanos = new long[Cost.values().length];
    /** What the search about to be made was paid as, and when it began. */
    private Cost paid;
    private long begun;
    private boolean searching;
    /** The longest anybody after somebody was heard to have waited for their search (ticks), and when. */
    private int longest;
    private long heard = Long.MIN_VALUE;

    /** Whether there is one more of {@code cost} to be had in tick {@code now}: true counts as spent. */
    public boolean take(Cost cost, long now) {
        if (now != this.tick) {
            this.tick = now;
            java.util.Arrays.fill(this.spent, 0);
            java.util.Arrays.fill(this.nanos, 0L);
            this.paid = null;
        }
        int i = cost.ordinal();
        if (this.spent[i] >= cost.perTick || this.nanos[i] >= MOST_NANOS) {
            return false;
        }
        this.spent[i]++;
        if (cost == Cost.PATH || cost == Cost.CHASE) {
            this.paid = cost;
        }
        return true;
    }

    /** A search for a way begins ({@code clock}: nanoseconds)... */
    public void begins(long clock) {
        this.begun = clock;
        this.searching = true;
    }

    /** ... and has ended: its time goes to what it was paid as; one nobody paid for (the game's own creatures) counts for nothing. */
    public void ends(long clock) {
        if (this.searching && this.paid != null) {
            this.nanos[this.paid.ordinal()] += Math.max(0L, clock - this.begun);
            this.paid = null;
        }
        this.searching = false;
    }

    /** Somebody after somebody has waited {@code ticks} for their search by {@code tick}. */
    public void waited(int ticks, long tick) {
        if (ticks >= this.delay(tick)) {
            this.longest = ticks;
            this.heard = tick;
        }
    }

    /**
     * How much longer than usual (ticks) whoever is served at {@code tick} leaves the others before they ask again: the longest wait heard
     * of, less every tick since. So a crowd takes turns, instead of the first of it being served over and over.
     */
    public int delay(long tick) {
        return this.heard == Long.MIN_VALUE || tick < this.heard ? 0 : (int) Math.max(0L, this.longest - (tick - this.heard));
    }

    public int spent(Cost cost) {
        return this.spent[cost.ordinal()];
    }
}
