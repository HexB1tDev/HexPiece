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

/**
 * The secondary-preset key held or let go (client/SecondaryPreset): while it is held the server takes the style's moves from a player
 * in the Fruit preset (server/StyleServer.secondary checks that the style is theirs to reach). Never more than a press and a release.
 */
public record C2SSecondary(boolean held) {
    public static void encode(C2SSecondary message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.held);
    }

    public static C2SSecondary decode(FriendlyByteBuf buffer) {
        return new C2SSecondary(buffer.readBoolean());
    }

    public static void handle(C2SSecondary message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> StyleServer.secondary(sender, message.held));
        }
        context.setPacketHandled(true);
    }
}
