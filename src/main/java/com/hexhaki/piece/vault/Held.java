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
package com.hexhaki.piece.vault;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * One touch is one touch. Minecraft sends a use again every four ticks for as long as its key is down, so that a click held a moment too long
 * would turn a thing and turn it back. What somebody touches again that soon after they touched it last is the same touch still.
 */
public final class Held {
    /** Touches of one thing no farther apart than this are one (ticks). */
    public static final int GAP = 8;

    private record Last(String what, long at) {
    }

    private final Map<UUID, Last> last = new HashMap<>();

    /** Whether {@code who}'s touch of {@code what} at {@code now} only goes on with the one before. */
    public boolean still(UUID who, String what, long now) {
        Last before = this.last.put(who, new Last(what, now));
        return before != null && before.what.equals(what) && now >= before.at && now - before.at <= GAP;
    }
}
