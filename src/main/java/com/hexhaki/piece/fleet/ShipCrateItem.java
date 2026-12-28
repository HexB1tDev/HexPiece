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

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.DistExecutor;

/**
 * A sunk ship's chest of provisions as it comes out of the sea (hexhaki:fleet_crate, fleet/FloatingCrate), its provisions kept in its tag
 * as a chest's BlockEntityTag. It is never placed: a right-click opens it wherever its holder is, at sea, aboard or ashore, as a chest's
 * menu (fleet/CrateBox); the chest is spent as it opens, and whatever is not taken out falls at its holder's feet as the menu closes. Its
 * tooltip lists what it holds.
 * <p>It keeps its rank (fleet/ChestArt's, the fruits' own ranks: what it holds) in its tag; its name is in its rank's colour, its tooltip
 * opens with its rank's stars, and it is drawn as fleet/ChestArt in its rank's materials (client/fleet/ChestItemRenderer: oak, copper,
 * sapphire steel, gold, diamond).
 * <p>A chest of an earlier version keeps its tag and opens the same way; one already placed as a block stays a plain chest holding them.
 */
public final class ShipCrateItem extends Item {
    public static final String ID = "fleet_crate";
    /** Its contents' lines in its tooltip, at most. */
    static final int LINES = 8;
    /** Where its rank is kept in its tag. */
    public static final String RANK = "fleet_rank";
    /** Its name's colour by rank (the fruits' ranks' colours: white, green, blue, gold, pink). */
    static final int[] NAME = {0xFFFFFF, 0x55FF55, 0x5555FF, 0xFFAA00, 0xFF55FF};

    public ShipCrateItem() {
        super(new Item.Properties().m_41487_(1));
    }

    @Override
    public String m_5524_() {
        return "item.hexhaki." + ID;
    }

    /**
     * A right-click, wherever its holder is: on the server the chest is spent and its provisions open as a chest's menu (fleet/CrateBox),
     * what is not taken falling at its holder's feet as the menu closes.
     */
    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.m_21120_(hand);
        if (!level.f_46443_ && player instanceof ServerPlayer opener) {
            CompoundTag tag = held.m_41783_();
            CompoundTag contents = tag != null && tag.m_128441_("BlockEntityTag") ? tag.m_128469_("BlockEntityTag") : new CompoundTag();
            com.hexhaki.piece.server.TroveServer.opened(opener, contents);
            contents = Stowed.strewn(contents, level.m_213780_()::m_188503_);
            Component title = held.m_41786_();
            CrateBox box = new CrateBox(contents);
            held.m_41774_(1);
            opened(level, opener.m_20185_(), opener.m_20186_() + 0.5, opener.m_20189_());
            CrateBox.open(opener, box, title);
        } else if (level.f_46443_) {
            // the client's own copy goes too: a creative player's client sends its stacks back to the server, and a crate left whole there
            // would come back to be opened again
            held.m_41774_(1);
        }
        return InteractionResultHolder.m_19092_(held, level.f_46443_);
    }

    /** A chest's lid heard opening at a point (Minecraft's own chest's sound, by its name). */
    static void opened(Level level, double x, double y, double z) {
        level.m_6263_(null, x, y, z,
            net.minecraft.sounds.SoundEvent.m_262824_(new net.minecraft.resources.ResourceLocation("minecraft", "block.chest.open")),
            SoundSource.BLOCKS, 0.7F, 0.9F + level.m_213780_().m_188501_() * 0.1F);
    }

    /** Its name, in its rank's colour. */
    @Override
    public Component m_7626_(ItemStack stack) {
        int colour = NAME[rank(stack)];
        return Component.m_237115_(this.m_5671_(stack)).m_130938_(style -> style.m_178520_(colour));
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("§7Cargo of the sea. Right-click to open it anywhere."));
        CompoundTag tag = stack.m_41783_();
        if (tag == null || !tag.m_128441_("BlockEntityTag")) {
            return;
        }
        ListTag items = tag.m_128469_("BlockEntityTag").m_128437_("Items", 10);
        int shown = 0;
        for (int i = 0; i < items.size(); i++) {
            ItemStack one = ItemStack.m_41712_(items.m_128728_(i));
            if (one.m_41619_()) {
                continue;
            }
            if (shown == LINES) {
                lines.add(Component.m_237113_("§8and " + (items.size() - i) + " more"));
                break;
            }
            lines.add(Component.m_237113_("§8" + one.m_41613_() + " x ").m_7220_(one.m_41786_()));
            shown++;
        }
    }

    /** A chest's BlockEntityTag holding {@code stacks}, in slots spread over its rows. */
    public static CompoundTag contents(List<ItemStack> stacks) {
        ListTag items = new ListTag();
        int n = 0;
        for (ItemStack s : stacks) {
            if (s == null || s.m_41619_()) {
                continue;
            }
            CompoundTag one = s.m_41739_(new CompoundTag());
            one.m_128344_("Slot", (byte) slot(n++, stacks.size()));
            items.add(one);
        }
        CompoundTag tag = new CompoundTag();
        tag.m_128365_("Items", items);
        return tag;
    }

    /** The {@code k}th of {@code n} stacks' slot in a 27-slot chest: spread over it, never two in one. */
    public static int slot(int k, int n) {
        int count = Math.max(1, Math.min(27, n));
        return Math.min(26, (k * 27) / count + (27 / count) / 2);
    }

    /** 5.4.4: the stacks a chest item holds (its BlockEntityTag's), copies. */
    public static List<ItemStack> contents(ItemStack chest) {
        List<ItemStack> out = new java.util.ArrayList<>();
        CompoundTag tag = chest.m_41783_();
        if (tag == null || !tag.m_128441_("BlockEntityTag")) {
            return out;
        }
        ListTag items = tag.m_128469_("BlockEntityTag").m_128437_("Items", 10);
        for (int i = 0; i < items.size(); i++) {
            out.add(ItemStack.m_41712_(items.m_128728_(i)));
        }
        return out;
    }

    /** One chest of {@code rank} (fleet/ChestArt's) holding {@code contents} (a BlockEntityTag). */
    public static ItemStack stack(CompoundTag contents, int rank) {
        Item item = com.hexhaki.piece.PieceItems.SHIP_CRATE.get();
        ItemStack chest = new ItemStack(item, 1);
        CompoundTag tag = new CompoundTag();
        tag.m_128365_("BlockEntityTag", contents.m_6426_());
        tag.m_128405_(RANK, clampRank(rank));
        chest.m_41751_(tag);
        return chest;
    }

    /** A chest's rank (fleet/ChestArt's; one with none kept, a common one). */
    public static int rank(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        return tag == null ? ChestArt.COMMON : clampRank(tag.m_128451_(RANK));
    }

    /** {@code rank} within the ranks. */
    public static int clampRank(int rank) {
        return Math.max(ChestArt.COMMON, Math.min(ChestArt.MYTHICAL, rank));
    }

    /** Its renderer, on a client only (Forge calls this from the constructor there): fleet/ChestArt in its rank's colours. */
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.fleet.ChestItemRenderer.register(consumer));
    }
}
