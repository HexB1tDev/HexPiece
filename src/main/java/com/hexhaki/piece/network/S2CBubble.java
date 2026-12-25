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
 * 4.7.2 (the owner: "the speech bubbles showing up for everyone, like when they say something"): an NPC says {@code text} out loud, a
 * speech bubble over its head for {@code ticks} for everyone near (client/npc/Bubbles; server/Bubbles sends it).
 */
public record S2CBubble(int entity, String text, int ticks) {
    public static void encode(S2CBubble message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.entity);
        S2CSeaTalk.text(buffer, message.text);
        buffer.writeShort(Math.min(Short.MAX_VALUE, Math.max(0, message.ticks)));
    }

    public static S2CBubble decode(FriendlyByteBuf buffer) {
        return new S2CBubble(buffer.readInt(), S2CSeaTalk.text(buffer), buffer.readShort());
    }

    public static void handle(S2CBubble message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.npc.Bubbles.accept(message)));
        context.setPacketHandled(true);
    }
}
