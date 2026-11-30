package com.hexhaki.piece.ship;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 4.4.0: a ship made from the world's blocks (LAUNCH, at its helm: every block joined to the helm face to face, never the land or the
 * sea: ship/ShipBlocks.ground, at most ShipBlocks.MOST; taken out of the world, the sea put back where they stood under its level) and
 * put back into the world (DOCK: turned to the nearest quarter, set on the grid, if every block it needs is free: air, water or
 * anything without a box).
 */
public final class ShipAssembly {
    private ShipAssembly() {
    }

    /** The grid of a ship's blocks (cells as palette indices; the palette's masses, boxes, tightness from the block states). */
    public static ShipGrid grid(Level level, int sx, int sy, int sz, int[] cells, BlockState[] palette) {
        int n = palette.length;
        int[] ids = new int[n];
        float[] mass = new float[n];
        float[][] boxes = new float[n][];
        boolean[] tight = new boolean[n];
        for (int i = 1; i < n; i++) {
            BlockState s = palette[i];
            ids[i] = Block.m_49956_(s);
            String path = ForgeRegistries.BLOCKS.getKey(s.m_60734_()).m_135815_();
            mass[i] = ShipBlocks.mass(path);
            List<AABB> parts = s.m_60812_(level, BlockPos.f_121853_).m_83299_();
            float[] b = new float[parts.size() * 6];
            for (int k = 0; k < parts.size(); k++) {
                AABB a = parts.get(k);
                b[k * 6] = (float) a.f_82288_;
                b[k * 6 + 1] = (float) a.f_82289_;
                b[k * 6 + 2] = (float) a.f_82290_;
                b[k * 6 + 3] = (float) a.f_82291_;
                b[k * 6 + 4] = (float) a.f_82292_;
                b[k * 6 + 5] = (float) a.f_82293_;
            }
            boxes[i] = b;
            tight[i] = s.m_60838_(level, BlockPos.f_121853_);
        }
        return new ShipGrid(sx, sy, sz, cells, ids, mass, boxes, tight);
    }

    // ------------------------------------------------------------------------------------------------------------------ launch

