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
 * 5.1.0 (the owner's pack prompt: "a custom, slim boss-bar-style health strip at the top center of the screen, with a ship name,
 * current/max hull integrity and restrained fill ... legible at all GUI scales. Stack it clear of vanilla boss bars"): the hull strip
 * and the warnings over it, drawn (pure: client/fleet/HullBar runs it, tools/preview/UiPreview "hull" previews it).
 */
public final class HullBarView {
    /** The strip's width and height (a boss bar's width; thinner). */
    public static final int WIDTH = 182;
    public static final int HEIGHT = 4;

    private HullBarView() {
    }

    /**
     * The strip: her {@code name} and "hull now / most" over a slim bar at {@code top} (under any boss bars), centred in {@code width};
     * then, when {@code alert} is set, the warning large in the upper middle of the screen with its line under it, fading as
     * {@code alpha} (0 to 1) does.
     */
    public static void draw(UiCanvas c, int width, int height, int top, String name, float health, float most, String alert, String line,
        double alpha) {
        double f = most <= 0 ? 0.0 : Math.max(0.0, Math.min(1.0, health / most));
        int x0 = width / 2 - WIDTH / 2;
        String label = name + "  ·  " + Math.round(health) + " / " + Math.round(most);
        c.centered(label, width / 2, top, 0xFFE8E0C8, true);
        int y = top + 10;
        c.fill(x0 - 1, y - 1, x0 + WIDTH + 1, y + HEIGHT + 1, 0xC0101010);
        c.fill(x0, y, x0 + WIDTH, y + HEIGHT, 0xFF3A3A3A);
        int fill = (int) Math.round(WIDTH * f);
        int colour = com.hexhaki.piece.fleet.HullAlerts.colour(f);
        c.fill(x0, y, x0 + fill, y + HEIGHT, colour);
        c.fill(x0, y, x0 + fill, y + 1, 0x40FFFFFF);
        for (int k = 1; k < 4; k++) {
            int x = x0 + WIDTH * k / 4;
            c.fill(x, y, x + 1, y + HEIGHT, 0x50000000);
        }
        if (alert != null && alpha > 0.02) {
            int a = (int) Math.round(Math.max(0.0, Math.min(1.0, alpha)) * 255) << 24;
            int warn = alert.equals("Ship sinking") ? 0xFF4040 : alert.equals("Taking on water") ? 0xFF9A3A : 0xFFD24A;
            c.bigCentered(alert, width / 2, height / 3 - 10, a | warn, true, 2.0F);
            if (line != null) {
                c.centered(line, width / 2, height / 3 + 12, a | 0xE8E0C8, true);
            }
        }
    }

    /** The trade wind (fleet/TradeWind) beside the strip at {@code top}, as it fills her sails ({@code share}, 0 to 1): its word and three marks that light. */
    public static void wind(UiCanvas c, int width, int top, double share) {
        if (share < 0.04) {
            return;
        }
        int a = (int) Math.round(Math.min(1.0, share * 4.0) * 255) << 24;
        int x = width / 2 + WIDTH / 2 + 7;
        c.text("Trade wind", x, top, a | 0xA9DDF2, true);
        for (int k = 0; k < 3; k++) {
            int x0 = x + k * 9;
            c.fill(x0, top + 10, x0 + 7, top + 10 + HEIGHT, (a >>> 1 & 0xFF000000) | 0x101010);
            int lit = (int) Math.round(7 * Math.max(0.0, Math.min(1.0, share * 3.0 - k)));
            c.fill(x0, top + 10, x0 + lit, top + 10 + HEIGHT, a | 0x7CC8EA);
        }
    }
}
