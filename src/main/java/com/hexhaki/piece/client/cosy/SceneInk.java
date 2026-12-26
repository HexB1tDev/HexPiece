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
package com.hexhaki.piece.client.cosy;

import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.cosy.CosyLimb;
import com.hexhaki.piece.cosy.CosyView;
import com.hexhaki.piece.dragon.FireMesh;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * A scene for two drawn in the world, from the scene's own frame (right, ahead, up: {@link #axes}): its bodies' faces with their skins, its
 * hearts. In bed they are lit by the bed's two lamps (cosy/CosyView); out in the world ({@link #world}) as any other body there.
 */
final class SceneInk implements CosyLimb.Sink, FireMesh.Sink {
    VertexConsumer buffer;
    Matrix4f matrix;
    Matrix3f normal;
    /** The frame's three ways in the world: right 0..2, ahead 3..5, up 6..8. */
    double[] axes;
    /** The frame's origin as the camera sees it; the eye in the frame. */
    double x;
    double y;
    double z;
    final double[] eye = new double[3];
    int light;
    /** The game's own flush over a body that was hit. */
    int overlay = OverlayTexture.f_118083_;
    int tint = 0xFFFFFF;
    double alpha = 1.0;
    boolean hem;
    boolean lit = true;
    boolean world;

    SceneInk on(MultiBufferSource.BufferSource buffers, RenderType type, int tint) {
        this.buffer = buffers.m_6299_(type);
        this.tint = tint;
        this.hem = false;
        this.lit = true;
        this.alpha = 1.0;
        return this;
    }

    @Override
    public void quad(double[] at, double[] uv, double nx, double ny, double nz) {
        double shade = 1.0;
        if (this.lit && !this.world) {
            // on whichever side of the face is seen
            double side = nx * (at[0] - this.eye[0]) + ny * (at[1] - this.eye[1]) + nz * (at[2] - this.eye[2]) > 0.0 ? -1.0 : 1.0;
            double sum = 0.0;
            for (double[] lamp : CosyView.LAMPS) {
                sum += Math.max(0.0, side * (nx * lamp[0] + ny * lamp[1] + nz * lamp[2]));
            }
            shade = Math.min(1.0, 0.5 + 0.5 * sum);
        }
        boolean white = this.hem;
        for (int i = 0; i < 4 && white; i++) {
            white = uv[i * 2 + 1] < 0.121;
        }
        int c = white ? 0xFFFFFF : this.tint;
        float red = (float) (shade * (c >> 16 & 255) / 255.0);
        float green = (float) (shade * (this.world ? 1.0 : 0.985) * (c >> 8 & 255) / 255.0);
        float blue = (float) (shade * (this.world ? 1.0 : 0.95) * (c & 255) / 255.0);
        double[] a = this.axes;
        float mx = 0.0F;
        float my = 1.0F;
        float mz = 0.0F;
        if (this.world && this.lit) {
            mx = (float) (nx * a[0] + ny * a[3] + nz * a[6]);
            my = (float) (nx * a[1] + ny * a[4] + nz * a[7]);
            mz = (float) (nx * a[2] + ny * a[5] + nz * a[8]);
        }
        for (int i = 0; i < 4; i++) {
            double r = at[i * 3];
            double u = at[i * 3 + 1];
            double h = at[i * 3 + 2];
            this.buffer.m_252986_(this.matrix, (float) (this.x + r * a[0] + u * a[3] + h * a[6]), (float) (this.y + r * a[1] + u * a[4] + h * a[7]),
                (float) (this.z + r * a[2] + u * a[5] + h * a[8])).m_85950_(red, green, blue, (float) this.alpha).m_7421_((float) uv[i * 2], (float) uv[i * 2 + 1])
                .m_86008_(this.overlay).m_85969_(this.light).m_252939_(this.normal, mx, my, mz).m_5752_();
        }
    }

    private final double[] seen = new double[12];

    /** The hearts' and sparkles' (cosy/CosyArt), in the scene's frame. */
    @Override
    public void quad(double[] xyz, int[] argb) {
        double[] a = this.axes;
        for (int i = 0; i < 4; i++) {
            double r = xyz[i * 3];
            double u = xyz[i * 3 + 1];
            double h = xyz[i * 3 + 2];
            this.seen[i * 3] = this.x + r * a[0] + u * a[3] + h * a[6];
            this.seen[i * 3 + 1] = this.y + r * a[1] + u * a[4] + h * a[7];
            this.seen[i * 3 + 2] = this.z + r * a[2] + u * a[5] + h * a[8];
        }
        if (Glow.take(this.matrix, this.seen, argb)) {
            return; // kept for the one sorted effect pass
        }
        for (int k = 0; k < 4; k++) {
            int c = argb[k];
            this.buffer.m_252986_(this.matrix, (float) this.seen[k * 3], (float) this.seen[k * 3 + 1], (float) this.seen[k * 3 + 2])
                .m_85950_((c >>> 16 & 255) / 255.0F, (c >>> 8 & 255) / 255.0F, (c & 255) / 255.0F, (c >>> 24 & 255) / 255.0F).m_5752_();
        }
    }
}
