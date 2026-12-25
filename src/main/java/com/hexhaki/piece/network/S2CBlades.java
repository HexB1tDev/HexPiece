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

import com.hexhaki.piece.sword.BladeMastery;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * 6.7.4: every blade's experience as the player has it (server/BladeServer.sync), by the blade's ordinal. Kept as
 * sword/BladeMastery.latest: plain data, no client class named; the handler runs on the client's thread.
 */
public record S2CBlades(int[] xp) {
    /** The most blades sent. */
    static final int MOST = 256;

    public static void encode(S2CBlades m, FriendlyByteBuf buf) {
        int n = Math.min(MOST, m.xp.length);
        buf.writeShort(n);
        for (int i = 0; i < n; i++) {
            buf.writeInt(m.xp[i]);
        }
    }

    public static S2CBlades decode(FriendlyByteBuf buf) {
        int n = Math.max(0, Math.min(MOST, buf.readShort()));
        int[] xp = new int[n];
        for (int i = 0; i < n; i++) {
            xp[i] = Math.max(0, buf.readInt());
        }
        return new S2CBlades(xp);
    }

    public static void handle(S2CBlades m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> BladeMastery.latest = m.xp().clone());
        context.setPacketHandled(true);
    }
}
