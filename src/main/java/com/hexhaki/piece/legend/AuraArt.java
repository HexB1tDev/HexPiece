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
package com.hexhaki.piece.legend;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * What each aura looks like (legend/Aura): a figure of light that stands behind the head and shoulders of whoever wears it, square to
 * their back, whole to whoever looks at them from before and faint from behind. Nothing of it goes round the body, nor lies on the ground.
 * Everything is told by the time alone, so every screen shows the same without anything being sent. Drawn with legend/Brush, as the
 * fruits' effects are meshes of dragon/FireMesh; client/legend/AuraFx puts it in the world.
 */
public final class AuraArt {
    /** A wearer this tall (blocks) is drawn at the shapes' own size. */
    static final double TALL = 1.8;
    /** How far behind the middle of the body an aura stands, and how high its middle is. */
    private static final double OUT = 0.46;
    private static final double HIGH = 1.62;

    private static double fine = 1.0;

    private AuraArt() {
    }

    /**
     * {@code aura} behind a body {@code height} tall whose back is toward {@code yaw} (radians: the way they face, x = -sin, z = cos), at
     * {@code t} seconds, {@code detail} of its shapes (1 near, less far off) at {@code alpha}, {@code shown} of it there (0 to 1, legend/Sway):
     * it comes from its middle outward, light gathering along its edge.
     */
    public static void draw(FireMesh.Sink sink, Aura aura, double x, double y, double z, double height, double yaw, double t, int seed, double detail,
                            double alpha, double shown) {
        if (alpha < 0.02 || shown <= 0.0) {
            return;
        }
        Brush b = new Brush(sink, x, y, z, height / TALL, t, seed, detail, alpha);
        double veil = b.veil(yaw, OUT, HIGH);
        b.manifest(shown);
        switch (aura) {
            case EMBER -> ember(b, yaw, veil);
            case GALE -> gale(b, yaw, veil);
            case BLOSSOM -> blossom(b, yaw, veil);
            case GILDED -> gilded(b, yaw, veil);
            case TIDE -> tide(b, yaw, veil);
            case TYRANT -> tyrant(b, yaw, veil);
            case WISPS -> wisps(b, yaw, veil);
            case MOON -> moon(b, yaw, veil);
            case FROST -> frost(b, yaw, veil);
            case CONSTELLATION -> constellation(b, yaw, veil);
            case ABYSS -> abyss(b, yaw, veil);
            case ECLIPSE -> eclipse(b, yaw, veil);
            case SOVEREIGN -> sovereign(b, yaw, veil);
        }
        if (shown < 1.0) {
            b.manifest(1.0);
            gathering(b, aura, yaw, shown);
        }
    }

    /** The light a figure comes out of: a thin bright ring that opens, sparks drawn in along it. */
    private static void gathering(Brush b, Aura aura, double yaw, double shown) {
        double at = shown * (Brush.REACH + Brush.SOFT) - Brush.SOFT * 0.6;
        double a = Math.sin(Math.PI * shown);
        if (at <= 0.02) {
            return;
        }
        double tall = aura == Aura.TYRANT ? 1.92 : aura == Aura.ABYSS ? 1.72 : HIGH;
        b.back(yaw, OUT, tall, 4);
        b.ring(0.0, 0.0, Math.max(0.0, at - 0.09), at, aura.colour, 0.0, 0.8 * a);
        b.ring(0.0, 0.0, at, at + 0.02, 0xFFFFFF, 0.9 * a, 0.0);
        for (int k = 0; k < b.count(18); k++) {
            double u = b.life(950 + k, 0.8);
            double p = 2 * Math.PI * b.own(1) + 0.9 * u;
            double r = at + 0.4 * (1.0 - u) * (0.4 + b.own(2));
            b.twinkle(Math.cos(p) * r, Math.sin(p) * r, 0.05 + 0.05 * b.own(3), p, aura.colour, a * Brush.fade(u, 0.3, 0.2));
        }
    }

