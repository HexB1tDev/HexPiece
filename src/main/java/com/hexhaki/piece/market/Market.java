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
package com.hexhaki.piece.market;

import java.util.Map;
import java.util.TreeMap;

/**
 * One island's market (pure): how much of each good it has beyond what it usually holds, and the coin its tradespeople have between
 * them. What is sold to it makes that good cheaper there, what is bought from it dearer, lot by lot; what players pay goes into the
 * till, what they are paid comes out of it; and all of it finds its way back to usual, half of the way every {@link #HALF} ticks.
 *
 * <p>A price is one figure, the good's worth on this island today ({@link #factor}) bent by how much there is of it, with a tradesman's
 * cut on either side. The lot between two amounts is worth the same whichever way it goes, so whatever a player buys and sells on one
 * island, in any order, they never end with more than they came with. What pays is work, and the sea: a good made on one island is
 * wanted on another.
 */
public final class Market {
    /** The tradesman's cut: a lot is sold for this much of its worth, and bought for this much. */
    public static final double ASK = 1.12;
    public static final double BID = 0.8;
    /** How far a price bends: a town with none left asks 2^BEND times the usual. */
    static final double BEND = 0.7;
    /** How much more than its usual stock a town takes. */
    static final double ROOM = 1.5;
    /** In how many ticks half of what is out of the usual is gone (a third of a day). */
    static final double HALF = 8000.0;
    /** A good made here is worth this much of the usual, one wanted here this much; the shares of goods that are either. */
    public static final double MADE = 0.75;
    public static final double WANTED = 1.35;
    static final double MADE_SHARE = 0.27;
    static final double WANTED_SHARE = 0.24;
    /** How far a day's prices stray from the usual, either way. */
    static final double DRIFT = 0.08;
    /** The till: an island's coin a day by its radius, and at most this many times that. */
    static final double TILL_LEAST = 500.0;
    static final double TILL_BLOCK = 2.0;
    static final double TILL_MOST = 4.0;
    /** The most lots at one word. */
    public static final int MOST = 5;

    private final Map<String, Double> over = new TreeMap<>();
    private double till;
    private long at;

    /** A market as it usually is, its till full. */
    public static Market usual(double radius, long now) {
        Market m = new Market();
        m.till = till(radius);
        m.at = now;
        return m;
    }

    /** The coin an island of {@code radius} has for trade on a usual day. */
    public static double till(double radius) {
        return TILL_LEAST + TILL_BLOCK * Math.max(0.0, radius);
    }

    static long mix(long seed, long island, String id) {
        long h = seed ^ 0x632BE59BD9B4E019L;
        h = (h ^ island * 0x9E3779B97F4A7C15L) * 0xC2B2AE3D27D4EB4FL;
        h = (h ^ (h >>> 29) ^ id.hashCode() * 0x165667B19E3779F9L) * 0x85EBCA77C2B2AE63L;
        h = (h ^ (h >>> 32)) * 0xD6E8FEB86659FD93L;
        return h ^ (h >>> 32);
    }

    private static double unit(long h) {
        return (h >>> 11) * 0x1.0p-53;
    }

    /** MADE, WANTED or 1: whether {@code island} makes {@code id} or wants it, for good. */
    public static double ware(long seed, long island, String id) {
        double u = unit(mix(seed, island, id));
        return u < MADE_SHARE ? MADE : u > 1.0 - WANTED_SHARE ? WANTED : 1.0;
    }

    /** What {@code id} is worth on {@code island} on {@code day} against the usual. */
    public static double factor(long seed, long island, String id, long day) {
        return ware(seed, island, id) * (1.0 + DRIFT * (2.0 * unit(mix(seed + day * 0x2545F4914F6CDD1DL, island, id + "/day")) - 1.0));
    }

    /** What the lot of {@code g} around {@code over} lots past the usual is worth. */
    static double worth(Goods.Good g, double factor, double over) {
        return g.base() * factor * Math.pow(2.0, -BEND * over / g.stock());
    }

