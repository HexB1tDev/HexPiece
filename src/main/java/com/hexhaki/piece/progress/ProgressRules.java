package com.hexhaki.piece.progress;

/**
 * The owner's Progression list, phase 1: the levels and what each attribute's points do (pure; the numbers ProgressConfig's). A level
 * gives one skill point (the owner: "Every level rewards +1 Skill Point"; never a quest: "Do not directly reward Skill Points through
 * ordinary quests"): a player at level L has L - 1 points. An attribute's effect grows as {@code most * (1 - e^(-points / scale))}:
 * every point counts, none runs away (the owner: "All power systems must complement one another without excessively stacking damage").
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

    static double grow(double most, int points, double scale) {
        return most * (1.0 - Math.exp(-Math.max(0, points) / Math.max(1e-9, scale)));
    }

    // ---------------------------------------------------------------------------------------------------------------- the attributes

    /** Vitality: maximum health added (half hearts). */
    public static double health(int points) {
        return ProgressConfig.get().vitalityHealth * Math.max(0, points);
    }

    /** Endurance: the share of damage taken off. */
    public static double reduction(int points) {
        ProgressConfig c = ProgressConfig.get();
        return grow(c.enduranceReduction, points, c.enduranceScale);
    }

    /** Endurance: knockback resistance added (0 to 1). */
    public static double knockback(int points) {
        ProgressConfig c = ProgressConfig.get();
        return Math.min(c.enduranceKnockbackMax, c.enduranceKnockback * Math.max(0, points));
    }

    /** Combat: the styles' and blades' hits multiplied by this. */
    public static double combat(int points) {
        ProgressConfig c = ProgressConfig.get();
        return 1.0 + grow(c.combatBonus, points, c.combatScale);
    }

    /** Armament: a coated hit's damage multiplied by this (Ryou's too). */
    public static double armament(int points) {
        ProgressConfig c = ProgressConfig.get();
        return 1.0 + grow(c.armamentBonus, points, c.armamentScale);
    }

    /** Armament: the share of damage taken off while coated. */
    public static double guard(int points) {
        ProgressConfig c = ProgressConfig.get();
        return grow(c.armamentGuard, points, c.armamentScale);
    }

    /** Armament: how much longer the coat lasts (its drain divided by this). */
    public static double durability(int points) {
        ProgressConfig c = ProgressConfig.get();
        return 1.0 + grow(c.armamentDurability, points, c.armamentScale);
    }

    /** Visual: dodge chance added (0 to 1). */
    public static double dodge(int points) {
        ProgressConfig c = ProgressConfig.get();
        return grow(c.visualDodge, points, c.visualScale);
    }

    /** Visual: the chance an arrow is caught. */
    public static double catchArrow(int points) {
        ProgressConfig c = ProgressConfig.get();
        return grow(c.visualCatch, points, c.visualScale);
    }

    /** Visual: blocks of sensing range added. */
    public static double senseRange(int points) {
        ProgressConfig c = ProgressConfig.get();
        return grow(c.visualRange, points, c.visualScale);
    }

    /** Conqueror's: the release's and the gust's range multiplied by this. */
    public static double conquerorRange(int points) {
        ProgressConfig c = ProgressConfig.get();
        return 1.0 + grow(c.conquerorRange, points, c.conquerorScale);
    }

    /** Conqueror's: its stuns' length multiplied by this. */
    public static double conquerorStun(int points) {
        ProgressConfig c = ProgressConfig.get();
        return 1.0 + grow(c.conquerorStun, points, c.conquerorScale);
    }

    /** Conqueror's: its pressure (the gust's push, the will in a clash) multiplied by this. */
    public static double conquerorPressure(int points) {
        ProgressConfig c = ProgressConfig.get();
        return 1.0 + grow(c.conquerorPressure, points, c.conquerorScale);
    }

    /** Fruit: the fruit's damage multiplied by this. */
    public static double fruit(int points) {
        ProgressConfig c = ProgressConfig.get();
        return 1.0 + grow(c.fruitBonus, points, c.fruitScale);
    }

    /** Expertise: cooking and repairing this many times as fast. */
    public static double workSpeed(int points) {
        ProgressConfig c = ProgressConfig.get();
        return 1.0 + grow(c.expertiseSpeed, points, c.expertiseScale);
    }

    /** Expertise: a repair's planks go this many times as far. */
    public static double repairYield(int points) {
        ProgressConfig c = ProgressConfig.get();
        return 1.0 + grow(c.expertiseRepair, points, c.expertiseScale);
    }

    /** Expertise: fishing luck added (Luck of the Sea's levels). */
    public static double luck(int points) {
        ProgressConfig c = ProgressConfig.get();
        return grow(c.expertiseLuck, points, c.expertiseScale);
    }

    /** What {@code points} in {@code a} do, in a line (the Masteries tab). */
    public static String effect(Attribute a, int points) {
        return switch (a) {
            case VITALITY -> "+" + fmt(health(points)) + " health";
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
