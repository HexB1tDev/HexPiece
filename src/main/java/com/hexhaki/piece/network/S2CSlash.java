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

import com.hexhaki.piece.client.sword.SlashRenderer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 2.1.4: a Haki slash for every client near it: where it starts, which way it flies (a unit vector), how tall its cutting plane is,
 * how far and fast it goes, its colour (the owner's saved Ryou colour, 0 for the neutral fallback) and when it set off (game tick mod
 * 2^30). Every client flies it the same way the server does; {@code range} sent again shorter ends it early. 6.8.5: {@code wide},
 * how many times a plain slash's width it is drawn (the naginata's 3).
 */
public record S2CSlash(int id, double x, double y, double z, float dx, float dy, float dz, float height, float range, float speed,
                       int color, int start, float wide) {
    public static void encode(S2CSlash message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.id);
        buffer.writeDouble(message.x);
        buffer.writeDouble(message.y);
        buffer.writeDouble(message.z);
        buffer.writeFloat(message.dx);
        buffer.writeFloat(message.dy);
        buffer.writeFloat(message.dz);
        buffer.writeFloat(message.height);
        buffer.writeFloat(message.range);
        buffer.writeFloat(message.speed);
        buffer.writeInt(message.color);
        buffer.writeInt(message.start);
        buffer.writeFloat(message.wide);
    }

    public static S2CSlash decode(FriendlyByteBuf buffer) {
        return new S2CSlash(buffer.readInt(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readFloat(),
            buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readInt(),
            buffer.readInt(), buffer.readFloat());
    }

    public static void handle(S2CSlash message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SlashRenderer.accept(message)));
        context.setPacketHandled(true);
    }
}
