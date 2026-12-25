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

import com.hexhaki.piece.island.Chart;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/** The legends' grounds on the map now, all of them (server/BossGroundServer to island/Chart); {@code left}: how long each lasts yet (ticks). */
public record S2CGrounds(List<Mark> marks) {
    public record Mark(boolean dragon, int x, int z, int radius, int left) {
    }

    static final int MOST = 16;

    public static void encode(S2CGrounds m, FriendlyByteBuf buf) {
        int n = Math.min(MOST, m.marks.size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            Mark k = m.marks.get(i);
            buf.writeBoolean(k.dragon());
            buf.writeInt(k.x());
            buf.writeInt(k.z());
            buf.writeInt(k.radius());
            buf.writeInt(k.left());
        }
    }

    public static S2CGrounds decode(FriendlyByteBuf buf) {
        int n = Math.max(0, Math.min(MOST, buf.readByte()));
        List<Mark> marks = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            marks.add(new Mark(buf.readBoolean(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt()));
        }
        return new S2CGrounds(marks);
    }

    public static void handle(S2CGrounds m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> Chart.grounds(m.marks, System.currentTimeMillis()));
        context.setPacketHandled(true);
    }
}
