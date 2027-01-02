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

/**
 * The Hoard's bar beside the hotbar, on the screen of whoever ate the Yami Yami no Mi: a pale track that fills with black, its end torn and
 * never still; full, its edge lights up and names the key that wakes the dark; awake, what is left of it runs out. Pure: client/yami/YamiHud
 * draws it in the game, tools/preview/UiPreview to a picture.
 */
public final class HoardView {
    public static final int WIDTH = 74;
    public static final int HEIGHT = 17;
    private static final int BLACK = 0xFF040406;
    private static final int TRACK_TOP = 0xC8C9CCD6;
    private static final int TRACK_LOW = 0xC8969AA8;
    private static final int EDGE = 0xFF0B0B10;
    private static final int TEXT = 0xFFE9EAF0;

    private HoardView() {
    }

    /**
     * {@code held} 0 to 1: how full it is; {@code awake} 0 to 1: how much of the awakening is left (0: asleep), {@code seconds} of it;
     * {@code key}: the awakening's key; {@code time} in ticks.
     */
    public static void draw(UiCanvas to, int x, int y, double held, double awake, int seconds, String key, double time) {
        boolean woken = awake > 0.0;
        boolean full = !woken && held >= 0.999;
        double shown = Math.max(0.0, Math.min(1.0, woken ? awake : held));
        String name = woken ? "The Dark" : "Hoard";
        String value = woken ? seconds + "s" : full ? "[" + key + "]" : Math.round(shown * 100.0) + "%";
        to.text(name, x, y, TEXT, true);
        to.text(value, x + WIDTH - to.width(value), y, full || woken ? 0xFFFFFFFF : 0xFFB9BCC9, true);
        int top = y + 10;
        int low = top + 7;
        double beat = full || woken ? 0.5 + 0.5 * Math.sin(time * 0.25) : 0.0;
        to.fill(x, top, x + WIDTH, low, full || woken ? grey(150 + (int) (105 * beat)) : EDGE);
        to.gradient(x + 1, top + 1, x + WIDTH - 1, low - 1, TRACK_TOP, TRACK_LOW);
        int room = WIDTH - 2;
        for (int row = 0; row < low - top - 2; row++) {
            // every row ends where it likes, and a few flecks fly ahead of it
            double torn = shown <= 0.0 || shown >= 1.0 ? 0.0 : 2.6 * Math.sin(time * 0.31 + row * 2.1) + 1.8 * Math.sin(time * 0.17 + row * 4.7);
            int end = (int) Math.round(Math.max(0.0, Math.min(room, shown * room + torn)));
            if (end > 0) {
                to.fill(x + 1, top + 1 + row, x + 1 + end, top + 2 + row, BLACK);
            }
            int fleck = end + 2 + (int) ((time * 0.5 + row * 3.7) % 5.0);
            if (shown > 0.0 && shown < 1.0 && fleck < room && (row + (int) (time * 0.2)) % 2 == 0) {
                to.fill(x + 1 + fleck, top + 1 + row, x + 2 + fleck, top + 2 + row, BLACK);
            }
        }
        // the gleam that runs along it, as on all of the darkness
        int gleam = (int) ((time * 0.9) % (room + 26)) - 13;
        for (int i = 0; i < 12; i++) {
            int at = gleam + i;
            if (at >= 0 && at < shown * room - 4) {
                to.fill(x + 1 + at, top + 2, x + 2 + at, top + 3, grey(52 + 8 * Math.min(i, 11 - i)));
            }
        }
    }

    private static int grey(int level) {
        return 0xFF000000 | level << 16 | level << 8 | Math.min(255, level + 6);
    }
}
