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

import com.hexhaki.piece.cosy.CosyGame;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** What the spouse says in bed ({@code said}, "" for nothing) and what came of the player's last touch ({@code event}: an ordinal, -1 none); the player's alone. */
public record S2CCosyWord(int event, String said) {
    public static void encode(S2CCosyWord m, FriendlyByteBuf buf) {
        buf.writeByte(m.event);
        S2CSeaTalk.text(buf, m.said);
    }

    public static S2CCosyWord decode(FriendlyByteBuf buf) {
        return new S2CCosyWord(buf.readByte(), S2CSeaTalk.text(buf));
    }

    /** What came of it, or null. */
    public CosyGame.Event what() {
        CosyGame.Event[] all = CosyGame.Event.values();
        return this.event >= 0 && this.event < all.length ? all[this.event] : null;
    }

    public static void handle(S2CCosyWord m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.cosy.CosyFx.accept(m)));
        context.setPacketHandled(true);
    }
}
