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
package com.hexhaki.piece.progress;

/**
 * The owner's Progression list, phase 1: the levels and what each attribute's points do (pure; the numbers ProgressConfig's). A level
 * gives one skill point (the owner: "Every level rewards +1 Skill Point"; never a quest: "Do not directly reward Skill Points through
 * ordinary quests"): a player at level L has L - 1 points. 5.7.0, the one power system: each attribute takes points up to its own cap
 * and its effect grows in a straight line to its top there (ProgressConfig); the original mod's Haki, fruit and style masteries read
 * from the attributes ({@link #mastery}) and are never trained.
 */
public final class ProgressRules {
    /** A level gained: Minecraft's own level-up chime (sounds.json), heard by the player. */
    public static final String SOUND = "piece.level_up";

    private ProgressRules() {
    }

    /** The XP from {@code level} to the next. */
    public static long toNext(int level) {
        ProgressConfig c = ProgressConfig.get();
        double l = Math.max(1, level);
        return Math.max(1L, Math.round(c.xpBase + c.xpLinear * l + c.xpSquare * l * l));
    }

    /** The XP from level 1 to {@code level}. */
    public static long total(int level) {
        long sum = 0;
        for (int l = 1; l < level; l++) {
            sum += toNext(l);
        }
        return sum;
    }

    /** The skill points of a player at {@code level}. */
    public static int points(int level) {
        return Math.max(0, level - 1);
    }

    /** {@code (level, xp into it)} after {@code xp} more at {@code level} with {@code into} already (capped at the highest level). */
    public static long[] gain(int level, long into, long xp) {
        int max = ProgressConfig.get().maxLevel;
        long have = Math.max(0, into) + Math.max(0, xp);
        int l = Math.max(1, Math.min(max, level));
        while (l < max && have >= toNext(l)) {
            have -= toNext(l);
            l++;
        }
        if (l >= max) {
            have = 0;
        }
        return new long[] {l, have};
    }

    /** {@code atTop * points / cap}: a straight line to the attribute's top value at its cap (5.7.0, the one power system). */
    static double line(double atTop, int points, Attribute a) {
        int cap = ProgressConfig.get().cap(a);
        return atTop * Math.max(0, Math.min(cap, points)) / cap;
    }

    /** The most points {@code a} takes (Visual 100, the rest 5,000). */
    public static int cap(Attribute a) {
        return ProgressConfig.get().cap(a);
    }

    /**
     * 5.7.0 (the owner: "you cannot level up a Haki until it's unlocked"): the power (QuestBook's) whose quests open {@code a}'s points,
     * or null when it is always open: Armament by Armament Haki's, Visual by Observation's, Conqueror by the Conqueror's.
     */
    public static String lock(Attribute a) {
        return switch (a) {
            case ARMAMENT -> com.hexhaki.piece.quest.QuestBook.ARMAMENT;
            case VISUAL -> com.hexhaki.piece.quest.QuestBook.OBSERVATION;
            case CONQUEROR -> com.hexhaki.piece.quest.QuestBook.CONQUEROR;
            default -> null;
        };
    }

    /**
     * What the original mod's own 0 to 1000 mastery of a power reads from its attribute (5.7.0, the one power system: its Haki's,
     * its fruit's and its styles' masteries no longer trained, only these): a point a mastery up to 1000 (Visual's ten a point, its cap
     * 100).
     */
    public static int mastery(Attribute a, int points) {
        int span = Math.min(1000, cap(a));
        return (int) Math.min(1000L, Math.round(1000.0 * Math.max(0, points) / span));
    }

    // ---------------------------------------------------------------------------------------------------------------- the attributes

    /** Vitality: maximum health added (half hearts): {@code vitalityHealth} a point, up to {@code vitalityMost}. */
    public static double health(int points) {
        ProgressConfig c = ProgressConfig.get();
        return Math.min(c.vitalityMost, c.vitalityHealth * Math.max(0, Math.min(c.cap(Attribute.VITALITY), points)));
    }

    /**
     * Vitality past its health (the owner: "vitality can go up to 5,000 ... the HP gets absurdly ridiculous"): damage taken divided by
     * this, 1 until the health is full, {@code 1 + vitalityToughness} at the cap; the health bar shows health and most times this.
     */
    public static double toughness(int points) {
        ProgressConfig c = ProgressConfig.get();
        int cap = c.cap(Attribute.VITALITY);
        double full = c.vitalityHealth <= 0.0 ? 0.0 : c.vitalityMost / c.vitalityHealth;
        if (cap <= full) {
            return 1.0;
        }
        double past = Math.max(0.0, Math.min(cap, points) - full);
        return 1.0 + c.vitalityToughness * past / (cap - full);
    }

    /** Endurance: the share of damage taken off. */
    public static double reduction(int points) {
        return line(ProgressConfig.get().enduranceReduction, points, Attribute.ENDURANCE);
    }

