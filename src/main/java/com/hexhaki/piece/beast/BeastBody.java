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
package com.hexhaki.piece.beast;

/**
 * 5.4.6 (the owner, 4.9.2: "the sea beasts hitbox have to be the size of the entire body, also they are not flashing red when hit"): a sea
 * beast's body as boxes, one on each bone of its body (chest, neck, head, its spine or rump, tail and fluke; not its jaw nor its fins),
 * as wide and tall as that bone's own cubes, laid where the bone is as it is drawn (BeastRig.solve over BeastPose), so a blow anywhere on
 * it lands (npc/SeaBeastPart) and its body bends with its swimming. And the turn from its model frame (blocks, head toward -Z) to the
 * world about its feet, as client/npc/SeaBeastRenderer draws it: turned to its heading (180 - yaw about up), tilted by its pitch. Pure.
 */
public final class BeastBody {
    /** The bones that are boxes, each box's width and height (blocks), and the middle of the bone's cubes at rest (model frame). */
    public final int[] bones;
    public final float[] width;
    public final float[] height;
    public final double[][] rest;
    /** The rig's mouth at rest (model frame), and the bone it moves with (the jaw). */
    public final double[] mouth;
    public final int jaw;
    /** A box is never wider than this share of its bone's length along the body (a long bone's box would reach past its own cubes). */
    static final double LONG = 0.9;

    public BeastBody(BeastRig rig) {
        int n = 0;
        int[] pick = new int[rig.size()];
        for (int i = 0; i < rig.size(); i++) {
            String name = rig.names[i];
            if (rig.lo[i] == null || "jaw".equals(name) || name.startsWith("pectoral") || name.startsWith("rear_")) {
                continue;
            }
            pick[n++] = i;
        }
        this.bones = java.util.Arrays.copyOf(pick, n);
        this.width = new float[n];
        this.height = new float[n];
        this.rest = new double[n][];
        for (int k = 0; k < n; k++) {
            int i = this.bones[k];
            double wx = rig.hi[i][0] - rig.lo[i][0];
            double wz = rig.hi[i][2] - rig.lo[i][2];
            this.width[k] = (float) Math.max(0.5, Math.max(wx, wz * LONG));
            this.height[k] = (float) Math.max(0.5, rig.hi[i][1] - rig.lo[i][1]);
            this.rest[k] = rig.centre(i);
        }
        this.mouth = rig.mouth();
        this.jaw = rig.index("jaw");
    }

    /** Each box's middle in the model frame for the bones' matrices {@code mats} (BeastRig.solve), into out[k][0..2]. */
    public void place(double[][] mats, double[][] out) {
        for (int k = 0; k < this.bones.length; k++) {
            double[] c = this.rest[k];
            BeastRig.apply(mats[this.bones[k]], c[0], c[1], c[2], out[k]);
        }
    }

    /** The mouth in the model frame for {@code mats}, into out. */
    public void mouth(double[][] mats, double[] out) {
        if (this.jaw < 0) {
            System.arraycopy(this.mouth, 0, out, 0, 3);
            return;
        }
        BeastRig.apply(mats[this.jaw], this.mouth[0], this.mouth[1], this.mouth[2], out);
    }

    /**
     * A point of its model frame (blocks: x, y, z) as an offset in the world from its feet, for a beast facing {@code yaw} and tilted by
     * {@code pitch} (degrees, Minecraft's: pitch below zero is nose up): Ry(180 - yaw) Rx(-pitch), as its renderer turns it.
     */
    public static void world(double x, double y, double z, double yaw, double pitch, double[] out) {
        double p = Math.toRadians(-pitch);
        double cp = Math.cos(p);
        double sp = Math.sin(p);
        double y1 = y * cp - z * sp;
        double z1 = y * sp + z * cp;
        double a = Math.toRadians(180.0 - yaw);
        double ca = Math.cos(a);
        double sa = Math.sin(a);
        out[0] = x * ca + z1 * sa;
        out[1] = y1;
        out[2] = -x * sa + z1 * ca;
    }
}
