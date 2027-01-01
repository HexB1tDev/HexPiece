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
 * The levels and what each attribute's points do (pure; the numbers ProgressConfig's). A level gives one skill point: a player at level L
 * has L - 1 points, to spend on the four masteries, the three Haki and their fruit's moves ({@link MoveBook}). Each attribute takes points
 * up to its own cap and its effect grows in a straight line to its top there. A Haki opens with its quests, and takes no points before;
 * past its cap it goes on without end, a Legend rank for every cap filled ({@link #legend}).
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

    /** Every attribute at its cap (op mode's). */
    public static int[] full() {
        int[] out = new int[Attribute.values().length];
        for (Attribute a : Attribute.values()) {
            out[a.ordinal()] = cap(a);
        }
        return out;
    }

    /** The level that has the points for everything there is to buy: every attribute, every aura sold and all of {@code fruit} ("" none). */
    public static int fullLevel(String fruit) {
        int points = FruitShop.total(fruit) + com.hexhaki.piece.legend.Aura.spent(-1);
        for (int p : full()) {
            points += p;
        }
        return Math.min(ProgressConfig.get().maxLevel, points + 1); // one point a level, none at the first
    }

    /** {@code atTop * points / cap}: a straight line to the attribute's top value at its cap. */
    static double line(double atTop, int points, Attribute a) {
        int cap = ProgressConfig.get().cap(a);
        return atTop * Math.max(0, Math.min(cap, points)) / cap;
    }

    /** The most points {@code a} takes. */
    public static int cap(Attribute a) {
        return ProgressConfig.get().cap(a);
    }

    // ---------------------------------------------------------------------------------------------------------------- the Haki

    /** The original's 0 to 1000 mastery of a Haki whose quests are done, and of one brought to its advanced stage. */
    public static final int HAKI_OPEN = 500;
    public static final int HAKI_FULL = 1000;
    /** The same of the Conqueror's as it opens (its points bring it to {@link #HAKI_FULL}: how far it reaches). */
    public static final int CONQUEROR_OPEN = 300;
    /** What the Conqueror's advanced stage multiplies its stuns' length and its push by. */
    public static final double CONQUEROR_ADVANCED = 1.5;

    /** The power (QuestBook's) whose quests open {@code a}'s points, or null when it is always open. */
    public static String lock(Attribute a) {
        return switch (a) {
            case ARMAMENT -> com.hexhaki.piece.quest.QuestBook.ARMAMENT;
            case VISUAL -> com.hexhaki.piece.quest.QuestBook.OBSERVATION;
            case CONQUEROR -> com.hexhaki.piece.quest.QuestBook.CONQUEROR;
            default -> null;
        };
    }

    /** The power {@code a}'s advanced stage is (Ryou, Advanced Visual, Advanced Conqueror), or null for a mastery. */
    public static String advanced(Attribute a) {
        return switch (a) {
            case ARMAMENT -> com.hexhaki.piece.quest.QuestBook.RYOU;
            case VISUAL -> com.hexhaki.piece.quest.QuestBook.FUTURE_SIGHT;
            case CONQUEROR -> com.hexhaki.piece.quest.QuestBook.ADVANCED_CONQUEROR;
            default -> null;
        };
    }

    /**
     * What the original mod reads as its mastery of a Haki: 0 before its quests; Armament's and Visual's by their stage; the Conqueror's
     * by its points, which are how far it reaches.
     */
    public static int haki(Attribute a, boolean open, boolean advanced, int points) {
        if (!open) {
            return 0;
        }
        if (a == Attribute.CONQUEROR) {
            return CONQUEROR_OPEN + (int) Math.round(line(HAKI_FULL - CONQUEROR_OPEN, points, a));
        }
        return stage(true, advanced);
    }

    /** How far a Haki's quests have brought it, of 1000 (what its hits weigh by, whatever points are in it). */
    public static int stage(boolean open, boolean advanced) {
        return !open ? 0 : advanced ? HAKI_FULL : HAKI_OPEN;
    }

    /** Armament: the share of its Energy a coat still burns (Ryou's and the Conqueror's infusion's too). */
    public static double armamentDrain(int points) {
        return 1.0 - line(ProgressConfig.get().armamentSaving, points, Attribute.ARMAMENT);
    }

    /** Visual: the share of its Energy it still burns, held on and for each blow slipped. */
    public static double visualDrain(int points) {
        return 1.0 - line(ProgressConfig.get().visualSaving, points, Attribute.VISUAL);
    }

    /** Visual: the chance a blow is slipped while it is on. */
    public static double dodge(int points) {
        ProgressConfig c = ProgressConfig.get();
        return Math.max(0.0, Math.min(1.0, c.visualDodgeBase + line(c.visualDodge - c.visualDodgeBase, points, Attribute.VISUAL)));
    }

    /** Conqueror's: the release's and the gust's range multiplied by this (further yet with its Legend ranks). */
    public static double conquerorRange(int points) {
        return (1.0 + line(ProgressConfig.get().conquerorRange, points, Attribute.CONQUEROR))
            * (1.0 + ProgressConfig.get().legendRange * legendary(Attribute.CONQUEROR, points));
    }

    // ---------------------------------------------------------------------------------------------------------------- the Legend ranks

    /** Whether {@code a} takes points past its cap: every Haki does. */
    public static boolean endless(Attribute a) {
        return a.haki();
    }

    /** Whether its Legend ranks add to it. Visual's are for show: a blow slipped more often than its top would be no fight at all. */
    public static boolean grows(Attribute a) {
        return a == Attribute.ARMAMENT || a == Attribute.CONQUEROR;
    }

    /** {@code a}'s Legend rank with {@code points} in it: one for each time its cap was filled (0 none yet). */
    public static int legend(Attribute a, int points) {
        return endless(a) ? Math.max(0, points) / cap(a) : 0;
    }

    /** The points that stand at Legend rank {@code rank} of {@code a} to the point ({@code rank} 0: one short of the first). */
    public static int ranked(Attribute a, int rank) {
        return rank <= 0 ? cap(a) - 1 : (int) Math.min(Integer.MAX_VALUE, (long) rank * cap(a));
    }

    /** The points on {@code a}'s bar: all of them before its first Legend rank, those since the last one after it. */
    public static int shown(Attribute a, int points) {
        return legend(a, points) > 0 ? points % cap(a) : Math.max(0, points);
    }

    /** The points {@code a} takes at once: up to its cap, or to its next Legend rank. */
    public static int room(Attribute a, int points) {
        return endless(a) ? cap(a) - Math.max(0, points) % cap(a) : Math.max(0, cap(a) - points);
    }

    /** The points that go into {@code a} on their own (Auto, Spread): never past the point where they stop adding to it. */
    public static int takes(Attribute a, int points) {
        return grows(a) ? Integer.MAX_VALUE : Math.max(0, cap(a) - points);
    }

    /**
     * How far past its cap {@code points} have brought {@code a}: 0 before Legend I, 1 at it, 2 at III, 3 at VII, 4 at XV. It has no end and
     * every point adds to it, but each rank adds less than the one before, so a Legend outweighs a newcomer and never flattens another Legend.
     */
    public static double legendary(Attribute a, int points) {
        return !grows(a) || legend(a, points) <= 0 ? 0.0 : Math.log(1.0 + points / (double) cap(a)) / Math.log(2.0);
    }

    /** Armament's Legend ranks: what its Haki adds to a hit is multiplied by this (pvp/PvpRules.haki). */
    public static double armamentPower(int points) {
        return 1.0 + ProgressConfig.get().legendArmament * legendary(Attribute.ARMAMENT, points);
    }

    /** ... and what strikes its coat is divided by this. */
    public static double armamentGuard(int points) {
        return 1.0 + ProgressConfig.get().legendGuard * legendary(Attribute.ARMAMENT, points);
    }

    /** The Conqueror's Legend ranks: whom its release and its gust fell stay down this many times as long. */
    public static double conquerorHold(int points) {
        return 1.0 + ProgressConfig.get().legendHold * legendary(Attribute.CONQUEROR, points);
    }

    /** What a will of {@code mastery} (0 to 1000) weighs against another's (a clash of wills, a gust stood in) with its Legend ranks. */
    public static int will(int mastery, int points) {
        return mastery + (int) Math.round(ProgressConfig.get().legendWill * legendary(Attribute.CONQUEROR, points));
    }

    /** {@code n} in Roman numerals ("" for none). */
    public static String numeral(int n) {
        int[] worth = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] sign = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < worth.length; i++) {
            for (; n >= worth[i]; n -= worth[i]) {
                out.append(sign[i]);
            }
        }
        return out.toString();
    }

    /** "40 / 100", or "Legend II, 40 / 100". */
    public static String standing(Attribute a, int points) {
        int legend = legend(a, points);
        return (legend > 0 ? "Legend " + numeral(legend) + ", " : "") + shown(a, points) + " / " + cap(a);
    }

    // ---------------------------------------------------------------------------------------------------------------- the attributes

    /** Strength: what a fruit, an ability and a punch thrown with Haki deal is multiplied by this. */
    public static double strength(int points) {
        return 1.0 + line(ProgressConfig.get().strengthBonus, points, Attribute.STRENGTH);
    }

    /** Stamina: the pool of Energy every Haki burns. */
    public static double energy(int points) {
        return ProgressConfig.get().staminaBase + line(ProgressConfig.get().staminaBonus, points, Attribute.STAMINA);
    }

    /** Vitality: maximum health added (half hearts): {@code vitalityHealth} a point, up to {@code vitalityMost}. */
    public static double health(int points) {
        ProgressConfig c = ProgressConfig.get();
        return Math.min(c.vitalityMost, c.vitalityHealth * Math.max(0, Math.min(c.cap(Attribute.VITALITY), points)));
    }

    /**
     * Vitality past its health: damage taken divided by this, 1 until the health is full, {@code 1 + vitalityToughness} at the cap; the
     * health bar shows health and most times this.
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
            case STRENGTH -> "+" + pct(strength(points) - 1) + " fruit, ability and Haki punch damage";
            case STAMINA -> fmt(energy(points)) + " Energy for every Haki";
            case VITALITY -> "+" + fmt(health(points)) + " health" + (toughness(points) > 1.0 ? ", " + fmt(toughness(points)) + "x as tough" : "");
            case EXPERTISE -> "+" + pct(workSpeed(points) - 1) + " cooking and repair speed, +" + pct(repairYield(points) - 1)
                + " repair, +" + fmt(luck(points)) + " fishing luck";
            case ARMAMENT -> "-" + pct(1 - armamentDrain(points)) + " Energy burnt by the coat"
                + (legend(a, points) > 0 ? ", its power x" + two(armamentPower(points)) + ", its guard x" + two(armamentGuard(points)) : "");
            case VISUAL -> "sees " + com.hexhaki.piece.haki.Foresight.seconds(com.hexhaki.piece.haki.Foresight.ahead(points, false)) + " ahead, "
                + pct(dodge(points)) + " of blows slipped, -" + pct(1 - visualDrain(points)) + " Energy burnt";
            case CONQUEROR -> "+" + pct(conquerorRange(points) - 1) + " range" + (legend(a, points) > 0 ? ", its hold x" + two(conquerorHold(points)) : "");
        };
    }

    /** One thing an attribute's points do: its name and its value now. */
    public record Stat(String label, String value) {
    }

    /** Each thing {@code points} in {@code a} do, one by one (the Masteries tab's table). */
    public static java.util.List<Stat> stats(Attribute a, int points) {
        return switch (a) {
            case STRENGTH -> java.util.List.of(new Stat("Fruits and abilities", "+" + pct(strength(points) - 1)),
                new Stat("Punches with Haki", "+" + pct(strength(points) - 1)));
            case STAMINA -> java.util.List.of(new Stat("Energy", fmt(energy(points))));
            case VITALITY -> toughness(cap(a)) > 1.0
                ? java.util.List.of(new Stat("Health", "+" + fmt(health(points))), new Stat("Toughness", "x" + fmt(toughness(points))))
                : java.util.List.of(new Stat("Health", "+" + fmt(health(points))));
            case EXPERTISE -> java.util.List.of(new Stat("Cooking, repair speed", "+" + pct(workSpeed(points) - 1)),
                new Stat("Hull mended a plank", "+" + pct(repairYield(points) - 1)), new Stat("Fishing luck", "+" + fmt(luck(points))));
            case ARMAMENT -> java.util.List.of(new Stat("Energy a sec", fmt(com.hexhaki.piece.haki.HakiEnergy.coat(false, points))),
                new Stat("Its power", "x" + two(armamentPower(points))), new Stat("Its guard", "x" + two(armamentGuard(points))));
            case VISUAL -> java.util.List.of(new Stat("Seen ahead", com.hexhaki.piece.haki.Foresight.seconds(com.hexhaki.piece.haki.Foresight.ahead(points, false))),
                new Stat("Blows slipped", pct(dodge(points))), new Stat("Energy a sec", fmt(com.hexhaki.piece.haki.HakiEnergy.visual(points))));
            case CONQUEROR -> java.util.List.of(new Stat("Range", "x" + two(conquerorRange(points))), new Stat("Hold", "x" + two(conquerorHold(points))),
                new Stat("Weight in a clash", String.valueOf(will(haki(a, true, true, points), points))));
        };
    }

    /** What {@code points} in {@code a} do in two words (an attribute's tile). */
    public static String brief(Attribute a, int points) {
        return switch (a) {
            case STRENGTH -> "+" + pct(strength(points) - 1) + " damage";
            case STAMINA -> fmt(energy(points)) + " Energy";
            case VITALITY -> "+" + fmt(health(points)) + " health";
            case EXPERTISE -> "+" + pct(workSpeed(points) - 1) + " speed";
            case ARMAMENT -> "-" + pct(1 - armamentDrain(points)) + " drain";
            case VISUAL -> pct(dodge(points)) + " dodge";
            case CONQUEROR -> "+" + pct(conquerorRange(points) - 1) + " range";
        };
    }

    // ---------------------------------------------------------------------------------------------------------------- the ranks

    /**
     * An attribute's ranks: the points each begins at. A mark of how far it has come, nothing more: its effect grows with every point, and
     * its bar fills to the next rank, so it is always going somewhere in sight.
     */
    private static final int[] RANKS = {10, 25, 50, 75, 100};

    static int[] ranks(Attribute a) {
        return RANKS;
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

    /** {@code spent} with {@code free} points more, each into the lowest of {@code among} that is {@code open} and has room. */
    public static int[] spread(int[] spent, java.util.List<Attribute> among, boolean[] open, int free) {
        int[] out = spent.clone();
        for (int n = 0; n < free; n++) {
            int low = -1;
            for (Attribute a : among) {
                int i = a.ordinal();
                if (i < out.length && open[i] && takes(a, out[i]) > 0 && (low < 0 || out[i] < out[low])) {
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
    public static String pct(double share) {
        double p = share * 100.0;
        return p > 0.0 && p < 9.95 ? fmt(Math.max(0.1, p)) + "%" : Math.round(p) + "%";
    }

    /** To the hundredth, no zeros after it ("1.25", "1.4", "1"). */
    public static String two(double v) {
        long h = Math.round(v * 100.0);
        return h % 100 == 0 ? String.valueOf(h / 100) : h % 10 == 0 ? h / 100 + "." + h / 10 % 10 : h / 100 + "." + (h % 100 < 10 ? "0" : "") + h % 100;
    }

    public static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(Math.round(v * 10.0) / 10.0);
    }
}
