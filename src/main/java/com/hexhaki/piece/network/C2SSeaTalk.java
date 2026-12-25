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

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** 4.1.9: the player's answer in a talk (npc/SeaTalk.Choice ordinal); the server checks it was one they were offered. */
public record C2SSeaTalk(int npc, int choice) {
    public static void encode(C2SSeaTalk m, FriendlyByteBuf buffer) {
        buffer.writeInt(m.npc);
        buffer.writeByte(m.choice);
    }

    public static C2SSeaTalk decode(FriendlyByteBuf buffer) {
        return new C2SSeaTalk(buffer.readInt(), buffer.readByte());
    }

    public static void handle(C2SSeaTalk message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.SeaTalkServer.heard(sender, message.npc, message.choice));
        }
        context.setPacketHandled(true);
    }
}
