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
 * One click in the Gates of Control's menu (client/GateScreen -> server/WillGates.act): {@code action} BIND (this place into the gate),
 * CLEAR, RENAME (to {@code text}) or GO (open the gate) on gate {@code slot}; or MENU, the gate key pressed (the menu asked for).
 */
public record C2SGate(int action, int slot, String text) {
    public static final int BIND = 0;
    public static final int CLEAR = 1;
    public static final int RENAME = 2;
    public static final int GO = 3;
    public static final int MENU = 4;

    public static void encode(C2SGate m, FriendlyByteBuf buffer) {
        buffer.writeByte(m.action);
        buffer.writeByte(m.slot);
        S2CGates.text(buffer, m.text);
    }

    public static C2SGate decode(FriendlyByteBuf buffer) {
        return new C2SGate(buffer.readByte(), buffer.readByte(), S2CGates.text(buffer));
    }

    public static void handle(C2SGate message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.server.WillGates.act(sender, message.action, message.slot, message.text));
        }
        context.setPacketHandled(true);
    }
}
