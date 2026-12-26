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
package com.hexhaki.piece.family;

import java.util.List;
import java.util.UUID;

/**
 * Which of a captain's ships their family lives aboard (pure; server/FamilyShip keeps it with the world). They live on one ship at a time:
 * the one written down, for as long as she is afloat, wherever she lies and whatever other ship of the captain's comes by. Only when none is
 * written down, or that one is gone, is another chosen, and written down in her stead; the captain changes it by saying so.
 */
public final class HomeShip {
    private HomeShip() {
    }

    /**
     * One ship of the captain's afloat: whether they stand on her, how far from them she lies (loaded near them; {@link Double#MAX_VALUE}: not
     * loaded), when she was last seen under way (game time).
     */
    public record Ship(UUID id, boolean under, double away, long seen) {
    }

    /** What the family is to one ship of the captain's: nobody lives aboard any, they live aboard her, they live aboard another. */
    public static final int NONE = 0;
    public static final int HERS = 1;
    public static final int ELSEWHERE = 2;

    /** The ship they live aboard: {@code written}, if she is one of {@code afloat}, else the best of them (null: there is none). */
    public static UUID of(UUID written, List<Ship> afloat) {
        Ship best = null;
        for (Ship ship : afloat) {
            if (ship.id().equals(written)) {
                return written;
            }
            if (best == null || before(ship, best)) {
                best = ship;
            }
        }
        return best == null ? null : best.id();
    }

    /** Whether {@code a} is the likelier home: the one stood on, the nearer, the one seen last; the ids settle a tie. */
    private static boolean before(Ship a, Ship b) {
        if (a.under() != b.under()) {
            return a.under();
        }
        if (a.away() != b.away()) {
            return a.away() < b.away();
        }
        return a.seen() != b.seen() ? a.seen() > b.seen() : a.id().compareTo(b.id()) < 0;
    }
}
