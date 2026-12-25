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
 * 5.0.4: the shipwright's hammer's word (client/fleet/ShipyardScreen -> server/ShipyardServer): {@code action} (fleet/Shipwright: INSTALL,
 * REMOVE, RIG, UPGRADE, OPTION) on ship {@code ship}; {@code a} the slot's index in her outfit slots (INSTALL, REMOVE), her rig's (RIG) or
 * her fitting slot's (OPTION); {@code b} the choice's index within that fitting slot (-1: its standard). Indices only: the server reads
 * them against her own data, nothing named by the client is trusted.
 */
public record C2SShipyard(int ship, int action, int a, int b) {
    public static void encode(C2SShipyard m, FriendlyByteBuf buf) {
        buf.writeInt(m.ship);
        buf.writeByte(m.action);
        buf.writeShort(m.a);
        buf.writeShort(m.b);
    }

    public static C2SShipyard decode(FriendlyByteBuf buf) {
        return new C2SShipyard(buf.readInt(), buf.readByte(), buf.readShort(), buf.readShort());
    }

    public static void handle(C2SShipyard message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.ShipyardServer.act(sender, message.ship(), message.action(), message.a(),
                message.b()));
        }
        context.setPacketHandled(true);
    }
}
