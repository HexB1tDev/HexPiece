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
package com.hexhaki.piece.buster;

import com.hexhaki.piece.ancient.AncientGun;
import com.hexhaki.piece.fleet.FleetShot;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * The Buster Call, pure: how long its siren sounds and its guns fire, where round the people of an island its shells come down, how a shell
 * falls, where its two warships lie, and how rarely the Golden Den Den Mushi that calls it is found.
 *
 * <p>An island is 460 to 1500 blocks across and a ship's gun carries 150, so the ships fire over the horizon: what their guns send up is lost to
 * sight, and what comes down does so round everyone who is on the island, wherever that is. No shell ever breaks a block, so whoever stands
 * under a roof is safe from it.
 */
public final class BusterRules {
    public static final String ITEM = "golden_den_den_mushi";

    /** The siren first, for whoever wants to run; the guns after it; then the ships stand out to sea, and are gone (ticks after the call). */
    public static final int OPENS = 300;
    public static final int FIRES = 600;
    public static final int CLOSES = OPENS + FIRES;
    public static final int GONE = CLOSES + 200;
    /** Every so often the siren sounds again until the guns open. */
    public static final int SIREN_EVERY = 60;
    /** Every so often everybody on the island is told anew to run for their life; and how long at the most one takes to understand. */
    public static final int ALARM_EVERY = 40;
    public static final int TAKES_IN = 24;

    public static final int SHIPS = 2;
    /** Aboard each: one at her helm, the others at her guns. */
    public static final int CREW = 4;
    /** The ships' size (fleet/SeaShips.hull). */
    public static final int TIER = 3;
    /** A gun of theirs is loaded again after this. */
    public static final int RELOAD = 22;
    /** How long what a gun of theirs sends up is seen. */
    public static final int CLIMBS = 34;
    /** And how fast it goes. */
    public static final double CHARGE = 3.0;

    /** How far off the coast they lie, at the least; each step further where there is no room; how many of them; how far apart along the shore. */
    public static final double OFF = 40.0;
    public static final double STEP = 14.0;
    public static final int STEPS = 12;
    public static final double APART = 150.0;
    /** How far along the shore they come up before they heave to. */
    public static final double RUN = 48.0;

    /** Whoever is this near one another is shelled as one; at most so many places at once. */
    public static final double TOGETHER = 64.0;
    public static final int PLACES = 4;
    /** How far round them the shells come down (as far as a server holds the land in memory), and how near at the first. */
    public static final double WIDE = 140.0;
    static final double FIRST = 20.0;
    static final int FIRST_LASTS = 60;
    /** Shells a tick at one place, and at all of them together. */
    static final double RATE = 0.48;
    static final double MOST = 0.9;
    /** How far a shell's burst reaches (blocks), what it does to a body right under it, and what is left of that at its edge. */
    public static final double REACH = 14.0;
    static final double HARM = 90.0;
    static final double EDGE = 8.0;
    /** Every so manieth is meant for a ship that lies there. */
    public static final int AT_SHIPS = 7;
    /** What one does to a hull. */
    public static final float HULL = 60.0F;
    /** Past the coast this much still counts as the island (the shallows, a harbour). */
    public static final double SHORE = 28.0;
    /** The siren is heard this far past the coast. */
    public static final double HEARD = 220.0;

    /** A shell comes in from this high and this far off, in this many ticks. */
    public static final double HIGH = 62.0;
    public static final double ACROSS = 34.0;
    public static final int FALLS = 26;

    private BusterRules() {
    }

    // ------------------------------------------------------------------------------------------------------------------ when

    public enum Phase {
        SIREN, GUNS, LEAVING, OVER
    }

    /** Where a call made {@code into} ticks ago stands. */
    public static Phase phase(long into) {
        return into < OPENS ? Phase.SIREN : into < CLOSES ? Phase.GUNS : into < GONE ? Phase.LEAVING : Phase.OVER;
    }

    // ------------------------------------------------------------------------------------------------------------------ where

    /** The places (x, z) that are shelled for people at {@code people} (x, z each): one for all who are near one another, {@link #PLACES} at most. */
    public static List<double[]> places(List<double[]> people) {
        List<double[]> out = new ArrayList<>();
        List<Integer> of = new ArrayList<>();
        for (double[] p : people) {
            int in = -1;
            for (int i = 0; i < out.size() && in < 0; i++) {
                double[] q = out.get(i);
                in = Math.hypot(q[0] - p[0], q[1] - p[1]) < TOGETHER ? i : -1;
            }
            if (in >= 0) {
                int n = of.get(in);
                double[] q = out.get(in);
                q[0] += (p[0] - q[0]) / (n + 1);
                q[1] += (p[1] - q[1]) / (n + 1);
                of.set(in, n + 1);
            } else if (out.size() < PLACES) {
                out.add(new double[] {p[0], p[1]});
                of.add(1);
            }
        }
        return out;
    }

    /** Shells a tick for {@code places} places with {@code standing} (0 to 1) of the ships still at their guns. */
    public static double rate(int places, double standing) {
        return Math.min(MOST, RATE * places) * Math.max(0.0, Math.min(1.0, standing));
    }

    /**
     * Where the next shell comes down, from the middle of its place (dx, dz), by two rolls in [0, 1), {@code open} ticks after the guns opened:
     * all over it, thicker toward the middle, and never on somebody's head at the first.
     */
    public static double[] falls(double way, double far, long open) {
        double r = WIDE * Math.pow(Math.max(0.0, Math.min(1.0, far)), 0.6);
        if (open < FIRST_LASTS) {
            r = FIRST + (WIDE - FIRST) * r / WIDE;
        }
        double a = way * Math.PI * 2.0;
        return new double[] {Math.cos(a) * r, Math.sin(a) * r};
    }

    /** What a burst does to a body {@code away} blocks from it that it sees {@code seen} (0 to 1) of: nothing behind a wall or under a roof. */
    public static double harm(double away, double seen) {
        return away >= REACH ? 0.0 : Math.max(0.0, Math.min(1.0, seen)) * (EDGE + HARM * Math.pow(1.0 - Math.max(0.0, away) / REACH, 1.3));
    }

    /** The speed (blocks a tick) at which a shell sets out to be (dx, dy, dz) from where it started {@link #FALLS} ticks later (FleetShot's flight). */
    public static double[] thrown(double dx, double dy, double dz) {
        double sum = 0.0;
        double k = 1.0;
        double y = 0.0;
        double vy = 0.0;
        for (int i = 0; i < FALLS; i++) {
            sum += k;
            k *= FleetShot.DRAG;
            y += vy;
            vy = vy * FleetShot.DRAG - FleetShot.GRAVITY;
        }
        return new double[] {dx / sum, (dy - y) / sum, dz / sum};
    }

    /** The bearing (radians from the island's middle) of ship {@code i}, for a call made at {@code angle}, the coast {@code coast} blocks out there. */
    public static double bearing(double angle, int i, double coast) {
        return angle + (i % 2 == 0 ? -0.5 : 0.5) * APART / Math.max(APART, coast);
    }

    // ------------------------------------------------------------------------------------------------------------------ found

    /** How often in a thousand one lies in {@code lair}'s hoard: about one in a hundred of the best there are. */
    static int chance(AncientGun.Lair lair) {
        return switch (lair) {
            case VAULT -> 10;
            case BEAST -> 14;
            case WARLORD -> 6;
            case FLEET -> 8;
        };
    }

    public static boolean found(AncientGun.Lair lair, IntUnaryOperator rand) {
        return rand.applyAsInt(1000) < chance(lair);
    }
}
