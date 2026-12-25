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
package com.hexhaki.piece.client.fx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The one pass every glowing move effect is drawn in.
 *
 * <p>Each effect class used to draw its own batch of translucent quads, writing depth, at whatever point of the frame it ran. Three
 * faults came of it. A glow drawn before the water and ice (in the entity pass, or into the main target under Fabulous graphics,
 * where an earlier draw in the particle stage can leave the main target bound) wrote a depth that the water then failed against:
 * the water vanished wherever a glow overlapped it and the sea bed showed through, which read as a reflection. Two moves' batches
 * knew nothing of each other: the later one's quads behind the earlier one's translucent quads failed the depth test and were cut
 * out. And a glow that wrote no depth would have been drawn over by the clouds and rain that come after it.
 *
 * <p>Now the quads the effect writers give between the sky and the end of the particle stage (before the particle stage only the
 * see-through ones: an opaque quad drawn with the entities is right where it is) are kept here, already in the view's space, and
 * drawn once, at the very end of the particle stage, as a single batch sorted far to near: after the water and ice in
 * every graphics mode; under Fabulous graphics into the particles' own target, which the game composites against water, glass and
 * clouds pixel by pixel by depth (a glow under the sea reads under it, one above it over it); depth tested and depth written, so
 * the clouds and rain drawn after it stay behind it, and sorted, so one move never cuts another. A writer called outside that
 * window (the hand, the menus) draws directly, as before.
 *
 * <p>Under a shader pack two passes run at other times than the game's own. The first-person hand is drawn in the middle of the
 * level, through a projection of its own: from its event until the level's next stage nothing is kept, or an effect on the fist would
 * be drawn again through the world's projection and slide off the hand. The shadow map is drawn before the sky: a glow drawn into it
 * would darken the ground under it, so see-through quads are dropped there while solid ones (a stretched arm) cast their shadow. And
 * a pack that shades plain coloured quads as overlays gets the textured type instead (see {@link Shaders#plainQuadsDimmed}).
 *
 * <p>A figure made of soft layers in one plane, or packed closely about one point (what a player wears for show: client/legend/AuraFx), is
 * given as a unit ({@link #unit}). Sorted quad by quad its layers would change places with every step of whoever looks, and each would
 * cut the ones behind it out by its depth. A unit stands in the order as one thing, at its own point's distance; its quads are drawn one
 * after another as they were given (or far to near among themselves), light alone, and its depth is written after all of them. A frame
 * without a unit is drawn as ever, in one batch.
 *
 * <p>The order is made here ({@link #sorted}) for every frame, by plain numbers in arrays that are kept: the game's own sort makes an object
 * for every quad and compares them through one another, which costs a big move more than drawing it does. What cannot be seen is not kept
 * at all: a quad wholly behind the eye, and one with no light in any corner.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class Glow {
    /** Floats kept per vertex: the position in the view's space, then red, green, blue and alpha. */
    static final int STRIDE = 7;
    /** The most quads one frame keeps; past it the writers draw directly, as they did before this pass. */
    static final int MOST_QUADS = 200_000;

    private static float[] data = new float[STRIDE * 4 * 4096];
    private static int vertices;
    private static boolean open;
    /** Whether the window has reached the particle stage (the water and ice are drawn). */
    private static boolean late;
    /** Whether the first-person hand is being drawn inside the window (a shader pack's hand pass). */
    private static boolean hand;
    private static final Vector3f V = new Vector3f(0.0F, 0.0F, 0.0F);
    /** The unit each quad is of (from 1 on, 0: none), how many there are, how far each is (squared), and whether its quads are sorted. */
    private static int[] owner = new int[4096];
    private static int units;
    private static float[] unitFar = new float[64];
    private static boolean[] unitSorted = new boolean[64];
    private static int unitNow;
    /** The frame's quads in their order, one number each ({@link #place}), kept from frame to frame. */
    private static long[] keys = new long[4096];

    private Glow() {
    }

    /** Whether the writers are being collected now (between the sky and the end of the particle stage). */
    public static boolean on() {
        return open && !hand;
    }

    /**
     * Keeps one whole quad: four corners as {@code xyz} (x, y, z each) in {@code matrix}'s space, their colours as ARGB. Before the
     * particle stage (an effect drawn with the entities) only a see-through quad is kept: an opaque one is right where it is, with
     * the solid things, ahead of the water. In a shader pack's shadow pass a see-through quad is dropped: light casts no shadow.
     *
     * @return false when the quad is not kept: the caller draws it itself
     */
    public static boolean take(Matrix4f matrix, double[] xyz, int[] argb) {
        boolean solid = (argb[0] & argb[1] & argb[2] & argb[3]) >>> 24 == 255;
        if (!open || hand) {
            return !solid && Shaders.shadowPass();
        }
        if (vertices + 4 > MOST_QUADS * 4 || !late && solid) {
            return false;
        }
        if ((argb[0] | argb[1] | argb[2] | argb[3]) >>> 24 == 0) {
            return true; // no light at all: the game's shader would throw every pixel of it away
        }
        room(4);
        owner[vertices >> 2] = unitNow;
        for (int k = 0; k < 4; k++) {
            int c = argb[k];
            put(matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2],
                ((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F);
        }
        return true;
    }

    /**
     * Keeps one corner of a quad; a writer gives the four corners of each quad in a row. The limit is judged on a quad's first
     * corner only, so a quad is always kept whole or drawn whole by its writer. These writers give light alone (lightning, slashes,
     * air, tracers), so a shader pack's shadow pass gets none of it.
     *
     * @return false when nothing is collected now: the caller draws the corner itself
     */
    public static boolean vertex(Matrix4f matrix, float x, float y, float z, float r, float g, float b, float a) {
        if (!open || hand) {
            return Shaders.shadowPass();
        }
        if ((vertices & 3) == 0 && vertices + 4 > MOST_QUADS * 4) {
            return false;
        }
        room(1);
        owner[vertices >> 2] = unitNow;
        put(matrix, x, y, z, r, g, b, a);
        return true;
    }

    /**
     * The quads given from now on, until {@link #whole}, are one figure about the point ({@code x}, {@code y}, {@code z}) of
     * {@code matrix}'s space: drawn as one thing at that point's distance, in the order they come, or far to near among themselves
     * ({@code sorted}). Nothing while nothing is collected.
     */
    public static void unit(Matrix4f matrix, double x, double y, double z, boolean sorted) {
        if (!open || hand) {
            return;
        }
        if (units + 1 >= unitFar.length) {
            unitFar = Arrays.copyOf(unitFar, unitFar.length * 2);
            unitSorted = Arrays.copyOf(unitSorted, unitSorted.length * 2);
        }
        unitNow = ++units;
        if (matrix == null) { // placed already
            unitFar[unitNow] = (float) (x * x + y * y + z * z);
        } else {
            matrix.transformPosition(V.set((float) x, (float) y, (float) z));
            unitFar[unitNow] = V.x * V.x + V.y * V.y + V.z * V.z;
        }
        unitSorted[unitNow] = sorted;
    }

    /** The figure begun with {@link #unit} is whole. */
    public static void whole() {
        unitNow = 0;
    }

    private static void room(int more) {
        int need = (vertices + more) * STRIDE;
        if (need > data.length) {
            data = Arrays.copyOf(data, Math.max(need, data.length * 2));
        }
        if ((vertices + more + 3 >> 2) > owner.length) {
            owner = Arrays.copyOf(owner, Math.max(vertices + more + 3 >> 2, owner.length * 2));
        }
    }

    private static void put(Matrix4f matrix, float x, float y, float z, float r, float g, float b, float a) {
        int i = vertices * STRIDE;
        if (matrix == null) { // placed already
            data[i] = x;
            data[i + 1] = y;
            data[i + 2] = z;
        } else {
            // the same sum VertexConsumer.vertex(Matrix4f, x, y, z) makes: the matrix times (x, y, z, 1)
            matrix.transformPosition(V.set(x, y, z));
            data[i] = V.x;
            data[i + 1] = V.y;
            data[i + 2] = V.z;
        }
        data[i + 3] = r;
        data[i + 4] = g;
        data[i + 5] = b;
        data[i + 6] = a;
        vertices++;
        // the eye looks down -z: a quad with all of its corners behind it is let go again (the view's bobbing turns it far less than that)
        if ((vertices & 3) == 0 && data[i + 2] > 0.0F && data[i + 2 - STRIDE] > 0.0F && data[i + 2 - 2 * STRIDE] > 0.0F
            && data[i + 2 - 3 * STRIDE] > 0.0F) {
            vertices -= 4;
        }
    }

    /** Opens the window at the sky, before anything that draws effects; a frame whose particle stage never came is dropped. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void glowOpen(RenderLevelStageEvent event) {
        RenderLevelStageEvent.Stage stage = event.getStage();
        stage(stage == RenderLevelStageEvent.Stage.AFTER_SKY, stage == RenderLevelStageEvent.Stage.AFTER_PARTICLES);
    }

    /** A stage of the level's drawing has come: the hand's pass, if one ran inside the window, is over. */
    static void stage(boolean sky, boolean particles) {
        hand = false;
        unitNow = 0;
        if (sky || particles && !open) {
            vertices = 0;
            units = 0;
            open = true;
        }
        late = particles;
    }

    /** The first-person hand begins: before any of its effects, also when another mod has cancelled the hand itself. */
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void glowHand(RenderHandEvent event) {
        handPass();
    }

    static void handPass() {
        hand = open;
    }

    /**
     * The type for a mesh of plain coloured quads drawn directly rather than kept for this pass: the game's own, or under a pack that
     * shades those as overlays ({@link Shaders#plainQuadsDimmed}) the textured one, whose corners take a texture place too
     * ({@link #textured}).
     */
    public static RenderType mesh() {
        return Shaders.plainQuadsDimmed() ? Types.GLOW_TEXTURED : RenderType.m_269166_();
    }

    /** Whether {@code type} is the textured one: each corner then takes a place on its white texture between its position and its colour. */
    public static boolean textured(RenderType type) {
        return type != RenderType.m_269166_();
    }

    /** How many corners are kept now. */
    static int kept() {
        return vertices;
    }

    /** Closes the window last of all in the particle stage and draws what it kept as one sorted batch. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void glowClose(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || !open) {
            return;
        }
        open = false;
        late = false;
        if (vertices == 0) {
            return;
        }
        try {
            MultiBufferSource.BufferSource buffers = Minecraft.m_91087_().m_91269_().m_110104_();
            boolean textured = Shaders.plainQuadsDimmed();
            if (units > 0) {
                parts(buffers, textured);
                return;
            }
            RenderType type = textured ? Types.LOOSE_TEXTURED : Types.LOOSE;
            VertexConsumer out = buffers.m_6299_(type);
            int quads = sorted();
            for (int q = 0; q < quads; q++) {
                int v = (int) keys[q] * 4;
                for (int k = 0; k < 4; k++) {
                    corner(out, v + k, textured);
                }
            }
            buffers.m_109912_(type);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "Glow.glowClose");
            // one frame's effects never stop the game
        } finally {
            vertices = 0;
            units = 0;
            if (data.length > STRIDE * 4 * 65536) {
                data = new float[STRIDE * 4 * 4096]; // a rare huge frame does not keep its memory
                owner = new int[4096];
                keys = new long[4096];
            }
        }
    }

    private static void corner(VertexConsumer out, int v, boolean textured) {
        int i = v * STRIDE;
        out.m_5483_(data[i], data[i + 1], data[i + 2]);
        if (textured) {
            out.m_7421_(0.5F, 0.5F);
        }
        out.m_85950_(data[i + 3], data[i + 4], data[i + 5], data[i + 6]).m_5752_();
    }

    /** A frame with units: the loose quads between them in batches of their own, each unit its light first and then its depth. */
    private static void parts(MultiBufferSource.BufferSource buffers, boolean textured) {
        int[] order = order();
        for (int from = 0, to; from < order.length; from = to) {
            int of = owner[order[from]];
            for (to = from + 1; to < order.length && owner[order[to]] == of; to++) {
            }
            if (of == 0) {
                batch(buffers, textured ? Types.LOOSE_TEXTURED : Types.LOOSE, textured, order, from, to, 0.0F);
            } else {
                batch(buffers, textured ? Types.LIGHT_TEXTURED : Types.LIGHT, textured, order, from, to, 0.0F);
                batch(buffers, textured ? Types.DEPTH_TEXTURED : Types.DEPTH, textured, order, from, to, SEEN);
            }
        }
    }

    /** How solid some corner of a unit's quad must be for its depth to be written: its faint edges hide nothing. */
    private static final float SEEN = 0.12F;

    private static void batch(MultiBufferSource.BufferSource buffers, RenderType type, boolean textured, int[] order, int from, int to, float least) {
        VertexConsumer out = null;
        for (int q = from; q < to; q++) {
            int v = order[q] * 4;
            if (least > 0.0F && Math.max(Math.max(solid(v), solid(v + 1)), Math.max(solid(v + 2), solid(v + 3))) < least) {
                continue;
            }
            if (out == null) {
                out = buffers.m_6299_(type);
            }
            for (int k = 0; k < 4; k++) {
                corner(out, v + k, textured);
            }
        }
        if (out != null) {
            buffers.m_109912_(type);
        }
    }

    private static float solid(int v) {
        return data[v * STRIDE + 6];
    }

    /** A frame without units: {@link #keys} filled with its quads far to near, those as far as one another as they came; returns how many. */
    static int sorted() {
        int quads = vertices >> 2;
        if (keys.length < quads) {
            keys = new long[Math.max(quads, keys.length * 2)];
        }
        for (int q = 0; q < quads; q++) {
            keys[q] = place(far(q), q);
        }
        Arrays.sort(keys, 0, quads);
        return quads;
    }

    /** The quad drawn {@code i}th of a frame {@link #sorted}. */
    static int drawn(int i) {
        return (int) keys[i];
    }

    /**
     * The kept quads in the order they are drawn: far to near, each by the middle of its first and third corner as the game sorts its own;
     * a unit's all together, at its place, as they were given or far to near among themselves.
     */
    static int[] order() {
        int quads = vertices >> 2;
        int[] first = new int[units + 2];
        int loose = 0;
        for (int q = 0; q < quads; q++) {
            first[owner[q] + 1]++;
            loose += owner[q] == 0 ? 1 : 0;
        }
        for (int u = 1; u < first.length; u++) {
            first[u] += first[u - 1];
        }
        long[] by = new long[quads]; // every unit's quads together, the loose ones first of all
        int[] next = first.clone();
        for (int q = 0; q < quads; q++) {
            by[next[owner[q]]++] = place(unitSorted[owner[q]] || owner[q] == 0 ? far(q) : 0.0F, q);
        }
        for (int u = 1; u <= units; u++) {
            if (unitSorted[u]) {
                Arrays.sort(by, first[u], first[u + 1]);
            }
        }
        long[] all = new long[loose + units];
        System.arraycopy(by, 0, all, 0, loose);
        for (int u = 1; u <= units; u++) {
            all[loose + u - 1] = place(unitFar[u], quads + u);
        }
        Arrays.sort(all);
        int[] out = new int[quads];
        int n = 0;
        for (long one : all) {
            int which = (int) one;
            if (which < quads) {
                out[n++] = which;
                continue;
            }
            for (int i = first[which - quads]; i < first[which - quads + 1]; i++) {
                out[n++] = (int) by[i];
            }
        }
        return out;
    }

    /** A number that is smaller the farther {@code far} is, and of two as far the smaller the earlier {@code which}. */
    private static long place(float far, int which) {
        return (long) (Integer.MAX_VALUE - Float.floatToIntBits(Math.max(0.0F, far))) << 32 | which;
    }

    private static float far(int quad) {
        int a = quad * 4 * STRIDE;
        int c = a + 2 * STRIDE;
        float x = (data[a] + data[c]) * 0.5F;
        float y = (data[a + 1] + data[c + 1]) * 0.5F;
        float z = (data[a + 2] + data[c + 2]) * 0.5F;
        return x * x + y * y + z * z;
    }

    /** Holds the render type; a subclass of RenderType only to reach the shared state shards, never made. */
    abstract static class Types extends RenderType {
        /** Plain coloured quads for a writer that draws for itself ({@link Glow#mesh}), with a white texture, sorted by the game on upload. */
        static final RenderType GLOW_TEXTURED = RenderType.m_173215_("hexpiece_glow_textured", DefaultVertexFormat.f_85819_,
            VertexFormat.Mode.QUADS, 256, false, true, RenderType.CompositeState.m_110628_()
                .m_173292_(new RenderStateShard.ShaderStateShard(GameRenderer::m_172820_))
                .m_173290_(new RenderStateShard.TextureStateShard(ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png"), false, false))
                .m_110685_(RenderStateShard.f_110139_)
                .m_110661_(RenderStateShard.f_110110_)
                .m_110675_(RenderStateShard.f_110126_)
                .m_110691_(false));

        /**
         * What is kept, in the order it is given ({@link Glow#sorted}, {@link Glow#order}): position and colour with the plain position_color
         * shader (unlit, as the game's debug quads), alpha blended, both faces, depth tested, into the particles' target (the main target
         * unless Fabulous). Loose quads write their depth too; a unit gives its light and then its depth. The same three with a white texture
         * for a shader pack that reads plain coloured quads as overlays.
         */
        static final RenderType LOOSE = plain("hexpiece_glow_loose", RenderStateShard.f_110114_);
        static final RenderType LIGHT = plain("hexpiece_glow_light", RenderStateShard.f_110115_);
        static final RenderType DEPTH = plain("hexpiece_glow_depth", RenderStateShard.f_110116_);
        static final RenderType LOOSE_TEXTURED = white("hexpiece_glow_loose_textured", RenderStateShard.f_110114_);
        static final RenderType LIGHT_TEXTURED = white("hexpiece_glow_light_textured", RenderStateShard.f_110115_);
        static final RenderType DEPTH_TEXTURED = white("hexpiece_glow_depth_textured", RenderStateShard.f_110116_);

        private static RenderType plain(String name, RenderStateShard.WriteMaskStateShard mask) {
            return RenderType.m_173215_(name, DefaultVertexFormat.f_85815_, VertexFormat.Mode.QUADS, 256, false, false, RenderType.CompositeState.m_110628_()
                .m_173292_(RenderStateShard.f_173104_)
                .m_110685_(RenderStateShard.f_110139_)
                .m_110661_(RenderStateShard.f_110110_)
                .m_110675_(RenderStateShard.f_110126_)
                .m_110687_(mask)
                .m_110691_(false));
        }

        private static RenderType white(String name, RenderStateShard.WriteMaskStateShard mask) {
            return RenderType.m_173215_(name, DefaultVertexFormat.f_85819_, VertexFormat.Mode.QUADS, 256, false, false, RenderType.CompositeState.m_110628_()
                .m_173292_(new RenderStateShard.ShaderStateShard(GameRenderer::m_172820_))
                .m_173290_(new RenderStateShard.TextureStateShard(ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png"), false, false))
                .m_110685_(RenderStateShard.f_110139_)
                .m_110661_(RenderStateShard.f_110110_)
                .m_110675_(RenderStateShard.f_110126_)
                .m_110687_(mask)
                .m_110691_(false));
        }

        private Types() {
            super("hexpiece_glow", DefaultVertexFormat.f_85815_, VertexFormat.Mode.QUADS, 256, false, true, null, null);
        }
    }
}
