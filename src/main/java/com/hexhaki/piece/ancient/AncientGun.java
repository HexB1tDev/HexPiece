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
package com.hexhaki.piece.ancient;

import java.util.function.IntUnaryOperator;

/**
 * The ancient cannons (pure): weapons of a lost age, found and never made. One is set into a gun a ship already carries; from then on that
 * gun takes no cannonballs. It gathers itself, lets go all at once, and is spent until it has drawn its strength back, wherever the ship is.
 *
 * <ul>
 *   <li>{@link #PLUTON}, Nature's Might: a green beam that burns through the air and follows the gun while it lasts;</li>
 *   <li>{@link #GAON}, the Gravitic Cannon: one wave of crushing weight that widens as it goes and throws back ships and all aboard them;</li>
 *   <li>{@link #FROST}, the Ice Blaster: a beam of cold that holds a ship where she lies.</li>
 * </ul>
 *
 * None is the better one. They rest equally long, take equally much off the sea's own ships and off a legendary beast, and are found equally
 * often; on a player's ship and on a body what one does beside its blow (a throw, a hold) is weighed against it ({@link #worth}). The
 * Gravitic Cannon's shorter reach pays for the width of its wave. They have no rank among the fruits' five: ANCIENT is all that stands
 * by their names.
 *
 * The constants are the names their items and the ships' saved guns go by, and stay as they are; what is read is the label.
 *
 * None of them ever harms a block: what players have built is out of their reach.
 */
public enum AncientGun {
    PLUTON("Nature's Might", 30, 40, 80.0, 1.5, 1.5, 24.0F, 144.0F, 11.0F, 0.0, 0, "tide_regent", 21.2, 2.0),
    GAON("Gravitic Cannon", 18, 20, 60.0, 1.8, 7.5, 32.0F, 288.0F, 15.0F, 1.0, 0, "ember_maw", 21.4, 2.2),
    FROST("Ice Blaster", 22, 40, 80.0, 1.0, 1.4, 12.0F, 144.0F, 6.0F, 0.0, 160, "frost_lance", 19.8, 2.0);

    /** A blow of a beam every so many ticks (fleet/ShipBlows.GAP: no ship feels one oftener). */
    public static final int BEAT = 10;
    /** Ticks from the end of a shot until the next may be fired, the same for each: 45 seconds. */
    public static final int RECHARGE = 900;
    /** The colour of their names (0xRRGGBB): the letters of their plate, no rank's. */
    public static final int NAME = 0xF3DFA6;

    /**
     * What a throw and a second's hold count for beside a blow, in hull points of a player's ship (a cannonball takes 40): a ship thrown fourteen
     * blocks has her gunners' aim spoilt for a shot or so; one held for eight seconds is hit by a ball that would have missed her.
     */
    static final double THROW = 24.0;
    static final double HOLD = 4.5;
    /** The same on a body, in its own health: thrown off its feet, or into the sea; a second frozen. */
    static final double THROW_BODY = 14.0;
    static final double HOLD_BODY = 5.0;

    public final String label;
    /** Ticks from the end of its shot until it may fire again ({@link #RECHARGE}); how long it gathers before one, and how long one lasts. */
    public final int recharge = RECHARGE;
    public final int gather;
    public final int lasts;
    /** How far it reaches, and how wide it is at the muzzle and at its end (blocks). */
    public final double reach;
    public final double near;
    public final double far;
    /** Each beat: the blow on a player's ship, as one on a body (fleet/ShipBlows), what it takes off the sea's own ships, and off a body. */
    public final float hull;
    public final float sea;
    public final float body;
    /** How hard it throws what it meets (1: a ship some fourteen blocks), and how long it holds a ship fast (ticks). */
    public final double shove;
    public final int freeze;

    /** Its model (assets/hexpiece/geo/cannons), how far its glass lies in front of its trunnions and how wide that is (the model's sixteenths). */
    public final String model;
    public final double glass;
    public final double bore;

    AncientGun(String label, int gather, int lasts, double reach, double near, double far, float hull, float sea, float body, double shove, int freeze, String model,
        double glass, double bore) {
        this.label = label;
        this.gather = gather;
        this.lasts = lasts;
        this.reach = reach;
        this.near = near;
        this.far = far;
        this.hull = hull;
        this.sea = sea;
        this.body = body;
        this.shove = shove;
        this.freeze = freeze;
        this.model = model;
        this.glass = glass;
        this.bore = bore;
    }

    /** Its name with the plate of its age before it. */
    public String titled() {
        return com.hexhaki.piece.chat.RankTag.ANCIENT + " " + this.label;
    }

    /** Its item's name. */
    public String item() {
        return "ancient_" + this.name().toLowerCase(java.util.Locale.ROOT);
    }

    /** The cannon of the item or the saved name {@code id} ("hexhaki:ancient_pluton", "PLUTON"), or null. */
    public static AncientGun of(String id) {
        for (AncientGun g : values()) {
            if (id != null && (id.equals("hexhaki:" + g.item()) || id.equals(g.name()))) {
                return g;
            }
        }
        return null;
    }

    /** From pulling the trigger until it may be pulled again (ticks). */
    public int cycle() {
        return this.gather + this.lasts + this.recharge;
    }

    /** How often it strikes in one shot. */
    public int beats() {
        return Math.max(1, this.lasts / BEAT);
    }

    /** What one whole shot is worth on a player's ship: what it takes off her hull, and what it does to her beside ({@link #THROW}, {@link #HOLD}). */
    public double worth() {
        return this.beats() * com.hexhaki.piece.fleet.ShipBlows.share(this.hull, false) + this.shove * THROW + this.freeze / 20.0 * HOLD;
    }

    /** The same on a body that stands in all of it (one is frozen half as long as a ship is held). */
    public double worthOnBody() {
        return this.beats() * this.body + this.shove * THROW_BODY + this.freeze / 40.0 * HOLD_BODY;
    }

    /** Whether it strikes {@code t} ticks after the trigger was pulled. */
    public boolean strikes(int t) {
        int into = t - this.gather;
        return into >= 0 && into < this.beats() * BEAT && into % BEAT == 0;
    }

    /** How many cannonballs one beat counts for on a legendary beast (boss/BossRules: they feel a ship's guns, by their own rule). */
    public int balls() {
        return this == GAON ? 2 : 1;
    }

    /** How wide it is {@code along} blocks from the muzzle. */
    public double wide(double along) {
        return this.near + (this.far - this.near) * Math.max(0.0, Math.min(1.0, along / this.reach));
    }

    /** What its gunner reads: {@code left} ticks until it may fire again, of which the first are its gathering and its shot. */
    public String status(int left) {
        if (left <= 0) {
            return this.label + " is ready";
        }
        if (left > this.recharge) {
            return left > this.recharge + this.lasts ? "Gathering..." : this.label;
        }
        return "Recharging " + (int) (100.0 * (this.recharge - left) / this.recharge) + "%";
    }

    // ------------------------------------------------------------------------------------------------------------------- where they lie

    /** Where one may turn up, and how often in a thousand. */
    public enum Lair {
        VAULT(40), BEAST(50), WARLORD(20), FLEET(30);

        final int chance;

        Lair(int chance) {
            this.chance = chance;
        }
    }

    /** The cannon that lies in {@code lair}'s hoard this time, each as often as the others, or null, as most often. */
    public static AncientGun found(Lair lair, IntUnaryOperator rand) {
        return rand.applyAsInt(1000) >= lair.chance ? null : values()[rand.applyAsInt(values().length)];
    }
}
