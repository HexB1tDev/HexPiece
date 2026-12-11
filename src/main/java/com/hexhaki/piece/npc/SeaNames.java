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
 * 4.1.9: the given names of pirates, marines and civilians (pure): each NPC's from its seed (its UUID's hash), a woman's or a man's. No
 * character from anywhere: names of the sea and the islands.
 */
public final class SeaNames {
    static final String[] MEN = {"Adler", "Bram", "Corvin", "Dario", "Emmet", "Fenn", "Gideon", "Hollis", "Ivo", "Jory", "Kael", "Lorne",
        "Marek", "Niles", "Osric", "Pell", "Quill", "Rafe", "Silas", "Tobin", "Ulric", "Vance", "Wade", "Yorick", "Zane", "Anselm", "Bastian",
        "Cato", "Dorian", "Ezra", "Florin", "Gale", "Hugo", "Isak", "Jasper", "Kit", "Leander", "Milo", "Nestor", "Otto"};
    static final String[] WOMEN = {"Ada", "Brina", "Cora", "Delia", "Elsa", "Fiora", "Greta", "Hana", "Ines", "Juna", "Kira", "Lena", "Mira",
        "Nell", "Odessa", "Pia", "Rhea", "Sabine", "Tess", "Una", "Vera", "Wren", "Yara", "Zelda", "Alma", "Bianca", "Carmen", "Dagny", "Edda",
        "Freya", "Gemma", "Hilde", "Isla", "Jade", "Kaia", "Liv", "Marisol", "Nadia", "Orla", "Perla"};

    private SeaNames() {
    }

    public static String given(int seed, boolean female) {
        String[] names = female ? WOMEN : MEN;
        return names[Math.floorMod(seed * 31 + 7, names.length)];
    }
}
