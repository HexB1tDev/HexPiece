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
package com.hexhaki.piece.npc;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * What is said of a kiss nobody asked for ({@code assets/hexhaki/talk/kiss.txt}, written as {@link HeartLines}' own; server/StolenKiss): taken
 * and turned down, what it was supposed to mean and whatever the player answers, and a first date.
 */
public final class KissLines {
    public static final String PATH = "/assets/hexhaki/talk/kiss.txt";
    /** Every word there is to have lines for. */
    public static final List<String> WORDS = List.of("melt", "ask", "ask_known", "ask_type", "shove", "slap", "taken", "type", "enough", "left",
        "mine_yes", "mine_no", "like", "fun", "hurt", "other", "tomorrow", "first1", "first2", "first3", "first_end", "first_broken", "first_yes", "friends");
    private static HeartLines loaded;

    private KissLines() {
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = KissLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }
}
