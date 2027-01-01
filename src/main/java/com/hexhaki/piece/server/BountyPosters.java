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
import com.hexhaki.piece.wanted.BountyTally;
import com.hexhaki.piece.wanted.GullFlight;
import com.hexhaki.piece.wanted.WantedPosterItem;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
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
 * A pirate's published bounty.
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

    /** What was waiting for each player's next poster when they were last told. */
    private static final Map<UUID, Long> TOLD = WorldMemory.of(new HashMap<>());
    /** What the bounty was earned with since the last poster (the HexPiece root): a count and a worth for each kind of deed. */
    private static final String TALLY = "PosterDeeds";

    private BountyPosters() {
    }

    /** {@code worth} berries earned by {@code deed} (wanted/BountyTally), counted for the next poster. */
    static void count(CompoundTag root, String deed, long worth) {
        CompoundTag all = root.m_128469_(TALLY);
        CompoundTag one = all.m_128469_(deed);
        one.m_128405_("Count", one.m_128451_("Count") + 1);
        one.m_128356_("Worth", one.m_128454_("Worth") + worth);
        all.m_128365_(deed, one);
        root.m_128365_(TALLY, all);
    }

    /** What every deed counted for the next poster is worth in all. */
    private static long counted(CompoundTag root) {
        CompoundTag all = root.m_128469_(TALLY);
        long sum = 0L;
        for (String deed : all.m_128431_()) {
            sum += all.m_128469_(deed).m_128454_("Worth");
        }
        return sum;
    }

    static void forget(CompoundTag root) {
        root.m_128473_(TALLY);
    }

    /** What the bounty was earned with since the last poster, in words ("" nothing kept), and the count begun anew. */
    private static String deeds(CompoundTag root, long rise) {
        CompoundTag all = root.m_128469_(TALLY);
        Map<String, BountyTally.Sum> tally = new HashMap<>();
        for (String deed : all.m_128431_()) {
            CompoundTag one = all.m_128469_(deed);
            tally.put(deed, new BountyTally.Sum(one.m_128451_("Count"), one.m_128454_("Worth")));
        }
        forget(root);
        return BountyTally.told(tally, rise);
    }

    /** The berries {@code player} has earned since their last poster. */
    static long waiting(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        return root.m_128441_(POSTED) ? Math.max(0L, root.m_128454_("Renown") - root.m_128454_(POSTED)) : 0L;
    }

    /** The days until {@code player}'s next poster may come. */
    static int days(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        return root.m_128441_(POSTED_DAY) ? (int) BountyPosting.daysLeft(today(player), root.m_128454_(POSTED_DAY)) : 0;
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
            // the first check: a bounty from before there were posters is their poster's, none brought; what was earned since is new
            root.m_128356_(POSTED_DAY, today);
            root.m_128356_(POSTED, Math.max(0L, root.m_128454_("Renown") - counted(root)));
        }
        if (BountyPosting.due(today, root.m_128454_(POSTED_DAY), root.m_128454_("Renown"), root.m_128454_(POSTED))) {
            // the bounty is published every five days; the seagull and the poster come only when it lifts them to a higher rank
            if (BountyPosting.rankUp(root.m_128454_(POSTED), root.m_128454_("Renown"), CareerServer.deeds(player))) {
                post(player);
            } else {
                publish(player);
            }
        }
        // what waits for the next poster, and how long it will, as the P menu shows it beside the bounty
        long waiting = waiting(player) * 8L + days(player);
        Long told = TOLD.put(player.m_20148_(), waiting);
        if (told == null || told != waiting) {
            PieceNetwork.sendTo(player, ProfileServer.full(player, ProfileServer.of(player)));
        }
    }

    /** The new bounty published without a poster (no higher rank): the sea hears of it, and the player what it is for; no seagull. */
    static void publish(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        long bounty = root.m_128454_("Renown");
        String why = deeds(root, bounty - posted(root));
        root.m_128356_(POSTED, bounty);
        root.m_128356_(POSTED_DAY, today(player));
        ProfileServer.sync(player);
        Say.to(player, Say.Look.BOUNTY, "Bounty " + PieceRules.berries(bounty), why.isEmpty() ? "on the new posters" : why);
        NpcBarks.bounty(player); // 4.7.5: the sea's people near say so
        CareerServer.check(player);
    }

    /** A new poster published now: the world told the new bounty, the seagull sent with it. */
    public static void post(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        long bounty = root.m_128454_("Renown");
        String why = deeds(root, bounty - posted(root));
        root.m_128356_(POSTED, bounty);
        root.m_128356_(POSTED_DAY, today(player));
        ProfileServer.sync(player);
        String now = ProfileServer.of(player).title();
        Say.to(player, Say.Look.BOUNTY, "Bounty " + PieceRules.berries(bounty), now + (why.isEmpty() ? "" : ", " + why) + " \u00a77(a seagull brings the poster)");
        NpcBarks.bounty(player); // 4.7.5: the sea's people near say so
        int seed = java.util.concurrent.ThreadLocalRandom.current().nextInt();
        ItemStack poster = WantedPosterItem.of(com.hexhaki.piece.PieceItems.WANTED_POSTER.get(), player.m_36316_().getName(), now, bounty);
        FLIGHTS.put(player.m_20148_(), new Flight(player.m_9236_().m_46467_(), seed, poster));
        PieceNetwork.around(player, new S2CGull(player.m_19879_(), seed));
        CareerServer.check(player);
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
        TOLD.remove(event.getEntity().m_20148_());
        Flight flight = FLIGHTS.remove(event.getEntity().m_20148_());
        if (flight != null && event.getEntity() instanceof ServerPlayer player && player.m_9236_().m_46467_() - flight.start() < GullFlight.DROP) {
            ItemStack poster = flight.poster();
            if (!player.m_150109_().m_36054_(poster)) {
                player.m_36176_(poster, false); // a full pack: at their feet, for whoever comes by
            }
        }
    }
}
