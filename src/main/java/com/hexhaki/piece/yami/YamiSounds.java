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
package com.hexhaki.piece.yami;

/**
 * The Yami Yami no Mi's sound events ({@code hexhaki:piece.yami.*}): a storm of tar and wind, pulled inward, HexPiece's own (tools/fruit_sounds.py
 * mixes them out of input/sounds/yami). Those called a loop are cut to run into themselves when they are played again every {@link #DRAWS},
 * {@link #CREEPS}, {@link #HANGS}, {@link #WORLDS} and {@link #BREATHES} ticks. Pure: names only (PieceSounds registers them).
 */
public final class YamiSounds {
    public static final int DRAWS = 12;
    public static final int CREEPS = 40;
    public static final int HANGS = 16;
    public static final int WORLDS = 22;
    public static final int BREATHES = 14;

    private YamiSounds() {
    }

    /** The dark called into a hand; it breathing and beating there (a loop). */
    public static final String CALL = "piece.yami.call";
    public static final String BREATH = "piece.yami.breath";
    /** An arm of it shot out; closed on somebody; somebody crushed in it. */
    public static final String REACH = "piece.yami.reach";
    public static final String CATCH = "piece.yami.catch";
    public static final String CRUSH = "piece.yami.crush";
    /** The kick that sends them off. */
    public static final String KICK = "piece.yami.kick";
    /** The vortex opened; drawing (a loop); shut. */
    public static final String VORTEX = "piece.yami.vortex";
    public static final String DRAW = "piece.yami.draw";
    public static final String SHUT = "piece.yami.shut";
    /** Something swallowed. */
    public static final String EAT = "piece.yami.eat";
    /** The ground opened; spreading (a loop). */
    public static final String PIT = "piece.yami.pit";
    public static final String SPREAD = "piece.yami.spread";
    /** Somebody in it pulling at it. */
    public static final String PULL = "piece.yami.pull";
    /** The Hoard let go; a mass of it landing. */
    public static final String TORRENT = "piece.yami.torrent";
    public static final String MASS = "piece.yami.mass";
    /** Sunk into it, and up again. */
    public static final String SINK = "piece.yami.sink";
    public static final String RISE = "piece.yami.rise";
    /** Somebody's power gone down the vortex. */
    public static final String GULP = "piece.yami.gulp";
    /** A dark blow landing. */
    public static final String BURST = "piece.yami.burst";
    /** The ball pressed; thrown; hanging (a loop); gone silent; blown. */
    public static final String PRESS = "piece.yami.press";
    public static final String THROW = "piece.yami.throw";
    public static final String HANG = "piece.yami.hang";
    public static final String SILENCE = "piece.yami.silence";
    public static final String NOVA = "piece.yami.nova";
    /** The dark awake; the sun gone out; the Black World (a loop); the fist closed. */
    public static final String AWAKEN = "piece.yami.awaken";
    public static final String ECLIPSE = "piece.yami.eclipse";
    public static final String WORLD = "piece.yami.world";
    public static final String FIST = "piece.yami.fist";

    /** Every event and its clips (assets/hexhaki/sounds/piece/yami/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {CALL, "call"}, {BREATH, "breath1", "breath2", "breath3"}, {REACH, "reach"}, {CATCH, "catch1", "catch2"}, {CRUSH, "crush1", "crush2"},
        {KICK, "kick1", "kick2"}, {VORTEX, "vortex"}, {DRAW, "draw1", "draw2", "draw3"}, {SHUT, "shut"}, {EAT, "eat1", "eat2"},
        {GULP, "gulp1", "gulp2"}, {PIT, "pit"}, {SPREAD, "spread1", "spread2"}, {PULL, "pull1", "pull2", "pull3"}, {TORRENT, "torrent"},
        {MASS, "mass1", "mass2"}, {SINK, "sink"}, {RISE, "rise"}, {BURST, "burst1", "burst2"}, {PRESS, "press"}, {THROW, "throw"},
        {HANG, "hang1", "hang2"}, {SILENCE, "silence"}, {NOVA, "nova1", "nova2"}, {AWAKEN, "awaken"}, {ECLIPSE, "eclipse"},
        {WORLD, "world1", "world2", "world3"}, {FIST, "fist"},
    };
}
