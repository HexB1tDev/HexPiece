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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * A player with Visual Haki got out of the way (server/ObservationServer, client/haki/DodgeFx): {@code dodge} a haki/Dodge by ordinal. A
 * blow left behind: ({@code x}, {@code z}) how far the body goes in the world, {@code y} how high it rises on the way, {@code turn} how far
 * its view comes round with it (degrees). A shot let by: ({@code x}, {@code y}, {@code z}) where it passes, from the feet, {@code turn} the
 * way it flies (a yaw).
 */
public record S2CDodge(int entity, int dodge, float x, float y, float z, float turn) {
    public static void encode(S2CDodge message, FriendlyByteBuf buffer) {
        buffer.m_130130_(message.entity);
        buffer.writeByte(message.dodge);
        buffer.writeFloat(message.x);
        buffer.writeFloat(message.y);
        buffer.writeFloat(message.z);
        buffer.writeFloat(message.turn);
    }

    public static S2CDodge decode(FriendlyByteBuf buffer) {
        return new S2CDodge(buffer.m_130242_(), buffer.readByte(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
    }

    public static void handle(S2CDodge message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.haki.DodgeFx.accept(message)));
        context.setPacketHandled(true);
    }
}
