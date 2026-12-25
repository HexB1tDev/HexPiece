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
 * The heat for the player's own gauge (client/WantedHud), each in percent: how hot it is for them where they are ({@code heat}); away from
 * where they are wanted, how hot that island is ({@code away}) and how far it has forgotten them ({@code cooled}: at 100 it has); and what
 * has become of the warship sent for them ({@code ship}: landing/LandingRules.shown).
 */
public record S2CWanted(int heat, int away, int cooled, int ship) {
    public static void encode(S2CWanted message, FriendlyByteBuf buffer) {
        buffer.writeByte(message.heat);
        buffer.writeByte(message.away);
        buffer.writeByte(message.cooled);
        buffer.writeByte(message.ship);
    }

    public static S2CWanted decode(FriendlyByteBuf buffer) {
        return new S2CWanted(buffer.readByte(), buffer.readByte(), buffer.readByte(), buffer.readByte());
    }

    public static void handle(S2CWanted message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.WantedHud.accept(message)));
        context.setPacketHandled(true);
    }
}
