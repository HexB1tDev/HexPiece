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
package com.hexhaki.piece.progress;

/**
 * The owner's Progression list, phase 1 (docs/handoff/progression-plan.md): the eight attributes a player's skill points go into, one
 * point a level (the owner: "Every level rewards +1 Skill Point, which can be invested into eight attributes"). By ordinal (saved and
 * sent so): never reorder. What each point does is ProgressRules'; its words here are what the Masteries tab says.
 */
public enum Attribute {
    VITALITY("Vitality", 0xFFD8443C, "Maximum health."),
    ENDURANCE("Endurance", 0xFF9A7B4F, "Less damage and knockback taken."),
    COMBAT("Combat", 0xFFC8562E, "Fighting styles, punches, kicks and swords hit harder."),
    ARMAMENT("Armament", 0xFF3A3A48, "Armament and Ryou: harder coated hits, a stronger guard, longer lasting."),
    VISUAL("Visual", 0xFF2C8BC8, "Dodge chance, arrow catching and how far you sense."),
    CONQUEROR("Conqueror", 0xFFB01E2E, "The Conqueror's release: range, pressure and stun."),
    FRUIT("Fruit", 0xFF3FA34D, "Devil Fruit damage, and the fruit's moves unlocked."),
    EXPERTISE("Expertise", 0xFFE3B341, "Cooking, fishing, ship repair speed and efficiency.");

    public final String display;
    public final int colour;
    public final String blurb;

    Attribute(String display, int colour, String blurb) {
        this.display = display;
        this.colour = colour;
        this.blurb = blurb;
    }

    public static Attribute byOrdinal(int i) {
        return i >= 0 && i < values().length ? values()[i] : null;
    }
}
