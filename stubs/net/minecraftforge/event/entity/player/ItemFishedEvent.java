// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.entity.player;

/** The owner's Progression list (5.5.7): a catch reeled in (FishingHook.retrieve posts it). */
public class ItemFishedEvent extends PlayerEvent {
    /** 5.5.10: what was caught (a rare catch: the sea's treasures) */ public net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> getDrops() { throw new UnsupportedOperationException(); }
}
