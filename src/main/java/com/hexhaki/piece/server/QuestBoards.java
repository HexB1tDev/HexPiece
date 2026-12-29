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
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CBoard;
import com.hexhaki.piece.network.S2CQuests;
import com.hexhaki.piece.quest.Board;
import com.hexhaki.piece.quest.Dailies;
import com.hexhaki.piece.town.BoardSpot;
import com.hexhaki.piece.town.QuestBoard;
import com.hexhaki.piece.town.Town;
import com.hexhaki.piece.town.TownPlan;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The quest boards of the towns: one in each, put up as somebody comes near, where town/BoardSpot finds it a place, and there from then on.
 * Where somebody has built in its place it moves to another, and never the other way round. A touch shows its papers to whoever touches it
 * (network/S2CBoard); what may be taken from it is server/Quests' to say.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class QuestBoards {
    private static final String DATA = "hexpiece_quest_boards";
    /** How near a player comes to a town's middle before its board is put up, and how far a board is told of (blocks). */
    private static final double NEAR = 220.0;
    private static final double FAR = 4_000.0;
    private static final long EVERY = 20L;
    /** A town that had no place for its board is looked over again after this long (ticks). */
    private static final long AGAIN = 600L;

    static final class Saved extends WorldData {
        final Map<Long, BoardSpot.Spot> spots = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = many(tag, "Count");
            for (int i = 0; i < n; i++) {
                int[] at = tag.m_128465_("Spot" + i);
                if (at.length == 4) {
                    saved.spots.put(tag.m_128454_("Island" + i), new BoardSpot.Spot(at[0], at[1], at[2], at[3] & 3));
                }
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int i = 0;
            for (Map.Entry<Long, BoardSpot.Spot> one : this.spots.entrySet()) {
                BoardSpot.Spot s = one.getValue();
                tag.m_128356_("Island" + i, one.getKey());
                tag.m_128385_("Spot" + i, new int[] {s.x(), s.y(), s.z(), s.facing()});
                i++;
            }
            tag.m_128405_("Count", i);
            return tag;
        }
    }

    /** The boards that stand now, by their islands. */
    private static final Map<Long, QuestBoard> STANDING = WorldMemory.of(new HashMap<>());
    private static final Map<Long, Long> RESTS = WorldMemory.of(new HashMap<>());

    private QuestBoards() {
    }

    private static Saved saved(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    @SubscribeEvent
    public static void boardTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_
            || level.m_46467_() % EVERY != 13L) {
            return;
        }
        Map<Long, int[]> near = new HashMap<>();
        for (ServerPlayer p : level.m_6907_()) {
            near.putAll(TownWorks.about(p.m_20185_(), p.m_20189_(), level.m_7328_(), NEAR));
        }
        near.forEach((island, c) -> up(level, island, c));
        STANDING.values().removeIf(b -> b.m_213877_());
    }

    /** The board of {@code island} stands in its place, if the land there is awake and it has one. */
    private static void up(ServerLevel level, long island, int[] c) {
        Saved saved = saved(level);
        BoardSpot.Spot s = saved.spots.get(island);
        QuestBoard b = STANDING.get(island);
        if (b != null && b.m_213877_()) {
            b = null;
        }
        if (s != null) {
            if (!awake(level, s.x(), s.z(), 4)) {
                return;
            }
            if (!BoardSpot.stands(new Ground(level), s)) {
                if (b != null) {
                    b.m_146870_(); // somebody has built here
                    STANDING.remove(island);
                    b = null;
                }
                saved.spots.remove(island);
                saved.m_77762_();
                s = null;
            }
        }
        long now = level.m_46467_();
        if (s == null) {
            Long rests = RESTS.get(island);
            if (rests != null && now < rests && rests - now <= AGAIN) {
                return;
            }
            s = look(level, island, c);
            if (s == null) {
                RESTS.put(island, now + AGAIN);
                return;
            }
            saved.spots.put(island, s);
            saved.m_77762_();
        }
        if (b == null) {
            QuestBoard made = QuestBoard.of(level, island, s);
            if (made != null && level.m_7967_(made)) {
                STANDING.put(island, made);
            }
        }
    }

    /** A place for the board of {@code island}'s town, or null while there is none, or no town. */
    private static BoardSpot.Spot look(ServerLevel level, long island, int[] c) {
        TownWorks.Isle isle = TownWorks.saved(level).isles.get(island);
        Ground ground = new Ground(level);
        if (isle != null && (isle.fate == TownWorks.Fate.NEW || isle.fate == TownWorks.Fate.DONE)) {
            TownPlan plan = TownWorks.ready(level, island, c);
            return plan == null || !awake(level, plan.midX, plan.midZ, 32) ? null : BoardSpot.on(ground, plan);
        }
        Town town = isle == null || isle.fate == TownWorks.Fate.WORKS ? null : Towns.town(level, island);
        if (town == null || town.homes().size() < Town.LEAST) {
            return null;
        }
        List<Town.Home> homes = town.homes();
        int[] xs = homes.stream().mapToInt(Town.Home::x).sorted().toArray();
        int[] zs = homes.stream().mapToInt(Town.Home::z).sorted().toArray();
        int x = xs[xs.length / 2];
        int z = zs[zs.length / 2];
        if (!awake(level, x, z, 32)) {
            return null;
        }
        return BoardSpot.about(ground, x, z, (px, pz) -> {
            Town.Home by = null;
            double least = 24.0 * 24.0;
            for (Town.Home h : homes) {
                double away = (h.x() - px) * (double) (h.x() - px) + (h.z() - pz) * (double) (h.z() - pz);
                if (away < least) {
                    least = away;
                    by = h;
                }
            }
            int y = ground.top(px, pz);
            return by == null || Math.abs(y - by.y()) > 1 ? Integer.MIN_VALUE : y; // the street, never a roof
        });
    }

    /** Whether the land {@code about} blocks round (x, z) is awake. */
    private static boolean awake(ServerLevel level, int x, int z, int about) {
        for (int cx = x - about >> 4; cx <= x + about >> 4; cx++) {
            for (int cz = z - about >> 4; cz <= z + about >> 4; cz++) {
                if (!RuinServer.ready(level, cx, cz)) {
                    return false;
                }
            }
        }
        return true;
    }

    private record Ground(ServerLevel level) implements BoardSpot.Land {
        @Override
        public int top(int x, int z) {
            return Loaded.height(this.level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        }

        @Override
        public boolean open(int x, int y, int z) {
            BlockPos at = new BlockPos(x, y, z);
            BlockState state = this.level.m_8055_(at);
            return state.m_60795_() || state.m_60812_(this.level, at).m_83281_() && state.m_60819_().m_76178_();
        }

        @Override
        public boolean firm(int x, int y, int z) {
            BlockPos at = new BlockPos(x, y, z);
            BlockState state = this.level.m_8055_(at);
            return state.m_60783_(this.level, at, Direction.UP) || state.m_60734_() == RuinServer.state("minecraft:dirt_path").m_60734_();
        }

        @Override
        public boolean door(int x, int y, int z) {
            return this.level.m_8055_(new BlockPos(x, y, z)).m_60734_() instanceof DoorBlock;
        }
    }

    /** {@code p} touches {@code board}. */
    public static void touched(ServerPlayer p, QuestBoard board) {
        if (board.m_20280_(p) > Board.REACH * Board.REACH) {
            return;
        }
        com.hexhaki.piece.PieceSounds.play(p, "item.book.page_turn", 0.8F, 0.9F);
        show(p, board.island, true);
    }

    /** The town whose board {@code p} stands at, or null. */
    static Long at(ServerPlayer p) {
        for (QuestBoard b : STANDING.values()) {
            if (!b.m_213877_() && b.m_9236_() == p.m_9236_() && b.m_20280_(p) <= Board.REACH * Board.REACH) {
                return b.island;
            }
        }
        return null;
    }

    /** What hangs on the board of {@code town} for {@code p}, on their screen: touched, or read anew by whoever still has it open. */
    static void show(ServerPlayer p, long town, boolean opens) {
        ServerLevel level = p.m_284548_();
        long now = Quests.now(p);
        List<Board.Paper> papers = new ArrayList<>(Quests.papers(p, town));
        PieceNetwork.sendTo(p, new S2CBoard(opens, IslandServer.name(level, town), papers, Quests.carried(Quests.taken(p)), Dailies.left(now),
            Dailies.weekLeft(now), ProgressServer.level(p)));
    }

    /** The board nearest to {@code p}: its town's name and where it is, or about where the town is while nobody has been there. */
    static S2CQuests.Near nearest(ServerPlayer p) {
        if (!(p.m_9236_() instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return S2CQuests.Near.NONE;
        }
        Map<Long, BoardSpot.Spot> spots = saved(level).spots;
        S2CQuests.Near best = S2CQuests.Near.NONE;
        double least = Double.MAX_VALUE;
        for (Map.Entry<Long, int[]> one : TownWorks.about(p.m_20185_(), p.m_20189_(), level.m_7328_(), FAR).entrySet()) {
            BoardSpot.Spot s = spots.get(one.getKey());
            int x = s != null ? s.x() : one.getValue()[0] * 16 + 8;
            int z = s != null ? s.z() : one.getValue()[1] * 16 + 8;
            double away = Math.hypot(x + 0.5 - p.m_20185_(), z + 0.5 - p.m_20189_());
            if (away < least) {
                least = away;
                best = new S2CQuests.Near(IslandServer.name(level, one.getKey()), x, z);
            }
        }
        return best;
    }
}
