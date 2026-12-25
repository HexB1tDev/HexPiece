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
 * What a player with Visual Haki on feels (server/ObservationServer): whether it is {@code on} at all, then everyone near, each with their
 * middle and what they are ({@link #HOSTILE}, {@link #STRIKING}: about to strike the player, felt with Future Sight alone).
 */
public record S2CPerceive(boolean on, int[] ids, float[] xyz, byte[] marks) {
    public static final int HOSTILE = 1;
    public static final int STRIKING = 2;
    /** Visual Haki off. */
    public static final S2CPerceive OFF = new S2CPerceive(false, new int[0], new float[0], new byte[0]);

    public static void encode(S2CPerceive message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.on);
        buffer.m_130130_(message.ids.length);
        for (int i = 0; i < message.ids.length; i++) {
            buffer.m_130130_(message.ids[i]);
            buffer.writeFloat(message.xyz[i * 3]);
            buffer.writeFloat(message.xyz[i * 3 + 1]);
            buffer.writeFloat(message.xyz[i * 3 + 2]);
            buffer.writeByte(message.marks[i]);
        }
    }

    public static S2CPerceive decode(FriendlyByteBuf buffer) {
        boolean on = buffer.readBoolean();
        int n = Math.min(256, Math.max(0, buffer.m_130242_()));
        int[] ids = new int[n];
        float[] xyz = new float[n * 3];
        byte[] marks = new byte[n];
        for (int i = 0; i < n; i++) {
            ids[i] = buffer.m_130242_();
            xyz[i * 3] = buffer.readFloat();
            xyz[i * 3 + 1] = buffer.readFloat();
            xyz[i * 3 + 2] = buffer.readFloat();
            marks[i] = buffer.readByte();
        }
        return new S2CPerceive(on, ids, xyz, marks);
    }

    public static void handle(S2CPerceive message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.haki.ObservationFlames.accept(message.on, message.ids, message.xyz, message.marks)));
        context.setPacketHandled(true);
    }
}
