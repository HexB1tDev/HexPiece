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
package com.hexhaki.piece.client.find;

import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.find.EternalPoseItem;
import com.hexhaki.piece.find.FindRules;
import com.hexhaki.piece.find.ImpactDialItem;
import com.hexhaki.piece.find.VivreCardItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Which of its pictures each of the sea's small finds shows (tools/find_icons.py writes the models that ask): the way it points, whether it burns, whether a blow is in it. */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class FindModels {
    private FindModels() {
    }

    /** With the renderers: the items are registered by then, and this event comes on the game's own thread, which the game's table of them needs. */
    @SubscribeEvent
    public static void setup(EntityRenderersEvent.RegisterRenderers event) {
        show(PieceItems.IMPACT_DIAL.get(), id("full"), (stack, level, holder, seed) -> ImpactDialItem.full(stack) ? 1.0F : 0.0F);
        show(PieceItems.VIVRE_CARD.get(), id("made"), (stack, level, holder, seed) -> VivreCardItem.maker(stack) != null ? 1.0F : 0.0F);
        show(PieceItems.VIVRE_CARD.get(), id("burns"),
            (stack, level, holder, seed) -> stack.m_41783_() != null && stack.m_41783_().m_128471_(VivreCardItem.BURNS) ? 1.0F : 0.0F);
        show(PieceItems.VIVRE_CARD.get(), id("way"), (stack, level, holder, seed) -> way(stack, level, holder, VivreCardItem.X, VivreCardItem.Z, VivreCardItem.LOST));
        show(PieceItems.ETERNAL_POSE.get(), id("way"), (stack, level, holder, seed) -> way(stack, level, holder, EternalPoseItem.X, EternalPoseItem.Z, null));
    }

    /** Through Forge's own public {@code register}: the game's method of that name for this kind of function is private to its table. */
    private static void show(Item item, ResourceLocation id, ClampedItemPropertyFunction picture) {
        ItemProperties.register(item, id, picture);
    }

    private static ResourceLocation id(String name) {
        return ResourceLocation.m_214293_("hexhaki", name);
    }

    /** The needle's picture (0 to 15, in sixteenths) for whoever holds {@code stack}: toward what is written on it, or round and round. */
    private static float way(ItemStack stack, ClientLevel level, LivingEntity holder, String x, String z, String lost) {
        CompoundTag tag = stack.m_41783_();
        Entity by = holder != null ? holder : net.minecraft.client.Minecraft.m_91087_().f_91074_;
        if (by == null || by.m_9236_() == null) {
            return 0.0F;
        }
        int frame = tag == null || !tag.m_128441_(x) || lost != null && tag.m_128471_(lost) || by.m_9236_().m_46472_() != net.minecraft.world.level.Level.f_46428_ && lost == null
            ? FindRules.lost(by.m_9236_().m_46467_()) : FindRules.frame(tag.m_128451_(x) + 0.5 - by.m_20185_(), tag.m_128451_(z) + 0.5 - by.m_20189_(), by.m_146908_());
        return frame / (float) FindRules.FRAMES;
    }
}
