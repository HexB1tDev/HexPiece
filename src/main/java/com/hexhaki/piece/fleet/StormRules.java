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
 * A thunderstorm at sea (pure; server/SeaStorms works it, client/fleet/SeaSway rocks the view with it, FleetTests.storms). While it
 * thunders, a ship a player is actively sailing draws lightning: about once every {@link #EVERY} ticks a roll of {@link #BOLT}, a bolt
 * coming down on the sea {@link #NEAR} to {@link #FAR} blocks from her, or, {@link #HIT} of the time, on her own deck: her hull takes
 * {@link #HIT_HULL} of its whole, the strike's crack is heard and everyone aboard is thrown about ({@link #HIT_SHAKE} degrees). A ship at
 * anchor, or one whose owner is away from the game, draws none. Rain and thunder also roll the view aboard any ship under way
 * ({@link #roll}).
 */
public final class StormRules {
    /** How often a ship under sail in a thunderstorm is a chance for a bolt (ticks), the chance, and how many of those strike her. */
    public static final int EVERY = 20;
    public static final double BOLT = 0.08;
    public static final double HIT = 0.28;
    /** Her hull's share a strike takes, and the throw it gives those aboard (degrees, ticks). */
    public static final double HIT_HULL = 0.04;
    public static final float HIT_SHAKE = 3.2F;
    public static final int HIT_SHAKE_TICKS = 22;
    /** A bolt into the sea near her: how near and how far (blocks), and the throw its blast gives those aboard at its nearest. */
    public static final double NEAR = 12.0;
    public static final double FAR = 40.0;
    public static final float NEAR_SHAKE = 1.4F;
    /** The roll of the view aboard a ship at sea (degrees at its most): in rain, in a thunderstorm, more with her way. */
    public static final double RAIN_ROLL = 0.7;
    public static final double THUNDER_ROLL = 1.8;
    /** The roll of the view in a whirlpool at its eye (degrees). */
    public static final double WHIRL_ROLL = 3.2;

    private StormRules() {
    }

    /** Where a bolt near her comes down, by two rolls in [0, 1): {dx, dz} from her middle. */
    public static double[] near(double roll, double roll2) {
        double a = roll * Math.PI * 2.0;
        double d = NEAR + (FAR - NEAR) * roll2;
        return new double[] {Math.cos(a) * d, Math.sin(a) * d};
    }

    /** The throw a bolt into the sea {@code distance} blocks off gives those aboard (degrees). */
    public static float nearShake(double distance) {
        double share = Math.max(0.0, Math.min(1.0, (FAR + 8.0 - distance) / (FAR + 8.0 - NEAR)));
        return (float) (NEAR_SHAKE * share);
    }

    /**
     * The view's roll aboard a ship (degrees) at {@code t} ticks: {@code storm} 0 (fair) to 0.5 (rain) to 1 (thunder), {@code way} her
     * share of her full speed (0 to 1), {@code whirl} how deep in a whirlpool she is (0 to 1, by its strength): a slow swell's roll,
     * with a quicker one over it in a whirlpool.
     */
    public static double roll(double t, double storm, double way, double whirl) {
        double weather = storm <= 0.5 ? RAIN_ROLL * storm * 2.0 : RAIN_ROLL + (THUNDER_ROLL - RAIN_ROLL) * (storm - 0.5) * 2.0;
        double swell = weather * (0.6 + 0.4 * Math.max(0.0, Math.min(1.0, way)));
        double w = Math.max(0.0, Math.min(1.0, whirl));
        return swell * (Math.sin(t * 0.071) * 0.7 + Math.sin(t * 0.163 + 1.3) * 0.3)
            + WHIRL_ROLL * w * (Math.sin(t * 0.21 + 0.4) * 0.65 + Math.sin(t * 0.47) * 0.35);
    }

    /** The view's pitch aboard (degrees), as {@link #roll}: the bow rising and falling on the swell. */
    public static double pitch(double t, double storm, double way, double whirl) {
        double weather = storm <= 0.5 ? RAIN_ROLL * storm * 2.0 : RAIN_ROLL + (THUNDER_ROLL - RAIN_ROLL) * (storm - 0.5) * 2.0;
        double swell = weather * 0.45 * (0.6 + 0.4 * Math.max(0.0, Math.min(1.0, way)));
        return swell * Math.sin(t * 0.053 + 2.1) + WHIRL_ROLL * 0.3 * Math.max(0.0, Math.min(1.0, whirl)) * Math.sin(t * 0.29 + 0.9);
    }
}
