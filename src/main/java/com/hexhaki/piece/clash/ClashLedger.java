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
package com.hexhaki.piece.clash;

import java.util.HashMap;
import java.util.Map;

/**
 * 6.2.6 (THE WILL OF BATTLE, stage 5): the clash system's memory, so every interaction is resolved once (pure, bounded; tested in
 * ClashTests). An attack that has landed (its damage dealt) is {@link #spend spent}: it can never clash afterwards and so never cancel
 * damage already done. A pair that has met is {@link #resolve resolved}: the same two never meet again (a projectile that went on
 * through a weaker one is not met by it next tick, so repeated processing never adds to anything). An attack in a clash is
 * {@link #spend spent} too: the third fighter of three finds it gone. Entries are forgotten once their window has passed, and the
 * ledger never holds more than {@link #MOST} of either.
 */
public final class ClashLedger {
    /** The most entries of each kind kept (the oldest-expiring forgotten first past it). */
    public static final int MOST = 512;

    record Pair(long a, long b) {
        static Pair of(long a, long b) {
            return a <= b ? new Pair(a, b) : new Pair(b, a);
        }
    }

    private final Map<Long, Long> spent = new HashMap<>();
    private final Map<Pair, Long> pairs = new HashMap<>();

    /** An attack's key: whose (entity id) and the tick it lands (a style's, a cut's, a board blow's), or a flight's own number. */
    public static long key(int entity, long lands) {
        return (long) entity << 32 ^ (lands & 0xFFFFFFFFL);
    }

    /** {@code attack} has landed (or clashed) at {@code now}: spent until {@code until}. */
    public void spend(long attack, long now, long until) {
        prune(this.spent, now);
        this.spent.merge(attack, until, Math::max);
    }

    /** Whether {@code attack} is spent at {@code now}. */
    public boolean spent(long attack, long now) {
        Long until = this.spent.get(attack);
        return until != null && now <= until;
    }

    /** The pair {@code a} and {@code b} met: true the first time (resolve it), false if it already was. Remembered until {@code until}. */
    public boolean resolve(long a, long b, long now, long until) {
        Pair key = Pair.of(a, b);
        Long was = this.pairs.get(key);
        if (was != null && now <= was) {
            return false;
        }
        prune(this.pairs, now);
        this.pairs.put(key, until);
        return true;
    }

    /** Whether the pair already met (and is still remembered) at {@code now}. */
    public boolean resolved(long a, long b, long now) {
        Long was = this.pairs.get(Pair.of(a, b));
        return was != null && now <= was;
    }

    public int size() {
        return this.spent.size() + this.pairs.size();
    }

    public void clear() {
        this.spent.clear();
        this.pairs.clear();
    }

    /** Past {@link #MOST}: everything expired by {@code now} goes; still past it, the soonest to expire go. */
    static <K> void prune(Map<K, Long> map, long now) {
        if (map.size() < MOST) {
            return;
        }
        map.values().removeIf(until -> until < now);
        while (map.size() >= MOST) {
            K soonest = null;
            long least = Long.MAX_VALUE;
            for (Map.Entry<K, Long> e : map.entrySet()) {
                if (e.getValue() < least) {
                    least = e.getValue();
                    soonest = e.getKey();
                }
            }
            map.remove(soonest);
        }
    }
}
