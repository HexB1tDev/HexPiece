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
import com.hexhaki.piece.cosy.CosyBed;
import com.hexhaki.piece.family.ChildLines;
import com.hexhaki.piece.family.ShipLife;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetServer;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.PathPace;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BedBlock;

/**
 * The children's beds. A child sleeps in a single bed, one with no other bed at its side (two side by side are a couple's): it takes the
 * nearest free one, the first time as soon as it is born, and keeps it for its own, no two children the same. Every evening it goes there by
 * itself and sleeps till the morning; a baby, who cannot walk, is tucked in. On land here, aboard a ship lying at anchor in fleet/DeckHome.
 */
public final class ChildBeds {
    /** How far off a bed may be (blocks; up and down), and how long the way there may take before it is simply in it (ticks). */
    static final int REACH = 28;
    static final int REACH_UP = 7;
    static final int WAY = 500;
    /** So near the bed it climbs into it (blocks). */
    static final double INTO = 1.7;
    /** Until it looks for a bed again, having found none (ticks). */
    static final int AGAIN = 300;
    /** One told to follow goes to bed only with its parent this near it (blocks). */
    static final double NEAR = 24.0;
    /** How long a newborn sleeps, and a little one put to bed by day (ticks). */
    static final int NEWBORN = 3600;
    static final int NAP = 2400;

    /** On the way to bed: where it is, since when. */
    private record Way(BlockPos at, long began) {
    }

    private static final Map<UUID, Way> WAYS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> LATER = WorldMemory.of(new HashMap<>());

    private ChildBeds() {
    }

    /** Whether it is time for {@code child} to sleep: the night, or a nap it was put to. */
    public static boolean sleepy(Child child, ServerLevel level, long now) {
        return ShipLife.night(level.m_46468_(), child.seed(), true) || child.napping(now);
    }

    /** Each tick with nothing more pressing: true while it sleeps in a bed of blocks, or is on the way to one. */
    public static boolean tick(Child child, ServerPlayer parent, ServerLevel level, long now) {
        if (Decks.aboard(child) != null || child.m_20159_()) {
            WAYS.remove(child.m_20148_());
            return false; // (her decks' own: fleet/DeckHome)
        }
        if (child.m_5803_()) {
            child.m_21573_().m_26573_();
            if (sleepy(child, level, now)) {
                return true;
            }
            child.m_5796_();
            says(child, ChildLines.When.AWAKE);
            return false;
        }
        Way way = WAYS.get(child.m_20148_());
        if (!ShipLife.night(level.m_46468_(), child.seed(), true) || ShipFamily.talking(child, now)) {
            if (way != null) {
                WAYS.remove(child.m_20148_());
            }
            return false;
        }
        if (way == null) {
            if (!PathPace.beat(now, child, 20) || now < LATER.getOrDefault(child.m_20148_(), 0L)) {
                return false;
            }
            BlockPos at = find(child, level, child.m_20183_());
            if (at == null || away(child, parent, at)) {
                LATER.put(child.m_20148_(), now + AGAIN);
                return false;
            }
            way = new Way(at, now);
            WAYS.put(child.m_20148_(), way);
            says(child, ChildLines.When.SLEEPY);
        }
        if (!single(level, way.at()) || away(child, parent, way.at())) {
            WAYS.remove(child.m_20148_());
            return false;
        }
        double dx = way.at().m_123341_() + 0.5 - child.m_20185_();
        double dz = way.at().m_123343_() + 0.5 - child.m_20189_();
        boolean there = dx * dx + dz * dz < INTO * INTO && Math.abs(way.at().m_123342_() + 0.5 - child.m_20186_()) < 1.6;
        if (there || !child.age().walks() || now - way.began() > WAY) {
            lay(child, way.at());
            return true;
        }
        if (child.m_21573_().m_26571_() || now % 20 == 0) {
            child.m_21573_().m_26519_(way.at().m_123341_() + 0.5, way.at().m_123342_(), way.at().m_123343_() + 0.5, 0.95);
        }
        return true;
    }

    /** Whether it keeps by a parent who is too far from its bed to be left. */
    private static boolean away(Child child, ServerPlayer parent, BlockPos bed) {
        return child.following() && parent != null && off(parent, bed) > NEAR;
    }

