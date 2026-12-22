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
package com.hexhaki.piece.haki;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.style.StyleRig;
import com.hexhaki.piece.style.StyleShow;

/**
 * What is seen of {@link RageScene}, all of it 3D meshes in the frame the camera sits at the origin of (client/haki/RageFx draws it, tools/
 * preview/RageShots shows it): the lost one going down and lying there ({@link #lost}), the light they turn into ({@link #motes}), they as
 * they were before the one who kneels ({@link #memory}), the tears ({@link #tears}), then the wind that tears round the body
 * ({@link #wind}), its two bursts ({@link #burst}) and the ground it carries off ({@link #rocks}). The Conqueror's lightning is the game's own
 * (RageScene.bolts).
 */
public final class RageArt {
    /** The light the lost one turns into. */
    static final int WARM = 0xFFE9B8;
    static final int PALE = 0xFFFBEF;
    static final int TEAR = 0xCFE8FF;
    static final int MOTES = 46;
    static final int ROCKS = 30;
    static final int TEARS = 9;
    static final int WINDS = 46;
    static final int GUSTS = 34;
    static final int ALONG = 10;
    /** How long a burst of the wind is seen (ticks). */
    static final double BLOWN = 24.0;

    private RageArt() {
    }

    // -------------------------------------------------------------------------------------------------- the lost one

    /** How far the body comes down to lie on the ground (its middle turned about: StyleRig). */
    static final double FLAT = -0.55;
    /** Going down: {tick, then x..bend of the body, the head, the arms and the legs}: the knees give way, over backwards and flat. */
    private static final double[] FALLS = {0, 4, 9, 12, 14, 16};
    private static final double[][][] DOWN = {
        {{0, 0, 0, 0, 0, 0, 0}, {0, 0, 0}, {0, 0, 4, -4}, {0, 0, -4, -4}, {0, 0, 1, 2}, {0, 0, -1, 2}},
        {{0, -0.05, 0, 6, 0, 0, 10}, {18, 0, 0}, {6, 0, 10, -8}, {4, 0, -10, -8}, {-30, 0, 4, 52}, {-24, 0, -4, 44}},
        {{0, -0.24, 0, 52, 0, 0, -6}, {-16, 0, 0}, {-62, 0, 34, -10}, {-70, 0, -30, -16}, {-22, 0, 8, 26}, {-30, 0, -8, 40}},
        {{0, FLAT, 0, 90, 0, 0, 0}, {-4, 0, 0}, {-4, 0, 62, -14}, {-6, 0, -48, -26}, {0, 0, 14, 6}, {-10, 0, -12, 22}},
        {{0, FLAT + 0.05, 0, 84, 0, 0, 0}, {-4, 14, 0}, {-16, 0, 66, -8}, {-20, 0, -56, -12}, {-10, 0, 14, 14}, {-20, 0, -12, 34}},
        {{0, FLAT, 0, 90, 0, 0, 0}, {-4, 24, 0}, {-4, 0, 62, -14}, {-6, 0, -48, -26}, {0, 0, 14, 6}, {-10, 0, -12, 22}}};
        private static final int[] PARTS = {StyleRig.BODY, StyleRig.HEAD, StyleRig.RIGHT_ARM, StyleRig.LEFT_ARM, StyleRig.RIGHT_LEG, StyleRig.LEFT_LEG};

    static void set(float[][] pose, int part, double x, double y, double z, double pitch, double yaw, double roll, double bend) {
        float[] p = pose[part];
        p[0] = (float) x;
        p[1] = (float) y;
        p[2] = (float) z;
        p[3] = (float) pitch;
        p[4] = (float) yaw;
        p[5] = (float) roll;
        p[6] = (float) bend;
        p[7] = 1.0F;
    }

