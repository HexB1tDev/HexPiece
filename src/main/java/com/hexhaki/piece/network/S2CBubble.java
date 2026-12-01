package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.7.2 (the owner: "the speech bubbles showing up for everyone, like when they say something"): an NPC says {@code text} out loud, a
 * speech bubble over its head for {@code ticks} for everyone near (client/npc/Bubbles; server/Bubbles sends it).
 */
public record S2CBubble(int entity, String text, int ticks) {
    public static void encode(S2CBubble message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.entity);
        S2CSeaTalk.text(buffer, message.text);
        buffer.writeShort(Math.min(Short.MAX_VALUE, Math.max(0, message.ticks)));
    }

    public static S2CBubble decode(FriendlyByteBuf buffer) {
        return new S2CBubble(buffer.readInt(), S2CSeaTalk.text(buffer), buffer.readShort());
    }

    public static void handle(S2CBubble message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.npc.Bubbles.accept(message)));
        context.setPacketHandled(true);
    }
}
