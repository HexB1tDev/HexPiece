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

import com.hexhaki.piece.client.Alerts;
import com.hexhaki.piece.ui.AlertView;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** An alert for one player's screen (ui/AlertView): a level gained, an island reached. */
public record S2CAlert(int kind, String over, String title, String text, String note) {
    public static S2CAlert of(AlertView.Kind kind, String over, String title, String text, String note) {
        return new S2CAlert(kind.ordinal(), over, title, text, note);
    }

    public static void encode(S2CAlert m, FriendlyByteBuf buf) {
        buf.writeByte(m.kind);
        S2CSeaTalk.text(buf, m.over);
        S2CSeaTalk.text(buf, m.title);
        S2CSeaTalk.text(buf, m.text);
        S2CSeaTalk.text(buf, m.note);
    }

    public static S2CAlert decode(FriendlyByteBuf buf) {
        return new S2CAlert(buf.readByte(), S2CSeaTalk.text(buf), S2CSeaTalk.text(buf), S2CSeaTalk.text(buf), S2CSeaTalk.text(buf));
    }

    public static void handle(S2CAlert m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Alerts.accept(
            new AlertView.Alert(AlertView.Kind.of(m.kind()), m.over(), m.title(), m.text(), m.note()))));
        context.setPacketHandled(true);
    }
}
