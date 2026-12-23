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
 * 4.3.0: what happens on the islands now and then, near a player (pure; WorldTests): a pirate walking by set upon by Marines, rival
 * pirates, a mugging, a thief chased. Each kind: who plays it, who goes after whom, and what they shout (heard by everyone near).
 *
 * <p>6.0.7: rarer ({@link #CHANCE}, {@link #APART}), and played by the people already there (server/IslandEventServer: the townsfolk and
 * pirates of a village, Marines on their round), never by people brought in for it.
 */
public final class IslandEvents {
    /** How often each player on land is a chance for one (ticks), the chance, the least time between two near one player (ticks). */
    public static final int EVERY = 1200;
    public static final float CHANCE = 0.1F;
    public static final int APART = 30_000;
    /** Where: this near to this far from the player, within SIDE degrees of the way they face (they see it), the shouts heard this far. */
    public static final double NEAR = 18.0;
    public static final double FAR = 32.0;
    public static final double SIDE = 70.0;
    public static final double HEARD = 48.0;
    /** How long the quarrel lasts (ticks), and how many of the sea's people near already make it too crowded for one. */
    public static final int QUARREL = 1200;
    public static final int CROWDED = 8;
    /**
     * 6.0.7: who goes after the one set upon is found within PAIR blocks of them (near enough to give chase); and one of a village's
     * people set upon is beaten down to SPARED of their health at the worst, never killed (the village keeps its people).
     */
    public static final double PAIR = 28.0;
    public static final float SPARED = 0.3F;

    /** The kinds: who (pirates, marines, townsfolk) and who goes after whom. */
    public enum Kind {
        /** Marines fall on a pirate walking by. */
        AMBUSH(1, 2, 0, "Marines ambush a pirate"),
        /** Two rival pirates settle a feud. */
        RIVALS(2, 0, 0, "Rival pirates fight"),
        /** A pirate robs a townsperson. */
        MUGGING(1, 0, 1, "A pirate robs a townsperson"),
        /** A pirate thief runs, Marines after them. */
        CHASE(1, 1, 0, "Marines chase a thief");

        public final int pirates;
        public final int marines;
        public final int townsfolk;
        public final String what;

        Kind(int pirates, int marines, int townsfolk, String what) {
            this.pirates = pirates;
            this.marines = marines;
            this.townsfolk = townsfolk;
            this.what = what;
        }

        public static Kind of(double roll) {
            Kind[] all = values();
            return all[Math.max(0, Math.min(all.length - 1, (int) (roll * all.length)))];
        }
    }

    private IslandEvents() {
    }

    /** What the one who starts it shouts. */
    public static String[] shouts(Kind kind) {
        return switch (kind) {
            case AMBUSH -> new String[] {"Halt! You're under arrest, pirate!", "There's a bounty on that one! Take them!", "In the name of justice, surrender!",
                "That's the pirate from the posters! Get them!"};
            case RIVALS -> new String[] {"You sank my ship, you dog! Draw!", "This island's ours! Get off it!", "You owe me a hundred thousand berries!",
                "Your captain's a coward and so are you!"};
            case MUGGING -> new String[] {"Your money or your life!", "Hand it over, landlubber!", "Nice purse. It's mine now.",
                "Don't scream and nobody gets hurt!"};
            default -> new String[] {"Stop, thief!", "After them! They took the harbour master's purse!", "Don't let them reach the boats!",
                "Stop right there, pirate!"};
        };
    }

    /** What the one set upon shouts back. */
    public static String[] answers(Kind kind) {
        return switch (kind) {
            case AMBUSH -> new String[] {"Marines?! Not today!", "You'll never take me alive!", "I was just walking!"};
            case RIVALS -> new String[] {"Bring it on!", "I'll send you to the bottom of the sea!", "You and what crew?"};
            case MUGGING -> new String[] {"Help! Somebody help!", "Please, it's all I have!", "Thief! THIEF!"};
            default -> new String[] {"Catch me if you can!", "So long, suckers!", "You'll never catch me!"};
        };
    }

    /** A pick from {@code lines} by {@code roll} (0..1). */
    public static String pick(String[] lines, double roll) {
        return lines[Math.max(0, Math.min(lines.length - 1, (int) (roll * lines.length)))];
    }

    /** The bearing (degrees, as the player's yaw) an event is put at for a player facing {@code yaw}: in their sight, {@code roll} picking. */
    public static double bearing(double yaw, double roll) {
        return yaw + (roll * 2.0 - 1.0) * SIDE;
    }
}
