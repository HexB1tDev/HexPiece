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
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * 4.9.5: a player's word to a ship (client/fleet/FleetClient -> fleet/FleetServer.act): {@code action} STATION (take station
 * {@code index}: 0 the helm, then her guns), FIRE (the gun she stands at), ANCHOR (let go or weigh, at the helm), REPAIR (4.9.9: a plank
 * in hand mends her hull, aboard her).
 */
public record C2SFleet(int action, int ship, int index) {
    public static final int STATION = 0;
    public static final int FIRE = 1;
    public static final int ANCHOR = 2;
    /** 4.9.9: mend her hull with the wooden planks in hand (sneaking, aboard). */
    public static final int REPAIR = 3;
    /** 5.0.1: lie down in bed {@code index} of hers (as on land: to sleep at night, to rest by day). */
    public static final int SLEEP = 4;
    /** 5.0.4: open her installed cargo chest at outfit slot {@code index}. */
    public static final int CHEST = 5;
    /** 5.1.8: load a cannonball from one's hands into her gun at station {@code index} (fleet/Gunnery). */
    public static final int LOAD = 6;
    /** Up from a bed, a ship's or any other, one rests in by day (server/RestServer). */
    public static final int RISE = 7;

    public static void encode(C2SFleet m, FriendlyByteBuf b) {
        b.writeByte(m.action);
        b.writeInt(m.ship);
        b.writeByte(m.index);
    }

    public static C2SFleet decode(FriendlyByteBuf b) {
        return new C2SFleet(b.readByte(), b.readInt(), b.readByte());
    }

    public static void handle(C2SFleet message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.fleet.FleetServer.act(sender, message));
        }
        context.setPacketHandled(true);
    }
}
