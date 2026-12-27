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

import com.hexhaki.piece.fist.MeetPath;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * Two fists meeting (server/FistClash), to everyone near: its number, its {@code phase}, the two bodies (A let the punch go), how old it is
 * (ticks), the bar ({@code v}: 1 A's win, -1 B's), what of the Haki each brings (fist/MeetRules' tiers) and how much, their colours, and
 * where they stand all through it ({@code path}: sent as it begins and now and then for whoever comes near later, else null).
 */
public record S2CFistClash(int id, int phase, int a, int b, int age, float v, int tierA, int tierB, int strengthA, int strengthB, int colorA,
                           int colorB, MeetPath path) {
    public static final int START = 0;
    public static final int TUG = 1;
    public static final int WON = 2;
    public static final int DRAW = 3;
    /** The winner's fist gone through, or both thrown apart. */
    public static final int END = 4;
    /** Cut short. */
    public static final int GONE = 5;

    public static void encode(S2CFistClash m, FriendlyByteBuf buffer) {
        buffer.writeInt(m.id);
        buffer.writeByte(m.phase);
        buffer.writeInt(m.a);
        buffer.writeInt(m.b);
        buffer.writeShort(m.age);
        buffer.writeFloat(m.v);
        buffer.writeByte(m.tierA);
        buffer.writeByte(m.tierB);
        buffer.writeShort(m.strengthA);
        buffer.writeShort(m.strengthB);
        buffer.writeInt(m.colorA);
        buffer.writeInt(m.colorB);
        MeetPath p = m.path;
        buffer.writeBoolean(p != null);
        if (p != null) {
            for (double d : new double[] {p.mx(), p.mz(), p.ux(), p.uz(), p.fromA(), p.backA(), p.restA(), p.fromB(), p.backB(), p.restB()}) {
                buffer.writeDouble(d);
            }
            buffer.writeByte(p.run());
            for (int k = 0; k < MeetPath.HEIGHTS; k++) {
                buffer.writeFloat(p.heights()[k]);
            }
        }
    }

    public static S2CFistClash decode(FriendlyByteBuf buffer) {
        int id = buffer.readInt();
        int phase = buffer.readByte();
        int a = buffer.readInt();
        int b = buffer.readInt();
        int age = buffer.readShort();
        float v = buffer.readFloat();
        int tierA = buffer.readByte();
        int tierB = buffer.readByte();
        int strengthA = buffer.readShort();
        int strengthB = buffer.readShort();
        int colorA = buffer.readInt();
        int colorB = buffer.readInt();
        MeetPath path = null;
        if (buffer.readBoolean()) {
            double[] d = new double[10];
            for (int k = 0; k < d.length; k++) {
                d[k] = buffer.readDouble();
            }
            int run = buffer.readByte();
            float[] heights = new float[MeetPath.HEIGHTS];
            for (int k = 0; k < heights.length; k++) {
                heights[k] = buffer.readFloat();
            }
            path = new MeetPath(d[0], d[1], d[2], d[3], d[4], d[5], d[6], d[7], d[8], d[9], run, heights);
        }
        return new S2CFistClash(id, phase, a, b, age, v, tierA, tierB, strengthA, strengthB, colorA, colorB, path);
    }

    public static void handle(S2CFistClash message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.fist.MeetFx.accept(message)));
        context.setPacketHandled(true);
    }
}
