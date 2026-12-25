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
package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.client.fleet.CrateHookRenderer;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.DeckBrush;
import com.hexhaki.piece.npc.Gesture;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;

/** The deck brush in the hands of whoever scrubs a ship's decks (npc/DeckBrush), laid along the arms as the model has just posed them. */
final class BrushLayer<T extends LivingEntity & Acts> extends RenderLayer<T, PlayerModel<T>> {
    private final CrateHookRenderer.Writer writer = new CrateHookRenderer.Writer();

    BrushLayer(RenderLayerParent<T, PlayerModel<T>> parent) {
        super(parent);
    }

    @Override
    public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, T body, float limbSwing, float limbSwingAmount, float partialTick,
                        float ageInTicks, float netHeadYaw, float headPitch) {
        Gesture gesture = body.gesture();
        if (!DeckBrush.held(gesture) || body.m_20145_()) {
            return;
        }
        double t = ((body.m_9236_().m_46467_() - body.gestureStart()) & 0x3FFFFFFF) + partialTick;
        if (!DeckBrush.shown(gesture, t)) {
            return;
        }
        PlayerModel<T> model = this.m_117386_();
        pose.m_85836_();
        try {
            pose.m_85841_(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
            this.writer.buffer = buffers.m_6299_(RenderType.m_269166_());
            this.writer.matrix = pose.m_85850_().m_252922_();
            DeckBrush.draw(this.writer, DeckBrush.lies(gesture, t, new double[] {model.f_102811_.f_104203_, model.f_102811_.f_104204_,
                model.f_102811_.f_104205_}), CrateHookRenderer.brightness(light));
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "BrushLayer.drawing");
            // a broken layer never stops its bearer from being drawn
        } finally {
            this.writer.buffer = null;
            pose.m_85849_();
        }
    }
}
