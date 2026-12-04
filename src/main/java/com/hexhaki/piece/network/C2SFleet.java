package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.9.5: a player's word to a ship (client/fleet/FleetClient -> fleet/FleetServer.act): {@code action} STATION (take station
 * {@code index}: 0 the helm, then her guns), FIRE (the gun she stands at), ANCHOR (let go or weigh, at the helm).
 */
public record C2SFleet(int action, int ship, int index) {
    public static final int STATION = 0;
    public static final int FIRE = 1;
    public static final int ANCHOR = 2;

    public static void encode(C2SFleet m, FriendlyByteBuf b) {
        b.writeByte(m.action);
        b.writeInt(m.ship);
        b.writeByte(m.index);
    }

    public static C2SFleet decode(FriendlyByteBuf b) {
        return new C2SFleet(b.readByte(), b.readInt(), b.readByte());
    }

    public static void handle(C2SFleet message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            context.enqueueWork(() -> com.hexhaki.piece.fleet.FleetServer.act(sender, message));
        }
        context.setPacketHandled(true);
    }
}
