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
 * What of a model lies in the picture and faces the viewer (pure; client/fleet/LitGeo asks it for every bone of a ship). A ship is up to
 * 27,000 faces laid down by the processor every frame; aboard her most are behind the viewer or turned away. Both answers come out of the
 * whole matrix a point goes through on its way to the screen (projection x view x pose), so the view's bobbing, a changed field of view
 * and a bone's own turn are all in them:
 * <ul>
 * <li>the picture's four edges, as planes in the model's own frame ({@link #hides}), taken a little wide ({@link #WIDE});
 * <li>the eye, the one point every line of sight runs through, in the model's own frame ({@link #sees}); a flat view (a menu's) has none.
 * </ul>
 */
public final class FaceCull {
    /** The picture taken this much wider than it is: a shader pack may shift what it draws by a little. */
    public static final double WIDE = 1.1;
    /** An eye this near a box (blocks) may look into it past the picture's near edge: every face of it is drawn. */
    public static final double NEAR = 0.25;
    /** A float's wobble. */
    static final double SLACK = 1.0E-3;

    private final double[] m = new double[16];
    private final double[] edges = new double[16];
    private boolean eye;
    private double ex;
    private double ey;
    private double ez;

    /** The matrices as JOML writes them out (column by column): {@code picture} the projection x the view, {@code pose} the model's own. */
    public void set(float[] picture, float[] pose) {
        for (int c = 0; c < 4; c++) {
            for (int r = 0; r < 4; r++) {
                double sum = 0.0;
                for (int k = 0; k < 4; k++) {
                    sum += (double) picture[k * 4 + r] * pose[c * 4 + k];
                }
                this.m[c * 4 + r] = sum;
            }
        }
        for (int e = 0; e < 4; e++) {
            int row = e >> 1;
            double sign = (e & 1) == 0 ? 1.0 : -1.0;
            double a = WIDE * this.m[3] + sign * this.m[row];
            double b = WIDE * this.m[7] + sign * this.m[4 + row];
            double c = WIDE * this.m[11] + sign * this.m[8 + row];
            double d = WIDE * this.m[15] + sign * this.m[12 + row];
            double len = Math.sqrt(a * a + b * b + c * c);
            boolean none = !(len > 1.0E-9);
            this.edges[e * 4] = none ? 0.0 : a / len;
            this.edges[e * 4 + 1] = none ? 0.0 : b / len;
            this.edges[e * 4 + 2] = none ? 0.0 : c / len;
            this.edges[e * 4 + 3] = none ? Double.MAX_VALUE : d / len;
        }
        this.eye();
    }

    /** The point whose place on the screen has no answer: x, y and depth all nothing there. */
    private void eye() {
        double[] m = this.m;
        double a = m[0];
        double b = m[4];
        double c = m[8];
        double d = m[1];
        double e = m[5];
        double f = m[9];
        double g = m[3];
        double h = m[7];
        double i = m[11];
        double p = e * i - f * h;
        double q = f * g - d * i;
        double r = d * h - e * g;
        double det = a * p + b * q + c * r;
        double size = Math.sqrt((a * a + b * b + c * c) * (d * d + e * e + f * f) * (g * g + h * h + i * i));
        this.eye = Math.abs(det) > 1.0E-6 * size && size > 0.0;
        if (!this.eye) {
            return;
        }
        double x = -m[12];
        double y = -m[13];
        double z = -m[15];
        this.ex = (p * x + (c * h - b * i) * y + (b * f - c * e) * z) / det;
        this.ey = (q * x + (a * i - c * g) * y + (c * d - a * f) * z) / det;
        this.ez = (r * x + (b * g - a * h) * y + (a * e - b * d) * z) / det;
    }

    /** Whether the view has an eye at all (a menu's flat picture has none: every face of it is drawn). */
    public boolean hasEye() {
        return this.eye;
    }

    public double[] where() {
        return new double[] {this.ex, this.ey, this.ez};
    }

    /** Whether the ball about (x, y, z) lies wholly past one of the picture's edges. */
    public boolean hides(double x, double y, double z, double radius) {
        double[] e = this.edges;
        for (int k = 0; k < 16; k += 4) {
            if (e[k] * x + e[k + 1] * y + e[k + 2] * z + e[k + 3] < -radius) {
                return true;
            }
        }
        return false;
    }

    /** How far (blocks) the eye is in front of the plane {@code nx x + ny y + nz z = d} (a unit normal, out of the box). */
    public double ahead(double nx, double ny, double nz, double d) {
        return nx * this.ex + ny * this.ey + nz * this.ez - d;
    }

    /** Whether a face whose plane the eye is {@code ahead} of shows, on a box the eye is {@code most} ahead of at best. */
    public static boolean sees(double ahead, double most) {
        return ahead > -SLACK || most < NEAR;
    }
}
