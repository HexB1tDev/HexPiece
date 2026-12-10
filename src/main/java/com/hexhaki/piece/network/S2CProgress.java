package com.hexhaki.piece.network;

import com.hexhaki.piece.fleet.MiniJson;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.Mine;
import com.hexhaki.piece.progress.ProgressConfig;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * The owner's Progression list, phase 1: a player's level, XP into it and points spent in each attribute (server/ProgressServer.sync),
 * with the server's progression config as its file reads ({@code config}, or "" when it is unchanged: sent as they log in). Kept as
 * progress/Mine and ProgressConfig's current one: plain data, the handler runs on the client's thread.
 */
public record S2CProgress(int level, long xp, int[] spent, String config) {
    /** The longest config sent (characters). */
    static final int MAX_CONFIG = 60_000;

    public static void encode(S2CProgress m, FriendlyByteBuf buf) {
        buf.writeInt(m.level);
        buf.writeInt((int) Math.min(Integer.MAX_VALUE, m.xp >>> 31));
        buf.writeInt((int) (m.xp & 0x7FFFFFFFL));
        int n = Math.min(Attribute.values().length, m.spent.length);
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            buf.writeInt(m.spent[i]);
        }
        String c = m.config == null ? "" : m.config.length() > MAX_CONFIG ? "" : m.config;
        buf.writeInt(c.length());
        for (int i = 0; i < c.length(); i++) {
            buf.writeShort(c.charAt(i));
        }
    }

    public static S2CProgress decode(FriendlyByteBuf buf) {
        int level = buf.readInt();
        long high = buf.readInt() & 0xFFFFFFFFL;
        long low = buf.readInt() & 0x7FFFFFFFL;
        int n = Math.max(0, Math.min(Attribute.values().length, buf.readByte()));
        int[] spent = new int[Attribute.values().length];
        for (int i = 0; i < n; i++) {
            spent[i] = buf.readInt();
        }
        int len = Math.max(0, Math.min(MAX_CONFIG, buf.readInt()));
        StringBuilder c = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            c.append((char) buf.readShort());
        }
        return new S2CProgress(level, high << 31 | low, spent, c.toString());
    }

    public static void handle(S2CProgress m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            if (!m.config().isEmpty()) {
                try {
                    ProgressConfig.use(ProgressConfig.read(MiniJson.parse(m.config())));
                } catch (RuntimeException bad) {
                    ProgressConfig.use(null);
                }
            }
            Mine.set(m.level(), m.xp(), m.spent());
        });
        context.setPacketHandled(true);
    }
}
