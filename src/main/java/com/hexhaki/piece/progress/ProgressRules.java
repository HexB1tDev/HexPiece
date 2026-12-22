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
 * The progression design, phase 1: the levels and what each attribute's points do (pure; the numbers ProgressConfig's). A level
 * gives one skill point, and no ordinary quest gives one: a player at level L has L - 1 points. 5.7.0, the one power system: each attribute takes points up to its own cap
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
     * 5.7.0: a Haki's attribute takes no points until that Haki is unlocked: the power (QuestBook's) whose quests open {@code a}'s points,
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
     * Vitality past its health (its points go to 5,000, far past where more health would still make sense): damage taken divided by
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

    /** Combat: every hit that is not a fruit's (fists, blades, Galaxy Impact) multiplied by this. */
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

    /** Visual: the chance a blow is dodged while Observation is up (about 1% a point, 100% at 100). */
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

    /** Fruit: the fruit's damage multiplied by this (overwhelming at 5,000). */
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
            case COMBAT -> "+" + pct(combat(points) - 1) + " fist and blade damage";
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

    /** One thing an attribute's points do: its name and its value now. */
    public record Stat(String label, String value) {
    }

    /** Each thing {@code points} in {@code a} do, one by one (the Masteries tab's table). */
    public static java.util.List<Stat> stats(Attribute a, int points) {
        return switch (a) {
            case VITALITY -> toughness(cap(a)) > 1.0
                ? java.util.List.of(new Stat("Health", "+" + fmt(health(points))), new Stat("Toughness", "x" + fmt(toughness(points))))
                : java.util.List.of(new Stat("Health", "+" + fmt(health(points))));
            case ENDURANCE -> java.util.List.of(new Stat("Damage taken", "-" + pct(reduction(points))),
                new Stat("Knockback held", pct(knockback(points))));
            case COMBAT -> java.util.List.of(new Stat("Fists and blades", "+" + pct(combat(points) - 1)));
            case ARMAMENT -> java.util.List.of(new Stat("Coated blows", "+" + pct(armament(points) - 1)),
                new Stat("Damage taken, coated", "-" + pct(guard(points))), new Stat("Coat lasts", "+" + pct(durability(points) - 1)));
            case VISUAL -> java.util.List.of(new Stat("Blows dodged", pct(dodge(points))), new Stat("Arrows caught", pct(catchArrow(points))),
                new Stat("Blocks sensed", "+" + fmt(senseRange(points))));
            case CONQUEROR -> java.util.List.of(new Stat("Reach", "+" + pct(conquerorRange(points) - 1)),
                new Stat("Stun", "+" + pct(conquerorStun(points) - 1)), new Stat("Pressure", "+" + pct(conquerorPressure(points) - 1)));
            case FRUIT -> java.util.List.of(new Stat("Fruit damage", "+" + pct(fruit(points) - 1)));
            case EXPERTISE -> java.util.List.of(new Stat("Cooking and repairs", "+" + pct(workSpeed(points) - 1) + " speed"),
                new Stat("Hull mended a plank", "+" + pct(repairYield(points) - 1)), new Stat("Fishing luck", "+" + fmt(luck(points))));
        };
    }

    /** What {@code points} in {@code a} do in two words (an attribute's tile). */
    public static String brief(Attribute a, int points) {
        return switch (a) {
            case VITALITY -> "+" + fmt(health(points)) + " health";
            case ENDURANCE -> pct(reduction(points)) + " tougher";
            case COMBAT -> "+" + pct(combat(points) - 1) + " damage";
            case ARMAMENT -> "+" + pct(armament(points) - 1) + " coated";
            case VISUAL -> pct(dodge(points)) + " dodge";
            case CONQUEROR -> "+" + pct(conquerorRange(points) - 1) + " reach";
            case FRUIT -> "+" + pct(fruit(points) - 1) + " power";
            case EXPERTISE -> "+" + pct(workSpeed(points) - 1) + " speed";
        };
    }

    // ---------------------------------------------------------------------------------------------------------------- the ranks

    /**
     * An attribute's ranks: the points each begins at. A mark of how far it has come, nothing more: its effect grows with every point, and
     * its bar fills to the next rank, so it is always going somewhere in sight.
     */
    private static final int[] RANKS = {10, 25, 50, 100, 250, 500, 1000, 2500, 5000};
    private static final int[] SHORT_RANKS = {10, 25, 50, 75, 100};

    static int[] ranks(Attribute a) {
        return cap(a) <= 100 ? SHORT_RANKS : RANKS;
    }

    /** The rank {@code points} in {@code a} reach (0 none yet). */
    public static int rank(Attribute a, int points) {
        int r = 0;
        for (int at : ranks(a)) {
            r += points >= Math.min(at, cap(a)) ? 1 : 0;
        }
        return r;
    }

    /** The points {@code a}'s next rank begins at (its cap at the last). */
    public static int nextRank(Attribute a, int points) {
        for (int at : ranks(a)) {
            if (points < Math.min(at, cap(a))) {
                return Math.min(at, cap(a));
            }
        }
        return cap(a);
    }

    /** How far {@code points} are from the last rank of {@code a} to the next (0 to 1). */
    public static double toRank(Attribute a, int points) {
        int next = nextRank(a, points);
        int from = 0;
        for (int at : ranks(a)) {
            from = at <= points && at < next ? at : from;
        }
        return next <= from ? 1.0 : Math.max(0.0, Math.min(1.0, (points - from) / (double) (next - from)));
    }

    /** {@code spent} with {@code free} points more, each into the lowest attribute that is {@code open} and has room. */
    public static int[] spread(int[] spent, boolean[] open, int free) {
        int[] out = spent.clone();
        for (int n = 0; n < free; n++) {
            int low = -1;
            for (Attribute a : Attribute.values()) {
                int i = a.ordinal();
                if (i < out.length && open[i] && out[i] < cap(a) && (low < 0 || out[i] < out[low])) {
                    low = i;
                }
            }
            if (low < 0) {
                break;
            }
            out[low]++;
        }
        return out;
    }

    /** A share in hundredths: whole from ten up, a tenth under it ("0.3%"), so a first point is seen to do something. */
    static String pct(double share) {
        double p = share * 100.0;
        return p > 0.0 && p < 9.95 ? fmt(Math.max(0.1, p)) + "%" : Math.round(p) + "%";
    }

    static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(Math.round(v * 10.0) / 10.0);
    }
}