    /** The lost one's body {@code t} ticks into the scene, into {@code pose}. */
    static void down(double t, float[][] pose) {
        int i = 1;
        while (i < FALLS.length - 1 && t > FALLS[i]) {
            i++;
        }
        double k = Math.max(0.0, Math.min(1.0, (t - FALLS[i - 1]) / (FALLS[i] - FALLS[i - 1])));
        k = i == 2 || i == 3 ? k * k : RageScene.smooth(k);
        for (int part = 0; part < PARTS.length; part++) {
            double[] a = DOWN[i - 1][part];
            double[] b = DOWN[i][part];
            double[] v = new double[a.length];
            for (int c = 0; c < v.length; c++) {
                v[c] = a[c] + (b[c] - a[c]) * k;
            }
            switch (part) {
                case 0 -> set(pose, PARTS[part], v[0], v[1], v[2], v[3], v[4], v[5], v[6]);
                case 1 -> set(pose, PARTS[part], 0, 0, 0, v[0], v[1], v[2], 0);
                default -> set(pose, PARTS[part], 0, 0, 0, v[0], v[1], v[2], v[3]);
            }
        }
    }

    /** How much of the lost one's body is still there (1 to 0): it goes over into light as they are remembered. */
    public static double there(double t) {
        return 1.0 - RageScene.smooth((t - RageScene.MEMORY + 14.0) / 14.0);
    }

    /** {@code skin} at {@code size} of itself about a body's feet, {@code alpha} of it there. */
    static AstralArt.Skin sized(AstralArt.Skin skin, StyleShow.Place place, double size, double alpha) {
        double x = place.x();
        double y = place.y();
        double z = place.z();
        double[] at = new double[12];
        return (xyz, uv, argb, nx, ny, nz) -> {
            for (int k = 0; k < 12; k += 3) {
                at[k] = x + (xyz[k] - x) * size;
                at[k + 1] = y + (xyz[k + 1] - y) * size;
                at[k + 2] = z + (xyz[k + 2] - z) * size;
            }
            skin.quad(at, uv, (int) Math.round((argb >>> 24) * alpha) << 24 | argb & 0xFFFFFF, nx, ny, nz);
        };
    }

    static FireMesh.Sink sized(FireMesh.Sink sink, StyleShow.Place place, double size) {
        double x = place.x();
        double y = place.y();
        double z = place.z();
        double[] at = new double[12];
        return (xyz, argb) -> {
            for (int k = 0; k < 12; k += 3) {
                at[k] = x + (xyz[k] - x) * size;
                at[k + 1] = y + (xyz[k + 1] - y) * size;
                at[k + 2] = z + (xyz[k + 2] - z) * size;
            }
            sink.quad(at, argb);
        };
    }

    /** The lost one's own body going down where they stood ({@code place}: their feet, their facing) and lying there. */
    public static void lost(AstralArt.Skin skin, StyleShow.Place place, double t, double size, float[][] pose) {
        double there = there(t);
        if (there > 0.01) {
            down(t, pose);
            AstralArt.left(sized(skin, place, size, there), pose, place);
        }
    }

    /** How far before the one who kneels the lost one stands, as they were (blocks). */
    public static double before(double size) {
        return 0.5 + 0.72 * size;
    }

    /**
     * The lost one as they were, before the one who kneels ({@code place}: their feet, facing them): a hand laid on the bowed head, their own
     * bent down to it. The skin into {@code skin}, its light into {@code glow}; either may be null.
     */
    public static void memory(AstralArt.Skin skin, FireMesh.Sink glow, StyleShow.Place place, double t, double size, float[][] pose) {
        double there = RageScene.memory(t);
        if (there < 0.01) {
            return;
        }
        for (float[] part : pose) {
            java.util.Arrays.fill(part, 0.0F);
        }
        double breath = Math.sin(t * 0.09);
        double reach = RageScene.smooth((t - RageScene.MEMORY - 5.0) / 12.0);
        // the hand from the shoulder to the crown of the bowed head
        double down = RageScene.eyes(t) + 0.16 - 1.38 * size;
        double out = before(size) - RageScene.ahead(t) + 0.1;
        double pitch = -90.0 - Math.toDegrees(Math.atan2(down, out));
        set(pose, StyleRig.BODY, 0.0, 0.03 + 0.015 * breath, 0.0, 0.0, 0.0, 0.0, 8.0 * reach);
        set(pose, StyleRig.HEAD, 0.0, 0.0, 0.0, size < 0.8 ? 4.0 : 24.0 * reach, 0.0, 6.0 * reach, 0.0);
        set(pose, StyleRig.RIGHT_ARM, 0.0, 0.0, 0.0, (pitch - 8.0) * reach, -10.0 * reach, 4.0 * (1.0 - reach), -10.0);
        set(pose, StyleRig.LEFT_ARM, 0.0, 0.0, 0.0, -4.0, 0.0, -5.0, -8.0);
        set(pose, StyleRig.RIGHT_LEG, 0.0, 0.0, 0.0, 3.0, 0.0, 1.0, 4.0);
        set(pose, StyleRig.LEFT_LEG, 0.0, 0.0, 0.0, -2.0, 0.0, -1.0, 3.0);
        AstralArt.spirit(skin == null ? null : sized(skin, place, size, 1.0), glow == null ? null : sized(glow, place, size), pose, place, there);
    }

