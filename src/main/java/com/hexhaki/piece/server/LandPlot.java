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

import com.hexhaki.piece.ruin.Plot;
import com.hexhaki.piece.ruin.Sculpture;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The world as the works of the old world see it and change it (ruin/Plot). Only chunks that are there are asked and changed: beyond them all is
 * air, and stays. What a block counts as is told by the tags growth/*, once for each state in one work.
 */
final class LandPlot implements Plot<BlockState> {
    /** Set without a word to the blocks beside it; and so that these hear of it. */
    private static final int QUIET = 2 | 16;
    private static final int TOLD = 2;
    static final TagKey<Block> GROUND_TAG = tag("under");
    static final TagKey<Block> GROWN = tag("grown");
    /** What a land may have of itself that is neither ground nor plant: a boulder, ice, a mod's own stones. */
    private static final TagKey<Block> WILD_TAG = tag("wild");
    private static final TagKey<Block> LOGS = tag("trunks");
    private static final TagKey<Block> TREES = tag("trees");
    private static final java.util.Set<String> NO_SNOW = java.util.Set.of("minecraft:ice", "minecraft:packed_ice", "minecraft:barrier");

    /** Which chunks may be asked and changed. */
    interface There {
        boolean test(int cx, int cz);
    }

    private final WorldGenLevel level;
    private final There chunks;
    /** The world is being made there: no block hears of another. */
    private final boolean made;
    private final Map<BlockState, Integer> kinds = new IdentityHashMap<>();
    private final Map<Block, String> names = new IdentityHashMap<>();
    private final Map<BlockState, Boolean> set = new IdentityHashMap<>();
    private long chunk = Long.MIN_VALUE;
    private boolean there;

    LandPlot(ServerLevel level) {
        this.level = level;
        this.chunks = (cx, cz) -> RuinServer.ready(level, cx, cz);
        this.made = false;
    }

    /** The land about a chunk that is being made, {@code chunks} of it. */
    LandPlot(WorldGenLevel level, There chunks) {
        this.level = level;
        this.chunks = chunks;
        this.made = true;
    }

    static TagKey<Block> tag(String name) {
        return TagKey.m_203882_(Registries.f_256747_, new ResourceLocation("hexhaki", "growth/" + name));
    }

    /** A new tick: the chunks may have gone meanwhile. */
    void fresh() {
        this.chunk = Long.MIN_VALUE;
    }

    @Override
    public boolean known(int x, int z) {
        long key = Plot.key(x >> 4, z >> 4);
        if (key != this.chunk) {
            this.chunk = key;
            this.there = this.chunks.test(x >> 4, z >> 4);
        }
        return this.there;
    }

    @Override
    public BlockState at(int x, int y, int z) {
        return this.known(x, z) ? this.level.m_8055_(new BlockPos(x, y, z)) : Blocks.f_50016_.m_49966_();
    }

    @Override
    public void set(int x, int y, int z, BlockState to) {
        if (!this.known(x, z)) {
            return;
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockState is = this.level.m_8055_(pos);
        if (is != to) {
            // a tree that loses a part: its other leaves hear of it, and fall; not where hearing would call up a chunk
            boolean told = !this.made && is.m_204336_(TREES) && !to.m_204336_(TREES) && this.known(x - 1, z) && this.known(x + 1, z) && this.known(x, z - 1) && this.known(x, z + 1);
            this.level.m_7731_(pos, to, told ? TOLD : QUIET);
        }
    }

    @Override
    public int top(int x, int z) {
        return this.known(x, z) ? this.level.m_6924_(Heightmap.Types.WORLD_SURFACE, x, z) - 1 : 0;
    }

    @Override
    public int kind(BlockState state) {
        return this.kinds.computeIfAbsent(state, this::told);
    }

    @Override
    public boolean placed(BlockState state) {
        return this.set.computeIfAbsent(state, s -> s.toString().contains("persistent=true"));
    }

    private int told(BlockState s) {
        if (s.m_60795_()) {
            return AIR;
        }
        if (s.m_204336_(LOGS)) {
            return TRUNK;
        }
        if (s.m_204336_(TREES)) {
            return LEAVES;
        }
        String name = this.name(s);
        if (name.equals("minecraft:snow")) {
            return SNOW;
        }
        if (s.m_204336_(GROWN)) {
            return PLANT;
        }
        boolean wild = s.m_204336_(WILD_TAG);
        if (!s.m_60819_().m_76178_()) {
            // water, and what grows in it; not somebody's step with water in it
            return wild || s.m_204336_(GROUND_TAG) || name.contains("coral") || name.equals("minecraft:water") || name.equals("minecraft:bubble_column") ? WATER : MADE;
        }
        return s.m_204336_(GROUND_TAG) ? GROUND : wild ? WILD : MADE;
    }

    @Override
    public String name(BlockState state) {
        return this.names.computeIfAbsent(state.m_60734_(), block -> {
            ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
            return id == null ? "" : id.toString();
        });
    }

    @Override
    public BlockState of(String text, int turn) {
        return text.equals(Sculpture.AIR) ? Blocks.f_50016_.m_49966_() : RuinServer.state(text).m_60717_(RuinServer.turned(turn));
    }

    @Override
    public BlockState turned(BlockState state, int turn) {
        return state.m_60717_(RuinServer.turned(turn));
    }

    @Override
    public boolean bears(int x, int y, int z) {
        BlockState s = this.at(x, y, z);
        return s.m_204336_(TREES) || s.m_60783_(this.level, new BlockPos(x, y, z), Direction.UP) && !NO_SNOW.contains(this.name(s));
    }
}
