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
 * 3.2.0 (the owner: "we're going to need to have an energy bar for the fruits, appearing over the food bar"; asked, "Moves spend it"): a
 * player's own fruit energy (tenths, 0 to 1000) for its own client's bar (client/EnergyBar); {@code denied}: a move was just refused for
 * want of energy (the bar flashes).
 */
public record S2CEnergy(int tenths, boolean denied) {
    public static void encode(S2CEnergy message, FriendlyByteBuf buffer) {
        buffer.writeShort(message.tenths);
        buffer.writeBoolean(message.denied);
    }

    public static S2CEnergy decode(FriendlyByteBuf buffer) {
        return new S2CEnergy(buffer.readShort(), buffer.readBoolean());
    }

    public static void handle(S2CEnergy message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.EnergyBar.accept(message)));
        context.setPacketHandled(true);
    }
}
