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

import com.hexhaki.piece.server.Realm;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** A player's word over an island's deed (client/island/DeedScreen to server/Realm): their flag raised over the island, or put away. */
public record C2SDeed(int mayor, int op) {
    public static final int RAISE = 0;
    public static final int LEAVE = 1;

    public static void encode(C2SDeed m, FriendlyByteBuf buf) {
        buf.writeInt(m.mayor);
        buf.writeByte(m.op);
    }

    public static C2SDeed decode(FriendlyByteBuf buf) {
        return new C2SDeed(buf.readInt(), buf.readByte());
    }

    public static void handle(C2SDeed message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> Realm.asked(sender, message));
        }
        context.setPacketHandled(true);
    }
}
