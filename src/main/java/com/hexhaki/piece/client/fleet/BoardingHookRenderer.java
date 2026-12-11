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

import com.hexhaki.piece.fleet.BoardingHook;
import com.hexhaki.piece.fleet.BoardingHookItem;
import com.hexhaki.piece.fleet.HookArt;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * 5.4.9: the boarding hook on its rope (fleet/BoardingHook) drawn: the grapnel as a 3D mesh (fleet/HookArt, the crate spear's way:
 * client/fleet/CrateHookRenderer's writer, untextured quads lit as the fruits' meshes are) and its hemp rope to its thrower's hand
 * (CrateHookRenderer.rope, always taut: thrown, or drawing them in). Flying, it points along its flight and tumbles about its shank;
 * biting into a ship, its crown points away from its thrower along the rope, so its prongs curl back over her rail toward them.
 */
public class BoardingHookRenderer extends EntityRenderer<BoardingHook> {
    /** How fast it tumbles in flight (degrees a tick). */
    static final float TUMBLE = 28.0F;
    /** Caught: its roll (one prong straight up, the other two down over her rail) and how far its crown lies in over her rail (blocks). */
    static final double CAUGHT_ROLL = 90.0;
    static final double INBOARD = 0.3;
    private static ResourceLocation texture;
    private final CrateHookRenderer.Writer writer = new CrateHookRenderer.Writer();

    public BoardingHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void m_7392_(BoardingHook hook, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Entity owner = hook.m_9236_().m_6815_(hook.owner());
        double hx = CrateHookRenderer.lerp(partial, hook.f_19854_, hook.m_20185_());
        double hy = CrateHookRenderer.lerp(partial, hook.f_19855_, hook.m_20186_());
        double hz = CrateHookRenderer.lerp(partial, hook.f_19856_, hook.m_20189_());
        double[] hand = owner == null ? null : CrateHookRenderer.hand(owner, partial, BoardingHookItem.class);
        double turn;
        double rise;
        double roll;
        double[] at = {0.0, 0.0, 0.0};
        if (hook.state() == BoardingHook.HOOKED && hand != null) {
            double dx = hx - hand[0];
            double dy = hy - hand[1];
            double dz = hz - hand[2];
            turn = Math.toDegrees(Math.atan2(dx, dz));
            rise = Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
            // caught: its crown a little in over her rail, two prongs hooked down over it toward the rope, the third standing up
            roll = CAUGHT_ROLL;
            double across = Math.max(1e-6, Math.sqrt(dx * dx + dz * dz));
            at[0] = dx / across * INBOARD;
            at[2] = dz / across * INBOARD;
        } else {
            turn = CrateHookRenderer.lerp(partial, hook.f_19859_, hook.m_146908_());
            rise = CrateHookRenderer.lerp(partial, hook.f_19860_, hook.m_146909_());
            roll = (hook.age() + partial) * TUMBLE;
        }
        pose.m_85836_();
        pose.m_85837_(at[0], at[1], at[2]);
        this.writer.buffer = buffers.m_6299_(RenderType.m_269166_());
        this.writer.matrix = pose.m_85850_().m_252922_();
        HookArt.hook(this.writer, turn, rise, roll, CrateHookRenderer.brightness(light), 1.0);
        this.writer.buffer = null;
        if (hand != null) {
            CrateHookRenderer.rope(buffers.m_6299_(RenderType.m_269058_()), pose.m_85850_().m_252922_(), HookArt.tie(turn, rise),
                new double[] {hand[0] - hx - at[0], hand[1] - hy - at[1], hand[2] - hz - at[2]}, true, light);
        }
        pose.m_85849_();
    }

    @Override
    public ResourceLocation m_5478_(BoardingHook hook) {
        if (texture == null) {
            texture = new ResourceLocation("minecraft", "textures/entity/chest/normal.png");
        }
        return texture;
    }
}
