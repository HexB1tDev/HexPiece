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
import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.fleet.FloatingCrate;
import com.hexhaki.piece.fleet.Stowed;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Surroundings;
import com.hexhaki.piece.ruin.Weather;
import com.hexhaki.piece.town.Folk;
import com.hexhaki.piece.town.TownLoot;
import com.hexhaki.piece.town.TownPlan;
import com.hexhaki.piece.town.TownWork;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.VillageGround;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The towns of the islands in the world (town/TownPlan, town/TownWork). On an island nobody has been to, a town is part of the land from the
 * start: every chunk has its share built as it is made (mixin/ChunkGeneratorMixin), on whichever thread makes it. An island that was explored before
 * gets its new town from server/TownJob, and only where nobody has set or taken a block; what becomes of each island is kept with the world.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class TownWorks {
    static final String DATA = "hexhaki_town_works";
    /** How far from its middle anything of a town may lie (its harbour), and how near a player has to be for its plan to be made ahead. */
    private static final double REACH = 660.0;
    private static final double AHEAD = 1500.0;
    /** Plans kept in mind; those farthest from everybody go first. */
    private static final int PLANS_KEPT = 4;
    /** The townspeople are at home once somebody comes this near, one every so many ticks. */
    private static final double PEOPLED = 260.0;
    /** How far before the gate a player sent to a town is set down. */
    private static final int BEFORE = 16;

    /** What becomes of an island's town. */
    enum Fate {
        /** Nobody had been there: the town is made with the land. */
        NEW,
        /** One of the first towns stands there; land that was explored without one; to be looked over by server/TownJob. */
        OLD, WILD,
        /** Somebody's works are in it: it stays as it is for good. */
        KEPT,
        /** At work, and done. */
        WORKS, DONE
    }

    /** One island's: its fate, the chunks done, what lay in the old town's chests, what is to be left alone. */
    static final class Isle {
        volatile Fate fate;
        final java.util.Set<Long> done = ConcurrentHashMap.newKeySet();
        ListTag items = new ListTag();
        long[] keep = {};
        /** Why it is kept. */
        String why = "";
        boolean peopled;
        /** Not looked over again before then. */
        long rests;
        /** The land was made without the town it was to have (2.1.2 to 2.4.6): it is built there now, round whatever players have put up since. */
        volatile boolean bare;

        Isle(Fate fate) {
            this.fate = fate;
        }
    }

    static final class Saved extends WorldData {
        final Map<Long, Isle> isles = new ConcurrentHashMap<>();
        /**
         * Islands written down as made with their towns before 2.4.7, whose land was in truth made without them: what becomes of each is
         * decided anew as somebody comes near (its town is made with whatever land is still to come, or built where the land lies bare).
         */
        final java.util.Set<Long> unsure = ConcurrentHashMap.newKeySet();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            ListTag all = tag.m_128437_("Isles", 10);
            for (int i = 0; i < all.size(); i++) {
                CompoundTag one = all.m_128728_(i);
                Fate fate;
                try {
                    fate = Fate.valueOf(one.m_128461_("Fate"));
                } catch (IllegalArgumentException unknown) {
                    continue;
                }
                boolean whole = one.m_128471_("Whole");
                if (fate == Fate.NEW && !whole) {
                    saved.unsure.add(one.m_128454_("Island"));
                    continue;
                }
                Isle isle = new Isle(fate);
                isle.bare = one.m_128471_("Bare");
                for (String c : one.m_128461_("Done").split(" ")) {
                    Long chunk = number(c);
                    if (chunk != null) {
                        isle.done.add(chunk);
                    }
                }
                isle.items = one.m_128437_("Items", 10);
                isle.keep = longs(one.m_128461_("Keep"));
                isle.why = one.m_128461_("Why");
                isle.peopled = one.m_128471_("Peopled");
                saved.isles.put(one.m_128454_("Island"), isle);
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            ListTag all = new ListTag();
            this.isles.forEach((island, isle) -> {
                CompoundTag one = new CompoundTag();
                one.m_128356_("Island", island);
                one.m_128359_("Fate", isle.fate.name());
                StringBuilder done = new StringBuilder();
                isle.done.forEach(c -> done.append(c).append(' '));
                one.m_128359_("Done", done.toString());
                one.m_128365_("Items", isle.items);
                StringBuilder keep = new StringBuilder();
                for (long k : isle.keep) {
                    keep.append(k).append(' ');
                }
                one.m_128359_("Keep", keep.toString());
                one.m_128359_("Why", isle.why);
                one.m_128379_("Peopled", isle.peopled);
                one.m_128379_("Whole", isle.fate == Fate.NEW);
                one.m_128379_("Bare", isle.bare);
                all.add(one);
            });
            this.unsure.forEach(island -> {
                CompoundTag one = new CompoundTag();
                one.m_128356_("Island", island);
                one.m_128359_("Fate", Fate.NEW.name());
                all.add(one);
            });
            tag.m_128365_("Isles", all);
            return tag;
        }

        private static long[] longs(String text) {
            return text.isBlank() ? new long[0] : java.util.Arrays.stream(text.trim().split(" ")).map(WorldData::number).filter(java.util.Objects::nonNull).mapToLong(Long::longValue)
                .toArray();
        }
    }

    /** The world's own, once it is open: asked by the threads that make the land. */
    private static final Map<String, Saved> OPEN = WorldMemory.of(new ConcurrentHashMap<>());
    private static final Map<Long, FutureTask<TownPlan>> PLANS = WorldMemory.of(new ConcurrentHashMap<>());
    private static final Map<Long, FutureTask<Fate>> FATES = WorldMemory.of(new ConcurrentHashMap<>());
    private static final Map<Long, Weather> SKIES = WorldMemory.of(new ConcurrentHashMap<>());
    /** What has just been decided is written down at once: land that is saved has to be known for what it is. */
    private static final Map<Long, Boolean> FRESH = WorldMemory.of(new ConcurrentHashMap<>());
    /** Islands whose plan and fate have been asked for ahead. */
    private static final Map<Long, Boolean> ASKED = WorldMemory.of(new ConcurrentHashMap<>());
    /** Players on their way to a town: its island. */
    private static final Map<UUID, Long> SENT = WorldMemory.of(new HashMap<>());

    private TownWorks() {
    }

    static Saved saved(ServerLevel overworld) {
        return OPEN.computeIfAbsent(DATA, name -> overworld.m_8895_().m_164861_(Saved::load, Saved::new, DATA));
    }

    @SubscribeEvent
    public static void opened(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && level.m_46472_() == Level.f_46428_) {
            OPEN.put(DATA, level.m_8895_().m_164861_(Saved::load, Saved::new, DATA));
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the plan, the fate
    /** The town of the island {@code is} (world/VillageGround.island), whose first chunk is {@code c}: worked out by whoever asks first, the others wait for it. */
    static TownPlan plan(ServerLevel level, long island, int[] c) {
        FutureTask<TownPlan> task = PLANS.computeIfAbsent(island, k -> {
            OldWorld.Land land = RuinServer.land(level);
            return new FutureTask<>(() -> new TownPlan(level.m_7328_() ^ island * 0x9E3779B97F4A7C15L, c[0] * 16 + 8, c[1] * 16 + 8, land));
        });
        return got(task, "the plan of a town");
    }

    private static <T> T got(FutureTask<T> task, String what) {
        boolean first = !task.isDone();
        task.run();
        try {
            return task.get();
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            return null;
        } catch (ExecutionException failure) {
            if (first && failure.getCause() instanceof RuntimeException one) {
                Guard.failed(one, "TownWorks: " + what);
            }
            return null;
        }
    }

    /** The plan of {@code island} if it is there already; else it is asked for, and null. */
    static TownPlan ready(ServerLevel level, long island, int[] c) {
        FutureTask<TownPlan> task = PLANS.get(island);
        if (task == null) {
            RuinServer.aside(() -> plan(level, island, c), "a town ahead");
            return null;
        }
        return task.isDone() ? got(task, "the plan of a town") : null;
    }

    /**
     * What becomes of {@code island}, decided once: whether one of the first towns stands there is told by the chunk it would have begun in, as it is
     * on disk; whether anybody has been where the new one is to stand, by the chunks it takes up.
     */
    static Fate fate(ServerLevel level, long island, int[] c) {
        Isle known = saved(level).isles.get(island);
        if (known != null) {
            return known.fate;
        }
        return got(FATES.computeIfAbsent(island, k -> new FutureTask<>(() -> {
            Fate fate = decide(level, island, c);
            if (fate != null) {
                Saved saved = saved(level);
                Isle isle = new Isle(fate);
                isle.bare = fate == Fate.WILD && saved.unsure.contains(island);
                saved.isles.putIfAbsent(island, isle);
                saved.unsure.remove(island);
                saved.m_77762_();
                FRESH.put(island, true);
            }
            return fate;
        })), "the fate of a town");
    }

    private static Fate decide(ServerLevel level, long island, int[] c) throws ExecutionException, InterruptedException {
        CompoundTag first = onDisk(level, c[0], c[1]);
        if (first != null) {
            CompoundTag starts = first.m_128469_("structures").m_128469_("starts");
            for (String village : VillageGround.VILLAGES) {
                String id = starts.m_128469_(village).m_128461_("id");
                if (!id.isEmpty() && !id.equals("INVALID")) {
                    return Fate.OLD;
                }
            }
        }
        TownPlan plan = plan(level, island, c);
        if (plan == null) {
            return null;
        }
        for (int[] at : plan.chunks()) {
            CompoundTag chunk = onDisk(level, at[0], at[1]);
            if (chunk != null && MADE.contains(chunk.m_128461_("Status"))) {
                return Fate.WILD;
            }
        }
        return Fate.NEW;
    }

    /** Chunks that have their trees and houses already. */
    private static final java.util.Set<String> MADE = java.util.Set.of("minecraft:features", "minecraft:initialize_light", "minecraft:light", "minecraft:spawn", "minecraft:heightmaps", "minecraft:full");

    private static CompoundTag onDisk(ServerLevel level, int cx, int cz) throws ExecutionException, InterruptedException {
        Optional<CompoundTag> tag = level.m_7726_().f_8325_.m_223454_(new ChunkPos(cx, cz)).get();
        return tag.orElse(null);
    }

    /** One weather for a whole town, that of its middle. */
    static Weather sky(ServerLevel level, long island, TownPlan plan) {
        return SKIES.computeIfAbsent(island, k -> {
            ChunkGenerator generator = level.m_7726_().m_8481_();
            Holder<?> biome = generator.m_62218_().m_203407_(plan.midX >> 2, 17, plan.midZ >> 2, level.m_7726_().m_214994_().m_224579_());
            if (biome.m_203334_() instanceof Biome b && b.m_198904_(new BlockPos(plan.midX, 68, plan.midZ))) {
                return Weather.SNOW;
            }
            String name = biome.m_203543_().map(key -> key.m_135782_().m_135815_()).orElse("");
            return name.contains("desert") || name.contains("badlands") || name.contains("mesa") || name.contains("dune") ? Weather.SAND : Weather.GREEN;
        });
    }

    // ------------------------------------------------------------------------------------------------------------------ a land being made
    /** The islands whose towns may reach to (x, z): the island's number, the chunk its town begins in. */
    static Map<Long, int[]> about(double x, double z, long seed, double reach) {
        Map<Long, int[]> out = new HashMap<>();
        int ci = (int) Math.floor(x / IslandField.CELL);
        int cj = (int) Math.floor(z / IslandField.CELL);
        for (int i = ci - 1; i <= ci + 1; i++) {
            for (int j = cj - 1; j <= cj + 1; j++) {
                double[] is = IslandField.kept(i, j, seed);
                int[] c = is == null ? null : VillageGround.chosen(is[0], is[1], seed);
                if (c != null && Math.hypot(c[0] * 16.0 + 8.0 - x, c[1] * 16.0 + 8.0 - z) < reach) {
                    out.put(Islands.of(i, j), c);
                }
            }
        }
        return out;
    }

    /** The chunk {@code chunk} has all that is the land's own: a new town's share of it is built. Any of the threads that make the land. */
    public static void made(WorldGenLevel region, ChunkAccess chunk) {
        try {
            ServerLevel level = region.m_6018_();
            if (level.m_46472_() != Level.f_46428_) {
                return;
            }
            int cx = chunk.m_7697_().f_45578_;
            int cz = chunk.m_7697_().f_45579_;
            for (Map.Entry<Long, int[]> one : about(cx * 16.0 + 8.0, cz * 16.0 + 8.0, level.m_7328_(), REACH).entrySet()) {
                if (fate(level, one.getKey(), one.getValue()) != Fate.NEW) {
                    continue;
                }
                TownPlan plan = plan(level, one.getKey(), one.getValue());
                if (plan == null || !plan.in(cx, cz)) {
                    continue;
                }
                LandPlot plot = new LandPlot(region, (x, z) -> Math.abs(x - cx) <= 1 && Math.abs(z - cz) <= 1);
                Surroundings<BlockState> land = new Surroundings<>(plot, (x, y, z) -> false, (x, z, name) -> false, plan.seed);
                for (int k = 0; k < 256; k++) {
                    land.look(cx * 16 + (k & 15), cz * 16 + (k >> 4));
                }
                TownWork<BlockState> work = new TownWork<>(plot, plan, TownWork.Old.NONE, land, sky(level, one.getKey(), plan), TownWork.Keep.NONE);
                java.util.Random random = new java.util.Random(plan.seed ^ chunk.m_7697_().m_45588_());
                for (int k = 0; k < 256; k++) {
                    work.column(cx * 16 + (k & 15), cz * 16 + (k >> 4));
                    for (int[] store : work.stores()) {
                        fill(region, plan, store, random);
                    }
                }
            }
        } catch (RuntimeException failure) {
            Guard.failed(failure, "TownWorks: a town in a new land");
        }
    }

    /** What the people of the house at {@code at} keep in the chest or barrel that has been set there. */
    static void fill(WorldGenLevel level, TownPlan plan, int[] at, java.util.Random random) {
        BlockPos pos = new BlockPos(at[0], at[1], at[2]);
        if (!(level.m_7702_(pos) instanceof Container store)) {
            return;
        }
        String what = "HOME";
        for (TownPlan.Lot l : plan.over(at[0], at[2])) {
            what = l.block(at[0], at[1], at[2]).startsWith("minecraft:chest") || l.block(at[0], at[1], at[2]).startsWith("minecraft:barrel") ? l.what : what;
        }
        boolean chest = level.m_8055_(pos).m_60734_() == RuinServer.state("minecraft:chest").m_60734_();
        Stowed.into(store, FloatingCrate.stacks(TownLoot.of(what, chest, random::nextInt)), random::nextInt);
    }

    // ------------------------------------------------------------------------------------------------------------------ for the others
    /** The first town of {@code island} stands as it is for good, or nobody knows yet what becomes of it: it may go on growing (server/TownGrowth) once it is kept. */
    static boolean kept(ServerLevel level, long island) {
        Isle isle = saved(level).isles.get(island);
        return isle != null && isle.fate == Fate.KEPT;
    }

    /** The first level over the ground at (x, z), where a town lies there: under its streets' level, not on somebody's roof; else {@code top}. */
    static int footing(ServerLevel level, int x, int z, int top) {
        for (Map.Entry<Long, int[]> one : about(x, z, level.m_7328_(), REACH).entrySet()) {
            Isle isle = saved(level).isles.get(one.getKey());
            TownPlan plan = isle == null || isle.fate != Fate.NEW && isle.fate != Fate.DONE ? null : ready(level, one.getKey(), one.getValue());
            if (plan != null && plan.what(x, z) != TownPlan.WILD && plan.what(x, z) != TownPlan.BRIDGE) {
                return plan.level(x, z) + 1;
            }
        }
        return top;
    }

    /** Whether a find of the old world may stand on (x0, z0) to (x1, z1): 1, 0 where a town, its road or its harbour lies or will, -1: not known yet. */
    static int free(ServerLevel level, int x0, int z0, int x1, int z1) {
        for (Map.Entry<Long, int[]> one : about((x0 + x1) * 0.5, (z0 + z1) * 0.5, level.m_7328_(), REACH).entrySet()) {
            TownPlan plan = ready(level, one.getKey(), one.getValue());
            if (plan == null) {
                FutureTask<TownPlan> task = PLANS.get(one.getKey());
                if (task == null || !task.isDone()) {
                    return -1;
                }
                continue; // it could not be made: reported, and no town will come
            }
            if (kept(level, one.getKey())) {
                continue;
            }
            for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
                for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
                    if (plan.in(cx, cz)) {
                        return 0;
                    }
                }
            }
        }
        return 1;
    }

    // ------------------------------------------------------------------------------------------------------------------ as the world goes on
    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        if (!FRESH.isEmpty()) {
            FRESH.clear();
            level.m_8895_().m_78151_();
        }
        if (now % 40L == 7L) {
            ahead(level);
            sent(level);
        }
        if (now % 6L == 1L) {
            people(level, now);
        }
        TownJob.tick(level, now);
    }

    /** The plans and the fates of the islands players come near to are made in good time. */
    private static void ahead(ServerLevel level) {
        Map<Long, int[]> near = new HashMap<>();
        for (ServerPlayer p : level.m_6907_()) {
            near.putAll(about(p.m_20185_(), p.m_20189_(), level.m_7328_(), AHEAD));
        }
        List<Map.Entry<Long, int[]>> nearest = new ArrayList<>(near.entrySet());
        nearest.sort(Comparator.comparingDouble(one -> away(level, one.getValue())));
        nearest.forEach(one -> {
            long island = one.getKey();
            int[] c = one.getValue();
            if ((!PLANS.containsKey(island) || !saved(level).isles.containsKey(island)) && ASKED.putIfAbsent(island, true) == null) {
                RuinServer.aside(() -> {
                    fate(level, island, c);
                    return plan(level, island, c);
                }, "a town ahead", away(level, c) < REACH ? 0 : 1);
            }
        });
        if (PLANS.size() > PLANS_KEPT) {
            PLANS.keySet().removeIf(island -> !near.containsKey(island) && !SENT.containsValue(island) && !TownJob.on(island) && PLANS.get(island).isDone());
            ASKED.keySet().retainAll(PLANS.keySet());
        }
    }

    /** How far the nearest player is from the chunk {@code c}. */
    private static double away(ServerLevel level, int[] c) {
        return level.m_6907_().stream().mapToDouble(p -> Math.hypot(c[0] * 16.0 + 8.0 - p.m_20185_(), c[1] * 16.0 + 8.0 - p.m_20189_())).min().orElse(Double.MAX_VALUE);
    }

    /** The people of a new town move in as somebody comes near, wherever nobody is looking. */
    private static void people(ServerLevel level, long now) {
        for (ServerPlayer p : level.m_6907_()) {
            for (Map.Entry<Long, int[]> one : about(p.m_20185_(), p.m_20189_(), level.m_7328_(), PEOPLED).entrySet()) {
                Isle isle = saved(level).isles.get(one.getKey());
                if (isle == null || isle.fate != Fate.NEW && isle.fate != Fate.DONE || !RuinServer.ready(level, one.getValue()[0], one.getValue()[1])) {
                    continue;
                }
                if (!isle.peopled) {
                    TownPlan plan = ready(level, one.getKey(), one.getValue());
                    if (plan == null) {
                        continue;
                    }
                    isle.peopled = true;
                    Towns.settled(level, one.getKey(), Folk.of(plan, keep(isle)), now);
                    saved(level).m_77762_();
                }
                Towns.comes(level, one.getKey());
            }
        }
    }

    static TownWork.Keep keep(Isle isle) {
        if (isle.keep.length == 0) {
            return TownWork.Keep.NONE;
        }
        java.util.Set<Long> all = new java.util.HashSet<>();
        for (long k : isle.keep) {
            all.add(k);
        }
        return (x, z) -> all.contains(com.hexhaki.piece.ruin.Plot.key(x, z));
    }

    // ------------------------------------------------------------------------------------------------------------------ /hp find, /hp find town
    /** What is known of the town nearest to {@code player}. */
    static List<String[]> told(ServerPlayer player) {
        ServerLevel level = player.m_284548_().m_7654_().m_129783_();
        List<String[]> out = new ArrayList<>();
        about(player.m_20185_(), player.m_20189_(), level.m_7328_(), AHEAD).forEach((island, c) -> {
            Isle isle = saved(level).isles.get(island);
            String what = isle == null ? "not looked at yet" : switch (isle.fate) {
                case NEW -> "a new town, made with the land";
                case OLD -> "one of the first towns: rebuilt once everybody is away, if nobody has changed a block of it";
                case WILD -> isle.bare ? "its town was never built: it is once everybody is away, round whatever has been put up there"
                    : "land explored before it had a town: one is built there once everybody is away, if nobody has built there";
                case KEPT -> "kept as it is, for somebody has changed it: " + isle.why;
                case WORKS -> (isle.bare ? "being built, " : "being rebuilt, ") + isle.done.size() + " chunks done";
                case DONE -> isle.bare ? "built" : "rebuilt";
            };
            out.add(new String[] {"Town at " + (c[0] * 16 + 8) + " " + (c[1] * 16 + 8), what});
        });
        return out;
    }

    /** {@code player} sent before the gate of the nearest town they are not at already. */
    static void go(ServerPlayer player) {
        ServerLevel level = player.m_284548_().m_7654_().m_129783_();
        long seed = level.m_7328_();
        int ci = (int) Math.floor(player.m_20185_() / IslandField.CELL);
        int cj = (int) Math.floor(player.m_20189_() / IslandField.CELL);
        long best = 0L;
        double least = Double.MAX_VALUE;
        for (int i = ci - 4; i <= ci + 4; i++) {
            for (int j = cj - 4; j <= cj + 4; j++) {
                double[] is = IslandField.kept(i, j, seed);
                int[] c = is == null ? null : VillageGround.chosen(is[0], is[1], seed);
                double d = c == null ? 0.0 : Math.hypot(c[0] * 16.0 + 8.0 - player.m_20185_(), c[1] * 16.0 + 8.0 - player.m_20189_());
                if (c != null && d > 200.0 && d < least) {
                    least = d;
                    best = Islands.of(i, j);
                }
            }
        }
        if (least == Double.MAX_VALUE) {
            Say.to(player, Say.Look.NOTE, "", "No town anywhere near.");
            return;
        }
        Say.to(player, Say.Look.NOTE, "", "Looking for the next town ...");
        SENT.put(player.m_20148_(), best);
    }

    private static void sent(ServerLevel level) {
        SENT.entrySet().removeIf(one -> {
            ServerPlayer player = level.m_7654_().m_6846_().m_11259_(one.getKey());
            double[] is = player == null ? null : IslandField.kept((int) (one.getValue() >> 32), (int) (long) one.getValue(), level.m_7328_());
            int[] c = is == null ? null : VillageGround.chosen(is[0], is[1], level.m_7328_());
            if (c == null) {
                return true;
            }
            TownPlan plan = ready(level, one.getValue(), c);
            if (plan == null) {
                return PLANS.get(one.getValue()) != null && PLANS.get(one.getValue()).isDone();
            }
            int[] to = {plan.midX, plan.midZ + 12};
            for (TownPlan.Lot l : plan.lots) {
                to = l.what.equals("GATE") ? l.front(BEFORE) : to;
            }
            int x = to[0];
            int z = to[1];
            long island = one.getValue();
            Crossing.to(player, level, x, z, p -> {
                double y = Math.max(level.m_5736_(), Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
                p.m_8999_(level, x + 0.5, y + 0.5, z + 0.5, (float) Math.toDegrees(Math.atan2(-(plan.midX - x), plan.midZ - z)), -6.0F);
                Isle isle = saved(level).isles.get(island);
                Say.to(p, Say.Look.NOTE, "", isle != null && isle.fate != Fate.NEW && isle.fate != Fate.DONE ? "The town. /hp find tells what becomes of it." : "The town.");
            });
            return true;
        });
    }
}
