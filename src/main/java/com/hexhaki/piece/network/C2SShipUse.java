package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.4.0: a block of a ship used at sea (client/ship/ShipClient -> ship/ShipEdit.use): which (her cell), its face (Direction's 3D
 * index), the point used (in her frame).
 */
public record C2SShipUse(int ship, int cell, int face, float hx, float hy, float hz) {
    public static void encode(C2SShipUse m, FriendlyByteBuf b) {
        b.writeInt(m.ship);
        b.writeInt(m.cell);
        b.writeByte(m.face);
        b.writeFloat(m.hx);
        b.writeFloat(m.hy);
        b.writeFloat(m.hz);
    }

    public static C2SShipUse decode(FriendlyByteBuf b) {
        return new C2SShipUse(b.readInt(), b.readInt(), b.readByte(), b.readFloat(), b.readFloat(), b.readFloat());
    }

    public static void handle(C2SShipUse message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        net.minecraft.server.level.ServerPlayer player = context.getSender();
        if (player != null) {
            context.enqueueWork(() -> com.hexhaki.piece.ship.ShipServer.use(player, message));
        }
        context.setPacketHandled(true);
    }
}