    /** Launches the ship whose helm is at {@code helm} (the player who did it is told why if it cannot). */
    public static void launch(ServerLevel level, BlockPos helm, Player player) {
        Set<BlockPos> found = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        found.add(helm.m_7949_());
        queue.add(helm.m_7949_());
        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            for (int[] d : new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
                BlockPos q = p.m_7918_(d[0], d[1], d[2]);
                if (found.contains(q)) {
                    continue;
                }
                BlockState s = level.m_8055_(q);
                if (s.m_60795_() || ShipBlocks.ground(ForgeRegistries.BLOCKS.getKey(s.m_60734_()).m_135815_())) {
                    continue;
                }
                found.add(q);
                if (found.size() > ShipBlocks.MOST) {
                    player.m_5661_(Component.m_237113_("This ship is too big, or it is joined to the land (at most " + ShipBlocks.MOST
                        + " blocks)."), true);
                    return;
                }
                queue.add(q);
            }
        }
        int x0 = Integer.MAX_VALUE;
        int y0 = Integer.MAX_VALUE;
        int z0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE;
        int y1 = Integer.MIN_VALUE;
        int z1 = Integer.MIN_VALUE;
        for (BlockPos p : found) {
            x0 = Math.min(x0, p.m_123341_());
            y0 = Math.min(y0, p.m_123342_());
            z0 = Math.min(z0, p.m_123343_());
            x1 = Math.max(x1, p.m_123341_());
            y1 = Math.max(y1, p.m_123342_());
            z1 = Math.max(z1, p.m_123343_());
        }
        int sx = x1 - x0 + 1;
        int sy = y1 - y0 + 1;
        int sz = z1 - z0 + 1;
        int[] cells = new int[sx * sy * sz];
        List<BlockState> palette = new ArrayList<>();
        Map<BlockState, Integer> index = new HashMap<>();
        palette.add(Blocks.f_50016_.m_49966_());
        Map<Integer, CompoundTag> entities = new HashMap<>();
        int helmCell = -1;
        for (BlockPos p : found) {
            BlockState s = level.m_8055_(p);
            Integer i = index.get(s);
            if (i == null) {
                i = palette.size();
                palette.add(s);
                index.put(s, i);
            }
            int cell = (p.m_123341_() - x0) + sx * ((p.m_123343_() - z0) + sz * (p.m_123342_() - y0));
            cells[cell] = i;
            if (p.equals(helm)) {
                helmCell = cell;
            }
            BlockEntity be = level.m_7702_(p);
            if (be != null) {
                entities.put(cell, be.m_187480_());
            }
        }
        BlockState[] states = palette.toArray(new BlockState[0]);
        ShipGrid g = grid(level, sx, sy, sz, cells, states);
        // the bow: the way the player faced, to the nearest quarter (ship-local = world at launch)
        float yaw = player.m_146908_();
        double fx = -Math.sin(Math.toRadians(yaw));
        double fz = Math.cos(Math.toRadians(yaw));
        float bowX = Math.abs(fx) > Math.abs(fz) ? (float) Math.signum(fx) : 0.0F;
        float bowZ = Math.abs(fx) > Math.abs(fz) ? 0.0F : (float) Math.signum(fz);
        ShipEntity ship = com.hexhaki.piece.PieceEntities.SHIP.get().m_20615_(level);
        if (ship == null) {
            return;
        }
        double cx = x0 + g.comX;
        double cy = y0 + g.comY;
        double cz = z0 + g.comZ;
        ship.m_6034_(cx, cy, cz);
        ship.blockEntities.putAll(entities);
        ship.build(g, states, bowX, bowZ, helmCell, cx, cy, cz);
        // its blocks out of the world: things that hang on others first (torches, ladders) so nothing drops; the sea back under its level
        int sea = level.m_5736_();
        List<BlockPos> order = new ArrayList<>(found);
        order.sort((a, b) -> Integer.compare(b.m_123342_(), a.m_123342_()));
        for (BlockPos p : order) {
            BlockEntity be = level.m_7702_(p);
            if (be != null) {
                Clearable.m_18908_(be);
            }
        }
        for (BlockPos p : order) {
            boolean wet = p.m_123342_() < sea && touchesWater(level, p, found);
            level.m_7731_(p, wet ? Blocks.f_49990_.m_49966_() : Blocks.f_50016_.m_49966_(), 2 | 16);
        }
        fillSea(level, x0, y0, z0, x1, y1, z1, sea);
        level.m_7967_(ship);
        player.m_5661_(Component.m_237113_("The ship is launched. Take the helm to sail her (W/S sails, A/D rudder, Space anchor)."), true);
    }

    /** Whether a place the ship leaves had the sea beside it (water outside the ship's own blocks). */
    static boolean touchesWater(Level level, BlockPos p, Set<BlockPos> ship) {
        for (int[] d : new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, -1, 0}, {0, 1, 0}}) {
            BlockPos q = p.m_7918_(d[0], d[1], d[2]);
            if (!ship.contains(q) && level.m_6425_(q).m_205070_(net.minecraft.tags.FluidTags.f_13131_)) {
                return true;
            }
        }
        // inside a hull's floor the sea was never beside it, but the sea is the world's level: water unless it was dry land around
        return false;
    }

    /**
     * The sea back where the ship stood: every empty place in its box under the sea's level that the sea reaches (from a water block
     * beside it, place to place) made water (a dry dock's floor stays dry: the sea never reaches it).
     */
    static void fillSea(Level level, int x0, int y0, int z0, int x1, int y1, int z1, int sea) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        int top = Math.min(y1, sea - 1);
        for (int y = y0; y <= top; y++) {
            for (int z = z0; z <= z1; z++) {
                for (int x = x0; x <= x1; x++) {
                    BlockPos p = new BlockPos(x, y, z);
                    if (!level.m_8055_(p).m_60795_()) {
                        continue;
                    }
                    for (int[] d : new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, 1, 0}, {0, -1, 0}}) {
                        if (level.m_6425_(p.m_7918_(d[0], d[1], d[2])).m_205070_(net.minecraft.tags.FluidTags.f_13131_)) {
                            queue.add(p);
                            seen.add(p);
                            break;
                        }
                    }
                }
            }
        }
        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            level.m_7731_(p, Blocks.f_49990_.m_49966_(), 2 | 16);
            for (int[] d : new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, 1, 0}, {0, -1, 0}}) {
                BlockPos q = p.m_7918_(d[0], d[1], d[2]);
                if (q.m_123341_() < x0 || q.m_123341_() > x1 || q.m_123342_() < y0 || q.m_123342_() > top || q.m_123343_() < z0
                    || q.m_123343_() > z1 || seen.contains(q) || !level.m_8055_(q).m_60795_()) {
                    continue;
                }
                seen.add(q);
                queue.add(q);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ dock

    /**
     * Puts the ship back into the world: its heading to the nearest quarter, its cells on the block grid nearest where they are, every
     * one needing a free place (air, water, nothing solid); its riders let go first. Returns false (and nothing changes) if there is no
     * room.
     */
    public static boolean dock(ShipEntity ship, Player player) {
        Level level = ship.m_9236_();
        ShipGrid g = ship.grid;
        ShipPhysics s = ship.physics;
        int quarter = Math.floorMod((int) Math.round(s.yaw / (Math.PI / 2.0)), 4);
        // the grid's corner where it would stand turned by whole quarters: from its centre of mass's place
        double turnYaw = quarter * Math.PI / 2.0;
        double cos = Math.round(Math.cos(turnYaw));
        double sin = Math.round(Math.sin(turnYaw));
        double ox = s.x - (g.comX * cos + g.comZ * sin);
        double oz = s.z - (-g.comX * sin + g.comZ * cos);
        double oy = s.y - g.comY;
        int bx = (int) Math.round(ox);
        int by = (int) Math.round(oy);
        int bz = (int) Math.round(oz);
        Rotation rotation = quarter == 0 ? Rotation.NONE : quarter == 1 ? Rotation.COUNTERCLOCKWISE_90 : quarter == 2 ? Rotation.CLOCKWISE_180
            : Rotation.CLOCKWISE_90;
        List<BlockPos> places = new ArrayList<>();
        List<Integer> cellsAt = new ArrayList<>();
        for (int y = 0; y < g.sy; y++) {
            for (int z = 0; z < g.sz; z++) {
                for (int x = 0; x < g.sx; x++) {
                    int cell = g.index(x, y, z);
                    if (g.cells[cell] == 0) {
                        continue;
                    }
                    // a cell's corner (x, z) turned: (x cos + z sin, -x sin + z cos); a block's own corner moves with the turn
                    double cx = x + 0.5;
                    double cz = z + 0.5;
                    double wx = cx * cos + cz * sin;
                    double wz = -cx * sin + cz * cos;
                    BlockPos p = new BlockPos(bx + (int) Math.floor(wx), by + y, bz + (int) Math.floor(wz));
                    BlockState there = level.m_8055_(p);
                    if (!there.m_60795_() && !there.m_60812_(level, p).m_83281_()) {
                        player.m_5661_(Component.m_237113_("No room to dock here: move her clear of the land and anything solid."), true);
                        return false;
                    }
                    places.add(p);
                    cellsAt.add(cell);
                }
            }
        }
        for (Object passenger : ship.m_20197_().toArray()) {
            ship.letGo((net.minecraft.world.entity.Entity) passenger);
        }
        for (int i = 0; i < places.size(); i++) {
            int cell = cellsAt.get(i);
            BlockState state = ship.state(cell).m_60717_(rotation);
            level.m_7731_(places.get(i), state, 3);
        }
        for (int i = 0; i < places.size(); i++) {
            CompoundTag tag = ship.blockEntities.get(cellsAt.get(i));
            if (tag != null) {
                BlockEntity be = level.m_7702_(places.get(i));
                if (be != null) {
                    be.m_142466_(tag);
                    be.m_6596_();
                }
            }
        }
        ship.m_146870_();
        player.m_5661_(Component.m_237113_("The ship is docked: her blocks are back in the world."), true);
        return true;
    }
}
