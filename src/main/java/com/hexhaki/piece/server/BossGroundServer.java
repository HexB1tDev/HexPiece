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

import com.hexhaki.piece.boss.BossGrounds.Ground;
import com.hexhaki.piece.boss.BossGrounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAlert;
import com.hexhaki.piece.network.S2CGrounds;
import com.hexhaki.piece.ui.AlertView;
import com.hexhaki.piece.world.Seas;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The legends' grounds on the server (boss/BossGrounds): a sight of many hours of play, never in a young world, never two together, and
 * none for hours after one ({@link BossGrounds#resting}, kept with the world: {@link Saved}). One opens within reach of a player at the
 * game while no legend is about and its rest is over (server/BossServer.free), told to those near it and marked on everyone's map.
 * The first player to come into it brings its legend up a few seconds later (BossServer.kraken, dragon), and it is gone; so it is when
 * its time runs out.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BossGroundServer {
    /** The grounds by kind, and when each one's legend shows itself (game time; none until someone comes into it). */
    private static final Map<String, Ground> OPEN = WorldMemory.of(new HashMap<>());
    private static final Map<String, Long> ROUSED = WorldMemory.of(new HashMap<>());

    private BossGroundServer() {
    }

    /** When the world's legends were last seen (game time; below zero: never). */
    static final class Saved extends SavedData {
        static final String DATA = "hexhaki_legends";
        long last = -1L;

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            saved.last = tag.m_128441_("Last") ? tag.m_128454_("Last") : -1L;
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            tag.m_128356_("Last", this.last);
            return tag;
        }
    }

    private static Saved saved(ServerLevel level) {
        return level.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, Saved.DATA);
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_) {
            return;
        }
        long now = level.m_46467_();
        if (now % 20L == 11L) {
            watch(level, now);
        }
        if (now % BossGrounds.LOOK_EVERY == 31L) {
            look(level, now);
        }
    }

    /** Perhaps a legend's ground opens about one of the players: the Kraken's or Pyrrhax's, never one while the other is about. */
    private static void look(ServerLevel level, long now) {
        if (!OPEN.isEmpty() || !BossServer.free(level, BossGrounds.KRAKEN, now) || !BossServer.free(level, BossGrounds.DRAGON, now)) {
            return;
        }
        List<ServerPlayer> there = new ArrayList<>();
        for (ServerPlayer p : level.m_6907_()) {
            if (!p.m_5833_() && Activity.active(p)) {
                there.add(p);
            }
        }
        RandomSource random = level.m_213780_();
        if (there.isEmpty()) {
            return;
        }
        ServerPlayer p = there.get(random.m_188503_(there.size()));
        int dread = LegendServer.depth(p);
        Saved saved = saved(level);
        if (BossGrounds.resting(now, saved.last, dread)
            || random.m_188500_() >= BossGrounds.chance(Seas.beasts(SeasServer.far(level, p.m_20185_(), p.m_20189_())), dread)) {
            return;
        }
        // either may come; where there is no place for the one, the other
        boolean kraken = random.m_188503_(2) == 0;
        if (open(level, kraken ? BossGrounds.KRAKEN : BossGrounds.DRAGON, p, now)
            || open(level, kraken ? BossGrounds.DRAGON : BossGrounds.KRAKEN, p, now)) {
            saved.last = now;
            saved.m_77762_();
        }
    }

    /** A ground of {@code kind} opened within reach of {@code p}, any of its kind before it gone; false if there is no place for one. */
    public static boolean open(ServerLevel level, String kind, ServerPlayer p, long now) {
        RandomSource random = level.m_213780_();
        boolean dragon = BossGrounds.DRAGON.equals(kind);
        double[] at = dragon ? BossGrounds.land(p.m_20185_(), p.m_20189_(), level.m_7328_(), random::m_188503_)
            : BossGrounds.sea(p.m_20185_(), p.m_20189_(), level.m_7328_(), random::m_188503_);
        if (at == null) {
            return false;
        }
        Ground ground = new Ground(kind, at[0], at[1], dragon ? BossGrounds.LAND_RADIUS : BossGrounds.SEA_RADIUS, now + BossGrounds.LAST);
        OPEN.put(kind, ground);
        ROUSED.remove(kind);
        sync(level, now);
        String sighted = dragon ? "Pyrrhax sighted" : "Kraken sighted";
        for (ServerPlayer near : near(level, ground)) {
            String way = BossGrounds.way(at[0] - near.m_20185_(), at[1] - near.m_20189_());
            PieceNetwork.sendTo(near, S2CAlert.of(AlertView.Kind.LEGEND, "", sighted, way,
                "On the map for " + BossGrounds.MINUTES + " minutes"));
            Say.to(near, Say.BOSS, sighted, way + ", on the map for " + BossGrounds.MINUTES + " minutes. Few ever see one");
        }
        return true;
    }

    /** Whoever is in a ground rouses its legend; one whose time is up goes. */
    private static void watch(ServerLevel level, long now) {
        boolean gone = false;
        for (Iterator<Ground> it = OPEN.values().iterator(); it.hasNext();) {
            Ground ground = it.next();
            Long rises = ROUSED.get(ground.kind());
            ServerPlayer in = rises != null && now < rises ? null : inside(level, ground);
            if (in != null && rises == null) {
                ROUSED.put(ground.kind(), now + BossGrounds.WAIT_LEAST
                    + level.m_213780_().m_188503_(BossGrounds.WAIT_MOST - BossGrounds.WAIT_LEAST));
            } else if (in != null && BossServer.come(level, ground.kind(), in)) {
                it.remove();
                ROUSED.remove(ground.kind());
                gone = true;
                continue;
            }
            if (now >= ground.until()) {
                it.remove();
                ROUSED.remove(ground.kind());
                for (ServerPlayer near : near(level, ground)) {
                    Say.to(near, Say.BOSS, BossGrounds.name(ground.kind()), "gone, and off the map");
                }
                gone = true;
            }
        }
        if (gone) {
            sync(level, now);
        }
    }

    /** A player its legend would come up before: at sea for the Kraken, on the ground for Pyrrhax; null if there is none. */
    private static ServerPlayer inside(ServerLevel level, Ground ground) {
        boolean dragon = BossGrounds.DRAGON.equals(ground.kind());
        for (ServerPlayer p : level.m_6907_()) {
            if (!p.m_5833_() && p.m_6084_() && ground.holds(p.m_20185_(), p.m_20189_())
                && (dragon ? BossServer.onIsland(level, p) : SeaShipsServer.atSea(level, p.m_20185_(), p.m_20189_()))) {
                return p;
            }
        }
        return null;
    }

    private static List<ServerPlayer> near(ServerLevel level, Ground ground) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : level.m_6907_()) {
            if (Math.hypot(p.m_20185_() - ground.x(), p.m_20189_() - ground.z()) < BossGrounds.TOLD) {
                out.add(p);
            }
        }
        return out;
    }

    private static S2CGrounds marks(long now) {
        List<S2CGrounds.Mark> marks = new ArrayList<>();
        for (Ground g : OPEN.values()) {
            marks.add(new S2CGrounds.Mark(BossGrounds.DRAGON.equals(g.kind()), (int) Math.round(g.x()), (int) Math.round(g.z()),
                (int) Math.round(g.radius()), (int) Math.max(0L, g.until() - now)));
        }
        return new S2CGrounds(marks);
    }

    private static void sync(ServerLevel level, long now) {
        S2CGrounds marks = marks(now);
        for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
            PieceNetwork.sendTo(p, marks);
        }
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.m_9236_() instanceof ServerLevel level) {
            PieceNetwork.sendTo(player, marks(level.m_7654_().m_129783_().m_46467_()));
        }
    }
}
