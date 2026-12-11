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

/**
 * 4.4.9: the Conqueror's will (the owner: "Conquerors Haki from now on will be randomized upon unlocking Conqueror's Haki, as soon as you
 * unlock it a Menu will pop on the screen with a few choices and a series of questions that determine the type of person and the color
 * of Conqueror the player will be"). Pure. Each will is its Haki's colours (haki/HakiColour: its lightning's core, rim and glow), its
 * Ryou's (haki/RyouColour), what drives it (its deeds, in words) and its lines in a clash (haki/ClashFinale). Chosen by
 * the questions (haki/WillQuiz), kept for good; the Itsumade's is its fruit's while it is eaten, and with the fruit gone the questions
 * come again.
 */
public enum ConquerorWill {
    /** Not chosen yet (the Conqueror's Haki not unlocked, or the questions not answered): the red, as before. */
    NONE("No will yet", HakiColour.RED, null, "", new String[0], new String[0]),
    /**
     * The owner: "Good Person: Current color, black and red, the player gains conqueror mastery points through doing good deeds,
     * protecting his friends, helping people. (red/yellow ryou)".
     */
    GOOD("The Will of a Protector", HakiColour.RED, RyouColour.RED_YELLOW,
        "You would stand in front of anyone you love. Your Haki: a pure black core in a red glow.",
        new String[] {"Protecting your friends: felling what attacks a player, your crew, your child or a pet",
            "Good deeds: felling what attacks a villager or a townsperson", "Helping people: trading with villagers"},
        new String[] {"I will protect my friends!", "My friends are my strength!", "I won't let you hurt anyone!",
            "Get up. We're done fighting.", "Everyone I love stands with me!"}),
    /**
     * The owner: "Purple core with pink glow (Pink/purple ryou): The user craves strength above all, killing hostiles, killing strong
     * foes, quests from npcs, killing players gives them mastery."
     */
    STRENGTH("The Will of Strength", HakiColour.STRENGTH, RyouColour.PINK_PURPLE,
        "You crave strength above all. Your Haki: a purple core in a pink glow.",
        new String[] {"Killing hostile monsters and fighters", "Killing strong foes (the stronger, the more)", "Killing players"},
        new String[] {"Only the strong survive.", "Is that all your strength?", "Come back when you're worth my time.",
            "Strength is everything.", "I need someone stronger."}),
    /**
     * The owner: "Gold core / Yellow glow: The user is determined to be king, the supreme king of all, finding meaning in the world,
     * exploring, building, helping people, fighting other players (without killing) gives them mastery. (Gold/Yellow ryou)".
     */
    KING("The Will of a King", HakiColour.KING, RyouColour.GOLD,
        "You are determined to be the supreme king of all. Your Haki: a gold core in a yellow glow.",
        new String[] {"Finding meaning in the world: advancements, new biomes, new lands", "Building", "Helping people: trading with "
            + "villagers", "Fighting other players without killing them"},
        new String[] {"I am the king of this sea.", "Kings don't kneel.", "A king answers to no one.",
            "Every road leads to my crown.", "Bow. Then rise as my ally."}),
    /**
     * The owner: "Etsumade fruit: The user's will is enslavement and domination, while this fruit is active, the user gains mastery for
     * killing, subjugating people and towns, killing pirates and destroying ships. (Ryou and haki stays how it is)".
     */
    ITSUMADE("The Will of Domination", null, null,
        "The Itsumade's will: enslavement and domination. Your Haki: its vivid blue fading into teal-green.",
        new String[] {"Killing", "Subjugating people and towns: striking down townspeople and Marines", "Killing pirates",
            "Destroying ships: breaking their blocks, hitting them with cannonballs"},
        new String[] {"Kneel before me.", "You belong to me now.", "Every will bends to mine.", "Your town is mine. Your will is mine.",
            "Submit."}),
    /**
     * 4.6.5: Shanks's (npc/Shanks; the owner: "his little card that shows if he wins ... text that he said"): never a player's (the
     * questions choose only GOOD, STRENGTH, KING; WillServer.stored keeps only those). The red with the pure black core (the owner:
     * "Hockey color is ... red with the black core"), the Protector's Ryou; his own lines, short and original, in his manner: calm, a
     * warning, a laugh.
     */
    SHANKS("The Will of the Red-Haired", HakiColour.RED, RyouColour.RED_YELLOW,
        "An Emperor's will: calm until his friends are threatened.",
        new String[] {"Protecting his crew and his friends", "Ending fights before they begin", "Sparing the ones he beats"},
        new String[] {"That's enough. Go home.", "I came to end this fight.", "Ha! You've got guts, kid.", "Don't make me get serious.",
            "Nobody dies today.", "Put it away. Drinks are on me."});

    public final String title;
    /** Its Haki's colours (null: the Itsumade's own, haki/HakiColour.ITSU_*). */
    public final HakiColour haki;
    /** Its Ryou's colour (null: none of its own: the Itsumade's teal-green, or none chosen). */
    public final RyouColour ryou;
    public final String blurb;
    /** What drives it, in words (its page and the chat as it is found; 5.7.7: no longer what earns mastery: Conqueror's points do). */
    public final String[] deeds;
    /** Its lines when it wins a clash (haki/ClashFinale.line). */
    public final String[] lines;

    ConquerorWill(String title, HakiColour haki, RyouColour ryou, String blurb, String[] deeds, String[] lines) {
        this.title = title;
        this.haki = haki;
        this.ryou = ryou;
        this.blurb = blurb;
        this.deeds = deeds;
        this.lines = lines;
    }

    /** The wills the questions decide between. */
    public static final ConquerorWill[] CHOSEN = {GOOD, STRENGTH, KING};

    /** Saved and sent as its ordinal (0: none). */
    public static ConquerorWill byCode(int code) {
        return code >= 0 && code < values().length ? values()[code] : NONE;
    }

    /** One of the three the questions choose (GOOD, STRENGTH, KING). */
    public boolean chosen() {
        return this == GOOD || this == STRENGTH || this == KING;
    }
}
