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

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.9.5: the server puts a player on a ship's deck (fleet/FleetServer: back from a station, logged in aboard): where, in the ship's own
 * frame. Her client puts her there on its own view of that ship (once it knows her), holding her still until then, so she never falls
 * through a deck the client has not seen yet nor lands a few blocks off it (the server's frame is ahead of the client's). 5.0.1:
 * {@code bed}: she lies there asleep (her client keeps her there till she wakes).
 */
public record S2CFleetPlace(UUID ship, double x, double y, double z, float yaw, boolean bed) {
    /** 5.4.9: no ship: a place still waited for is let go (server/ShipBoard brings the player back when their ship never came). */
    public static final UUID NONE = new UUID(0L, 0L);

    public S2CFleetPlace(UUID ship, double x, double y, double z, float yaw) {
        this(ship, x, y, z, yaw, false);
    }

    public static void encode(S2CFleetPlace m, FriendlyByteBuf b) {
        b.m_130077_(m.ship);
        b.writeDouble(m.x);
        b.writeDouble(m.y);
        b.writeDouble(m.z);
        b.writeFloat(m.yaw);
        b.writeBoolean(m.bed);
    }

    public static S2CFleetPlace decode(FriendlyByteBuf b) {
        return new S2CFleetPlace(b.m_130259_(), b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat(), b.readBoolean());
    }

    public static void handle(S2CFleetPlace message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.fleet.FleetClient.place(message)));
        context.setPacketHandled(true);
    }
}
