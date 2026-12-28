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

import com.hexhaki.piece.duo.Duo;
import com.hexhaki.piece.duo.DuoGame;
import com.hexhaki.piece.duo.DuoMove;
import com.hexhaki.piece.duo.Solo;

/**
 * What the two of them have in their hands at a decoration (pure), in plain colours: cups, slices of bread with their bites out, flowers, a
 * towel, a spyglass; and what the partner has there by themselves ({@link SoloScene}). Each is where the moment's hands and heads are, so
 * that nothing ever floats beside them.
 */
public final class DuoProps {
    /** Takes a face of one colour: four corners (r, u, h each) and the way it looks. */
    public interface Paint {
        void face(int rgb, double[] at, double nx, double ny, double nz);
    }

    private static final double PX = 1.0 / 16.0;
    static final int CHINA = 0xF4EFE4;
    static final int BLUE = 0x4A78A8;
    static final int DRINK = 0x9A5A26;
    static final int CRUST = 0xA8682E;
    static final int CRUMB = 0xF0D9A6;
    static final int STEM = 0x4E8A3C;
    static final int LEAF = 0x6AA84C;
    static final int HEART = 0xF6C84A;
    static final int[] PETALS = {0xF49AB4, 0xFFFFFF, 0xF2B14A, 0xC79BE8, 0xF0697C};
    static final int LINEN = 0xF6F3EA;
    static final int STRIPE = 0x7FB3C8;
    static final int BRASS = 0xD9A441;
    static final int LEATHER = 0x6B3F24;
    static final int GLASS = 0xBFE6F2;
    static final int TIN = 0x6FA3B8;
    static final int TIN_LOW = 0x4E7F95;
    static final int DROP = 0x8FD0F0;
    static final int STEEL = 0xCBD3DA;
    static final int ROSE = 0xD9566E;
    static final int COVER = 0x8C2F3E;
    static final int PAGE = 0xF7EFD8;
    static final int WRIT = 0x6B5A48;

    private DuoProps() {
    }

    /** Everything held in {@code g}'s moment {@code c}. */
    public static void draw(DuoGame g, double partial, double[] c, Paint to) {
        double k = DuoScene.taken(g, partial);
        double age = g.age() + partial;
        double w = g.move() == DuoMove.NONE ? 0.0 : DuoScene.weight(age, g.end());
        boolean flip = g.side < 0;
        int far = flip ? CosyScene.MY_RIGHT : CosyScene.MY_LEFT;
        int theirFar = flip ? CosyScene.LEFT_HAND : CosyScene.RIGHT_HAND;
        int near = flip ? CosyScene.MY_LEFT : CosyScene.MY_RIGHT;
        switch (g.scene) {
            case TEA -> {
                double sip = g.move() == DuoMove.SIP ? w * CosyScene.smooth((age - 10.0) / 7.0) : 0.0;
                double treat = g.move() == DuoMove.TREAT ? w * CosyScene.smooth((age - 11.0) / 8.0) : 0.0;
                cup(c, CosyScene.ME, far, k, 38.0 * sip - 38.0 * treat, to);
                cup(c, CosyScene.HEAD, theirFar, k, 38.0 * sip, to);
            }
            case BREAD -> {
                // (the hand it is in wipes the crumb off: the other one has it meanwhile)
                double other = g.move() == DuoMove.CRUMB ? w : 0.0;
                slice(c, CosyScene.ME, far, k * Math.max(0.0, 1.0 - 2.0 * other), g.mine(), to);
                slice(c, CosyScene.ME, near, k * Math.max(0.0, 2.0 * other - 1.0), g.mine(), to);
                slice(c, CosyScene.HEAD, theirFar, k, g.theirs(), to);
            }
            case FLOWER -> flowers(g, age, w, k, c, near, theirFar, to);
            case TOWEL -> {
                double theirs = g.move() == DuoMove.RUFFLE ? w : 0.0;
                double mine = g.move() == DuoMove.DRIED ? w : 0.0;
                towel(c, k, theirs, mine, g.move() == DuoMove.WRAP ? w : 0.0, to);
            }
            case SPYGLASS -> spyglass(c, theirFar, k, to);
            default -> {
            }
        }
    }

    /** What one has in hand at a decoration by themselves, in the moment {@code c} ({@link SoloScene#at}); {@code ink}: the colour of the fruit they pick. */
    public static void draw(Solo what, double t, int seed, double far, double high, double[] c, int ink, Paint to) {
        double k = SoloScene.taken(what, t);
        if (k < 0.05) {
            return;
        }
        int right = CosyScene.RIGHT_HAND;
        switch (what) {
            case SIP -> cup(c, CosyScene.HEAD, right, k, 34.0 * Math.max(DuoScene.on(t, 52.0, 78.0, 7.0, 7.0), DuoScene.on(t, 124.0, 150.0, 7.0, 7.0)), to);
            case NIBBLE -> loaf(c, right, k, SoloScene.bitten(t), to);
            case WATER -> can(c, k, SoloScene.poured(t), to);
            case TRIM -> scissors(c, k, SoloScene.snip(t), to);
            case SCAN -> spyglass(c, CosyScene.RIGHT_HAND, k, to);
            case READ -> book(c, k, t, to);
            case SNIFF -> {
                double[] arm = forearm(c, CosyScene.HEAD, right);
                flower(new double[] {c[right] + arm[0] * 0.3 * PX, c[right + 1] + arm[1] * 0.3 * PX, c[right + 2] + arm[2] * 0.3 * PX}, new double[] {-0.1, -0.15, 1.0}, k,
                    PETALS[Math.floorMod(seed, PETALS.length)], to);
            }
            case WRITE -> letter(c, k, t, far, high, to);
            case FOLD -> cloth(c, k, t, to);
            case PICK, STORE -> {
                basket(onArm(c), facing(c, CosyScene.HEAD), k,
                    SoloScene.full(what, t), ink, to);
                if (SoloScene.holds(what, t)) {
                    double[] mine = forearm(c, CosyScene.HEAD, right);
                    double r = 1.5 * PX;
                    fruit(new double[] {c[right] + mine[0] * r, c[right + 1] + mine[1] * r, c[right + 2] + mine[2] * r}, 1.55, ink, to);
                }
            }
            case TIDY -> {
                if (SoloScene.holds(what, t)) {
                    tin(c, right, to);
                }
            }
            case OFFER -> {
                double[] at = mid(c);
                at[2] += 4.6 * PX;
                double[] arm = onArm(c);
                double back = SoloScene.carried(t);
                for (int i = 0; i < 3; i++) {
                    at[i] += (arm[i] - at[i]) * back;
                }
                basket(at, facing(c, CosyScene.HEAD), k, SoloScene.full(what, t), ink, to);
            }
            default -> {
            }
        }
    }

