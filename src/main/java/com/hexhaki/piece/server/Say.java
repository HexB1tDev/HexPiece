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
        p.m_5661_(Component.m_237113_(text), true);
    }
}
