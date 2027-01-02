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
package com.hexhaki.piece.yami;

import com.hexhaki.piece.yami.DarkArt.Lie;

/**
 * The flat of a sea of the darkness, laid on the ground as it is: pieces of rings round a middle. A piece over even ground is one quad; one
 * that has a step under it is cut along the edges of the blocks, every part lying on its own block and a sheet of it running down the side of
 * the step. Where there is no ground there is none of it.
 */
final class DarkSea {
    /** How far every part reaches over its neighbour, so that no ground glints between two. */
    private static final double LAP = 0.008;
    private static final int MOST = 16;

    private static final double[] Q = new double[12];
    private static final float[] UV = new float[8];
    /** The piece, and what is left of it while it is cut (x, z each). */
    private static final double[] PIECE = new double[8];
    private static double[] part = new double[MOST * 2];
    private static double[] next = new double[MOST * 2];
    private static double[] high = new double[64];

    /** How the picture lies on a ring: along it ({@code ua} times round), against its breadth, and where it starts; the row, and the breadth it covers. */
    private static double ua;
    private static double uo;
    private static double u0;
    private static double row;
    private static double inner;
    private static double broad;
    private static double middle;

    private DarkSea() {
    }

    static void picture(double along, double slant, double from, int top, double in, double breadth) {
        ua = along;
        uo = slant;
        u0 = from;
        row = top;
        inner = in;
        broad = breadth;
    }

    /** The {@code i}-th of {@code sides} pieces of a ring from {@code in} to {@code out}. */
    static void piece(Ink ink, double x, double y, double z, double in, double out, int i, int sides, double over, Lie lie) {
        double a0 = i * Math.PI * 2.0 / sides;
        double a1 = (i + 1) * Math.PI * 2.0 / sides + LAP / out;
        middle = (a0 + a1) * 0.5;
        double west = 1.0E9;
        double east = -1.0E9;
        double north = 1.0E9;
        double south = -1.0E9;
        for (int k = 0; k < 4; k++) {
            double a = k == 1 || k == 2 ? a1 : a0;
            double o = k < 2 ? in : out + LAP;
            double px = PIECE[k * 2] = Math.cos(a) * o;
            double pz = PIECE[k * 2 + 1] = Math.sin(a) * o;
            west = Math.min(west, px);
            east = Math.max(east, px);
            north = Math.min(north, pz);
            south = Math.max(south, pz);
            uv(k, a, o);
        }
        if (lie == null) {
            whole(ink, x, y + over, z);
            return;
        }
        double fx = lie.east();
        double fz = lie.south();
        int i0 = (int) Math.floor(west + fx);
        int k0 = (int) Math.floor(north + fz);
        int nx = (int) Math.floor(east + fx) - i0 + 1;
        int nz = (int) Math.floor(south + fz) - k0 + 1;
        if (nx * nz > high.length) {
            high = new double[nx * nz * 2];
        }
        boolean even = true;
        for (int k = 0; k < nz; k++) {
            for (int j = 0; j < nx; j++) {
                double h = high[k * nx + j] = lie.at(i0 + j + 0.5 - fx, k0 + k + 0.5 - fz);
                even &= h == high[0];
            }
        }
        if (even) {
            whole(ink, x, y + over + high[0], z);
            return;
        }
        for (int k = 0; k < nz; k++) {
            double edge = k0 + k - fz;
            for (int j = 0; j < nx; ) {
                double h = high[k * nx + j];
                int to = j + 1;
                while (to < nx && high[k * nx + to] == h) {
                    to++;
                }
                if (h == h) { // ground there
                    int n = cut(i0 + j - fx - over, i0 + to - fx + over, edge - over, edge + 1.0 + over); // as far out as what runs down beside it
                    lay(ink, x, y + over + h, z, n);
                }
                j = to;
            }
            for (int j = 0; j < nx; j++) {
                double h = high[k * nx + j];
                if (j + 1 < nx) {
                    side(ink, x, y, z, 0, i0 + j + 1 - fx, edge, h, high[k * nx + j + 1], over);
                }
                if (k + 1 < nz) {
                    side(ink, x, y, z, 1, edge + 1.0, i0 + j - fx, h, high[(k + 1) * nx + j], over);
                }
            }
        }
    }

