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
 * 5.0.9: the Fuku Fuku no Mi's Quick Change as every client near is told (server/FukuKit, again every 2 seconds while it lasts):
 * player {@code user} looks like {@code form}: "entity:&lt;type id&gt;", "player:&lt;uuid&gt;", "block:&lt;block id&gt;", or "" (themself again).
 * Bounded on the wire (at most 96 characters).
 */
public record S2CFukuForm(int user, String form) {
    static final int MOST = 96;

    public static void encode(S2CFukuForm m, FriendlyByteBuf buf) {
        buf.writeInt(m.user);
        String form = m.form.length() > MOST ? "" : m.form;
        buf.writeByte(form.length());
        for (int i = 0; i < form.length(); i++) {
            buf.writeShort(form.charAt(i));
        }
    }

    public static S2CFukuForm decode(FriendlyByteBuf buf) {
        int user = buf.readInt();
        int n = Math.max(0, Math.min(MOST, buf.readByte() & 0xFF));
        StringBuilder form = new StringBuilder();
        for (int i = 0; i < n; i++) {
            form.append((char) buf.readShort());
        }
        return new S2CFukuForm(user, form.toString());
    }

    public static void handle(S2CFukuForm message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.lesser.FukuForms.accept(message.user(), message.form())));
        context.setPacketHandled(true);
    }
}
