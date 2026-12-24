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

/**
 * The figures the people of this sea see in its stars, HexPiece's own: each a handful of stars and the one stroke that joins them
 * ({@link #path}: from star to star, over none of its lines twice, so that it can be drawn without lifting the hand). A star's place is
 * ({@code x} to the right, {@code y} up), the whole figure within -1..1. What there is to tell of each is in talk/stars.txt ("tell_...").
 */
public enum StarFigure {
    HOOK("The Fish-hook", new double[][] {{0.30, 0.95}, {0.30, 0.42}, {0.30, -0.12}, {0.14, -0.66}, {-0.36, -0.86}, {-0.74, -0.46}, {-0.40, -0.10}}, 0, 1, 2, 3, 4, 5, 6),
    SHIP("The Little Ship", new double[][] {{-0.95, -0.30}, {-0.52, -0.80}, {0.52, -0.80}, {0.95, -0.30}, {0.06, -0.24}, {0.06, 0.92}, {-0.62, 0.22}}, 4, 5, 6, 4, 0, 1, 2, 3, 4),
    HEART("The Heart", new double[][] {{0.0, -0.90}, {-0.62, -0.28}, {-0.86, 0.38}, {-0.42, 0.80}, {0.0, 0.36}, {0.42, 0.80}, {0.86, 0.38}, {0.62, -0.28}}, 0, 1, 2, 3, 4, 5, 6, 7, 0),
    FISH("The Flying Fish", new double[][] {{0.95, 0.06}, {0.26, 0.52}, {-0.44, 0.04}, {-0.95, 0.52}, {-0.90, -0.46}, {0.26, -0.40}}, 0, 1, 2, 3, 4, 2, 5, 0),
    GULL("The Gull", new double[][] {{-0.98, 0.02}, {-0.50, 0.46}, {0.0, -0.10}, {0.50, 0.46}, {0.98, 0.02}}, 0, 1, 2, 3, 4),
    CROWN("The Paper Crown", new double[][] {{-0.76, -0.60}, {-0.94, 0.46}, {-0.42, -0.02}, {0.0, 0.76}, {0.42, -0.02}, {0.94, 0.46}, {0.76, -0.60}}, 0, 1, 2, 3, 4, 5, 6, 0),
    CAT("The Ship's Cat", new double[][] {{0.0, -0.88}, {-0.60, -0.54}, {-0.80, 0.08}, {-0.66, 0.86}, {-0.22, 0.44}, {0.22, 0.44}, {0.66, 0.86}, {0.80, 0.08}, {0.60, -0.54}},
        0, 1, 2, 3, 4, 5, 6, 7, 8, 0),
    LANTERN("The Lantern", new double[][] {{0.0, 0.96}, {-0.48, 0.44}, {-0.48, -0.42}, {0.0, -0.90}, {0.48, -0.42}, {0.48, 0.44}}, 0, 1, 2, 3, 4, 5, 0),
    WHALE("The Sleeping Whale", new double[][] {{-0.96, -0.12}, {-0.52, 0.36}, {0.06, 0.34}, {0.52, 0.02}, {0.96, 0.52}, {0.92, -0.18}, {0.24, -0.46}, {-0.54, -0.52}},
        0, 1, 2, 3, 4, 5, 6, 7, 0),
    KEY("The Lost Key", new double[][] {{-0.94, 0.10}, {-0.58, 0.50}, {-0.20, 0.10}, {-0.58, -0.30}, {0.44, 0.10}, {0.94, 0.10}, {0.94, -0.42}}, 2, 1, 0, 3, 2, 4, 5, 6),
    ROSE("The Compass Rose", new double[][] {{0.0, 0.98}, {0.30, 0.30}, {0.98, 0.0}, {0.30, -0.30}, {0.0, -0.98}, {-0.30, -0.30}, {-0.98, 0.0}, {-0.30, 0.30}},
        0, 1, 2, 3, 4, 5, 6, 7, 0);

    public final String title;
    public final double[][] stars;
    public final int[] path;

    StarFigure(String title, double[][] stars, int... path) {
        this.title = title;
        this.stars = stars;
        this.path = path;
    }

    /** Whether its stroke ends where it began. */
    public boolean closed() {
        return this.path[0] == this.path[this.path.length - 1];
    }

    /** Its word in talk/stars.txt. */
    public String word() {
        return "tell_" + this.name().toLowerCase(java.util.Locale.ROOT);
    }

    public static StarFigure byOrdinal(int ordinal) {
        StarFigure[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : HOOK;
    }
}
