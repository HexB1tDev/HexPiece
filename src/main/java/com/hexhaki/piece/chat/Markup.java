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
package com.hexhaki.piece.chat;

import java.util.ArrayList;
import java.util.List;

/**
 * The mod's text as it is written in code, cut into runs of one look each: Minecraft's own codes ("§c", "§l", "§o", "§r"), any colour as
 * "§#E8A33D", and the symbols of {@link Glyph}, each a run of its own in its own font and colours, so a colour written before a symbol
 * goes on after it. Pure: {@link Chat} makes the runs a component.
 */
public final class Markup {
    /** A run's colour while none is written: the text's own. */
    public static final int NONE = -1;
    /** Minecraft's sixteen colours, "§0" to "§f". */
    private static final int[] CODES = {0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA, 0x555555, 0x5555FF,
        0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};

    /** {@code text} in one look: {@code colour} 0xRRGGBB or {@link #NONE}, {@code symbol} one of {@link Glyph} or a plate of {@link RankTag}. */
    public record Run(String text, int colour, boolean bold, boolean italic, boolean symbol) {
    }

    private Markup() {
    }

    /** Whether {@code text} holds a symbol or a plate, which stand in fonts of their own. */
    public static boolean pictures(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Glyph.is(text.charAt(i)) || RankTag.is(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    /** {@code rgb} written as a colour of its own. */
    public static String colour(int rgb) {
        return String.format(java.util.Locale.ROOT, "\u00a7#%06X", rgb & 0xFFFFFF);
    }

    public static List<Run> parse(String text) {
        List<Run> runs = new ArrayList<>();
        StringBuilder run = new StringBuilder();
        int colour = NONE;
        boolean bold = false;
        boolean italic = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Glyph.is(c) || RankTag.is(c)) {
                end(runs, run, colour, bold, italic);
                runs.add(new Run(String.valueOf(c), 0xFFFFFF, false, false, true));
                continue;
            }
            if (c != '\u00a7' || i + 1 >= text.length()) {
                run.append(c);
                continue;
            }
            char code = Character.toLowerCase(text.charAt(i + 1));
            int plain = Character.digit(code, 16);
            int own = code == '#' ? hex(text, i + 2) : -1;
            if (plain < 0 && own < 0 && code != 'l' && code != 'o' && code != 'r') {
                run.append(c); // not a code of ours: left as it is written
                continue;
            }
            end(runs, run, colour, bold, italic);
            i++;
            if (code == 'l') {
                bold = true;
            } else if (code == 'o') {
                italic = true;
            } else {
                bold = false; // a colour ends what came before it, as Minecraft's own do
                italic = false;
                colour = code == 'r' ? NONE : own >= 0 ? own : CODES[plain];
                i += own >= 0 ? 6 : 0;
            }
        }
        end(runs, run, colour, bold, italic);
        return runs;
    }

    /** {@code text} as it reads with no look at all (its symbols left out). */
    public static String plain(String text) {
        StringBuilder out = new StringBuilder();
        for (Run run : parse(text)) {
            if (!run.symbol()) {
                out.append(run.text());
            }
        }
        return out.toString();
    }

    /** The six hex digits at {@code from}, or -1. */
    private static int hex(String text, int from) {
        if (from + 6 > text.length()) {
            return -1;
        }
        int value = 0;
        for (int i = from; i < from + 6; i++) {
            int digit = Character.digit(text.charAt(i), 16);
            if (digit < 0) {
                return -1;
            }
            value = value << 4 | digit;
        }
        return value;
    }

    private static void end(List<Run> runs, StringBuilder run, int colour, boolean bold, boolean italic) {
        if (run.length() > 0) {
            runs.add(new Run(run.toString(), colour, bold, italic, false));
            run.setLength(0);
        }
    }
}
