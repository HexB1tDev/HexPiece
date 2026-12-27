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
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.FloatingCrate;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.RuinLoot;
import com.hexhaki.piece.wayside.Placing;
import com.hexhaki.piece.wayside.Wayside;
import com.hexhaki.piece.wayside.Waysides;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.Shores;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The tiny things by the way in the world (wayside/Waysides says where, wayside/Placing sets them). An island is worked out once what the old world
 * left on it is settled, on the finds' own thread; then one thing is set at a time, a way off every player and out of their sight, on ground nobody
 * has built on. What is refused once is never tried again. A thing goes before the paper that speaks of it, so that no paper lies.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WaysideServer {
    private static final String DATA = "hexpiece_waysides";
    /** An island is worked out this near, and one thing is looked at every so many ticks. */
    private static final double ISLAND_NEAR = 260.0;
    private static final int EVERY = 7;
    /** Set no nearer to a player and no farther than this. */
    private static final double LEAST = 36.0;
    private static final double MOST = 170.0;
    /** The land about one that has to be there: its own, what is looked over round it, and the chest's. */
    private static final int LAND = Math.max(Wayside.WIDE + Placing.CLEAR, Waysides.PACES_MOST + 3) + Placing.ASIDE;
    private static final Map<Long, CompletableFuture<List<Waysides.Spot>>> PLANS = WorldMemory.of(new HashMap<>());

    private WaysideServer() {
    }

    static final class Saved extends SavedData {
        final Map<Long, List<Waysides.Spot>> islands = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = tag.m_128451_("Count");
            for (int i = 0; i < n; i++) {
                saved.islands.put(tag.m_128454_("Island" + i), Waysides.read(tag.m_128461_("Spots" + i)));
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int i = 0;
            for (Map.Entry<Long, List<Waysides.Spot>> one : this.islands.entrySet()) {
                tag.m_128356_("Island" + i, one.getKey());
                tag.m_128359_("Spots" + i, Waysides.text(one.getValue()));
                i++;
            }
            tag.m_128405_("Count", i);
            return tag;
        }
    }

    private static Saved saved(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_ || level.m_46467_() % EVERY != 5L) {
            return;
        }
        try {
            Saved saved = saved(level);
            java.util.Set<Long> about = plan(level, saved);
            place(level, saved, about);
        } catch (RuntimeException failure) {
            Guard.failed(failure, "WaysideServer: the things by the way");
        }
    }

    /** The islands about the players, those worked out that were not yet. */
    private static java.util.Set<Long> plan(ServerLevel level, Saved saved) {
        long seed = level.m_7328_();
        java.util.Set<Long> about = new java.util.HashSet<>();
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_()) {
                continue;
            }
            for (Shores.Shore shore : Shores.about(p.m_20185_(), p.m_20189_(), seed, ISLAND_NEAR)) {
                about.add(shore.island());
            }
        }
        for (long island : about) {
            if (saved.islands.containsKey(island) || PLANS.containsKey(island)) {
                continue;
            }
            List<int[]> taken = RuinServer.lands(level, island);
            int i = (int) (island >> 32);
            int j = (int) island;
            double[] held = IslandField.held(i, j, seed);
            if (taken != null && held != null) {
                double[] is = {held[0], held[1], held[2], held[3], held[4], held[5], i, j};
                OldWorld.Land land = RuinServer.land(level);
                PLANS.put(island, RuinServer.aside(() -> Waysides.plan(is, seed, land, taken), "the things by the way placed"));
            }
        }
        PLANS.entrySet().removeIf(one -> {
            if (!one.getValue().isDone()) {
                return false;
            }
            List<Waysides.Spot> spots = one.getValue().join();
            saved.islands.put(one.getKey(), spots == null ? List.of() : spots); // one that failed is reported, and not asked for again
            saved.m_77762_();
            return true;
        });
        return about;
    }

    /** The nearest that can be set now, set. */
    private static void place(ServerLevel level, Saved saved, java.util.Set<Long> about) {
        List<Waysides.Spot> island = null;
        Waysides.Spot best = null;
        double least = MOST;
        for (long one : about) {
            List<Waysides.Spot> all = saved.islands.getOrDefault(one, List.of());
            for (Waysides.Spot s : all) {
                if (s.state != Waysides.WAITS || s.knows >= 0 && all.get(s.knows).state == Waysides.WAITS) {
                    continue;
                }
                double near = nearest(level, s);
                if (near >= LEAST && near < least && loaded(level, s) && !busy(level, s)) {
                    least = near;
                    best = s;
                    island = all;
                }
            }
        }
        if (best == null) {
            return;
        }
        int free = TownWorks.free(level, best.x - LAND, best.z - LAND, best.x + LAND, best.z + LAND);
        if (free < 0) {
            return; // where the island's town lies is being worked out
        }
        LandPlot plot = new LandPlot(level);
        Placing<BlockState> work = new Placing<>(plot, best);
        boolean town = free == 0 || TownGrowth.means(level, best.x - LAND, best.z - LAND, best.x + LAND, best.z + LAND);
        int at = town ? Placing.REFUSED : work.level();
        best.state = at == Placing.REFUSED ? Waysides.NEVER : Waysides.STANDS;
        saved.m_77762_();
        if (at == Placing.REFUSED) {
            return;
        }
        RandomSource random = level.m_213780_();
        boolean paper = best.knows >= 0 && island.get(best.knows).buried;
        for (int[] store : work.build(at)) {
            if (level.m_7702_(new BlockPos(store[0], store[1], store[2])) instanceof Container in) {
                fill(in, RuinLoot.barrel(random::m_188503_), random);
                if (paper) {
                    in.m_6836_(random.m_188503_(in.m_6643_()), paper(island.get(best.knows)));
                    paper = false;
                }
            }
        }
        if (best.paces > 0) {
            int y = Placing.grave(plot, best.chestX(), best.chestZ());
            if (y != Placing.REFUSED) {
                Placing.bury(plot, best.chestX(), y, best.chestZ(), random.m_188503_(4));
                if (level.m_7702_(new BlockPos(best.chestX(), y, best.chestZ())) instanceof Container in) {
                    fill(in, RuinLoot.chest(Find.CAMP, random::m_188503_), random);
                    best.buried = true;
                }
            }
        }
    }

    private static void fill(Container store, List<String[]> drawn, RandomSource random) {
        List<ItemStack> in = FloatingCrate.stacks(drawn);
        List<Integer> slots = RuinLoot.slots(in.size(), store.m_6643_(), random::m_188503_);
        for (int k = 0; k < slots.size(); k++) {
            store.m_6836_(slots.get(k), in.get(k));
        }
    }

    /** The scrap that says where the chest near {@code spot} lies. */
    private static ItemStack paper(Waysides.Spot spot) {
        List<ItemStack> made = FloatingCrate.stacks(List.<String[]>of(new String[] {"minecraft:paper", "1"}));
        ItemStack paper = made.get(0);
        ListTag lines = new ListTag();
        for (String line : Waysides.paper(spot)) {
            lines.add(StringTag.m_129297_("{\"text\":\"" + line + "\",\"color\":\"gray\",\"italic\":true}"));
        }
        CompoundTag display = paper.m_41698_("display");
        display.m_128359_("Name", "{\"text\":\"A Scrap of Paper\",\"color\":\"yellow\",\"italic\":false}");
        display.m_128365_("Lore", lines);
        return paper;
    }

    private static double nearest(ServerLevel level, Waysides.Spot s) {
        double least = Double.MAX_VALUE;
        for (ServerPlayer p : level.m_6907_()) {
            least = Math.min(least, Math.hypot(p.m_20185_() - s.x - 0.5, p.m_20189_() - s.z - 0.5));
        }
        return least;
    }

    private static boolean loaded(ServerLevel level, Waysides.Spot s) {
        for (int cx = s.x - LAND >> 4; cx <= s.x + LAND >> 4; cx++) {
            for (int cz = s.z - LAND >> 4; cz <= s.z + LAND >> 4; cz++) {
                if (!RuinServer.ready(level, cx, cz)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Whether somebody looks at the place, or a ship lies on it. */
    private static boolean busy(ServerLevel level, Waysides.Spot s) {
        for (ServerPlayer p : level.m_6907_()) {
            if (!p.m_5833_() && (Arrivals.sees(level, p, s.x + 0.5, s.y + 1.5, s.z + 0.5) || Arrivals.sees(level, p, s.x + 0.5, s.y + 5.0, s.z + 0.5) || s.paces > 0 && Arrivals.sees(level, p, s.chestX() + 0.5, s.y + 0.8, s.chestZ() + 0.5))) {
                return true;
            }
        }
        double wide = LAND + 5.0;
        return !level.m_45976_(FleetShip.class, new AABB(s.x - wide, s.y - 20.0, s.z - wide, s.x + wide, s.y + 40.0, s.z + wide)).isEmpty();
    }

    // ------------------------------------------------------------------------------------------------------------------ for an operator
    /** {@code player} taken to the nearest thing that stands and is not right beside them; {@code chest}: one with a chest buried near it. */
    static int go(ServerPlayer player, boolean chest) {
        ServerLevel level = player.m_284548_().m_7654_().m_129783_();
        Waysides.Spot best = null;
        double least = Double.MAX_VALUE;
        for (List<Waysides.Spot> all : new ArrayList<>(saved(level).islands.values())) {
            for (Waysides.Spot s : all) {
                double d = Math.hypot(s.x - player.m_20185_(), s.z - player.m_20189_());
                if (s.state == Waysides.STANDS && (!chest || s.buried) && d > 20.0 && d < least) {
                    least = d;
                    best = s;
                }
            }
        }
        if (best == null) {
            Say.to(player, Say.Look.NOTE, "", "Nothing of that kind stands on the islands seen so far. They are set a way off, out of sight, once an island is near.");
            return 0;
        }
        int x = best.x + OldWorld.turnX(best.turn, 0, 11);
        int z = best.z + OldWorld.turnZ(best.turn, 0, 11);
        level.m_6325_(x >> 4, z >> 4);
        double y = Math.max(level.m_5736_(), level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
        player.m_8999_(level, x + 0.5, y + 0.5, z + 0.5, (float) Math.toDegrees(Math.atan2(x - best.x, best.z - z)), 8.0F);
        Say.to(player, Say.Look.NOTE, "", "Here: " + best.what.label + "." + (best.buried ? " " + String.join(" ", Waysides.paper(best).subList(0, 2)) : ""));
        return 1;
    }
}
