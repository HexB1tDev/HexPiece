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

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** What is written in a vault, to be read: its door's riddles, the relics in it and the places known to hold one, or the words in a chamber; or its clock. */
public record S2CVault(int kind, int look, int bits, int asks, List<String> lines, List<Home> homes) {
    public static final int SEAL = 0;
    public static final int WORDS = 1;
    /** Its clock: {@code asks} is the time left in it (ticks; 0: none runs). */
    public static final int CLOCK = 2;
    private static final int MOST = 32;

    /** A place the reader has found where relic {@code relic} lies: its kind, where, its island, whether the relic is there. */
    public record Home(int relic, int find, int x, int z, long island, boolean there) {
    }

    public static void encode(S2CVault m, FriendlyByteBuf buf) {
        buf.writeByte(m.kind);
        buf.writeByte(m.look);
        buf.writeByte(m.bits);
        buf.writeInt(m.asks);
        buf.writeByte(Math.min(MOST, m.lines.size()));
        for (int i = 0; i < Math.min(MOST, m.lines.size()); i++) {
            S2CShipwright.str(buf, m.lines.get(i));
        }
        buf.writeByte(Math.min(MOST, m.homes.size()));
        for (int i = 0; i < Math.min(MOST, m.homes.size()); i++) {
            Home h = m.homes.get(i);
            buf.writeByte(h.relic);
            buf.writeByte(h.find);
            buf.writeInt(h.x);
            buf.writeInt(h.z);
            S2CHexes.number(buf, h.island);
            buf.writeBoolean(h.there);
        }
    }

    public static S2CVault decode(FriendlyByteBuf buf) {
        int kind = buf.readByte();
        int look = Math.max(0, Math.min(2, buf.readByte()));
        int bits = buf.readByte();
        int asks = Math.max(0, Math.min(kind == CLOCK ? (int) com.hexhaki.piece.vault.VaultState.TIME : 215, buf.readInt()));
        int n = Math.max(0, Math.min(MOST, buf.readByte()));
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            lines.add(S2CShipwright.str(buf));
        }
        int k = Math.max(0, Math.min(MOST, buf.readByte()));
        List<Home> homes = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            homes.add(new Home(buf.readByte(), buf.readByte(), buf.readInt(), buf.readInt(), S2CHexes.number(buf), buf.readBoolean()));
        }
        return new S2CVault(kind, look, bits, asks, lines, homes);
    }

    public static void handle(S2CVault m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        if (m.kind() == CLOCK) {
            PieceNetwork.work(context, () -> com.hexhaki.piece.ui.VaultClockView.told(m.look(), m.asks(), System.currentTimeMillis()));
            context.setPacketHandled(true);
            return;
        }
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.vault.VaultScreen.open(m)));
        context.setPacketHandled(true);
    }
}
