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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.island.Isle;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * An island's deed, laid out by its mayor (server/Realm to client/island/DeedScreen): the island, who comes for it if this player raises
 * their flag (UNSET: it is theirs already), what keeps them from it ("" nothing), how many islands they hold, and what this one has paid
 * them so far or what a flag over it costs. {@code mayor} -1: the deed is put away again.
 */
public record S2CDeed(int mayor, Isle isle, Faction foes, String refused, int owned, long earned, long price) {
    public static final S2CDeed AWAY = new S2CDeed(-1, null, Faction.UNSET, "", 0, 0L, 0L);

    public static void encode(S2CDeed m, FriendlyByteBuf buf) {
        buf.writeInt(m.mayor);
        if (m.mayor < 0) {
            return;
        }
        S2CIslands.write(buf, m.isle);
        buf.writeByte(m.foes.ordinal());
        S2CSeaTalk.text(buf, m.refused);
        buf.writeInt(m.owned);
        S2CHexes.number(buf, m.earned);
        S2CHexes.number(buf, m.price);
    }

    public static S2CDeed decode(FriendlyByteBuf buf) {
        int mayor = buf.readInt();
        return mayor < 0 ? AWAY
            : new S2CDeed(mayor, S2CIslands.read(buf), Faction.byOrdinal(buf.readByte()), S2CSeaTalk.text(buf), buf.readInt(), S2CHexes.number(buf),
                S2CHexes.number(buf));
    }

    public static void handle(S2CDeed message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.island.DeedScreen.accept(message)));
        context.setPacketHandled(true);
    }
}
