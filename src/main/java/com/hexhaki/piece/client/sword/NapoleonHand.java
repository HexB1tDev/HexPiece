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
package com.hexhaki.piece.client.sword;

import com.hexhaki.piece.client.soru.IkokuFx;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.NapoleonItem;
import com.hexhaki.piece.sword.NapoleonView;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderHandEvent;

/**
 * Napoleon in his owner's own hand while the X turns him and through Ikoku Sovereignty (sword/NapoleonView says where), in place of whatever the
 * hand holds; a drawn blade between cuts and in them is {@link HolsterHand}'s, which asks here first.
 */
final class NapoleonHand {
    private NapoleonHand() {
    }

    /** The main hand's turn to be drawn: true when it is Napoleon's, drawn here. */
    static boolean draw(RenderHandEvent event, LocalPlayer player) {
        int id = player.m_19879_();
        float partial = event.getPartialTick();
        ItemStack held = event.getItemStack();
        boolean slim = "slim".equals(player.m_108564_());
        float age = player.f_19797_ + partial;
        double ikoku = IkokuFx.ghost(id, partial);
        NapoleonView.Shown shown;
        float coat;
        if (ikoku >= 0.0) {
            if (IkokuFx.maser(id)) {
                return false; // seen from behind
            }
            shown = NapoleonView.ikoku(IkokuFx.from(id), ikoku, slim, 0.0F, age);
            NapoleonDraw.ikoku(IkokuFx.from(id), ikoku, IkokuFx.dye(id));
            coat = Katana.NAPOLEON.blackens() ? BladeCoatClient.progress(player) : 0.0F;
        } else {
            int form = held != null && NapoleonItem.is(held) ? NapoleonItem.form(held) : -1;
            if (form != NapoleonRules.DEPLOY && form != NapoleonRules.RETRACT) {
                return false;
            }
            NapoleonDraw.use(held, partial);
            shown = NapoleonView.turning(form, NapoleonDraw.age, slim, 0.0F, age);
            coat = 0.0F;
        }
        event.setCanceled(true);
        PoseStack stack = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        int light = event.getPackedLight();
        if (shown.pose().blade() != null) {
            stack.m_85836_();
            HolsterHand.apply(stack, shown.pose().blade());
            NapoleonDraw.own = true;
            try {
                KatanaRenderer.draw(stack, buffers, Katana.NAPOLEON, true, false, light, 0.0F, coat);
            } finally {
                NapoleonDraw.own = false;
            }
            stack.m_85849_();
        }
        if (Minecraft.m_91087_().m_91290_().m_114382_(player) instanceof PlayerRenderer renderer) {
            stack.m_85836_();
            HolsterHand.apply(stack, shown.pose().right());
            HolsterHand.arm(renderer, stack, buffers, light, player, true);
            stack.m_85849_();
        }
        return true;
    }
}
