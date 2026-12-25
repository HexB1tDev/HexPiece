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
package com.hexhaki.piece.client.gear;

import com.hexhaki.piece.client.render.FaceGatherer;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * A living body drawn as rubber: every face the game draws of it (the body, its second skin, whatever is worn or carried on it) is cut
 * into small pieces and each corner of them moved by a {@link Shape}, so that a limb bends along its length instead of at its joints
 * only. A caller opens it as the body is about to be drawn ({@link #begin}, from RenderPlayerEvent.Pre) and closes it after ({@link
 * #end}); mixin/client/RubberBodyMixin hands the body the buffers {@link #wrap} gives. Only the game's entity faces are bent; text,
 * lines and glows go through as they are.
 */
public final class RubberBody {
    /** Where a point of the body goes, in place: right, up, ahead of its feet (blocks). */
    @FunctionalInterface
    public interface Shape {
        void bend(double[] point);
    }

    /** The longest piece of a face (blocks), and the most pieces along one side of it. */
    static final double PIECE = 0.13;
    static final int MOST = 8;

    private static boolean open;
    private static Shape shape;
    private static Matrix4f out;
    private static Matrix4f back;
    private static double sin;
    private static double cos;
    private static float red = 1.0F;
    private static float green = 1.0F;
    private static float blue = 1.0F;

    private RubberBody() {
    }

    /**
     * The body about to be drawn at {@code pose} (its feet), facing {@code yaw}, bends by {@code bend} (null: not at all), its skin
     * {@code flush} (0 to 1) red with blood.
     */
    static void begin(PoseStack pose, float yaw, Shape bend, double flush) {
        out = new Matrix4f(pose.m_85850_().m_252922_());
        back = new Matrix4f(out).invert();
        double a = Math.toRadians(yaw);
        sin = Math.sin(a);
        cos = Math.cos(a);
        shape = bend;
        double f = Math.max(0.0, Math.min(1.0, flush));
        red = 1.0F;
        green = (float) (1.0 - 0.24 * f);
        blue = (float) (1.0 - 0.22 * f);
        open = bend != null || f > 0.0;
    }

    static void end() {
        open = false;
        shape = null;
        out = null;
        back = null;
    }

    /** The buffers the body is drawn into: {@code buffers} itself, or with its faces bent on their way in. */
    public static MultiBufferSource wrap(MultiBufferSource buffers) {
        if (!open || buffers == null) {
            return buffers;
        }
        return type -> {
            VertexConsumer into = buffers.m_6299_(type);
            return open && bends(type) ? new Skin(into) : into;
        };
    }

    static boolean bends(RenderType type) {
        return type.m_173186_() == VertexFormat.Mode.QUADS && type.m_110508_() == DefaultVertexFormat.f_85812_;
    }

    /** A face given on in pieces. */
    static final class Skin extends FaceGatherer {
        private final double[] point = new double[3];
        private final Vector3f moved = new Vector3f();

        Skin(VertexConsumer into) {
            super(into);
        }

        private static double length(float[] a, float[] b) {
            double x = a[X] - b[X];
            double y = a[X + 1] - b[X + 1];
            double z = a[X + 2] - b[X + 2];
            return Math.sqrt(x * x + y * y + z * z);
        }

        @Override
        protected void face() {
            float[][] c = this.corner;
            int n = 1;
            int m = 1;
            if (shape != null) {
                n = pieces(Math.max(length(c[0], c[1]), length(c[3], c[2])));
                m = pieces(Math.max(length(c[0], c[3]), length(c[1], c[2])));
            }
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < m; j++) {
                    // the same way round as the face itself
                    this.give((double) i / n, (double) j / m);
                    this.give((double) (i + 1) / n, (double) j / m);
                    this.give((double) (i + 1) / n, (double) (j + 1) / m);
                    this.give((double) i / n, (double) (j + 1) / m);
                }
            }
        }

        /** The corner of a piece {@code s} of the way from the first corner to the second and {@code t} from the first to the last. */
        private void give(double s, double t) {
            this.moved.set(this.mix(X, s, t), this.mix(X + 1, s, t), this.mix(X + 2, s, t));
            if (shape != null) {
                back.transformPosition(this.moved);
                double x = this.moved.x;
                double z = this.moved.z;
                this.point[0] = -x * cos - z * sin;
                this.point[1] = this.moved.y;
                this.point[2] = -x * sin + z * cos;
                shape.bend(this.point);
                this.moved.set((float) (-this.point[0] * cos - this.point[2] * sin), (float) this.point[1],
                    (float) (-this.point[0] * sin + this.point[2] * cos));
                out.transformPosition(this.moved);
            }
            this.give(this.moved.x, this.moved.y, this.moved.z, s, t, red, green, blue);
        }
    }

    static int pieces(double length) {
        return Math.max(1, Math.min(MOST, (int) Math.ceil(length / PIECE)));
    }
}
