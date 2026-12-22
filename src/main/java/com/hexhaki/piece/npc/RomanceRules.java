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
 * {@link #NEAR} from them, and the scene for two begins ({@link Kiss}): what was asked for needs no second key. A kiss on the lips lasts
 * {@link #LINGER} ticks, longer while the sneak key is held (up to {@link #HOLD_MOST}). Only one that comes of the partner's own accord
 * (server/Hearts) leans in and waits for an answer, a right click on it or the sneak key; walked away from (past {@link #AWAY}) or never
 * answered within {@link #WAIT}, it was left hanging, and minds nothing.
 */
public final class RomanceRules {
    /** It leans in and waits this long; a kiss lasts this long by itself (its clip's round, so it parts without a jump), at most so long. */
    public static final int WAIT = 160;
    public static final int LINGER = 74;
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

    private RomanceRules() {
    }

    /** Leaning in for {@code waited} ticks, answered by the player or not, {@code distance} blocks off. */
    public static Lean lean(long waited, boolean answered, double distance) {
        if (distance > AWAY) {
            return Lean.HANGING;
        }
        return answered ? Lean.KISS : waited >= WAIT ? Lean.HANGING : Lean.WAIT;
    }

    /** Whether the kiss on the lips, {@code age} ticks in, ends now: by itself, or later with the sneak key held. */
    public static boolean parts(long age, boolean sneak) {
        return age >= HOLD_MOST || age >= LINGER && !sneak;
    }
}
