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

import com.hexhaki.piece.PieceConfig;
import com.hexhaki.piece.yami.Hoard;
import com.hexhaki.piece.yami.YamiClock;
import com.hexhaki.piece.yami.YamiSounds;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Black Hole (X). Tapped, a {@link Pit} opens in the ground under whoever is aimed at. Held, the darkness {@link Spread spreads} from the
 * eater's feet and takes down everything that stands on it, a few hundred blocks a tick at the very most, for as long as the key is held:
 * let go, it shuts. Either is quicksand to whoever stands in it (server/YamiMire): nothing else about it hurts. What it takes is really gone (server/Scars, which puts
 * it back later), the ground under a pit last of all, as it shuts.
 */
final class YamiHole {
    /** The land comes back this long after the darkness has gone (ticks). */
    static final int HEALS = 200;
    /** The most blocks one spread swallows, how many of them are shown going down a tick, and how many cells it looks at a tick. */
    static final int MOST_BLOCKS = 3200;
    static final int SHOWN = 5;
    static final int LOOKS = 900;
    /** How far past its breadth the torn edge of it reaches (yami/DarkArt.sea): what stands there goes as well, so that none of it lies over a brink left standing. */
    static final double SHORE = 0.9;

    private YamiHole() {
    }

    /** Whether the world lets its ground be taken at all. */
    static boolean terrain(ServerLevel level) {
        return PieceConfig.get(PieceConfig.TERRAIN, true) && level.m_46469_().m_46207_(net.minecraft.world.level.GameRules.f_46132_);
    }

    /** The paintings and frames within {@code r} of {@code at}: the walls they hang on are left. */
    static List<double[]> hangings(ServerLevel level, Vec3 at, double r) {
        double c = r + Scars.HANGING_CLEARANCE;
        List<double[]> out = new ArrayList<>();
        for (HangingEntity hanging : level.m_6443_(HangingEntity.class, new AABB(at.f_82479_ - c, at.f_82480_ - c, at.f_82481_ - c, at.f_82479_ + c,
            at.f_82480_ + c + YamiClock.SPREAD_HIGH, at.f_82481_ + c), e -> true)) {
            Vec3 p = hanging.m_20182_();
            out.add(new double[] {p.f_82479_, p.f_82480_, p.f_82481_});
        }
        return out;
    }

    /** One block into the dark, put back {@code back} ticks later: its state's number, or -1 when it stays. */
    static int take(ServerPlayer player, ServerLevel level, BlockPos pos, List<double[]> supports, long back) {
        Scars scars = Scars.of(level);
        if (!scars.room()) {
            return -1;
        }
        BlockState state = level.m_8055_(pos);
        if (state.m_60795_() || scars.tear(player, pos, supports, back) != Scars.TORN) {
            return -1;
        }
        scars.fewEffects(0);
        return Block.m_49956_(state);
    }

    // ------------------------------------------------------------------------------------------------------ tapped: the pit

    /** Opened under whoever is aimed at, or where the eye meets the ground. */
    static void aimed(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        LivingEntity body = PikaMoves.aimed(player, YamiClock.PIT_REACH, 0.06);
        Vec3 at = body != null ? body.m_20182_() : PikaMoves.point(player, YamiClock.PIT_REACH);
        Vec3 ground = ItoMoves.ground(level, at, 1.5, body != null ? 3.0 : 8.0);
        YamiMoves.cool(player, YamiKit.HOLE);
        YamiMoves.state(player).busyUntil = YamiMoves.now(player) + 7;
        YamiMoves.animate(player, "yami_hole");
        pit(player, ground != null ? ground : at);
    }

    /** One at a time: the eater's last one shuts as the next opens. */
    static void pit(ServerPlayer player, Vec3 at) {
        YamiMoves.State s = YamiMoves.state(player);
        if (s.pit != null) {
            s.pit.close();
        }
        Pit pit = new Pit(player, s, at);
        s.pit = pit;
        YamiMoves.fx(player, YamiClock.PIT, YamiMoves.seed(), at, Vec3.f_82478_, pit.r, YamiClock.PIT_LIFE);
        YamiMoves.sound(player, at, YamiSounds.PIT, 1.6F, 1.0F);
        ConquerorAura.exploded(player, pit.level, at.m_82520_(0.0, 0.4, 0.0), pit.r);
        UoMoves.live(pit);
    }

