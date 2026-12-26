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
package com.hexhaki.piece.cosy;

/**
 * A bed for two (pure): the middle between its pillows on top of its mattress (in the world, or in a ship's own frame), the way its head
 * points (degrees from north, or from the ship's bow, clockwise), how far it reaches to either side of the middle (blocks), and the colour
 * of its quilt. The scene's own frame ({@link CosyScene}) lies in it: r to the right of whoever lies on their back there, u up, h toward the
 * head; so the player has the left half, and the spouse is always on their right.
 */
public record CosyBed(double x, double y, double z, double facing, double half, int quilt) {
    /** From the middle of a block's head end to the middle between the pillows (blocks, toward the head); a block bed's mattress (blocks up). */
    static final double PILLOWS = 0.03;
    static final double MATTRESS = 0.5625;
    /** From the middle of a ship's bed to the middle between the pillows. */
    static final double BERTH = 0.51;
    /** Half a ship's single bed. */
    static final double SINGLE = 0.76;
    /** Two middles nearer to each other than this are the halves of one bed. */
    public static final double TWO = 1.2;
    /** From the middle between the pillows to where one sits up against them, the legs down the bed (blocks, toward the head). */
    public static final double SEAT = -0.03;
    /** The wine red a quilt has where the bed has no colour of its own. */
    public static final int WINE = 0xB0384A;

    /** The colours of the beds of Minecraft by name, a little softer than their wool. */
    private static final String[] DYES = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue",
        "brown", "green", "red", "black"};
    private static final int[] QUILTS = {0xE9E4DA, 0xD98338, 0xB95BB0, 0x6FA9D2, 0xE0BC48, 0x86B84A, 0xE79AAE, 0x5C6066, 0xA5A49E, 0x3C8F94, 0x7D4AA6, 0x44539F,
        0x80583A, 0x5F7A3A, WINE, 0x34323A};

    /** The quilt of the bed called {@code id} ("pink_bed"). */
    public static int quilt(String id) {
        int best = -1;
        for (int i = 0; i < DYES.length; i++) {
            if (id.startsWith(DYES[i] + "_") && (best < 0 || DYES[i].length() > DYES[best].length())) {
                best = i;
            }
        }
        return best < 0 ? WINE : QUILTS[best];
    }

    /** The way a bed's head points for a step of ({@code dx}, {@code dz}) from its foot to its head. */
    public static double facing(int dx, int dz) {
        return dz < 0 ? 0.0 : dx > 0 ? 90.0 : dz > 0 ? 180.0 : 270.0;
    }

    /** The step to the right of whoever lies with their head {@code (dx, dz)} from their feet. */
    public static int[] right(int dx, int dz) {
        return new int[] {dz, -dx};
    }

    /** Two blocks' beds side by side, the player's head end at the block ({@code x}, {@code y}, {@code z}). */
    public static CosyBed blocks(int x, int y, int z, int dx, int dz, int quilt) {
        int[] r = right(dx, dz);
        return new CosyBed(x + 0.5 + 0.5 * r[0] + PILLOWS * dx, y + MATTRESS, z + 0.5 + 0.5 * r[1] + PILLOWS * dz, facing(dx, dz), 1.0, quilt);
    }

    /** A quilt spread on the ground, its top at {@code y}: over the block ({@code x}, {@code z}) and the one to its right, and those at their feet. */
    public static CosyBed ground(int x, double y, int z, int dx, int dz, int quilt) {
        CosyBed bed = blocks(x, 0, z, dx, dz, quilt);
        return new CosyBed(bed.x, y, bed.z, bed.facing, bed.half, quilt);
    }

    /** A ship's: two of her beds side by side, the player's middle at {@code a}, the spouse's at {@code b} (the same: one bed for both). */
    public static CosyBed berth(double[] a, double[] b, double facing, int quilt) {
        double f = Math.toRadians(facing);
        double apart = Math.hypot(a[0] - b[0], a[2] - b[2]);
        // (a bed for two: its halves' middles are as far apart as it is wide to either side of its own)
        double half = apart > 0.1 && apart < TWO ? apart : Math.min(1.25, apart / 2.0 + SINGLE);
        return new CosyBed((a[0] + b[0]) / 2.0 + Math.sin(f) * BERTH, Math.max(a[1], b[1]), (a[2] + b[2]) / 2.0 - Math.cos(f) * BERTH, facing, half, quilt);
    }

    /** Whether {@code b} lies to the right of whoever lies in {@code a}. */
    public static boolean onRight(double[] a, double[] b, double facing) {
        double f = Math.toRadians(facing);
        return -(b[0] - a[0]) * Math.cos(f) - (b[2] - a[2]) * Math.sin(f) > 0.0;
    }

    /** The scene's axes where the bed stands: r, u, h, three numbers each. */
    public double[] axes() {
        double f = Math.toRadians(this.facing);
        double hx = Math.sin(f);
        double hz = -Math.cos(f);
        return new double[] {hz, 0.0, -hx, 0.0, 1.0, 0.0, hx, 0.0, hz};
    }

    /** The scene's place ({@code r}, {@code u}, {@code h}) where the bed stands, into {@code out}. */
    public void place(double r, double u, double h, double[] out) {
        double f = Math.toRadians(this.facing);
        double hx = Math.sin(f);
        double hz = -Math.cos(f);
        out[0] = this.x + r * hz + h * hx;
        out[1] = this.y + u;
        out[2] = this.z - r * hx + h * hz;
    }

    /** Where the two pillows are (their middle's r) and half their width. */
    public double pillow() {
        return Math.min(0.50, this.half * 0.5);
    }

    public double pillowHalf() {
        return Math.min(0.44, this.half * 0.5 - 0.03);
    }
}
