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
package com.hexhaki.piece.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Stands between what draws a body and the buffer it is drawn into: gathers the four corners of each face as they come and hands the whole
 * face to {@link #face}, which gives on what it makes of it ({@link #give}).
 */
public abstract class FaceGatherer implements VertexConsumer {
    /** Where a corner's place, colour, texture coordinates and normal begin. */
    protected static final int X = 0;
    protected static final int R = 3;
    protected static final int U = 7;
    protected static final int N = 9;
    protected final VertexConsumer into;
    protected final float[][] corner = new float[4][12];
    protected final int[] overlay = new int[4];
    protected final int[] light = new int[4];
    private int count;

    protected FaceGatherer(VertexConsumer into) {
        this.into = into;
    }

    /** A face is whole: its corners in the order they came. */
    protected abstract void face();

    @Override
    public void m_5954_(float x, float y, float z, float r, float g, float b, float a, float u, float v, int over, int bright, float nx, float ny,
                        float nz) {
        float[] c = this.corner[this.count];
        c[X] = x;
        c[X + 1] = y;
        c[X + 2] = z;
        c[R] = r;
        c[R + 1] = g;
        c[R + 2] = b;
        c[R + 3] = a;
        c[U] = u;
        c[U + 1] = v;
        c[N] = nx;
        c[N + 1] = ny;
        c[N + 2] = nz;
        this.overlay[this.count] = over;
        this.light[this.count] = bright;
        this.m_5752_();
    }

    @Override
    public VertexConsumer m_5483_(double x, double y, double z) {
        float[] c = this.corner[this.count];
        c[X] = (float) x;
        c[X + 1] = (float) y;
        c[X + 2] = (float) z;
        return this;
    }

    @Override
    public VertexConsumer m_6122_(int r, int g, int b, int a) {
        float[] c = this.corner[this.count];
        c[R] = r / 255.0F;
        c[R + 1] = g / 255.0F;
        c[R + 2] = b / 255.0F;
        c[R + 3] = a / 255.0F;
        return this;
    }

    @Override
    public VertexConsumer m_7421_(float u, float v) {
        this.corner[this.count][U] = u;
        this.corner[this.count][U + 1] = v;
        return this;
    }

    @Override
    public VertexConsumer m_7122_(int u, int v) {
        this.overlay[this.count] = u & 0xFFFF | v << 16;
        return this;
    }

    @Override
    public VertexConsumer m_7120_(int u, int v) {
        this.light[this.count] = u & 0xFFFF | v << 16;
        return this;
    }

    @Override
    public VertexConsumer m_5601_(float x, float y, float z) {
        float[] c = this.corner[this.count];
        c[N] = x;
        c[N + 1] = y;
        c[N + 2] = z;
        return this;
    }

    @Override
    public void m_7404_(int r, int g, int b, int a) {
        this.into.m_7404_(r, g, b, a);
    }

    @Override
    public void m_141991_() {
        this.into.m_141991_();
    }

    @Override
    public void m_5752_() {
        if (++this.count == 4) {
            this.count = 0;
            this.face();
        }
    }

    /** The corners' {@code k}th number {@code s} of the way from the first corner to the second and {@code t} from the first to the last. */
    protected final float mix(int k, double s, double t) {
        float[][] c = this.corner;
        return (float) ((c[0][k] * (1.0 - s) + c[1][k] * s) * (1.0 - t) + (c[3][k] * (1.0 - s) + c[2][k] * s) * t);
    }

    /** One corner given on at ({@code x}, {@code y}, {@code z}), painted, lit and coloured as the face is {@code s} and {@code t} of the way over it. */
    protected final void give(float x, float y, float z, double s, double t, float red, float green, float blue) {
        int near = (s < 0.5 ? 0 : 1) + (t < 0.5 ? 0 : 2);
        int k = near == 0 ? 0 : near == 1 ? 1 : near == 3 ? 2 : 3;
        this.into.m_5954_(x, y, z, this.mix(R, s, t) * red, this.mix(R + 1, s, t) * green, this.mix(R + 2, s, t) * blue, this.mix(R + 3, s, t),
            this.mix(U, s, t), this.mix(U + 1, s, t), this.overlay[k], this.light[k], this.mix(N, s, t), this.mix(N + 1, s, t), this.mix(N + 2, s, t));
    }
}
