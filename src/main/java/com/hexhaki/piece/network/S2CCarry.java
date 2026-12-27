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
 * One in another's arms as they are now (server/CarryServer to client/cosy/CarryFx), to everyone near: since when, since when they are being
 * set down and kissed (ticks; -1: they are not), and what the player's Conqueror's Haki is doing ({@code will}: cosy/CarryScene's CALM,
 * GATHERS, GUST or BURST, {@code since} ticks into it; {@code ready}: whether it answers its key at all). Sent at every change and now and
 * then between, so that whoever comes near sees them too.
 */
public record S2CCarry(int player, int npc, boolean on, int age, int gone, int kiss, int seed, int will, int since, boolean ready) {
    /** That {@code npc} is on their own feet again. */
    public static S2CCarry over(int player, int npc) {
        return new S2CCarry(player, npc, false, 0, -1, -1, 0, 0, 0, false);
    }

    public static void encode(S2CCarry m, FriendlyByteBuf buf) {
        buf.writeInt(m.player);
        buf.writeInt(m.npc);
        buf.writeBoolean(m.on);
        if (m.on) {
            buf.writeInt(m.age);
            buf.writeInt(m.gone);
            buf.writeInt(m.kiss);
            buf.writeInt(m.seed);
            buf.writeByte(m.will);
            buf.writeInt(m.since);
            buf.writeBoolean(m.ready);
        }
    }

    public static S2CCarry decode(FriendlyByteBuf buf) {
        int player = buf.readInt();
        int npc = buf.readInt();
        return buf.readBoolean() ? new S2CCarry(player, npc, true, buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readByte(), buf.readInt(),
            buf.readBoolean()) : over(player, npc);
    }

    public static void handle(S2CCarry m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.cosy.CarryFx.accept(m)));
        context.setPacketHandled(true);
    }
}
