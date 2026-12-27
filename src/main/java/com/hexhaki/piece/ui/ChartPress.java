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
package com.hexhaki.piece.ui;

import com.hexhaki.piece.island.Chart;
import com.hexhaki.piece.island.Marks;
import java.util.ArrayList;
import java.util.List;

/**
 * What a press or a key on the chart asks of the server (pure): a mark made, changed or rubbed out, or something to be led to (island/Marks:
 * ADD to FOLLOW, whose target is the mark's name). This side's own chart has it at once; the server's answer comes over it.
 */
public record ChartPress(int op, Marks.Mark mark) {
    static ChartPress follow(String target) {
        return new ChartPress(Marks.FOLLOW, new Marks.Mark(0, 0, 0, 0, target));
    }

    private static List<ChartPress> all(ChartPress... of) {
        List<ChartPress> out = new ArrayList<>();
        for (ChartPress p : of) {
            if (p != null) {
                out.add(p);
            }
        }
        return out;
    }

    /** A press on what ChartView.at names. A name being typed is kept first, whatever is pressed. */
    public static List<ChartPress> on(LogbookView.Layout l, LogbookView.State s, String at) {
        if (at.equals("chart:name") && s.naming) {
            return List.of();
        }
        ChartPress kept = ChartMarks.named(s);
        ChartPress asked = ChartMarks.click(s, at);
        ChartPress made = at.equals("chart:pin") && Chart.here ? ChartMarks.add(s, Chart.x, Chart.z) : null;
        ChartView.click(l, s, at);
        return all(kept, asked, made);
    }

    /** Whether a mark can be made at what ChartView.at names: anywhere on the sea itself. */
    public static boolean open(String at) {
        return at.equals("chart:sea") || at.startsWith("chart:isle:") || at.startsWith("chart:place:") || at.startsWith("chart:hold:") || at.equals("chart:dragon") || at.equals("chart:kraken");
    }

    /** The mouse's other button at (x, y): a mark there, its name asked for. */
    public static List<ChartPress> mark(LogbookView.Layout l, LogbookView.State s, double x, double y) {
        int[] b = ChartView.sea(l);
        ChartPress kept = ChartMarks.named(s);
        double at = ChartView.midX(s) + (x - (b[0] + b[2]) / 2.0) * s.chartScale;
        double by = ChartView.midZ(s) + (y - (b[1] + b[3]) / 2.0) * s.chartScale;
        return all(kept, ChartMarks.add(s, at, by));
    }

    /** The page left: a name being typed is kept. */
    public static List<ChartPress> left(LogbookView.State s) {
        return all(ChartMarks.named(s));
    }

    /** A letter typed: whether it was a mark's name's. */
    public static boolean typed(LogbookView.State s, char ch) {
        if (!s.naming || !Marks.typable(ch)) {
            return false;
        }
        if (s.markTyped.length() < Marks.NAME && !(ch == ' ' && (s.markTyped.isEmpty() || s.markTyped.endsWith(" ")))) {
            s.markTyped += ch;
        }
        return true;
    }

    /** A key while a name is typed: backspace rubs out, Enter keeps the name, Escape leaves the mark as it was called. */
    public static List<ChartPress> key(LogbookView.State s, int key) {
        if (key == 259 && !s.markTyped.isEmpty()) {
            s.markTyped = s.markTyped.substring(0, s.markTyped.length() - 1);
        } else if (key == 257 || key == 335) {
            return all(ChartMarks.named(s));
        } else if (key == 256) {
            s.naming = false;
        }
        return List.of();
    }
}
