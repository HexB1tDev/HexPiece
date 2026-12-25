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
 * 5.4.7: a cook's menu as the server finds it for one player (server/GalleyServer; opened or refreshed by client/cooking/GalleyScreen):
 * the cook ({@code npc}, their name), the day's menu (the cookbook first, then the dishes: cooking/Galley.menu) and how many Hexes the
 * player carries (-1: a creative player, who pays nothing). Every string is bounded on the wire (S2CShipwright's, at most {@link #MOST}
 * dishes).
 */
public record S2CGalley(int npc, String keeper, List<String> menu, long hexes) {
    static final int MOST = 40;

    public static void encode(S2CGalley m, FriendlyByteBuf buf) {
        buf.writeInt(m.npc);
        S2CShipwright.str(buf, m.keeper);
        int n = Math.min(MOST, m.menu.size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            S2CShipwright.str(buf, m.menu.get(i));
        }
        S2CHexes.number(buf, m.hexes);
    }

    public static S2CGalley decode(FriendlyByteBuf buf) {
        int npc = buf.readInt();
        String keeper = S2CShipwright.str(buf);
        int n = Math.max(0, Math.min(MOST, buf.readByte()));
        List<String> menu = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            menu.add(S2CShipwright.str(buf));
        }
        return new S2CGalley(npc, keeper, menu, S2CHexes.number(buf));
    }

    public static void handle(S2CGalley message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.cooking.GalleyScreen.accept(message)));
        context.setPacketHandled(true);
    }
}
