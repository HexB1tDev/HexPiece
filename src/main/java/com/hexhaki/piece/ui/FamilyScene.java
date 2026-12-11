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
package com.hexhaki.piece.ui;

/**
 * 4.2.0: a family's moment on the screen (pure; client/family/FamilyClient draws it in game, tools/preview/UiPreview renders it): the
 * night together, faded to black and kept so (the owner's family system, HexGhoul's: nothing is shown, the night passes), a moonlit
 * sky, "Later that night...", and the morning back; a birth, a warm glow and a beating heart, "Some time later...", who was born.
 */
public final class FamilyScene {
    public static final int NIGHT = 0;
    public static final int BIRTH = 1;
    /** Seconds: the fade in, when the words come and go, the fade out, the whole. */
    static final double IN = 1.4;
    static final double WORDS = 1.3;
    static final double WORDS_OUT = 5.2;
    static final double OUT = 5.8;

    /** The birth's glow, the moon's halo: how many soft rings. */
    static final int GLOW_RINGS = 16;
    static final int HALO_RINGS = 6;
    static final int HALO = 0x0EC8D8FF;

    private FamilyScene() {
    }

    /** {@code a} to {@code b} by {@code t}, each channel (opaque). */
    static int mix(int a, int b, float t) {
        int out = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int ca = a >> shift & 0xFF;
            int cb = b >> shift & 0xFF;
            out |= Math.round(ca + (cb - ca) * t) << shift;
        }
        return out;
    }

    /** {@code top} (with its alpha) laid over the opaque {@code under}. */
    static int over(int under, int top) {
        return mix(under, top | 0xFF000000, (top >>> 24) / 255.0F);
    }

    /** How long a scene of {@code kind} lasts (seconds). */
    public static double length(int kind) {
        return kind == BIRTH ? 7.6 : 7.2;
    }

    static double smooth(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return t * t * (3.0 - 2.0 * t);
    }

    static int alpha(int argb, double a) {
        int base = argb >>> 24;
        return (int) Math.round(base * Math.max(0.0, Math.min(1.0, a))) << 24 | argb & 0xFFFFFF;
    }

    /** How dark the screen is {@code seconds} in (0..1). */
    public static double dark(int kind, double seconds) {
        double end = length(kind);
        return smooth(seconds / IN) * (1.0 - smooth((seconds - OUT) / (end - OUT)));
    }

    public static void draw(UiCanvas c, int w, int h, int kind, String title, String line, double seconds) {
        double dark = dark(kind, seconds);
        if (dark <= 0.002) {
            return;
        }
        if (kind == BIRTH) {
            c.gradient(0, 0, w, h, alpha(0xFF1A0A10, dark), alpha(0xFF2E1018, dark));
            // a warm glow behind the heart
            for (int ring = GLOW_RINGS; ring >= 1; ring--) {
                float r = h * 0.42F * ring / GLOW_RINGS;
                PirateUi.circle(c, w / 2.0F, h * 0.36F, r, alpha(0x0CE07A88, dark));
            }
            double beat = Math.pow(Math.max(0.0, Math.sin(seconds * 5.2)), 6.0);
            float size = h * 0.055F * (float) (1.0 + 0.16 * beat);
            SeaTalkView.heart(c, w / 2.0F, h * 0.36F, size, alpha(0xFFD8405A, dark * smooth((seconds - 0.6) / 0.8)));
        } else {
            c.gradient(0, 0, w, h, alpha(0xFF04060E, dark), alpha(0xFF0B1426, dark));
            // the stars, twinkling, and the moon
            java.util.Random stars = new java.util.Random(7L);
            double lit = dark * smooth((seconds - 0.8) / 1.2);
            for (int i = 0; i < 60; i++) {
                int sx = stars.nextInt(Math.max(1, w));
                int sy = stars.nextInt(Math.max(1, h * 2 / 3));
                double twinkle = 0.45 + 0.55 * Math.sin(seconds * (1.5 + stars.nextDouble() * 2.5) + i);
                c.fill(sx, sy, sx + 1, sy + 1, alpha(0xFFE8EEFF, lit * Math.max(0.15, twinkle)));
            }
            float mx = w * 0.74F;
            float my = h * 0.22F;
            float mr = Math.max(6.0F, h * 0.05F);
            // its soft halo, ring over ring; the crescent cut with the very colour of the sky and halo behind it
            int behind = mix(0xFF04060E, 0xFF0B1426, my / Math.max(1.0F, h));
            for (int ring = HALO_RINGS; ring >= 1; ring--) {
                PirateUi.circle(c, mx, my, mr * (1.0F + 1.6F * ring / HALO_RINGS), alpha(HALO, lit));
                behind = over(behind, HALO);
            }
            PirateUi.circle(c, mx, my, mr, alpha(0xFFF2EBD0, lit));
            PirateUi.circle(c, mx + mr * 0.42F, my - mr * 0.18F, mr * 0.86F, alpha(behind, lit));
        }
        double words = smooth((seconds - WORDS) / 0.8) * (1.0 - smooth((seconds - WORDS_OUT) / 0.6)) * dark;
        if (words > 0.04 && title != null && !title.isEmpty()) {
            float factor = 2.0F;
            int tw = Math.round(c.width(title) * factor);
            c.bigText(title, w / 2 - tw / 2, Math.round(h * (kind == BIRTH ? 0.52F : 0.44F)), alpha(0xFFF4E8D0, words), true, factor);
        }
        double under = smooth((seconds - WORDS - 0.6) / 0.8) * (1.0 - smooth((seconds - WORDS_OUT) / 0.6)) * dark;
        if (under > 0.04 && line != null && !line.isEmpty()) {
            c.centered(line, w / 2, Math.round(h * (kind == BIRTH ? 0.52F : 0.44F)) + 26, alpha(kind == BIRTH ? 0xFFF0C4CC : 0xFFB8C4DC, under),
                true);
        }
    }
}
