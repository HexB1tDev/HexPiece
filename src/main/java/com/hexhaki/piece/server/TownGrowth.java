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

import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.town.Growth;
import com.hexhaki.piece.town.Town;
import com.hexhaki.piece.treasure.BuriedChest;
import com.hexhaki.piece.treasure.TreasureRules;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.VillageGround;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The islands' towns grow (town/Growth): once a player is near one, new or as old as the world, its land is looked over a chunk at a time,
 * room is found for its mayor's manor, its noble's estate and its further rows of houses, and they are built one after another, each when its
 * ground is loaded and no player stands by, out of everyone's sight as long as that can be waited for. Only natural ground is ever built on
 * (tags growth/natural, growth/grown, growth/under): where a player has built, dug a cellar's hatch or laid a path meanwhile, that building is
 * given up. The plan is kept with the world, so a town grows once, and goes on where it was left.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class TownGrowth {
    static final String DATA = "hexhaki_town_growth";
    /** How near a town's middle a player wakes its growth (blocks). */
    static final double NEAR = 200.0;
    static final long LOOK = 40L;
    /** The chunks looked over a tick, and the rows of a plot's ground made ready a tick. */
    static final int CHUNKS = 3;
    static final int GROUND_ROWS = 6;
    /** The land counts as seen when this share of its chunks this near its middle is. */
    static final double SEEN = 0.94;
    static final double SEEN_WITHIN = 116.0;
    /** The pause between two buildings (ticks); how long one waits to be out of sight; how near a player may be to one going up unseen or seen. */
    static final long PAUSE = 30L;
    static final long PATIENCE = 900L;
    static final double CLEAR_UNSEEN = 14.0;
    static final double CLEAR_SEEN = 48.0;
    /** How far round a building the ground is sloped to it. */
    static final int SLOPE = 4;
    private static final TagKey<Block> NATURAL = tag("natural");
    private static final TagKey<Block> GROWN = tag("grown");
    private static final TagKey<Block> UNDER = tag("under");
    private static final TagKey<Block> TREES = tag("trees");
    /** Ground that is earth under its top block. */
    private static final java.util.Set<String> EARTH = java.util.Set.of("grass_block", "podzol", "mycelium", "snow_block", "moss_block", "dirt_path");
    /** Set without a word to the blocks beside it. */
    private static final int QUIET = 2 | 16;
    /** Who moves into a row's house: as often as not someone with no trade. */
    private static final int[] FOLK = {0, 1, 2, 3, 4, 5, 8, 9, 10, 11, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31};
    private static final Map<Long, Work> WORK = WorldMemory.of(new HashMap<>());

    static final class Saved extends SavedData {
        final Map<Long, List<Growth.Plot>> towns = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = tag.m_128451_("Count");
            for (int i = 0; i < n; i++) {
                saved.towns.put(tag.m_128454_("Island" + i), Growth.read(tag.m_128461_("Plots" + i)));
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int i = 0;
            for (Map.Entry<Long, List<Growth.Plot>> one : this.towns.entrySet()) {
                tag.m_128356_("Island" + i, one.getKey());
                tag.m_128359_("Plots" + i, Growth.text(one.getValue()));
                i++;
            }
            tag.m_128405_("Count", i);
            return tag;
        }
    }

    /** A town being looked over, planned or built, for as long as someone is near it. */
    static final class Work {
        final long island;
        final int chunkX;
        final int chunkZ;
        /** Its kind, once its start is found; null while its chunk is not loaded, "" if no town stands there. */
        String style;
        int midX;
        int midZ;
        Growth.Land land;
        boolean[] within;
        List<int[]> chunks;
        int seen;
        int least;
        Growth.Planner planner;
        List<Growth.Plot> plots;
        long next;
        long since;
        Growth.Plot now;
        int row;

        Work(long island, int chunkX, int chunkZ) {
            this.island = island;
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
        }
    }

    private TownGrowth() {
    }

    private static TagKey<Block> tag(String name) {
        return TagKey.m_203882_(Registries.f_256747_, new ResourceLocation("hexhaki", "growth/" + name));
    }

    private static Saved saved(ServerLevel level) {
        return level.m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    static BlockState state(String id) {
        return ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft", id)).m_49966_();
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        if (now % LOOK == 0L) {
            wake(level);
        }
        for (Work work : new ArrayList<>(WORK.values())) {
            step(level, work, now);
        }
    }

    /** The towns players are near are at work, the others rest. */
    private static void wake(ServerLevel level) {
        long seed = level.m_7328_();
        Map<Long, int[]> near = new HashMap<>();
        for (ServerPlayer p : level.m_6907_()) {
            int[] c = p.m_5833_() ? null : VillageGround.chosen(p.m_20185_(), p.m_20189_(), seed);
            if (c != null && Math.hypot(c[0] * 16.0 + 8.0 - p.m_20185_(), c[1] * 16.0 + 8.0 - p.m_20189_()) < NEAR) {
                near.put(Islands.id(p.m_20185_(), p.m_20189_(), seed), c);
            }
        }
        WORK.values().removeIf(work -> !near.containsKey(work.island) && work.now == null);
        for (Map.Entry<Long, int[]> one : near.entrySet()) {
            WORK.computeIfAbsent(one.getKey(), island -> new Work(island, one.getValue()[0], one.getValue()[1]));
        }
    }

    private static void step(ServerLevel level, Work work, long now) {
        if (work.style == null) {
            if (now % LOOK == 0L) {
                find(level, work);
            }
        } else if (work.style.isEmpty()) {
            return;
        } else if (work.plots != null) {
            build(level, work, now);
        } else if (work.planner != null) {
            if (now % 4L == 0L && !work.planner.step()) {
                work.plots = work.planner.plots();
                work.planner = null;
                work.land = null;
                Saved saved = saved(level);
                saved.towns.put(work.island, work.plots);
                saved.m_77762_();
            }
        } else {
            survey(level, work, now);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the town's own ground
    /** Which kind of town stands here, and where its pieces are. */
    private static void find(ServerLevel level, Work work) {
        if (!level.m_46749_(BlockPos.m_274561_(work.chunkX * 16.0 + 8.0, 64.0, work.chunkZ * 16.0 + 8.0))) {
            return;
        }
        List<Growth.Plot> known = saved(level).towns.get(work.island);
        for (String style : new String[] {"europe", "greece"}) {
            Structure structure = level.m_9598_().m_175515_(Registries.f_256944_).m_7745_(
                new ResourceLocation("hexhaki", style.equals("europe") ? "sea_village" : "sea_village_greece"));
            StructureStart start = structure == null ? null : level.m_6325_(work.chunkX, work.chunkZ).m_213652_(structure);
            if (start == null || !start.m_73603_()) {
                continue;
            }
            work.style = style;
            if (known != null) {
                work.plots = known;
                return;
            }
            BoundingBox all = start.m_73601_();
            work.midX = (all.m_162395_() + all.m_162399_()) / 2;
            work.midZ = (all.m_162398_() + all.m_162401_()) / 2;
            work.land = new Growth.Land(work.midX, work.midZ);
            work.within = new boolean[work.land.kind.length];
            for (StructurePiece piece : start.m_73602_()) {
                BoundingBox box = piece.m_73547_();
                for (int z = box.m_162398_(); z <= box.m_162401_(); z++) {
                    for (int x = box.m_162395_(); x <= box.m_162399_(); x++) {
                        int k = work.land.index(x, z);
                        if (k >= 0) {
                            work.within[k] = true;
                        }
                    }
                }
            }
            work.chunks = new ArrayList<>();
            int reach = Growth.REACH >> 4;
            for (int cx = (work.midX >> 4) - reach; cx <= (work.midX >> 4) + reach; cx++) {
                for (int cz = (work.midZ >> 4) - reach; cz <= (work.midZ >> 4) + reach; cz++) {
                    work.chunks.add(new int[] {cx, cz});
                    work.least += Math.hypot(cx * 16.0 + 8.0 - work.midX, cz * 16.0 + 8.0 - work.midZ) < SEEN_WITHIN ? 1 : 0;
                }
            }
            work.least = (int) Math.ceil(work.least * SEEN);
            return;
        }
        work.style = "";
    }

    /** The chunks loaded and not looked over yet, a few a tick; the planning begins once the town's own surroundings are all known. */
    private static void survey(ServerLevel level, Work work, long now) {
        int done = 0;
        for (int i = work.chunks.size() - 1; i >= 0 && done < CHUNKS; i--) {
            int[] c = work.chunks.get(i);
            if (!level.m_46749_(BlockPos.m_274561_(c[0] * 16.0 + 8.0, 64.0, c[1] * 16.0 + 8.0))) {
                continue;
            }
            work.chunks.remove(i);
            done++;
            work.seen += Math.hypot(c[0] * 16.0 + 8.0 - work.midX, c[1] * 16.0 + 8.0 - work.midZ) < SEEN_WITHIN ? 1 : 0;
            for (int x = c[0] * 16; x < c[0] * 16 + 16; x++) {
                for (int z = c[1] * 16; z < c[1] * 16 + 16; z++) {
                    int k = work.land.index(x, z);
                    if (k >= 0) {
                        int y = ground(level, x, z);
                        BlockState on = level.m_8055_(new BlockPos(x, y, z));
                        work.land.set(x, z, y, work.within[k] ? street(on) ? Growth.STREET : Growth.TAKEN
                            : on.m_204336_(NATURAL) ? Growth.FREE : Growth.TAKEN);
                    }
                }
            }
        }
        if (done == 0 && work.seen >= work.least) {
            work.planner = new Growth.Planner(work.land, work.style, work.midX, work.midZ, level.m_7328_() ^ work.island * 0x9E3779B97F4A7C15L);
        }
    }

    /** The level of the top block of the ground at (x, z), under whatever grows there. */
    private static int ground(ServerLevel level, int x, int z) {
        int y = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        for (int k = 0; k < 40; k++, y--) {
            BlockState s = level.m_8055_(new BlockPos(x, y, z));
            if (!s.m_60795_() && !s.m_204336_(GROWN)) {
                break;
            }
        }
        return y;
    }

    /** What the two towns' streets are paved with. */
    private static boolean street(BlockState s) {
        return STREETS.contains(id(s));
    }

    private static final java.util.Set<String> STREETS = java.util.Set.of("gravel", "smooth_stone", "stone_bricks", "cracked_stone_bricks",
        "cobblestone", "andesite", "bricks", "dirt_path");

    /** One of Minecraft's own blocks by its name; "" for any other's. */
    private static String id(BlockState s) {
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(s.m_60734_());
        return id != null && id.m_135827_().equals("minecraft") ? id.m_135815_() : "";
    }

    // ------------------------------------------------------------------------------------------------------------------ building
    private static void build(ServerLevel level, Work work, long now) {
        if (work.now != null) {
            raise(level, work, now);
            return;
        }
        if (now < work.next) {
            return;
        }
        work.next = now + 20L;
        if (work.since == 0L) {
            work.since = now;
        }
        boolean left = false;
        for (Growth.Plot p : work.plots) {
            if (p.state != 0) {
                continue;
            }
            left = true;
            if (!loaded(level, p) || held(level, p)) {
                continue;
            }
            double near = nearest(level, p);
            if (near >= CLEAR_UNSEEN && unseen(level, p) || near >= CLEAR_SEEN && now - work.since > PATIENCE) {
                if (untouched(level, p)) {
                    work.now = p;
                    work.row = -SLOPE;
                } else {
                    p.state = 2;
                    saved(level).m_77762_();
                    tell(level, work, p);
                }
                return;
            }
        }
        if (!left) {
            work.next = Long.MAX_VALUE;
        }
    }

    private static boolean loaded(ServerLevel level, Growth.Plot p) {
        for (int x = p.x - 16; x <= p.x + p.wide() + 16; x += 8) {
            for (int z = p.z - 16; z <= p.z + p.deep() + 16; z += 8) {
                if (!level.m_46749_(BlockPos.m_274561_(x, 64.0, z))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Whether a treasure chest lies under its ground still, or a boss stands on it: it waits until that is dug up, or the boss is gone. */
    private static boolean held(ServerLevel level, Growth.Plot p) {
        AABB all = new AABB(p.x - 1.0, p.y - 16.0, p.z - 1.0, p.x + p.wide() + 1.0, p.y + 32.0, p.z + p.deep() + 1.0);
        return !level.m_45976_(BuriedChest.class, all).isEmpty() || level.m_45976_(LivingEntity.class, all).stream().anyMatch(BossGuard::immovable);
    }

    /** The level a chest is buried under at (x, z), whose ground's top is {@code top}: under the footing of a house that has come to stand there. */
    static int footing(ServerLevel level, int x, int z, int top) {
        for (List<Growth.Plot> town : saved(level).towns.values()) {
            for (Growth.Plot p : town) {
                if (p.state == 1 && p.holds(x, z, 0)) {
                    return p.y + 1 - p.building.under();
                }
            }
        }
        return top;
    }

    /** How far the nearest player is from its edge (blocks). */
    private static double nearest(ServerLevel level, Growth.Plot p) {
        double least = Double.MAX_VALUE;
        for (ServerPlayer player : level.m_6907_()) {
            double dx = Math.max(0.0, Math.abs(player.m_20185_() - p.midX()) - p.wide() / 2.0);
            double dz = Math.max(0.0, Math.abs(player.m_20189_() - p.midZ()) - p.deep() / 2.0);
            least = Math.min(least, Math.hypot(dx, dz));
        }
        return least;
    }

    /** Whether no player sees its ground nor where its walls and its roof will be. */
    private static boolean unseen(ServerLevel level, Growth.Plot p) {
        double[][] spots = {{p.midX(), p.midZ()}, {p.x + 1.0, p.z + 1.0}, {p.x + p.wide() - 1.0, p.z + p.deep() - 1.0},
            {p.x + 1.0, p.z + p.deep() - 1.0}, {p.x + p.wide() - 1.0, p.z + 1.0}};
        for (ServerPlayer player : level.m_6907_()) {
            for (double[] at : spots) {
                if (!player.m_5833_() && (Arrivals.sees(level, player, at[0], p.y + 2.5, at[1])
                    || Arrivals.sees(level, player, at[0], p.y + p.building.over() * 0.6, at[1])
                    || Arrivals.sees(level, player, at[0], p.y + p.building.over(), at[1]))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Whether its ground and the ground round it are as nature left them still: on top, and in all that is cut away for it. */
    private static boolean untouched(ServerLevel level, Growth.Plot p) {
        for (int x = p.x - 2; x < p.x + p.wide() + 2; x++) {
            for (int z = p.z - 2; z < p.z + p.deep() + 2; z++) {
                int y = ground(level, x, z);
                if (!level.m_8055_(new BlockPos(x, y, z)).m_204336_(NATURAL) || Math.abs(y - p.y) > 12) {
                    return false;
                }
                // no tree's trunk is three logs long on the ground: that is a wall
                if (log(level, x, y + 1, z) && (log(level, x + 1, y + 1, z) && log(level, x + 2, y + 1, z)
                    || log(level, x, y + 1, z + 1) && log(level, x, y + 1, z + 2))) {
                    return false;
                }
                for (int yy = p.y - p.building.under(); yy < y; yy++) {
                    BlockState s = level.m_8055_(new BlockPos(x, yy, z));
                    if (!s.m_60795_() && !s.m_204336_(UNDER)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean log(ServerLevel level, int x, int y, int z) {
        String id = id(level.m_8055_(new BlockPos(x, y, z)));
        return id.endsWith("_log") || id.endsWith("_wood");
    }

    /** A building going up: its ground row by row, then itself, then the slope round it, its street, and its people. */
    private static void raise(ServerLevel level, Work work, long now) {
        Growth.Plot p = work.now;
        for (int i = 0; i < GROUND_ROWS && work.row < p.deep() + SLOPE; i++, work.row++) {
            for (int x = p.x - SLOPE; x < p.x + p.wide() + SLOPE; x++) {
                level(level, work, p, x, p.z + work.row);
            }
        }
        if (work.row < p.deep() + SLOPE) {
            return;
        }
        clear(level, p);
        stand(level, p);
        pave(level, work, p);
        p.state = 1;
        work.now = null;
        work.next = now + PAUSE;
        work.since = now;
        saved(level).m_77762_();
        settle(level, work, p);
    }

    /** The column (x, z) made level under {@code p}, or sloped to it round it. */
    private static void level(ServerLevel level, Work work, Growth.Plot p, int x, int z) {
        boolean on = p.holds(x, z, 0);
        int y = ground(level, x, z);
        BlockState top = level.m_8055_(new BlockPos(x, y, z));
        if (!on) {
            if (!top.m_204336_(NATURAL)) {
                return;
            }
            for (Growth.Plot other : work.plots) {
                if (other != p && other.holds(x, z, 0)) {
                    return;
                }
            }
        }
        int out = Math.max(Math.max(p.x - x, x - (p.x + p.wide() - 1)), Math.max(p.z - z, z - (p.z + p.deep() - 1)));
        int want = on ? p.y : Math.max(p.y - out, Math.min(p.y + out, y));
        if (on || y > want) {
            // whatever stands over the new level, and what grew on it
            int high = Math.max(level.m_6924_(Heightmap.Types.WORLD_SURFACE, x, z), on ? p.y + p.building.over() : 0);
            BlockState air = net.minecraft.world.level.block.Blocks.f_50016_.m_49966_();
            for (int yy = high; yy > want; yy--) {
                BlockPos at = new BlockPos(x, yy, z);
                BlockState gone = level.m_8055_(at);
                if (!gone.m_60795_()) {
                    level.m_7731_(at, air, gone.m_204336_(TREES) ? 2 : QUIET); // a tree cut in half: its other leaves hear of it, and fall
                }
            }
        }
        boolean dirt = EARTH.contains(id(top));
        BlockState fill = dirt ? state("dirt") : top;
        if (on) {
            // a hollow right under it is filled in: gravel and sand would fall into it
            for (int yy = p.y - p.building.under() - 2; yy < Math.min(y, p.y); yy++) {
                BlockPos at = new BlockPos(x, yy, z);
                if (level.m_8055_(at).m_60795_()) {
                    level.m_7731_(at, state(dirt ? "dirt" : "sandstone"), QUIET);
                }
            }
        }
        BlockState laid = id(top).equals("grass_block") ? state("grass_block") : top;
        for (int yy = y + 1; yy < want; yy++) {
            level.m_7731_(new BlockPos(x, yy, z), fill, QUIET);
        }
        if (want != y || on) {
            if (want > y && dirt) {
                level.m_7731_(new BlockPos(x, y, z), fill, QUIET);
            }
            level.m_7731_(new BlockPos(x, want, z), laid, QUIET);
        }
    }

    /** Whoever stands on its ground steps out before its gate first. */
    private static void clear(ServerLevel level, Growth.Plot p) {
        int[] gate = p.at(p.building.gate(), -2);
        int y = ground(level, gate[0], gate[1]) + 1;
        AABB all = new AABB(p.x, p.y - p.building.under(), p.z, p.x + p.wide(), p.y + p.building.over() + 1.0, p.z + p.deep());
        for (LivingEntity one : level.m_45976_(LivingEntity.class, all)) {
            if (!(one instanceof ServerPlayer) && !BossGuard.immovable(one)) {
                one.m_6021_(gate[0] + 0.5, y, gate[1] + 0.5);
            }
        }
    }

    private static void stand(ServerLevel level, Growth.Plot p) {
        Growth.Building b = p.building;
        Optional<StructureTemplate> template = level.m_7654_().m_236738_().m_230407_(new ResourceLocation("hexhaki", "growth/" + b.name()));
        if (template.isEmpty()) {
            return;
        }
        BlockState soil = level.m_8055_(new BlockPos(p.x, p.y, p.z));
        int[] c = p.corner();
        BlockPos at = new BlockPos(c[0], p.y - b.under(), c[1]);
        Rotation turn = p.turn == 1 ? Rotation.CLOCKWISE_90 : p.turn == 2 ? Rotation.CLOCKWISE_180 : p.turn == 3 ? Rotation.COUNTERCLOCKWISE_90
            : Rotation.NONE;
        // the great houses' fences and panes are joined as they stand; the towns' own houses stay as they were drawn, as their jigsaws leave them
        StructurePlaceSettings how = new StructurePlaceSettings().m_74379_(turn).m_74402_(b.row());
        template.get().m_230328_(level, at, at, how, level.m_213780_(), 2);
        if (b.row() && !id(soil).equals("grass_block")) {
            // a strip of green where all round is sand: the sand
            for (int x = p.x; x < p.x + p.wide(); x++) {
                for (int z = p.z; z < p.z + p.deep(); z++) {
                    BlockPos g = new BlockPos(x, p.y, z);
                    if (id(level.m_8055_(g)).equals("grass_block") && level.m_8055_(new BlockPos(x, p.y + 1, z)).m_60795_()) {
                        level.m_7731_(g, soil, 2);
                    }
                }
            }
        }
    }

    /** Its street, paved as the town's are, with a lamp now and then. */
    private static void pave(ServerLevel level, Work work, Growth.Plot p) {
        boolean stone = p.building.style().equals("europe");
        Random random = new Random(p.x * 31L + p.z);
        String[] paving = stone ? new String[] {"stone_bricks", "cobblestone", "cracked_stone_bricks", "smooth_stone", "andesite"}
            : new String[] {"gravel", "gravel", "gravel", "smooth_stone"};
        int n = 0;
        for (int[] c : p.street) {
            for (int[] at : Growth.paved(c)) {
                if (open(level, work, at[0], at[1])) {
                    int y = ground(level, at[0], at[1]);
                    BlockPos over = new BlockPos(at[0], y + 1, at[1]);
                    for (int k = 0; k < 3; k++) {
                        BlockPos up = new BlockPos(at[0], y + 1 + k, at[1]);
                        if (level.m_8055_(up).m_204336_(GROWN)) {
                            level.m_7731_(up, net.minecraft.world.level.block.Blocks.f_50016_.m_49966_(), 2);
                        }
                    }
                    if (level.m_8055_(over).m_60795_()) {
                        if (level.m_8055_(new BlockPos(at[0], y - 1, at[1])).m_60795_()) {
                            level.m_7731_(new BlockPos(at[0], y - 1, at[1]), state("dirt"), 2);
                        }
                        level.m_7731_(new BlockPos(at[0], y, at[1]), state(paving[random.nextInt(paving.length)]), 2);
                    }
                }
            }
            if (++n % 10 == 0) {
                for (int[] side : new int[][] {{2, 0}, {-2, 0}, {0, 2}, {0, -2}}) {
                    int x = c[0] + side[0];
                    int z = c[1] + side[1];
                    if (open(level, work, x, z) && p.street.stream().noneMatch(o -> Math.abs(o[0] - x) + Math.abs(o[1] - z) < 2)) {
                        int y = ground(level, x, z);
                        for (int k = 1; k <= 3; k++) {
                            level.m_7731_(new BlockPos(x, y + k, z), state(k == 3 ? "lantern" : stone ? "andesite_wall" : "oak_fence"), 2);
                        }
                        break;
                    }
                }
            }
        }
    }

    /** Whether (x, z) is natural ground no building of the town's stands on or is to stand on. */
    private static boolean open(ServerLevel level, Work work, int x, int z) {
        for (Growth.Plot other : work.plots) {
            if (other.state != 2 && other.holds(x, z, 0)) {
                return false;
            }
        }
        return level.m_8055_(new BlockPos(x, ground(level, x, z), z)).m_204336_(NATURAL);
    }

    // ------------------------------------------------------------------------------------------------------------------ its people
    /** Those a finished building is for: its mayor or its noble moves in; the others come to live there. */
    private static void settle(ServerLevel level, Work work, Growth.Plot p) {
        for (Growth.Spot spot : p.building.spots()) {
            int[] at = p.at(spot.x(), spot.z());
            int y = p.y + spot.y();
            if (spot.who().equals("person")) {
                int look = p.building.row() ? FOLK[level.m_213780_().m_188503_(FOLK.length)] : CivilianRules.lookOf(SeaTalk.Trade.TOWNSFOLK,
                    level.m_213780_().m_188503_(16));
                Towns.open(level, work.island, look, at[0], y, at[1]);
            } else {
                Towns.house(level, work.island, spot.who().equals("mayor") ? SeaTalk.Trade.MAYOR : SeaTalk.Trade.NOBLE, at[0], y, at[1]);
            }
        }
        tell(level, work, p);
    }

    /** Whoever is near hears where the great houses stand, once {@code p} was the last of them. */
    private static void tell(ServerLevel level, Work work, Growth.Plot last) {
        if (last.building.row() || work.plots.stream().anyMatch(o -> !o.building.row() && o.state == 0)) {
            return;
        }
        StringBuilder out = new StringBuilder();
        for (Growth.Plot p : work.plots) {
            if (!p.building.row() && p.state == 1) {
                out.append(out.length() == 0 ? "" : ", ").append(p.building.kind().equals("mayor") ? "the mayor's manor" : "the noble's estate")
                    .append(" to the ").append(TreasureRules.way(work.chunkX * 16.0 + 8.0, work.chunkZ * 16.0 + 8.0, p.midX(), p.midZ()));
            }
        }
        if (out.length() == 0) {
            return;
        }
        for (ServerPlayer player : level.m_6907_()) {
            if (Math.hypot(player.m_20185_() - work.chunkX * 16.0, player.m_20189_() - work.chunkZ * 16.0) < NEAR) {
                Say.to(player, Say.Look.ISLAND, IslandServer.name(level, work.island), "The town is growing: " + out);
            }
        }
    }
}
