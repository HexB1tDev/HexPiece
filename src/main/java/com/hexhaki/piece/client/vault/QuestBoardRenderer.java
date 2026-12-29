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
package com.hexhaki.piece.client.vault;

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.town.BoardArt;
import com.hexhaki.piece.town.BoardSpot;
import com.hexhaki.piece.town.QuestBoard;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A town's quest board drawn as town/BoardArt says, of small blocks as all that stands in the vaults is (VaultArt). */
public final class QuestBoardRenderer extends EntityRenderer<QuestBoard> {
    private final VaultArt art = new VaultArt();

    public QuestBoardRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void m_7392_(QuestBoard board, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        int x = BoardSpot.X[board.facing()];
        int z = BoardSpot.Z[board.facing()];
        double[][] before = {{x, 0.6, z}, {x, 1.6, z}, {x, 2.6, z}};
        this.art.begin(stack, buffers, VaultPieceRenderer.brightest(board, before, light), OverlayTexture.f_118083_);
        BoardArt.draw(board.facing(), board.f_19797_ + partial, this.art);
        this.art.end(stack, buffers);
    }

    @Override
    public ResourceLocation m_5478_(QuestBoard board) {
        return InventoryMenu.f_39692_;
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void board(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PieceEntities.QUEST_BOARD.get(), QuestBoardRenderer::new);
        }
    }
}
