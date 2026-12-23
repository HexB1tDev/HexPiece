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

import com.hexhaki.piece.progress.FruitShop;
import com.hexhaki.piece.progress.ProgressRules;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/**
 * The moves of their Devil Fruit a player has bought with skill points (progress/FruitShop), kept with their progress beside the fruit
 * they were bought for. They count only while that fruit is the player's: once it is gone, the points they cost are free again.
 */
public final class FruitPoints {
    /** The fruit the moves were bought for (its key), and the moves (FruitShop.write). */
    static final String FRUIT = "Fruit";
    static final String MOVES = "Moves";

    private FruitPoints() {
    }

    /** The key of the fruit whose power {@code player} has ("" none). */
    static String fruit(ServerPlayer player) {
        String held = TreasureServer.held(player);
        return held == null ? "" : held;
    }

    /** What {@code player} has bought of the fruit they have now (in op mode: all of it). */
    public static Set<String> bought(ServerPlayer player) {
        CompoundTag t = ProgressServer.tag(player);
        String fruit = fruit(player);
        if (OpMode.on(player)) {
            Set<String> all = new HashSet<>();
            for (FruitShop.Offer offer : FruitShop.offers(fruit)) {
                all.add(offer.id());
            }
            return all;
        }
        return !fruit.isEmpty() && fruit.equals(t.m_128461_(FRUIT)) ? FruitShop.read(t.m_128461_(MOVES)) : Set.of();
    }

    /** The skill points in it. */
    public static int spent(ServerPlayer player) {
        return FruitShop.spent(fruit(player), bought(player));
    }

    /** The original's mastery of {@code player}'s fruit: how much of it is open (all of it in op mode). */
    public static int mastery(ServerPlayer player) {
        return OpMode.on(player) ? 1000 : FruitShop.mastery(fruit(player), bought(player));
    }

    /** The Fruit tab's "Unlock" (network/C2SProgress.MOVE): {@code id} bought if its form is open and the points are there. */
    static boolean buy(ServerPlayer player, String id) {
        String fruit = fruit(player);
        FruitShop.Offer offer = FruitShop.offer(fruit, id);
        Set<String> bought = new HashSet<>(bought(player));
        if (offer == null || !FruitShop.refusal(fruit, offer, bought, ProgressServer.free(player)).isEmpty()) {
            return false;
        }
        bought.add(offer.id());
        keep(player, fruit, bought);
        return true;
    }

    /** Every move given back (the Fruit tab's "Take back"): the points are free again. */
    static void clear(ServerPlayer player) {
        keep(player, "", Set.of());
    }

    static void keep(ServerPlayer player, String fruit, Set<String> bought) {
        CompoundTag t = ProgressServer.tag(player);
        t.m_128359_(FRUIT, fruit);
        t.m_128359_(MOVES, FruitShop.write(bought));
    }

    /**
     * The moves given back when they no longer fit the points: a fruit lost and eaten again after its points went elsewhere, or a level
     * set lower.
     */
    static void settle(ServerPlayer player) {
        int used = LegendServer.spent(player);
        for (int s : ProgressServer.spent(player)) {
            used += s;
        }
        if (used + spent(player) > ProgressRules.points(ProgressServer.level(player)) && spent(player) > 0 && !OpMode.on(player)) {
            clear(player);
        }
    }
}
