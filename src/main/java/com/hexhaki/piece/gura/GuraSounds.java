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
package com.hexhaki.piece.gura;

/**
 * 3.1.1 (the owner: "Now do Gura Gura, get reference gifs from white beard and black beard both"): the Gura Gura no Mi's own sound
 * events ({@code hexhaki:piece.gura.*}, the merged sounds.json; the clips in assets/hexhaki/sounds/piece/gura, every one a CC0
 * recording from Freesound.org, cut by tools/gura_sounds.py, credited in its SOURCES.txt). Pure: names only (PieceSounds registers
 * them; the rumble is a loop the client plays while a quake is held).
 */
public final class GuraSounds {
    private GuraSounds() {
    }

    /** The quake let out of the fist: a deep boom with its rumble (Kaishin, Gekishin, Kabutowari). */
    public static final String BOOM = "piece.gura.boom";
    /** The air cracking like glass where the fist strikes. */
    public static final String CRACK = "piece.gura.crack";
    /** The ground quaking: a loop, held while Shima Yurashi is held. */
    public static final String RUMBLE = "piece.gura.rumble";
    /**
     * 3.1.4 (the owner: "That charge sound is horrible. Like it sounds like a car trepidating. Get another one."): the bubble gathering
     * on the fist, a deep steady hum: a loop, held while it gathers.
     */
    public static final String CHARGE = "piece.gura.charge";
    /** The island tilted, a slam into the ground: an earthquake's crack and roar. */
    public static final String QUAKE = "piece.gura.quake";
    /** Rock torn apart and falling (the rift, a crater). */
    public static final String CRUMBLE = "piece.gura.crumble";
    /** The tsunami breaking. */
    public static final String WAVE = "piece.gura.wave";
    /** The leap, the dash. */
    public static final String WHOOSH = "piece.gura.whoosh";
    /** A blow landing hard. */
    public static final String HIT = "piece.gura.hit";

    /**
     * The deep layer played under the quakes (HexB1tDev's own quake recordings, slowed): under every boom and earthquake, under the air
     * cracking, under rock falling, and under the gathering's hum, for weight and bass.
     */
    public static final String DEEP = "piece.gura.deep";
    public static final String DEEP_CRACK = "piece.gura.deep_crack";
    public static final String DEEP_TAIL = "piece.gura.deep_tail";
    public static final String DEEP_CHARGE = "piece.gura.deep_charge";

    /** Every event and its clips (assets/hexhaki/sounds/piece/quake/{clip}.ogg; the deep layer: piece/owner, tools/owner_sounds.py). */
    public static final String[][] EVENTS = {
        {BOOM, "boom1", "boom2"}, {CRACK, "crack1", "crack2"}, {RUMBLE, "rumble1"}, {CHARGE, "charge1"}, {QUAKE, "quake1", "quake2"},
        {CRUMBLE, "crumble1", "crumble2"}, {WAVE, "wave1", "wave2"}, {WHOOSH, "whoosh1", "whoosh2"}, {HIT, "hit1", "hit2"},
        {DEEP, "quake_unleash"}, {DEEP_CRACK, "quake_crack"}, {DEEP_TAIL, "quake_tail"}, {DEEP_CHARGE, "quake_charge"},
    };

    /** The deep layer under {@code event} (null: none). */
    public static String deep(String event) {
        return switch (event) {
            case BOOM, QUAKE -> DEEP;
            case CRACK -> DEEP_CRACK;
            case CRUMBLE -> DEEP_TAIL;
            default -> null;
        };
    }
}
