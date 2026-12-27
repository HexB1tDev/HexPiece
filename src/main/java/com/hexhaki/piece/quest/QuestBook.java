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
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The progression design, phase 2: every quest (pure). The long-term ones fall in four groups (Combat and Reputation, Naval
 * Progression, Exploration and Professions, Relationships and Family), each paid once, ever, so a relationship or family milestone
 * cannot be farmed by dating, divorcing or remarrying civilians again and again; later phases add the daily, progression, faction and
 * event quests. Rewards grow with the difficulty and the time a quest takes; never a skill point.
 */
public final class QuestBook {
    private static final Map<String, QuestDef> ALL = new LinkedHashMap<>();
    /** The quests by the deeds they count, made when first asked for ({@link #counting}). */
    private static volatile Map<Deed, List<QuestDef>> counting;

    static {
        // ------------------------------------------------------------------------------------------------- Combat & Reputation
        lt("lt_beasts_all", "Scourge of the Deep", "Beat every kind of sea beast there is.", Category.COMBAT,
            List.of(Objective.distinct(Deed.KILL, "beast:", 4, "Sea beast kinds beaten")), Reward.of(6000, 750).titled("Scourge of the Deep"));
        lt("lt_foes_100", "A Hundred Foes", "Beat a hundred of the sea's fighters.", Category.COMBAT,
            List.of(Objective.of(Deed.KILL, "npc:", 100, "Enemy fighters beaten")), Reward.of(2500, 250).titled("Brawler"));
        lt("lt_foes_1000", "A Thousand Foes", "Beat a thousand of them.", Category.COMBAT,
            List.of(Objective.of(Deed.KILL, "npc:", 1000, "Enemy fighters beaten")), Reward.of(25000, 1600).titled("Thousand Foes"));
        lt("lt_renown_10m", "A Name on the Sea", "Earn 10,000,000 in bounty.", Category.COMBAT,
            List.of(Objective.of(Deed.RENOWN, 10_000, "Thousands earned")), Reward.of(4000, 300).titled("Rising Name"));
        lt("lt_renown_100m", "Feared and Famous", "Earn 100,000,000 in bounty.", Category.COMBAT,
            List.of(Objective.of(Deed.RENOWN, 100_000, "Thousands earned")), Reward.of(15000, 800).titled("Feared and Famous"));
        lt("lt_renown_1b", "One Billion", "Earn 1,000,000,000 in bounty.", Category.COMBAT,
            List.of(Objective.of(Deed.RENOWN, 1_000_000, "Thousands earned")), Reward.of(60000, 1600).titled("Billion"));
        // (its id kept for saved progress)
        lt("lt_style_master", "Strength Without Equal", "Bring Strength to its full 100 points.", Category.COMBAT,
            List.of(Objective.of(Deed.MASTERED, "stat:STRENGTH", 1, "Strength mastered")), Reward.of(12000, 600).titled("Master"));
        lt("lt_haki_master", "Haki Without Equal", "Bring one kind of Haki to its full 100 points.", Category.HAKI,
            List.of(Objective.of(Deed.MASTERED, "haki:", 1, "Haki mastered")), Reward.of(15000, 800).titled("Haki Master"));
        lt("lt_dodges_500", "Untouchable", "Dodge five hundred blows with Visual Haki.", Category.HAKI,
            List.of(Objective.of(Deed.DODGE, 500, "Blows dodged")), Reward.of(5000, 300).titled("Untouchable"));
        // ------------------------------------------------------------------------------------------------- Naval Progression
        lt("lt_first_ship", "Your First Ship", "Build a ship and launch her.", Category.NAVAL,
            List.of(Objective.of(Deed.SHIP_BUY, 1, "Ships launched")), Reward.of(800, 100).titled("Captain"));
        lt("lt_first_sink", "First Blood at Sea", "Sink an enemy ship.", Category.NAVAL,
            List.of(Objective.of(Deed.SINK, 1, "Ships sunk")), Reward.of(1000, 100).titled("Hull Breaker"));
        lt("lt_sink_100", "Terror of the Seas", "Sink a hundred enemy ships.", Category.NAVAL,
            List.of(Objective.of(Deed.SINK, 100, "Ships sunk")), Reward.of(30000, 1600).titled("Terror of the Seas"));
        lt("lt_crates_250", "Salvager", "Claim two hundred and fifty crates from wrecks.", Category.NAVAL,
            List.of(Objective.of(Deed.CRATE, 250, "Crates claimed")), Reward.of(8000, 600).titled("Salvager"));
        lt("lt_repair_10k", "Shipwright's Hands", "Mend 10,000 of hull.", Category.NAVAL,
            List.of(Objective.of(Deed.REPAIR, 10_000, "Hull mended")), Reward.of(6000, 400).titled("Shipwright"));
        lt("lt_fit_out", "Fitted Out", "Install six different fittings on your ships.", Category.NAVAL,
            List.of(Objective.distinct(Deed.SHIP_FIT, "", 6, "Fittings installed")), Reward.of(3000, 250).titled("Tinkerer"));
        lt("lt_living_space", "Home at Sea", "Set eight different pieces of furniture aboard.", Category.NAVAL,
            List.of(Objective.distinct(Deed.FURNISH, "", 8, "Pieces set aboard")), Reward.of(2500, 200).titled("At Home at Sea"));
        // ------------------------------------------------------------------------------------------------- Exploration & Professions
        lt("lt_first_fruit", "A Fruit by the Map", "Find a Devil Fruit with a treasure map.", Category.EXPLORATION,
            List.of(Objective.of(Deed.TREASURE, "fruit", 1, "Fruits found")), Reward.of(2000, 200).titled("Treasure Seeker"));
        lt("lt_fruits_3", "Fruit Hunter", "Find three Devil Fruits with treasure maps.", Category.EXPLORATION,
            List.of(Objective.of(Deed.TREASURE, "fruit", 3, "Fruits found")), Reward.of(9000, 600).titled("Fruit Hunter"));
        int[] foods = {10, 50, 100, 250, 500};
        String[] chefs = {"Galley Hand", "Line Cook", "Ship's Cook", "Head Chef", "Master of the Seas' Kitchens"};
        long[] xp = {600, 2500, 6000, 15000, 40000};
        int[] pay = {50, 150, 300, 600, 1600};
        for (int i = 0; i < foods.length; i++) {
            lt("lt_foods_" + foods[i], chefs[i], "Cook " + foods[i] + " different foods.", Category.PROFESSIONS,
                List.of(Objective.of(Deed.COOK, "new:", foods[i], "Different foods cooked")),
                Reward.of(xp[i], pay[i]).titled(i == foods.length - 1 ? "Master Chef" : chefs[i]));
        }
        lt("lt_trades_100", "Merchant", "Trade with civilians and cooks a hundred times.", Category.PROFESSIONS,
            List.of(Objective.of(Deed.TRADE, 100, "Trades")), Reward.of(4000, 300).titled("Merchant"));
        lt("lt_fish_200", "Old Salt", "Reel in two hundred catches.", Category.PROFESSIONS,
            List.of(Objective.of(Deed.FISH, 200, "Catches")), Reward.of(3000, 200).titled("Old Salt"));
        // ------------------------------------------------------------------------------------------------- Relationships & Family
        lt("rf_first_friend", "First Impressions", "Befriend a civilian.", Category.RELATIONSHIPS,
            List.of(Objective.of(Deed.BEFRIEND, 1, "Friends made")), Reward.of(500, 50));
        lt("rf_ten_friends", "Making Connections", "Befriend ten different civilians.", Category.RELATIONSHIPS,
            List.of(Objective.distinct(Deed.BEFRIEND, "", 10, "Different friends")), Reward.of(3000, 200).titled("Good Company"));
        lt("rf_dating", "A Special Someone", "Start courting a civilian.", Category.RELATIONSHIPS,
            List.of(Objective.of(Deed.DATE, 1, "Courted")), Reward.of(1000, 100));
        lt("rf_marry", "A Promise for Life", "Marry the one you love.", Category.FAMILY,
            List.of(Objective.of(Deed.MARRY, 1, "Married")), Reward.of(4000, 300).titled("Wed"));
        lt("rf_first_child", "A New Beginning", "Welcome your first son or daughter.", Category.FAMILY,
            List.of(Objective.of(Deed.CHILD, 1, "Children born")), Reward.of(4000, 300).titled("New Parent"));
        lt("rf_three_children", "Growing Family", "Raise three children.", Category.FAMILY,
            List.of(Objective.of(Deed.CHILD, 3, "Children born")), Reward.of(9000, 600).titled("Head of the Family"));
        // ------------------------------------------------------------------------------------------------- phase 5: the rest of section 6
        lt("lt_islands_5", "Island Hopper", "Set foot on five different islands.", Category.EXPLORATION,
            List.of(Objective.distinct(Deed.ISLAND, "", 5, "Islands explored")), Reward.of(2000, 150).titled("Island Hopper"));
        lt("lt_islands_25", "Cartographer", "Set foot on twenty-five different islands.", Category.EXPLORATION,
            List.of(Objective.distinct(Deed.ISLAND, "", 25, "Islands explored")), Reward.of(12000, 800).titled("Cartographer"));
        lt("lt_grand_line", "Into the Grand Line", "Sail out of the East Blue and into the Grand Line.", Category.EXPLORATION,
            List.of(Objective.of(Deed.SEA, "GRAND_LINE", 1, "Grand Line reached")), Reward.of(4000, 300).titled("Grand Line Rookie"));
        lt("lt_new_world", "The New World", "Cross the Grand Line and reach the New World beyond it.", Category.EXPLORATION,
            List.of(Objective.of(Deed.SEA, "NEW_WORLD", 1, "New World reached")), Reward.of(20000, 1200).titled("Worst Generation"));
        lt("lt_sail_10k", "Sea Legs", "Sail 10,000 blocks.", Category.NAVAL,
            List.of(Objective.of(Deed.SAIL, 10_000, "Blocks sailed")), Reward.of(3000, 200).titled("Sea Legs"));
        lt("lt_sail_100k", "Grand Voyager", "Sail 100,000 blocks.", Category.NAVAL,
            List.of(Objective.of(Deed.SAIL, 100_000, "Blocks sailed")), Reward.of(20000, 1200).titled("Grand Voyager"));
        lt("lt_wanted_3", "Wanted Everywhere", "Be wanted on three different islands.", Category.COMBAT,
            List.of(Objective.distinct(Deed.WANTED, "", 3, "Islands wanted on")), Reward.of(2500, 150).titled("Most Wanted"));
        lt("lt_clear_3", "Clean Slate", "Let the heat die down on three different islands.", Category.COMBAT,
            List.of(Objective.distinct(Deed.WANTED_CLEAR, "", 3, "Islands cleared")), Reward.of(3000, 200).titled("Gone Without a Trace"));
        lt("lt_wealth", "Treasure Hoard", "Own 10,000 Hexes at once, carried or banked.", Category.PROFESSIONS,
            List.of(Objective.reach(Deed.WEALTH, "", 10_000, "Hexes owned")), Reward.of(5000, 0).with("minecraft:diamond", 4).titled("Hoarder"));
        // the legendary bosses: a one-time quest each, beaten once, for good
        lt("lt_kraken", "Terror of the Deep", "Beat the Kraken where the map marks it: its eight tentacles, then the beast itself.", Category.COMBAT,
            List.of(Objective.of(Deed.KILL, "boss:kraken", 1, "The Kraken beaten")), Reward.of(25000, 1600).titled("Kraken Slayer"));
        lt("lt_dragon", "The Crimson Tyrant", "Beat Pyrrhax, the Red Dragon, on the island the map marks.", Category.COMBAT,
            List.of(Objective.of(Deed.KILL, "boss:dragon", 1, "Pyrrhax beaten")), Reward.of(25000, 1600).titled("Dragonslayer"));
        // the warlords: beaten once in the stronghold each holds, a title of each
        for (com.hexhaki.piece.npc.WarlordRules.Who who : com.hexhaki.piece.npc.WarlordRules.Who.lords()) {
            lt("lt_warlord_" + who.key, who.quest, "Beat " + who.label + " in the stronghold the map marks.", Category.COMBAT,
                List.of(Objective.of(Deed.KILL, "warlord:" + who.key, 1, who.label + " beaten")),
                Reward.of(who.hexes / 2, (int) Math.min(1600, Math.round(800 * who.worth))).titled(who.honour));
        }
        lt("lt_warlords", "Five Empty Thrones", "Beat all five warlords in their strongholds.", Category.COMBAT,
            List.of(Objective.distinct(Deed.KILL, "warlord:", 5, "Warlords beaten")), Reward.of(40000, 1600).titled("Throne Breaker"));
        // the long way: what a life at sea adds up to, each with its title
        lt("lt_beasts_100", "Open Season", "Beat a hundred sea beasts.", Category.COMBAT,
            List.of(Objective.of(Deed.KILL, "beast:", 100, "Sea beasts beaten")), Reward.of(22000, 1400).titled("Monster Hunter"));
        lt("lt_foes_5000", "One Against the World", "Beat five thousand of the sea's fighters.", Category.COMBAT,
            List.of(Objective.of(Deed.KILL, "npc:", 5000, "Enemy fighters beaten")), Reward.of(80000, 1600).titled("Army of One"));
        lt("lt_coated_500", "Black Knuckles", "Beat five hundred foes with Armament on.", Category.HAKI,
            List.of(Objective.of(Deed.KILL_COATED, "", 500, "Beaten with Armament on")), Reward.of(24000, 1400).titled("Black Knuckles"));
        lt("lt_dodges_5000", "Not a Scratch", "Dodge five thousand blows with Visual Haki.", Category.HAKI,
            List.of(Objective.of(Deed.DODGE, 5000, "Blows dodged")), Reward.of(45000, 1600).titled("Not a Scratch"));
        lt("lt_haki_all", "Every Colour", "Bring three kinds of Haki to their full 100 points.", Category.HAKI,
            List.of(Objective.distinct(Deed.MASTERED, "haki:", 3, "Kinds of Haki mastered")), Reward.of(60000, 1600).titled("Haki Sage"));
        lt("lt_clash_5", "King of Kings", "Win a clash of Conqueror's Haki against each of the five warlords.", Category.HAKI,
            List.of(Objective.distinct(Deed.CLASH, "warlord:", 5, "Warlords outwilled")), Reward.of(150000, 1600).titled("King of Kings"));
        lt("lt_renown_5b", "The Sea Knows", "Earn 5,000,000,000 in bounty.", Category.COMBAT,
            List.of(Objective.of(Deed.RENOWN, 5_000_000, "Thousands earned")), Reward.of(200000, 1600).titled("Priceless"));
        lt("lt_sink_500", "Ship Graveyard", "Sink five hundred enemy ships.", Category.NAVAL,
            List.of(Objective.of(Deed.SINK, 500, "Ships sunk")), Reward.of(70000, 1600).titled("Davy Jones"));
        lt("lt_sail_500k", "World's Edge", "Sail 500,000 blocks.", Category.NAVAL,
            List.of(Objective.of(Deed.SAIL, 500_000, "Blocks sailed")), Reward.of(100000, 1600).titled("World's Edge"));
        lt("lt_islands_60", "No Blank Spots", "Set foot on sixty different islands.", Category.EXPLORATION,
            List.of(Objective.distinct(Deed.ISLAND, "", 60, "Islands explored")), Reward.of(50000, 1600).titled("Worldwalker"));
        lt("lt_ruins_5", "Old Stones", "Find five kinds of places the old world left on the islands.", Category.EXPLORATION,
            List.of(Objective.distinct(Deed.RUIN, "", 5, "Kinds of places found")), Reward.of(3000, 200).titled("Ruin Hunter"));
        lt("lt_ruins_20", "The World Before", "Find twenty kinds of places the old world left on the islands.", Category.EXPLORATION,
            List.of(Objective.distinct(Deed.RUIN, "", 20, "Kinds of places found")), Reward.of(24000, 1200).titled("Keeper of Old Stones"));
        lt("lt_ruins_all", "Everything They Left", "Find every kind of place the old world left on the islands.", Category.EXPLORATION,
            List.of(Objective.distinct(Deed.RUIN, "", com.hexhaki.piece.ruin.Find.values().length, "Kinds of places found")),
            Reward.of(100000, 1600).titled("Heir of the Old World"));
        lt("lt_relic_1", "Left on a Stone", "Take a relic of the old world from its stone.", Category.EXPLORATION,
            List.of(Objective.of(Deed.RELIC, "", 1, "Relic taken")), Reward.of(3000, 200).titled("Light Fingers"));
        lt("lt_trials_5", "Kings, Bells, Steps, Fires, Mirrors", "Do each of the five trials the vaults of the old world hold.", Category.EXPLORATION,
            List.of(Objective.distinct(Deed.TRIAL, "", 5, "Kinds of trials done")), Reward.of(30000, 1200).titled("Riddle Reader"));
        lt("lt_vault_1", "What Sleeps Below", "Open a vault of the old world and beat its guardian.", Category.EXPLORATION,
            List.of(Objective.of(Deed.VAULT, "", 1, "Vault opened")), Reward.of(40000, 1600).titled("Vaultbreaker"));
        lt("lt_vaults_3", "Sun, Dragon, Deep", "Open each of the three vaults of the old world.", Category.EXPLORATION,
            List.of(Objective.distinct(Deed.VAULT, "", 3, "Kinds of vaults opened")), Reward.of(120000, 1600).titled("Bearer of Three Lights"));
        lt("lt_treasure_25", "X Marks the Spot", "Dig up twenty-five buried treasures.", Category.EXPLORATION,
            List.of(Objective.of(Deed.TREASURE, 25, "Treasures dug up")), Reward.of(24000, 1400).titled("Treasure Hunter"));
        lt("lt_fish_1000", "The One That Did Not Get Away", "Reel in a thousand catches.", Category.PROFESSIONS,
            List.of(Objective.of(Deed.FISH, 1000, "Catches")), Reward.of(20000, 1200).titled("Master Angler"));
        lt("lt_trades_500", "Open for Business", "Trade with civilians and cooks five hundred times.", Category.PROFESSIONS,
            List.of(Objective.of(Deed.TRADE, 500, "Trades")), Reward.of(20000, 1200).titled("Trade Prince"));
        lt("lt_fortune_1m", "All the Gold in the Sea", "Own 1,000,000 Hexes at once, carried or banked.", Category.PROFESSIONS,
            List.of(Objective.reach(Deed.WEALTH, "", 1_000_000, "Hexes owned")), Reward.of(80000, 0).titled("Midas"));
        lt("rf_fifty_friends", "Friends in Every Port", "Befriend fifty different civilians.", Category.RELATIONSHIPS,
            List.of(Objective.distinct(Deed.BEFRIEND, "", 50, "Different friends")), Reward.of(20000, 1200).titled("Friend to All"));
        // the Dread (legend/Dread): the seven great foes again, harder; each depth counts for those before it
        lt("lt_dread_1", "Into the Dread", "Beat three different great foes at Dread I or deeper.", Category.COMBAT,
            List.of(Objective.distinct(Deed.KILL, "dread:1:", 3, "Beaten at Dread I")), Reward.of(40000, 1600).titled("Dreadwalker"));
        lt("lt_dread_3", "No Light Left", "Beat three different great foes at Dread III or deeper.", Category.COMBAT,
            List.of(Objective.distinct(Deed.KILL, "dread:3:", 3, "Beaten at Dread III")), Reward.of(100000, 1600).titled("Eclipse"));
        lt("lt_dread_5_one", "Sweet Dreams", "Beat a great foe at Dread V.", Category.COMBAT,
            List.of(Objective.of(Deed.KILL, "dread:5:", 1, "Beaten at Dread V")), Reward.of(120000, 1600).titled("Living Nightmare"));
        lt("lt_dread_5", "Sovereign of the Seas", "Beat all seven great foes at Dread V.", Category.COMBAT,
            List.of(Objective.distinct(Deed.KILL, "dread:5:", 7, "Beaten at Dread V")), Reward.of(400000, 1600).titled("Sovereign of the Seas"));
        lt("lt_fortune", "A Captain's Fortune", "Own 250,000 Hexes at once, carried or banked.", Category.PROFESSIONS,
            List.of(Objective.reach(Deed.WEALTH, "", 250_000, "Hexes owned")), Reward.of(30000, 0).titled("Magnate"));
        lt("lt_rare_fish", "Lucky Line", "Reel in five of the sea's treasures.", Category.PROFESSIONS,
            List.of(Objective.of(Deed.FISH, "rare", 5, "Rare catches")), Reward.of(3500, 250).titled("Lucky Line"));
        lt("rf_romantic_dinner", "Romantic Dinner", "Share three meals with your partner (a meal in hand, right-click them).",
            Category.RELATIONSHIPS, List.of(Objective.of(Deed.FAMILY_GIFT, "partner:meal", 3, "Meals shared")), Reward.of(2500, 150).titled("Hopeless Romantic"));
        lt("rf_true_love", "True Love", "Win your partner's whole heart.", Category.RELATIONSHIPS,
            List.of(Objective.of(Deed.DEVOTED, 1, "Their whole heart")), Reward.of(6000, 400).titled("Beloved"));
        add(new QuestDef("rf_home", "A Place to Call Home", "Married, set a bed aboard your ship: a home for your family at sea.",
            Kind.LONG_TERM, Category.FAMILY, List.of(Objective.of(Deed.FURNISH, "*bed", 1, "Beds set aboard")), 1, "",
            Reward.of(3500, 250), "rf_marry", ""));
        lt("rf_provider", "Family Provider", "Give your family twenty gifts or meals.", Category.FAMILY,
            List.of(Objective.of(Deed.FAMILY_GIFT, 20, "Gifts and meals")), Reward.of(5000, 400).titled("Provider"));
        lt("rf_bonds", "Family Bonds", "Spend time with your children on thirty days.", Category.FAMILY,
            List.of(Objective.of(Deed.FAMILY_TALK, 30, "Days with them")), Reward.of(6000, 400).titled("Devoted Parent"));
        add(new QuestDef("rf_safe_haven", "Safe Haven", "Married, let the heat die down on the island your family lives on.",
            Kind.LONG_TERM, Category.FAMILY, List.of(Objective.of(Deed.HOME_SAFE, 1, "Your family's island cleared")), 1, "", Reward.of(3000, 200),
            "rf_marry", ""));
        // ------------------------------------------------------------------------------------------------- phase 5: faction quests
        // (a pirate's, and the neutral ones for anyone; done again every week, Quests' weekly turn)
        faction("fq_raid", "PIRATE", "Raid the Marines", "Sink three Marine ships.", Category.NAVAL,
            Objective.of(Deed.SINK, "sea:marine", 3, "Marine ships sunk"), Reward.of(1800, 250));
        faction("fq_escape", "PIRATE", "Slip the Net", "Let the heat on an island die down.", Category.COMBAT,
            Objective.of(Deed.WANTED_CLEAR, 1, "Islands escaped"), Reward.of(900, 150));
        faction("fq_rob", "PIRATE", "Light Purses", "Rob three civilians.", Category.COMBAT,
            Objective.of(Deed.ROB, 3, "Civilians robbed"), Reward.of(900, 150));
        faction("fq_bounty", "PIRATE", "A Bigger Poster", "Earn 500,000 bounty.", Category.COMBAT,
            Objective.of(Deed.RENOWN, "pirate", 500, "Thousands earned"), Reward.of(1200, 200));
        faction("fq_officers", "PIRATE", "Brass Buttons", "Beat five Marine officers.", Category.COMBAT,
            Objective.of(Deed.KILL, "npc:marine:officer", 5, "Marine officers beaten"), Reward.of(1500, 200));
        faction("fq_cargo", "PIRATE", "Sunken Cargo", "Reel in ten crates from wrecks.", Category.NAVAL,
            Objective.of(Deed.CRATE, 10, "Crates"), Reward.of(1200, 200));
        faction("fq_beasts", "", "Guard the Coast", "Beat a sea beast threatening the islands.", Category.COMBAT,
            Objective.of(Deed.KILL, "beast:", 1, "Sea beasts beaten"), Reward.of(2000, 300));
        faction("fq_escort", "", "Escort Duty", "Sail 2,000 blocks within 64 of a passenger ship, guarding her.", Category.NAVAL,
            Objective.of(Deed.SAIL, "escort", 2000, "Blocks sailed as escort"), Reward.of(1000, 150));
        faction("fq_explore", "", "Charting", "Set foot on three different islands.", Category.EXPLORATION,
            Objective.distinct(Deed.ISLAND, "", 3, "Islands"), Reward.of(800, 100));
        faction("fq_friends", "", "Good Neighbours", "Warm five different civilians to you.", Category.RELATIONSHIPS,
            Objective.distinct(Deed.CHAT, "", 5, "Civilians warmed"), Reward.of(700, 100));
        faction("fq_trade", "", "Merchant's Week", "Trade ten times.", Category.PROFESSIONS,
            Objective.of(Deed.TRADE, 10, "Trades"), Reward.of(800, 150));
        faction("fq_meals", "", "Feed the Crew", "Cook ten dishes.", Category.PROFESSIONS,
            Objective.of(Deed.COOK, 10, "Dishes"), Reward.of(700, 100));
        faction("fq_treasure", "", "Buried Riches", "Dig up a buried treasure.", Category.EXPLORATION,
            Objective.of(Deed.TREASURE, 1, "Treasures"), Reward.of(1500, 200));
        faction("fq_maintain", "", "Shipshape", "Mend 1,000 of hull.", Category.NAVAL,
            Objective.of(Deed.REPAIR, 1000, "Hull mended"), Reward.of(800, 150));
        faction("fq_fruit", "", "A Devil's Bounty", "Find a Devil Fruit with a map.", Category.EXPLORATION,
            Objective.of(Deed.TREASURE, "fruit", 1, "Fruits found"), Reward.of(3000, 300));
    }

