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
package com.hexhaki.piece.aim;

import com.hexhaki.piece.npc.HeartLines;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/** What there is to say about a gun of one's own ({@code assets/hexhaki/talk/aim.txt}, written as npc/HeartLines' are; server/AimServer). */
public final class AimLines {
    public static final String PATH = "/assets/hexhaki/talk/aim.txt";
    /** Every word of it but those of the two sides of the talk (aim/Persuasion) and of the stance (aim/Lesson.Fault). */
    public static final List<String> WORDS = List.of("heard", "cold", "hurt", "again", "yes", "no", "tomorrow", "nogun", "takes", "gasp", "wonder", "thanks", "asks", "swaps", "gives", "ready",
        "noroom", "notnow", "wrong", "stands", "aims", "first", "ten", "hit", "miss", "spent", "well", "fair", "badly", "enough", "left", "covers", "shot", "line",
        "alone", "loads");
    private static HeartLines loaded;

    private AimLines() {
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = AimLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }

    /** One of {@code temper} says {@code word} to the player they call {@code called}. */
    public static String pick(String word, String temper, int roll, String called) {
        return get().pick(word, temper, roll, called, 0L);
    }
}
