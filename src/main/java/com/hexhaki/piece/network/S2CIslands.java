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
import com.hexhaki.piece.island.Isle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/** Islands for the client's chart (server/IslandServer to island/Chart): all of them ({@code whole}, at a login), or one that changed. */
public record S2CIslands(boolean whole, List<Isle> isles) {
    static final int MOST = 4000;

    public static void encode(S2CIslands m, FriendlyByteBuf buf) {
        buf.writeBoolean(m.whole);
        int n = Math.min(MOST, m.isles.size());
        buf.writeInt(n);
        for (int i = 0; i < n; i++) {
            write(buf, m.isles.get(i));
        }
    }

    public static S2CIslands decode(FriendlyByteBuf buf) {
        boolean whole = buf.readBoolean();
        int n = Math.max(0, Math.min(MOST, buf.readInt()));
        List<Isle> isles = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            isles.add(read(buf));
        }
        return new S2CIslands(whole, isles);
    }

    static void write(FriendlyByteBuf buf, Isle s) {
        S2CHexes.number(buf, s.id());
        S2CShipwright.str(buf, s.name());
        buf.writeInt(s.x());
        buf.writeInt(s.z());
        buf.writeFloat(s.radius());
        buf.writeFloat(s.a());
        buf.writeFloat(s.b());
        buf.writeFloat(s.c());
        buf.writeByte(s.side());
        buf.writeBoolean(s.town());
        buf.writeInt(s.townX());
        buf.writeInt(s.townZ());
        buf.writeInt(s.people());
        S2CShipwright.str(buf, s.made());
        S2CShipwright.str(buf, s.wanted());
        S2CShipwright.str(buf, s.finder());
        S2CShipwright.str(buf, s.owner());
        buf.writeBoolean(s.mine());
        buf.writeInt(s.tax());
    }

    static Isle read(FriendlyByteBuf buf) {
        return new Isle(S2CHexes.number(buf), S2CShipwright.str(buf), buf.readInt(), buf.readInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
            buf.readFloat(), buf.readByte(), buf.readBoolean(), buf.readInt(), buf.readInt(), buf.readInt(), S2CShipwright.str(buf),
            S2CShipwright.str(buf), S2CShipwright.str(buf), S2CShipwright.str(buf), buf.readBoolean(), buf.readInt());
    }

    public static void handle(S2CIslands m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> Chart.set(m.isles, m.whole));
        context.setPacketHandled(true);
    }
}
