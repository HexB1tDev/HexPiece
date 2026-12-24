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
package com.hexhaki.piece.duo;

import com.hexhaki.piece.fleet.Decor;
import com.hexhaki.piece.fleet.Dockyard;

/**
 * A ship's decorations as two use them together (pure): how the two of them stand at each, and the three things each has of its own to do,
 * beside holding close, a kiss and a word in the ear. {@link DuoGame} plays it, cosy/DuoScene poses it.
 */
public enum Duo {
    TEA("Tea with ", Stance.FACE, DuoMove.CLINK, DuoMove.SIP, DuoMove.TREAT),
    BREAD("Share it with ", Stance.FACE, DuoMove.FEED, DuoMove.FED, DuoMove.CRUMB),
    FLOWER("A flower for ", Stance.FACE, DuoMove.TUCK, DuoMove.SMELL, DuoMove.GIVE),
    TOWEL("Wrap up ", Stance.FACE, DuoMove.RUFFLE, DuoMove.WRAP, DuoMove.DRIED),
    MIRROR("Look in it with ", Stance.BEHIND, DuoMove.SWAY, DuoMove.COMB, DuoMove.EARS),
    SPYGLASS("Look out with ", Stance.BEHIND, DuoMove.POINT, DuoMove.STEADY, DuoMove.PEEK),
    RUG("Sit close to ", Stance.SEATED, DuoMove.REST, DuoMove.STROKE, DuoMove.HOLD);

    /** How they are to one another: face to face with the piece beside them, one before the other facing it, side by side on the floor. */
    public enum Stance {
        FACE, BEHIND, SEATED
    }

    /** What the prompt says before their name. */
    public final String with;
    public final Stance stance;
    /** What the seven keys do; the last one ends it. */
    private final DuoMove[] moves;

    Duo(String with, Stance stance, DuoMove first, DuoMove second, DuoMove third) {
        this.with = with;
        this.stance = stance;
        this.moves = new DuoMove[] {first, second, third, DuoMove.CLOSE, DuoMove.KISS, DuoMove.WHISPER};
    }

    /** The key that ends it. */
    public static final int LEAVE = 6;

    /** What key {@code i} does here ({@link DuoMove#NONE}: it ends it). */
    public DuoMove move(int i) {
        return i >= 0 && i < this.moves.length ? this.moves[i] : DuoMove.NONE;
    }

    /** Whether {@code move} is one of those here. */
    public boolean has(DuoMove move) {
        for (DuoMove m : this.moves) {
            if (m == move) {
                return true;
            }
        }
        return false;
    }

    /** What the prompt says before the partner's name at the piece {@code id}, one of these or another thing for two there; null for none. */
    public static String with(String id) {
        Duo scene = of(id);
        if (scene != null) {
            return scene.with;
        }
        Decor what = Decor.of(id);
        return what == Decor.MUSIC ? "Dance with " : what == Decor.SANDGLASS ? "Out-stare " : what == Decor.SEXTANT ? "Watch the stars with " : null;
    }

    /** How long the key is held for it to be done together (ticks); let go before, it is the piece's own use. */
    public static final int ASKS = 7;

    /** How far the piece is kept from the middle of where they stand (blocks), and how near a player must be to begin. */
    public static final double REACH = 2.6;

    /** What two do together at the piece {@code id}, null if there is nothing for two there. */
    public static Duo of(String id) {
        if (id == null) {
            return null;
        }
        if (Dockyard.piece(id) != null && Dockyard.SEAT.equals(Dockyard.piece(id).behavior()) && Dockyard.flat(Dockyard.piece(id))) {
            return RUG;
        }
        Decor what = Decor.of(id);
        return what == null ? null : switch (what) {
            case TEA -> TEA;
            case BREAD -> BREAD;
            case FLOWERS -> FLOWER;
            case LINEN -> TOWEL;
            case MIRROR -> MIRROR;
            case SPYGLASS -> SPYGLASS;
            default -> null;
        };
    }

    public static Duo byOrdinal(int ordinal) {
        Duo[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : null;
    }
}
