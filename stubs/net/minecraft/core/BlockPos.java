// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.core;

public class BlockPos extends Vec3i {
    /** asLong (2.1.4) */ public long m_121878_() { throw new UnsupportedOperationException(); }
    /** below (2.2.5) */ public BlockPos m_7495_() { throw new UnsupportedOperationException(); }
    /** asLong(x, y, z) (4.3.9) */ public static long m_121882_(int x, int y, int z) { throw new UnsupportedOperationException(); }
    /** of(long) (2.1.4) */ public static BlockPos m_122022_(long packed) { throw new UnsupportedOperationException(); }
    public BlockPos(int x, int y, int z) { throw new UnsupportedOperationException(); }
    /** containing(x, y, z) */ public static BlockPos m_274561_(double x, double y, double z) { throw new UnsupportedOperationException(); }
    /** offset(x, y, z) (4.3.8) */ public BlockPos m_7918_(int x, int y, int z) { throw new UnsupportedOperationException(); }
    /** immutable (4.3.8) */ public BlockPos m_7949_() { throw new UnsupportedOperationException(); }
    /** ZERO (4.3.8) */ public static final BlockPos f_121853_ = null;

    /** containing(position): the block a point is in (4.9.5) */ public static BlockPos m_274446_(net.minecraft.core.Position pos) { throw new UnsupportedOperationException(); }
    /** 4.3.8: BlockPos.MutableBlockPos */
    public static class MutableBlockPos extends BlockPos {
        public MutableBlockPos() {
            super(0, 0, 0);
        }
        /** set(x, y, z) */ public MutableBlockPos m_122178_(int x, int y, int z) { throw new UnsupportedOperationException(); }
        /** set(x, y, z) of doubles, floored (4.9.5) */ public MutableBlockPos m_122169_(double x, double y, double z) { throw new UnsupportedOperationException(); }
        /** set(packed) (4.3.9) */ public MutableBlockPos m_122188_(long packed) { throw new UnsupportedOperationException(); }
    }
}
