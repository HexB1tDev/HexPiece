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

import com.hexhaki.piece.island.Marks;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** A press on the chart: a mark made, changed or rubbed out, or something to be led to (island/Marks: ADD to FOLLOW, whose target is the name). */
public record C2SMark(int op, Marks.Mark mark) {
    public static void encode(C2SMark m, FriendlyByteBuf buf) {
        buf.writeByte(m.op);
        S2CMarks.write(buf, m.mark);
    }

    public static C2SMark decode(FriendlyByteBuf buf) {
        return new C2SMark(buf.readByte(), S2CMarks.read(buf));
    }

    public static void handle(C2SMark message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.MarkServer.act(sender, message.op(), message.mark()));
        }
        context.setPacketHandled(true);
    }
}
