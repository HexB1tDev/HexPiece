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
package com.hexhaki.piece.duo;

import com.hexhaki.piece.npc.HeartLines;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** What a player's partner says at a ship's decorations (talk/duo.txt): as they come and begin, of each thing done there, and at their own. */
public final class DuoLines {
    public static final String PATH = "/assets/hexhaki/talk/duo.txt";
    public static final List<String> WORDS = words();
    private static HeartLines loaded;

    private DuoLines() {
    }

    /** It cannot be now, there is no room, they are on their way; what they wished for done; every heart full; it is over. Then each scene's, each move's and each thing's of their own. */
    private static List<String> words() {
        List<String> out = new ArrayList<>(List.of("notnow", "noroom", "coming", "granted", "full", "left"));
        for (Duo scene : Duo.values()) {
            out.add(word(scene));
        }
        for (DuoMove move : DuoMove.values()) {
            if (move != DuoMove.NONE) {
                out.add(word(move));
            }
        }
        for (Solo solo : Solo.values()) {
            if (solo != Solo.TIDY) { // (chore/ChoreLines has what is said of that)
                out.add(word(solo));
            }
        }
        return List.copyOf(out);
    }

    public static String word(Duo scene) {
        return "at_" + scene.name().toLowerCase(Locale.ROOT);
    }

    public static String word(DuoMove move) {
        return move.name().toLowerCase(Locale.ROOT);
    }

    public static String word(Solo solo) {
        return "own_" + solo.name().toLowerCase(Locale.ROOT);
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = DuoLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }
}
