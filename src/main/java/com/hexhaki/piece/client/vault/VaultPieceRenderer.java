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
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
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
        net.minecraft.client.player.LocalPlayer self = net.minecraft.client.Minecraft.m_91087_().f_91074_;
        if (self != null) {
            piece.seen(self.m_20148_());
        }
        this.art.begin(stack, buffers, light(piece, light), OverlayTexture.f_118083_);
        Show.draw(piece.kind(), piece.which(), piece.look(), piece.quarters(), piece.now(partial), piece.points(), this.art);
        this.art.end(stack, buffers);
    }

    /** The light in the open air before it (vault/Show.lamps), the brightest there is of the lamps' and of the sky's; {@code own}: what its eyes see. */
    private static int light(VaultPiece piece, int own) {
        return brightest(piece, Show.lamps(piece.kind(), piece.quarters()), own);
    }

    /** The brightest there is, of the lamps' light and of the sky's, at the places {@code lamps} about the feet of {@code one}; {@code own}: what its eyes see. */
    static int brightest(Entity one, double[][] lamps, int own) {
        int block = own & 0xFFFF;
        int sky = own >>> 16;
        if (!(one.m_9236_() instanceof ClientLevel level)) {
            return own;
        }
        for (double[] at : lamps) {
            int there = LevelRenderer.m_109541_(level, BlockPos.m_274561_(one.m_20185_() + at[0], one.m_20186_() + at[1], one.m_20189_() + at[2]));
            block = Math.max(block, there & 0xFFFF);
            sky = Math.max(sky, there >>> 16);
        }
        return sky << 16 | block;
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
