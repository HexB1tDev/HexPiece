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
package com.hexhaki.piece.yami;

/**
 * The Hoard: what the darkness has swallowed and keeps (0 empty to {@link #FULL}), and the blocks it remembers of it, thrown back out with
 * Liberation. Everything it eats feeds it; only Liberation spends it, and a full one wakes the dark. Pure.
 */
public final class Hoard {
    public static final double FULL = 100.0;
    /** What each thing it swallows is worth: a body caught, a tick of a body sinking, a shot, somebody's power in flight. */
    public static final double BODY = 7.0;
    public static final double SINKING = 0.12;
    public static final double SHOT = 4.0;
    public static final double POWER = 9.0;
    /** A block, and the most one Black Hole gets out of blocks. */
    public static final double BLOCK = 0.045;
    public static final double BLOCKS_MOST = 48.0;
    /** A blow swallowed is worth this much of its damage, at least and at most this. */
    public static final double BLOW = 3.0;
    public static final double BLOW_LEAST = 15.0;
    public static final double BLOW_MOST = 60.0;
    /** Liberation throws at least this much, whatever is there; awake it takes no more than {@link #AWAKE_COST} out of it. */
    public static final double LEAST_POWER = 0.12;
    public static final double AWAKE_COST = 40.0;
    /** How many blocks it remembers. */
    public static final int KEPT = 24;

    private double held;
    private final int[] blocks = new int[KEPT];
    private int known;
    private int next;

    public double held() {
        return this.held;
    }

    public boolean full() {
        return this.held >= FULL;
    }

    /** Fed {@code worth}; what of it there was room for. */
    public double feed(double worth) {
        double was = this.held;
        this.held = Math.max(0.0, Math.min(FULL, was + Math.max(0.0, worth)));
        return this.held - was;
    }

    /** What a blow of {@code damage} is worth. */
    public static double blow(double damage) {
        return Math.max(BLOW_LEAST, Math.min(BLOW_MOST, damage * BLOW));
    }

    /** How hard Liberation throws what is held (0 to 1). */
    public static double power(double held) {
        return Math.max(LEAST_POWER, Math.min(1.0, held / FULL));
    }

    /** Thrown out: how hard; all of it is gone ({@code awake}: only a part of it). */
    public double spend(boolean awake) {
        double power = power(this.held);
        this.held = awake ? Math.max(0.0, this.held - AWAKE_COST) : 0.0;
        return power;
    }

    public void empty() {
        this.held = 0.0;
        this.known = 0;
        this.next = 0;
    }

    /** A block swallowed (its state's number), remembered in place of the oldest. */
    public void keep(int block) {
        this.blocks[this.next] = block;
        this.next = (this.next + 1) % KEPT;
        this.known = Math.min(KEPT, this.known + 1);
    }

    /** Up to {@code most} of the blocks it remembers, the newest first; they are gone from it. */
    public int[] throwOut(int most) {
        int n = Math.min(most, this.known);
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            this.next = (this.next + KEPT - 1) % KEPT;
            out[i] = this.blocks[this.next];
        }
        this.known -= n;
        return out;
    }
}
