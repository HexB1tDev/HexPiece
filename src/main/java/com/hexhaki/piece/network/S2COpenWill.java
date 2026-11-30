package com.hexhaki.piece.network;

import com.hexhaki.piece.client.PieceClient;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.4.9: the server asks a player whose Conqueror's Haki has awakened, and who has no will yet, to answer the questions that decide it
 * (server/WillServer, client/WillScreen): {@code seed} draws the sitting's questions (haki/WillQuiz) on both sides.
 */
public record S2COpenWill(int seed) {
    public static void encode(S2COpenWill message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.seed);
    }

    public static S2COpenWill decode(FriendlyByteBuf buffer) {
        return new S2COpenWill(buffer.readInt());
    }

    public static void handle(S2COpenWill message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> PieceClient.openWill(message.seed)));
        context.setPacketHandled(true);
    }
}
