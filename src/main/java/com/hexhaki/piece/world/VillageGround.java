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
package com.hexhaki.piece.world;

import com.hexhaki.piece.treasure.TreasureRules;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The towns' ground: one town to an island, at its heart, planned and built by the mod itself (town/TownPlan, server/TownWorks). The first towns
 * (hexhaki:sea_village and hexhaki:sea_village_greece; their jigsaw pieces tools/village3_build.py's) began in the very same chunk; none
 * is made any more, those of worlds from before are known again by it (town/OldTown). A town stands only where its whole reach is dry
 * island ground, whatever the biome: its start and the rings round it ({@link #RINGS} of {@link #SPOKES} spokes, out to where a town's
 * last houses stand) all inland and out of a river's valley (treasure/TreasureRules.ground: the island field and the river field, from
 * the world's seed, so no chunk need be made to know). Of all the starts the villages' structure set tries on an island (its random
 * spread, {@link #SPACING}, {@link #SEPARATION}, {@link #SALT}, worked out here as the game works them out), the one nearest the island's
 * middle with dry ground all round is the island's ({@link #chosen}), so an island never holds two and a large one is not missed. The game
 * asks as it finds a start of the first towns (mixin/StructureMixin, on Structure.findValidGenerationPoint: world generation and /locate
 * alike) and is always refused ({@link #refused}).
 */
public final class VillageGround {
    /** The villages' structures. */
    public static final java.util.Set<String> VILLAGES = java.util.Set.of("hexhaki:sea_village", "hexhaki:sea_village_greece");
    /** The rings round a start that must be dry (blocks; the outermost where a town's last houses stand), and the spokes of each. */
    public static final double[] RINGS = {28.0, 56.0, 84.0, 104.0};
    public static final int SPOKES = 8;
    /** The villages' structure set's random spread (worldgen/structure_set/sea_villages.json; chunks, and its salt). */
    public static final int SPACING = 8;
    public static final int SEPARATION = 4;
    public static final int SALT = 1429874223;
    /** Each island's chosen start (chunk x, z as one long; NONE when it has no room for a village), by seed and island. */
    private static final long NONE = Long.MIN_VALUE;
    private static final Map<Long, Long> CHOSEN = new ConcurrentHashMap<>();

    private VillageGround() {
    }

    /** Whether a village's whole reach about (x, z) in the world of {@code seed} is dry ground: its start and every point of its rings. */
    public static boolean dry(double x, double z, long seed) {
        if (!TreasureRules.ground(x, z, seed)) {
            return false;
        }
        for (double r : RINGS) {
            for (int k = 0; k < SPOKES; k++) {
                double a = Math.PI * 2.0 * k / SPOKES;
                if (!TreasureRules.ground(x + Math.cos(a) * r, z + Math.sin(a) * r, seed)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * The chunk the structure set tries in its region (rx, rz): RandomSpreadStructurePlacement's linear spread, its random seeded as
     * WorldgenRandom.setLargeFeatureWithSalt seeds it (a legacy random: java.util.Random's own).
     */
    public static int[] tried(int rx, int rz, long seed) {
        Random r = new Random(rx * 341873128712L + rz * 132897987541L + seed + SALT);
        int k = SPACING - SEPARATION;
        int dx = r.nextInt(k);
        int dz = r.nextInt(k);
        return new int[] {rx * SPACING + dx, rz * SPACING + dz};
    }

    /** The island (x, z) lies on (IslandField.held: its middle, its radius, ...; its cell in [6], [7]), or null at sea. */
    public static double[] island(double x, double z, long seed) {
        int ci = (int) Math.floor(x / IslandField.CELL);
        int cj = (int) Math.floor(z / IslandField.CELL);
        double[] best = null;
        double most = 0.0;
        for (int di = -1; di <= 1; di++) {
            for (int dj = -1; dj <= 1; dj++) {
                double[] is = IslandField.kept(ci + di, cj + dj, seed);
                if (is == null) {
                    continue;
                }
                double dx = x - is[0];
                double dz = z - is[1];
                double inside = IslandField.coast(is, Math.atan2(dz, dx)) - Math.sqrt(dx * dx + dz * dz);
                if (inside > most) {
                    most = inside;
                    best = new double[] {is[0], is[1], is[2], is[3], is[4], is[5], ci + di, cj + dj};
                }
            }
        }
        return best;
    }

    /**
     * The island's start: of the chunks the structure set tries on the island of (x, z), the one whose corner lies nearest the island's
     * middle with its whole reach dry; null if none has room for a village, a warlord holds it or (x, z) is at sea.
     */
    public static int[] chosen(double x, double z, long seed) {
        double[] is = island(x, z, seed);
        if (is == null || Strongholds.held((long) is[6], (long) is[7], seed)) {
            return null; // at sea, or a warlord's island
        }
        long key = seed * 31L + (long) is[6] * 1_000_003L + (long) is[7];
        Long known = CHOSEN.get(key);
        if (known == null) {
            if (CHOSEN.size() > 4096) {
                CHOSEN.clear();
            }
            known = pick(is, seed);
            CHOSEN.put(key, known);
        }
        return known == NONE ? null : new int[] {(int) (known >> 32), (int) (long) known};
    }

    private static long pick(double[] is, long seed) {
        double reach = is[2] * 1.4 + 16.0; // the island's radius with its lobes
        int region = SPACING * 16;
        int rx0 = Math.floorDiv((int) Math.floor(is[0] - reach), region);
        int rx1 = Math.floorDiv((int) Math.ceil(is[0] + reach), region);
        int rz0 = Math.floorDiv((int) Math.floor(is[1] - reach), region);
        int rz1 = Math.floorDiv((int) Math.ceil(is[1] + reach), region);
        long best = NONE;
        double nearest = Double.MAX_VALUE;
        for (int rx = rx0; rx <= rx1; rx++) {
            for (int rz = rz0; rz <= rz1; rz++) {
                int[] c = tried(rx, rz, seed);
                double bx = c[0] * 16.0;
                double bz = c[1] * 16.0;
                double d = Math.hypot(bx - is[0], bz - is[1]);
                if (d >= nearest || d > reach) {
                    continue;
                }
                double[] on = island(bx, bz, seed);
                if (on == null || on[6] != is[6] || on[7] != is[7] || !dry(bx, bz, seed)) {
                    continue;
                }
                nearest = d;
                best = ((long) c[0] << 32) | (c[1] & 0xFFFFFFFFL);
            }
        }
        return best;
    }

    /** Whether a village may start in the chunk (cx, cz) of the world of {@code seed}: it is its island's chosen start. */
    public static boolean allowed(int cx, int cz, long seed) {
        int[] c = chosen(cx * 16.0, cz * 16.0, seed);
        return c != null && c[0] == cx && c[1] == cz;
    }

    /**
     * Whether the game's start for {@code structure} is refused: any of the first towns (by its name in the world's structure registry), or a warlord's stronghold anywhere but on its own ground (world/Strongholds).
     */
    public static boolean refused(net.minecraft.world.level.levelgen.structure.Structure structure,
        net.minecraft.world.level.levelgen.structure.Structure.GenerationContext context) {
        net.minecraft.resources.ResourceLocation key = context.f_226621_().m_175515_(net.minecraft.core.registries.Registries.f_256944_)
            .m_7981_(structure);
        if (key == null || !"hexhaki".equals(key.m_135827_())) {
            return false;
        }
        net.minecraft.world.level.ChunkPos chunk = context.f_226628_();
        if (!VILLAGES.contains(key.toString())) {
            return Strongholds.refused(key.toString(), chunk.m_45604_() >> 4, chunk.m_45605_() >> 4, context.f_226627_());
        }
        return true; // the towns are planned and built by themselves (town/TownPlan, server/TownWorks); no more of the first ones
    }
}
