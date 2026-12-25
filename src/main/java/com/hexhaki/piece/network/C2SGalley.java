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
 * 5.4.7: a word at a cook's menu (client/cooking/GalleyScreen -> server/GalleyServer): {@code action} (cooking/Galley: BUY, LEAVE; -1 a
 * refresh) at the menu of cook {@code npc}; {@code index} the dish's place on the server's own menu for the day, {@code times} how many
 * of its lots. Nothing here is trusted: no price, no dish and no day; the server finds them all again.
 */
public record C2SGalley(int npc, int action, int index, int times) {
    public static void encode(C2SGalley m, FriendlyByteBuf buf) {
        buf.writeInt(m.npc);
        buf.writeByte(m.action);
        buf.writeByte(m.index);
        buf.writeByte(m.times);
    }

    public static C2SGalley decode(FriendlyByteBuf buf) {
        return new C2SGalley(buf.readInt(), buf.readByte(), buf.readByte(), buf.readByte());
    }

    public static void handle(C2SGalley message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.GalleyServer.act(sender, message.npc(), message.action(), message.index(),
                message.times()));
        }
        context.setPacketHandled(true);
    }
}
