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

/** The owner's Progression list, phase 2: a quest tracked on the HUD or not (the log's Quests page; server/Quests.track checks it). */
public record C2SQuest(String id, boolean track) {
    static final int MAX_ID = 64;

    public static void encode(C2SQuest m, FriendlyByteBuf buf) {
        String id = m.id.length() > MAX_ID ? m.id.substring(0, MAX_ID) : m.id;
        buf.writeByte(id.length());
        for (int i = 0; i < id.length(); i++) {
            buf.writeShort(id.charAt(i));
        }
        buf.writeBoolean(m.track);
    }

    public static C2SQuest decode(FriendlyByteBuf buf) {
        int n = Math.max(0, Math.min(MAX_ID, buf.readByte()));
        StringBuilder id = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            id.append((char) buf.readShort());
        }
        return new C2SQuest(id.toString(), buf.readBoolean());
    }

    public static void handle(C2SQuest m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.Quests.track(sender, m.id(), m.track()));
        }
        context.setPacketHandled(true);
    }
}
