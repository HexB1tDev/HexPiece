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
 * To one player alone (server/DuoServer to client/cosy/DuoFx): what their partner says in the scene they are in; or, {@code near} not
 * {@link #SAID}, who of theirs is close enough aboard to do something together with (an entity's id, -1 nobody).
 */
public record S2CDuoWord(int near, String said) {
    public static final int SAID = -2;

    public static void encode(S2CDuoWord m, FriendlyByteBuf buf) {
        buf.writeInt(m.near);
        S2CSeaTalk.text(buf, m.said);
    }

    public static S2CDuoWord decode(FriendlyByteBuf buf) {
        return new S2CDuoWord(buf.readInt(), S2CSeaTalk.text(buf));
    }

    public static void handle(S2CDuoWord m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.cosy.DuoFx.accept(m)));
        context.setPacketHandled(true);
    }
}
