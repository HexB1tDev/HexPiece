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
package com.hexhaki.piece.island;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/** The client's copy of the chart, as the server last sent it (network/S2CIslands), and where its player is (plain data, no client class). */
public final class Chart {
    private static final Map<Long, Isle> ISLES = new ConcurrentSkipListMap<>();
    /** Whether the player is on the chart's sea now, where, and which way they face (degrees, as the game counts them). */
    public static volatile boolean here;
    public static volatile double x;
    public static volatile double z;
    public static volatile float yaw;

    private Chart() {
    }

    /** {@code isles} drawn on it; {@code whole}: they are all of them. */
    public static void set(List<Isle> isles, boolean whole) {
        if (whole) {
            ISLES.clear();
        }
        for (Isle i : isles) {
            ISLES.put(i.id(), i);
        }
    }

    public static List<Isle> isles() {
        return new ArrayList<>(ISLES.values());
    }

    public static Isle of(long id) {
        return ISLES.get(id);
    }
}
