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
package com.hexhaki.piece.client.armor;

import com.hexhaki.piece.PlateChest;
import com.hexhaki.piece.client.render.FaceGatherer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * What a woman's armour is drawn into: the front of her chestplate on its way to the screen, brought into her shape (piece/PlateChest). The
 * armour layer draws a chestplate first and in passes one over another (its metal, a leather's stitching, a smith's trim, an enchantment's
 * gleam). The first is read by its paint, and where its front's faces were is remembered: the other passes, whatever they are painted from,
 * draw the same faces in the same places, are known by that, and take the same shape to the last bit.
 */
public final class PlateBuffers implements MultiBufferSource {
    /** The faces of a front at most: a bent torso's box is cut into one for every texel. */
    private static final int MOST = 96;
    private final MultiBufferSource into;
    private final double size;
    private final double pixel;
    private final List<float[]> places = new ArrayList<>();
    private final List<double[][]> paints = new ArrayList<>();
    private boolean read;

    /** {@code size}: how full she is; {@code pixel}: how long a model pixel is in the frame the armour is drawn in. */
    public PlateBuffers(MultiBufferSource into, double size, double pixel) {
        this.into = into;
        this.size = size;
        this.pixel = pixel;
    }

    /** Whether {@code worn} is a chestplate of the game's own cut, which takes her shape (armour with a model of its own is drawn as it was made). */
    public static boolean shaped(ItemStack worn) {
        Item item = worn.m_41720_();
        return item instanceof ArmorItem && (item.getClass() == ArmorItem.class || item.getClass().getName().equals("net.minecraft.world.item.DyeableArmorItem"));
    }

    @Override
    public VertexConsumer m_6299_(RenderType type) {
        boolean first = !this.read;
        this.read = true;
        return new Plate(this.into.m_6299_(type), first);
    }

    /** One pass. */
    private final class Plate extends FaceGatherer {
        private final boolean first;
        private int next;

        Plate(VertexConsumer into, boolean first) {
            super(into);
            this.first = first;
        }

        @Override
        protected void face() {
            double[][] at = this.first ? this.reads() : this.known();
            if (at == null || !PlateChest.rises(at)) {
                for (int i = 0; i < 4; i++) {
                    float[] c = this.corner[i];
                    this.into.m_5954_(c[X], c[X + 1], c[X + 2], c[R], c[R + 1], c[R + 2], c[R + 3], c[U], c[U + 1], this.overlay[i], this.light[i], c[N], c[N + 1], c[N + 2]);
                }
                return;
            }
            double[] facing = this.facing(at);
            double[] across = PlateChest.cuts(at, true);
            double[] along = PlateChest.cuts(at, false);
            double[][][] grid = new double[across.length][along.length][];
            for (int i = 0; i < across.length; i++) {
                for (int j = 0; j < along.length; j++) {
                    double s = across[i];
                    double t = along[j];
                    double x = (at[0][0] * (1 - s) + at[1][0] * s) * (1 - t) + (at[3][0] * (1 - s) + at[2][0] * s) * t;
                    double y = (at[0][1] * (1 - s) + at[1][1] * s) * (1 - t) + (at[3][1] * (1 - s) + at[2][1] * s) * t;
                    double out = PlateChest.pixels(x, y, PlateBuffers.this.size) * PlateBuffers.this.pixel;
                    grid[i][j] = new double[] {this.mix(X, s, t) + facing[0] * out, this.mix(X + 1, s, t) + facing[1] * out, this.mix(X + 2, s, t) + facing[2] * out};
                }
            }
            for (int i = 0; i + 1 < across.length; i++) {
                for (int j = 0; j + 1 < along.length; j++) {
                    this.cell(grid[i][j], grid[i + 1][j], grid[i + 1][j + 1], grid[i][j + 1], across[i], across[i + 1], along[j], along[j + 1], facing);
                }
            }
        }

        /** The way out of the plate at the face {@code at}: its paint runs across her and down her, seen from before her. */
        private double[] facing(double[][] at) {
            double[] second = this.edge(1);
            double[] last = this.edge(3);
            boolean across = Math.abs(at[1][0] - at[0][0]) >= Math.abs(at[3][0] - at[0][0]);
            double[] over = across ? second : last;
            double[] down = across ? last : second;
            double way = Math.signum(at[across ? 1 : 3][0] - at[0][0]) * Math.signum(at[across ? 3 : 1][1] - at[0][1]);
            double x = (down[1] * over[2] - down[2] * over[1]) * way;
            double y = (down[2] * over[0] - down[0] * over[2]) * way;
            double z = (down[0] * over[1] - down[1] * over[0]) * way;
            double l = Math.max(1.0E-12, Math.sqrt(x * x + y * y + z * z));
            return new double[] {x / l, y / l, z / l};
        }

        private double[] edge(int to) {
            float[] a = this.corner[0];
            float[] b = this.corner[to];
            return new double[] {b[X] - a[X], b[X + 1] - a[X + 1], b[X + 2] - a[X + 2]};
        }

        private void cell(double[] a, double[] b, double[] c, double[] d, double s0, double s1, double t0, double t1, double[] facing) {
            // the way it faces, on the side its face faced
            double[] u = {c[0] - a[0], c[1] - a[1], c[2] - a[2]};
            double[] v = {d[0] - b[0], d[1] - b[1], d[2] - b[2]};
            double nx = u[1] * v[2] - u[2] * v[1];
            double ny = u[2] * v[0] - u[0] * v[2];
            double nz = u[0] * v[1] - u[1] * v[0];
            double l = Math.sqrt(nx * nx + ny * ny + nz * nz) * (nx * facing[0] + ny * facing[1] + nz * facing[2] < 0.0 ? -1.0 : 1.0);
            if (Math.abs(l) < 1.0E-12) {
                return;
            }
            this.corner(a, s0, t0, nx / l, ny / l, nz / l);
            this.corner(b, s1, t0, nx / l, ny / l, nz / l);
            this.corner(c, s1, t1, nx / l, ny / l, nz / l);
            this.corner(d, s0, t1, nx / l, ny / l, nz / l);
        }

        private void corner(double[] p, double s, double t, double nx, double ny, double nz) {
            this.into.m_5954_((float) p[0], (float) p[1], (float) p[2], this.mix(R, s, t), this.mix(R + 1, s, t), this.mix(R + 2, s, t), this.mix(R + 3, s, t),
                this.mix(U, s, t), this.mix(U + 1, s, t), this.overlay[0], this.light[0], (float) nx, (float) ny, (float) nz);
        }

        /** Where on the front the face is, by its paint; remembered. */
        private double[][] reads() {
            double[][] uv = new double[4][2];
            for (int i = 0; i < 4; i++) {
                uv[i][0] = this.corner[i][U];
                uv[i][1] = this.corner[i][U + 1];
            }
            double[][] at = PlateChest.front(uv);
            if (at != null && PlateBuffers.this.places.size() < MOST) {
                PlateBuffers.this.places.add(this.place());
                PlateBuffers.this.paints.add(at);
            }
            return at;
        }

        /** ... by its place, one of those remembered: they come in the same order in every pass. */
        private double[][] known() {
            if (this.next >= PlateBuffers.this.places.size() || !java.util.Arrays.equals(this.place(), PlateBuffers.this.places.get(this.next))) {
                return null;
            }
            return PlateBuffers.this.paints.get(this.next++);
        }

        private float[] place() {
            float[] p = new float[12];
            for (int i = 0; i < 4; i++) {
                System.arraycopy(this.corner[i], X, p, i * 3, 3);
            }
            return p;
        }
    }
}
