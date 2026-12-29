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
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.island.Chart;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAlert;
import com.hexhaki.piece.network.S2CFinds;
import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.Groundwork;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Plot;
import com.hexhaki.piece.ruin.RuinLoot;
import com.hexhaki.piece.ruin.Surroundings;
import com.hexhaki.piece.ruin.VaultIsles;
import com.hexhaki.piece.ruin.Woods;
import com.hexhaki.piece.treasure.BuriedChest;
import com.hexhaki.piece.treasure.FruitLedger;
import com.hexhaki.piece.ui.AlertView;
import com.hexhaki.piece.vault.Relic;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.Shores;
import com.hexhaki.piece.world.VillageGround;
import java.util.ArrayList;
import java.util.Base64;
import java.util.BitSet;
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
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The old world set into the land. As a player comes near an island, new or explored long ago, its finds are worked out (ruin/OldWorld) and
 * carved (ruin/Carving) on a thread of their own, and put up one after another as soon as all of their ground is loaded: on ground nobody has
 * been near yet at once, elsewhere only where nobody has touched it, far off or out of everyone's sight. The land runs over into them
 * (ruin/Groundwork); round those that have stood for long it is made to once. An island that was given more of them than it now is keeps one
 * great one and one small one, and where the others stood the land is put back, unless somebody has built there. The server's own thread gives
 * all this what a tick has to spare ({@link #MOST} at most). What stands, and who has found it, is kept with the world.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class RuinServer {
    static final String DATA = "hexhaki_old_world";
    /** How near an island's shore a player has its finds worked out, and how near a find it is put up (blocks). */
    static final double ISLAND_NEAR = 640.0;
    static final double NEAR = 420.0;
    /** What the finds take of one tick, by what it has to spare (nanoseconds). */
    static final long LEAST = 3_000_000L;
    static final long MOST = 14_000_000L;
    static final long LOOK = 20L;
    /** Ground no player has been near for this long altogether is nobody's yet (ticks, by its chunks' own count). */
    static final long YOUNG = 800L;
    /** How far a player keeps from ground a find comes to stand on: nobody's; anybody's, with it in sight; from one that goes; out of sight. */
    static final double CLEAR_YOUNG = 14.0;
    static final double CLEAR_RISES = 40.0;
    static final double CLEAR_SEEN = 96.0;
    static final double CLEAR_UNSEEN = 22.0;
    /** The same for what is done to the land round one that stands, or where one stood. */
    static final double CLEAR_YARD = 34.0;
    /** How far round a find's land it must be untouched, and is worked. */
    static final int MARGIN = Carving.YARD;
    /** The ground this near a buried treasure, or somebody's torch, stays as it is. */
    private static final double TREASURE = 3.5;
    /** Of nobody's ground, the share of columns that may be other than plain ground (a boulder, a mod's own oddity). */
    static final double ODD = 0.03;
    /** How near a great find and a small one is found. */
    static final double FOUND_GREAT = 30.0;
    static final double FOUND_SMALL = 9.0;
    /** How many cells of islands about a player are gone through for one find. */
    static final int SEARCH = 6;
    /** How often a vault's island is asked after before it is given up (once a look). */
    static final int SEARCH_LAST = 3_000;
    private static final Map<Long, CompletableFuture<List<OldWorld.Site>>> PLANS = WorldMemory.of(new HashMap<>());
    private static final List<Work> WORK = WorldMemory.of(new ArrayList<>());
    private static final List<Moved> MOVED = WorldMemory.of(new ArrayList<>());
    /** Finds a player has been sent to: put up at once. */
    private static final Set<String> SENT = WorldMemory.of(new HashSet<>());
    private static final Map<UUID, Search> SEARCHES = WorldMemory.of(new HashMap<>());
    private static final Map<String, BlockState> STATES = new java.util.concurrent.ConcurrentHashMap<>(); // the threads that make the land ask too
    /**
     * For what takes longer than a tick: two threads as pressing as those that make the land (any less and they come to nothing while land is
     * being made), what somebody waits for before what is only worked out ahead.
     */
    private static final ThreadPoolExecutor THREADS = new ThreadPoolExecutor(2, 2, 60L, TimeUnit.SECONDS, new PriorityBlockingQueue<>(), run -> {
        Thread t = new Thread(run, "HexPiece old world");
        t.setDaemon(true);
        return t;
    });
    private static final AtomicLong ORDER = new AtomicLong();

    /** One thing to work out: the lower its rank the sooner, those of a rank as they came. */
    private record Ranked(int rank, long order, Runnable what) implements Runnable, Comparable<Ranked> {
        @Override
        public void run() {
            this.what.run();
        }

        @Override
        public int compareTo(Ranked other) {
            return this.rank != other.rank ? Integer.compare(this.rank, other.rank) : Long.compare(this.order, other.order);
        }
    }

    static final class Saved extends WorldData {
        final Map<Long, List<OldWorld.Site>> islands = new HashMap<>();
        /** The islands that have been asked for a vault; one that comes to be a vault's (ruin/VaultIsles) is asked once more. */
        final Set<Long> vaulted = new HashSet<>();
        /** The islands that turned out to have no ground for the vault they were to have. */
        final Set<Long> groundless = new HashSet<>();
        /** Whether the world has been gone through for vaults over one of each. */
        boolean three;
        /** The islands that have been asked for ruined villages, in the same way. */
        final Set<Long> hamlets = new HashSet<>();
        /** The islands that have no more finds than an island is to have: those worked out when there were more are gone through once. */
        final Set<Long> thin = new HashSet<>();
        /** The finds whose land has been worked, "island find": it is left as it is from then on. */
        final Set<String> round = new HashSet<>();
        /** What stands with nothing left in it to grow rich on, "island find" or "keep name" (server/Gilding). */
        final Set<String> gilt = new HashSet<>();
        /** Of what has been begun, the columns that are done, and those of them where nothing grows any more. */
        final Map<String, BitSet[]> progress = new HashMap<>();
        /** What each player has found: "island find". */
        final Map<UUID, Set<String>> found = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = many(tag, "Count");
            for (int i = 0; i < n; i++) {
                saved.islands.put(tag.m_128454_("Island" + i), OldWorld.read(tag.m_128461_("Finds" + i)));
            }
            for (String one : unpaged(tag, "Vaulted").split(" ")) {
                Long island = number(one);
                if (island != null) {
                    saved.vaulted.add(island);
                }
            }
            for (String one : unpaged(tag, "Groundless").split(" ")) {
                Long island = number(one);
                if (island != null) {
                    saved.groundless.add(island);
                }
            }
            saved.three = tag.m_128471_("Three");
            for (String one : unpaged(tag, "Hamlets").split(" ")) {
                Long island = number(one);
                if (island != null) {
                    saved.hamlets.add(island);
                }
            }
            for (String one : unpaged(tag, "Thin").split(" ")) {
                Long island = number(one);
                if (island != null) {
                    saved.thin.add(island);
                }
            }
            for (String one : unpaged(tag, "Round").split(";")) {
                if (!one.isEmpty()) {
                    saved.round.add(one);
                }
            }
            for (String one : unpaged(tag, "Gilt").split(";")) {
                if (!one.isEmpty()) {
                    saved.gilt.add(one);
                }
            }
            for (String one : unpaged(tag, "Begun").split(";")) {
                if (!one.isEmpty()) {
                    saved.progress.put(one, new BitSet[] {bits(unpaged(tag, "Done " + one)), bits(unpaged(tag, "Bared " + one))});
                }
            }
            int m = many(tag, "Finders");
            for (int i = 0; i < m; i++) {
                Set<String> of = new LinkedHashSet<>();
                for (String one : unpaged(tag, "Found" + i).split(";")) {
                    if (!one.isEmpty()) {
                        of.add(one);
                    }
                }
                if (tag.m_128403_("Finder" + i)) {
                    saved.found.put(tag.m_128342_("Finder" + i), of);
                }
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
            paged(tag, "Vaulted", asked.toString());
            StringBuilder bare = new StringBuilder();
            this.groundless.forEach(one -> bare.append(one).append(' '));
            paged(tag, "Groundless", bare.toString());
            tag.m_128379_("Three", this.three);
            StringBuilder ruined = new StringBuilder();
            this.hamlets.forEach(one -> ruined.append(one).append(' '));
            paged(tag, "Hamlets", ruined.toString());
            StringBuilder few = new StringBuilder();
            this.thin.forEach(one -> few.append(one).append(' '));
            paged(tag, "Thin", few.toString());
            paged(tag, "Round", String.join(";", this.round));
            paged(tag, "Gilt", String.join(";", this.gilt));
            paged(tag, "Begun", String.join(";", this.progress.keySet()));
            this.progress.forEach((one, of) -> {
                paged(tag, "Done " + one, text(of[0]));
                paged(tag, "Bared " + one, text(of[1]));
            });
            int k = 0;
            for (Map.Entry<UUID, Set<String>> one : this.found.entrySet()) {
                tag.m_128362_("Finder" + k, one.getKey());
                paged(tag, "Found" + k, String.join(";", one.getValue()));
                k++;
            }
            tag.m_128405_("Finders", k);
            return tag;
        }
    }

    private static String text(BitSet of) {
        return Base64.getEncoder().encodeToString(of.toByteArray());
    }

    private static BitSet bits(String text) {
        try {
            return BitSet.valueOf(Base64.getDecoder().decode(text));
        } catch (IllegalArgumentException other) {
            return new BitSet(); // cut short: begun anew
        }
    }

    /** A find being put up, blended into its land, or taken down. */
    private static final class Work {
        final Groundwork.What what;
        final long island;
        OldWorld.Site site;
        final boolean young;
        final CompletableFuture<Carving> carving;
        final CompletableFuture<Groundwork.Lie> lie;
        final LandPlot plot;
        /** Some of it stands already, or all of it. */
        final boolean stands;
        /** First its land is looked over, then the find itself for what is somebody's (only one that goes), then each column is done, then the trees are planted. */
        int phase = LOOKS;
        int[][] columns;
        int at;
        Surroundings<BlockState> land;
        Groundwork<BlockState> ground;
        final List<Integer> levels = new ArrayList<>();
        int theirs;
        /** Where treasure lies in the ground round it, and torches stand on it. */
        final List<double[]> treasure = new ArrayList<>();

        Work(ServerLevel level, Groundwork.What what, long island, OldWorld.Site site, boolean young) {
            this.what = what;
            this.island = island;
            this.site = site;
            this.young = young;
            this.stands = site.state != OldWorld.WAITS;
            this.plot = new LandPlot(level);
            this.carving = aside(() -> site.find.carve(site.seed), "a find carved");
            OldWorld.Land made = land(level);
            this.lie = what == Groundwork.What.CLEARED ? aside(() -> Groundwork.Lie.of(made, site), "the lie of the land") : CompletableFuture.completedFuture(null);
        }
    }

    private static final int LOOKS = 0;
    private static final int ASKS = 1;
    private static final int WORKS = 2;
    private static final int PLANTS = 3;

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

    /** The lands ({x0, z0, x1, z1}) of all that stands on {@code island} or is to; null while that is not settled yet. */
    static List<int[]> lands(ServerLevel level, long island) {
        Saved saved = saved(level);
        List<OldWorld.Site> sites = saved.islands.get(island);
        if (sites == null || !saved.hamlets.contains(island) || !saved.thin.contains(island) || MOVED.stream().anyMatch(m -> m.island == island)) {
            return null;
        }
        return sites.stream().filter(s -> s.state != OldWorld.NEVER).map(s -> new int[] {s.x0, s.z0, s.x1, s.z1}).toList();
    }

    private static Saved saved(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    /** {@code work} done on the finds' own threads; null if it failed. */
    static <T> CompletableFuture<T> aside(Supplier<T> work, String what) {
        return aside(work, what, 0);
    }

    /** The same, after all that is waited for now: the {@code later} the higher. */
    static <T> CompletableFuture<T> aside(Supplier<T> work, String what, int later) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return work.get();
            } catch (RuntimeException | StackOverflowError failure) {
                Guard.failed(failure, "RuinServer: " + what);
                return null;
            }
        }, run -> THREADS.execute(new Ranked(later, ORDER.getAndIncrement(), run)));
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
            vaults(level, saved(level));
            plan(level);
            moved(saved(level));
            if (WORK.isEmpty()) {
                choose(level);
            }
            search(level);
        }
        if (!WORK.isEmpty()) {
            Work work = WORK.get(0);
            if (!step(level, work, System.nanoTime() + TownJob.spare(LEAST, MOST))) {
                WORK.remove(work);
                choose(level); // the next one at once
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ what an island has
    /**
     * The three vaults of the world, one of each and no more: those that stand are where they are, each of the others is given an island
     * (ruin/VaultIsles), and where that has no ground for it, or something great stands on it already, the next.
     */
    private static void vaults(ServerLevel level, Saved saved) {
        long seed = level.m_7328_();
        if (!saved.three) {
            few(level, saved);
        }
        Map<Find, Long> stand = new java.util.EnumMap<>(Find.class);
        saved.islands.forEach((island, all) -> all.stream().filter(s -> s.find.vault() && (s.state == OldWorld.STANDS || s.state == OldWorld.RISES)).forEach(s -> stand.put(s.find, island)));
        VaultIsles.settle(seed, stand, saved.groundless);
        for (Find kind : VaultIsles.KINDS) {
            for (int tries = 0; tries < 64 && !stand.containsKey(kind); tries++) {
                Long island = VaultIsles.of(seed).get(kind);
                List<OldWorld.Site> all = island == null ? null : saved.islands.get(island);
                if (all == null || !saved.vaulted.contains(island) || PLANS.containsKey(island) || MOVED.stream().anyMatch(m -> m.island == island)
                    || all.stream().anyMatch(s -> s.find == kind && s.state == OldWorld.WAITS)) {
                    break;
                }
                saved.groundless.add(island);
                VaultIsles.settle(seed, stand, saved.groundless);
                Long next = VaultIsles.of(seed).get(kind);
                if (next != null) {
                    saved.vaulted.remove(next);
                }
                saved.m_77762_();
            }
        }
        // one that was only meant to stand on an island that is not its own any more
        Map<Find, Long> isles = VaultIsles.of(seed);
        saved.islands.replaceAll((island, all) -> all.stream().noneMatch(s -> stray(s, island, isles)) ? all : new ArrayList<>(all.stream().filter(s -> !stray(s, island, isles)).toList()));
    }

    private static boolean stray(OldWorld.Site s, long island, Map<Find, Long> isles) {
        return s.find.vault() && s.state == OldWorld.WAITS && !Long.valueOf(island).equals(isles.get(s.find));
    }

    /**
     * A world with more vaults than one of each, gone through once: of each kind the one that stays is the one somebody has begun on, else
     * the one the most have found, else the nearest to the middle of the world. The others go as any find goes that is one too many, and
     * give their land back; what was only meant to be is forgotten.
     */
    private static void few(ServerLevel level, Saved saved) {
        saved.three = true;
        saved.vaulted.clear();
        for (Find kind : VaultIsles.KINDS) {
            OldWorld.Site keep = null;
            double most = Double.NEGATIVE_INFINITY;
            for (Map.Entry<Long, List<OldWorld.Site>> one : saved.islands.entrySet()) {
                String key = key(one.getKey(), kind);
                long finders = saved.found.values().stream().filter(f -> f.contains(key)).count();
                for (OldWorld.Site s : one.getValue()) {
                    double score = (VaultServer.begun(level, s.seed) ? 1.0E12 : 0.0) + finders * 1.0E8 - Math.hypot(s.midX(), s.midZ());
                    if (s.find == kind && (s.state == OldWorld.STANDS || s.state == OldWorld.RISES) && score > most) {
                        most = score;
                        keep = s;
                    }
                }
            }
            OldWorld.Site stays = keep;
            saved.islands.replaceAll((island, all) -> OldWorld.without(all, s -> s.find == kind && s != stays));
        }
        Seals.stale();
        saved.m_77762_();
    }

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
                saved.hamlets.add(one.getKey());
                saved.thin.add(one.getKey());
                saved.m_77762_();
            }
            return sites != null;
        });
    }

    /** The island of cell (i, j) worked out if it is not yet. */
    private static void ask(ServerLevel level, Saved saved, int i, int j) {
        long island = Islands.of(i, j);
        if (saved.islands.containsKey(island)) {
            thin(level, saved, island);
        }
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

    /** An island that was given more finds than an island now is keeps one great one and one small one; one where nothing stands yet is worked out anew. */
    private static void thin(ServerLevel level, Saved saved, long island) {
        if (saved.thin.contains(island) || WORK.stream().anyMatch(w -> w.island == island) || MOVED.stream().anyMatch(m -> m.island == island)) {
            return;
        }
        saved.thin.add(island);
        saved.m_77762_();
        List<OldWorld.Site> all = saved.islands.get(island);
        if (all.stream().noneMatch(s -> s.state == OldWorld.STANDS || s.state == OldWorld.RISES || s.state == OldWorld.GOES)) {
            saved.islands.remove(island);
            saved.vaulted.remove(island);
            saved.hamlets.remove(island);
            return;
        }
        double[] is = island((int) (island >> 32), (int) island, level.m_7328_());
        if (is != null) {
            saved.islands.put(island, OldWorld.thinned(is, level.m_7328_(), all));
            Seals.stale();
        }
    }

    /** An island worked out before it was a vault's looks for ground for it, once, if nothing else great stands on it. */
    private static void later(ServerLevel level, Saved saved, long island) {
        if (!saved.vaulted.add(island)) {
            ruined(level, saved, island);
            return;
        }
        saved.m_77762_();
        if (OldWorld.greatOne(saved.islands.get(island))) {
            return;
        }
        long seed = level.m_7328_();
        double[] is = island((int) (island >> 32), (int) island, seed);
        if (is != null) {
            OldWorld.Land land = land(level);
            List<OldWorld.Site> all = List.copyOf(saved.islands.get(island));
            MOVED.add(new Moved(island, aside(() -> OldWorld.vault(is, seed, land, all), "a vault placed")));
        }
    }

    /** An island worked out before there were ruined villages is asked for its own, once, when nothing else is being placed on it. */
    private static void ruined(ServerLevel level, Saved saved, long island) {
        if (saved.hamlets.contains(island) || MOVED.stream().anyMatch(m -> m.island == island)) {
            return;
        }
        saved.hamlets.add(island);
        saved.m_77762_();
        long seed = level.m_7328_();
        double[] is = island((int) (island >> 32), (int) island, seed);
        if (is != null) {
            OldWorld.Land land = land(level);
            List<OldWorld.Site> all = List.copyOf(saved.islands.get(island));
            CompletableFuture<List<OldWorld.Site>> both = aside(() -> OldWorld.hamlets(is, seed, land, all), "ruined villages placed");
            for (int k = 0; k < 2; k++) {
                int n = k;
                MOVED.add(new Moved(island, both.thenApply(of -> of == null || of.size() <= n ? null : of.get(n))));
            }
        }
    }

    /** The island of cell (i, j) as world/VillageGround.island gives it, or null. */
    private static double[] island(int i, int j, long seed) {
        double[] held = IslandField.held(i, j, seed);
        return held == null ? null : new double[] {held[0], held[1], held[2], held[3], held[4], held[5], i, j};
    }

    /** The lie of the land as it is made, chunks or no chunks: asked on the finds' own thread, as the land's making is on its own. */
    static OldWorld.Land land(ServerLevel level) {
        return LandHeights.of(level);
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
        Groundwork.What what = null;
        double least = Double.MAX_VALUE;
        boolean fresh = false;
        for (long one : about) {
            for (OldWorld.Site s : saved.islands.getOrDefault(one, List.of())) {
                Groundwork.What next = next(saved, one, s);
                double near = next == null ? NEAR : nearest(level, s);
                // what is to stand comes before what is done to the land of the others
                double rank = near + (next == Groundwork.What.RAISED || next == Groundwork.What.OWN ? 0.0 : NEAR);
                if (near >= NEAR || rank >= least || !loaded(level, s)) {
                    continue;
                }
                boolean raised = next == Groundwork.What.RAISED;
                boolean young = raised && young(level, s);
                boolean begun = next == Groundwork.What.CLEARED && saved.progress.containsKey(key(one, s.find));
                boolean clear = s.state == OldWorld.RISES || begun && near >= CLEAR_UNSEEN || near >= (raised ? young || SENT.contains(key(one, s.find)) ? CLEAR_YOUNG : CLEAR_RISES : CLEAR_SEEN)
                    || near >= (raised ? CLEAR_UNSEEN : CLEAR_YARD) && unseen(level, s);
                if (clear && (next == Groundwork.What.ROUND || !held(level, s))) {
                    best = s;
                    island = one;
                    what = next;
                    least = rank;
                    fresh = young;
                }
            }
        }
        if (best != null) {
            WORK.add(new Work(level, what, island, best, fresh));
        }
    }

    /** What is to be done about the find {@code s} next; null: nothing. */
    private static Groundwork.What next(Saved saved, long island, OldWorld.Site s) {
        boolean worked = saved.round.contains(key(island, s.find));
        return switch (s.state) {
            case OldWorld.WAITS -> Groundwork.What.RAISED;
            case OldWorld.RISES -> worked ? Groundwork.What.OWN : Groundwork.What.RAISED;
            case OldWorld.STANDS -> worked ? null : Groundwork.What.ROUND;
            case OldWorld.GOES -> Groundwork.What.CLEARED;
            default -> null;
        };
    }

    static String key(long island, Find find) {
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
        double[] over = s.find.large() ? new double[] {2.5, 14.0, 32.0} : new double[] {2.5, 9.0};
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

    // ------------------------------------------------------------------------------------------------------------------ the work itself
    /** One tick's share of {@code work}; false once there is no more to do. */
    private static boolean step(ServerLevel level, Work work, long until) {
        if (!work.carving.isDone() || !work.lie.isDone()) {
            return true;
        }
        Carving of = work.carving.join();
        if (of == null || work.what == Groundwork.What.CLEARED && work.lie.join() == null) {
            // reported already: not tried again and again
            if (work.what == Groundwork.What.RAISED || work.what == Groundwork.What.OWN) {
                work.site.state = OldWorld.NEVER;
                Seals.stale();
            } else {
                stays(level, work);
            }
            saved(level).m_77762_();
            return false;
        }
        if (!loaded(level, work.site)) {
            return false; // its ground has gone again: gone on with another time
        }
        work.plot.fresh();
        if (work.columns == null) {
            if (work.what == Groundwork.What.RAISED && !work.stands) {
                int free = TownWorks.free(level, work.site.x0 - 4, work.site.z0 - 4, work.site.x1 + 4, work.site.z1 + 4);
                if (free < 0) {
                    return true; // where the island's town lies is being worked out
                }
                if (free == 0) {
                    return refuse(level, work);
                }
            }
            if (work.what == Groundwork.What.RAISED && !work.stands && taken(level, work, of)) {
                return refuse(level, work);
            }
            if ((work.what == Groundwork.What.ROUND || work.what == Groundwork.What.CLEARED) && taken(level, work, of)) {
                stays(level, work);
                return false;
            }
            Woods.Mine mine = work.stands ? Groundwork.mine(work.plot, of, work.site) : (x, y, z) -> false;
            // of work begun before, what is done is the find's own; else what its first works strewed is
            BitSet done = saved(level).progress.getOrDefault(key(work.island, work.site.find), new BitSet[] {new BitSet()})[0];
            Surroundings.Strewn strewn = (x, z, name) -> work.stands && (done.get(Groundwork.index(work.site, x, z)) || Groundwork.strewn(of, work.site, x, z, name));
            work.land = new Surroundings<>(work.plot, mine, strewn, work.site.seed);
            // where somebody may have built every column is looked at
            work.columns = order(level, work.site, MARGIN, work.young ? 2 : 1);
        }
        boolean[] more = {true};
        if (work.phase >= WORKS && work.site.find.vault()) {
            Seals.within(() -> more[0] = share(level, work, of, until));
        } else {
            more[0] = share(level, work, of, until);
        }
        return more[0];
    }

    /** Column after column until the tick's share is used up; false once there is no more to do. */
    private static boolean share(ServerLevel level, Work work, Carving of, long until) {
        if (work.phase >= WORKS) {
            spare(level, work);
            saved(level).m_77762_();
        }
        while (work.phase == PLANTS) {
            if (!work.ground.grow()) {
                finish(level, work);
                return false;
            }
            if (System.nanoTime() >= until) {
                return true;
            }
        }
        while (work.at < work.columns.length) {
            int[] c = work.columns[work.at++];
            if (work.phase == LOOKS) {
                look(work, of, c[0], c[1]);
            } else if (work.phase == ASKS && !sealed(work.site, c[0], c[1])) {
                work.theirs += Groundwork.foreign(work.plot, of, work.site, c[0], c[1]);
            } else if (work.phase > ASKS && work.treasure.stream().noneMatch(t -> Math.hypot(t[0] - c[0] - 0.5, t[1] - c[1] - 0.5) < TREASURE)) {
                work.ground.column(c[0], c[1]);
                for (int[] store : work.ground.stores()) {
                    fill(level, work.site, new BlockPos(store[0], store[1], store[2]));
                }
            }
            if (System.nanoTime() >= until) {
                return true;
            }
        }
        work.at = 0;
        if (work.phase == LOOKS && work.what == Groundwork.What.CLEARED) {
            work.phase = ASKS;
            work.columns = order(level, work.site, CLEARED, 1);
            return true;
        }
        if (work.phase == WORKS) {
            work.phase = PLANTS;
            return true;
        }
        return begin(level, work, of);
    }

    /** How far round a find that goes its ground was worked, and is put back. */
    private static final int CLEARED = 13;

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

    /** Whether somebody's chest, furnace or bed stands on its land or near it, or something hangs there, or the town means to build there. */
    private static boolean taken(ServerLevel level, Work work, Carving of) {
        OldWorld.Site s = work.site;
        if (!work.stands && TownGrowth.means(level, s.x0 - 4, s.z0 - 4, s.x1 + 4, s.z1 + 4)) {
            return true;
        }
        if (work.young) {
            return false;
        }
        int more = work.what == Groundwork.What.CLEARED ? CLEARED : MARGIN;
        AABB all = new AABB(s.x0 - more, s.y - 20.0, s.z0 - more, s.x1 + 1.0 + more, s.y + 80.0, s.z1 + 1.0 + more);
        if (work.stands && (!level.m_45976_(HangingEntity.class, all).isEmpty() || !level.m_45976_(ArmorStand.class, all).isEmpty())) {
            return true;
        }
        Woods.Mine mine = Groundwork.mine(work.plot, of, s);
        int low = s.y + Math.min(-12, s.find.vault() ? s.find.deep() : 0);
        return !chunks(level, s, chunk -> {
            for (BlockPos at : chunk.m_62954_().keySet()) {
                int x = at.m_123341_();
                int y = at.m_123342_();
                int z = at.m_123343_();
                if (y > low && !(work.stands && sealed(s, x, z)) && x >= s.x0 - more && x <= s.x1 + more && z >= s.z0 - more && z <= s.z1 + more && !level.m_8055_(at).m_204336_(LandPlot.GROWN)
                    && !(work.stands && (mine.test(x, y, z) || work.what == Groundwork.What.ROUND && !Groundwork.tells(work.what, true, of, s, x, z)))) {
                    return false;
                }
            }
            return true;
        });
    }

    /** Whether the column (x, z) is of a vault's precinct, where nobody but the vault itself can have changed anything (server/Seals). */
    private static boolean sealed(OldWorld.Site s, int x, int z) {
        return s.find.vault() && x >= s.x0 - Seals.ROUND && x <= s.x1 + Seals.ROUND && z >= s.z0 - Seals.ROUND && z <= s.z1 + Seals.ROUND;
    }

    /** What stands is left as it is, its land too, from now on: somebody has built there. */
    private static void stays(ServerLevel level, Work work) {
        Saved saved = saved(level);
        work.site.state = OldWorld.STANDS;
        saved.round.add(key(work.island, work.site.find));
        saved.progress.remove(key(work.island, work.site.find));
        saved.m_77762_();
        Seals.stale();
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
            if (site != null && OldWorld.room(saved.islands.getOrDefault(one.island, List.of()), site)) {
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

    /** A column of the land looked over: how high it lies, what covers it and grows there, whether it is as nature made it. */
    private static void look(Work work, Carving of, int x, int z) {
        OldWorld.Site s = work.site;
        if (Groundwork.tells(work.what, work.stands, of, s, x, z)) {
            int y = work.land.look(x, z);
            if (x >= s.x0 && x <= s.x1 && z >= s.z0 && z <= s.z1) {
                work.levels.add(y);
            }
        }
    }

    /** Its land looked over: given up, or begun on the level the land really has. False when there is no more to do. */
    private static boolean begin(ServerLevel level, Work work, Carving of) {
        OldWorld.Site s = work.site;
        Saved saved = saved(level);
        if (work.what == Groundwork.What.ROUND && work.land.made() > 0 || work.theirs > 0) {
            stays(level, work);
            return false;
        }
        if (!work.stands) {
            work.levels.sort(null);
            int n = work.levels.size();
            if (work.land.odd() > work.land.columns() * ODD || (work.land.made() > 0 || !work.land.torches().isEmpty()) && !work.young || n == 0 || work.levels.get(n - 1 - n / 50) - work.levels.get(n / 50) > s.find.rise + 9) {
                return refuse(level, work);
            }
            if (nearest(level, s) < CLEAR_YOUNG * 0.5) {
                return false; // somebody has walked in meanwhile: another time
            }
            OldWorld.Site now = s.at(work.levels.get(n / 2) + 1);
            now.state = OldWorld.RISES;
            saved.islands.computeIfPresent(work.island, (island, all) -> {
                List<OldWorld.Site> next = new ArrayList<>(all);
                next.replaceAll(o -> o == s ? now : o);
                return next;
            });
            work.site = now;
            out(level, work);
        }
        if (work.what == Groundwork.What.CLEARED) {
            out(level, work);
            if (!emptied(level, work, of)) {
                stays(level, work);
                return false;
            }
        }
        for (BuriedChest chest : level.m_45976_(BuriedChest.class, new AABB(s.x0 - MARGIN, s.y - 30.0, s.z0 - MARGIN, s.x1 + 1.0 + MARGIN, s.y + 60.0, s.z1 + 1.0 + MARGIN))) {
            work.treasure.add(new double[] {chest.m_20185_(), chest.m_20189_()});
        }
        if (work.what == Groundwork.What.ROUND) {
            work.land.torches().forEach(t -> work.treasure.add(new double[] {t[0] + 0.5, t[1] + 0.5}));
        }
        BitSet[] so = saved.progress.computeIfAbsent(key(work.island, s.find), k -> new BitSet[] {new BitSet(), new BitSet()});
        work.ground = new Groundwork<>(work.what, work.plot, of, work.site, work.land, work.lie.join(), work.stands, so[0], so[1]);
        work.columns = order(level, work.site, MARGIN, 1);
        work.phase = WORKS;
        saved.m_77762_();
        return true;
    }

    /** Whoever stands on its land steps out before its front. */
    private static void out(ServerLevel level, Work work) {
        OldWorld.Site s = work.site;
        double[] out = s.front(work.what == Groundwork.What.CLEARED ? CLEARED + 2.0 : 4.0);
        int y = work.plot.ground((int) Math.floor(out[0]), (int) Math.floor(out[1])) + 1;
        AABB all = new AABB(s.x0, s.y - 20.0, s.z0, s.x1 + 1.0, s.y + 80.0, s.z1 + 1.0);
        for (LivingEntity one : level.m_45976_(LivingEntity.class, all)) {
            if (!(one instanceof ServerPlayer) && !BossGuard.immovable(one)) {
                one.m_6021_(out[0], y, out[1]);
            }
        }
    }

    /** Whoever walks onto its land while it is worked neither falls hard nor is walled in nor buried. */
    private static void spare(ServerLevel level, Work work) {
        OldWorld.Site s = work.site;
        for (ServerPlayer p : level.m_6907_()) {
            if (s.away(p.m_20185_(), p.m_20189_()) < MARGIN + 2.0) {
                p.f_19789_ = 0.0F;
            }
        }
        AABB all = new AABB(s.x0 - MARGIN, s.y - 30.0, s.z0 - MARGIN, s.x1 + 1.0 + MARGIN, s.y + 80.0, s.z1 + 1.0 + MARGIN);
        for (LivingEntity one : level.m_45976_(LivingEntity.class, all)) {
            if (one.m_5830_() && !one.m_5833_() && !BossGuard.immovable(one)) {
                double[] to = s.away(one.m_20185_(), one.m_20189_()) < 2.0 && work.what != Groundwork.What.CLEARED ? s.front(4.0) : new double[] {one.m_20185_(), one.m_20189_()};
                one.m_6021_(to[0], work.plot.ground((int) Math.floor(to[0]), (int) Math.floor(to[1])) + 1, to[1]);
            }
        }
    }

    /**
     * What lies in the chests of a find that goes: gone with it where nobody has ever been; else put together in chests on the untouched ground
     * beside it, and nothing is lost. False when there is no room for those: then it stays.
     */
    private static boolean emptied(ServerLevel level, Work work, Carving of) {
        OldWorld.Site s = work.site;
        String key = key(work.island, s.find);
        boolean been = saved(level).found.values().stream().anyMatch(f -> f.contains(key));
        List<Container> stores = new ArrayList<>();
        List<ItemStack> in = new ArrayList<>();
        chunks(level, s, chunk -> {
            chunk.m_62954_().forEach((at, entity) -> {
                if (entity instanceof Container store && s.away(at.m_123341_() + 0.5, at.m_123343_() + 0.5) < CLEARED && at.m_123342_() >= s.y + of.y0) {
                    stores.add(store);
                    RuinChests.free(entity);
                }
            });
            return true;
        });
        for (Container store : stores) {
            for (int k = 0; k < store.m_6643_(); k++) {
                if (!store.m_8020_(k).m_41619_()) {
                    in.add(store.m_8020_(k).m_41777_());
                }
            }
        }
        if (been && !in.isEmpty()) {
            List<BlockPos> spots = spots(work, (in.size() + 26) / 27);
            if (spots.isEmpty()) {
                return false;
            }
            for (int k = 0; k < spots.size(); k++) {
                level.m_7731_(spots.get(k), state("minecraft:chest").m_60717_(turned(s.turn + 2 & 3)), 3);
                if (level.m_7702_(spots.get(k)) instanceof Container chest) {
                    for (int i = 0; i < 27 && k * 27 + i < in.size(); i++) {
                        chest.m_6836_(i, in.get(k * 27 + i));
                    }
                } else {
                    return false;
                }
            }
        }
        for (Container store : stores) {
            for (int k = 0; k < store.m_6643_(); k++) {
                store.m_6836_(k, ItemStack.f_41583_);
            }
        }
        return true;
    }

    /** {@code n} places for a chest beside its land, on ground that is not worked, no two of them touching; none if there are not so many. */
    private static List<BlockPos> spots(Work work, int n) {
        List<BlockPos> out = new ArrayList<>();
        for (int side = 0; side < 4 && out.size() < n; side++) {
            OldWorld.Site s = work.site;
            double[] from = new OldWorld.Site(s.find, s.seed, s.x, s.y, s.z, s.turn + side & 3, new int[] {s.x0, s.z0, s.x1, s.z1}, s.state).front(CLEARED + 3.0);
            for (int k = 0; k < 24 && out.size() < n; k++) {
                int x = (int) Math.floor(from[0]) + (k % 6 - 3) * 2;
                int z = (int) Math.floor(from[1]) + (k / 6 - 2) * 2;
                int y = work.plot.ground(x, z);
                int over = work.plot.kind(work.plot.at(x, y + 1, z));
                if ((x < s.x0 - CLEARED - 1 || x > s.x1 + CLEARED + 1 || z < s.z0 - CLEARED - 1 || z > s.z1 + CLEARED + 1) && work.plot.known(x, z) && work.plot.kind(work.plot.at(x, y, z)) == Plot.GROUND && work.plot.kind(work.plot.at(x, y + 2, z)) == Plot.AIR
                    && (over == Plot.AIR || over == Plot.PLANT || over == Plot.SNOW)) {
                    out.add(new BlockPos(x, y + 1, z));
                }
            }
        }
        return out.size() < n ? List.of() : out;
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

    /** {@code state} with {@code name} set to {@code value}, as it is where it has no such thing. */
    static BlockState with(BlockState state, String name, String value) {
        return with(state, state.m_60734_().m_49965_().m_61081_(name), value);
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, String value) {
        Optional<T> to = property == null ? Optional.empty() : property.m_6215_(value);
        return to.isEmpty() ? state : state.m_61124_(property, to.get());
    }

    /** A chest or barrel of the find's has been set: each player finds their own things in it. */
    private static void fill(ServerLevel level, OldWorld.Site site, BlockPos at) {
        RuinChests.keep(level, at, site.find);
    }

    /** It stands, or the land lies again as it did before it. */
    private static void finish(ServerLevel level, Work work) {
        spare(level, work);
        Saved saved = saved(level);
        String key = key(work.island, work.site.find);
        saved.progress.remove(key);
        if (work.what == Groundwork.What.CLEARED) {
            saved.islands.computeIfPresent(work.island, (island, all) -> {
                List<OldWorld.Site> next = new ArrayList<>(all);
                next.remove(work.site);
                return next;
            });
            for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
                if (saved.found.getOrDefault(p.m_20148_(), Set.of()).contains(key)) {
                    chart(saved, p); // no mark on a chart where nothing stands
                }
            }
        } else {
            work.site.state = OldWorld.STANDS;
            saved.round.add(key);
            if (work.what == Groundwork.What.RAISED && !work.stands) {
                saved.gilt.add(key); // put up as it is to be, from the first block on
            }
            SENT.remove(key);
        }
        Seals.stale();
        saved.m_77762_();
    }

    /** Whether what stands under {@code key} has been gone through for what a player could grow rich on; and that it has. */
    static boolean gilt(ServerLevel level, String key) {
        return saved(level).gilt.contains(key);
    }

    static void gilded(ServerLevel level, String key) {
        saved(level).gilt.add(key);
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

    /** The vaults whose place is known, standing or to be; one whose island has not been worked out yet is asked after. */
    static List<OldWorld.Site> settled(ServerLevel level) {
        Saved saved = saved(level);
        List<OldWorld.Site> out = new ArrayList<>();
        VaultIsles.of(level.m_7328_()).forEach((kind, isle) -> {
            List<OldWorld.Site> of = saved.islands.getOrDefault(isle, List.of()).stream().filter(s -> s.find == kind && s.state != OldWorld.NEVER && s.state != OldWorld.GOES).toList();
            if (of.isEmpty()) {
                ask(level, saved, (int) (isle >> 32), (int) (long) isle);
            }
            out.addAll(of);
        });
        return out;
    }

    /** Every vault that stands, wherever. */
    static List<OldWorld.Site> vaults(ServerLevel level) {
        List<OldWorld.Site> out = new ArrayList<>();
        for (List<OldWorld.Site> all : saved(level).islands.values()) {
            for (OldWorld.Site s : all) {
                if (s.find.vault() && s.state == OldWorld.STANDS) {
                    out.add(s);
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
            if (s.state != OldWorld.STANDS || s.away(player.m_20185_(), player.m_20189_()) > (s.find.large() ? FOUND_GREAT : FOUND_SMALL)) {
                continue;
            }
            Ashore.found(player, s.find.key(), key(island, s.find)); // whoever walks with them has something to say of it
            if (!saved.found.computeIfAbsent(player.m_20148_(), id -> new LinkedHashSet<>()).add(key(island, s.find))) {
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
        chart(saved, player);
        for (String kind : kinds(saved, player)) {
            Quests.known(player, com.hexhaki.piece.quest.Deed.RUIN, kind);
        }
    }

    /** Every find the player has made that stands, for their chart. */
    private static void chart(Saved saved, ServerPlayer player) {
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
        near.removeIf(s -> s.state == OldWorld.NEVER || s.state == OldWorld.GOES);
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
        if (find.vault()) {
            Say.to(player, Say.Look.NOTE, "", "Looking for " + find.label + " ...");
            SEARCHES.put(player.m_20148_(), new Search(find, islands));
            return;
        }
        for (int i = ci - SEARCH; i <= ci + SEARCH; i++) {
            for (int j = cj - SEARCH; j <= cj + SEARCH; j++) {
                double[] is = IslandField.held(i, j, seed);
                if (is != null) {
                    // first those that are meant to have it, the nearest first
                    islands.add(new double[] {i, j, Math.hypot(is[0] - player.m_20185_(), is[1] - player.m_20189_()) + (OldWorld.meant(island(i, j, seed), seed, find) ? 0.0 : 1.0E6)});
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
        if (search.find.vault()) {
            // the one there is: while its island is being asked for ground, or the next one is, it is waited for
            Long isle = VaultIsles.of(level.m_7328_()).get(search.find);
            if (isle == null || search.at++ > SEARCH_LAST) {
                Say.to(player, Say.Look.NOTE, "", "No island has ground for " + search.find.label + ".");
                return false;
            }
            for (OldWorld.Site s : saved.islands.getOrDefault(isle, List.of())) {
                if (s.find == search.find && s.state != OldWorld.NEVER && s.state != OldWorld.GOES) {
                    SENT.add(key(isle, s.find));
                    send(level, player, s);
                    return false;
                }
            }
            ask(level, saved, (int) (isle >> 32), (int) (long) isle);
            return true;
        }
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
                if (s.find == search.find && s.state != OldWorld.NEVER && s.state != OldWorld.GOES) {
                    SENT.add(key(island, s.find));
                    send(level, player, s);
                    return false;
                }
            }
        }
        Say.to(player, Say.Look.NOTE, "", "No island near here has " + search.find.label + ".");
        return false;
    }

    /** {@code player} on the way to {@code s}: set down before it once its land is there, on dry ground if there is any. */
    private static void send(ServerLevel level, ServerPlayer player, OldWorld.Site s) {
        send(level, player, s, s.find.large() ? 34.0 : 18.0);
    }

    /** The same, {@code off} blocks before it, or as much nearer as its shore asks for. */
    private static void send(ServerLevel level, ServerPlayer player, OldWorld.Site s, double off) {
        double[] to = s.front(off);
        Crossing.to(player, level, to[0], to[1], p -> {
            boolean dry = new LandPlot(level).ground((int) Math.floor(to[0]), (int) Math.floor(to[1])) >= level.m_5736_() - 1;
            if (dry || off - 4.0 < CLEAR_YOUNG + 2.0) {
                set(level, p, s, to);
            } else {
                send(level, p, s, off - 4.0);
            }
        });
    }

    private static void set(ServerLevel level, ServerPlayer player, OldWorld.Site s, double[] to) {
        double y = Math.max(level.m_5736_(), Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(to[0]), (int) Math.floor(to[1])));
        float yaw = (float) Math.toDegrees(Math.atan2(-(s.midX() - to[0]), s.midZ() - to[1]));
        player.m_8999_(level, to[0], y + 0.5, to[1], yaw, -8.0F);
        Say.to(player, Say.Look.NOTE, "", s.find.label + ".");
    }
}
