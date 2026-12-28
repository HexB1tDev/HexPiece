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

/**
 * The warlords' strongholds on the map (server/WarlordServer to island/Chart): who holds each ({@code who}: npc/WarlordRules.Who's place),
 * where it lies, how long yet until its lord is back in it (ticks; 0: he is there) and until he has a chest for this player again (ticks; 0: he has).
 */
public record S2CWarlords(List<Mark> marks) {
    public record Mark(int who, int x, int z, int back, int pays) {
    }

    static final int MOST = 16;

    public static void encode(S2CWarlords m, FriendlyByteBuf buf) {
        int n = Math.min(MOST, m.marks.size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            Mark k = m.marks.get(i);
            buf.writeByte(k.who());
            buf.writeInt(k.x());
            buf.writeInt(k.z());
            buf.writeInt(k.back());
            buf.writeInt(k.pays());
        }
    }

    public static S2CWarlords decode(FriendlyByteBuf buf) {
        int n = Math.max(0, Math.min(MOST, buf.readByte()));
        List<Mark> marks = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            marks.add(new Mark(buf.readByte(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt()));
        }
        return new S2CWarlords(marks);
    }

    public static void handle(S2CWarlords m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> Chart.warlords(m.marks, System.currentTimeMillis()));
        context.setPacketHandled(true);
    }
}
