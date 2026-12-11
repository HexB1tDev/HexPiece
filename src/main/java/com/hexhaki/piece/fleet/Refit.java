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

/**
 * 5.8.2, THE FLEET (the owner: "No glitches ... normal walking on top of the ship at all times"): a body aboard her when her solids
 * change under it (pure). Her hull refitted to another shape (server/ShipyardServer.shell) changes her planks where people stand: her hold's
 * floor rises up to 0.4 blocks in some shapes, a side comes in, a wider deck's edge goes. Her collision (DeckSolver) lifts feet sunk
 * in a floor by no more than {@link DeckSolver#RECOVER}, and a box deeper inside a solid leaves it freely: so one standing where her hold's
 * floor rose fell through it, and one at a wider deck's edge was left over the sea. Whoever is {@link #inTheWay} is {@link #settle}d on
 * her new planks: a player by their own game (client/fleet/FleetClient, the tick it draws her new hull; the server takes their word), a
 * mob by the server (FleetShip.refit).
 */
public final class Refit {
    /** How far one is moved at most to stand clear (blocks, across her deck). */
    public static final double REACH = 4.0;
    /** The rings searched (blocks apart) and the most room between two tries along a ring. */
    static final double RING = 0.125;
    /** How far up and down a spot's floor may be from the feet (blocks): a deck's step up, a ladder's rung down; not another deck. */
    static final double UP = 1.0;
    static final double DOWN = 1.5;

    private Refit() {
    }

    /**
     * Whether a body (feet x, y, z in her frame; half width w, height h) is in the way of her change from {@code was} to {@code now}:
     * inside a solid of {@code now} deeper than it was inside {@code was}'s (beyond the solver's touch), or standing on {@code was} and
     * over nothing of {@code now}'s (her deck gone from under it: the sea).
     */
    public static boolean inTheWay(DeckSolver s, ShipType was, ShipType now, double x, double y, double z, double w, double h) {
        double then = s.penetration(was, x, y, z, w, h);
        double after = s.penetration(now, x, y, z, w, h);
        if (after > then + DeckSolver.TOUCH * 2) {
            return true;
        }
        double stood = s.floorUnder(was, x, y + DeckSolver.FLOOR_EPS, z, w, 0.01);
        return !Double.isNaN(stood) && Double.isNaN(s.floorUnder(now, x, y + DeckSolver.FLOOR_EPS, z, w, 64.0));
    }

    /**
     * Whether a body set at (x, y, z) on her (feet, her frame: a place kept from before, a logout's) would be inside her as she is now
     * (beyond the solver's touch) or over nothing of hers (the sea).
     */
    public static boolean unsafe(DeckSolver s, ShipType now, double x, double y, double z, double w, double h) {
        return s.penetration(now, x, y, z, w, h) > DeckSolver.TOUCH * 2
            || Double.isNaN(s.floorUnder(now, x, y + DeckSolver.FLOOR_EPS, z, w, 64.0));
    }

    /**
     * The nearest spot (feet, her frame, into out[0..2]) a body of half width w and height h stands clear on {@code now}: on her floor,
     * inside her sides, in no solid of hers, within {@link #REACH} across and {@link #UP} up or {@link #DOWN} down of (x, y, z). Nearest
     * by the way across plus the way up or down, a step's worth ({@link DeckNav#STEP}) counted as it is and more than that four times
     * over: aside on the same floor before through a deck. False if there is none ({@link #place}: then by her helm).
     */
    public static boolean settle(DeckSolver s, ShipType now, double x, double y, double z, double w, double h, double[] out) {
        double best = Double.MAX_VALUE;
        for (int ring = 0; ring * RING <= REACH + 1e-9 && ring * RING < best; ring++) {
            double r = ring * RING;
            int tries = ring == 0 ? 1 : (int) Math.ceil(2.0 * Math.PI * r / RING);
            for (int i = 0; i < tries; i++) {
                double a = 2.0 * Math.PI * i / tries;
                double cx = x + r * Math.cos(a);
                double cz = z + r * Math.sin(a);
                // every floor of hers from the top of the reach down to its bottom, highest first
                double from = y + UP;
                while (true) {
                    double top = s.floorUnder(now, cx, from, cz, w, from - (y - DOWN));
                    if (Double.isNaN(top)) {
                        break;
                    }
                    double cost = r + cost(top - y);
                    if (cost < best && now.inside(cx, top, cz, -w) && s.penetration(now, cx, top, cz, w, h) <= DeckSolver.TOUCH) {
                        best = cost;
                        out[0] = cx;
                        out[1] = top;
                        out[2] = cz;
                    }
                    from = top - 0.01;
                }
            }
        }
        return best < Double.MAX_VALUE;
    }

    /**
     * Where one in the way of her change goes (feet, her frame, into out[0..2]): {@link #settle}d where they stand, else by her helm (as
     * one is when she is traded up, FleetServer.deckSpot), else on her deck amidships as it is.
     */
    public static void place(DeckSolver s, ShipType now, double x, double y, double z, double w, double h, double[] out) {
        if (settle(s, now, x, y, z, w, h, out)) {
            return;
        }
        ShipType.Point helm = now.points.get("helm_control");
        if (helm != null && settle(s, now, helm.x(), helm.y(), helm.z(), w, h, out)) {
            return;
        }
        out[0] = 0.0;
        out[1] = now.deckY;
        out[2] = 0.0;
    }

    /** What a way up or down counts against a way across: a step as it is, beyond it four times over. */
    static double cost(double dy) {
        double d = Math.abs(dy);
        return d <= DeckNav.STEP ? d : DeckNav.STEP + 4.0 * (d - DeckNav.STEP);
    }
}
