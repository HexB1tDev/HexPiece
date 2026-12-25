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
 * What the partner says in a dance ({@code said}, "" for nothing), the player's alone; at its end how well it went (hundredths, -1 before
 * that) and the most moves in a row.
 */
public record S2CDanceWord(int result, int best, String said) {
    public static void encode(S2CDanceWord m, FriendlyByteBuf buf) {
        buf.writeByte(m.result);
        buf.writeByte(m.best);
        S2CSeaTalk.text(buf, m.said);
    }

    public static S2CDanceWord decode(FriendlyByteBuf buf) {
        return new S2CDanceWord(buf.readByte(), buf.readByte(), S2CSeaTalk.text(buf));
    }

    public static void handle(S2CDanceWord m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.cosy.DanceFx.accept(m)));
        context.setPacketHandled(true);
    }
}
