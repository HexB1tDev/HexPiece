// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.entity.player;

public class PlayerInteractEvent extends PlayerEvent {
    public net.minecraft.world.InteractionHand getHand() { throw new UnsupportedOperationException(); }

    /** 6.9.2 */ public net.minecraft.world.level.Level getLevel() { throw new UnsupportedOperationException(); }
    public void setCancellationResult(net.minecraft.world.InteractionResult result) { throw new UnsupportedOperationException(); }

    /** 1.3.25: an item used in the air (the quinque cases open on it). */
    public static class RightClickItem extends PlayerInteractEvent {
    }

    /** 4.1.51: the block a player uses (the CCG tower's lift buttons). */
    public net.minecraft.core.BlockPos getPos() { throw new UnsupportedOperationException(); }

    /** 4.1.51: a block used (pressed, opened) with a hand. */
    public static class RightClickBlock extends PlayerInteractEvent {
        /** (1.1.8) */ public void setUseItem(net.minecraftforge.eventbus.api.Event.Result triggerItem) { throw new UnsupportedOperationException(); }
    }

    /** 1.1.8: a block hit. */
    public static class LeftClickBlock extends PlayerInteractEvent {
    }

    public static class EntityInteract extends PlayerInteractEvent {
        public net.minecraft.world.entity.Entity getTarget() { throw new UnsupportedOperationException(); }
    }

    /** 5.3.2: an entity used at a point of it (an armour stand takes what it is given here). */
    public static class EntityInteractSpecific extends PlayerInteractEvent {
        public net.minecraft.world.entity.Entity getTarget() { throw new UnsupportedOperationException(); }
    }
}
