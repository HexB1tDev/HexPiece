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
 * 1.8.8: a captain's word to a ship's guns (client/fleet/GunHand -> server/ShipGunServer): {@code action} PLACE (the kit in hand set for slot
 * {@code socket} at {@code place}, fleet/GunPlaces.Place as written; "": the slot's own place), TURN and BACK (the gun of that slot turned to
 * starboard or to port where it stands) or TAKE (that gun taken up). All of it is checked again on the server.
 */
public record C2SShipGun(int ship, int action, String socket, String place) {
    public static final int PLACE = 0;
    public static final int TURN = 1;
    public static final int BACK = 2;
    public static final int TAKE = 3;
    static final int LONGEST = 64;

    public static void encode(C2SShipGun m, FriendlyByteBuf buf) {
        buf.writeInt(m.ship);
        buf.writeByte(m.action);
        write(buf, m.socket);
        write(buf, m.place);
    }

    public static C2SShipGun decode(FriendlyByteBuf buf) {
        return new C2SShipGun(buf.readInt(), buf.readByte(), read(buf), read(buf));
    }

    private static void write(FriendlyByteBuf buf, String text) {
        byte[] b = text.getBytes(StandardCharsets.US_ASCII);
        int n = Math.min(LONGEST, b.length);
        buf.writeByte(n);
        for (int k = 0; k < n; k++) {
            buf.writeByte(b[k]);
        }
    }

    private static String read(FriendlyByteBuf buf) {
        int n = buf.readByte() & 255;
        if (n > LONGEST) {
            throw new IllegalArgumentException("a gun's word of " + n + " bytes");
        }
        byte[] b = new byte[n];
        for (int k = 0; k < n; k++) {
            b[k] = buf.readByte();
        }
        return new String(b, StandardCharsets.US_ASCII);
    }

    public static void handle(C2SShipGun message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.ShipGunServer.act(sender, message.ship(), message.action(), message.socket(), message.place()));
        }
        context.setPacketHandled(true);
    }
}
