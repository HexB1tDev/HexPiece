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

import com.hexhaki.piece.ui.QuestsView;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * The owner's Progression list, phase 2: a player's quests as their log's Quests page and their HUD show them (server/Quests.sync): each
 * quest's id, its objectives' counts, whether it is done, open and tracked; the ticks until the dailies' next rotation and the player's
 * level (a daily's XP grows with it). Kept as QuestsView.latest: plain data, no client class named; the handler runs on the client's
 * thread.
 */
public record S2CQuests(List<QuestsView.Line> lines, long dailyLeft, long weekLeft, int level, List<String> titles, String title, Near near) {
    /** The nearest quest board: its town's name ("": none is known) and where. */
    public record Near(String name, int x, int z) {
        public static final Near NONE = new Near("", 0, 0);
    }

    /** The most titles sent. */
    static final int TITLES = 120;
    /** The most quests sent, and objectives a quest. */
    static final int MOST = 1024;
    static final int OBJECTIVES = 16;

    public static void encode(S2CQuests m, FriendlyByteBuf buf) {
        int n = Math.min(MOST, m.lines.size());
        buf.writeShort(n);
        for (int i = 0; i < n; i++) {
            QuestsView.Line l = m.lines.get(i);
            S2CSeaTalk.text(buf, l.id());
            int k = Math.min(OBJECTIVES, l.counts().length);
            buf.writeByte(k);
            for (int j = 0; j < k; j++) {
                buf.writeInt(l.counts()[j]);
            }
            buf.writeByte((l.done() ? 1 : 0) | (l.open() ? 2 : 0) | (l.tracked() ? 4 : 0) | (l.ready() ? 8 : 0));
        }
        buf.writeInt((int) Math.max(0, Math.min(Integer.MAX_VALUE, m.dailyLeft)));
        buf.writeInt((int) Math.max(0, Math.min(Integer.MAX_VALUE, m.weekLeft)));
        buf.writeInt(m.level);
        int t = Math.min(TITLES, m.titles.size());
        buf.writeByte(t);
        for (int i = 0; i < t; i++) {
            S2CSeaTalk.text(buf, m.titles.get(i));
        }
        S2CSeaTalk.text(buf, m.title);
        S2CSeaTalk.text(buf, m.near.name());
        buf.writeInt(m.near.x());
        buf.writeInt(m.near.z());
    }

    public static S2CQuests decode(FriendlyByteBuf buf) {
        int n = Math.max(0, Math.min(MOST, buf.readShort()));
        List<QuestsView.Line> lines = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            String id = S2CSeaTalk.text(buf);
            int k = Math.max(0, Math.min(OBJECTIVES, buf.readByte()));
            int[] counts = new int[k];
            for (int j = 0; j < k; j++) {
                counts[j] = buf.readInt();
            }
            int flags = buf.readByte();
            lines.add(new QuestsView.Line(id, counts, (flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0, (flags & 8) != 0));
        }
        long left = buf.readInt();
        long week = buf.readInt();
        int level = buf.readInt();
        int t = Math.max(0, Math.min(TITLES, buf.readByte()));
        List<String> titles = new ArrayList<>(t);
        for (int i = 0; i < t; i++) {
            titles.add(S2CSeaTalk.text(buf));
        }
        String title = S2CSeaTalk.text(buf);
        return new S2CQuests(lines, left, week, level, titles, title, new Near(S2CSeaTalk.text(buf), buf.readInt(), buf.readInt()));
    }

    public static void handle(S2CQuests m, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> {
            QuestsView.received(m.lines(), m.dailyLeft(), m.weekLeft(), m.level(), System.currentTimeMillis());
            QuestsView.titles(m.titles(), m.title());
            QuestsView.near = m.near();
        });
        context.setPacketHandled(true);
    }
}
