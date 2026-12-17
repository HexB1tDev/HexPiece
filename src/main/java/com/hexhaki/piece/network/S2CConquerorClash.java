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
 * 3.8.2: a Conqueror's Haki clash's state (server/ConquerorClash), to everyone near: its number, its {@code phase} ({@link #START} the
 * collision, {@link #TUG} the bar, {@link #WON} the bar at a side, {@link #END} the loser thrown, {@link #GONE} cut short), the two
 * players (A let the release out, B was charging), where each stands, the bubble's radius, the bar ({@code v}: 1 A's side won, -1
 * B's), their Ryou colours, its age (ticks), (4.4.6) their alignments (the winner's picture) and (4.4.9) their Conqueror's wills
 * (haki/ConquerorWill codes: the winner's line). 6.2.6: {@link #DRAW} an even contest; the
 * contest's seed (every client draws the same timing regions from it), both Conqueror's masteries (each side's timing windows) and both
 * sides' grades so far (sent as 0: the contest is the tug of taps, the bar's place all there is to show).
 */
public record S2CConquerorClash(int id, int phase, int a, int b, double ax, double ay, double az, double bx, double by, double bz,
                                float radius, float v, int colorA, int colorB, int age, int alignA, int alignB, int willA, int willB,
                                long seed, short masteryA, short masteryB, int results) {
    public static final int START = 0;
    public static final int TUG = 1;
    public static final int WON = 2;
    public static final int END = 3;
    public static final int GONE = 4;
    /** 6.2.6: the Battle of Wills ended even: no winner, both thrown apart at END. */
    public static final int DRAW = 5;

    public static void encode(S2CConquerorClash m, FriendlyByteBuf buffer) {
        buffer.writeInt(m.id);
        buffer.writeByte(m.phase);
        buffer.writeInt(m.a);
        buffer.writeInt(m.b);
        buffer.writeDouble(m.ax);
        buffer.writeDouble(m.ay);
        buffer.writeDouble(m.az);
        buffer.writeDouble(m.bx);
        buffer.writeDouble(m.by);
        buffer.writeDouble(m.bz);
        buffer.writeFloat(m.radius);
        buffer.writeFloat(m.v);
        buffer.writeInt(m.colorA);
        buffer.writeInt(m.colorB);
        buffer.writeShort(m.age);
        buffer.writeByte(m.alignA);
        buffer.writeByte(m.alignB);
        buffer.writeByte(m.willA);
        buffer.writeByte(m.willB);
        buffer.writeLong(m.seed);
        buffer.writeShort(m.masteryA);
        buffer.writeShort(m.masteryB);
        buffer.writeInt(m.results);
    }

    public static S2CConquerorClash decode(FriendlyByteBuf buffer) {
        return new S2CConquerorClash(buffer.readInt(), buffer.readByte(), buffer.readInt(), buffer.readInt(), buffer.readDouble(),
            buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readDouble(), buffer.readFloat(),
            buffer.readFloat(), buffer.readInt(), buffer.readInt(), buffer.readShort(), buffer.readByte(), buffer.readByte(), buffer.readByte(),
            buffer.readByte(), buffer.readLong(), buffer.readShort(), buffer.readShort(), buffer.readInt());
    }

    public static void handle(S2CConquerorClash message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.haki.ConquerorClashFx.accept(message)));
        context.setPacketHandled(true);
    }
}