    static void faction(String id, String side, String title, String about, Category category, Objective objective, Reward reward) {
        add(new QuestDef(id, title, about, Kind.FACTION, category, List.of(objective), 1, side, reward));
    }

    static {
        Dailies.all().forEach(QuestBook::add); // phase 3: the daily quests (open to a player only in the rotations drawn for them)
    }

    /** Phase 4: the powers the progression quests open (their last stage's {@code unlocks}). */
    public static final String ARMAMENT = "armament";
    public static final String OBSERVATION = "observation";
    public static final String CONQUEROR = "conqueror";
    public static final String RYOU = "ryou";
    public static final String FUTURE_SIGHT = "future_sight";
    public static final String ADVANCED_CONQUEROR = "advanced_conqueror";
    /**
     * Kingbreaker (fist/KingRules): no fighting style's, learned through its own chain, a Combat one, which opens once Ryou's trial is done.
     */
    public static final String KINGBREAKER = "kingbreaker";
    /** What its chain was called in a player's log before (the move it took the place of); what was done of it stays done. */
    static final String OLD_CHAIN = "pq_galaxy_impact_";

    /** A quest's id as a log may still have it, as it is now. */
    public static String now(String id) {
        return id.startsWith(OLD_CHAIN) ? "pq_" + KINGBREAKER + "_" + id.substring(OLD_CHAIN.length()) : id;
    }

