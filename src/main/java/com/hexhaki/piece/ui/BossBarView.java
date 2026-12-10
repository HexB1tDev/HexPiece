package com.hexhaki.piece.ui;

import java.util.List;

/**
 * The legendary bosses' health bars (the owner: "It's going to have like a bunch of health bars ... each tentacle is gonna have an
 * health bar ... it has a final health bar"): at the top of the screen, under Minecraft's own boss bars' place. The Kraken's eight
 * tentacles as eight small bars in two rows of four (a beaten one dark, crossed), under "KRAKEN'S TENTACLES"; a risen Kraken or Pyrrhax
 * one wide bar with its name and its health as fought through ("4,213 / 6,000"). Pure; client/boss/BossFx draws it.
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

    /** The bars at the top of a {@code width} wide screen, from {@code top}; their height. */
    public static int draw(UiCanvas c, int width, int top, List<Bar> bars) {
        int y = top;
        int cx = width / 2;
        Bar[] tentacles = new Bar[8];
        boolean any = false;
        int down = -1;
        for (Bar b : bars) {
            if (b.tentacle() >= 0 && b.tentacle() < 8) {
                tentacles[b.tentacle()] = b;
                any = true;
            } else if (b.tentacle() == HIDDEN) {
                down = (int) Math.round(b.health());
                any = true;
            }
        }
        if (any) {
            c.centered(down >= 0 ? "KRAKEN'S TENTACLES  " + down + " / 8" : "KRAKEN'S TENTACLES", cx, y, GOLD, true);
            y += 11;
            int w = Math.min(60, (width - 40) / 4 - 6);
            for (int i = 0; i < 8; i++) {
                int col = i % 4;
                int row = i / 4;
                int x0 = cx - 2 * (w + 6) + col * (w + 6) + 3;
                int y0 = y + row * 12;
                Bar b = tentacles[i];
                c.fill(x0 - 1, y0 - 1, x0 + w + 1, y0 + 6, 0xC0000000);
                if (b != null && b.health() > 0.0) {
                    c.fill(x0, y0, x0 + w, y0 + 5, DARK_RED);
                    c.fill(x0, y0, x0 + (int) Math.round(w * b.share()), y0 + 5, RED);
                    c.fill(x0, y0, x0 + (int) Math.round(w * b.share()), y0 + 1, 0x60FFFFFF);
                } else if (down >= 0 && i >= down) {
                    c.fill(x0, y0, x0 + w, y0 + 5, 0xFF3A1A16); // still to rise
                    c.fill(x0, y0, x0 + w, y0 + 1, 0x30FFFFFF);
                } else {
                    c.fill(x0, y0, x0 + w, y0 + 5, 0xFF2A2A2A);
                    c.fill(x0 + 2, y0 + 2, x0 + w - 2, y0 + 3, 0xFF606060);
                }
            }
            y += 26;
        }
        for (Bar b : bars) {
            if (b.tentacle() != -1) {
                continue;
            }
            int w = Math.min(240, width - 60);
            int x0 = cx - w / 2;
            String nums = String.format(java.util.Locale.ROOT, "%,d / %,d", Math.round(Math.max(0.0, b.health())), Math.round(b.most()));
            c.text(b.name(), x0, y, GOLD, true);
            c.text(nums, x0 + w - c.width(nums), y, 0xFFE8E0C8, true);
            y += 10;
            c.fill(x0 - 1, y - 1, x0 + w + 1, y + 7, 0xC0000000);
            c.fill(x0, y, x0 + w, y + 6, DARK_RED);
            c.fill(x0, y, x0 + (int) Math.round(w * b.share()), y + 6, RED);
            c.fill(x0, y, x0 + (int) Math.round(w * b.share()), y + 1, 0x60FFFFFF);
            y += 11;
        }
        return y - top;
    }
}
