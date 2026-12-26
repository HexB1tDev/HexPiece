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

package com.hexhaki.piece.fleet;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Her side against a foe off her decks (pure): those of her people who go to it each take a place of their own there, a few at most, and
 * keep it while the foe stays about where they are. All of them sent to the one spot nearest the foe, they pushed each other past it and
 * turned about after it without end. fleet/FleetShip.steer walks them there.
 */
public final class Rail {
    /** How many stand at her side at once, and how far apart (blocks). */
    public static final int MOST = 4;
    public static final double APART = 1.3;
    /** How far a foe goes before places are chosen again (blocks), and how long one's place is kept for them unasked (ticks). */
    public static final double MOVED = 4.0;
    public static final int KEPT = 80;
    /** Within this of it one is at one's place (blocks across). */
    public static final double THERE = 0.6;

    /** A place at her side: its node, the foe it was chosen for (her frame), and when it was last asked for. */
    private static final class Place {
        int node;
        double x;
        double z;
        long asked;
    }

    private final Map<Integer, Place> places = new HashMap<>();

    /**
     * The place at her side of {@code who}, who stands at the node {@code from}, against a foe at (x, y, z) in her frame: the one they have,
     * or the nearest to the foe nobody has; -1: her side is manned, and they stay where they are.
     */
    public int place(DeckNav nav, int who, int from, double x, double y, double z, long now) {
        for (Iterator<Place> it = this.places.values().iterator(); it.hasNext();) {
            Place p = it.next();
            if (now - p.asked > KEPT || p.node >= nav.size()) {
                it.remove();
            }
        }
        Place mine = this.places.get(who);
        if (mine == null && this.places.size() >= MOST) {
            return -1;
        }
        if (mine != null && Math.hypot(mine.x - x, mine.z - z) < MOVED) {
            mine.asked = now;
            return mine.node;
        }
        int node = nav.toward(from, x, y, z, i -> {
            for (Map.Entry<Integer, Place> e : this.places.entrySet()) {
                int o = e.getValue().node;
                if (e.getKey() != who && Math.hypot(nav.nx[o] - nav.nx[i], nav.nz[o] - nav.nz[i]) < APART && Math.abs(nav.ny[o] - nav.ny[i]) < 1.5) {
                    return false;
                }
            }
            return true;
        });
        if (node < 0) {
            this.places.remove(who);
            return -1;
        }
        mine = mine == null ? new Place() : mine;
        mine.node = node;
        mine.x = x;
        mine.z = z;
        mine.asked = now;
        this.places.put(who, mine);
        return node;
    }

    /** Whether (x, y, z) in her frame is at the place {@code node}. */
    public static boolean there(DeckNav nav, int node, double x, double y, double z) {
        return Math.hypot(nav.nx[node] - x, nav.nz[node] - z) <= THERE && Math.abs(nav.ny[node] - y) < 1.0;
    }

    /** She has been refitted: her nodes are others. */
    public void clear() {
        this.places.clear();
    }
}
