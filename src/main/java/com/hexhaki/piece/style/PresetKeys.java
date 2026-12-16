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
package com.hexhaki.piece.style;

/**
 * The secondary preset's input ownership, as pure state (client/SecondaryPreset drives it from the real keys every tick; the tests drive
 * it by hand). The primary preset is R's (the style's or the fruit's); while the secondary-preset modifier is held the move keys reach
 * the other one: {@code effective = primary, turned over while the modifier is held}.
 * <p>
 * Every key is owned from the tick it goes down until the tick it is let go: by the preset a press reached at that moment. Whatever the
 * modifier and R do meanwhile, a held key stays its owner's, so a charge started on one preset is charged and released by the move
 * that started it, and nothing is redirected, duplicated or released early. A key let go is free again; the next press goes to the
 * preset reached then. Releasing everything ({@link #release}) is how a screen, a lost window focus, a death or a disconnect end all
 * holds at once (each owner then sees its key let go, so no charge is left stuck).
 * <p>
 * Keys: Z, X, C, V, B, N, M, then the attack (M1) and use (M2) buttons.
 */
public final class PresetKeys {
    public static final int Z = 0;
    public static final int X = 1;
    public static final int C = 2;
    public static final int V = 3;
    public static final int B = 4;
    public static final int N = 5;
    public static final int M = 6;
    public static final int ATTACK = 7;
    public static final int USE = 8;
    public static final int KEYS = 9;

    /** Who a key belongs to: nobody (up), the style's preset, the fruit's. */
    public static final int NONE = 0;
    public static final int STYLE = 1;
    public static final int FRUIT = 2;

    private final int[] owners = new int[KEYS];
    /** The primary preset is the style's (R's Style preset). */
    private boolean stylePrimary;
    /** The modifier is held and there is a secondary preset to reach. */
    private boolean modifier;

    /** R's preset: the style's ({@code true}) or the fruit's. Held keys keep their owners. */
    public void primary(boolean style) {
        this.stylePrimary = style;
    }

    /** The modifier held (and a secondary preset there to reach) or not. Held keys keep their owners. */
    public void modifier(boolean held) {
        this.modifier = held;
    }

    public boolean modifier() {
        return this.modifier;
    }

    public boolean stylePrimary() {
        return this.stylePrimary;
    }

    /** Whether a new press reaches the style now: the primary preset, turned over while the modifier is held. */
    public boolean styleNow() {
        return this.stylePrimary != this.modifier;
    }

    /** One tick's reading of key {@code k}: down (taken by the preset reached now if it was up) or up (freed). Returns its owner. */
    public int key(int k, boolean down) {
        if (!down) {
            this.owners[k] = NONE;
        } else if (this.owners[k] == NONE) {
            this.owners[k] = styleNow() ? STYLE : FRUIT;
        }
        return this.owners[k];
    }

    /** Who key {@code k} belongs to: its owner while held, else the preset a press would reach now. */
    public int owner(int k) {
        int own = this.owners[k];
        return own != NONE ? own : styleNow() ? STYLE : FRUIT;
    }

    /** Whether key {@code k} is held (owned). */
    public boolean held(int k) {
        return this.owners[k] != NONE;
    }

    /** Whether any held key belongs to {@code who}. */
    public boolean holds(int who) {
        for (int own : this.owners) {
            if (own == who) {
                return true;
            }
        }
        return false;
    }

    /** Every key let go and the modifier with them (a screen, the window's focus lost, a death, a disconnect). */
    public void release() {
        java.util.Arrays.fill(this.owners, NONE);
        this.modifier = false;
    }

    /**
     * Whether the server is to let the style's moves through for a player in the Fruit preset: the modifier held, or a key the style
     * took through it still down (its release must reach the move that started it after the modifier is let go).
     */
    public boolean reachedThroughModifier() {
        return !this.stylePrimary && (this.modifier || holds(STYLE));
    }

    /** Whether a change of R's preset away from the style may be told to the server now: no key the style owns is held. */
    public boolean styleLetGo() {
        return !holds(STYLE);
    }
}
