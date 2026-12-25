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

import com.hexhaki.piece.fleet.Workshop;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 6.6.3: one player's workshop queue as the server keeps it (server/WorkshopServer), sent at login and whenever a piece is begun, taken
 * out or finished: the shipwright's menu draws it and counts the piece being worked on down between words (client/fleet/WorkshopClient).
 */
public record S2CWorkshop(List<Workshop.Job> jobs) {
    public static void encode(S2CWorkshop m, FriendlyByteBuf buf) {
        int n = Math.min(Workshop.MOST, m.jobs.size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            Workshop.Job j = m.jobs.get(i);
            buf.writeByte(j.kind());
            S2CShipwright.str(buf, j.id());
            buf.writeInt(j.total());
            buf.writeInt(j.left());
        }
    }

    public static S2CWorkshop decode(FriendlyByteBuf buf) {
        int n = Math.max(0, Math.min(Workshop.MOST, buf.readByte()));
        List<Workshop.Job> jobs = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int kind = buf.readByte();
            String id = S2CShipwright.str(buf);
            jobs.add(new Workshop.Job(kind, id, buf.readInt(), buf.readInt()));
        }
        return new S2CWorkshop(jobs);
    }

    public static void handle(S2CWorkshop message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.fleet.WorkshopClient.accept(message.jobs)));
        context.setPacketHandled(true);
    }
}
