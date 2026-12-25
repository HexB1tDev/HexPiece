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

/**
 * The log's Bank page to the server: up to {@code amount} Hexes from the purse into the bank ({@link #DEPOSIT}), back again
 * ({@link #WITHDRAW}), or out of the purse onto the ground for someone else ({@link #HAND}). The server moves only what is there.
 */
public record C2SHexes(int op, long amount) {
    public static final int DEPOSIT = 0;
    public static final int WITHDRAW = 1;
    public static final int HAND = 2;

    public static void encode(C2SHexes m, FriendlyByteBuf buf) {
        buf.writeByte(m.op);
        S2CHexes.number(buf, m.amount);
    }

    public static C2SHexes decode(FriendlyByteBuf buf) {
        return new C2SHexes(buf.readByte(), S2CHexes.number(buf));
    }

    public static void handle(C2SHexes m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.HexServer.asked(sender, m.op(), m.amount()));
        }
        context.setPacketHandled(true);
    }
}
