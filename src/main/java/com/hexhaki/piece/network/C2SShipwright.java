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
 * 5.1.2: the shipwright's counter's word (client/fleet/CounterScreen -> server/ShipwrightServer): {@code action} (fleet/Shipyard: BUY a
 * starter, the HAMMER, COMMISSION her next hull, REFIT her at the dock; and a refresh, -1) at the counter of shipwright {@code npc};
 * {@code a} the starter's index in the server's own list (BUY) or the ship's id (COMMISSION, REFIT). Nothing here is trusted: no price,
 * no place and no owner; the server finds them all again.
 */
public record C2SShipwright(int npc, int action, int a) {
    public static void encode(C2SShipwright m, FriendlyByteBuf buf) {
        buf.writeInt(m.npc);
        buf.writeByte(m.action);
        buf.writeInt(m.a);
    }

    public static C2SShipwright decode(FriendlyByteBuf buf) {
        return new C2SShipwright(buf.readInt(), buf.readByte(), buf.readInt());
    }

    public static void handle(C2SShipwright message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            context.enqueueWork(() -> com.hexhaki.piece.server.ShipwrightServer.act(sender, message.npc(), message.action(), message.a()));
        }
        context.setPacketHandled(true);
    }
}
