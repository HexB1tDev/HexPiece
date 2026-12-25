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

import com.hexhaki.piece.ui.EventInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * Phase 6 (the owner's timed world events): the event as one player sees it (server/WorldEvents.sync): what it is and where, its
 * countdown, its objective, their own points and place, whether they may take part and why not, the top hands, and the last one's
 * outcome. Sent as it changes and every few seconds.
 */
public record S2CEvent(EventInfo info) {
    static final int MOST_LINES = 8;

    public static void encode(S2CEvent m, FriendlyByteBuf buf) {
        EventInfo i = m.info;
        buf.writeByte(i.kind());
        buf.writeByte(i.phase());
        buf.writeInt((int) Math.max(0, Math.min(Integer.MAX_VALUE, i.left())));
        buf.writeInt(i.x());
        buf.writeInt(i.z());
        buf.writeInt(i.reach());
        buf.writeInt(i.done());
        buf.writeInt(i.target());
        buf.writeInt(i.points());
        buf.writeShort(Math.min(Short.MAX_VALUE, i.place()));
        buf.writeShort(Math.min(Short.MAX_VALUE, i.hands()));
        S2CSeaTalk.text(buf, i.blocked());
        writeList(buf, i.dishes());
        writeList(buf, i.top());
        S2CSeaTalk.text(buf, i.outcome());
    }

    public static S2CEvent decode(FriendlyByteBuf buf) {
        int kind = buf.readByte();
        int phase = buf.readByte();
        long left = buf.readInt();
        int x = buf.readInt();
        int z = buf.readInt();
        int reach = buf.readInt();
        int done = buf.readInt();
        int target = buf.readInt();
        int points = buf.readInt();
        int place = buf.readShort();
        int hands = buf.readShort();
        String blocked = S2CSeaTalk.text(buf);
        List<String> dishes = readList(buf);
        List<String> top = readList(buf);
        return new S2CEvent(new EventInfo(kind, phase, left, x, z, reach, done, target, points, place, hands, blocked, dishes, top,
            S2CSeaTalk.text(buf)));
    }

    static void writeList(FriendlyByteBuf buf, List<String> list) {
        int n = Math.min(MOST_LINES, list.size());
        buf.writeByte(n);
        for (int k = 0; k < n; k++) {
            S2CSeaTalk.text(buf, list.get(k));
        }
    }

    static List<String> readList(FriendlyByteBuf buf) {
        int n = Math.max(0, Math.min(MOST_LINES, buf.readByte()));
        List<String> out = new ArrayList<>(n);
        for (int k = 0; k < n; k++) {
            out.add(S2CSeaTalk.text(buf));
        }
        return out;
    }

    public static void handle(S2CEvent m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> EventInfo.received(m.info(), System.currentTimeMillis()));
        context.setPacketHandled(true);
    }
}
