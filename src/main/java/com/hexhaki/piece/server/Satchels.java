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

import com.hexhaki.piece.Guard;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.Locker;
import com.hexhaki.piece.npc.PathPace;
import com.hexhaki.piece.npc.Wed;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The bag a player's husband or wife carries for them: three rows, opened in a talk, filled on a walk with what lies about and nobody else has a claim to. It is
 * kept with the world by who carries it and nowhere else, so that there is one of it whatever becomes of the body (server/FamilyRoll writes bodies down and
 * brings them back). Whoever dies leaves it where they fell.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Satchels {
    static final int SLOTS = 27;
    static final double REACH = 8.0;
    /** How near what they pick up lies, how long it has lain there (the player has the first pick), and how far off anybody else must be. */
    static final double PICKS = 3.5;
    static final int LAIN = 100;
    static final double OTHERS = 16.0;
    /** Nothing is picked up where another player fell: so near it, for so long (what they dropped lies there for five minutes). */
    static final double GRAVE = 16.0;
    static final long GRAVES = 6600L;

    static final class Saved extends SavedData {
        final Map<UUID, Locker> bags = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            for (String who : tag.m_128431_()) {
                try {
                    Locker bag = saved.bag(UUID.fromString(who));
                    ListTag items = tag.m_128437_(who, 10);
                    for (int k = 0; k < items.size(); k++) {
                        bag.m_6836_(Math.floorMod(items.m_128728_(k).m_128451_("Slot"), SLOTS), ItemStack.m_41712_(items.m_128728_(k)));
                    }
                } catch (IllegalArgumentException broken) {
                    Guard.failed(broken, "Satchels: a bag of nobody's");
                }
            }
            return saved;
        }

        /** {@code who}'s bag, a new one if they have none. */
        Locker bag(UUID who) {
            return this.bags.computeIfAbsent(who, k -> {
                Locker bag = new Locker(SLOTS);
                bag.m_19164_(changed -> this.m_77762_());
                return bag;
            });
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            for (Map.Entry<UUID, Locker> e : this.bags.entrySet()) {
                ListTag items = new ListTag();
                for (int k = 0; k < SLOTS; k++) {
                    ItemStack stack = e.getValue().m_8020_(k);
                    if (!stack.m_41619_()) {
                        CompoundTag one = stack.m_41739_(new CompoundTag());
                        one.m_128405_("Slot", k);
                        items.add(one);
                    }
                }
                if (!items.isEmpty()) {
                    tag.m_128365_(e.getKey().toString(), items);
                }
            }
            return tag;
        }
    }

    private record Grave(UUID who, String where, double x, double y, double z, long at) {
    }

    private static final Deque<Grave> GRAVE_LIST = WorldMemory.of(new ArrayDeque<>());

    private Satchels() {
    }

    private static Saved saved(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, "hexpiece_satchels");
    }

    /** What {@code npc} carries. */
    static Locker of(LivingEntity npc, ServerLevel level) {
        return saved(level).bag(npc.m_20148_());
    }

    /** {@code npc}'s bag opened for {@code player}: as long as they stand by each other. */
    static void open(ServerPlayer player, LivingEntity npc, String name) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        Locker bag = of(npc, level);
        bag.near = who -> npc.m_6084_() && who.m_6084_() && who.m_9236_() == npc.m_9236_() && who.m_20280_(npc) <= REACH * REACH
            && FamilyServer.partnerOf(npc).equals(who.m_20148_().toString());
        player.m_5893_(new SimpleMenuProvider((window, inventory, by) -> ChestMenu.m_39237_(window, inventory, bag), Component.m_237113_(name + "'s bag")));
    }

    /** {@code stack} into {@code bag}, onto its like first; what found no room stays in {@code stack}. */
    static void into(Locker bag, ItemStack stack) {
        for (int pass = 0; pass < 2; pass++) {
            for (int k = 0; k < bag.m_6643_() && !stack.m_41619_(); k++) {
                ItemStack there = bag.m_8020_(k);
                if (pass == 0 && !there.m_41619_() && ItemStack.m_150942_(there, stack)) {
                    int more = Math.min(stack.m_41613_(), there.m_41741_() - there.m_41613_());
                    if (more > 0) {
                        there.m_41769_(more);
                        stack.m_41774_(more);
                        bag.m_6836_(k, there);
                    }
                } else if (pass == 1 && there.m_41619_()) {
                    bag.m_6836_(k, stack.m_41777_());
                    stack.m_41764_(0);
                }
            }
        }
    }

    /** On a walk with {@code player}: what has lain near {@code npc} a while, with nobody else about who may have a claim to it. */
    static void picks(Mob npc, ServerPlayer player, ServerLevel level, long now) {
        if (!PathPace.beat(now, npc, 10) || Decks.aboard(npc) != null) {
            return;
        }
        Locker bag = null;
        for (ItemEntity item : level.m_45976_(ItemEntity.class, npc.m_20191_().m_82377_(PICKS, 2.0, PICKS))) {
            if (!item.m_6084_() || item.f_19797_ < LAIN || item.m_32063_() || item.m_19749_() != null || !loot(item.m_32055_()) || grave(item, player, level, now)) {
                continue;
            }
            if (bag == null) {
                for (ServerPlayer other : level.m_6907_()) {
                    if (other != player && other.m_20280_(npc) < OTHERS * OTHERS) {
                        return; // it may be theirs
                    }
                }
                bag = of(npc, level);
            }
            ItemStack left = item.m_32055_().m_41777_();
            int had = left.m_41613_();
            into(bag, left);
            if (left.m_41613_() < had) {
                npc.m_7938_(item, had - left.m_41613_());
                if (left.m_41619_()) {
                    item.m_146870_();
                } else {
                    item.m_32045_(left);
                }
            }
        }
    }

    /** Nobody but the player picks a Devil Fruit up, or a map to one. */
    private static boolean loot(ItemStack stack) {
        String id = String.valueOf(ForgeRegistries.ITEMS.getKey(stack.m_41720_()));
        return !stack.m_41619_() && TreasureServer.key(stack) == null && !id.contains("treasure_map");
    }

    /** Whether {@code item} lies where a player other than {@code player} fell not long ago. */
    private static boolean grave(ItemEntity item, ServerPlayer player, ServerLevel level, long now) {
        GRAVE_LIST.removeIf(g -> now - g.at > GRAVES || now < g.at);
        String where = String.valueOf(level.m_46472_().m_135782_());
        for (Grave g : GRAVE_LIST) {
            if (!g.who.equals(player.m_20148_()) && g.where.equals(where) && item.m_20275_(g.x, g.y, g.z) < GRAVE * GRAVE) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fell(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (!(dead.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (dead instanceof ServerPlayer player) {
            GRAVE_LIST.add(new Grave(player.m_20148_(), String.valueOf(level.m_46472_().m_135782_()), player.m_20185_(), player.m_20186_(), player.m_20189_(), level.m_46467_()));
            return;
        }
        if (dead instanceof Wed) {
            Saved saved = saved(level);
            Locker bag = saved.bags.remove(dead.m_20148_());
            if (bag != null) {
                bag.near = null;
                Containers.m_19002_(level, dead.m_20183_(), bag);
                saved.m_77762_();
            }
        }
    }
}
