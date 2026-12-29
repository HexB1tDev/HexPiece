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

import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.quest.QuestDef.Objective;

/**
 * What a quest shows beside its words (pure): the item it is known by on a board and in the log, a training's symbol, and where what it
 * asks for is found.
 */
public final class Hints {
    private Hints() {
    }

    /** The symbol of the power a training opens, or null for any other quest. */
    public static Glyph glyph(QuestDef q) {
        if (q.kind() != QuestDef.Kind.PROGRESSION) {
            return null;
        }
        return switch (power(q)) {
            case QuestBook.ARMAMENT -> Glyph.GAUNTLET;
            case QuestBook.OBSERVATION -> Glyph.EYE;
            case QuestBook.CONQUEROR -> Glyph.CROWN;
            case QuestBook.RYOU -> Glyph.WIND;
            case QuestBook.FUTURE_SIGHT -> Glyph.SPARKLE;
            case QuestBook.ADVANCED_CONQUEROR -> Glyph.BOLT;
            default -> Glyph.STRENGTH;
        };
    }

    /** The power the training {@code q} leads to ("" none): its chain's last stage opens it. */
    public static String power(QuestDef q) {
        int from = q.id().indexOf('_') + 1;
        int to = q.id().lastIndexOf('_');
        return q.kind() != QuestDef.Kind.PROGRESSION || to <= from ? "" : q.id().substring(from, to);
    }

    /** The item {@code q} is known by. */
    public static String icon(QuestDef q) {
        Objective o = q.objectives().get(0);
        String f = o.filter();
        return switch (o.deed()) {
            case KILL, KILL_COATED -> f.startsWith("npc:marine") || f.startsWith("*:officer") ? "minecraft:iron_sword" : f.startsWith("npc:pirate") ? "hexhaki:jewel_skull_doubloon"
                : f.startsWith("*:captain") ? "hexhaki:jewel_skull_ring" : f.startsWith("beast:") ? "minecraft:trident" : f.startsWith("boss:kraken") ? "hexhaki:trove_krakenling"
                : f.startsWith("boss:dragon") ? "hexhaki:trove_wings" : f.startsWith("warlord:") ? "hexhaki:jewel_ruby_crown" : f.startsWith("dread:") ? "hexhaki:trove_horns"
                : f.startsWith("mob") ? "minecraft:bow" : o.deed() == Deed.KILL_COATED ? "minecraft:netherite_sword" : "minecraft:golden_sword";
            case HEAD, RENOWN, WANTED, WANTED_CLEAR -> "hexhaki:wanted_poster";
            case CLASH -> "hexhaki:jewel_trident_crown";
            case DODGE -> "minecraft:feather";
            case MASTERED, MASTERY -> f.contains("STRENGTH") ? "minecraft:iron_ingot" : "minecraft:netherite_ingot";
            case SINK -> "hexhaki:fleet_cannonball";
            case REPAIR, SHIP_FIT, SHIP_LOOK -> "hexhaki:shipwright_hammer";
            case SHIP_BUY -> "hexhaki:ship_wheel";
            case FURNISH -> "hexhaki:berth_kit";
            case SAIL -> "hexhaki:ship_sail";
            case CRATE -> "hexhaki:fleet_crate";
            case COOK -> "hexhaki:cookbook";
            case FISH -> "minecraft:fishing_rod";
            case TRADE -> "hexhaki:hexes_handful";
            case ROB -> "hexhaki:hexes_pouch";
            case WEALTH -> "hexhaki:hexes";
            case TREASURE -> f.startsWith("fruit") ? "hexhaki:mera_mera_no_mi" : "hexhaki:treasure_map_rare";
            case ISLAND -> "minecraft:filled_map";
            case SEA -> "hexhaki:eternal_pose";
            case RUIN -> "hexhaki:gilded_stone";
            case LOOT -> "hexhaki:cargo_chest_kit";
            case RELIC -> o.distinct() ? "hexhaki:relic_king_signet" : "hexhaki:relic_sun_eye";
            case TRIAL -> "hexhaki:worn_gilded_stone";
            case VAULT -> o.distinct() ? "hexhaki:relic_dragon_fang" : "hexhaki:jewel_jewel_chest";
            case TROVE -> "hexhaki:trove_star";
            case SIEGE -> "minecraft:goat_horn";
            case EVENT, HOME_SAFE -> "minecraft:bell";
            case JOB -> "minecraft:writable_book";
            case CHAT, BEFRIEND -> "minecraft:poppy";
            case DATE, DEVOTED -> "hexhaki:jewel_heart_ruby";
            case MARRY -> "hexhaki:jewel_diamond_solitaire";
            case CHILD, FAMILY_GIFT -> "minecraft:cake";
            case FAMILY_TALK -> "minecraft:book";
            case LEVEL -> "minecraft:experience_bottle";
        };
    }

