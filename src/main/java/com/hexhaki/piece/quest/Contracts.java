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
 * The contracts on the towns' boards (pure): work for an evening, new every week ({@link Dailies#week}), from three crates for a merchant to
 * a warlord's fall. What they pay stands beside what the deed itself brings, never above it: nobody opens a vault for its contract alone.
 * Their ids are kept in players' saves and never change.
 */
public final class Contracts {
    static final List<Dailies.Template> ALL = new ArrayList<>();

    static {
        Predicate<Dailies.Who> any = w -> true;
        Predicate<Dailies.Who> pirate = Dailies.Who::pirate;
        Predicate<Dailies.Who> ship = Dailies.Who::ship;
        // ------------------------------------------------------------------------------------------------- relics, trials and vaults
        add("relic", "Off Its Stone", "A collector pays for proof the old relics are real. Take one from its stone.", Category.EXPLORATION, 40, "",
            Objective.of(Deed.RELIC, 1, "Relics taken"), Reward.of(3500, 3000), any);
        add("relics", "Three Keys", "A door without a handle wants three. Take three different relics from their stones.", Category.EXPLORATION, 70, "",
            Objective.distinct(Deed.RELIC, "", 3, "Different relics taken"), Reward.of(8000, 7500).with("minecraft:diamond", 3), any);
        add("trials", "Riddles of the Old World", "Kings, bells, steps, fires, mirrors. Get through four trials of the vaults.", Category.EXPLORATION, 60, "",
            Objective.of(Deed.TRIAL, 4, "Trials done"), Reward.of(6000, 5000), any);
        add("vault", "Twenty Minutes", "The door gives no more than that. Open a vault to its end and beat its guardian.", Category.EXPLORATION, 90, "",
            Objective.of(Deed.VAULT, 1, "Vaults opened"), Reward.of(12000, 12000), any);
        // ------------------------------------------------------------------------------------------------- the old world's places
        add("explore", "Charting", "The harbour master's chart is mostly guesswork. Set foot on three different islands.", Category.EXPLORATION, 1, "",
            Objective.distinct(Deed.ISLAND, "", 3, "Islands walked"), Reward.of(800, 500), any);
        add("places", "Where They Once Lived", "Find three places of the old world where you have not been yet.", Category.EXPLORATION, 5, "",
            Objective.of(Deed.RUIN, 3, "Places found"), Reward.of(1600, 1200), any);
        add("dust", "Dust and Gold", "Open ten chests or barrels the old world left behind.", Category.EXPLORATION, 10, "",
            Objective.of(Deed.LOOT, 10, "Old chests opened"), Reward.of(1800, 1500), any);
        add("treasure", "Buried Riches", "Somebody's grandfather swore it was there. Dig up two buried treasures.", Category.EXPLORATION, 15, "",
            Objective.of(Deed.TREASURE, 2, "Treasures dug up"), Reward.of(1800, 1500), any);
        add("fruit", "A Devil's Bounty", "Find a Devil Fruit with a map.", Category.EXPLORATION, 15, "",
            Objective.of(Deed.TREASURE, "fruit", 1, "Fruits found"), Reward.of(3000, 2500), any);
        // ------------------------------------------------------------------------------------------------- the great foes
        add("beasts", "Guard the Coast", "Three boats lost this month. Beat three sea beasts.", Category.COMBAT, 30, "",
            Objective.of(Deed.KILL, "beast:", 3, "Sea beasts beaten"), Reward.of(3000, 2400), any);
        add("hunt", "Big Game", "The tavern has room on its wall. Beat six sea beasts.", Category.COMBAT, 60, "",
            Objective.of(Deed.KILL, "beast:", 6, "Sea beasts beaten"), Reward.of(5500, 5000), any);
        add("kraken", "The Deep Answers", "Eight arms, and then the rest of it. Beat the Kraken.", Category.COMBAT, 110, "",
            Objective.of(Deed.KILL, "boss:kraken", 1, "The Kraken beaten"), Reward.of(10000, 10000), any);
        add("dragon", "Fire Over the Water", "Nobody has sailed past that island in a year. Beat Pyrrhax, the Red Dragon.", Category.COMBAT, 150, "",
            Objective.of(Deed.KILL, "boss:dragon", 1, "Pyrrhax beaten"), Reward.of(12000, 12000), any);
        add("warlord", "An Empty Throne", "Five strongholds, five names nobody says aloud. Beat a warlord.", Category.COMBAT, 120, "",
            Objective.of(Deed.KILL, "warlord:", 1, "Warlords beaten"), Reward.of(12000, 12000), any);
        add("clash", "Will Against Will", "Win a clash of Conqueror's Haki against a warlord.", Category.HAKI, 150, "",
            Objective.of(Deed.CLASH, 1, "Clashes won"), Reward.of(7000, 5000), Dailies.Who::conqueror);
        // ------------------------------------------------------------------------------------------------- the Marines
        add("raid", "Raid the Marines", "Sink three Marine ships.", Category.NAVAL, 10, "PIRATE",
            Objective.of(Deed.SINK, "sea:marine", 3, "Marine ships sunk"), Reward.of(1800, 1500), ship);
        add("harbour", "A Quiet Harbour", "Too many uniforms on the pier. Beat twenty-five Marines.", Category.COMBAT, 12, "PIRATE",
            Objective.of(Deed.KILL, "npc:marine", 25, "Marines beaten"), Reward.of(1800, 1500), pirate);
        add("officers", "Brass Buttons", "Beat five Marine officers.", Category.COMBAT, 15, "PIRATE",
            Objective.of(Deed.KILL, "npc:marine:officer", 5, "Marine officers beaten"), Reward.of(1800, 1500), pirate);
        add("marine_isle", "Strike Their Colours", "Take an island from the Marines who hold it.", Category.COMBAT, 80, "PIRATE",
            Objective.of(Deed.SIEGE, "marine", 1, "Marine islands taken"), Reward.of(9000, 9000), pirate);
        add("escape", "Slip the Net", "Let the heat on two different islands die down.", Category.COMBAT, 5, "PIRATE",
            Objective.distinct(Deed.WANTED_CLEAR, "", 2, "Islands gone quiet"), Reward.of(1100, 800), pirate);
        add("walls", "A Name on Every Wall", "Be wanted on two different islands.", Category.COMBAT, 10, "PIRATE",
            Objective.distinct(Deed.WANTED, "", 2, "Islands wanted on"), Reward.of(1200, 900), pirate);
        add("bounty", "A Bigger Poster", "Earn 500,000 in bounty.", Category.COMBAT, 5, "PIRATE",
            Objective.of(Deed.RENOWN, "pirate", 500, "Thousands earned"), Reward.of(1200, 900), pirate);
        // ------------------------------------------------------------------------------------------------- pirates and other players
        add("rivals", "No Room for Two", "Sink three pirate ships.", Category.NAVAL, 12, "", Objective.of(Deed.SINK, "sea:pirate", 3, "Pirate ships sunk"),
            Reward.of(1800, 1500), ship);
        add("crews", "Rival Colours", "They were here first. Beat twenty-five pirates.", Category.COMBAT, 12, "",
            Objective.of(Deed.KILL, "npc:pirate", 25, "Pirates beaten"), Reward.of(1800, 1500), any);
        add("captains", "Three Captains Down", "Beat three captains, of either side.", Category.COMBAT, 40, "",
            Objective.of(Deed.KILL, "*:captain", 3, "Captains beaten"), Reward.of(3500, 3000), any);
        add("pirate_isle", "Under New Rule", "Take an island from the pirates who hold it.", Category.COMBAT, 80, "",
            Objective.of(Deed.SIEGE, "pirate", 1, "Pirate islands taken"), Reward.of(9000, 9000), any);
        add("head", "A Price on Their Head", "Collect the bounty on another player, one not of your crew.", Category.COMBAT, 30, "",
            Objective.of(Deed.HEAD, 1, "Bounties collected"), Reward.of(3000, 2500), any);
        add("coated", "Iron and Will", "Beat twenty-five fighters with Armament on.", Category.HAKI, 1, "",
            Objective.of(Deed.KILL_COATED, "npc:", 25, "Beaten with Armament on"), Reward.of(3000, 2400), Dailies.Who::armament);
        add("rob", "Light Purses", "Rob three civilians.", Category.COMBAT, 1, "PIRATE", Objective.of(Deed.ROB, 3, "Civilians robbed"),
            Reward.of(900, 600), pirate);
        // ------------------------------------------------------------------------------------------------- the sea
        add("event", "When the Sea Calls", "Lend a hand in a world event, and see it won.", Category.COMBAT, 5, "",
            Objective.of(Deed.EVENT, 1, "World events won"), Reward.of(2500, 2000), any);
        add("cargo", "Sunken Cargo", "Reel in ten crates from the water.", Category.NAVAL, 5, "", Objective.of(Deed.CRATE, 10, "Crates reeled in"),
            Reward.of(1200, 900), any);
        add("escort", "Escort Duty", "Sail 2,000 blocks within 64 of a passenger ship, guarding her.", Category.NAVAL, 1, "",
            Objective.of(Deed.SAIL, "escort", 2000, "Blocks sailed as escort"), Reward.of(1000, 800), ship);
        add("voyage", "The Long Way Round", "Sail 6,000 blocks.", Category.NAVAL, 1, "", Objective.of(Deed.SAIL, 6000, "Blocks sailed"),
            Reward.of(1500, 1000), ship);
        add("maintain", "Shipshape", "Mend 1,000 of hull.", Category.NAVAL, 1, "", Objective.of(Deed.REPAIR, 1000, "Hull mended"),
            Reward.of(800, 600), ship);
        // ------------------------------------------------------------------------------------------------- the towns and the people in them
        add("friends", "Good Neighbours", "Warm five different people to you.", Category.RELATIONSHIPS, 1, "",
            Objective.distinct(Deed.CHAT, "", 5, "People warmed to you"), Reward.of(700, 400), any);
        add("trade", "Merchant's Week", "Trade ten times.", Category.PROFESSIONS, 1, "", Objective.of(Deed.TRADE, 10, "Trades"),
            Reward.of(800, 500), any);
        add("meals", "Feed the Crew", "Cook fifteen dishes.", Category.PROFESSIONS, 1, "", Objective.of(Deed.COOK, 15, "Dishes cooked"),
            Reward.of(700, 450), any);
        add("rare", "Lucky Line", "Reel in one of the sea's treasures.", Category.PROFESSIONS, 1, "",
            Objective.of(Deed.FISH, "rare", 1, "Rare catches"), Reward.of(1200, 900), any);
        add("home", "Time for Them", "Five gifts or meals for your family.", Category.FAMILY, 1, "",
            Objective.of(Deed.FAMILY_GIFT, 5, "Gifts and meals"), Reward.of(900, 600), w -> w.partner() || w.child());
    }

    private Contracts() {
    }

    private static void add(String id, String title, String about, Category category, int level, String side, Objective objective, Reward reward,
        Predicate<Dailies.Who> suits) {
        ALL.add(new Dailies.Template(new QuestDef("fq_" + id, title, about, Kind.FACTION, category, List.of(objective), level, side, reward),
            w -> (side.isEmpty() || side.equals(w.side())) && suits.test(w)));
    }

    /** Every contract there is (QuestBook lists them). */
    public static List<QuestDef> all() {
        List<QuestDef> out = new ArrayList<>();
        for (Dailies.Template t : ALL) {
            out.add(t.quest());
        }
        return out;
    }
}
