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
package com.hexhaki.piece.ui;

import com.hexhaki.piece.network.S2CSiege;
import com.hexhaki.piece.siege.SiegeRules;

/**
 * The fight for an island on the HUD (pure): at the top of the screen, in the boss bars' own place and under any of them, the island's name,
 * the flag's climb as a bar with a notch where each wave comes, and one line of what to do now. While the commander is down his own bar
 * stands there instead (ui/BossBarView). client/boss/BossFx draws it.
 */
public final class SiegeHudView {
    static final int GOLD = 0xFFF4C64A;
    static final int DARK = 0xFF4A3410;
    static final int RED = 0xFFE0604A;
    static final int PALE = 0xFFE8E0C8;

    private static volatile S2CSiege now = S2CSiege.OVER;
    private static volatile long at;
    /** The bar as drawn, eased after what the server last said. */
    private static double drawn;
    private static long drawnAt;

    private SiegeHudView() {
    }

    public static void told(S2CSiege message, long millis) {
        if (now.state() == S2CSiege.NONE) {
            drawn = message.up() / 1000.0;
        }
        now = message;
        at = millis;
    }

    public static S2CSiege now() {
        return now;
    }

    /** Whether there is anything to draw. */
    public static boolean shown() {
        return now.state() != S2CSiege.NONE && now.state() != S2CSiege.COMMANDER;
    }

    /** What to do, in a few words, {@code since} seconds after it was told, {@code far} blocks from the flag. */
    static String word(S2CSiege m, double since, double far) {
        int left = (int) Math.max(0, Math.ceil(m.seconds() - since));
        String foes = m.marines() ? "The Marines" : "Pirates";
        return switch (m.state()) {
            case S2CSiege.READY -> foes + " land in " + left + " s";
            case S2CSiege.SLOWED -> "Drive them from the flag: it hardly climbs";
            case S2CSiege.LEFT -> "Back to the flag, " + (int) Math.round(far) + " blocks: " + left + " s left";
            case S2CSiege.OMEN -> "Look up: their commander is coming";
            default -> "Hold the ground round the flag";
        };
    }

    /** The card from {@code top} down on a {@code width} wide screen for one at (x, z); its height (0: nothing). */
    public static int draw(UiCanvas c, int width, int top, double x, double z, long millis) {
        S2CSiege m = now;
        if (!shown()) {
            return 0;
        }
        double dt = Math.min(0.2, Math.max(0.0, (millis - drawnAt) / 1000.0));
        drawnAt = millis;
        drawn += (m.up() / 1000.0 - drawn) * Math.min(1.0, dt * 4.0);
        return draw(c, width, top, m, drawn, (millis - at) / 1000.0, Math.hypot(x - m.x(), z - m.z()));
    }

    /** One moment of it, for the previews and the tests. */
    public static int still(UiCanvas c, int width, int top, S2CSiege m) {
        return draw(c, width, top, m, m.up() / 1000.0, 0.0, Math.hypot(m.x(), m.z()));
    }

    static int draw(UiCanvas c, int width, int top, S2CSiege m, double up, double since, double far) {
        int w = Math.min(200, width - 60);
        int x0 = width / 2 - w / 2;
        int y = top;
        String wave = m.waves() == 0 ? "" : "Wave " + m.waves() + " of " + SiegeRules.WAVES + (m.foes() > 0 ? ", " + m.foes() + " left" : "");
        c.text(c.fit(m.name(), w - c.width(wave) - 8), x0, y, GOLD, true);
        c.text(wave, x0 + w - c.width(wave), y, PALE, true);
        y += 10;
        boolean alarm = m.state() == S2CSiege.LEFT;
        c.fill(x0 - 1, y - 1, x0 + w + 1, y + 6, 0xC0000000);
        c.fill(x0, y, x0 + w, y + 5, alarm ? 0xFF4A1A12 : DARK);
        int fill = (int) Math.round(w * Math.max(0.0, Math.min(1.0, up)));
        c.fill(x0, y, x0 + fill, y + 5, alarm ? RED : m.state() == S2CSiege.SLOWED ? 0xFFC08A3A : GOLD);
        c.fill(x0, y, x0 + fill, y + 1, 0x60FFFFFF);
        for (int n = 1; n < SiegeRules.WAVES; n++) {
            int nx = x0 + (int) Math.round(w * SiegeRules.comes(n));
            c.fill(nx, y, nx + 1, y + 5, 0xC0000000);
        }
        y += 8;
        String word = c.fit(word(m, since, far), w + 40);
        c.text(word, width / 2 - c.width(word) / 2, y, alarm || m.state() == S2CSiege.SLOWED ? 0xFFFFB09A : PALE, true);
        return y + 11 - top;
    }
}
