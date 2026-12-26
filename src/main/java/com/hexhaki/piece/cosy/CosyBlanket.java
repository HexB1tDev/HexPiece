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
package com.hexhaki.piece.cosy;

/**
 * The blanket over two in bed (pure): cloth laid over both bodies as they lie ({@link CosyScene}), tenting down from every shoulder, hip and
 * knee to the mattress, folded over at the top, hanging a little past the bed's sides and its foot, and rising and falling with their
 * breath. Drawn as a sheet of quads in the bed's frame.
 */
public final class CosyBlanket {
    /** Squares across and along; the turned-down hem's rows. */
    static final int ACROSS = 22;
    static final int ALONG = 18;
    /** How far down the bed it ends, and how far past the sides it hangs (blocks). */
    public static final double FOOT = -1.61;
    static final double HANG = 0.20;
    static final double TOES = -1.43;
    /** How steeply cloth falls away from what holds it up. */
    static final double FALL = 1.15;
    /** How far about each point it is held up it lies level (blocks). */
    static final double HELD = 0.13;
    /** Over what it lies on (blocks); how many of its rows are turned down at the hem. */
    static final double OVER = 0.035;
    static final int HEM = 3;
    /** How far down a leg its knee is (the model's pixels), and how much of what the thigh is drawn up the shin is folded back again. */
    static final double KNEE = 6.0;
    static final double FOLDS = 1.7;
    /** Where on a body it ends (the model's pixels down from the neck). */
    static final double WAIST = 9.6;
    /** A quilt on the ground: half its breadth, where it ends over the pillows and at the feet (h), how thick it is. */
    static final double SPREAD = 1.12;
    static final double SPREAD_HEAD = 0.46;
    static final double SPREAD_FOOT = -1.62;
    public static final double THICK = 0.07;
    /** Drawn up over both heads it ends here, behind them (h). */
    static final double HOOD = 0.45;

    private CosyBlanket() {
    }

    /** Corners of a body it lies on: the model's pixels, and which leg's fold moves it (0 none, 1 right, 2 left). */
    private static final double[][] BODY = body();

    private static double[][] body() {
        java.util.List<double[]> out = new java.util.ArrayList<>();
        for (double y : new double[] {1.0, 3.0, 5.5, 8.0, 11.0}) {
            for (double x : new double[] {-4.0, 0.0, 4.0}) {
                out.add(new double[] {x, y, -2.0, 0.0});
                out.add(new double[] {x, y, 2.0, 0.0});
            }
        }
        for (int leg = 1; leg <= 2; leg++) {
            double at = leg == 1 ? -2.0 : 2.0;
            for (double y : new double[] {0.0, 4.0, 8.0, 12.0}) {
                for (double x : new double[] {-2.0, 2.0}) {
                    out.add(new double[] {at + x, y, -2.0, leg});
                    out.add(new double[] {at + x, y, 2.0, leg});
                }
            }
        }
        return out.toArray(new double[0][]);
    }

    /** What holds the blanket up now: points in the bed's frame, of both of them. */
    static double[][] props(double[] c, double chest) {
        double[][] out = new double[BODY.length * 2][3];
        int n = 0;
        for (int who = 0; who < 2; who++) {
            int body = who == 0 ? CosyScene.HEAD : CosyScene.ME;
            double curl = c[who == 0 ? CosyScene.CURL : CosyScene.MY_CURL];
            double more = who == 0 ? c[CosyScene.CURL_MORE] : curl * 0.3;
            for (double[] b : BODY) {
                double y = b[1];
                double z = b[2];
                if (b[3] > 0.0) {
                    // the legs drawn up: turned forward about the hip
                    double a = Math.toRadians(curl + (b[3] == (c[body + CosyScene.ROLL] > 0.0 ? 1.0 : 2.0) ? more : 0.0));
                    double thigh = Math.min(KNEE, b[1]);
                    double shin = b[1] - thigh;
                    double back = a * (1.0 - FOLDS); // (the shin folded back at the knee)
                    y = 12.0 + thigh * Math.cos(a) + shin * Math.cos(back) + b[2] * Math.sin(shin > 0.0 ? back : a);
                    z = b[2] * Math.cos(shin > 0.0 ? back : a) - thigh * Math.sin(a) - shin * Math.sin(back);
                } else if (who == 0 && b[2] < 0.0 && b[1] > 2.0 && b[1] < 7.0) {
                    z -= 1.5 * chest;
                }
                CosyScene.body(c, body, b[0], y, z, out[n]);
                if (out[n][2] < TOES) {
                    out[n][2] = TOES; // the knees bend for it: nobody's feet stick out
                    out[n][1] = Math.min(out[n][1], 0.26);
                }
                if (b[3] == 0.0 && who == 0) {
                    out[n][1] += 0.006 * c[CosyScene.BREATH];
                }
                n++;
            }
        }
        return out;
    }

