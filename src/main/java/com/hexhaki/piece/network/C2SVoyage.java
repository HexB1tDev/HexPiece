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

import com.hexhaki.piece.server.Voyage;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** The helmsman's course: to an island of theirs (client/island/HelmScreen to server/Voyage). */
public record C2SVoyage(long island) {
    public static void encode(C2SVoyage m, FriendlyByteBuf buf) {
        S2CHexes.number(buf, m.island);
    }

    public static C2SVoyage decode(FriendlyByteBuf buf) {
        return new C2SVoyage(S2CHexes.number(buf));
    }

    public static void handle(C2SVoyage message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> Voyage.asked(sender, message.island()));
        }
        context.setPacketHandled(true);
    }
}
