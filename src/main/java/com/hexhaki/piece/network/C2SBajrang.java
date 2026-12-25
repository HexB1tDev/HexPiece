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

import com.hexhaki.piece.server.BajrangGun;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * The Bajrang Gun's keys on the user's own screen (client/bajrang/BajrangFx) -> server/BajrangGun.keys: {@code hits} keys hit so far,
 * and whether the run has ended (every key pressed, a wrong one, or one too slow).
 */
public record C2SBajrang(int hits, boolean end) {
    public static void encode(C2SBajrang m, FriendlyByteBuf buffer) {
        buffer.writeByte(m.hits());
        buffer.writeBoolean(m.end());
    }

    public static C2SBajrang decode(FriendlyByteBuf buffer) {
        return new C2SBajrang(buffer.readByte(), buffer.readBoolean());
    }

    public static void handle(C2SBajrang message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer player = context.getSender();
        if (player != null) {
            PieceNetwork.work(context, () -> BajrangGun.keys(player, message.end(), message.hits()));
        }
        context.setPacketHandled(true);
    }
}
