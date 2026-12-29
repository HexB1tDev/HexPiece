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

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.chore.Shelf;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.Dockyard;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Locker;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The chests a player's husband or wife may put their hands in: aboard, those of the player's own ship but for the captain's locker; ashore, the plain chests
 * and barrels near them that are the player's. A chest is whoever's set it down; one from before anybody took note is the first player's to open it, and until then
 * nobody's. One that is part of a machine (a hopper or a comparator at it), one of a ruin's that everybody finds something in, and one whose treasure still lies
 * in it unseen are left alone.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Stores {
    private static final String OWNER = "HexPieceOwner";
    /** How far about them ashore (blocks across, and up or down), and how many chests at the most. */
    static final double ROUND = 12.0;
    static final int FLOORS = 5;
    static final int MOST = 40;

    /** One of them: what is in it, where it stands (ashore), which piece of hers it is (aboard), and what it is meant for, if for anything. */
    record Box(Container in, BlockPos at, String socket, Shelf meant) {
    }

    private Stores() {
    }

    /** Those {@code npc} may go to for {@code player}, the nearest first. */
    static List<Box> near(LivingEntity npc, ServerPlayer player, ServerLevel level) {
        FleetShip ship = Decks.aboard(npc);
        return ship == null ? ashore(npc, player, level) : player.m_20148_().equals(ship.owner) && !ship.natural ? aboard(npc, ship) : List.of();
    }

    private static List<Box> aboard(LivingEntity npc, FleetShip ship) {
        List<Box> out = new ArrayList<>();
        Map<Box, Double> far = new java.util.IdentityHashMap<>();
        for (Map.Entry<String, String> e : ship.furniture.entrySet()) {
            Dockyard.Piece p = Dockyard.piece(e.getValue());
            Locker box = p == null || !p.behavior().endsWith("_storage") || Dockyard.PRIVATE.equals(p.behavior()) ? null : ship.locker(e.getKey());
            double[] w = box == null ? null : ship.pieceWorld(e.getKey());
            if (w == null) {
                continue;
            }
            Box one = new Box(box, null, e.getKey(), Dockyard.FOOD.equals(p.behavior()) ? Shelf.FOOD : Dockyard.STORES.equals(p.behavior()) ? Shelf.SHIP : null);
            far.put(one, npc.m_20275_(w[0], w[1], w[2]));
            out.add(one);
        }
        out.sort(Comparator.comparingDouble(far::get));
        return out.size() > MOST ? out.subList(0, MOST) : out;
    }

    private static List<Box> ashore(LivingEntity npc, ServerPlayer player, ServerLevel level) {
        List<BlockPos> found = new ArrayList<>();
        BlockPos here = npc.m_20183_();
        int reach = (int) ROUND;
        for (int cx = here.m_123341_() - reach >> 4; cx <= here.m_123341_() + reach >> 4; cx++) {
            for (int cz = here.m_123343_() - reach >> 4; cz <= here.m_123343_() + reach >> 4; cz++) {
                LevelChunk chunk = level.m_7726_().m_7131_(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockPos at : chunk.m_62954_().keySet()) {
                    if (Math.abs(at.m_123342_() - here.m_123342_()) <= FLOORS && Math.hypot(at.m_123341_() - here.m_123341_(), at.m_123343_() - here.m_123343_()) <= ROUND
                        && stores(level.m_8055_(at).m_60734_())) {
                        found.add(at);
                    }
                }
            }
        }
        found.sort(Comparator.<BlockPos>comparingDouble(at -> npc.m_20275_(at.m_123341_() + 0.5, at.m_123342_(), at.m_123343_() + 0.5)).thenComparing(BlockPos::m_121878_));
        List<Box> out = new ArrayList<>();
        Set<BlockPos> had = new HashSet<>();
        String who = player.m_20148_().toString();
        for (BlockPos at : found) {
            if (out.size() >= MOST || !had.add(at)) {
                continue;
            }
            Container in = whole(level, at);
            BlockPos other = in instanceof CompoundContainer two ? half(level, at, two) : null;
            if (other != null) {
                had.add(other);
            }
            if (in != null && may(level, at, who) && (other == null || may(level, other, who)) && (owned(level, at, who) || other != null && owned(level, other, who))) {
                out.add(new Box(in, at, null, null));
            }
        }
        return out;
    }

    private static boolean stores(Block block) {
        return block == RuinServer.state("minecraft:chest").m_60734_() || block == RuinServer.state("minecraft:barrel").m_60734_();
    }

    /** All that opens with the block at {@code at}: both halves of a double chest. */
    private static Container whole(ServerLevel level, BlockPos at) {
        BlockState is = level.m_8055_(at);
        if (is.m_60734_() instanceof ChestBlock chest) {
            return ChestBlock.m_51511_(chest, is, level, at, true);
        }
        return level.m_7702_(at) instanceof Container in ? in : null;
    }

    private static BlockPos half(ServerLevel level, BlockPos at, CompoundContainer two) {
        for (Direction way : Direction.values()) {
            BlockPos by = at.m_7918_(way.m_122429_(), way.m_122430_(), way.m_122431_());
            if (Loaded.at(level, by) && level.m_7702_(by) instanceof Container in && two.m_18927_(in)) {
                return by;
            }
        }
        return null;
    }

    /** Whether {@code who} may have hands in the block at {@code at}: not somebody else's, no machine's, no ruin's, its treasure not still to be found. */
    private static boolean may(ServerLevel level, BlockPos at, String who) {
        BlockEntity store = level.m_7702_(at);
        if (store == null) {
            return false;
        }
        String owner = store.getPersistentData().m_128461_(OWNER);
        if (!owner.isEmpty() && !owner.equals(who) || RuinChests.everyones(store) || unseen(store)) {
            return false;
        }
        for (Direction way : Direction.values()) {
            BlockPos by = at.m_7918_(way.m_122429_(), way.m_122430_(), way.m_122431_());
            Block beside = Loaded.at(level, by) ? level.m_8055_(by).m_60734_() : null;
            if (beside == RuinServer.state("minecraft:hopper").m_60734_() || beside == RuinServer.state("minecraft:comparator").m_60734_()) {
                return false;
            }
        }
        return true;
    }

    private static boolean owned(ServerLevel level, BlockPos at, String who) {
        BlockEntity store = level.m_7702_(at);
        return store != null && store.getPersistentData().m_128461_(OWNER).equals(who);
    }

    /** Whether nobody has opened {@code store} yet: what lies in it is not drawn before that. */
    static boolean unseen(BlockEntity store) {
        CompoundTag tag = store.m_187480_();
        return tag.m_128441_("LootTable");
    }

    // ------------------------------------------------------------------------------------------------------------- whose they are

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void placed(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getLevel() instanceof ServerLevel level && stores(level.m_8055_(event.getPos()).m_60734_())) {
            owns(level.m_7702_(event.getPos()), player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void opened(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getLevel() instanceof ServerLevel level && !player.m_5833_() && !player.m_7500_()
            && stores(level.m_8055_(event.getPos()).m_60734_())) {
            BlockEntity store = level.m_7702_(event.getPos());
            if (store != null && !RuinChests.everyones(store) && store.getPersistentData().m_128461_(OWNER).isEmpty()) {
                owns(store, player);
            }
        }
    }

    private static void owns(BlockEntity store, ServerPlayer player) {
        if (store != null) {
            store.getPersistentData().m_128359_(OWNER, player.m_20148_().toString());
            store.m_6596_();
        }
    }
}
