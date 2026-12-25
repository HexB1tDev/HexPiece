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

import com.hexhaki.piece.server.NikaJump;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * 3.3.2: the player has just jumped in Gear 5 (client/gear/NikaJumpClient, from the jump itself: the server cannot tell a jump from the
 * original's Gear 5 walking hops) -> server/NikaJump.jumped.
 */
public record C2SNikaJump() {
    public static void encode(C2SNikaJump m, FriendlyByteBuf buffer) {
    }

    public static C2SNikaJump decode(FriendlyByteBuf buffer) {
        return new C2SNikaJump();
    }

    public static void handle(C2SNikaJump message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer player = context.getSender();
        if (player != null) {
            PieceNetwork.work(context, () -> {
                if (!com.hexhaki.piece.server.Powers.off(player)) { // 3.5.9: every power off (R held)
                    NikaJump.jumped(player);
                }
            });
        }
        context.setPacketHandled(true);
    }
}
