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
package com.hexhaki.piece.ui;

/**
 * How far over its own place the chat stands (pure): the game ends its lines {@link #OWN} pixels from the bottom of the screen, and HexPiece's
 * HUD has rows up there, the Energy over the food and the souls over the health, with the armour between. Where the chat reaches as far as
 * those rows it stands on top of them. It rises with a new row at once and comes down a while after the row has gone, so that it does not
 * jump about while somebody is in and out of the water.
 */
public final class ChatPlace {
    /** The game's own place for the last line's foot, from the bottom. */
    public static final int OWN = 40;
    /** Free pixels between the chat and the row under it. */
    static final int GAP = 2;
    /** The hotbar's half: the rows stand over it, from its left end to its right one. */
    static final int HALF = 91;
    /** How long it stays up after a row has gone (ms). */
    static final long STAYS = 2500L;

    private int at;
    private long since;

    /** The rows' top, from the bottom of the screen: none of them ({@code bars}) in creative and spectator. */
    public static int top(boolean bars, boolean energy, boolean air, boolean armour, boolean souls) {
        if (!bars) {
            return 0;
        }
        int bolt = (EnergyBarView.EMBLEM - EnergyBarView.HEIGHT) / 2 + 1; // (a bar's emblem and its frame stand out over it)
        int left = 40 + (armour ? 10 : 0);
        if (souls) {
            left = 49 + (armour ? 10 : 0) + bolt;
        }
        return Math.max(left, energy ? 49 + (air ? 10 : 0) + bolt : 40 + (air ? 10 : 0));
    }

    /** How far up the chat goes, on a screen {@code width} wide with its lines ending at {@code right}, over rows {@code top} high. */
    public static int lift(int width, int right, int top) {
        return lift(width, right, top, HALF);
    }

    /** ... over a scene's own screen, {@code half} to either side of the middle and {@code top} high with what the partner says (ui/CosyHudView, ui/DanceHudView). */
    public static int lift(int width, int right, int top, int half) {
        return right <= width / 2 - half - GAP ? 0 : Math.max(0, top + GAP - OWN);
    }

    /** The same over time: up at once, down {@link #STAYS} after. */
    public int step(int lift, long now) {
        if (lift >= this.at) {
            this.at = lift;
            this.since = now;
        } else if (now - this.since > STAYS) {
            this.at = lift;
        }
        return this.at;
    }
}