    /** Where what {@code o} asks for is found, or how it is done. */
    public static String where(Objective o) {
        String f = o.filter();
        return switch (o.deed()) {
            case KILL -> f.startsWith("npc:marine") ? "Marines hold islands of their own, patrol the towns and sail the seas."
                : f.startsWith("npc:pirate") ? "Pirates hold islands of their own, roam the shores and sail the seas."
                : f.startsWith("npc:") ? "Marines and pirates walk the islands and sail the seas; the ones who hold an island are many."
                : f.startsWith("*:officer") ? "Officers stand among the fighters of a ship's crew and of a held island."
                : f.startsWith("*:captain") ? "A captain leads every ship's crew and every held island."
                : f.startsWith("beast:") ? "Sea beasts hunt in deep water, far from any shore."
                : f.startsWith("boss:kraken") ? "The Kraken's waters are marked on the map (P, Map)."
                : f.startsWith("boss:dragon") ? "Pyrrhax's island is marked on the map (P, Map)."
                : f.startsWith("warlord:") ? "Each of the five strongholds is marked on the map (P, Map)."
                : f.startsWith("dread:") ? "Set a Dread on the Legend page before the fight."
                : f.startsWith("mob") ? "The creatures of the night, on any island." : "Anywhere on the seas.";
            case KILL_COATED -> "Put Armament on before the last blow.";
            case HEAD -> "Beat a player with a bounty who is not in your crew. Theirs is never taken from them.";
            case CLASH -> "Meet a warlord's Conqueror's Haki with your own.";
            case DODGE -> "Keep Observation on while somebody strikes at you.";
            case RENOWN -> "Every foe beaten, ship sunk and law broken adds to a bounty.";
            case WANTED -> "Rob, fight or sink ships near an island until its Marines hunt you.";
            case WANTED_CLEAR -> "Stay out of sight of an island's Marines until its stars are gone.";
            case SINK -> "Ships of every flag cross open water. Cannonballs or a boarding both do.";
            case REPAIR -> "Use the Shipwright's Hammer on a hull that was hit.";
            case SHIP_BUY, SHIP_FIT, SHIP_LOOK -> "With the Shipwright's Hammer in hand: it opens the shipyard.";
            case FURNISH -> "Set furniture on a ship's deck.";
            case SAIL -> f.startsWith("escort") ? "Keep your ship within 64 blocks of a passenger ship." : "Aboard a ship under way, at her wheel or on her deck.";
            case CRATE -> "They float where a ship went down. Use the Boarding Hook on them.";
            case COOK -> f.startsWith("new:") ? "A galley and its Cookbook: each food counts the first time." : "At a galley, with the Cookbook.";
            case FISH -> f.startsWith("rare") ? "Cast in open sea, far from shore." : "Cast a rod into any water.";
            case TRADE -> "Talk to a civilian or a cook and choose to trade.";
            case ROB -> "Talk to a civilian and choose to rob them. The Marines will hear of it.";
            case WEALTH -> "What you carry and what is in the bank count together.";
            case TREASURE -> f.startsWith("fruit") ? "Follow a treasure map: the rarer it is, the likelier a fruit." : "Follow a treasure map to its X and dig.";
            case ISLAND -> "Step ashore where you have not been. The map (P, Map) shows what is near.";
            case SEA -> "The map (P, Map) shows where each sea ends.";
            case RUIN -> "Temples, towers, wrecks and stones stand on most islands. Only new ones count.";
            case LOOT -> "In the old world's places. Each holds something new for you every few hours.";
            case RELIC -> "On a stone in some places of the old world. A vault's door names three and leads you to them.";
            case TRIAL, VAULT -> "One vault under each sea: the Sun in the East Blue, the Dragon in the Grand Line, the Deep in the New World.";
            case TROVE -> "Ten in all, one of each in the world: with the great foes, in the vaults, in the deepest chests.";
            case SIEGE -> "Beat everyone who holds an island, and their captain.";
            case EVENT -> "They come by themselves. The log and the screen show when and where.";
            case JOB -> "Take them at a town's quest board.";
            case CHAT, BEFRIEND -> "Talk to the people of a town, bring them what they like.";
            case DATE, MARRY, DEVOTED -> "Talk to somebody who already likes you, and keep at it.";
            case CHILD -> "The Family page of the log shows how things stand.";
            case FAMILY_GIFT -> "Hold a gift or a meal and use it on them.";
            case FAMILY_TALK -> "Talk to one of your children, once a day.";
            case HOME_SAFE -> "Let the heat die down on the island your family lives on.";
            case MASTERED, MASTERY -> "Put points in it on the " + (f.contains("STRENGTH") ? "Masteries" : "Haki") + " page (P).";
            case LEVEL -> "Everything you do at sea gives XP.";
        };
    }
}
