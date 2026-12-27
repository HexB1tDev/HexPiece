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
import com.hexhaki.piece.ruin.Find;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/** Places of the old world the player has found (server/RuinServer to island/Chart): all of them ({@code whole}, at a login), or a new one. */
public record S2CFinds(boolean whole, List<Chart.Place> places) {
    static final int MOST = 8000;

    public static void encode(S2CFinds m, FriendlyByteBuf buf) {
        buf.writeBoolean(m.whole);
        int n = Math.min(MOST, m.places.size());
        buf.writeInt(n);
        for (int i = 0; i < n; i++) {
            Chart.Place p = m.places.get(i);
            buf.writeByte(p.find().ordinal());
            buf.writeInt(p.x());
            buf.writeInt(p.y());
            buf.writeInt(p.z());
            S2CHexes.number(buf, p.island());
        }
    }

    public static S2CFinds decode(FriendlyByteBuf buf) {
        boolean whole = buf.readBoolean();
        int n = Math.max(0, Math.min(MOST, buf.readInt()));
        Find[] all = Find.values();
        List<Chart.Place> places = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int find = buf.readByte();
            Chart.Place p = new Chart.Place(all[Math.floorMod(find, all.length)], buf.readInt(), buf.readInt(), buf.readInt(), S2CHexes.number(buf));
            places.add(p);
        }
        return new S2CFinds(whole, places);
    }

    public static void handle(S2CFinds m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> Chart.places(m.places, m.whole));
        context.setPacketHandled(true);
    }
}
