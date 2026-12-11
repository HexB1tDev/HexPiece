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
 * 5.3.9, the sea's own ships at war (the owner's sea exploration list, item 4: "if two ships spawn, like pirates usually fight marines,
 * just like they do"), pure: when a ship of the sea's takes another for her foe, how she closes and lays her broadside on her, and how her
 * gunners lay their guns (the ball's own flight, fleet/FleetShot: its speed, drag and fall) and lead her. The ship's half is
 * FleetShip.battle; the foes are chosen by server/SeaShipsServer.foe.
 */
public final class SeaBattle {
    private SeaBattle() {
    }

    /** She looks round for a foe this often (ticks), as far as this (blocks); a foe further than {@link #LOSE} is let go. */
    public static final int LOOK_EVERY = 40;
    public static final double SIGHT = 112.0;
    public static final double LOSE = 160.0;
    /**
     * Her distances in a fight, past {@code room} (her reach and her foe's, from their middles: two hulls that size touch at it): further
     * than {@link #CLOSE} past it she closes under {@link #CLOSING_SAILS}; nearer, she lays her broadside on her foe at {@link #FIGHT_SAILS};
     * nearer than {@link #KEEP_OFF} past it she bears away a little as she fights (never a ram). Her guns fire within {@link #RANGE} past
     * it, each again after {@link #RELOAD} ticks (slower than a player's gun crew, fleet/FleetShip.RELOAD).
     */
    public static final double CLOSE = 26.0;
    /**
     * 5.4.2 (the owner: "they're too fast by default"): her sails closing on her foe ({@link #CLOSING_SAILS}: two, never every sail
     * as before: a player's ship under every sail outruns her) and fighting near ({@link #FIGHT_SAILS}: two, as before: on one a bow
     * gun's runs no longer keep her bow on a broadside ship that circles her, FleetTests' two ships meeting).
     */
    public static final int CLOSING_SAILS = 2;
    public static final int FIGHT_SAILS = 2;
    public static final double KEEP_OFF = 8.0;
    /**
     * With only a bow gun she makes for her foe till {@link #BOW_OFF} past {@code room}, then heaves to with her bow on her (she still
     * turns at rest, fleet/ShipMotion.REST_TURN, to keep it on); nearer than {@link #KEEP_OFF} past it she turns {@link #BOW_AWAY}
     * degrees off her under sail and comes round again.
     */
    public static final double BOW_OFF = 30.0;
    public static final double BOW_AWAY = 100.0;
    public static final double BOW_ON = 12.0;
    public static final double RANGE = 56.0;
    public static final int RELOAD = 100;
    /** A gun fires once laid within this of its aim (degrees), its aim spread so (degrees: a gun crew is no marksman). */
    public static final double LAID = 2.5;
    public static final double SPREAD_YAW = 1.6;
    public static final double SPREAD_PITCH = 0.9;

    /** The heading (Minecraft's yaw, radians) from (x, z) to (tx, tz): her bow along (-sin yaw, cos yaw). */
    public static double bearing(double x, double z, double tx, double tz) {
        return Math.atan2(-(tx - x), tz - z);
    }

    /**
     * Her course in a fight (Minecraft's yaw, radians), heading {@code yaw}, her foe bearing {@code bearing} at {@code distance} with
     * {@code room} between their middles. With guns on her beams ({@code broadside}): far off, straight for her; near, her side to her
     * (whichever side is nearer her own heading), bearing away a little when too near. With guns only at her bow (a cutter's bow gun):
     * her bow on her (hove to near, {@link #sails}), until too near, then away and round again.
     */
    public static double course(double yaw, double bearing, double distance, double room, boolean broadside) {
        if (!broadside) {
            if (distance >= room + KEEP_OFF) {
                return bearing;
            }
            double away = Math.toRadians(BOW_AWAY);
            double port = SeaShips.wrap(bearing - away);
            double starboard = SeaShips.wrap(bearing + away);
            return Math.abs(SeaShips.wrap(port - yaw)) <= Math.abs(SeaShips.wrap(starboard - yaw)) ? port : starboard;
        }
        if (broadside && distance > room + CLOSE) {
            return bearing;
        }
        double off = Math.toRadians(distance < room + KEEP_OFF ? 125.0 : 90.0);
        double port = SeaShips.wrap(bearing - off);
        double starboard = SeaShips.wrap(bearing + off);
        return Math.abs(SeaShips.wrap(port - yaw)) <= Math.abs(SeaShips.wrap(starboard - yaw)) ? port : starboard;
    }

    /**
     * Her sails in a fight at {@code distance} ({@code room} and {@code broadside} as {@link #course}): {@link #CLOSING_SAILS} far off,
     * {@link #FIGHT_SAILS} near; with only a bow gun, between {@link #KEEP_OFF} and {@link #BOW_OFF} past {@code room} hove to with
     * her bow on her foe (heading {@code yaw}, her foe bearing {@code bearing}), a little sail set to come round faster while her foe is
     * more than {@link #BOW_ON} degrees off her bow.
     */
    public static int sails(double yaw, double bearing, double distance, double room, boolean broadside) {
        if (!broadside && distance >= room + KEEP_OFF && distance <= room + BOW_OFF) {
            return Math.abs(Math.toDegrees(SeaShips.wrap(bearing - yaw))) > BOW_ON ? 1 : 0;
        }
        return distance > room + CLOSE ? CLOSING_SAILS : FIGHT_SAILS;
    }

    /** Whether any of her guns bears on her beam (port or starboard): she fights broadside on, else bow on. */
    public static boolean broadside(java.util.List<ShipType.Gun> guns) {
        for (ShipType.Gun g : guns) {
            if (bears(g, 1.0, 0.0) || bears(g, -1.0, 0.0)) {
                return true;
            }
        }
        return false;
    }

    /** Whether her guns reach a foe at {@code distance} ({@code room} as {@link #course}). */
    public static boolean inRange(double distance, double room) {
        return distance <= room + RANGE;
    }

    /**
     * The elevation (degrees) that sends a ball out of a muzzle at {@code speed} (blocks a tick) to a point {@code across} blocks off and
     * {@code up} blocks above it, on the ball's own flight (FleetShot: it moves, then slows by DRAG and falls by GRAVITY, each tick); the
     * low one (the flat shot); NaN where no elevation from -20 to 40 degrees reaches it.
     */
    public static double elevation(double across, double up, double speed) {
        double lo = -20.0;
        double hi = 40.0;
        if (height(across, lo, speed) > up || !(height(across, hi, speed) >= up)) {
            return Double.NaN;
        }
        for (int i = 0; i < 30; i++) {
            double mid = (lo + hi) * 0.5;
            if (height(across, mid, speed) < up) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return (lo + hi) * 0.5;
    }

    /** The ball's height (blocks above the muzzle) once it has come {@code across} blocks, fired at {@code degrees}; NaN if it never does. */
    public static double height(double across, double degrees, double speed) {
        double a = Math.toRadians(degrees);
        double vx = Math.cos(a) * speed;
        double vy = Math.sin(a) * speed;
        double x = 0.0;
        double y = 0.0;
        for (int tick = 0; tick < FleetShot.LIFE; tick++) {
            double nx = x + vx;
            double ny = y + vy;
            if (nx >= across) {
                double u = (across - x) / (nx - x);
                return y + (ny - y) * u;
            }
            x = nx;
            y = ny;
            vx *= FleetShot.DRAG;
            vy = vy * FleetShot.DRAG - FleetShot.GRAVITY;
        }
        return Double.NaN;
    }

    /** The ticks the ball takes to come {@code across} blocks, fired at {@code degrees} (for leading a foe); the ball's life if never. */
    public static int flight(double across, double degrees, double speed) {
        double vx = Math.cos(Math.toRadians(degrees)) * speed;
        double x = 0.0;
        for (int tick = 1; tick <= FleetShot.LIFE; tick++) {
            x += vx;
            if (x >= across) {
                return tick;
            }
            vx *= FleetShot.DRAG;
        }
        return FleetShot.LIFE;
    }

    /**
     * Whether gun {@code g} can be trained on a direction (her frame: dx, dz) at all: its swing from its rest (its forward) within its
     * yaw limits, with a degree to spare.
     */
    public static boolean bears(ShipType.Gun g, double dx, double dz) {
        double[] f = g.forward();
        double h = Math.hypot(dx, dz);
        double fh = Math.hypot(f[0], f[2]);
        if (h < 1e-6 || fh < 1e-6) {
            return false;
        }
        double fx = f[0] / fh;
        double fz = f[2] / fh;
        double ux = dx / h;
        double uz = dz / h;
        double alpha = Math.toDegrees(Math.atan2(fz * ux - fx * uz, fx * ux + fz * uz)); // as fleet/GunAim.aim
        return alpha >= g.yawMin() - 1.0 && alpha <= g.yawMax() + 1.0;
    }
}
