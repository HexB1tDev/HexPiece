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
 * The log to the server: points spent ({@link #SPEND}: {@code count} into {@code attribute}; the server spends only what is free), the
 * attribute every new point goes into on its own ({@link #FOCUS}: {@code attribute}, -1 none), every free point spread evenly
 * ({@link #SPREAD}: over the masteries, or over the Haki when {@code attribute} is 1), or a move of the fruit bought ({@link #MOVE}:
 * {@code move}, its progress/FruitShop id).
 */
public record C2SProgress(int op, int attribute, int count, String move) {
    public static final int SPEND = 0;
    public static final int FOCUS = 1;
    public static final int SPREAD = 2;
    public static final int MOVE = 3;
    /** The longest move id read. */
    static final int LONGEST = 96;

    public C2SProgress(int op, int attribute, int count) {
        this(op, attribute, count, "");
    }

    public static void encode(C2SProgress m, FriendlyByteBuf buf) {
        buf.writeByte(m.op);
        buf.writeByte(m.attribute);
        buf.writeShort(Math.max(0, Math.min(5000, m.count))); // up to a cap (Max)
        int n = Math.min(LONGEST, m.move.length());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            buf.writeShort(m.move.charAt(i));
        }
    }

    public static C2SProgress decode(FriendlyByteBuf buf) {
        int op = buf.readByte();
        int attribute = buf.readByte();
        int count = Math.max(0, Math.min(5000, buf.readShort()));
        int n = Math.max(0, Math.min(LONGEST, buf.readByte()));
        StringBuilder move = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            move.append((char) buf.readShort());
        }
        return new C2SProgress(op, attribute, count, move.toString());
    }

    public static void handle(C2SProgress m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.ProgressServer.asked(sender, m.op(), m.attribute(), m.count(), m.move()));
        }
        context.setPacketHandled(true);
    }
}
