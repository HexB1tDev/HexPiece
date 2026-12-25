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

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * Sea Living's bookmarks and recently opened pages, sent by the book as it closes (client/cooking/CookbookScreen): the server keeps them
 * with the player (server/SeaBookServer), so they follow the player in this world and come back at the next login. Bounded on the wire
 * and checked again by the server.
 */
public record C2SSeaBook(List<String> marks, List<String> recent, List<String> pin) {
    public static void encode(C2SSeaBook m, FriendlyByteBuf buf) {
        S2CSeaBook.list(buf, m.marks, com.hexhaki.piece.server.SeaBookServer.MOST_MARKS);
        S2CSeaBook.list(buf, m.recent, com.hexhaki.piece.server.SeaBookServer.MOST_RECENT);
        S2CSeaBook.list(buf, m.pin, 1);
    }

    public static C2SSeaBook decode(FriendlyByteBuf buf) {
        List<String> marks = S2CSeaBook.list(buf, com.hexhaki.piece.server.SeaBookServer.MOST_MARKS);
        List<String> recent = S2CSeaBook.list(buf, com.hexhaki.piece.server.SeaBookServer.MOST_RECENT);
        List<String> pin = S2CSeaBook.list(buf, 1);
        return new C2SSeaBook(new ArrayList<>(marks), new ArrayList<>(recent), new ArrayList<>(pin));
    }

    public static void handle(C2SSeaBook message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        net.minecraft.server.level.ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.SeaBookServer.save(sender, message.marks, message.recent,
                message.pin));
        }
        context.setPacketHandled(true);
    }
}
