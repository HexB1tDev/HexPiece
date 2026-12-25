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
import net.minecraftforge.network.NetworkEvent;

/**
 * The screen shaken (the owner: "when they roar ... I want like a screen shake and all for that. Like slams also want screen shakes"):
 * {@code strength} degrees at its height (already faded by how far the player stands from it), for {@code ticks} (client/boss/BossFx).
 */
public record S2CBossShake(float strength, int ticks) {
    public static void encode(S2CBossShake m, FriendlyByteBuf buf) {
        buf.writeFloat(m.strength);
        buf.writeShort(Math.max(0, Math.min(Short.MAX_VALUE, m.ticks)));
    }

    public static S2CBossShake decode(FriendlyByteBuf buf) {
        return new S2CBossShake(buf.readFloat(), buf.readShort());
    }

    public static void handle(S2CBossShake m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.boss.BossFx.shake(m)));
        context.setPacketHandled(true);
    }
}
