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

import com.hexhaki.piece.vault.VaultState;

/**
 * The time a vault gives whoever has opened it, on the HUD (pure): at the top of the screen, under any boss's bar, its name, the minutes and
 * seconds that are left and a bar that runs out. The last minute is told in red. It counts on by itself between two words from the server,
 * and is gone a few seconds after the last of them (server/VaultServer.clock). client/boss/BossFx draws it.
 */
public final class VaultClockView {
    /** The vaults' names and lights, by their look: the sun's, the dragon's, the deep's. */
    static final String[] NAME = {"The Vault of the Sun", "The Vault of the Dragon", "The Vault of the Deep"};
    static final int[] LIGHT = {0xFFF4C64A, 0xFFE8704A, 0xFF5AB4E0};
    static final int RED = 0xFFF0503C;
    /** Not heard of for so long (milliseconds), it is no longer shown. */
    static final long QUIET = 6_000L;

    private static volatile int look;
    private static volatile int left;
    private static volatile long at;

    private VaultClockView() {
    }

    public static void told(int of, int ticks, long millis) {
        look = Math.max(0, Math.min(2, of));
        left = ticks;
        at = millis;
    }

    public static boolean shown(long millis) {
        return left > 0 && millis - at < QUIET && millis >= at;
    }

    /** The time left as it is read, {@code ticks} of it: "12:05", "0:07". */
    public static String read(double ticks) {
        int s = (int) Math.max(0, Math.ceil(ticks / 20.0));
        return s / 60 + (s % 60 < 10 ? ":0" : ":") + s % 60;
    }

    /** The card from {@code top} down on a {@code width} wide screen; its height (0: nothing). */
    public static int draw(UiCanvas c, int width, int top, long millis) {
        return shown(millis) ? draw(c, width, top, look, left - (millis - at) / 50.0, millis) : 0;
    }

    public static int draw(UiCanvas c, int width, int top, int look, double ticks, long millis) {
        boolean last = ticks <= 1_200.0;
        double beat = last ? 0.5 + 0.5 * Math.cos(millis % 1000L / 1000.0 * 2.0 * Math.PI) : 0.0;
        int light = last ? RED : LIGHT[look];
        String time = read(ticks);
        int w = Math.min(172, width - 60);
        int x0 = width / 2 - w / 2;
        c.text(c.fit(NAME[look], w - 44), x0, top + 4, last ? 0xFFFFC0B0 : 0xFFE8E0C8, true);
        c.push();
        c.translate(x0 + w, top - 1);
        c.scale(1.5F);
        c.text(time, -c.width(time), 0, last && beat > 0.5 ? 0xFFFFFFFF : light, true);
        c.pop();
        int y = top + 15;
        c.fill(x0 - 1, y - 1, x0 + w + 1, y + 4, 0xC0000000);
        c.fill(x0, y, x0 + w, y + 3, last ? 0xFF4A1A12 : 0xFF2A2620);
        int fill = (int) Math.round(w * Math.max(0.0, Math.min(1.0, ticks / VaultState.TIME)));
        c.fill(x0, y, x0 + fill, y + 3, light);
        c.fill(x0, y, x0 + fill, y + 1, 0x60FFFFFF);
        return 22;
    }
}
