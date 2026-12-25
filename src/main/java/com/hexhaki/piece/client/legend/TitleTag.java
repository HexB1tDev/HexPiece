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
package com.hexhaki.piece.client.legend;

import com.hexhaki.piece.legend.TitleArt;
import com.hexhaki.piece.legend.Titles;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * A title drawn with the game's own letters (legend/TitleArt says in what colours), over a name in the world and on the log's page. The
 * letters are asked of the game once and kept a few seconds: the corners of each on the font's own sheet, so the resource pack's letters
 * are the title's too, and drawing one again costs its quads alone. Up close each has a dark rim; from {@link #NEAR} on none.
 */
public final class TitleTag {
    /** How near a title is drawn with its rim, and up to where with its marks (blocks). */
    public static final double NEAR = 20.0;
    public static final double MARKED = 40.0;
    private static final int BRIGHT = 0xF000F0;
    /** How long a title's letters are kept (milliseconds): a resource pack put on changes them. */
    private static final long KEPT = 4000L;
    private static final Matrix4f PLAIN = new Matrix4f();
    private static final ResourceLocation MARKS = new ResourceLocation(TitleArt.MARKS);
    private static final Map<String, Word> WORDS = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Word> eldest) {
            return this.size() > 48;
        }
    };

    private TitleTag() {
    }

    /**
     * Draws {@code title}, its middle at {@code cx} and its letters' top at {@code y} of {@code matrix}'s space, {@code away} blocks off (0
     * in a menu), {@code toward} the way of the viewer along z (1 or -1), at {@code t} seconds, {@code alpha} (0 to 1) there.
     */
    public static void draw(Font font, String title, Matrix4f matrix, MultiBufferSource buffers, float cx, float y, double away, float toward, double t, double alpha) {
        long now = System.currentTimeMillis();
        Word word = WORDS.get(title);
        if (word == null || now - word.since > KEPT || now < word.since) {
            word = new Word(now);
            font.m_271703_(title, 0.0F, 0.0F, 0xFFFFFFFF, false, PLAIN, word, Font.DisplayMode.NORMAL, 0, BRIGHT);
            word.wide = font.m_92895_(title) - 1;
            WORDS.put(title, word);
        }
        Titles.Metal metal = Titles.of(title);
        double wide = TitleArt.wide(word.wide);
        float left = cx - word.wide / 2.0F;
        int full = (int) Math.round(255 * alpha);
        if (away < MARKED) {
            VertexConsumer out = buffers.m_6299_(RenderType.m_110497_(MARKS));
            mark(out, matrix, metal, left - TitleArt.GAP, -1, y, cx, wide, t, full);
            mark(out, matrix, metal, left + word.wide + TitleArt.GAP, 1, y, cx, wide, t, full);
        }
        RenderType type = null;
        VertexConsumer out = null;
        int rims = away < NEAR ? 4 : 0;
        for (int pass = 0; pass <= rims; pass++) { // the rim: the letters four times, a pixel off each way, behind them
            boolean rim = pass < rims;
            float ox = rim ? pass == 0 ? -1.0F : pass == 1 ? 1.0F : 0.0F : 0.0F;
            float oy = rim ? pass == 2 ? -1.0F : pass == 3 ? 1.0F : 0.0F : 0.0F;
            float z = rim ? 0.0F : 0.05F * toward;
            for (int g = 0; g < word.glyphs; g++) {
                if (word.types[g] != type) {
                    type = word.types[g];
                    out = buffers.m_6299_(type);
                }
                float[] q = word.at;
                int k = g * 16;
                if (rim) {
                    for (int c = 0; c < 4; c++) {
                        put(out, matrix, left + q[k + c * 4] + ox, y + q[k + c * 4 + 1] + oy, z, q[k + c * 4 + 2], q[k + c * 4 + 3], TitleArt.RIM & 0xFFFFFF, full * (TitleArt.RIM >>> 24) / 255);
                    }
                    continue;
                }
                for (int half = 0; half < 2; half++) { // the light above, the shade below, a crease between
                    for (int c = 0; c < 4; c++) {
                        // the game's corners: the top left, the foot left, the foot right, the top right
                        int top = c == 0 || c == 1 ? 0 : 3;
                        int foot = c == 0 || c == 1 ? 1 : 2;
                        float d = c == 0 || c == 3 ? half * 0.5F : 0.5F + half * 0.5F;
                        float x = q[k + top * 4] + (q[k + foot * 4] - q[k + top * 4]) * d;
                        float h = q[k + top * 4 + 1] + (q[k + foot * 4 + 1] - q[k + top * 4 + 1]) * d;
                        float u = q[k + top * 4 + 2] + (q[k + foot * 4 + 2] - q[k + top * 4 + 2]) * d;
                        float v = q[k + top * 4 + 3] + (q[k + foot * 4 + 3] - q[k + top * 4 + 3]) * d;
                        double down = half == 0 ? Math.min(0.499, h / TitleArt.LETTER) : Math.max(0.5, h / TitleArt.LETTER);
                        put(out, matrix, left + x, y + h, z, u, v, TitleArt.colour(metal, left + x - cx, down, wide, t), full);
                    }
                }
            }
        }
    }

    /** One mark, its inner edge at {@code edge}, on the {@code side} (-1 left, 1 right), and its stones over it. */
    private static void mark(VertexConsumer out, Matrix4f matrix, Titles.Metal metal, float edge, int side, float y, float cx, double wide, double t, int full) {
        float top = y + (float) (TitleArt.MIDDLE - TitleArt.TALL / 2.0);
        float row = metal.ordinal() / 5.0F;
        int stone = TitleArt.stone(metal, t);
        for (int layer = 0; layer < 2; layer++) {
            if (layer == 1 && metal == Titles.Metal.BRONZE) {
                return; // it has none
            }
            for (int half = 0; half < 2; half++) {
                for (int c = 0; c < 4; c++) {
                    boolean outer = (c == 0 || c == 1) == side < 0; // the corners go round one way on both sides
                    float d = c == 0 || c == 3 ? half * 0.5F : 0.5F + half * 0.5F;
                    float x = edge + (outer ? side * TitleArt.WIDE : 0.0F);
                    float h = top + TitleArt.TALL * d;
                    float u = (layer + (outer ? 0.0F : 1.0F)) / 2.0F;
                    int rgb = layer == 1 ? stone & 0xFFFFFF : TitleArt.colour(metal, x - cx, half == 0 ? d * 0.998 : Math.max(0.5, d), wide, t);
                    put(out, matrix, x, h, 0.0F, u, row + d / 5.0F, rgb, layer == 1 ? full * (stone >>> 24) / 255 : full);
                }
            }
        }
    }

    private static void put(VertexConsumer out, Matrix4f matrix, float x, float y, float z, float u, float v, int rgb, int alpha) {
        out.m_252986_(matrix, x, y, z).m_6122_(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha).m_7421_(u, v).m_85969_(BRIGHT).m_5752_();
    }

    /** The letters as the game lays them out, written down instead of drawn. */
    private static final class Word implements MultiBufferSource, VertexConsumer {
        final long since;
        /** x, y, u, v of each corner, four corners a letter; and the sheet each letter is on. */
        float[] at = new float[16 * 16];
        RenderType[] types = new RenderType[16];
        int glyphs;
        int wide;
        private int corner;
        private RenderType now;

        Word(long since) {
            this.since = since;
        }

        @Override
        public VertexConsumer m_6299_(RenderType type) {
            this.now = type;
            return this;
        }

        @Override
        public VertexConsumer m_5483_(double x, double y, double z) {
            if (this.glyphs == this.types.length) {
                this.at = Arrays.copyOf(this.at, this.at.length * 2);
                this.types = Arrays.copyOf(this.types, this.types.length * 2);
            }
            this.types[this.glyphs] = this.now;
            this.at[this.glyphs * 16 + this.corner * 4] = (float) x;
            this.at[this.glyphs * 16 + this.corner * 4 + 1] = (float) y;
            return this;
        }

        @Override
        public VertexConsumer m_7421_(float u, float v) {
            this.at[this.glyphs * 16 + this.corner * 4 + 2] = u;
            this.at[this.glyphs * 16 + this.corner * 4 + 3] = v;
            return this;
        }

        @Override
        public void m_5752_() {
            if (++this.corner == 4) {
                this.corner = 0;
                this.glyphs++;
            }
        }

        @Override
        public VertexConsumer m_6122_(int red, int green, int blue, int alpha) {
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
        public void m_7404_(int red, int green, int blue, int alpha) {
        }

        @Override
        public void m_141991_() {
        }

        @Override
        public void m_5954_(float x, float y, float z, float red, float green, float blue, float alpha, float u, float v, int overlay, int light, float nx, float ny, float nz) {
            this.m_5483_(x, y, z);
            this.m_7421_(u, v);
            this.m_5752_();
        }
    }
}
