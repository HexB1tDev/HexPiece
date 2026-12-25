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

import com.hexhaki.piece.stare.StareGame;
import com.hexhaki.piece.stare.StareMoment;
import com.hexhaki.piece.stare.StareTrick;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * A staring contest as it is now (server/StareServer to client/cosy/StareFx), to everyone near: the player's yaw as it began, what the game
 * is played from ({@code temper}, {@code seed}: the player's own screen runs it), and the moment for everybody else's.
 */
public record S2CStare(int player, int npc, boolean on, float start, int temper, long seed, StareMoment moment) {
    public static S2CStare over(int player, int npc) {
        return new S2CStare(player, npc, false, 0.0F, 0, 0L, new StareMoment());
    }

    public static void encode(S2CStare m, FriendlyByteBuf buf) {
        buf.writeInt(m.player);
        buf.writeInt(m.npc);
        buf.writeBoolean(m.on);
        if (!m.on) {
            return;
        }
        buf.writeFloat(m.start);
        buf.writeByte(m.temper);
        buf.writeLong(m.seed);
        StareMoment s = m.moment;
        buf.writeByte(s.phase.ordinal());
        buf.writeShort(s.since);
        buf.writeByte(s.theirs.ordinal());
        buf.writeByte(s.theirsAge);
        buf.writeByte(s.answer);
        buf.writeByte(s.mine.ordinal());
        buf.writeByte(s.mineAge);
        buf.writeByte(s.waver);
        buf.writeBoolean(s.blinked);
        buf.writeByte(s.prize.ordinal());
    }

    public static S2CStare decode(FriendlyByteBuf buf) {
        int player = buf.readInt();
        int npc = buf.readInt();
        if (!buf.readBoolean()) {
            return over(player, npc);
        }
        float start = buf.readFloat();
        int temper = buf.readByte();
        long seed = buf.readLong();
        StareMoment s = new StareMoment();
        s.phase = StareGame.Phase.byOrdinal(buf.readByte());
        s.since = buf.readShort();
        s.theirs = StareTrick.byOrdinal(buf.readByte());
        s.theirsAge = buf.readByte();
        s.answer = buf.readByte();
        s.mine = StareTrick.byOrdinal(buf.readByte());
        s.mineAge = buf.readByte();
        s.waver = buf.readByte();
        s.blinked = buf.readBoolean();
        s.prize = StareGame.Prize.byOrdinal(buf.readByte());
        return new S2CStare(player, npc, true, start, temper, seed, s);
    }

    public static void handle(S2CStare m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.cosy.StareFx.accept(m)));
        context.setPacketHandled(true);
    }
}
