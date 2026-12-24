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
package com.hexhaki.piece.dance;

import com.hexhaki.piece.npc.HeartLines;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/** What the player's partner says of a dance ({@code assets/hexhaki/talk/dance.txt}, written as npc/HeartLines' own). */
public final class DanceLines {
    public static final String PATH = "/assets/hexhaki/talk/dance.txt";
    /**
     * It begins; it cannot be now; there is no room for it; the player's own lead is next (what they would love, by their temper), and it was
     * just that; a move missed; a whisper; a held move let go on its beat; the last dip; how it was, three ways; the player stopped halfway.
     */
    public static final List<String> WORDS = List.of("start", "notnow", "noroom", "lead", "favourite", "missed", "whisper", "landed", "finale", "grand", "lovely",
        "clumsy", "left");
    private static HeartLines loaded;

    private DanceLines() {
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = DanceLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }
}