    static final class Pit implements UoMoves.Live {
        final ServerPlayer player;
        final YamiMoves.State s;
        final ServerLevel level;
        final Vec3 at;
        final double r;
        final long born;
        final int[] cells;
        final List<double[]> supports;
        final YamiMire mire;
        int next;
        int torn;
        /** When it shuts (ticks after it opened). */
        long life = YamiClock.PIT_LIFE;

        Pit(ServerPlayer player, YamiMoves.State s, Vec3 at) {
            this.player = player;
            this.s = s;
            this.level = (ServerLevel) player.m_9236_();
            this.at = at;
            this.r = YamiMoves.wide(player, YamiClock.PIT_SIZE);
            this.born = this.level.m_46467_();
            this.mire = new YamiMire(player, at);
            this.supports = terrain(this.level) ? hangings(this.level, at, this.r + 1.0) : List.of();
            this.cells = terrain(this.level) ? this.hollow() : new int[0];
        }

        /** Shut before its time, the ground going with it all the same. */
        void close() {
            long age = this.level.m_46467_() - this.born;
            if (age + YamiClock.PIT_TAKES < this.life) {
                this.life = age + YamiClock.PIT_TAKES;
                YamiMoves.fx(this.player, YamiClock.PIT_OFF, 0, this.at, Vec3.f_82478_, this.r, YamiClock.PIT_TAKES);
            }
        }

