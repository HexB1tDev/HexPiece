// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.client.event;

/** 7.0.5: a line about to be put in the chat. */
public class ClientChatReceivedEvent extends net.minecraftforge.eventbus.api.Event {
    public net.minecraft.network.chat.Component getMessage() { throw new UnsupportedOperationException(); }
    public void setMessage(net.minecraft.network.chat.Component message) { throw new UnsupportedOperationException(); }

    /** The game's own lines (joins, deaths, advancements, commands). */
    public static class System extends ClientChatReceivedEvent {
        public boolean isOverlay() { throw new UnsupportedOperationException(); }
    }
}
