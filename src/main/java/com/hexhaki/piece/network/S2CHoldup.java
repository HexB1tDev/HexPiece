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

/**
 * To the player with the gun alone (server/HoldupServer to client/gun/HoldupFx): whom they hold up ({@code npc}, an entity's id; -1: it is
 * over), their name, what they say, and what can be said to them (mind/Holdup.Word's ordinals, in the keys' order).
 */
public record S2CHoldup(int npc, String name, String said, byte[] words) {
    public static void encode(S2CHoldup m, FriendlyByteBuf buf) {
        buf.writeInt(m.npc);
        S2CSeaTalk.text(buf, m.name);
        S2CSeaTalk.text(buf, m.said);
        buf.writeByte(m.words.length);
        for (byte word : m.words) {
            buf.writeByte(word);
        }
    }

    public static S2CHoldup decode(FriendlyByteBuf buf) {
        int npc = buf.readInt();
        String name = S2CSeaTalk.text(buf);
        String said = S2CSeaTalk.text(buf);
        byte[] words = new byte[Math.max(0, Math.min(8, buf.readByte()))];
        for (int i = 0; i < words.length; i++) {
            words[i] = buf.readByte();
        }
        return new S2CHoldup(npc, name, said, words);
    }

    public static void handle(S2CHoldup m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.gun.HoldupFx.accept(m)));
        context.setPacketHandled(true);
    }
}
