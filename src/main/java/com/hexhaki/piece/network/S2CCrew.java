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

import com.hexhaki.piece.fleet.ShipLook;
import com.hexhaki.piece.ui.CrewView;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

/**
 * 5.5.5: a player's crew as their log's Crew page shows it (server/CrewServer.sync): their crew (its id, name, side, their place, its
 * members with their places and whether they are on the server, its banner), their standing invitations (with the ticks each has
 * left), and the players they may invite (only for a captain or an officer, on a refresh). Kept as CrewView.LATEST: plain data, no
 * client class named; the handler runs on the client's thread.
 */
public record S2CCrew(CrewView.Data data) {
    /** The most of each list sent (a crew holds 24; invitations and candidates are fewer). */
    static final int MOST = 32;

    public static void encode(S2CCrew m, FriendlyByteBuf buf) {
        CrewView.Data d = m.data;
        S2CSeaTalk.text(buf, d.me());
        S2CSeaTalk.text(buf, d.id());
        S2CSeaTalk.text(buf, d.name());
        buf.writeByte(d.side());
        buf.writeByte(d.mySide());
        buf.writeByte(d.myRole());
        int n = Math.min(MOST, d.members().size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            CrewView.Member x = d.members().get(i);
            S2CSeaTalk.text(buf, x.id());
            S2CSeaTalk.text(buf, x.name());
            buf.writeByte(x.role());
            buf.writeBoolean(x.online());
        }
        n = Math.min(MOST, d.invites().size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            CrewView.Invite x = d.invites().get(i);
            S2CSeaTalk.text(buf, x.crew());
            S2CSeaTalk.text(buf, x.crewName());
            S2CSeaTalk.text(buf, x.from());
            buf.writeInt(Math.max(0, x.left()));
        }
        n = Math.min(MOST, d.candidates().size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            CrewView.Candidate x = d.candidates().get(i);
            S2CSeaTalk.text(buf, x.id());
            S2CSeaTalk.text(buf, x.name());
            buf.writeInt(x.distance());
            buf.writeBoolean(x.invited());
        }
        buf.writeBoolean(d.banner() != null);
        if (d.banner() != null) {
            for (int i = 0; i < ShipLook.FLAG_W * ShipLook.FLAG_H; i++) {
                buf.writeByte(i < d.banner().length ? d.banner()[i] : 0);
            }
        }
    }

    public static S2CCrew decode(FriendlyByteBuf buf) {
        String me = S2CSeaTalk.text(buf);
        String id = S2CSeaTalk.text(buf);
        String name = S2CSeaTalk.text(buf);
        int side = buf.readByte();
        int mySide = buf.readByte();
        int myRole = buf.readByte();
        int n = Math.max(0, Math.min(MOST, buf.readByte()));
        List<CrewView.Member> members = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String who = S2CSeaTalk.text(buf);
            String called = S2CSeaTalk.text(buf);
            int role = buf.readByte();
            members.add(new CrewView.Member(who, called, role, buf.readBoolean()));
        }
        n = Math.max(0, Math.min(MOST, buf.readByte()));
        List<CrewView.Invite> invites = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String crew = S2CSeaTalk.text(buf);
            String crewName = S2CSeaTalk.text(buf);
            String from = S2CSeaTalk.text(buf);
            invites.add(new CrewView.Invite(crew, crewName, from, buf.readInt()));
        }
        n = Math.max(0, Math.min(MOST, buf.readByte()));
        List<CrewView.Candidate> candidates = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String who = S2CSeaTalk.text(buf);
            String called = S2CSeaTalk.text(buf);
            int distance = buf.readInt();
            candidates.add(new CrewView.Candidate(who, called, distance, buf.readBoolean()));
        }
        byte[] banner = null;
        if (buf.readBoolean()) {
            banner = new byte[ShipLook.FLAG_W * ShipLook.FLAG_H];
            for (int i = 0; i < banner.length; i++) {
                banner[i] = buf.readByte();
            }
        }
        return new S2CCrew(new CrewView.Data(me, id, name, side, mySide, myRole, members, invites, candidates, banner));
    }

    public static void handle(S2CCrew message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> CrewView.received(message.data(), System.currentTimeMillis()));
        context.setPacketHandled(true);
    }
}
