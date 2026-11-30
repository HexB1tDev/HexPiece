// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.entity.player;

public class AdvancementEvent extends PlayerEvent {
    public net.minecraft.advancements.Advancement getAdvancement() { throw new UnsupportedOperationException(); }

    /** 4.4.9: an advancement earned (the Conqueror's will of a King: "finding meaning in the world"). */
    public static class AdvancementEarnEvent extends AdvancementEvent {
    }
}
