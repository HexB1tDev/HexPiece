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

import java.nio.charset.StandardCharsets;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * 5.1.5: a player's word to a ship's furniture (client/fleet/FurnitureAim -> server/FurnitureServer): {@code action} PLACE (the piece in
 * hand at place {@code socket}), USE (the piece there) or TAKE (the piece there taken up, sneaking with an empty hand). 5.1.9: UPGRADE
 * (the stores crate there climbed to the next one up). 5.2.4: {@code socket} is where it stands on her grid (fleet/Dockyard.Rooms: her
 * floor, its squares, its turn), read by the server against her own grid; ROTATE (the piece there turned a quarter, Shift +
 * left-click).
 */
public record C2SFurniture(int ship, int action, String socket) {
    public static final int PLACE = 0;
    public static final int USE = 1;
    public static final int TAKE = 2;
    /** 5.1.9: the stores crate there climbed to the next one up (sneaking, what it takes in hand), its things kept. */
    public static final int UPGRADE = 3;
    /** 5.2.4 (the owner: "The user should be able to rotate it, like by shift left clicking on things"): the piece there turned. */
    public static final int ROTATE = 4;
    /** The longest socket sent (a piece on a piece on a piece ...). */
    static final int LONGEST = 96;

    public static void encode(C2SFurniture m, FriendlyByteBuf buf) {
        buf.writeInt(m.ship);
        buf.writeByte(m.action);
        byte[] id = m.socket.getBytes(StandardCharsets.UTF_8);
        int n = Math.min(LONGEST, id.length);
        buf.writeByte(n);
        for (int k = 0; k < n; k++) {
            buf.writeByte(id[k]);
        }
    }

    public static C2SFurniture decode(FriendlyByteBuf buf) {
        int ship = buf.readInt();
        int action = buf.readByte();
        int n = buf.readByte() & 255;
        if (n > LONGEST) {
            throw new IllegalArgumentException("a furniture socket of " + n + " bytes");
        }
        byte[] id = new byte[n];
        for (int k = 0; k < n; k++) {
            id[k] = buf.readByte();
        }
        return new C2SFurniture(ship, action, new String(id, StandardCharsets.US_ASCII));
    }

    public static void handle(C2SFurniture message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.FurnitureServer.act(sender, message.ship(), message.action(), message.socket()));
        }
        context.setPacketHandled(true);
    }
}
