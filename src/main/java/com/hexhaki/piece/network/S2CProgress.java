/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.network;

import com.hexhaki.piece.fleet.MiniJson;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.Mine;
import com.hexhaki.piece.progress.ProgressConfig;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * A player's level, XP into it and points spent in each attribute (server/ProgressServer.sync), with the server's progression config as
 * its file reads ({@code config}, or "" when it is unchanged: sent as they log in), the fruit they have ({@code fruit}, its key) and the
 * moves of it they bought ({@code moves}, progress/FruitShop.write). Kept as progress/Mine and ProgressConfig's current one: plain data,
 * the handler runs on the client's thread.
 */
public record S2CProgress(int level, long xp, int[] spent, int focus, String config, String fruit, String moves) {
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
        buf.writeByte(m.focus);
        text(buf, m.config);
        text(buf, m.fruit);
        text(buf, m.moves);
    }

    private static void text(FriendlyByteBuf buf, String text) {
        String c = text == null || text.length() > MAX_CONFIG ? "" : text;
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
        return new S2CProgress(level, high << 31 | low, spent, buf.readByte(), text(buf), text(buf), text(buf));
    }

    private static String text(FriendlyByteBuf buf) {
        int len = Math.max(0, Math.min(MAX_CONFIG, buf.readInt()));
        StringBuilder c = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            c.append((char) buf.readShort());
        }
        return c.toString();
    }

    public static void handle(S2CProgress m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> {
            if (!m.config().isEmpty()) {
                try {
                    ProgressConfig.use(ProgressConfig.read(MiniJson.parse(m.config())));
                } catch (RuntimeException bad) {
                    com.hexhaki.piece.Guard.failed(bad, "S2CProgress.handle");
                    ProgressConfig.use(null);
                }
            }
            Mine.fruit = m.fruit();
            Mine.moves = com.hexhaki.piece.progress.FruitShop.read(m.moves());
            Mine.set(m.level(), m.xp(), m.spent());
            Mine.focus = m.focus();
            Mine.logins += m.config().isEmpty() ? 0 : 1;
        });
        context.setPacketHandled(true);
    }
}
