// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.entity.item;

/** 5.3.2: a player throwing a stack out of the inventory (ForgeHooks.onPlayerTossEvent); cancelled, it never enters the world. */
public class ItemTossEvent extends ItemEvent {
    public net.minecraft.world.entity.player.Player getPlayer() { throw new UnsupportedOperationException(); }
}
