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
package com.hexhaki.piece.progress;

/**
 * The levels on the client: its copy of its own player's level, XP, spent points and bought moves, as the server last sent them
 * (network/S2CProgress; plain data, no client class: the log's pages, the health bar's level, the fruit moves' locks read it).
 */
public final class Mine {
    public static volatile int level = 1;
    public static volatile long xp;
    public static volatile int[] spent = new int[Attribute.values().length];

    /** The attribute every new point goes into on its own (its ordinal, -1 none). */
    public static volatile int focus = -1;
    /** Counts the copies that came with a login: the XP they bring was not just earned (client/XpHud). */
    public static volatile int logins;

    /** The key of the fruit its own player has ("" none), and the moves of it bought (FruitShop's ids). */
    public static volatile String fruit = "";
    public static volatile java.util.Set<String> moves = java.util.Set.of();

    private Mine() {
    }

    public static void set(int level, long xp, int[] spent) {
        Mine.level = Math.max(1, level);
        Mine.xp = Math.max(0, xp);
        int[] s = new int[Attribute.values().length];
        for (int i = 0; i < s.length && i < spent.length; i++) {
            s[i] = Math.max(0, spent[i]);
        }
        Mine.spent = s;
    }

    public static int points(Attribute a) {
        int[] s = spent;
        return a.ordinal() < s.length ? s[a.ordinal()] : 0;
    }

    /** The points still free. */
    public static int free() {
        int used = 0;
        for (int v : spent) {
            used += v;
        }
        return Math.max(0, ProgressRules.points(level) - used - FruitShop.spent(fruit, moves) - com.hexhaki.piece.legend.Aura.spent(com.hexhaki.piece.legend.MyLegend.bought));
    }
}
