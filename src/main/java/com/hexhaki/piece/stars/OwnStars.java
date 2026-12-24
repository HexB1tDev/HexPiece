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

import com.hexhaki.piece.dragon.FireMesh;

/**
 * A figure two people drew together and named: nine stars laid out by {@code seed}, the stroke through them ({@code path}: from star to
 * star), and what the partner called it. Kept with the player's family (server/StarServer), and up in their sky every clear night after.
 */
public record OwnStars(String name, int seed, byte[] path) {
    public static final int STARS = 9;
    /** So many stars at least, and so many at most, one star more than once included. */
    public static final int LEAST = 4;
    public static final int MOST = 14;
    public static final OwnStars NONE = new OwnStars("", 0, new byte[0]);

    public boolean there() {
        return this.path.length >= LEAST;
    }

    /** Where the nine stars of {@code seed} are (x to the right, y up; -1..1): three by three, each a little out of its row. */
    public static double[][] stars(int seed) {
        double[][] out = new double[STARS][];
        for (int i = 0; i < STARS; i++) {
            out[i] = new double[] {-0.74 + 0.74 * (i % 3) + 0.21 * (2.0 * FireMesh.rand(seed, i * 2 + 5) - 1.0),
                0.74 - 0.74 * (i / 3) + 0.21 * (2.0 * FireMesh.rand(seed, i * 2 + 6) - 1.0)};
        }
        return out;
    }

    /** The stroke as a word, a digit for each star; and one read again (one that cannot be drawn: none). */
    public String written() {
        StringBuilder out = new StringBuilder();
        for (byte star : this.path) {
            out.append((char) ('0' + star));
        }
        return out.toString();
    }

    public static OwnStars read(String name, int seed, String written) {
        byte[] path = new byte[written.length()];
        for (int i = 0; i < path.length; i++) {
            path[i] = (byte) (written.charAt(i) - '0');
        }
        return drawn(path) ? new OwnStars(name, seed, path) : NONE;
    }

    /** Whether {@code path} is a stroke that can be drawn: stars there are, never the same twice running, none of its lines drawn twice. */
    public static boolean drawn(byte[] path) {
        if (path == null || path.length < LEAST || path.length > MOST) {
            return false;
        }
        for (byte star : path) {
            if (star < 0 || star >= STARS) {
                return false;
            }
        }
        for (int i = 1; i < path.length; i++) {
            if (!joins(path, i, path[i])) {
                return false;
            }
        }
        return true;
    }

    /** Whether the stroke through the first {@code n} stars of {@code path} can go on to {@code star}: another one, and not over a line it has. */
    public static boolean joins(byte[] path, int n, int star) {
        if (n <= 0) {
            return true;
        }
        int last = path[n - 1];
        if (last == star) {
            return false;
        }
        for (int i = 1; i < n; i++) {
            if (path[i - 1] == last && path[i] == star || path[i - 1] == star && path[i] == last) {
                return false;
            }
        }
        return true;
    }
}
