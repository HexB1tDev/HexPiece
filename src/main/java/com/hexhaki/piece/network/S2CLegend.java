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

import com.hexhaki.piece.legend.Dread;
import com.hexhaki.piece.legend.MyLegend;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * A player's own legend (server/LegendServer to legend/MyLegend): the depth of Dread they chose and the deepest open to them, the great
 * foes they have beaten, once and at each depth, the auras open to them, the ones they bought, and the one they
 * wear; the head effects open to them, and the one they wear.
 */
public record S2CLegend(int depth, int open, int first, int[] beaten, int auras, int bought, String worn, int crests, String head) {
    public static void encode(S2CLegend m, FriendlyByteBuf buf) {
        buf.writeByte(m.depth);
        buf.writeByte(m.open);
        buf.writeInt(m.first);
        for (int i = 0; i < Dread.DEEPEST; i++) {
            buf.writeInt(i < m.beaten.length ? m.beaten[i] : 0);
        }
        buf.writeInt(m.auras);
        buf.writeInt(m.bought);
        S2CSeaTalk.text(buf, m.worn);
        buf.writeInt(m.crests);
        S2CSeaTalk.text(buf, m.head);
    }

    public static S2CLegend decode(FriendlyByteBuf buf) {
        int depth = buf.readByte();
        int open = buf.readByte();
        int first = buf.readInt();
        int[] beaten = new int[Dread.DEEPEST];
        for (int i = 0; i < beaten.length; i++) {
            beaten[i] = buf.readInt();
        }
        return new S2CLegend(depth, open, first, beaten, buf.readInt(), buf.readInt(), S2CSeaTalk.text(buf), buf.readInt(), S2CSeaTalk.text(buf));
    }

    public static void handle(S2CLegend m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> MyLegend.set(m.depth, m.open, m.first, m.beaten, m.auras, m.bought, m.worn, m.crests, m.head));
        context.setPacketHandled(true);
    }
}
