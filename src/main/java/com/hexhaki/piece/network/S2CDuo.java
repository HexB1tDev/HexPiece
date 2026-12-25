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
 * Two at a ship's decoration as they are now (server/DuoServer to client/cosy/DuoFx), to everyone near: which scene, on which ship, where
 * they stand in her frame and the way the player faces against hers (degrees), how high the piece is over their floor, which side the
 * partner is on, and the game (duo/DuoGame) with the hearts and the wish. Sent at every change and now and then between.
 */
public record S2CDuo(int player, int npc, boolean on, int scene, int ship, float x, float y, float z, float yaw, float high, int side, int seed, int since, int gone,
                     int move, int age, int end, int flags, float warmth, int wish, int waited) {
    /** That it is over. */
    public static S2CDuo over(int player, int npc) {
        return new S2CDuo(player, npc, false, 0, 0, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1, 0, 0, -1, 0, 0, 0, 0, 0.0F, 0, 0);
    }

    public static void encode(S2CDuo m, FriendlyByteBuf buf) {
        buf.writeInt(m.player);
        buf.writeInt(m.npc);
        buf.writeBoolean(m.on);
        if (m.on) {
            buf.writeByte(m.scene);
            buf.writeInt(m.ship);
            buf.writeFloat(m.x);
            buf.writeFloat(m.y);
            buf.writeFloat(m.z);
            buf.writeFloat(m.yaw);
            buf.writeFloat(m.high);
            buf.writeByte(m.side);
            buf.writeInt(m.seed);
            buf.writeInt(m.since);
            buf.writeByte(m.gone);
            buf.writeByte(m.move);
            buf.writeInt(m.age);
            buf.writeInt(m.end);
            buf.writeShort(m.flags);
            buf.writeFloat(m.warmth);
            buf.writeByte(m.wish);
            buf.writeInt(m.waited);
        }
    }

    public static S2CDuo decode(FriendlyByteBuf buf) {
        int player = buf.readInt();
        int npc = buf.readInt();
        return buf.readBoolean() ? new S2CDuo(player, npc, true, buf.readByte(), buf.readInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
            buf.readFloat(), buf.readByte(), buf.readInt(), buf.readInt(), buf.readByte(), buf.readByte(), buf.readInt(), buf.readInt(), buf.readShort(), buf.readFloat(),
            buf.readByte(), buf.readInt()) : over(player, npc);
    }

    public static void handle(S2CDuo m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.cosy.DuoFx.accept(m)));
        context.setPacketHandled(true);
    }
}
