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

import com.hexhaki.fx.Impact;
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
 * Black Hole (X). Tapped, a {@link Pit} opens in the ground under whoever is aimed at: the ground is really gone (server/Scars, which puts it
 * back later), the darkness lies over it, and they sink. Held, the darkness {@link Spread spreads} from the eater's feet and takes down
 * everything that stands on it, a few hundred blocks a tick at the very most; let go, it snaps shut on whoever is in it.
 */
final class YamiHole {
    static final float SINK_DAMAGE = 3.0F;
    static final float SPIT_DAMAGE = 7.0F;
    static final float SNAP_DAMAGE = 13.0F;
    /** The land comes back this long after the darkness has gone (ticks). */
    static final int HEALS = 200;
    /** The most blocks one spread swallows, how many of them are shown going down a tick, and how many cells it looks at a tick. */
    static final int MOST_BLOCKS = 3200;
    static final int SHOWN = 5;
    static final int LOOKS = 900;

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

    static void pit(ServerPlayer player, Vec3 at) {
        Pit pit = new Pit(player, at);
        YamiMoves.fx(player, YamiClock.PIT, YamiMoves.seed(), at, Vec3.f_82478_, pit.r, YamiClock.PIT_LIFE);
        YamiMoves.sound(player, at, YamiSounds.PIT, 1.6F, 0.8F);
        ConquerorAura.exploded(player, pit.level, at.m_82520_(0.0, 0.4, 0.0), pit.r);
        UoMoves.live(pit);
    }

    private static final class Pit implements UoMoves.Live {
        final ServerPlayer player;
        final ServerLevel level;
        final Vec3 at;
        final double r;
        final long born;
        final int[] cells;
        final List<double[]> supports;
        int next;
        int torn;

        Pit(ServerPlayer player, Vec3 at) {
            this.player = player;
            this.level = (ServerLevel) player.m_9236_();
            this.at = at;
            this.r = YamiMoves.wide(player, YamiClock.PIT_SIZE);
            this.born = this.level.m_46467_();
            this.supports = terrain(this.level) ? hangings(this.level, at, this.r + 1.0) : List.of();
            this.cells = terrain(this.level) ? this.hollow() : new int[0];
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
                        if (off <= this.r - 0.35 * (y - 1) * (y - 1)) {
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
            BlockPos middle = BlockPos.m_274561_(this.at.f_82479_, this.at.f_82480_ - 0.01, this.at.f_82481_);
            for (int i = 0; i < 40 && this.next < this.cells.length; i++) {
                int cell = this.cells[this.next++];
                BlockPos pos = new BlockPos(middle.m_123341_() + (cell >> 16 & 255) - 128, middle.m_123342_() + 1 - ((cell >> 8 & 255) - 128),
                    middle.m_123343_() + (cell & 255) - 128);
                int state = take(this.player, this.level, pos, this.supports, YamiClock.PIT_LIFE - age + HEALS);
                if (state >= 0) {
                    YamiMoves.state(this.player).hoard.keep(state);
                    this.torn++;
                }
            }
            boolean over = age >= YamiClock.PIT_LIFE || this.player.m_213877_();
            for (LivingEntity body : PikaMoves.foes(this.player, this.at, this.r + 3.5)) {
                Vec3 off = this.at.m_82546_(body.m_20182_());
                double flat = Math.hypot(off.f_82479_, off.f_82481_);
                if (flat > this.r + 1.2 || off.f_82480_ < -2.2 || off.f_82480_ > YamiClock.PIT_DEPTH + 2.0) {
                    continue;
                }
                YamiSeal.seal(this.player, body, 24);
                if (over) {
                    continue;
                }
                // drawn under, and to its middle
                double k = flat < 0.3 ? 0.0 : Math.min(0.3, flat * 0.2) / flat;
                Vec3 motion = body.m_20184_();
                JikiMoves.push(body, new Vec3(off.f_82479_ * k, Math.min(motion.f_82480_, 0.0) - 0.14, off.f_82481_ * k));
                body.f_19789_ = 0.0F;
                if (body instanceof net.minecraft.world.entity.Mob && YamiMoves.holdable(this.player, body)) {
                    Pins.pin(body, now + 3);
                }
                if (age % 10 == 5) {
                    YamiMoves.strike(this.player, body, SINK_DAMAGE, null, false);
                }
                YamiMoves.feed(this.player, Hoard.SINKING);
            }
            if (over) {
                this.spit();
            }
            return over;
        }

        /** It gives them back: up and out, and the ground closes. */
        private void spit() {
            YamiMoves.feed(this.player, Math.min(8.0, this.torn * 0.08));
            for (LivingEntity body : PikaMoves.foes(this.player, this.at, this.r + 3.5)) {
                Vec3 feet = body.m_20182_();
                if (Math.hypot(feet.f_82479_ - this.at.f_82479_, feet.f_82481_ - this.at.f_82481_) > this.r + 0.8 || feet.f_82480_ > this.at.f_82480_ + 1.5) {
                    continue;
                }
                if (feet.f_82480_ < this.at.f_82480_) {
                    PhoenixMoves.place(body, new Vec3(feet.f_82479_, this.at.f_82480_ + 0.1, feet.f_82481_), Vec3.f_82478_);
                }
                YamiMoves.strike(this.player, body, SPIT_DAMAGE, new Vec3(0.0, 1.15, 0.0), true);
            }
            YamiMoves.fx(this.player, YamiClock.BURST, YamiMoves.seed(), this.at.m_82520_(0.0, 0.5, 0.0), new Vec3(0.0, 1.0, 0.0), this.r, 0);
            YamiMoves.sound(this.player, this.at, YamiSounds.BURST, 1.6F, 0.7F);
            ConquerorAura.exploded(this.player, this.level, this.at.m_82520_(0.0, 0.5, 0.0), this.r);
            Impact.quake(this.level, this.at, 16.0, 0.4F, 7);
        }
    }