    static {
        // phase 4: a level opens a power's progression quests but never grants the power itself. Each power is earned through
        // multi-stage quests built on the game's own mechanics, opponents, training and mastery (Ryou, for one, asks for Armament
        // mastery, strong enemies beaten with Armament on and a final trial), and the climb is meant to be long: three stages a power,
        // the last a trial; each opens at its level and after the stage before
        chain(ARMAMENT, 25, "Normal Armament", new Object[][] {
            {"Hard Lessons", "Toughen the body the hard way: fight and win, again and again.",
                List.of(Objective.of(Deed.KILL, "npc:", 25, "Enemy fighters beaten"), Objective.of(Deed.KILL, "mob", 50, "Creatures beaten")),
                Reward.of(2500, 150)},
            {"Grit", "Stand against the officers of the other side.",
                List.of(Objective.of(Deed.KILL, "*:officer", 5, "Officers beaten")), Reward.of(3500, 200)},
            {"Trial: The Unbreakable", "Beat a captain of the other side. Your will hardens into Armament.",
                List.of(Objective.of(Deed.KILL, "*:captain", 1, "Captains beaten")), Reward.of(6000, 400).titled("Iron Will")}});
        chain(OBSERVATION, 50, "Visual Haki", new Object[][] {
            {"Stillness", "Learn patience at the rail and among people.",
                List.of(Objective.of(Deed.FISH, 30, "Catches"), Objective.distinct(Deed.CHAT, "", 10, "Civilians who warmed to you")),
                Reward.of(5000, 200)},
            {"Read the Fight", "Fight until you feel the blows before they come.",
                List.of(Objective.of(Deed.KILL, "npc:", 60, "Enemy fighters beaten")), Reward.of(7000, 300)},
            {"Trial: Ten Eyes", "Beat five officers of the other side. Their every move speaks to you now.",
                List.of(Objective.of(Deed.KILL, "*:officer", 5, "Officers beaten")), Reward.of(10000, 500).titled("Far-Sighted")}});
        chain(CONQUEROR, 100, "Conqueror's Haki", new Object[][] {
            {"A Name to Fear", "Earn 1,000,000 in bounty.",
                List.of(Objective.of(Deed.RENOWN, 1000, "Thousands earned")), Reward.of(12000, 400)},
            {"Command the Field", "Beat five captains of the other side.",
                List.of(Objective.of(Deed.KILL, "*:captain", 5, "Captains beaten")), Reward.of(16000, 600)},
            {"Trial: The King of the Deep", "Beat a sea beast. Something in you that was asleep wakes.",
                List.of(Objective.of(Deed.KILL, "beast:", 1, "Sea beasts beaten")), Reward.of(25000, 800).titled("Born King")}});
        chain(RYOU, 175, "Ryou", new Object[][] {
            {"Master of the Coat", "Put 50 points into Armament (your log, P: Haki).",
                List.of(Objective.reach(Deed.MASTERY, "attr:ARMAMENT", 50, "Armament points")), Reward.of(20000, 600)},
            {"Coated Fists", "Beat fifty enemy fighters with Armament on.",
                List.of(Objective.of(Deed.KILL_COATED, "npc:", 50, "Beaten with Armament on")), Reward.of(28000, 800)},
            {"Trial: Through the Hide", "Beat a sea beast with Armament on. Your Haki flows past the skin.",
                List.of(Objective.of(Deed.KILL_COATED, "beast:", 1, "Sea beasts beaten coated")), Reward.of(40000, 1200).titled("Flowing Haki")}});
        chain(FUTURE_SIGHT, 250, "Advanced Visual", new Object[][] {
            {"Deep Listening", "Put 50 points into Visual (your log, P: Haki).",
                List.of(Objective.reach(Deed.MASTERY, "attr:VISUAL", 50, "Visual points")), Reward.of(35000, 800)},
            {"Untouched", "Dodge three hundred blows with Visual Haki.",
                List.of(Objective.of(Deed.DODGE, 300, "Blows dodged")), Reward.of(45000, 1000)},
            {"Trial: A Step Ahead", "Beat ten captains of the other side. You see what comes before it does.",
                List.of(Objective.of(Deed.KILL, "*:captain", 10, "Captains beaten")), Reward.of(60000, 1600).titled("Seer")}});
        chain(ADVANCED_CONQUEROR, 350, "Advanced Conqueror's Haki", new Object[][] {
            {"A Yonko's Will", "Put 75 points into Conqueror (your log, P: Haki).",
                List.of(Objective.reach(Deed.MASTERY, "attr:CONQUEROR", 75, "Conqueror points")), Reward.of(60000, 1200)},
            {"Lord of the Seas", "Beat five sea beasts.",
                List.of(Objective.of(Deed.KILL, "beast:", 5, "Sea beasts beaten")), Reward.of(80000, 1600)},
            {"Trial: A Clash of Wills", "Charge a Conqueror's release before a warlord, meet his and win the clash. The Haki that coats is the winner's.",
                List.of(Objective.of(Deed.CLASH, "warlord:", 1, "Clashes won against warlords")), Reward.of(120000, 1600).titled("Supreme King")}});
        chain(KINGBREAKER, 200, "Kingbreaker", Category.COMBAT, "pq_" + RYOU + "_3", new Object[][] {
            {"Iron Knuckles", "Put 60 points into Armament (your log, P: Haki).",
                List.of(Objective.reach(Deed.MASTERY, "attr:ARMAMENT", 60, "Armament points")), Reward.of(30000, 800)},
            {"A Hundred Fists", "Beat a hundred enemy fighters with Armament on.",
                List.of(Objective.of(Deed.KILL_COATED, "npc:", 100, "Beaten with Armament on")), Reward.of(40000, 1000)},
            {"Trial: Break a King", "Beat a warlord with Armament on. Your fist goes on where your arm ends.",
                List.of(Objective.of(Deed.KILL_COATED, "warlord:", 1, "Warlords beaten coated")),
                Reward.of(60000, 1600).titled("Kingbreaker")}});
    }

