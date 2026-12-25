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

import com.hexhaki.piece.ui.FamilyView;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/** A player's family as the log's Family page shows it (ui/FamilyView). */
public record S2CFamily(FamilyView.Data data) {
    static final int MOST = 64;

    public static void encode(S2CFamily m, FriendlyByteBuf buf) {
        FamilyView.Data d = m.data;
        S2CSeaTalk.text(buf, d.home());
        S2CSeaTalk.text(buf, d.said());
        buf.writeByte((d.set() ? 1 : 0) | (d.searching() ? 2 : 0));
        int n = Math.min(MOST, d.members().size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            FamilyView.Member x = d.members().get(i);
            S2CSeaTalk.text(buf, x.id());
            S2CSeaTalk.text(buf, x.name());
            S2CSeaTalk.text(buf, x.where());
            buf.writeByte(x.kind());
            buf.writeByte((x.wed() ? 1 : 0) | (x.known() ? 2 : 0) | (x.overworld() ? 4 : 0) | (x.near() ? 8 : 0) | (x.beside() ? 16 : 0) | (x.home() ? 32 : 0));
            buf.writeInt(x.x());
            buf.writeInt(x.y());
            buf.writeInt(x.z());
        }
    }

    public static S2CFamily decode(FriendlyByteBuf buf) {
        String home = S2CSeaTalk.text(buf);
        String said = S2CSeaTalk.text(buf);
        int flags = buf.readByte();
        int n = Math.max(0, Math.min(MOST, buf.readByte()));
        List<FamilyView.Member> members = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String id = S2CSeaTalk.text(buf);
            String name = S2CSeaTalk.text(buf);
            String where = S2CSeaTalk.text(buf);
            int kind = buf.readByte();
            int is = buf.readByte();
            int x = buf.readInt();
            int y = buf.readInt();
            int z = buf.readInt();
            members.add(new FamilyView.Member(id, name, kind, (is & 1) != 0, where, (is & 2) != 0, x, y, z, (is & 4) != 0, (is & 8) != 0,
                (is & 16) != 0, (is & 32) != 0));
        }
        return new S2CFamily(new FamilyView.Data(List.copyOf(members), home, (flags & 1) != 0, (flags & 2) != 0, said));
    }

    public static void handle(S2CFamily message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> FamilyView.latest = message.data());
        context.setPacketHandled(true);
    }
}
