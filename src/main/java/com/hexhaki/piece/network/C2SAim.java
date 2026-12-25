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

import com.hexhaki.piece.server.AimServer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** From whoever teaches (client/gun/AimFx to server/AimServer): what they touched, "now" with the sight at (x, y), or that no breath is left. */
public record C2SAim(int what, float x, float y) {
    /** x: which part of the stance (aim/Lesson.Fault, by its ordinal). */
    public static final int TOUCH = 0;
    public static final int FIRE = 1;
    public static final int SPENT = 2;

    public static void encode(C2SAim m, FriendlyByteBuf buf) {
        buf.writeByte(m.what);
        buf.writeFloat(m.x);
        buf.writeFloat(m.y);
    }

    public static C2SAim decode(FriendlyByteBuf buf) {
        return new C2SAim(buf.readByte(), buf.readFloat(), buf.readFloat());
    }

    public static void handle(C2SAim m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            switch (m.what) {
                case TOUCH -> AimServer.touched(player, (int) m.x);
                case FIRE -> AimServer.fires(player, m.x, m.y);
                case SPENT -> AimServer.spent(player);
                default -> {
                }
            }
        });
        context.setPacketHandled(true);
    }
}
