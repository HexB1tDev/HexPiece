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

import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.fleet.Workshop;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CWorkshop;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 6.6.3: each player's workshop queue (fleet/Workshop's rules), kept with the player's own data so it survives a log out and a death: what
 * the shipwright's menu makes is paid for at once and worked on a piece at a time while the player plays on, menu open or not, and put
 * into the pack (at the player's feet when it is full) when it is done. A piece taken out of the queue gives back the very items it was
 * paid with. A creative player's pieces are made at once and cost nothing, as before.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WorkshopServer {
    private WorkshopServer() {
    }

    static final String KEY = "Workshop";

    /** The queue as kept: a compound of "N" pieces, "J0", "J1", ... each a piece (its kind, id, total and left ticks, what paid it). */
    static List<CompoundTag> read(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        List<CompoundTag> out = new ArrayList<>();
        if (root.m_128441_(KEY)) {
            CompoundTag q = root.m_128469_(KEY);
            int n = Math.max(0, Math.min(Workshop.MOST, q.m_128451_("N")));
            for (int i = 0; i < n; i++) {
                out.add(q.m_128469_("J" + i));
            }
        }
        return out;
    }

    static void write(ServerPlayer player, List<CompoundTag> jobs) {
        CompoundTag q = new CompoundTag();
        q.m_128405_("N", jobs.size());
        for (int i = 0; i < jobs.size(); i++) {
            q.m_128365_("J" + i, jobs.get(i));
        }
        ProfileServer.root(player).m_128365_(KEY, q);
    }

    /** The queue as the rules see it. */
    public static List<Workshop.Job> jobs(ServerPlayer player) {
        List<Workshop.Job> out = new ArrayList<>();
        for (CompoundTag t : read(player)) {
            out.add(new Workshop.Job(t.m_128451_("Kind"), t.m_128461_("Id"), t.m_128451_("Total"), t.m_128451_("Left")));
        }
        return out;
    }

    /**
     * A piece put into the queue (true), its materials taken from the inventory now; false (and nothing taken) if the queue is full or
     * a material is missing. Creative: made at once, free.
     */
    public static boolean start(ServerPlayer player, int kind, String id) {
        if (!Workshop.known(kind, id)) {
            return false;
        }
        List<Shipwright.Part> cost = Workshop.cost(kind, id);
        if (cost.isEmpty()) {
            return false;
        }
        if (player.m_150110_().f_35937_) {
            deliver(player, kind, id);
            return true;
        }
        List<CompoundTag> q = read(player);
        if (q.size() >= Workshop.MOST) {
            player.m_5661_(net.minecraft.network.chat.Component.m_237113_("The workshop is full: " + Workshop.MOST + " pieces at a time"), true);
            return false;
        }
        List<ItemStack> paid = take(player, cost);
        if (paid == null) {
            return false;
        }
        int ticks = Workshop.ticks(kind, cost);
        CompoundTag t = new CompoundTag();
        t.m_128405_("Kind", kind);
        t.m_128359_("Id", id);
        t.m_128405_("Total", ticks);
        t.m_128405_("Left", ticks);
        CompoundTag stacks = new CompoundTag();
        stacks.m_128405_("N", paid.size());
        for (int i = 0; i < paid.size(); i++) {
            stacks.m_128365_("S" + i, paid.get(i).m_41739_(new CompoundTag()));
        }
        t.m_128365_("Paid", stacks);
        q.add(t);
        write(player, q);
        sync(player);
        return true;
    }

    /** The piece at {@code index} taken out of the queue, its materials given back as they were paid. */
    public static void cancel(ServerPlayer player, int index) {
        List<CompoundTag> q = read(player);
        if (index < 0 || index >= q.size()) {
            return;
        }
        refund(player, q.remove(index));
        write(player, q);
        sync(player);
    }

    static void refund(ServerPlayer player, CompoundTag job) {
        CompoundTag stacks = job.m_128469_("Paid");
        int n = Math.max(0, Math.min(64, stacks.m_128451_("N")));
        for (int i = 0; i < n; i++) {
            give(player, ItemStack.m_41712_(stacks.m_128469_("S" + i)));
        }
    }

    /** Every player each tick: the first piece worked on; done, it is handed over and the next one begun. */
    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        CompoundTag root = ProfileServer.root(player);
        if (!root.m_128441_(KEY) || root.m_128469_(KEY).m_128451_("N") <= 0) {
            return;
        }
        CompoundTag head = root.m_128469_(KEY).m_128469_("J0");
        int kind = head.m_128451_("Kind");
        String id = head.m_128461_("Id");
        int left = head.m_128451_("Left") - 1;
        if (left > 0 && Workshop.known(kind, id)) {
            head.m_128405_("Left", left);
            return;
        }
        List<CompoundTag> q = read(player);
        q.remove(0);
        write(player, q);
        if (Workshop.known(kind, id)) {
            deliver(player, kind, id);
        } else {
            refund(player, head); // (a piece this version no longer makes: its materials given back)
        }
        sync(player);
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }

    /** The queue sent to its player (the menu shows it and counts it down between words). */
    public static void sync(ServerPlayer player) {
        PieceNetwork.sendTo(player, new S2CWorkshop(jobs(player)));
    }

    /** A finished piece into the pack, at the player's feet if it is full; a word over the hotbar and the shipwright's sound. */
    static void deliver(ServerPlayer player, int kind, String id) {
        Item item = switch (kind) {
            case Workshop.KIT -> ShipyardServer.kitItem(id);
            case Workshop.CARVING -> com.hexhaki.piece.PieceItems.figurehead(id);
            default -> com.hexhaki.piece.PieceItems.furniture(id);
        };
        if (item == null) {
            return;
        }
        give(player, new ItemStack(item, 1));
        player.m_5661_(net.minecraft.network.chat.Component.m_237113_(Workshop.name(kind, id) + " is ready: it is in your pack"), true);
        com.hexhaki.piece.fleet.FleetSounds.at(player.m_9236_(), player.m_20185_(), player.m_20186_(), player.m_20189_(),
            com.hexhaki.piece.fleet.FleetSounds.REPAIR, 0.8F, 1.25F);
    }

    static void give(ServerPlayer player, ItemStack stack) {
        if (stack.m_41619_()) {
            return;
        }
        if (!player.m_150109_().m_36054_(stack)) {
            player.m_36176_(stack, false);
        }
    }

    /**
     * {@code cost} taken from the inventory, returned as the stacks taken (copies, so a cancel gives back the same planks, the same
     * wool); null, and nothing taken, if anything is missing.
     */
    static List<ItemStack> take(ServerPlayer player, List<Shipwright.Part> cost) {
        Inventory inv = player.m_150109_();
        for (Shipwright.Part part : cost) {
            if (ShipyardServer.count(inv, part.material()) < part.count()) {
                player.m_5661_(net.minecraft.network.chat.Component.m_237113_("Missing "
                    + Shipwright.materialName(part.material(), part.count() - ShipyardServer.count(inv, part.material()))), true);
                return null;
            }
        }
        List<ItemStack> paid = new ArrayList<>();
        for (Shipwright.Part part : cost) {
            int left = part.count();
            for (int i = 0; i < inv.m_6643_() && left > 0; i++) {
                ItemStack stack = inv.m_8020_(i);
                if (ShipyardServer.matches(stack, part.material())) {
                    int n = Math.min(left, stack.m_41613_());
                    ItemStack copy = stack.m_41777_();
                    copy.m_41764_(n);
                    paid.add(copy);
                    stack.m_41774_(n);
                    left -= n;
                }
            }
        }
        return paid;
    }
}
