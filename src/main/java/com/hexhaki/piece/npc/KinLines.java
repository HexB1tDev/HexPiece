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

import com.hexhaki.piece.mind.Awe;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** What a player's own say in danger ({@code assets/hexhaki/talk/kin.txt}, written as npc/HeartLines' are, each word {@code who_word}; server/Bonds, server/Homefront). */
public final class KinLines {
    public static final String PATH = "/assets/hexhaki/talk/kin.txt";
    /** What there is to say, and whether the children have it to say too. */
    public static final List<String> WORDS = List.of("ahead", "behind", "left", "right", "many", "great", "cover", "away", "after", "hurt",
        "rally", "insist", "gohome", "hurthome", "comes");
    public static final List<String> GROWN = List.of("stand", "tend");
    /** What only the one who loves them says. */
    public static final List<String> LOVE = List.of("stay", "kids", "keeps", "sethome", "nohome");
    private static HeartLines loaded;

    private KinLines() {
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = KinLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }

    /** Every word one of {@code who} has. */
    public static List<String> words(Awe.Who who) {
        List<String> out = new ArrayList<>(WORDS);
        if (who != Awe.Who.CHILD) {
            out.addAll(GROWN);
        }
        if (who == Awe.Who.LOVE) {
            out.addAll(LOVE);
        }
        return out;
    }

    /** One of {@code who}, of {@code temper}, says {@code word} to the player they call {@code called}. */
    public static String pick(Awe.Who who, String word, String temper, int roll, String called) {
        return get().pick(who.word() + "_" + word, temper, roll, called, 0L);
    }
}
