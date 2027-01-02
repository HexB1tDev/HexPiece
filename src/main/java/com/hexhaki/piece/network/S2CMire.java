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

/** How deep everyone in one Black Hole has sunk (server/YamiMire to client/yami/MireFx): 0 let go, {@link #FULL} to the top of the head, {@link #UNDER} gone under. */
public record S2CMire(int[] bodies, int[] depths) {
    public static final int FULL = 100;
    public static final int UNDER = 101;
    private static final int MOST = 256;

    public static void encode(S2CMire m, FriendlyByteBuf buf) {
        int n = Math.min(MOST, m.bodies.length);
        buf.m_130130_(n);
        for (int i = 0; i < n; i++) {
            buf.m_130130_(m.bodies[i]);
            buf.writeByte(m.depths[i]);
        }
    }

    public static S2CMire decode(FriendlyByteBuf buf) {
        int n = Math.max(0, Math.min(MOST, buf.m_130242_()));
        int[] bodies = new int[n];
        int[] depths = new int[n];
        for (int i = 0; i < n; i++) {
            bodies[i] = buf.m_130242_();
            depths[i] = buf.readByte();
        }
        return new S2CMire(bodies, depths);
    }

    public static void handle(S2CMire m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.yami.MireFx.told(m)));
        context.setPacketHandled(true);
    }
}
