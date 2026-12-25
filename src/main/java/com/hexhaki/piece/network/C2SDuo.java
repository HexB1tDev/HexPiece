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

import com.hexhaki.piece.server.DuoServer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Something for two at a ship's decoration (client/cosy/DuoFx to server/DuoServer): begun at the piece {@code socket} of {@code value}, a ship; a move's key down or up (its ordinal); over. */
public record C2SDuo(int what, int value, String socket) {
    public static final int ASK = 0;
    public static final int PRESS = 1;
    public static final int LET = 2;
    public static final int LEAVE = 3;

    public static void encode(C2SDuo m, FriendlyByteBuf buf) {
        buf.writeByte(m.what);
        buf.writeInt(m.value);
        S2CSeaTalk.text(buf, m.socket);
    }

    public static C2SDuo decode(FriendlyByteBuf buf) {
        return new C2SDuo(buf.readByte(), buf.readInt(), S2CSeaTalk.text(buf));
    }

    public static void handle(C2SDuo m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                DuoServer.hear(player, m.what, m.value, m.socket);
            }
        });
        context.setPacketHandled(true);
    }
}
