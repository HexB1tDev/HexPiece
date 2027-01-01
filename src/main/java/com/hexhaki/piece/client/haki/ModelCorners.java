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
package com.hexhaki.piece.client.haki;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Every corner a model writes as it is drawn, turned into the world by {@code back} (the view undone) and kept: where it is from the eye,
 * and its place on the skin. What an image of a body is drawn from (DodgeGhosts, Echoes).
 */
final class ModelCorners implements VertexConsumer {
    /** Floats a corner takes: where it is, its place on the skin. */
    static final int STRIDE = 5;
    private final Matrix4f back;
    private float[] corners = new float[STRIDE * 700];
    private int count;
    private final Vector3f at = new Vector3f();
    private float x;
    private float y;
    private float z;
    private float u;
    private float v;

    ModelCorners(Matrix4f back) {
        this.back = back;
    }

    int count() {
        return this.count;
    }

    float[] corners() {
        return this.corners;
    }

    @Override
    public void m_5954_(float x, float y, float z, float r, float g, float b, float a, float u, float v, int overlay, int light, float nx,
                        float ny, float nz) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.u = u;
        this.v = v;
        this.m_5752_();
    }

    @Override
    public VertexConsumer m_5483_(double x, double y, double z) {
        this.x = (float) x;
        this.y = (float) y;
        this.z = (float) z;
        return this;
    }

    @Override
    public VertexConsumer m_7421_(float u, float v) {
        this.u = u;
        this.v = v;
        return this;
    }

    @Override
    public void m_5752_() {
        if (this.count * STRIDE + STRIDE > this.corners.length) {
            this.corners = Arrays.copyOf(this.corners, this.corners.length * 2);
        }
        this.back.transformPosition(this.at.set(this.x, this.y, this.z));
        int i = this.count++ * STRIDE;
        this.corners[i] = this.at.x;
        this.corners[i + 1] = this.at.y;
        this.corners[i + 2] = this.at.z;
        this.corners[i + 3] = this.u;
        this.corners[i + 4] = this.v;
    }

    @Override
    public VertexConsumer m_6122_(int r, int g, int b, int a) {
        return this;
    }

    @Override
    public VertexConsumer m_7122_(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer m_7120_(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer m_5601_(float x, float y, float z) {
        return this;
    }

    @Override
    public void m_7404_(int r, int g, int b, int a) {
    }

    @Override
    public void m_141991_() {
    }
}
