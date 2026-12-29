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
package com.hexhaki.piece.magu;

import static com.hexhaki.piece.style.OwnArms.again;
import static com.hexhaki.piece.style.OwnArms.arm;
import static com.hexhaki.piece.style.OwnArms.at;
import static com.hexhaki.piece.style.OwnArms.down;
import static com.hexhaki.piece.style.OwnArms.keys;
import static com.hexhaki.piece.style.OwnArms.rest;

import com.hexhaki.piece.style.OwnArms.Key;
import com.hexhaki.piece.style.OwnArms.Track;
import java.util.List;
import java.util.Map;

/**
 * The Magu Magu no Mi through one's own eyes: both arms on the very ticks of their clips (tools/magu_anims.py), their fists of lava rock
 * (magu/LavaArms) on them. A blow comes from low beside the view, the back of the fist up, and lands on the crosshair with the arm's full
 * length behind it.
 */
public final class MaguArms {
    private static final double[] UP = {0.0, 1.0, 0.0};
    /** The view's own middle at an arm's length. */
    private static final double[] AIM = {-0.34, 0.62, -1.0};

    private MaguArms() {
    }

    /** Drawn back, low in its own corner, the fist on its side. */
    private static Key drawn(double at, String ease) {
        return arm(at, ease, new double[] {0.30, 0.04, -0.95}, new double[] {-0.5, 1.0, 0.0}, -0.50);
    }

    private static Key blow(double at, String ease, double push) {
        return again(arm(at, ease, AIM, UP, push), at, ease, 0.0, 0.0, -0.13, 0.0);
    }

    /** The other hand held ready, low in its own corner. */
    private static Key guard(double at, String ease) {
        return arm(at, ease, new double[] {-0.02, 0.10, -1.0}, new double[] {-0.35, 1.0, 0.0}, -0.22);
    }

    /** A tapped fist, and what the other arm does meanwhile. */
    private static final List<Key> PUNCH = keys(drawn(1.2, "outsine"), blow(3, "outcubic", 0.16), blow(5, "outsine", 0.18), guard(9, "inoutsine"));
    private static final List<Key> WAITS = keys(guard(2, "outsine"), again(guard(3, "outsine"), 5, "outsine", -0.10, 0.03, -0.06, 0.0), guard(9, "inoutsine"));

    private static List<Key> right(List<Key> middle, double over) {
        List<Key> keys = keys(rest(0));
        keys.addAll(middle);
        keys.add(rest(over));
        return keys;
    }

    private static List<Key> left(List<Key> middle, double over) {
        List<Key> keys = keys(down(0));
        keys.addAll(middle);
        keys.add(down(over));
        return keys;
    }

    /** The giant fist hanging heavy at the right of the view. */
    private static final Key HAULED = arm(6, "outcubic", new double[] {0.36, 0.10, -0.9}, new double[] {-0.6, 1.0, 0.0}, -0.34);
    /** Meigo's arm drawn back, and driven straight ahead. */
    private static final Key COCKED = arm(5, "outcubic", new double[] {0.34, 0.06, -0.92}, new double[] {-0.4, 1.0, 0.0}, -0.46);
    private static final Key THROUGH = again(arm(1, "outcubic", new double[] {-0.31, 0.60, -1.0}, UP, 0.11), 1, "outcubic", 0.0, 0.0, -0.13, 0.0);
    /** A fist up past the top of the view, and down beside it. */
    private static final Key HIGH = arm(3, "outcubic", new double[] {-0.14, 1.0, -0.95}, new double[] {0.1, 0.5, 1.0}, -0.14);
    private static final Key LOW = arm(1, "outsine", new double[] {0.12, -0.02, -1.0}, new double[] {-0.4, 1.0, 0.0}, -0.40);
    /** Both arms raised; both brought down ahead. */
    private static final Key RAISED = arm(2, "outsine", new double[] {-0.10, 1.25, -0.55}, new double[] {0.1, 0.5, 1.0}, 0.0);
    private static final Key PRESSED = arm(4, "incubic", new double[] {-0.26, 0.10, -1.0}, UP, 0.02);
    private static final Key CALLED = arm(4, "outcubic", new double[] {-0.16, 0.30, -1.0}, UP, 0.10);
    /** The hound's jaws, the right hand over the left: gathered, wide open, shut. */
    private static final Key UPPER = again(arm(3, "outcubic", new double[] {-0.36, 0.98, -1.0}, UP, 0.04), 3, "outcubic", 0.0, 0.0, -0.16, 0.0);
    private static final Key UPPER_SHUT = again(arm(5, "insine", new double[] {-0.36, 0.70, -1.0}, UP, 0.06), 5, "insine", 0.0, 0.0, -0.16, 0.0);
    private static final Key LOWER = arm(3, "outcubic", new double[] {-0.36, 0.16, -1.0}, new double[] {0.0, -1.0, 0.0}, 0.08);
    private static final Key LOWER_SHUT = arm(5, "insine", new double[] {-0.36, 0.34, -1.0}, new double[] {0.0, -1.0, 0.0}, 0.10);
    private static final Key GATHERED = arm(2, "outsine", new double[] {0.10, 0.12, -1.0}, new double[] {-0.4, 1.0, 0.0}, -0.46);
    /** The arms folding in as the body melts; thrown open as it rises. */
    private static final Key FOLDED = arm(4, "insine", new double[] {-0.42, -0.10, -0.9}, UP, -0.30);
    private static final Key OPEN = arm(3, "outcubic", new double[] {0.62, 0.62, -0.9}, new double[] {-0.4, 1.0, 0.2}, 0.06);

