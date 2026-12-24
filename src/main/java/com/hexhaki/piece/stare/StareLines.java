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
package com.hexhaki.piece.stare;

import com.hexhaki.piece.npc.HeartLines;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/** What the player's partner says of a staring contest ({@code assets/hexhaki/talk/stare.txt}, written as npc/HeartLines' own). */
public final class StareLines {
    public static final String PATH = "/assets/hexhaki/talk/stare.txt";
    /**
     * It begins; it cannot be now; there is no ground for it; their three tricks; the player held out; their weakness found; caught
     * wavering; they blinked; the player did; the match lost and won; after the kiss, the two other prizes; another; the count of matches,
     * the player ahead or behind; the player gave in.
     */
    public static final List<String> WORDS = List.of("start", "notnow", "noroom", "breeze", "funny", "sweet", "held", "soft", "gotcha", "blinked", "won", "loses", "wins",
        "kissed", "secret", "praise", "again", "ahead", "behind", "left");
    private static HeartLines loaded;

    private StareLines() {
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = StareLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }
}
