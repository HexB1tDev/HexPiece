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
 * 4.1.9: a page of a talk with a pirate, a marine or a civilian (npc/SeaTalk; HexGhoul's S2CNpcTalk made HexPiece's): who is talking
 * (its entity id, name, title, temper, which speaker it is and its look, for its face), its trust in the player and whether it sails
 * with them (4.2.0: and its tag, and which page it is, 0 the talk's own, 1 the topics, 2 a child's lessons; "YOUR SPOUSE", "EXPECTING", "" for none), what it says, and the answers (npc/SeaTalk.Choice ordinals, each with its words, "" for the answer's own). A page with no
 * answers ends the talk. Opens the talk screen, or turns its page.
 */
public record S2CSeaTalk(int npc, String name, String title, String temper, int speaker, int look, int regard, boolean ally, boolean partner, String tag,
                         int page, String line, String subject, int mood, int creed, int[] choices, String[] labels, int[] stands) {
    /** Longest text sent (characters) and the most answers on a page. */
    static final int MAX_TEXT = 1024;
    public static final int MOST = 12;

    /** The talk with {@code npc} over. */
    public static S2CSeaTalk over(int npc) {
        return new S2CSeaTalk(npc, "", "", "", 0, 0, 0, false, false, "", 0, "", "", -1, -1, new int[0], new String[0], new int[0]);
    }

    /** What answer {@code i} stands for (npc/Dialogue.Word), -1 for nothing. */
    public int stands(int i) {
        return i < this.stands.length ? this.stands[i] : -1;
    }

    public String label(int i) {
        return i < this.labels.length && this.labels[i] != null ? this.labels[i] : "";
    }

    public static void encode(S2CSeaTalk m, FriendlyByteBuf buffer) {
        buffer.writeInt(m.npc);
        text(buffer, m.name);
        text(buffer, m.title);
        text(buffer, m.temper);
        buffer.writeByte(m.speaker);
        buffer.writeInt(m.look); // (there are more looks than a byte counts)
        buffer.writeInt(m.regard);
        buffer.writeBoolean(m.ally);
        buffer.writeBoolean(m.partner);
        text(buffer, m.tag);
        buffer.writeByte(m.page);
        text(buffer, m.line);
        text(buffer, m.subject);
        buffer.writeByte(m.mood);
        buffer.writeByte(m.creed);
        int count = Math.min(m.choices.length, MOST);
        buffer.writeByte(count);
        for (int i = 0; i < count; i++) {
            buffer.writeByte(m.choices[i]);
            text(buffer, m.label(i));
            buffer.writeByte(m.stands(i));
        }
    }

    public static S2CSeaTalk decode(FriendlyByteBuf buffer) {
        int npc = buffer.readInt();
        String name = text(buffer);
        String title = text(buffer);
        String temper = text(buffer);
        int speaker = buffer.readByte();
        int look = buffer.readInt();
        int regard = buffer.readInt();
        boolean ally = buffer.readBoolean();
        boolean partner = buffer.readBoolean();
        String tag = text(buffer);
        int page = buffer.readByte();
        String line = text(buffer);
        String subject = text(buffer);
        int mood = buffer.readByte();
        int creed = buffer.readByte();
        int count = Math.max(0, Math.min(MOST, buffer.readByte()));
        int[] choices = new int[count];
        String[] labels = new String[count];
        int[] stands = new int[count];
        for (int i = 0; i < count; i++) {
            choices[i] = buffer.readByte();
            labels[i] = text(buffer);
            stands[i] = buffer.readByte();
        }
        return new S2CSeaTalk(npc, name, title, temper, speaker, look, regard, ally, partner, tag, page, line, subject, mood, creed, choices, labels, stands);
    }

    static void text(FriendlyByteBuf buffer, String text) {
        String t = text == null ? "" : text.length() > MAX_TEXT ? text.substring(0, MAX_TEXT) : text;
        buffer.writeShort(t.length());
        for (int i = 0; i < t.length(); i++) {
            buffer.writeShort(t.charAt(i));
        }
    }

    static String text(FriendlyByteBuf buffer) {
        int n = Math.max(0, Math.min(MAX_TEXT, buffer.readShort()));
        StringBuilder out = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            out.append((char) buffer.readShort());
        }
        return out.toString();
    }

    public static void handle(S2CSeaTalk message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        PieceNetwork.work(context, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.npc.SeaTalkScreen.told(message)));
        context.setPacketHandled(true);
    }
}
