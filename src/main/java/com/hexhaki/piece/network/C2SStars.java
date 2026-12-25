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

import com.hexhaki.piece.server.StarServer;
import com.hexhaki.piece.stars.OwnStars;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * The player's hand in the sky (client/cosy/StarFx to server/StarServer): the star {@code value} joined, a figure of their own drawn
 * ({@code path}), a wish made on the falling star {@code value}, another figure asked for, a look at the partner instead.
 */
public record C2SStars(int what, int value, byte[] path) {
    public static final int TRACE = 0;
    public static final int DRAWN = 1;
    public static final int WISH = 2;
    public static final int ANOTHER = 3;
    public static final int LOOK = 4;

    public C2SStars(int what, int value) {
        this(what, value, new byte[0]);
    }

    public static void encode(C2SStars m, FriendlyByteBuf buf) {
        buf.writeByte(m.what);
        buf.writeInt(m.value);
        buf.writeByte(m.path.length);
        for (byte star : m.path) {
            buf.writeByte(star);
        }
    }

    public static C2SStars decode(FriendlyByteBuf buf) {
        int what = buf.readByte();
        int value = buf.readInt();
        byte[] path = new byte[Math.max(0, Math.min(OwnStars.MOST, buf.readByte()))];
        for (int i = 0; i < path.length; i++) {
            path[i] = buf.readByte();
        }
        return new C2SStars(what, value, path);
    }

    public static void handle(C2SStars m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                StarServer.key(player, m.what, m.value, m.path);
            }
        });
        context.setPacketHandled(true);
    }
}
