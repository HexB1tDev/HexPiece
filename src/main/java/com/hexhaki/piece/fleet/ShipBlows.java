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
package com.hexhaki.piece.fleet;

/**
 * What a fruit's, a blade's, a fist's or the Haki's blow takes off a ship's hull, and how often one user's blows count on one ship
 * (server/ShipStrikes lands them). Pure.
 *
 * <p>Hulls run from the sloop's 450 to the Breakwater's 2,000, and a cannonball takes 40 of one. The sea's own ships (no player's) take
 * {@link #SEA_SCALE} times a blow's damage on a body and an end-game blow ({@link #ULTIMATE} or more on a body) far more: one sinks a
 * brig, two the Vermilion Wyrm, three the Breakwater. A player's ship is their base, so she takes only {@link #SHARE} of a blow and never
 * more than {@link #MOST_OF_HULL} of her whole hull at once. Armament Haki coating the blow adds half again on both.
 */
public final class ShipBlows {
    /** A player's ship's share of a blow's damage on a body. */
    public static final float SHARE = 0.75F;
    /** Armament Haki coating the blow. */
    public static final float HAKI = 1.5F;
    /** The most one blow takes of a player's ship (a ball and a half, FleetShot.HULL_DAMAGE). */
    public static final float MOST = 60.0F;
    /** A blow this hard on a body is an end-game one: its share is {@link #ULTIMATE_SHARE}, up to {@link #MOST_ULTIMATE}. */
    public static final float ULTIMATE = 40.0F;
    public static final float ULTIMATE_SHARE = 2.0F;
    public static final float MOST_ULTIMATE = 160.0F;
    /**
     * A fruit's ultimate on a ship, as a blow on a body (its damage on a body is a player's share of it: the island-shaking ones would be
     * a scratch on a hull): 900 off one of the sea's own, 120 off a player's (160 with Haki).
     */
    public static final float ULTIMATE_BLOW = 60.0F;
    /**
     * The Bajrang Gun's fist coming down on a ship herself (server/ShipStrikes.crush), a perfect one's: off a player's ship as it is, past
     * {@link #MOST_OF_HULL} (a small or a middling hull is gone, a flagship barely floats), and off one of the sea's own, whatever she is.
     */
    public static final float CRUSH = 1200.0F;
    public static final float CRUSH_ON_SEA = 3000.0F;
    /** The most one blow takes of a player's ship's whole hull: even the sloop stands eight of the hardest. */
    public static final float MOST_OF_HULL = 0.12F;
    /** One user's blows count on one ship at most once this often (ticks): a lingering move or a beam hurts her twice a second. */
    public static final int GAP = 10;
    /** What an explosion of a move's takes at least, as a blow on a body: this much and {@link #BLAST_BLOCK} more a block of its radius. */
    static final float BLAST = 3.0F;
    static final float BLAST_BLOCK = 1.0F;

    private ShipBlows() {
    }

    /** What a blow of {@code damage} (on a body) takes off a player's ship before {@link #onHull}; {@code haki}: Armament Haki coats it. */
    public static float share(float damage, boolean haki) {
        if (!(damage > 0.0F)) {
            return 0.0F;
        }
        boolean ultimate = damage >= ULTIMATE;
        return Math.min(ultimate ? MOST_ULTIMATE : MOST, damage * (ultimate ? ULTIMATE_SHARE : SHARE) * (haki ? HAKI : 1.0F));
    }

    /** The sea's own ship (no one's) takes this many times a blow's damage on a body, half again with Haki. */
    public static final float SEA_SCALE = 6.0F;
    /** ... and this many times an end-game blow's ({@link #ULTIMATE} or more on a body), never more than {@link #MOST_ON_SEA}. */
    public static final float ULTIMATE_ON_SEA = 15.0F;
    public static final float MOST_ON_SEA = 900.0F;

    /** What a blow of {@code damage} on a body takes off the sea's own ship. */
    public static float onSea(float damage, boolean haki) {
        if (!(damage > 0.0F)) {
            return 0.0F;
        }
        return Math.min(MOST_ON_SEA, damage * (damage >= ULTIMATE ? ULTIMATE_ON_SEA : SEA_SCALE) * (haki ? HAKI : 1.0F));
    }