    /**
     * The light between the two: out of the body that lay at ({@code lx}, {@code ly}, {@code lz}) facing {@code la} (radians) as it goes, to
     * where they stand again ({@code mx}, {@code my}, {@code mz}), and up and away as they go for good.
     */
    public static void motes(FireMesh.Sink sink, double lx, double ly, double lz, double la, double mx, double my, double mz, double t, double size, int seed) {
        double from = RageScene.MEMORY - 14.0;
        if (t < from || t > RageScene.GONE + 34.0) {
            return;
        }
        for (int i = 0; i < MOTES; i++) {
            double r1 = FireMesh.rand(seed, i * 5);
            double r2 = FireMesh.rand(seed, i * 5 + 1);
            double r3 = FireMesh.rand(seed, i * 5 + 2);
            double r4 = FireMesh.rand(seed, i * 5 + 3);
            // along the body as it lies on its back (its head behind its feet), and up the body as it stands
            double back = (r1 * 1.8 - 0.1) * size;
            double ax = lx + Math.sin(la) * back + (r2 - 0.5) * 0.6 * size;
            double ay = ly + 0.14 + 0.16 * r3;
            double az = lz - Math.cos(la) * back + (r4 - 0.5) * 0.6 * size;
            double bx = mx + (r2 - 0.5) * 0.62 * size;
            double by = my + (0.1 + 1.75 * r1) * size;
            double bz = mz + (r4 - 0.5) * 0.34 * size;
            double come = RageScene.smooth((t - from - 8.0 * r3) / 15.0);
            double gone = Math.max(0.0, (t - RageScene.GONE + 17.0 - 9.0 * r4) / 32.0);
            if (gone >= 1.0) {
                continue;
            }
            double arch = Math.sin(Math.PI * come);
            double x = ax + (bx - ax) * come + 0.35 * arch * (r4 - 0.5) + gone * (r2 - 0.5) * 1.8 + 0.12 * gone * Math.sin(t * 0.2 + i);
            double y = ay + (by - ay) * come + 0.55 * arch * r2 + 2.6 * Math.pow(gone, 1.4) * (0.6 + 0.6 * r3);
            double z = az + (bz - az) * come + 0.35 * arch * (r2 - 0.5) + gone * (r4 - 0.5) * 1.8 + 0.12 * gone * Math.cos(t * 0.17 + i);
            double shown = RageScene.smooth((t - from - 8.0 * r3) / 5.0) * (1.0 - RageScene.smooth((gone - 0.45) / 0.55));
            // inside the figure they are its own light; round it they glitter
            shown *= come >= 1.0 && gone <= 0.0 ? 0.35 : 1.0;
            double beat = 0.75 + 0.25 * Math.sin(t * 0.5 + i * 1.7);
            double at = 0.02 + 0.018 * r3;
            FireMesh.shell(sink, x, y, z, at * 3.6, WARM, 0.34 * shown * beat, 0.0);
            FireMesh.shell(sink, x, y, z, at, PALE, 0.95 * shown, 0.5 * shown);
        }
    }

    // -------------------------------------------------------------------------------------------------- the one who is left

