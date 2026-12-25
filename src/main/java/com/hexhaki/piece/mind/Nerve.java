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
package com.hexhaki.piece.mind;

import com.hexhaki.piece.npc.SeaTalk;

/**
 * Whether a pirate or a Marine stands and fights (pure). It weighs whoever it faces ({@link Danger}) against itself and the comrades
 * beside it, by its temper, and takes a {@link Stance}. One Marine with a gun does not walk up to a Yonko: it backs away, calls the
 * others, and they come back together. A choice once made is kept unless the scales tip well past it, so nobody dithers.
 */
public final class Nerve {
    public enum Stance {
        /** It fights. */
        FIGHT,
        /** It keeps its distance: shoots from far off, circles, waits for an opening or for the others. */
        HOLD,
        /** It falls back on its comrades and calls them. */
        RALLY,
        /** It runs. */
        FLEE,
        /** It has nowhere to run: hands up. */
        YIELD
    }

    /** The odds (its side's strength over the danger) it fights at, holds off at; under the last it runs. */
    static final double FIGHT_AT = 0.5;
    static final double HOLD_AT = 0.2;
    /** How far past them the scales must tip to change its mind. */
    static final double KEEPS = 0.25;

    private Nerve() {
    }

    /** What its temper adds to its heart. */
    public static double heart(SeaTalk.Temper temper) {
        return switch (temper) {
            case STERN -> 1.35;
            case ROWDY -> 1.3;
            case DUTIFUL -> 1.15;
            case LOYAL -> 1.1;
            case EASY -> 0.85;
            case CUNNING -> 0.75;
            default -> 1.0;
        };
    }

    /**
     * The odds as it sees them: {@code own} its own strength, {@code beside} its comrades' together, {@code danger} what it faces, with
     * {@code temper}'s heart. Comrades give heart beyond their fists.
     */
    public static double odds(double own, double beside, double danger, SeaTalk.Temper temper) {
        double side = own + beside * (beside > 0.0 ? 1.1 : 1.0);
        return side * heart(temper) / Math.max(0.5, danger);
    }

    /**
     * What it does at {@code odds}, having done {@code was} (null: just met): {@code comrades} whether there are others within call who
     * are not beside it yet, {@code cornered} whether it cannot get away, {@code yields} whether it is one to give itself up (Nature).
     */
    public static Stance stance(double odds, Stance was, boolean comrades, boolean cornered, boolean yields) {
        double fight = FIGHT_AT * (was == Stance.FIGHT ? 1.0 - KEEPS : was == null ? 1.0 : 1.0 + KEEPS);
        double hold = HOLD_AT * (was == Stance.HOLD || was == Stance.FIGHT ? 1.0 - KEEPS : was == null ? 1.0 : 1.0 + KEEPS);
        if (odds >= fight) {
            return Stance.FIGHT;
        }
        if (cornered) {
            return yields ? Stance.YIELD : Stance.FIGHT; // a cornered man fights, or gives himself up
        }
        if (odds >= hold) {
            return Stance.HOLD;
        }
        return comrades ? Stance.RALLY : Stance.FLEE;
    }

    /** How near one holding off lets its foe come, and how far it stays (blocks), with a gun and without. */
    public static double least(boolean gun) {
        return gun ? 9.0 : 6.5;
    }

    public static double most(boolean gun) {
        return gun ? 20.0 : 12.0;
    }

    /** From which side the {@code index}-th of {@code of} who go for the same foe comes at it (radians round it, 0 where the first stands). */
    public static double side(int index, int of) {
        if (of < 2) {
            return 0.0;
        }
        // the second to one side, the third to the other, and so on round to the back
        int step = (index + 1) / 2;
        double apart = Math.min(Math.PI / 2.5, Math.PI * 2.0 / of);
        return (index % 2 == 0 ? -1 : 1) * step * apart;
    }
}
