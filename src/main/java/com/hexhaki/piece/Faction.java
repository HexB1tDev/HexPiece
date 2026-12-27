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
package com.hexhaki.piece;

/**
 * The two sides of the sea. Every player is a pirate, with a bounty (berries) for every Marine they beat, and unset until the start menu is
 * done; the Marines are the sea's own people, and a player who sailed as one before is let go (server/ProfileServer.discharge). NPCs of
 * the other side attack on sight. By ordinal.
 */
public enum Faction {
    UNSET("Unset", 0xFFB0B0B0, "", ""),
    PIRATE("Pirate", 0xFFE0B040, "Bounty", "Sail under your own flag. Every marine you beat raises the price on your head."),
    MARINE("Marine", 0xFF5AA0E6, "Honor", "");

    private final String display;
    private final int colour;
    private final String renownName;
    private final String blurb;

    Faction(String display, int colour, String renownName, String blurb) {
        this.display = display;
        this.colour = colour;
        this.renownName = renownName;
        this.blurb = blurb;
    }

    public String display() {
        return this.display;
    }

    public int colour() {
        return this.colour;
    }

    public String renownName() {
        return this.renownName;
    }

    public String blurb() {
        return this.blurb;
    }

    public boolean choice() {
        return this != UNSET;
    }

    /** The side that hunts this one (none for unset). */
    public Faction enemy() {
        return this == PIRATE ? MARINE : this == MARINE ? PIRATE : UNSET;
    }

    public static Faction byOrdinal(int ordinal) {
        Faction[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : UNSET;
    }
}
