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
package com.hexhaki.piece.legend;

import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import java.util.Collection;

/**
 * The auras: what stands behind a player's back for everyone to see, one at a time (the log's Legend page). It closes as they walk and
 * comes back slowly once they stand still (legend/Sway). Each is won once and for good:
 * by a quest done ({@link #quest}), or bought with skill points ({@link #points}), for those who have more than their masteries, Haki and
 * fruit take. They change nothing but the look (legend/AuraArt draws them). Pure.
 */
public enum Aura {
    EMBER("ember", "Emberwake", "A hoop of fire that never burns out.", 0xFF8A2E, "lt_foes_100", 0),
    GALE("gale", "Fair Winds", "The eye of a storm, leaves caught in it.", 0xBFF2E6, "lt_sail_100k", 0),
    BLOSSOM("blossom", "Rose Fall", "A wreath in full bloom, letting petals go.", 0xFF9BC4, "rf_true_love", 0),
    GILDED("gilded", "Golden Rain", "One great coin, and the small change it draws.", 0xFFD34D, "lt_fortune", 0),
    TIDE("tide", "Deep Tide", "A window on the sea the Kraken lost.", 0x3FA9F5, "lt_kraken", 0),
    TYRANT("tyrant", "Tyrant's Flame", "Pyrrhax's own eye, open behind you.", 0xFF4A1E, "lt_dragon", 0),
    WISPS("wisps", "Wandering Wills", "A gate of the dead, seven small fires round it.", 0x8FD8FF, "lt_haki_master", 0),
    MOON("moon", "Moon of Five Thrones", "A pale moon behind the one who broke five lords.", 0xDCE6FF, "lt_warlords", 0),
    FROST("frost", "First Frost", "A crystal of snow taller than you are.", 0xD8F4FF, "", 60),
    CONSTELLATION("constellation", "Constellation", "A chart of the night, its stars joined up.", 0xA9B8FF, "", 150),
    ABYSS("abyss", "Dreadborn", "A rent in the air, burning violet.", 0xB05CFF, "lt_dread_1", 0),
    ECLIPSE("eclipse", "Eclipse", "A black sun with a burning rim.", 0xFF3D7A, "lt_dread_3", 0),
    SOVEREIGN("sovereign", "Sovereign", "A ship's helm in gold, turning by itself.", 0xFFC23A, "lt_dread_5", 0);

    public final String key;
    public final String label;
    /** What it looks like, in a line. */
    public final String about;
    public final int colour;
    /** The quest that wins it (quest/QuestBook), "" for one that is bought. */
    public final String quest;
    /** What it costs in skill points, 0 for one that is won. */
    public final int points;

    Aura(String key, String label, String about, int colour, String quest, int points) {
        this.key = key;
        this.label = label;
        this.about = about;
        this.colour = colour;
        this.quest = quest;
        this.points = points;
    }

    /** The one with {@code key}; null for none. */
    public static Aura of(String key) {
        for (Aura a : values()) {
            if (a.key.equals(key)) {
                return a;
            }
        }
        return null;
    }

    public boolean sold() {
        return this.points > 0;
    }

    /** Its place in a set kept as a number. */
    public int bit() {
        return 1 << this.ordinal();
    }

    /** What it takes: its quest's words, or its price. */
    public String how() {
        if (this.sold()) {
            return this.points + " skill points";
        }
        QuestDef q = QuestBook.get(this.quest);
        return q == null ? "" : q.about();
    }

    /** Those open to whoever has done {@code quests} and bought {@code bought}. */
    public static int open(Collection<String> quests, int bought) {
        int out = 0;
        for (Aura a : values()) {
            out |= (a.sold() ? (bought & a.bit()) != 0 : quests.contains(a.quest)) ? a.bit() : 0;
        }
        return out;
    }

    /** The skill points {@code bought} cost. */
    public static int spent(int bought) {
        int sum = 0;
        for (Aura a : values()) {
            sum += a.sold() && (bought & a.bit()) != 0 ? a.points : 0;
        }
        return sum;
    }
}
