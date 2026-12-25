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

import com.hexhaki.piece.server.StyleServer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** 2.1.2: combat mode on or off (R, as in HexGhoul): the fighting style's moves only come out while it is on. */
public record C2SCombat(boolean on) {
    public static void encode(C2SCombat message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.on);
    }

    public static C2SCombat decode(FriendlyByteBuf buffer) {
        return new C2SCombat(buffer.readBoolean());
    }

    public static void handle(C2SCombat message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            // 3.5.9: no combat mode while every power is off (R held)
            PieceNetwork.work(context, () -> StyleServer.combat(sender, message.on && !com.hexhaki.piece.server.Powers.off(sender)));
        }
        context.setPacketHandled(true);
    }
}