    // ------------------------------------------------------------------------------------------------------ held: it spreads

    static void spread(ServerPlayer player, YamiMoves.State s) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 ground = ItoMoves.ground(level, player.m_20182_(), 1.0, 6.0);
        s.spread = new Spread(player, s, ground != null ? ground : player.m_20182_());
        YamiMoves.animate(player, "yami_spread");
        YamiMoves.fx(player, YamiClock.SPREAD, s.spread.seed, s.spread.at, Vec3.f_82478_, s.spread.widest, YamiClock.SPREAD_GROWS);
        YamiMoves.sound(player, s.spread.at, YamiSounds.PIT, 2.2F, 0.6F);
        UoMoves.live(s.spread);
    }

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
        boolean let;
        long shuts = -1;

        Spread(ServerPlayer player, YamiMoves.State s, Vec3 at) {
            this.player = player;
            this.s = s;
            this.level = (ServerLevel) player.m_9236_();
            this.at = at;
            this.widest = YamiMoves.wide(player, YamiClock.SPREAD_SIZE);
            this.born = this.level.m_46467_();
            boolean takes = terrain(this.level);
            this.supports = takes ? hangings(this.level, at, this.widest + 1.0) : List.of();
            int reach = (int) Math.ceil(this.widest);
            long[] keyed = new long[(2 * reach + 1) * (2 * reach + 1)];
            int n = 0;
            for (int x = -reach; x <= reach && takes; x++) {
                for (int z = -reach; z <= reach; z++) {
                    int d2 = x * x + z * z;
                    if (d2 <= this.widest * this.widest) {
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
                this.shuts = now;
                if (this.s.key != YamiMoves.NONE && this.s.holding && YamiKit.pressed(this.s.key) == YamiKit.HOLE) {
                    this.s.key = YamiMoves.NONE;
                    this.s.holding = false;
                }
                YamiMoves.fx(this.player, YamiClock.SPREAD_OFF, this.seed, this.at, Vec3.f_82478_, this.r(age), YamiClock.SPREAD_SHUTS);
                YamiMoves.cool(this.player, YamiKit.HOLE);
                if (!gone) {
                    YamiMoves.animate(this.player, "yami_snap");
                }
            }
            double r = this.r(this.shuts < 0 ? age : this.shuts - this.born);
            if (this.shuts < 0) {
                this.devour(r, age);
                if (age % 14 == 0) {
                    YamiMoves.sound(this.player, this.at, YamiSounds.SPREAD, 1.8F, 0.8F);
                }
                if (age % 20 == 10) {
                    ConquerorAura.mixed(this.player, this.at.m_82520_(0.0, 0.8, 0.0), r * 0.8, 6, 0.8);
                }
            }
            double shutting = this.shuts < 0 ? 0.0 : (now - this.shuts) / (double) YamiClock.SPREAD_SHUTS;
            for (LivingEntity body : PikaMoves.foes(this.player, this.at.m_82520_(0.0, 1.0, 0.0), r + 1.5)) {
                Vec3 off = this.at.m_82546_(body.m_20182_());
                double flat = Math.hypot(off.f_82479_, off.f_82481_);
                if (flat > r + 0.4 || off.f_82480_ < -3.0 || off.f_82480_ > 3.0) {
                    continue;
                }
                YamiSeal.seal(this.player, body, 24);
                // it holds them by the legs; shutting, it drags them to its middle
                double k = flat < 0.8 ? 0.0 : (this.shuts < 0 ? 0.06 : Math.min(flat, 1.5 * shutting + 0.4)) / flat;
                Vec3 motion = body.m_20184_();
                double slow = this.shuts < 0 ? 0.35 : 0.0;
                JikiMoves.push(body, new Vec3(motion.f_82479_ * slow + off.f_82479_ * k, Math.min(0.0, motion.f_82480_) - 0.12, motion.f_82481_ * slow + off.f_82481_ * k));
                if (this.shuts < 0 && age % 10 == 5) {
                    YamiMoves.strike(this.player, body, SINK_DAMAGE, null, false);
                }
                YamiMoves.feed(this.player, Hoard.SINKING);
            }
            if (this.shuts >= 0 && now - this.shuts >= YamiClock.SPREAD_SHUTS) {
                this.snap(r);
                return true;
            }
            return false;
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
                if (dx * dx + dz * dz > r * r) {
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

        private void snap(double r) {
            this.s.spread = null;
            YamiMoves.burst(this.player, this.at.m_82520_(0.0, 0.8, 0.0), new Vec3(0.0, 1.0, 0.0), Math.max(3.5, Math.min(6.0, r * 0.5)), SNAP_DAMAGE, 1.7, true);
            YamiMoves.sound(this.player, this.at, YamiSounds.SHUT, 2.4F, 0.6F);
            Impact.quake(this.level, this.at, 24.0, 0.8F, 11);
        }
    }
}
