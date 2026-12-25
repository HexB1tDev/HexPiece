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

import com.hexhaki.piece.server.StareServer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * What the player did in the last few ticks of a staring contest (client/cosy/StareFx to server/StareServer), a tick each: how far their
 * look was off the partner's eyes (tenths of a degree), and the ability key pressed in it (-1: none).
 */
public record C2SStare(byte[] off, byte[] key) {
    /** The most ticks in one of these. */
    public static final int MOST = 16;

    public static void encode(C2SStare m, FriendlyByteBuf buf) {
        buf.writeByte(m.off.length);
        for (int i = 0; i < m.off.length; i++) {
            buf.writeByte(m.off[i]);
            buf.writeByte(m.key[i]);
        }
    }

    public static C2SStare decode(FriendlyByteBuf buf) {
        int n = Math.max(0, Math.min(MOST, buf.readByte()));
        byte[] off = new byte[n];
        byte[] key = new byte[n];
        for (int i = 0; i < n; i++) {
            off[i] = buf.readByte();
            key[i] = buf.readByte();
        }
        return new C2SStare(off, key);
    }

    public static void handle(C2SStare m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                StareServer.played(player, m.off, m.key);
            }
        });
        context.setPacketHandled(true);
    }
}
