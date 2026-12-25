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

import com.hexhaki.piece.treasure.FruitLedger;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * 5.4.4 (the owner: "1 devil fruit per world ... There's only 1 of each"): the world's ledger of its devil fruits (treasure/FruitLedger's
 * lines: a fruit's key and its state, token, eater, X), all of it, to a player as they join and to everyone after every change
 * (server/TreasureServer). The client keeps it as FruitLedger.SEEN: a bite of a fruit that is not the world's one is refused on its side
 * too, so it never starts; a fruit's tooltip says whether it is the world's one.
 */
public record S2CLedger(Map<String, String> lines) {
    /** The most fruits sent (the ledger has a few dozen). */
    static final int MOST = 256;

    public static void encode(S2CLedger m, FriendlyByteBuf buffer) {
        int count = Math.min(MOST, m.lines.size());
        buffer.writeShort(count);
        int k = 0;
        for (Map.Entry<String, String> e : m.lines.entrySet()) {
            if (k++ == count) {
                break;
            }
            S2CSeaTalk.text(buffer, e.getKey());
            S2CSeaTalk.text(buffer, e.getValue());
        }
    }

    public static S2CLedger decode(FriendlyByteBuf buffer) {
        int count = Math.max(0, Math.min(MOST, buffer.readShort()));
        Map<String, String> lines = new TreeMap<>();
        for (int i = 0; i < count; i++) {
            String key = S2CSeaTalk.text(buffer);
            lines.put(key, S2CSeaTalk.text(buffer));
        }
        return new S2CLedger(lines);
    }

    /** Kept as the client's copy (plain data: no client class is named, the handler runs on the client's thread). */
    public static void handle(S2CLedger message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> FruitLedger.SEEN.replace(message.lines()));
        context.setPacketHandled(true);
    }
}
