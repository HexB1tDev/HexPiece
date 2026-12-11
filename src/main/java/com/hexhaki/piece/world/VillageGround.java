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

/**
 * 5.5.0, Village 2.0 (the owner: "place them on the islands. Never on the water, always on islands. Doesn't matter the biome ... They
 * spawn anywhere, as long as it's not in the water"): a village (hexhaki:sea_village, its jigsaw pieces tools/village2_build.py's) is
 * placed only where its heart is dry island ground, whatever the biome: its start and two rings round it ({@link #RINGS} of {@link #SPOKES}
 * spokes) all well inland and out of a river's valley (treasure/TreasureRules.ground: the island field and the river field, from the
 * world's seed, so no chunk need be made to know). The game asks it as it finds a village's start (mixin/StructureMixin, on
 * Structure.findValidGenerationPoint: world generation and /locate alike).
 */
public final class VillageGround {
    /** The village's structure. */
    public static final String VILLAGE = "hexhaki:sea_village";
    /** The rings round its start that must be dry (blocks), and the spokes of each. */
    public static final double[] RINGS = {28.0, 56.0};
    public static final int SPOKES = 8;

    private VillageGround() {
    }

    /** Whether a village may start at (x, z) in the world of {@code seed}: its start and every point of its rings dry ground. */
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
     * Whether the game's start for {@code structure} at {@code pos} is refused: ours (the village, by its name in the world's structure
     * registry) and not on dry ground.
     */
    public static boolean refused(net.minecraft.world.level.levelgen.structure.Structure structure,
        net.minecraft.world.level.levelgen.structure.Structure.GenerationContext context, net.minecraft.core.BlockPos pos) {
        net.minecraft.resources.ResourceLocation key = context.f_226621_().m_175515_(net.minecraft.core.registries.Registries.f_256944_)
            .m_7981_(structure);
        return key != null && VILLAGE.equals(key.toString()) && !dry(pos.m_123341_(), pos.m_123343_(), context.f_226627_());
    }
}
