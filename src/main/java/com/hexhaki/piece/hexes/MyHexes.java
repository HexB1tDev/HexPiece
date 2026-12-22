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
package com.hexhaki.piece.hexes;

import java.util.List;

/** The client's copy of its own player's Hexes, as the server last sent them (network/S2CHexes; plain data, no client class). */
public final class MyHexes {
    public static volatile long purse;
    public static volatile long bank;
    /** The world's day, for how long ago a line of the statement was. */
    public static volatile int day;
    public static volatile List<Account.Line> lines = List.of();
    /** Counts the copies that came with a login: what they bring did not just come in (client/Alerts). */
    public static volatile int logins;

    private MyHexes() {
    }

    public static void set(long purse, long bank, int day, List<Account.Line> lines, boolean login) {
        MyHexes.logins += login ? 1 : 0;
        MyHexes.purse = Math.max(0L, purse);
        MyHexes.bank = Math.max(0L, bank);
        MyHexes.day = day;
        MyHexes.lines = List.copyOf(lines);
    }
}
