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
import com.hexhaki.piece.island.Marks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/** The player's own marks on their chart, all of them, and what they are led to (server/MarkServer to island/Chart). */
public record S2CMarks(List<Marks.Mark> marks, String follow) {
    public static void encode(S2CMarks m, FriendlyByteBuf buf) {
        int n = Math.min(Marks.MOST, m.marks.size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            write(buf, m.marks.get(i));
        }
        S2CShipwright.str(buf, m.follow);
    }

    public static S2CMarks decode(FriendlyByteBuf buf) {
        int n = Math.max(0, Math.min(Marks.MOST, buf.readByte()));
        List<Marks.Mark> marks = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            marks.add(read(buf));
        }
        return new S2CMarks(marks, S2CShipwright.str(buf));
    }

    static void write(FriendlyByteBuf buf, Marks.Mark m) {
        buf.writeInt(m.id());
        buf.writeInt(m.x());
        buf.writeInt(m.z());
        buf.writeByte(m.sign());
        S2CShipwright.str(buf, m.name());
    }

    static Marks.Mark read(FriendlyByteBuf buf) {
        return new Marks.Mark(buf.readInt(), buf.readInt(), buf.readInt(), buf.readByte(), S2CShipwright.str(buf));
    }

    public static void handle(S2CMarks m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> Chart.marks(m.marks, Marks.target(m.follow) ? m.follow : ""));
        context.setPacketHandled(true);
    }
}
