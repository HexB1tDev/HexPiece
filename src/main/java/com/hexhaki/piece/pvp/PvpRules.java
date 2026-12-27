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
package com.hexhaki.piece.pvp;

/**
 * What a player's hit is multiplied by, and the PvP damage layer's math (pure; server/PvpDamage applies it, PieceConfig's "pvp" section
 * sets its curves). Every hit a player deals, to a mob or to another player, is its own base damage times Strength times ONE Haki
 * multiplier ({@link #haki}), nothing else stacked on it. Damage one player deals another, however it is dealt (a blow, a move, a projectile, a beam, an explosion, a summon, a burn), is resolved once, in this order:
 * <ol>
 *   <li>the base: the attack's own damage, with the original's generic Armament add and Armament guard taken back out
 *       ({@link #undoOriginal}) and a style's mastery factor taken back out (Strength counts once, below);</li>
 *   <li>offensive progression: the attacker's Strength on a diminishing curve ({@link #offense}), for a fruit, an ability, a summon, and
 *       for a plain blow while Armament is on;</li>
 *   <li>active Haki: ONE multiplier for the highest Haki on ({@link #haki}): 120% Armament, 135% Ryou, 150% Ryou with the Conqueror's
 *       infusion at comparable mastery, never multiplied together;</li>
 *   <li>the PvP scale ({@link Curves#scale});</li>
 *   <li>the target's defenses: the fruits' and styles' own (logia bodies, Iron Body, rubber, ...) as they are; Vitality's toughness
 *       and Armament's guard as ONE divisor on a diminishing curve ({@link #defense}); health counted with diminishing returns
 *       ({@link #health}); armour as the game applies it, never below {@link Curves#armorFloor} of what reaches it ({@link #armorFloor});</li>
 *   <li>the final damage.</li>
 * </ol>
 * Damage dealt to a mob, a boss, an NPC or wildlife takes Strength in full ({@link #plainAdd}, progress/ProgressRules.strength) and the
 * Haki multiplier, and none of the rest.
 */
public final class PvpRules {
    /** The highest offensive Haki on for a hit. */
    public enum Haki {
        NONE, ARMAMENT, RYOU, CONQUEROR
    }

    /**
     * Where a hit came from: an ability of a sword, a style or a weapon, a fruit's move (Strength and Haki both), a plain blow (a punch,
     * a blade's ordinary cut, a gun's ball, an arrow: both, but only while Armament is on), a summon or construct of a fruit (Strength, no
     * Haki: the body that struck is not coated), a burn or chill left by a player, or a ship's gun (neither).
     */
    public enum Kind {
        STYLE, FRUIT, PLAIN, SUMMON, DOT, CANNON;

        /** Whether Strength counts in it ({@code coated}: Armament on). */
        public boolean strong(boolean coated) {
            return this == STYLE || this == FRUIT || this == SUMMON || this == PLAIN && coated;
        }

        /** Whether the attacker's Haki is on what strikes. */
        public boolean haki() {
            return this == STYLE || this == FRUIT || this == PLAIN;
        }
    }

    /** The one Haki multiplier with Armament's Legend ranks on it: what the Haki adds to the hit, {@code power} times (progress/ProgressRules.armamentPower). */
    public static double legend(double haki, double power) {
        return haki <= 1.0 ? haki : 1.0 + (haki - 1.0) * Math.max(1.0, power);
    }

    /** What a bare fist coated in each Haki adds to a punch (a fist's own damage is next to nothing). */
    public static double plainAdd(Haki tier) {
        return switch (tier) {
            case ARMAMENT -> 3.0;
            case RYOU -> 4.5;
            case CONQUEROR -> 6.0;
            default -> 0.0;
        };
    }

    /**
     * The curves (all configurable). {@code armament}, {@code ryou}, {@code conqueror}: each Haki's damage at full mastery;
     * {@code hakiFloor}: the share of that bonus at no mastery; {@code hakiFull}: full mastery (the original's 1000); {@code offenseTop}: the most offensive progression adds in PvP (1.5: at most 2.5 times); {@code defenseTop}: the most the
     * progression defenses divide by (1.5: at most 2.5 times); {@code bend}: how early the returns diminish (0: a straight line);
     * {@code healthExponent}: how much health past {@code baseHealth} counts in PvP (1: all of it, 0: none); {@code armorFloor}: the least
     * share of a PvP hit armour lets through; {@code scale}: every PvP hit's damage multiplied by this.
     */
    public record Curves(double armament, double ryou, double conqueror, double hakiFloor, int hakiFull, double offenseTop,
                         double defenseTop, double bend, double healthExponent, double baseHealth, double armorFloor, double scale) {
        public static final Curves DEFAULT = new Curves(1.20, 1.35, 1.50, 0.5, 1000, 1.5, 1.5, 3.0, 0.5, 20.0, 0.4, 1.0);
    }

