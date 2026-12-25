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

import com.hexhaki.piece.client.PieceClient;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * The server asks a player who has not set sail yet to open the start menu (4.4.8: no more opening the Ryou colour's page alone: the
 * page is gone).
 */
public record S2COpenCreation(boolean again) {
    public static void encode(S2COpenCreation message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.again);
    }

    public static S2COpenCreation decode(FriendlyByteBuf buffer) {
        return new S2COpenCreation(buffer.readBoolean());
    }

    public static void handle(S2COpenCreation message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> PieceClient.openCreation(message.again)));
        context.setPacketHandled(true);
    }
}
