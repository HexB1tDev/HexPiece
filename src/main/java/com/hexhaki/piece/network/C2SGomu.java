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

import com.hexhaki.piece.server.GomuMoves;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * A key of the Nika fruit's (client/gear/NikaKeys) -> server/GomuMoves.key: {@code move} one of gomu/GomuClock's (Jet Pistol, Rocket,
 * Gatling, Swing: the base form's) or GomuMoves' Gear 5 ones (Dawn Whip, the Bajrang Gun), pressed or let go; the Swing's press carries
 * the grip its own client found (x, y, z), which the server checks.
 */
public record C2SGomu(int move, boolean down, double x, double y, double z) {
    public C2SGomu(int move, boolean down) {
        this(move, down, 0.0, 0.0, 0.0);
    }

    public static void encode(C2SGomu m, FriendlyByteBuf buffer) {
        buffer.writeByte(m.move());
        buffer.writeBoolean(m.down());
        buffer.writeDouble(m.x());
        buffer.writeDouble(m.y());
        buffer.writeDouble(m.z());
    }

    public static C2SGomu decode(FriendlyByteBuf buffer) {
        return new C2SGomu(buffer.readByte(), buffer.readBoolean(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }

    public static void handle(C2SGomu message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer player = context.getSender();
        if (player != null) {
            PieceNetwork.work(context, () -> GomuMoves.key(player, message.move(), message.down(), message.x(), message.y(), message.z()));
        }
        context.setPacketHandled(true);
    }
}
