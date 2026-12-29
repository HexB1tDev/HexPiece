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

import com.hexhaki.piece.quest.Board;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * A town's quest board as its reader sees it (client/BoardScreen): whether they have just touched it (or it is only read anew, for whoever
 * has it open still), the town's name, its papers and what each is to them, how many jobs and contracts they carry, the ticks until there
 * are new jobs and new contracts, and their level.
 */
public record S2CBoard(boolean opens, String town, List<Board.Paper> papers, int carried, long dayLeft, long weekLeft, int level) {
    private static final int MOST = 64;

    public static void encode(S2CBoard m, FriendlyByteBuf buf) {
        buf.writeBoolean(m.opens);
        S2CSeaTalk.text(buf, m.town);
        int n = Math.min(MOST, m.papers.size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            S2CSeaTalk.text(buf, m.papers.get(i).id());
            buf.writeByte(m.papers.get(i).state().ordinal());
        }
        buf.writeByte(Math.min(100, m.carried));
        buf.writeInt((int) Math.max(0, Math.min(Integer.MAX_VALUE, m.dayLeft)));
        buf.writeInt((int) Math.max(0, Math.min(Integer.MAX_VALUE, m.weekLeft)));
        buf.writeInt(m.level);
    }

    public static S2CBoard decode(FriendlyByteBuf buf) {
        boolean opens = buf.readBoolean();
        String town = S2CSeaTalk.text(buf);
        int n = Math.max(0, Math.min(MOST, buf.readByte()));
        List<Board.Paper> papers = new ArrayList<>(n);
        Board.State[] states = Board.State.values();
        for (int i = 0; i < n; i++) {
            Board.Paper paper = new Board.Paper(S2CSeaTalk.text(buf), states[Math.floorMod(buf.readByte(), states.length)]);
            if (paper.quest() != null) {
                papers.add(paper);
            }
        }
        return new S2CBoard(opens, town, papers, Math.max(0, buf.readByte()), buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void handle(S2CBoard m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.BoardScreen.show(m)));
        context.setPacketHandled(true);
    }
}
