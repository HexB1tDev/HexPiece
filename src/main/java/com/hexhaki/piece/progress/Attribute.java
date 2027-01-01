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
 * What a player's skill points go into besides their fruit's moves, one point a level, each up to its cap (ProgressConfig.caps, 100): the
 * four masteries (the log's Masteries tab) and the three Haki (its Haki tab; each in chains until its quests are done; a Haki goes on past
 * its cap, a Legend rank for each time it is filled: ProgressRules.legend). Saved and sent by
 * ordinal: never reorder. What a point does is ProgressRules'; the words here are what the tabs say.
 */
public enum Attribute {
    STRENGTH("Strength", 0xFFD9622B, "Devil Fruits, every ability, and punches and cuts thrown with Haki."),
    STAMINA("Stamina", 0xFFF2C230, "The Energy that Armament, Conqueror's and Visual Haki burn."),
    VITALITY("Vitality", 0xFFD8443C, "Maximum health."),
    EXPERTISE("Expertise", 0xFF3FA7A0, "Cooking, fishing, ship repair speed and efficiency."),
    ARMAMENT("Armament", 0xFF8A6AE0, "The black coat burns less Energy, Ryou with it. Its Legend ranks make it hit harder and hold more."),
    VISUAL("Visual", 0xFF2C8BC8, "Sees further ahead, slips more blows and burns less Energy while it is on. Its Legend ranks are for show."),
    CONQUEROR("Conqueror", 0xFFB01E2E, "The release and the gust reach further. Its Legend ranks go on, hold longer and weigh more in a clash of wills.");

    /** The Masteries tab's, and the Haki tab's. */
    public static final java.util.List<Attribute> MASTERIES = java.util.List.of(STRENGTH, STAMINA, VITALITY, EXPERTISE);
    public static final java.util.List<Attribute> HAKI = java.util.List.of(ARMAMENT, VISUAL, CONQUEROR);

    public final String display;
    public final int colour;
    public final String blurb;

    Attribute(String display, int colour, String blurb) {
        this.display = display;
        this.colour = colour;
        this.blurb = blurb;
    }

    /** Whether it is a Haki (its points on the Haki tab, shut until its quests are done). */
    public boolean haki() {
        return HAKI.contains(this);
    }

    public static Attribute byOrdinal(int i) {
        return i >= 0 && i < values().length ? values()[i] : null;
    }
}
