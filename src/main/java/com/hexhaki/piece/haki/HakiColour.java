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
 * The Conqueror's Haki colour. 4.4.9: by the player's will (haki/ConquerorWill: the owner's Good red and black, Strength purple and
 * pink, King gold and yellow; the Itsumade's its own), the rest of this note is history. 3.6.0 let a player choose one of seven on the
 * start menu; 4.1.1 (the owner: "from now on the conqueror
 * haki color picking is removed and from now on EVERY conqueror haki but the Itsumade will be red with the core pure black (tubes
 * still)"; their picture: the anime's clash, black bolts in a thick vivid red glow) leaves one: {@link #RED}, every player's whatever
 * they once chose (server/RyouServer.color), the Itsumade eater's alone its own ({@link #ITSU_RIM}). Three colours: the lightning's body
 * ({@link #body}: 0, black), its rim ({@link #rim}: the player's Ryou colour everywhere it was used: the fists' outline, the slashes,
 * the tinted particles) and its glow ({@link #glow}); its bolts' core pure black ({@link #blackCore}: haki/BoltMesh).
 */
public enum HakiColour {
    /** Red, the core pure black: every Conqueror's Haki but the Itsumade's (4.4.9: the Will of a Protector's, and before a will). */
    RED("Red and Black", 0, 0xFF1A2E, 0xFF1A2E),
    /** 4.4.9: the Will of Strength's (the owner: "Purple core with pink glow"): a purple core, a hot pink rim and glow. */
    STRENGTH("Purple and Pink", 0x5A1AA8, 0xFF4FC8, 0xFF4FC8),
    /** 4.4.9: the Will of a King's (the owner: "Gold core / Yellow glow"): 3.6.0's Gold and Yellow. */
    KING("Gold and Yellow", 0xC08410, 0xFFE438, 0xFFE438);

    public final String display;
    public final int body;
    public final int rim;
    public final int glow;

    HakiColour(String display, int body, int rim, int glow) {
        this.display = display;
        this.body = body;
        this.rim = rim;
        this.glow = glow;
    }

    /** 4.1.1: every player's Haki colour (ARGB) but an Itsumade eater's. */
    public static final int CONQUEROR = 0xFF000000 | 0xFF1A2E;

    /** The set whose rim is {@code rgb} (any alpha), or null (an old random Ryou colour, the Itsumade's). */
    public static HakiColour byRim(int rgb) {
        int c = rgb & 0xFFFFFF;
        for (HakiColour colour : values()) {
            if (colour.rim == c) {
                return colour;
            }
        }
        return null;
    }

    /**
     * 4.1.1: whether a bolt of colour {@code rgb} has the pure black core: the Conqueror's red, at any brightness (a body stroke carries
     * it very dark): its hue brought up to full matches {@link #RED}'s rim (every Conqueror's Haki but the Itsumade's).
     */
    public static boolean blackCore(int rgb) {
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        int top = Math.max(r, Math.max(g, b));
        if (top == 0) {
            return false;
        }
        double k = 255.0 / top;
        int rr = (RED.rim >> 16) & 255;
        int rg = (RED.rim >> 8) & 255;
        int rb = RED.rim & 255;
        double slack = 6.0 + 0.5 * k;
        return Math.abs(r * k - rr) <= slack && Math.abs(g * k - rg) <= slack && Math.abs(b * k - rb) <= slack;
    }

    /**
     * 4.4.9: whether a bolt of colour {@code rgb} is one of the wills' (any brightness: its hue brought up to full matches a set's rim):
     * drawn with the thick glow the Conqueror's red has (haki/BoltMesh), whatever the will.
     */
    public static boolean thick(int rgb) {
        for (HakiColour colour : values()) {
            if (sameHue(rgb, colour.rim)) {
                return true;
            }
        }
        return false;
    }

    /** Whether {@code rgb} brought up to full brightness is {@code rim} (within a little). */
    static boolean sameHue(int rgb, int rim) {
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        int top = Math.max(r, Math.max(g, b));
        if (top == 0) {
            return false;
        }
        double k = 255.0 / top;
        double slack = 6.0 + 0.5 * k;
        return Math.abs(r * k - ((rim >> 16) & 255)) <= slack && Math.abs(g * k - ((rim >> 8) & 255)) <= slack
            && Math.abs(b * k - (rim & 255)) <= slack;
    }

    /**
     * 4.0.4 (the owner, of the Itsumade's Haki: "clearly vivid blue with like green parts to it ... brighter, like way brighter, and like
     * with the greenish tint to it as well, like a fade sort of. Like it's that tone of green that I want"): the Itsumade eater's Haki,
     * no set of the menu's: its rim a vivid electric blue, its glow a brighter blue that fades into a teal-green along the bolt toward
     * its end and past the blue at its edge ({@link #fades}; haki/BoltMesh).
     */
    public static final int ITSU_RIM = 0x3D62FF;
    public static final int ITSU_GLOW = 0x4C7CFF;
    public static final int ITSU_FADE = 0x2BF0A8;

    /** 4.0.4: whether a rim of {@code rgb} is the Itsumade's (its glow fading into {@link #ITSU_FADE}). */
    public static boolean fades(int rgb) {
        return (rgb & 0xFFFFFF) == ITSU_RIM;
    }

    /** The lightning's body colour (RGB) for a rim of {@code rgb}: the set's own, else 0 (black, edge-lit in the rim's hue). */
    public static int bodyFor(int rgb) {
        HakiColour colour = byRim(rgb);
        return colour == null ? 0 : colour.body;
    }

    /** The lightning's glow colour (RGB) for a rim of {@code rgb}: the set's own, else the rim's. */
    public static int glowFor(int rgb) {
        if (fades(rgb)) {
            return ITSU_GLOW;
        }
        HakiColour colour = byRim(rgb);
        return colour == null ? rgb & 0xFFFFFF : colour.glow;
    }
}
