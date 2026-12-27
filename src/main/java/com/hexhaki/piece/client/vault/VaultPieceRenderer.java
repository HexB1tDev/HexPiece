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
import com.hexhaki.piece.vault.Show;
import com.hexhaki.piece.vault.VaultPiece;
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

/** What moves in a vault (vault/VaultPiece) drawn as vault/Show says, moment by moment. */
public final class VaultPieceRenderer extends EntityRenderer<VaultPiece> {
    private final VaultArt art = new VaultArt();

    public VaultPieceRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void m_7392_(VaultPiece piece, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        this.art.begin(stack, buffers, light, OverlayTexture.f_118083_);
        Show.draw(piece.kind(), piece.which(), piece.look(), piece.quarters(), piece.now(partial), piece.points(), this.art);
        this.art.end(stack, buffers);
    }

    @Override
    public ResourceLocation m_5478_(VaultPiece piece) {
        return InventoryMenu.f_39692_;
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PieceEntities.VAULT_PIECE.get(), VaultPieceRenderer::new);
            event.registerEntityRenderer(PieceEntities.VAULT_GUARDIAN.get(), GuardianRenderer::new);
        }
    }
}