    static final int TIN_BODY = 0x3F6E8C;
    static final int TIN_LID = 0x5B8FB0;
    static final int TIN_BAND = 0xE3C36A;

    /** A small painted tin with a brass band, held by its sides in {@code hand}. */
    private static void tin(double[] c, int hand, Paint to) {
        double[] arm = forearm(c, CosyScene.HEAD, hand);
        double[][] f = frame(new double[] {0.0, 0.0, 1.0}, facing(c, CosyScene.HEAD));
        double[] o = {c[hand] + arm[0] * 1.6 * PX, c[hand + 1] + arm[1] * 1.6 * PX, c[hand + 2] + arm[2] * 1.6 * PX};
        box(o, f, 1.0, 0.0, 0.1, 0.0, 1.5, 0.95, 1.05, TIN_BODY, to);
        box(o, f, 1.0, 0.0, 0.1, 0.0, 1.56, 0.22, 1.11, TIN_BAND, to);
        box(o, f, 1.0, 0.0, 1.2, 0.0, 1.62, 0.25, 1.17, TIN_LID, to);
    }

    /** Where a basket carried on the left arm hangs from: a little up the forearm. */
    private static double[] onArm(double[] c) {
        int left = CosyScene.LEFT_HAND;
        double[] arm = forearm(c, CosyScene.HEAD, left);
        return new double[] {c[left] - arm[0] * 2.2 * PX, c[left + 1] - arm[1] * 2.2 * PX, c[left + 2] - arm[2] * 2.2 * PX - 0.5 * PX};
    }

    static final int WICKER = 0xC79A5B;
    static final int WICKER_LOW = 0xA97C42;
    static final int WICKER_RIM = 0xE0BC80;

    /** A basket hanging by the top of its handle at {@code o}: {@code full} of fruit (0 to 1). */
    static void basket(double[] o, double[] face, double k, double full, int ink, Paint to) {
        double[][] f = frame(new double[] {0.0, 0.0, 1.0}, face);
        double[] body = place(o, f, 0.0, -7.6 * k, 0.0);
        turned(body, f, PX * k, new double[][] {{0.0, 2.3}, {1.5, 2.9}, {3.0, 3.3}, {3.6, 3.5}}, 10, new int[] {WICKER_LOW, WICKER, WICKER_RIM}, to);
        disc(body, f, PX * k, 0.0, 2.3, 10, WICKER_LOW, false, to);
        disc(body, f, PX * k, 2.6, 3.2, 10, WICKER_LOW, true, to);
        // the handle, over from side to side
        for (int i = 0; i < 9; i++) {
            double a = Math.PI * (i + 0.5) / 9.0;
            box(o, f, k, 3.2 * Math.cos(a), -4.4 + 4.2 * Math.sin(a), 0.0, 0.32 + 0.36 * Math.sin(a), 0.32 + 0.36 * Math.abs(Math.cos(a)), 0.4, WICKER_RIM, to);
        }
        int many = (int) Math.round(full * 7.0);
        for (int i = 0; i < many; i++) {
            double a = i * 2.4;
            double r = i == 0 ? 0.0 : 1.75;
            fruit(place(o, f, r * Math.cos(a) * k, (i == 0 ? -3.6 : -4.3) * k, r * Math.sin(a) * k), 1.25 * k, shade(ink, 1.0 - 0.07 * (i % 3)), to);
        }
    }

    /** A round fruit of radius {@code r} (pixels) about {@code o}, its stalk and leaf on top. */
    private static void fruit(double[] o, double r, int ink, Paint to) {
        double[][] f = {{1.0, 0.0, 0.0}, {0.0, 0.0, 1.0}, {0.0, 1.0, 0.0}};
        int low = shade(ink, 0.80);
        turned(o, f, PX * r, new double[][] {{-0.92, 0.42}, {-0.45, 0.92}, {0.35, 0.96}, {0.86, 0.5}}, 8, new int[] {low, ink, shade(ink, 1.08)}, to);
        disc(o, f, PX * r, -0.92, 0.42, 8, low, false, to);
        disc(o, f, PX * r, 0.86, 0.5, 8, shade(ink, 1.08), true, to);
        box(o, f, r, 0.0, 1.05, 0.0, 0.10, 0.24, 0.10, STEM, to);
        box(o, f, r, 0.30, 1.12, 0.0, 0.30, 0.07, 0.16, LEAF, to);
    }

