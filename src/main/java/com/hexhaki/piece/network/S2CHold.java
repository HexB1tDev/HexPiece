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
 * 4.5.0: the player who let out the Conqueror's release is held still for {@code ticks} (the owner: "dont let the player be able to
 * move while doing this move"): their client takes no walking, jumping or sneaking for that long (client/haki/ReleaseHold), the
 * server keeps them on their spot (server/ConquerorRelease.held).
 */
public record S2CHold(int ticks) {
    public static void encode(S2CHold message, FriendlyByteBuf buffer) {
        buffer.writeShort(message.ticks);
    }

    public static S2CHold decode(FriendlyByteBuf buffer) {
        return new S2CHold(buffer.readShort());
    }

    public static void handle(S2CHold message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.haki.ReleaseHold.hold(message.ticks)));
        context.setPacketHandled(true);
    }
}
