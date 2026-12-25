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
import com.hexhaki.piece.Gender;
import com.hexhaki.piece.server.ProfileServer;
import com.hexhaki.piece.style.FightingStyle;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * The start menu's picks: gender, side and fighting style (ordinals; 4.4.8: no Ryou colour any more, the start menu's page for it
 * removed). The server checks each is a real choice.
 */
public record C2SCreate(int gender, int faction, int style) {
    public static void encode(C2SCreate message, FriendlyByteBuf buffer) {
        buffer.writeByte(message.gender);
        buffer.writeByte(message.faction);
        buffer.writeByte(message.style);
    }

    public static C2SCreate decode(FriendlyByteBuf buffer) {
        return new C2SCreate(buffer.readByte(), buffer.readByte(), buffer.readByte());
    }

    public static void handle(C2SCreate message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> ProfileServer.create(sender, Gender.byOrdinal(message.gender), Faction.byOrdinal(message.faction),
                FightingStyle.byOrdinal(message.style)));
        }
        context.setPacketHandled(true);
    }
}
