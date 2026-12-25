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
 * A dance as it is now (server/DanceServer to client/cosy/DanceFx), to everyone near: the song and how far it is (ticks), the player's yaw as
 * it began and how far the two of them have turned since, the move they are in, for how long and when it begins to end, and the one the
 * partner loves best. Sent at every change
 * and now and then between, so that whoever comes near sees and hears it too.
 */
public record S2CDance(int player, int npc, boolean on, int song, int tick, float start, float turn, int move, int age, int end, int favourite, int seed) {
    /** That it is over. */
    public static S2CDance over(int player, int npc) {
        return new S2CDance(player, npc, false, 0, 0, 0.0F, 0.0F, 0, 0, 0, 0, 0);
    }

    public static void encode(S2CDance m, FriendlyByteBuf buf) {
        buf.writeInt(m.player);
        buf.writeInt(m.npc);
        buf.writeBoolean(m.on);
        if (m.on) {
            buf.writeByte(m.song);
            buf.writeInt(m.tick);
            buf.writeFloat(m.start);
            buf.writeFloat(m.turn);
            buf.writeByte(m.move);
            buf.writeInt(m.age);
            buf.writeInt(m.end);
            buf.writeByte(m.favourite);
            buf.writeInt(m.seed);
        }
    }

    public static S2CDance decode(FriendlyByteBuf buf) {
        int player = buf.readInt();
        int npc = buf.readInt();
        return buf.readBoolean() ? new S2CDance(player, npc, true, buf.readByte(), buf.readInt(), buf.readFloat(), buf.readFloat(), buf.readByte(), buf.readInt(),
            buf.readInt(), buf.readByte(), buf.readInt()) : over(player, npc);
    }

    public static void handle(S2CDance m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.cosy.DanceFx.accept(m)));
        context.setPacketHandled(true);
    }
}
