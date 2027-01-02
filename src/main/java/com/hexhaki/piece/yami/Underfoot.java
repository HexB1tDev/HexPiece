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
package com.hexhaki.piece.yami;

import java.util.Arrays;

/**
 * The ground a sea of the darkness lies on, as it is now: read again and again while the sea lies there, since what stands on it goes under
 * piece by piece. Where a block has gone, the dark that lay on it falls to what is beneath; what has stood in its way and is gone leaves the
 * dark going on over its place. Three kinds of columns: ground to lie on, a wall ({@link #WALL}: it only creeps up its face) and nothing at all
 * (not a number: it hangs over the brink). Pure: no game class.
 */
public final class Underfoot implements DarkArt.Lie {
    /** What the world has in it: how high what is in a block stands, 0 for nothing. */
    public interface World {
        double stands(int x, int y, int z);
    }

    /** What {@link #at} says of a column that goes on up over the sea. */
    public static final double WALL = Double.POSITIVE_INFINITY;
    /** How far over and under the middle there may be ground for it. */
    public static final int UP = 3;
    public static final int DOWN = 5;
    /** In how many ticks all of it is read anew. */
    public static final int ROUND = 4;
    /** How fast it falls where its ground has gone (blocks a tick, and more every tick). */
    private static final float FALLS = 0.09F;

    private double x;
    private double y;
    private double z;
    private final int west;
    private final int north;
    private final int floor;
    private final int across;
    /** Every column's height in the world, or {@link #WALL}, or not a number; where the sea lies on it now, and lay a tick ago; how fast it falls. */
    private final float[] high;
    private final float[] lies;
    private final float[] lay;
    private final float[] fast;
    private int turn;
    private float partial = 1.0F;

    /** Read all at once round ({@code x}, {@code y}, {@code z}), {@code reach} far. */
    public Underfoot(World world, double x, double y, double z, double reach) {
        int r = (int) Math.ceil(reach) + 1;
        this.about(x, y, z);
        this.west = (int) Math.floor(x) - r;
        this.north = (int) Math.floor(z) - r;
        this.floor = (int) Math.floor(y - 0.01);
        this.across = 2 * r + 1;
        this.high = new float[this.across * this.across];
        Arrays.fill(this.high, Float.NaN);
        for (int i = 0; i < this.high.length; i++) {
            if (this.in(i)) {
                this.high[i] = top(world, this.west + i / this.across, this.floor, this.north + i % this.across);
            }
        }
        float middle = this.high[r * this.across + r];
        if (!(Math.abs(middle - y) < 1.5)) {
            Arrays.fill(this.high, (float) y); // over nothing at all, or on what is no block (a deck): flat where it was put
            this.turn = -1;
        }
        this.lies = this.high.clone();
        this.lay = this.high.clone();
        this.fast = new float[this.high.length];
    }

    private boolean in(int i) {
        int r = this.across / 2;
        int ox = i / this.across - r;
        int oz = i % this.across - r;
        return ox * ox + oz * oz <= (r + 1) * (r + 1);
    }

    /** A tick later: a share of it read anew, and what has lost its ground falls. */
    public void tick(World world) {
        if (this.turn < 0) {
            return;
        }
        this.turn = (this.turn + 1) % ROUND;
        for (int i = 0; i < this.high.length; i++) {
            if ((i / this.across + i % this.across) % ROUND == this.turn && this.in(i)) {
                this.high[i] = top(world, this.west + i / this.across, this.floor, this.north + i % this.across);
            }
            float to = this.high[i];
            float is = this.lay[i] = this.lies[i];
            if (is > to && is < WALL) { // (never of a wall, nor of nothing)
                this.fast[i] += FALLS;
                this.lies[i] = Math.max(to, is - this.fast[i]);
            } else {
                this.fast[i] = 0.0F;
                this.lies[i] = to;
                this.lay[i] = to; // (up out of the ground, or where a wall was: at once)
            }
        }
    }

    /** The same ground from another middle. */
    public Underfoot about(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    /** As it lies {@code partial} into the tick to come. */
    public Underfoot shown(float partial) {
        this.partial = partial;
        return this;
    }

    /** Whether ({@code x}, {@code z}) is in the block this was read round. */
    public boolean round(double x, double z) {
        int r = this.across / 2;
        return (int) Math.floor(x) == this.west + r && (int) Math.floor(z) == this.north + r;
    }

    /** The top of a column's ground at the height of block {@code y}: up where something stands on it, down where there is nothing at it. */
    static float top(World world, int x, int y, int z) {
        double here = world.stands(x, y, z);
        if (here <= 0.0) {
            for (int down = 1; down <= DOWN; down++) {
                here = world.stands(x, y - down, z);
                if (here > 0.0) {
                    return (float) (y - down + here);
                }
            }
            return Float.NaN;
        }
        for (int up = 1; up <= UP + 1; up++) {
            double over = world.stands(x, y + up, z);
            if (over <= 0.0) {
                return (float) (y + up - 1 + here);
            }
            here = over;
        }
        return Float.POSITIVE_INFINITY;
    }

    @Override
    public double at(double ox, double oz) {
        int i = (int) Math.floor(this.x + ox) - this.west;
        int k = (int) Math.floor(this.z + oz) - this.north;
        if (i < 0 || k < 0 || i >= this.across || k >= this.across) {
            return Double.NaN;
        }
        int at = i * this.across + k;
        double now = this.lies[at];
        double was = this.lay[at];
        return (now == was ? now : was + (now - was) * this.partial) - this.y;
    }

    @Override
    public double east() {
        return this.x - Math.floor(this.x);
    }

    @Override
    public double south() {
        return this.z - Math.floor(this.z);
    }
}
