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
import com.hexhaki.piece.ruin.OldWorld;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

/**
 * The lie of the land as it is made, chunks or no chunks: the first level over the solid ground of a column, as the generator's own
 * getBaseHeight gives it. That one sets up the whole of the land's noise anew for every single column, and a town asks for thousands of
 * them while the making of the land about it waits. Here the noise is set up once for a chunk, as the making of a chunk does, and every
 * column wanted of it is read from that: the same heights, many times sooner. Kept for all that is planned on one island after another.
 *
 * <p>Asked on the finds' own threads and on those the land is made on.
 */
final class LandHeights implements OldWorld.Land {
    private static final Heightmap.Types SOLID = Heightmap.Types.OCEAN_FLOOR_WG;
    /** Chunks kept, the least lately asked let go of first; and columns between two of those asked for at first. */
    static final int KEPT = 8_192;
    static final int APART = 4;
    private static final int CHUNK = 16;
    private static final Map<ServerLevel, LandHeights> OF = WorldMemory.of(new ConcurrentHashMap<>());

    private final ServerLevel level;
    private final ChunkGenerator generator;
    private final RandomState random;
    private final Predicate<BlockState> solid = SOLID.m_64299_();
    /** By chunk: the 16 columns {@link #APART} apart, or all 256. */
    private final Map<Long, short[]> chunks = new LinkedHashMap<>(256, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, short[]> eldest) {
            return this.size() > KEPT;
        }
    };
    /** Another mod's generator, or one that does not answer as the game's own: its getBaseHeight is asked for each column. */
    private volatile boolean strange;

    private LandHeights(ServerLevel level) {
        this.level = level;
        this.generator = level.m_7726_().m_8481_();
        this.random = level.m_7726_().m_214994_();
        this.strange = this.generator.getClass() != NoiseBasedChunkGenerator.class;
    }

    static LandHeights of(ServerLevel level) {
        return OF.computeIfAbsent(level, LandHeights::new);
    }

    @Override
    public int height(int x, int z) {
        if (this.strange) {
            return this.generator.m_214096_(x, z, SOLID, this.level, this.random);
        }
        long key = (long) (x >> 4) << 32 | z >> 4 & 0xFFFFFFFFL;
        boolean corner = Math.floorMod(x, APART) == 0 && Math.floorMod(z, APART) == 0;
        short[] known;
        synchronized (this.chunks) {
            known = this.chunks.get(key);
        }
        if (known == null || !corner && known.length < CHUNK * CHUNK) {
            try {
                known = this.read(x >> 4, z >> 4, corner ? APART : 1);
            } catch (RuntimeException | LinkageError failure) {
                this.strange = true;
                Guard.failed(failure, "LandHeights: the land read a chunk at a time");
                return this.height(x, z);
            }
            synchronized (this.chunks) {
                this.chunks.put(key, known);
            }
        }
        return known[at(x & 15, z & 15, known.length)];
    }

    /** Where the column (x, z) of a chunk is in what is known of it. */
    static int at(int x, int z, int length) {
        return length == CHUNK * CHUNK ? x * CHUNK + z : x / APART * (CHUNK / APART) + z / APART;
    }

    /** The chunk (cx, cz) read from the top down, each of its columns {@code step} apart to its first solid block, as a chunk is made. */
    private short[] read(int cx, int cz, int step) {
        NoiseGeneratorSettings settings = ((NoiseBasedChunkGenerator) this.generator).m_224341_().m_203334_();
        NoiseSettings noise = settings.f_64439_().m_224530_(this.level);
        int tall = noise.m_189212_();
        int wide = noise.m_189213_();
        if (wide % step != 0) {
            return this.read(cx, cz, 1);
        }
        int lowest = Math.floorDiv(noise.f_158688_(), tall);
        int cells = Math.floorDiv(noise.f_64508_(), tall);
        int across = CHUNK / wide;
        int per = wide / step;
        int n = CHUNK / step;
        short[] out = new short[n * n];
        Arrays.fill(out, (short) this.level.m_141937_());
        Columns land = new Columns(across, this.random, cx * CHUNK, cz * CHUNK, noise, settings, fluids(settings));
        boolean[] found = new boolean[per * per];
        land.m_188791_();
        for (int i = 0; i < across; i++) {
            land.m_188749_(i);
            for (int k = 0; k < across; k++) {
                Arrays.fill(found, false);
                int left = found.length;
                for (int cell = cells - 1; cell >= 0 && left > 0; cell--) {
                    land.m_188810_(cell, k);
                    for (int up = tall - 1; up >= 0 && left > 0; up--) {
                        int y = (lowest + cell) * tall + up;
                        land.m_209191_(y, up / (double) tall);
                        for (int c = 0; c < found.length; c++) {
                            if (found[c]) {
                                continue;
                            }
                            int dx = c / per * step;
                            int dz = c % per * step;
                            land.m_209230_(cx * CHUNK + i * wide + dx, dx / (double) wide);
                            land.m_209241_(cz * CHUNK + k * wide + dz, dz / (double) wide);
                            BlockState block = land.block();
                            if (block == null || this.solid.test(block)) { // none given: the land's own stone
                                found[c] = true;
                                left--;
                                out[((i * wide + dx) / step) * n + (k * wide + dz) / step] = (short) (y + 1);
                            }
                        }
                    }
                }
            }
            land.m_188804_();
        }
        land.m_209248_();
        return out;
    }

    /** The sea to its level, lava at the bottom of the world: as the generator fills what is hollow. */
    private static Aquifer.FluidPicker fluids(NoiseGeneratorSettings settings) {
        int deep = Math.min(-54, settings.f_64444_());
        Aquifer.FluidStatus lava = new Aquifer.FluidStatus(-54, Blocks.f_49991_.m_49966_());
        Aquifer.FluidStatus sea = new Aquifer.FluidStatus(settings.f_64444_(), settings.f_64441_());
        return (x, y, z) -> y < deep ? lava : sea;
    }

    /**
     * A chunk's noise, its blocks told; and set up without the game's search for each of its thousands of parts among all the others, which
     * takes longer than all the columns do. Only the parts that keep answers are looked for: every other is asked as it stands either way.
     */
    private static final class Columns extends NoiseChunk {
        /** The game's own parts, which the search leaves as they are; another mod's go through it. */
        private static final ClassValue<Boolean> PLAIN = new ClassValue<>() {
            @Override
            protected Boolean computeValue(Class<?> type) {
                return type.getName().startsWith("net.minecraft.world.level.levelgen.DensityFunctions$") && !DensityFunctions.MarkerOrMarked.class.isAssignableFrom(type);
            }
        };

        Columns(int cells, RandomState random, int x, int z, NoiseSettings noise, NoiseGeneratorSettings settings, Aquifer.FluidPicker fluids) {
            super(cells, random, x, z, noise, DensityFunctions.BeardifierMarker.INSTANCE, settings, fluids, Blender.m_190153_());
        }

        @Override
        protected DensityFunction m_209213_(DensityFunction part) {
            if (part instanceof DensityFunctions.HolderHolder held) {
                return held.f_208636_().m_203334_();
            }
            return PLAIN.get(part.getClass()) ? part : super.m_209213_(part);
        }

        BlockState block() {
            return this.m_209247_();
        }
    }
}
