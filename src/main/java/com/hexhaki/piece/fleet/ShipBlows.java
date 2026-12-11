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
 * 5.4.0 (the owner's sea exploration list: "proper sea combat using Haki as well, and devil fruits, as in counting devil fruits, and
 * sword moves like that cut and shit should deal damage to the ship, but obviously reduced. Conqueror's Haki should also deal some
 * damage to the ship"): what a fruit's, a blade's or the Haki's blow takes off a ship's hull, and how often one user's blows count on one
 * ship (server/ShipStrikes lands them). Pure.
 *
 * <p>A ship's hull is 480 (the Wyrm) to 720 (the Breakwater) and a cannonball takes 40 of it: a blow takes half its damage on a body,
 * half again more with Armament Haki coating it, never more than a cannonball, unless it is an ultimate's (a blow of {@link #ULTIMATE}
 * or more on a body), which may take up to twice that and blow her up as she sinks (FleetShip.BLOWN_UP).
 */
public final class ShipBlows {
    /** A ship's share of a blow's damage on a body. */
    public static final float SHARE = 0.5F;
    /** Armament Haki coating the blow (the owner: "using Haki as well"). */
    public static final float HAKI = 1.5F;
    /** The most one blow takes (a cannonball's, FleetShot.HULL_DAMAGE). */
    public static final float MOST = 40.0F;
    /** A blow this hard on a body is an ultimate's: it may take up to {@link #MOST_ULTIMATE}. */
    public static final float ULTIMATE = 40.0F;
    public static final float MOST_ULTIMATE = 80.0F;
    /**
     * A fruit's ultimate on a ship, as a blow on a body (its damage on a body is a player's share of it: the island-shaking ones would be
     * a scratch on a hull): 30 off a hull, 45 with Haki.
     */
    public static final float ULTIMATE_BLOW = 60.0F;
    /** The most one blow takes of any ship's whole hull: even the sloop's 200 stands five of the hardest. */
    public static final float MOST_OF_HULL = 0.2F;
    /** One user's blows count on one ship at most once this often (ticks): a lingering move or a beam hurts her twice a second. */
    public static final int GAP = 10;

    private ShipBlows() {
    }

    /** What a blow of {@code damage} (on a body) takes off a hull; {@code haki}: Armament Haki coats it. */
    public static float share(float damage, boolean haki) {
        if (!(damage > 0.0F)) {
            return 0.0F;
        }
        float most = damage >= ULTIMATE ? MOST_ULTIMATE : MOST;
        return Math.min(most, damage * SHARE * (haki ? HAKI : 1.0F));
    }

    /**
     * 5.6.7 (the owner: "OP end game attacks should 1 shot NPC ships, damage should be proportional to NPC owned ships its only massively
     * reduced against player owned ships"): the sea's own ship (no one's) takes a blow in proportion to it, {@link #SEA_SCALE} times its
     * damage on a body (half again with Haki), no cap; an end-game blow ({@link #ULTIMATE} or more on a body) sinks her at once. A
     * player's ship takes the capped share ({@link #share}, {@link #onHull}) cut to {@link #PLAYER_SHARE} of it.
     */
    public static final float SEA_SCALE = 6.0F;
    public static final float PLAYER_SHARE = 0.15F;

    /** What a blow of {@code damage} on a body takes off the sea's own ship of {@code hull}. */
    public static float onSea(float damage, boolean haki, float hull) {
        if (!(damage > 0.0F)) {
            return 0.0F;
        }
        if (damage >= ULTIMATE) {
            return hull; // an end-game blow: she goes down
        }
        return damage * SEA_SCALE * (haki ? HAKI : 1.0F);
    }

    /** What a blow of {@code damage} on a body takes off a player's ship of {@code hull}: massively cut. */
    public static float onPlayers(float damage, boolean haki, float hull) {
        return onHull(share(damage, haki), hull) * PLAYER_SHARE;
    }

    /** A blow's share ({@link #share}) on a hull of {@code hull} (her whole): never more than {@link #MOST_OF_HULL} of it. */
    public static float onHull(float share, float hull) {
        return hull > 0.0F ? Math.min(share, hull * MOST_OF_HULL) : share;
    }

    /** Whether a blow at {@code now} counts after the same user's last on the same ship at {@code last} (ticks; MIN_VALUE: none). */
    public static boolean counts(long last, long now) {
        return last == Long.MIN_VALUE || now - last >= GAP || now < last;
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
