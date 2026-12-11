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
 * 5.1.8 (the owner's list: craftable cannonballs, loaded by right-clicking a gun, a triple turret taking three): a ship's gun fires only
 * the balls loaded into it, one ball a barrel. A deck cannon holds one, a triple turret three (a gun holds as many as it has muzzles). Each
 * right-click with cannonballs in hand loads one, by its gunner at the gun or by anyone on deck beside it. A shot spends what is loaded
 * (a part-loaded triple fires its middle barrel first). In creative, a gun fires every barrel with nothing loaded, as a bow shoots.
 * Pure rules: the ship (FleetShip) and the server (FleetServer.load) use them; FleetTests check them.
 */
public final class Gunnery {
    /** The fewest ticks between two balls loaded by one player (holding the use key loads a ball about every quarter second). */
    public static final int LOAD_TICKS = 5;

    private Gunnery() {
    }

    /** A gun's key in her saved loads: its outfit socket, or its id for a gun of her bare hull. */
    public static String key(ShipType.Gun gun) {
        return gun.socket() != null ? gun.socket() : "gun:" + gun.id();
    }

    /** How many balls gun {@code gun} holds: one a muzzle. */
    public static int capacity(ShipType.Gun gun) {
        return Math.max(1, gun.muzzles().size());
    }

    /** How many barrels fire: all of them in creative, else what is loaded (never more than it has barrels). */
    public static int firing(int loaded, int barrels, boolean creative) {
        return creative ? barrels : Math.max(0, Math.min(loaded, barrels));
    }

    /** What stays loaded after a shot of {@code fired} barrels (creative spends none). */
    public static int afterShot(int loaded, int fired, boolean creative) {
        return creative ? loaded : Math.max(0, loaded - fired);
    }

    /**
     * The order a part-loaded gun's barrels fire in: the middle first, then outwards (each muzzle's place, any frame: the nearest to
     * their middle first; equal ones in the gun's own order).
     */
    public static int[] order(double[][] muzzles) {
        int n = muzzles.length;
        double cx = 0.0;
        double cy = 0.0;
        double cz = 0.0;
        for (double[] m : muzzles) {
            cx += m[0] / n;
            cy += m[1] / n;
            cz += m[2] / n;
        }
        Integer[] idx = new Integer[n];
        double[] d = new double[n];
        for (int i = 0; i < n; i++) {
            idx[i] = i;
            double dx = muzzles[i][0] - cx;
            double dy = muzzles[i][1] - cy;
            double dz = muzzles[i][2] - cz;
            d[i] = dx * dx + dy * dy + dz * dz;
        }
        java.util.Arrays.sort(idx, (a, b) -> Math.abs(d[a] - d[b]) < 1e-9 ? Integer.compare(a, b) : Double.compare(d[a], d[b]));
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            out[i] = idx[i];
        }
        return out;
    }

    /** The gunner's line over the hotbar: the gun's state, its load (not in creative), her hull, the keys. */
    public static String status(int reload, int loaded, int capacity, boolean creative, int hullPercent) {
        String state;
        if (!creative && loaded == 0) {
            state = "Empty: right-click with cannonballs to load";
        } else if (reload > 0) {
            state = "Reloading...";
        } else {
            state = "Ready to fire";
        }
        String load = creative ? "" : "   Loaded " + loaded + "/" + capacity;
        return state + load + "   Hull " + hullPercent + "%   [look to aim, attack to fire, Shift leave]";
    }

    /** What a player is told when they load (or cannot): the new load, the gun full, or nothing in hand. */
    public static String loaded(int loaded, int capacity) {
        return loaded >= capacity ? "Cannonball loaded: " + loaded + "/" + capacity + ", ready to fire"
            : "Cannonball loaded: " + loaded + "/" + capacity;
    }

    public static String full(int capacity) {
        return "The gun is fully loaded (" + capacity + "/" + capacity + ")";
    }

}
