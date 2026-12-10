package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * The screen shaken (the owner: "when they roar ... I want like a screen shake and all for that. Like slams also want screen shakes"):
 * {@code strength} degrees at its height (already faded by how far the player stands from it), for {@code ticks} (client/boss/BossFx).
 */
public record S2CBossShake(float strength, int ticks) {
    public static void encode(S2CBossShake m, FriendlyByteBuf buf) {
        buf.writeFloat(m.strength);
        buf.writeShort(Math.max(0, Math.min(Short.MAX_VALUE, m.ticks)));
    }

    public static S2CBossShake decode(FriendlyByteBuf buf) {
        return new S2CBossShake(buf.readFloat(), buf.readShort());
    }

    public static void handle(S2CBossShake m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.boss.BossFx.shake(m)));
        context.setPacketHandled(true);
    }
}
