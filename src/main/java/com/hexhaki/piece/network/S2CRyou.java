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

import com.hexhaki.piece.client.haki.RyouColors;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * 2.1.3: a player's Ryou glow colour (ARGB; 0 none yet) for every client that sees them: sent when it is given, at login, respawn and
 * a change of dimension, and to everyone who starts seeing them. Every Ryou effect of that player is drawn in it.
 */
public record S2CRyou(int entity, int color, int aura) {
    /** 3.6.0: {@code color} is the Haki colour's rim (the lightning, the slashes), {@code aura} the Ryou colour's band (0: as color). */
    public static void encode(S2CRyou message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.entity);
        buffer.writeInt(message.color);
        buffer.writeInt(message.aura);
    }

    public static S2CRyou decode(FriendlyByteBuf buffer) {
        return new S2CRyou(buffer.readInt(), buffer.readInt(), buffer.readInt());
    }

    public static void handle(S2CRyou message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> RyouColors.accept(message)));
        context.setPacketHandled(true);
    }
}
