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
 * 4.5.2: a seagull brings {@code entity} (a pirate player) their new wanted poster: every client that sees them flies it over them
 * from {@code seed} (wanted/GullFlight, client/WantedGull); the server drops the poster when it passes over (server/BountyPosters).
 */
public record S2CGull(int entity, int seed) {
    public static void encode(S2CGull message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.entity);
        buffer.writeInt(message.seed);
    }

    public static S2CGull decode(FriendlyByteBuf buffer) {
        return new S2CGull(buffer.readInt(), buffer.readInt());
    }

    public static void handle(S2CGull message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.WantedGull.accept(message.entity, message.seed)));
        context.setPacketHandled(true);
    }
}
