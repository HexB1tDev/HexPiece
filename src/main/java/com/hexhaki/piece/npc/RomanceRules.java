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
package com.hexhaki.piece.npc;

/**
 * A kiss or a hug asked for in the talk's romance page (pure; server/RomanceActs drives it): the partner walks up to the player and stops
 * {@link #NEAR} from them, and the scene for two begins ({@link Kiss}). For a kiss on the lips it leans in and waits for the player's sneak
 * key: pressed, they kiss, for as long as it is held ({@link Kiss#LEAST} to {@link #HOLD_MOST} ticks); walked away from (past
 * {@link #AWAY}) or never answered within {@link #WAIT}, it was left hanging.
 */
public final class RomanceRules {
    /** It leans in and waits this long; a kiss is held at most this long. */
    public static final int WAIT = 160;
    public static final int HOLD_MOST = Kiss.LIPS.ticks() - 20;
    /** It stops this close to them; farther off than AWAY while it waits, they left it hanging; it gives up walking past GIVE_UP. */
    public static final double NEAR = 1.3;
    public static final double AWAY = 4.0;
    public static final double GIVE_UP = 16.0;
    /** The whole act is dropped after this long (ticks), whatever happened. */
    public static final int MOST = 1200;

    /** What the one leaning in does next: waits, kisses, or is left hanging. */
    public enum Lean {
        WAIT, KISS, HANGING
    }

    /** What it says when left hanging (a line in its bubble). */
    static final String[] HANGING = {"...Really? You're just going to leave me standing here?", "Wow. Okay. I'll remember that.",
        "*crosses arms* Hmph. Forget it, then.", "I leaned in for nothing? Unbelievable.", "Fine. Be that way.",
        "You've got some nerve, getting my hopes up like that."};

    private RomanceRules() {
    }

    /** Leaning in for {@code waited} ticks, the player's sneak key down or not, {@code distance} blocks off. */
    public static Lean lean(long waited, boolean sneak, double distance) {
        if (distance > AWAY) {
            return Lean.HANGING;
        }
        return sneak ? Lean.KISS : waited >= WAIT ? Lean.HANGING : Lean.WAIT;
    }

    /** Whether the kiss on the lips, {@code age} ticks in, ends now. */
    public static boolean parts(long age, boolean sneak) {
        return age >= HOLD_MOST || age >= Kiss.LEAST && !sneak;
    }

    /** Its line when left hanging, for {@code seed}. */
    public static String hanging(int seed) {
        return HANGING[Math.floorMod(seed, HANGING.length)];
    }

    /** Every line here (the tests' word checks). */
    public static String[] all() {
        return HANGING.clone();
    }
}
