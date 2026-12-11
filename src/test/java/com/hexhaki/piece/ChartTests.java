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
package com.hexhaki.piece;

import com.hexhaki.piece.fleet.Chart;

/**
 * 5.2.1 (the owner's list: "the chart table's self-updating journey map"): fleet/Chart. A point every STEP blocks of her way, never
 * closer; a jump starts a new line (no line drawn across it); her track thinned past MOST_POINTS keeps its first and last points and
 * its lines; the land charted by Minecraft's map colours (water and ice the sea, sand, leaves, snow, stone and the mesas' terracotta
 * their own; air not charted); the sea forgets a cell; MOST_CELLS kept, the oldest forgotten first; saved and read back the same;
 * drawn in the chart tile's own inks: its grid every 8 px from 2, her cross where she is (whole, at every scale), her line between her
 * points, her ring where she set out, the land in green edged in the sea beside it; every point within the chart at any length of
 * voyage; eight inks an int there and back.
 */
public final class ChartTests {
    private ChartTests() {
    }

    public static void main(String[] args) {
        Chart c = new Chart();
        Check.that(c.log(0.0, 0.0) && !c.log(10.0, 0.0) && c.log(16.0, 0.0) && c.points() == 2, "a point every 16 blocks of her way");
        // a voyage north and west, land seen on the way
        for (int i = 2; i <= 40; i++) {
            c.log(16.0 * i, -8.0 * i);
        }
        Check.that(c.see(10, -3, Chart.LAND) && !c.see(10, -3, Chart.LAND) && c.at(80, -20) == Chart.LAND && c.at(88, -20) == Chart.SEA,
            "a cell charted holds its 8 blocks");
        Check.that(c.see(10, -3, Chart.SEA) && c.at(80, -20) == Chart.SEA && c.cells() == 0, "the sea forgets a cell");
        Check.that(Chart.kind(12) == Chart.SEA && Chart.kind(5) == Chart.SEA && Chart.kind(2) == Chart.SAND && Chart.kind(7) == Chart.FOREST
            && Chart.kind(8) == Chart.SNOW && Chart.kind(11) == Chart.ROCK && Chart.kind(40) == Chart.ROCK && Chart.kind(1) == Chart.LAND
            && Chart.kind(13) == Chart.LAND && Chart.kind(0) == -1, "land charted by Minecraft's map colours");
        // an island under her line, drawn
        for (int cx = 30; cx < 36; cx++) {
            for (int cz = -20; cz < -14; cz++) {
                c.see(cx, cz, Chart.FOREST);
            }
        }
        double hx = 16.0 * 40 + 3;
        double hz = -8.0 * 40 + 3;
        byte[] px = c.draw(hx, hz);
        double[] f = c.frame(hx, hz);
        int[] here = c.pixel(hx, hz, f);
        Check.that(px.length == Chart.W * Chart.H && px[here[1] * Chart.W + here[0]] == Chart.MARK
            && px[(here[1] - 4) * Chart.W + here[0]] == Chart.MARK && px[here[1] * Chart.W + here[0] + 3] == Chart.MARK
            && px[(here[1] + 5) * Chart.W + here[0]] == Chart.PAPER, "her cross where she is, rimmed in paper");
        int[] start = c.pixel(0.5, 0.5, f);
        Check.that(px[(start[1] - 2) * Chart.W + start[0]] == Chart.ROUTE && px[(start[1] + 2) * Chart.W + start[0]] == Chart.ROUTE,
            "a ring where she set out");
        int[] mid = c.pixel(16.0 * 20 + 0.5, -8.0 * 20 + 0.5, f);
        Check.that(px[mid[1] * Chart.W + mid[0]] == Chart.ROUTE, "her line through her points");
        int[] isle = c.pixel(33 * 8.0, -17 * 8.0, f);
        int[] shore = c.pixel(36 * 8.0 + 0.6 * f[2], -17 * 8.0, f);
        Check.that(px[isle[1] * Chart.W + isle[0]] == Chart.WOOD || px[isle[1] * Chart.W + isle[0]] == Chart.ROUTE,
            "the island in its green (" + px[isle[1] * Chart.W + isle[0]] + ")");
        Check.that(px[shore[1] * Chart.W + shore[0]] == Chart.EDGE, "edged in the sea beside it (" + px[shore[1] * Chart.W + shore[0]] + ")");
        Check.that(px[2] == Chart.GRID && px[2 * Chart.W + 5] == Chart.GRID && px[Chart.W + 1] == Chart.PAPER && px[10] == Chart.GRID,
            "the tile's grid, every 8 px from 2");
        // a long voyage: every point and her cross within the chart, the cross whole
        Chart far = new Chart();
        double x = 0;
        double z = 0;
        for (int i = 0; i < 5000; i++) {
            double a = i * 0.01;
            x += 12.0 * Math.cos(a);
            z += 9.0 * Math.sin(a * 1.3);
            far.log(x, z);
        }
        Check.that(far.points() <= Chart.MOST_POINTS && far.points() > Chart.MOST_POINTS / 2, "her track thinned (" + far.points() + ")");
        int[] t = far.track();
        Check.that(t[0] == 12 && t[1] == 0, "her first point kept (" + t[0] + ", " + t[1] + ")");
        double[] ff = far.frame(x, z);
        boolean inside = true;
        for (int i = 0; i < t.length; i += 2) {
            int[] p = far.pixel(t[i] + 0.5, t[i + 1] + 0.5, ff);
            inside &= p[0] >= Chart.MARGIN - 1 && p[1] >= Chart.MARGIN - 1 && p[0] <= Chart.W - Chart.MARGIN && p[1] <= Chart.H - Chart.MARGIN;
        }
        int[] fh = far.pixel(x, z, ff);
        Check.that(inside && fh[0] >= 4 && fh[1] >= 5 && fh[0] < Chart.W - 4 && fh[1] < Chart.H - 5, "every point and her cross within the chart");
        Check.that(Math.abs(c.frame(0, 0)[2] - Chart.LEAST_SPAN / Chart.W) < 1e-9 || c.frame(0, 0)[2] > Chart.LEAST_SPAN / Chart.W,
            "never closer than 384 blocks across");
        // a jump: a new line, nothing drawn across
        Chart jump = new Chart();
        jump.log(0, 0);
        jump.log(20, 0);
        jump.log(2000, 0);
        jump.log(2020, 0);
        Check.that(jump.lineStarts().length == 1 && jump.lineStarts()[0] == 2, "a jump starts a new line");
        byte[] jp = jump.draw(2020, 0);
        double[] jf = jump.frame(2020, 0);
        int[] gap = jump.pixel(1000, 0, jf);
        Check.that(jp[gap[1] * Chart.W + gap[0]] != Chart.ROUTE, "no line across a jump");
        // the oldest land forgotten first
        Chart full = new Chart();
        for (int i = 0; i <= Chart.MOST_CELLS; i++) {
            full.see(i, 0, Chart.LAND);
        }
        Check.that(full.cells() == Chart.MOST_CELLS && full.at(0, 0) == Chart.SEA && full.at(8, 0) == Chart.LAND, "the oldest land forgotten first");
        // saved and read back
        Chart back = new Chart();
        back.load(c.track(), c.lineStarts(), c.landCells(), c.landKinds());
        Check.that(java.util.Arrays.equals(back.draw(hx, hz), px) && back.points() == c.points() && back.cells() == c.cells(), "read back the same");
        Chart jb = new Chart();
        jb.load(jump.track(), jump.lineStarts(), jump.landCells(), jump.landKinds());
        Check.that(java.util.Arrays.equals(jb.draw(2020, 0), jp), "its lines read back");
        Check.that(java.util.Arrays.equals(Chart.inks(Chart.pack(px)), px) && Chart.pack(px).length == Chart.W * Chart.H / 8, "eight inks an int");
        byte[] kinds = c.landKinds();
        Check.that(java.util.Arrays.equals(Chart.unpack(Chart.pack(kinds), kinds.length), kinds), "her land's kinds packed and back");
        int[] argb = Chart.argb(px);
        Check.that(argb[Chart.W + 1] == 0xFFD3B888 && argb[2] == 0xFFC5AA7D, "the tile's own paper and grid");
        Check.done("ChartTests");
    }
}
