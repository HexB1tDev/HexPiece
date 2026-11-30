// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.network.protocol.game;

public class ClientboundAddEntityPacket implements net.minecraft.network.protocol.Packet<ClientGamePacketListener> {
    /** 4.3.8: the ship's spawn (Entity.getAddEntityPacket is abstract in 1.20.1) */
    public ClientboundAddEntityPacket(net.minecraft.world.entity.Entity entity) {
    }
}
