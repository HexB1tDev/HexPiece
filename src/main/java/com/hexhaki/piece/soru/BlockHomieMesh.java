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
package com.hexhaki.piece.soru;

/**
 * 5.3.7: a Block Homie's limbs and face (pure; the owner's spec: "Generate simple arms and legs matching the block's material. Give the
 * block a simple expressive face ... Use a reusable Block Homie model with dynamically assigned block textures"). One model for every
 * block: its body is the block's own model (drawn by the game, client/soru/BlockHomieRenderer, transformed by {@link #body}), its arms and
 * legs are boxes cut from its block's own texture ({@code uv} in the texture's pixels, 0 to 16: dirt arms on dirt, stone on stone, sand on
 * sand), its face a frame of textures/piece/soru/block_homie_face.png laid on its front ({@code uv} 0 to 1 in that sheet: 4 frames across,
 * 4 down; frames 0 to 7 in dark ink, 8 to 15 the same in pale ink for dark blocks).
 * <p>
 * Out in blocks, in the homie's own frame (x to its left, y up, z forward, from the middle of its feet): the renderer turns that to its
 * facing. The tests and the preview (tools/preview/BlockHomieDump.java) use the same quads.
 */
public final class BlockHomieMesh {
    private BlockHomieMesh() {
    }

    /** What a quad is: a limb (its block's texture), the face (the face sheet), or a side of the body (only the preview draws those). */
    public static final int LIMB = 0;
    public static final int FACE = 1;
    /** BODY + the side (0 down, 1 up, 2 back, 3 front, 4 right, 5 left). */
    public static final int BODY = 2;

    /** Takes each quad: four corners (x, y, z each), their uv (u, v each), the outward normal, and what it is. */
    public interface Sink {
        void quad(double[] xyz, double[] uv, double nx, double ny, double nz, int part);
    }

    /** How much darker its limbs are drawn than its body (its block's own texture on both: the limbs must read against the body). */
    public static final float LIMB_SHADE = 0.82F;

    /** How far out of its front the face is laid (blocks, in the block's own unit), so it never flickers into it. */
    static final double FACE_OUT = 0.0025;

    /**
     * The body's transform, as the renderer applies it to its block (a unit cube, 0 to 1): to the body's bottom, turned (yaw about y, then
     * lean about x, then roll about z), sized, centred. Into {@code m} (4 x 4, row major).
     */
    public static double[] body(BlockHomieRules.Pose p, double[] m) {
        double[] out = m == null ? new double[16] : m;
        identity(out);
        translate(out, 0.0, p.bodyY / 16.0, 0.0);
        rotateY(out, p.yaw);
        rotateX(out, p.pitch);
        rotateZ(out, p.roll);
        scale(out, p.size * p.sx, p.size * p.sy, p.size * p.sx);
        translate(out, -0.5, 0.0, -0.5);
        return out;
    }

    /** Every quad of the homie in pose {@code p}: its limbs, its face, and with {@code withBody} the six sides of its body. */
    public static void build(BlockHomieRules.Pose p, boolean withBody, Sink sink) {
        double[] m = body(p, null);
        // the face: its frame of the sheet, on the front (none while the soul is still on its way in)
        if (p.face >= 0) {
            face(m, p.face, sink);
        }
        if (withBody) {
            box(m, 0, 0, 0, 1, 1, 1, 0.0, 0.0, 16.0, true, sink);
        }
        limbs(p, sink);
    }

    /** The face frame {@code frame} (0 to 15) laid on the front of the body {@code m}. */
    static void face(double[] m, int frame, Sink sink) {
        int col = frame % 4;
        int row = frame / 4;
        double u0 = col / 4.0;
        double u1 = (col + 1) / 4.0;
        double v0 = row / 4.0;
        double v1 = (row + 1) / 4.0;
        double z = 1.0 + FACE_OUT;
        double[] face = {0, 0, z, 1, 0, z, 1, 1, z, 0, 1, z};
        apply(m, face);
        double[] faceUv = {u0, v1, u1, v1, u1, v0, u0, v0};
        double[] n = normal(m, 0, 0, 1);
        sink.quad(face, faceUv, n[0], n[1], n[2], FACE);
    }

