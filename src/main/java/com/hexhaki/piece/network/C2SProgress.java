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
 * The log's Masteries page to the server: points spent ({@link #SPEND}: {@code count} into {@code attribute}; the server spends only what
 * is free), the attribute every new point goes into on its own ({@link #FOCUS}: {@code attribute}, -1 none), or every free point spread
 * evenly ({@link #SPREAD}).
 */
public record C2SProgress(int op, int attribute, int count) {
    public static final int SPEND = 0;
    public static final int FOCUS = 1;
    public static final int SPREAD = 2;

    public static void encode(C2SProgress m, FriendlyByteBuf buf) {
        buf.writeByte(m.op);
        buf.writeByte(m.attribute);
        buf.writeShort(Math.max(0, Math.min(5000, m.count))); // up to a cap (Max)
    }

    public static C2SProgress decode(FriendlyByteBuf buf) {
        return new C2SProgress(buf.readByte(), buf.readByte(), Math.max(0, Math.min(5000, buf.readShort())));
    }

    public static void handle(C2SProgress m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            context.enqueueWork(() -> com.hexhaki.piece.server.ProgressServer.asked(sender, m.op(), m.attribute(), m.count()));
        }
        context.setPacketHandled(true);
    }
}
