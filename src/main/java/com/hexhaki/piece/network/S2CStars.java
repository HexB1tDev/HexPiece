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

import com.hexhaki.piece.stars.StarGame;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** How a night under the stars stands (server/StarServer to client/cosy/StarFx, to the player whose it is): stars/StarGame's own measure of it. */
public record S2CStars(int phase, int since, int at, int index, int reached, boolean back, int shower, int wished, int seed, boolean own) {
    public static S2CStars of(StarGame g) {
        return new S2CStars(g.phase().ordinal(), g.since(), g.at(), g.index(), g.reached(), g.back(), g.shower(), g.wished(), g.seed(), g.own());
    }

    public static void encode(S2CStars m, FriendlyByteBuf buf) {
        buf.writeByte(m.phase);
        buf.writeInt(m.since);
        buf.writeInt(m.at);
        buf.writeInt(m.index);
        buf.writeByte(m.reached);
        buf.writeBoolean(m.back);
        buf.writeInt(m.shower);
        buf.writeInt(m.wished);
        buf.writeInt(m.seed);
        buf.writeBoolean(m.own);
    }

    public static S2CStars decode(FriendlyByteBuf buf) {
        return new S2CStars(buf.readByte(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readByte(), buf.readBoolean(), buf.readInt(), buf.readInt(), buf.readInt(),
            buf.readBoolean());
    }

    public static void handle(S2CStars m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.cosy.StarFx.accept(m)));
        context.setPacketHandled(true);
    }
}