    private static int shade(int rgb, double by) {
        int out = 0;
        for (int s = 16; s >= 0; s -= 8) {
            out |= (int) Math.max(0.0, Math.min(255.0, (rgb >> s & 255) * by)) << s;
        }
        return out;
    }

    /** A plain stand in place of the piece, for the previews (tools/preview/StandShots). */
    public static void stand(double far, double high, Paint to) {
        double[][] f = {{1.0, 0.0, 0.0}, {0.0, 1.0, 0.0}, {0.0, 0.0, 1.0}};
        box(new double[] {0.0, far + 0.12, high * 0.5}, f, 0.3, 0.2, high * 0.5, 0x7A5434, to);
    }

    private static double[] mid(double[] c) {
        double[] at = new double[3];
        for (int i = 0; i < 3; i++) {
            at[i] = 0.5 * (c[CosyScene.RIGHT_HAND + i] + c[CosyScene.LEFT_HAND + i]);
        }
        return at;
    }

    /** From their left hand to their right one, and how far that is. */
    private static double across(double[] c, double[] way) {
        for (int i = 0; i < 3; i++) {
            way[i] = c[CosyScene.RIGHT_HAND + i] - c[CosyScene.LEFT_HAND + i];
        }
        return CosyLimb.unit(way);
    }

    private static double[] place(double[] o, double[][] f, double x, double y, double z) {
        double[] out = new double[3];
        for (int i = 0; i < 3; i++) {
            out[i] = o[i] + (f[0][i] * x + f[1][i] * y + f[2][i] * z) * PX;
        }
        return out;
    }

    private static void box(double[] o, double[][] f, double k, double x, double y, double z, double a, double b, double d, int ink, Paint to) {
        box(place(o, f, x * k, y * k, z * k), f, a * PX * k, b * PX * k, d * PX * k, ink, to);
    }

