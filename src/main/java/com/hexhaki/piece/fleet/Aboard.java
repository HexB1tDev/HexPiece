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
 * 4.9.5: who is aboard a ship, and how she carries them (pure). Aboard is being in her: inside her hull's outline at one's height, or
 * in the air over her decks (ShipType.inside). Whoever is aboard moves with her every tick, standing, walking, jumping or falling from
 * her rigging alike: their place in her frame is kept while she sails and turns, and they turn with her. So a jump on a moving deck
 * lands where it would on the ground, and nobody aboard is ever left behind in the air. Coming aboard takes her deck's motion off one's
 * own (one's motion is reckoned in her frame from then on); leaving gives it back once (one keeps going the way her deck was).
 */
public final class Aboard {
    /** How far outside her outline one still counts as aboard (blocks): her own walls' thickness covered. */
    public static final double MARGIN = 0.05;

    private Aboard() {
    }

    /**
     * The index (into {@code hulls}) of the ship a body (feet's middle x, y, z, world; half width {@code w}) is aboard, or -1: the one
     * it stands on now ({@code standingOn}, a ship id from its last move, -1 if not on the ground), else one whose space it is in (the
     * lowest id where two ships' spaces meet: always the same answer on both sides). Over her bulwarks' foot, its box over her plan is
     * enough (a jump on her rail stays hers); lower, its middle must be in her hull (a swimmer at her side is not hers).
     */
    public static int find(DeckMover.Hull[] hulls, int count, double x, double y, double z, double w, int standingOn, double[] scratch) {
        int found = -1;
        for (int i = 0; i < count; i++) {
            DeckMover.Hull hull = hulls[i];
            hull.frame().toLocal(x, y, z, scratch);
            ShipType t = hull.type();
            if (hull.id() == standingOn && scratch[0] > t.minX - 2.0 && scratch[0] < t.maxX + 2.0 && scratch[2] > t.minZ - 2.0
                && scratch[2] < t.maxZ + 2.0 && scratch[1] > t.minY - 2.0) {
                return i; // standing on her (on her rail's top, its middle out over the water, as well): hers
            }
            double margin = scratch[1] >= t.deckY - ShipType.BAND_BELOW ? w + MARGIN : MARGIN;
            if (t.inside(scratch[0], scratch[1], scratch[2], margin)) {
                if (found < 0 || hull.id() < hulls[found].id()) {
                    found = i;
                }
            }
        }
        return found;
    }

    /** Her deck's motion at a world point over one tick (from {@code from} to {@code to}), into out[0..2] (blocks a tick). */
    public static void deckVelocity(Frame from, Frame to, double x, double y, double z, double[] scratch, double[] out) {
        Frame.carry(from, to, x, y, z, scratch, out);
        out[0] -= x;
        out[1] -= y;
        out[2] -= z;
    }
}