    /**
     * Their arms, which lie on the blanket or under it: a row for each half of each arm, from (0..2) to (3..5) in the bed's frame, how thick it
     * is (6), and whether it lies on it, by where its hand is (7: 1 on it, 0 under it).
     */
    static double[][] arms(double[] c, double[][] props) {
        double[][] out = new double[8][8];
        double[][] arm = new double[3][3];
        for (int i = 0; i < 4; i++) {
            int body = i < 2 ? CosyScene.HEAD : CosyScene.ME;
            double px = (i < 2 ? c[CosyScene.WIDE] : CosyScene.MINE) / 16.0;
            CosyBody.arm(c, body, i % 2, 1.0, arm);
            double[] bent = CosyLimb.bend(arm[0], arm[1], arm[2], px);
            double on = CosyScene.smooth((bent[4] - height(props, bent[3], bent[5]) + 0.09) / 0.10);
            for (int k = 0; k < 3; k++) {
                out[i * 2][k] = arm[0][k];
                out[i * 2][3 + k] = bent[k];
                out[i * 2 + 1][k] = bent[k];
                out[i * 2 + 1][3 + k] = bent[3 + k];
            }
            for (int half = 0; half < 2; half++) {
                out[i * 2 + half][6] = 2.3 * px;
                out[i * 2 + half][7] = on;
            }
        }
        return out;
    }

    /** The cloth's height {@code up} at a place of the bed with their arms: pressed down under one that lies on it, held up by one under it. */
    static double pressed(double[][] arms, double r, double h, double up) {
        double out = up;
        for (double[] a : arms) {
            double x = a[3] - a[0];
            double z = a[5] - a[2];
            double k = Math.max(0.0, Math.min(1.0, ((r - a[0]) * x + (h - a[2]) * z) / Math.max(1.0E-6, x * x + z * z)));
            double away = Math.max(0.0, Math.hypot(r - a[0] - x * k, h - a[2] - z * k) - a[6] - 0.04);
            double middle = a[1] + (a[4] - a[1]) * k;
            double under = Math.max(0.03, middle - a[6] - 0.03 + 1.6 * away);
            double over = middle + a[6] + 0.01 - 1.6 * away;
            out += Math.min(0.0, under - out) * a[7];
            out += Math.max(0.0, over - out) * (1.0 - a[7]);
        }
        return out;
    }

    /** As far down as an arm presses it at (r, h): onto the bodies under it and never through them. */
    static double firm(double[][] props, double r, double h) {
        double top = 0.03;
        for (int i = 0; i < 2 * BODY.length; i++) {
            if (BODY[i % BODY.length][3] == 0.0) {
                double[] p = props[i];
                top = Math.max(top, p[1] + 0.012 - 2.2 * Math.max(0.0, Math.hypot(r - p[0], h - p[2]) - HELD));
            }
        }
        return top;
    }

    /** ... and both heads and all their arms, for a blanket drawn up over them. */
    private static double[][] heads(double[] c, double[][] props) {
        double[][] out = java.util.Arrays.copyOf(props, props.length + 36 + 48);
        int n = props.length;
        for (int body : new int[] {CosyScene.HEAD, CosyScene.ME}) {
            for (double x = -4.5; x <= 4.5; x += 4.5) {
                for (double y = -8.5; y <= 0.0; y += 4.25) {
                    for (double z = -4.5; z <= 4.5; z += 9.0) {
                        out[n] = new double[3];
                        CosyScene.head(c, body, x, y, z, out[n++]);
                    }
                }
            }
            for (double x : new double[] {-8.5, -5.0, 5.0, 8.5}) {
                for (double y : new double[] {-0.5, 5.0, 11.0}) {
                    for (double z = -2.5; z <= 2.5; z += 5.0) {
                        out[n] = new double[3];
                        CosyScene.body(c, body, x, y, z, out[n++]);
                    }
                }
            }
        }
        return out;
    }