    /** The way from ahead of the player (radians: their facing) to the world: {@code right}, {@code ahead} into x and z. */
    private static double wx(double yaw, double right, double ahead) {
        return -Math.cos(yaw) * right - Math.sin(yaw) * ahead;
    }

    private static double wz(double yaw, double right, double ahead) {
        return -Math.sin(yaw) * right + Math.cos(yaw) * ahead;
    }

    /** Tears: falling from the bowed face, and torn off it upward by the scream. The body at ({@code x}, {@code y}, {@code z}) facing {@code yaw} (radians). */
    public static void tears(FireMesh.Sink sink, double x, double y, double z, double yaw, double t, int seed) {
        for (int i = 0; i < TEARS; i++) {
            double fell = RageScene.KNEES + 4.0 + i * 7.3 + 3.0 * FireMesh.rand(seed, 900 + i);
            double since = t - fell;
            double side = (i & 1) == 0 ? 0.13 : -0.13;
            if (since > 0.0 && since < 12.0 && fell < RageScene.STILL - 4.0) {
                double drop = 0.05 * since + 0.016 * since * since;
                double h = RageScene.eyes(fell) - 0.12 - drop;
                if (h > 0.02) {
                    double ahead = RageScene.ahead(fell) + 0.17;
                    FireMesh.streak(sink, x + wx(yaw, side, ahead), y + h, z + wz(yaw, side, ahead), 0.0, -1.0, 0.0, 0.1 + 0.05 * since * 0.3, 0.022, TEAR, 0.9);
                }
            }
        }
        for (int i = 0; i < 12; i++) {
            double left = RageScene.SCREAM + 2.0 + i * 2.6;
            double since = t - left;
            if (since > 0.0 && since < 13.0) {
                double side = ((i & 1) == 0 ? 1.0 : -1.0) * (0.13 + 0.035 * since * (0.5 + FireMesh.rand(seed, 950 + i)));
                double up = RageScene.eyes(left) + 0.05 + 0.13 * since;
                double ahead = RageScene.ahead(left) + 0.2 - 0.03 * since;
                FireMesh.streak(sink, x + wx(yaw, side, ahead), y + up, z + wz(yaw, side, ahead), 0.1 * wx(yaw, Math.signum(side), 0.0), 0.35,
                    0.1 * wz(yaw, Math.signum(side), 0.0), 0.2, 0.03, TEAR, 0.95 * (1.0 - since / 13.0));
            }
        }
    }

    /** A strip of air: its middle's points (x, y, z each), laid out before it is drawn. */
    private static final double[] LINE = new double[(ALONG + 1) * 3];

    /**
     * One strip of air along {@link #LINE}, {@code wide} across at its middle and turned to the camera (at the origin), clear at its edges and
     * its two ends.
     */
    private static void strip(FireMesh.Sink sink, double wide, double alpha) {
        double lx = 0.0;
        double ly = 0.0;
        double lz = 0.0;
        double hx = 0.0;
        double hy = 0.0;
        double hz = 0.0;
        int before = 0;
        int clear = FireMesh.argb(0.0, GustArt.AIR_EDGE);
        for (int k = 0; k <= ALONG; k++) {
            int i = k * 3;
            int from = Math.max(0, k - 1) * 3;
            int to = Math.min(ALONG, k + 1) * 3;
            double tx = LINE[to] - LINE[from];
            double ty = LINE[to + 1] - LINE[from + 1];
            double tz = LINE[to + 2] - LINE[from + 2];
            double x = LINE[i];
            double y = LINE[i + 1];
            double z = LINE[i + 2];
            double wx = ty * z - tz * y;
            double wy = tz * x - tx * z;
            double wz = tx * y - ty * x;
            double s = k / (double) ALONG;
            double w = wide * (0.18 + 0.82 * Math.sin(Math.PI * s)) / Math.max(1.0E-6, Math.sqrt(wx * wx + wy * wy + wz * wz));
            wx *= w;
            wy *= w;
            wz *= w;
            // never thick right before the camera
            double near = RageScene.smooth((Math.sqrt(x * x + y * y + z * z) - 0.7) / 1.4);
            int mid = FireMesh.argb(alpha * near * Math.sin(Math.PI * Math.pow(s, 0.8)), s > 0.5 ? GustArt.AIR : GustArt.AIR_EDGE);
            if (k > 0) {
                double px = LINE[i - 3];
                double py = LINE[i - 2];
                double pz = LINE[i - 1];
                FireMesh.quad(sink, px - lx, py - ly, pz - lz, clear, px, py, pz, before, x, y, z, mid, x - wx, y - wy, z - wz, clear);
                FireMesh.quad(sink, px, py, pz, before, px + lx, py + ly, pz + lz, clear, x + wx, y + wy, z + wz, clear, x, y, z, mid);
            }
            lx = wx;
            ly = wy;
            lz = wz;
            before = mid;
        }
    }

