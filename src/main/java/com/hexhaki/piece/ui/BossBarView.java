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
 * The legendary bosses' health bars (the owner: "It's going to have like a bunch of health bars ... each tentacle is gonna have an
 * health bar ... it has a final health bar"): at the top of the screen, under Minecraft's own boss bars' place. The tentacle up now
 * (one at a time, never all eight), a risen Kraken or Pyrrhax: one wide bar with its name and its health as fought through
 * ("4,213 / 6,000"). Pure; client/boss/BossFx draws it.
 */
public final class BossBarView {
    /** One bar: its name, its health shown and most, and whether it is one of the Kraken's tentacles (its place 0 to 7). */
    public record Bar(String name, double health, double most, int tentacle) {
        public double share() {
            return this.most <= 0.0 ? 0.0 : Math.max(0.0, Math.min(1.0, this.health / this.most));
        }
    }

    /** A bar's place for the hidden Kraken (its health: how many tentacles are beaten). */
    public static final int HIDDEN = -2;
    static final int RED = 0xFFC8302A;
    static final int DARK_RED = 0xFF5A1410;
    static final int GOLD = 0xFFF4C64A;

    private BossBarView() {
    }

    /**
     * The bars at the top of a {@code width} wide screen, from {@code top}; their height. The Kraken's tentacles one at a time (the
     * owner, 5.6.9: "the health bar pool should only show up like one at a time as the tentacles appear, not all at once"): only the
     * tentacle up now, one wide bar named by its place in the eight ("KRAKEN'S TENTACLE 4 / 8"); none while the next is still to rise.
     */
    public static int draw(UiCanvas c, int width, int top, List<Bar> bars) {
        int y = top;
        int down = -1;
        Bar up = null;
        for (Bar b : bars) {
            if (b.tentacle() >= 0 && b.tentacle() < 8 && b.health() > 0.0 && up == null) {
                up = b;
            } else if (b.tentacle() == HIDDEN) {
                down = (int) Math.round(b.health());
            }
        }
        if (up != null) {
            int place = Math.min(8, (down >= 0 ? down : up.tentacle()) + 1);
            y = wide(c, width, y, "KRAKEN'S TENTACLE  " + place + " / 8", up);
        }
        for (Bar b : bars) {
            if (b.tentacle() == -1) {
                y = wide(c, width, y, b.name(), b);
            }
        }
        return y - top;
    }

    /** One wide bar under {@code name}, its health as fought through on the right; the y after it. */
    static int wide(UiCanvas c, int width, int y, String name, Bar b) {
        int cx = width / 2;
        int w = Math.min(240, width - 60);
        int x0 = cx - w / 2;
        String nums = String.format(java.util.Locale.ROOT, "%,d / %,d", Math.round(Math.max(0.0, b.health())), Math.round(b.most()));
        c.text(name, x0, y, GOLD, true);
        c.text(nums, x0 + w - c.width(nums), y, 0xFFE8E0C8, true);
        y += 10;
        c.fill(x0 - 1, y - 1, x0 + w + 1, y + 7, 0xC0000000);
        c.fill(x0, y, x0 + w, y + 6, DARK_RED);
        c.fill(x0, y, x0 + (int) Math.round(w * b.share()), y + 6, RED);
        c.fill(x0, y, x0 + (int) Math.round(w * b.share()), y + 1, 0x60FFFFFF);
        return y + 11;
    }
}