    private PvpRules() {
    }

    /** Diminishing returns over a share (0 to 1): 0 at 0, 1 at 1, rising quickest first ({@code bend} 0: a straight line). */
    public static double returns(double share, double bend) {
        double s = Math.max(0.0, Math.min(1.0, share));
        if (bend <= 1.0E-6) {
            return s;
        }
        return (1.0 - Math.exp(-bend * s)) / (1.0 - Math.exp(-bend));
    }

    /**
     * The attack's base damage: {@code amount} as the original's Haki handler left it (its flat Armament add {@code flat} first, then the
     * coated target's guard {@code reduction}), taken back to the attack's own; never below 0.
     */
    public static float undoOriginal(float amount, float flat, float reduction) {
        float before = reduction > 0.0F && reduction < 1.0F ? amount / (1.0F - reduction) : amount;
        return Math.max(0.0F, before - Math.max(0.0F, flat));
    }

    /** Offensive progression in PvP: {@code points} of an attribute capped at {@code cap}, on the shared curve. */
    public static double offense(Curves c, int points, int cap) {
        double share = cap <= 0 ? 0.0 : (double) Math.max(0, points) / cap;
        return 1.0 + c.offenseTop() * returns(share, c.bend());
    }

    /**
     * The one Haki multiplier of a hit: the highest Haki on, its bonus grown from {@code hakiFloor} of it at no mastery to all of it at
     * {@code hakiFull} ({@code armamentStage}: Armament's mastery, by the stage its quests reached: progress/ProgressRules.haki); the
     * Conqueror's infusion grows from Ryou's to its own with the Conqueror's own stage. Never more than one of them.
     */
    public static double haki(Curves c, Haki tier, int armamentStage, int conquerorStage) {
        if (tier == null || tier == Haki.NONE) {
            return 1.0;
        }
        double full = Math.max(1, c.hakiFull());
        double m = c.hakiFloor() + (1.0 - c.hakiFloor()) * Math.min(1.0, Math.max(0, armamentStage) / full);
        double armament = 1.0 + (c.armament() - 1.0) * m;
        double ryou = 1.0 + (c.ryou() - 1.0) * m;
        return switch (tier) {
            case ARMAMENT -> armament;
            case RYOU -> ryou;
            case CONQUEROR -> ryou + (c.conqueror() - c.ryou()) * Math.min(1.0, Math.max(0, conquerorStage) / full);
            default -> 1.0;
        };
    }

    // ------------------------------------------------------------------------------------------------------ the burst limit

    /**
     * The burst limit (THE WILL OF BATTLE, section 11): what one player deals another is kept in a pool that drains away with time
     * ({@code tau} ticks: the time it takes to drain to about a third). Damage counts in full while that pool is under {@code soft} of
     * the target's maximum health, less and less from there to {@code hard}, and only {@code floor} of it past that. Nothing changes for
     * an ordinary exchange of blows; a persistent beam, a chain of explosions or a stack of ultimates can no longer take a player from
     * full health in a moment, yet a target that stays in it still falls. Only PvP hits enter it.
     */
    public record Burst(double soft, double hard, double floor, double tau) {
        public static final Burst DEFAULT = new Burst(0.45, 0.7, 0.04, 160.0);
    }

    /** What is left of a burst pool {@code pool} after {@code ticks}. */
    public static double drain(Burst b, double pool, double ticks) {
        return ticks <= 0.0 || b.tau() <= 0.0 ? pool : pool * Math.exp(-ticks / b.tau());
    }

    /** The share of damage that counts with the pool at {@code pool} (a share of the target's maximum health). */
    public static double burstShare(Burst b, double pool) {
        if (pool <= b.soft()) {
            return 1.0;
        }
        if (pool >= b.hard() || b.hard() <= b.soft()) {
            return b.floor();
        }
        double u = (pool - b.soft()) / (b.hard() - b.soft());
        return 1.0 + (b.floor() - 1.0) * u;
    }

