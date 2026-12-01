package com.hexhaki.piece.network;

import com.hexhaki.piece.server.ObservationServer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** The owner's Observation rework: J is held (true while it is down, false when it is let go: server/ObservationServer). */
public record C2SObservation(boolean held) {
    public static void encode(C2SObservation message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.held);
    }

    public static C2SObservation decode(FriendlyByteBuf buffer) {
        return new C2SObservation(buffer.readBoolean());
    }

    public static void handle(C2SObservation message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            context.enqueueWork(() -> ObservationServer.hold(sender, message.held));
        }
        context.setPacketHandled(true);
    }
}
