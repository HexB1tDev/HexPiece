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

import com.hexhaki.piece.fleet.ShipLook;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * 5.5.5: a press on the log's Crew page (client/LogbookScreen) or the hammer's Flag tab (client/fleet/ShipyardScreen), to
 * server/CrewServer.act: {@code act} one of crew/CrewRules.Op; {@code text} a crew's name (FOUND, RENAME) or a crew's id (ACCEPT,
 * DECLINE) or a player's UUID (INVITE, KICK, PROMOTE, DEMOTE, CAPTAINCY); {@code flag} the banner's cells (BANNER). Bounded on the
 * wire; the server checks it all again.
 */
public record C2SCrew(int act, String text, byte[] flag) {
    /** The longest text sent (a UUID, a crew's id, a name with room to be cleaned). */
    static final int MAX_TEXT = 48;

    public static C2SCrew of(int act, String text) {
        return new C2SCrew(act, text == null ? "" : text, null);
    }

    public static void encode(C2SCrew m, FriendlyByteBuf buf) {
        buf.writeByte(m.act);
        String t = m.text == null ? "" : m.text.length() > MAX_TEXT ? m.text.substring(0, MAX_TEXT) : m.text;
        buf.writeByte(t.length());
        for (int i = 0; i < t.length(); i++) {
            buf.writeShort(t.charAt(i));
        }
        buf.writeBoolean(m.flag != null);
        if (m.flag != null) {
            for (int i = 0; i < ShipLook.FLAG_W * ShipLook.FLAG_H; i++) {
                buf.writeByte(i < m.flag.length ? m.flag[i] : 0);
            }
        }
    }

    public static C2SCrew decode(FriendlyByteBuf buf) {
        int act = buf.readByte();
        int len = Math.max(0, Math.min(MAX_TEXT, buf.readByte()));
        StringBuilder text = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            text.append((char) buf.readShort());
        }
        byte[] flag = null;
        if (buf.readBoolean()) {
            flag = new byte[ShipLook.FLAG_W * ShipLook.FLAG_H];
            for (int i = 0; i < flag.length; i++) {
                flag[i] = buf.readByte();
            }
        }
        return new C2SCrew(act, text.toString(), flag);
    }

    public static void handle(C2SCrew message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            context.enqueueWork(() -> com.hexhaki.piece.server.CrewServer.act(sender, message.act(), message.text(), message.flag()));
        }
        context.setPacketHandled(true);
    }
}
