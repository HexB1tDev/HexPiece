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
 * The Conqueror's will: the kind of person the player is, found by the questions (haki/WillQuiz) when the Conqueror's Haki awakens and
 * kept for good. Pure. Each will is its Haki's colours (haki/HakiColour: its lightning's core, rim and glow), its Ryou's
 * (haki/RyouColour), what drives it (its deeds, in words) and its lines in a clash (haki/ClashFinale). A Devil Fruit never decides or
 * changes it: eating, losing or transforming with any fruit leaves the will as it is. Every will is equal in power: the will decides how
 * the Haki looks and sounds in words, never its damage, mastery, pressure or any other number.
 * <p>
 * Saved and sent as its ordinal: the order of the constants never changes, and new wills are appended.
 */
public enum ConquerorWill {
    /** Not found yet (the Conqueror's Haki not awakened, or the questions not answered): the red. */
    NONE("No will yet", HakiColour.RED, null, "", new String[0], new String[0], new String[0]),
    GOOD("The Will of a Protector", HakiColour.RED, RyouColour.RED_YELLOW,
        "A will that would stand in front of anyone it loves. Its Haki: a pure black core in a red glow.",
        new String[] {"Loyalty", "Compassion", "Courage on another's behalf"},
        new String[] {"Protecting friends and crew", "Helping people who cannot help themselves", "Never abandoning anyone"},
        new String[] {"I will protect my friends!", "My friends are my strength!", "I won't let you hurt anyone!",
            "Get up. We're done fighting.", "Everyone I love stands with me!"}),
    STRENGTH("The Will of Strength", HakiColour.STRENGTH, RyouColour.PINK_PURPLE,
        "A will that craves strength above all. Its Haki: a purple core in a pink glow.",
        new String[] {"Hunger for battle", "Pride", "Relentless self-improvement"},
        new String[] {"Defeating strong foes", "Surpassing every limit", "Proving its power in battle"},
        new String[] {"Only the strong survive.", "Is that all your strength?", "Come back when you're worth my time.",
            "Strength is everything.", "I need someone stronger."}),
    KING("The Will of a King", HakiColour.KING, RyouColour.GOLD,
        "A will determined to be the supreme king of all. Its Haki: a gold core in a yellow glow.",
        new String[] {"Leadership", "Vision", "The need to leave a mark on the world"},
        new String[] {"Finding meaning in the world", "Building something that lasts", "Gathering people under one flag"},
        new String[] {"I am the king of this sea.", "Kings don't kneel.", "A king answers to no one.",
            "Every road leads to my crown.", "Bow. Then rise as my ally."}),
    /**
     * Retired: the ordinal a fruit-given will once had while a fruit decided it. Never given and never kept (WillServer.stored
     * reads it as no will); the constant stays so the codes after it keep their meaning.
     */
    RETIRED("No will yet", HakiColour.RED, null, "", new String[0], new String[0], new String[0]),
    /** Retired too: never given; its place stays so the codes after it keep their meaning. */
    RETIRED_SECOND("No will yet", HakiColour.RED, null, "", new String[0], new String[0], new String[0]),
    /**
     * 6.2.3: discipline, authority, calculation, strategy and emotional restraint: the will to control one's circumstances. Its colours
     * are the vivid blue fading into teal-green (haki/HakiColour.CONTROL, RyouColour.TEAL_BLUE).
     */
    CONTROL("The Will of Control", HakiColour.CONTROL, RyouColour.TEAL_BLUE,
        "A will that commands itself before it commands anyone else. Its Haki: a vivid blue fading into teal-green.",
        new String[] {"Discipline", "Calculation", "Emotional restraint"},
        new String[] {"Mastering every circumstance", "Winning before the fight begins", "Order where there was chaos"},
        new String[] {"Everything went as I planned.", "You moved exactly where I wanted.", "Composure wins wars.",
            "Your anger was your weakness.", "Checkmate."}),
    /** 6.2.3: freedom, laughter and spontaneity: the will that no chain, rule or ruler can hold. */
    FREEDOM("The Will of Freedom", HakiColour.FREEDOM, RyouColour.WHITE_SILVER,
        "A will that no chain can hold and no ruler can command. Its Haki: a white core in a silver glow.",
        new String[] {"Joy", "Spontaneity", "Defiance of every chain"},
        new String[] {"Freeing the ones who are bound", "Going wherever the wind blows", "Laughing in the face of despair"},
        new String[] {"Nobody gets to cage me!", "Ha! That was fun!", "The sea belongs to everyone!",
            "You can't hold me down.", "Now everyone's free!"}),
    /** 6.2.3: passion, wrath against injustice and an unbending refusal to bow: the will that burns. */
    FURY("The Will of Fury", HakiColour.FURY, RyouColour.RED_ORANGE,
        "A will that burns hotter with every injustice it sees. Its Haki: a crimson core in a blazing orange glow.",
        new String[] {"Passion", "Righteous anger", "A refusal to ever bow"},
        new String[] {"Answering every wrong", "Fighting back against the powerful", "Never forgiving cruelty"},
        new String[] {"I'll never forgive you!", "That's for everyone you hurt!", "Burn it all down!",
            "You picked the wrong fight.", "I don't bow. Ever."}),
    /** 6.2.3: desire without end, greed for the world's treasures and dreams that never stop growing. */
    AMBITION("The Will of Ambition", HakiColour.AMBITION, RyouColour.PURPLE_BLACK,
        "A will whose dreams never end. Its Haki: a near-black violet core in a deep indigo glow.",
        new String[] {"Desire", "Patience", "Dreams that only grow"},
        new String[] {"Taking what it wants", "Chasing treasure, power and legend", "Turning every setback into a step up"},
        new String[] {"People's dreams never end!", "Everything you have is mine now.", "This is only the beginning.",
            "I've waited a long time for this.", "Your treasure, your name, your sea: mine."}),
    /**
     * The warlords' own (npc/WarlordWill), by their names: never a player's (not in {@link #CHOSEN}). Each has the set that suits the
     * look of its lord, no two the same.
     */
    SOJIN("The Will of the Ashen Ronin", HakiColour.FREEDOM, RyouColour.WHITE_SILVER,
        "A will that burned its own banner and bows to none since. Its Haki: a white core in a silver glow, as pale as ash.",
        new String[] {"Patience", "Restraint", "A debt never paid"},
        new String[] {"Keeping a dojo no one visits", "Waiting for one worthy cut", "Never drawing twice for one foe"},
        new String[] {"Ash remembers the fire.", "Your blade spoke too loudly.", "Go. Come back sharper.", "The embers were enough."}),
    SERAPHINE("The Will of the Falling Star", HakiColour.KING, RyouColour.GOLD,
        "A will that holds the sky to its orders. Its Haki: a gold core in a yellow glow.",
        new String[] {"Duty", "Poise", "Certainty"},
        new String[] {"Holding the line alone", "Answering for every star that falls", "Order from the sky down"},
        new String[] {"The sky follows my orders.", "Stand down, sailor.", "Even stars fall when I say.", "Dismissed."}),
    HALVARD("The Will of the Storm Jarl", HakiColour.CONTROL, RyouColour.TEAL_BLUE,
        "A will as wide as the north and as loud. Its Haki: a storm's vivid blue fading into teal-green.",
        new String[] {"Hospitality", "Thunderous pride", "An oath kept"},
        new String[] {"Feasting with the brave", "Breaking storms with a shout", "Keeping his hall for the worthy"},
        new String[] {"HA! The north wind wins!", "My storm drinks yours!", "Sit! Eat! Try again!", "The hall still stands!"}),
    RASHOMARU("The Will of the Burning Gate", HakiColour.FURY, RyouColour.RED_ORANGE,
        "A will that breaks whatever knocks. Its Haki: a crimson core in a blazing orange glow.",
        new String[] {"Wrath", "Hunger", "Delight in ruin"},
        new String[] {"Guarding a gate no one passes", "Drinking to every foe that lasts", "Never sleeping twice in a century"},
        new String[] {"Hah! Little spark!", "You call that a will?", "I'll pick my teeth with you!", "The gate stays shut!"}),
    VALERIA("The Will of the Night Queen", HakiColour.RED, RyouColour.RED_YELLOW,
        "A will the night itself curtsies to. Its Haki: a pure black core in a blood-red glow.",
        new String[] {"Elegance", "Cruelty", "An endless night"},
        new String[] {"Ruling where the sun gave up", "Collecting the brave", "Never raising her voice"},
        new String[] {"Darling, you shook.", "The night has no equal.", "On your knees, sweet thing.", "How long I've been bored."}),
    /** The commanders' (npc/WarlordRules.Who.commanders), by their names too. */
    STEELE("The Will of the Iron Verdict", HakiColour.KING, RyouColour.GOLD,
        "A will that weighs everything once. Its Haki: a gold core in a yellow glow.",
        new String[] {"Order", "Certainty", "A hand that never shakes"},
        new String[] {"Carrying out the sentence", "Standing where the line is", "Never striking twice when once will do"},
        new String[] {"The sentence stands.", "Order is kept.", "You were weighed. You were light.", "Court is adjourned."}),
    HALE("The Will of the White Gale", HakiColour.FREEDOM, RyouColour.WHITE_SILVER,
        "A will no one has caught up with. Its Haki: a white core in a silver glow.",
        new String[] {"Pride", "Impatience", "Speed for its own sake"},
        new String[] {"Being there first", "Leaving before the dust settles", "Outrunning every order"},
        new String[] {"Too slow.", "Did you feel a breeze?", "And I was not even trying.", "Try again next year."}),
    BLACKMAW("The Will of the Scourge", HakiColour.FURY, RyouColour.RED_ORANGE,
        "A will that takes the whole table with it. Its Haki: a crimson core in a blazing orange glow.",
        new String[] {"Appetite", "Laughter", "A fist for every answer"},
        new String[] {"Eating first", "Sinking whatever flies a gull", "Never letting go of what is his"},
        new String[] {"HAH! Weak!", "My sea! My rules!", "Bring your whole fleet next time!", "Is that all they sent me?"});

