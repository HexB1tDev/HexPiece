package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** 4.1.9: the player's answer in a talk (npc/SeaTalk.Choice ordinal); the server checks it was one they were offered. */
public record C2SSeaTalk(int npc, int choice) {
    public static void encode(C2SSeaTalk m, FriendlyByteBuf buffer) {
        buffer.writeInt(m.npc);
        buffer.writeByte(m.choice);
    }

    public static C2SSeaTalk decode(FriendlyByteBuf buffer) {
        return new C2SSeaTalk(buffer.readInt(), buffer.readByte());
    }

    public static void handle(C2SSeaTalk message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            context.enqueueWork(() -> com.hexhaki.piece.server.SeaTalkServer.heard(sender, message.npc, message.choice));
        }
        context.setPacketHandled(true);
    }
}