    /** How high the cloth lies at a place of the bed. */
    static double height(double[][] props, double r, double h) {
        double top = 0.03;
        for (double[] p : props) {
            double dr = r - p[0];
            double dh = h - p[2];
            double u = p[1] + OVER - FALL * Math.max(0.0, Math.sqrt(dr * dr + dh * dh) - HELD);
            if (u > top) {
                top = u;
            }
        }
        return top;
    }

    /**
     * Draws it: over a bed {@code half} blocks to either side of the middle, {@code chest} how full the spouse's
     * is; the cloth's own places (u, v of 1: across, down; the hem's in the top eighth) go with each face.
     */
    public static void draw(double[] c, double half, double chest, CosyLimb.Sink to) {
        draw(c, half, chest, -1.0, 0, to);
    }

    /** ... {@code covers} ticks since it began to matter that it can go over their heads (cosy/CosyCovers; negative: it does not). */
    public static void draw(double[] c, double half, double chest, double covers, int seed, CosyLimb.Sink to) {
        draw(c, half, chest, covers, seed, false, to);
    }

    /**
     * ... {@code own}: through the player's own eyes it is drawn up to their chin. Their body is not in their own view, and the bare mattress
     * where it lies would look like a gap between the two.
     */
    public static void draw(double[] c, double half, double chest, double covers, int seed, boolean own, CosyLimb.Sink to) {
        double over = CosyCovers.up(covers);
        double[][] props = over > 0.0 ? heads(c, props(c, chest)) : props(c, chest);
        double[][] arms = arms(c, props);
        int w = ACROSS + 3;
        int rows = ALONG + 1;
        double[][][] at = new double[rows][w][3];
        double[][] up = new double[rows][w];
        for (int i = 0; i < rows; i++) {
            double k = (double) i / ALONG;
            for (int j = 0; j <= ACROSS; j++) {
                double r = -half + 2.0 * half * j / ACROSS;
                double top = own ? snug(c, r) : top(c, r);
                top += (HOOD - top) * over;
                double h = top + (FOOT - top) * k;
                up[i][j] = height(props, r, h);
                if (over > 0.0) {
                    // down behind their heads, so that the two of them are in there whole
                    up[i][j] = 0.03 + (up[i][j] - 0.03) * (1.0 - over * (1.0 - CosyScene.smooth((HOOD - h) / 0.17))) + over * CosyCovers.pokes(r, h, covers, seed);
                }
                at[i][j + 1][0] = r;
                at[i][j + 1][2] = h;
            }
        }
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j <= ACROSS; j++) {
                // softened by its neighbours, never below what holds it up
                double sum = 0.0;
                int n = 0;
                for (int a = Math.max(0, i - 1); a <= Math.min(rows - 1, i + 1); a++) {
                    for (int b = Math.max(0, j - 1); b <= Math.min(ACROSS, j + 1); b++) {
                        sum += up[a][b];
                        n++;
                    }
                }
                double crease = 0.006 * Math.sin(at[i][j + 1][0] * 23.0 + at[i][j + 1][2] * 9.0) + 0.004 * Math.sin(at[i][j + 1][2] * 31.0 - at[i][j + 1][0] * 7.0);
                double u = Math.max(up[i][j], sum / n) + crease;
                double low = Math.max(pressed(arms, at[i][j + 1][0], at[i][j + 1][2], u), firm(props, at[i][j + 1][0], at[i][j + 1][2]));
                at[i][j + 1][1] = u + (low - u) * (1.0 - over);
                if (own) {
                    at[i][j + 1][1] = Math.min(at[i][j + 1][1], sight(c, at[i][j + 1][2]) + 4.0 * over);
                }
            }
            // over the sides
            for (int side = 0; side < 2; side++) {
                double[] edge = at[i][side == 0 ? 1 : w - 2];
                double[] low = at[i][side == 0 ? 0 : w - 1];
                low[0] = edge[0] + (side == 0 ? -0.05 : 0.05);
                low[1] = -HANG;
                low[2] = edge[2];
            }
        }
        for (int i = 0; i + 1 < rows; i++) {
            for (int j = 0; j + 1 < w; j++) {
                face(to, at[i][j], at[i][j + 1], at[i + 1][j + 1], at[i + 1][j], (double) j / (w - 1), 0.125 + 0.875 * i / ALONG, (double) (j + 1) / (w - 1),
                    0.125 + 0.875 * (i + 1) / ALONG);
            }
        }
        for (int j = 0; j + 1 < w; j++) {
            // the hem turned down over it (along the cloth's own rows, so that it never dips under them), and down over the foot
            double u0 = (double) j / (w - 1);
            double u1 = (double) (j + 1) / (w - 1);
            for (int i = 0; i < HEM; i++) {
                face(to, over(at[i][j]), over(at[i][j + 1]), over(at[i + 1][j + 1]), over(at[i + 1][j]), u0, 0.085 * i / HEM, u1, 0.085 * (i + 1) / HEM);
            }
            face(to, at[0][j], at[0][j + 1], over(at[0][j + 1]), over(at[0][j]), u0, 0.085, u1, 0.12);
            double[] c0 = at[rows - 1][j];
            double[] c1 = at[rows - 1][j + 1];
            face(to, c0, c1, new double[] {c1[0], -HANG, c1[2] - 0.05}, new double[] {c0[0], -HANG, c0[2] - 0.05}, u0, 0.9, u1, 1.0);
        }
    }

    /** How far under their eyes the cloth stays for the player, and how much further up it may be the further down the bed it is. */
    static final double UNDER = 0.14;
    static final double SLOPE = 0.24;

    /** The highest the cloth is in the player's own view at {@code h}: somebody climbing over them does not hold it up before their eyes. */
    static double sight(double[] c, double h) {
        return Math.max(0.03, c[CosyScene.EYE + 1] - UNDER + SLOPE * Math.max(0.0, c[CosyScene.EYE + 2] - h));
    }

    /** On the cloth, a hem's thickness over it. */
    private static double[] over(double[] at) {
        return new double[] {at[0], at[1] + 0.024, at[2]};
    }

    /** The least it is drawn up, and how much further it goes behind the back of somebody whose waist is lower than that (blocks). */
    static final double LOW = -1.05;
    static final double TUCKED = 0.27;
    /** How far over the hips it goes at the least (blocks). */
    static final double HIPS = 0.03;

    /** How far up it is drawn at {@code r}: to the waist of whoever lies there, so that the arms they have round each other are free of it. */
    public static double top(double[] c, double r) {
        double[] a = new double[3];
        double[] b = new double[3];
        CosyScene.body(c, CosyScene.ME, 0.0, WAIST, 0.0, a);
        CosyScene.body(c, CosyScene.HEAD, 0.0, WAIST, 0.0, b);
        double apart = Math.max(0.12, b[0] - a[0]);
        double k = CosyScene.smooth((r - a[0]) / apart);
        double top = Math.max(LOW, Math.min(-0.60, a[2] + (b[2] - a[2]) * k));
        // (somebody who lies further down than it goes: tucked up along their back, so that nobody looks in under the hem behind them)
        top += TUCKED * CosyScene.smooth((LOW - b[2]) / 0.10) * CosyScene.smooth((r - b[0] - 0.02) / 0.22);
        // over the hips of both, however they turn to each other: a body ends there, and the legs are the cloth's to show
        double[] hip = new double[3];
        for (int body : new int[] {CosyScene.ME, CosyScene.HEAD}) {
            if (!CosyBody.sits(c, body)) {
                for (int corner = 0; corner < 4; corner++) {
                    CosyScene.body(c, body, corner % 2 == 0 ? -4.0 : 4.0, 12.0, corner / 2 == 0 ? -2.0 : 2.0, hip);
                    top += Math.max(0.0, hip[2] + HIPS - top) * CosyScene.smooth((0.24 - Math.abs(r - hip[0])) / 0.16);
                }
            }
        }
        // never over a face: below wherever a head lies (one that rests high on a chest has the cloth far under it)
        for (int body : new int[] {CosyScene.ME, CosyScene.HEAD}) {
            top += (Math.min(top, c[body + 2] - 0.36) - top) * CosyScene.smooth((0.62 - Math.abs(r - c[body])) / 0.3) * CosyScene.smooth((0.63 - c[body + 1]) / 0.1);
        }
        return top;
    }

    /** How far down from their own neck it ends for the player (the model's pixels), and how far beside them it is still drawn up (blocks). */
    static final double CHIN = 3.5;
    static final double BESIDE = 0.34;

    /** {@link #top}, up to the player's own chin over them. */
    static double snug(double[] c, double r) {
        double low = top(c, r);
        double[] neck = new double[3];
        CosyScene.body(c, CosyScene.ME, 0.0, CHIN, 0.0, neck);
        double to = c[CosyScene.HEAD] > c[CosyScene.ME] ? 1.0 : -1.0; // (which side the other lies on)
        double off = (r - neck[0]) * to;
        double k = CosyScene.smooth((BESIDE - off) / 0.24);
        // (a head on their chest lies on their shirt, not under the hem)
        double[] chest = new double[3];
        double[] head = new double[3];
        CosyScene.body(c, CosyScene.ME, 0.0, 3.0, -2.0, chest);
        CosyScene.head(c, CosyScene.HEAD, 0.0, -4.0, 0.0, head);
        k *= CosyScene.smooth((head[2] - chest[2] + 0.15) / 0.25);
        return low + (Math.max(low, neck[2]) - low) * k;
    }

    /** A thick quilt spread on the ground to lie on (stars/StarGame), its top at the scene's own height. */
    public static void quilt(CosyLimb.Sink to) {
        int across = 10;
        int along = 11;
        double[][][] at = new double[along + 1][across + 1][];
        for (int i = 0; i <= along; i++) {
            for (int j = 0; j <= across; j++) {
                double r = -SPREAD + 2.0 * SPREAD * j / across;
                double h = SPREAD_HEAD + (SPREAD_FOOT - SPREAD_HEAD) * i / along;
                boolean rim = i == 0 || j == 0 || i == along || j == across;
                double out = rim ? 0.02 * Math.sin(j * 1.9 + i * 2.7) : 0.0;
                at[i][j] = new double[] {r + (j == 0 || j == across ? out : 0.0), rim ? -THICK * 0.55 : 0.004 * Math.sin(j * 2.3 + i * 1.7), h + (i == 0 || i == along ? out : 0.0)};
            }
        }
        for (int i = 0; i < along; i++) {
            for (int j = 0; j < across; j++) {
                face(to, at[i][j], at[i][j + 1], at[i + 1][j + 1], at[i + 1][j], (double) j / across, (double) i / along, (double) (j + 1) / across, (double) (i + 1) / along);
            }
        }
        // down to the ground all round
        for (int j = 0; j < across; j++) {
            for (int i = 0; i <= along; i += along) {
                double[] a = at[i][j];
                double[] b = at[i][j + 1];
                face(to, a, b, new double[] {b[0], -THICK, b[2]}, new double[] {a[0], -THICK, a[2]}, 0.0, 0.0, 1.0, 0.06);
            }
        }
        for (int i = 0; i < along; i++) {
            for (int j = 0; j <= across; j += across) {
                double[] a = at[i][j];
                double[] b = at[i + 1][j];
                face(to, a, b, new double[] {b[0], -THICK, b[2]}, new double[] {a[0], -THICK, a[2]}, 0.0, 0.0, 1.0, 0.06);
            }
        }
    }

    /** A plump pillow, its middle at ({@code r}, {@code h}), pressed in where a head lies at {@code head} (r). */
    public static void pillow(double r, double h, double half, double head, CosyLimb.Sink to) {
        int n = 10;
        double[][][] at = new double[n + 1][n + 1][];
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= n; j++) {
                double a = -1.0 + 2.0 * j / n;
                double b = -1.0 + 2.0 * i / n;
                double puff = Math.sqrt(Math.max(0.0, (1.0 - a * a * a * a) * (1.0 - b * b * b * b)));
                double x = r + a * half * (1.0 - 0.06 * b * b);
                double z = h + b * 0.27 * (1.0 - 0.05 * a * a);
                double dent = Math.exp(-((x - head) * (x - head) + z * z * 0.6) / 0.05);
                at[i][j] = new double[] {x, 0.01 + 0.17 * puff * (1.0 - 0.62 * dent), z};
            }
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                face(to, at[i][j], at[i][j + 1], at[i + 1][j + 1], at[i + 1][j], (double) j / n, (double) i / n, (double) (j + 1) / n, (double) (i + 1) / n);
            }
        }
    }

    private static void face(CosyLimb.Sink to, double[] a, double[] b, double[] c, double[] d, double u0, double v0, double u1, double v1) {
        double[] x = {c[0] - a[0], c[1] - a[1], c[2] - a[2]};
        double[] y = {d[0] - b[0], d[1] - b[1], d[2] - b[2]};
        double[] n = CosyLimb.cross(x, y);
        if (CosyLimb.unit(n) < 1.0E-9) {
            n = new double[] {0.0, 1.0, 0.0};
        }
        double s = n[1] < 0.0 ? -1.0 : 1.0;
        to.quad(new double[] {a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2], d[0], d[1], d[2]}, new double[] {u0, v0, u1, v0, u1, v1, u0, v1},
            n[0] * s, n[1] * s, n[2] * s);
    }
}
