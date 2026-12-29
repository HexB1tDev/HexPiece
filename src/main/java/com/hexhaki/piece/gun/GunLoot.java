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
package com.hexhaki.piece.gun;

import com.hexhaki.piece.fleet.ChestArt;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * Which chest holds one of the six named guns (pure): seldom any, and the finer the chest the likelier and the finer. Sunk ships, buried
 * treasure, ruins, warlords and legendary beasts all draw from here; no gun has a price, so nobody farms them for Hexes.
 */
public final class GunLoot {
    /** The chance (in a thousand) of a named gun in a chest of each rank, and the weights of its own rank (rare, legendary, mythical). */
    static final int[] CHANCE = {0, 0, 8, 30, 80};
    static final int[][] OF = {{0, 0, 0}, {0, 0, 0}, {100, 0, 0}, {65, 35, 0}, {35, 45, 20}};

    private GunLoot() {
    }

    /** The guns of {@code rank} (fleet/ChestArt's). */
    public static List<Gun> of(int rank) {
        List<Gun> out = new ArrayList<>();
        for (Gun gun : Gun.values()) {
            if (gun.rank() == rank) {
                out.add(gun);
            }
        }
        return out;
    }

    /** The gun in a chest of {@code rank} this time, or null, as most often. */
    public static Gun found(int rank, IntUnaryOperator rand) {
        int r = Math.max(ChestArt.COMMON, Math.min(ChestArt.MYTHICAL, rank));
        if (CHANCE[r] == 0 || rand.applyAsInt(1000) >= CHANCE[r]) {
            return null;
        }
        int pick = rand.applyAsInt(100);
        int k = 0;
        while (pick >= OF[r][k]) {
            pick -= OF[r][k++];
        }
        List<Gun> all = of(ChestArt.RARE + k);
        return all.get(rand.applyAsInt(all.size()));
    }

    /** How many bullets lie beside a gun that is found: least, and the most more. */
    static final int WITH = 12;
    static final int MORE = 9;
    /** What a fighter of the sea who carries a gun has left on them when they fall: least, and the most more. */
    static final int FALLEN = 2;
    static final int FALLEN_MORE = 5;

    /** The bullets beside a gun that is found. */
    public static int bullets(IntUnaryOperator rand) {
        return WITH + rand.applyAsInt(MORE);
    }

    /** The bullets of a fallen fighter who carried a gun. */
    public static int fallen(IntUnaryOperator rand) {
        return FALLEN + rand.applyAsInt(FALLEN_MORE);
    }

    /** Bullets into {@code out}, a chest's list, if a gun lies in it and none do yet: whoever finds a gun can fire it. */
    public static void loaded(List<String[]> out, IntUnaryOperator rand) {
        boolean gun = false;
        for (String[] one : out) {
            if (one[0].equals(BulletItem.ITEM)) {
                return;
            }
            gun |= one[0].startsWith("hexhaki:gun_");
        }
        if (gun) {
            out.add(new String[] {BulletItem.ITEM, Integer.toString(bullets(rand))});
        }
    }

    /** A gun found ({@link #found}) into {@code out}, as an item id and a count. */
    public static void into(List<String[]> out, int rank, IntUnaryOperator rand) {
        Gun gun = found(rank, rand);
        if (gun != null) {
            out.add(new String[] {"hexhaki:gun_" + gun.key(), "1"});
        }
    }
}
