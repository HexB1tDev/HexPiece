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

import com.hexhaki.piece.quest.QuestDef.Category;
import com.hexhaki.piece.quest.QuestDef.Kind;
import com.hexhaki.piece.quest.QuestDef.Objective;
import com.hexhaki.piece.quest.QuestDef.Reward;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * The jobs on the towns' boards (pure): small work, new every Minecraft day. A day is {@link #DAY} ticks of the server's game time, which
 * neither a bed nor /time moves, counted from the world's start: sleeping never brings the next one sooner. Which of them hang on a
 * town's board is quest/Board's to say. Their XP grows with the level of whoever takes them ({@link #xp}), as a contract's does.
 */
public final class Dailies {
    /** A turn: a Minecraft day of game time (20 minutes). */
    public static final long DAY = 24_000L;
    /** The id prefix of a job. */
    public static final String PREFIX = "daily_";

    /**
     * Whom a board's papers are for: their level, side, whether they have a ship, a partner, a child, Observation, a fruit, and whether
     * Armament and the Conqueror's Haki are open to them.
     */
    public record Who(int level, String side, boolean ship, boolean partner, boolean child, boolean observation, boolean fruit,
                      boolean armament, boolean conqueror) {
        public Who(int level, String side, boolean ship, boolean partner, boolean child, boolean observation, boolean fruit) {
            this(level, side, ship, partner, child, observation, fruit, false, false);
        }

        public boolean pirate() {
            return "PIRATE".equals(this.side);
        }
    }

    /** A paper for a board and whom it suits (from its level on). */
    record Template(QuestDef quest, Predicate<Who> suits) {
        boolean suits(Who who) {
            return who.level() >= this.quest.level() && this.suits.test(who);
        }
    }

    static final List<Template> ALL = new ArrayList<>();

    static {
        Predicate<Who> any = w -> true;
        // the galley, the line and the market
        add("cook_five", "Five Dishes", "The inn is full and the cook is down with a fever. Cook five dishes.", Category.PROFESSIONS, 1,
            Objective.of(Deed.COOK, 5, "Dishes cooked"), Reward.of(250, 150), any);
        add("new_food", "Something New", "The mayor is tired of stew. Cook a food you have never made before.", Category.PROFESSIONS, 1,
            Objective.of(Deed.COOK, "new:", 1, "New foods cooked"), Reward.of(300, 150), any);
        add("fish_ten", "The Day's Catch", "The nets came up empty this morning. Reel in ten catches.", Category.PROFESSIONS, 1,
            Objective.of(Deed.FISH, 10, "Catches"), Reward.of(220, 150), any);
        add("trade_five", "Market Day", "Keep the money moving: trade with five different people.", Category.PROFESSIONS, 1,
            Objective.distinct(Deed.TRADE, "", 5, "Different traders"), Reward.of(260, 200), any);
        add("kind_words", "A Kind Word", "Times are hard. Leave three people warmer than you found them.", Category.RELATIONSHIPS, 1,
            Objective.distinct(Deed.CHAT, "", 3, "People warmed to you"), Reward.of(200, 150), any);
        add("gift", "Something for Home", "Bring the one you love a gift, or a meal.", Category.FAMILY, 1,
            Objective.of(Deed.FAMILY_GIFT, "partner", 1, "Gifts brought home"), Reward.of(250, 150), Who::partner);
        add("story", "Bedtime Story", "Sit down with one of your children and talk.", Category.FAMILY, 1,
            Objective.of(Deed.FAMILY_TALK, 1, "Talks with a child"), Reward.of(250, 150), Who::child);
        // fights
        add("hunt", "Clear the Path", "Something howls outside the gate every night. Beat twenty creatures.", Category.COMBAT, 1,
            Objective.of(Deed.KILL, "mob", 20, "Creatures beaten"), Reward.of(280, 150), any);
        add("foes_ten", "Ten Foes", "Beat ten fighters of the sea, whatever colours they fly.", Category.COMBAT, 8,
            Objective.of(Deed.KILL, "npc:", 10, "Fighters beaten"), Reward.of(400, 300), any);
        add("marines_six", "Blue Coats", "Marines have been asking questions in the harbour. Send six of them home.", Category.COMBAT, 8,
            Objective.of(Deed.KILL, "npc:marine", 6, "Marines beaten"), Reward.of(350, 250), any);
        add("pirates_six", "Rival Crews", "Another crew is drinking on this town's money. Beat six pirates.", Category.COMBAT, 8,
            Objective.of(Deed.KILL, "npc:pirate", 6, "Pirates beaten"), Reward.of(350, 250), any);
        add("officer", "Chain of Command", "Cut one link out of it: beat a Marine officer.", Category.COMBAT, 15,
            Objective.of(Deed.KILL, "npc:marine:officer", 1, "Marine officers beaten"), Reward.of(450, 350), any);
        add("captain", "Cut Off the Head", "A crew without its captain goes home. Beat a captain, of either side.", Category.COMBAT, 35,
            Objective.of(Deed.KILL, "*:captain", 1, "Captains beaten"), Reward.of(900, 700), any);
        add("beast", "Sea Beast Hunt", "The fishing boats will not leave the harbour. Beat a sea beast.", Category.COMBAT, 30,
            Objective.of(Deed.KILL, "beast:", 1, "Sea beasts beaten"), Reward.of(900, 600).with("minecraft:gold_ingot", 3), any);
        add("rob_one", "Light Fingers", "No name on this one. Rob a civilian.", Category.COMBAT, 1,
            Objective.of(Deed.ROB, 1, "Civilians robbed"), Reward.of(300, 200), Who::pirate);
        add("renown", "Make a Name", "Give the printers something to do: earn 100,000 in bounty.", Category.COMBAT, 5,
            Objective.of(Deed.RENOWN, 100, "Thousands earned"), Reward.of(350, 250), w -> !w.side().isEmpty());
        add("lie_low", "Lie Low", "Your face is on too many walls. Let the heat on an island die down.", Category.COMBAT, 5,
            Objective.of(Deed.WANTED_CLEAR, 1, "Islands gone quiet"), Reward.of(350, 250), Who::pirate);
        add("dodges", "Feel It Coming", "Dodge ten blows with Observation.", Category.HAKI, 1,
            Objective.of(Deed.DODGE, 10, "Blows dodged"), Reward.of(350, 250), Who::observation);
        add("coated", "Black Fists", "Beat eight fighters with Armament on.", Category.HAKI, 1,
            Objective.of(Deed.KILL_COATED, "npc:", 8, "Beaten with Armament on"), Reward.of(450, 350), Who::armament);
        // the sea
        add("repair", "Patch Her Up", "Mend 500 of a ship's hull.", Category.NAVAL, 1, Objective.of(Deed.REPAIR, 500, "Hull mended"),
            Reward.of(300, 200), Who::ship);
        add("fit_out", "A Ship's Improvement", "Install a fitting on your ship.", Category.NAVAL, 1,
            Objective.of(Deed.SHIP_FIT, 1, "Fittings installed"), Reward.of(300, 250), Who::ship);
        add("sail", "A Day at Sea", "Salt air, open water. Sail 1,500 blocks.", Category.NAVAL, 1,
            Objective.of(Deed.SAIL, 1500, "Blocks sailed"), Reward.of(300, 250), Who::ship);
        add("crates", "Flotsam", "Whatever drifts belongs to whoever hooks it. Reel in three crates.", Category.NAVAL, 5,
            Objective.of(Deed.CRATE, 3, "Crates reeled in"), Reward.of(280, 250), any);
        add("sink_one", "Raider", "Sink a ship of the sea's, any flag.", Category.NAVAL, 10, Objective.of(Deed.SINK, "sea:", 1, "Ships sunk"),
            Reward.of(500, 400), Who::ship);
        add("sink_pirate", "Black Sails", "A pirate ship has the harbour mouth. Sink her.", Category.NAVAL, 12,
            Objective.of(Deed.SINK, "sea:pirate", 1, "Pirate ships sunk"), Reward.of(550, 450), Who::ship);
        // the islands and what the old world left on them
        add("islands", "New Shores", "Set foot on two different islands.", Category.EXPLORATION, 1,
            Objective.distinct(Deed.ISLAND, "", 2, "Islands walked"), Reward.of(250, 200), any);
        add("place", "Stones That Remember", "Find a place of the old world where you have not been yet.", Category.EXPLORATION, 1,
            Objective.of(Deed.RUIN, 1, "Places found"), Reward.of(300, 250), any);
        add("old_chest", "Old Dust", "Open a chest or a barrel the old world left behind.", Category.EXPLORATION, 3,
            Objective.of(Deed.LOOT, 1, "Old chests opened"), Reward.of(300, 250), any);
        add("treasure", "X Marks the Spot", "Dig up a buried treasure.", Category.EXPLORATION, 15, Objective.of(Deed.TREASURE, 1, "Treasures dug up"),
            Reward.of(700, 500).with("minecraft:diamond", 1), any);
        add("trial", "One Door Further", "Get through one trial of a vault.", Category.EXPLORATION, 40, Objective.of(Deed.TRIAL, 1, "Trials done"),
            Reward.of(900, 800), any);
    }

    private Dailies() {
    }

    private static void add(String id, String title, String about, Category category, int level, Objective objective, Reward reward,
        Predicate<Who> suits) {
        ALL.add(new Template(new QuestDef(PREFIX + id, title, about, Kind.DAILY, category, List.of(objective), level, "", reward), suits));
    }

    /** Every job there is (QuestBook lists them). */
    public static List<QuestDef> all() {
        List<QuestDef> out = new ArrayList<>();
        for (Template t : ALL) {
            out.add(t.quest());
        }
        return out;
    }

    /** The day at {@code gameTime} (the server's game time), counted from the first. */
    public static long rotation(long gameTime) {
        return Math.floorDiv(Math.max(0L, gameTime), DAY);
    }

    /** Ticks until the next day. */
    public static long left(long gameTime) {
        return DAY - Math.floorMod(Math.max(0L, gameTime), DAY);
    }

    /** The contracts' turn: a week of those days. */
    public static final long WEEK = 7L;

    /** The week at {@code gameTime}. */
    public static long week(long gameTime) {
        return Math.floorDiv(rotation(gameTime), WEEK);
    }

    /** Ticks until the next week: this day's rest and the week's days after it. */
    public static long weekLeft(long gameTime) {
        return left(gameTime) + (WEEK - 1 - Math.floorMod(rotation(gameTime), WEEK)) * DAY;
    }

    /** The XP a job or a contract gives at {@code level}: its own, grown with the level (a quarter more every 25 levels); any other quest's own. */
    public static long xp(QuestDef q, int level) {
        return q.kind() != Kind.DAILY && q.kind() != Kind.FACTION ? q.reward().xp() : Math.round(q.reward().xp() * (1.0 + Math.max(0, level - 1) / 100.0));
    }
}
