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

import com.hexhaki.piece.island.Isle;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * An island's deed, laid out by its mayor (server/Realm to client/island/DeedScreen): the island, its price for this player (0: not for
 * sale), what they have in the bank and the purse (-1: a creative player, who pays nothing), how many islands they own, and what this one
 * has paid them so far. {@code mayor} -1: the deed is put away again.
 */
public record S2CDeed(int mayor, Isle isle, long price, long funds, int owned, long earned) {
    public static void encode(S2CDeed m, FriendlyByteBuf buf) {
        buf.writeInt(m.mayor);
        if (m.mayor < 0) {
            return;
        }
        S2CIslands.write(buf, m.isle);
        S2CHexes.number(buf, m.price);
        S2CHexes.number(buf, m.funds);
        buf.writeInt(m.owned);
        S2CHexes.number(buf, m.earned);
    }

    public static S2CDeed decode(FriendlyByteBuf buf) {
        int mayor = buf.readInt();
        return mayor < 0 ? new S2CDeed(-1, null, 0, 0, 0, 0)
            : new S2CDeed(mayor, S2CIslands.read(buf), S2CHexes.number(buf), S2CHexes.number(buf), buf.readInt(), S2CHexes.number(buf));
    }

    public static void handle(S2CDeed message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.island.DeedScreen.accept(message)));
        context.setPacketHandled(true);
    }
}
