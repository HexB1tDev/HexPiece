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
package com.hexhaki.piece.quest;

import java.util.List;

/**
 * The owner's Progression list, phase 2: one quest as data (pure): its id (saved: never change one), title, what it says, its kind and
 * category (the Quests page's sections and filters), what it asks ({@link Objective}s, all of them), what it needs to be open (a level, a
 * side), and what it gives, once (the owner: "Major relationship and family milestones should only reward the player once").
 */
public record QuestDef(String id, String title, String about, Kind kind, Category category, List<Objective> objectives, int level,
                       String side, Reward reward, String requires, String unlocks) {
    /** A quest open with no earlier stage, unlocking no power. */
    public QuestDef(String id, String title, String about, Kind kind, Category category, List<Objective> objectives, int level, String side,
                    Reward reward) {
        this(id, title, about, kind, category, objectives, level, side, reward, "", "");
    }

    /**
     * What a quest is. Training (a power's stages), jobs (new every day) and contracts (new every week) hang on the boards of the towns
     * and count from the moment they are taken there (quest/Board); milestones are the record of a whole life at sea and count by
     * themselves.
     */
    public enum Kind {
        PROGRESSION("Training", true), DAILY("Job", true), EVENT("Event", false), FACTION("Contract", true), LONG_TERM("Milestone", false);

        public final String display;
        /** Whether it is taken from a town's board. */
        public final boolean board;

        Kind(String display, boolean board) {
            this.display = display;
            this.board = board;
        }
    }

    /** How much it asks of whoever takes it, one star to five. */
    public int stars() {
        if (this.kind == Kind.PROGRESSION) {
            return this.level < 50 ? 2 : this.level < 150 ? 3 : this.level < 250 ? 4 : 5;
        }
        long pay = this.reward.hexes();
        return pay < 200 ? 1 : pay < 600 ? 2 : pay < 2_500 ? 3 : pay < 8_000 ? 4 : 5;
    }

    /** Whether it is a later stage of a chain: it is taken up by itself once the stage before it is done. */
    public boolean carriesOn() {
        QuestDef before = this.kind != Kind.PROGRESSION || this.requires.isEmpty() ? null : QuestBook.get(this.requires);
        return before != null && before.unlocks.isEmpty();
    }

    /** The owner's filters: "Combat, Haki, Naval, Exploration, Professions, Relationships and Family". */
    public enum Category {
        COMBAT("Combat", "Combat", 0xFFC8562E), HAKI("Haki", "Haki", 0xFF8A2030), NAVAL("Naval", "Naval", 0xFF2C6BB5),
        EXPLORATION("Exploration", "Explore", 0xFF3FA34D), PROFESSIONS("Professions", "Jobs", 0xFFE3B341),
        RELATIONSHIPS("Relationships", "Bonds", 0xFFD05A8A), FAMILY("Family", "Family", 0xFFB07AD0);

        public final String display;
        /** Its name on a narrow filter. */
        public final String brief;
        public final int colour;

        Category(String display, String brief, int colour) {
            this.display = display;
            this.brief = brief;
            this.colour = colour;
        }
    }

    /**
     * What a quest asks: {@code count} of {@code deed} (whose detail starts with {@code filter}; "" any), or of different details
     * ({@code distinct}: ten different civilians, every beast's kind), or a value reached ({@code reach}: a deed's count read as where
     * something stands now, a mastery: the highest kept), in its words ({@code label}).
     */
    public record Objective(Deed deed, String filter, int count, boolean distinct, String label, boolean reach) {
        public Objective(Deed deed, String filter, int count, boolean distinct, String label) {
            this(deed, filter, count, distinct, label, false);
        }

        public static Objective of(Deed deed, int count, String label) {
            return new Objective(deed, "", count, false, label);
        }

        public static Objective of(Deed deed, String filter, int count, String label) {
            return new Objective(deed, filter, count, false, label);
        }

        public static Objective distinct(Deed deed, String filter, int count, String label) {
            return new Objective(deed, filter, count, true, label);
        }

        /** A value to reach: {@code deed}'s count, for detail {@code filter}, at {@code count} or more. */
        public static Objective reach(Deed deed, String filter, int count, String label) {
            return new Objective(deed, filter, count, false, label, true);
        }

        /** Whether a deed with {@code detail} counts for it (a filter starting with "*" asks for that text anywhere in the detail). */
        public boolean counts(Deed d, String detail) {
            if (d != this.deed) {
                return false;
            }
            if (this.filter.isEmpty()) {
                return true;
            }
            if (detail == null) {
                return false;
            }
            return this.filter.startsWith("*") ? detail.contains(this.filter.substring(1)) : detail.startsWith(this.filter);
        }
    }

    /** What a quest gives: XP, Hexes, items ("id count" each), a title. */
    public record Reward(long xp, long hexes, List<String> items, String title) {
        public static Reward of(long xp, long hexes) {
            return new Reward(xp, hexes, List.of(), "");
        }

        public Reward with(String item, int count) {
            List<String> more = new java.util.ArrayList<>(this.items);
            more.add(item + " " + count);
            return new Reward(this.xp, this.hexes, List.copyOf(more), this.title);
        }

        public Reward titled(String title) {
            return new Reward(this.xp, this.hexes, this.items, title);
        }

        /** In a line ("1,200 XP, 150 Hexes, a Treasure Map, the title Sea Wolf"). */
        public String line() {
            StringBuilder s = new StringBuilder();
            if (this.xp > 0) {
                s.append(String.format(java.util.Locale.ROOT, "%,d XP", this.xp));
            }
            if (this.hexes > 0) {
                s.append(s.length() == 0 ? "" : ", ").append(com.hexhaki.piece.hexes.HexRules.say(this.hexes));
            }
            for (String item : this.items) {
                int cut = item.lastIndexOf(' ');
                String id = item.substring(0, cut);
                String n = item.substring(cut + 1);
                s.append(s.length() == 0 ? "" : ", ").append(n).append(' ').append(pretty(id));
            }
            if (!this.title.isEmpty()) {
                s.append(s.length() == 0 ? "" : ", ").append("the title \"").append(this.title).append('"');
            }
            return s.toString();
        }

        public static String pretty(String id) {
            String name = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
            StringBuilder out = new StringBuilder();
            for (String w : name.split("_")) {
                if (!w.isEmpty()) {
                    out.append(out.length() == 0 ? "" : " ").append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
                }
            }
            return out.toString();
        }
    }
}
