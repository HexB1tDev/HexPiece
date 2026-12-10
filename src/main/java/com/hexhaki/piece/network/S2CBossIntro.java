package com.hexhaki.piece.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * A legendary boss's introduction (the owner: "black bars, one at the top of the screen, one at the bottom, like a movie ... the yellow
 * legendary text ... and then at the bottom Kraken"): to everyone near it as it appears (server/BossServer.intro); the client plays the
 * letterbox and turns the view toward it (client/boss/BossFx). {@code entity} the boss's id, {@code name} and {@code title} its words,
 * {@code ticks} how long.
 */
public record S2CBossIntro(int entity, String name, String title, int ticks) {
    public static void encode(S2CBossIntro m, FriendlyByteBuf buf) {
        buf.writeInt(m.entity);
        S2CSeaTalk.text(buf, m.name);
        S2CSeaTalk.text(buf, m.title);
        buf.writeShort(Math.max(0, Math.min(Short.MAX_VALUE, m.ticks)));
    }

    public static S2CBossIntro decode(FriendlyByteBuf buf) {
        return new S2CBossIntro(buf.readInt(), S2CSeaTalk.text(buf), S2CSeaTalk.text(buf), buf.readShort());
    }

    public static void handle(S2CBossIntro m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.boss.BossFx.intro(m)));
        context.setPacketHandled(true);
    }
}
