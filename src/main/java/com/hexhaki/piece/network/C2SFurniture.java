package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * 5.1.5: a player's word to a ship's furniture (client/fleet/FurnitureAim -> server/FurnitureServer): {@code action} PLACE (the piece in
 * hand at place {@code socket}), USE (the piece there) or TAKE (the piece there taken up, sneaking with an empty hand). {@code socket}:
 * the place's index in her rooms (fleet/Dockyard.Rooms); indices only, the server reads them against her own data. 5.1.9: UPGRADE (the
 * stores crate there climbed to the next one up).
 */
public record C2SFurniture(int ship, int action, int socket) {
    public static final int PLACE = 0;
    public static final int USE = 1;
    public static final int TAKE = 2;
    /** 5.1.9: the stores crate there climbed to the next one up (sneaking, what it takes in hand), its things kept. */
    public static final int UPGRADE = 3;

    public static void encode(C2SFurniture m, FriendlyByteBuf buf) {
        buf.writeInt(m.ship);
        buf.writeByte(m.action);
        buf.writeShort(m.socket);
    }

    public static C2SFurniture decode(FriendlyByteBuf buf) {
        return new C2SFurniture(buf.readInt(), buf.readByte(), buf.readShort());
    }

    public static void handle(C2SFurniture message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            context.enqueueWork(() -> com.hexhaki.piece.server.FurnitureServer.act(sender, message.ship(), message.action(), message.socket()));
        }
        context.setPacketHandled(true);
    }
}
