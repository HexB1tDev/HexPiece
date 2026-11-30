package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.3.8: what a player does with a ship (client/ship/ShipClient -> ship/ShipServer): where it stands on it now (MOVE: its ship-local
 * x, y, z and heading), getting aboard (BOARD: where on the deck), taking the helm (HELM) and leaving it (LEAVE), setting her sails and
 * rudder at the helm (CONTROL: a = throttle -1 to 1, b = rudder -1 to 1, c = 1 anchored), docking her (DOCK).
 */
public record C2SShip(int kind, int ship, float a, float b, float c, float d) {
    public static final int MOVE = 0;
    public static final int BOARD = 1;
    public static final int HELM = 2;
    public static final int LEAVE = 3;
    public static final int CONTROL = 4;
    public static final int DOCK = 5;
    /** 4.4.0: breaking her block a = its cell: begun, done, left off. */
    public static final int START_BREAK = 6;
    public static final int BREAK = 7;
    public static final int ABORT = 8;
    /** 4.4.4: off her (Shift held): over her side where one stands. */
    public static final int GET_OFF = 9;
    /** 4.6.1: off her where one is, flying (one who may fly took off from her deck). */
    public static final int FLY = 10;

    public static void encode(C2SShip m, FriendlyByteBuf b) {
        b.writeByte(m.kind);
        b.writeInt(m.ship);
        b.writeFloat(m.a);
        b.writeFloat(m.b);
        b.writeFloat(m.c);
        b.writeFloat(m.d);
    }

    public static C2SShip decode(FriendlyByteBuf b) {
        return new C2SShip(b.readByte(), b.readInt(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat());
    }

    public static void handle(C2SShip message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        net.minecraft.server.level.ServerPlayer player = context.getSender();
        if (player != null) {
            context.enqueueWork(() -> com.hexhaki.piece.ship.ShipServer.handle(player, message));
        }
        context.setPacketHandled(true);
    }
}
