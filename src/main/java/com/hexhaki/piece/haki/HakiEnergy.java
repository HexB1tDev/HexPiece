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

import com.hexhaki.piece.progress.ProgressRules;

/**
 * The Energy every Haki burns, in numbers (pure, tested; server/EnergyServer spends it, client/EnergyBar shows it): one pool, as deep as
 * Stamina's points make it (progress/ProgressRules.energy). While a Haki is on it burns by the second, less with that Haki's own points;
 * a while after the last of them is let go it fills again, a share of the pool a second, so a deeper pool never takes longer to fill.
 */
public final class HakiEnergy {
    /** What Armament burns a second, what Ryou (or the Conqueror's infusion) does over it, and what Visual Haki does while it is on. */
    public static final double COAT = 2.5;
    public static final double RYOU = 4.5;
    public static final double VISUAL = 4.0;
    /** What a blow slipped costs, and a shot caught in the air. */
    public static final double DODGE = 6.0;
    /** The share of the pool that comes back a second, and how long after the last spending it begins (ticks). */
    public static final double REFILL = 0.03;
    public static final int REST = 20;
    /** WiFi Haki's hold: the share of the whole pool it takes, twice a second. */
    public static final double WIFI = 0.03;
    /** Below this a Haki lets go, and none comes on. */
    public static final double LEAST = 1.0;

    private HakiEnergy() {
    }

    /** What the coat burns a second with {@code points} in Armament. */
    public static double coat(boolean ryou, int points) {
        return (ryou ? RYOU : COAT) * ProgressRules.armamentDrain(points);
    }

    /** What Visual Haki burns a second with {@code points} in it. */
    public static double visual(int points) {
        return VISUAL * ProgressRules.visualDrain(points);
    }

    /** What a blow slipped costs with {@code points} in Visual. */
    public static double dodge(int points) {
        return DODGE * ProgressRules.visualDrain(points);
    }

    /** What comes back a second to a pool of {@code most}. */
    public static double refill(double most) {
        return most * REFILL;
    }

    /** How long (seconds) a full pool of {@code most} lasts at {@code burn} a second. */
    public static double lasts(double most, double burn) {
        return burn <= 0.0 ? Double.POSITIVE_INFINITY : most / burn;
    }
}
