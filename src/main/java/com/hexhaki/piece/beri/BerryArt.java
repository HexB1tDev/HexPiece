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
package com.hexhaki.piece.beri;

import static com.hexhaki.piece.matter.Matter.clamp;
import static com.hexhaki.piece.matter.Matter.ease;
import static com.hexhaki.piece.matter.Matter.rnd;
import static com.hexhaki.piece.matter.Matter.smooth;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.matter.Matter;

/**
 * The air round the Beri Beri no Mi's balls, in the blue of its berries: the pop as the body comes apart, the rush behind a ball shot out,
 * the knock where one lands and the clap of all of them slamming back together (matter/Matter; pure: client/beri/BeriFx draws it, eye-centred).
 */
public final class BerryArt {
    private BerryArt() {
    }

    private static final Matter AIR = new Matter(0x0E1650, 0x1C2F86, 0x2F4FC0, 0x4B78E4, 0x72A4F6, 0x9FCBFD, 0xC8E5FF, 0xEAF6FF, 0xFFFFFF);

    /** A flare drawn a little toward the eye, so that the ground does not cut it off. */
    private static void glow(FireMesh.Sink sink, double x, double y, double z, double size, double tone, double alpha) {
        double far = Math.sqrt(x * x + y * y + z * z);
        double k = far < 0.01 ? 1.0 : Math.max(0.35, 1.0 - size * 0.9 / far);
        AIR.flare(sink, x * k, y * k, z * k, size * k, tone, alpha);
    }

    public static final double POP_LIFE = 11.0;

    /** The body coming apart (or together elsewhere) about its middle at (x, y, z), {@code size} 1 the whole of it. */
    public static void pop(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        double u = age / POP_LIFE;
        if (age < 0.0 || u >= 1.0) {
            return;
        }
        double out = ease(u);
        double fade = 1.0 - smooth(u);
        glow(sink, x, y, z, 1.3 * size, 6.6, 0.9 * (1.0 - smooth(age / 4.0)));
        AIR.front(sink, x, y, z, 0.1, 0.99, 0.08, (0.3 + 1.35 * out) * size, 0.3 * size, 0.3, fade, age, seed);
        AIR.front(sink, x, y, z, Math.cos(seed), 0.35, Math.sin(seed), (0.25 + 1.0 * out) * size, 0.24 * size, 0.3, 0.8 * fade, age, seed + 1);
        AIR.sparks(sink, x, y, z, 14, 1.7 * size, 0.9, age, POP_LIFE, 0.07, seed + 2);
    }

    /** The rush of air behind a ball at (x, y, z), {@code radius} round, flying along the unit way (ux, uy, uz) for {@code flown} blocks so far. */
    public static void rush(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double flown, double strong, double time, int seed) {
        double back = Math.min(1.9, flown);
        double alpha = strong * clamp((Math.sqrt(x * x + y * y + z * z) - 1.2) / 3.0); // clear of an eye it leaves
        if (back < 0.1 || alpha < 0.03) {
            return;
        }
        for (int i = 0; i < 4; i++) {
            double turn = i * Math.PI * 0.5 + seed + time * 0.25;
            double side = Math.cos(turn) * radius * 0.75;
            double up = Math.sin(turn) * radius * 0.75;
            double l = Math.max(1.0E-4, Math.hypot(ux, uz));
            double ox = -uz / l * side - ux * uy / l * up;
            double oy = l * up;
            double oz = ux / l * side - uz * uy / l * up;
            double far = back * (0.55 + 0.45 * rnd(seed, i));
            AIR.streak(sink, x + ox * 0.5 - ux * far, y + oy * 0.5 - uy * far, z + oz * 0.5 - uz * far, x + ox, y + oy, z + oz, radius * 0.42, 5.4, 0.75 * alpha);
        }
        for (int k = 0; k < 2; k++) {
            double beat = (time * 0.32 + k * 0.5) % 1.0;
            double far = back * beat;
            AIR.front(sink, x - ux * far, y - uy * far, z - uz * far, ux, uy, uz, radius * (1.0 + 1.1 * beat), radius * 0.9, 0.9, alpha * 0.8 * (1.0 - beat) * smooth(beat * 6.0), time, seed + k);
        }
    }

    public static final double KNOCK_LIFE = 10.0;

    /** A ball landing on somebody at (x, y, z), flying along the unit way (ux, uy, uz). */
    public static void knock(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double age, int seed) {
        double u = age / KNOCK_LIFE;
        if (age < 0.0 || u >= 1.0) {
            return;
        }
        double fade = 1.0 - smooth(u);
        glow(sink, x, y, z, 0.85 * size, 7.4, 1.0 - smooth(age / 3.5));
        AIR.front(sink, x, y, z, ux, uy, uz, (0.15 + 0.75 * ease(u)) * size, 0.24 * size, 0.8, fade, age, seed);
        AIR.front(sink, x + ux * 0.12, y + uy * 0.12, z + uz * 0.12, ux, uy, uz, (0.1 + 0.42 * ease(u * 1.2)) * size, 0.18 * size, 0.8, 0.8 * fade, age, seed + 1);
        AIR.sparks(sink, x, y, z, 8, 0.95 * size, 1.0, age, KNOCK_LIFE, 0.065, seed + 2);
    }

    public static final double CLAP_LIFE = 15.0;
    /** How far the clap throws whoever is round it. */
    public static final double CLAP_REACH = 3.6;

    /** Every ball slamming back together about the feet (x, y, z): a ring of air thrown out to {@link #CLAP_REACH}, a dome of it over that. */
    public static void clap(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        double u = age / CLAP_LIFE;
        if (age < 0.0 || u >= 1.0) {
            return;
        }
        double out = ease(u * 1.15);
        double fade = 1.0 - smooth(u);
        double my = y + 1.0;
        glow(sink, x, my, z, 2.3, 7.2, 1.0 - smooth(age / 4.5));
        AIR.front(sink, x, my, z, 0.0, 1.0, 0.0, 0.4 + (CLAP_REACH - 0.6) * out, 0.75, 0.35, fade, age, seed);
        AIR.front(sink, x, y + 0.25, z, 0.0, 1.0, 0.0, 0.3 + (CLAP_REACH - 0.4) * ease(u), 0.55, 0.5, 0.75 * fade, age, seed + 1);
        AIR.front(sink, x, my, z, 0.35, 0.6, -0.7, 0.3 + (CLAP_REACH - 1.4) * out, 0.5, 0.35, 0.7 * fade, age, seed + 2);
        AIR.bubble(sink, x, y, z, 0.6 + (CLAP_REACH - 0.7) * out, 0.0, 0.5 * (1.0 - smooth(age / 9.0)), 0.0, clamp(u * 1.2 - 0.2), age * 2.0, seed);
        AIR.sparks(sink, x, my, z, 24, CLAP_REACH, 0.6, age, CLAP_LIFE, 0.1, seed + 3);
    }
}
