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

/**
 * An island's market as one tradesperson ({@code npc}, {@code keeper}) shows it to one player (server/MarketServer): the purse (-1: a
 * creative player, who pays nothing), the coin the town has left, and its goods. A row is a good of market/Goods with its worth here
 * today and how far past its usual stock the town is. One who buys Devil Fruits ({@code fruit}: a noble, or the {@code dealer}) shows those the
 * player carries, each a row with its own name and price.
 */
public record S2CMarket(int npc, String keeper, boolean fruit, boolean dealer, long purse, int coin, String word, List<Row> rows) {
    static final int MOST = 90;

    public record Row(String id, String name, int price, float factor, float over) {
    }

    public static void encode(S2CMarket m, FriendlyByteBuf buf) {
        buf.writeInt(m.npc);
        S2CShipwright.str(buf, m.keeper);
        buf.writeBoolean(m.fruit);
        buf.writeBoolean(m.dealer);
        S2CHexes.number(buf, m.purse);
        buf.writeInt(m.coin);
        S2CShipwright.str(buf, m.word);
        int n = Math.min(MOST, m.rows.size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            Row r = m.rows.get(i);
            S2CShipwright.str(buf, r.id);
            S2CShipwright.str(buf, r.name);
            buf.writeInt(r.price);
            buf.writeFloat(r.factor);
            buf.writeFloat(r.over);
        }
    }

    public static S2CMarket decode(FriendlyByteBuf buf) {
        int npc = buf.readInt();
        String keeper = S2CShipwright.str(buf);
        boolean fruit = buf.readBoolean();
        boolean dealer = buf.readBoolean();
        long purse = S2CHexes.number(buf);
        int coin = buf.readInt();
        String word = S2CShipwright.str(buf);
        int n = Math.max(0, Math.min(MOST, buf.readByte()));
        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            rows.add(new Row(S2CShipwright.str(buf), S2CShipwright.str(buf), buf.readInt(), buf.readFloat(), buf.readFloat()));
        }
        return new S2CMarket(npc, keeper, fruit, dealer, purse, coin, word, rows);
    }

    public static void handle(S2CMarket message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> com.hexhaki.piece.client.market.MarketScreen.accept(message)));
        context.setPacketHandled(true);
    }
}