    /** What a weapon that has its own measure for the sea's own ships takes off one: {@code amount}, half again with Haki. */
    public static float offSea(float amount, boolean haki) {
        return amount > 0.0F ? Math.min(MOST_ON_SEA, amount * (haki ? HAKI : 1.0F)) : 0.0F;
    }

    /** What a blow of {@code damage} on a body takes off a player's ship of {@code hull}. */
    public static float onPlayers(float damage, boolean haki, float hull) {
        return onHull(share(damage, haki), hull);
    }

    /** A blow's share ({@link #share}) on a hull of {@code hull} (her whole): never more than {@link #MOST_OF_HULL} of it. */
    public static float onHull(float share, float hull) {
        return hull > 0.0F ? Math.min(share, hull * MOST_OF_HULL) : share;
    }

    /** What a fist of {@code power} (1: a perfect one's) coming down on a ship takes off her hull; {@code own}: one of the sea's own. */
    public static float crush(double power, boolean own) {
        double p = Math.max(0.0, Math.min(1.0, power));
        return (float) ((own ? CRUSH_ON_SEA : CRUSH) * p * p);
    }

    /** The blow an explosion of {@code radius} blocks lands on every hull it reaches, whatever else its move does to her. */
    public static float blast(double radius) {
        return radius > 0.0 ? (float) (BLAST + BLAST_BLOCK * Math.min(20.0, radius)) : 0.0F;
    }

    /**
     * How much of a blow taking {@code amount} counts on a ship the same user struck for {@code before} at {@code last}: all of it once
     * a GAP; within it only what it is harder than that one by, so a jab, a beam's touch or the edge of a blast never spares her the
     * blow that follows it.
     */
    public static float counted(long last, float before, long now, float amount) {
        return counts(last, now) ? amount : Math.max(0.0F, amount - before);
    }

    /** Whether a blow at {@code now} counts after the same user's last on the same ship at {@code last} (ticks; MIN_VALUE: none). */
    public static boolean counts(long last, long now) {
        return last == Long.MIN_VALUE || now - last >= GAP || now < last;
    }

    /** How far apart (a share of the way) the points of {@link #samples} lie. */
    public static double step(double length, double radius) {
        return 1.0 / Math.max(1, samples(length, radius) - 1);
    }

    /**
     * How many points along a blow from a to b ({@code length} blocks) of {@code radius} test her hull: one every half its radius (at
     * least every half block, at most every 2 blocks), the ends included; at most 160.
     */
    public static int samples(double length, double radius) {
        double step = Math.max(0.5, Math.min(2.0, radius * 0.5));
        return (int) Math.min(160, Math.ceil(length / step)) + 1;
    }

    /**
     * Gear 5's moves, which live in the original jar (GearServerController) and land through its {@code fx(player, kind, at, size)}
     * (S2CGearFx.Kind's names; {@code size} its own scale, about 0.5 to 4, the rubber world's its radius): the blow a ship takes from
     * one, as a blow on a body (0: none). A pistol's or a gatling's fist landing (IMPACT) is a punch of about 9 a scale; the star gun
     * 24 a scale; a coil's release, a landing or the Bajrang Gun's slam 15 a scale (the Bajrang Gun's is an ultimate's); the rubber
     * world's field 30 once it settles. The transformation's beats (AWAKEN_BURST), its bounces and its own lightning are no blows.
     */
    public static float gear(String kind, float size) {
        float s = Math.max(0.5F, Math.min(4.0F, Float.isNaN(size) ? 1.0F : size));
        if (kind == null) {
            return 0.0F;
        }
        switch (kind) {
            case "IMPACT":
                return 9.0F * Math.max(1.0F, s);
            case "STAR_GUN":
                return 24.0F * s;
            case "COIL_RELEASE":
            case "AWAKEN_LAND":
                return 15.0F * s;
            case "RUBBER_FIELD":
                return 30.0F;
            default:
                return 0.0F;
        }
    }

    /** How far a Gear 5 effect's blow reaches round its spot (blocks): its scale's, the rubber world's own radius. */
    public static double gearReach(String kind, float size) {
        float s = Math.max(0.5F, Math.min(4.0F, Float.isNaN(size) ? 1.0F : size));
        if ("RUBBER_FIELD".equals(kind)) {
            return Float.isNaN(size) ? 3.0 : Math.max(3.0, Math.min(30.0, size));
        }
        if ("IMPACT".equals(kind)) {
            return 1.0 + 0.3 * s;
        }
        return 2.4 * s;
    }
}
