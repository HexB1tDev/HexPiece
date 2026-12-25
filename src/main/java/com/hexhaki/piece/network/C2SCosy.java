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

import com.hexhaki.piece.server.CosyServer;
import com.hexhaki.piece.server.RomanceActs;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** A key of the scene in bed (client/cosy/CosyFx to server/CosyServer): {@code value} is what it holds, lies as or says (an ordinal). */
public record C2SCosy(int what, int value) {
    public static final int HOLD = 0;
    public static final int LET = 1;
    public static final int LIE = 2;
    public static final int SAY = 3;
    public static final int UP = 4;
    /** Hand in hand with the partner (client/npc/KissFx to server/RomanceActs): which of npc/Kiss is next, or -1 to let go. */
    public static final int NEAR = 5;

    public static void encode(C2SCosy m, FriendlyByteBuf buf) {
        buf.writeByte(m.what);
        buf.writeByte(m.value);
    }

    public static C2SCosy decode(FriendlyByteBuf buf) {
        return new C2SCosy(buf.readByte(), buf.readByte());
    }

    public static void handle(C2SCosy m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> {
            ServerPlayer player = context.getSender();
            if (player != null && m.what == NEAR) {
                RomanceActs.key(player, m.value);
            } else if (player != null) {
                CosyServer.key(player, m.what, m.value);
            }
        });
        context.setPacketHandled(true);
    }
}
