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
package com.hexhaki.piece.haki;

import java.util.Locale;

/**
 * How each will holds the Conqueror's Haki, lets it go and taps it: the clips (tools/will_anims.py), {@code will_<will>_<part>}. Pure. Whoever
 * has no will yet, and Gear 5's body, keep the clips everybody had (tools/conqueror_anims.py) and the one tap ({@link ConquerorStun#TAP_STARE}).
 */
public final class WillClips {
    /** The Conqueror's Haki's four clips as the server asks for them: held, let go full, let go partly, tapped. */
    public static final String CHARGE = "conqueror_gear5_charge";
    public static final String RELEASE = "supreme_conqueror_release";
    public static final String BURST = "conqueror_gear5_release";
    public static final String TAP = ConquerorStun.TAP_STARE;
    public static final String[] PARTS = {"charge", "release", "burst", "tap"};
    private static final String PREFIX = "will_";

    private WillClips() {
    }

    /** What {@code will} plays for the Conqueror's clip {@code name}: its own, or {@code name} itself for any other clip, or without a will. */
    public static String of(ConquerorWill will, String name) {
        boolean found = false;
        for (ConquerorWill one : ConquerorWill.CHOSEN) {
            found |= one == will;
        }
        if (!found || name == null) {
            return name;
        }
        return switch (name) {
            case CHARGE -> clip(will, "charge");
            case RELEASE -> clip(will, "release");
            case BURST -> clip(will, "burst");
            case TAP -> clip(will, "tap");
            default -> name;
        };
    }

    public static String clip(ConquerorWill will, String part) {
        return PREFIX + will.name().toLowerCase(Locale.ROOT) + "_" + part;
    }

    /** Whether {@code clip} is a will's own, or the tap of whoever has none: played over whatever else the body does, and ended by the next clip. */
    public static boolean own(String clip) {
        return clip != null && (clip.startsWith(PREFIX) || clip.equals(TAP));
    }
}
