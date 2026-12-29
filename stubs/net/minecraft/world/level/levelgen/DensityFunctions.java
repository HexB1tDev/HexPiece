// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.level.levelgen;

public final class DensityFunctions {
    /** No structure's ground shapes the land; protected in the game's source, public in its class file as every nested class is. */
    public enum BeardifierMarker implements BeardifierOrMarker {
        INSTANCE;

        @Override
        public double m_207386_(DensityFunction.FunctionContext context) { throw new UnsupportedOperationException(); }

        @Override
        public double m_207402_() { throw new UnsupportedOperationException(); }

        @Override
        public double m_207401_() { throw new UnsupportedOperationException(); }

        @Override
        public net.minecraft.util.KeyDispatchDataCodec<? extends DensityFunction> m_214023_() { throw new UnsupportedOperationException(); }
    }

    /** A function by its name in the registry; protected in the source, a record. */
    public abstract static class HolderHolder implements DensityFunction {
        /** function */ public net.minecraft.core.Holder<DensityFunction> f_208636_() { throw new UnsupportedOperationException(); }
    }

    /** What a chunk's noise keeps of a function's answers. */
    public interface MarkerOrMarked extends DensityFunction {
    }

    public interface BeardifierOrMarker extends DensityFunction.SimpleFunction {
    }
}
