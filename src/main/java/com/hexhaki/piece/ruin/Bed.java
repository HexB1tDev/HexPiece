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
package com.hexhaki.piece.ruin;

/**
 * One column of the land under a ruin and round it (pure): its ground cut or filled to the level the ruin stands on, sloped away beside it,
 * its walls carried down to the ground where that falls off. Asked from any side, in any order, a column knows all that comes to it.
 */
public final class Bed {
    /** Left as it is. */
    public static final String KEEP = "";
    /** Taken away. */
    public static final String AIR = Sculpture.AIR;
    /** What covers the ground round it: grass, sand. */
    public static final String TURF = Stone.TURF;
    /** What lies under that: earth, sand. */
    public static final String SOIL = "#soil";
    /** The ground of the ruin's own foot (its top block). */
    public static final int LEVEL = -1;
    /** What a wall is carried down with when its own lowest block is no whole one. */
    private static final String ROUGH = "minecraft:cobblestone";
    /** How far beside its foot nothing taller than grass is left standing. */
    private static final int BARE = 2;

    private final Carving of;
    private final int x;
    private final int z;
    private final int ground;
    private final int want;
    private final int away;
    private final int low;
    private final String foot;

    /** The column (x, z) of {@code of}'s own place, the ground's top block now at {@code ground} ({@link #LEVEL}: just right). */
    public Bed(Carving of, int x, int z, int ground) {
        this.of = of;
        this.x = x;
        this.z = z;
        this.ground = ground;
        this.away = of.away(x, z);
        int slope = Math.max(0, this.away - 1);
        int lies = this.away > Carving.YARD ? ground : Math.max(LEVEL - slope, Math.min(LEVEL + slope, ground));
        this.want = this.away == 0 ? lies : Math.max(lies, Math.min(LEVEL, of.cover(x, z)));
        int lowest = Integer.MAX_VALUE;
        String under = ROUGH;
        for (int y = of.y0; y <= 0 && this.away == 0; y++) {
            String s = of.block(x, y, z);
            if (!s.isEmpty() && !s.startsWith("#")) {
                lowest = y;
                under = s.indexOf('[') < 0 && Joints.whole(s) ? s : ROUGH;
                break;
            }
        }
        this.low = lowest;
        this.foot = under;
    }

    /** Whether anything at all changes here. */
    public boolean touched() {
        return this.away <= Carving.YARD || this.want > this.ground || this.x >= this.of.x0 && this.x < this.of.x0 + this.of.nx && this.z >= this.of.z0 && this.z < this.of.z0 + this.of.nz;
    }

    /** The level its ground's top block comes to. */
    public int want() {
        return this.want;
    }

    /** The least and the most level it may change, {@code over}: how high what grows there reaches. */
    public int least() {
        return Math.min(Math.min(this.ground, this.want), this.of.y0) - 2;
    }

    public int most(int over) {
        return Math.max(this.of.y0 + this.of.ny, Math.max(this.want, over));
    }

    /** What comes to stand at {@code y}: a state, {@link #AIR}, {@link #TURF}, {@link #SOIL} or {@link #KEEP}. */
    public String at(int y) {
        String s = this.of.block(this.x, y, this.z);
        if (!s.isEmpty()) {
            return s;
        }
        if (this.away > Carving.YARD && this.want == this.ground) {
            return KEEP;
        }
        if (y > this.want) {
            // cut down to the level, with whatever grew on what is cut and close beside the walls
            return y <= this.ground || this.ground > this.want || this.away <= BARE ? AIR : KEEP;
        }
        if (this.low != Integer.MAX_VALUE && y < this.low && y > this.ground) {
            return this.foot;
        }
        if (y == this.want) {
            String on = this.of.block(this.x, y + 1, this.z);
            return y == this.ground ? KEEP : on.isEmpty() || on.equals(AIR) ? TURF : SOIL;
        }
        return y >= this.ground ? SOIL : KEEP;
    }

    /** Whether a hollow at {@code y} is to be filled, so that nothing of the ruin's falls into it. */
    public boolean firm(int y) {
        return this.away == 0 && y >= LEVEL - 5 && y <= this.want;
    }

    /** What the top of its ground is strewn with, and what grows on that ("": nothing of its own). */
    public String floor() {
        return this.of.block(this.x, this.want, this.z).isEmpty() ? this.of.floor(this.x, this.z) : KEEP;
    }

    public String plant() {
        return this.of.block(this.x, this.want + 1, this.z).isEmpty() ? this.of.plant(this.x, this.z) : KEEP;
    }
}
