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
package com.hexhaki.piece.clash;

/**
 * 6.2.6 (THE WILL OF BATTLE, stage 5): one attack as every clash sees it, whatever made it (a style's blow, a cut, a fruit's blow on the
 * clash board, a flying slash, a fruit's projectile or beam). Pure: the server builds one from the move's own numbers and the fighter's
 * state ({@code server/Clashes}, {@code server/ClashFlights}); {@link ClashStrength} weighs it, {@link ClashOutcome} decides what a
 * meeting of two does, {@link ClashSweep} finds where they meet. One description for every source, so two attacks from unrelated kits
 * resolve the same way.
 *
 * @param category  what kind of attack it is (only {@link Category#clashes} ones ever meet another)
 * @param weight    its role in its kit (an M1, a quick ability, a signature, a heavy charged one, an ultimate)
 * @param strike    what it strikes with (a bare fist or kick meets a blade only with Armament: {@link ClashRules#clashable})
 * @param look      whose power it is, for the clash's look (each side keeps its own in a mixed clash)
 * @param began     the game tick its active window opens
 * @param lands     the game tick it lands (its window closes {@link ClashRules#LATE} after)
 * @param reach     how far it reaches from its user (blocks; a projectile's: its range)
 * @param radius    the half thickness of its collision shape (blocks)
 * @param dx        its direction (unit, 3D: aerial attacks keep their pitch)
 * @param charge    0 to 1: how much of its charge it was released with
 * @param mastery   0 to 1: the user's mastery of what strikes (the style, the sword, the fruit)
 * @param attribute the user's offensive attribute points behind it (Combat for styles and swords, Fruit for fruits), 0 to 5000
 * @param haki      the strongest offensive Haki truly in it (counted once, never through damage and clash both)
 * @param ryou      the user's Ryou colour while Ryou is in it (opaque ARGB), else 0
 * @param hit       its damage before Haki (the base and mastery's share, as the move would deal)
 * @param residual  0 to 1: how much of the share {@link ClashOutcome#residual} allows may carry through a clash it wins
 * @param interruptible whether a clash it loses cuts its move off (a committed ultimate's body keeps going: only its blow is stopped)
 * @param penetrates whether, much stronger, it may go on through the attack it met (a beam, a great slash; never a fist)
 * @param struggles  whether two of them may hold against each other a moment (beams only)
 */
