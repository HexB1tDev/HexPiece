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
 * 2.1.1 (the owner: "decide between being a pirate or a marine"): which side of the sea a player sails for, picked on the start menu.
 * Pirates earn a bounty (berries) for every marine they beat; marines earn honor (4.5.1; merit before) and rank for every pirate. NPCs of the other side
 * attack on sight. By ordinal.
 */
public enum Faction {
    UNSET("Unset", 0xFFB0B0B0, "", ""),
    PIRATE("Pirate", 0xFFE0B040, "Bounty", "Sail under your own flag. Every marine you beat raises the price on your head."),
    MARINE("Marine", 0xFF5AA0E6, "Honor", "Uphold justice. Every pirate you bring down earns honor and a higher rank.");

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
