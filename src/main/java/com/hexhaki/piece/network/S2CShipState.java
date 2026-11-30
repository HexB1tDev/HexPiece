package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.3.8: a ship's state, every tick, to everyone who sees it (ship/ShipServer): where it is, how it lies, how it moves, who is at the
 * helm and how she is set, and where everyone aboard stands on it (its own frame).
 */
public record S2CShipState(int id, double x, double y, double z, float yaw, float pitch, float roll, float vx, float vy, float vz,
                           float yawRate, int pilot, float throttle, boolean anchored, int[] riders, float[] places, float wind, float windStrength, float sail) {
    public static void encode(S2CShipState m, FriendlyByteBuf b) {
        b.writeInt(m.id);
        b.writeDouble(m.x);
        b.writeDouble(m.y);
        b.writeDouble(m.z);
        b.writeFloat(m.yaw);
        b.writeFloat(m.pitch);
        b.writeFloat(m.roll);
        b.writeFloat(m.vx);
        b.writeFloat(m.vy);
        b.writeFloat(m.vz);
        b.writeFloat(m.yawRate);
        b.writeInt(m.pilot);
        b.writeFloat(m.throttle);
        b.writeFloat(m.wind);
        b.writeFloat(m.windStrength);
        b.writeFloat(m.sail);
        b.writeBoolean(m.anchored);
        b.writeShort(m.riders.length);
        for (int i = 0; i < m.riders.length; i++) {
            b.writeInt(m.riders[i]);
            b.writeFloat(m.places[i * 3]);
            b.writeFloat(m.places[i * 3 + 1]);
            b.writeFloat(m.places[i * 3 + 2]);
        }
    }

    public static S2CShipState decode(FriendlyByteBuf b) {
        int id = b.readInt();
        double x = b.readDouble();
        double y = b.readDouble();
        double z = b.readDouble();
        float yaw = b.readFloat();
        float pitch = b.readFloat();
        float roll = b.readFloat();
        float vx = b.readFloat();
        float vy = b.readFloat();
        float vz = b.readFloat();
        float yawRate = b.readFloat();
        int pilot = b.readInt();
        float throttle = b.readFloat();
        float wind = b.readFloat();
        float windStrength = b.readFloat();
        float sail = b.readFloat();
        boolean anchored = b.readBoolean();
        int n = Math.min(256, b.readShort());
        int[] riders = new int[n];
        float[] places = new float[n * 3];
        for (int i = 0; i < n; i++) {
            riders[i] = b.readInt();
            places[i * 3] = b.readFloat();
            places[i * 3 + 1] = b.readFloat();
            places[i * 3 + 2] = b.readFloat();
        }
        return new S2CShipState(id, x, y, z, yaw, pitch, roll, vx, vy, vz, yawRate, pilot, throttle, anchored, riders, places, wind,
            windStrength, sail);
    }

    public static void handle(S2CShipState message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.ship.ShipClient.state(message)));
        context.setPacketHandled(true);
    }
}
