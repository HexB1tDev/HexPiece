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

import java.util.List;

/**
 * The shipwright's last word in a menu of theirs: what a press just did, or why it could not. A plate over the menu's foot, brass for done and red
 * for refused, that comes at once, stays long enough to be read and fades. Pure: the screens hand in the clock.
 */
public final class YardWord {
    /** How long it is read for (seconds: at least, and a little more a letter), and how long it fades. */
    static final double LEAST = 3.5;
    static final double LETTER = 0.045;
    static final double FADE = 0.4;
    static final int LINE = 10;

    private String text = "";
    private boolean refused;
    private double since;

    /** {@code text} said now ({@code clock} seconds, any steady clock). */
    public void say(String text, boolean refused, double clock) {
        this.text = text == null ? "" : text;
        this.refused = refused;
        this.since = clock;
    }

    /** How long a word of {@code letters} letters is read for (seconds). */
    public static double reading(int letters) {
        return LEAST + LETTER * letters;
    }

    /** How strongly it shows at {@code clock} (0: not at all). */
    public double shown(double clock) {
        double age = clock - this.since;
        double read = reading(this.text.length());
        return this.text.isEmpty() || age < 0 ? 0.0 : age < read ? 1.0 : Math.max(0.0, 1.0 - (age - read) / FADE);
    }

    /** Drawn over the foot of the panel (x0, y0) to (x1, y1). */
    public void draw(UiCanvas c, int x0, int x1, int y1, double clock) {
        double shown = this.shown(clock);
        if (shown < 0.05) {
            return;
        }
        List<String> lines = HoldupView.lines(c, this.text, x1 - x0 - 30);
        int top = y1 - 9 - lines.size() * LINE;
        int alpha = (int) Math.round(255 * shown) << 24;
        int edge = this.refused ? DeckUi.RED : DeckUi.BRASS;
        c.fill(x0 + 4, top - 1, x1 - 4, y1 - 3, alpha | edge & 0xFFFFFF);
        c.fill(x0 + 5, top, x1 - 5, y1 - 4, alpha | DeckUi.HEADER & 0xFFFFFF);
        c.fill(x0 + 5, top, x0 + 8, y1 - 4, alpha | edge & 0xFFFFFF);
        for (int i = 0; i < lines.size(); i++) {
            c.text(c.fit(lines.get(i), x1 - x0 - 26), x0 + 14, top + 3 + i * LINE, alpha | (this.refused ? 0xFFC9C2 : 0xF6E7C2), false);
        }
    }
}
