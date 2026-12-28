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

import com.hexhaki.piece.client.find.FindFx;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * One of the sea's small finds at work (server/FindsServer, client/find/FindFx): the Seastone Cuffs on the body {@code id} for {@code amount} ticks, or a
 * blow of {@code amount} going into an Impact Dial at (x, y, z), or out of it along (ax, ay, az).
 */
public record S2CFind(int kind, int id, double x, double y, double z, float ax, float ay, float az, float amount, int seed) {
    public static final int BOUND = 0;
    public static final int SWALLOW = 1;
    public static final int BLAST = 2;

    public static S2CFind bound(LivingEntity body, int ticks) {
        return new S2CFind(BOUND, body.m_19879_(), 0.0, 0.0, 0.0, 0.0F, 0.0F, 0.0F, ticks, 0);
    }

    public static S2CFind swallow(LivingEntity by, Vec3 at, Vec3 way, float blow, int seed) {
        return new S2CFind(SWALLOW, by.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) way.f_82479_, (float) way.f_82480_, (float) way.f_82481_, blow, seed);
    }

    public static S2CFind blast(LivingEntity by, Vec3 at, Vec3 way, float blow, int seed) {
        return new S2CFind(BLAST, by.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) way.f_82479_, (float) way.f_82480_, (float) way.f_82481_, blow, seed);
    }

    public static void encode(S2CFind m, FriendlyByteBuf buf) {
        buf.writeByte(m.kind);
        buf.writeInt(m.id);
        buf.writeDouble(m.x);
        buf.writeDouble(m.y);
        buf.writeDouble(m.z);
        buf.writeFloat(m.ax);
        buf.writeFloat(m.ay);
        buf.writeFloat(m.az);
        buf.writeFloat(m.amount);
        buf.writeInt(m.seed);
    }

    public static S2CFind decode(FriendlyByteBuf buf) {
        return new S2CFind(buf.readByte(), buf.readInt(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
            buf.readFloat(), buf.readInt());
    }

    public static void handle(S2CFind m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> FindFx.told(m)));
        context.setPacketHandled(true);
    }
}
