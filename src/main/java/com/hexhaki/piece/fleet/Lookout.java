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

import java.util.Random;
import java.util.function.IntPredicate;

/**
 * Where one of a ship's people stands to call out land (family/Landfall): a clear spot of her open deck, nothing of hers over it, nothing of
 * hers between it and the land but her rails, and never at her wheel, which is the captain's; rather high up, rather on the land's side,
 * rather not far to go. Pure (her graph and solids).
 */
final class Lookout {
    /** How many spots are looked at; what a block of height, a block nearer the land and a block of the way there count. */
    static final int TRIES = 180;
    static final double HIGH = 1.1;
    static final double TOWARD = 0.4;
    static final double FAR = 0.35;
    /** The eyes over the deck, how far up is looked for a roof, and how far out for a wall or a mast (blocks). */
    static final double EYES = 1.45;
    static final double ROOF = 14.0;
    static final double OUT = 48.0;
    /** How far from her wheel one keeps (blocks across). */
    static final double WHEEL = 2.2;

    private Lookout() {
    }

    /** The spot for one at node {@code from} to call out what lies towards (dx, dz) (a unit vector of her frame), but no {@code taken} one; -1 none. */
    static int spot(ShipType met, DeckNav nav, double deckY, int from, double dx, double dz, IntPredicate taken, Random random) {
        if (from < 0) {
            return -1;
        }
        int best = -1;
        double most = Double.NEGATIVE_INFINITY;
        for (int t = 0; t <= TRIES; t++) {
            int node = t == 0 ? nav.inboard(from) : random.nextInt(nav.size());
            if (nav.walk(node) != nav.walk(from) || !nav.open(node) || nav.ny[node] < deckY - 0.6 || atWheel(met, nav, node)) {
                continue;
            }
            double x = nav.nx[node];
            double y = nav.ny[node];
            double z = nav.nz[node];
            double way = Math.hypot(x - nav.nx[from], z - nav.nz[from]) + 1.5 * Math.abs(y - nav.ny[from]);
            double worth = HIGH * (y - deckY) + TOWARD * (x * dx + z * dz) - FAR * way;
            if (worth > most && clear(met, x, y, z, dx, dz) && !taken.test(node)) {
                most = worth;
                best = node;
            }
        }
        return best;
    }

    static boolean atWheel(ShipType met, DeckNav nav, int node) {
        ShipType.Point helm = met.points.get("helm_control");
        return helm != null && Math.abs(helm.y() - nav.ny[node]) < 2.5 && Math.hypot(helm.x() - nav.nx[node], helm.z() - nav.nz[node]) < WHEEL;
    }

    /** Whether the sky is over (x, y, z) and the way out towards (dx, dz) free of her walls and masts, at the eyes' height. */
    static boolean clear(ShipType met, double x, double y, double z, double dx, double dz) {
        return met.wallMet(x, y + 0.4, z, x, y + ROOF, z, 0.1) < 0.0
            && met.wallMet(x, y + EYES, z, x + dx * OUT, y + EYES, z + dz * OUT, 0.12) < 0.0;
    }
}