    static void limbs(BlockHomieRules.Pose p, Sink sink) {
        // the arms, from its shoulders, which ride with its body (turned, leaning, bobbing)
        double half = p.size * p.sx * 0.5;
        double top = p.size * p.sy;
        for (int side = 0; side < 2; side++) {
            boolean left = side == 1;
            double arms = p.arms;
            if (arms <= 1.0E-3) {
                continue;
            }
            double[] a = new double[16];
            identity(a);
            translate(a, 0.0, p.bodyY / 16.0, 0.0);
            rotateY(a, p.yaw);
            rotateX(a, p.pitch);
            rotateZ(a, p.roll);
            double x = half + (BlockHomieRules.ARM_W * 0.5 - BlockHomieRules.ARM_IN) / 16.0 * arms;
            translate(a, left ? x : -x, top - BlockHomieRules.SHOULDER_DROP / 16.0, 0.0);
            rotateX(a, -(left ? p.armL : p.armR));
            rotateZ(a, left ? p.armOutL : -p.armOutR);
            double w = BlockHomieRules.ARM_W / 16.0 * Math.min(1.0, arms);
            double h = BlockHomieRules.ARM_H / 16.0 * Math.min(1.0, arms);
            box(a, -w / 2, -h, -w / 2, w / 2, 0.0, w / 2, left ? 11.0 : 1.0, 3.0, BlockHomieRules.ARM_H, false, sink);
        }
        // the legs, from its hips under the body (they lift with its hops)
        double legs = p.rise;
        if (legs > 1.0E-3) {
            for (int side = 0; side < 2; side++) {
                boolean left = side == 1;
                double[] l = new double[16];
                identity(l);
                double x = BlockHomieRules.LEG_X / 16.0 * Math.min(1.0, 0.6 + 0.4 * legs);
                translate(l, left ? x : -x, p.bodyY / 16.0, 0.0);
                rotateY(l, p.yaw * 0.35);
                rotateX(l, -(left ? p.legL : p.legR));
                double w = BlockHomieRules.LEG_W / 16.0;
                double h = BlockHomieRules.LEG_H / 16.0 * legs;
                box(l, -w / 2, -h, -w / 2, w / 2, 0.0, w / 2, left ? 9.0 : 3.0, 9.0, BlockHomieRules.LEG_H * legs, false, sink);
            }
        }
    }

    /**
     * A box (x0..x1, y0..y1, z0..z1, before {@code m}): six quads. Limbs cut from the texture at ({@code u}, {@code v}), {@code tall} texels
     * down their sides (a texel a pixel); the body ({@code body}) takes each side's whole texture.
     */
    static void box(double[] m, double x0, double y0, double z0, double x1, double y1, double z1, double u, double v, double tall,
                    boolean body, Sink sink) {
        double wx = Math.max(0.0, (x1 - x0) * 16.0);
        double wz = Math.max(0.0, (z1 - z0) * 16.0);
        // corners of each side, seen from outside, counter-clockwise from its bottom left
        double[][] sides = {
            {x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0}, // down
            {x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1}, // up
            {x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0}, // back (-z)
            {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1}, // front (+z)
            {x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0}, // right (-x)
            {x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1}, // left (+x)
        };
        double[][] normals = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
        for (int s = 0; s < 6; s++) {
            double[] q = sides[s].clone();
            apply(m, q);
            double[] n = normal(m, normals[s][0], normals[s][1], normals[s][2]);
            double[] uv;
            if (body) {
                uv = new double[] {0, 16, 16, 16, 16, 0, 0, 0};
            } else {
                // a different cut of the texture on each side, so a limb is never one stamp repeated
                double across = s < 2 ? wx : s < 4 ? wx : wz;
                double high = s < 2 ? wz : tall;
                double cu = clampCut(u + (s * 3) % 7 - 3.0, across);
                double cv = s < 2 ? clampCut(v + 6.0, high) : clampCut(v, high);
                uv = new double[] {cu, cv + high, cu + across, cv + high, cu + across, cv, cu, cv};
            }
            sink.quad(q, uv, n[0], n[1], n[2], body ? BODY + s : LIMB);
        }
    }