    public final String title;
    /** Its Haki's colours. */
    public final HakiColour haki;
    /** Its Ryou's colour (null: none of its own: no will yet). */
    public final RyouColour ryou;
    public final String blurb;
    /** The traits it is made of, in words (its page). */
    public final String[] traits;
    /** What drives it, in words (its page and the chat as it is found; what earns Conqueror's mastery is the Conqueror's points). */
    public final String[] deeds;
    /** Its lines when it wins a clash (haki/ClashFinale.line). */
    public final String[] lines;

    ConquerorWill(String title, HakiColour haki, RyouColour ryou, String blurb, String[] traits, String[] deeds, String[] lines) {
        this.title = title;
        this.haki = haki;
        this.ryou = ryou;
        this.blurb = blurb;
        this.traits = traits;
        this.deeds = deeds;
        this.lines = lines;
    }

    /** The wills the questions decide between (the index of each is its place in an answer's points: haki/WillQuiz). */
    public static final ConquerorWill[] CHOSEN = {GOOD, STRENGTH, KING, CONTROL, FREEDOM, FURY, AMBITION};

    /** Saved and sent as its ordinal (0: none). */
    public static ConquerorWill byCode(int code) {
        return code >= 0 && code < values().length ? values()[code] : NONE;
    }

    /** Whether it holds a hand out to the one it beat (haki/ClashFinale.look): the wills that protect and free. */
    public boolean friendly() {
        return this == GOOD || this == FREEDOM;
    }

    /** Its place in {@link #CHOSEN}, or -1 (none, the retired codes, a warlord's). */
    public int index() {
        for (int i = 0; i < CHOSEN.length; i++) {
            if (CHOSEN[i] == this) {
                return i;
            }
        }
        return -1;
    }

    /** One of the wills the questions give. */
    public boolean chosen() {
        return this.index() >= 0;
    }
}
