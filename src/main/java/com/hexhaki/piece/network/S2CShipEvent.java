package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.3.9: something that happens to a ship, told to everyone who sees her (ship/ShipServer -> client/ship/ShipClient). DOCKING: she is
 * about to be put back into the world (each client puts back the sea it took out of her hold first: client/ship/ShipHold, so the
 * world's own changes that follow stand). 4.4.0: BREAKING: the cracks of her block being broken.
 */
public record S2CShipEvent(int ship, int kind, int a, int b) {
    public static final int DOCKING = 0;
    /** 4.4.0: her block a being broken, its cracks at stage b (0 to 9; -1: no more). */
    public static final int BREAKING = 1;

    public static void encode(S2CShipEvent m, FriendlyByteBuf b) {
        b.writeInt(m.ship);
        b.writeByte(m.kind);
        b.writeInt(m.a);
        b.writeInt(m.b);
    }

    public static S2CShipEvent decode(FriendlyByteBuf b) {
        return new S2CShipEvent(b.readInt(), b.readByte(), b.readInt(), b.readInt());
    }

    public static void handle(S2CShipEvent message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.ship.ShipClient.event(message)));
        context.setPacketHandled(true);
    }
}
