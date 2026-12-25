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
import net.minecraftforge.network.NetworkEvent;

/**
 * A legendary boss's introduction (the owner: "black bars, one at the top of the screen, one at the bottom, like a movie ... the yellow
 * legendary text ... and then at the bottom Kraken"): to everyone near it as it appears (server/BossServer.intro); the client plays the
 * letterbox and turns the view toward it (client/boss/BossFx). {@code entity} the boss's id, {@code name} and {@code title} its words,
 * {@code ticks} how long.
 */
public record S2CBossIntro(int entity, String name, String title, int ticks) {
    public static void encode(S2CBossIntro m, FriendlyByteBuf buf) {
        buf.writeInt(m.entity);
        S2CSeaTalk.text(buf, m.name);
        S2CSeaTalk.text(buf, m.title);
        buf.writeShort(Math.max(0, Math.min(Short.MAX_VALUE, m.ticks)));
    }

    public static S2CBossIntro decode(FriendlyByteBuf buf) {
        return new S2CBossIntro(buf.readInt(), S2CSeaTalk.text(buf), S2CSeaTalk.text(buf), buf.readShort());
    }

    public static void handle(S2CBossIntro m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.boss.BossFx.intro(m)));
        context.setPacketHandled(true);
    }
}