        /** What of the ground goes: a bowl of it, its middle first (packed offsets, 8 bits each). */
        private int[] hollow() {
            int reach = (int) Math.ceil(this.r);
            long[] keyed = new long[(2 * reach + 1) * (2 * reach + 1) * YamiClock.PIT_DEPTH];
            int n = 0;
            for (int x = -reach; x <= reach; x++) {
                for (int z = -reach; z <= reach; z++) {
                    double off = Math.sqrt(x * x + z * z);
                    for (int y = 1; y <= YamiClock.PIT_DEPTH; y++) {
                        if (off <= this.r - 1.2 * (y - 1)) { // in steps anybody can climb
                            keyed[n++] = (long) (off * 16.0 + y * 4.0) << 24 | (long) (x + 128) << 16 | (long) (y + 128) << 8 | (long) (z + 128);
                        }
                    }
                }
            }
            long[] sorted = Arrays.copyOf(keyed, n);
            Arrays.sort(sorted);
            int[] out = new int[n];
            for (int i = 0; i < n; i++) {
                out[i] = (int) (sorted[i] & 0xFFFFFFL);
            }
            return out;
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public ServerPlayer user() {
            return this.player;
        }

        @Override
        public boolean tick(long now) {
            long age = now - this.born;
            boolean over = age >= this.life || this.player.m_213877_() || this.player.m_9236_() != this.level;
            if (age == 2) {
                this.weeds();
            }
            if (age >= this.life - YamiClock.PIT_TAKES) {
                this.caves(age);
            }
            if (over) {
                this.mire.end(now);
                this.s.pit = this.s.pit == this ? null : this.s.pit;
                YamiMoves.feed(this.player, Math.min(8.0, this.torn * 0.12));
                YamiMoves.sound(this.player, this.at, YamiSounds.SHUT, 1.2F, 1.0F);
                ConquerorAura.mixed(this.player, this.at.m_82520_(0.0, 0.6, 0.0), this.r * 0.7, 4, 0.8);
                return true;
            }
            this.mire.tick(this.r, now);
            if (age % YamiSounds.CREEPS == YamiSounds.CREEPS / 2) {
                YamiMoves.sound(this.player, this.at, YamiSounds.SPREAD, 1.0F, 1.0F);
            }
            return false;
        }

        /** What grows on that ground and holds nobody up goes down as it opens: no grass stands in the dark. */
        private void weeds() {
            if (this.cells.length == 0) {
                return;
            }
            BlockPos middle = BlockPos.m_274561_(this.at.f_82479_, this.at.f_82480_ + 0.01, this.at.f_82481_);
            int reach = (int) Math.ceil(this.r);
            for (int x = -reach; x <= reach; x++) {
                for (int z = -reach; z <= reach; z++) {
                    for (int y = 2; y >= -1 && x * x + z * z <= this.r * this.r; y--) { // (its head before its foot)
                        BlockPos pos = middle.m_7918_(x, y, z);
                        BlockState state = this.level.m_8055_(pos);
                        if (!state.m_60795_() && state.m_60819_().m_76178_() && state.m_60812_(this.level, pos).m_83281_()) {
                            take(this.player, this.level, pos, this.supports, this.life - 2 + HEALS);
                        }
                    }
                }
            }
        }

        /** The ground under it goes with it. */
        private void caves(long age) {
            BlockPos middle = BlockPos.m_274561_(this.at.f_82479_, this.at.f_82480_ - 0.01, this.at.f_82481_);
            for (int i = 0; i < 40 && this.next < this.cells.length; i++) {
                int cell = this.cells[this.next++];
                BlockPos pos = new BlockPos(middle.m_123341_() + (cell >> 16 & 255) - 128, middle.m_123342_() + 1 - ((cell >> 8 & 255) - 128),
                    middle.m_123343_() + (cell & 255) - 128);
                int state = take(this.player, this.level, pos, this.supports, this.life - age + HEALS);
                if (state >= 0) {
                    this.s.hoard.keep(state);
                    this.torn++;
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ held: it spreads

    static void spread(ServerPlayer player, YamiMoves.State s) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 ground = ItoMoves.ground(level, player.m_20182_(), 1.0, 6.0);
        s.spread = new Spread(player, s, ground != null ? ground : player.m_20182_());
        YamiMoves.animate(player, "yami_spread");
        YamiMoves.fx(player, YamiClock.SPREAD, s.spread.seed, s.spread.at, Vec3.f_82478_, s.spread.widest, YamiClock.SPREAD_GROWS);
        YamiMoves.sound(player, s.spread.at, YamiSounds.PIT, 2.2F, 0.88F);
        UoMoves.live(s.spread);
    }

    /** The key let go: it shuts. */
    static void shut(YamiMoves.State s) {
        if (s.spread != null) {
            s.spread.let = true;
        }
    }

    static final class Spread implements UoMoves.Live {
        final ServerPlayer player;
        final YamiMoves.State s;
        final ServerLevel level;
        final Vec3 at;
        final int seed = YamiMoves.seed();
        final double widest;
        final long born;
        /** The columns round its middle, the nearest first (packed offsets, 8 bits each), and the next to be taken, from which height. */
        final int[] columns;
        final List<double[]> supports;
        int next;
        int height;
        int torn;
        int lately;
        final YamiMire mire;
        boolean let;
        /** Since when it shuts. */
        long shuts = -1;

        Spread(ServerPlayer player, YamiMoves.State s, Vec3 at) {
            this.player = player;
            this.s = s;
            this.level = (ServerLevel) player.m_9236_();
            this.at = at;
            this.widest = YamiMoves.wide(player, YamiClock.SPREAD_SIZE);
            this.born = this.level.m_46467_();
            this.mire = new YamiMire(player, at);
            boolean takes = terrain(this.level);
            this.supports = takes ? hangings(this.level, at, this.widest + 1.0) : List.of();
            double most = this.widest + SHORE;
            int reach = (int) Math.ceil(most);
            long[] keyed = new long[(2 * reach + 1) * (2 * reach + 1)];
            int n = 0;
            for (int x = -reach; x <= reach && takes; x++) {
                for (int z = -reach; z <= reach; z++) {
                    int d2 = x * x + z * z;
                    if (d2 <= most * most) {
                        keyed[n++] = (long) d2 << 16 | (long) (x + 128) << 8 | (long) (z + 128);
                    }
                }
            }
            long[] sorted = Arrays.copyOf(keyed, n);
            Arrays.sort(sorted);
            this.columns = new int[n];
            for (int i = 0; i < n; i++) {
                this.columns[i] = (int) (sorted[i] & 0xFFFFL);
            }
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public ServerPlayer user() {
            return this.player;
        }

        @Override
        public boolean tick(long now) {
            long age = now - this.born;
            boolean gone = !this.player.m_6084_() || this.player.m_213877_() || this.player.m_9236_() != this.level;
            if (this.shuts < 0 && (this.let || gone || age >= YamiClock.SPREAD_MOST)) {
                this.shuts(now, age, gone);
            }
            if (this.shuts >= 0) {
                return now - this.shuts >= YamiClock.SPREAD_SHUTS;
            }
            double r = this.r(age);
            this.devour(r, age);
            this.mire.tick(r, now);
            if (age % YamiSounds.CREEPS == YamiSounds.CREEPS / 2) {
                YamiMoves.sound(this.player, this.at, YamiSounds.SPREAD, 1.8F, 1.0F);
            }
            if (age % 20 == 10) {
                ConquerorAura.mixed(this.player, this.at.m_82520_(0.0, 0.8, 0.0), r * 0.8, 6, 0.8);
            }
            return false;
        }

        /** The eater's hands are off it: it is over, as wide as it has become. */
        private void shuts(long now, long age, boolean gone) {
            this.shuts = now;
            this.s.spread = null;
            if (this.s.key != YamiMoves.NONE && this.s.holding && this.s.down == YamiKit.HOLE) {
                this.s.key = YamiMoves.NONE;
                this.s.holding = false;
            }
            double r = this.r(age);
            this.mire.end(now);
            YamiMoves.fx(this.player, YamiClock.SPREAD_OFF, this.seed, this.at, Vec3.f_82478_, r, YamiClock.SPREAD_SHUTS);
            YamiMoves.sound(this.player, this.at, YamiSounds.SHUT, 2.0F, 0.85F);
            ConquerorAura.mixed(this.player, this.at.m_82520_(0.0, 1.0, 0.0), Math.min(6.0, r * 0.6), 6, 0.8);
            YamiMoves.cool(this.player, YamiKit.HOLE);
            if (!gone) {
                YamiMoves.animate(this.player, "yami_lay");
            }
        }

        private double r(long age) {
            return YamiClock.spread(age, this.widest);
        }

        /** Everything standing within {@code r} goes down, from its foot up, as far as this tick's budgets reach. */
        private void devour(double r, long age) {
            int looks = LOOKS;
            this.lately = 0;
            int floor = (int) Math.floor(this.at.f_82480_ + 0.01);
            while (this.next < this.columns.length && looks-- > 0 && this.torn < MOST_BLOCKS && Scars.of(this.level).room()) {
                int cell = this.columns[this.next];
                int dx = (cell >> 8 & 255) - 128;
                int dz = (cell & 255) - 128;
                if (dx * dx + dz * dz > (r + SHORE) * (r + SHORE)) {
                    return;
                }
                if (this.height >= YamiClock.SPREAD_HIGH) {
                    this.height = 0;
                    this.next++;
                    continue;
                }
                BlockPos pos = new BlockPos((int) Math.floor(this.at.f_82479_) + dx, floor + this.height++, (int) Math.floor(this.at.f_82481_) + dz);
                int state = take(this.player, this.level, pos, this.supports, YamiClock.SPREAD_MOST - age + HEALS + this.height * 2L);
                if (state < 0) {
                    continue;
                }
                this.torn++;
                if (this.torn <= Hoard.BLOCKS_MOST / Hoard.BLOCK) {
                    YamiMoves.feed(this.player, Hoard.BLOCK);
                }
                if (this.lately < SHOWN && this.player.m_217043_().m_188503_(6) == 0) {
                    this.lately++;
                    this.s.hoard.keep(state);
                    Vec3 from = new Vec3(pos.m_123341_() + 0.5, pos.m_123342_() + 0.5, pos.m_123343_() + 0.5);
                    YamiMoves.fx(this.player, YamiClock.BLOCK, state, from, new Vec3(from.f_82479_ - dx * 0.12, this.at.f_82480_ - 0.8, from.f_82481_ - dz * 0.12), 1.0,
                        10 + (int) Math.min(16.0, 2.0 * (pos.m_123342_() - this.at.f_82480_)));
                }
            }
        }
    }
}
