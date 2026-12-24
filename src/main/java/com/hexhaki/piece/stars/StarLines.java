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
package com.hexhaki.piece.stars;

import com.hexhaki.piece.npc.HeartLines;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** What a partner says under the stars (assets/hexhaki/talk/stars.txt, written as hearts.txt is). */
public final class StarLines {
    public static final String PATH = "/assets/hexhaki/talk/stars.txt";
    private static HeartLines loaded;

    private StarLines() {
    }

    /**
     * Every word there is to have lines for. Why they cannot: noday, clouds, roof, noroom, notnow, sailing. Then lying down, a figure shown
     * ({figure} its name, {count} its stars), shown again, done together, one of their own asked for, named, found again; the names
     * themselves; what falls, a wish; the end of it, dawn, rain; out of nowhere; looked at instead of the sky.
     */
    public static List<String> words() {
        List<String> out = new ArrayList<>(List.of("noday", "clouds", "roof", "noroom", "notnow", "sailing", "arrive", "show", "stuck", "helped", "draw", "name", "named",
            "remember", "falls", "wished", "shower", "free", "dawn", "rain", "up", "idle", "look"));
        for (StarFigure figure : StarFigure.values()) {
            out.add(figure.word());
        }
        return out;
    }

    /** {@code line} about the figure {@code title} of {@code count} stars; a title in the middle of it has a small "the". */
    public static String about(String line, String title, int count) {
        String said = line.replace("{count}", Integer.toString(count));
        int at = said.indexOf("{figure}");
        while (at >= 0) {
            boolean first = at == 0 || at >= 2 && ".!?".indexOf(said.charAt(at - 2)) >= 0;
            String name = !first && title.startsWith("The ") ? "the " + title.substring(4) : title;
            said = said.substring(0, at) + name + said.substring(at + 8);
            at = said.indexOf("{figure}", at + name.length());
        }
        return said;
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = StarLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : HeartLines.read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }
}
