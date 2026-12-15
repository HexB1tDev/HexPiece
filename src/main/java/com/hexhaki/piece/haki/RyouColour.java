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
package com.hexhaki.piece.haki;

/**
 * The colours of Ryou's glow round the coated arms (pure, tested in {@code RyouTests}). Since 4.4.9 each is a Conqueror's will's
 * (haki/ConquerorWill.ryou); the first seven were once chosen on the start menu. Named by their colours alone. Each is the glow's band (its
 * main colour, {@link #band}) and its haze ({@link #haze}): Red & Orange a red band in an orange haze, Purple & Black purple in a black
 * smoke, and so on; the hot rim at the black edge is the band most of the way to white. The arms' glow draws them
 * (haki/FistAura.colours through {@link #byBand}); the lightning keeps the Haki colour (haki/HakiColour).
 */
public enum RyouColour {
    RED_ORANGE("Red & Orange", 0xFF2B24, 0xFF8C1E),
    PURPLE_BLACK("Purple & Black", 0xA64AFF, 0x1A0A24),
    GREEN("Green", 0x3BFF6C, 0x2DD65C),
    PINK("Pink", 0xFF5EC6, 0xFFA0DA),
    RED_YELLOW("Red & Yellow", 0xFF2D1F, 0xFFD43A),
    BLUE("Blue", 0x3C8CFF, 0x74B4FF),
    /** 4.4.9: named as the owner names the Will of a King's ("Gold/Yellow ryou"). */
    GOLD("Gold & Yellow", 0xFFC22F, 0xFFE68C),
    /** 4.4.9: the Will of Strength's (the owner: "Pink/purple ryou"): a hot pink band in a purple haze (last: the codes stay). */
    PINK_PURPLE("Pink & Purple", 0xFF4FC8, 0x9B3BFF),
    /**
     * 6.2.3: the Will of Control's: a teal-green band (haki/HakiColour.CONTROL_FADE) in a paler green haze. Appended: the codes stay.
     */
    TEAL_BLUE("Teal & Blue", HakiColour.CONTROL_FADE, 0x6CFFA2),
    /** 6.2.3: the Will of Freedom's: a white band in a cool sky-blue haze. */
    WHITE_SILVER("White & Silver", 0xF2F6FF, 0x9EC4FF);

    public final String display;
    public final int band;
    public final int haze;

    RyouColour(String display, int band, int haze) {
        this.display = display;
        this.band = band;
        this.haze = haze;
    }

    /** Saved and sent as its ordinal + 1 (0: not chosen yet). */
    public int code() {
        return this.ordinal() + 1;
    }

    public static RyouColour byCode(int code) {
        return code >= 1 && code <= values().length ? values()[code - 1] : null;
    }

    /** The colour whose band is {@code rgb} (any alpha), or null (an older single Ryou colour). */
    public static RyouColour byBand(int rgb) {
        int c = rgb & 0xFFFFFF;
        for (RyouColour colour : values()) {
            if (colour.band == c) {
                return colour;
            }
        }
        return null;
    }
}
