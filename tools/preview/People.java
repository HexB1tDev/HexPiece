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
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.npc.Swim;
import com.hexhaki.piece.npc.Walk;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Method;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The people of the sea drawn off the game for the previews: a small rasteriser (triangles, a depth buffer, the skins sampled as the game
 * samples them) and a body posed exactly as the renderers pose it (client/npc/GestureModel.turn, SeaFighterRenderer.Model, WalkPose), in
 * its own size, its skin, its swimwear, its bust. {@link PeopleShots} makes sheets and clips of them.
 */
final class People {
    private People() {
    }

    static final String SKINS = "src/main/resources/assets/hexhaki/textures/piece/npc/";
    static final Map<String, BufferedImage> IMAGES = new java.util.concurrent.ConcurrentHashMap<>();

    static BufferedImage image(String path) {
        return IMAGES.computeIfAbsent(path, k -> {
            try {
                BufferedImage read = ImageIO.read(new File(k));
                BufferedImage argb = new BufferedImage(read.getWidth(), read.getHeight(), BufferedImage.TYPE_INT_ARGB);
                argb.getGraphics().drawImage(read, 0, 0, null);
                return argb;
            } catch (java.io.IOException failure) {
                throw new IllegalStateException(k, failure);
            }
        });
    }

    /** An affine frame: 3 rows of 4. */
    static final class Frame {
        double[] m = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};

        Frame copy() {
            Frame f = new Frame();
            f.m = this.m.clone();
            return f;
        }

        Frame move(double x, double y, double z) {
            for (int r = 0; r < 3; r++) {
                this.m[r * 4 + 3] += this.m[r * 4] * x + this.m[r * 4 + 1] * y + this.m[r * 4 + 2] * z;
            }
            return this;
        }

        Frame size(double x, double y, double z) {
            for (int r = 0; r < 3; r++) {
                this.m[r * 4] *= x;
                this.m[r * 4 + 1] *= y;
                this.m[r * 4 + 2] *= z;
            }
            return this;
        }

        /** Turned about axis 0 x, 1 y, 2 z by {@code a} radians (right-handed). */
        Frame turn(int axis, double a) {
            int i = (axis + 1) % 3;
            int j = (axis + 2) % 3;
            double c = Math.cos(a);
            double s = Math.sin(a);
            for (int r = 0; r < 3; r++) {
                double u = this.m[r * 4 + i];
                double v = this.m[r * 4 + j];
                this.m[r * 4 + i] = u * c + v * s;
                this.m[r * 4 + j] = -u * s + v * c;
            }
            return this;
        }

        Frame turnDeg(int axis, double a) {
            return this.turn(axis, Math.toRadians(a));
        }

