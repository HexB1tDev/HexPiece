package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.2.9 (the owner: "a wanted system like in GTA with like the stars"): the player's own wanted level for its HUD (client/WantedHud):
 * {@code stars} where they are (0 to 5), and away from where they are wanted, that island's stars ({@code away}) and how far they have
 * cooled ({@code cooled}, percent: at 100 they are gone).
 */
public record S2CWanted(int stars, int away, int cooled) {
    public static void encode(S2CWanted message, FriendlyByteBuf buffer) {
        buffer.writeByte(message.stars);
        buffer.writeByte(message.away);
        buffer.writeByte(message.cooled);
    }

    public static S2CWanted decode(FriendlyByteBuf buffer) {
        return new S2CWanted(buffer.readByte(), buffer.readByte(), buffer.readByte());
    }

    public static void handle(S2CWanted message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.WantedHud.accept(message)));
        context.setPacketHandled(true);
    }
}
