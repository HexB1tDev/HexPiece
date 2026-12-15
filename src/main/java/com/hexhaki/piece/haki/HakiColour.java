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
 * The Conqueror's Haki colour: one set per Conqueror's will (haki/ConquerorWill), decided by the questions (haki/WillQuiz) and never by a
 * fruit. Three colours: the lightning's body ({@link #body}: 0, black edge-lit in the rim's hue), its rim ({@link #rim}: the player's
 * Haki colour everywhere it is drawn: the fists' outline, the slashes, the tinted particles) and its glow ({@link #glow}). The red's bolts
 * have a pure black core ({@link #blackCore}: haki/BoltMesh); the Will of Control's glow fades from blue into teal-green along the bolt
 * ({@link #fades}). Every set is drawn with the same thick glow and none changes what the Haki does: the wills are equal in power.
 */
public enum HakiColour {
    /** Red, the core pure black: the Will of a Protector's, and every player's before a will is found. */
    RED("Red and Black", 0, 0xFF1A2E, 0xFF1A2E),
    /** 4.4.9: the Will of Strength's: a purple core, a hot pink rim and glow. */
    STRENGTH("Purple and Pink", 0x5A1AA8, 0xFF4FC8, 0xFF4FC8),
    /** 4.4.9: the Will of a King's: a gold core, a yellow rim and glow. */
    KING("Gold and Yellow", 0xC08410, 0xFFE438, 0xFFE438),
    /**
     * 6.2.3: the Will of Control's: the vivid electric blue whose glow fades into teal-green ({@link #CONTROL_RIM}, {@link #CONTROL_GLOW},
     * {@link #CONTROL_FADE}), the body black edge-lit in the blue.
     */
    CONTROL("Blue and Teal", 0, 0x3D62FF, 0x4C7CFF),
    /** 6.2.3: the Will of Freedom's: a white core in a pale silver rim and a cool sky glow, the colour of an awakened, laughing storm. */
    FREEDOM("White and Silver", 0xF4F7FF, 0xDCE6FF, 0x9EC4FF),
    /** 6.2.3: the Will of Fury's: a deep crimson core in a blazing orange rim and a red-orange glow, the colour of a fist thrown in anger. */
    FURY("Crimson & Orange", 0x7A0C02, 0xFF6A1A, 0xFF3C12),
    /** 6.2.3: the Will of Ambition's: a near-black violet core in a violet rim and a deep indigo glow, the colour of an endless dream. */
    AMBITION("Violet and Black", 0x16031F, 0x8A3CFF, 0x5B1FD6);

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

    /** The red as ARGB: the Haki colour of a player with no will yet. */
    public static final int CONQUEROR = 0xFF000000 | 0xFF1A2E;

    /** The set whose rim is {@code rgb} (any alpha), or null (an old random Ryou colour). */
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
     * Whether a bolt of colour {@code rgb} has the pure black core: the Conqueror's red, at any brightness (a body stroke carries it very
     * dark): its hue brought up to full matches {@link #RED}'s rim.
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
     * The Will of Control's colours ({@link #CONTROL}): the rim a vivid electric blue, the glow a brighter blue that fades into a
     * teal-green along the bolt toward its end and past the blue at its edge ({@link #fades}; haki/BoltMesh), the Ryou glow that
     * teal-green (haki/RyouColour.TEAL_BLUE).
     */
    public static final int CONTROL_RIM = 0x3D62FF;
    public static final int CONTROL_GLOW = 0x4C7CFF;
    public static final int CONTROL_FADE = 0x2BF0A8;

    /** Whether a rim of {@code rgb} is the Will of Control's (its glow fading into {@link #CONTROL_FADE}). */
    public static boolean fades(int rgb) {
        return (rgb & 0xFFFFFF) == CONTROL_RIM;
    }

    /** The lightning's body colour (RGB) for a rim of {@code rgb}: the set's own, else 0 (black, edge-lit in the rim's hue). */
    public static int bodyFor(int rgb) {
        HakiColour colour = byRim(rgb);
        return colour == null ? 0 : colour.body;
    }

    /** The lightning's glow colour (RGB) for a rim of {@code rgb}: the set's own, else the rim's. */
    public static int glowFor(int rgb) {
        if (fades(rgb)) {
            return CONTROL_GLOW;
        }
        HakiColour colour = byRim(rgb);
        return colour == null ? rgb & 0xFFFFFF : colour.glow;
    }
}
