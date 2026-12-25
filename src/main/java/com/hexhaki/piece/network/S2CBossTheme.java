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
import net.minecraftforge.network.NetworkEvent;

/**
 * Where a legendary boss is and whose theme it plays (boss/ThemeRules): told to everyone it reaches every second while it lives, and once
 * more with {@link com.hexhaki.piece.boss.ThemeRules#NONE} as it dies or goes (client/boss/BossTheme).
 */
public record S2CBossTheme(int boss, int theme, double x, double z) {
    public static void encode(S2CBossTheme m, FriendlyByteBuf buf) {
        buf.writeInt(m.boss);
        buf.writeByte(m.theme);
        buf.writeDouble(m.x);
        buf.writeDouble(m.z);
    }

    public static S2CBossTheme decode(FriendlyByteBuf buf) {
        return new S2CBossTheme(buf.readInt(), buf.readByte(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(S2CBossTheme m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.boss.BossTheme.accept(m)));
        context.setPacketHandled(true);
    }
}
