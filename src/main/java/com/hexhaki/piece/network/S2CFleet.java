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

import com.hexhaki.piece.fleet.FleetPlayback;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.9.5: a ship of the fleet, every server tick, to everyone who sees her (fleet/FleetServer): her frame, her way, her sails and
 * anchor, her rudder, who stands at her stations, how her guns are laid and which fired, and everyone aboard in her own frame (their
 * place and look): each client plays her from these (fleet/FleetPlayback) and puts her people on her deck where they are on it.
 */
public record S2CFleet(int ship, FleetPlayback.State state) {
    public static void encode(S2CFleet m, FriendlyByteBuf b) {
        FleetPlayback.State s = m.state;
        b.writeInt(m.ship);
        b.writeLong(s.tick());
        b.writeDouble(s.x());
        b.writeDouble(s.y());
        b.writeDouble(s.z());
        b.writeDouble(s.yaw());
        b.writeFloat(s.speed());
        b.writeFloat(s.yawRate());
        b.writeByte(s.sails());
        b.writeBoolean(s.anchored());
        b.writeFloat(s.rudder());
        b.writeShort(s.stations().length); // 5.1.8: her seats too (a flagship's can pass 64)
        for (int r : s.stations()) {
            b.writeInt(r);
        }
        b.writeByte(s.gunYaw().length);
        for (int g = 0; g < s.gunYaw().length; g++) {
            b.writeFloat(s.gunYaw()[g]);
            b.writeFloat(s.gunPitch()[g]);
        }
        b.writeByte(s.shots().length);
        for (int g : s.shots()) {
            b.writeByte(g);
        }
        b.writeFloat(s.hull());
        b.writeShort(s.sinking());
        b.writeByte(Math.min(127, s.hits()));
        b.writeShort(s.riders().length);
        for (FleetPlayback.Rider r : s.riders()) {
            b.writeInt(r.id());
            b.writeFloat(r.x());
            b.writeFloat(r.y());
            b.writeFloat(r.z());
            b.writeFloat(r.yaw());
            b.writeFloat(r.head());
            b.writeFloat(r.body());
            b.writeFloat(r.pitch());
        }
    }

    public static S2CFleet decode(FriendlyByteBuf b) {
        int ship = b.readInt();
        long tick = b.readLong();
        double x = b.readDouble();
        double y = b.readDouble();
        double z = b.readDouble();
        double yaw = b.readDouble();
        float speed = b.readFloat();
        float yawRate = b.readFloat();
        byte sails = b.readByte();
        boolean anchored = b.readBoolean();
        float rudder = b.readFloat();
        int[] stations = new int[b.readShort() & 0xFFFF];
        if (stations.length > 1024) {
            throw new IllegalArgumentException("A ship's state with " + stations.length + " stations");
        }
        for (int i = 0; i < stations.length; i++) {
            stations[i] = b.readInt();
        }
        int guns = Math.max(0, Math.min(64, b.readByte()));
        float[] gunYaw = new float[guns];
        float[] gunPitch = new float[guns];
        for (int g = 0; g < guns; g++) {
            gunYaw[g] = b.readFloat();
            gunPitch[g] = b.readFloat();
        }
        int[] shots = new int[Math.max(0, Math.min(64, b.readByte()))];
        for (int i = 0; i < shots.length; i++) {
            shots[i] = b.readByte();
        }
        float hull = b.readFloat();
        int sinking = b.readShort();
        int hits = b.readByte();
        FleetPlayback.Rider[] riders = new FleetPlayback.Rider[Math.max(0, Math.min(512, b.readShort()))];
        for (int i = 0; i < riders.length; i++) {
            riders[i] = new FleetPlayback.Rider(b.readInt(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(),
                b.readFloat(), b.readFloat());
        }
        return new S2CFleet(ship, new FleetPlayback.State(tick, x, y, z, yaw, speed, yawRate, sails, anchored, rudder, stations, gunYaw,
            gunPitch, shots, riders, hull, sinking, hits));
    }

    public static void handle(S2CFleet message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.fleet.FleetClient.state(message)));
        context.setPacketHandled(true);
    }
}