    /** What the town asks for the next {@code lots}, with {@code over} lots past the usual there. */
    public static int asks(Goods.Good g, double factor, double over, int lots) {
        int sum = 0;
        for (int i = 0; i < lots; i++) {
            sum += Math.max(1, (int) Math.ceil(ASK * worth(g, factor, over - i - 0.5) - 1.0e-9));
        }
        return sum;
    }

    /** What the town pays for the next {@code lots}. */
    public static int pays(Goods.Good g, double factor, double over, int lots) {
        int sum = 0;
        for (int i = 0; i < lots; i++) {
            sum += (int) Math.floor(BID * worth(g, factor, over + i + 0.5) + 1.0e-9);
        }
        return sum;
    }

    /** How many lots of {@code g} the town has to sell. */
    public static int has(Goods.Good g, double over) {
        return g.sold() ? Math.max(0, (int) Math.floor(g.stock() + over + 1.0e-6)) : 0;
    }

    /** How many more lots of {@code g} the town takes. */
    public static int takes(Goods.Good g, double over) {
        return Math.max(0, (int) Math.floor(g.stock() * ROOM - over + 1.0e-6));
    }

    /** Time passed: everything on its way back to usual. */
    public void settle(long now, double radius) {
        double left = Math.pow(2.0, -Math.max(0L, now - this.at) / HALF);
        this.at = now;
        this.till = till(radius) + (this.till - till(radius)) * left;
        this.over.replaceAll((id, v) -> v * left);
        this.over.values().removeIf(v -> Math.abs(v) < 0.02);
    }

    public double over(String id) {
        return this.over.getOrDefault(id, 0.0);
    }

    /** The coin in the till. */
    public int coin() {
        return (int) Math.floor(this.till);
    }

    /** {@code lots} of {@code g} sold to a player for {@code paid}. */
    public void sold(Goods.Good g, int lots, int paid, double radius) {
        this.over.merge(g.id(), (double) -lots, Double::sum);
        this.till = Math.min(Math.max(this.till, till(radius) * TILL_MOST), this.till + paid);
    }

    /** {@code lots} of {@code g} bought from a player for {@code paid}. */
    public void bought(Goods.Good g, int lots, int paid) {
        this.over.merge(g.id(), (double) lots, Double::sum);
        this.till = g.noted() ? this.till : Math.max(0.0, this.till - paid);
    }

    /** Of {@code lots} of {@code g} offered, how many the town takes and can pay for now. */
    public int affords(Goods.Good g, double factor, int lots) {
        int n = Math.min(lots, takes(g, this.over(g.id())));
        while (n > 0 && !g.noted() && pays(g, factor, this.over(g.id()), n) > this.coin()) {
            n--;
        }
        return n;
    }

    /** As it is saved: "at;till;id=over;id=over". */
    public String text() {
        StringBuilder out = new StringBuilder().append(this.at).append(';').append(String.format(java.util.Locale.ROOT, "%.2f", this.till));
        for (Map.Entry<String, Double> one : this.over.entrySet()) {
            out.append(';').append(one.getKey()).append('=').append(String.format(java.util.Locale.ROOT, "%.3f", one.getValue()));
        }
        return out.toString();
    }

    /** Read back; null if it cannot be. */
    public static Market read(String text) {
        try {
            String[] parts = text.split(";");
            Market m = new Market();
            m.at = Long.parseLong(parts[0]);
            m.till = Math.max(0.0, Double.parseDouble(parts[1]));
            for (int i = 2; i < parts.length; i++) {
                int eq = parts[i].lastIndexOf('=');
                String id = parts[i].substring(0, eq);
                double v = Double.parseDouble(parts[i].substring(eq + 1));
                if (Goods.of(id) != null && Double.isFinite(v)) {
                    m.over.put(id, v);
                }
            }
            return m;
        } catch (RuntimeException unreadable) {
            return null;
        }
    }
}
