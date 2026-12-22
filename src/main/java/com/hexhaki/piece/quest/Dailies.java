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
 * The owner's Progression list, phase 3 (the owner: "Generate new daily quests every Minecraft day (approximately 20 minutes under
 * normal conditions). Quests should be randomized and appropriate to the player's level, faction, relationships and unlocked abilities
 * ... Daily quests reward experience, money and occasionally items. Uncompleted daily quests expire when the next rotation begins.
 * Sleeping or manipulating world time must not allow players to farm quest resets"): the daily quests (pure). A rotation is
 * {@link #DAY} ticks of the server's game time (Level.getGameTime, which a bed or /time never moves), counted from the world's start;
 * each player's {@link #PICKED} quests of a rotation are drawn from those that suit them ({@link Who}), the same draw for the same
 * player and rotation (seeded by both: no re-rolling by logging out). Their rewards grow with the player's level ({@link #xp}).
 */
public final class Dailies {
    /** A rotation: a Minecraft day of game time (20 minutes). */
    public static final long DAY = 24_000L;
    /** The quests a player is given each rotation. */
    public static final int PICKED = 3;
    /** The id prefix of a daily quest. */
    public static final String PREFIX = "daily_";

    /** What a daily quest asks of who takes it: their level, side, whether they have a ship, a partner, a child, Observation, a fruit. */
    public record Who(int level, String side, boolean ship, boolean partner, boolean child, boolean observation, boolean fruit) {
    }

    /** A daily quest and whom it suits. */
    record Template(QuestDef quest, Predicate<Who> suits) {
    }

    private static final List<Template> ALL = new ArrayList<>();

    static {
        add("cook_five", "Five Dishes", "Cook five dishes today.", Category.PROFESSIONS, Objective.of(Deed.COOK, 5, "Dishes cooked"),
            Reward.of(250, 50), w -> true);
        add("fish_ten", "The Day's Catch", "Reel in ten catches.", Category.PROFESSIONS, Objective.of(Deed.FISH, 10, "Catches"),
            Reward.of(220, 50), w -> true);
        add("repair", "Patch Her Up", "Mend 500 of a ship's hull.", Category.NAVAL, Objective.of(Deed.REPAIR, 500, "Hull mended"),
            Reward.of(300, 75), Who::ship);
        add("sink_one", "Raider", "Sink a ship of the sea's.", Category.NAVAL, Objective.of(Deed.SINK, "sea:", 1, "Ships sunk"),
            Reward.of(500, 100), w -> w.ship() && w.level() >= 10);
        add("crates", "Flotsam", "Claim three crates from wrecks.", Category.NAVAL, Objective.of(Deed.CRATE, 3, "Crates"),
            Reward.of(280, 75), w -> w.level() >= 5);
        add("beast", "Sea Beast Hunt", "Beat a sea beast.", Category.COMBAT, Objective.of(Deed.KILL, "beast:", 1, "Sea beasts beaten"),
            Reward.of(900, 150).with("minecraft:gold_ingot", 3), w -> w.level() >= 30);
        add("foes_ten", "Ten Foes", "Beat ten pirates or Marines of the other side.", Category.COMBAT,
            Objective.of(Deed.KILL, "npc:", 10, "Enemy fighters beaten"), Reward.of(400, 75), w -> w.level() >= 8);
        add("trade_five", "Market Day", "Trade with five different civilians or cooks.", Category.PROFESSIONS,
            Objective.distinct(Deed.TRADE, "", 5, "Different traders"), Reward.of(260, 75), w -> true);
        add("rob_one", "Light Fingers", "Rob a civilian.", Category.COMBAT, Objective.of(Deed.ROB, 1, "Civilians robbed"),
            Reward.of(300, 50), w -> "PIRATE".equals(w.side()));
        add("kind_words", "A Kind Word", "Talk warmly with three different civilians.", Category.RELATIONSHIPS,
            Objective.distinct(Deed.CHAT, "", 3, "Civilians warmed to you"), Reward.of(200, 50), w -> true);
        add("renown", "Make a Name", "Earn 100,000 in bounty or honor.", Category.COMBAT, Objective.of(Deed.RENOWN, 100, "Thousands earned"),
            Reward.of(350, 75), w -> !w.side().isEmpty() && w.level() >= 5);
        add("dodges", "Feel It Coming", "Dodge ten blows with Observation.", Category.HAKI, Objective.of(Deed.DODGE, 10, "Blows dodged"),
            Reward.of(350, 75), Who::observation);
        add("fit_out", "A Ship's Improvement", "Install a fitting on your ship.", Category.NAVAL, Objective.of(Deed.SHIP_FIT, 1, "Fittings"),
            Reward.of(300, 75), Who::ship);
        add("treasure", "X Marks the Spot", "Dig up a buried treasure.", Category.EXPLORATION, Objective.of(Deed.TREASURE, 1, "Treasures"),
            Reward.of(700, 150).with("minecraft:diamond", 1), w -> w.level() >= 15);
        add("new_food", "Something New", "Cook a food you have never made.", Category.PROFESSIONS,
            Objective.of(Deed.COOK, "new:", 1, "New foods"), Reward.of(300, 50), w -> true);
        add("hunt", "Clear the Path", "Beat twenty creatures of the night.", Category.COMBAT, Objective.of(Deed.KILL, "mob", 20, "Creatures beaten"),
            Reward.of(280, 50), w -> true);
    }

    private Dailies() {
    }

    static void add(String id, String title, String about, Category category, Objective objective, Reward reward, Predicate<Who> suits) {
        QuestDef q = new QuestDef(PREFIX + id, title, about, Kind.DAILY, category, List.of(objective), 1, "", reward);
        ALL.add(new Template(q, suits));
    }

    /** Every daily quest (QuestBook lists them; one is open to a player only in the rotations it is drawn for them). */
    public static List<QuestDef> all() {
        List<QuestDef> out = new ArrayList<>();
        for (Template t : ALL) {
            out.add(t.quest());
        }
        return out;
    }

    /** The rotation at {@code gameTime} (the server's game time). */
    public static long rotation(long gameTime) {
        return Math.floorDiv(Math.max(0L, gameTime), DAY);
    }

    /** Ticks until the next rotation. */
    public static long left(long gameTime) {
        return DAY - Math.floorMod(Math.max(0L, gameTime), DAY);
    }

    /** Phase 5: the faction quests' turn, in rotations (a week of Minecraft days, on the same unmovable clock). */
    public static final long WEEK = 7L;

    /** The week (the faction quests' turn) at {@code gameTime}. */
    public static long week(long gameTime) {
        return Math.floorDiv(rotation(gameTime), WEEK);
    }

    /** Ticks until the next week: this rotation's rest and the week's days after it. */
    public static long weekLeft(long gameTime) {
        return left(gameTime) + (WEEK - 1 - Math.floorMod(rotation(gameTime), WEEK)) * DAY;
    }

    /** The ids of {@code who}'s quests in {@code rotation} ({@code seed}: the player's own, their UUID's hash). */
    public static List<String> pick(long seed, long rotation, Who who) {
        List<QuestDef> suit = new ArrayList<>();
        for (Template t : ALL) {
            if (t.suits().test(who)) {
                suit.add(t.quest());
            }
        }
        java.util.Random random = new java.util.Random(seed * 0x9E3779B97F4A7C15L ^ rotation * 0xC2B2AE3D27D4EB4FL);
        java.util.Collections.shuffle(suit, random);
        List<String> out = new ArrayList<>();
        for (int i = 0; i < suit.size() && out.size() < PICKED; i++) {
            out.add(suit.get(i).id());
        }
        return out;
    }

    /** A daily quest's XP at {@code level}: its own, grown with the level (a quarter more every 25 levels, at least its own). */
    public static long xp(QuestDef q, int level) {
        return Math.round(q.reward().xp() * (1.0 + Math.max(0, level - 1) / 100.0));
    }
}
