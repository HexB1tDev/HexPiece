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

import com.hexhaki.piece.server.ObservationServer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Visual Haki's key pressed (client/haki/ObservationClient): asked to turn {@code on}, or off (server/ObservationServer.turn). */
public record C2SObservation(boolean on) {
    public static void encode(C2SObservation message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.on);
    }

    public static C2SObservation decode(FriendlyByteBuf buffer) {
        return new C2SObservation(buffer.readBoolean());
    }

    public static void handle(C2SObservation message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> ObservationServer.turn(sender, message.on));
        }
        context.setPacketHandled(true);
    }
}
