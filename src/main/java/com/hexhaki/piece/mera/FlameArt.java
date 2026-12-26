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
package com.hexhaki.piece.mera;

import com.hexhaki.piece.blackleg.LegFire;
import com.hexhaki.piece.dragon.FireMesh;

/**
 * Black Leg's fire for whatever else burns (grilled mochi, an overheated string, a rocket's flame): the same tongues as blackleg/LegFire's,
 * dragon/FireMesh's banded puffs in the same colours, but along any way and as long as they are asked for. One fire for the whole mod: a
 * flame is never a ribbon or a tube. Pure; every position is eye-relative.
 */
public final class FlameArt {
    private FlameArt() {
    }

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double smooth(double t) {
        double u = clamp(t);
        return u * u * (3.0 - 2.0 * u);
    }

    /** The colour of fire at {@code heat}: 1 white-hot, down through yellow, orange and red to the deep red it goes out in at 0. */
    public static int burn(double heat) {
        double at = clamp(heat) * (FireMesh.BAND.length - 1.001);
        int i = (int) at;
        return FireMesh.mix(FireMesh.BAND[i], FireMesh.BAND[i + 1], at - i);
    }

    /** How hot a puff is for fire burning at {@code heat} (1 at its full, 0 spent). */
    private static double heart(double heat) {
        return 0.4 + 0.42 * clamp(heat);
    }

    /**
     * A tongue of fire from ({@code x}, {@code y}, {@code z}) along ({@code dx}, {@code dy}, {@code dz}), {@code length} long and
     * {@code width} across: two of Black Leg's flames climbing it one after the other, each torn at its outline, smaller and redder the
     * farther it is, and gone at its end. {@code heat} 1 at its full, 0 spent.
     */
    public static void lick(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double length, double width, double alpha, double heat, double time,
        int seed) {
        double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (alpha < 0.02 || length < 0.02 || width < 0.004 || dl < 1.0E-6) {
            return;
        }
        double ux = dx / dl;
        double uy = dy / dl;
        double uz = dz / dl;
        double hot = heart(heat);
        // (one flame of it where it is seen small, as most of a crowd of them are)
        double seenAt = Math.sqrt(x * x + y * y + z * z);
        int flames = Math.max(width, length * 0.34) * FireMesh.quality > seenAt * 0.09 ? 2 : 1;
        for (int k = 0; k < flames; k++) {
            double phase = time / LegFire.CYCLE + FireMesh.rand(seed, 3) + 0.5 * k;
            phase -= Math.floor(phase);
            double far = length * (0.2 + 0.6 * phase);
            double radius = Math.max(width * 0.5, length * 0.17) * (1.0 - 0.5 * phase);
            double seen = alpha * smooth(phase / 0.15) * (1.0 - smooth((phase - 0.55) / 0.45));
            // (many burn at once: only a tongue that fills the view is made of the finest pieces)
            double quality = FireMesh.quality;
            FireMesh.quality = quality * 0.55;
            FireMesh.puff(sink, x + ux * far, y + uy * far, z + uz * far, radius, ux, uy, uz, 1.0, 0.8, hot - 0.42 * phase * hot, 0.45, true, seen, time, seed + k * 13);
            FireMesh.quality = quality;
        }
    }

    /** A mass of fire at (x, y, z), {@code radius} across, burning at {@code heat}; it thins away as it is {@code torn} (0 whole, 1 gone). */
    public static void ball(FireMesh.Sink sink, double x, double y, double z, double radius, double heat, double torn, double alpha, double time, int seed) {
        FireMesh.puff(sink, x, y, z, radius, 0.0, 1.0, 0.0, 0.4, 0.8, heart(heat), 0.45, true, alpha * (1.0 - smooth(torn)), time, seed);
    }
}
