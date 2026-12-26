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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * What came of a press in the shipwright's menus (server/ShipyardServer): done, or why not ({@code refused}). It is written in the menu that is
 * open (ui/YardWord), so that no button there ever does nothing without a word.
 */
public record S2CYardWord(String text, boolean refused) {
    public static void encode(S2CYardWord m, FriendlyByteBuf buf) {
        S2CShipwright.str(buf, m.text);
        buf.writeBoolean(m.refused);
    }

    public static S2CYardWord decode(FriendlyByteBuf buf) {
        return new S2CYardWord(S2CShipwright.str(buf), buf.readBoolean());
    }

    public static void handle(S2CYardWord message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.fleet.ShipyardScreen.said(message)));
        context.setPacketHandled(true);
    }
}
