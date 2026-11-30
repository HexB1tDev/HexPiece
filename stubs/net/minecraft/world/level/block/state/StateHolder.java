// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.level.block.state;

/** 4.4.0: a block state's properties (the Ship's Helm's facing). */
public abstract class StateHolder<O, S> {
    /** setValue(property, value) */ public <T extends Comparable<T>, V extends T> S m_61124_(net.minecraft.world.level.block.state.properties.Property<T> property, V value) { throw new UnsupportedOperationException(); }
    /** hasProperty(property) (4.4.0) */ public boolean m_61138_(net.minecraft.world.level.block.state.properties.Property<?> property) { throw new UnsupportedOperationException(); }
    /** getValue(property) */ public <T extends Comparable<T>> T m_61143_(net.minecraft.world.level.block.state.properties.Property<T> property) { throw new UnsupportedOperationException(); }
}