    private static void whole(Ink ink, double x, double y, double z) {
        if (y != y) {
            return;
        }
        for (int k = 0; k < 4; k++) {
            Q[k * 3] = x + PIECE[k * 2];
            Q[k * 3 + 1] = y;
            Q[k * 3 + 2] = z + PIECE[k * 2 + 1];
        }
        ink.quad(Q, UV, 1.0);
    }

    /** What of the piece lies within a rectangle, into {@link #part}: how many corners it has. */
    private static int cut(double west, double east, double north, double south) {
        System.arraycopy(PIECE, 0, part, 0, 8);
        int n = 4;
        n = cut(n, 0, west, 1.0);
        n = cut(n, 0, east, -1.0);
        n = cut(n, 1, north, 1.0);
        return cut(n, 1, south, -1.0);
    }

    private static int cut(int n, int axis, double at, double side) {
        int m = 0;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            double a = (part[i * 2 + axis] - at) * side;
            double b = (part[j * 2 + axis] - at) * side;
            if (a >= 0.0) {
                next[m * 2] = part[i * 2];
                next[m * 2 + 1] = part[i * 2 + 1];
                m++;
            }
            if (a >= 0.0 != b >= 0.0) {
                double k = a / (a - b);
                next[m * 2] = part[i * 2] + (part[j * 2] - part[i * 2]) * k;
                next[m * 2 + 1] = part[i * 2 + 1] + (part[j * 2 + 1] - part[i * 2 + 1]) * k;
                m++;
            }
        }
        double[] kept = next;
        next = part;
        part = kept;
        return m;
    }

    /** {@link #part} flat at a height. */
    private static void lay(Ink ink, double x, double y, double z, int n) {
        for (int from = 1; from + 1 < n; from += 2) {
            corner(0, x, y, z, part[0], part[1]);
            for (int k = 0; k < 3; k++) {
                int at = Math.min(from + k, n - 1);
                corner(k + 1, x, y, z, part[at * 2], part[at * 2 + 1]);
            }
            ink.quad(Q, UV, 1.0);
        }
    }

    /**
     * Down the side between two blocks of different heights {@code h} and {@code beyond}: on the line {@code line} across {@code axis} (0: x,
     * 1: z), for the one block from {@code from} on along the other.
     */
    private static void side(Ink ink, double x, double y, double z, int axis, double line, double from, double h, double beyond, double over) {
        if (!(Math.abs(h - beyond) > 0.001)) {
            return;
        }
        double least = 1.0E9;
        double most = -1.0E9;
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            double a = PIECE[i * 2 + axis] - line;
            double b = PIECE[j * 2 + axis] - line;
            if (a >= 0.0 != b >= 0.0) {
                double at = PIECE[i * 2 + 1 - axis] + (PIECE[j * 2 + 1 - axis] - PIECE[i * 2 + 1 - axis]) * a / (a - b);
                least = Math.min(least, at);
                most = Math.max(most, at);
            }
        }
        least = Math.max(least, from - over);
        most = Math.min(most, from + 1.0 + over);
        if (most - least < 1.0E-4) {
            return;
        }
        double off = line + (h > beyond ? over : -over); // before the lower block's side of the step
        double top = y + Math.max(h, beyond) + over;
        double foot = y + Math.min(h, beyond);
        for (int k = 0; k < 4; k++) {
            double along = k == 1 || k == 2 ? most : least;
            corner(k, x, k < 2 ? top : foot, z, axis == 0 ? off : along, axis == 0 ? along : off);
        }
        ink.quad(Q, UV, 1.0);
    }

    private static void corner(int k, double x, double y, double z, double px, double pz) {
        Q[k * 3] = x + px;
        Q[k * 3 + 1] = y;
        Q[k * 3 + 2] = z + pz;
        double c = Math.cos(middle);
        double s = Math.sin(middle);
        uv(k, middle + Math.atan2(pz * c - px * s, px * c + pz * s), Math.sqrt(px * px + pz * pz));
    }

    private static void uv(int k, double a, double o) {
        UV[k * 2] = (float) (a / (Math.PI * 2.0) * ua + o * uo + u0);
        UV[k * 2 + 1] = (float) ((row + 1.0 + 254.0 * Math.max(0.0, Math.min(1.0, (o - inner) / broad))) / Ink.HIGH);
    }
}
