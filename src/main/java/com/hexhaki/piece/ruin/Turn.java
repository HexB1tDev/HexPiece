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
package com.hexhaki.piece.ruin;

/** Where something stands (pure): sized about its own middle, turned, then moved. Angles in degrees. */
public final class Turn {
    /** The turning's rows: a point out = r times it, times the size, and the place. */
    private final double[] r;
    private final double[] at;
    public final double size;

    private Turn(double[] r, double[] at, double size) {
        this.r = r;
        this.at = at;
        this.size = size;
    }

    public static final Turn NONE = new Turn(new double[] {1, 0, 0, 0, 1, 0, 0, 0, 1}, new double[3], 1.0);

    public static Turn to(double x, double y, double z) {
        return new Turn(NONE.r, new double[] {x, y, z}, 1.0);
    }

    /** Then turned about the x (east) axis: its top toward the south for more than 0. */
    public Turn pitch(double degrees) {
        double c = Math.cos(Math.toRadians(degrees));
        double s = Math.sin(Math.toRadians(degrees));
        return this.then(new double[] {1, 0, 0, 0, c, -s, 0, s, c});
    }

    /** Then turned about the y (up) axis: its south toward the west... for more than 0, as the game's yaw. */
    public Turn yaw(double degrees) {
        double c = Math.cos(Math.toRadians(degrees));
        double s = Math.sin(Math.toRadians(degrees));
        return this.then(new double[] {c, 0, -s, 0, 1, 0, s, 0, c});
    }

    /** Then turned about the z (south) axis: its top toward the west for more than 0. */
    public Turn roll(double degrees) {
        double c = Math.cos(Math.toRadians(degrees));
        double s = Math.sin(Math.toRadians(degrees));
        return this.then(new double[] {c, -s, 0, s, c, 0, 0, 0, 1});
    }

    public Turn sized(double k) {
        return new Turn(this.r, this.at, this.size * k);
    }

    /** What this does to something first turned by {@code m}: the first called is the last done. */
    private Turn then(double[] m) {
        double[] o = new double[9];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                o[i * 3 + j] = this.r[i * 3] * m[j] + this.r[i * 3 + 1] * m[3 + j] + this.r[i * 3 + 2] * m[6 + j];
            }
        }
        return new Turn(o, this.at, this.size);
    }

    /** This after {@code first}: a point goes through {@code first}, then through this. */
    public Turn of(Turn first) {
        double[] p = this.out(first.at[0], first.at[1], first.at[2]);
        Turn t = this.then(first.r);
        return new Turn(t.r, p, this.size * first.size);
    }

    /** Where the point (x, y, z) of the thing itself comes to lie. */
    public double[] out(double x, double y, double z) {
        double a = x * this.size;
        double b = y * this.size;
        double c = z * this.size;
        return new double[] {this.r[0] * a + this.r[1] * b + this.r[2] * c + this.at[0], this.r[3] * a + this.r[4] * b + this.r[5] * c + this.at[1],
            this.r[6] * a + this.r[7] * b + this.r[8] * c + this.at[2]};
    }

    /** The point of the thing itself that lies at (x, y, z). */
    public double[] in(double x, double y, double z) {
        double a = x - this.at[0];
        double b = y - this.at[1];
        double c = z - this.at[2];
        double k = 1.0 / this.size;
        return new double[] {(this.r[0] * a + this.r[3] * b + this.r[6] * c) * k, (this.r[1] * a + this.r[4] * b + this.r[7] * c) * k,
            (this.r[2] * a + this.r[5] * b + this.r[8] * c) * k};
    }
}
