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
package com.hexhaki.piece.fleet;

/**
 * 5.5.6 (the owner: "optimize the ships to make sure they don't lag"; the parked 5.2.8 work, finished): a lit face's squares drawn in
 * as few stretches as show its light. client/fleet/LitGeo cuts a face where her lanterns reach into squares about a block wide and
 * reads her light at each corner; a card draws a quad as two triangles, (v0, v1, v2) and (v2, v3, v0), and blends the light given at
 * their corners across them ({@link #shown}). Her light falls off a level a block, so most of a lit face is a few plain slopes: where a
 * stretch of squares shows every grid point of it within {@link #TOL} of its own light from its four corners alone, it is drawn as one
 * quad. A stretch that does not is halved along its longer side, till it does or is one square. Pure: the same on every frame for the
 * same lights, and tools/deck_eye.py's {@code cover} is this, to judge it in renders.
 */
public final class LightCover {
    /**
     * How far (block light's units, 16 a level: 0 to 240) a grid point may be shown off its own light: a quarter of a level (the Wyrm's
     * deck at night, tools/deck_eye.py: 3/255 at most off the square-by-square drawing, on 17 pixels of 576,000; half a level showed).
     */
    public static final int TOL = 4;

    private LightCover() {
    }

    /** The light at (s, t) (0 to 1 across, 0 to 1 down) of a quad whose corners hold l0 to l3 (v0 to v3), as a card blends it. */
    public static double shown(double l0, double l1, double l2, double l3, double s, double t) {
        return s >= t ? l0 + s * (l1 - l0) + t * (l2 - l1) : l0 + t * (l3 - l0) + s * (l2 - l3);
    }

    /**
     * The grid of lights {@code v} ({@code nt + 1} rows of {@code ns + 1}: v[j * (ns + 1) + i] at square corner (i, j)) in stretches,
     * written to {@code out} as (i0, j0, i1, j1) each (room for 4 ns nt ints is enough); returns how many. Together they cover the face
     * once, every grid point shown within {@code tol} of its light.
     */
    public static int cover(int[] v, int ns, int nt, int tol, int[] out) {
        return split(v, ns + 1, 0, 0, ns, nt, tol, out, 0);
    }

    static int split(int[] v, int w, int i0, int j0, int i1, int j1, int tol, int[] out, int n) {
        if (i1 - i0 == 1 && j1 - j0 == 1 || fits(v, w, i0, j0, i1, j1, tol)) {
            out[n * 4] = i0;
            out[n * 4 + 1] = j0;
            out[n * 4 + 2] = i1;
            out[n * 4 + 3] = j1;
            return n + 1;
        }
        if (i1 - i0 >= j1 - j0) {
            int mid = (i0 + i1) / 2;
            return split(v, w, mid, j0, i1, j1, tol, out, split(v, w, i0, j0, mid, j1, tol, out, n));
        }
        int mid = (j0 + j1) / 2;
        return split(v, w, i0, mid, i1, j1, tol, out, split(v, w, i0, j0, i1, mid, tol, out, n));
    }

    /** Whether the stretch (i0, j0) to (i1, j1) shows every grid point in it within {@code tol} of its light from its corners alone. */
    static boolean fits(int[] v, int w, int i0, int j0, int i1, int j1, int tol) {
        double l0 = v[j0 * w + i0];
        double l1 = v[j0 * w + i1];
        double l2 = v[j1 * w + i1];
        double l3 = v[j1 * w + i0];
        double di = i1 - i0;
        double dj = j1 - j0;
        for (int j = j0; j <= j1; j++) {
            double t = (j - j0) / dj;
            for (int i = i0; i <= i1; i++) {
                double s = (i - i0) / di;
                if (Math.abs(shown(l0, l1, l2, l3, s, t) - v[j * w + i]) > tol) {
                    return false;
                }
            }
        }
        return true;
    }
}
