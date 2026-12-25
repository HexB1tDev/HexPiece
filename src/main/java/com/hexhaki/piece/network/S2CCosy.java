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

import com.hexhaki.piece.cosy.CosyBed;
import com.hexhaki.piece.cosy.CosyGame;
import com.hexhaki.piece.cosy.CosyScene.Act;
import com.hexhaki.piece.cosy.CosyScene.Posture;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * Two in bed as they are now (server/CosyServer to client/cosy/CosyFx), to everyone near: who, the bed (in the world, or in the frame of the
 * ship {@code ship}; -1 ashore), how they lie and lay before, what the player holds, how warm the evening is, what is wished for. Sent at
 * every change and now and then between, so that whoever comes near sees them too. {@code phase}: {@link #OVER} it has ended. {@code baby}:
 * whether they can wish for one; {@code covers}: ticks since they did (cosy/CosyCovers; -1: they have not).
 * {@code sky}: they lie on a quilt under the open sky (server/StarServer), {@code bed} where it is spread.
 */
public record S2CCosy(int player, int npc, int phase, int ship, CosyBed bed, Posture before, Posture lying, int since, Act act, int age, int gone, float warmth,
                      CosyGame.Want want, int waited, int seed, boolean baby, int covers, boolean sky) {
    public static final int OVER = 0;
    public static final int AWAKE = 1;
    /** The candle is out: they sleep. */
    public static final int ASLEEP = 2;

    /** That the two of {@code player}'s scene have got up. */
    public static S2CCosy over(int player, int npc) {
        return new S2CCosy(player, npc, OVER, -1, null, Posture.BACK, Posture.BACK, 0, Act.NONE, 0, -1, 0.0F, null, 0, 0, false, -1, false);
    }

    public static void encode(S2CCosy m, FriendlyByteBuf buf) {
        buf.writeInt(m.player);
        buf.writeInt(m.npc);
        buf.writeByte(m.phase);
        if (m.phase == OVER) {
            return;
        }
        buf.writeInt(m.ship);
        buf.writeDouble(m.bed.x());
        buf.writeDouble(m.bed.y());
        buf.writeDouble(m.bed.z());
        buf.writeFloat((float) m.bed.facing());
        buf.writeFloat((float) m.bed.half());
        buf.writeInt(m.bed.quilt());
        buf.writeByte(m.before.ordinal());
        buf.writeByte(m.lying.ordinal());
        buf.writeInt(m.since);
        buf.writeByte(m.act.ordinal());
        buf.writeInt(m.age);
        buf.writeInt(m.gone);
        buf.writeFloat(m.warmth);
        buf.writeByte(m.want == null ? -1 : m.want.ordinal());
        buf.writeInt(m.waited);
        buf.writeInt(m.seed);
        buf.writeBoolean(m.baby);
        buf.writeInt(m.covers);
        buf.writeBoolean(m.sky);
    }

    public static S2CCosy decode(FriendlyByteBuf buf) {
        int player = buf.readInt();
        int npc = buf.readInt();
        int phase = buf.readByte();
        if (phase == OVER) {
            return over(player, npc);
        }
        int ship = buf.readInt();
        CosyBed bed = new CosyBed(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readInt());
        return new S2CCosy(player, npc, phase, ship, bed, Posture.byOrdinal(buf.readByte()), Posture.byOrdinal(buf.readByte()), buf.readInt(),
            Act.byOrdinal(buf.readByte()), buf.readInt(), buf.readInt(), buf.readFloat(), CosyGame.Want.byOrdinal(buf.readByte()), buf.readInt(), buf.readInt(),
            buf.readBoolean(), buf.readInt(), buf.readBoolean());
    }

    public static void handle(S2CCosy m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.cosy.CosyFx.accept(m)));
        context.setPacketHandled(true);
    }
}