    /** One side of Ryusei Kazan's fists: up on {@code first} and every 12 ticks, down between. */
    private static List<Key> pumped(boolean right) {
        List<Key> keys = keys(right ? rest(0) : down(0));
        double first = right ? 3.0 : 9.0;
        keys.add(at(right ? 1 : 2, "outsine", LOW));
        if (!right) {
            keys.add(at(first - 2.5, "linear", LOW));
        }
        for (double t = first; t <= 87.1; t += 12.0) {
            keys.add(at(t, "outcubic", HIGH));
            keys.add(at(t + 2.0, "linear", HIGH));
            keys.add(at(t + 6.0, "inoutsine", LOW));
            keys.add(at(t + 9.5, "linear", LOW));
        }
        return keys;
    }

    private static final Map<String, Track> RIGHT_HANDED = Map.ofEntries(
        // Dai Funka: tapped, from either hand in turn; hauled back, swelling; hurled
        Map.entry("magu_punch", new Track(right(PUNCH, 13), left(WAITS, 13))),
        Map.entry("magu_charge", new Track(keys(rest(0), HAULED, again(HAULED, 40, "linear", -0.10, 0.04, -0.03, 0.0)), keys(down(0), at(5, "outcubic", guard(5, "outcubic"))), 1.4, 0.0)),
        Map.entry("magu_release", new Track(
            keys(at(0, "linear", again(HAULED, 0, "linear", -0.10, 0.04, -0.03, 0.0)), arm(1, "insine", new double[] {0.70, 0.40, -0.85}, new double[] {-0.4, 1.0, 0.2}, -0.10),
                blow(3, "outsine", 0.17), blow(6, "outsine", 0.18), guard(13, "inoutsine"), rest(22)),
            keys(guard(0, "linear"), again(guard(3, "outsine"), 4, "outsine", -0.20, 0.10, -0.16, 0.0), down(16)))),
        // Meigo: cocked back; straight through them, shaking as they hang on it, thrown up by the burst
        Map.entry("magu_meigo_wind", new Track(keys(rest(0), COCKED), keys(down(0), guard(4, "outcubic")), 1.0, 0.0)),
        Map.entry("magu_meigo", new Track(
            keys(at(0, "linear", COCKED), THROUGH, again(THROUGH, 3, "outsine", 0.05, 0.0, 0.0, 0.0), again(THROUGH, 5, "linear", 0.05, 0.02, 0.01, 0.0),
                again(THROUGH, 7, "linear", 0.06, -0.02, -0.01, 0.0), again(THROUGH, 9, "linear", 0.06, 0.015, 0.01, 0.0), again(THROUGH, 10, "linear", 0.05, 0.0, 0.0, 0.0),
                arm(12, "outcubic", new double[] {0.16, 1.05, -0.9}, UP, -0.05), guard(17, "inoutsine"), rest(24)),
            keys(guard(0, "linear"), again(guard(2, "outsine"), 3, "outsine", -0.16, 0.08, -0.10, 0.0), down(18)))),
        // Ryusei Kazan: the fists pumped up at the sky in turn; both brought down ahead
        Map.entry("magu_sky", new Track(pumped(true), pumped(false))),
        Map.entry("magu_sky_end", new Track(
            keys(at(0, "linear", RAISED), at(1, "linear", RAISED), CALLED, again(CALLED, 8, "outsine", 0.03, 0.0, -0.04, 0.0), rest(15)),
            keys(at(0, "linear", RAISED), at(1, "linear", RAISED), CALLED, again(CALLED, 8, "outsine", 0.03, 0.0, -0.04, 0.0), down(15)))),
        Map.entry("magu_hound", new Track(
            keys(rest(0), GATHERED, UPPER, UPPER_SHUT, again(UPPER, 8, "outcubic", 0.0, 0.08, 0.10, 0.0), again(UPPER, 11, "linear", -0.04, 0.09, 0.08, 0.0), rest(18)),
            keys(down(0), GATHERED, LOWER, LOWER_SHUT, again(LOWER, 8, "outcubic", 0.0, 0.08, -0.12, 0.0), again(LOWER, 11, "linear", -0.04, 0.09, -0.12, 0.0), down(18)))),
        // Bakuretsu Kazan: both fists from over the head to the ground ahead, held there, shaking
        Map.entry("magu_erupt", new Track(
            keys(rest(0), at(2.6, "outsine", RAISED), PRESSED, again(PRESSED, 6, "outsine", 0.03, 0.0, -0.05, 0.0), again(PRESSED, 8, "linear", 0.03, 0.02, -0.04, 0.0),
                again(PRESSED, 10, "linear", 0.03, -0.02, -0.05, 0.0), again(PRESSED, 14, "linear", 0.02, 0.0, -0.05, 0.0), rest(22)),
            keys(down(0), at(2.6, "outsine", RAISED), PRESSED, again(PRESSED, 6, "outsine", 0.03, 0.0, -0.05, 0.0), again(PRESSED, 8, "linear", 0.03, -0.02, -0.05, 0.0),
                again(PRESSED, 10, "linear", 0.03, 0.02, -0.04, 0.0), again(PRESSED, 14, "linear", 0.02, 0.0, -0.05, 0.0), down(22)))),
        Map.entry("magu_melt", new Track(keys(rest(0), FOLDED), keys(down(0), FOLDED))),
        Map.entry("magu_rise", new Track(
            keys(at(0, "linear", FOLDED), OPEN, again(OPEN, 8, "outsine", 0.0, 0.04, -0.03, 0.0), rest(18)),
            keys(at(0, "linear", FOLDED), OPEN, again(OPEN, 8, "outsine", 0.0, 0.04, -0.03, 0.0), down(18)))));

    private static final Map<String, Track> TRACKS = new java.util.HashMap<>(RIGHT_HANDED);

    static {
        for (String clip : new String[] {"magu_punch", "magu_charge", "magu_release"}) {
            TRACKS.put(clip + "_l", other(RIGHT_HANDED.get(clip)));
        }
    }

    /** The move of {@code clip}, null for none. */
    public static Track track(String clip) {
        return TRACKS.get(clip);
    }

    /** The same move from the other hand: the left arm's keys and the right's changed over, but for where each starts and ends. */
    private static Track other(Track track) {
        List<Key> right = new java.util.ArrayList<>(track.left());
        List<Key> left = new java.util.ArrayList<>(track.right());
        Key down = down(0);
        Key rest = rest(0);
        for (int i = 0; i < right.size(); i++) {
            right.set(i, same(right.get(i), down) ? rest(right.get(i).at()) : right.get(i));
        }
        for (int i = 0; i < left.size(); i++) {
            left.set(i, same(left.get(i), rest) ? down(left.get(i).at()) : left.get(i));
        }
        return new Track(right, left, track.tremble(), track.loop());
    }

    private static boolean same(Key a, Key b) {
        return a.q() == b.q();
    }
}
