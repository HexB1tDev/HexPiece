package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.5.0: the player who let out the Conqueror's release is held still for {@code ticks} (the owner: "dont let the player be able to
 * move while doing this move"): their client takes no walking, jumping or sneaking for that long (client/haki/ReleaseHold), the
 * server keeps them on their spot (server/ConquerorRelease.held).
 */
public record S2CHold(int ticks) {
    public static void encode(S2CHold message, FriendlyByteBuf buffer) {
        buffer.writeShort(message.ticks);
    }

    public static S2CHold decode(FriendlyByteBuf buffer) {
        return new S2CHold(buffer.readShort());
    }

    public static void handle(S2CHold message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.haki.ReleaseHold.hold(message.ticks)));
        context.setPacketHandled(true);
    }
}
