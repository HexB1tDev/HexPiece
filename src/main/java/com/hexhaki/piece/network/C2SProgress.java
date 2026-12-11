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
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * The owner's Progression list, phase 1: points spent from the log's Masteries page: {@code count} (1, or 5 with Shift) into attribute
 * {@code attribute} (progress/Attribute's ordinal). server/ProgressServer.spend spends only what is free.
 */
public record C2SProgress(int attribute, int count) {
    public static void encode(C2SProgress m, FriendlyByteBuf buf) {
        buf.writeByte(m.attribute);
        buf.writeShort(Math.max(0, Math.min(5000, m.count))); // 5.7.0: up to a cap (Max)
    }

    public static C2SProgress decode(FriendlyByteBuf buf) {
        return new C2SProgress(buf.readByte(), Math.max(0, Math.min(5000, buf.readShort())));
    }

    public static void handle(C2SProgress m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            context.enqueueWork(() -> com.hexhaki.piece.server.ProgressServer.spend(sender, m.attribute(), m.count()));
        }
        context.setPacketHandled(true);
    }
}
