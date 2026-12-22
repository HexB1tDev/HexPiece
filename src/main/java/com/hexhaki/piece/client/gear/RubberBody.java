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

    /** A face's four corners gathered, then given on in pieces. */
    static final class Skin implements VertexConsumer {
        private static final int X = 0;
        private static final int R = 3;
        private static final int U = 7;
        private static final int N = 9;
        private final VertexConsumer into;
        private final float[][] corner = new float[4][12];
        private final int[] overlay = new int[4];
        private final int[] light = new int[4];
        private int count;
        private final double[] point = new double[3];
        private final Vector3f moved = new Vector3f();

        Skin(VertexConsumer into) {
            this.into = into;
        }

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

        private static double length(float[] a, float[] b) {
            double x = a[X] - b[X];
            double y = a[X + 1] - b[X + 1];
            double z = a[X + 2] - b[X + 2];
            return Math.sqrt(x * x + y * y + z * z);
        }

        private void face() {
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

        private float mix(int k, double s, double t) {
            float[][] c = this.corner;
            return (float) ((c[0][k] * (1.0 - s) + c[1][k] * s) * (1.0 - t) + (c[3][k] * (1.0 - s) + c[2][k] * s) * t);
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
            int near = (s < 0.5 ? 0 : 1) + (t < 0.5 ? 0 : 2);
            int k = near == 0 ? 0 : near == 1 ? 1 : near == 3 ? 2 : 3;
            this.into.m_5954_(this.moved.x, this.moved.y, this.moved.z, this.mix(R, s, t) * red, this.mix(R + 1, s, t) * green,
                this.mix(R + 2, s, t) * blue, this.mix(R + 3, s, t), this.mix(U, s, t), this.mix(U + 1, s, t), this.overlay[k], this.light[k],
                this.mix(N, s, t), this.mix(N + 1, s, t), this.mix(N + 2, s, t));
        }
    }

    static int pieces(double length) {
        return Math.max(1, Math.min(MOST, (int) Math.ceil(length / PIECE)));
    }
}
