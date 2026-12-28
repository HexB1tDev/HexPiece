// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.server.level;

public class ServerPlayer extends net.minecraft.world.entity.player.Player {
    /** canHarmPlayer (2.2.0) */ public boolean m_7099_(net.minecraft.world.entity.player.Player other) { throw new UnsupportedOperationException(); }
    /** connection */ public net.minecraft.server.network.ServerGamePacketListenerImpl f_8906_;
    /** latency: the measured round trip in milliseconds (6.2.6, the Battle of Wills' timing) */ public int f_8943_;
    /** getAdvancements */ public net.minecraft.server.PlayerAdvancements m_8960_() { throw new UnsupportedOperationException(); }
    /** serverLevel */ public ServerLevel m_284548_() { throw new UnsupportedOperationException(); }
    /** teleportTo(level, x, y, z, yaw, pitch) (2.7.8) */ public void m_8999_(ServerLevel level, double x, double y, double z, float yaw, float pitch) { throw new UnsupportedOperationException(); }
    /** setRespawnPosition */ public void m_9158_(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> level, net.minecraft.core.BlockPos pos, float angle, boolean forced, boolean tell) { throw new UnsupportedOperationException(); }
    /** getRespawnPosition */ public net.minecraft.core.BlockPos m_8961_() { throw new UnsupportedOperationException(); }
    /** getRespawnDimension (1.3.7: the way home) */ public net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> m_8963_() { throw new UnsupportedOperationException(); }
}