    /**
     * What burns round a great foe at a depth of the Dread (legend/Dread): a flame of its colour over a black one about a body
     * {@code height} tall and {@code wide} across, the higher the deeper, and sparks.
     */
    public static void dread(FireMesh.Sink sink, double x, double y, double z, double height, double wide, int depth, double t, int seed, double detail) {
        fine = Math.max(0.2, Math.min(1.0, detail));
        int glow = Dread.colour(depth);
        double lick = Math.min(height, wide * 2.2);
        double high = Math.min(height * 1.5, lick * (1.0 + 0.12 * depth));
        mantle(sink, x, y, z, wide * 0.72, high, t, seed, FireMesh.mix(0x08020E, glow, 0.3), glow, 0.34 + 0.05 * depth);
        mantle(sink, x, y, z, wide * 0.6, high * 0.62, t * 1.2 + 5.0, seed + 40, 0x08020E, FireMesh.mix(0x08020E, glow, 0.55), 0.5 + 0.05 * depth);
        for (int k = 0; k < count(10 + 4 * depth); k++) {
            double life = 1.4 + FireMesh.rand(seed, k + 100);
            double at = t / life + FireMesh.rand(seed, k + 120);
            double u = at - Math.floor(at);
            int g = seed + (int) Math.floor(at) * 31;
            double a = 2 * Math.PI * FireMesh.rand(g, k + 140) + u * 0.8;
            double r = wide * (0.5 + 0.35 * FireMesh.rand(g, k + 160));
            FireMesh.streak(sink, x + Math.cos(a) * r, y + height * (0.05 + 1.15 * u), z + Math.sin(a) * r, 0.1 * Math.cos(a), 1.0, 0.1 * Math.sin(a), lick * 0.09, lick * 0.012,
                glow, 0.9 * rise(u));
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- each aura

    /** A hoop of fire, its flames climbing from it, coals glowing along it. */
    private static void ember(Brush b, double yaw, double veil) {
        b.back(yaw, OUT, HIGH, 0);
        b.light(0.0, 0.0, 0.95, 0xFF5A12, 0.34 * veil);
        hoop(b, 0, 40, 0.54, 0.34, 0.075, 0.9, 1.0, 0xFF8A1E, 0xE0380C);
        b.back(yaw, OUT, HIGH, 1);
        hoop(b, 200, 26, 0.53, 0.2, 0.05, 1.15, 1.0, 0xFFF0B0, 0xFFA52A);
        b.ring(0.0, 0.0, 0.49, 0.535, 0xFFC45A, 0.0, 0.95);
        b.ring(0.0, 0.0, 0.535, 0.56, 0xFFF3C4, 0.95, 0.0);
        rising(b, 14, 1.5, 0.56, 1.0, 0.022, 0xFFE08A, 0xFF7A1E, 0xC62A0A);
    }

    /** Tongues of flame along a hoop {@code r} out, leaning out of it and up, as fire does. */
    private static void hoop(Brush b, int first, int n, double r, double tall, double wide, double fast, double a, int low, int high) {
        int m = b.count(n);
        for (int k = 0; k < m; k++) {
            double p = 2 * Math.PI * (k + 0.5 * b.rand(first + k)) / m;
            double c = Math.cos(p);
            double n1 = Math.sin(p);
            double beat = 0.55 + 0.45 * Math.sin(b.t * fast * (5.0 + 3.0 * b.rand(first + k + 60)) + k * 2.4);
            double l = tall * (0.45 + 0.75 * beat * (0.6 + 0.4 * b.rand(first + k + 90))) * (0.75 + 0.35 * n1);
            double du = c * 0.75;
            double dv = n1 * 0.55 + 0.75;
            double w = Math.hypot(du, dv);
            b.tongue(c * r, n1 * r, du / w * l, dv / w * l, wide * (b.fine < 0.5 ? 1.7 : 1.0), low, high, a, b.t * 7.0 * fast + k * 1.9);
        }
    }

    /** Sparks that leave a hoop {@code r} out and climb {@code rise}. */
    private static void rising(Brush b, int n, double seconds, double r, double rise, double size, int... rgb) {
        for (int k = 0; k < b.count(n); k++) {
            double u = b.life(700 + k, seconds * (0.7 + 0.6 * b.rand(k + 720)));
            double p = 2 * Math.PI * b.own(1);
            double at = Math.cos(p) * r + 0.1 * Math.sin(b.t * 2.6 + k * 2.0) * u;
            double v = Math.sin(p) * r + rise * (0.4 + 0.6 * b.own(2)) * u;
            int c = Brush.ramp(u, rgb);
            double a = Brush.fade(u, 0.1, 0.5);
            b.light(at, v, size * 2.2, c, 0.5 * a);
            b.light(at, v, size * 0.8, FireMesh.mix(c, 0xFFFFFF, 0.6), a);
        }
    }

    /** The eye of a storm wind: mist wound about a calm middle, long blades of air that chase each other, curls thrown off its rim, leaves. */
    private static void gale(Brush b, double yaw, double veil) {
        b.back(yaw, OUT, HIGH, 0);
        b.light(0.0, 0.0, 1.05, 0x7FD6BE, 0.3 * veil);
        for (int arm = 0; arm < 3; arm++) { // the mist, wound inward
            int m = b.count(13);
            for (int i = 0; i < m; i++) {
                double u = (i + 0.5) / m;
                double p = b.t * 0.7 + arm * 2 * Math.PI / 3 + 3.4 * u;
                double q = 0.74 - 0.5 * u;
                b.haze(Math.cos(p) * q, Math.sin(p) * q, 0.17 - 0.07 * u, arm == 1 ? 0xBFF2E2 : 0x8FDCC8, (0.34 - 0.12 * u) * (0.45 + 0.55 * veil));
            }
        }
        for (int ring = 0; ring < 4; ring++) {
            b.back(yaw, OUT, HIGH, 1 + ring);
            double r = 0.3 + 0.145 * ring;
            int arms = ring == 0 ? 2 : 3;
            for (int k = 0; k < arms; k++) {
                double start = b.t * (2.6 - 0.5 * ring) + k * 2 * Math.PI / arms + ring * 1.1;
                double breath = 0.95 + 0.05 * Math.sin(b.t * 1.3 + k * 2.0 + ring);
                b.crescent(0.0, 0.0, r * breath, start, 1.7, 0.1 - 0.012 * ring, 0x5FC4AA, 0xF4FFFB, 0.0, 0.95);
                b.crescent(0.0, 0.0, r * breath + 0.012, start + 0.25, 1.4, 0.02, 0xFFFFFF, 0xFFFFFF, 0.2, 0.95);
                b.crescent(0.0, 0.0, r * breath - 0.055, start - 0.35, 1.1, 0.012, 0xFFFFFF, 0xDFFFF6, 0.0, 0.7);
            }
        }
        b.back(yaw, OUT, HIGH, 5);
        for (int k = 0; k < 5; k++) { // the curls off its rim, as a brush paints wind
            double p = b.t * 0.55 + k * 2 * Math.PI / 5;
            double cu = Math.cos(p) * 0.8;
            double cv = Math.sin(p) * 0.8;
            int m = b.fine > 0.5 ? 12 : 6;
            double lu = 0.0;
            double lv = 0.0;
            for (int i = 0; i <= m; i++) {
                double u = (double) i / m;
                double q = p + 1.2 + 5.0 * u;
                double w = 0.13 * (1.0 - 0.8 * u);
                double nu = cu + Math.cos(q) * w;
                double nv = cv + Math.sin(q) * w;
                if (i > 0) {
                    int c = b.argb(0.9 * (1.0 - 0.5 * u), 0xF4FFFB);
                    b.bar(lu, lv, nu, nv, 0.014 * Math.sin(Math.PI * Math.min(1.0, 0.15 + (u - 1.0 / m) * 0.8)), 0.014 * Math.sin(Math.PI * Math.min(1.0, 0.15 + u * 0.8)), c, b.argb(0.5, 0x8FE3CC));
                }
                lu = nu;
                lv = nv;
            }
        }
        for (int k = 0; k < b.count(22); k++) { // what the wind is seen by
            double p = b.t * (2.4 - 1.2 * b.rand(k)) + k * 1.7;
            double r = 0.28 + 0.6 * b.rand(k + 20);
            double l = 0.16 + 0.12 * b.rand(k + 40);
            int c = b.argb(0.65, 0xFFFFFF);
            b.bar(Math.cos(p - l) * r, Math.sin(p - l) * r, Math.cos(p) * r, Math.sin(p) * r, 0.0, 0.006, c, c);
        }
        for (int k = 0; k < b.count(13); k++) {
            double p = b.t * (1.7 - 0.6 * b.rand(k + 60)) + k * 0.8;
            double r = 0.45 + 0.42 * b.rand(k + 80) + 0.03 * Math.sin(b.t * 2.0 + k);
            leaf(b, Math.cos(p) * r, Math.sin(p) * r, 0.045 + 0.025 * b.rand(k + 100), p + Math.PI / 2 + 0.5 * Math.sin(b.t * 3.0 + k), k % 3 == 0 ? 0x8FE07A : k % 3 == 1 ? 0xD9F2A0 : 0x5FC98A);
        }
    }

    private static void leaf(Brush b, double u, double v, double r, double turn, int rgb) {
        double c = Math.cos(turn);
        double n = Math.sin(turn);
        int light = b.argb(0.95, FireMesh.mix(rgb, 0xFFFFFF, 0.35));
        int dark = b.argb(0.95, FireMesh.mix(rgb, 0x103018, 0.3));
        b.flat(u - c * r, v - n * r, light, u - n * r * 0.42, v + c * r * 0.42, light, u + c * r, v + n * r, light, u, v, light);
        b.flat(u - c * r, v - n * r, dark, u + n * r * 0.42, v - c * r * 0.42, dark, u + c * r, v + n * r, dark, u, v, dark);
    }

    /** A wreath in bloom, a petal or two let go from it. */
    private static void blossom(Brush b, double yaw, double veil) {
        b.back(yaw, OUT, HIGH, 0);
        b.light(0.0, 0.0, 0.92, 0xFF8FBE, 0.26 * veil);
        int branch = b.argb(0.95, 0x6B4436);
        int bark = b.argb(0.95, 0x8F6048);
        int m = Math.max(16, (int) Math.round(30 * b.fine));
        for (int i = 0; i < m; i++) { // the branch, two that cross
            double p = 2 * Math.PI * i / m;
            double q = 2 * Math.PI * (i + 1) / m;
            for (int k = 0; k < 2; k++) {
                double r0 = 0.55 + 0.022 * Math.sin(p * 5.0 + k * Math.PI);
                double r1 = 0.55 + 0.022 * Math.sin(q * 5.0 + k * Math.PI);
                b.bar(Math.cos(p) * r0, Math.sin(p) * r0, Math.cos(q) * r1, Math.sin(q) * r1, 0.011, 0.011, branch, bark);
            }
        }
        for (int k = 0; k < 22; k++) {
            double p = 2 * Math.PI * k / 22 + 0.18 * b.rand(k);
            double r = 0.55 + 0.09 * (b.rand(k + 30) - 0.5);
            double big = (k % 3 == 0 ? 0.105 : k % 3 == 1 ? 0.075 : 0.055) * (0.94 + 0.06 * Math.sin(b.t * 1.4 + k));
            if (k % 2 == 0) {
                leaf(b, Math.cos(p + 0.1) * (r + 0.05), Math.sin(p + 0.1) * (r + 0.05), 0.055, p + 0.4, 0x8CC46A);
            }
            b.back(yaw, OUT, HIGH, 1 + k % 3);
            flower(b, Math.cos(p) * r, Math.sin(p) * r, big, p * 3.0 + 0.12 * Math.sin(b.t * 0.8 + k), k % 4 == 1 ? 0xFFE3EE : k % 4 == 3 ? 0xFF7FB2 : 0xFFA9CC);
        }
        b.back(yaw, OUT, HIGH, 4);
        for (int k = 0; k < (b.fine < 0.4 ? 0 : 6); k++) { // strands that hang from its sides, swaying, smaller blooms toward their ends
            double p = Math.PI + (k < 3 ? -0.15 + 0.32 * k : Math.PI + 0.15 - 0.32 * (k - 3));
            double u = Math.cos(p) * 0.57;
            double v = Math.sin(p) * 0.57;
            int blooms = 4 - k % 3 / 2;
            double lu = u;
            double lv = v;
            for (int i = 1; i <= blooms; i++) {
                double nu = u + 0.03 * i * i / blooms * Math.sin(b.t * 1.2 + k * 1.3 + i * 0.5);
                double nv = v - 0.085 * i;
                b.bar(lu, lv, nu, nv, 0.006, 0.005, branch, bark);
                flower(b, nu, nv, 0.05 - 0.006 * i, k + i * 1.1 + 0.2 * Math.sin(b.t + i), (k + i) % 2 == 0 ? 0xFFD0E2 : 0xFF9AC4);
                lu = nu;
                lv = nv;
            }
        }
        for (int k = 0; k < b.count(16); k++) { // light among the blooms
            double p = 2 * Math.PI * b.rand(k + 200) + 0.1 * b.t;
            double r = 0.55 + 0.2 * (b.rand(k + 220) - 0.5);
            b.twinkle(Math.cos(p) * r, Math.sin(p) * r, 0.05, 0.4, 0xFFF0C8, Math.max(0.0, Math.sin(b.t * 1.7 + k * 2.1)));
        }
        for (int k = 0; k < b.count(15); k++) {
            double u = b.life(400 + k, 4.2);
            double p = Math.PI * (0.05 + 0.9 * b.own(1));
            double r = 0.56;
            double at = Math.cos(p) * r + 0.16 * Math.sin(b.t * 1.3 + k * 1.7);
            leaf(b, at, Math.sin(p) * r - 0.95 * u, 0.042, b.t * 1.6 + k, k % 2 == 0 ? 0xFFB3D2 : 0xFFD6E6);
        }
    }

    private static void flower(Brush b, double u, double v, double r, double turn, int rgb) {
        int rim = b.argb(1.0, FireMesh.mix(rgb, 0xFFFFFF, 0.35));
        int in = b.argb(1.0, FireMesh.mix(rgb, 0xE0306A, 0.35));
        int side = b.argb(1.0, rgb);
        if (b.fine < 0.5) { // far off: a round of its colours
            b.disc(u, v, r * 0.85, 1.0, FireMesh.mix(rgb, 0xFFD070, 0.4), rgb, 1.0, 1.0);
            return;
        }
        for (int k = 0; k < 5; k++) {
            double p = turn + k * 2 * Math.PI / 5;
            double q = 0.52;
            b.flat(u, v, in, u + Math.cos(p - q) * r * 0.82, v + Math.sin(p - q) * r * 0.82, side, u + Math.cos(p) * r, v + Math.sin(p) * r, rim, u + Math.cos(p + q) * r * 0.82,
                v + Math.sin(p + q) * r * 0.82, side);
        }
        b.disc(u, v, r * 0.2, 1.0, 0xFFF0A8, 0xFFC23A, 1.0, 1.0);
    }

    /** One great coin, struck with an anchor, a light sweeping over it, its shine about it. */
    private static void gilded(Brush b, double yaw, double veil) {
        b.back(yaw, OUT, HIGH, 0);
        b.light(0.0, 0.0, 1.0, 0xFFC93A, 0.34 * veil);
        rays(b, 16, 0.52, 0.34, 0.05, b.t * 0.12, 0xFFE08A, 0.55);
        b.back(yaw, OUT, HIGH, 1);
        b.disc(0.0, 0.0, 0.545, 1.0, 0xFFD85A, 0xC98712, 0.98 * veil, 0.98);
        b.ring(0.0, 0.0, 0.5, 0.55, 0xFFF1B0, 1.0, 1.0);
        b.ring(0.0, 0.0, 0.485, 0.5, 0x9A6208, 0.9, 0.9);
        for (int k = 0; k < 32; k++) { // its milled edge
            double p = 2 * Math.PI * k / 32;
            b.bar(Math.cos(p) * 0.512, Math.sin(p) * 0.512, Math.cos(p) * 0.54, Math.sin(p) * 0.54, 0.012, 0.014, b.argb(1.0, 0xB87812), b.argb(1.0, 0xD99C24));
        }
        b.ring(0.0, 0.0, 0.415, 0.423, 0x9A6208, 0.9, 0.9);
        for (int k = 0; k < 28; k++) { // a rope laid round the field
            double p = 2 * Math.PI * k / 28;
            double q = p + 0.2;
            b.bar(Math.cos(p) * 0.43, Math.sin(p) * 0.43, Math.cos(q) * 0.472, Math.sin(q) * 0.472, 0.016, 0.016, b.argb(0.98 * veil, 0xFFEFA8), b.argb(0.98 * veil, 0xB87812));
        }
        for (int side = -1; side <= 1; side += 2) { // two branches of laurel
            for (int k = 0; k < 7; k++) {
                double p = -Math.PI / 2 + side * (0.75 + 0.27 * k);
                double q = p + side * (Math.PI / 2 - 0.5);
                double c = Math.cos(p) * 0.36;
                double n = Math.sin(p) * 0.36;
                double l = 0.045;
                for (int w = -1; w <= 1; w += 2) {
                    double at = q + w * 0.55;
                    b.bar(c, n, c + Math.cos(at) * l * 1.7, n + Math.sin(at) * l * 1.7, 0.016, 0.003, b.argb(0.95 * veil, 0xFFEFA8), b.argb(0.95 * veil, 0xA86C0C));
                }
            }
        }
        b.back(yaw, OUT, HIGH, 2);
        int dark = b.argb(0.95 * veil, 0xA86C0C);
        int lit = b.argb(0.95 * veil, 0xFFF3C0);
        for (int side = 0; side < 2; side++) { // the anchor, its shade a little under it
            int c = side == 0 ? dark : lit;
            double o = side == 0 ? -0.012 : 0.0;
            b.bar(o, 0.36 + o, o, -0.36 + o, 0.022, 0.022, c, c);
            b.bar(-0.13 + o, 0.27 + o, 0.13 + o, 0.27 + o, 0.018, 0.018, c, c);
            for (int k = 0; k < 10; k++) {
                double p = Math.PI * (1.08 + 0.84 * k / 10);
                double q = Math.PI * (1.08 + 0.84 * (k + 1) / 10);
                b.bar(Math.cos(p) * 0.34 + o, Math.sin(p) * 0.36 + o, Math.cos(q) * 0.34 + o, Math.sin(q) * 0.36 + o, 0.024, 0.024, c, c);
            }
            for (int k = -1; k <= 1; k += 2) {
                b.bar(k * 0.33 + o, -0.1 + o, k * 0.37 + o, 0.03 + o, 0.05, 0.0, c, c);
            }
            for (int k = 0; k < 8; k++) {
                double p = 2 * Math.PI * k / 8;
                double q = 2 * Math.PI * (k + 1) / 8;
                b.bar(Math.cos(p) * 0.05 + o, 0.4 + Math.sin(p) * 0.05 + o, Math.cos(q) * 0.05 + o, 0.4 + Math.sin(q) * 0.05 + o, 0.012, 0.012, c, c);
            }
        }
        double sweep = b.t / 3.4 % 1.0 * 2.6 - 1.3; // the light that runs over it
        for (int i = 0; i < 10; i++) {
            double v0 = -0.5 + 0.1 * i;
            double v1 = v0 + 0.1;
            double u0 = Math.sqrt(Math.max(0.0, 0.27 - v0 * v0));
            double u1 = Math.sqrt(Math.max(0.0, 0.27 - v1 * v1));
            double c0 = sweep + v0 * 0.5;
            double c1 = sweep + v1 * 0.5;
            int mid = b.argb(0.6, 0xFFFFFF);
            int no = b.argb(0.0, 0xFFFFFF);
            for (int k = -1; k <= 1; k += 2) {
                double e0 = clamp(c0 + k * 0.13, u0);
                double e1 = clamp(c1 + k * 0.13, u1);
                b.flat(clamp(c0, u0), v0, mid, clamp(c1, u1), v1, mid, e1, v1, no, e0, v0, no);
            }
        }
        b.back(yaw, OUT, HIGH, 3);
        for (int k = 0; k < 9; k++) { // small coins that turn about it, each on its own edge
            double p = b.t * 0.42 + k * 2 * Math.PI / 9;
            double r = 0.73 + 0.035 * Math.sin(b.t * 1.4 + k * 2.0);
            double w = Math.cos(b.t * 2.6 + k * 1.3);
            coin(b, Math.cos(p) * r, Math.sin(p) * r, k % 3 == 0 ? 0.075 : 0.055, w);
        }
        for (int k = 0; k < b.count(7); k++) { // and some that fall
            double u = b.life(340 + k, 2.6);
            double p = Math.PI * b.own(1);
            coin(b, Math.cos(p) * 0.66, Math.sin(p) * 0.66 - 0.9 * u * u, 0.035 * Brush.fade(u, 0.1, 0.25), Math.cos(b.t * 6.0 + k));
        }
        for (int k = 0; k < 9; k++) {
            double u = b.life(300 + k, 2.1);
            double p = 2 * Math.PI * b.own(1);
            b.twinkle(Math.cos(p) * 0.53, Math.sin(p) * 0.53, 0.13 * Math.sin(Math.PI * u), 0.3, 0xFFE9A0, Math.sin(Math.PI * u));
        }
    }

    /** A small coin, {@code w} (-1 to 1) of it turned to whoever looks. */
    private static void coin(Brush b, double u, double v, double r, double w) {
        int n = b.fine > 0.5 ? 10 : 6;
        double[] rim = new double[2 + n * 2];
        double[] in = new double[2 + n * 2];
        rim[0] = in[0] = u;
        rim[1] = in[1] = v;
        double wide = Math.max(0.12, Math.abs(w));
        for (int i = 0; i < n; i++) {
            double p = 2 * Math.PI * i / n;
            rim[2 + i * 2] = u + Math.cos(p) * r * wide;
            rim[3 + i * 2] = v + Math.sin(p) * r;
            in[2 + i * 2] = u + Math.cos(p) * r * 0.7 * wide;
            in[3 + i * 2] = v + Math.sin(p) * r * 0.7;
        }
        double lit = 0.5 + 0.5 * w;
        b.fan(rim, b.argb(1.0, 0xFFE28A), b.argb(1.0, FireMesh.mix(0xB87812, 0xFFE9A0, lit)));
        b.fan(in, b.argb(1.0, FireMesh.mix(0xE0A020, 0xFFFFFF, lit)), b.argb(1.0, FireMesh.mix(0xC98712, 0xFFD85A, lit)));
        if (w > 0.93) {
            b.twinkle(u, v, r * 2.2, 0.0, 0xFFF3C0, (w - 0.93) / 0.07);
        }
    }

    private static double clamp(double u, double most) {
        return Math.max(-most, Math.min(most, u));
    }

    /** Rays about the middle, long and short by turns, each breathing: {@code r} out where they begin, {@code reach} long. */
    private static void rays(Brush b, int n, double r, double reach, double wide, double turn, int rgb, double a) {
        int root = b.argb(a, rgb);
        int tip = b.argb(0.0, rgb);
        for (int k = 0; k < n; k++) {
            double p = 2 * Math.PI * k / n + turn;
            double l = reach * (k % 2 == 0 ? 1.0 : 0.6) * (0.82 + 0.18 * Math.sin(b.t * 1.7 + k * 2.3));
            double c = Math.cos(p);
            double s = Math.sin(p);
            b.flat(c * r - s * wide, s * r + c * wide, root, c * (r + l) - s * wide * 0.25, s * (r + l) + c * wide * 0.25, tip, c * (r + l) + s * wide * 0.25, s * (r + l) - c * wide * 0.25, tip,
                c * r + s * wide, s * r - c * wide, root);
        }
    }

    /** A round window on the deep sea: three swells one behind the other, foam on each, a rim of spray. */
    private static void tide(Brush b, double yaw, double veil) {
        double r = 0.58;
        b.back(yaw, OUT, HIGH, 0);
        b.light(0.0, 0.0, 0.98, 0x2F8FE8, 0.34 * veil);
        b.disc(0.0, 0.0, r, 1.0, 0x9FDCFF, 0x3E8FE0, 0.9 * veil, 0.92);
        b.light(-0.16, 0.26, 0.3, 0xFFF6DC, 0.85 * veil);
        b.disc(-0.16, 0.26, 0.085, 1.0, 0xFFFFFF, 0xFFF0C0, veil, veil);
        for (int k = 0; k < 5; k++) { // clouds that cross it
            double u = ((b.t * 0.03 + k * 0.23) % 1.0 * 2.0 - 1.0) * 0.42;
            double v = 0.32 + 0.09 * (k % 3 - 0.6);
            for (int j = -1; j <= 1; j++) {
                b.haze(u + j * 0.055, v + (j == 0 ? 0.015 : 0.0), 0.075 - 0.012 * Math.abs(j), 0xFFFFFF, 0.6 * veil * (1.0 - Math.abs(u) / 0.5));
            }
        }
        int wing = b.argb(0.9 * veil, 0x24507A);
        for (int k = 0; k < 4; k++) { // gulls
            double p = b.t * 0.35 + k * 1.5;
            double u = 0.12 + 0.24 * Math.cos(p) + 0.05 * k;
            double v = 0.34 + 0.07 * Math.sin(p * 1.3 + k);
            double beat = 0.018 + 0.016 * Math.sin(b.t * 6.0 + k * 2.0);
            for (int side = -1; side <= 1; side += 2) {
                b.bar(u, v, u + side * 0.028, v + beat, 0.005, 0.004, wing, wing);
                b.bar(u + side * 0.028, v + beat, u + side * 0.055, v + beat * 0.4, 0.004, 0.0, wing, wing);
            }
        }
        int[][] seas = {{0x2E86DE, 0x1B5FB4}, {0x1D64C0, 0x123F8A}, {0x12479A, 0x0A2560}};
        int n = Math.max(12, (int) Math.round(26 * b.fine));
        for (int k = 0; k < 3; k++) {
            if (k == 1) {
                b.back(yaw, OUT, HIGH, 1.5);
                sail(b, r, veil);
            }
            b.back(yaw, OUT, HIGH, 1 + k);
            double level = 0.2 - 0.23 * k;
            double run = b.t * (0.9 + 0.35 * k) * (k == 1 ? -1.0 : 1.0);
            for (int i = 0; i < n; i++) {
                double u0 = r * (2.0 * i / n - 1.0);
                double u1 = r * (2.0 * (i + 1) / n - 1.0);
                double e0 = Math.sqrt(Math.max(0.0, r * r - u0 * u0));
                double e1 = Math.sqrt(Math.max(0.0, r * r - u1 * u1));
                double v0 = clamp(level + swell(u0, run, k), e0);
                double v1 = clamp(level + swell(u1, run, k), e1);
                int top = b.argb(0.95 * (k == 0 ? veil : 0.2 + 0.8 * veil), seas[k][0]);
                int low = b.argb(0.95 * (k == 0 ? veil : 0.2 + 0.8 * veil), seas[k][1]);
                b.flat(u0, v0, top, u1, v1, top, u1, -e1, low, u0, -e0, low);
                double foam = 0.022 + 0.018 * (0.5 + 0.5 * Math.sin(u0 * 23.0 + run * 3.0));
                int white = b.argb(0.95, 0xF4FCFF);
                int faint = b.argb(0.15, 0xBFE6FF);
                b.flat(u0, v0, white, u1, v1, white, u1, Math.max(-e1, v1 - foam), faint, u0, Math.max(-e0, v0 - foam), faint);
            }
        }
        b.back(yaw, OUT, HIGH, 4);
        for (int k = 0; k < b.count(20); k++) { // light broken on the water, air that climbs in it
            double u = (b.rand(k + 40) * 2.0 - 1.0) * 0.44;
            double most = Math.sqrt(Math.max(0.0, r * r - u * u));
            if (k % 2 == 0) {
                double v = 0.12 - 0.5 * b.rand(k + 60);
                double a = Math.max(0.0, Math.sin(b.t * 2.2 + k * 2.4));
                int c = b.argb(0.7 * a, 0xE8FAFF);
                b.bar(u - 0.035, clamp(v, most), u + 0.035, clamp(v, most), 0.004, 0.004, c, c);
            } else {
                double q = b.life(540 + k, 2.8);
                b.ring(u * 0.8 + 0.015 * Math.sin(b.t * 3.0 + k), -most * 0.9 + (most * 0.9 + 0.02) * q, 0.008, 0.014, 0xDFF6FF, 0.9 * Brush.fade(q, 0.1, 0.2), 0.9 * Brush.fade(q, 0.1, 0.2));
            }
        }
        b.back(yaw, OUT, HIGH, 5);
        int m = Math.max(20, (int) Math.round(44 * b.fine));
        for (int i = 0; i < m; i++) { // the rim: water that runs round it, its crests thrown out
            double p = 2 * Math.PI * i / m;
            double q = 2 * Math.PI * (i + 1) / m;
            double w0 = crest(p, b.t);
            double w1 = crest(q, b.t);
            int in = b.argb(0.95, 0x2F86E0);
            int out = b.argb(1.0, 0xF4FCFF);
            b.flat(Math.cos(p) * 0.555, Math.sin(p) * 0.555, in, Math.cos(p) * (0.6 + w0), Math.sin(p) * (0.6 + w0), out, Math.cos(q) * (0.6 + w1), Math.sin(q) * (0.6 + w1), out,
                Math.cos(q) * 0.555, Math.sin(q) * 0.555, in);
        }
        for (int k = 0; k < b.count(26); k++) { // drops off the crests
            double u = b.life(500 + k, 1.1);
            double p = 2 * Math.PI * b.own(1);
            double go = 0.62 + 0.3 * u * (0.5 + b.own(2));
            double size = 0.02 * (1.0 - 0.5 * u);
            b.light(Math.cos(p) * go, Math.sin(p) * go - 0.35 * u * u, size * 1.8, 0x9FD8FF, 0.9 * Brush.fade(u, 0.1, 0.3));
            b.light(Math.cos(p) * go, Math.sin(p) * go - 0.35 * u * u, size, 0xFFFFFF, Brush.fade(u, 0.1, 0.3));
        }
    }

    /** The small ship that crosses the farthest swell of the window, rolling on it. */
    private static void sail(Brush b, double r, double veil) {
        double go = b.t * 0.05 % 1.0;
        double u = (go * 2.0 - 1.0) * 0.4;
        double v = 0.2 + swell(u, b.t * 0.9, 0) - 0.005;
        double roll = 0.14 * Math.sin(b.t * 1.8);
        double c = Math.cos(roll);
        double s = Math.sin(roll);
        double a = veil * Math.min(1.0, Math.min(go, 1.0 - go) * 8.0);
        double[][] parts = {{-0.075, 0.03, 0.075, 0.03, 0.05, -0.025, -0.05, -0.025, 0x6B3F22}, {-0.075, 0.03, 0.09, 0.045, 0.08, 0.028, -0.075, 0.022, 0xC98A4A},
            {-0.05, 0.045, -0.055, 0.11, 0.0, 0.11, 0.004, 0.045, 0xFFFFFF}, {-0.045, 0.115, -0.045, 0.16, -0.004, 0.16, 0.0, 0.115, 0xF0E6D0}, {0.012, 0.045, 0.012, 0.13, 0.05, 0.12, 0.062, 0.045, 0xF6EEDC},
            {-0.002, 0.03, -0.002, 0.185, 0.006, 0.185, 0.006, 0.03, 0x3A2416}, {0.006, 0.165, 0.006, 0.19, 0.045, 0.186, 0.038, 0.17, 0x101014}};
        for (double[] p : parts) {
            int rgb = b.argb(a, (int) p[8]);
            double[] q = new double[8];
            for (int i = 0; i < 4; i++) {
                q[i * 2] = u + p[i * 2] * c - p[i * 2 + 1] * s;
                q[i * 2 + 1] = v + p[i * 2] * s + p[i * 2 + 1] * c;
            }
            b.flat(q[0], q[1], rgb, q[2], q[3], rgb, q[4], q[5], rgb, q[6], q[7], rgb);
        }
    }

    private static double swell(double u, double run, int k) {
        double a = u * (6.0 - k) + run * 2.0 + k * 1.3;
        return 0.055 * Math.sin(a) + 0.03 * Math.abs(Math.sin(a * 0.5 + 0.7)) + 0.012 * Math.sin(u * 17.0 - run * 3.0);
    }

    private static double crest(double p, double t) {
        return 0.05 * Math.pow(Math.abs(Math.sin(p * 3.5 - t * 1.1)), 3.0) + 0.03 * Math.pow(Math.abs(Math.sin(p * 6.0 + t * 1.7)), 2.0);
    }

    /** The dragon's eye, open over the shoulders, burning at its lids; now and then it blinks. */
    private static void tyrant(Brush b, double yaw, double veil) {
        double h = 1.92;
        double wink = b.t % 7.3;
        double open = wink < 0.36 ? Math.abs(wink - 0.18) / 0.18 : 1.0;
        open = 0.06 + 0.94 * open;
        double w = 0.74;
        double tall = 0.4 * open;
        b.back(yaw, OUT, h, 0);
        b.light(0.0, 0.0, 1.05, 0xFF3A10, 0.4 * veil);
        int m = b.count(26);
        for (int k = 0; k < m; k++) { // the fire along both lids
            double u = w * (2.0 * (k + 0.5) / m - 1.0);
            double lid = lid(u / w) * tall;
            double beat = 0.55 + 0.45 * Math.sin(b.t * (5.0 + 3.0 * b.rand(k)) + k * 2.2);
            double l = (0.2 + 0.26 * beat) * (1.0 - 0.45 * Math.abs(u / w));
            b.tongue(u, lid - 0.03, u * 0.35 * l, l, 0.075 * (b.fine < 0.5 ? 1.6 : 1.0), 0xFFB02E, 0xC81E08, 1.0, b.t * 7.0 + k * 1.7);
            if (k % 2 == 0) {
                b.tongue(u, -lid + 0.03, u * 0.5 * l, -l * 0.45, 0.06, 0xFF7A1E, 0x9A1206, 0.9, b.t * 6.0 + k * 1.3);
            }
        }
        b.back(yaw, OUT, h, 1);
        int n = Math.max(12, (int) Math.round(24 * b.fine));
        int white = b.argb(0.98 * veil, 0x3A0804);
        int edge = b.argb(0.98 * veil, 0x140202);
        for (int i = 0; i < n; i++) {
            double u0 = w * (2.0 * i / n - 1.0);
            double u1 = w * (2.0 * (i + 1) / n - 1.0);
            double l0 = lid(u0 / w) * tall;
            double l1 = lid(u1 / w) * tall;
            b.flat(u0, 0.0, white, u0, l0, edge, u1, l1, edge, u1, 0.0, white);
            b.flat(u0, 0.0, white, u0, -l0, edge, u1, -l1, edge, u1, 0.0, white);
        }
        b.back(yaw, OUT, h, 2);
        double look = 0.05 * Math.sin(b.t * 0.7) + 0.02 * Math.sin(b.t * 2.3);
        int spokes = Math.max(20, (int) Math.round(40 * b.fine));
        double iris = 0.36;
        for (int k = 0; k < spokes; k++) { // the iris: spokes of fire, cut off by the lids
            double p = 2 * Math.PI * k / spokes;
            double q = 2 * Math.PI * (k + 1) / spokes;
            double grain = 0.5 + 0.5 * Math.sin(k * 2.7 + Math.sin(b.t * 1.6 + k) * 0.8);
            int in = b.argb(veil, FireMesh.mix(0xFFE86A, 0xFFFBD0, grain));
            int out = b.argb(veil, FireMesh.mix(0xD62A08, 0xFF8A1E, grain));
            double au = look + Math.cos(p) * iris;
            double bu = look + Math.cos(q) * iris;
            b.flat(look, 0.0, in, look, 0.0, in, au, clamp(Math.sin(p) * iris, lid(au / w) * tall), out, bu, clamp(Math.sin(q) * iris, lid(bu / w) * tall), out);
        }
        b.back(yaw, OUT, h, 3);
        double slit = 0.05 + 0.018 * Math.sin(b.t * 1.1);
        double high = Math.min(0.345, tall * 0.96);
        int black = b.argb(0.99 * (0.4 + 0.6 * veil), 0x080001);
        b.flat(look - slit, 0.0, black, look, high, black, look + slit, 0.0, black, look, -high, black);
        for (int k = -1; k <= 1; k += 2) { // the lids' own edges
            for (int i = 0; i < n; i++) {
                double u0 = w * (2.0 * i / n - 1.0);
                double u1 = w * (2.0 * (i + 1) / n - 1.0);
                b.bar(u0, k * lid(u0 / w) * tall, u1, k * lid(u1 / w) * tall, 0.016, 0.016, b.argb(1.0, 0xFFE28A), b.argb(1.0, 0xFF7A1E));
            }
        }
        rising(b, 10, 1.4, 0.5, 1.0, 0.02, 0xFFE08A, 0xFF6A1E, 0xA81606);
    }

    /** How far the lids stand open at {@code u} (-1 to 1 across the eye), of their most. */
    private static double lid(double u) {
        return Math.pow(Math.max(0.0, 1.0 - u * u), 0.8);
    }

    /** A gate of the dead: a ring of old marks that lights up letter by letter, a great pale fire in it, seven lesser ones hung about it. */
    private static void wisps(Brush b, double yaw, double veil) {
        b.back(yaw, OUT, HIGH, 0);
        b.light(0.0, 0.0, 1.05, 0x3F8CFF, 0.3 * veil);
        b.disc(0.0, 0.0, 0.5, 1.0, 0x0A1E4A, 0x1A4AA0, 0.55 * veil, 0.25 * veil);
        for (int k = 0; k < b.count(16); k++) { // mist that turns within
            double p = b.t * 0.35 + k * 2.4;
            double r = 0.12 + 0.34 * b.rand(k + 300);
            b.haze(Math.cos(p) * r, Math.sin(p) * r, 0.17, k % 3 == 0 ? 0x9FE8FF : 0x4F8CFF, 0.2 * veil);
        }
        b.back(yaw, OUT, HIGH, 1);
        b.ring(0.0, 0.0, 0.5, 0.512, 0xDFF6FF, 0.95, 0.95);
        b.ring(0.0, 0.0, 0.512, 0.6, 0x2F6FE0, 0.4, 0.4);
        b.ring(0.0, 0.0, 0.6, 0.61, 0xDFF6FF, 0.95, 0.95);
        b.ring(0.0, 0.0, 0.61, 0.68, 0x6FC0FF, 0.35, 0.0);
        int marks = 18;
        for (int k = 0; k < marks; k++) { // the marks, a light going round them
            double p = b.t * 0.12 + 2 * Math.PI * k / marks;
            double at = ((k / (double) marks - b.t * 0.22) % 1.0 + 1.0) % 1.0;
            int c = b.argb(0.55 + 0.45 * Math.pow(at, 3.0), FireMesh.mix(0x8FCBFF, 0xFFFFFF, Math.pow(at, 3.0)));
            double cu = Math.cos(p) * 0.556;
            double cv = Math.sin(p) * 0.556;
            for (int i = 0; i < 3; i++) {
                double[] m = MARKS[(k * 5 + i * 3) % MARKS.length];
                b.bar(cu + mark(p, m[0], m[1], 0), cv + mark(p, m[0], m[1], 1), cu + mark(p, m[2], m[3], 0), cv + mark(p, m[2], m[3], 1), 0.005, 0.005, c, c);
            }
        }
        b.back(yaw, OUT, HIGH, 2);
        for (int j = 0; j < 7; j++) { // the great fire
            double side = (j - 3) / 3.0;
            double beat = 0.8 + 0.2 * Math.sin(b.t * (4.0 + 0.7 * j) + j * 2.0);
            b.tongue(side * 0.2, -0.36 + 0.06 * Math.abs(side), side * 0.05, (0.86 - 0.42 * Math.abs(side)) * beat, 0.13 - 0.03 * Math.abs(side), 0x9FE8FF, 0x2F5FE0, 0.75 * veil, b.t * 5.0 + j * 1.3);
        }
        for (int j = 0; j < 3; j++) {
            double beat = 0.85 + 0.15 * Math.sin(b.t * (5.0 + j) + j * 1.7);
            b.tongue((j - 1) * 0.08, -0.34, 0.0, (j == 1 ? 0.52 : 0.36) * beat, 0.07, 0xFFFFFF, 0xAFE6FF, 0.85 * veil, b.t * 6.0 + j);
        }
        for (int k = 0; k < 7; k++) {
            double p = b.t * 0.16 + 2 * Math.PI * k / 7;
            double r = 0.82 + 0.03 * Math.sin(b.t * 1.3 + k * 1.9);
            double u = Math.cos(p) * r;
            double v = Math.sin(p) * r + 0.02 * Math.sin(b.t * 1.7 + k * 1.1);
            double big = 0.9 + 0.12 * Math.sin(k * 2.0);
            b.back(yaw, OUT, HIGH, 3);
            b.light(u, v + 0.04, 0.25 * big, 0x4F9CFF, 0.6);
            for (int j = 0; j < 3; j++) {
                double beat = 0.8 + 0.2 * Math.sin(b.t * (5.0 + j) + k * 2.0 + j);
                double side = (j - 1) * 0.035;
                b.tongue(u + side, v - 0.075 * big, side * 0.6, (j == 1 ? 0.32 : 0.21) * beat * big, 0.062 * big, 0x7FD0FF, 0x2F5FE0, 0.95, b.t * 6.0 + k * 1.3 + j);
            }
            b.tongue(u, v - 0.06 * big, 0.0, 0.18 * big, 0.038 * big, 0xFFFFFF, 0xBFEBFF, 1.0, b.t * 7.0 + k);
            b.back(yaw, OUT, HIGH, 4);
            b.light(u, v - 0.02, 0.05 * big, 0xFFFFFF, 0.95);
            int eye = b.argb(0.9, 0x0A1E4A); // two eyes in each
            for (int side = -1; side <= 1; side += 2) {
                b.flat(u + side * 0.02 - 0.009, v - 0.01, eye, u + side * 0.02, v + 0.012, eye, u + side * 0.02 + 0.009, v - 0.01, eye, u + side * 0.02, v - 0.03, eye);
            }
        }
        b.back(yaw, OUT, HIGH, 5);
        for (int k = 0; k < b.count(16); k++) {
            double u = b.life(640 + k, 2.6);
            double p = 2 * Math.PI * b.own(1);
            double r = 0.25 + 0.5 * b.own(2);
            b.light(Math.cos(p) * r + 0.05 * Math.sin(b.t * 2.0 + k), Math.sin(p) * r + 0.5 * u, 0.022, k % 2 == 0 ? 0xDFF6FF : 0x7FC4FF, 0.95 * Brush.fade(u, 0.2, 0.4));
        }
    }

    /** Strokes the marks of the gate are made of, each from one point to another. */
    private static final double[][] MARKS = {{-0.024, -0.026, -0.024, 0.026}, {-0.024, 0.026, 0.024, 0.026}, {0.0, -0.026, 0.0, 0.026}, {-0.024, 0.0, 0.024, 0.0}, {0.024, -0.026, 0.024, 0.01},
        {-0.024, -0.026, 0.024, 0.026}, {-0.024, 0.026, 0.0, -0.005}, {0.0, -0.005, 0.024, 0.026}};

    /** A stroke's point turned so that its mark stands upright on the ring at {@code p}. */
    private static double mark(double p, double u, double v, int axis) {
        return axis == 0 ? Math.sin(p) * u + Math.cos(p) * v : -Math.cos(p) * u + Math.sin(p) * v;
    }

    /** A pale moon, its seas and its craters, a cloud before it; a star for each of the five thrones round it. */
    private static void moon(Brush b, double yaw, double veil) {
        double r = 0.54;
        b.back(yaw, OUT, HIGH, 0);
        b.light(0.0, 0.0, 1.15, 0xBFD0FF, 0.5 * veil);
        b.disc(0.0, 0.0, r, 1.0, 0xFFFFFF, 0xA9BCEE, 0.98 * veil, 0.98);
        b.ring(0.0, 0.0, r, r + 0.13, 0xDCE6FF, 0.6, 0.0);
        double[][] seas = {{0.16, 0.18, 0.13, 0.8}, {0.27, 0.05, 0.1, 0.9}, {-0.22, -0.1, 0.13, 0.75}, {-0.3, 0.1, 0.075, 0.9}, {0.06, -0.32, 0.1, 0.7}, {-0.1, 0.33, 0.09, 0.7}, {0.33, -0.2, 0.07, 1.0}};
        b.back(yaw, OUT, HIGH, 1);
        for (double[] m : seas) {
            b.disc(m[0], m[1], m[2], m[3], 0x97A9DC, 0xB4C3EC, 0.85 * veil, 0.6 * veil);
        }
        double[][] pits = {{-0.36, 0.26, 0.035}, {0.4, 0.22, 0.03}, {-0.05, 0.45, 0.028}, {0.2, -0.42, 0.03}, {-0.4, -0.18, 0.026}, {0.44, -0.02, 0.022}};
        b.back(yaw, OUT, HIGH, 2);
        for (double[] m : pits) {
            b.disc(m[0], m[1], m[2], 1.0, 0x8C9ED4, 0x9FB0E0, 0.9 * veil, 0.9 * veil);
            b.crescent(m[0], m[1], m[2] * 1.25, 0.6, 2.6, m[2] * 0.4, 0xFFFFFF, 0xFFFFFF, 0.9 * veil, 0.9 * veil);
        }
        b.back(yaw, OUT, HIGH, 3);
        for (int k = 0; k < 5; k++) { // the cloud that crosses it
            double u = (b.t * 0.045 + k * 0.21 + 0.13 * b.rand(k)) % 1.0 * 2.0 - 1.0;
            double v = -0.3 + 0.05 * Math.sin(b.t * 0.4 + k) + 0.08 * b.rand(k + 9);
            double a = 0.5 * (1.0 - u * u);
            for (int j = -2; j <= 2; j++) {
                b.light(u * 0.75 + j * 0.09, v + 0.02 * Math.cos(j * 1.3 + k), 0.13 - 0.018 * Math.abs(j), 0xE6ECFF, a);
            }
        }
        b.ring(0.0, 0.0, 0.8, 0.812, 0xFFFFFF, 0.75, 0.75);
        for (int k = 0; k < 5; k++) { // one for each throne
            double p = b.t * 0.3 + k * 2 * Math.PI / 5;
            double beat = 0.8 + 0.2 * Math.sin(b.t * 3.0 + k * 1.7);
            b.twinkle(Math.cos(p) * 0.806, Math.sin(p) * 0.806, 0.17 * beat, 0.0, 0xBFD0FF, 1.0);
        }
    }

    /** One great crystal of snow over a smaller one that turns the other way, plates of ice at its heart, cold light along its arms. */
    private static void frost(Brush b, double yaw, double veil) {
        b.back(yaw, OUT, HIGH, 0);
        b.light(0.0, 0.0, 1.1, 0x7FC8FF, 0.36 * veil);
        b.disc(0.0, 0.0, 0.56, 1.0, 0x9FDCFF, 0x4F9CE0, 0.3 * veil, 0.0);
        double turn = b.t * 0.16;
        crystal(b, yaw, 1, -turn * 1.4 + 0.52, 0.62, 0.022, 0x3F86D0, 0x7FC4F2, 0.7);
        b.back(yaw, OUT, HIGH, 2);
        for (int k = 0; k < 6; k++) { // plates between the arms
            double p = turn + k * Math.PI / 3;
            double q = p + Math.PI / 3;
            double m = p + Math.PI / 6;
            int deep = b.argb(0.75 * veil, 0x2F7FC8);
            int pale = b.argb(0.85 * veil, 0xCFF2FF);
            int edge = b.argb(0.95 * veil, 0xFFFFFF);
            b.flat(0.0, 0.0, pale, Math.cos(p) * 0.26, Math.sin(p) * 0.26, edge, Math.cos(m) * 0.34, Math.sin(m) * 0.34, deep, Math.cos(q) * 0.26, Math.sin(q) * 0.26, edge);
            b.flat(Math.cos(m) * 0.36, Math.sin(m) * 0.36, edge, Math.cos(m - 0.12) * 0.44, Math.sin(m - 0.12) * 0.44, pale, Math.cos(m) * 0.58, Math.sin(m) * 0.58, edge, Math.cos(m + 0.12) * 0.44,
                Math.sin(m + 0.12) * 0.44, deep);
        }
        crystal(b, yaw, 3, turn, 0.82, 0.036, 0x4FA6E4, 0xA9E2FF, 0.95);
        crystal(b, yaw, 4, turn, 0.82, 0.014, 0xFFFFFF, 0xF2FBFF, 1.0);
        b.back(yaw, OUT, HIGH, 5);
        for (int k = 0; k < 6; k++) { // a point of ice on every arm, a light that runs out along it
            double p = turn + k * Math.PI / 3;
            double c = Math.cos(p);
            double n = Math.sin(p);
            int pale = b.argb(1.0, 0xF6FDFF);
            int deep = b.argb(1.0, 0x5FB4EC);
            b.flat(c * 0.76, n * 0.76, pale, c * 0.8 - n * 0.055, n * 0.8 + c * 0.055, pale, c * 0.98, n * 0.98, pale, c * 0.76, n * 0.76, pale);
            b.flat(c * 0.76, n * 0.76, deep, c * 0.8 + n * 0.055, n * 0.8 - c * 0.055, deep, c * 0.98, n * 0.98, pale, c * 0.76, n * 0.76, deep);
            double run = (b.t * 0.5 + k * 0.17) % 1.0;
            b.light(c * run * 0.9, n * run * 0.9, 0.08, 0xFFFFFF, 0.9 * Math.sin(Math.PI * run));
            b.twinkle(c * 0.95, n * 0.95, 0.15 * Math.max(0.0, Math.sin(b.t * 1.5 + k * 1.9)), 0.0, 0xDFF6FF, 1.0);
        }
        b.disc(0.0, 0.0, 0.06, 1.0, 0xFFFFFF, 0xBFEBFF, 1.0, 1.0);
        b.twinkle(0.0, 0.0, 0.24 + 0.04 * Math.sin(b.t * 2.0), turn, 0xDFF6FF, 0.9);
        for (int k = 0; k < b.count(8); k++) { // small flakes that fall before it
            double u = b.life(640 + k, 4.4);
            double p = 2 * Math.PI * b.own(1);
            double r = 0.3 + 0.55 * b.own(2);
            flake(b, Math.cos(p) * r + 0.06 * Math.sin(b.t + k), Math.sin(p) * r + 0.3 - 0.8 * u, 0.04 + 0.025 * b.own(3), b.t * 0.8 + k, 0.95 * Brush.fade(u, 0.15, 0.25));
        }
        for (int k = 0; k < b.count(16); k++) {
            double u = b.life(600 + k, 3.4);
            double p = 2 * Math.PI * b.own(1);
            double r = 0.3 + 0.6 * b.own(2);
            b.twinkle(Math.cos(p) * r + 0.05 * Math.sin(b.t + k), Math.sin(p) * r - 0.4 * u, 0.045, b.t + k, 0xD8F4FF, 0.9 * Brush.fade(u, 0.2, 0.3));
        }
    }

    /** Six arms, {@code r} long and {@code wide} half across, twigs on each, a hexagon between them, lit from one side. */
    private static void crystal(Brush b, double yaw, double layer, double turn, double r, double wide, int lit, int dark, double a) {
        b.back(yaw, OUT, HIGH, layer);
        int left = b.argb(a, lit);
        int right = b.argb(a, dark);
        for (int k = 0; k < 6; k++) {
            double p = turn + k * Math.PI / 3;
            double c = Math.cos(p);
            double n = Math.sin(p);
            b.bar(0.0, 0.0, c * r, n * r, wide, wide * 0.55, left, right);
            for (double[] w : TWIGS) {
                for (int side = -1; side <= 1; side += 2) {
                    double q = p + side * Math.PI / 3;
                    double u = c * w[0] * r;
                    double v = n * w[0] * r;
                    b.bar(u, v, u + Math.cos(q) * w[1] * r, v + Math.sin(q) * w[1] * r, wide * 0.8, wide * 0.3, left, right);
                }
            }
            double q = p + Math.PI / 3; // the hexagon at its heart
            b.bar(c * 0.44 * r, n * 0.44 * r, Math.cos(q) * 0.44 * r, Math.sin(q) * 0.44 * r, wide * 0.7, wide * 0.7, left, right);
        }
    }

    private static final double[][] TWIGS = {{0.3, 0.1}, {0.52, 0.26}, {0.68, 0.19}, {0.83, 0.11}};

    /** A small flake: three bars crossed, a tick on each end. */
    private static void flake(Brush b, double u, double v, double r, double turn, double a) {
        int c = b.argb(a, 0xF2FBFF);
        for (int k = 0; k < 6; k++) {
            double p = turn + k * Math.PI / 3;
            double x = Math.cos(p);
            double y = Math.sin(p);
            b.bar(u, v, u + x * r, v + y * r, r * 0.09, r * 0.06, c, c);
            if (b.fine > 0.5) {
                for (int side = -1; side <= 1; side += 2) {
                    double q = p + side * 0.95;
                    b.bar(u + x * r * 0.55, v + y * r * 0.55, u + x * r * 0.55 + Math.cos(q) * r * 0.38, v + y * r * 0.55 + Math.sin(q) * r * 0.38, r * 0.06, r * 0.04, c, c);
                }
            }
        }
    }

    private static final double[][] STARS = {{-0.62, 0.02}, {-0.44, 0.3}, {-0.2, 0.5}, {0.06, 0.62}, {0.32, 0.48}, {0.52, 0.22}, {0.66, -0.08}, {-0.34, -0.36}, {0.36, -0.34}, {-0.08, 0.36},
        {0.2, 0.3}, {-0.56, -0.24}};
    private static final int[][] LINKS = {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 5}, {5, 6}, {2, 9}, {9, 10}, {10, 4}, {0, 11}, {11, 7}, {6, 8}, {9, 3}};

    /** A chart of the night: rings and their marks, a haze of far stars, the great ones joined by lines; now and then one falls. */
    private static void constellation(Brush b, double yaw, double veil) {
        b.back(yaw, OUT, HIGH, 0);
        b.disc(0.0, 0.0, 0.8, 1.0, 0x1A1F52, 0x0A0E2E, 0.72 * veil, 0.5 * veil);
        double[][] haze = {{-0.3, 0.25, 0.42, 0x6A4FE0}, {0.32, 0.12, 0.4, 0x2F7FE0}, {0.0, -0.32, 0.36, 0xB04FD0}, {0.12, 0.5, 0.3, 0x4F6FFF}};
        for (double[] h : haze) {
            b.light(h[0] + 0.03 * Math.sin(b.t * 0.3 + h[0] * 9), h[1], h[2], (int) h[3], 0.42 * veil);
        }
        b.back(yaw, OUT, HIGH, 1);
        for (int k = 0; k < b.count(34); k++) {
            double p = 2 * Math.PI * b.rand(k) + b.t * 0.03;
            double r = 0.76 * Math.sqrt(b.rand(k + 40));
            b.light(Math.cos(p) * r, Math.sin(p) * r, 0.014 + 0.012 * b.rand(k + 80), k % 4 == 0 ? 0xFFE2B8 : 0xDCE4FF, 0.45 + 0.5 * Math.sin(b.t * 1.6 + k * 2.1));
        }
        double turn = b.t * 0.06;
        b.ring(0.0, 0.0, 0.8, 0.814, 0xBFCBFF, 0.95, 0.95);
        b.ring(0.0, 0.0, 0.7, 0.706, 0x8FA2FF, 0.6, 0.6);
        for (int k = 0; k < 36; k++) {
            double p = turn + 2 * Math.PI * k / 36;
            double in = k % 3 == 0 ? 0.735 : 0.77;
            int c = b.argb(k % 3 == 0 ? 0.95 : 0.6, 0xBFCBFF);
            b.bar(Math.cos(p) * in, Math.sin(p) * in, Math.cos(p) * 0.8, Math.sin(p) * 0.8, 0.005, 0.005, c, c);
        }
        b.back(yaw, OUT, HIGH, 2);
        double sway = 0.09 * Math.sin(b.t * 0.21);
        double cs = Math.cos(sway);
        double sn = Math.sin(sway);
        for (int[] l : LINKS) {
            double[] p = STARS[l[0]];
            double[] q = STARS[l[1]];
            int c = b.argb(0.6 + 0.3 * Math.sin(b.t * 1.4 + l[0]), 0xBFD0FF);
            b.bar(p[0] * cs - p[1] * sn, p[0] * sn + p[1] * cs, q[0] * cs - q[1] * sn, q[0] * sn + q[1] * cs, 0.006, 0.006, c, c);
        }
        for (int k = 0; k < STARS.length; k++) {
            double beat = 0.78 + 0.22 * Math.sin(b.t * (2.0 + b.rand(k)) + k * 2.7);
            b.twinkle(STARS[k][0] * cs - STARS[k][1] * sn, STARS[k][0] * sn + STARS[k][1] * cs, (k % 3 == 0 ? 0.14 : 0.095) * beat, 0.0, k % 3 == 0 ? 0xFFE2A8 : 0xAFC0FF, 1.0);
        }
        for (int k = 0; k < 3; k++) { // three wandering stars on the inner ring
            double p = b.t * (0.32 - 0.08 * k) + k * 2.2;
            double cu = Math.cos(p) * 0.703;
            double cv = Math.sin(p) * 0.703;
            int[] c = k == 0 ? new int[] {0xFFE9C0, 0xE08A3A} : k == 1 ? new int[] {0xDFF6FF, 0x3F8CE0} : new int[] {0xFFD0F0, 0xA04FD0};
            b.light(cu, cv, 0.09, c[1], 0.7);
            b.disc(cu, cv, 0.036 - 0.006 * k, 1.0, c[0], c[1], 1.0, 1.0);
            if (k == 0) {
                for (int i = 0; i < 12; i++) {
                    double q0 = 2 * Math.PI * i / 12;
                    double q1 = 2 * Math.PI * (i + 1) / 12;
                    int g = b.argb(0.95, 0xFFE2B0);
                    b.bar(cu + Math.cos(q0) * 0.066, cv + Math.sin(q0) * 0.02 + Math.cos(q0) * 0.02, cu + Math.cos(q1) * 0.066, cv + Math.sin(q1) * 0.02 + Math.cos(q1) * 0.02, 0.005, 0.005, g, g);
                }
            }
        }
        double arm = -b.t * 0.12; // the hand of the chart
        int hand = b.argb(0.7, 0xFFE9C0);
        b.bar(0.0, 0.0, Math.cos(arm) * 0.7, Math.sin(arm) * 0.7, 0.004, 0.004, hand, hand);
        b.ring(0.0, 0.0, 0.05, 0.058, 0xFFE9C0, 0.9, 0.9);
        double u = b.life(900, 4.6);
        if (u < 0.16) { // one that falls
            double g = u / 0.16;
            double from = -0.5 + 0.7 * b.own(1);
            double hu = from + 0.75 * g;
            double hv = 0.62 - 0.6 * g;
            b.tongue(hu, hv, -0.4, 0.32, 0.02, 0xFFFFFF, 0x9FB4FF, Math.sin(Math.PI * g), 0.0);
            b.light(hu, hv, 0.05, 0xFFFFFF, Math.sin(Math.PI * g));
        }
    }

    /** A rent in the air, the dark of the deep within it, violet fire along its edges. */
    private static void abyss(Brush b, double yaw, double veil) {
        double mid = 1.72;
        double half = 0.98;
        b.back(yaw, OUT, mid, 0);
        b.light(0.0, 0.0, 1.05, 0x8A2BE2, 0.42 * veil);
        int n = 12;
        double[] l = new double[n + 1];
        double[] r = new double[n + 1];
        double[] v = new double[n + 1];
        double breath = 1.0 + 0.05 * Math.sin(b.t * 1.4);
        for (int i = 0; i <= n; i++) {
            double k = 2.0 * i / n - 1.0;
            v[i] = k * half;
            double wide = 0.44 * Math.pow(Math.max(0.0, 1.0 - k * k), 0.75) * breath;
            double bend = 0.1 * Math.sin(k * 2.2 + 0.4);
            l[i] = bend - wide * (1.0 + 0.3 * (b.rand(i + 10) - 0.5)) - (i % 2 == 0 && i > 0 && i < n ? 0.045 : 0.0);
            r[i] = bend + wide * (1.0 + 0.3 * (b.rand(i + 40) - 0.5)) + (i % 2 == 1 ? 0.045 : 0.0);
        }
        for (int i = 0; i < n; i++) { // the fire that comes out of it
            for (int side = -1; side <= 1; side += 2) {
                double[] e = side < 0 ? l : r;
                for (int k = 0; k < (b.fine > 0.5 ? 2 : 1); k++) {
                    double at = i + 0.25 + 0.5 * k;
                    int j = (int) at;
                    double w = at - j;
                    double u = e[j] + (e[j + 1] - e[j]) * w;
                    double vv = v[j] + (v[j + 1] - v[j]) * w;
                    double beat = 0.5 + 0.5 * Math.sin(b.t * (4.0 + 2.0 * b.rand(i * 4 + k)) + i * 2.1 + k + side);
                    double len = 0.14 + 0.2 * beat;
                    b.tongue(u - side * 0.03, vv, side * len * 0.8, len * 0.75, 0.07, 0xE08CFF, 0x5A12B0, 0.95, b.t * 5.0 + i + k * 2.0);
                }
            }
        }
        b.back(yaw, OUT, mid, 1);
        int dark = b.argb(0.99 * veil, 0x05000C);
        int rim = b.argb(0.99 * veil, 0x1C0538);
        for (int i = 0; i < n; i++) {
            double c0 = (l[i] + r[i]) / 2.0;
            double c1 = (l[i + 1] + r[i + 1]) / 2.0;
            b.flat(l[i], v[i], rim, l[i + 1], v[i + 1], rim, c1, v[i + 1], dark, c0, v[i], dark);
            b.flat(c0, v[i], dark, c1, v[i + 1], dark, r[i + 1], v[i + 1], rim, r[i], v[i], rim);
        }
        b.back(yaw, OUT, mid, 2);
        for (int i = 0; i < n; i++) {
            b.bar(l[i], v[i], l[i + 1], v[i + 1], 0.016, 0.016, b.argb(1.0, 0xF6DCFF), b.argb(1.0, 0xA040FF));
            b.bar(r[i], v[i], r[i + 1], v[i + 1], 0.016, 0.016, b.argb(1.0, 0xA040FF), b.argb(1.0, 0xF6DCFF));
        }
        for (int k = 0; k < b.count(16); k++) { // what is drawn into it
            double u = b.life(800 + k, 1.9);
            double p = 2 * Math.PI * b.own(1);
            double far = (1.0 - u) * 0.95 + 0.04;
            b.light(Math.cos(p + u) * far * 0.7, Math.sin(p + u) * far, 0.026, k % 3 == 0 ? 0xFFFFFF : 0xC77CFF, Brush.fade(u, 0.25, 0.2));
        }
    }

    /** A black sun, its corona streaming from it, fire leaping along its rim. */
    private static void eclipse(Brush b, double yaw, double veil) {
        double r = 0.5;
        b.back(yaw, OUT, HIGH, 0);
        b.light(0.0, 0.0, 1.25, 0xE0143C, 0.55 * veil);
        rays(b, 34, r * 0.94, 0.55, 0.05, b.t * 0.05, 0xFF3A4A, 0.6);
        rays(b, 22, r * 0.94, 0.34, 0.06, -b.t * 0.08 + 0.2, 0xFF9A6A, 0.8);
        b.back(yaw, OUT, HIGH, 1);
        hoop(b, 100, 26, r * 0.98, 0.17, 0.05, 0.6, 0.95, 0xFFD0A0, 0xE0143C);
        b.back(yaw, OUT, HIGH, 2);
        b.disc(0.0, 0.0, r, 1.0, 0x030004, 0x0C0208, 0.99 * veil, 0.99);
        b.ring(0.0, 0.0, r, r + 0.022, 0xFFF6EC, 1.0, 0.95);
        b.ring(0.0, 0.0, r + 0.022, r + 0.12, 0xFF5A3A, 0.85, 0.0);
        b.ring(0.0, 0.0, r - 0.05, r, 0xE0143C, 0.0, 0.55);
        b.back(yaw, OUT, HIGH, 3);
        double p = 0.9 + 0.12 * Math.sin(b.t * 0.3); // the last light of the sun, on its edge
        double beat = 0.85 + 0.15 * Math.sin(b.t * 2.2);
        b.light(Math.cos(p) * r, Math.sin(p) * r, 0.2 * beat, 0xFFE0C0, 0.95);
        b.twinkle(Math.cos(p) * r, Math.sin(p) * r, 0.34 * beat, 0.35, 0xFFD8B0, 1.0);
        rising(b, 12, 1.9, 0.54, 0.8, 0.02, 0xFFB08A, 0xE0143C, 0x7A0418);
    }

    /** A ship's helm in gold light, turning as if a hand were on it, a stone at every spoke. */
    private static void sovereign(Brush b, double yaw, double veil) {
        b.back(yaw, OUT, HIGH, 0);
        b.light(0.0, 0.0, 1.2, 0xFFC23A, 0.42 * veil);
        rays(b, 24, 0.5, 0.6, 0.045, -b.t * 0.06, 0xFFE9A0, 0.5);
        double turn = 0.9 * Math.sin(b.t * 0.32) + 0.25 * Math.sin(b.t * 0.83);
        int light = b.argb(1.0, 0xFFF3C0);
        int gold = b.argb(1.0, 0xF2B02A);
        int deep = b.argb(1.0, 0xA8660A);
        b.back(yaw, OUT, HIGH, 1);
        for (int k = 0; k < 8; k++) {
            double p = turn + k * Math.PI / 4;
            double c = Math.cos(p);
            double n = Math.sin(p);
            b.bar(c * 0.1, n * 0.1, c * 0.6, n * 0.6, 0.028, 0.022, light, deep);
            b.bar(c * 0.62, n * 0.62, c * 0.72, n * 0.72, 0.026, 0.04, light, deep); // its handles
            b.bar(c * 0.72, n * 0.72, c * 0.84, n * 0.84, 0.04, 0.02, light, deep);
        }
        b.back(yaw, OUT, HIGH, 2);
        b.ring(0.0, 0.0, 0.49, 0.545, 0xFFE9A0, 1.0, 1.0);
        b.ring(0.0, 0.0, 0.545, 0.61, 0xE0A020, 1.0, 1.0);
        b.ring(0.0, 0.0, 0.61, 0.625, 0xFFF9DE, 1.0, 1.0);
        b.ring(0.0, 0.0, 0.475, 0.49, 0x8A5206, 1.0, 1.0);
        b.back(yaw, OUT, HIGH, 3);
        int[] stones = {0xE0243C, 0x2F8FE8};
        for (int k = 0; k < 8; k++) {
            double p = turn + k * Math.PI / 4;
            double c = Math.cos(p) * 0.555;
            double n = Math.sin(p) * 0.555;
            b.disc(c, n, 0.045, 1.0, 0xFFFFFF, gold & 0xFFFFFF, 1.0, 1.0);
            b.disc(c, n, 0.032, 1.0, 0xFFFFFF, stones[k % 2], 1.0, 1.0);
            double lit = Math.max(0.0, Math.sin(b.t * 1.6 - k * Math.PI / 4));
            b.twinkle(c, n, 0.2 * lit, 0.0, 0xFFF3C0, lit);
        }
        double run = b.t * 1.1; // the light that runs round the rim
        b.crescent(0.0, 0.0, 0.62, run, 1.3, 0.09, 0xFFFFFF, 0xFFF3C0, 0.0, 0.85);
        rising(b, 14, 2.4, 0.62, 0.7, 0.018, 0xFFF9DE, 0xFFD65A, 0xE09A1A);
    }

    // ---------------------------------------------------------------------------------------------------------------- a great foe's fire

    /** How many of {@code n} shapes there are at this detail. */
    private static int count(int n) {
        return Math.max(3, (int) Math.round(n * fine));
    }

    private static double rise(double u) {
        return fade(u, 0.15, 0.45);
    }

    /** In over the first {@code in} of a life, out over its last {@code out}. */
    private static double fade(double u, double in, double out) {
        return Math.max(0.0, Math.min(1.0, Math.min(u / in, (1.0 - u) / out)));
    }

    /**
     * A flame that stands round the body as one sheet: {@code tall} at its highest peaks, its foot {@code r} out, narrowing over the head,
     * {@code low} at its foot and {@code high} at its clear tips; the peaks climb and fall each by itself.
     */
    static void mantle(FireMesh.Sink sink, double x, double y, double z, double r, double tall, double t, int seed, int low, int high, double alpha) {
        int n = Math.max(14, (int) Math.round(34 * fine)) / 2 * 2;
        double[] up = {0.0, 0.16, 0.42, 0.72, 1.0};
        double[] seen = {0.0, 0.85, 1.0, 0.7, 0.0};
        double[] tops = new double[n + 1];
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            double slow = 0.5 + 0.5 * FireMesh.noise(Math.cos(a) * 1.7, t * 1.3, Math.sin(a) * 1.7, seed);
            double beat = 0.5 + 0.5 * Math.sin(t * (6.0 + 3.0 * FireMesh.rand(seed, i)) + i * 2.4);
            slow = Math.max(0.0, Math.min(1.0, 0.5 + (slow - 0.5) * 1.7));
            tops[i] = tall * (i % 2 == 0 ? 0.26 + 0.74 * slow * (0.7 + 0.3 * beat) : 0.1 + 0.26 * slow); // a tongue, and the low between two
        }
        tops[n] = tops[0];
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < 4; k++) {
                sheet(sink, x, y, z, r, tall, t, i, i + 1, n, tops, up, k, FireMesh.argb(alpha * seen[k], FireMesh.mix(low, high, up[k])),
                    FireMesh.argb(alpha * seen[k + 1], FireMesh.mix(low, high, up[k + 1])));
            }
        }
    }

    private static void sheet(FireMesh.Sink sink, double x, double y, double z, double r, double tall, double t, int i, int j, int n, double[] tops, double[] up, int k, int c0, int c1) {
        double[] p = new double[12];
        int[] who = {i, i, j, j};
        int[] row = {k, k + 1, k + 1, k};
        for (int q = 0; q < 4; q++) {
            double h = tops[who[q]] * up[row[q]];
            double share = h / tall;
            double a = 2 * Math.PI * (who[q] % n) / n + 0.28 * share * Math.sin(t * 2.1 + share * 4.0) + 0.3 * share;
            double out = r * (0.92 + 0.16 * Math.sin(Math.PI * Math.min(1.0, share * 2.2)) - 0.42 * share);
            p[q * 3] = x + Math.cos(a) * out;
            p[q * 3 + 1] = y + h;
            p[q * 3 + 2] = z + Math.sin(a) * out;
        }
        FireMesh.quad(sink, p[0], p[1], p[2], c0, p[3], p[4], p[5], c1, p[6], p[7], p[8], c1, p[9], p[10], p[11], c0);
    }
}
