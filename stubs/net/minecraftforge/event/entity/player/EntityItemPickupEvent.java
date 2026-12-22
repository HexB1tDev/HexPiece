// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.entity.player;

/** Posted by ItemEntity.playerTouch before the item goes into the pack (cancelable: nothing further is done). */
public class EntityItemPickupEvent extends PlayerEvent {
    public net.minecraft.world.entity.item.ItemEntity getItem() { throw new UnsupportedOperationException(); }
}
