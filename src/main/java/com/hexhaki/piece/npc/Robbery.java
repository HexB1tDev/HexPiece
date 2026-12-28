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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.cooking.Seafood;
import com.hexhaki.piece.hexes.HexRules;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * A pirate's robbery of a townsperson ("Hand over your valuables.", npc/SeaTalk.Choice.ROB), pure; server/RobberyServer does it.
 *
 * <p>One try for each pirate at each townsperson, whatever came of it ({@link #ALREADY} after it): no robbing the same one twice, no
 * trying again and again until it works. Its answer ({@link #outcome}) by the robber's bounty and its own temper: a Yonko's bounty
 * ({@link #DARE_NOT} and over) and it hands everything over, shaking ({@link #SHAKING}, more of it); else, by chance, it hands it over and
 * runs ({@link #HAND_OVER}), runs off to fetch the Marine nearest ({@link #FETCH}, only with one within reach), or puts up its fists
 * ({@link #FIGHT}); the bigger the bounty, the fewer dare. What it hands over is its trade's ({@link #loot}): a cook's dishes of the
 * owner's seafood, a fisher's catch, a shipwright's timber and iron, a merchant's Hexes and gold... Each answer is said in its temper's
 * own words ({@link #line}), several each.
 */
public final class Robbery {
    /** What came of it. */
    public static final int HAND_OVER = 0;
    public static final int SHAKING = 1;
    public static final int FETCH = 2;
    public static final int FIGHT = 3;
    public static final int ALREADY = 4;
    /** From this bounty band up (a Yonko's), no townsperson dares anything but hand it over. */
    public static final int DARE_NOT = 4;
    /** How far a townsperson looks for a Marine to fetch (blocks). */
    public static final double MARINE_NEAR = 40.0;

    private Robbery() {
    }

    /** By temper: the chance it fights, and the chance it runs for a Marine (with one near), before the robber's bounty. */
    static double fights(SeaTalk.Temper t) {
        return switch (t) {
            case GRUFF -> 0.5;
            case SHREWD -> 0.15;
            case CHATTY -> 0.12;
            case KIND -> 0.06;
            default -> 0.0;
        };
    }

    static double fetches(SeaTalk.Temper t) {
        return switch (t) {
            case TIMID -> 0.55;
            case CHATTY -> 0.5;
            case KIND -> 0.4;
            case SHREWD -> 0.4;
            default -> 0.2;
        };
    }

    /**
     * Its answer: {@code tried} by this robber before (ALREADY); the robber's bounty band {@code level} (0 to 5); a Marine within
     * {@link #MARINE_NEAR} or not; {@code roll} in [0, 1).
     */
    public static int outcome(boolean tried, int level, SeaTalk.Temper temper, boolean marineNear, double roll) {
        if (tried) {
            return ALREADY;
        }
        if (level >= DARE_NOT) {
            return SHAKING;
        }
        double nerve = 1.0 - level * 0.22;
        double fight = fights(temper) * nerve;
        double fetch = marineNear ? fetches(temper) * (1.0 - level * 0.15) : 0.0;
        if (roll < fight) {
            return FIGHT;
        }
        if (roll < fight + fetch) {
            return FETCH;
        }
        return HAND_OVER;
    }

    /** One thing handed over: an item's id (minecraft:... or hexhaki:...) and how many. */
    public record Take(String item, int count) {
    }

    /**
     * What it hands over, by its trade (half again and some Hexes more, {@code shaking}): Minecraft's own things of its trade, and for a
     * cook, a fisher and an innkeeper seafood (cooking/Seafood: the catch for a fisher, dishes for the others). {@code roll}
     * gives 0 to n-1.
     */
    public static List<Take> loot(SeaTalk.Trade trade, boolean shaking, IntUnaryOperator roll) {
        List<Take> out = new ArrayList<>();
        switch (trade) {
            case TOWNSFOLK -> {
                add(out, HexRules.ITEM, 10, 30, roll);
                add(out, "minecraft:bread", 1, 3, roll);
            }
            case FISHER -> {
                add(out, HexRules.ITEM, 10, 30, roll);
                seafood(out, 0, 3, 6, roll);
                add(out, "minecraft:string", 2, 5, roll);
            }
            case MERCHANT, TRAVELER -> {
                add(out, HexRules.ITEM, 40, 90, roll);
                add(out, "minecraft:gold_nugget", 5, 12, roll);
                if (roll.applyAsInt(3) == 0) {
                    out.add(new Take("minecraft:gold_ingot", 1));
                }
            }
            case SAILOR -> {
                add(out, HexRules.ITEM, 20, 50, roll);
                add(out, "minecraft:gunpowder", 1, 3, roll);
                add(out, "minecraft:string", 2, 4, roll);
            }
            case SHIPWRIGHT -> {
                add(out, "minecraft:oak_planks", 8, 16, roll);
                add(out, "minecraft:iron_ingot", 1, 3, roll);
                add(out, HexRules.ITEM, 10, 30, roll);
            }
            case INNKEEPER -> {
                add(out, HexRules.ITEM, 30, 60, roll);
                seafood(out, 1, 1, 2, roll);
                add(out, "minecraft:honey_bottle", 1, 2, roll);
            }
            case FARMER -> {
                add(out, "minecraft:wheat", 4, 10, roll);
                add(out, roll.applyAsInt(2) == 0 ? "minecraft:carrot" : "minecraft:potato", 3, 8, roll);
                add(out, HexRules.ITEM, 10, 20, roll);
            }
            case DOCKHAND -> {
                add(out, "minecraft:iron_nugget", 4, 10, roll);
                add(out, HexRules.ITEM, 10, 30, roll);
                add(out, "minecraft:string", 1, 3, roll);
            }
            case DOCTOR -> {
                add(out, HexRules.ITEM, 20, 50, roll);
                add(out, "minecraft:glistering_melon_slice", 1, 2, roll);
                if (roll.applyAsInt(4) == 0) {
                    out.add(new Take("minecraft:golden_apple", 1));
                }
            }
            case COOK -> {
                add(out, HexRules.ITEM, 10, 30, roll);
                seafood(out, 1, 2, 4, roll);
            }
            case DEALER -> {
                add(out, HexRules.ITEM, 60, 80, roll);
                add(out, "minecraft:amethyst_shard", 1, 3, roll);
            }
            case JEWELER -> { // (their coin and their filings; the pieces are under lock)
                add(out, HexRules.ITEM, 60, 80, roll);
                add(out, "minecraft:gold_nugget", 5, 12, roll);
            }
            case NOBLE -> {
                add(out, HexRules.ITEM, 150, 300, roll);
                add(out, "minecraft:gold_ingot", 1, 3, roll);
            }
            case MAYOR -> {
                add(out, HexRules.ITEM, 60, 120, roll);
                add(out, "minecraft:gold_nugget", 4, 9, roll);
            }
        }
        if (shaking) {
            List<Take> more = new ArrayList<>();
            for (Take t : out) {
                more.add(new Take(t.item(), t.count() + (t.count() + 1) / 2));
            }
            more.add(new Take(HexRules.ITEM, 20 + roll.applyAsInt(41)));
            return merged(more);
        }
        return merged(out);
    }

    static void add(List<Take> out, String item, int least, int most, IntUnaryOperator roll) {
        out.add(new Take(item, least + roll.applyAsInt(most - least + 1)));
    }

    /** {@code least} to {@code most} of HexPiece's food: the sea's harvest ({@code chapter} 0, a fisher's catch) or any ready dish. */
    static void seafood(List<Take> out, int chapter, int least, int most, IntUnaryOperator roll) {
        int n = least + roll.applyAsInt(most - least + 1);
        List<Seafood.Food> pool = chapter == 0 ? Seafood.seaHarvest() : Seafood.dishes();
        for (int i = 0; i < n; i++) {
            if (!pool.isEmpty()) {
                out.add(new Take("hexhaki:" + pool.get(roll.applyAsInt(pool.size())).id(), 1));
            }
        }
    }

    /** The same things counted once each. */
    static List<Take> merged(List<Take> in) {
        java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        for (Take t : in) {
            counts.merge(t.item(), t.count(), Integer::sum);
        }
        List<Take> out = new ArrayList<>();
        counts.forEach((k, v) -> out.add(new Take(k, v)));
        return out;
    }

    /** What it says, by what came of it and its temper ({@code seed} picks among its lines). */
    public static String line(int outcome, SeaTalk.Temper temper, int seed) {
        String[] lines = LINES[Math.max(0, Math.min(LINES.length - 1, outcome))][tempers(temper)];
        return lines[Math.floorMod(seed, lines.length)];
    }

    static int tempers(SeaTalk.Temper t) {
        return switch (t) {
            case TIMID -> 1;
            case GRUFF -> 2;
            case CHATTY -> 3;
            case SHREWD -> 4;
            default -> 0;
        };
    }

    /** [outcome][temper: kind, timid, gruff, chatty, shrewd][line]. */
    static final String[][][] LINES = {
        { // HAND_OVER
            {"Please... take it. Just don't hurt anyone.", "Here. It's all I have. I hope you need it more than I do.",
                "Take it and go. I'll pray you find a better way.", "Fine. Here. My little ones will go hungry tonight, I hope you know that."},
            {"D-don't hurt me! Here, take everything!", "Here! Here! It's all yours, please go!", "I-I don't want any trouble! Take it!",
                "Okay, okay, okay! Just... take it and leave me be!"},
            {"Tch. Take it. But I'll remember your face.", "You'd rob an honest worker? Take it, you rat.",
                "Here. Choke on it.", "Fine. But you'll get yours one day, pirate."},
            {"Alright, alright! Take it! Wait until the whole town hears about THIS!", "Oh my, oh my! Here, take it, take it!",
                "You're robbing ME? In broad daylight? Fine! Here!", "Everyone's going to know about this, you know! Here!"},
            {"A poor investment on my part, letting you near. Take it.", "Take it. Consider it a loan you'll never repay.",
                "Hmph. Here. I'll write it off as a business loss.", "Robbed in my own town. Bad for business. Take it."}
        },
        { // SHAKING: a Yonko's bounty
            {"Y-you're... I know that face from the posters! Take it all, please!",
                "A Yonko... here? Take everything, everything, just spare the town!",
                "Please, sir... madam... it's all yours. All of it.", "I've heard what you did. Here. Everything I own."},
            {"I-it's... it's YOU! Take it! Take it all! Please don't kill me!", "*shaking* E-everything... here... please...",
                "Oh no, oh no, oh no... here, all of it, please go!", "I can't... I can't breathe... take it, take it all!"},
            {"...I'm not stupid enough to fight YOU. Take it all.", "Damn it. Not you. Here. Everything.",
                "I know that bounty. I'd be dead before I swung. Take it.", "Fine. All of it. Just leave this island in one piece."},
            {"I-I won't tell a soul, I promise! Here, all of it!", "Oh gods, it's really you! Take it! I never saw you!",
                "Everything! Everything! And I'll keep my mouth shut, I swear!", "My lips are sealed! Here! Take it all, please!"},
            {"Every last coin. I know a bad deal when I see one, and fighting you is the worst.",
                "Take it all. My life's worth more than my purse.", "...A billion-berry bounty. Here. Everything.",
                "The numbers don't lie. You win. Take all of it."}
        },
        { // FETCH: runs for a Marine
            {"No! I won't let you do this! MARINES! HELP!", "I'm sorry, but I can't let you. Officer! Officer!",
                "Someone! Get the Marines! A pirate's robbing folk!", "I'll get help! You won't hurt anyone here!"},
            {"Aaah! M-MARINES! HELP ME!", "No no no! Help! HELP! A pirate!", "*runs* SOMEBODY! A PIRATE!", "I-I'm getting the Marines!"},
            {"Like hell! OI! MARINES! Pirate scum, right here!", "You picked the wrong one. Marines! Over here!",
                "Ha! The Navy's right over there, idiot. HEY!", "I'll have you in chains! MARINES!"},
            {"MARINES! MARINES! There's a PIRATE robbing me! Did everyone hear that?!", "HELP! A real pirate! Officer, OFFICER!",
                "Oh, you're in trouble now! MARINES!", "I'm telling the Marines! And everyone else!"},
            {"I'd rather pay the Navy's tax than yours. Marines! Here!", "There's a reward for you, I'd wager. MARINES!",
                "Not today. Officer! A pirate!", "The Marines will settle this account. HELP!"}
        },
        { // FIGHT
            {"I don't want to fight, but I won't let you take what's ours!", "No. Not this time. Put them up!",
                "I'll protect what's mine. Even from you.", "Forgive me for this!"},
            {"S-stay back! I'll... I'll fight you!", "I-I'm not scared! *raises shaking fists*", "Get away from me!",
                "Leave me alone! I'll hit you, I will!"},
            {"Rob ME? I'll knock your teeth out!", "Big mistake, pirate. Big. Mistake.", "Come on then! I've broken bigger men than you!",
                "You want my money? Come and take it!"},
            {"How DARE you! Take THIS!", "Oh, you think I'm an easy mark? Think again!", "Nobody robs me! NOBODY!",
                "I'll make you regret this, then tell everyone about it!"},
            {"I don't negotiate with thieves.", "The cost of robbing me just went up. Way up.", "Wrong investment, pirate.",
                "You'll pay for this. With interest."}
        },
        { // ALREADY: one try each
            {"You've already taken from me once. Please, just leave.", "There's nothing left for you here.",
                "Haven't you done enough?", "I won't be robbed twice. Go away."},
            {"N-not again! You already... please go!", "*backs away* You already did this!", "I don't have anything left!",
                "P-please, not you again..."},
            {"You again? Get lost before I lose it.", "Once was enough. Beat it.", "Try that again and see what happens.",
                "I've got nothing for you, rat."},
            {"YOU again?! Everybody, it's the robber!", "Oh no you don't, not twice!", "I already told the whole town about you!",
                "Again?! The nerve!"},
            {"You've had your one deal with me. No more.", "My purse is closed to you. Permanently.", "Not twice. Never twice.",
                "Fool me once... Go away."}
        }
    };

    /** The robbed one's shout when the Marine it fetched hears it (over its head). */
    public static String report(int seed) {
        String[] lines = {"Officer! That pirate tried to rob me!", "There! That one! A pirate, robbing townsfolk!",
            "Please, officer, that pirate over there!", "Arrest them! They tried to rob me!"};
        return lines[Math.floorMod(seed, lines.length)];
    }

    /** The Marine's answer to it (over its head). */
    public static String marineAnswer(int seed) {
        String[] lines = {"Leave it to the Navy. You there, pirate! Halt!", "A pirate, robbing civilians? Not on my watch!",
            "Stay behind me. Pirate! You're under arrest!", "Justice will be done. Pirate, draw your weapon!"};
        return lines[Math.floorMod(seed, lines.length)];
    }
}