    /**
     * A power's chain: its stages {title, about, objectives, reward} as "pq_&lt;power&gt;_1" to "_3", each open from {@code level} and
     * after the one before, the last unlocking {@code power}.
     */
    static void chain(String power, int level, String name, Object[][] stages) {
        chain(power, level, name, Category.HAKI, "", stages);
    }

    /** A power's chain in {@code category}, its first stage open only after quest {@code after} ("" none) is done. */
    @SuppressWarnings("unchecked")
    static void chain(String power, int level, String name, Category category, String after, Object[][] stages) {
        for (int i = 0; i < stages.length; i++) {
            Object[] s = stages[i];
            String id = "pq_" + power + "_" + (i + 1);
            String about = s[1] + " (" + name + ", stage " + (i + 1) + " of " + stages.length + ")";
            add(new QuestDef(id, (String) s[0], about, Kind.PROGRESSION, category, (List<Objective>) s[2], level, "", (Reward) s[3],
                i == 0 ? after : "pq_" + power + "_" + i, i == stages.length - 1 ? power : ""));
        }
    }

    /** The quest whose completion opens {@code power} (its chain's last stage). */
    public static QuestDef unlocking(String power) {
        for (QuestDef q : ALL.values()) {
            if (power.equals(q.unlocks())) {
                return q;
            }
        }
        return null;
    }

