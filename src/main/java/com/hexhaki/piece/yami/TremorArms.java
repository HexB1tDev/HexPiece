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

import static com.hexhaki.piece.style.OwnArms.again;
import static com.hexhaki.piece.style.OwnArms.arm;
import static com.hexhaki.piece.style.OwnArms.at;
import static com.hexhaki.piece.style.OwnArms.down;
import static com.hexhaki.piece.style.OwnArms.keys;
import static com.hexhaki.piece.style.OwnArms.rest;

import com.hexhaki.piece.style.OwnArms.Key;
import com.hexhaki.piece.style.OwnArms.Track;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The stolen tremor through one's own eyes: the quake on the left fist, on the very ticks of its clips (tools/tremor_anims.py), in sight
 * however it is drawn back, the other hand out of the view; only the move that hauls somebody in shows both. Every blow lands on the crosshair.
 * With nothing to do the hand is the game's own: the idle is seen from outside. The left arm is written as if it were the right one (style/OwnArms
 * mirrors it).
 */
public final class TremorArms {
    private static final double[] UP = {0.0, 1.0, 0.0};
    private static final double[] AIM = {-0.34, 0.62, -1.0};
    private static final double[] SIDE = {-0.55, 1.0, 0.0};
    private static final double[] PALM = {0.9, 0.5, 0.15};
    /** How big the bubble is before one's own eyes, off its size in the world: round the whole fist, which is all that is seen of the arm there. */
    public static final double NEAR = 1.6;
    /** How far behind the knuckles the middle of the fist is there. */
    private static final double INTO = 0.06;

    private TremorArms() {
    }

    /** The quake held back beside the view, its fist on its side. */
    private static final Key DRAWN = arm(5, "outcubic", new double[] {0.02, 0.50, -0.95}, SIDE, -0.14);
    private static final Key COILED = arm(1, "insine", new double[] {0.22, 0.34, -0.93}, SIDE, -0.34);
    private static final Key THROUGH = again(arm(3, "outcubic", AIM, UP, 0.15), 3, "outcubic", 0.0, 0.0, -0.13, 0.0);
    /** The black hand: reaching; shut on whoever it has. */
    private static final Key REACHES = again(arm(2, "outcubic", new double[] {-0.28, 0.60, -1.0}, UP, 0.14), 2, "outcubic", 0.0, 0.0, -0.10, 0.0);
    private static final Key HOLDS = arm(12, "outcubic", new double[] {-0.16, 0.42, -1.0}, UP, -0.10);
    /** The open palm brought up before the eye, and shut. */
    private static final Key OPENED = arm(4, "outcubic", new double[] {-0.16, 0.36, -0.92}, PALM, -0.10);
    private static final Key CLENCHED = arm(9, "outcubic", new double[] {-0.10, 0.44, -0.92}, SIDE, -0.16);
    /** The fist behind the head, its forearm across the corner of the view; thrown down past the hip. */
    private static final Key WOUND = arm(7, "outcubic", new double[] {0.04, 0.70, -0.86}, new double[] {-0.5, 0.6, 0.5}, -0.02);
    private static final Key RENT = arm(4, "incubic", new double[] {0.02, 0.10, -1.0}, UP, 0.10);
    /** The open hand flung up before the eye and shut on the air high in the view; hauling at it; and ripped down through the whole of it. */
    private static final Key FLUNG = arm(5, "outcubic", new double[] {-0.10, 0.98, -0.90}, PALM, -0.08);
    private static final Key TAKEN = arm(8, "outcubic", new double[] {-0.06, 0.90, -0.92}, SIDE, -0.10);
    private static final Key HAULS = arm(36, "insine", new double[] {0.00, 0.74, -0.94}, SIDE, -0.14);
    private static final Key RIPPED = arm(4, "incubic", new double[] {0.26, -0.62, -0.80}, SIDE, -0.06);
    /** High over the shoulder in the sky. */
    private static final Key ALOFT = arm(12, "outcubic", new double[] {0.08, 0.64, -0.88}, SIDE, -0.08);

    /** Where that fist is before one's own eye (right, up, ahead; blocks): what hangs from it in the world is drawn out of there. */
    public static final double[] GRIP = {-0.58, 0.50, 1.25};

    private static List<Key> trembling(List<Key> keys, Key held, double first, double last, double step, double much) {
        int i = 0;
        for (double t = first; t <= last; t += step, i++) {
            double s = i % 2 == 0 ? 1.0 : -1.0;
            double k = much * (0.35 + 0.65 * (t - first) / Math.max(1.0, last - first));
            keys.add(again(held, t, "linear", 0.0, 0.016 * s * k, 0.010 * k * Math.sin(i * 1.7), 0.0));
        }
        return keys;
    }