    /**
     * What counts of {@code amount} dealt into a pool already at {@code pool} (both in health points), on a target of {@code maxHealth}:
     * the share applied a little at a time as the pool fills ({0: the damage counted, 1: the pool after it}).
     */
    public static double[] burst(Burst b, double pool, double amount, double maxHealth) {
        double health = Math.max(1.0, maxHealth);
        double p = Math.max(0.0, pool);
        double left = Math.max(0.0, amount);
        double dealt = 0.0;
        int steps = 24;
        double step = left / steps;
        for (int i = 0; i < steps && left > 1.0E-9; i++) {
            double part = Math.min(step, left);
            double counted = part * burstShare(b, p / health);
            dealt += counted;
            p += counted;
            left -= part;
        }
        return new double[] {dealt, p};
    }

    // ------------------------------------------------------------------------------------------------------ Observation in PvP

    /**
     * Observation's dodge against another player (THE WILL OF BATTLE, section 21): never more than {@link #DODGE_CAP} of the blows
     * ({@link #DODGE_CAP_FUTURE} with Future Sight), so a full Observation build is a strong defence, never immunity; and each dodge
     * spends Energy (haki/HakiEnergy.dodge), as every dodge does, so it rewards picking the moment.
     */
    public static final double DODGE_CAP = 0.45;
    public static final double DODGE_CAP_FUTURE = 0.6;

    /** The dodge chance against a blow: {@code chance} as progression gives it, capped when a player strikes ({@code pvp}). */
    public static double dodge(double chance, boolean future, boolean pvp) {
        double c = Math.max(0.0, Math.min(1.0, chance));
        return pvp ? Math.min(c, future ? DODGE_CAP_FUTURE : DODGE_CAP) : c;
    }

    /** The highest Haki on: Ryou over Armament, the Conqueror's infusion over Ryou (the {@code conqueror}'s quests done). */
    public static Haki tier(boolean armament, boolean ryou, boolean conqueror) {
        if (!armament) {
            return Haki.NONE;
        }
        if (!ryou) {
            return Haki.ARMAMENT;
        }
        return conqueror ? Haki.CONQUEROR : Haki.RYOU;
    }

    /**
     * The progression defenses as one PvP divisor: {@code raw} is what Vitality's toughness and Armament's guard divide a
     * hit by in PvE (their product), {@code rawTop} the same at every cap; the share of the possible stack held (on a log scale, so each
     * defense counts by its own weight) goes on the shared curve, up to {@code 1 + defenseTop}.
     */
    public static double defense(Curves c, double raw, double rawTop) {
        if (raw <= 1.0 || rawTop <= 1.0) {
            return 1.0;
        }
        double share = Math.log(raw) / Math.log(rawTop);
        return 1.0 + c.defenseTop() * returns(share, c.bend());
    }

    /**
     * Health in PvP: a PvP hit is multiplied by this, so a target of {@code maxHealth} has an effective {@code baseHealth * (maxHealth /
     * baseHealth)^(1 - healthExponent)}: more health always lasts longer, with diminishing returns.
     */
    public static double health(Curves c, double maxHealth) {
        double ratio = Math.max(1.0, maxHealth / Math.max(1.0, c.baseHealth()));
        return Math.pow(ratio, Math.max(0.0, Math.min(1.0, c.healthExponent())));
    }

    /** The share of a hit one player deals another: moves are weighed for mobs and bosses, and two even players should fight half a minute. */
    public static final double EVEN = 0.5;

    /** Steps 1 to 4: the attack's base through offensive progression, Haki and the PvP scale. */
    public static double strike(Curves c, double base, double offense, double haki) {
        return Math.max(0.0, base) * offense * haki * EVEN * c.scale();
    }

    /** Step 5 (the progression defenses and health): what reaches armour. */
    public static double defend(double amount, double defense, double health) {
        return Math.max(0.0, amount) / Math.max(1.0, defense) * health;
    }

    /** Armour's share capped: what armour (and absorption) let through, {@code after}, never below {@code armorFloor * before}. */
    public static float armorFloor(Curves c, float before, float after) {
        return Math.max(after, (float) (before * Math.max(0.0, Math.min(1.0, c.armorFloor()))));
    }

    /** A PvP hit's whole resolution, steps 1 to 5 (for the tests and the balance report). */
    public static double resolve(Curves c, double base, int offensePoints, int offenseCap, Haki tier, int armamentStage,
                                 int conquerorStage, double rawDefense, double rawDefenseTop, double maxHealth) {
        double hit = strike(c, base, offense(c, offensePoints, offenseCap), haki(c, tier, armamentStage, conquerorStage));
        return defend(hit, defense(c, rawDefense, rawDefenseTop), health(c, maxHealth));
    }
}
