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

import com.hexhaki.piece.hexes.Account;
import com.hexhaki.piece.hexes.MyHexes;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * A player's own Hexes (server/HexServer.sync): their purse, their bank, the world's day, the last lines of their
 * statement, and whether this copy comes with a login. Kept as
 * hexes/MyHexes: plain data, the handler runs on the client's thread.
 */
public record S2CHexes(long purse, long bank, int day, List<Account.Line> lines, boolean login) {
    static void number(FriendlyByteBuf buf, long v) {
        buf.writeInt((int) (v >>> 32));
        buf.writeInt((int) v);
    }

    static long number(FriendlyByteBuf buf) {
        long high = buf.readInt();
        return high << 32 | buf.readInt() & 0xFFFFFFFFL;
    }

    public static void encode(S2CHexes m, FriendlyByteBuf buf) {
        number(buf, m.purse);
        number(buf, m.bank);
        buf.writeInt(m.day);
        int n = Math.min(Account.LINES, m.lines.size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            Account.Line l = m.lines.get(i);
            number(buf, l.amount());
            buf.writeInt(l.day());
            S2CShipwright.str(buf, l.why());
        }
        buf.writeBoolean(m.login);
    }

    public static S2CHexes decode(FriendlyByteBuf buf) {
        long purse = number(buf);
        long bank = number(buf);
        int day = buf.readInt();
        int n = Math.max(0, Math.min(Account.LINES, buf.readByte()));
        List<Account.Line> lines = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            long amount = number(buf);
            int on = buf.readInt();
            lines.add(new Account.Line(amount, S2CShipwright.str(buf), on));
        }
        return new S2CHexes(purse, bank, day, lines, buf.readBoolean());
    }

    public static void handle(S2CHexes m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> MyHexes.set(m.purse(), m.bank(), m.day(), m.lines(), m.login()));
        context.setPacketHandled(true);
    }
}