    /**
     * The wind torn up round the body at ({@code x}, {@code y}, {@code z}), blowing as hard as {@code k} (0 to 1; RageScene.wind): strips of air
     * wound about it, climbing and flung wider as they go.
     */
    public static void wind(FireMesh.Sink sink, double x, double y, double z, double time, double k, int seed) {
        if (k < 0.02) {
            return;
        }
        for (int i = 0; i < WINDS; i++) {
            double life = 11.0 + 8.0 * FireMesh.rand(seed, i * 11);
            double phase = time / life + FireMesh.rand(seed, i * 11 + 1);
            int beat = (int) Math.floor(phase);
            double u = phase - beat;
            int own = seed + i * 131 + beat * 17;
            if (FireMesh.rand(own, 1) > 0.3 + 0.8 * k) {
                continue;
            }
            double a = Math.PI * 2.0 * (i + FireMesh.rand(own, 2)) / WINDS + (3.0 + 1.6 * k) * u;
            double long1 = 0.9 + 1.0 * FireMesh.rand(own, 3);
            double foot = 0.6 + 1.5 * Math.pow(FireMesh.rand(own, 4), 1.4);
            double low = 0.1 + 1.0 * FireMesh.rand(own, 5);
            double climbs = (1.2 + 2.2 * k) * (0.6 + 0.8 * FireMesh.rand(own, 6));
            double tilt = 0.25 * (FireMesh.rand(own, 7) - 0.5);
            for (int j = 0; j <= ALONG; j++) {
                double s = j / (double) ALONG;
                double b = a - long1 * (1.0 - s);
                double v = u - 0.22 * (1.0 - s);
                double out = foot * (0.8 + 0.75 * Math.max(0.0, v) * (0.6 + k));
                LINE[j * 3] = x + Math.cos(b) * out;
                LINE[j * 3 + 1] = y + low + climbs * v + tilt * out * Math.sin(b);
                LINE[j * 3 + 2] = z + Math.sin(b) * out;
            }
            strip(sink, (0.07 + 0.12 * FireMesh.rand(own, 8)) * (0.6 + 0.7 * k), 0.95 * Math.min(1.0, 0.3 + k) * RageScene.smooth(u / 0.25)
                * (1.0 - RageScene.smooth((u - 0.5) / 0.5)));
        }
    }

