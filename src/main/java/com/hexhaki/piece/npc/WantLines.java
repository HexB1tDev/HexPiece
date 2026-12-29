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

import com.hexhaki.piece.family.Longing;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * What a partner says when they miss the player ({@code assets/hexhaki/talk/wants.txt}, written as {@link HeartLines}' own): asking for
 * something, the player back after a while, left unanswered, given what they craved; and of what they like ({@link Like}).
 */
public final class WantLines {
    public static final String PATH = "/assets/hexhaki/talk/wants.txt";
    private static HeartLines loaded;

    private WantLines() {
    }

    /** Every word there is to have lines for. */
    public static List<String> words() {
        List<String> out = new ArrayList<>(List.of("welcome", "aww", "craved", "fav", "likes_all", "quiz_begin", "quiz_right", "quiz_wrong", "quiz_low", "quiz_mid",
            "quiz_top", "quiz_done"));
        for (Longing.Ask ask : Longing.Ask.values()) {
            out.add(ask.word());
        }
        for (Like like : Like.values()) {
            out.add(like.word());
        }
        return out;
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = WantLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }

    /** How many of the five questions were right, as it is said. */
    public static String score(int right) {
        return SCORES[Math.max(0, Math.min(SCORES.length - 1, right))];
    }

    private static final String[] SCORES = {"none", "one", "two", "three", "four", "all five"};

    /** {@code line} about {@code thing}, which begins with a capital where a sentence does. */
    public static String about(String line, String thing) {
        StringBuilder out = new StringBuilder();
        int from = 0;
        for (int at = line.indexOf("{thing}"); at >= 0; at = line.indexOf("{thing}", from)) {
            out.append(line, from, at);
            String before = out.toString().stripTrailing();
            boolean first = before.isEmpty() || ".!?".indexOf(before.charAt(before.length() - 1)) >= 0;
            out.append(first && !thing.isEmpty() ? Character.toUpperCase(thing.charAt(0)) + thing.substring(1) : thing);
            from = at + "{thing}".length();
        }
        return out.append(line.substring(from)).toString();
    }
}
