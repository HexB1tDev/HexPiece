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

import com.hexhaki.piece.treasure.TreasureRules;
import com.hexhaki.piece.world.IslandField;

/**
 * The trade wind: out on the open sea a ship under full sail that holds her course gathers up to {@link #MOST} times her way, so that the
 * long passages between the seas take minutes, not hours. Near land, near anyone she fights or who would fight her, in a whirlpool's reach
 * and with her helm hard over she sails as she always has: a harbour, a landing and a sea battle are as they were, and no ship runs out of
 * a fight on the wind. Pure: fleet/FleetShip asks once a second whether the sea about her is {@link #open}, and steps the wind every tick.
 */
public final class TradeWind {
    /** Her way under it at the most, of her full sail's (0.36 blocks a tick, 7.2 a second, for the working rig). */
    public static final double MOST = 3.0;
    /** From none of it to all of it in so many ticks. */
    public static final int RISES = 240;
    /** The helm further over than this spills it, all of it in {@link #SPILLS} ticks. */
    public static final double HELM = 0.5;
    public static final int SPILLS = 100;
    /** It blows this far off every island's coast and beyond (blocks). */
    public static final double OFFING = 140.0;
    /** No wind while a ship that is or would be her foe lies this near, any other's this near her side, or a beast this near (blocks). */
    public static final double FOE = 176.0;
    public static final double OTHER = 40.0;
    public static final double BEAST = 128.0;
    /** No wind this near a whirlpool's middle, and none this long after she was hit or a gun of hers was fired (ticks). */
    public static final double WHIRL = 130.0;
    public static final int FOUGHT = 300;
    /** How far ahead of her the sea must be clear (blocks): she comes down from her fastest to full sail within the nearest. */
    public static final double[] CLEAR = {26.0, 38.0, 50.0};
    /** How often she looks about her (ticks). */
    public static final int EVERY = 20;

    private TradeWind() {
    }

    /** Whether (x, z) of the world of {@code seed} is the open sea: {@link #OFFING} off every coast. */
    public static boolean open(double x, double z, long seed) {
        for (double[] is : TreasureRules.islands(x, z, seed)) {
            if (Math.hypot(x - is[0], z - is[1]) < IslandField.coast(is, Math.atan2(z - is[1], x - is[0])) + OFFING) {
                return false;
            }
        }
        return true;
    }

    /**
     * The wind in her sails a tick later (1: none, her full sail's way; {@link #MOST}: all of it): it dies at once where it does not
     * {@code blow} or her sails are not all set, spills with the helm ({@code rudder}, -1 to 1) hard over, and else rises.
     */
    public static double step(double wind, boolean blows, int sails, double rudder) {
        return step(wind, blows, sails, rudder, 1.0);
    }

    /** ... rising {@code times} as fast, no higher and no slower to spill (an Eternal Pose at her helm: server/FindsServer.wind). */
    public static double step(double wind, boolean blows, int sails, double rudder, double times) {
        if (!blows || sails < ShipMotion.SAILS_MAX) {
            return 1.0;
        }
        double by = Math.abs(rudder) > HELM ? -(MOST - 1.0) / SPILLS : (MOST - 1.0) / RISES * times;
        return Math.max(1.0, Math.min(MOST, wind + by));
    }

    /** How much of it is in her sails, 0 to 1, from her way {@code speed} (blocks a tick) and her own full sail's {@code full}: what a client is shown. */
    public static double shown(double speed, double full) {
        return Math.max(0.0, Math.min(1.0, (speed / full - 1.0) / (MOST - 1.0)));
    }
}
