// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.entity.player;

/** 5.3.2: a player's container screen opened or closed. */
public class PlayerContainerEvent extends PlayerEvent {
    public net.minecraft.world.inventory.AbstractContainerMenu getContainer() { throw new UnsupportedOperationException(); }

    public static class Close extends PlayerContainerEvent {
    }
}
