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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.fleet.CrateHook;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.CrateSpearItem;
import com.hexhaki.piece.fleet.FloatingCrate;
import com.hexhaki.piece.fleet.SpearArt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;

/**
 * 5.4.3: the crate spear on its line (fleet/CrateHook) drawn: the spear as a 3D harpoon (fleet/SpearArt, the fruits' meshes' way:
 * lit quads in Minecraft's debug quads, as Napoleon is drawn), its point foremost along its flight, lying on the swell afloat, driven
 * down into a chest's lid when it bites; and its line, a hemp rope (two crossed ribbons, twisted light and dark like a lead's) from where
 * it is tied at the lashing to its thrower's hand: taut while it flies or reels in, sagging while it waits.
 */
public class CrateHookRenderer extends EntityRenderer<CrateHook> {
    /** The line's half width, and its segments. */
    static final float WIDTH = 0.028F;
    static final int SEGMENTS = 24;
    /** Minecraft's chest's texture (any: the spear is drawn untextured; made on first use). */
    private static ResourceLocation texture;
    private final Writer writer = new Writer();

    public CrateHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void m_7392_(CrateHook hook, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float turn = lerp(partial, hook.f_19859_, hook.m_146908_());
        float rise = lerp(partial, hook.f_19860_, hook.m_146909_());
        this.writer.buffer = buffers.m_6299_(RenderType.m_269166_());
        this.writer.matrix = pose.m_85850_().m_252922_();
        SpearArt.spear(this.writer, turn, rise, brightness(light), 1.0);
        this.writer.buffer = null;

        Entity owner = hook.m_9236_().m_6815_(hook.owner());
        if (owner == null) {
            return;
        }
        double[] hand = hand(owner, partial);
        double hx = lerp(partial, hook.f_19854_, hook.m_20185_());
        double hy = lerp(partial, hook.f_19855_, hook.m_20186_());
        double hz = lerp(partial, hook.f_19856_, hook.m_20189_());
        double[] tied = SpearArt.tie(turn, rise);
        Entity crate = hook.crate();
        boolean taut = hook.state() == CrateHook.FLYING || crate instanceof FloatingCrate c && c.reeling();
        rope(buffers.m_6299_(RenderType.m_269058_()), pose.m_85850_().m_252922_(), tied,
            new double[] {hand[0] - hx, hand[1] - hy, hand[2] - hz}, taut, light);
    }

    /** The world's light where it is (0 to 1), from the game's packed light: the brighter of the block's and the sky's. */
    public static double brightness(int light) {
        int block = light >> 4 & 15;
        int sky = light >> 20 & 15;
        return Math.max(0.25, Math.max(block, sky) / 15.0);
    }

    /** SpearArt's quads (5.4.4: and the buried chests' ChestArt) into a buffer through the pose's matrix. */
    public static final class Writer implements FireMesh.Sink {
        public VertexConsumer buffer;
        public Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (com.hexhaki.piece.client.fx.Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    /** Where {@code owner} holds the spear (world): their spear hand, at their waist's height, a little before them. */
    static double[] hand(Entity owner, float partial) {
        return hand(owner, partial, CrateSpearItem.class);
    }

    /** 5.4.9: the same for whatever {@code held} is (the boarding hook: client/fleet/BoardingHookRenderer). */
    static double[] hand(Entity owner, float partial, Class<?> held) {
        double x = lerp(partial, owner.f_19854_, owner.m_20185_());
        double y = lerp(partial, owner.f_19855_, owner.m_20186_());
        double z = lerp(partial, owner.f_19856_, owner.m_20189_());
        float body = owner.m_146908_();
        int side = 1;
        if (owner instanceof LivingEntity living) {
            body = lerp(partial, living.f_20884_, living.f_20883_);
            boolean main = held.isInstance(living.m_21120_(InteractionHand.MAIN_HAND).m_41720_());
            boolean right = living.m_5737_() == HumanoidArm.RIGHT;
            side = main == right ? 1 : -1;
        }
        double b = Math.toRadians(body);
        double fx = -Math.sin(b);
        double fz = Math.cos(b);
        double rx = -Math.cos(b) * side;
        double rz = -Math.sin(b) * side;
        return new double[] {x + rx * 0.36 + fx * 0.3, y + owner.m_20206_() * 0.56, z + rz * 0.36 + fz * 0.3};
    }

    /**
     * The line from {@code from} to {@code to} (both relative to the hook): straight when {@code taut}, else hanging as a lead's rope
     * hangs (Minecraft's own curve); two ribbons crossed, each drawn both ways.
     */
    static void rope(VertexConsumer vc, Matrix4f mat, double[] from, double[] to, boolean taut, int light) {
        double dx = to[0] - from[0];
        double dy = to[1] - from[1];
        double dz = to[2] - from[2];
        double across = Math.sqrt(dx * dx + dz * dz);
        float sx = across < 1e-6 ? WIDTH : (float) (-dz / across * WIDTH);
        float sz = across < 1e-6 ? 0.0F : (float) (dx / across * WIDTH);
        double[] prev = point(from, dx, dy, dz, 0.0, taut);
        for (int i = 1; i <= SEGMENTS; i++) {
            double[] next = point(from, dx, dy, dz, (double) i / SEGMENTS, taut);
            float shade = i % 2 == 0 ? 1.0F : 0.72F;
            float red = 0.62F * shade;
            float green = 0.49F * shade;
            float blue = 0.31F * shade;
            ribbon(vc, mat, prev, next, sx, 0.0F, sz, red, green, blue, light);
            ribbon(vc, mat, prev, next, 0.0F, WIDTH, 0.0F, red * 0.9F, green * 0.9F, blue * 0.9F, light);
            prev = next;
        }
    }

    /** The line's point {@code f} (0 to 1) of the way: a lead's hang (rising ends: the low end's parabola). */
    static double[] point(double[] from, double dx, double dy, double dz, double f, boolean taut) {
        double y = taut ? dy * f : dy > 0.0 ? dy * f * f : dy - dy * (1.0 - f) * (1.0 - f);
        return new double[] {from[0] + dx * f, from[1] + y, from[2] + dz * f};
    }

    static void ribbon(VertexConsumer vc, Matrix4f mat, double[] a, double[] b, float ox, float oy, float oz, float red, float green,
                       float blue, int light) {
        float[][] q = {
            {(float) a[0] - ox, (float) a[1] - oy, (float) a[2] - oz},
            {(float) a[0] + ox, (float) a[1] + oy, (float) a[2] + oz},
            {(float) b[0] + ox, (float) b[1] + oy, (float) b[2] + oz},
            {(float) b[0] - ox, (float) b[1] - oy, (float) b[2] - oz}};
        for (int k = 0; k < 4; k++) {
            vc.m_252986_(mat, q[k][0], q[k][1], q[k][2]).m_85950_(red, green, blue, 1.0F).m_85969_(light).m_5752_();
        }
        for (int k = 3; k >= 0; k--) {
            vc.m_252986_(mat, q[k][0], q[k][1], q[k][2]).m_85950_(red, green, blue, 1.0F).m_85969_(light).m_5752_();
        }
    }

    static float lerp(float partial, float from, float to) {
        return from + (to - from) * partial;
    }

    static double lerp(float partial, double from, double to) {
        return from + (to - from) * partial;
    }

    @Override
    public ResourceLocation m_5478_(CrateHook hook) {
        if (texture == null) {
            texture = new ResourceLocation("minecraft", "textures/entity/chest/normal.png");
        }
        return texture;
    }
}
