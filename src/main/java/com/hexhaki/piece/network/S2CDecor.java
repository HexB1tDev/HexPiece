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
 * A ship's decoration used (server/DecorServer to client/fleet/DecorFx), to everyone near her: which ship, the place it stands at, what it
 * is ({@code decor}: fleet/Decor's ordinal, below 0 for words alone), what came of it ({@code arg}: a song, how many bells, a drawer, who was
 * thrown the ring), and who used it. {@code text}: what it says to them, sent to them alone.
 */
public record S2CDecor(int ship, String socket, int decor, int arg, int by, String text) {
    public static final int WORDS = -1;

    /** Words alone, under the crosshair of the one who asked. */
    public static S2CDecor words(String text) {
        return new S2CDecor(-1, "", WORDS, 0, -1, text);
    }

    public static void encode(S2CDecor m, FriendlyByteBuf buf) {
        buf.writeInt(m.ship);
        S2CSeaTalk.text(buf, m.socket);
        buf.writeByte(m.decor);
        buf.writeInt(m.arg);
        buf.writeInt(m.by);
        S2CSeaTalk.text(buf, m.text);
    }

    public static S2CDecor decode(FriendlyByteBuf buf) {
        return new S2CDecor(buf.readInt(), S2CSeaTalk.text(buf), buf.readByte(), buf.readInt(), buf.readInt(), S2CSeaTalk.text(buf));
    }

    public static void handle(S2CDecor m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.fleet.DecorFx.accept(m)));
        context.setPacketHandled(true);
    }
}
