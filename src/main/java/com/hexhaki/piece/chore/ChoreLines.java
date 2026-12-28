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
package com.hexhaki.piece.chore;

import com.hexhaki.piece.npc.HeartLines;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/** What a husband or wife says about a hand lent (assets/hexhaki/talk/chore.txt, written as npc/HeartLines' are; server/ChoreServer). */
public final class ChoreLines {
    public static final String PATH = "/assets/hexhaki/talk/chore.txt";
    public static final List<String> WORDS = List.of("asks", "busy", "stopped", "sort", "sorted", "tidy", "nochest", "dishes", "nofood", "nofuel", "cook", "cooked", "things", "nothing", "make",
        "made", "gone", "noroom", "hungry", "keeps", "bag", "chest");
    private static HeartLines loaded;

    private ChoreLines() {
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = ChoreLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }

    /** One of {@code temper} says {@code word} to the player they call {@code called}, about {@code thing} ("" nothing). */
    public static String pick(String word, String temper, int roll, String called, String thing) {
        return get().pick(word, temper, roll, called, 0L).replace("{thing}", thing);
    }
}
