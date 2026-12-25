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

import com.hexhaki.piece.stars.OwnStars;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** The figure the player and their partner drew and named (stars/OwnStars), to that player: on coming into the world, and when it is named. */
public record S2COwnStars(String name, int seed, String path) {
    public static S2COwnStars of(OwnStars own) {
        return new S2COwnStars(own.name(), own.seed(), own.written());
    }

    public OwnStars stars() {
        return OwnStars.read(this.name, this.seed, this.path);
    }

    public static void encode(S2COwnStars m, FriendlyByteBuf buf) {
        S2CSeaTalk.text(buf, m.name);
        buf.writeInt(m.seed);
        S2CSeaTalk.text(buf, m.path);
    }

    public static S2COwnStars decode(FriendlyByteBuf buf) {
        return new S2COwnStars(S2CSeaTalk.text(buf), buf.readInt(), S2CSeaTalk.text(buf));
    }

    public static void handle(S2COwnStars m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.cosy.StarFx.accept(m)));
        context.setPacketHandled(true);
    }
}
