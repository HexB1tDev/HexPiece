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
 * 5.6.7 (the owner: "the chat messages look like shit, way too spammy and bland"): HexPiece's chat lines in one look: an icon and a
 * bold tag in its colour, a thin bar, the line itself in white with its asides grey ("⚑ Marine Blockade │ Marine ships close round the
 * island."). Said only to whom it concerns (events and bosses to those who were there, never to the whole server); passing news goes
 * to the action bar, never the chat.
 */
public final class Say {
    /** The tags' looks: an icon and a colour code each. */
    public static final String EVENT = "§6§l⚑ ";
    public static final String BOSS = "§c§l☠ ";
    public static final String QUEST = "§e§l✦ ";
    public static final String LEVEL = "§6§l★ ";
    public static final String SEA = "§3§l⚓ ";
    /** 6.7.4: a blade's mastery. */
    public static final String BLADE = "§b§l⚔ ";
    static final String BAR = " §8│ ";

    private Say() {
    }

    /** One line: {@code look} (an icon and colour above), its {@code tag}, then {@code text} (white; "§7" inside it for an aside). */
    public static String line(String look, String tag, String text) {
        return look + tag + "§r" + BAR + "§f" + text;
    }

    /** {@code line} said to {@code p} in the chat. */
    public static void to(ServerPlayer p, String look, String tag, String text) {
        p.m_5661_(Component.m_237113_(line(look, tag, text)), false);
    }

    /** A passing word to {@code p}: the action bar, never the chat. */
    public static void brief(ServerPlayer p, String text) {
    }
}
