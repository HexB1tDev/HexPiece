// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.server.players;

public abstract class PlayerList {
    /** remove (a player logged out) */ public void m_11286_(net.minecraft.server.level.ServerPlayer player) { throw new UnsupportedOperationException(); }
    /** getPlayers (5.5.5: the players a crew may invite) */ public java.util.List<net.minecraft.server.level.ServerPlayer> m_11314_() { throw new UnsupportedOperationException(); }
    /** getPlayer(uuid) */ public net.minecraft.server.level.ServerPlayer m_11259_(java.util.UUID id) { throw new UnsupportedOperationException(); }
    /** broadcastSystemMessage(message, overlay) (1.3.2) */ public void m_240416_(net.minecraft.network.chat.Component message, boolean overlay) { throw new UnsupportedOperationException(); }
}
