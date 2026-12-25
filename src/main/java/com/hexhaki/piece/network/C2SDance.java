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

import com.hexhaki.piece.server.DanceServer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** A key of a dance (client/cosy/DanceFx to server/DanceServer): the move pressed (an ordinal), and when, in ticks of the song as the player heard it. */
public record C2SDance(int what, int value, float at) {
    public static final int PRESS = 0;
    public static final int LET = 1;
    public static final int WHISPER = 2;
    public static final int STOP = 3;

    public static void encode(C2SDance m, FriendlyByteBuf buf) {
        buf.writeByte(m.what);
        buf.writeByte(m.value);
        buf.writeFloat(m.at);
    }

    public static C2SDance decode(FriendlyByteBuf buf) {
        return new C2SDance(buf.readByte(), buf.readByte(), buf.readFloat());
    }

    public static void handle(C2SDance m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                DanceServer.key(player, m.what, m.value, m.at);
            }
        });
        context.setPacketHandled(true);
    }
}
