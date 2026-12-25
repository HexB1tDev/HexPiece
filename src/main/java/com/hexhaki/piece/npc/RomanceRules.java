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
 * {@link #NEAR} from them, and the scene for two begins ({@link Kiss}). The kiss on the lips is the player's to give: the partner leans in and
 * waits, the kiss begins as the sneak key goes down and lasts for as long as it is held (at least a peck, {@link Kiss#LEAST}; at most
 * {@link #HOLD_MOST}); a right click gives one that lasts {@link #LINGER} by itself. The other scenes begin at once and run their length. One
 * that comes of the partner's own accord (server/Hearts) waits the same way; walked away from (past {@link #AWAY}) or never answered within
 * {@link #WAIT}, it was left hanging.
 */
public final class RomanceRules {
    /** It leans in and waits this long; one given by a right click lasts this long (a tender one, over before it grows: {@link Kiss#TENDER}); at most so long. */
    public static final int WAIT = 160;
    public static final int LINGER = Kiss.TENDER;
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

    /** Whether {@code kiss}, asked for in the talk or of the partner's own accord, waits for the player to give it. */
    public static boolean waits(Kiss kiss, boolean own) {
        return own || kiss == Kiss.LIPS;
    }

    /** Whether the kiss on the lips, {@code age} ticks in, ends now: as the sneak key is let go; by itself where a right click gave it. */
    public static boolean parts(long age, boolean sneak, boolean clicked) {
        return age >= HOLD_MOST || !sneak && age >= (clicked ? LINGER : Kiss.LEAST);
    }
}
