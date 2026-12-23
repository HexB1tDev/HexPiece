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
package com.hexhaki.piece.boss;

/**
 * Who hears a legendary boss's theme, and how loud (pure: server/BossMusic tells the players, client/boss/BossTheme plays it, tested in
 * {@code BossTests}). A theme reaches every player of the boss's level within {@link #REACH} blocks across the ground, whatever their
 * game mode and however high they fly: far past where the boss itself is seen, so the server says where it is rather than each client
 * looking for it.
 */
public final class ThemeRules {
    /** Whose theme (network/S2CBossTheme): none (the boss is dead or gone), Pyrrhax's, the Kraken's. */
    public static final int NONE = 0;
    public static final int PYRRHAX = 1;
    public static final int KRAKEN = 2;

    /** How far a theme carries (blocks, across the ground), how far at its fullest, and what is left of it at the edge. */
    public static final double REACH = 384.0;
    public static final double FULL = 144.0;
    public static final double EDGE = 0.55;
    /** The server says where each boss is this often (ticks), to everyone this much farther than it carries: they hear it end as they leave. */
    public static final int EVERY = 20;
    public static final double PAST = 96.0;
    /** A boss not heard of for this long is gone (ticks: long enough for a server far behind its clock). */
    public static final int STALE = 200;
    /** Another boss takes the music over only once it is this much nearer (blocks), so two side by side do not fight over it. */
    public static final double NEARER = 24.0;

    private ThemeRules() {
    }

    /** The boss's theme by its id for the quests. */
    public static int of(String boss) {
        return "dragon".equals(boss) ? PYRRHAX : "kraken".equals(boss) ? KRAKEN : NONE;
    }

    /** The sound event of {@code theme}, or null. */
    public static String event(int theme) {
        return theme == PYRRHAX ? BossSounds.THEME_PYRRHAX : theme == KRAKEN ? BossSounds.THEME_KRAKEN : null;
    }

    /** How loud a theme is {@code away} blocks from its boss (0 to 1): full near it, softer with distance, nothing past its reach. */
    public static float loud(double away) {
        if (!(away <= REACH)) {
            return 0.0F;
        }
        double u = Math.max(0.0, (away - FULL) / (REACH - FULL));
        return (float) (1.0 - (1.0 - EDGE) * u);
    }

    /** Whether the server tells a player {@code away} blocks off. */
    public static boolean told(double away) {
        return away <= REACH + PAST;
    }

    /** Whether a boss {@code away} blocks off takes the music from the one it plays for, {@code now} blocks off (past its reach: gone). */
    public static boolean takes(double away, double now) {
        return away <= REACH && (now > REACH || away < now - NEARER);
    }
}