    /** The first stage of {@code power}'s chain (its level, its title). */
    public static QuestDef first(String power) {
        return ALL.get("pq_" + power + "_1");
    }

    private QuestBook() {
    }

    static void lt(String id, String title, String about, Category category, List<Objective> objectives, Reward reward) {
        add(new QuestDef(id, title, about, Kind.LONG_TERM, category, objectives, 1, "", reward));
    }

    public static void add(QuestDef q) {
        if (ALL.putIfAbsent(q.id(), q) != null) {
            throw new IllegalStateException("two quests with the id " + q.id());
        }
        counting = null;
    }

    /** The quests with an objective of {@code deed}, in the book's order: a deed is weighed against these alone. */
    public static List<QuestDef> counting(Deed deed) {
        Map<Deed, List<QuestDef>> by = counting;
        if (by == null) {
            by = new EnumMap<>(Deed.class);
            for (QuestDef q : ALL.values()) {
                for (Objective o : q.objectives()) {
                    List<QuestDef> quests = by.computeIfAbsent(o.deed(), d -> new ArrayList<>());
                    if (!quests.contains(q)) {
                        quests.add(q);
                    }
                }
            }
            counting = by;
        }
        return Collections.unmodifiableList(by.getOrDefault(deed, List.of()));
    }

    public static QuestDef get(String id) {
        return ALL.get(id);
    }

    public static List<QuestDef> all() {
        return Collections.unmodifiableList(new ArrayList<>(ALL.values()));
    }
}
