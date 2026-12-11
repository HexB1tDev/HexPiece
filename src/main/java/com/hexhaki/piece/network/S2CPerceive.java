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
 * The owner's Observation rework: who the holder of J feels round them (server/ObservationServer, every few ticks while J is held; an
 * empty list when it is let go): each one's entity id, where its middle is (for one the client does not know), and whether it is hostile
 * (a red flame) or not (a green one): client/haki/ObservationFlames.
 */
public record S2CPerceive(int[] ids, float[] xyz, boolean[] hostile) {
    public static void encode(S2CPerceive message, FriendlyByteBuf buffer) {
        buffer.m_130130_(message.ids.length);
        for (int i = 0; i < message.ids.length; i++) {
            buffer.m_130130_(message.ids[i]);
            buffer.writeFloat(message.xyz[i * 3]);
            buffer.writeFloat(message.xyz[i * 3 + 1]);
            buffer.writeFloat(message.xyz[i * 3 + 2]);
            buffer.writeBoolean(message.hostile[i]);
        }
    }

    public static S2CPerceive decode(FriendlyByteBuf buffer) {
        int n = Math.min(256, Math.max(0, buffer.m_130242_()));
        int[] ids = new int[n];
        float[] xyz = new float[n * 3];
        boolean[] hostile = new boolean[n];
        for (int i = 0; i < n; i++) {
            ids[i] = buffer.m_130242_();
            xyz[i * 3] = buffer.readFloat();
            xyz[i * 3 + 1] = buffer.readFloat();
            xyz[i * 3 + 2] = buffer.readFloat();
            hostile[i] = buffer.readBoolean();
        }
        return new S2CPerceive(ids, xyz, hostile);
    }

    public static void handle(S2CPerceive message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.haki.ObservationFlames.accept(message.ids, message.xyz, message.hostile)));
        context.setPacketHandled(true);
    }
}
