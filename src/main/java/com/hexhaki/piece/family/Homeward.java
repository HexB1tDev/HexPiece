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
package com.hexhaki.piece.family;

import com.hexhaki.piece.landing.LandingRules;
import java.util.List;

/**
 * A player's family when the island turns on them, and the way home (pure; server/Homefront carries it out, server/FamilyRoll remembers who
 * is where). From the heat at which the Marines send a ship, or with a fright near by, a partner and the children keep by the player: the
 * partner at the shoulder, the children behind whichever of their parents is nearer. Nobody of theirs hides in a stranger's house. Told to
 * go home, or badly hurt, they run, and once out of sight they are there: aboard the player's ship if that is where they live, else at the
 * home the player set for them, else by the player's own bed, else aboard any ship of the player's.
 */
public final class Homeward {
    /** From this much heat on (wanted/WantedRules) the family keeps by the player: a warship may be on her way. */
    public static final int HEAT = LandingRules.LEAST;
    /** How long a fright near the player keeps them close, whatever the heat (ticks). */
    public static final int ALARM = 400;
    /** Within this of their home they are at home, and stay there (blocks). */
    public static final double AT_HOME = 20.0;
    /** A fright further off than this is no reason for one at home to do anything (blocks). */
    public static final double AT_THE_DOOR = 12.0;
    /** A fright this near the player is the player's too: they come to them instead of going home (blocks). */
    public static final double NEAR = 64.0;

    /** The way home: at the least so long, gone as soon as they are so far off and unseen, or so far off at all; never longer (ticks, blocks). */
    public static final int LEAST = 40;
    public static final int MOST = 160;
    public static final double OUT = 12.0;
    public static final double FAR = 26.0;
    public static final double RUNS = 1.45;

    /** With no more than this of their health left they go home by themselves; a child sooner. */
    public static final double HURT = 0.35;
    public static final double HURT_CHILD = 0.6;

    /** Called to the player from afar, they are there after so long (ticks). */
    public static final int COMES = 50;
    /** Called from no further than this they walk. */
    public static final double WALKS = 24.0;

    /** Between two words of one who stands by the player (ticks): at the least, and as much again at the most. */
    public static final int WORD = 560;
    /** How far the player turns before those round them move round (degrees), and for how long first (ticks). */
    static final double TURNS = 75.0;
    static final int LOOKS = 24;

    /** Where somebody's home is. */
    public enum Home {
        /** They live aboard the player's ship. */
        SHIP("aboard your ship"),
        /** The home the player set for the family. */
        HOUSE("at home"),
        /** The player's own bed: nothing else was set. */
        BED("by your bed"),
        /** Any ship of the player's. */
        BERTH("aboard your ship"),
        NONE("");

        public final String place;

        Home(String place) {
            this.place = place;
        }

        public boolean ship() {
            return this == SHIP || this == BERTH;
        }
    }

    private Homeward() {
    }

    /** Home, of what there is: whether they live {@code aboard}, whether the player has a {@code ship}, set a {@code house}, has a {@code bed}. */
    public static Home home(boolean aboard, boolean ship, boolean house, boolean bed) {
        return aboard && ship ? Home.SHIP : house ? Home.HOUSE : bed ? Home.BED : ship ? Home.BERTH : Home.NONE;
    }

    /**
     * Whether one of the family keeps by the player now: the island is hot for them or something frightened them ({@code stirred}), they are
     * not {@code home}, nor {@code sent} there, nor told to stay where they are ({@code held}).
     */
    public static boolean rallies(int heat, boolean stirred, boolean home, boolean sent, boolean held) {
        return (heat >= HEAT || stirred) && !home && !sent && !held;
    }

    /** Whether one on the way home for {@code ticks}, {@code off} from the player, is there: nobody sees them go if it can be helped. */
    public static boolean gone(long ticks, double off, boolean seen) {
        return ticks >= MOST || ticks >= LEAST && (off > FAR || off > OUT && !seen);
    }

    /**
     * Which way the little group round a player faces, a step at a time: where the player looks, but not at every glance. {@code off}: for
     * how long they have looked elsewhere by now.
     */
    public static boolean turns(double front, double yaw, long off) {
        return Math.abs(Math.IEEEremainder(yaw - front, 360.0)) > TURNS && off >= LOOKS;
    }

    /** Whether the player looks elsewhere than the group faces. */
    public static boolean elsewhere(double front, double yaw) {
        return Math.abs(Math.IEEEremainder(yaw - front, 360.0)) > TURNS;
    }

    /** Where the grown stand (to the player's right, behind them; blocks): at the one shoulder, at the other, further out; then behind the children. */
    private static final double[][] SHOULDERS = {{1.7, 0.5}, {-1.7, 0.5}, {3.0, 0.9}, {-3.0, 0.9}, {4.3, 1.4}, {-4.3, 1.4}};
    /** Where the children keep: behind the player, behind the grown one at the shoulder, then wherever there is room behind them both. */
    private static final double[][] BACKS = {{0.0, 1.35}, {1.7, 1.95}, {-1.25, 1.75}, {0.45, 2.75}, {-0.75, 2.95}, {1.75, 3.2}};

    /**
     * Where the {@code place}-th of them stands (x, z) round a player at (px, pz), the group facing {@code front} (degrees, the game's yaw):
     * the grown at the shoulders, the children behind the grown, nobody inside anybody.
     */
    public static double[] spot(double px, double pz, double front, boolean child, int place) {
        double[][] all = child ? BACKS : SHOULDERS;
        int i = Math.max(0, place);
        double[] at = all[i % all.length];
        double back = at[1] + i / all.length * (child ? 2.4 : 4.2);
        double r = Math.toRadians(front);
        double fx = -Math.sin(r);
        double fz = Math.cos(r);
        return new double[] {px - fx * back - fz * at[0], pz - fz * back + fx * at[0]};
    }

    /** "Nami", "Nami and Luka", "Nami, Luka and Mira". */
    public static String names(List<String> names) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            out.append(i == 0 ? "" : i == names.size() - 1 ? " and " : ", ").append(names.get(i));
        }
        return out.toString();
    }

    /** The world called {@code name}, as one says where somebody is. */
    public static String world(String name) {
        return switch (name) {
            case "minecraft:overworld" -> "in the overworld";
            case "minecraft:the_nether" -> "in the Nether";
            case "minecraft:the_end" -> "in the End";
            default -> "in another world";
        };
    }

    /** "12 blocks north", "1,340 blocks south-west", "right here": how far and which way somebody is. */
    public static String off(double dx, double dz) {
        long far = Math.round(Math.hypot(dx, dz));
        if (far < 6) {
            return "right here";
        }
        return String.format(java.util.Locale.ROOT, "%,d blocks %s", far, com.hexhaki.piece.event.EventRules.compass(0.0, 0.0, dx, dz));
    }
}
