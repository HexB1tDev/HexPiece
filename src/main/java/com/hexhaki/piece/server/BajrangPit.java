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

import com.hexhaki.piece.bajrang.BajrangClock;
import com.hexhaki.piece.bajrang.BajrangGround;
import com.hexhaki.piece.bajrang.BajrangImprint;
import com.hexhaki.piece.bajrang.BajrangPath;
import com.hexhaki.piece.bajrang.BajrangWater;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The hole the Bajrang Gun's fist drives into the ground: its own shape (bajrang/BajrangImprint), the knuckles, the creases between the
 * fingers and the thumb across them pressed into the bottom. It deepens with the fist: every column is torn out only as the hand's own
 * skin comes down through it (trees and roofs above the ground first), through {@link Scars} (what may not be broken stays, nothing
 * drops, all of it put back). A sea, a lake or a river is never touched, nor its bed: with one under the fist or beside it there is no
 * hole at all ({@link #open}), and a column that comes upon the water of one deep in the ground ends there ({@link BajrangWater#held}).
 * <p>A hole of the fist's fullest size is tens of thousands of blocks, so the work is kept small wherever it lands. The server gives it
 * {@link #SHARE} of a tick and {@link #MOST} blocks at most (a slow one only finishes it a little later, hidden inside the fist). And
 * the chunks under the fist take turns, every {@link #TURNS} ticks as it opens and every {@link #STEP} as it closes, so each screen
 * rebuilds a few chunk sections a tick, never all of them at once.
 * <p>Half a minute later the ground closes again from the bottom up, {@link #SLAB} layers at a time, and whoever is still down there is
 * raised with it.
 */
final class BajrangPit implements UoMoves.Live {
    /** The most of a tick the hole takes (nanoseconds), and the most blocks torn in it. */
    static final long SHARE = 8_000_000L;
    static final int MOST = 3500;
    /** The chunks' turns as the hole opens (ticks), and how long before the landing it begins (ticks). */
    static final int TURNS = 2;
    static final int BEFORE = 24;
    /** Ticks after the landing when the ground begins to close, how many layers at a time, and how long each chunk waits between them. */
    static final long REPAIR = Craters.REPAIR;
    static final int SLAB = 2;
    static final int STEP = 16;

    final ServerLevel level;
    final ServerPlayer owner;
    final BajrangPath path;
    final long begun;
    final long closes;
    /** The hole's box, its columns' floors (the lowest block torn out; a column left alone: {@link Integer#MAX_VALUE}) and tops. */
    final int x0;
    final int z0;
    final int nx;
    final int nz;
    final int[] floor;
    final int[] next;
    final int[] top;
    final float[] low;
    final boolean[] sea;
    final int[] columns;
    final BajrangWater water;
    final List<double[]> supports = new ArrayList<>();
    int lowest = Integer.MAX_VALUE;
    int highest = Integer.MIN_VALUE;
    private int at;
    private boolean torn;

    private BajrangPit(ServerLevel level, ServerPlayer owner, BajrangPath path, long begun, BajrangWater water) {
        this.water = water;
        this.level = level;
        this.owner = owner;
        this.path = path;
        this.begun = begun;
        this.closes = begun + (long) path.landed() + REPAIR;
        double r = path.size();
        int reach = (int) Math.ceil(r * 1.25) + 1;
        this.x0 = (int) Math.floor(path.landX()) - reach;
        this.z0 = (int) Math.floor(path.landZ()) - reach;
        this.nx = reach * 2 + 1;
        this.nz = reach * 2 + 1;
        this.floor = new int[this.nx * this.nz];
        this.next = new int[this.nx * this.nz];
        this.top = new int[this.nx * this.nz];
        this.low = new float[this.nx * this.nz];
        this.sea = new boolean[this.nx * this.nz];
        int[] under = new int[this.nx * this.nz];
        int n = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < this.nx; i++) {
            for (int j = 0; j < this.nz; j++) {
                int k = i * this.nz + j;
                this.floor[k] = Integer.MAX_VALUE;
                int x = this.x0 + i;
                int z = this.z0 + j;
                double face = BajrangImprint.low(path.across(x + 0.5, z + 0.5), path.aside(x + 0.5, z + 0.5));
                if (face <= BajrangImprint.NONE || !level.m_46805_(pos.m_122178_(x, (int) path.ground, z))) {
                    continue;
                }
                this.low[k] = (float) face;
                this.floor[k] = Math.max(level.m_141937_() + 1, (int) Math.floor(path.bottom(face)));
                this.next[k] = Math.min(level.m_6924_(Heightmap.Types.WORLD_SURFACE, x, z), (int) (path.y + BajrangClock.HEIGHT));
                this.top[k] = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                this.sea[k] = !level.m_8055_(pos.m_122178_(x, (int) Math.floor(path.ground), z)).m_60819_().m_76178_();
                this.lowest = Math.min(this.lowest, this.floor[k]);
                this.highest = Math.max(this.highest, this.next[k]);
                under[n++] = k;
            }
        }
        this.columns = java.util.Arrays.copyOf(under, n);
    }

    /** The hole {@code path}'s fist will make ({@code begun}: the game time the move began), at work from now on; null if none may be. */
    static BajrangPit open(ServerLevel level, ServerPlayer owner, BajrangPath path, long begun) {
        if (!IronFist.griefing(level)) {
            return null;
        }
        BajrangWater water = BajrangGround.water(level, path);
        if (water.near(path)) {
            return null; // never a hole in a sea, a lake or a river, nor with one for its wall
        }
        BajrangPit pit = new BajrangPit(level, owner, path, begun, water);
        if (pit.columns.length == 0) {
            return null;
        }
        double m = Scars.HANGING_CLEARANCE;
        for (HangingEntity hanging : level.m_6443_(HangingEntity.class, new AABB(pit.x0 - m, pit.lowest - m, pit.z0 - m, pit.x0 + pit.nx + m,
            pit.highest + 1 + m, pit.z0 + pit.nz + m), e -> true)) {
            Vec3 p = hanging.m_20182_();
            pit.supports.add(new double[] {p.f_82479_, p.f_82480_, p.f_82481_});
        }
        UoMoves.live(pit);
        return pit;
    }

    @Override
    public ServerLevel level() {
        return this.level;
    }

    @Override
    public boolean tick(long now) {
        if (!this.torn) {
            this.tear(now - this.begun);
        }
        if (now < this.closes) {
            return false;
        }
        this.torn = true;
        long since = now - this.closes;
        if ((since & 1L) == 0L) {
            this.raise(since + 2L);
        }
        return this.lowest + (since / STEP - 1L) * SLAB > this.highest;
    }

    /**
     * {@code t} ticks into the move: the columns whose chunk's turn it is torn down to where the hand's skin will be by their next one,
     * and no further.
     */
    private void tear(long t) {
        double[] c = new double[3];
        this.path.fist(Math.min(t + TURNS, this.path.landed() + BajrangClock.hang(this.path.power)), this.path.size(), c);
        double r = this.path.size();
        Scars scars = Scars.of(this.level);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        long until = System.nanoTime() + SHARE;
        int done = 0;
        boolean all = true;
        for (int k = 0; k < this.columns.length; k++) {
            int column = this.columns[(this.at + k) % this.columns.length];
            int x = this.x0 + column / this.nz;
            int z = this.z0 + column % this.nz;
            if (this.next[column] < this.floor[column]) {
                continue;
            }
            if (((x >> 4) + (z >> 4) + t) % TURNS != 0L) {
                all = false;
                continue;
            }
            int to = Math.max(this.floor[column], (int) Math.floor(c[1] - this.low[column] * r));
            for (int y = this.next[column]; y >= to; y--) {
                if (this.water.held(x, y, z)) {
                    this.next[column] = this.floor[column] - 1; // this column ends here
                    break;
                }
                if (scars.hollow(this.owner, pos.m_122178_(x, y, z), this.supports, this.sea[column] && y < this.path.ground, this.back(x, y, z))
                    == Scars.TORN) {
                    done++;
                }
                this.next[column] = y - 1;
            }
            all &= this.next[column] < this.floor[column];
            if (done >= MOST || (k & 15) == 15 && System.nanoTime() > until) {
                // the rest of the round next tick, from where it stopped
                this.at = (this.at + k + 1) % this.columns.length;
                return;
            }
        }
        this.torn = all;
    }

    /** When a block of the hole is put back: with its layers' turn in its chunk, all of them there in the one tick. */
    private long back(int x, int y, int z) {
        return this.closes + (long) (Math.max(0, y - this.lowest) / SLAB) * STEP + turn(x, z);
    }

    /** The chunk's own tick among the {@link #STEP} as the ground closes: no two within four chunks of each other the same. */
    static int turn(int x, int z) {
        return (x >> 4 & 3) + (z >> 4 & 3) * 4;
    }

    /** The column of ({@code x}, {@code z}) in the tables, or -1 when the fist is not over it. */
    private int column(double x, double z) {
        int i = (int) Math.floor(x) - this.x0;
        int j = (int) Math.floor(z) - this.z0;
        if (i < 0 || j < 0 || i >= this.nx || j >= this.nz) {
            return -1;
        }
        int k = i * this.nz + j;
        return this.floor[k] == Integer.MAX_VALUE ? -1 : k;
    }

    /** The bottom of the hole at ({@code x}, {@code z}): the height a body stands at there, or NaN outside it. */
    double bottom(double x, double z) {
        int k = this.column(x, z);
        return k < 0 ? Double.NaN : this.floor[k];
    }

    /** The blocks a body {@code wide} and {@code tall} would be pressed through torn out of its way at once, from its feet at {@code y} down to {@code to}. */
    void clear(double x, double y, double z, double wide, double tall, double to) {
        Scars scars = Scars.of(this.level);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        double half = wide * 0.5 + 0.1;
        for (int i = (int) Math.floor(x - half); i <= (int) Math.floor(x + half); i++) {
            for (int j = (int) Math.floor(z - half); j <= (int) Math.floor(z + half); j++) {
                int k = this.column(i + 0.5, j + 0.5);
                if (k < 0) {
                    continue;
                }
                for (int h = (int) Math.floor(y + tall); h >= Math.max(this.floor[k], (int) Math.floor(to)); h--) {
                    if (this.water.held(i, h, j)) {
                        break;
                    }
                    scars.hollow(this.owner, pos.m_122178_(i, h, j), this.supports, this.sea[k] && h < this.path.ground, this.back(i, h, j));
                }
            }
        }
    }

    /** The deepest place near ({@code x}, {@code z}) with room for a body {@code wide}: its middle, or null (no hole there). */
    double[] deepest(double x, double z, double wide) {
        double best = Double.MAX_VALUE;
        double[] out = null;
        int half = (int) Math.ceil(wide * 0.5);
        for (int k : this.columns) {
            if (this.floor[k] > this.lowest + 2) {
                continue;
            }
            int i = k / this.nz;
            int j = k % this.nz;
            boolean room = true;
            for (int a = -half; a <= half && room; a++) {
                for (int b = -half; b <= half && room; b++) {
                    int near = this.column(this.x0 + i + a + 0.5, this.z0 + j + b + 0.5);
                    room = near >= 0 && this.floor[near] <= this.floor[k];
                }
            }
            double dx = this.x0 + i + 0.5 - x;
            double dz = this.z0 + j + 0.5 - z;
            double d = dx * dx + dz * dz + (room ? 0.0 : 1.0E6);
            if (d < best) {
                best = d;
                out = new double[] {this.x0 + i + 0.5, this.z0 + j + 0.5};
            }
        }
        return out;
    }

    /** Whoever is still in the hole raised onto what will have closed by {@code since} ticks after it began to, just ahead of it. */
    private void raise(long since) {
        double most = this.lowest + (since / STEP + 1L) * SLAB;
        AABB box = new AABB(this.x0, this.lowest - 1.0, this.z0, this.x0 + this.nx, Math.min(most, this.highest + 1.0), this.z0 + this.nz);
        for (LivingEntity body : this.level.m_6443_(LivingEntity.class, box, e -> e.m_6084_() && !e.m_5833_() && !e.m_20159_())) {
            int k = this.column(body.m_20185_(), body.m_20189_());
            if (k < 0 || com.hexhaki.piece.boss.BossGuard.immovable(body)) {
                continue;
            }
            long steps = Math.floorDiv(since - turn((int) Math.floor(body.m_20185_()), (int) Math.floor(body.m_20189_())), (long) STEP) + 1L;
            double up = Math.min(this.lowest + steps * SLAB, this.top[k]);
            if (steps > 0L && body.m_20186_() >= this.floor[k] - 0.5 && body.m_20186_() < up) {
                body.m_6021_(body.m_20185_(), up, body.m_20189_());
                body.f_19789_ = 0.0F;
            }
        }
    }
}
