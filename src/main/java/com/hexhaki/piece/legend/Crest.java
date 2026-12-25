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
 * The head effects: what burns, drifts or turns about a player's head for everyone to see, one at a time, worn with any aura or without
 * one (the log's Legend page). Most are won for good by a quest done ({@link #quest}); the rarest are found ({@link #found}): each great
 * foe beaten and each buried treasure dug up may hold one, the likelier the longer none was found ({@link #chance}). They change nothing
 * but the look (legend/CrestArt draws them). Pure.
 */
public enum Crest {
    BURNING("burning", "Burning Flames", "A crown of living fire, coals and smoke.", 0xFF8A2E, ""),
    SCORCHING("scorching", "Scorching Flames", "White-hot, turning green as it twists up.", 0x9DFF5A, ""),
    NEBULA("nebula", "Nebula", "A birthplace of stars, turning slowly.", 0xC77CFF, ""),
    HORIZON("horizon", "Event Horizon", "Light bends round it and does not come back.", 0xFFB45A, ""),
    LIVE_WIRE("live_wire", "Live Wire", "Current with nowhere left to go.", 0x6FE8FF, ""),
    GHOSTFIRE("ghostfire", "Ghostfire", "Three small souls who took a liking to you.", 0x7FD0FF, ""),
    COMET("comet", "Falling Star", "A comet that never comes down.", 0xBFE0FF, ""),
    EMBERS("embers", "Orbiting Embers", "Seven coals from a thousand fights.", 0xFF6A2E, "lt_foes_1000"),
    BLACK_FLAMES("black_flames", "Black Flames", "Fire that gives no light.", 0xE0244A, "lt_dread_3"),
    STORM("storm", "Storm Warning", "Your own bad weather, thunder included.", 0x9FB4D8, "lt_new_world"),
    DAYBREAK("daybreak", "Daybreak", "The sun comes up wherever you stand.", 0xFFD86A, "lt_renown_1b"),
    HEARTS("hearts", "Head over Heels", "Everyone can tell.", 0xFF6A9A, "rf_marry"),
    BUBBLES("bubbles", "Bubbles", "One of them has a tenant.", 0x9FE8FF, "lt_fish_200"),
    SKULL("skull", "Dead Men's Tale", "It has heard this one before.", 0x7FFFB0, "lt_sink_100"),
    COLD_SNAP("cold_snap", "Cold Snap", "A crown of ice, and the snow under it.", 0xBFF0FF, "lt_dodges_500"),
    FESTIVAL("festival", "Festival Night", "Rockets, all night long.", 0xFFC24A, "lt_foods_100"),
    GLASSWINGS("glasswings", "Glasswings", "Butterflies made of light. One likes to sit.", 0x8FF0E0, "rf_ten_friends"),
    MAELSTROM("maelstrom", "Maelstrom", "A whirlpool, and the ship that will not sink.", 0x4FB0FF, "lt_beasts_all"),
    SHANTY("shanty", "Sea Shanty", "A tune nobody can get out of their head.", 0xFFE08A, "lt_sail_10k"),
    TRUE_NORTH("true_north", "True North", "A compass of light. Its needle tells the truth.", 0xFFC86A, "lt_islands_25");

    /** The chance that a great foe holds one, what each depth of the Dread adds, a buried treasure's, and what every miss adds to the next. */
    static final double FOE = 0.08;
    static final double DEPTH = 0.04;
    static final double TREASURE = 0.05;
    static final double MISS = 0.03;

    public final String key;
    public final String label;
    /** What it is, in a line. */
    public final String about;
    public final int colour;
    /** The quest that wins it (quest/QuestBook), "" for one that is found. */
    public final String quest;

    Crest(String key, String label, String about, int colour, String quest) {
        this.key = key;
        this.label = label;
        this.about = about;
        this.colour = colour;
        this.quest = quest;
    }

    /** The one with {@code key}; null for none. */
    public static Crest of(String key) {
        for (Crest c : values()) {
            if (c.key.equals(key)) {
                return c;
            }
        }
        return null;
    }

    /** Whether it is found by luck. */
    public boolean found() {
        return this.quest.isEmpty();
    }

    public int bit() {
        return 1 << this.ordinal();
    }

    /** What it takes. */
    public String how() {
        if (this.found()) {
            return "Great foes and buried treasure may hold it.";
        }
        QuestDef q = QuestBook.get(this.quest);
        return q == null ? "" : q.about();
    }

    /** Those open to whoever has done {@code quests} and found {@code found} (their keys). */
    public static int open(Collection<String> quests, Collection<String> found) {
        int out = 0;
        for (Crest c : values()) {
            out |= (c.found() ? found.contains(c.key) : quests.contains(c.quest)) ? c.bit() : 0;
        }
        return out;
    }

    /** The chance (0 to 1) that a great foe beaten at {@code depth} holds one ({@code depth} below nothing: a buried treasure), {@code missed} tries after the last. */
    public static double chance(int depth, int missed) {
        return Math.min(1.0, (depth < 0 ? TREASURE : FOE + DEPTH * Dread.clamp(depth)) + MISS * Math.max(0, missed));
    }

    /** The one found by whoever has {@code found} (their keys): any they have not, by {@code roll} (0 to 1); null once they have them all. */
    public static Crest find(Collection<String> found, double roll) {
        int left = 0;
        for (Crest c : values()) {
            left += c.found() && !found.contains(c.key) ? 1 : 0;
        }
        int at = Math.min(left - 1, (int) (roll * left));
        for (Crest c : values()) {
            if (c.found() && !found.contains(c.key) && at-- == 0) {
                return c;
            }
        }
        return null;
    }
}
