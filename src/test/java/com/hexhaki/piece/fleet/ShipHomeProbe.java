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

import java.util.List;

/** Where a home aboard leads on one ship (fleet/DeckHome's places), for ShipLifeTests: from her helm, over her graph. */
public final class ShipHomeProbe {
    private ShipHomeProbe() {
    }

    static int from(ShipType t, DeckNav nav) {
        ShipType.Point helm = t.points.get("helm_control");
        return nav.nearest(helm.x(), helm.y(), helm.z(), 3.0);
    }

    static boolean near(DeckNav nav, int node, double x, double z) {
        return node >= 0 && Math.hypot(nav.nx[node] - x, nav.nz[node] - z) <= DeckHome.INTO;
    }

    static int beds(ShipType t, DeckNav nav) {
        int n = 0;
        for (ShipType.Point bed : t.beds()) {
            int goal = nav.nearest(bed.x(), bed.y() - 0.6, bed.z(), DeckHome.INTO);
            n += near(nav, goal, bed.x(), bed.z()) && nav.path(from(t, nav), goal) != null ? 1 : 0;
        }
        return n;
    }

    static int seats(ShipType t, DeckNav nav) {
        int n = 0;
        double[] out = new double[3];
        for (Seats.Seat s : t.seats()) {
            Seats.stand(t, s, out);
            int goal = nav.nearest(out[0], out[1], out[2], DeckHome.INTO);
            n += goal >= 0 && nav.path(from(t, nav), goal) != null ? 1 : 0;
        }
        return n;
    }

    public static String report(ShipType t, DeckNav nav) {
        int from = from(t, nav);
        int below = DeckHome.below(nav, from);
        return "tier " + t.tier + ", beds " + beds(t, nav) + "/" + t.beds().size() + ", seats " + seats(t, nav) + "/" + t.seats().size()
            + ", deck " + t.deckY + ", below " + (below < 0 ? "none" : String.format(java.util.Locale.ROOT, "%.2f", nav.ny[below]));
    }

    /** What keeps one who goes about her from seeing the whole of her, or null. */
    private static String about(ShipType t, DeckNav nav, int from) {
        java.util.Random random = new java.util.Random(11);
        double low = nav.nz[from];
        double high = low;
        double walked = 0.0;
        int at = from;
        long begun = System.nanoTime();
        for (int i = 0; i < 60; i++) {
            int to = nav.anywhere(at, random);
            if (to < 0) {
                break;
            }
            int[] path = nav.path(at, to);
            if (path == null) {
                return "nowhere to walk to from " + at;
            }
            for (int k = 1; k < path.length; k++) {
                walked += Math.hypot(nav.nx[path[k]] - nav.nx[path[k - 1]], nav.nz[path[k]] - nav.nz[path[k - 1]]);
            }
            low = Math.min(low, nav.nz[to]);
            high = Math.max(high, nav.nz[to]);
            at = to;
            int scrub = nav.stroll(at, DeckHome.SCRUB_LINKS, random);
            if (scrub >= 0 && nav.path(at, scrub) == null) {
                return "no way to the next spot to scrub";
            }
        }
        double took = (System.nanoTime() - begun) / 60.0E6;
        System.out.printf(java.util.Locale.ROOT, "    about her: %.1f of %.1f blocks along her, %.0f blocks walked, %.2f ms a walk%n", high - low,
            t.maxZ - t.minZ, walked, took);
        return t.maxZ - t.minZ > 14.0 && high - low < (t.maxZ - t.minZ) * 0.45 ? "only a part of her walked: " + (high - low) : null;
    }

    /** What is wrong with her as a home, or null. */
    public static String wrong(ShipType t, DeckNav nav) {
        int from = from(t, nav);
        if (from < 0) {
            return "no floor by her helm";
        }
        if (t.beds().size() > 0 && beds(t, nav) == 0) {
            return "no bed of hers can be reached";
        }
        if (t.seats().size() > 0 && seats(t, nav) == 0) {
            return "no seat of hers can be reached";
        }
        int below = DeckHome.below(nav, from);
        if (below < 0 || nav.path(from, below) == null || nav.ny[below] > nav.ny[from] + 0.01) {
            return "nowhere below";
        }
        for (double side : new double[] {-1.0, 1.0}) {
            for (double u : new double[] {0.15, 0.4, 0.6, 0.85}) {
                double along = t.minZ + (t.maxZ - t.minZ) * u;
                int rail = nav.toward(from, side * (t.maxX + 6.0), t.deckY, along);
                if (rail < 0 || nav.path(from, rail) == null) {
                    return "no way to her rail at " + side + " " + u;
                }
            }
        }
        String far = about(t, nav, from);
        if (far != null) {
            return far;
        }
        return nav.beside(nav.nx[from], nav.ny[from], nav.nz[from], new java.util.Random(4)) < 0 ? "no place by her helm" : null;
    }
}
