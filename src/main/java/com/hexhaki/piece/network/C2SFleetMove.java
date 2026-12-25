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
 * 4.9.5: where a player stands on a ship, in the ship's own frame, sent by her client every tick she is aboard, just before Minecraft's
 * own move of hers (client/fleet/FleetClient; {@code ship} -1 once she is off). The server takes her move from it in its own frame of
 * that ship (mixin/ServerPacketMixin), so her deck under her is the same on both sides however far behind the client plays the ship.
 */
public record C2SFleetMove(int ship, double x, double y, double z, float yaw) {
    public static void encode(C2SFleetMove m, FriendlyByteBuf b) {
        b.writeInt(m.ship);
        b.writeDouble(m.x);
        b.writeDouble(m.y);
        b.writeDouble(m.z);
        b.writeFloat(m.yaw);
    }

    public static C2SFleetMove decode(FriendlyByteBuf b) {
        return new C2SFleetMove(b.readInt(), b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat());
    }

    public static void handle(C2SFleetMove message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.fleet.FleetServer.said(sender, message));
        }
        context.setPacketHandled(true);
    }
}
