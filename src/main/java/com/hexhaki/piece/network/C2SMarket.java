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
 * A word at a market (client/market/MarketScreen to server/MarketServer): {@code op} at the tradesperson {@code npc}, for {@code lots} of
 * the good or the fruit {@code id}, seen at {@code price} for all of them. The server finds everything again; {@code price} only keeps a
 * purchase from going through dearer, or a sale cheaper, than the player was shown.
 */
public record C2SMarket(int npc, int op, String id, int lots, int price) {
    public static final int BUY = 0;
    public static final int SELL = 1;
    public static final int LEAVE = 2;

    public static void encode(C2SMarket m, FriendlyByteBuf buf) {
        buf.writeInt(m.npc);
        buf.writeByte(m.op);
        S2CShipwright.str(buf, m.id);
        buf.writeByte(m.lots);
        buf.writeInt(m.price);
    }

    public static C2SMarket decode(FriendlyByteBuf buf) {
        return new C2SMarket(buf.readInt(), buf.readByte(), S2CShipwright.str(buf), buf.readByte(), buf.readInt());
    }

    public static void handle(C2SMarket message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.MarketServer.asked(sender, message));
        }
        context.setPacketHandled(true);
    }
}
