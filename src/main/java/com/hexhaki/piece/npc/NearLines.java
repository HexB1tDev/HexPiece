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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What a partner says hand in hand with the player ({@code assets/hexhaki/talk/near.txt}, written as {@link HeartLines}' own): the hands
 * taken, after whatever the player does, what they love, a wish and what came of it, warm through, something of their own, and letting go.
 */
public final class NearLines {
    public static final String PATH = "/assets/hexhaki/talk/near.txt";
    private static HeartLines loaded;

    private NearLines() {
    }

    /** Every word there is to have lines for. */
    public static List<String> words() {
        List<String> out = new ArrayList<>(List.of("start", "loved", "granted", "full", "own", "wild", "let", "idle"));
        for (Kiss kiss : NearGame.all()) {
            out.add(wish(kiss));
            if (own(kiss)) {
                out.add(word(kiss));
            }
        }
        return out;
    }

    /** Whether {@code kiss} is spoken of here (the older ones have their lines in {@link SeaRomance}). */
    public static boolean own(Kiss kiss) {
        return kiss.near();
    }

    public static String word(Kiss kiss) {
        return kiss.name().toLowerCase(Locale.ROOT);
    }

    public static String wish(Kiss kiss) {
        return "wish_" + word(kiss);
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = NearLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }
}
