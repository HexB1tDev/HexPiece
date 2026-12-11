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

import com.hexhaki.piece.client.dragon.DragonClient;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 2.7.0: a player's dragon form (dragon/DragonForm's phase) and how many ticks into it, to everyone who sees them; 2.7.1: and its
 * colour (dragon/DragonColours' palette, random at each transformation).
 */
public record S2CDragon(int id, int phase, int ticks, int colour) {
    public static void encode(S2CDragon message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.id);
        buffer.writeByte(message.phase);
        buffer.writeInt(message.ticks);
        buffer.writeByte(message.colour);
    }

    public static S2CDragon decode(FriendlyByteBuf buffer) {
        return new S2CDragon(buffer.readInt(), buffer.readByte(), buffer.readInt(), buffer.readByte());
    }

    public static void handle(S2CDragon message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> DragonClient.accept(message)));
        context.setPacketHandled(true);
    }
}