    /** How far {@code body} is from the block at {@code at} (blocks). */
    static double off(net.minecraft.world.entity.Entity body, BlockPos at) {
        double dx = at.m_123341_() + 0.5 - body.m_20185_();
        double dy = at.m_123342_() + 0.5 - body.m_20186_();
        double dz = at.m_123343_() + 0.5 - body.m_20189_();
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Asleep in the bed whose head end is at {@code at}, from now on its own if it is a single one. */
    static void lay(Child child, BlockPos at) {
        WAYS.remove(child.m_20148_());
        child.m_21573_().m_26573_();
        if (child.m_9236_() instanceof ServerLevel level && single(level, at)) {
            child.bed(new int[] {at.m_123341_(), at.m_123342_(), at.m_123343_()});
        }
        child.m_5802_(at);
        child.m_20334_(0.0, 0.0, 0.0);
    }

    /** The bed {@code child} sleeps in, looked for about {@code from}: its own while it stands and is free, else the nearest single one that is no other child's; null none. */
    static BlockPos find(Child child, ServerLevel level, BlockPos from) {
        int[] own = child.bed();
        if (own != null) {
            BlockPos at = new BlockPos(own[0], own[1], own[2]);
            if (near(at, from) && single(level, at)) {
                return at;
            }
        }
        List<Child> others = level.m_6443_(Child.class, child.m_20191_().m_82400_(REACH * 2.0), c -> c != child && c.bed() != null);
        double least = Double.MAX_VALUE;
        BlockPos best = null;
        for (int x = -REACH; x <= REACH; x++) {
            for (int z = -REACH; z <= REACH; z++) {
                if (!Loaded.at(level, from.m_7918_(x, 0, z))) {
                    continue; // (nothing is loaded for it)
                }
                for (int y = -REACH_UP; y <= REACH_UP; y++) {
                    double off = x * x + 4.0 * y * y + z * z;
                    if (off >= least) {
                        continue;
                    }
                    BlockPos at = from.m_7918_(x, y, z);
                    if (single(level, at) && !claimed(others, at)) {
                        least = off;
                        best = at;
                    }
                }
            }
        }
        return best;
    }

    private static boolean near(BlockPos at, BlockPos from) {
        return Math.abs(at.m_123341_() - from.m_123341_()) <= REACH && Math.abs(at.m_123343_() - from.m_123343_()) <= REACH
            && Math.abs(at.m_123342_() - from.m_123342_()) <= REACH_UP;
    }

    private static boolean claimed(List<Child> others, BlockPos at) {
        for (Child other : others) {
            int[] own = other.bed();
            if (own != null && own[0] == at.m_123341_() && own[1] == at.m_123342_() && own[2] == at.m_123343_()) {
                return true;
            }
        }
        return false;
    }

    /** Whether the head end of a free bed is at {@code head} with no other bed beside either half of it. */
    static boolean single(ServerLevel level, BlockPos head) {
        int[] way = CosyServer.head(level, head);
        if (way == null) {
            return false;
        }
        int[] side = CosyBed.right(way[0], way[1]);
        for (int along = 0; along >= -1; along--) {
            for (int across = -1; across <= 1; across += 2) {
                BlockPos by = head.m_7918_(way[0] * along + side[0] * across, 0, way[1] * along + side[1] * across);
                if (level.m_8055_(by).m_60734_() instanceof BedBlock) {
                    return false;
                }
            }
        }
        return true;
    }

    // -------------------------------------------------------------------------------------------------------- put to bed

    /** A newborn of {@code mother}'s side laid in the nearest single bed, on land or aboard; false if there is none about. */
    static boolean born(Child child, ServerLevel level, long now) {
        FleetShip ship = Decks.aboard(child);
        if (ship != null ? FleetServer.tucks(ship, child, -1) : laid(child, level)) {
            child.nap(now + NEWBORN);
            return true;
        }
        return false;
    }

    private static boolean laid(Child child, ServerLevel level) {
        BlockPos at = find(child, level, child.m_20183_());
        if (at != null) {
            lay(child, at);
        }
        return at != null;
    }

    /** A little one carried to the bed at {@code pos} (either half): laid down in it to sleep; false if somebody is in it. */
    static boolean tuck(Child child, ServerLevel level, BlockPos pos, long now) {
        net.minecraft.world.level.block.state.BlockState state = level.m_8055_(pos);
        if (!(state.m_60734_() instanceof BedBlock)) {
            return false;
        }
        net.minecraft.core.Direction way = state.m_61143_(net.minecraft.world.level.block.HorizontalDirectionalBlock.f_54117_);
        BlockPos head = state.m_61143_(BedBlock.f_49440_) == net.minecraft.world.level.block.state.properties.BedPart.HEAD ? pos
            : pos.m_7918_(way.m_122429_(), 0, way.m_122431_());
        if (CosyServer.head(level, head) == null) {
            return false;
        }
        lay(child, head);
        child.nap(now + NAP);
        says(child, ChildLines.When.SLEEPY);
        return true;
    }

    /** A word from one too small to talk (an older one goes to bed and gets up without). */
    static void says(Child child, ChildLines.When when) {
        Bubbles.say(child, ChildLines.of(child.age(), when, child.m_217043_().m_188503_(1 << 20), child.parentFemale() ? "Mom" : "Dad"));
    }
}