public record Attack(Category category, Weight weight, ClashRules.Kind strike, Look look, long began, long lands, double reach,
                     double radius, double dx, double dy, double dz, double charge, double mastery, int attribute, Haki haki, int ryou,
                     double hit, double residual, boolean interruptible, boolean penetrates, boolean struggles) {

    /** What kind of attack it is. */
    public enum Category {
        /** A blow of the body or a blade, within its user's reach. */
        MELEE(true),
        /** Something thrown or shot that flies on its own (a flying slash, an air bullet, a fist of magma). */
        PROJECTILE(true),
        /** A line that reaches out from its user and stays (a laser, a breath). */
        BEAM(true),
        /** A blast all round a point: it meets nothing head on, so it never clashes. */
        AREA(false),
        /** Healing, movement, teleportation, buffs, grabs' holds: no physical collision to clash. */
        UTILITY(false);

        private final boolean clashes;

        Category(boolean clashes) {
            this.clashes = clashes;
        }

        /** Whether attacks of this kind ever meet another. */
        public boolean clashes() {
            return this.clashes;
        }
    }

    /**
     * An attack's role in its kit (the ability damage budgets of the Will of Battle): how heavy it counts in a clash ({@link #heft}), a
     * plain M1 the least, an ultimate the most; never more than {@link #ULTIMATE}'s, however hard the move hits.
     */
    public enum Weight {
        LIGHT(1.0),
        QUICK(1.15),
        SIGNATURE(1.3),
        HEAVY(1.5),
        ULTIMATE(1.7);

        public final double heft;

        Weight(double heft) {
            this.heft = heft;
        }

        /**
         * The role a move of {@code hit} damage (before Haki) most likely has when its kit names none: by the budgets against an
         * ordinary 20-health body (an M1 2-3, a quick ability 5-8, a signature 9-13, a heavy one 15-22, an ultimate past that).
         */
        public static Weight of(double hit) {
            if (hit < 6.5) {
                return LIGHT;
            }
            if (hit < 9.0) {
                return QUICK;
            }
            if (hit < 14.0) {
                return SIGNATURE;
            }
            return hit < 22.0 ? HEAVY : ULTIMATE;
        }
    }

    /** The offensive Haki in an attack: one level, the highest truly in it. */
    public enum Haki {
        NONE(0.0),
        ARMAMENT(0.15),
        RYOU(0.25),
        /** A legitimate offensive Conqueror's infusion (never the visual lightning alone: {@code ClashHooks.conquerorInfused}). */
        CONQUEROR(0.35);

        /** What it adds to the attack's clash strength (once). */
        public final double bonus;

        Haki(double bonus) {
            this.bonus = bonus;
        }

        /** Some form of Armament is on: a bare blow may meet a blade. */
        public boolean armed() {
            return this != NONE;
        }

        public static Haki of(boolean armed, boolean ryou, boolean infused) {
            return infused ? CONQUEROR : ryou ? RYOU : armed ? ARMAMENT : NONE;
        }
    }

    /**
     * Whose power an attack is, for the clash's look: each side of a mixed clash keeps its own (magma's molten lumps and ice's shards in
     * the same burst), never one generic colour for every clash. Codes are sent to the clients ({@code S2CClash}).
     */
    public enum Look {
        PLAIN, STEEL, AIR, MAGMA, ICE, QUAKE, LIGHT, FIRE, STRING, MOCHI;

        /** A fruit's power (fire, magma, light, ice, a quake, string, mochi), not a bare body's, a blade's steel or pressed air. */
        public boolean elemental() {
            return this != PLAIN && this != STEEL && this != AIR;
        }

        public static Look byCode(int code) {
            Look[] all = values();
            return code >= 0 && code < all.length ? all[code] : PLAIN;
        }
    }

    /** Fist and blade radii of a melee attack's collision shape (blocks round the line it strikes along). */
    public static final double FIST_RADIUS = 0.45;
    public static final double BLADE_RADIUS = 0.4;

    public Attack {
        charge = clamp(charge);
        mastery = clamp(mastery);
        residual = clamp(residual);
        attribute = Math.max(0, attribute);
        hit = Math.max(0.0, hit);
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l > 1.0E-9) {
            dx /= l;
            dy /= l;
            dz /= l;
        }
    }

    /** Whether it can meet another at all: its category clashes. */
    public boolean clashes() {
        return this.category.clashes();
    }

    public boolean blade() {
        return this.strike == ClashRules.Kind.BLADE;
    }

    /** Some form of Armament is in it. */
    public boolean armed() {
        return this.haki.armed();
    }

    /** As the older rules see it (the active window, reach, damage, Armament and Ryou). */
    public ClashRules.Blow blow() {
        return new ClashRules.Blow(this.strike, this.began, this.lands, this.reach, this.hit, this.armed(), this.ryou);
    }

    /** A melee attack from an older blow: its weight from its damage unless named, no charge, the rest as given. */
    public static Attack melee(ClashRules.Blow blow, Weight weight, double charge, double mastery, int attribute, Haki haki, Look look,
                               double dx, double dy, double dz) {
        Haki h = haki == null ? Haki.of(blow.armed(), blow.ryou() != 0, false) : haki;
        return new Attack(Category.MELEE, weight == null ? Weight.of(blow.hit()) : weight, blow.kind(), look == null
            ? (blow.blade() ? Look.STEEL : Look.PLAIN) : look, blow.began(), blow.lands(), blow.reach(),
            blow.blade() ? BLADE_RADIUS : FIST_RADIUS, dx, dy, dz, charge, mastery, attribute, h, h == Haki.RYOU || h == Haki.CONQUEROR
            ? blow.ryou() : 0, blow.hit(), 1.0, true, false, false);
    }

    /** A projectile (or a beam: {@code beam}) set out at {@code now}, flying from then. */
    public static Attack flight(boolean beam, Weight weight, ClashRules.Kind strike, Look look, long now, double reach, double radius,
                                double dx, double dy, double dz, double charge, double mastery, int attribute, Haki haki, int ryou,
                                double hit, boolean penetrates) {
        return new Attack(beam ? Category.BEAM : Category.PROJECTILE, weight == null ? Weight.of(hit) : weight, strike, look, now,
            Long.MAX_VALUE / 4, reach, radius, dx, dy, dz, charge, mastery, attribute, haki == null ? Haki.NONE : haki, ryou, hit, 1.0,
            false, penetrates, beam);
    }

    /** The same attack, its damage times {@code k} (what is left of a projectile that went on through a weaker one). */
    public Attack weakened(double k) {
        return new Attack(this.category, this.weight, this.strike, this.look, this.began, this.lands, this.reach, this.radius, this.dx,
            this.dy, this.dz, this.charge, this.mastery, this.attribute, this.haki, this.ryou, this.hit * clamp(k), this.residual,
            this.interruptible, this.penetrates, this.struggles);
    }

    static double clamp(double v) {
        return Double.isNaN(v) ? 0.0 : Math.max(0.0, Math.min(1.0, v));
    }
}
