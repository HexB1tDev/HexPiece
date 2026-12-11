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
package com.hexhaki.piece.family;

/**
 * 4.2.6 (the owner: "we need an item for like a custom item, like admin only, that does not drop anywhere, named like the love kibble
 * ... That when you give to an NPC, they're instantly full relationship, instantly married to you, and like everything maxed"): the Love
 * Kibble's rules (pure; FamilyTests). Never dropped, never in a loot table nor a creative tab: an operator gets it by command
 * ({@code /hp kibble}, or {@code /give @s hexhaki:love_kibble}) and only an operator can feed it (server/KibbleServer).
 */
public final class KibbleRules {
    /** Its id (hexhaki:love_kibble) and name. */
    public static final String ITEM = "love_kibble";
    public static final String NAME = "Love Kibble";
    /** How many stack. */
    public static final int STACK = 16;
    /** The operator level that may feed it (the commands' own). */
    public static final int ADMIN = 2;
    /** Kept in an NPC's memory of the player (server/SeaTalkServer's bond): fed the kibble by them, theirs whatever flag they fly. */
    public static final String DEVOTED = "Kibble";
    /** Every topic it knows told (npc/SeaTalk: six), its name asked. */
    public static final int ALL_TOPICS = (1 << 6) - 1;
    /** Its hearts. */
    public static final int HEARTS = 16;
    /** Its sounds (Minecraft's own: tools/vanilla_sounds.py KIBBLE): the munch, the love. */
    public static final String[] SOUNDS = {"piece.kibble.eat", "piece.kibble.love"};

    private KibbleRules() {
    }

    /** What the player is told when {@code name} ate it: married (a grown man or woman of the sea) or, their own child, everything taught. */
    public static String told(String name, boolean child) {
        return child ? "§d❤ " + name + " gobbles the Love Kibble. Every lesson mastered, and they adore you."
            : "§d❤ " + name + " gobbles the Love Kibble and is head over heels for you.";
    }

    /** The tooltip's lines. */
    public static String[] tooltip() {
        return new String[] {"§5Admin only", "§7Feed it to a pirate, a marine or a townsperson:", "§7at once your spouse, fully devoted, whatever flag",
            "§7they fly. Your own child: every lesson mastered."};
    }
}
