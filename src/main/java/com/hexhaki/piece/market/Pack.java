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
package com.hexhaki.piece.market;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/** The goods in a player's pack: only plain ones count, never one with a name, an owner or anything else of its own written on it. */
public final class Pack {
    private Pack() {
    }

    public static Item item(String id) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
    }

    static boolean plain(ItemStack stack, Item item) {
        return !stack.m_41619_() && stack.m_41720_() == item && stack.m_41783_() == null;
    }

    public static int count(Inventory pack, String id) {
        Item item = item(id);
        int n = 0;
        for (int i = 0; item != null && i < pack.m_6643_(); i++) {
            n += plain(pack.m_8020_(i), item) ? pack.m_8020_(i).m_41613_() : 0;
        }
        return n;
    }

    /** {@code count} of {@code id} out of the pack; false, and nothing taken, if they are not all there. */
    public static boolean take(Inventory pack, String id, int count) {
        Item item = item(id);
        if (item == null || count(pack, id) < count) {
            return false;
        }
        int left = count;
        for (int i = 0; i < pack.m_6643_() && left > 0; i++) {
            ItemStack stack = pack.m_8020_(i);
            if (plain(stack, item)) {
                int n = Math.min(left, stack.m_41613_());
                stack.m_41774_(n);
                left -= n;
            }
        }
        return true;
    }
}
