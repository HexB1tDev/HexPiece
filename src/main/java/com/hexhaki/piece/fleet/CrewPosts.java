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
 * 5.4.2 (the owner, on the sea's own ships: "they need someone constantly driving it ... if you kill the driver, the ship should stop.
 * And honestly ... if you kill the entire crew, I think the ship should go down"; and "Same for the pirate ships ... Same for the
 * cannons. Like if they're gonna use a cannon, they have to physically go to the cannon, mount it, and use it to shoot and reload. They
 * shouldn't be firing by themselves"): the posts of a sea ship's crew, pure (FleetShip keeps them, server/SeaShipsServer musters them).
 * <ul>
 *   <li>Her first sailor is her <b>helmsman</b>: he stands at her helm from the start, and she sails only while he lives and stands
 *       there. Knocked off it, he walks back to it; killed, her sails come in, her rudder goes amidships and she drifts to a stop, and
 *       no one else takes the wheel.</li>
 *   <li>Her <b>officers</b> (the next {@code officers}) command and fight; they man no gun.</li>
 *   <li>The rest are her <b>deckhands</b>. With a foe in sight she beats to quarters: her guns are dealt to them ({@link #deal}), the guns
 *       that bear on her foe first; each walks over her deck to its gun, mans it, lays it, fires it and reloads it. A gun no one mans is
 *       silent. A gunner killed leaves his gun silent until another deckhand walks over to it. A boarder at his elbow, a gunner leaves
 *       his gun to fight him, then goes back to the guns. {@link #STAND_DOWN} after her last foe, her gunners leave their guns.</li>
 *   <li>Her whole crew dead, she goes down ({@link #founders}).</li>
 * </ul>
 */
public final class CrewPosts {
    /** A sailor's roles. */
    public static final int HELMSMAN = 0;
    public static final int OFFICER = 1;
    public static final int HAND = 2;
    /** No post (a station number). */
    public static final int NONE = -1;
    /** How near (blocks, across her deck) a sailor must come to his post's point to man it. */
    public static final double TAKE = 1.2;
    /** How often her guns are dealt to her deckhands again in a fight (ticks). */
    public static final int DEAL_EVERY = 40;
    /** How long after she last had a foe her gunners stay at their guns (ticks: 20 seconds). */
    public static final int STAND_DOWN = 400;
    /** A gunner leaves his gun to fight a boarder this near him (blocks), and goes back once there is none. */
    public static final double BOARDER = 6.0;
    /** A gun crew's reload strokes: the gunner's arm works when this much of the reload is left (ticks: sponge, ram, ram). */
    public static final int[] STROKES = {84, 62, 40};

    private CrewPosts() {
    }

    /** The role of her {@code index}th sailor (as mustered: her helmsman first, her officers next) with {@code officers} officers. */
    public static int role(int index, int officers) {
        if (index == 0) {
            return HELMSMAN;
        }
        return index <= officers ? OFFICER : HAND;
    }

    /** Whether her gunner's reload stroke falls at {@code reloadLeft} ticks of the reload left. */
    public static boolean stroke(int reloadLeft) {
        for (int s : STROKES) {
            if (s == reloadLeft) {
                return true;
            }
        }
        return false;
    }

    /** Whether she goes down: once mustered (she had a crew), none of them alive aboard or about her. */
    public static boolean founders(boolean mustered, int alive) {
        return mustered && alive <= 0;
    }

    /** Whether her deckhands stand at their guns {@code since} ticks after she last had a foe (a foe now: 0). */
    public static boolean atQuarters(long since) {
        return since >= 0 && since < STAND_DOWN;
    }

    /**
     * Her guns dealt to her deckhands: gun {@code g} bears on her foe now ({@code bears[g]}); deckhand {@code k} holds (mans, or walks
     * to) gun {@code holding[k]} now ({@link #NONE}: none), {@code way[k][g]}
     * his way to gun {@code g} (blocks); a deckhand fighting a boarder is not dealt in. Returns the gun each deckhand is to hold ({@link #NONE}: none):
     * <ol>
     *   <li>a deckhand at a gun that bears keeps it;</li>
     *   <li>each gun that bears and has no one is given to the nearest deckhand who holds nothing, else the nearest who holds a gun
     *       that does not bear (he leaves it for the one that does);</li>
     *   <li>the deckhands left keep the guns they hold, and those who hold none go to the nearest guns still unmanned (the other side
     *       ready for when she comes about).</li>
     * </ol>
     * A gun is never given to two. Fewer deckhands than guns: the guns that bear are manned first.
     */
    public static int[] deal(boolean[] bears, int[] holding, double[][] way) {
        int guns = bears.length;
        int hands = holding.length;
        int[] out = new int[hands];
        boolean[] manned = new boolean[guns];
        for (int k = 0; k < hands; k++) {
            int g = holding[k];
            out[k] = g >= 0 && g < guns && bears[g] && !manned[g] ? g : NONE;
            if (out[k] >= 0) {
                manned[out[k]] = true;
            }
        }
        // the guns that bear, still unmanned: the nearest free deckhand, else the nearest at a gun that does not bear
        for (int g = 0; g < guns; g++) {
            if (!bears[g] || manned[g]) {
                continue;
            }
            int best = pick(g, out, holding, way, true, bears);
            if (best < 0) {
                best = pick(g, out, holding, way, false, bears);
            }
            if (best >= 0) {
                out[best] = g;
                manned[g] = true;
            }
        }
        // the rest keep what they hold, or go to the nearest gun no one has
        for (int k = 0; k < hands; k++) {
            if (out[k] != NONE) {
                continue;
            }
            int g = holding[k];
            if (g >= 0 && g < guns && !manned[g]) {
                out[k] = g;
                manned[g] = true;
            }
        }
        for (int k = 0; k < hands; k++) {
            if (out[k] != NONE) {
                continue;
            }
            int best = NONE;
            double bestWay = Double.MAX_VALUE;
            for (int g = 0; g < guns; g++) {
                if (!manned[g] && way[k][g] < bestWay) {
                    bestWay = way[k][g];
                    best = g;
                }
            }
            if (best >= 0) {
                out[k] = best;
                manned[best] = true;
            }
        }
        return out;
    }

    /** The nearest deckhand for gun {@code g}: one holding nothing yet ({@code free}), else one at a gun that does not bear. */
    private static int pick(int g, int[] out, int[] holding, double[][] way, boolean free, boolean[] bears) {
        int best = -1;
        double bestWay = Double.MAX_VALUE;
        for (int k = 0; k < out.length; k++) {
            if (out[k] != NONE) {
                continue; // dealt already
            }
            int h = holding[k];
            boolean holdsNothing = h < 0 || h >= bears.length;
            if (free != holdsNothing) {
                continue;
            }
            if (way[k][g] < bestWay) {
                bestWay = way[k][g];
                best = k;
            }
        }
        return best;
    }
}