    /** A slice held flat before the mouth. */
    private static void loaf(double[] c, int hand, double k, int bites, Paint to) {
        double[] face = facing(c, CosyScene.HEAD);
        double[][] f = frame(new double[] {0.25 * face[0], 0.25 * face[1], 1.0}, new double[] {-face[0], -face[1], 0.0});
        double s = PX * k * 0.86;
        double[] o = place(new double[] {c[hand], c[hand + 1], c[hand + 2]}, f, 0.4, 0.5, 0.8);
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (eaten(i, j, bites) || j == 4 && (i == 0 || i == 4)) {
                    continue;
                }
                boolean rim = i == 0 || i == 4 || j == 0 || j == 4 || j == 3 && (i == 0 || i == 4);
                double x = (i - 2) * s;
                double z = (j - 2) * s;
                double[] at = {o[0] + f[0][0] * x + f[2][0] * z, o[1] + f[0][1] * x + f[2][1] * z, o[2] + f[0][2] * x + f[2][2] * z};
                box(at, f, 0.5 * s, 0.42 * s, 0.5 * s, rim ? CRUST : CRUMB, to);
            }
        }
    }

    /** A little watering can by its handle, tipped {@code tip} degrees forward, what runs out of it falling. */
    private static void can(double[] c, double k, double tip, Paint to) {
        int hand = CosyScene.RIGHT_HAND;
        double[] face = facing(c, CosyScene.HEAD);
        double a = Math.toRadians(tip);
        double[][] f = frame(new double[] {face[0] * Math.sin(a), face[1] * Math.sin(a), Math.cos(a)}, face);
        double[] o = {c[hand], c[hand + 1], c[hand + 2]};
        box(o, f, k, 0.0, -0.4, 0.4, 0.35, 0.3, 2.0, BRASS, to);
        box(o, f, k, 0.0, -1.2, -1.5, 0.35, 0.9, 0.3, BRASS, to);
        box(o, f, k, 0.0, -1.2, 2.3, 0.35, 0.9, 0.3, BRASS, to);
        double[] body = place(o, f, 0.0, -3.4 * k, 0.6 * k);
        turned(body, f, PX * k, new double[][] {{-1.7, 1.7}, {1.5, 1.9}}, 8, new int[] {TIN}, to);
        disc(body, f, PX * k, 1.5, 1.9, 8, TIN_LOW, true, to);
        disc(body, f, PX * k, -1.7, 1.7, 8, TIN_LOW, false, to);
        for (int i = 0; i < 4; i++) {
            box(o, f, k, 0.0, -4.0 + 0.75 * i, 3.0 + 0.8 * i, 0.4, 0.5, 0.5, TIN, to);
        }
        box(o, f, k, 0.0, -1.1, 6.2, 0.9, 0.35, 0.55, BRASS, to);
        if (tip > 24.0) {
            double[] rose = place(o, f, 0.0, -1.1 * k, 6.9 * k);
            double[][] flat = {{1.0, 0.0, 0.0}, {0.0, 1.0, 0.0}, {0.0, 0.0, 1.0}};
            for (int i = 0; i < 6; i++) {
                double fall = ((c[CosyScene.BREATH] + 1.0) * 9.0 + i * 0.37 + tip * 0.09) % 1.0;
                double[] at = {rose[0] + (i % 3 - 1) * 0.035, rose[1] + 0.05 * fall, rose[2] - 0.30 * fall};
                box(at, flat, 0.009, 0.009, 0.026, DROP, to);
            }
        }
    }

    /** Small scissors, {@code open} (0 to 1), pointing away from them. */
    private static void scissors(double[] c, double k, double open, Paint to) {
        int hand = CosyScene.RIGHT_HAND;
        double[] arm = forearm(c, CosyScene.HEAD, hand);
        double[] o = {c[hand] + arm[0] * PX, c[hand + 1] + arm[1] * PX, c[hand + 2] + arm[2] * PX};
        for (int side = -1; side <= 1; side += 2) {
            double[][] f = frame(new double[] {0.0, 0.0, 1.0}, arm);
            double a = Math.toRadians(4.0 + 20.0 * open) * side;
            double[] z = new double[3];
            for (int i = 0; i < 3; i++) {
                z[i] = f[2][i] * Math.cos(a) + f[0][i] * Math.sin(a);
            }
            double[][] g = frame(f[1], z);
            box(o, g, k, 0.0, 0.12 * side, 2.4, 0.22, 0.12, 1.9, STEEL, to);
            box(o, g, k, 0.0, 0.12 * side, -0.5, 0.45, 0.2, 0.9, ROSE, to);
        }
    }

    /** A book open between both hands, a page of it going over now and then. */
    private static void book(double[] c, double k, double t, Paint to) {
        double[] x = {0.0, 0.0, 0.0};
        double[] body = new double[3];
        double[] on = new double[3];
        CosyScene.body(c, CosyScene.HEAD, -1.0, 6.0, 0.0, body);
        CosyScene.body(c, CosyScene.HEAD, 1.0, 6.0, 0.0, on);
        for (int i = 0; i < 3; i++) {
            x[i] = body[i] - on[i];
        }
        double[] o = new double[3];
        CosyScene.body(c, CosyScene.HEAD, 0.0, 5.6, -6.8, o);
        double[] face = facing(c, CosyScene.HEAD);
        // leaning away from them, so that they read it looking down
        double[] up = {-0.75 * face[0], -0.75 * face[1], 1.0};
        CosyLimb.unit(up);
        CosyLimb.unit(x);
        for (int side = -1; side <= 1; side += 2) {
            double a = Math.toRadians(14.0) * side;
            double[] n = new double[3];
            for (int i = 0; i < 3; i++) {
                n[i] = up[i] * Math.cos(a) - x[i] * Math.sin(a);
            }
            double[][] f = {null, n, null};
            double[] w = new double[3];
            for (int i = 0; i < 3; i++) {
                w[i] = x[i] * Math.cos(a) + up[i] * Math.sin(a);
            }
            f[0] = w;
            f[2] = CosyLimb.cross(w, n);
            box(o, f, k, 1.75 * side, -0.1, 0.0, 1.75, 0.16, 2.4, COVER, to);
            box(o, f, k, 1.6 * side, 0.2, 0.0, 1.55, 0.18, 2.15, PAGE, to);
            for (int row = 0; row < 4; row++) {
                box(o, f, k, 1.6 * side, 0.39, -1.3 + 0.85 * row, 1.1 - 0.25 * (row % 2), 0.02, 0.12, WRIT, to);
            }
        }
        double over = SoloScene.turned(t);
        if (over > 0.01 && over < 0.99) {
            double a = Math.PI * over;
            double[] way = new double[3];
            for (int i = 0; i < 3; i++) {
                way[i] = x[i] * Math.cos(a) + up[i] * Math.sin(a);
            }
            double[][] f = {way, null, CosyLimb.cross(x, up)};
            f[1] = CosyLimb.cross(f[2], way);
            box(o, f, k, 1.6, 0.3, 0.0, 1.5, 0.04, 2.1, PAGE, to);
        }
    }

    /** A letter on the desk with the quill over it; then in both hands, at the lips. */
    private static void letter(double[] c, double k, double t, double far, double high, Paint to) {
        double up = DuoScene.on(t, 176.0, Solo.WRITE.ticks() - 8.0, 10.0, 8.0);
        double[] o = {0.04, far - 0.08, high + 0.075};
        double[] held = mid(c);
        double[] face = facing(c, CosyScene.HEAD);
        double[] n = {-face[0] * up, -face[1] * up, 1.0 - 0.9 * up};
        for (int i = 0; i < 3; i++) {
            o[i] += (held[i] + (i == 2 ? 0.05 : 0.0) - o[i]) * up;
        }
        double[][] f = frame(n, face);
        box(o, f, k, 0.0, 0.0, 0.0, 1.9, 0.06, 1.5, PAGE, to);
        int lines = (int) Math.min(5.0, t / 34.0);
        for (int i = 0; i < lines; i++) {
            box(o, f, k, 0.0, 0.08, 0.9 - 0.45 * i, 1.4 - 0.3 * (i % 2), 0.02, 0.1, WRIT, to);
        }
        if (up < 0.5) {
            int hand = CosyScene.RIGHT_HAND;
            double[][] q = frame(new double[] {0.35, -0.25, 1.0}, new double[] {0.0, 1.0, 0.0});
            double[] at = {c[hand], c[hand + 1], c[hand + 2]};
            double s = k * (1.0 - 2.0 * up);
            box(at, q, s, 0.0, 0.6, 0.0, 0.12, 2.0, 0.12, CHINA, to);
            box(at, q, s, 0.25, 2.0, 0.0, 0.5, 1.1, 0.1, LINEN, to);
            box(at, q, s, 0.0, -1.5, 0.0, 0.1, 0.3, 0.1, WRIT, to);
        }
    }

    /** A clean cloth between both hands: folded once, twice, and held to the cheek. */
    private static void cloth(double[] c, double k, double t, Paint to) {
        double first = CosyScene.smooth((t - 34.0) / 16.0);
        double second = CosyScene.smooth((t - 66.0) / 14.0);
        double[] way = new double[3];
        double wide = across(c, way) / PX;
        double[] o = mid(c);
        double[][] f = frame(new double[] {0.0, 0.0, 1.0}, CosyLimb.cross(way, new double[] {0.0, 0.0, 1.0}));
        double half = Math.max(1.8, wide * 0.5);
        double drop = 4.6 * (1.0 - 0.52 * second);
        double thick = 0.12 + 0.22 * first + 0.35 * second;
        box(o, f, k, 0.0, 0.3 - drop, 0.0, half, drop, thick, LINEN, to);
        box(o, f, k, 0.0, 0.3 - 2.0 * drop + 0.9, 0.0, half + 0.03, 0.28, thick + 0.04, STRIPE, to);
        if (second < 0.6) {
            box(o, f, k, 0.0, 0.3 - 2.0 * drop + 1.9, 0.0, half + 0.03, 0.28, thick + 0.04, STRIPE, to);
        }
    }

    // ------------------------------------------------------------------------------------------------------ one by one

    /** The way the forearm of {@code hand} points (one long). */
    static double[] forearm(double[] c, int body, int hand) {
        boolean right = hand == CosyScene.RIGHT_HAND || hand == CosyScene.MY_RIGHT;
        double[][] a = new double[3][3];
        CosyBody.arm(c, body, right ? 0 : 1, 1.0, a);
        double px = (body == CosyScene.ME ? CosyScene.MINE : c[CosyScene.WIDE]) / 16.0;
        double[] e = CosyLimb.bend(a[0], a[1], a[2], px);
        double[] way = {e[3] - e[0], e[4] - e[1], e[5] - e[2]};
        CosyLimb.unit(way);
        return way;
    }

    /** Three ways at right angles: the first across, the second along {@code up}, the third as near {@code ahead} as that leaves. */
    private static double[][] frame(double[] up, double[] ahead) {
        double[] y = up.clone();
        CosyLimb.unit(y);
        double[] x = CosyLimb.cross(y, ahead);
        if (CosyLimb.unit(x) < 1.0E-6) {
            x = new double[] {1.0, 0.0, 0.0};
        }
        return new double[][] {x, y, CosyLimb.cross(x, y)};
    }

    /** The way {@code body} faces, flat. */
    private static double[] facing(double[] c, int body) {
        double a = Math.toRadians(c[body + CosyScene.ROLL]);
        return new double[] {-Math.sin(a), Math.cos(a), 0.0};
    }

    /** A cup at {@code hand}, upright but for {@code tip} degrees toward its holder. */
    static void cup(double[] c, int body, int hand, double k, double tip, Paint to) {
        if (k < 0.05) {
            return;
        }
        double[] arm = forearm(c, body, hand);
        double[] face = facing(c, body);
        double a = Math.toRadians(tip);
        double[][] f = frame(new double[] {-face[0] * Math.sin(a), -face[1] * Math.sin(a), Math.cos(a)}, face);
        double[] o = {c[hand] + arm[0] * 0.8 * PX, c[hand + 1] + arm[1] * 0.8 * PX, c[hand + 2] + arm[2] * 0.8 * PX + 0.5 * PX};
        double s = PX * k;
        turned(o, f, s, new double[][] {{-1.35, 0.75}, {-0.9, 1.15}, {0.2, 1.45}, {1.35, 1.55}}, 8, new int[] {CHINA, BLUE, CHINA}, to);
        disc(o, f, s, -1.35, 0.75, 8, CHINA, false, to);
        disc(o, f, s, 0.95, 1.4, 8, DRINK, true, to);
        turned(o, f, s, new double[][] {{1.35, 1.55}, {1.35, 1.25}, {0.6, 1.2}}, 8, new int[] {CHINA, CHINA}, to);
        // its handle, on the side of the hand
        double[] side = {o[0] - f[2][0] * 1.9 * s, o[1] - f[2][1] * 1.9 * s, o[2] - f[2][2] * 1.9 * s};
        box(side, f, 0.22 * s, 0.7 * s, 0.35 * s, BLUE, to);
    }

    /** A slice in {@code hand}, {@code bites} out of its far edge. */
    static void slice(double[] c, int body, int hand, double k, int bites, Paint to) {
        if (k < 0.05 || bites >= DuoGame.BITES) {
            return;
        }
        double[] arm = forearm(c, body, hand);
        // held out level, its far edge to whoever they are with
        int other = body == CosyScene.ME ? CosyScene.HEAD : CosyScene.ME;
        double[] way = {c[other] - c[body], c[other + 1] - c[body + 1], 0.0};
        CosyLimb.unit(way);
        double[][] f = frame(new double[] {-0.18 * way[0], -0.18 * way[1], 1.0}, way);
        double s = PX * k * 0.86;
        double[] o = {c[hand] + arm[0] * 0.5 * PX + f[2][0] * 1.7 * PX, c[hand + 1] + arm[1] * 0.5 * PX + f[2][1] * 1.7 * PX,
            c[hand + 2] + arm[2] * 0.5 * PX + f[2][2] * 1.7 * PX + 0.2 * PX};
        // five by five crumbs of it, the bitten ones left out: away from the hand first
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (eaten(i, j, bites) || j == 4 && (i == 0 || i == 4)) {
                    continue;
                }
                boolean rim = i == 0 || i == 4 || j == 0 || j == 4 || j == 3 && (i == 0 || i == 4);
                double x = (i - 2) * s;
                double z = (j - 2) * s;
                double[] at = {o[0] + f[0][0] * x + f[2][0] * z, o[1] + f[0][1] * x + f[2][1] * z, o[2] + f[0][2] * x + f[2][2] * z};
                box(at, f, 0.5 * s, 0.42 * s, 0.5 * s, rim ? CRUST : CRUMB, to);
            }
        }
    }

    /** Whether crumb ({@code i} across, {@code j} away from the hand) went with the first {@code bites}. */
    static boolean eaten(int i, int j, int bites) {
        return switch (bites) {
            case 0 -> false;
            case 1 -> j == 4 && i < 4 || j == 3 && i > 0 && i < 3;
            case 2 -> j == 4 || j == 3 && i > 0 || j == 2 && i > 1 && i < 4;
            default -> j >= 3 || j == 2 && i > 0 || j == 1 && i > 0 && i < 3;
        };
    }

    private static void flowers(DuoGame g, double age, double w, double k, double[] c, int near, int theirs, Paint to) {
        int ink = PETALS[Math.floorMod(g.seed, PETALS.length)];
        int next = PETALS[Math.floorMod(g.seed + 1, PETALS.length)];
        double[] up = new double[3];
        double[] at = new double[3];
        double grown = 1.0;
        if (g.move() == DuoMove.TUCK || g.move() == DuoMove.GIVE) {
            // out of the hand from the tick it changes hands, and another in it as the hand comes back
            grown = age < DuoGame.TAKEN ? 1.0 : CosyScene.smooth((age - g.end()) / DuoMove.OUT);
        }
        if (grown > 0.02) {
            double[] arm = forearm(c, CosyScene.ME, near);
            double[] away = facing(c, CosyScene.ME);
            up[0] = 0.25 * away[0] + 0.15 * arm[0];
            up[1] = 0.25 * away[1] + 0.15 * arm[1];
            up[2] = 1.0;
            at[0] = c[near] + arm[0] * 0.3 * PX;
            at[1] = c[near + 1] + arm[1] * 0.3 * PX;
            at[2] = c[near + 2] + arm[2] * 0.3 * PX;
            if (g.move() == DuoMove.TUCK && age < DuoGame.TAKEN + 1) {
                // it lies along their hair by the time it is let go of
                double[] hair = new double[3];
                double[] tip = new double[3];
                bloom(c, g.side, hair, tip);
                double q = CosyScene.smooth((age - 6.0) / 10.0);
                for (int i = 0; i < 3; i++) {
                    up[i] += (tip[i] - up[i]) * q;
                    at[i] += (hair[i] - at[i]) * q;
                }
            }
            flower(at, up, k * grown, g.move() == DuoMove.TUCK || g.move() == DuoMove.GIVE || !g.tucked() ? ink : next, to);
        }
        if (g.tucked()) {
            bloom(c, g.side, at, up);
            flower(at, up, 0.9, ink, to);
        }
        if (g.given()) {
            // in the partner's own hands, held to their chest
            at[0] = 0.5 * (c[CosyScene.RIGHT_HAND] + c[CosyScene.LEFT_HAND]);
            at[1] = 0.5 * (c[CosyScene.RIGHT_HAND + 1] + c[CosyScene.LEFT_HAND + 1]);
            at[2] = 0.5 * (c[CosyScene.RIGHT_HAND + 2] + c[CosyScene.LEFT_HAND + 2]);
            double[] face = facing(c, CosyScene.HEAD);
            flower(at, new double[] {0.35 * face[0], 0.35 * face[1], 1.0}, g.gone() < 0 ? 1.0 : k, g.tucked() ? next : ink, to);
        }
    }

    /** Where a flower sits in the partner's hair, over the ear on the open side, and the way it looks. */
    static void bloom(double[] c, int side, double[] at, double[] up) {
        CosyScene.head(c, CosyScene.HEAD, 4.0 * side, -6.0, -1.8, at);
        CosyScene.head(c, CosyScene.HEAD, 5.0 * side, -6.5, -2.4, up);
        for (int i = 0; i < 3; i++) {
            up[i] -= at[i];
        }
        CosyLimb.unit(up);
    }

    /** A flower whose stem is held at {@code o}, its head along {@code up}. */
    static void flower(double[] o, double[] up, double k, int ink, Paint to) {
        if (k < 0.05) {
            return;
        }
        double[] y = up.clone();
        CosyLimb.unit(y);
        double[][] f = frame(y, Math.abs(y[1]) < 0.9 ? new double[] {0.0, 1.0, 0.0} : new double[] {1.0, 0.0, 0.0});
        double s = PX * k;
        box(along(o, y, 0.2 * s), f, 0.22 * s, 2.2 * s, 0.22 * s, STEM, to);
        double[] leaf = along(o, y, 0.6 * s);
        leaf[0] += f[0][0] * 0.7 * s;
        leaf[1] += f[0][1] * 0.7 * s;
        leaf[2] += f[0][2] * 0.7 * s;
        box(leaf, f, 0.6 * s, 0.18 * s, 0.3 * s, LEAF, to);
        double[] head = along(o, y, 2.6 * s);
        box(head, f, 0.55 * s, 0.42 * s, 0.55 * s, HEART, to);
        for (int i = 0; i < 5; i++) {
            double a = i * Math.PI * 0.4;
            double x = Math.cos(a);
            double z = Math.sin(a);
            double[] out = new double[3];
            for (int j = 0; j < 3; j++) {
                out[j] = f[0][j] * x + f[2][j] * z;
            }
            double[][] petal = {CosyLimb.cross(y, out), y, out};
            double[] at = {head[0] + out[0] * 1.15 * s, head[1] + out[1] * 1.15 * s, head[2] + out[2] * 1.15 * s};
            box(at, petal, 0.62 * s, 0.24 * s, 0.68 * s, ink, to);
        }
    }

    /** The glass at the partner's eye, on the side of {@code hand}, their hands on it; lowered with that hand when it has something better to do. */
    static void spyglass(double[] c, int hand, double k, Paint to) {
        if (k < 0.05) {
            return;
        }
        double[] eye = new double[3];
        double[] on = new double[3];
        double x = hand == CosyScene.RIGHT_HAND ? -1.7 : 1.7;
        CosyScene.head(c, CosyScene.HEAD, x, -3.4, -4.1, eye);
        CosyScene.head(c, CosyScene.HEAD, x, -3.4, -5.1, on);
        double[] way = {on[0] - eye[0], on[1] - eye[1], on[2] - eye[2]};
        CosyLimb.unit(way);
        double[] grip = {c[hand], c[hand + 1], c[hand + 2]};
        double low = CosyScene.smooth((far(grip, eye) - 5.5 * PX) / (2.5 * PX));
        if (low > 0.0) {
            // upright in the hand, tipped away from them, held a little over its eyepiece
            double[] o = new double[3];
            double[] ahead = new double[3];
            CosyScene.body(c, CosyScene.HEAD, 0.0, 0.0, 0.0, o);
            CosyScene.body(c, CosyScene.HEAD, -x * 0.25, -0.9, -0.5, ahead);
            double[] up = {ahead[0] - o[0], ahead[1] - o[1], ahead[2] - o[2]};
            CosyLimb.unit(up);
            for (int i = 0; i < 3; i++) {
                way[i] += (up[i] - way[i]) * low;
            }
            CosyLimb.unit(way);
            for (int i = 0; i < 3; i++) {
                eye[i] += (grip[i] - way[i] * 3.0 * PX - eye[i]) * low;
            }
        }
        double[][] f = frame(way, new double[] {0.0, 0.0, 1.0});
        double s = PX * (0.4 + 0.6 * k);
        turned(eye, f, s, new double[][] {{0.0, 0.7}, {0.5, 0.95}, {0.9, 0.7}, {3.4, 0.7}, {3.4, 0.95}, {3.9, 0.95}, {3.9, 0.9}, {6.8, 0.9}, {6.8, 1.2}, {7.4, 1.2}, {7.4, 1.1},
            {10.6, 1.1}, {10.6, 1.45}, {11.4, 1.45}}, 8, new int[] {BRASS, BRASS, BRASS, BRASS, BRASS, BRASS, LEATHER, BRASS, BRASS, BRASS, LEATHER, BRASS, BRASS}, to);
        disc(eye, f, s, 11.3, 1.45, 8, GLASS, true, to);
    }

    static double far(double[] a, double[] b) {
        return Math.hypot(Math.hypot(a[0] - b[0], a[1] - b[1]), a[2] - b[2]);
    }

    // ------------------------------------------------------------------------------------------------------ the towel

    private static final int LONG = 18;
    private static final int WIDE = 6;

    /**
     * The towel: about the partner's neck, its ends in the player's hands; {@code theirs} of the way over the partner's head, {@code mine} over the player's,
     * {@code round} all about their shoulders.
     */
    static void towel(double[] c, double k, double theirs, double mine, double round, Paint to) {
        if (k < 0.05) {
            return;
        }
        double[][][] at = new double[LONG + 1][WIDE + 1][3];
        double[] neck = new double[3];
        double[] over = new double[3];
        double[] own = new double[3];
        double[] shawl = new double[3];
        for (int i = 0; i <= LONG; i++) {
            double t = 2.0 * i / LONG - 1.0;
            for (int j = 0; j <= WIDE; j++) {
                double q = 2.0 * j / WIDE - 1.0;
                about(c, t, q, neck);
                hood(c, CosyScene.HEAD, t, q, over);
                hood(c, CosyScene.ME, t, q, own);
                shawl(c, t, q, shawl);
                for (int n = 0; n < 3; n++) {
                    at[i][j][n] = neck[n] + (over[n] - neck[n]) * theirs + (own[n] - neck[n]) * mine + (shawl[n] - neck[n]) * round;
                }
            }
        }
        for (int i = 0; i < LONG; i++) {
            // two stripes near either end
            int ink = i == 1 || i == LONG - 2 || i == 3 || i == LONG - 4 ? STRIPE : LINEN;
            for (int j = 0; j < WIDE; j++) {
                sheet(at[i][j], at[i + 1][j], at[i + 1][j + 1], at[i][j + 1], ink, to);
            }
        }
    }

    /** A place of it about their neck: {@code t} from one end (-1) to the other (1), {@code q} across it. */
    private static void about(double[] c, double t, double q, double[] out) {
        double s = Math.signum(t);
        double u = Math.abs(t);
        double wide = 2.3;
        if (u < 0.34) {
            // behind the neck, turned up like a collar
            double a = u / 0.34;
            CosyScene.body(c, CosyScene.HEAD, s * 4.2 * a, 0.6 + q * 1.4 - 0.9 * a, 3.0 - 0.6 * a + 0.25 * q, out);
        } else if (u < 0.56) {
            // over the shoulder
            double a = (u - 0.34) / 0.22;
            double z = 2.4 - 5.4 * a;
            double up = -0.75 + 0.9 * a * a;
            CosyScene.body(c, CosyScene.HEAD, s * (4.2 - 0.6 * a + q * wide * 0.55), up + 0.12 * q * q, z, out);
        } else {
            // down their front
            double a = (u - 0.56) / 0.44;
            CosyScene.body(c, CosyScene.HEAD, s * (3.6 - 0.4 * a + q * wide * 0.55), 0.15 + 9.2 * a, -3.0 - 0.5 * Math.sin(Math.PI * Math.min(1.0, a * 1.2)) - 0.9 * a, out);
        }
    }

    /** A place of it round their shoulders and their arms, held shut before them. */
    private static void shawl(double[] c, double t, double q, double[] out) {
        double a = t * Math.PI * 0.80;
        double low = 0.5 + 0.5 * q;
        double front = CosyScene.smooth((Math.abs(t) - 0.62) / 0.38);
        double wide = (4.6 + 3.6 * CosyScene.smooth(low * 5.0) + 0.6 * low) * (1.0 - 0.22 * front);
        CosyScene.body(c, CosyScene.HEAD, Math.sin(a) * wide, -1.0 + 10.4 * low + 0.6 * Math.cos(a), Math.cos(a) * (2.8 + 1.4 * low) - 1.6 * front + 0.2 * Math.sin(t * 14.0) * low, out);
    }

    /** A place of it over the head of {@code body}: down to the chin on either side, from the brow to the nape. */
    private static void hood(double[] c, int body, double t, double q, double[] out) {
        double s = Math.signum(t);
        double u = Math.abs(t);
        double z = 0.2 + q * 4.75;
        double soft = 0.5 * q * q;
        if (u < 0.42) {
            double a = u / 0.42;
            CosyScene.head(c, body, s * 4.75 * a, -8.95 + 0.35 * a * a + soft * 0.4, z, out);
        } else {
            double a = (u - 0.42) / 0.58;
            CosyScene.head(c, body, s * (4.75 + 0.55 * Math.sin(Math.PI * a)), -8.6 + 8.8 * a, z * (1.0 - 0.10 * a) + 0.7 * a, out);
        }
    }

    // ------------------------------------------------------------------------------------------------------ shapes

    private static double[] along(double[] o, double[] way, double by) {
        return new double[] {o[0] + way[0] * by, o[1] + way[1] * by, o[2] + way[2] * by};
    }

    /** A box about {@code o}, {@code a}, {@code b}, {@code d} to either side along the three ways of {@code f}. */
    static void box(double[] o, double[][] f, double a, double b, double d, int rgb, Paint to) {
        double[] half = {a, b, d};
        for (int axis = 0; axis < 3; axis++) {
            int p = (axis + 1) % 3;
            int q = (axis + 2) % 3;
            for (int side = -1; side <= 1; side += 2) {
                double[] at = new double[12];
                for (int i = 0; i < 4; i++) {
                    double x = (i == 1 || i == 2 ? 1.0 : -1.0) * side;
                    double y = i >= 2 ? 1.0 : -1.0;
                    for (int n = 0; n < 3; n++) {
                        at[i * 3 + n] = o[n] + f[axis][n] * half[axis] * side + f[p][n] * half[p] * x + f[q][n] * half[q] * y;
                    }
                }
                to.face(rgb, at, f[axis][0] * side, f[axis][1] * side, f[axis][2] * side);
            }
        }
    }

    /** A turned shape about {@code f}'s second way from {@code o}: rings of {height, radius}, a colour to each band between two of them. */
    static void turned(double[] o, double[][] f, double s, double[][] rings, int sides, int[] inks, Paint to) {
        for (int r = 0; r + 1 < rings.length; r++) {
            for (int i = 0; i < sides; i++) {
                double[] a = ring(o, f, s, rings[r], i, sides);
                double[] b = ring(o, f, s, rings[r], i + 1, sides);
                double[] d = ring(o, f, s, rings[r + 1], i + 1, sides);
                double[] e = ring(o, f, s, rings[r + 1], i, sides);
                sheet(e, d, b, a, inks[r], to);
            }
        }
    }

    private static double[] ring(double[] o, double[][] f, double s, double[] ring, int i, int sides) {
        double a = (i + 0.5) * Math.PI * 2.0 / sides;
        double x = Math.cos(a) * ring[1] * s;
        double z = Math.sin(a) * ring[1] * s;
        double[] out = new double[3];
        for (int n = 0; n < 3; n++) {
            out[n] = o[n] + f[0][n] * x + f[1][n] * ring[0] * s + f[2][n] * z;
        }
        return out;
    }

    /** The flat of it at {@code high}. */
    static void disc(double[] o, double[][] f, double s, double high, double wide, int sides, int ink, boolean up, Paint to) {
        double[] ring = {high, wide};
        double way = up ? 1.0 : -1.0;
        for (int i = 0; i < sides / 2 - 1; i++) {
            double[] a = ring(o, f, s, ring, 0, sides);
            double[][] p = {a, ring(o, f, s, ring, i + 1, sides), ring(o, f, s, ring, i + 2, sides), a};
            double[][] q = {a, ring(o, f, s, ring, sides / 2 + i, sides), ring(o, f, s, ring, sides / 2 + i + 1, sides), a};
            for (double[][] t : new double[][][] {p, q}) {
                double[] at = new double[12];
                for (int n = 0; n < 4; n++) {
                    System.arraycopy(t[up ? 3 - n : n], 0, at, n * 3, 3);
                }
                to.face(ink, at, f[1][0] * way, f[1][1] * way, f[1][2] * way);
            }
        }
    }

    /** A face of four corners, looking the way they go round. */
    static void sheet(double[] a, double[] b, double[] d, double[] e, int ink, Paint to) {
        double[] p = {d[0] - a[0], d[1] - a[1], d[2] - a[2]};
        double[] q = {e[0] - b[0], e[1] - b[1], e[2] - b[2]};
        double[] n = CosyLimb.cross(p, q);
        CosyLimb.unit(n);
        to.face(ink, new double[] {a[0], a[1], a[2], b[0], b[1], b[2], d[0], d[1], d[2], e[0], e[1], e[2]}, n[0], n[1], n[2]);
    }
}
