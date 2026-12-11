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

/** 2.1.1: a player's gender, picked on the start menu (as in HexGhoul). Female bodies are drawn with {@link FemaleBody}. By ordinal. */
public enum Gender {
    UNSET("Unset"),
    MALE("Male"),
    FEMALE("Female");

    private final String display;

    Gender(String display) {
        this.display = display;
    }

    public String display() {
        return this.display;
    }

    public static Gender byOrdinal(int ordinal) {
        Gender[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : UNSET;
    }

    public boolean female() {
        return this == FEMALE;
    }

    public boolean choice() {
        return this != UNSET;
    }
}
