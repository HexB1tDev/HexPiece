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

import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.ruin.Plot;
import com.hexhaki.piece.ruin.Surroundings;
import com.hexhaki.piece.siege.IslandFlag;
import com.hexhaki.piece.town.Folk;
import com.hexhaki.piece.town.OldTown;
import com.hexhaki.piece.town.TownPlan;
import com.hexhaki.piece.town.TownWork;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.VillageGround;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The town of an island that was explored before it had its new one (server/TownWorks): all of the land it is to stand on is looked over first,
 * block by block against the first town as it was made (town/OldTown). A single block set or taken there by anybody, and that town stays as it is
 * for good. Else the new one takes its place once every player is away: chunk by chunk, no more a tick than the server has to spare; whatever
 * lay in the old town's chests goes to the new one's stores, its people move into their new homes. One town at a time.
 *
 * <p>Land that was made without the town it was to have (TownWorks.Isle.bare) gets it all the same where players have put something up since:
 * their works and the land round them are left as they are, the houses that would have stood there are left out, and the rest is built. Only
 * where they take up the town's square or too many of its houses does the land stay theirs.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class TownJob {
    private static final TicketType<Integer> HELD = TicketType.m_9465_("hexpiece_town", Integer::compare, 100);
    /** How near somebody has to come to the island's town for it to be looked over; how far from its walls everybody has to be for the works to begin. */
    private static final double NEAR = 720.0;
    private static final double AWAY = 96.0;
    /** The same for a town that was never built: nothing is taken down for it, so it does not wait for everybody to be out of sight. */
    private static final double OFF = 24.0;
    /** No chunk is worked this near to a player (blocks from its middle). */
    private static final double CLOSE = 56.0;
    /** Chunks called up at a time. */
    private static final int WINDOW = 6;
    /** What has been looked over is looked over again when the works could not begin for so long; an island is asked again after so long (ticks). */
    private static final long STALE = 2400L;
    private static final long REST = 1200L;
    /** The time a tick may take before the works leave the rest to the others, what they take at least and at most (nanoseconds). */
    private static final long TICK = 36_000_000L;
    private static final long LEAST = 2_000_000L;
    private static final long MOST = 16_000_000L;
    /** How far round somebody's block, or a find of the old world, the land is left alone. */
    private static final int ROUND = 8;
    /** Nothing is built this near to a ship (blocks from her box). */
    private static final double SHIP = 5.0;
    /** Chests set on the square at most for what finds no room in the stores. */
    private static final int CHESTS = 60;
    private static final Pattern TEMPLATE = Pattern.compile("hexhaki:([a-z0-9_./-]+)");

    /** What takes longer than a tick to work out. */
    private record Made(TownPlan plan, OldTown old, List<int[]> chunks) {
    }

    private enum Phase { STARTS, PLANS, LOOKS, WAITS, LAND, WORKS, ENDS }

    private static final class Job {
        final ServerLevel level;
        final long island;
        final int[] c;
        final TownWorks.Isle isle;
        final LandPlot plot;
        Phase phase = Phase.STARTS;
        CompletableFuture<Made> making;
        Made made;
        List<int[]> left = new ArrayList<>();
        final OldTown.Found found = new OldTown.Found();
        final Set<Long> keep = new HashSet<>();
        String touched = "";
        Surroundings<BlockState> land;
        TownWork<BlockState> work;
        int[] now;
        int at;
        long since;
        /** Whoever has been told that a town is about to be built where they stand. */
        final Set<java.util.UUID> told = new HashSet<>();
        /** The works were broken off by the end of a session: what stands already is not built twice. */
        boolean again;

        Job(ServerLevel level, long island, int[] c, TownWorks.Isle isle) {
            this.level = level;
            this.island = island;
            this.c = c;
            this.isle = isle;
            this.plot = new LandPlot(level);
            this.again = isle.fate == TownWorks.Fate.WORKS;
        }
    }

    private static final List<Job> JOB = WorldMemory.of(new ArrayList<>());
    private static final Map<String, Long> BEGAN = WorldMemory.of(new java.util.HashMap<>());

    private TownJob() {
    }

    static boolean on(long island) {
        return !JOB.isEmpty() && JOB.get(0).island == island;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void begins(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            BEGAN.put("tick", System.nanoTime());
        }
    }

    /** What this tick has to spare for works in the land by now (nanoseconds): {@code least} at least, {@code most} at most. */
    static long spare(long least, long most) {
        long now = System.nanoTime();
        return Math.max(least, Math.min(most, TICK - (now - BEGAN.getOrDefault("tick", now))));
    }

    static void tick(ServerLevel level, long now) {
        if (JOB.isEmpty()) {
            if (now % 40L == 21L) {
                next(level, now);
            }
            return;
        }
        Job job = JOB.get(0);
        job.plot.fresh();
        if (!step(level, job, now, System.nanoTime() + spare(LEAST, MOST))) {
            JOB.clear();
        }
    }

    /** The town to be seen to next: one at work already, then the nearest. */
    private static void next(ServerLevel level, long now) {
        double least = Double.MAX_VALUE;
        Job best = null;
        for (ServerPlayer p : level.m_6907_()) {
            for (Map.Entry<Long, int[]> one : TownWorks.about(p.m_20185_(), p.m_20189_(), level.m_7328_(), NEAR).entrySet()) {
                TownWorks.Isle isle = TownWorks.saved(level).isles.get(one.getKey());
                if (isle == null || isle.fate != TownWorks.Fate.OLD && isle.fate != TownWorks.Fate.WILD && isle.fate != TownWorks.Fate.WORKS || isle.rests > now) {
                    continue;
                }
                double far = Math.hypot(one.getValue()[0] * 16.0 + 8.0 - p.m_20185_(), one.getValue()[1] * 16.0 + 8.0 - p.m_20189_()) - (isle.fate == TownWorks.Fate.WORKS ? 1.0E6 : 0.0);
                if (far < least) {
                    least = far;
                    best = new Job(level, one.getKey(), one.getValue(), isle);
                }
            }
        }
        if (best != null) {
            JOB.add(best);
        }
    }

    /** One tick's share of it; false: nothing more to do for now. */
    private static boolean step(ServerLevel level, Job job, long now, long until) {
        if (job.now != null) {
            hold(level, job.now[0], job.now[1], 1);
            if (!RuinServer.ready(level, job.now[0], job.now[1])) {
                job.now = null; // gone again before it was done: begun anew
            }
        }
        switch (job.phase) {
            case STARTS -> {
                hold(level, job.c[0], job.c[1], 1);
                if (RuinServer.ready(level, job.c[0], job.c[1])) {
                    List<OldTown.Piece> pieces = pieces(level, job.c);
                    List<com.hexhaki.piece.town.Growth.Plot> grown = List.copyOf(TownGrowth.grown(level, job.island));
                    job.making = RuinServer.aside(() -> make(level, job, pieces, grown), "a town looked over");
                    job.phase = Phase.PLANS;
                }
            }
            case PLANS -> {
                if (job.making.isDone()) {
                    job.made = job.making.join();
                    if (job.made == null) {
                        job.isle.rests = now + 72_000L; // reported already: not tried again and again
                        return false;
                    }
                    if (!job.again && lived(level, job) && !bare(job)) {
                        kept(level, job, "a family has its house there");
                        return false;
                    }
                    job.left = new ArrayList<>(job.made.chunks);
                    job.phase = job.again ? Phase.LAND : Phase.LOOKS;
                    if (job.phase == Phase.LAND) {
                        job.left = round(job);
                    }
                }
            }
            case LOOKS -> {
                return looks(level, job, now, until);
            }
            case WAITS -> {
                return waits(level, job, now);
            }
            case LAND -> land(level, job, until);
            case WORKS -> works(level, job, until);
            case ENDS -> {
                return ends(level, job, now);
            }
        }
        return true;
    }

    /** Whether the town was to have been made with the land and was not: whatever stands there now is built round. */
    private static boolean bare(Job job) {
        return job.isle.bare && job.made != null && job.made.old == null;
    }

    /** Whether a player's family has made a house of the town its own (where the town was never built: the house and all round it are left alone). */
    private static boolean lived(ServerLevel level, Job job) {
        for (FamilyRoll.Clan clan : FamilyRoll.saved(level.m_7654_()).clans.values()) {
            FamilyRoll.House h = clan.house;
            if (h != null && ShipBerths.level(level.m_7654_(), h.level()) == level
                && (job.made.plan.core(h.x(), h.z(), 8.0) || job.made.old != null && job.made.old.within(h.x(), h.z()))) {
                if (!bare(job)) {
                    return true;
                }
                leave(job, h.x(), h.z());
            }
        }
        return false;
    }

    private static void hold(ServerLevel level, int cx, int cz, int round) {
        level.m_7726_().m_8387_(HELD, new ChunkPos(cx, cz), round, 1);
    }

    /** The first town's pieces as the game keeps them with the chunk it began in; none: there was none. */
    private static List<OldTown.Piece> pieces(ServerLevel level, int[] c) {
        List<OldTown.Piece> out = new ArrayList<>();
        LevelChunk chunk = level.m_7726_().m_7131_(c[0], c[1]);
        for (String village : VillageGround.VILLAGES) {
            Structure structure = level.m_9598_().m_175515_(Registries.f_256944_).m_7745_(new ResourceLocation(village));
            StructureStart start = structure == null || chunk == null ? null : chunk.m_213652_(structure);
            if (start == null || !start.m_73603_()) {
                continue;
            }
            for (StructurePiece piece : start.m_73602_()) {
                if (piece instanceof PoolElementStructurePiece one) {
                    Matcher name = TEMPLATE.matcher(String.valueOf(one.m_209918_()));
                    BlockPos at = one.m_72646_();
                    if (name.find()) {
                        out.add(new OldTown.Piece(name.group(1), at.m_123341_(), at.m_123342_(), at.m_123343_(), one.m_6830_().ordinal()));
                    }
                }
            }
        }
        return out;
    }

    private static Made make(ServerLevel level, Job job, List<OldTown.Piece> pieces, List<com.hexhaki.piece.town.Growth.Plot> grown) {
        TownPlan plan = TownWorks.plan(level, job.island, job.c);
        if (plan == null) {
            return null;
        }
        OldTown old = null;
        Set<Long> chunks = new HashSet<>();
        for (int[] c : plan.chunks()) {
            chunks.add(Plot.key(c[0], c[1]));
        }
        if (!pieces.isEmpty()) {
            try {
                old = new OldTown(pieces, grown, TownJob::open, RuinServer.land(level));
            } catch (IOException failure) {
                throw new IllegalStateException("the first town's pieces cannot be read", failure);
            }
            for (int x = old.x0; x < old.x0 + old.nx; x++) {
                for (int z = old.z0; z < old.z0 + old.nz; z++) {
                    if (old.within(x, z)) {
                        chunks.add(Plot.key(x >> 4, z >> 4));
                    }
                }
            }
        }
        List<int[]> all = new ArrayList<>();
        for (long k : chunks) {
            all.add(new int[] {(int) (k >> 32), (int) k});
        }
        all.sort(Comparator.comparingDouble(c -> Math.hypot(c[0] * 16.0 + 8.0 - plan.midX, c[1] * 16.0 + 8.0 - plan.midZ)));
        return new Made(plan, old, all);
    }

    private static InputStream open(String template) {
        return TownJob.class.getResourceAsStream(template.isEmpty() ? "/data/hexhaki/old_towns.txt" : "/data/hexhaki/structures/" + template + ".nbt");
    }

    // ------------------------------------------------------------------------------------------------------------------ looked over
    /** The next chunks called up; the first of them that is there with all its people and things, or null. */
    private static int[] called(ServerLevel level, Job job, boolean alone) {
        int[] first = null;
        int n = 0;
        for (int[] c : job.left) {
            if (!alone && (close(level, c) || !ships(level, c).isEmpty())) {
                continue;
            }
            if (n++ >= WINDOW) {
                break;
            }
            hold(level, c[0], c[1], alone ? 0 : 1);
            if (first == null && RuinServer.ready(level, c[0], c[1]) && level.m_143319_(new ChunkPos(c[0], c[1]).m_45588_())) {
                boolean round = true;
                for (int k = 0; k < 9 && !alone; k++) {
                    round &= RuinServer.ready(level, c[0] + k % 3 - 1, c[1] + k / 3 - 1);
                }
                first = round ? c : null;
            }
        }
        return first;
    }

    /** The ships that lie on the chunk or right beside it. */
    private static List<FleetShip> ships(ServerLevel level, int[] c) {
        return level.m_45976_(FleetShip.class, new AABB(c[0] * 16.0 - SHIP, 0.0, c[1] * 16.0 - SHIP, c[0] * 16.0 + 16.0 + SHIP, 320.0, c[1] * 16.0 + 16.0 + SHIP));
    }

    private static boolean close(ServerLevel level, int[] c) {
        for (ServerPlayer p : level.m_6907_()) {
            if (Math.hypot(c[0] * 16.0 + 8.0 - p.m_20185_(), c[1] * 16.0 + 8.0 - p.m_20189_()) < CLOSE) {
                return true;
            }
        }
        return false;
    }

    private static boolean looks(ServerLevel level, Job job, long now, long until) {
        do {
            if (job.now == null) {
                job.now = called(level, job, true);
                job.at = 0;
                if (job.now == null) {
                    if (job.left.isEmpty()) {
                        String full = bare(job) ? TownWork.full(job.made.plan, job.keep) : "";
                        if (!full.isEmpty()) {
                            kept(level, job, full);
                            return false;
                        }
                        job.since = now;
                        job.phase = Phase.WAITS;
                    }
                    return true;
                }
                things(level, job);
            }
            for (; job.at < 256 && System.nanoTime() < until; job.at++) {
                column(level, job, job.now[0] * 16 + (job.at & 15), job.now[1] * 16 + (job.at >> 4));
            }
            if (!job.touched.isEmpty() || !job.found.untouched()) {
                kept(level, job, job.touched.isEmpty() ? String.join(", ", job.found.some) : job.touched);
                return false;
            }
            if (job.at >= 256) {
                job.left.remove(job.now);
                job.now = null;
            }
        } while (System.nanoTime() < until);
        return true;
    }

    private static void column(ServerLevel level, Job job, int x, int z) {
        OldTown old = job.made.old;
        TownPlan plan = job.made.plan;
        if (RuinServer.covers(level, x, z)) {
            leave(job, x, z);
            return;
        }
        if (old != null && old.within(x, z)) {
            old.compare(job.plot, x, z, job.found);
            if (old.off(x, z) == 0) {
                return;
            }
        } else if (!plan.core(x, z, 0.0) && !plan.by(x, z, ROUND)) {
            return;
        }
        int y = job.plot.ground(x, z);
        BlockState on = job.plot.at(x, y, z);
        if (job.plot.kind(on) == Plot.MADE) {
            foreign(job, x, y, z, job.plot.name(on));
        }
    }

    /** Somebody's: within the town nothing is touched any more; out by the road or the harbour that place is left out. */
    private static void foreign(Job job, int x, int y, int z, String name) {
        if (!bare(job) && (job.made.plan.core(x, z, 4.0) || job.made.old != null && job.made.old.within(x, z))) {
            job.touched = job.touched.isEmpty() ? name + " at " + x + " " + y + " " + z : job.touched;
        } else {
            leave(job, x, z);
        }
    }

    private static void leave(Job job, int x, int z) {
        for (int dx = -ROUND; dx <= ROUND; dx++) {
            for (int dz = -ROUND; dz <= ROUND; dz++) {
                job.keep.add(Plot.key(x + dx, z + dz));
            }
        }
    }

    /** The chests, beds and pictures of the chunk: any the first town did not have is somebody's. */
    private static void things(ServerLevel level, Job job) {
        OldTown old = job.made.old;
        LevelChunk chunk = level.m_7726_().m_7131_(job.now[0], job.now[1]);
        List<BlockPos> spawners = chunk.m_62954_().keySet().stream().filter(b -> job.plot.name(level.m_8055_(b)).equals(SPAWNER)).toList();
        for (BlockPos at : List.copyOf(chunk.m_62954_().keySet())) {
            int x = at.m_123341_();
            int y = at.m_123342_();
            int z = at.m_123343_();
            BlockState s = level.m_8055_(at);
            if (y < TownPlan.SEA - 10 || RuinServer.covers(level, x, z) || s.m_204336_(LandPlot.GROWN) || dungeon(chunk, at, spawners)) {
                continue;
            }
            if (old == null || !old.within(x, z) || !old.had(x, y, z, job.plot.name(s))) {
                foreign(job, x, y, z, job.plot.name(s));
            }
        }
        for (FleetShip ship : ships(level, job.now)) {
            AABB box = ship.m_20191_().m_82400_(SHIP); // the water she lies on is hers
            for (int x = (int) Math.floor(box.f_82288_); x <= box.f_82291_; x++) {
                for (int z = (int) Math.floor(box.f_82290_); z <= box.f_82293_; z++) {
                    job.keep.add(Plot.key(x, z));
                }
            }
        }
        for (Entity e : around(level, job.now, HangingEntity.class, ArmorStand.class)) {
            int x = (int) Math.floor(e.m_20185_());
            int y = (int) Math.floor(e.m_20186_());
            int z = (int) Math.floor(e.m_20189_());
            if (!RuinServer.covers(level, x, z) && (old == null || !old.hung(x, y, z))) {
                foreign(job, x, y, z, e instanceof ArmorStand ? "an armour stand" : "a picture");
            }
        }
    }

    private static final String SPAWNER = "minecraft:spawner";
    /** How far from its spawner a dungeon's chests stand (blocks). */
    private static final int DUNGEON = 6;

    /** Whether {@code at} is the land's own and nobody's: a chest no one has opened yet, or what a dungeon has round one of {@code spawners}. */
    private static boolean dungeon(LevelChunk chunk, BlockPos at, List<BlockPos> spawners) {
        for (BlockPos s : spawners) {
            if (Math.abs(s.m_123341_() - at.m_123341_()) <= DUNGEON && Math.abs(s.m_123342_() - at.m_123342_()) <= 2 && Math.abs(s.m_123343_() - at.m_123343_()) <= DUNGEON) {
                return true;
            }
        }
        return chunk.m_62954_().get(at).m_187480_().m_128441_("LootTable");
    }

    @SafeVarargs
    private static List<Entity> around(ServerLevel level, int[] c, Class<? extends Entity>... kinds) {
        AABB all = new AABB(c[0] * 16.0, level.m_141937_(), c[1] * 16.0, c[0] * 16.0 + 16.0, 320.0, c[1] * 16.0 + 16.0);
        List<Entity> out = new ArrayList<>();
        for (Class<? extends Entity> kind : kinds) {
            for (Entity e : level.m_45976_(kind, all)) {
                if (e.m_20185_() >= all.f_82288_ && e.m_20185_() < all.f_82291_ && e.m_20189_() >= all.f_82290_ && e.m_20189_() < all.f_82293_) {
                    out.add(e);
                }
            }
        }
        return out;
    }

    private static void kept(ServerLevel level, Job job, String why) {
        job.isle.fate = TownWorks.Fate.KEPT;
        job.isle.why = why;
        TownWorks.saved(level).m_77762_();
    }

    // ------------------------------------------------------------------------------------------------------------------ the works
    /** All is as it was made: the works begin once everybody is away from it. */
    private static boolean waits(ServerLevel level, Job job, long now) {
        for (ServerPlayer p : level.m_6907_()) {
            if (job.made.plan.core(p.m_20185_(), p.m_20189_(), bare(job) ? OFF : AWAY)) {
                if (bare(job) && job.told.add(p.m_20148_())) {
                    Say.to(p, Say.Look.NOTE, "", "The town of " + IslandServer.name(level, job.island)
                        + " is about to be built here, around whatever players have put up. It goes up as soon as everybody has walked away from its ground.");
                }
                if (now - job.since > STALE) {
                    job.isle.rests = now + REST;
                    return false; // looked over again another time
                }
                return true;
            }
        }
        String full = bare(job) ? TownWork.full(job.made.plan, job.keep) : "";
        if (!full.isEmpty()) {
            kept(level, job, full); // put up while everybody was being waited for
            return false;
        }
        job.isle.keep = job.keep.stream().mapToLong(Long::longValue).toArray();
        job.isle.done.clear();
        job.isle.fate = TownWorks.Fate.WORKS;
        TownWorks.saved(level).m_77762_();
        job.left = round(job);
        job.phase = Phase.LAND;
        return true;
    }

    /** A few chunks of the island's own land round the town: what grows there is what is to grow in it. */
    private static List<int[]> round(Job job) {
        TownPlan plan = job.made.plan;
        List<int[]> out = new ArrayList<>();
        for (int k = 0; k < 16 && out.size() < 7; k++) {
            double a = Math.PI * 2.0 * (k * 5 % 16) / 16.0;
            int x = (int) Math.round(plan.midX + Math.cos(a) * 128.0);
            int z = (int) Math.round(plan.midZ + Math.sin(a) * 128.0);
            if (plan.land().height(x, z) > TownPlan.SEA && (job.made.old == null || !job.made.old.within(x, z))) {
                out.add(new int[] {x >> 4, z >> 4});
            }
        }
        return out;
    }

    private static void land(ServerLevel level, Job job, long until) {
        OldTown old = job.made.old;
        if (job.land == null) {
            job.land = new Surroundings<>(job.plot, (x, y, z) -> false, (x, z, name) -> false, job.made.plan.seed);
        }
        while (!job.left.isEmpty() && System.nanoTime() < until) {
            int[] c = called(level, job, true);
            if (c == null) {
                return;
            }
            for (int k = 0; k < 256; k += 2) {
                int x = c[0] * 16 + (k & 15) + (k >> 4 & 1);
                int z = c[1] * 16 + (k >> 4);
                if (old == null || !old.within(x, z)) {
                    job.land.look(x, z);
                }
            }
            job.left.remove(c);
        }
        if (job.left.isEmpty()) {
            TownPlan plan = job.made.plan;
            job.work = new TownWork<>(job.plot, plan, old == null ? TownWork.Old.NONE : old, job.land, TownWorks.sky(level, job.island, plan), TownWorks.keep(job.isle));
            for (int[] c : job.made.chunks) {
                if (!job.isle.done.contains(Plot.key(c[0], c[1]))) {
                    job.left.add(c);
                }
            }
            job.phase = Phase.WORKS;
        }
    }

    private static void works(ServerLevel level, Job job, long until) {
        do {
            if (job.now == null) {
                job.now = called(level, job, false);
                job.at = 0;
                if (job.now == null) {
                    if (job.left.stream().allMatch(c -> RuinServer.ready(level, c[0], c[1]) && !close(level, c) && !ships(level, c).isEmpty())) {
                        job.phase = Phase.ENDS; // where a ship has put in meanwhile nothing more is built
                    }
                    for (int[] c : job.left) {
                        if (!close(level, c)) {
                            hold(level, c[0], c[1], 0);
                        }
                    }
                    return;
                }
                if (job.again && job.work.stands(job.now[0], job.now[1]) == 1) {
                    job.at = 256;
                } else {
                    cleared(level, job);
                }
            }
            java.util.Random random = new java.util.Random(job.made.plan.seed ^ Plot.key(job.now[0], job.now[1]) * 31L + job.at);
            for (; job.at < 256 && System.nanoTime() < until; job.at++) {
                job.work.column(job.now[0] * 16 + (job.at & 15), job.now[1] * 16 + (job.at >> 4));
                for (int[] store : job.work.stores()) {
                    TownWorks.fill(level, job.made.plan, store, random);
                }
            }
            if (job.at >= 256) {
                lifted(level, job);
                job.isle.done.add(Plot.key(job.now[0], job.now[1]));
                TownWorks.saved(level).m_77762_();
                job.left.remove(job.now);
                job.now = null;
            }
        } while (System.nanoTime() < until);
    }

    /** Before a chunk of the first town goes: what lies in its chests is kept for the new one's stores, its pictures are taken down. */
    private static void cleared(ServerLevel level, Job job) {
        OldTown old = job.made.old;
        if (old == null) {
            return;
        }
        LevelChunk chunk = level.m_7726_().m_7131_(job.now[0], job.now[1]);
        for (Map.Entry<BlockPos, net.minecraft.world.level.block.entity.BlockEntity> one : List.copyOf(chunk.m_62954_().entrySet())) {
            BlockPos at = one.getKey();
            if (!old.within(at.m_123341_(), at.m_123343_()) || !(one.getValue() instanceof Container store)) {
                continue;
            }
            boolean opened = !one.getValue().m_187480_().m_128441_("LootTable");
            for (int k = 0; k < store.m_6643_(); k++) {
                ItemStack in = store.m_8020_(k);
                if (opened && !in.m_41619_()) {
                    job.isle.items.add(in.m_41739_(new CompoundTag()));
                }
                store.m_6836_(k, ItemStack.f_41583_);
            }
        }
        for (Entity e : around(level, job.now, HangingEntity.class)) {
            if (old.within((int) Math.floor(e.m_20185_()), (int) Math.floor(e.m_20189_()))) {
                e.m_146870_();
            }
        }
        for (int k = 0; k < 256; k++) {
            int x = job.now[0] * 16 + (k & 15);
            int z = job.now[1] * 16 + (k >> 4);
            if (old.within(x, z) && old.off(x, z) > 0) {
                old.today(x, z, job.plot.ground(x, z));
            }
        }
    }

    /** Whoever and whatever stood in the chunk stands on its streets now, not within a wall. */
    private static void lifted(ServerLevel level, Job job) {
        for (Entity e : around(level, job.now, Entity.class)) {
            if (!(e instanceof ServerPlayer) && !(e instanceof HangingEntity) && !(e instanceof FleetShip) && !e.m_20159_() && !level.m_45786_(e)) {
                int[] to = street(job.made.plan, e.m_20185_(), e.m_20189_());
                e.m_6021_(to[0] + 0.5, to[1], to[2] + 0.5);
            }
        }
    }

    /** The nearest place on a street to (x, z): somebody's feet there. */
    private static int[] street(TownPlan plan, double x, double z) {
        for (int r = 0; r < 48; r++) {
            for (int k = 0; k < Math.max(1, r * 8); k++) {
                double a = Math.PI * 2.0 * k / Math.max(1, r * 8);
                int px = (int) Math.floor(x + Math.cos(a) * r);
                int pz = (int) Math.floor(z + Math.sin(a) * r);
                byte what = plan.what(px, pz);
                if ((what == TownPlan.SQUARE || what == TownPlan.STREET || what == TownPlan.LANE || what == TownPlan.ROAD) && plan.over(px, pz).isEmpty()) {
                    return new int[] {px, plan.level(px, pz) + 1, pz};
                }
            }
        }
        return new int[] {plan.midX + 8, plan.level(plan.midX + 8, plan.midZ) + 1, plan.midZ};
    }

    // ------------------------------------------------------------------------------------------------------------------ the end of it
    private static boolean ends(ServerLevel level, Job job, long now) {
        TownPlan plan = job.made.plan;
        TownWork.Keep keep = TownWorks.keep(job.isle);
        boolean moved = !job.isle.items.isEmpty();
        if (moved) {
            // the stores of the harbour first: the chunk they stand in is called up for it
            for (String what : new String[] {"WAREHOUSE", "STORE", "INN", "MAYOR"}) {
                for (TownPlan.Lot l : plan.lots) {
                    if (l.what.equals(what) && !job.isle.items.isEmpty() && !TownWork.kept(l, keep) && !stored(level, job, l)) {
                        return true;
                    }
                }
            }
        }
        rest(level, job);
        List<Folk.One> people = Folk.of(plan, keep);
        Towns.settled(level, job.island, people, now);
        TownGrowth.gone(level, job.island);
        job.isle.peopled = true;
        job.isle.fate = TownWorks.Fate.DONE;
        job.isle.done.clear();
        job.isle.items = new net.minecraft.nbt.ListTag();
        TownWorks.saved(level).m_77762_();
        for (IslandFlag flag : level.m_45976_(IslandFlag.class, new AABB(plan.midX - 120.0, 0.0, plan.midZ - 120.0, plan.midX + 120.0, 320.0, plan.midZ + 120.0))) {
            flag.m_6021_(plan.midX + 0.5 + 6.0, plan.level(plan.midX + 6, plan.midZ + 6) + 1.0, plan.midZ + 0.5 + 6.0);
        }
        String name = IslandServer.name(level, job.island);
        for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
            Say.to(p, Say.Look.NOTE, "", "The town of " + name + (job.isle.bare ? " has been built." : " has been built anew.") + (moved ? " What lay in its chests lies in its stores, those of the harbour first." : ""));
            bed(level, p);
        }
        return false;
    }

    /** What lay in the old town's chests, as much as there is room for, into the stores of {@code l}; false: its chunks are not there yet. */
    private static boolean stored(ServerLevel level, Job job, TownPlan.Lot l) {
        boolean there = true;
        for (int cx = l.x0 >> 4; cx <= l.x1 >> 4; cx++) {
            for (int cz = l.z0 >> 4; cz <= l.z1 >> 4; cz++) {
                hold(level, cx, cz, 0);
                there &= RuinServer.ready(level, cx, cz);
            }
        }
        if (!there) {
            return false;
        }
        for (int x = l.x0; x <= l.x1; x++) {
            for (int z = l.z0; z <= l.z1; z++) {
                for (int y = l.y + l.of.y0; y < l.y + l.of.y0 + l.of.ny; y++) {
                    if ((l.block(x, y, z).startsWith("minecraft:chest") || l.block(x, y, z).startsWith("minecraft:barrel")) && level.m_7702_(new BlockPos(x, y, z)) instanceof Container store) {
                        for (int k = 0; k < store.m_6643_() && !job.isle.items.isEmpty(); k++) {
                            if (store.m_8020_(k).m_41619_()) {
                                store.m_6836_(k, ItemStack.m_41712_((CompoundTag) job.isle.items.remove(job.isle.items.size() - 1)));
                            }
                        }
                    }
                }
            }
        }
        return true;
    }

    /** What found no room in any store stands in chests on the square. */
    private static void rest(ServerLevel level, Job job) {
        TownPlan plan = job.made.plan;
        for (int n = 0; !job.isle.items.isEmpty() && n < CHESTS; n++) {
            int[] to = street(plan, plan.midX + 9.0, plan.midZ - 8.0 + n * 2.0);
            BlockPos at = new BlockPos(to[0], to[1], to[2]);
            level.m_6325_(to[0] >> 4, to[2] >> 4);
            level.m_7731_(at, RuinServer.state("minecraft:chest"), 3);
            if (level.m_7702_(at) instanceof Container store) {
                for (int k = 0; k < store.m_6643_() && !job.isle.items.isEmpty(); k++) {
                    if (!store.m_8020_(k).m_41619_()) {
                        continue;
                    }
                    store.m_6836_(k, ItemStack.m_41712_((CompoundTag) job.isle.items.remove(job.isle.items.size() - 1)));
                }
            }
        }
    }

    /** Whoever slept in a town that is another now wakes on its square. */
    private static void bed(ServerLevel level, ServerPlayer p) {
        BlockPos at = p.m_8961_();
        if (at == null || p.m_8963_() != Level.f_46428_) {
            return;
        }
        long seed = level.m_7328_();
        long island = Islands.id(at.m_123341_(), at.m_123343_(), seed);
        TownWorks.Isle isle = TownWorks.saved(level).isles.get(island);
        int[] c = isle == null || isle.fate != TownWorks.Fate.DONE ? null : VillageGround.chosen(at.m_123341_(), at.m_123343_(), seed);
        TownPlan plan = c == null ? null : TownWorks.ready(level, island, c);
        if (plan == null || !plan.core(at.m_123341_(), at.m_123343_(), 24.0)) {
            return;
        }
        Crossing.once(p, level, at.m_123341_(), at.m_123343_(), one -> {
            if (!at.equals(one.m_8961_()) || level.m_8055_(at).m_60734_() instanceof net.minecraft.world.level.block.BedBlock) {
                return;
            }
            int[] to = street(plan, at.m_123341_(), at.m_123343_());
            one.m_9158_(Level.f_46428_, new BlockPos(to[0], to[1], to[2]), 0.0F, true, false);
            Say.to(one, Say.Look.NOTE, "", "The town you slept in has been built anew: you wake on its street now.");
        });
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            bed(p.m_284548_().m_7654_().m_129783_(), p);
        }
    }

    /** The world closes: the chunk at work is done first, so that none is left half one town and half the other. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void stopping(ServerStoppingEvent event) {
        Job job = JOB.isEmpty() ? null : JOB.get(0);
        if (job != null && job.phase == Phase.WORKS && job.now != null && RuinServer.ready(job.level, job.now[0], job.now[1])) {
            job.left = new ArrayList<>(List.of(job.now));
            works(job.level, job, Long.MAX_VALUE);
        }
        JOB.clear();
    }

    // ------------------------------------------------------------------------------------------------------------------ somebody builds there meanwhile
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void placed(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer && event.getLevel() instanceof ServerLevel level) {
            changed(level, event.getPos());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void broken(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer && event.getLevel() instanceof ServerLevel level && (JOB.isEmpty() || !bare(JOB.get(0)))) {
            changed(level, event.getPos());
        }
    }

    private static void changed(ServerLevel level, BlockPos at) {
        Job job = JOB.isEmpty() || level.m_46472_() != Level.f_46428_ ? null : JOB.get(0);
        if (job == null || job.made == null) {
            return;
        }
        int x = at.m_123341_();
        int z = at.m_123343_();
        if (job.phase == Phase.LOOKS || job.phase == Phase.WAITS) {
            if (!bare(job) && (job.made.plan.core(x, z, 4.0) || job.made.old != null && job.made.old.within(x, z))) {
                kept(level, job, "changed at " + x + " " + at.m_123342_() + " " + z);
                JOB.clear();
            } else {
                leave(job, x, z);
            }
        } else if (job.phase == Phase.LAND || job.phase == Phase.WORKS) {
            // the works have begun: that chunk stays as it is
            int cx = x >> 4;
            int cz = z >> 4;
            job.isle.done.add(Plot.key(cx, cz));
            job.left.removeIf(c -> c[0] == cx && c[1] == cz);
            if (job.now != null && job.now[0] == cx && job.now[1] == cz) {
                job.now = null;
            }
        }
    }
}
