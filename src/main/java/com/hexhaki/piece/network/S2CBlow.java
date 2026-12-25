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
 * 6.0.6: a fighting style's blow was felt (server/Blows): who threw it ({@code user}), whom it struck ({@code target}), how heavy it
 * was (a {@code style/Hit.Weight} ordinal) and which way it drove (level, {@code dx}, {@code dz}). Every client near draws the striker's
 * clip held on contact and the struck body thrown back (client/fx/BlowFx).
 */
public record S2CBlow(int user, int target, int weight, float dx, float dz) {
    public static void encode(S2CBlow m, FriendlyByteBuf buf) {
        buf.writeInt(m.user);
        buf.writeInt(m.target);
        buf.writeByte(m.weight);
        buf.writeFloat(m.dx);
        buf.writeFloat(m.dz);
    }

    public static S2CBlow decode(FriendlyByteBuf buf) {
        return new S2CBlow(buf.readInt(), buf.readInt(), buf.readByte(), buf.readFloat(), buf.readFloat());
    }

    public static void handle(S2CBlow m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.fx.BlowFx.felt(m)));
        context.setPacketHandled(true);
    }
}
