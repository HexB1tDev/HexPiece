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
package com.hexhaki.piece.server;

import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.jewel.JewelItem;
import com.hexhaki.piece.jewel.Wear;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The jewels a player wears (jewel/Wear): one piece in each place, put on by using it, taken off in the log's Legend page (ui/LegendView). The very
 * item is kept, so one worn is one out of the pack and never two; it falls with its wearer as the pack does. Everyone who sees them is told
 * what they wear (network/S2CProfile). For show: a jewel gives nothing in a fight.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class JewelServer {
    /** In the profile's root: a compound of the items worn, by the names of their places. */
    private static final String WORN = "Jewels";
    /** Until another piece is put on (ticks). */
    private static final int AGAIN = 8;

    private JewelServer() {
    }

    /** What {@code kept} (one item a place) holds in {@code place}; empty: nothing. */
    static ItemStack at(CompoundTag kept, Wear place) {
        return kept.m_128441_(place.name()) ? ItemStack.m_41712_(kept.m_128469_(place.name())) : ItemStack.f_41583_;
    }

    /** The jewel {@code stack} is, or null. */
    static Jewel jewel(ItemStack stack) {
        return stack.m_41720_() instanceof JewelItem item ? item.jewel : null;
    }

    /** All that {@code kept} holds, as everyone is told it (Wear.pack). */
    static int packed(CompoundTag kept) {
        Jewel[] worn = new Jewel[Wear.PLACES];
        for (Wear place : Wear.values()) {
            worn[place.ordinal()] = jewel(at(kept, place));
        }
        return Wear.pack(worn);
    }

    /** The place {@code jewel} goes to over what {@code kept} holds; null: that very piece is worn already, or it is none to wear. */
    static Wear goes(CompoundTag kept, Jewel jewel) {
        if (Wear.of(jewel) == null) {
            return null;
        }
        String[] worn = new String[Wear.PLACES];
        for (Wear place : Wear.values()) {
            Jewel on = jewel(at(kept, place));
            worn[place.ordinal()] = on == null ? "" : on.name();
        }
        Wear place = Wear.goes(jewel, worn);
        return worn[place.ordinal()].equals(jewel.name()) ? null : place;
    }

    /** One of {@code stack} put into {@code place} of {@code kept}; what was there before (empty: nothing). */
    static ItemStack put(CompoundTag kept, Wear place, ItemStack stack) {
        ItemStack old = at(kept, place);
        ItemStack one = stack.m_41777_();
        one.m_41764_(1);
        kept.m_128365_(place.name(), one.m_41739_(new CompoundTag()));
        return old;
    }

    /** What {@code place} of {@code kept} held, taken out of it. */
    static ItemStack take(CompoundTag kept, Wear place) {
        ItemStack old = at(kept, place);
        kept.m_128473_(place.name());
        return old;
    }

    private static CompoundTag worn(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        if (!root.m_128441_(WORN)) {
            root.m_128365_(WORN, new CompoundTag());
        }
        return root.m_128469_(WORN);
    }

    /** What {@code player} wears (Wear.pack), for the profile. */
    static int packed(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        return root.m_128441_(WORN) ? packed(root.m_128469_(WORN)) : 0;
    }

    /** {@code player} uses the piece {@code stack} in hand: on with it, whatever was there back into the pack. */
    public static void wear(ServerPlayer player, ItemStack stack) {
        Jewel jewel = jewel(stack);
        CompoundTag kept = worn(player);
        Wear place = jewel == null || player.m_5833_() ? null : goes(kept, jewel);
        if (place == null) {
            return;
        }
        ItemStack old = put(kept, place, stack);
        stack.m_41774_(1);
        player.m_36335_().m_41524_(stack.m_41720_(), AGAIN);
        WorkshopServer.give(player, old);
        clinks(player, jewel);
        ProfileServer.sync(player);
    }

    /** The log's "Wear it": the piece called {@code name}, if {@code player} has one in the pack; nothing otherwise. */
    static void wear(ServerPlayer player, String name) {
        ItemStack stack = player.m_6084_() ? carried(player.m_150109_().f_35974_, name) : ItemStack.f_41583_;
        if (!stack.m_41619_()) {
            wear(player, stack);
        }
    }

    /** The first stack of the jewel called {@code name} in {@code pack}; empty: it holds none. */
    static ItemStack carried(List<ItemStack> pack, String name) {
        for (ItemStack stack : pack) {
            Jewel here = jewel(stack);
            if (here != null && here.name().equals(name)) {
                return stack;
            }
        }
        return ItemStack.f_41583_;
    }

    /** The log's "Take it off": {@code place}'s piece back into the pack. */
    static void off(ServerPlayer player, String place) {
        Wear from = Wear.named(place);
        ItemStack old = from == null || !player.m_6084_() ? ItemStack.f_41583_ : take(worn(player), from);
        if (!old.m_41619_()) {
            WorkshopServer.give(player, old);
            clinks(player, null);
            ProfileServer.sync(player);
        }
    }

    /** The sound of gold put on or taken off, a rare stone ringing after it. */
    static void clinks(LivingEntity wearer, Jewel jewel) {
        sound(wearer, "item.armor.equip_gold", 0.8F, 1.25F);
        if (jewel != null && jewel.rank.ordinal() >= com.hexhaki.piece.FruitRanks.Rank.RARE.ordinal()) {
            sound(wearer, "block.amethyst_block.chime", 1.0F, 1.1F + 0.15F * jewel.rank.ordinal());
        }
    }

    private static void sound(LivingEntity at, String name, float volume, float pitch) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.m_214293_("minecraft", name));
        if (sound != null) {
            at.m_9236_().m_6263_(null, at.m_20185_(), at.m_20186_() + 1.3, at.m_20189_(), sound, SoundSource.PLAYERS, volume, pitch);
        }
    }

    /** A fallen player's jewels lie where they fell, unless packs are kept. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void jewelsFall(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.m_5833_() && !player.m_9236_().m_46469_().m_46207_(GameRules.f_46133_)) {
            CompoundTag kept = worn(player);
            boolean any = false;
            for (Wear place : Wear.values()) {
                ItemStack old = take(kept, place);
                if (!old.m_41619_()) {
                    player.m_19983_(old);
                    any = true;
                }
            }
            if (any) {
                ProfileServer.sync(player);
            }
        }
    }
}