    /** A cut's start kept so the cut stays inside the texture. */
    static double clampCut(double at, double size) {
        return Math.max(0.0, Math.min(16.0 - size, at));
    }

    // ------------------------------------------------------------------------------------------------------ 4 x 4 (row major)

    static void identity(double[] m) {
        for (int i = 0; i < 16; i++) {
            m[i] = i % 5 == 0 ? 1.0 : 0.0;
        }
    }

    static void mul(double[] m, double[] r) {
        double[] o = new double[16];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                double s = 0.0;
                for (int k = 0; k < 4; k++) {
                    s += m[i * 4 + k] * r[k * 4 + j];
                }
                o[i * 4 + j] = s;
            }
        }
        System.arraycopy(o, 0, m, 0, 16);
    }

    static void translate(double[] m, double x, double y, double z) {
        mul(m, new double[] {1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z, 0, 0, 0, 1});
    }

    static void scale(double[] m, double x, double y, double z) {
        mul(m, new double[] {x, 0, 0, 0, 0, y, 0, 0, 0, 0, z, 0, 0, 0, 0, 1});
    }

    /** As the game's Axis.YP.rotationDegrees (x toward -z for a positive turn... its own right-handed turn). */
    static void rotateY(double[] m, double degrees) {
        double r = Math.toRadians(degrees);
        double c = Math.cos(r);
        double s = Math.sin(r);
        mul(m, new double[] {c, 0, s, 0, 0, 1, 0, 0, -s, 0, c, 0, 0, 0, 0, 1});
    }

    static void rotateX(double[] m, double degrees) {
        double r = Math.toRadians(degrees);
        double c = Math.cos(r);
        double s = Math.sin(r);
        mul(m, new double[] {1, 0, 0, 0, 0, c, -s, 0, 0, s, c, 0, 0, 0, 0, 1});
    }

    static void rotateZ(double[] m, double degrees) {
        double r = Math.toRadians(degrees);
        double c = Math.cos(r);
        double s = Math.sin(r);
        mul(m, new double[] {c, -s, 0, 0, s, c, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1});
    }

    /** {@code m} applied to each point (x, y, z) of {@code xyz}, in place. */
    public static void apply(double[] m, double[] xyz) {
        for (int i = 0; i + 2 < xyz.length; i += 3) {
            double x = xyz[i];
            double y = xyz[i + 1];
            double z = xyz[i + 2];
            xyz[i] = m[0] * x + m[1] * y + m[2] * z + m[3];
            xyz[i + 1] = m[4] * x + m[5] * y + m[6] * z + m[7];
            xyz[i + 2] = m[8] * x + m[9] * y + m[10] * z + m[11];
        }
    }

    /** A normal through {@code m}'s turn (its inverse transpose, for its squash), made one long. */
    static double[] normal(double[] m, double x, double y, double z) {
        // the inverse transpose of the 3 x 3 is its cofactor matrix over the determinant: the cofactors alone give the direction
        double a = m[0];
        double b = m[1];
        double c = m[2];
        double d = m[4];
        double e = m[5];
        double f = m[6];
        double g = m[8];
        double h = m[9];
        double i = m[10];
        double nx = (e * i - f * h) * x + (f * g - d * i) * y + (d * h - e * g) * z;
        double ny = (c * h - b * i) * x + (a * i - c * g) * y + (b * g - a * h) * z;
        double nz = (b * f - c * e) * x + (c * d - a * f) * y + (a * e - b * d) * z;
        double det = a * (e * i - f * h) - b * (d * i - f * g) + c * (d * h - e * g);
        double l = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (l < 1.0E-12) {
            return new double[] {x, y, z};
        }
        double sign = det < 0.0 ? -1.0 : 1.0;
        return new double[] {nx / l * sign, ny / l * sign, nz / l * sign};
    }
}
