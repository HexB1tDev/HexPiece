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

import com.hexhaki.piece.server.CarryServer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** A click with one's partner in the arms (client/cosy/CarryFx to server/CarryServer). */
public record C2SCarry(int what) {
    public static final int DOWN = 0;
    public static final int KISS = 1;

    public static void encode(C2SCarry m, FriendlyByteBuf buf) {
        buf.writeByte(m.what);
    }

    public static C2SCarry decode(FriendlyByteBuf buf) {
        return new C2SCarry(buf.readByte());
    }

    public static void handle(C2SCarry m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                CarryServer.key(player, m.what);
            }
        });
        context.setPacketHandled(true);
    }
}
