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

import com.hexhaki.piece.server.ConquerorClash;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * 3.8.2: M1 pressed in a Conqueror's Haki clash (client/haki/ConquerorClashFx -> server/ConquerorClash.tap). 6.2.6: a press of the Battle
 * of Wills, numbered ({@code seq}, rising) so a packet seen twice is rejected; no timing or grade of the client's is ever sent or read.
 */
public record C2SConquerorTap(int seq) {
    public static void encode(C2SConquerorTap m, FriendlyByteBuf buffer) {
        buffer.writeInt(m.seq);
    }

    public static C2SConquerorTap decode(FriendlyByteBuf buffer) {
        return new C2SConquerorTap(buffer.readInt());
    }

    public static void handle(C2SConquerorTap message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer player = context.getSender();
        if (player != null) {
            PieceNetwork.work(context, () -> ConquerorClash.tap(player, message.seq()));
        }
        context.setPacketHandled(true);
    }
}
