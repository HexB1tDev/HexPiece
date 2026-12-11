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
 * 4.7.3 (the owner: "It's just copying the Romance tab from Hex Ghoul, bro. That's all it takes. It's just copying, adapting it"): a kiss
 * and a hug asked for in the talk's romance page, HexGhoul's way (its EtoRules kiss, pure): the partner walks up to the player and stops
 * {@link #NEAR} from them. A hug is given at once. For a kiss it leans in and waits: a tap of the sneak key (shorter than {@link #TAP}
 * ticks) is a peck; held longer it blushes and holds the kiss until the key comes up (at most {@link #HOLD_MOST}); walked away from (past
 * {@link #AWAY}) or never answered within {@link #WAIT}, it was left hanging (server/RomanceActs drives it).
 */
public final class RomanceRules {
    /** It leans in and waits this long; a sneak shorter than TAP is a peck, longer it blushes and holds it, at most HOLD_MOST. */
    public static final int WAIT = 160;
    public static final int TAP = 8;
    public static final int HOLD_MOST = 600;
    /** It stops this close to them; farther off than AWAY while it waits, they left it hanging; it gives up walking past GIVE_UP. */
    public static final double NEAR = 1.3;
    public static final double AWAY = 4.0;
    public static final double GIVE_UP = 16.0;
    /** The whole act is dropped after this long (ticks), whatever happened. */
    public static final int MOST = 1200;

    /** Where a kiss is. */
    public enum Kiss {
        WAIT, BLUSH, KISSED, HANGING
    }

    /** What it says when left hanging (a line in its bubble). */
    static final String[] HANGING = {"...Really? You're just going to leave me standing here?", "Wow. Okay. I'll remember that.",
        "*crosses arms* Hmph. Forget it, then.", "I leaned in for nothing? Unbelievable.", "Fine. Be that way.",
        "You've got some nerve, getting my hopes up like that."};

    private RomanceRules() {
    }

    /**
     * The kiss one tick on (HexGhoul's EtoRules.kiss): {@code waited} ticks since it leaned in, the sneak key down now and held {@code held}
     * ticks so far, {@code released} the ticks it was held if it came up this tick (0: it did not), {@code distance} how far off they are.
     */
    public static Kiss kiss(Kiss now, long waited, boolean shift, int held, int released, double distance) {
        if (now == Kiss.WAIT) {
            if (released > 0) {
                return Kiss.KISSED;
            }
            if (shift && held >= TAP) {
                return Kiss.BLUSH;
            }
            return distance > AWAY || waited >= WAIT && !shift ? Kiss.HANGING : Kiss.WAIT;
        }
        if (now == Kiss.BLUSH) {
            if (!shift) {
                return Kiss.KISSED;
            }
            if (distance > AWAY) {
                return Kiss.HANGING;
            }
            return waited >= HOLD_MOST ? Kiss.KISSED : Kiss.BLUSH;
        }
        return now;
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
