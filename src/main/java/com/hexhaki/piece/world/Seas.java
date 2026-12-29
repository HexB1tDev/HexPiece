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
package com.hexhaki.piece.world;

/**
 * The seas, rings about the middle of the world (x 0, z 0): the East Blue, where everyone sets out; the Grand Line round it from
 * {@link Sea#GRAND_LINE}'s {@link Sea#from} on; the New World beyond. The farther out, the stronger its pirates, its Marines, its beasts
 * and its legends, the bigger its ships and the finer their cargo, up to {@link #FARTHEST}; each border is a step up of its own, and people
 * grow stronger all the way out to the next. A ship on the trade wind (fleet/TradeWind) crosses the East Blue, some thirty islands, from its
 * middle to its edge in under half an hour, and the Grand Line in less.
 *
 * <p>An island lies whole in one sea, its middle's ({@link #far}), so its two shores are never two seas'. Whoever is born of a sea keeps
 * its strength wherever they go ({@link Born}). Pure: the server asks it as someone comes into the world, the chart draws it.
 */
public final class Seas {
    /** A sea: its name, how far out it starts (blocks), the colour the chart gives it, and the level it is meant for. */
    public enum Sea {
        EAST_BLUE("East Blue", 0.0, 0xFF6FC3F0, 1), GRAND_LINE("Grand Line", 10_000.0, 0xFFF0C766, 50), NEW_WORLD("New World", 18_000.0, 0xFFF07A6A, 250);

        public final String label;
        public final double from;
        public final int colour;
        public final int level;

        Sea(String label, double from, int colour, int level) {
            this.label = label;
            this.from = from;
            this.colour = colour;
            this.level = level;
        }
    }

    /** Someone the sea they were born in made as strong as they are: how hard they strike, and what beating them is worth. */
    public interface Born {
        /** How many times as hard they strike as the same one of the world's middle. */
        double might();

        /** How many times the XP. */
        double worth();
    }

    /** Past here no one grows any stronger. */
    public static final double FARTHEST = 30_000.0;
    /** A border is crossed this far past it, so a ship along it does not cross it over and over. */
    public static final double CROSSED = 48.0;

    /**
     * Each sea's people at its near edge and at its far one: how many times their health and how many times their blows. A captain of the
     * middle has at most 96 health, and no creature of the game more than 1024 ({@link #HEALTH}'s last).
     */
    static final double[][] HEALTH = {{1.0, 2.0}, {2.5, 5.0}, {7.0, 10.0}};
    static final double[][] DAMAGE = {{1.0, 1.75}, {2.5, 5.0}, {8.0, 14.0}};
    /** The sea beasts' health, the legends' toughness and the legends' blows: they are huge as they are, so the seas add less to them. */
    static final double[][] BEAST = {{1.0, 1.4}, {1.6, 2.4}, {3.0, 4.0}};
    static final double[][] LEGEND = {{1.0, 1.0}, {1.2, 1.4}, {1.6, 2.0}};
    static final double[][] LEGEND_BLOW = {{1.0, 1.3}, {1.8, 2.8}, {3.5, 5.0}};
    /** What beating someone is worth, over what their health already makes it. */
    static final double[] WORTH = {1.0, 1.5, 2.5};
    /** The finer cargo and maps: each rank's weight this many times the last's more ({@link #tilt}). */
    static final double[] FINER = {1.0, 1.2, 1.4};
    /** How often a sea beast comes to a ship under way, against the East Blue. */
    static final double[] BEASTS = {1.0, 1.25, 1.6};

    private Seas() {
    }

    /** The sea {@code far} blocks from the middle. */
    public static Sea sea(double far) {
        return far >= Sea.NEW_WORLD.from ? Sea.NEW_WORLD : far >= Sea.GRAND_LINE.from ? Sea.GRAND_LINE : Sea.EAST_BLUE;
    }

    /** The sea at (x, z), by the spot alone (the chart's). */
    public static Sea at(double x, double z) {
        return sea(Math.hypot(x, z));
    }

    /** How far out (x, z) counts as: its own distance at sea, its island's middle's on land. */
    public static double far(double x, double z, long seed) {
        double[] is = VillageGround.island(x, z, seed);
        return is == null ? Math.hypot(x, z) : Math.hypot(is[0], is[1]);
    }

    /** The sea someone {@code far} out is in now, last seen in {@code before} (null: nowhere yet): the same until well past its border. */
    public static Sea crossed(Sea before, double far) {
        Sea now = sea(far);
        if (before == null || now == before) {
            return now;
        }
        double border = Math.max(now.from, before.from);
        return Math.abs(far - border) < CROSSED ? before : now;
    }

    /** {@code steps} ({near edge, far edge} of each sea) at {@code far}. */
    private static double along(double[][] steps, double far) {
        Sea sea = sea(far);
        double end = sea.ordinal() + 1 < Sea.values().length ? Sea.values()[sea.ordinal() + 1].from : FARTHEST;
        double t = Math.max(0.0, Math.min(1.0, (far - sea.from) / (end - sea.from)));
        double[] step = steps[sea.ordinal()];
        return step[0] + (step[1] - step[0]) * t;
    }

    public static double health(double far) {
        return along(HEALTH, far);
    }

    public static double damage(double far) {
        return along(DAMAGE, far);
    }

    public static double beast(double far) {
        return along(BEAST, far);
    }

    public static double legend(double far) {
        return along(LEGEND, far);
    }

    public static double legendBlow(double far) {
        return along(LEGEND_BLOW, far);
    }

    public static double worth(double far) {
        return WORTH[sea(far).ordinal()];
    }

    public static double beasts(double far) {
        return BEASTS[sea(far).ordinal()];
    }

    /** {@code weights} (common to mythical) as {@code sea} has them: the finer the rank, the likelier out there. */
    public static int[] tilt(int[] weights, Sea sea) {
        double finer = FINER[sea.ordinal()];
        int[] out = new int[weights.length];
        double by = 100.0;
        for (int r = 0; r < out.length; r++) {
            out[r] = (int) Math.round(weights[r] * by);
            by *= finer;
        }
        return out;
    }

    /** What crossing into {@code sea} says under its name. */
    public static String word(Sea sea) {
        return switch (sea) {
            case EAST_BLUE -> "The calmest of the seas";
            case GRAND_LINE -> "Everyone here is far stronger";
            case NEW_WORLD -> "Only the strongest survive here";
        };
    }
}
