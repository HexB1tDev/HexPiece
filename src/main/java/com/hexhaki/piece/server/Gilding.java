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
import com.hexhaki.piece.ruin.Gilt;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.world.KeepGilt;
import com.hexhaki.piece.world.Strongholds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The finds and strongholds put up in gold, copper and coal themselves are gone through once for each, as a player comes near, and what they
 * were made to shine with becomes what only looks like it ({@link Gilt}). Only a block that stands where the sculpture was thought out in the
 * same thing is changed: whatever somebody built of gold stays gold. The vaults keep theirs; nothing in them can be broken.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Gilding {
    /** The longest it takes of one tick (nanoseconds), how often it looks for the next one, and how near a player must be (blocks). */
    private static final long A_TICK = 1_000_000L;
    private static final long LOOK = 40L;
    private static final double NEAR = 200.0;
    /** One that is not done after this long (some of its ground is far off) lets another go first (ticks). */
    private static final long PATIENCE = 1200L;

    /** One of them being gone through: its places, those left over because their ground was not there, and what stands under its key. */
    private static final class Job {
        final String key;
        final CompletableFuture<List<Gilt.Cell>> found;
        final long since;
        List<Gilt.Cell> cells;
        List<Gilt.Cell> left = new ArrayList<>();
        int at;
        long rests;

        Job(String key, CompletableFuture<List<Gilt.Cell>> found, long now) {
            this.key = key;
            this.found = found;
            this.since = now;
        }
    }

    private static final List<Job> JOB = WorldMemory.of(new ArrayList<>());
    /** Those that were given up for now, and until when. */
    private static final Map<String, Long> LATER = WorldMemory.of(new HashMap<>());

    private Gilding() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        try {
            if (JOB.isEmpty()) {
                if (now % LOOK == 17L) {
                    next(level, now);
                }
            } else if (step(level, JOB.get(0), now)) {
                JOB.clear();
            }
        } catch (RuntimeException failure) {
            JOB.clear();
            Guard.failed(failure, "Gilding: gold that is only to look like it");
        }
    }

    /** The next that stands near a player and has not been gone through. */
    private static void next(ServerLevel level, long now) {
        for (ServerPlayer p : level.m_6907_()) {
            for (RuinServer.Standing s : RuinServer.standing(level, p.m_20185_(), p.m_20189_(), NEAR)) {
                String key = RuinServer.key(s.island(), s.site().find);
                if (!s.site().find.vault() && waits(level, key, now)) {
                    OldWorld.Site site = s.site();
                    JOB.add(new Job(key, RuinServer.aside(() -> Gilt.cells(site), "a find's gold"), now));
                    return;
                }
            }
            for (Strongholds.Site site : Strongholds.of(level.m_7328_()).values()) {
                if (keep(level, p, site, "keep ", WarlordServer.saved(level).floor.get(site.keep()), now)) {
                    return;
                }
            }
            for (Strongholds.Site site : Strongholds.left(level.m_7328_()).values()) {
                if (keep(level, p, site, "left ", WarlordServer.saved(level).leftFloor.get(site.keep()), now)) {
                    return;
                }
            }
        }
    }

    /** Whether the stronghold {@code site}, its floor at {@code floor} (null: not known yet), is the next. */
    private static boolean keep(ServerLevel level, ServerPlayer p, Strongholds.Site site, String as, Integer floor, long now) {
        String key = as + site.keep().key;
        if (floor == null || !KeepGilt.keeps().contains(site.keep()) || Math.hypot(site.x() - p.m_20185_(), site.z() - p.m_20189_()) >= NEAR || !waits(level, key, now)) {
            return false;
        }
        JOB.add(new Job(key, CompletableFuture.completedFuture(KeepGilt.of(site, floor)), now));
        return true;
    }

    private static boolean waits(ServerLevel level, String key, long now) {
        Long until = LATER.get(key);
        return (until == null || now >= until) && !RuinServer.gilt(level, key);
    }

    /** Whether {@code job} is over, done or put off. */
    private static boolean step(ServerLevel level, Job job, long now) {
        if (!job.found.isDone() || now < job.rests) {
            return false;
        }
        if (job.cells == null) {
            job.cells = job.found.join();
            if (job.cells == null) {
                LATER.put(job.key, now + PATIENCE);
                return true;
            }
        }
        long until = System.nanoTime() + A_TICK;
        LandPlot plot = new LandPlot(level);
        while (job.at < job.cells.size()) {
            Gilt.Cell c = job.cells.get(job.at++);
            if (!plot.known(c.x(), c.z())) {
                job.left.add(c);
            } else {
                String is = ForgeRegistries.BLOCKS.getKey(level.m_8055_(new BlockPos(c.x(), c.y(), c.z())).m_60734_()).toString();
                String to = Gilt.instead(is, c.state());
                if (to != null) {
                    plot.set(c.x(), c.y(), c.z(), RuinServer.state(to));
                }
            }
            if ((job.at & 15) == 0 && System.nanoTime() >= until) {
                return false;
            }
        }
        if (job.left.isEmpty()) {
            RuinServer.gilded(level, job.key);
            LATER.remove(job.key);
            return true;
        }
        job.cells = job.left;
        job.left = new ArrayList<>();
        job.at = 0;
        job.rests = now + LOOK;
        if (now - job.since > PATIENCE) {
            LATER.put(job.key, now + PATIENCE);
            return true;
        }
        return false;
    }
}
