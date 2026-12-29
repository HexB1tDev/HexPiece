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

/**
 * Every deed a quest counts, posted by the system where it happens (server/Quests.post), with a
 * detail that a quest's objective may filter on (a beast's kind, a civilian's UUID, a food's id). By name (saved so): never rename.
 */
public enum Deed {
    /** A foe beaten; detail "npc:pirate", "npc:marine", "civilian", "player", "mob", "beast:&lt;kind&gt;". */
    KILL,
    /** A ship sunk; detail "sea" (the sea's own) or "player" (another captain's), then ":&lt;side&gt;" (pirate, marine, civilian). */
    SINK,
    /** Health put back in a hull (count: the health). */
    REPAIR,
    /** A floating crate reeled in from a wreck. */
    CRATE,
    /** A dish made; detail its item's id; "new:" before it the first time this player made it. */
    COOK,
    /** A catch reeled in. */
    FISH,
    /** A buried treasure opened (detail "fruit" if it held the world's fruit). */
    TREASURE,
    /** A civilian robbed (detail their UUID). */
    ROB,
    /** A trade with a civilian or a cook (detail their UUID). */
    TRADE,
    /** A civilian come to count the player a friend (detail their UUID). */
    BEFRIEND,
    /** Courting a civilian (detail their UUID). */
    DATE,
    /** Married (detail the partner's UUID). */
    MARRY,
    /** A child born to the player (detail the child's UUID). */
    CHILD,
    /** A gift to the player's partner or child, or a meal for them (detail "partner" or "child"). */
    FAMILY_GIFT,
    /** A talk with one of the player's children (detail the child's UUID). */
    FAMILY_TALK,
    /** Bounty gained (count: the amount, in thousands of berries). */
    RENOWN,
    /** A blow dodged with Observation. */
    DODGE,
    /** A ship of the player's own launched. */
    SHIP_BUY,
    /** A fitting installed on a ship (detail its slot). */
    SHIP_FIT,
    /** A ship's look applied, or her hull refitted. */
    SHIP_LOOK,
    /** A piece of furniture set aboard (detail its id). */
    FURNISH,
    /** A level reached (count: 1 each; detail the level). */
    LEVEL,
    /**
     * A mastery brought to its top (5.7.0: an attribute at 1000 points, Visual's at 100); detail "style:&lt;style&gt;" (Combat) or
     * "haki:&lt;attribute&gt;" (Armament, Visual or Conqueror, once its quests are done).
     */
    MASTERED,
    /** A talk a civilian warmed to (its trust up; detail their UUID). */
    CHAT,
    /** Where an attribute stands now (count: its points; detail "attr:&lt;attribute&gt;"), posted now and then (5.7.0). */
    MASTERY,
    /** A foe beaten with Armament on (the detail as KILL's). */
    KILL_COATED,
    /** Phase 5: an island set foot on (detail its number, wanted/WantedRules.island). */
    ISLAND,
    /** A place of the old world found (detail its kind, ruin/Find's key). */
    RUIN,
    /** A relic of the old world taken from its stone (detail its id, vault/Relic). */
    RELIC,
    /** A trial of a vault done (detail its kind, ruin/VaultPlan.Trial). */
    TRIAL,
    /** A vault of the old world opened to its end (detail its kind, ruin/Find's key). */
    VAULT,
    /** A sea sailed into (detail its name, world/Seas.Sea). */
    SEA,
    /** Phase 5: blocks sailed aboard a ship under way (count: the blocks). */
    SAIL,
    /** Phase 5: wanted on an island (detail its number), the first star there. */
    WANTED,
    /** Phase 5: an island's stars gone cool (detail its number). */
    WANTED_CLEAR,
    /** Phase 5: the heat gone from the island the player's family lives on (FamilyServer.homeIsland); detail: the island. */
    HOME_SAFE,
    /** Phase 5: the player's partner's trust at its top (detail the partner's UUID). */
    DEVOTED,
    /** Phase 5: the Hexes the player owns, carried and banked (count: how many; a value reached). */
    WEALTH,
    /** A clash of Conqueror's Haki won (detail "warlord:&lt;key&gt;"). */
    CLASH,
    /** The bounty on another player collected (server/PlayerBounty). */
    HEAD,
    /** A chest or a barrel of the old world opened with something new in it (detail the place's kind, ruin/Find's key). */
    LOOT,
    /** An island taken from those who held it (detail their side: "marine" or "pirate"). */
    SIEGE,
    /** One of the ten named treasures found (detail its id, treasure/Trove). */
    TROVE,
    /** A hand in a world event that was won (detail the event's name). */
    EVENT,
    /** A quest from a town's board done (detail "job", "contract" or "training"). */
    JOB
}
