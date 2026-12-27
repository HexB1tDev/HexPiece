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
 * One column of the land under a ruin and round it (pure): its ground cut or filled to the level the ruin stands on and led over into the
 * land's own as far off as it takes, never in a step or a straight bank; earth drifted against its walls, which are carried down to the
 * ground where that falls off. Asked from any side, in any order, a column knows all that comes to it.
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
    public static final int BARE = 2;
    /** The land's own ground takes over this far off, and so much farther for every block it lies higher or lower. */
    private static final double SHOULDER = 5.0;
    private static final double SLOPE = 2.3;
    /** How far a path is worn before its front, and how wide. */
    private static final int PATH = 24;
    private static final double PATH_WIDE = 2.1;
    /** A tree this far from its walls keeps the ground it is rooted in when that is hardly off. */
    private static final double ROOTED = 3.0;

    private final Carving of;
    private final int x;
    private final int z;
    private final int ground;
    private final int want;
    private final double away;
    private final int low;
    private final String foot;

    /** The column (x, z) of {@code of}'s own place, the ground's top block now at {@code ground} ({@link #LEVEL}: just right). */
    public Bed(Carving of, int x, int z, int ground) {
        this(of, x, z, ground, false);
    }

    /** The same, a tree standing on it if {@code rooted}. */
    public Bed(Carving of, int x, int z, int ground, boolean rooted) {
        this.of = of;
        this.x = x;
        this.z = z;
        this.ground = ground;
        this.away = of.away(x, z);
        int lies = this.lies();
        if (rooted && this.away >= ROOTED && Math.abs(lies - ground) <= 1) {
            lies = ground;
        }
        this.want = this.away == 0.0 ? lies : Math.max(lies, Math.min(LEVEL, of.cover(x, z)));
        int lowest = Integer.MAX_VALUE;
        String under = ROUGH;
        for (int y = of.y0; y <= 0 && this.away == 0.0; y++) {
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

    /** The level its ground comes to: the ruin's own at its foot, the land's own a way off, and between them as a hillside lies. */
    private int lies() {
        if (this.away == 0.0) {
            return LEVEL;
        }
        if (this.away > Carving.YARD) {
            return this.ground;
        }
        long seed = this.of.seed() + 61;
        int off = this.ground - LEVEL;
        double reach = Math.min(Carving.YARD, SHOULDER + SLOPE * Math.abs(off));
        double far = this.away - 1.0 + 2.4 * Grain.soft(seed, this.x / 7.0, 0, this.z / 7.0) + 0.9 * Grain.soft(seed + 1, this.x / 2.6, 0, this.z / 2.6);
        double t = Math.max(0.0, Math.min(1.0, Math.max(far, this.away - Carving.YARD + reach) / reach));
        int lies = LEVEL + (int) Math.round(off * t * t * (3.0 - 2.0 * t));
        // earth blown and washed against a wall, more of it here than there
        return lies == LEVEL && this.of.wall(this.x, this.z) >= 3 && Grain.soft(seed + 2, this.x / 3.3, 0, this.z / 3.3) > 0.12 ? LEVEL + 1 : lies;
    }

    /** Whether anything at all changes here. */
    public boolean touched() {
        return this.away == 0.0 || this.want != this.ground || this.away <= BARE || this.x >= this.of.x0 && this.x < this.of.x0 + this.of.nx && this.z >= this.of.z0 && this.z < this.of.z0 + this.of.nz
            || this.way() || !this.floor().isEmpty();
    }

    /** What its walls are carried down with at {@code y}, under their own lowest block ("": nothing). */
    public String carried(int y) {
        return this.low != Integer.MAX_VALUE && y < this.low ? this.foot : KEEP;
    }

    /** How far it lies from the ruin's foot (blocks, 100: beyond all that is its own). */
    public double away() {
        return this.away;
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
            // cut down to the level, with whatever stood on what is cut and close beside the walls
            return y <= this.ground || this.away <= BARE ? AIR : KEEP;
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

    /** Whether what grows on its ground as it was goes: that ground is cut away, or under more earth, too near a wall or on the way. */
    public boolean bared() {
        return this.away <= BARE || this.want != this.ground || this.way();
    }

    /** Whether a hollow at {@code y} is to be filled, so that nothing of the ruin's falls into it. */
    public boolean firm(int y) {
        return this.away == 0.0 && y >= LEVEL - 5 && y <= this.want;
    }

    /** What the top of its ground has become ("": the land's own): a path trodden before its front, here and there a stone that fell. */
    public String floor() {
        if (this.away < 0.5 || this.away > Carving.YARD || !this.of.block(this.x, this.want, this.z).isEmpty()) {
            return KEEP;
        }
        long seed = this.of.seed() + 90;
        double k = Grain.at(seed + 2, this.x, 0, this.z);
        double path = this.path(seed);
        if (path > 0.0 && Grain.at(seed + 1, this.x, 0, this.z) < path) {
            return k < 0.62 ? "minecraft:dirt_path" : k < 0.88 ? "minecraft:coarse_dirt" : "minecraft:gravel";
        }
        double fell = Grain.soft(seed + 3, this.x / 2.7, 0, this.z / 2.7) - 0.52 - 0.09 * this.away;
        return this.away > 5.0 || fell < 0.0 ? KEEP : k < 0.4 ? "minecraft:mossy_cobblestone" : k < 0.6 ? "minecraft:cobblestone" : k < 0.85 ? "minecraft:coarse_dirt" : "minecraft:gravel";
    }

    /** How surely it is of the path that leads to its front, winding and wearing out. */
    private double path(long seed) {
        if (!this.of.way() || this.z < 1) {
            return 0.0;
        }
        double along = this.away / PATH;
        double off = Math.abs(this.x - 3.2 * along * Grain.soft(seed + 4, 0.5, 0, this.z / 9.0) * 2.0);
        return along >= 1.0 || off > PATH_WIDE ? 0.0 : Math.min(1.0, 1.55 - 1.45 * along) * (off > PATH_WIDE - 0.9 ? 0.6 : 1.0);
    }

    /** Whether it is on the way to its front, on which nothing is planted. */
    public boolean way() {
        return this.of.way() && this.z > 0 && this.away > 0.0 && this.away <= PATH && Math.abs(this.x) <= 4;
    }

    /** What grows on it beside a wall, thicker there than the land's own ("": nothing). */
    public String plant() {
        if (this.away < 0.5 || this.away > 7.0 || !this.of.block(this.x, this.want + 1, this.z).isEmpty() || this.path(this.of.seed() + 90) > 0.0) {
            return KEEP;
        }
        long seed = this.of.seed() + 95;
        double thick = 0.5 * Math.max(0.0, Grain.soft(seed + 1, this.x / 3.5, 1, this.z / 3.5)) * (1.25 - 0.17 * this.away) + (this.away < 2.0 ? 0.16 : 0.0);
        if (Grain.at(seed, this.x, 1, this.z) > thick) {
            return KEEP;
        }
        double w = Grain.at(seed + 2, this.x, 1, this.z);
        return w < 0.46 ? "minecraft:grass" : w < 0.84 ? "minecraft:fern" : this.away > 2.5 ? "minecraft:grass" : "minecraft:azalea_leaves[persistent=true]";
    }
}