    private static final Map<String, Track> TRACKS = Map.ofEntries(
        // Black Quake: the quake grows on the fist held back, shaking harder and harder; tapped; let go
        Map.entry("yami_quake_charge", new Track(keys(rest(0), down(5)),
            trembling(keys(down(0), OPENED, again(OPENED, 7, "linear", 0.0, 0.01, 0.0, 0.0), CLENCHED, again(CLENCHED, 11, "linear", 0.0, 0.012, 0.0, 0.0), at(16, "outcubic", DRAWN)),
                again(DRAWN, 0, "linear", -0.03, 0.02, 0.0, 0.0), 18, 152, 2, 1.7))),
        Map.entry("yami_quake_brace", new Track(keys(down(0), down(5)), trembling(keys(at(0, "linear", CLENCHED), at(6, "outcubic", DRAWN)), DRAWN, 9, 153, 2, 1.7))),
        Map.entry("yami_quake_jab", new Track(
            keys(rest(0), down(3), down(8), rest(14)),
            keys(at(0, "linear", DRAWN), COILED, THROUGH, again(THROUGH, 6, "outsine", 0.0, 0.0, 0.0, 0.0), down(14)))),
        Map.entry("yami_quake_blow", new Track(
            keys(down(0), down(16), rest(26)),
            keys(at(0, "linear", DRAWN), COILED, again(THROUGH, 3, "outcubic", 0.0, 0.0, 0.0, 0.0), again(THROUGH, 4, "linear", 0.0, 0.014, 0.01, 0.0),
                again(THROUGH, 5, "linear", 0.0, -0.014, -0.01, 0.0), again(THROUGH, 6, "linear", 0.0, 0.012, 0.008, 0.0), again(THROUGH, 7, "linear", 0.0, 0.0, 0.0, 0.0),
                again(THROUGH, 14, "outsine", 0.02, 0.02, -0.03, 0.0), down(26)))),
        // Void Breaker: the black hand out, and shut on them; the other drawn back for them
        Map.entry("yami_quake_haul", new Track(trembling(keys(rest(0), REACHES, again(REACHES, 6, "linear", 0.0, 0.0, -0.02, 0.0), HOLDS), HOLDS, 15, 63, 3, 0.9),
            trembling(keys(down(0), at(8, "outcubic", DRAWN)), DRAWN, 12, 63, 2, 1.4))),
        // Earthrender: the fist behind the head, and down past the hip
        Map.entry("yami_quake_wind", new Track(keys(rest(0), down(5)), trembling(keys(down(0), WOUND), WOUND, 10, 70, 2, 1.5))),
        Map.entry("yami_quake_rend", new Track(
            keys(down(0), down(22), rest(34)),
            keys(at(0, "linear", WOUND), again(WOUND, 1, "insine", 0.03, 0.03, 0.04, 0.0), RENT, again(RENT, 5, "linear", 0.0, -0.03, -0.02, 0.0), again(RENT, 6, "linear", 0.0, 0.02, 0.0, 0.0),
                again(RENT, 7, "linear", 0.0, -0.012, 0.0, 0.0), again(RENT, 20, "outsine", 0.0, 0.01, 0.01, 0.0), down(34)))),
        // Horizon Breaker: a fold of the sky in the fist, hauled at; and down with it
        Map.entry("yami_quake_seize", new Track(keys(rest(0), down(5)), trembling(keys(down(0), FLUNG, TAKEN, again(TAKEN, 14, "linear", 0.0, 0.012, 0.0, 0.0), HAULS), HAULS, 38, 72, 2, 1.8))),
        Map.entry("yami_quake_tear", new Track(
            keys(down(0), down(20), rest(33)),
            keys(at(0, "linear", HAULS), again(TAKEN, 1, "insine", 0.02, 0.0, 0.0, 0.0), RIPPED, down(14), down(33))))
    );

    /** The arms of {@code clip}, or null where the game's own hand is enough. */
    public static Track track(String clip) {
        // in the air the fist goes the same way; and off the ground or back on it with the quake held, it stays shut on it
        return TRACKS.get(clip.equals("yami_quake_sky_charge") ? "yami_quake_brace" : TremorClock.grounded(clip));
    }

    public static java.util.Set<String> clips() {
        return TRACKS.keySet();
    }

    /**
     * What both arms carry, in the hand's view: the black on the right one ({@code thick}, {@code up} the forearm) and {@code quake} on the left
     * fist ({its radius in the world, how far it is charged}; null: none).
     */
    public static void carried(Ink ink, TremorHaki haki, Glass glass, com.hexhaki.piece.style.OwnArms.Seen arms, double thick, double up, double[] quake, double time, int seed) {
        if (thick > 0.0) {
            double[] right = arms.right().p();
            double[] along = com.hexhaki.piece.sword.DrawView.rotate(arms.right().q(), new double[] {0.0, 1.0, 0.0});
            double[] over = com.hexhaki.piece.sword.DrawView.rotate(arms.right().q(), new double[] {1.0, 0.0, 0.0});
            DarkArt.glove(ink, right[0] - along[0] * 0.35, right[1] - along[1] * 0.35, right[2] - along[2] * 0.35, right[0], right[1], right[2], over[0], over[1], over[2], thick, up, false, time,
                seed + 1);
        }
        if (quake != null) {
            double[] knuckles = arms.left().p();
            double[] fore = com.hexhaki.piece.sword.DrawView.rotate(arms.left().q(), new double[] {0.0, 1.0, 0.0});
            TremorArt.bubble(haki, glass, knuckles[0] - fore[0] * INTO, knuckles[1] - fore[1] * INTO, knuckles[2] - fore[2] * INTO, quake[0] * NEAR, quake[1], time, seed);
        }
    }
}
