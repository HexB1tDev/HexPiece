// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.client.event;

/** The movement part of the field of view, after the game has worked it out (the view calmed: client/ViewCalm). */
public class ComputeFovModifierEvent extends net.minecraftforge.eventbus.api.Event {
    public net.minecraft.world.entity.player.Player getPlayer() { throw new UnsupportedOperationException(); }
    public float getNewFovModifier() { throw new UnsupportedOperationException(); }
    public void setNewFovModifier(float newFovModifier) { throw new UnsupportedOperationException(); }
}
