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

/**
 * 5.0.5: the hammer's menu's Apply (client/fleet/ShipyardScreen -> server/ShipyardServer.look): ship {@code ship}'s whole new look (her
 * paint, one colour or ShipLook.ORIGINAL a paint group of hers; her flag's 32 x 16 cells; her name; each sail's own colour,
 * fleet/SailPaint). Bounded on the wire (at most 32 paints and SailPaint.MOST sails, exactly the flag's cells, a name of at most
 * ShipLook.NAME_MAX characters); the server checks it all again against her type.
 */
public record C2SShipLook(int ship, int[] paint, byte[] flag, String name, int[] sails) {
    public static void encode(C2SShipLook m, FriendlyByteBuf buf) {
        buf.writeInt(m.ship);
        int n = Math.min(32, m.paint.length);
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            buf.writeInt(m.paint[i]);
        }
        for (int i = 0; i < com.hexhaki.piece.fleet.ShipLook.FLAG_W * com.hexhaki.piece.fleet.ShipLook.FLAG_H; i++) {
            buf.writeByte(i < m.flag.length ? m.flag[i] : 0);
        }
        String name = m.name.length() > com.hexhaki.piece.fleet.ShipLook.NAME_MAX ? m.name.substring(0, com.hexhaki.piece.fleet.ShipLook.NAME_MAX) : m.name;
        buf.writeByte(name.length());
        for (int i = 0; i < name.length(); i++) {
            buf.writeShort(name.charAt(i));
        }
        int sails = Math.min(com.hexhaki.piece.fleet.SailPaint.MOST, m.sails.length);
        buf.writeByte(sails);
        for (int i = 0; i < sails; i++) {
            buf.writeInt(m.sails[i]);
        }
    }

    public static C2SShipLook decode(FriendlyByteBuf buf) {
        int ship = buf.readInt();
        int n = Math.max(0, Math.min(32, buf.readByte()));
        int[] paint = new int[n];
        for (int i = 0; i < n; i++) {
            paint[i] = buf.readInt();
        }
        byte[] flag = new byte[com.hexhaki.piece.fleet.ShipLook.FLAG_W * com.hexhaki.piece.fleet.ShipLook.FLAG_H];
        for (int i = 0; i < flag.length; i++) {
            flag[i] = buf.readByte();
        }
        int len = Math.max(0, Math.min(com.hexhaki.piece.fleet.ShipLook.NAME_MAX, buf.readByte()));
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < len; i++) {
            name.append((char) buf.readShort());
        }
        int[] sails = new int[Math.max(0, Math.min(com.hexhaki.piece.fleet.SailPaint.MOST, buf.readByte()))];
        for (int i = 0; i < sails.length; i++) {
            sails[i] = buf.readInt();
        }
        return new C2SShipLook(ship, paint, flag, name.toString(), sails);
    }

    public static void handle(C2SShipLook message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.ShipyardServer.look(sender, message.ship(), message.paint(), message.flag(),
                message.name(), message.sails()));
        }
        context.setPacketHandled(true);
    }
}
