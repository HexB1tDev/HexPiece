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
 * 5.1.0 (the owner's pack prompt: "Send short title/subtitle alerts only to the current onboard audience. Trigger on transitions:
 * 'Repairs needed' ..., 'Taking on water' ..., and 'Ship sinking' when sinking begins. Prioritize sinking over lesser warnings. Use
 * severity, hysteresis, deduplication ... A new boarder may receive the active critical alert once"): a ship's hull as the HUD warns of
 * it (pure: client/fleet/HullBar shows it; FleetTests).
 */
public final class HullAlerts {
    /** The levels: all well, repairs needed (under half), taking on water (under a quarter), sinking. */
    public static final int FINE = 0;
    public static final int REPAIRS = 1;
    public static final int WATER = 2;
    public static final int SINKING = 3;
    /** Where each warning starts (hull fraction), and how far above it the hull must climb back before it can warn again. */
    public static final double REPAIRS_BELOW = 0.5;
    public static final double WATER_BELOW = 0.25;
    public static final double HYSTERESIS = 0.1;

    private HullAlerts() {
    }

    /** Her level now, from her hull ({@code fraction} 0 to 1), whether she is sinking, and her level before (for the hysteresis). */
    public static int level(double fraction, boolean sinking, int before) {
        if (sinking) {
            return SINKING;
        }
        if (fraction < WATER_BELOW || before >= WATER && fraction < WATER_BELOW + HYSTERESIS) {
            return WATER;
        }
        if (fraction < REPAIRS_BELOW || before >= REPAIRS && fraction < REPAIRS_BELOW + HYSTERESIS) {
            return REPAIRS;
        }
        return FINE;
    }

    /** The warning to show on going from {@code before} to {@code now} (null: none: only a worse level warns). */
    public static String alert(int before, int now) {
        return now > before ? text(now) : null;
    }

    /** A level's warning, and its line under it. */
    public static String text(int level) {
        return switch (level) {
            case REPAIRS -> "Repairs needed";
            case WATER -> "Taking on water";
            case SINKING -> "Ship sinking";
            default -> null;
        };
    }

    public static String subtitle(int level) {
        return switch (level) {
            case REPAIRS -> "Sneak + use planks, or mend her with the hammer"; // 5.4.1: both ways
            case WATER -> "Patch her now, or she goes down";
            case SINKING -> "Abandon ship!";
            default -> null;
        };
    }

    /** Whether a new boarder is told her level at once (only a critical one: taking on water, or sinking). */
    public static boolean critical(int level) {
        return level >= WATER;
    }

    /** The strip's colour for her hull: green, through yellow, to red. */
    public static int colour(double fraction) {
        double f = Math.max(0.0, Math.min(1.0, fraction));
        int r = f > 0.5 ? (int) Math.round(255 * (1.0 - f) * 2.0) : 255;
        int g = f < 0.5 ? (int) Math.round(255 * f * 2.0) : 230;
        return 0xFF000000 | Math.min(255, r) << 16 | Math.min(255, g) << 8 | 0x30;
    }
}
