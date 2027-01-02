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
package com.hexhaki.piece.npc;

/**
 * A kiss nobody asked for (pure; server/StolenKiss): the player sneaks up to somebody, face to face, and leans in. Whether it is taken comes
 * of how well the two know each other, of their temper, of whether they are drawn to the player at all, and of how often the player has
 * been turned down that day; there is a chance at every trust, next to none with a stranger, and a better one the more the player's head is
 * worth: the King of the Pirates is hardly ever turned down. Turned down, the player is shoved off or slapped.
 */
public final class KissChance {
    /** What comes of leaning in. */
    public enum Outcome {
        MELTS(Kiss.LIPS), SHOVES(Kiss.SHOVED), SLAPS(Kiss.SLAPPED);

        public final Kiss kiss;

        Outcome(Kiss kiss) {
            this.kiss = kiss;
        }
    }

    /** How long the sneak key is held, face to face, before it is a kiss (ticks); they look up at the player from {@link #LOOKS} on. */
    public static final int HELD = 12;
    public static final int LOOKS = 3;
    /** How near the two of them are for it (blocks, flat), how far one may stand above the other, and how squarely the player looks at the face. */
    public static final double CLOSE = 1.5;
    public static final double LEVEL = 0.8;
    public static final double FACING = 0.86;
    /** From one try to the next (ticks), and how many times a day somebody is turned down before they let the player no nearer. */
    public static final int REST = 50;
    public static final int ENOUGH = 3;
    /** The trust it costs or brings: turned down, turned down hard, taken; what the player answers when asked what it meant. */
    public static final int SHOVE = -4;
    public static final int SLAP = -8;
    public static final int TAKEN = 6;
    public static final int LIKED = 8;
    public static final int FUN = 2;
    public static final int HURT = -6;
    public static final int UNSAID = -3;
    /** Trust, and the chance at it; straight from one to the next. */
    private static final double[][] TRUST = {{-100, 0.005}, {-40, 0.01}, {0, 0.04}, {20, 0.14}, {40, 0.40}, {55, 0.68}, {75, 0.88}, {100, 0.97}};
    /** A pirate's bounty (the bands of {@link com.hexhaki.piece.Standing}), and how much of what stands between them and a yes their name alone takes away; straight from one to the next. */
    private static final double[][] FAME = {{0.0, 0.0}, {20.0E6, 0.05}, {100.0E6, 0.14}, {750.0E6, 0.30}, {2.5E9, 0.52}, {5.0E9, 0.82}};
    /** What is left of a name with somebody who cannot stand its bearer at all; whole from this trust on. */
    private static final double SPITE = 0.3;
    private static final double MINDS = -20.0;
    /** What is left of the chance with somebody who is not drawn to the player, and after each time that day they were turned down. */
    private static final double OTHER = 0.3;
    private static final double AGAIN = 0.5;
    private static final double MOST = 0.98;

    private KissChance() {
    }

    /** How easily somebody of {@code temper} is swept off their feet (1: as anybody). */
    static double easy(SeaTalk.Temper temper) {
        return switch (temper) {
            case CUNNING -> 1.5;
            case ROWDY -> 1.4;
            case EASY -> 1.3;
            case CHATTY -> 1.25;
            case LOYAL, SHREWD -> 0.9;
            case TIMID -> 0.8;
            case DUTIFUL, GRUFF -> 0.6;
            case STERN -> 0.5;
            default -> 1.0;
        };
    }

    /**
     * The chance (0 to 1) that it is taken at {@code trust} by somebody of {@code temper}, {@code drawn} to the player or not, turned down
     * {@code before} times that day; {@code taken}: another player's, who has eyes for nobody else; {@code bounty} on the player's head, a pirate's.
     */
    public static double chance(int trust, SeaTalk.Temper temper, boolean drawn, boolean taken, int before, long bounty) {
        if (taken) {
            return 0.0;
        }
        double base = between(TRUST, trust);
        // a temper counts for less the better the two know each other
        double ease = 1.0 + (easy(temper) - 1.0) * (1.0 - base);
        double known = Math.min(1.0, base * ease);
        double name = fame(bounty) * (SPITE + (1.0 - SPITE) * Math.max(0.0, Math.min(1.0, (trust + 100.0) / (MINDS + 100.0))));
        return Math.min(MOST, (known + (1.0 - known) * name) * (drawn ? 1.0 : OTHER) * Math.pow(AGAIN, Math.max(0, before)));
    }

    /** How much a pirate's name alone does for them (0 to 1). */
    public static double fame(long bounty) {
        return between(FAME, bounty);
    }

    private static double between(double[][] table, double at) {
        double t = Math.max(table[0][0], Math.min(table[table.length - 1][0], at));
        int i = 1;
        while (i < table.length - 1 && t > table[i][0]) {
            i++;
        }
        double k = (t - table[i - 1][0]) / (table[i][0] - table[i - 1][0]);
        return table[i - 1][1] + (table[i][1] - table[i - 1][1]) * k;
    }

    /** How often (0 to 1) turning it down is a slap and not a shove: a stranger's, a stern one's, and sooner each time. */
    public static double slap(int trust, SeaTalk.Temper temper, int before) {
        double base = trust <= SeaBonds.SOURED ? 0.75 : trust < SeaBonds.FRIENDLY ? 0.5 : trust < SeaBonds.FRIEND ? 0.3 : 0.12;
        base += switch (temper) {
            case STERN -> 0.2;
            case ROWDY -> 0.15;
            case GRUFF -> 0.1;
            case EASY -> -0.15;
            case KIND -> -0.25;
            case TIMID -> -0.35;
            default -> 0.0;
        };
        return Math.max(0.05, Math.min(0.95, base + 0.2 * Math.max(0, before)));
    }

    /** What comes of it, for two draws from 0 to 1. */
    public static Outcome of(double chance, double slap, double roll, double second) {
        return roll < chance ? Outcome.MELTS : second < slap ? Outcome.SLAPS : Outcome.SHOVES;
    }

    /** The chance that "I want you to be mine", said right after it, is a yes: always from the trust anybody is courted at, and sooner to a name ({@code bounty}). */
    public static double mine(int trust, long bounty) {
        double own = Math.max(0.1, 0.2 + 0.01 * trust);
        return trust >= SeaBonds.ROMANCE ? 1.0 : own + (1.0 - own) * fame(bounty);
    }

    /** Whether "it was just a kiss" makes somebody of {@code temper} laugh; the others mind. */
    public static boolean laughs(SeaTalk.Temper temper) {
        return easy(temper) > 1.1;
    }

    /** Whether the player, {@code flat} blocks off and {@code up} above or below, looking {@code square} (1: straight) at the face, leans in. */
    public static boolean near(double flat, double up, double square) {
        return flat <= CLOSE && Math.abs(up) <= LEVEL && square >= FACING;
    }
}
