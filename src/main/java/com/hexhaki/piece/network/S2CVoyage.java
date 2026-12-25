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

/** A voyage as those aboard see it (server/Voyage to client/island/VoyageClient): begun from (x, z) to {@code island}, come in, or off. */
public record S2CVoyage(int kind, long island, int x, int z) {
    public static final int BEGUN = 0;
    public static final int IN = 1;
    public static final int OFF = 2;

    public static void encode(S2CVoyage m, FriendlyByteBuf buf) {
        buf.writeByte(m.kind);
        S2CHexes.number(buf, m.island);
        buf.writeInt(m.x);
        buf.writeInt(m.z);
    }

    public static S2CVoyage decode(FriendlyByteBuf buf) {
        return new S2CVoyage(buf.readByte(), S2CHexes.number(buf), buf.readInt(), buf.readInt());
    }

    public static void handle(S2CVoyage message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.island.VoyageClient.told(message)));
        context.setPacketHandled(true);
    }
}
