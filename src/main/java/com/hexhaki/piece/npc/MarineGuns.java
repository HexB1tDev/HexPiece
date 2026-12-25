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

import com.hexhaki.piece.gun.Gun;

/**
 * 5.6.7 (the owner: "Marines can and should use our guns, some using a simple common sword, others using guns with OK aim not insane
 * headshots from accross the map, others combat, while on their own ship they can use guns if the cannons are busy with another npc to
 * shoot at the enemy players/npcs"): which Marines carry a gun and how they shoot. A Marine who fights bare-handed (no sword) carries a
 * gun {@link #CHANCE} of the time: the Flintlock, a captain's the Marine Longarm half the time. It shoots from {@link #CLOSE} to
 * {@link #RANGE} blocks with its foe in sight: it shoulders the gun ({@link #AIM} ticks), fires one ball at the body (never the head),
 * {@link #spread} off true, longer the farther, and reloads; closer than {@link #CLOSE} it fights with its fists. Ashore it keeps about
 * {@link #HOLD} blocks off; aboard its ship it holds its post and fires from the deck. Pure.
 */
public final class MarineGuns {
    /** The share of the bare-handed Marines who carry a gun, by rank (grunt, officer, captain). */
    static final double[] CHANCE = {0.5, 0.55, 0.6};
    public static final double CLOSE = 3.5;
    public static final double RANGE = 26.0;
    public static final double HOLD = 14.0;
    /** Ticks it shoulders its gun before it fires. */
    public static final int AIM = 14;
    /** On the tick it was shouldered (SeaFighter.aimedAt): it is held on somebody and not fired; lowered again, there was no shot. */
    public static final int GUARD = 0x40000000;
    /** Ticks it takes to load again after a shot (a little slower than a player's). */
    public static final int[] RELOAD = {48, 70};

    private MarineGuns() {
    }

    /** The gun of a Marine of {@code rank} with no sword (two rolls, 0 to 1), or null when it fights bare-handed. */
    public static Gun gun(int rank, double roll, double which) {
        int r = Math.max(0, Math.min(2, rank));
        if (roll >= CHANCE[r]) {
            return null;
        }
        return r == 2 && which < 0.5 ? Gun.LONGARM : Gun.FLINTLOCK;
    }

    /** How far off true its ball goes at {@code distance} blocks (degrees): fair close up, wide far off. */
    public static double spread(double distance) {
        return 2.0 + 0.16 * Math.max(0.0, distance);
    }

    /** Ticks to load {@code gun} again. */
    public static int reload(Gun gun) {
        return gun == Gun.LONGARM ? RELOAD[1] : RELOAD[0];
    }
}