    /**
     * What bursts off the body, {@code since} ticks ago and {@code hard} (1: the surge): rings of air going out, the air itself flung every way
     * in strips and streaks.
     */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double since, double hard, int seed) {
        if (since < 0.0 || since > BLOWN) {
            return;
        }
        double u = since / BLOWN;
        double out = 1.0 - Math.pow(1.0 - u, 2.8);
        double fade = Math.pow(1.0 - u, 1.3);
        double reach = 13.0 * hard;
        FireMesh.shell(sink, x, y + RageScene.CHEST, z, 0.6 + 0.75 * reach * out, GustArt.AIR_EDGE, 0.0, 0.22 * fade);
        FireMesh.ring(sink, x, y + 0.6, z, 0.0, 1.0, 0.0, 0.8 + reach * out, 1.1 + 1.6 * u, 0.8, GustArt.AIR, 0.55 * fade);
        FireMesh.ring(sink, x, y + 1.5, z, 0.0, 1.0, 0.0, 0.5 + 0.7 * reach * out, 0.6 + 1.0 * u, -0.6, GustArt.AIR, 0.45 * fade);
        for (int i = 0; i < GUSTS; i++) {
            double r1 = FireMesh.rand(seed, 500 + i * 6);
            double r2 = FireMesh.rand(seed, 501 + i * 6);
            double r3 = FireMesh.rand(seed, 502 + i * 6);
            double a = Math.PI * 2.0 * (i + 0.8 * r1) / GUSTS;
            double lift = -0.12 + 0.95 * r2 * r2;
            double flat = Math.sqrt(1.0 - lift * lift);
            double head = reach * out * (0.6 + 0.55 * r3);
            double tail = Math.max(0.35, head - (1.4 + 2.8 * r1) * (0.4 + out));
            if (head - tail < 0.15) {
                continue;
            }
            for (int j = 0; j <= ALONG; j++) {
                double far = tail + (head - tail) * j / ALONG;
                double b = a + 0.05 * far * (r3 - 0.2);
                double curl = 0.05 * far * Math.sin(far * 0.9 + r1 * 6.0);
                LINE[j * 3] = x + Math.cos(b) * flat * far;
                LINE[j * 3 + 1] = Math.max(y + 0.12, y + RageScene.CHEST + lift * far + curl);
                LINE[j * 3 + 2] = z + Math.sin(b) * flat * far;
            }
            strip(sink, 0.12 + 0.22 * r3 * (0.5 + out), 0.9 * fade);
            if (i % 2 == 0) {
                FireMesh.streak(sink, x + Math.cos(a) * flat * head * 1.05, y + RageScene.CHEST + lift * head, z + Math.sin(a) * flat * head * 1.05, Math.cos(a) * flat, lift,
                    Math.sin(a) * flat, 1.6 + 1.4 * r2, 0.035, GustArt.AIR_EDGE, 0.6 * fade);
            }
        }
    }

    /** The ground torn up round the body, hanging in the air and turning ({@code lifted}: RageScene.lifted), let fall at the end; {@code rgb} its own colour. */
    public static void rocks(FireMesh.Sink sink, double x, double y, double z, double t, int rgb, int seed) {
        double lifted = RageScene.lifted(t);
        if (t < RageScene.SCREAM || t > RageScene.CALM + 40.0) {
            return;
        }
        double gone = 1.0 - RageScene.smooth((t - RageScene.CALM - 18.0) / 20.0);
        double thrown = RageScene.smooth((t - RageScene.SURGE) / 9.0);
        for (int i = 0; i < ROCKS; i++) {
            double r = FireMesh.rand(seed, 300 + i * 4);
            double late = 7.0 * FireMesh.rand(seed, 301 + i * 4);
            double up = Math.min(lifted, RageScene.smooth((t - RageScene.SCREAM - late) / 12.0));
            if (t - RageScene.SCREAM < late) {
                continue;
            }
            double a = Math.PI * 2.0 * (i + 0.7 * r) / ROCKS + 0.006 * (t - RageScene.SCREAM) * (0.4 + r);
            double out = 1.4 + 2.9 * FireMesh.rand(seed, 302 + i * 4) + 0.9 * thrown;
            double high = (0.5 + 3.4 * FireMesh.rand(seed, 303 + i * 4)) * up + 0.07 * up * Math.sin(t * 0.16 + i);
            double sx = x + Math.cos(a) * out;
            double sy = y + 0.05 + high;
            double sz = z + Math.sin(a) * out;
            // none hangs right before the camera
            double near = RageScene.smooth((Math.sqrt(sx * sx + sy * sy + sz * sz) - 1.2) / 1.6);
            double size = (0.09 + 0.16 * r * r) * near * RageScene.smooth(gone * 2.0);
            FireMesh.shard(sink, sx, sy, sz, size, (0.05 + 0.08 * r) * (t - RageScene.SCREAM) * (up > 0.02 ? 1.0 : 0.0) + i,
                seed + i, FireMesh.mix(rgb, 0x000000, 0.25 * r), 1.0);
        }
    }
}
