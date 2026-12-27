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
package com.hexhaki.piece.vault;

/** What is heard in the vaults ({@code hexhaki:piece.vault.*}, their clips in sounds/piece/vault). Pure: names only (PieceSounds registers them). */
public final class VaultSounds {
    private VaultSounds() {
    }

    /** A relic taken from its stone; one set into the door. */
    public static final String RELIC = "piece.vault.relic";
    public static final String SET = "piece.vault.set";
    /** The rings of the door turning against each other; its stone going down. */
    public static final String RINGS = "piece.vault.rings";
    public static final String SINKS = "piece.vault.sinks";
    /** A king turned; a mirror swung over; a bell; a fire woken; a plate that bears; one that lets go. */
    public static final String KING = "piece.vault.king";
    public static final String MIRROR = "piece.vault.mirror";
    public static final String BELL = "piece.vault.bell";
    public static final String FIRE = "piece.vault.fire";
    public static final String PLATE = "piece.vault.plate";
    public static final String FALLS = "piece.vault.falls";
    /** Wrong; a trial done, its crystal waking; an eye opening ring after ring; a door of rows rising. */
    public static final String WRONG = "piece.vault.wrong";
    public static final String DONE = "piece.vault.done";
    public static final String EYE = "piece.vault.eye";
    public static final String GATE = "piece.vault.gate";
    /** The guardian: getting up, its roar, a step, a sweep, a blow into the floor, its gaze, a stone torn out, that stone landing, on its knee, its end. */
    public static final String WAKES = "piece.vault.wakes";
    public static final String ROAR = "piece.vault.roar";
    public static final String STEP = "piece.vault.step";
    public static final String SWEEP = "piece.vault.sweep";
    public static final String SLAM = "piece.vault.slam";
    public static final String GAZE = "piece.vault.gaze";
    public static final String HURL = "piece.vault.hurl";
    public static final String LANDS = "piece.vault.lands";
    public static final String KNEELS = "piece.vault.kneels";
    public static final String ENDS = "piece.vault.ends";
    /** What the vault kept, taken. */
    public static final String CROWN = "piece.vault.crown";

    /** Every event and its clips (assets/hexhaki/sounds/piece/vault/{clip}.ogg; one with a folder of its own before it is shared with others of the mod). */
    public static final String[][] EVENTS = {
        {RELIC, "relic"}, {SET, "set"}, {RINGS, "rings"}, {SINKS, "sinks"}, {KING, "king1", "king2"}, {MIRROR, "mirror1", "mirror2"}, {BELL, "bell"}, {FIRE, "fire1", "fire2"},
        {PLATE, "plate"}, {FALLS, "falls"}, {WRONG, "wrong"}, {DONE, "done"}, {EYE, "eye"}, {GATE, "gate"}, {WAKES, "wakes"}, {ROAR, "roar"}, {STEP, "step1", "step2"},
        {SWEEP, "quake/whoosh1", "quake/whoosh2"}, {SLAM, "quake/boom1", "quake/boom2"}, {GAZE, "pika/beam1"}, {HURL, "gura/heave1"}, {LANDS, "gura/strike1", "gura/strike2"},
        {KNEELS, "gura/crack1"}, {ENDS, "gura/fall"}, {CROWN, "pika/sparkle1"},
    };
}
