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
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.island.Chart;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAlert;
import com.hexhaki.piece.network.S2CFinds;
import com.hexhaki.piece.ruin.Bed;
import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.RuinLoot;
import com.hexhaki.piece.treasure.BuriedChest;
import com.hexhaki.piece.treasure.FruitLedger;
import com.hexhaki.piece.ui.AlertView;
import com.hexhaki.piece.vault.Relic;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.Shores;
import com.hexhaki.piece.world.VillageGround;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The old world set into the land. As a player comes near an island, new or explored long ago, its finds are worked out (ruin/OldWorld) and
 * carved (ruin/Carving) on a thread of their own, and put up one after another as soon as all of their ground is loaded: on ground nobody has
 * been near yet at once, elsewhere only where nobody has touched it, far off or out of everyone's sight. The server's own thread gives them
 * {@link #A_TICK} a tick and no more. What stands, and who has found it, is kept with the world.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class RuinServer {
    static final String DATA = "hexhaki_old_world";
    /** How near an island's shore a player has its finds worked out, and how near a find it is put up (blocks). */
    static final double ISLAND_NEAR = 640.0;
    static final double NEAR = 420.0;
    /** The longest the finds take of one tick (nanoseconds). */
    static final long A_TICK = 3_000_000L;
    static final long LOOK = 20L;
    /** Ground no player has been near for this long altogether is nobody's yet (ticks, by its chunks' own count). */
    static final long YOUNG = 800L;
    /** How far a player keeps from ground a find comes to stand on: nobody's; anybody's, with it in sight; anybody's, out of it. */
    static final double CLEAR_YOUNG = 14.0;
    static final double CLEAR_SEEN = 96.0;
    static final double CLEAR_UNSEEN = 22.0;
    /** How far round a find's land it must be untouched. */
    static final int MARGIN = 16;
    /** Of nobody's ground, the share of columns that may be other than plain ground (a boulder, a mod's own oddity). */
    static final double ODD = 0.03;
    /** How near a great find and a small one is found. */
    static final double FOUND_GREAT = 30.0;
    static final double FOUND_SMALL = 9.0;
    /** How many cells of islands about a player are gone through for one find. */
    static final int SEARCH = 4;
    /** Set without a word to the blocks beside it. */
    private static final int QUIET = 2 | 16;
    private static final TagKey<Block> GROUND = tag("under");
    private static final TagKey<Block> GROWN = tag("grown");
    /** What a land may have of itself that is neither ground nor plant: a boulder, ice, a mod's own stones. */
    private static final TagKey<Block> WILD = tag("wild");
    private static final TagKey<Block> LOGS = tag("trunks");

    private static final Map<Long, CompletableFuture<List<OldWorld.Site>>> PLANS = WorldMemory.of(new HashMap<>());
    private static final List<Work> WORK = WorldMemory.of(new ArrayList<>());
    private static final List<Moved> MOVED = WorldMemory.of(new ArrayList<>());
    /** Finds a player has been sent to: put up at once. */
    private static final Set<String> SENT = WorldMemory.of(new HashSet<>());
    private static final Map<UUID, Search> SEARCHES = WorldMemory.of(new HashMap<>());
    private static final Map<String, BlockState> STATES = new HashMap<>();
    /** One thread, the least pressing of all, for what takes longer than a tick. */
    private static final ExecutorService THREAD = Executors.newSingleThreadExecutor(run -> {
        Thread t = new Thread(run, "HexPiece old world");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });

    static final class Saved extends SavedData {
        final Map<Long, List<OldWorld.Site>> islands = new HashMap<>();
        /** The islands that have been asked for a vault; those worked out before there were any are asked once more. */
        final Set<Long> vaulted = new HashSet<>();
        /** What each player has found: "island find". */
        final Map<UUID, Set<String>> found = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = tag.m_128451_("Count");
            for (int i = 0; i < n; i++) {
                saved.islands.put(tag.m_128454_("Island" + i), OldWorld.read(tag.m_128461_("Finds" + i)));
            }
            for (String one : tag.m_128461_("Vaulted").split(" ")) {
                if (!one.isEmpty()) {
                    saved.vaulted.add(Long.parseLong(one));
                }
            }
            int m = tag.m_128451_("Finders");
            for (int i = 0; i < m; i++) {
                Set<String> of = new LinkedHashSet<>();
                for (String one : tag.m_128461_("Found" + i).split(";")) {
                    if (!one.isEmpty()) {
                        of.add(one);
                    }
                }
                saved.found.put(tag.m_128342_("Finder" + i), of);
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int i = 0;
            for (Map.Entry<Long, List<OldWorld.Site>> one : this.islands.entrySet()) {
                tag.m_128356_("Island" + i, one.getKey());
                tag.m_128359_("Finds" + i, OldWorld.text(one.getValue()));
                i++;
            }
            tag.m_128405_("Count", i);
            StringBuilder asked = new StringBuilder();
            this.vaulted.forEach(one -> asked.append(one).append(' '));
            tag.m_128359_("Vaulted", asked.toString());
            int k = 0;
            for (Map.Entry<UUID, Set<String>> one : this.found.entrySet()) {
                tag.m_128362_("Finder" + k, one.getKey());
                tag.m_128359_("Found" + k, String.join(";", one.getValue()));
                k++;
            }
            tag.m_128405_("Finders", k);
            return tag;
        }
    }

    /** A find being put up. */
    private static final class Work {
        final long island;
        OldWorld.Site site;
        final boolean young;
        final CompletableFuture<Carving> carving;
        /** The columns gone through: of its ground and its margin as it is looked over, then of what is changed. */
        int[][] columns;
        int at;
        boolean looked;
        /** Begun before the world was last closed: some of it stands already. */
        boolean again;
        int odd;
        /** Something no land has of itself: somebody's. */
        boolean made;
        final List<Integer> levels = new ArrayList<>();
        BlockState turf;
        BlockState soil;
        final List<BlockPos> stores = new ArrayList<>();

        Work(long island, OldWorld.Site site, boolean young) {
            this.island = island;
            this.site = site;
            this.young = young;
            this.carving = aside(() -> site.find.carve(site.seed), "a find carved");
        }
    }

    /** A find whose ground was somebody's, looking for another. */
    private static final class Moved {
        final long island;
        final CompletableFuture<OldWorld.Site> to;

        Moved(long island, CompletableFuture<OldWorld.Site> to) {
            this.island = island;
            this.to = to;
        }
    }

    /** A find somebody has asked to be sent to, looked for on one island after another. */
    private static final class Search {
        final Find find;
        final List<double[]> islands;
        int at;

        Search(Find find, List<double[]> islands) {
            this.find = find;
            this.islands = islands;
        }
    }

    private RuinServer() {
    }

    private static TagKey<Block> tag(String name) {
        return TagKey.m_203882_(Registries.f_256747_, new ResourceLocation("hexhaki", "growth/" + name));
    }

    private static Saved saved(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    /** {@code work} done on the finds' own thread; null if it failed. */
    static <T> CompletableFuture<T> aside(Supplier<T> work, String what) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return work.get();
            } catch (RuntimeException | StackOverflowError failure) {
                Guard.failed(failure, "RuinServer: " + what);
                return null;
            }
        }, THREAD);
    }

    /** Whether the chunk (cx, cz) is there in full: asked without waiting for it, which a look at one of its blocks would. */
    static boolean ready(ServerLevel level, int cx, int cz) {
        return level.m_7726_().m_7131_(cx, cz) != null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        if (now % LOOK == 3L) {
            plan(level);
            moved(saved(level));
            if (WORK.isEmpty()) {
                choose(level);
            }
            search(level);
        }
        if (!WORK.isEmpty()) {
            Work work = WORK.get(0);
            if (!step(level, work, System.nanoTime() + A_TICK)) {
                WORK.remove(work);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ what an island has
    /** The islands about each player worked out, one by one, and what has been worked out kept. */
    private static void plan(ServerLevel level) {
        long seed = level.m_7328_();
        Saved saved = saved(level);
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_()) {
                continue;
            }
            for (Shores.Shore shore : Shores.about(p.m_20185_(), p.m_20189_(), seed, ISLAND_NEAR)) {
                ask(level, saved, (int) (shore.island() >> 32), (int) shore.island());
            }
        }
        PLANS.entrySet().removeIf(one -> {
            if (!one.getValue().isDone()) {
                return false;
            }
            List<OldWorld.Site> sites = one.getValue().join();
            if (sites != null) {
                saved.islands.put(one.getKey(), sites);
                saved.vaulted.add(one.getKey());
                saved.m_77762_();
            }
            return sites != null;
        });
    }

    /** The island of cell (i, j) worked out if it is not yet. */
    private static void ask(ServerLevel level, Saved saved, int i, int j) {
        long island = Islands.of(i, j);
        if (saved.islands.containsKey(island)) {
            later(level, saved, island);
            return;
        }
        if (PLANS.containsKey(island)) {
            return;
        }
        long seed = level.m_7328_();
        double[] is = island(i, j, seed);
        if (is == null) {
            return;
        }
        OldWorld.Land land = land(level);
        PLANS.put(island, aside(() -> OldWorld.plan(is, seed, land), "an island worked out"));
    }

    /** An island worked out before there were vaults looks for ground for one, once. */
    private static void later(ServerLevel level, Saved saved, long island) {
        if (!saved.vaulted.add(island)) {
            return;
        }
        saved.m_77762_();
        long seed = level.m_7328_();
        double[] is = island((int) (island >> 32), (int) island, seed);
        if (is != null) {
            OldWorld.Land land = land(level);
            List<OldWorld.Site> all = List.copyOf(saved.islands.get(island));
            MOVED.add(new Moved(island, aside(() -> OldWorld.vault(is, seed, land, all), "a vault placed")));
        }
    }

    /** The island of cell (i, j) as world/VillageGround.island gives it, or null. */
    private static double[] island(int i, int j, long seed) {
        double[] held = IslandField.held(i, j, seed);
        return held == null ? null : new double[] {held[0], held[1], held[2], held[3], held[4], held[5], i, j};
    }

    /** The lie of the land as it is made, chunks or no chunks: asked on the finds' own thread, as the land's making is on its own. */
    private static OldWorld.Land land(ServerLevel level) {
        ChunkGenerator generator = level.m_7726_().m_8481_();
        RandomState random = level.m_7726_().m_214994_();
        return (x, z) -> generator.m_214096_(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, random);
    }

    // ------------------------------------------------------------------------------------------------------------------ which comes next
    private static void choose(ServerLevel level) {
        Saved saved = saved(level);
        long seed = level.m_7328_();
        Set<Long> about = new HashSet<>();
        for (ServerPlayer p : level.m_6907_()) {
            for (Shores.Shore shore : Shores.about(p.m_20185_(), p.m_20189_(), seed, NEAR)) {
                about.add(shore.island());
            }
        }
        long island = 0L;
        OldWorld.Site best = null;
        double least = NEAR;
        boolean fresh = false;
        for (long one : about) {
            for (OldWorld.Site s : saved.islands.getOrDefault(one, List.of())) {
                if (s.state != OldWorld.WAITS && s.state != OldWorld.RISES) {
                    continue;
                }
                double near = nearest(level, s);
                if (near >= least || !loaded(level, s)) {
                    continue;
                }
                boolean young = young(level, s);
                boolean clear = s.state == OldWorld.RISES || near >= (young || SENT.contains(key(one, s.find)) ? CLEAR_YOUNG : CLEAR_SEEN) || near >= CLEAR_UNSEEN && unseen(level, s);
                if (clear && !held(level, s)) {
                    best = s;
                    island = one;
                    least = near;
                    fresh = young;
                }
            }
        }
        if (best != null) {
            WORK.add(new Work(island, best, fresh));
        }
    }

    private static String key(long island, Find find) {
        return island + " " + find.key();
    }

    /** How far the nearest player is from its land. */
    private static double nearest(ServerLevel level, OldWorld.Site s) {
        double least = Double.MAX_VALUE;
        for (ServerPlayer p : level.m_6907_()) {
            least = Math.min(least, s.away(p.m_20185_(), p.m_20189_()));
        }
        return least;
    }

    /** Each chunk of its land and its margin: whether {@code all} of them are so. */
    private static boolean chunks(ServerLevel level, OldWorld.Site s, java.util.function.Predicate<LevelChunk> all) {
        for (int cx = s.x0 - MARGIN >> 4; cx <= s.x1 + MARGIN >> 4; cx++) {
            for (int cz = s.z0 - MARGIN >> 4; cz <= s.z1 + MARGIN >> 4; cz++) {
                if (!all.test(level.m_7726_().m_7131_(cx, cz))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean loaded(ServerLevel level, OldWorld.Site s) {
        return chunks(level, s, chunk -> chunk != null);
    }

    private static boolean young(ServerLevel level, OldWorld.Site s) {
        return chunks(level, s, chunk -> chunk != null && chunk.m_6319_() < YOUNG);
    }

    /** Whether a treasure lies under its land still, or a boss stands on it: it waits. */
    private static boolean held(ServerLevel level, OldWorld.Site s) {
        AABB all = new AABB(s.x0 - 1.0, s.y - 24.0, s.z0 - 1.0, s.x1 + 2.0, s.y + 80.0, s.z1 + 2.0);
        if (!level.m_45976_(BuriedChest.class, all).isEmpty() || level.m_45976_(LivingEntity.class, all).stream().anyMatch(BossGuard::immovable)) {
            return true;
        }
        FruitLedger ledger = TreasureServer.ledger(level);
        for (String key : ledger.unplaced()) {
            FruitLedger.Entry e = ledger.entry(key);
            if (s.away(e.x() + 0.5, e.z() + 0.5) < 2.0) {
                return true;
            }
        }
        return false;
    }

    /** Whether no player sees its ground, nor what will stand on it. */
    private static boolean unseen(ServerLevel level, OldWorld.Site s) {
        double[][] spots = {{s.midX(), s.midZ()}, {s.x0, s.z0}, {s.x1, s.z1}, {s.x0, s.z1}, {s.x1, s.z0}};
        double[] over = s.find.great() ? new double[] {2.5, 14.0, 32.0} : new double[] {2.5, 9.0};
        for (ServerPlayer player : level.m_6907_()) {
            if (player.m_5833_()) {
                continue;
            }
            for (double[] at : spots) {
                for (double y : over) {
                    if (Arrivals.sees(level, player, at[0], s.y + y, at[1])) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------------------------ putting it up
    /** One tick's share of {@code work}; false once there is no more to do. */
    private static boolean step(ServerLevel level, Work work, long until) {
        if (!work.carving.isDone()) {
            return true;
        }
        Carving of = work.carving.join();
        if (of == null) {
            work.site.state = OldWorld.NEVER; // reported already: not tried again and again
            saved(level).m_77762_();
            return false;
        }
        if (!loaded(level, work.site)) {
            return false; // its ground has gone again: begun anew another time
        }
        if (work.columns == null) {
            boolean begun = work.site.state == OldWorld.RISES;
            work.looked = begun;
            work.columns = begun ? order(level, work.site, Carving.YARD, 1) : order(level, work.site, MARGIN, 2);
            work.again = begun;
            if (!begun && taken(level, work.site, work.young)) {
                return refuse(level, work);
            }
        }
        if (work.looked) {
            spare(level, work.site);
        }
        while (work.at < work.columns.length) {
            int[] c = work.columns[work.at++];
            if (work.looked) {
                raise(level, work, of, c[0], c[1]);
            } else {
                look(level, work, c[0], c[1]);
            }
            if (System.nanoTime() >= until) {
                return true;
            }
        }
        if (!work.looked) {
            return begin(level, work);
        }
        finish(level, work);
        return false;
    }

    /** The columns of its land and {@code more} round it, every {@code step}th, chunk after chunk from the players' side. */
    private static int[][] order(ServerLevel level, OldWorld.Site s, int more, int step) {
        List<int[]> chunks = new ArrayList<>();
        for (int cx = s.x0 - more >> 4; cx <= s.x1 + more >> 4; cx++) {
            for (int cz = s.z0 - more >> 4; cz <= s.z1 + more >> 4; cz++) {
                double least = Double.MAX_VALUE;
                for (ServerPlayer p : level.m_6907_()) {
                    least = Math.min(least, Math.hypot(cx * 16.0 + 8.0 - p.m_20185_(), cz * 16.0 + 8.0 - p.m_20189_()));
                }
                chunks.add(new int[] {cx, cz, (int) Math.min(1.0E6, least)});
            }
        }
        chunks.sort(Comparator.comparingInt(c -> c[2]));
        List<int[]> out = new ArrayList<>();
        for (int[] c : chunks) {
            for (int x = Math.max(c[0] * 16, s.x0 - more); x <= Math.min(c[0] * 16 + 15, s.x1 + more); x += step) {
                for (int z = Math.max(c[1] * 16, s.z0 - more); z <= Math.min(c[1] * 16 + 15, s.z1 + more); z += step) {
                    out.add(new int[] {x, z});
                }
            }
        }
        return out.toArray(new int[0][]);
    }

    /** Whether somebody's chest, furnace or bed stands on its land or near it, or the town means to build there. */
    private static boolean taken(ServerLevel level, OldWorld.Site s, boolean young) {
        return TownGrowth.means(level, s.x0 - 4, s.z0 - 4, s.x1 + 4, s.z1 + 4) || !young && !chunks(level, s, chunk -> {
            for (BlockPos at : chunk.m_62954_().keySet()) {
                if (at.m_123342_() > s.y + Math.min(-12, s.find.vault() ? s.find.deep() : 0) && at.m_123341_() >= s.x0 - MARGIN && at.m_123341_() <= s.x1 + MARGIN && at.m_123343_() >= s.z0 - MARGIN && at.m_123343_() <= s.z1 + MARGIN && !level.m_8055_(at).m_204336_(GROWN)) {
                    return false;
                }
            }
            return true;
        });
    }

    /** Its land is somebody's: it leaves that alone, and looks for other ground on the island. */
    private static boolean refuse(ServerLevel level, Work work) {
        work.site.state = OldWorld.NEVER;
        Saved saved = saved(level);
        saved.m_77762_();
        Find find = work.site.find;
        if (SENT.remove(key(work.island, find))) {
            for (ServerPlayer p : level.m_6907_()) {
                if (work.site.away(p.m_20185_(), p.m_20189_()) < 64.0) {
                    Say.to(p, Say.Look.NOTE, "", "This ground is somebody's: " + find.label + " looks for another place.");
                }
            }
        }
        double[] is = island((int) (work.island >> 32), (int) work.island, level.m_7328_());
        if (is != null) {
            List<OldWorld.Site> all = List.copyOf(saved.islands.getOrDefault(work.island, List.of()));
            long seed = level.m_7328_();
            OldWorld.Land land = land(level);
            MOVED.add(new Moved(work.island, aside(() -> OldWorld.anew(is, seed, land, all, find), "a find moved")));
        }
        return false;
    }

    /** The finds that found other ground, kept with their islands' own. */
    private static void moved(Saved saved) {
        MOVED.removeIf(one -> {
            if (!one.to.isDone()) {
                return false;
            }
            OldWorld.Site site = one.to.join();
            if (site != null) {
                saved.islands.computeIfPresent(one.island, (island, all) -> {
                    List<OldWorld.Site> next = new ArrayList<>(all);
                    next.add(site);
                    return next;
                });
                saved.m_77762_();
            }
            return true;
        });
    }

    /** The level of the top block of the ground at (x, z), under whatever grows there and whatever water stands on it. */
    private static int ground(ServerLevel level, int x, int z) {
        return ground(level, x, z, y -> false);
    }

    /** The same, the levels {@code not} the ground's passed over too. */
    private static int ground(ServerLevel level, int x, int z, java.util.function.IntPredicate not) {
        int y = level.m_6924_(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        for (int k = 0; k < 110; k++, y--) {
            BlockState s = level.m_8055_(new BlockPos(x, y, z));
            if (!s.m_60795_() && !s.m_204336_(GROWN) && s.m_60819_().m_76178_() && !not.test(y)) {
                break;
            }
        }
        return y;
    }

    /** A column of its land looked over: how high it lies, and whether it is as nature made it. */
    private static void look(ServerLevel level, Work work, int x, int z) {
        int y = ground(level, x, z);
        BlockState on = level.m_8055_(new BlockPos(x, y, z));
        if (!on.m_204336_(GROUND)) {
            work.odd++;
            work.made |= !on.m_204336_(WILD);
        }
        work.made |= wall(level, x, y + 1, z, 1, 0) || wall(level, x, y + 1, z, 0, 1);
        OldWorld.Site s = work.site;
        if (x >= s.x0 && x <= s.x1 && z >= s.z0 && z <= s.z1) {
            work.levels.add(y);
        }
    }

    /** Whether logs stand three in a row and two high, one thick: no trunk does, a cabin's wall does. */
    private static boolean wall(ServerLevel level, int x, int y, int z, int dx, int dz) {
        for (int k = 0; k < 3; k++) {
            if (!log(level, x + k * dx, y, z + k * dz) || !log(level, x + k * dx, y + 1, z + k * dz)) {
                return false;
            }
        }
        return !log(level, x + dx + dz, y, z + dz + dx) && !log(level, x + dx - dz, y, z + dz - dx);
    }

    private static boolean log(ServerLevel level, int x, int y, int z) {
        return level.m_8055_(new BlockPos(x, y, z)).m_204336_(LOGS);
    }

    /** Its land looked over: given up, or begun on the level the land really has. */
    private static boolean begin(ServerLevel level, Work work) {
        OldWorld.Site s = work.site;
        work.levels.sort(null);
        int n = work.levels.size();
        if (work.odd > work.columns.length * ODD || work.made && !work.young || n == 0 || work.levels.get(n - 1 - n / 50) - work.levels.get(n / 50) > s.find.rise + 9) {
            return refuse(level, work);
        }
        if (nearest(level, s) < CLEAR_YOUNG * 0.5) {
            return false; // somebody has walked in meanwhile: another time
        }
        OldWorld.Site now = s.at(work.levels.get(n / 2) + 1);
        now.state = OldWorld.RISES;
        Saved saved = saved(level);
        saved.islands.computeIfPresent(work.island, (island, all) -> {
            List<OldWorld.Site> next = new ArrayList<>(all);
            next.replaceAll(o -> o == s ? now : o);
            return next;
        });
        saved.m_77762_();
        work.site = now;
        work.looked = true;
        work.at = 0;
        work.columns = order(level, now, Carving.YARD, 1);
        out(level, now);
        return true;
    }

    /** Whoever stands on its land steps out before its front. */
    private static void out(ServerLevel level, OldWorld.Site s) {
        double[] out = s.front(4.0);
        int y = ground(level, (int) Math.floor(out[0]), (int) Math.floor(out[1])) + 1;
        AABB all = new AABB(s.x0, s.y - 20.0, s.z0, s.x1 + 1.0, s.y + 80.0, s.z1 + 1.0);
        for (LivingEntity one : level.m_45976_(LivingEntity.class, all)) {
            if (!(one instanceof ServerPlayer) && !BossGuard.immovable(one)) {
                one.m_6021_(out[0], y, out[1]);
            }
        }
    }

    /** Whoever walks onto its land as it goes up neither falls hard nor is walled in. */
    private static void spare(ServerLevel level, OldWorld.Site s) {
        for (ServerPlayer p : level.m_6907_()) {
            if (s.away(p.m_20185_(), p.m_20189_()) < 2.0) {
                p.f_19789_ = 0.0F;
                if (p.m_5830_() && !p.m_5833_()) {
                    double[] out = s.front(4.0);
                    p.m_6021_(out[0], ground(level, (int) Math.floor(out[0]), (int) Math.floor(out[1])) + 1, out[1]);
                }
            }
        }
    }

    /** What covers the land and what lies under that, from the middle of it. */
    private static void cover(ServerLevel level, Work work) {
        if (work.turf != null) {
            return;
        }
        OldWorld.Site s = work.site;
        double[] at = s.front(6.0);
        BlockState top = level.m_8055_(new BlockPos((int) Math.floor(at[0]), ground(level, (int) Math.floor(at[0]), (int) Math.floor(at[1])), (int) Math.floor(at[1])));
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(top.m_60734_());
        String name = id == null || !id.m_135827_().equals("minecraft") ? "" : id.m_135815_();
        boolean sand = name.equals("sand") || name.equals("red_sand") || name.equals("gravel");
        boolean earth = name.equals("grass_block") || name.equals("podzol") || name.equals("mycelium") || name.equals("snow_block");
        work.turf = sand || earth ? top : state("minecraft:grass_block");
        work.soil = state(name.equals("red_sand") ? "minecraft:red_sandstone" : sand ? "minecraft:sandstone" : "minecraft:dirt");
    }

    /** The column (x, z) as it is to be. */
    private static void raise(ServerLevel level, Work work, Carving of, int x, int z) {
        cover(level, work);
        OldWorld.Site s = work.site;
        int lx = OldWorld.backX(s.turn, x - s.x, z - s.z);
        int lz = OldWorld.backZ(s.turn, x - s.x, z - s.z);
        int ground = ground(level, x, z, y -> work.again && y >= s.y && own(level, of, s, lx, y, lz, x, z));
        Bed bed = new Bed(of, lx, lz, ground - s.y);
        if (!bed.touched()) {
            return;
        }
        int over = level.m_6924_(Heightmap.Types.WORLD_SURFACE, x, z) - 1 - s.y;
        BlockState air = net.minecraft.world.level.block.Blocks.f_50016_.m_49966_();
        for (int y = bed.least(); y <= bed.most(over); y++) {
            BlockPos at = new BlockPos(x, s.y + y, z);
            String what = bed.at(y);
            BlockState is = level.m_8055_(at);
            BlockState to;
            if (what.isEmpty()) {
                if (!bed.firm(y) || !is.m_60795_() && is.m_60819_().m_76178_()) {
                    continue;
                }
                to = work.soil;
            } else if (what.startsWith("#")) {
                to = what.equals(Bed.AIR) ? air : what.equals(Bed.TURF) ? work.turf : work.soil;
            } else {
                to = state(what).m_60717_(turned(s.turn));
                if (what.startsWith("minecraft:chest") || what.startsWith("minecraft:barrel")) {
                    work.stores.add(at);
                }
            }
            if (is != to) {
                // a tree cut in half: its other leaves hear of it, and fall
                level.m_7731_(at, to, is.m_204336_(TownGrowth.TREES) ? 2 : QUIET);
            }
        }
        String floor = bed.floor();
        BlockPos top = new BlockPos(x, s.y + bed.want(), z);
        if (!floor.isEmpty() && level.m_8055_(top).m_204336_(GROUND)) {
            level.m_7731_(top, state(floor), QUIET);
        }
        String plant = bed.plant();
        BlockPos on = new BlockPos(x, s.y + bed.want() + 1, z);
        if (!plant.isEmpty() && level.m_8055_(on).m_60795_() && (floor.isEmpty() || floor.endsWith("dirt")) && level.m_8055_(top).m_204336_(GROUND)) {
            level.m_7731_(on, state(plant), QUIET);
        }
    }

    /** Whether (x, y, z) is the find's own already: not its ground. */
    private static boolean own(ServerLevel level, Carving of, OldWorld.Site s, int lx, int y, int lz, int x, int z) {
        String own = of.block(lx, y - s.y, lz);
        return !own.isEmpty() && !own.startsWith("#") && level.m_8055_(new BlockPos(x, y, z)).m_60734_() == state(own).m_60734_();
    }

    static Rotation turned(int turn) {
        return turn == 1 ? Rotation.CLOCKWISE_90 : turn == 2 ? Rotation.CLOCKWISE_180 : turn == 3 ? Rotation.COUNTERCLOCKWISE_90 : Rotation.NONE;
    }

    /** A state from its text, "minecraft:oak_stairs[facing=east,half=top]"; what the game does not know is air. */
    public static BlockState state(String text) {
        return STATES.computeIfAbsent(text, RuinServer::read);
    }

    private static BlockState read(String text) {
        int i = text.indexOf('[');
        Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(i < 0 ? text : text.substring(0, i)));
        BlockState state = (block == null ? net.minecraft.world.level.block.Blocks.f_50016_ : block).m_49966_();
        if (i > 0) {
            for (String one : text.substring(i + 1, text.length() - 1).split(",")) {
                int e = one.indexOf('=');
                state = with(state, state.m_60734_().m_49965_().m_61081_(one.substring(0, e)), one.substring(e + 1));
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, String value) {
        Optional<T> to = property == null ? Optional.empty() : property.m_6215_(value);
        return to.isEmpty() ? state : state.m_61124_(property, to.get());
    }

    /** It stands: its chests and barrels are filled. */
    private static void finish(ServerLevel level, Work work) {
        spare(level, work.site);
        net.minecraft.util.RandomSource random = level.m_213780_();
        for (BlockPos at : work.stores) {
            if (level.m_7702_(at) instanceof Container store) {
                boolean chest = ForgeRegistries.BLOCKS.getKey(level.m_8055_(at).m_60734_()).m_135815_().equals("chest");
                List<ItemStack> in = com.hexhaki.piece.fleet.FloatingCrate.stacks(chest ? RuinLoot.chest(work.site.find, random::m_188503_) : RuinLoot.barrel(random::m_188503_));
                List<Integer> slots = RuinLoot.slots(in.size(), store.m_6643_(), random::m_188503_);
                for (int k = 0; k < slots.size(); k++) {
                    store.m_6836_(slots.get(k), in.get(k));
                }
            }
        }
        work.site.state = OldWorld.STANDS;
        SENT.remove(key(work.island, work.site.find));
        saved(level).m_77762_();
    }

    /** A find that stands, its island, and the relic that lies there (null: none). */
    record Standing(long island, OldWorld.Site site, Relic relic) {
    }

    /** The finds that stand within {@code reach} of (x, z). */
    static List<Standing> standing(ServerLevel level, double x, double z, double reach) {
        List<Standing> out = new ArrayList<>();
        Saved saved = saved(level);
        for (Shores.Shore shore : Shores.about(x, z, level.m_7328_(), reach)) {
            List<OldWorld.Site> all = saved.islands.getOrDefault(shore.island(), List.of());
            Map<OldWorld.Site, Relic> relics = null;
            for (OldWorld.Site s : all) {
                if (s.state == OldWorld.STANDS && s.away(x, z) < reach) {
                    relics = relics == null ? Relic.on(all) : relics;
                    out.add(new Standing(shore.island(), s, relics.get(s)));
                }
            }
        }
        return out;
    }

    /** The places {@code player} has found where {@code relic} lies. */
    static List<Standing> homes(ServerPlayer player, Relic relic) {
        Saved saved = saved(player.m_284548_());
        List<Standing> out = new ArrayList<>();
        for (String one : saved.found.getOrDefault(player.m_20148_(), Set.of())) {
            int cut = one.indexOf(' ');
            Find find = Find.of(one.substring(cut + 1));
            if (find == null || !relic.at(find)) {
                continue;
            }
            long island = number(one.substring(0, Math.max(0, cut)));
            Relic.on(saved.islands.getOrDefault(island, List.of())).forEach((s, r) -> {
                if (r == relic && s.find == find && s.state == OldWorld.STANDS) {
                    out.add(new Standing(island, s, r));
                }
            });
        }
        return out;
    }

    /** {@code site} is put up once more as it was made, its chests filled anew. */
    static void again(ServerLevel level, OldWorld.Site site) {
        site.state = OldWorld.RISES;
        saved(level).m_77762_();
    }

    /** Whether (x, z) is on the land of a find that stands or is to: no treasure is buried there. */
    static boolean covers(ServerLevel level, double x, double z) {
        for (OldWorld.Site s : saved(level).islands.getOrDefault(Islands.id(x, z, level.m_7328_()), List.of())) {
            if (s.state != OldWorld.NEVER && s.away(x, z) < 3.0) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------------------ found
    @SubscribeEvent
    public static void near(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)
            || level.m_46472_() != Level.f_46428_ || player.f_19797_ % 20 != 11 || player.m_5833_()) {
            return;
        }
        double[] is = VillageGround.island(player.m_20185_(), player.m_20189_(), level.m_7328_());
        if (is == null) {
            return;
        }
        long island = Islands.of((long) is[6], (long) is[7]);
        Saved saved = saved(level);
        for (OldWorld.Site s : saved.islands.getOrDefault(island, List.of())) {
            if (s.state != OldWorld.STANDS || s.away(player.m_20185_(), player.m_20189_()) > (s.find.great() ? FOUND_GREAT : FOUND_SMALL)
                || !saved.found.computeIfAbsent(player.m_20148_(), id -> new LinkedHashSet<>()).add(key(island, s.find))) {
                continue;
            }
            saved.m_77762_();
            Set<String> kinds = kinds(saved, player);
            PieceNetwork.sendTo(player, new S2CFinds(false, List.of(place(island, s))));
            PieceNetwork.sendTo(player, S2CAlert.of(AlertView.Kind.ISLAND, "DISCOVERED", s.find.label, s.find.said,
                IslandServer.name(level, island) + "  -  " + kinds.size() + " of " + Find.values().length + " kinds"));
            Quests.post(player, com.hexhaki.piece.quest.Deed.RUIN, s.find.key(), 1);
            return;
        }
    }

    private static Chart.Place place(long island, OldWorld.Site s) {
        return new Chart.Place(s.find, (int) Math.floor(s.midX()), s.y, (int) Math.floor(s.midZ()), island);
    }

    /** The kinds {@code player} has found, wherever. */
    private static Set<String> kinds(Saved saved, ServerPlayer player) {
        Set<String> kinds = new LinkedHashSet<>();
        for (String one : saved.found.getOrDefault(player.m_20148_(), Set.of())) {
            kinds.add(one.substring(one.indexOf(' ') + 1));
        }
        return kinds;
    }

    /** At a login: every find the player has made, for their chart, and the kinds of them for the quests that ask for those. */
    @SubscribeEvent
    public static void findsLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Saved saved = saved(player.m_284548_());
        List<Chart.Place> all = new ArrayList<>();
        for (String one : saved.found.getOrDefault(player.m_20148_(), Set.of())) {
            int cut = one.indexOf(' ');
            Find find = Find.of(one.substring(cut + 1));
            long island = number(one.substring(0, Math.max(0, cut)));
            for (OldWorld.Site s : saved.islands.getOrDefault(island, List.of())) {
                if (s.find == find && s.state == OldWorld.STANDS) {
                    all.add(place(island, s));
                }
            }
        }
        PieceNetwork.sendTo(player, new S2CFinds(true, all));
        for (String kind : kinds(saved, player)) {
            Quests.post(player, com.hexhaki.piece.quest.Deed.RUIN, kind, 1);
        }
    }

    private static long number(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException other) {
            return Long.MIN_VALUE;
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ /hp find
    /** The finds nearest {@code player}, one line each: its name, how far, which way, whether it stands. */
    static List<String[]> about(ServerPlayer player) {
        ServerLevel level = player.m_284548_();
        List<OldWorld.Site> near = new ArrayList<>();
        if (level.m_46472_() == Level.f_46428_) {
            for (Shores.Shore shore : Shores.about(player.m_20185_(), player.m_20189_(), level.m_7328_(), ISLAND_NEAR)) {
                near.addAll(saved(level).islands.getOrDefault(shore.island(), List.of()));
            }
        }
        near.removeIf(s -> s.state == OldWorld.NEVER);
        near.sort(Comparator.comparingDouble(s -> s.away(player.m_20185_(), player.m_20189_())));
        List<String[]> out = new ArrayList<>();
        for (OldWorld.Site s : near.subList(0, Math.min(8, near.size()))) {
            out.add(new String[] {s.find.label, (int) s.away(player.m_20185_(), player.m_20189_()) + " blocks "
                + com.hexhaki.piece.treasure.TreasureRules.way(player.m_20185_(), player.m_20189_(), s.midX(), s.midZ()) + ", at " + (int) s.midX() + ", " + (int) s.midZ()
                + (s.state == OldWorld.STANDS ? "" : " (not up yet)")});
        }
        return out;
    }

    /** {@code player} sent to the nearest {@code find}, once it is known where one is. */
    static void go(ServerPlayer player, Find find) {
        ServerLevel level = player.m_284548_().m_7654_().m_129783_();
        long seed = level.m_7328_();
        int ci = (int) Math.floor(player.m_20185_() / IslandField.CELL);
        int cj = (int) Math.floor(player.m_20189_() / IslandField.CELL);
        List<double[]> islands = new ArrayList<>();
        for (int i = ci - SEARCH; i <= ci + SEARCH; i++) {
            for (int j = cj - SEARCH; j <= cj + SEARCH; j++) {
                double[] is = IslandField.held(i, j, seed);
                if (is != null) {
                    islands.add(new double[] {i, j, Math.hypot(is[0] - player.m_20185_(), is[1] - player.m_20189_())});
                }
            }
        }
        islands.sort(Comparator.comparingDouble(is -> is[2]));
        Say.to(player, Say.Look.NOTE, "", "Looking for " + find.label + " ...");
        SEARCHES.put(player.m_20148_(), new Search(find, islands));
    }

    private static void search(ServerLevel level) {
        SEARCHES.entrySet().removeIf(one -> {
            ServerPlayer player = level.m_7654_().m_6846_().m_11259_(one.getKey());
            return player == null || !seek(level, player, one.getValue());
        });
    }

    /** The next islands looked through; false once {@code player} is there, or there is none. */
    private static boolean seek(ServerLevel level, ServerPlayer player, Search search) {
        Saved saved = saved(level);
        for (; search.at < search.islands.size(); search.at++) {
            double[] is = search.islands.get(search.at);
            long island = Islands.of((long) is[0], (long) is[1]);
            List<OldWorld.Site> sites = saved.islands.get(island);
            if (sites == null) {
                CompletableFuture<List<OldWorld.Site>> plan = PLANS.get(island);
                if (plan != null && plan.isDone() && plan.join() == null) {
                    continue; // it could not be worked out: reported, and not asked for again
                }
                ask(level, saved, (int) is[0], (int) is[1]);
                return true;
            }
            for (OldWorld.Site s : sites) {
                if (s.find == search.find && s.state != OldWorld.NEVER) {
                    SENT.add(key(island, s.find));
                    send(level, player, s);
                    return false;
                }
            }
        }
        Say.to(player, Say.Look.NOTE, "", "No island near here has " + search.find.label + ".");
        return false;
    }

    /** {@code player} set down before {@code s}, on dry ground if there is any there. */
    private static void send(ServerLevel level, ServerPlayer player, OldWorld.Site s) {
        double[] to = s.front(s.find.great() ? 34.0 : 18.0);
        for (double d = s.find.great() ? 34.0 : 18.0; d >= CLEAR_YOUNG + 2.0; d -= 4.0) {
            to = s.front(d);
            level.m_6325_((int) Math.floor(to[0]) >> 4, (int) Math.floor(to[1]) >> 4);
            if (ground(level, (int) Math.floor(to[0]), (int) Math.floor(to[1])) >= level.m_5736_() - 1) {
                break;
            }
        }
        double y = Math.max(level.m_5736_(), level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(to[0]), (int) Math.floor(to[1])));
        float yaw = (float) Math.toDegrees(Math.atan2(-(s.midX() - to[0]), s.midZ() - to[1]));
        player.m_8999_(level, to[0], y + 0.5, to[1], yaw, -8.0F);
        Say.to(player, Say.Look.NOTE, "", s.find.label + ".");
    }
}
