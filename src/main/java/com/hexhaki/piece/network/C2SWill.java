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

import com.hexhaki.piece.haki.WillQuiz;
import com.hexhaki.piece.server.WillServer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.4.9: the answers to the Conqueror's will's questions: the sitting's seed and, for each of its {@link WillQuiz#ASKED} questions, the
 * place of the answer card clicked (0 to 2). The server checks the seed is the one it gave and works the will out itself
 * (server/WillServer.answered).
 */
public record C2SWill(int seed, int[] shown) {
    public static void encode(C2SWill message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.seed);
        for (int k = 0; k < WillQuiz.ASKED; k++) {
            buffer.writeByte(k < message.shown.length ? message.shown[k] : -1);
        }
    }

    public static C2SWill decode(FriendlyByteBuf buffer) {
        int seed = buffer.readInt();
        int[] shown = new int[WillQuiz.ASKED];
        for (int k = 0; k < shown.length; k++) {
            shown[k] = buffer.readByte();
        }
        return new C2SWill(seed, shown);
    }

    public static void handle(C2SWill message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> WillServer.answered(sender, message.seed, message.shown));
        }
        context.setPacketHandled(true);
    }
}
