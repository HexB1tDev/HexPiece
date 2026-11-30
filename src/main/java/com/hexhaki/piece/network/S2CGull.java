package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.5.2: a seagull brings {@code entity} (a pirate player) their new wanted poster: every client that sees them flies it over them
 * from {@code seed} (wanted/GullFlight, client/WantedGull); the server drops the poster when it passes over (server/BountyPosters).
 */
public record S2CGull(int entity, int seed) {
    public static void encode(S2CGull message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.entity);
        buffer.writeInt(message.seed);
    }

    public static S2CGull decode(FriendlyByteBuf buffer) {
        return new S2CGull(buffer.readInt(), buffer.readInt());
    }

    public static void handle(S2CGull message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.WantedGull.accept(message.entity, message.seed)));
        context.setPacketHandled(true);
    }
}
