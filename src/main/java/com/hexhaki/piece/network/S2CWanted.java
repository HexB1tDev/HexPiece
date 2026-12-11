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
 * 4.2.9 (the owner: "a wanted system like in GTA with like the stars"): the player's own wanted level for its HUD (client/WantedHud):
 * {@code stars} where they are (0 to 5), and away from where they are wanted, that island's stars ({@code away}) and how far they have
 * cooled ({@code cooled}, percent: at 100 they are gone).
 */
public record S2CWanted(int stars, int away, int cooled) {
    public static void encode(S2CWanted message, FriendlyByteBuf buffer) {
        buffer.writeByte(message.stars);
        buffer.writeByte(message.away);
        buffer.writeByte(message.cooled);
    }

    public static S2CWanted decode(FriendlyByteBuf buffer) {
        return new S2CWanted(buffer.readByte(), buffer.readByte(), buffer.readByte());
    }

    public static void handle(S2CWanted message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.WantedHud.accept(message)));
        context.setPacketHandled(true);
    }
}
