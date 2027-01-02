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
package com.hexhaki.piece.soru;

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
 * The Soru Soru no Mi through one's own eyes: both arms on the very ticks of its clips (tools/soru_anims.py), what they do kept under and beside
 * the crosshair, so that what the homies do there is never behind a hand. Maser Cannon alone is seen from behind (style/SoulView); what the hand
 * does with Napoleon is sword/NapoleonView's, standing on Zeus the game's own hand is enough (style/HandMoves). The left arm is written as if it
 * were the right one (style/OwnArms mirrors it).
 */
public final class SoulArms {
    private static final double[] UP = {0.0, 1.0, 0.0};
    private static final double[] PALM_DOWN = {-1.0, 0.25, 0.0};
    private static final double[] PALM_AHEAD = {-0.85, 0.5, 0.2};
    private static final double[] PALM_UP = {1.0, 0.35, 0.1};

    private SoulArms() {
    }

    /** Prometheus sent: the hand swept in from the side, then held out at whoever he burns. */
    private static final Key SWEPT = arm(3, "outcubic", new double[] {0.36, 0.42, -0.86}, PALM_DOWN, -0.05);
    private static final Key SENDS = arm(6, "outcubic", new double[] {-0.16, 0.36, -0.95}, PALM_DOWN, 0.06);
    /** Zeus reached for over the left shoulder, held, swung out ahead. */
    private static final Key REACHES = arm(4, "outcubic", new double[] {0.14, 0.92, -0.42}, PALM_AHEAD, 0.0);
    private static final Key GRABS = arm(7, "inoutsine", new double[] {0.10, 0.86, -0.52}, PALM_AHEAD, -0.06);
    public static final Key HOLDS_ZEUS = arm(10, "outcubic", new double[] {0.10, 0.36, -0.95}, UP, 0.0);
    /** The hand on the face; the soul drawn out of it, the elbow giving. */
    private static final Key COCKS = arm(2, "insine", new double[] {0.12, 0.30, -0.95}, PALM_AHEAD, -0.34);
    private static final Key FACE = arm(5, "outcubic", new double[] {-0.28, 0.50, -1.0}, PALM_AHEAD, 0.10);
    private static final Key DRAWS = arm(10, "inoutsine", new double[] {-0.10, 0.40, -0.95}, PALM_UP, -0.16);
    /** The sun held up over the head on an open palm, and thrown. */
    private static final Key LIFTS = arm(8, "outcubic", new double[] {0.02, 0.80, -0.62}, PALM_AHEAD, 0.02);
    private static final Key BACK = arm(21, "inoutsine", new double[] {0.06, 0.80, -0.58}, PALM_AHEAD, -0.10);
    private static final Key THROWN = arm(SoruRules.HEAVEN_THROW, "blow", new double[] {-0.22, 0.34, -0.96}, PALM_DOWN, 0.14);
    /** Both palms at the storm. */
    private static final Key GATHERS = arm(4, "outcubic", new double[] {0.16, 0.36, -0.92}, PALM_AHEAD, -0.30);
    private static final Key PUSHES = arm(8, "blow", new double[] {-0.02, 0.44, -0.95}, PALM_AHEAD, 0.08);

    /** {@code held} trembling from {@code first} to {@code last}, a key every {@code step} ticks, {@code much} of it growing as it goes. */
    private static List<Key> straining(List<Key> keys, Key held, double first, double last, double step, double much) {
        int i = 0;
        for (double t = first; t <= last; t += step, i++) {
            double k = much * (0.5 + 0.5 * (t - first) / Math.max(1.0, last - first));
            keys.add(again(held, t, "inoutsine", 0.02 * k * Math.sin(i * 2.3), 0.012 * k * (i % 2 == 0 ? 1.0 : -1.0), 0.010 * k * Math.sin(i * 1.7), 0.0));
        }
        return keys;
    }

    private static List<Key> then(List<Key> keys, Key... more) {
        List<Key> out = new ArrayList<>(keys);
        out.addAll(List.of(more));
        return out;
    }

    /** Zeus kicking in the hand with each bolt. */
    private static List<Key> barrage() {
        List<Key> keys = keys(down(0), REACHES, GRABS, HOLDS_ZEUS);
        for (int bolt : SoruRules.BOLT_TICKS) {
            keys.add(again(HOLDS_ZEUS, bolt - 0.4, "linear", 0.0, 0.0, 0.0, 0.0));
            keys.add(again(HOLDS_ZEUS, bolt + 0.6, "outcubic", -0.09, 0.0, 0.04, 0.0));
            keys.add(again(HOLDS_ZEUS, bolt + 2.0, "inoutsine", 0.0, 0.0, 0.0, 0.0));
        }
        return then(keys, down(SoruRules.BARRAGE_LENGTH + 4));
    }

    /** The soul coming: hauled on hand over hand, a long pull and a little let go again. */
    private static List<Key> hauling(List<Key> keys) {
        for (int t = 10, i = 0; t < SoruRules.POCUS_PULL_PLAYER; t += 12, i++) {
            double slow = Math.min(1.0, t / (double) SoruRules.POCUS_PULL_OTHER);
            keys.add(again(DRAWS, t, "inoutsine", -0.10 * slow, 0.01 * Math.sin(i * 1.9), 0.0, 0.0));
            keys.add(again(DRAWS, t + 5, "insine", 0.05 - 0.10 * slow, 0.0, 0.015, 0.0));
        }
        return keys;
    }

    private static final Map<String, Track> TRACKS = Map.of(
        "soru_beam", new Track(straining(keys(rest(0), SWEPT, SENDS), SENDS, 9, SoruRules.BEAM_MAX + 4, 3, 0.8), keys(down(0))),
        "soru_point", new Track(keys(rest(0), down(6), down(SoruRules.BARRAGE_LENGTH - 2), rest(SoruRules.BARRAGE_LENGTH + 4)), barrage()),
        "soru_grab", new Track(keys(rest(0), COCKS, FACE, again(FACE, SoruRules.POCUS_GRAB, "linear", -0.02, 0.0, 0.0, 0.0)), keys(down(0))),
        "soru_pull", new Track(hauling(keys(at(0, "linear", FACE), at(3, "linear", FACE))), keys(down(0))),
        "soru_heaven", new Track(keys(rest(0), LIFTS, BACK, THROWN, again(THROWN, 36, "outsine", -0.03, 0.01, -0.02, 0.0), rest(50)), keys(down(0))),
        "soru_blitz", new Track(then(straining(keys(rest(0), GATHERS, PUSHES), PUSHES, 12, 142, 2, 1.6), rest(154)),
            then(straining(keys(down(0), GATHERS, PUSHES), PUSHES, 12, 142, 2, 1.6), down(154)))
    );

    /** The arms of {@code clip}, or null where the game's own hand is enough. */
    public static Track track(String clip) {
        return TRACKS.get(clip);
    }

    public static java.util.Set<String> clips() {
        return TRACKS.keySet();
    }
}
