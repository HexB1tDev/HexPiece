// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.entity.ai.village.poi;

/** The game's own index of beds, job sites and the like. */
public class PoiManager {
    /** findAll(type, position, middle, reach, occupancy) */
    public java.util.stream.Stream<net.minecraft.core.BlockPos> m_27138_(java.util.function.Predicate<net.minecraft.core.Holder<PoiType>> type,
        java.util.function.Predicate<net.minecraft.core.BlockPos> at, net.minecraft.core.BlockPos middle, int reach, Occupancy occupancy) {
        throw new UnsupportedOperationException();
    }

    public enum Occupancy {
        ANY
    }
}
