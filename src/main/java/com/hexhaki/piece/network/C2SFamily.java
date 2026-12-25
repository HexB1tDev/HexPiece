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

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** A press on the log's Family page (ui/FamilyView: REFRESH to SET), and of whom (a UUID as text, "" nobody). The server answers with {@link S2CFamily}. */
public record C2SFamily(int act, String id) {
    static final int MAX_ID = 36;

    public static void encode(C2SFamily m, FriendlyByteBuf buf) {
        buf.writeByte(m.act);
        String id = m.id == null ? "" : m.id.length() > MAX_ID ? "" : m.id;
        buf.writeByte(id.length());
        for (int i = 0; i < id.length(); i++) {
            buf.writeByte(id.charAt(i));
        }
    }

    public static C2SFamily decode(FriendlyByteBuf buf) {
        int act = buf.readByte();
        int len = Math.max(0, Math.min(MAX_ID, buf.readByte()));
        StringBuilder id = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            id.append((char) (buf.readByte() & 0x7F));
        }
        return new C2SFamily(act, id.toString());
    }

    public static void handle(C2SFamily message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.FamilyPage.act(sender, message.act(), message.id()));
        }
        context.setPacketHandled(true);
    }
}
