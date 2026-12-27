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

import com.hexhaki.piece.Gender;
import com.hexhaki.piece.server.ProfileServer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** The start menu's pick: who the player is (Gender's ordinal). The server checks it is a real choice. */
public record C2SCreate(int gender) {
    public static void encode(C2SCreate message, FriendlyByteBuf buffer) {
        buffer.writeByte(message.gender);
    }

    public static C2SCreate decode(FriendlyByteBuf buffer) {
        return new C2SCreate(buffer.readByte());
    }

    public static void handle(C2SCreate message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> ProfileServer.create(sender, Gender.byOrdinal(message.gender)));
        }
        context.setPacketHandled(true);
    }
}
