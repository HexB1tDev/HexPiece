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
package com.hexhaki.piece.find;

import com.hexhaki.piece.ancient.AncientGun;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * The numbers of the sea's four small finds: the Seastone Cuffs and the Impact Dial (legendary), the Vivre Card and the Eternal Pose (rare).
 * Each is a trick or a help and none of them plain damage: the cuffs take a fruit away for a few breaths, the dial gives a blow back to
 * whoever is in front of it, the card and the pose show the way. Pure.
 */
public final class FindRules {
    public static final String CUFFS = "seastone_cuffs";
    public static final String DIAL = "impact_dial";
    public static final String CARD = "vivre_card";
    public static final String POSE = "eternal_pose";

    // ------------------------------------------------------------------------------------------------------ the Seastone Cuffs
    /** How near somebody has to be to be bound (blocks, body to body), how long they are (ticks), and from the binding until they can be again. */
    public static final double REACH = 3.5;
    public static final int BOUND = 140;
    public static final int FREE = 1200;
    /** From one binding to the next by the same hands (ticks): one pair or five in the pack, they rest together. */
    public static final int CUFFS_REST = 1500;

    // ------------------------------------------------------------------------------------------------------ the Impact Dial
    /** How long it is held up to a blow (ticks), and how long it rests if none came. */
    public static final int GUARD = 24;
    public static final int MISSED = 120;
    /** The most of a blow it keeps (health points), and for how long (ticks). */
    public static final double MOST = 30.0;
    public static final int KEEPS = 1200;
    /** From the hand's thrust to the blast (ticks), and how long it rests once it has given one back. */
    public static final int THRUST = 3;
    public static final int DIAL_REST = 400;
    /** The blast: how far it goes (blocks), how wide (the cosine of half its cone), and its shove from the least blow to the greatest. */
    public static final double BLAST = 7.0;
    public static final double CONE = 0.72;
    public static final double SHOVE = 1.1;
    public static final double SHOVE_MOST = 2.4;

    // ------------------------------------------------------------------------------------------------------ the Vivre Card
    /** Into how many pieces a sheet is torn, one for each friend of a crew of five. */
    public static final int PIECES = 4;
    /** How often a piece asks where its maker is (ticks), and under how much of their health it burns. */
    public static final int ASKS = 20;
    public static final double BURNS = 0.35;

    // ------------------------------------------------------------------------------------------------------ the Eternal Pose
    /** Steering for the island a pose is set to, the trade wind rises this many times as fast; never higher. */
    public static final double WIND = 2.0;
    /** The most a ship's bow may be off that island for it (degrees). */
    public static final double COURSE = 25.0;

    /** Both have sixteen pictures, turning clockwise from straight ahead. */
    public static final int FRAMES = 16;

    // ------------------------------------------------------------------------------------------------------ found
    /** How often in a thousand a rare one and a legendary one lies in a great hoard: a vault's share, a beast's chest, a warlord's, a fleet's. */
    private static final int[][] HOARDS = {{60, 22}, {60, 25}, {40, 12}, {50, 15}};
    /** ... and in a chest of the open sea, from the commonest to the mythical (fleet/ChestArt). */
    private static final int[][] CHESTS = {{0, 0}, {2, 0}, {8, 0}, {20, 3}, {40, 8}};

    private FindRules() {
    }

    /** What of the four lies in {@code lair}'s hoard this time, seldom any: each is drawn for by itself. */
    public static List<String> found(AncientGun.Lair lair, IntUnaryOperator rand) {
        return found(HOARDS[lair.ordinal()], rand);
    }

    /** What of the four lies in a chest of {@code rank} (fleet/ChestArt) out of the sea. */
    public static List<String> found(int rank, IntUnaryOperator rand) {
        return found(CHESTS[Math.max(0, Math.min(CHESTS.length - 1, rank))], rand);
    }

    private static List<String> found(int[] odds, IntUnaryOperator rand) {
        List<String> out = new ArrayList<>(0);
        String[] all = {CARD, POSE, CUFFS, DIAL};
        for (int i = 0; i < all.length; i++) {
            if (odds[i / 2] > 0 && rand.applyAsInt(1000) < odds[i / 2]) {
                out.add(all[i]);
            }
        }
        return out;
    }

    /** What a dial keeps of a blow of {@code amount}. */
    public static double kept(double amount) {
        return Math.max(0.0, Math.min(MOST, amount));
    }

    /** How hard the blast of a kept {@code blow} shoves whoever is {@code far} blocks off (blocks a tick). */
    public static double shove(double blow, double far) {
        double full = SHOVE + (SHOVE_MOST - SHOVE) * kept(blow) / MOST;
        return full * (1.0 - 0.45 * Math.max(0.0, Math.min(1.0, far / BLAST)));
    }

    /** Whether something ({@code dx}, {@code dy}, {@code dz}) from the dial, {@code wide} to its side, is in the blast along the unit way (ux, uy, uz). */
    public static boolean struck(double dx, double dy, double dz, double wide, double ux, double uy, double uz) {
        double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (far > BLAST + wide) {
            return false;
        }
        double along = dx * ux + dy * uy + dz * uz;
        if (along <= 0.0) {
            return far <= wide + 0.6; // against the dial itself
        }
        double off = Math.sqrt(Math.max(0.0, far * far - along * along));
        return off <= wide + 0.35 + along * Math.sqrt(1.0 - CONE * CONE) / CONE;
    }

    /** The picture (0 to 15) of a needle that points ({@code dx}, {@code dz}) away for somebody who looks along {@code yaw} (the game's degrees). */
    public static int frame(double dx, double dz, double yaw) {
        double to = Math.toDegrees(Math.atan2(-dx, dz)); // the yaw one would look along to see it
        return Math.floorMod((int) Math.round((to - yaw) * FRAMES / 360.0), FRAMES);
    }

    /** ... of a needle with nothing to point at, {@code ticks} into its turning. */
    public static int lost(long ticks) {
        return (int) Math.floorMod(ticks / 3L, (long) FRAMES);
    }

    /** Whether a bow along {@code yaw} (the game's degrees) steers for what is ({@code dx}, {@code dz}) away. */
    public static boolean steers(double dx, double dz, double yaw) {
        double off = Math.toDegrees(Math.atan2(-dx, dz)) - yaw;
        off -= 360.0 * Math.floor((off + 180.0) / 360.0);
        return Math.abs(off) <= COURSE;
    }

    /**
     * What a piece is told of where its maker is ({@code at}, one of the two ways): the nearer, the closer it is told, and never the very
     * block, so that nobody reads more off it than which way to go.
     */
    public static int told(double at, double far) {
        int step = far > 256.0 ? 32 : far > 64.0 ? 8 : 2;
        return (int) Math.floor(at / step) * step + step / 2;
    }
}
