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

import com.hexhaki.piece.world.Shores;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Land called out from a player's ship (pure; server/ShipFamily asks it as she sails, fleet/DeckHome has one of hers do it): which island has
 * just come into sight, once each time she comes to it, and where it lies as anyone aboard would say it. What stood there when she was first
 * looked at, or is left behind in port, is no news.
 */
public final class Landfall {
    /** An island is called out no farther off than this, and no nearer (its shore, blocks): nearer, everyone sees it. */
    public static final double FARTHEST = 232.0;
    public static final double NEAREST = 36.0;
    /** Out of mind once it is this far behind, and this long ago (blocks, ticks): then it is news again. */
    public static final double FORGOTTEN = 330.0;
    public static final long AGAIN = 9000L;
    /** How deep in from its shore the ground is looked at, to know that land stands there (blocks). */
    public static final double[] DEEP = {10.0, 22.0, 36.0};
    /** How long one takes over it at the most, from below up to the open deck and to the last word (ticks). */
    public static final int LASTS = 560;

    /** The islands that are no news, and since when. */
    private final Map<Long, Long> known = new HashMap<>();
    private boolean looked;

    /**
     * The island to call out now, or null: the nearest of {@code about} ({@link Shores#about} within {@link #FORGOTTEN}) that is news and that
     * {@code seen} finds in sight. The first look of all only takes in what is there.
     */
    public Shores.Shore sighted(List<Shores.Shore> about, long now, Predicate<Shores.Shore> seen) {
        for (Iterator<Map.Entry<Long, Long>> i = this.known.entrySet().iterator(); i.hasNext();) {
            Map.Entry<Long, Long> one = i.next();
            boolean near = about.stream().anyMatch(s -> s.island() == one.getKey());
            if (!near && (now - one.getValue() >= AGAIN || now < one.getValue())) {
                i.remove();
            }
        }
        boolean first = !this.looked;
        this.looked = true;
        for (Shores.Shore shore : about) {
            if (this.known.containsKey(shore.island())) {
                continue;
            }
            if (first && shore.away() <= FARTHEST || shore.away() < NEAREST) {
                this.known.put(shore.island(), now);
            } else if (shore.away() <= FARTHEST && seen.test(shore)) {
                return shore;
            }
        }
        return null;
    }

    /** {@code island} was called out, or spoken of. */
    public void told(long island, long now) {
        this.known.put(island, now);
    }

    public boolean knows(long island) {
        return this.known.containsKey(island);
    }

    /** Where (x, z) of a ship's frame (starboard +x, bow -z) lies, as one says it after "land": "straight ahead", "ahead to the left", "behind us". */
    public static String where(double x, double z) {
        double a = Math.toDegrees(Math.atan2(x, -z));
        double off = Math.abs(a);
        String side = a < 0.0 ? "left" : "right";
        return off <= 18.0 ? "straight ahead" : off <= 62.0 ? "ahead to the " + side : off <= 118.0 ? "on the " + side : off <= 160.0 ? "behind us to the " + side
            : "behind us";
    }
}
