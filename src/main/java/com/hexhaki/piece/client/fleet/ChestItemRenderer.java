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

import com.hexhaki.piece.client.sword.NapoleonItemRenderer;
import com.hexhaki.piece.fleet.ChestArt;
import com.hexhaki.piece.fleet.ShipCrateItem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * 5.4.3: a sunk ship's chest as an item (fleet/ShipCrateItem; its model is Minecraft's chest's, the game's builtin entity, so it is
 * held, shown in a slot, dropped and framed as a chest is): drawn as fleet/ChestArt in its rank's materials (the owner: "make them like
 * legendaries, like look more like appealing, like golden, or like the mythical being like diamond") where Minecraft draws its chest, in
 * the block's space, its latch where Minecraft's chest item has it; a gold or diamond one glinting.
 */
public final class ChestItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static ChestItemRenderer instance;
    /** Its turn: its latch (ChestArt's to the north) to the south. */
    static final double[] FACING = ChestArt.rotation(180.0, 0.0, 0.0);
    private final CrateHookRenderer.Writer writer = new CrateHookRenderer.Writer();

    ChestItemRenderer() {
        super(Minecraft.m_91087_().m_167982_(), Minecraft.m_91087_().m_167973_());
    }

    static ChestItemRenderer get() {
        if (instance == null) {
            instance = new ChestItemRenderer();
        }
        return instance;
    }

    /** Called from {@code ShipCrateItem.initializeClient}. */
    public static void register(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return get();
            }
        });
    }

    @Override
    public void m_108829_(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(stack.m_41720_() instanceof ShipCrateItem)) {
            return;
        }
        // a chest is no weapon: the original's Armament black buffers (a coated user's held items) never blacken it
        MultiBufferSource into = NapoleonItemRenderer.blackened(buffers) ? Minecraft.m_91087_().m_91269_().m_110104_() : buffers;
        this.writer.buffer = into.m_6299_(RenderType.m_269166_());
        this.writer.matrix = pose.m_85850_().m_252922_();
        // Minecraft's chest's place in its block (14 pixels across, its foot on the floor), its latch where Minecraft's chest item has
        // it: to the south (ChestRenderer draws a chest with no level, as an item's is, facing south)
        ChestArt.chest(this.writer, ShipCrateItem.rank(stack), FACING, 0.5, ChestArt.HALF, 0.5, CrateHookRenderer.brightness(light),
            System.currentTimeMillis() / 50.0);
        this.writer.buffer = null;
    }
}