        double[] at(double x, double y, double z) {
            double[] o = new double[3];
            for (int r = 0; r < 3; r++) {
                o[r] = this.m[r * 4] * x + this.m[r * 4 + 1] * y + this.m[r * 4 + 2] * z + this.m[r * 4 + 3];
            }
            return o;
        }
    }

    /** A picture being drawn. */
    static final class Canvas {
        final int w;
        final int h;
        final int over;
        final double[] depth;
        final double[] rgb;
        double[] eye;
        double[] right;
        double[] up;
        double[] ahead;
        double focal;
        double bright = 1.0;
        /** Of whatever is drawn next (below 1 it hides nothing behind it), and the light's colour. */
        double alpha = 1.0;
        double[] warm = {1.0, 1.0, 1.0};
        /** Where the game's two lamps shine from. */
        double[][] lamps = {{0.16, 0.81, -0.56}, {-0.16, 0.81, 0.56}};

        Canvas(int w, int h, int over) {
            this.over = over;
            this.w = w * over;
            this.h = h * over;
            this.depth = new double[this.w * this.h];
            this.rgb = new double[this.w * this.h * 3];
            java.util.Arrays.fill(this.depth, 1e9);
        }

        /** The way two on their feet face (degrees, the game's yaw), or not a number: as StandShots has them, along -z. */
        double couple = Double.NaN;
        /** How high the view is (degrees). */
        double high = 70.0;

        void sky(int top, int low) {
            for (int y = 0; y < this.h; y++) {
                double k = (double) y / this.h;
                for (int x = 0; x < this.w; x++) {
                    for (int c = 0; c < 3; c++) {
                        int s = 16 - 8 * c;
                        this.rgb[(y * this.w + x) * 3 + c] = (top >> s & 255) * (1 - k) + (low >> s & 255) * k;
                    }
                }
            }
        }

        /** From {@code eye}, looking along yaw (0: +z, 90: -x, as the game's) and pitch (down +), {@code fov} degrees high, rolled. */
        void look(double[] eye, double yaw, double pitch, double roll, double fov) {
            double a = Math.toRadians(yaw);
            double b = Math.toRadians(pitch);
            this.eye = eye;
            this.ahead = new double[] {-Math.sin(a) * Math.cos(b), -Math.sin(b), Math.cos(a) * Math.cos(b)};
            double[] r = {-Math.cos(a), 0, -Math.sin(a)};
            double[] u = {-Math.sin(a) * Math.sin(b), Math.cos(b), Math.cos(a) * Math.sin(b)};
            double c = Math.cos(Math.toRadians(roll));
            double s = Math.sin(Math.toRadians(roll));
            this.right = new double[] {r[0] * c + u[0] * s, r[1] * c + u[1] * s, r[2] * c + u[2] * s};
            this.up = new double[] {u[0] * c - r[0] * s, u[1] * c - r[1] * s, u[2] * c - r[2] * s};
            this.high = fov;
            this.focal = this.h * 0.5 / Math.tan(Math.toRadians(fov) * 0.5);
        }

        void aim(double[] eye, double[] at, double fov) {
            double dx = at[0] - eye[0];
            double dy = at[1] - eye[1];
            double dz = at[2] - eye[2];
            this.look(eye, Math.toDegrees(Math.atan2(-dx, dz)), Math.toDegrees(Math.atan2(-dy, Math.hypot(dx, dz))), 0, fov);
        }

        /** A quad (world corners, u v each on {@code skin}, null: flat), in the colour {@code tint}, one face normal. */
        void quad(double[][] p, double[][] uv, BufferedImage skin, int tint, boolean lit) {
            double[] n = cross(sub(p[1], p[0]), sub(p[3].equals(p[0]) ? p[2] : p[3], p[0]));
            double l = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
            double shade = this.bright;
            if (lit && l > 1e-12) {
                // the game's two lamps, on whichever side of the face is seen
                double[] v = sub(p[0], this.eye);
                double side = n[0] * v[0] + n[1] * v[1] + n[2] * v[2] > 0 ? -1 : 1;
                if ((tint & com.hexhaki.piece.jewel.JewelMesh.SOFT) != 0) { // (a hanging pearl's faces look half upwards)
                    n = new double[] {n[0] * side / l, n[1] * side / l + com.hexhaki.piece.jewel.JewelMesh.UP, n[2] * side / l};
                    l = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
                    side = 1;
                }
                double[] one = this.lamps[0];
                double[] two = this.lamps[1];
                double a = Math.max(0, side * (n[0] * one[0] + n[1] * one[1] + n[2] * one[2]) / l);
                double b = Math.max(0, side * (n[0] * two[0] + n[1] * two[1] + n[2] * two[2]) / l);
                shade *= Math.min(1.0, 0.5 + 0.5 * (a + b));
            }
            this.triangle(p[0], p[1], p[2], uv == null ? null : new double[][] {uv[0], uv[1], uv[2]}, skin, tint, shade);
            this.triangle(p[0], p[2], p[3], uv == null ? null : new double[][] {uv[0], uv[2], uv[3]}, skin, tint, shade);
        }

        private double[] seen(double[] p) {
            double[] d = sub(p, this.eye);
            return new double[] {dot(d, this.right), dot(d, this.up), dot(d, this.ahead)};
        }

        static final double NEAR = 0.05;

        private void triangle(double[] a, double[] b, double[] c, double[][] uv, BufferedImage skin, int tint, double shade) {
            double[][] in = {this.seen(a), this.seen(b), this.seen(c)};
            double[][] t = uv == null ? new double[3][2] : uv;
            // cut at the near plane
            java.util.List<double[]> cut = new java.util.ArrayList<>();
            for (int i = 0; i < 3; i++) {
                double[] p = in[i];
                double[] q = in[(i + 1) % 3];
                double[] s = t[i];
                double[] e = t[(i + 1) % 3];
                if (p[2] >= NEAR) {
                    cut.add(new double[] {p[0], p[1], p[2], s[0], s[1]});
                }
                if (p[2] >= NEAR != q[2] >= NEAR) {
                    double k = (NEAR - p[2]) / (q[2] - p[2]);
                    cut.add(new double[] {p[0] + (q[0] - p[0]) * k, p[1] + (q[1] - p[1]) * k, NEAR, s[0] + (e[0] - s[0]) * k, s[1] + (e[1] - s[1]) * k});
                }
            }
            for (int i = 1; i + 1 < cut.size(); i++) {
                this.fill(cut.get(0), cut.get(i), cut.get(i + 1), uv == null ? null : skin, tint, shade);
            }
        }

        /** Whether what {@link #painted} lays down hides what comes after it behind it (the ink of the darkness does). */
        boolean stands;

        /** A see-through quad (world corners, where each is on {@code picture}, 0 to 1 and round again), {@code there} of it: it hides nothing. */
        void painted(double[][] p, float[] uv, double there, int[] picture, int pw, int ph) {
            for (int half = 0; half < 2; half++) {
                int[] of = half == 0 ? new int[] {0, 1, 2} : new int[] {0, 2, 3};
                java.util.List<double[]> cut = new java.util.ArrayList<>();
                for (int i = 0; i < 3; i++) {
                    double[] a = this.seen(p[of[i]]);
                    double[] b = this.seen(p[of[(i + 1) % 3]]);
                    double[] s = {uv[of[i] * 2], uv[of[i] * 2 + 1]};
                    double[] e = {uv[of[(i + 1) % 3] * 2], uv[of[(i + 1) % 3] * 2 + 1]};
                    if (a[2] >= NEAR) {
                        cut.add(new double[] {a[0], a[1], a[2], s[0], s[1]});
                    }
                    if (a[2] >= NEAR != b[2] >= NEAR) {
                        double k = (NEAR - a[2]) / (b[2] - a[2]);
                        cut.add(new double[] {a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k, NEAR, s[0] + (e[0] - s[0]) * k, s[1] + (e[1] - s[1]) * k});
                    }
                }
                for (int i = 1; i + 1 < cut.size(); i++) {
                    this.paint(cut.get(0), cut.get(i), cut.get(i + 1), there, picture, pw, ph);
                }
            }
        }

        private void paint(double[] a, double[] b, double[] c, double there, int[] picture, int pw, int ph) {
            double ax = this.w * 0.5 + a[0] / a[2] * this.focal;
            double ay = this.h * 0.5 - a[1] / a[2] * this.focal;
            double bx = this.w * 0.5 + b[0] / b[2] * this.focal;
            double by = this.h * 0.5 - b[1] / b[2] * this.focal;
            double cx = this.w * 0.5 + c[0] / c[2] * this.focal;
            double cy = this.h * 0.5 - c[1] / c[2] * this.focal;
            double area = (bx - ax) * (cy - ay) - (cx - ax) * (by - ay);
            if (Math.abs(area) < 1e-9) {
                return;
            }
            int x0 = (int) Math.max(0, Math.floor(Math.min(ax, Math.min(bx, cx))));
            int x1 = (int) Math.min(this.w - 1, Math.ceil(Math.max(ax, Math.max(bx, cx))));
            int y0 = (int) Math.max(0, Math.floor(Math.min(ay, Math.min(by, cy))));
            int y1 = (int) Math.min(this.h - 1, Math.ceil(Math.max(ay, Math.max(by, cy))));
            for (int y = y0; y <= y1; y++) {
                for (int x = x0; x <= x1; x++) {
                    double px = x + 0.5;
                    double py = y + 0.5;
                    double k1 = ((px - ax) * (cy - ay) - (cx - ax) * (py - ay)) / area;
                    double k2 = ((bx - ax) * (py - ay) - (px - ax) * (by - ay)) / area;
                    double k0 = 1.0 - k1 - k2;
                    if (k0 < 0 || k1 < 0 || k2 < 0) {
                        continue;
                    }
                    double z = 1.0 / (k0 / a[2] + k1 / b[2] + k2 / c[2]);
                    int at = y * this.w + x;
                    if (z > this.depth[at] + 1e-7) {
                        continue;
                    }
                    double u = (k0 * a[3] / a[2] + k1 * b[3] / b[2] + k2 * c[3] / c[2]) * z;
                    double v = (k0 * a[4] / a[2] + k1 * b[4] / b[2] + k2 * c[4] / c[2]) * z;
                    int rgba = picture[Math.floorMod((int) Math.floor(v * ph), ph) * pw + Math.floorMod((int) Math.floor(u * pw), pw)];
                    double alpha = (rgba >>> 24) / 255.0 * there;
                    if (alpha < 0.004) {
                        continue;
                    }
                    for (int i = 0; i < 3; i++) {
                        this.rgb[at * 3 + i] = this.rgb[at * 3 + i] * (1.0 - alpha) + (rgba >> 16 - 8 * i & 255) * alpha;
                    }
                    if (this.stands && alpha > 0.1) {
                        this.depth[at] = z;
                    }
                }
            }
        }

        /**
         * The same of a picture whose colours are multiplied by their own alpha (yami/Glass): it covers and shines at once. Read smoothly, as the
         * game reads it; {@code keeps}: a picture of the other kind, whose ink hides what is drawn behind it afterwards.
         */
        void glazed(double[][] p, float[] uv, int tint, double there, int[] picture, int pw, int ph) {
            for (int half = 0; half < 2; half++) {
                int[] of = half == 0 ? new int[] {0, 1, 2} : new int[] {0, 2, 3};
                java.util.List<double[]> cut = new java.util.ArrayList<>();
                for (int i = 0; i < 3; i++) {
                    double[] a = this.seen(p[of[i]]);
                    double[] b = this.seen(p[of[(i + 1) % 3]]);
                    double[] s = {uv[of[i] * 2], uv[of[i] * 2 + 1]};
                    double[] e = {uv[of[(i + 1) % 3] * 2], uv[of[(i + 1) % 3] * 2 + 1]};
                    if (a[2] >= NEAR) {
                        cut.add(new double[] {a[0], a[1], a[2], s[0], s[1]});
                    }
                    if (a[2] >= NEAR != b[2] >= NEAR) {
                        double k = (NEAR - a[2]) / (b[2] - a[2]);
                        cut.add(new double[] {a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k, NEAR, s[0] + (e[0] - s[0]) * k, s[1] + (e[1] - s[1]) * k});
                    }
                }
                for (int i = 1; i + 1 < cut.size(); i++) {
                    this.glaze(cut.get(0), cut.get(i), cut.get(i + 1), tint, there, picture, pw, ph);
                }
            }
        }

        private void glaze(double[] a, double[] b, double[] c, int tint, double there, int[] picture, int pw, int ph) {
            double ax = this.w * 0.5 + a[0] / a[2] * this.focal;
            double ay = this.h * 0.5 - a[1] / a[2] * this.focal;
            double bx = this.w * 0.5 + b[0] / b[2] * this.focal;
            double by = this.h * 0.5 - b[1] / b[2] * this.focal;
            double cx = this.w * 0.5 + c[0] / c[2] * this.focal;
            double cy = this.h * 0.5 - c[1] / c[2] * this.focal;
            double area = (bx - ax) * (cy - ay) - (cx - ax) * (by - ay);
            if (Math.abs(area) < 1e-9) {
                return;
            }
            int x0 = (int) Math.max(0, Math.floor(Math.min(ax, Math.min(bx, cx))));
            int x1 = (int) Math.min(this.w - 1, Math.ceil(Math.max(ax, Math.max(bx, cx))));
            int y0 = (int) Math.max(0, Math.floor(Math.min(ay, Math.min(by, cy))));
            int y1 = (int) Math.min(this.h - 1, Math.ceil(Math.max(ay, Math.max(by, cy))));
            double[] t = new double[4];
            for (int y = y0; y <= y1; y++) {
                for (int x = x0; x <= x1; x++) {
                    double px = x + 0.5;
                    double py = y + 0.5;
                    double k1 = ((px - ax) * (cy - ay) - (cx - ax) * (py - ay)) / area;
                    double k2 = ((bx - ax) * (py - ay) - (px - ax) * (by - ay)) / area;
                    double k0 = 1.0 - k1 - k2;
                    if (k0 < 0 || k1 < 0 || k2 < 0) {
                        continue;
                    }
                    double z = 1.0 / (k0 / a[2] + k1 / b[2] + k2 / c[2]);
                    int at = y * this.w + x;
                    if (z > this.depth[at] + 1e-7) {
                        continue;
                    }
                    double u = (k0 * a[3] / a[2] + k1 * b[3] / b[2] + k2 * c[3] / c[2]) * z * pw - 0.5;
                    double v = (k0 * a[4] / a[2] + k1 * b[4] / b[2] + k2 * c[4] / c[2]) * z * ph - 0.5;
                    int u0 = (int) Math.floor(u);
                    int v0 = (int) Math.floor(v);
                    java.util.Arrays.fill(t, 0.0);
                    for (int q = 0; q < 4; q++) {
                        double part = ((q & 1) == 0 ? 1.0 - (u - u0) : u - u0) * ((q & 2) == 0 ? 1.0 - (v - v0) : v - v0);
                        int rgba = picture[Math.floorMod(v0 + (q >> 1), ph) * pw + Math.floorMod(u0 + (q & 1), pw)];
                        for (int i = 0; i < 4; i++) {
                            t[i] += part * (rgba >> 24 - 8 * i & 255);
                        }
                    }
                    for (int i = 0; i < 3; i++) {
                        this.rgb[at * 3 + i] = Math.min(255.0, this.rgb[at * 3 + i] * (1.0 - t[0] / 255.0 * there) + t[i + 1] * there * (tint >> 16 - 8 * i & 255) / 255.0);
                    }
                }
            }
        }

        /** A triangle (world corners) whose colours, their alpha with them, run from corner to corner, perspective-correct. */
        /** The see-through quads are one figure ({@code Glow.unit}): none of them cuts another. */
        boolean whole;

        void blended(double[] a, double[] b, double[] c, int ca, int cb, int cc) {
            double[][] in = {this.seen(a), this.seen(b), this.seen(c)};
            int[] of = {ca, cb, cc};
            java.util.List<double[]> cut = new java.util.ArrayList<>();
            for (int i = 0; i < 3; i++) {
                double[] p = in[i];
                double[] q = in[(i + 1) % 3];
                if (p[2] >= NEAR) {
                    cut.add(tinted(p, of[i], q, of[i], 0.0));
                }
                if (p[2] >= NEAR != q[2] >= NEAR) {
                    cut.add(tinted(p, of[i], q, of[(i + 1) % 3], (NEAR - p[2]) / (q[2] - p[2])));
                }
            }
            for (int i = 1; i + 1 < cut.size(); i++) {
                this.spread(cut.get(0), cut.get(i), cut.get(i + 1));
            }
        }

        /** The point {@code k} of the way from {@code p} to {@code q}, and its colour: x, y, z, alpha, red, green, blue. */
        private static double[] tinted(double[] p, int cp, double[] q, int cq, double k) {
            double[] out = new double[7];
            for (int i = 0; i < 3; i++) {
                out[i] = p[i] + (q[i] - p[i]) * k;
            }
            for (int i = 0; i < 4; i++) {
                int s = 24 - 8 * i;
                out[3 + i] = (cp >>> s & 255) * (1.0 - k) + (cq >>> s & 255) * k;
            }
            return out;
        }

        private void spread(double[] a, double[] b, double[] c) {
            double ax = this.w * 0.5 + a[0] / a[2] * this.focal;
            double ay = this.h * 0.5 - a[1] / a[2] * this.focal;
            double bx = this.w * 0.5 + b[0] / b[2] * this.focal;
            double by = this.h * 0.5 - b[1] / b[2] * this.focal;
            double cx = this.w * 0.5 + c[0] / c[2] * this.focal;
            double cy = this.h * 0.5 - c[1] / c[2] * this.focal;
            double area = (bx - ax) * (cy - ay) - (cx - ax) * (by - ay);
            if (Math.abs(area) < 1e-9) {
                return;
            }
            int x0 = (int) Math.max(0, Math.floor(Math.min(ax, Math.min(bx, cx))));
            int x1 = (int) Math.min(this.w - 1, Math.ceil(Math.max(ax, Math.max(bx, cx))));
            int y0 = (int) Math.max(0, Math.floor(Math.min(ay, Math.min(by, cy))));
            int y1 = (int) Math.min(this.h - 1, Math.ceil(Math.max(ay, Math.max(by, cy))));
            for (int y = y0; y <= y1; y++) {
                for (int x = x0; x <= x1; x++) {
                    double px = x + 0.5;
                    double py = y + 0.5;
                    double k1 = ((px - ax) * (cy - ay) - (cx - ax) * (py - ay)) / area;
                    double k2 = ((bx - ax) * (py - ay) - (px - ax) * (by - ay)) / area;
                    double k0 = 1.0 - k1 - k2;
                    if (k0 < 0 || k1 < 0 || k2 < 0) {
                        continue;
                    }
                    double z = 1.0 / (k0 / a[2] + k1 / b[2] + k2 / c[2]);
                    int at = y * this.w + x;
                    if (z > this.depth[at] + 1e-7) {
                        continue;
                    }
                    double m0 = k0 / a[2] * z;
                    double m1 = k1 / b[2] * z;
                    double m2 = k2 / c[2] * z;
                    double alpha = (m0 * a[3] + m1 * b[3] + m2 * c[3]) / 255.0;
                    if (alpha < 0.004) {
                        continue;
                    }
                    if (alpha > 0.5 && !this.whole) {
                        this.depth[at] = z;
                    }
                    for (int i = 0; i < 3; i++) {
                        this.rgb[at * 3 + i] = this.rgb[at * 3 + i] * (1.0 - alpha) + (m0 * a[4 + i] + m1 * b[4 + i] + m2 * c[4 + i]) * alpha * this.warm[i];
                    }
                }
            }
        }

        private void fill(double[] a, double[] b, double[] c, BufferedImage skin, int tint, double shade) {
            double[][] v = {a, b, c};
            double[] sx = new double[3];
            double[] sy = new double[3];
            for (int i = 0; i < 3; i++) {
                sx[i] = this.w * 0.5 + v[i][0] / v[i][2] * this.focal;
                sy[i] = this.h * 0.5 - v[i][1] / v[i][2] * this.focal;
            }
            double area = (sx[1] - sx[0]) * (sy[2] - sy[0]) - (sx[2] - sx[0]) * (sy[1] - sy[0]);
            if (Math.abs(area) < 1e-9) {
                return;
            }
            int x0 = (int) Math.max(0, Math.floor(Math.min(sx[0], Math.min(sx[1], sx[2]))));
            int x1 = (int) Math.min(this.w - 1, Math.ceil(Math.max(sx[0], Math.max(sx[1], sx[2]))));
            int y0 = (int) Math.max(0, Math.floor(Math.min(sy[0], Math.min(sy[1], sy[2]))));
            int y1 = (int) Math.min(this.h - 1, Math.ceil(Math.max(sy[0], Math.max(sy[1], sy[2]))));
            for (int y = y0; y <= y1; y++) {
                for (int x = x0; x <= x1; x++) {
                    double px = x + 0.5;
                    double py = y + 0.5;
                    double k1 = ((px - sx[0]) * (sy[2] - sy[0]) - (sx[2] - sx[0]) * (py - sy[0])) / area;
                    double k2 = ((sx[1] - sx[0]) * (py - sy[0]) - (px - sx[0]) * (sy[1] - sy[0])) / area;
                    double k0 = 1 - k1 - k2;
                    if (k0 < 0 || k1 < 0 || k2 < 0) {
                        continue;
                    }
                    double z = 1.0 / (k0 / a[2] + k1 / b[2] + k2 / c[2]);
                    int at = y * this.w + x;
                    if (z > this.depth[at] + 1e-7) {
                        continue;
                    }
                    int argb = 0xFFFFFFFF;
                    if (skin != null) {
                        double u = z * (k0 * a[3] / a[2] + k1 * b[3] / b[2] + k2 * c[3] / c[2]);
                        double w = z * (k0 * a[4] / a[2] + k1 * b[4] / b[2] + k2 * c[4] / c[2]);
                        int tx = Math.max(0, Math.min(skin.getWidth() - 1, (int) Math.floor(u * skin.getWidth())));
                        int ty = Math.max(0, Math.min(skin.getHeight() - 1, (int) Math.floor(w * skin.getHeight())));
                        argb = skin.getRGB(tx, ty);
                    }
                    double alpha = (argb >>> 24) / 255.0 * this.alpha;
                    if (alpha < 0.02) {
                        continue;
                    }
                    if (alpha > 0.5 && !this.whole) {
                        this.depth[at] = z;
                    }
                    for (int i = 0; i < 3; i++) {
                        int s = 16 - 8 * i;
                        double lit = (argb >> s & 255) * (tint >> s & 255) / 255.0 * shade * this.warm[i];
                        this.rgb[at * 3 + i] = this.rgb[at * 3 + i] * (1 - alpha) + lit * alpha;
                    }
                }
            }
        }

        BufferedImage image() {
            BufferedImage out = new BufferedImage(this.w / this.over, this.h / this.over, BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < out.getHeight(); y++) {
                for (int x = 0; x < out.getWidth(); x++) {
                    int argb = 0;
                    for (int i = 0; i < 3; i++) {
                        double sum = 0;
                        for (int j = 0; j < this.over * this.over; j++) {
                            sum += this.rgb[((y * this.over + j / this.over) * this.w + x * this.over + j % this.over) * 3 + i];
                        }
                        argb = argb << 8 | (int) Math.max(0, Math.min(255, Math.round(sum / (this.over * this.over))));
                    }
                    out.setRGB(x, y, argb);
                }
            }
            return out;
        }

        /** A box of the world in one colour ({@code skin} null) or a texture over every face. */
        void box(Frame f, double x0, double y0, double z0, double x1, double y1, double z1, BufferedImage skin, int tint) {
            double[][] c = new double[8][];
            for (int i = 0; i < 8; i++) {
                c[i] = f.at((i & 1) == 0 ? x0 : x1, (i & 2) == 0 ? y0 : y1, (i & 4) == 0 ? z0 : z1);
            }
            int[][] faces = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
            double[][] uv = skin == null ? null : new double[][] {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
            for (int[] s : faces) {
                this.quad(new double[][] {c[s[0]], c[s[1]], c[s[2]], c[s[3]]}, uv, skin, tint, true);
            }
        }
    }

    static double[] sub(double[] a, double[] b) {
        return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    // ------------------------------------------------------------------------------------------------------------- a body

    /** Somebody: their skin ({@code look}: "civilian_1"), what they wear, how they stand. */
    static final class Body {
        String look;
        String file;
        /** Another picture for their skin, or null. */
        String dress;
        boolean woman;
        int seed;
        int outfit;
        boolean shut;
        double x;
        double y;
        double z;
        double yaw;
        /** As npc/GesturePose gives it, or null. */
        float[][] pose;
        /** Their own way of walking, how far along it and how much of it. */
        Walk walk;
        float swing;
        float amount;
        /** How they stand about (npc/Stance), or null, and the clock it is in. */
        com.hexhaki.piece.npc.Stance.Now stance;
        double clock;
        /** Where the tip of a woman's bust is off its rest (model pixels: up, to her left). */
        float[] sway = {0.0F, 0.0F};
        /** 1: their own size; 0: everybody's (a scene for two). */
        double own = 1.0;
        /** Parts left out (a first person's head). */
        boolean headless;
        /** Their arms bend at the elbow, as a player's do (the bend of their pose), and how far each does now (degrees: right, left). */
        boolean elbows;
        final double[] bent = new double[2];
        /** They bend at the waist, as a player does (the head, the arms and the upper half of the body round the middle of it, as tools/sword_rig.py's
         * body_bend), rather than lean as a whole, and are built as a player is; and how far they do now (degrees). */
        boolean waist;
        private double waisted;
        /** Their arms are drawn apart from them (cosy/CosyLimb). */
        boolean armless;
        /** Their right arm is something else now (mochi): not drawn. */
        boolean rightless;
        /** Their legs are out of sight, under a blanket. */
        boolean legless;
        /** The body lies as the game lays a sleeper: pitched onto the back about the feet. */
        Frame base;
        /** Set when drawn: where each part's frame is (head, body, right arm, left arm, right leg, left leg). */
        final Frame[] parts = new Frame[6];

        Build build() {
            return Build.of(new java.util.UUID(this.seed * 0x9E3779B97F4A7C15L, this.seed * 0xBF58476D1CE4E5B9L), this.woman);
        }

        double wide() {
            return this.file == null ? this.build().easedWidth((float) (1 - this.own)) : 0.9375;
        }

        double tall() {
            return this.file == null ? this.build().eased((float) (1 - this.own)) : 0.9375;
        }

        void draw(Canvas to) throws ReflectiveOperationException {
            PlayerModel<?> model = new PlayerModel<>(null, true);
            ModelPart[] parts = new ModelPart[12];
            for (int i = 0; i < 12; i++) {
                parts[i] = new ModelPart();
            }
            model.f_102808_ = parts[0];
            model.f_102810_ = parts[1];
            model.f_102811_ = parts[2];
            model.f_102812_ = parts[3];
            model.f_102813_ = parts[4];
            model.f_102814_ = parts[5];
            model.f_102809_ = parts[6];
            model.f_103378_ = parts[7];
            model.f_103375_ = parts[8];
            model.f_103374_ = parts[9];
            model.f_103377_ = parts[10];
            model.f_103376_ = parts[11];
            pivot(parts[2], -5.0F, 2.5F);
            pivot(parts[3], 5.0F, 2.5F);
            pivot(parts[4], -1.9F, 12.0F);
            pivot(parts[5], 1.9F, 12.0F);
            // Minecraft's own walk
            float s = this.swing * 0.6662F;
            parts[2].f_104203_ = (float) Math.cos(s + Math.PI) * this.amount;
            parts[3].f_104203_ = (float) Math.cos(s) * this.amount;
            parts[4].f_104203_ = (float) Math.cos(s) * 1.4F * this.amount;
            parts[5].f_104203_ = (float) Math.cos(s + Math.PI) * 1.4F * this.amount;
            parts[2].f_104205_ = 0.05F;
            parts[3].f_104205_ = -0.05F;
            float[] w8 = new float[Walk.CHANNELS];
            if (this.walk != null) { // client/npc/OwnBody.walk
                this.walk.pose(this.swing, this.amount, w8);
                Method lay = Class.forName("com.hexhaki.piece.client.npc.OwnBody").getDeclaredMethod("walk", PlayerModel.class, float[].class);
                lay.setAccessible(true);
                lay.invoke(null, model, w8);
            }
            double brawn = !this.waist && (this.file == null || !this.woman) ? this.build().brawn() : 0; // client/npc/OwnBody.place
            double shoulders = this.waist ? 1 : (this.file == null || !this.woman ? this.build().shoulders() : 1) + brawn * 0.4;
            double hips = this.file == null ? this.build().hips() : 1;
            parts[2].f_104200_ *= shoulders;
            parts[3].f_104200_ *= shoulders;
            parts[2].f_104200_ -= brawn * 0.8;
            parts[3].f_104200_ += brawn * 0.8;
            float sway = w8[Walk.HIPS];
            if (this.stance != null) {
                Method stand = Class.forName("com.hexhaki.piece.client.npc.OwnBody").getDeclaredMethod("stand", PlayerModel.class,
                    com.hexhaki.piece.npc.Stance.Now.class, float.class, float.class);
                stand.setAccessible(true);
                sway += (Float) stand.invoke(null, model, this.stance, this.stance.weight(), (float) this.clock);
            }
            parts[1].f_104205_ -= (float) Math.asin(sway / 12.0F);
            for (int i = 4; i < 6; i++) {
                parts[i].f_104200_ = (float) ((i == 4 ? -1 : 1) * (1.9 + 2.0 * (hips - 1.0))) + sway;
                parts[i].f_104205_ += (float) Math.asin(sway / 12.0F);
            }
            float[][] p = this.pose;
            Frame f = new Frame().move(this.x, this.y, this.z);
            if (this.base != null) {
                f = this.base.copy();
            }
            if (p != null) {
                float[] all = p[0].clone();
                for (int i = 0; i < 7; i++) {
                    all[i] *= p[0][7];
                }
                f.turnDeg(1, -this.yaw).move(-all[0], all[1], -all[2]).move(0, 0.7, 0).turnDeg(2, -all[5]).turnDeg(1, all[4])
                    .turnDeg(0, -all[3] + (this.waist ? 0.0 : all[6] * 0.5)).move(0, -0.7, 0).turnDeg(1, this.yaw);
                int[] order = {1, 0, 2, 3, 4, 5}; // the pose's own order: body, head, the limbs
                for (int i = 1; i < 6; i++) {
                    ModelPart part = parts[i == 1 ? 0 : i];
                    float w = p[i][7];
                    float rad = (float) (Math.PI / 180.0);
                    boolean elbow = this.elbows && (i == 2 || i == 3);
                    if (elbow) {
                        this.bent[i - 2] = p[i][6] * w;
                    }
                    part.f_104203_ += ((p[i][3] + (elbow ? 0.0F : p[i][6] * 0.45F)) * rad - part.f_104203_) * w;
                    part.f_104204_ += (p[i][4] * rad - part.f_104204_) * w;
                    part.f_104205_ += (p[i][5] * rad - part.f_104205_) * w;
                }
            }
            f.turnDeg(1, 180.0 - this.yaw).size(-1, -1, 1).move(0, -w8[Walk.BOB] / 16, 0).turnDeg(2, w8[Walk.ROLL]).turnDeg(0, w8[Walk.LEAN])
                .size(this.wide(), this.tall(), this.wide()).move(0, -1.501, 0);
            this.waisted = this.waist && p != null ? p[0][6] * p[0][7] : 0.0;
            Frame over = f.copy().move(0, 6 / 16.0, 0).turnDeg(0, this.waisted).move(0, -6 / 16.0, 0);
            for (int i = 0; i < 6; i++) {
                this.parts[i] = (i == 0 || i == 2 || i == 3 ? over : f).copy().move(parts[i].f_104200_ / 16.0, parts[i].f_104201_ / 16.0, parts[i].f_104202_ / 16.0)
                    .turn(2, parts[i].f_104205_).turn(1, parts[i].f_104204_).turn(0, parts[i].f_104203_)
                    .size(i == 1 ? shoulders : i > 3 ? hips : i > 1 ? 1 + brawn : 1, 1, i == 1 ? 1 + brawn * 0.6 : i == 2 || i == 3 ? 1 + brawn : 1);
            }
            BufferedImage skin = image(this.dress != null ? this.dress : this.file != null ? this.file : SKINS + this.look + (this.outfit != 0 ? "_swim" : "") + ".png");
            this.layer(to, skin, 0xFFFFFF);
            if (this.outfit != 0) {
                this.layer(to, image(SKINS + "swim_" + Swim.sheet(this.outfit) + ".png"), Swim.colour(this.outfit));
            }
            if (this.shut) {
                this.head(to, image(SKINS + this.look + "_closed.png"), 0xFFFFFF);
            }
        }

        private void head(Canvas to, BufferedImage skin, int tint) {
            if (!this.headless) {
                cube(to, this.parts[0], skin, tint, 0, 0, -4, -8, -4, 8, 8, 8, 0);
                cube(to, this.parts[0], skin, tint, 32, 0, -4, -8, -4, 8, 8, 8, 0.5);
            }
        }

        private void layer(Canvas to, BufferedImage skin, int tint) {
            this.head(to, skin, tint);
            for (int over = 0; over < 2; over++) {
                double g = over * 0.25;
                if (Math.abs(this.waisted) < 1.0) {
                    this.curved(to, 1, skin, tint, 16, 16 + 16 * over, -4, 0, -2, 8, 12, 4, g);
                } else {
                    this.torso(to, skin, tint, 16 + 16 * over, g);
                }
                if (this.woman && this.file == null) {
                    this.bust(to, skin, tint, over == 1);
                }
                if (!this.armless) {
                    if (!this.rightless) {
                        this.arm(to, skin, tint, 0, 40, 16 + 16 * over, -2, g);
                    }
                    this.arm(to, skin, tint, 1, 32 + 16 * over, 48, -1, g);
                }
                if (!this.legless) {
                    this.curved(to, 4, skin, tint, 0, 16 + 16 * over, -2, 0, -2, 4, 12, 4, g);
                    this.curved(to, 5, skin, tint, 16 - 16 * over, 48, -2, 0, -2, 4, 12, 4, g);
                }
            }
        }

        /** Where the middle of their right fist is, once drawn. */
        double[] rightFist() {
            Frame f = this.parts[2];
            Frame fore = Math.abs(this.bent[0]) < 1.0 ? f : f.copy().move(0, 4 / 16.0, 0).turnDeg(0, this.bent[0]).move(0, -4 / 16.0, 0);
            return fore.at(-0.5 / 16, 9.5 / 16, 0);
        }

        /** Where their left fist is, once drawn. */
        double[] leftFist() {
            Frame f = this.parts[3];
            Frame fore = Math.abs(this.bent[1]) < 1.0 ? f : f.copy().move(0, 4 / 16.0, 0).turnDeg(0, this.bent[1]).move(0, -4 / 16.0, 0);
            return fore.at(0.5 / 16, 9.5 / 16, 0);
        }

        /** The middle of their left fist ({@code along} 0 the shoulder, 1 the knuckles), once drawn. */
        double[] leftFist(double along) {
            Frame f = this.parts[3];
            Frame fore = Math.abs(this.bent[1]) < 1.0 ? f : f.copy().move(0, 4 / 16.0, 0).turnDeg(0, this.bent[1]).move(0, -4 / 16.0, 0);
            return fore.at(1.0 / 16, (12.0 * along - 2.0) / 16, 0);
        }

        /** Where their right elbow is, once drawn. */
        double[] rightElbow() {
            return this.parts[2].copy().at(-1.0 / 16, 4 / 16.0, 0);
        }

        /** An arm ({@code k} 0 the right, 1 the left), bent at the elbow if theirs bend: its two halves meet in the bend's own mitre. */
        private void arm(Canvas to, BufferedImage skin, int tint, int k, int u, int v, double x, double g) {
            Frame f = this.parts[2 + k];
            double bend = this.bent[k];
            if (Math.abs(bend) < 1.0) {
                cube(to, f, skin, tint, u, v, x, -2, -2, 3, 12, 4, g);
                return;
            }
            Frame fore = f.copy().move(0, 4 / 16.0, 0).turnDeg(0, bend).move(0, -4 / 16.0, 0);
            double[][] top = new double[4][];
            double[][] mid = new double[4][];
            double[][] end = new double[4][];
            double mitre = -Math.tan(Math.toRadians(bend) * 0.5);
            for (int i = 0; i < 4; i++) {
                double cx = (i == 0 || i == 3 ? x - g : x + 3 + g) / 16;
                double cz = (i < 2 ? -2 - g : 2 + g) / 16;
                top[i] = f.at(cx, (-2 - g) / 16, cz);
                mid[i] = f.at(cx, 4 / 16.0 + mitre * cz, cz);
                end[i] = fore.at(cx, (10 + g) / 16, cz);
            }
            for (int half = 0; half < 2; half++) {
                double[][] a = half == 0 ? top : mid;
                double[][] b = half == 0 ? mid : end;
                int from = v + 4 + 6 * half;
                face(to, skin, tint, a[0], a[1], b[1], b[0], u + 4, from, u + 7, from + 6);
                face(to, skin, tint, a[2], a[3], b[3], b[2], u + 11, from, u + 14, from + 6);
                face(to, skin, tint, a[3], a[0], b[0], b[3], u, from, u + 4, from + 6);
                face(to, skin, tint, a[1], a[2], b[2], b[1], u + 7, from, u + 11, from + 6);
            }
            face(to, skin, tint, top[3], top[2], top[1], top[0], u + 4, v, u + 7, v + 4);
            face(to, skin, tint, end[0], end[1], end[2], end[3], u + 7, v, u + 10, v + 4);
        }

        /** The body bent at its middle, its two halves meeting in the bend's own mitre as an arm's do. */
        private void torso(Canvas to, BufferedImage skin, int tint, int v, double g) {
            Frame f = this.parts[1];
            Frame over = f.copy().move(0, 6 / 16.0, 0).turnDeg(0, this.waisted).move(0, -6 / 16.0, 0);
            double mitre = Math.tan(Math.toRadians(this.waisted) * 0.5);
            double[][][] rows = new double[3][4][];
            for (int i = 0; i < 4; i++) {
                double cx = (i == 0 || i == 3 ? -4 - g : 4 + g) / 16;
                double cz = (i < 2 ? -2 - g : 2 + g) / 16;
                rows[0][i] = over.at(cx, -g / 16, cz);
                rows[1][i] = f.at(cx, 6 / 16.0 + mitre * cz, cz);
                rows[2][i] = f.at(cx, (12 + g) / 16, cz);
            }
            for (int half = 0; half < 2; half++) {
                double[][] a = rows[half];
                double[][] b = rows[half + 1];
                int from = v + 4 + 6 * half;
                face(to, skin, tint, a[0], a[1], b[1], b[0], 20, from, 28, from + 6);
                face(to, skin, tint, a[2], a[3], b[3], b[2], 32, from, 40, from + 6);
                face(to, skin, tint, a[3], a[0], b[0], b[3], 16, from, 20, from + 6);
                face(to, skin, tint, a[1], a[2], b[2], b[1], 28, from, 32, from + 6);
            }
            face(to, skin, tint, rows[0][3], rows[0][2], rows[0][1], rows[0][0], 20, v, 28, v + 4);
            face(to, skin, tint, rows[2][0], rows[2][1], rows[2][2], rows[2][3], 28, v, 36, v + 4);
        }

        /** A cube of a woman's torso or legs in her curves (piece/Curves), of anybody else's as it is. */
        private void curved(Canvas to, int part, BufferedImage skin, int tint, int u, int v, double x, double y, double z, int w, int h, int d, double g) {
            CURVES.set(this.woman && this.file == null ? new double[] {this.build().shoulders(), this.build().hips()} : null);
            cube(to, this.parts[part], skin, tint, u, v, x, y, z, w, h, d, g);
            CURVES.remove();
        }

        private void bust(Canvas to, BufferedImage skin, int tint, boolean jacket) {
            double grow = jacket ? 0.25 : 0.0;
            for (float[][] f : com.hexhaki.piece.FemaleBody.bustFaces(this.sway[0], this.sway[1], this.build().chest(), (float) grow)) {
                double[][] corners = new double[4][];
                for (int i = 0; i < 4; i++) {
                    corners[i] = new double[] {f[i][0], f[i][1], f[i][2], f[i][3], f[i][4]};
                }
                this.part(to, skin, tint, jacket ? 36 : 20, corners);
            }
        }

        private void part(Canvas to, BufferedImage skin, int tint, double v0, double[][] c) {
            double[][] p = new double[4][];
            double[][] uv = new double[4][];
            for (int i = 0; i < 4; i++) {
                p[i] = this.parts[1].at(c[i][0] / 16, c[i][1] / 16, c[i][2] / 16);
                boolean moved = c[i].length > 3;
                uv[i] = new double[] {(24 + Math.max(-3.99, Math.min(3.99, moved ? c[i][3] : c[i][0]))) / 64, (v0 + (moved ? c[i][4] : c[i][1])) / 64};
            }
            to.quad(p, uv, skin, tint, true);
        }
    }

    static void pivot(ModelPart part, float x, float y) {
        part.f_104200_ = x;
        part.f_104201_ = y;
    }

    /** A cube of the player's model, its faces on the skin as Minecraft unwraps them. */
    static void cube(Canvas to, Frame f, BufferedImage skin, int tint, int u, int v, double x, double y, double z, int w, int h, int d, double g) {
        double x0 = (x - g) / 16;
        double y0 = (y - g) / 16;
        double z0 = (z - g) / 16;
        double x1 = (x + w + g) / 16;
        double y1 = (y + h + g) / 16;
        double z1 = (z + d + g) / 16;
        double[][] c = {f.at(x0, y0, z0), f.at(x1, y0, z0), f.at(x1, y1, z0), f.at(x0, y1, z0), f.at(x0, y0, z1), f.at(x1, y0, z1), f.at(x1, y1, z1),
            f.at(x0, y1, z1)};
        face(to, skin, tint, c[0], c[1], c[2], c[3], u + d, v + d, u + d + w, v + d + h);
        face(to, skin, tint, c[5], c[4], c[7], c[6], u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h);
        face(to, skin, tint, c[4], c[0], c[3], c[7], u, v + d, u + d, v + d + h);
        face(to, skin, tint, c[1], c[5], c[6], c[2], u + d + w, v + d, u + 2 * d + w, v + d + h);
        face(to, skin, tint, c[4], c[5], c[1], c[0], u + d, v, u + d + w, v + d);
        face(to, skin, tint, c[3], c[2], c[6], c[7], u + d + w, v, u + d + 2 * w, v + d);
    }

    /** The torso's and the hips' breadth of the woman whose cube is being drawn, in her curves; or null. */
    static final ThreadLocal<double[]> CURVES = new ThreadLocal<>();

    private static void face(Canvas to, BufferedImage skin, int tint, double[] a, double[] b, double[] c, double[] d, double u0, double v0, double u1,
                             double v1) {
        double e = 0.01;
        double[] curves = CURVES.get(); // (each picture is drawn by a thread of its own)
        if (curves != null) {
            double[][] uv = {{u0 / 64, v0 / 64}, {u1 / 64, v0 / 64}, {u1 / 64, v1 / 64}, {u0 / 64, v1 / 64}};
            if (com.hexhaki.piece.Curves.lay(new double[][] {a, b, c, d}, uv, 1.0, curves[0], curves[1], 1.0, slice -> {
                double[][] on = new double[4][];
                for (int i = 0; i < 4; i++) {
                    on[i] = new double[] {Math.max(u0 + e, Math.min(u1 - e, u0 + (u1 - u0) * slice[i][3])) / 64,
                        Math.max(v0 + e, Math.min(v1 - e, v0 + (v1 - v0) * slice[i][4])) / 64};
                }
                to.quad(slice, on, skin, tint, true);
            })) {
                return;
            }
        }
        to.quad(new double[][] {a, b, c, d}, new double[][] {{(u0 + e) / 64, (v0 + e) / 64}, {(u1 - e) / 64, (v0 + e) / 64}, {(u1 - e) / 64, (v1 - e) / 64},
            {(u0 + e) / 64, (v1 - e) / 64}}, skin, tint, true);
    }
}
