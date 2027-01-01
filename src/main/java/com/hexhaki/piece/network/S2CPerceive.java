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
 * What a player's Visual Haki sees (server/Foreseer), a few times a second while it is on: whoever is in sight and means them harm, each
 * with the blow they have on its way and where they will stand in a moment, and every shot in the air that will reach them.
 * {@link #OFF}: it is off.
 */
public record S2CPerceive(boolean on, Mark[] marks, Flight[] flights) {
    /** The blow on its way: there is one; it flies along a line; nobody can tell when it lands; its thrower strikes only what is before them. */
    public static final int STRIKE = 1;
    public static final int FLIES = 2;
    public static final int HELD = 4;
    public static final int AHEAD = 8;
    /** Where they will stand is told. */
    public static final int ECHO = 16;
    /** The most of each in one message. */
    static final int MOST = 32;
    public static final S2CPerceive OFF = new S2CPerceive(false, new Mark[0], new Flight[0]);

    /**
     * One body: what is known of it ({@code flags}), the ticks until its blow lands and how far that reaches (blocks), and its echo: where
     * it will be halfway and at the end, from where it is now (x, y, z twice).
     */
    public record Mark(int id, int flags, int lands, float reach, float[] echo) {
        public boolean has(int flag) {
            return (this.flags & flag) != 0;
        }
    }

    /** One shot in the air: where it is, how it flies (blocks a tick, and what its fall adds each tick), the ticks until it arrives. */
    public record Flight(int id, float x, float y, float z, float vx, float vy, float vz, float falls, int lands) {
    }

    public static void encode(S2CPerceive message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.on);
        buffer.m_130130_(message.marks.length);
        for (Mark m : message.marks) {
            buffer.m_130130_(m.id);
            buffer.writeByte(m.flags);
            if (m.has(STRIKE)) {
                buffer.writeByte(m.lands);
                buffer.writeByte(Math.max(0, Math.min(255, Math.round(m.reach * 4.0F))));
            }
            if (m.has(ECHO)) {
                for (int k = 0; k < 6; k++) {
                    buffer.writeShort(Math.max(-32000, Math.min(32000, Math.round(m.echo[k] * 100.0F))));
                }
            }
        }
        buffer.m_130130_(message.flights.length);
        for (Flight f : message.flights) {
            buffer.m_130130_(f.id);
            buffer.writeFloat(f.x);
            buffer.writeFloat(f.y);
            buffer.writeFloat(f.z);
            buffer.writeFloat(f.vx);
            buffer.writeFloat(f.vy);
            buffer.writeFloat(f.vz);
            buffer.writeFloat(f.falls);
            buffer.writeByte(f.lands);
        }
    }

    public static S2CPerceive decode(FriendlyByteBuf buffer) {
        boolean on = buffer.readBoolean();
        Mark[] marks = new Mark[Math.min(MOST, Math.max(0, buffer.m_130242_()))];
        for (int i = 0; i < marks.length; i++) {
            int id = buffer.m_130242_();
            int flags = buffer.readByte();
            boolean strike = (flags & STRIKE) != 0;
            int lands = strike ? buffer.readByte() : 0;
            float reach = strike ? (buffer.readByte() & 255) / 4.0F : 0.0F;
            float[] echo = null;
            if ((flags & ECHO) != 0) {
                echo = new float[6];
                for (int k = 0; k < 6; k++) {
                    echo[k] = buffer.readShort() / 100.0F;
                }
            }
            marks[i] = new Mark(id, flags, lands, reach, echo);
        }
        Flight[] flights = new Flight[Math.min(MOST, Math.max(0, buffer.m_130242_()))];
        for (int i = 0; i < flights.length; i++) {
            flights[i] = new Flight(buffer.m_130242_(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readByte());
        }
        return new S2CPerceive(on, marks, flights);
    }

    public static void handle(S2CPerceive message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.haki.Foreseen.accept(message)));
        context.setPacketHandled(true);
    }
}
