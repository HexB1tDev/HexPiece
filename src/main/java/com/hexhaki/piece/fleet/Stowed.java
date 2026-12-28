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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.treasure.Strewn;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** Things put into a chest, a barrel or a crate as treasure/Strewn has them lie. */
public final class Stowed {
    private Stowed() {
    }

    /** {@code stacks} strewn over the slots of {@code store} that are still empty. */
    public static void into(Container store, List<ItemStack> stacks, IntUnaryOperator rand) {
        List<Integer> free = new ArrayList<>();
        for (int s = 0; s < store.m_6643_(); s++) {
            if (store.m_8020_(s).m_41619_()) {
                free.add(s);
            }
        }
        for (Strewn.Pile pile : Strewn.over(counts(stacks), free.size(), rand)) {
            store.m_6836_(free.get(pile.slot()), some(stacks.get(pile.of()), pile.count()));
        }
    }

    /** A crate's {@code contents} (a chest's BlockEntityTag) strewn over its slots as it is opened. */
    static CompoundTag strewn(CompoundTag contents, IntUnaryOperator rand) {
        ListTag was = contents.m_128437_("Items", 10);
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < was.size(); i++) {
            ItemStack one = ItemStack.m_41712_(was.m_128728_(i));
            if (!one.m_41619_()) {
                stacks.add(one);
            }
        }
        ListTag items = new ListTag();
        for (Strewn.Pile pile : Strewn.over(counts(stacks), CrateBox.SLOTS, rand)) {
            CompoundTag one = some(stacks.get(pile.of()), pile.count()).m_41739_(new CompoundTag());
            one.m_128344_("Slot", (byte) pile.slot());
            items.add(one);
        }
        CompoundTag tag = new CompoundTag();
        tag.m_128365_("Items", items);
        return tag;
    }

    private static int[] counts(List<ItemStack> stacks) {
        return stacks.stream().mapToInt(ItemStack::m_41613_).toArray();
    }

    private static ItemStack some(ItemStack of, int count) {
        ItemStack out = of.m_41777_();
        out.m_41764_(count);
        return out;
    }
}
