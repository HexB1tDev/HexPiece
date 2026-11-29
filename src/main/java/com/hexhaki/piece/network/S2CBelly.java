package com.hexhaki.piece.network;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.2.0 (the owner: "the same belly model whenever you get pregnant"): a woman who is carrying, told to whoever sees her (HexGhoul's
 * S2CPregnancy): her UUID (a player's or an NPC's) and the game tick she conceived ({@link #NONE}: she is not carrying any more). Each
 * client draws her belly from it as her time goes on (family/Pregnancy.belly), with nothing more sent.
 */
public record S2CBelly(UUID body, long conceived) {
    public static final long NONE = Long.MIN_VALUE;

    public static void encode(S2CBelly m, FriendlyByteBuf buffer) {
        write(buffer, m.body.getMostSignificantBits());
        write(buffer, m.body.getLeastSignificantBits());
        write(buffer, m.conceived);
    }

    public static S2CBelly decode(FriendlyByteBuf buffer) {
        long most = read(buffer);
        long least = read(buffer);
        return new S2CBelly(new UUID(most, least), read(buffer));
    }

    /** A long as two ints (high, then low). */
    static void write(FriendlyByteBuf buffer, long value) {
        buffer.writeInt((int) (value >>> 32));
        buffer.writeInt((int) value);
    }

    static long read(FriendlyByteBuf buffer) {
        long high = buffer.readInt();
        long low = buffer.readInt() & 0xFFFFFFFFL;
        return high << 32 | low;
    }

    public static void handle(S2CBelly message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.family.FamilyClient.belly(
            message.body(), message.conceived())));
        context.setPacketHandled(true);
    }
}
