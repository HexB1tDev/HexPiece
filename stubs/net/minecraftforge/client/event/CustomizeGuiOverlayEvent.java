// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.client.event;

/** 5.1.0: the game's own HUD parts as Forge lets them be adjusted; here only each boss bar drawn (the ship's hull strip goes under them). */
public abstract class CustomizeGuiOverlayEvent extends net.minecraftforge.eventbus.api.Event {
    public com.mojang.blaze3d.platform.Window getWindow() { throw new UnsupportedOperationException(); }
    /** Where the chat's lines are drawn (posted by ForgeGui.renderChat). */
    public static class Chat extends CustomizeGuiOverlayEvent {
        public int getPosY() { throw new UnsupportedOperationException(); }
        public void setPosY(int posY) { throw new UnsupportedOperationException(); }
    }
    public static class BossEventProgress extends CustomizeGuiOverlayEvent {
        public int getY() { throw new UnsupportedOperationException(); }
        public int getIncrement() { throw new UnsupportedOperationException(); }
    }
}
