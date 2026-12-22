// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.level;

public class BlockEvent extends net.minecraftforge.eventbus.api.Event {
    /** 6.9.2 */ public net.minecraft.world.level.LevelAccessor getLevel() { throw new UnsupportedOperationException(); }
    /** 6.9.2 */ public net.minecraft.core.BlockPos getPos() { throw new UnsupportedOperationException(); }
    public static class BreakEvent extends BlockEvent {
        public BreakEvent(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.entity.player.Player player) { throw new UnsupportedOperationException(); }
        /** 6.9.2 */ public net.minecraft.world.entity.player.Player getPlayer() { throw new UnsupportedOperationException(); }
    }

    /** 4.4.9: a block placed by an entity (the Conqueror's will of a King: building). */
    public static class EntityPlaceEvent extends BlockEvent {
        public net.minecraft.world.entity.Entity getEntity() { throw new UnsupportedOperationException(); }
    }
}
