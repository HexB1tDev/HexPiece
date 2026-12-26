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

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * A shipwright's counter as the server finds it for one player (server/ShipwrightServer; opened or refreshed by
 * client/fleet/CounterScreen): the shipwright ({@code npc}, their name), each hull the yard builds and why she cannot be launched here
 * ("" when nothing stands in the way but her parts), the player's own ship at this dock ({@code ship}, -1 none; {@code shipWhy} why not),
 * why she cannot be traded up ("" when she can) and her condition (her health, 0..100). Every string is bounded on the wire
 * ({@link #MOST} characters; at most {@link #HULLS} hulls).
 */
public record S2CShipwright(int npc, String keeper, List<String> hulls, List<String> berthWhy, int ship, String shipWhy, String nextWhy,
                            int condition) {
    static final int MOST = 160;
    static final int HULLS = 16;

    public static void encode(S2CShipwright m, FriendlyByteBuf buf) {
        buf.writeInt(m.npc);
        str(buf, m.keeper);
        int n = Math.min(HULLS, Math.min(m.hulls.size(), m.berthWhy.size()));
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            str(buf, m.hulls.get(i));
            str(buf, m.berthWhy.get(i));
        }
        buf.writeInt(m.ship);
        str(buf, m.shipWhy);
        str(buf, m.nextWhy);
        buf.writeByte(m.condition);
    }

    public static S2CShipwright decode(FriendlyByteBuf buf) {
        int npc = buf.readInt();
        String keeper = str(buf);
        int n = Math.max(0, Math.min(HULLS, buf.readByte()));
        List<String> hulls = new ArrayList<>();
        List<String> why = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            hulls.add(str(buf));
            why.add(str(buf));
        }
        int ship = buf.readInt();
        String shipWhy = str(buf);
        String nextWhy = str(buf);
        return new S2CShipwright(npc, keeper, hulls, why, ship, shipWhy, nextWhy, Math.max(0, Math.min(100, buf.readByte())));
    }

    /** A string on the wire: its length (at most {@link #MOST}) and its characters. */
    static void str(FriendlyByteBuf buf, String s) {
        String t = s == null ? "" : s.length() > MOST ? s.substring(0, MOST) : s;
        buf.writeByte(t.length());
        for (int i = 0; i < t.length(); i++) {
            buf.writeShort(t.charAt(i));
        }
    }

    static String str(FriendlyByteBuf buf) {
        int n = Math.max(0, Math.min(MOST, buf.readByte() & 0xFF));
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < n; i++) {
            s.append((char) buf.readShort());
        }
        return s.toString();
    }

    public static void handle(S2CShipwright message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.fleet.CounterScreen.accept(message)));
        context.setPacketHandled(true);
    }
}
