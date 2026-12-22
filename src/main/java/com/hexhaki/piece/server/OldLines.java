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
package com.hexhaki.piece.server;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * The original's few lines for the chat, said in the mod's own look (server/Say). patch/PiecePatch (messages) sends every one of them here:
 * a fruit eaten, a second fruit eaten, the Conqueror's Haki awakened; the two that only named keys are said no more (the log tells every
 * key). A line this does not know is said as it is.
 */
public final class OldLines {
    /** Between a fruit's name and its element in the line said when one is eaten. */
    static final String EATEN = " is yours.";

    private OldLines() {
    }

    public static void say(ServerPlayer player, Component line, boolean overlay) {
        String text = line == null ? "" : line.getString();
        String[] told = told(text);
        if (told == null) {
            player.m_5661_(line, overlay);
        } else if (told.length > 0) {
            Say.to(player, "haki".equals(told[0]) ? Say.Look.HAKI : Say.Look.FRUIT, told[1], told[2]);
        }
    }

    /** What is said for the original's {@code text}: {look, title, words}, nothing for a line said no more, null for one not known. */
    static String[] told(String text) {
        if (text.contains("A second Devil Fruit tears")) {
            return new String[] {"fruit", "", "A second Devil Fruit tears the body apart."};
        }
        if (text.contains("Its powers are yours now") || text.contains("to swap to Devil Fruit Mode")) {
            return new String[0];
        }
        if (text.contains("The Nika Fruit awakens")) {
            return new String[] {"fruit", "Nika", "a body of rubber, and something asleep within it"};
        }
        if (text.contains("HAKI AWAKENED")) {
            return new String[] {"haki", text.contains("JOY BOY") ? "Supreme Conqueror's Haki" : "Conqueror's Haki", "awakened"};
        }
        String bare = com.hexhaki.piece.chat.Markup.plain(text); // "The Pika Pika no Mi is yours. (Light)"
        int cut = bare.indexOf(EATEN);
        return cut < 0 || !bare.startsWith("The ") ? null : new String[] {"fruit", bare.substring(4, cut),
            "its power runs in this body \u00a77" + bare.substring(cut + EATEN.length()).trim()};
    }
}
