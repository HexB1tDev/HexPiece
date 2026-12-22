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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CGull;
import com.hexhaki.piece.wanted.BountyPosting;
import com.hexhaki.piece.wanted.GullFlight;
import com.hexhaki.piece.wanted.WantedPosterItem;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.5.2 (the owner: "Bounty Can be viewed in the P menu, however it only gets updated every 5 minecraft day cycles, when it does a
 * wanted poster is dropped from a seagull that flies over the player then disappears. (not for marines)"): a pirate's published bounty.
 * Their renown grows as they earn it ({@code Renown}); the bounty the world knows ({@link #POSTED}: the P menu, the title before their
 * name, the sea's people) is their last poster's. Every {@link BountyPosting#DAYS} Minecraft days, if it changed, a new poster is
 * published: a seagull flies over them ({@link S2CGull}, wanted/GullFlight) and lets the poster fall onto them
 * ({@link WantedPosterItem}). Marines' honor is not posted: it counts at once, as before.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BountyPosters {
    /** The published bounty and the day it was published (the HexPiece root). */
    static final String POSTED = "Posted";
    static final String POSTED_DAY = "PostedDay";
    /** Ticks between two checks of a player's poster. */
    static final int CHECK_EVERY = 100;

    record Flight(long start, int seed, ItemStack poster) {
    }

    private static final Map<UUID, Flight> FLIGHTS = WorldMemory.of(new HashMap<>());

    private BountyPosters() {
    }

    /** The bounty the world knows for a pirate's {@code root} (their last poster's; their renown before the first). */
    static long posted(CompoundTag root) {
        return root.m_128441_(POSTED) ? root.m_128454_(POSTED) : root.m_128454_("Renown");
    }

    static long today(ServerPlayer player) {
        return BountyPosting.day(player.m_9236_().m_46468_());
    }

    /** Every {@link #CHECK_EVERY} ticks: a pirate's first day kept, and a poster when one is due. */
    static void check(ServerPlayer player) {
        PieceProfile profile = ProfileServer.of(player);
        if (profile.faction() != Faction.PIRATE || !profile.chosen()) {
            return;
        }
        CompoundTag root = ProfileServer.root(player);
        long today = today(player);
        if (!root.m_128441_(POSTED_DAY)) {
            // the first check (a new pirate, or one from before 4.5.2): the bounty they have is their poster's, none brought
            root.m_128356_(POSTED_DAY, today);
            root.m_128356_(POSTED, root.m_128454_("Renown"));
            return;
        }
        if (BountyPosting.due(today, root.m_128454_(POSTED_DAY), root.m_128454_("Renown"), root.m_128454_(POSTED))) {
            // 4.6.2 (the owner: "it's only delievered if the player went up in rank"): the bounty is published every five days as
            // before; the seagull and the poster only when it lifts them to a higher rank
            if (BountyPosting.rankUp(root.m_128454_(POSTED), root.m_128454_("Renown"))) {
                post(player);
            } else {
                publish(player);
            }
        }
    }

    /** The new bounty published without a poster (no higher rank): the world told, no seagull. */
    static void publish(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        long bounty = root.m_128454_("Renown");
        root.m_128356_(POSTED, bounty);
        root.m_128356_(POSTED_DAY, today(player));
        ProfileServer.sync(player);
        player.m_5661_(Component.m_237113_("Your bounty is now " + PieceRules.berries(bounty) + " berries."), false);
        NpcBarks.bounty(player); // 4.7.5: the sea's people near say so
    }

    /** A new poster published now: the world told the new bounty, the seagull sent with it. */
    public static void post(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        long before = posted(root);
        long bounty = root.m_128454_("Renown");
        root.m_128356_(POSTED, bounty);
        root.m_128356_(POSTED_DAY, today(player));
        ProfileServer.sync(player);
        String was = PieceRules.title(Faction.PIRATE, before);
        String now = PieceRules.title(Faction.PIRATE, bounty);
        player.m_5661_(Component.m_237113_("A new wanted poster: " + PieceRules.berries(bounty) + " berries. A seagull is bringing it."), false);
        NpcBarks.bounty(player); // 4.7.5: the sea's people near say so
        if (!now.equals(was)) {
            player.m_5661_(Component.m_237113_("The world now calls you: " + now), false);
        }
        int seed = java.util.concurrent.ThreadLocalRandom.current().nextInt();
        ItemStack poster = WantedPosterItem.of(com.hexhaki.piece.PieceItems.WANTED_POSTER.get(), player.m_36316_().getName(), now, bounty);
        FLIGHTS.put(player.m_20148_(), new Flight(player.m_9236_().m_46467_(), seed, poster));
        PieceNetwork.around(player, new S2CGull(player.m_19879_(), seed));
    }

    /** Each tick of a flight: at {@link GullFlight#DROP} the poster let go over the player (under any roof), at its end forgotten. */
    static void fly(ServerPlayer player) {
        Flight flight = FLIGHTS.get(player.m_20148_());
        if (flight == null) {
            return;
        }
        long age = player.m_9236_().m_46467_() - flight.start();
        if (age == GullFlight.DROP) {
            drop(player, flight.poster());
        } else if (age > GullFlight.FLIGHT || age < 0) {
            FLIGHTS.remove(player.m_20148_());
        }
    }

    /** The poster falls from the gull's height onto the player, or from just under a roof over them. */
    static void drop(ServerPlayer player, ItemStack poster) {
        Vec3 at = player.m_20182_();
        double top = at.f_82480_ + 2.0;
        for (double dy = 2.0; dy <= GullFlight.OVER - 0.5; dy += 1.0) {
            BlockPos pos = BlockPos.m_274561_(at.f_82479_, at.f_82480_ + dy, at.f_82481_);
            if (!player.m_9236_().m_8055_(pos).m_60795_()) {
                break;
            }
            top = at.f_82480_ + dy;
        }
        ItemEntity item = player.m_19983_(poster);
        if (item != null) {
            Entity e = item;
            e.m_6034_(at.f_82479_, top, at.f_82481_);
            e.m_20256_(Vec3.f_82478_);
        }
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        fly(player);
        if (player.f_19797_ % CHECK_EVERY == 0) {
            check(player);
        }
    }

    /** Leaving before the poster fell: it is theirs all the same (in their pack). */
    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        Flight flight = FLIGHTS.remove(event.getEntity().m_20148_());
        if (flight != null && event.getEntity() instanceof ServerPlayer player && player.m_9236_().m_46467_() - flight.start() < GullFlight.DROP) {
            player.m_150109_().m_36054_(flight.poster());
        }
    }
}
