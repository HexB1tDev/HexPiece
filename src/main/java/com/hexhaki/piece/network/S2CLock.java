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
 * 4.6.9 (the owner: "when you get ragdolled, the stun clearly isn't a stun. Players can still move ... they can still use abilities
 * while they're in the ragdoll state, which should not be possible"; "during a ragdoll, the player should be forced into first
 * person"): the player knocked down (server/HakiFalls) is locked for {@code ticks}: no walking, jumping or sneaking, no attacks, no
 * using items, no ability keys of the original's or HexPiece's, in first person (client/BodyLock).
 * Below 0: held standing by WiFi Haki (server/WifiHold), the same without the fall and with the camera left alone.
 */
public record S2CLock(int ticks) {
    public static void encode(S2CLock message, FriendlyByteBuf buffer) {
        buffer.writeShort(Math.min(Short.MAX_VALUE, message.ticks));
    }

    public static S2CLock decode(FriendlyByteBuf buffer) {
        return new S2CLock(buffer.readShort());
    }

    public static void handle(S2CLock message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.BodyLock.stun(message.ticks)));
        context.setPacketHandled(true);
    }
}
