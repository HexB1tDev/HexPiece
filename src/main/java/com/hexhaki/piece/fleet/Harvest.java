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

import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.family.ShipLife;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CDecor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The fruit of a ship's trees (fleet/Orchard) picked by her captain's partner: a few off a tree into a basket, and the basket to the captain if
 * they are about, else into a chest of hers (one for food before any other, never the captain's own locker). What they carry is hers
 * ({@link FleetShip#picked}) and saved with her, so that nothing is lost whatever comes between. The way there and the hands:
 * fleet/DeckHome, cosy/SoloScene.
 */
final class Harvest {
    /** The most a basket holds (fruits). */
    static final int BASKET = 12;
    /** How far off the captain may be about her to have it brought to them (blocks across, and up or down). */
    static final double NEAR = 24.0;
    static final double DECKS = 7.0;
    /** The slots of a player's pack, their belt's among them. */
    private static final int PACK = 36;

    private Harvest() {
    }

    /** Whether a tree of hers at {@code socket} has a ripe fruit. */
    static boolean ripe(FleetShip ship, String socket, long time) {
        return Orchard.fruit(ship.furniture.get(socket)) != null && Orchard.ripe(ship.mark(socket), time) > 0;
    }

    /** Whether any tree of hers has. */
    static boolean ripe(FleetShip ship, long time) {
        for (String socket : ship.furniture.keySet()) {
            if (ripe(ship, socket, time)) {
                return true;
            }
        }
        return false;
    }

    /** How many fruits {@code mob} carries. */
    static int carries(FleetShip ship, Mob mob) {
        int many = 0;
        for (ItemStack stack : ship.picked.getOrDefault(mob.m_20148_(), List.of())) {
            many += stack.m_41613_();
        }
        return many;
    }

    /** What is ripe on her tree at {@code socket}, {@code most} of it, into {@code mob}'s basket, as much as that holds. */
    static void pluck(FleetShip ship, Mob mob, String socket, long time, int most) {
        String fruit = Orchard.fruit(ship.furniture.get(socket));
        Item item = fruit == null ? null : PieceItems.fruit(fruit);
        int mark = ship.mark(socket);
        int many = Math.min(Math.min(most, Orchard.ripe(mark, time)), BASKET - carries(ship, mob));
        if (item == null || many <= 0) {
            return; // (picked by somebody else on the way)
        }
        ship.mark(socket, Orchard.pick(mark, time, many));
        add(ship.picked.computeIfAbsent(mob.m_20148_(), k -> new ArrayList<>()), new ItemStack(item, many));
        PieceNetwork.around(ship, new S2CDecor(ship.m_19879_(), socket, Decor.ORCHARD.ordinal(), many, mob.m_19879_(), ""));
    }

    private static void add(List<ItemStack> to, ItemStack stack) {
        for (ItemStack there : to) {
            if (ItemStack.m_150942_(there, stack)) {
                there.m_41769_(stack.m_41613_());
                return;
            }
        }
        to.add(stack);
    }

    /** Her captain, if they are about her with their hands free for it and room for what {@code mob} carries; else null. */
    static ServerPlayer captain(FleetShip ship, Mob mob, ServerLevel level) {
        if (ship.owner == null || !(level.m_46003_(ship.owner) instanceof ServerPlayer captain) || Decks.aboard(captain) != ship || !waits(captain)) {
            return null;
        }
        double dx = captain.m_20185_() - mob.m_20185_();
        double dz = captain.m_20189_() - mob.m_20189_();
        if (dx * dx + dz * dz > NEAR * NEAR || Math.abs(captain.m_20186_() - mob.m_20186_()) > DECKS) {
            return null;
        }
        for (ItemStack stack : ship.picked.getOrDefault(mob.m_20148_(), List.of())) {
            if (!room(captain, stack)) {
                return null;
            }
        }
        return captain;
    }

    private static boolean room(Player player, ItemStack stack) {
        for (int i = 0; i < PACK; i++) {
            ItemStack there = player.m_150109_().m_8020_(i);
            if (there.m_41619_() || ItemStack.m_150942_(there, stack) && there.m_41613_() < there.m_41741_()) {
                return true;
            }
        }
        return false;
    }

    /** Whether {@code player} can be handed something: on their feet, awake, nobody in their arms. */
    static boolean waits(Player player) {
        return player.m_6084_() && !player.m_5833_() && !player.m_5803_() && !player.m_20159_()
            && !com.hexhaki.piece.server.CarryServer.carrying(player);
    }

    /** What {@code mob} carries into {@code captain}'s pack; what finds no room there stays in the basket. Whether anything was handed over. */
    static boolean hand(FleetShip ship, Mob mob, ServerPlayer captain) {
        List<ItemStack> load = ship.picked.get(mob.m_20148_());
        if (load == null) {
            return false;
        }
        boolean any = false;
        for (Iterator<ItemStack> it = load.iterator(); it.hasNext();) {
            ItemStack stack = it.next();
            int had = stack.m_41613_();
            boolean all = captain.m_150109_().m_36054_(stack);
            any |= all || stack.m_41613_() < had;
            if (all || stack.m_41619_()) {
                it.remove();
            }
        }
        if (load.isEmpty()) {
            ship.picked.remove(mob.m_20148_());
        }
        return any;
    }

    /** Her chests that have room for some of what {@code mob} carries, those for food first. */
    static List<String> chests(FleetShip ship, Mob mob) {
        List<ItemStack> load = ship.picked.getOrDefault(mob.m_20148_(), List.of());
        List<String> food = new ArrayList<>();
        List<String> other = new ArrayList<>();
        for (Map.Entry<String, String> e : ship.furniture.entrySet()) {
            Dockyard.Piece p = Dockyard.piece(e.getValue());
            if (p == null || !p.behavior().endsWith("_storage") || Dockyard.PRIVATE.equals(p.behavior()) || !takes(ship.locker(e.getKey()), load)) {
                continue;
            }
            (Dockyard.FOOD.equals(p.behavior()) ? food : other).add(e.getKey());
        }
        food.addAll(other);
        return food;
    }

    private static boolean takes(Locker box, List<ItemStack> load) {
        if (box == null) {
            return false;
        }
        for (int i = 0; i < box.m_6643_(); i++) {
            ItemStack there = box.m_8020_(i);
            if (there.m_41619_()) {
                return true;
            }
            for (ItemStack stack : load) {
                if (ItemStack.m_150942_(there, stack) && there.m_41613_() < there.m_41741_()) {
                    return true;
                }
            }
        }
        return false;
    }

    /** What {@code mob} carries into her chest at {@code socket}; what finds no room there stays in the basket. */
    static void store(FleetShip ship, Mob mob, String socket) {
        List<ItemStack> load = ship.picked.get(mob.m_20148_());
        Locker box = ship.locker(socket);
        if (load == null || box == null) {
            return;
        }
        load.removeIf(stack -> into(box, stack));
        if (load.isEmpty()) {
            ship.picked.remove(mob.m_20148_());
        }
    }

    /** {@code stack} into {@code box}, onto its like first; whether all of it went in. */
    private static boolean into(Locker box, ItemStack stack) {
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < box.m_6643_() && !stack.m_41619_(); i++) {
                ItemStack there = box.m_8020_(i);
                if (pass == 0 && !there.m_41619_() && ItemStack.m_150942_(there, stack)) {
                    int more = Math.min(stack.m_41613_(), there.m_41741_() - there.m_41613_());
                    if (more > 0) {
                        there.m_41769_(more);
                        stack.m_41774_(more);
                        box.m_6836_(i, there); // (the chest saved with it)
                    }
                } else if (pass == 1 && there.m_41619_()) {
                    box.m_6836_(i, stack.m_41777_());
                    stack.m_41764_(0);
                }
            }
        }
        return stack.m_41619_();
    }

    /** What is in a basket nobody is about with any more (called away, gone, no room anywhere): into a chest of hers, else to her owner. */
    static void lost(FleetShip ship, ServerLevel level) {
        if (ship.picked.isEmpty()) {
            return;
        }
        for (UUID who : new ArrayList<>(ship.picked.keySet())) {
            Entity e = level.m_8791_(who);
            if (e instanceof Mob mob && mob.m_6084_() && Decks.aboard(mob) == ship && Decks.state(mob).home != null
                && Decks.state(mob).home.doing == ShipLife.Doing.PICK) {
                continue;
            }
            List<ItemStack> load = ship.picked.remove(who);
            for (Map.Entry<String, String> piece : ship.furniture.entrySet()) {
                Dockyard.Piece p = Dockyard.piece(piece.getValue());
                if (p != null && p.behavior().endsWith("_storage") && !Dockyard.PRIVATE.equals(p.behavior())) {
                    Locker box = ship.locker(piece.getKey());
                    load.removeIf(stack -> into(box, stack));
                }
            }
            ship.recovered.addAll(load);
        }
    }
}
