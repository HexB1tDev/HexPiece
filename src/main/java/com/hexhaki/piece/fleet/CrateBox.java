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

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * A sunk ship's chest opened where it is: from the hand (fleet/ShipCrateItem) or by a click on one lying in the world
 * (fleet/FloatingCrate). Its provisions sit in a chest's 27 slots, strewn over them as it opens (fleet/Stowed), for as long as its menu
 * is open. The chest is spent as it opens: nothing is kept in it, and as its menu closes (closed, its user gone or dead) whatever is
 * left falls at its user's feet, once, and waits {@link #SETTLE} ticks before it can be picked up, as a thrown item does.
 */
public final class CrateBox extends SimpleContainer {
    /** A chest's slots. */
    public static final int SLOTS = 27;
    /** How long what falls out lies before it can be picked up (ticks: a thrown item's two seconds). */
    public static final int SETTLE = 40;
    private boolean spilled;

    /** A chest of {@code contents} (a chest's BlockEntityTag: "Items", each with its "Slot"). */
    public CrateBox(CompoundTag contents) {
        super(SLOTS);
        ListTag items = contents.m_128437_("Items", 10);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag one = items.m_128728_(i);
            int slot = one.m_128451_("Slot") & 255;
            if (slot < SLOTS && this.m_8020_(slot).m_41619_()) {
                this.m_6836_(slot, ItemStack.m_41712_(one));
            }
        }
    }

    /** Its menu closes: what is left falls at its user's feet. */
    @Override
    public void m_5785_(Player player) {
        this.spill(player);
    }

    /** Everything left in it, at {@code player}'s feet (once). */
    public void spill(Player player) {
        if (this.spilled) {
            return;
        }
        this.spilled = true;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = this.m_8020_(i);
            if (stack.m_41619_()) {
                continue;
            }
            this.m_6836_(i, ItemStack.f_41583_);
            ItemEntity item = ((Entity) player).m_19983_(stack);
            if (item != null) {
                item.m_32010_(SETTLE);
            }
        }
    }

    /** Whether everything left in it has fallen out. */
    public boolean spilled() {
        return this.spilled;
    }

    /** Opens {@code box} to {@code player} as a chest named {@code title}; if no menu opens, what it holds falls out at once. */
    public static void open(ServerPlayer player, CrateBox box, Component title) {
        java.util.OptionalInt id = player.m_5893_(new net.minecraft.world.SimpleMenuProvider(
            (window, inventory, who) -> net.minecraft.world.inventory.ChestMenu.m_39237_(window, inventory, box), title));
        if (id.isEmpty()) {
            box.spill(player);
        }
    }
}
