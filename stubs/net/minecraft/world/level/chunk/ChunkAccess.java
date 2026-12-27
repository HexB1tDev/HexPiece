// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.level.chunk;

/** Real hierarchy: ChunkAccess -> BlockGetter, BiomeManager.NoiseBiomeSource, StructureAccess (its getStartForStructure). */
public abstract class ChunkAccess {
    /** getStartForStructure(structure) (4.1.13) */ public net.minecraft.world.level.levelgen.structure.StructureStart m_213652_(
        net.minecraft.world.level.levelgen.structure.Structure structure) { throw new UnsupportedOperationException(); }
    /** getPos (4.1.14) */ public net.minecraft.world.level.ChunkPos m_7697_() { throw new UnsupportedOperationException(); }
    /** getInhabitedTime (2.0.6: how long players have been near it) */ public long m_6319_() { throw new UnsupportedOperationException(); }
}
