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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * Sea Living's bookmarks and recently opened pages as the server keeps them for one player (server/SeaBookServer), sent at login: the book
 * opens with them (client/cooking/CookbookScreen.accept).
 */
public record S2CSeaBook(List<String> marks, List<String> recent, List<String> pin) {
    public static void encode(S2CSeaBook m, FriendlyByteBuf buf) {
        list(buf, m.marks, com.hexhaki.piece.server.SeaBookServer.MOST_MARKS);
        list(buf, m.recent, com.hexhaki.piece.server.SeaBookServer.MOST_RECENT);
        list(buf, m.pin, 1);
    }

    public static S2CSeaBook decode(FriendlyByteBuf buf) {
        List<String> marks = list(buf, com.hexhaki.piece.server.SeaBookServer.MOST_MARKS);
        List<String> recent = list(buf, com.hexhaki.piece.server.SeaBookServer.MOST_RECENT);
        return new S2CSeaBook(marks, recent, list(buf, 1));
    }

    /** At most {@code most} strings, each bounded (S2CShipwright's). */
    static void list(FriendlyByteBuf buf, List<String> values, int most) {
        int n = Math.min(most, values.size());
        buf.writeShort(n);
        for (int i = 0; i < n; i++) {
            S2CShipwright.str(buf, values.get(i));
        }
    }

    static List<String> list(FriendlyByteBuf buf, int most) {
        int n = Math.max(0, Math.min(most, buf.readShort()));
        List<String> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            out.add(S2CShipwright.str(buf));
        }
        return out;
    }

    public static void handle(S2CSeaBook message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.cooking.CookbookScreen.accept(message.marks, message.recent, message.pin)));
        context.setPacketHandled(true);
    }
}