    /** Endurance: knockback resistance added (0 to 1). */
    public static double knockback(int points) {
        return line(ProgressConfig.get().enduranceKnockbackMax, points, Attribute.ENDURANCE);
    }

    /** Combat: the styles' and blades' hits multiplied by this. */
    public static double combat(int points) {
        return 1.0 + line(ProgressConfig.get().combatBonus, points, Attribute.COMBAT);
    }

    /** Armament: a coated hit's damage multiplied by this (Ryou's too). */
    public static double armament(int points) {
        return 1.0 + line(ProgressConfig.get().armamentBonus, points, Attribute.ARMAMENT);
    }

    /** Armament: the share of damage taken off while coated. */
    public static double guard(int points) {
        return line(ProgressConfig.get().armamentGuard, points, Attribute.ARMAMENT);
    }

    /** Armament: how much longer the coat lasts (its drain divided by this). */
    public static double durability(int points) {
        return 1.0 + line(ProgressConfig.get().armamentDurability, points, Attribute.ARMAMENT);
    }

    /** Visual: the chance a blow is dodged while Observation is up (the owner: "each one equals like 1%", 100% at 100). */
    public static double dodge(int points) {
        return line(ProgressConfig.get().visualDodge, points, Attribute.VISUAL);
    }

    /** Visual: the chance an arrow is caught. */
    public static double catchArrow(int points) {
        return line(ProgressConfig.get().visualCatch, points, Attribute.VISUAL);
    }

    /** Visual: blocks of sensing range added. */
    public static double senseRange(int points) {
        return line(ProgressConfig.get().visualRange, points, Attribute.VISUAL);
    }

    /** Conqueror's: the release's and the gust's range multiplied by this. */
    public static double conquerorRange(int points) {
        return 1.0 + line(ProgressConfig.get().conquerorRange, points, Attribute.CONQUEROR);
    }

    /** Conqueror's: its stuns' length multiplied by this. */
    public static double conquerorStun(int points) {
        return 1.0 + line(ProgressConfig.get().conquerorStun, points, Attribute.CONQUEROR);
    }

    /** Conqueror's: its pressure (the gust's push, the will in a clash) multiplied by this. */
    public static double conquerorPressure(int points) {
        return 1.0 + line(ProgressConfig.get().conquerorPressure, points, Attribute.CONQUEROR);
    }

    /** Fruit: the fruit's damage multiplied by this (the owner: "ridiculous at 5,000"). */
    public static double fruit(int points) {
        return 1.0 + line(ProgressConfig.get().fruitBonus, points, Attribute.FRUIT);
    }

    /** Expertise: cooking and repairing this many times as fast. */
    public static double workSpeed(int points) {
        return 1.0 + line(ProgressConfig.get().expertiseSpeed, points, Attribute.EXPERTISE);
    }

    /** Expertise: a repair's planks go this many times as far. */
    public static double repairYield(int points) {
        return 1.0 + line(ProgressConfig.get().expertiseRepair, points, Attribute.EXPERTISE);
    }

    /** Expertise: fishing luck added (Luck of the Sea's levels). */
    public static double luck(int points) {
        return line(ProgressConfig.get().expertiseLuck, points, Attribute.EXPERTISE);
    }

    /** What {@code points} in {@code a} do, in a line (the Masteries tab). */
    public static String effect(Attribute a, int points) {
        return switch (a) {
            case VITALITY -> "+" + fmt(health(points)) + " health" + (toughness(points) > 1.0 ? ", " + fmt(toughness(points)) + "x as tough" : "");
            case ENDURANCE -> "-" + pct(reduction(points)) + " damage, +" + pct(knockback(points)) + " knockback resistance";
            case COMBAT -> "+" + pct(combat(points) - 1) + " style and blade damage";
            case ARMAMENT -> "+" + pct(armament(points) - 1) + " coated damage, -" + pct(guard(points)) + " damage coated, "
                + "+" + pct(durability(points) - 1) + " lasting";
            case VISUAL -> "+" + pct(dodge(points)) + " dodge, " + pct(catchArrow(points)) + " arrows caught, +" + fmt(senseRange(points))
                + " blocks sensed";
            case CONQUEROR -> "+" + pct(conquerorRange(points) - 1) + " range, +" + pct(conquerorStun(points) - 1) + " stun, +"
                + pct(conquerorPressure(points) - 1) + " pressure";
            case FRUIT -> "+" + pct(fruit(points) - 1) + " fruit damage";
            case EXPERTISE -> "+" + pct(workSpeed(points) - 1) + " cooking and repair speed, +" + pct(repairYield(points) - 1)
                + " repair, +" + fmt(luck(points)) + " fishing luck";
        };
    }

    static String pct(double share) {
        return Math.round(share * 100.0) + "%";
    }

    static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(Math.round(v * 10.0) / 10.0);
    }
}
