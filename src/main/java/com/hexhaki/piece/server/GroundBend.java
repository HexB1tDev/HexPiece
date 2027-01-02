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

import com.hexhaki.piece.yami.TremorBend;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The real ground broken and bent by a blow (yami/TremorBend says how far each column of it goes), column by column as the blow's front gets
 * there, within Scars' blocks a tick (the rest the next tick), and all of it back in its place later. Ground that lies bent already is left as it
 * lies until then. The Gura ultimate bends its own shape of it with the same {@link #column}.
 */
final class GroundBend implements UoMoves.Live {
    private final ServerLevel level;
    private final ServerPlayer owner;
    private final int baseY;
    private final long back;
    private final double speed;
    /** x, z, how far, and how far off (sixteenths of a block), the nearest first. */
    private final List<int[]> columns = new ArrayList<>();
    private final List<double[]> supports;
    private int next;
    private int age;

    private GroundBend(ServerLevel level, ServerPlayer owner, Vec3 at, TremorBend.Blow blow, long back) {
        this.level = level;
        this.owner = owner;
        this.baseY = (int) Math.floor(at.f_82480_ - 0.01);
        this.back = back;
        this.speed = blow.speed();
        double far = blow.reach() + 6.0;
        for (int x = (int) Math.floor(at.f_82479_ - far); x <= (int) Math.ceil(at.f_82479_ + far); x++) {
            for (int z = (int) Math.floor(at.f_82481_ - far); z <= (int) Math.ceil(at.f_82481_ + far); z++) {
                int by = TremorBend.at(blow, at.f_82479_, at.f_82481_, x, z);
                if (by != 0) {
                    this.columns.add(new int[] {x, z, by, (int) (Math.hypot(x + 0.5 - at.f_82479_, z + 0.5 - at.f_82481_) * 16.0)});
                }
            }
        }
        this.columns.sort((a, b) -> Integer.compare(a[3], b[3]));
        this.supports = YamiHole.hangings(level, at, far);
    }

    /** {@code blow} struck on the ground at {@code at}, which grows back {@code back} ticks later; nothing where the world's rules keep its ground. */
    static void begin(ServerPlayer owner, Vec3 at, TremorBend.Blow blow, long back) {
        ServerLevel level = (ServerLevel) owner.m_9236_();
        if (YamiHole.terrain(level)) {
            UoMoves.live(new GroundBend(level, owner, at, blow, back));
        }
    }

    @Override
    public ServerLevel level() {
        return this.level;
    }

    @Override
    public boolean tick(long now) {
        this.age++;
        double front = this.age * this.speed * 16.0;
        Scars scars = Scars.of(this.level);
        while (this.next < this.columns.size() && this.columns.get(this.next)[3] <= front && scars.room()) {
            int[] c = this.columns.get(this.next++);
            column(scars, this.level, this.owner, this.supports, this.baseY, c[0], c[1], c[2], this.back);
        }
        return this.next >= this.columns.size() || this.age > 400 || !this.owner.m_6084_();
    }

    /** What stands for {@code block} where it is heaved up: sand and gravel would fall, so what they lie on does. */
    private static BlockState firm(BlockState block) {
        Block of = block.m_60734_();
        return !(of instanceof FallingBlock) ? block : (of == Blocks.f_49992_ ? Blocks.f_50062_ : of == Blocks.f_49993_ ? Blocks.f_50394_ : Blocks.f_50069_).m_49966_();
    }

    /**
     * The column at ({@code x}, {@code z}) moved {@code o} blocks, its top looked for round {@code baseY}. Sunk it loses its top blocks and has its
     * own surface back at the bottom (the grass goes down with it); lifted it is built up out of what is under its top. Nothing of it under water,
     * in a tree, or up into a body; none that a blow has bent before and that has not grown back.
     */
    static void column(Scars scars, ServerLevel level, LivingEntity owner, List<double[]> supports, int baseY, int x, int z, int o, long back) {
        int top = -1;
        BlockState state = null;
        for (int y = baseY + 8; y >= baseY - 12; y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (Scars.holds(level, pos)) {
                return; // it is bent already
            }
            if (!level.m_6425_(pos).m_76178_()) {
                return; // under water: left alone
            }
            BlockState here = level.m_8055_(pos);
            if (here.m_60795_() || here.m_60812_(level, pos).m_83281_()) {
                continue;
            }
            if (here.m_60734_() instanceof LeavesBlock) {
                return; // trees stand
            }
            top = y;
            state = here;
            break;
        }
        if (state == null) {
            return;
        }
        BlockPos below = new BlockPos(x, top - 1, z);
        BlockState under = level.m_8055_(below);
        if (under.m_60795_() || !under.m_60819_().m_76178_() || under.m_155947_()) {
            under = state;
        }
        BlockPos above = new BlockPos(x, top + 1, z);
        boolean plant = !level.m_8055_(above).m_60795_();
        if (o < 0) {
            if (plant) {
                scars.tear(owner, above, supports, back);
            }
            int k = -o;
            for (int i = 0; i < k; i++) {
                if (scars.tear(owner, new BlockPos(x, top - i, z), supports, back) == Scars.REFUSED) {
                    return;
                }
            }
            BlockPos floor = new BlockPos(x, top - k, z);
            if (!(state.m_60734_() instanceof FallingBlock) && !level.m_8055_(floor).m_60795_()) {
                scars.swap(owner, floor, state, supports, back);
            }
            return;
        }
        if (state.m_155947_()) {
            return;
        }
        if (!level.m_6443_(LivingEntity.class, new AABB(x, top + 1, z, x + 1, top + 1 + o, z + 1), LivingEntity::m_6084_).isEmpty()) {
            return;
        }
        BlockState body = firm(under);
        if (under != state && scars.swap(owner, new BlockPos(x, top, z), body, supports, back) == Scars.REFUSED) {
            return;
        }
        for (int i = 1; i <= o; i++) {
            if (scars.swap(owner, new BlockPos(x, top + i, z), i == o ? firm(state) : body, supports, back) == Scars.REFUSED) {
                return;
            }
        }
    }
}
