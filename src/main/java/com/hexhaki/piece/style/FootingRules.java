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
package com.hexhaki.piece.style;

/**
 * How a player takes the blows of the sea's fighters (npc/SeaFighter): Marines and pirates alike, whatever they strike with. A lesser
 * fighter hurts and nudges, and never holds anybody; an officer's blow can catch a player for a moment, a captain's can throw one off
 * their feet. After a blow that has held them a player keeps their footing for {@link #GRACE} ticks, whoever strikes next: a crowd
 * can wear a player down, never hold one where they stand. Bosses and players are not in this (server/CrowdControl has the players').
 */
public final class FootingRules {
    /** How long after a hold has ended no fighter's blow holds the same player again (ticks). */
    public static final int GRACE = 80;
    /** How long a captain's last blow lays a player down, on the whole (ticks). */
    public static final int FALL = 60;
    /** The longest a blow holds a player's legs, by its striker's rank (grunt, officer, captain; ticks). */
    static final int[] STUN = {0, 8, 14};
    /** A blow that does not hold still pushes, this share of its throw, and no more often than every {@link #NUDGE_EVERY} ticks. */
    public static final double NUDGE = 0.5;
    public static final int NUDGE_EVERY = 10;

    private FootingRules() {
    }

    /**
     * A blow as it is taken: the weight it lands with, how long it holds the legs (ticks), whether it stops the body where it stands for
     * a moment, and the share of its throw it keeps.
     */
    public record Taken(Hit.Weight weight, int stun, boolean stops, double thrown) {
        /** Whether it holds the one struck at all, so that their footing is theirs for a while afterwards. */
        public boolean holds() {
            return this.stops && (this.stun > 0 || this.weight.ordinal() >= Hit.Weight.HEAVY.ordinal());
        }

        /** How long it holds them (ticks). */
        public int lasts() {
            return this.weight == Hit.Weight.FINISHER ? Math.max(this.stun, FALL) : this.stun;
        }
    }

    /** Whether the game's own pause between two hurts holds for {@code player}'s body struck by a fighter of {@code rank} (-1: by anybody else). */
    public static boolean spares(boolean player, int rank) {
        return player && (rank == 0 || rank == 1);
    }

    /** A blow of {@code weight} and {@code stun} as it is. */
    public static Taken whole(Hit.Weight weight, int stun) {
        return new Taken(weight, stun, true, 1.0);
    }

    /**
     * The same from a fighter of {@code rank} (0 grunt, 1 officer, 2 captain) on a player: {@code firm}, whether they are still in the
     * grace of the last hold; {@code nudged}, whether another blow has pushed them just now.
     */
    public static Taken taken(int rank, Hit.Weight weight, int stun, boolean firm, boolean nudged) {
        int r = Math.max(0, Math.min(STUN.length - 1, rank));
        if (firm || r == 0) {
            return new Taken(Hit.Weight.LIGHT, 0, false, nudged ? 0.0 : NUDGE);
        }
        Hit.Weight as = r == 1 && weight == Hit.Weight.FINISHER ? Hit.Weight.HEAVY : weight;
        return new Taken(as, Math.min(stun, STUN[r]), true, 1.0);
    }
}
