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
package com.hexhaki.piece.supa;

import static com.hexhaki.piece.style.OwnArms.EDGE;
import static com.hexhaki.piece.style.OwnArms.HOOK;
import static com.hexhaki.piece.style.OwnArms.again;
import static com.hexhaki.piece.style.OwnArms.arm;
import static com.hexhaki.piece.style.OwnArms.at;
import static com.hexhaki.piece.style.OwnArms.down;
import static com.hexhaki.piece.style.OwnArms.keys;
import static com.hexhaki.piece.style.OwnArms.rest;
import static com.hexhaki.piece.style.OwnArms.swung;

import com.hexhaki.piece.style.OwnArms.Key;
import com.hexhaki.piece.style.OwnArms.Track;
import java.util.List;
import java.util.Map;

/**
 * The Supa Supa no Mi through one's own eyes: both arms, each blow on the very ticks of its clip (tools/supa_anims.py) and in its direction,
 * swung about the shoulder across the whole of the view (style/OwnArms). An arm blade cuts with the outside of the forearm, so it goes from
 * across the chest out to its own side; the finger blades hook under the fist and rake that way.
 */
public final class SupaArms {
    private SupaArms() {
    }

    /** The other hand held ready, low in its own corner. */
    private static Key guard(double at, String ease) {
        return arm(at, ease, new double[] {-0.02, 0.13, -1.0}, new double[] {-0.35, 1.0, 0.0}, -0.10);
    }

    private static Key rake(double at, String ease, double way, double angle) {
        return swung(at, ease, way, angle, HOOK, 0.30, 0.0);
    }

    private static Key cut(double at, String ease, double way, double angle) {
        return swung(at, ease, way, angle, EDGE, 0.33, 0.0);
    }

    /** The blade held across the chest, its whole length in the view. */
    private static final Key HELD = swung(5, "outcubic", 14, -44, EDGE, 0.46, -0.02);
    /** Both forearms crossed before the face; the same, closer, for a guard. */
    private static final Key CROSSED = arm(3, "outcubic", new double[] {-0.38, 0.52, -0.76}, new double[] {-0.45, 0.35, 0.8}, -0.04);
    private static final Key SHUT = arm(4, "outsine", new double[] {-0.36, 0.60, -0.72}, new double[] {-0.45, 0.35, 0.8}, -0.12);
    /** The drills, side by side, their points toward the crosshair. */
    private static final Key DRILLING = arm(5, "outcubic", new double[] {-0.10, 0.25, -1.0}, new double[] {0.0, 1.0, 0.0}, 0.0);
    /** An arm swung ahead with a stride, and back. */
    private static final Key FORE = arm(4, "inoutsine", new double[] {-0.38, 0.24, -1.0}, new double[] {0.3, 1.0, 0.0}, -0.06);
    private static final Key BACK = arm(4, "inoutsine", new double[] {0.24, 0.06, -1.0}, new double[] {-0.3, 1.0, 0.0}, -0.22);
    /** The blades out wide, at the whirl's end. */
    private static final Key WIDE = cut(32, "blow", 4, 19);
    /** The whirl (tools/supa_anims.py: from tick 4 to 30): a cut by each blade in turn, so long apart, so long across. */
    private static final double TURN = 5.2;
    private static final double ACROSS = 3.0;

    /** The whirl's cuts pass low, under what they are to strike: they go on for a second and more. */
    private static Key low(double at, String ease, double angle) {
        return swung(at, ease, 6, angle, EDGE, 0.17, 0.0);
    }

    private static List<Key> whirl(boolean right) {
        List<Key> keys = keys(right ? rest(0) : down(0), low(4, "outsine", -52));
        for (double t = right ? 4.0 : 4.0 + TURN / 2.0; t + TURN <= 30.1; t += TURN) {
            keys.add(low(t, "linear", -52));
            keys.add(low(t + ACROSS, "blow", 24));
            keys.add(low(t + TURN, "inoutsine", -52));
        }
        keys.add(low(30, "linear", -52));
        keys.add(WIDE);
        keys.add(cut(35, "outsine", 4, 23));
        keys.add(right ? rest(42) : down(42));
        return keys;
    }

    private static final Map<String, Track> TRACKS = Map.ofEntries(
        // Spar Claw: a rake down across, the other hand's, both hauled up, both thrown out wide
        Map.entry("supa_claw_1", new Track(
            keys(rest(0), rake(1.2, "outsine", 206, -42), rake(4, "blow", 206, 40), rake(6.5, "outsine", 206, 43), rest(14)),
            keys(down(0), guard(3, "outsine"), guard(8, "linear"), down(14)))),
        Map.entry("supa_claw_2", new Track(
            keys(rake(0, "linear", 206, 43), guard(3, "inoutsine"), guard(8, "linear"), rest(14)),
            keys(guard(0, "linear"), rake(1.2, "outsine", 206, -42), rake(4, "blow", 206, 40), rake(6.5, "outsine", 206, 43), down(14)))),
        Map.entry("supa_claw_3", new Track(
            keys(guard(0, "linear"), rake(1.2, "outsine", 98, -30), rake(4, "blow", 98, 22), rake(6.5, "outsine", 98, 25), rest(14)),
            keys(rake(0, "linear", 206, 43), rake(1.2, "outsine", 98, -30), rake(4, "blow", 98, 22), rake(6.5, "outsine", 98, 25), down(14)))),
        Map.entry("supa_claw_4", new Track(
            keys(rake(0, "linear", 98, 25), rake(1.8, "outsine", 8, -50), rake(6, "blow", 8, 20), rake(9, "outsine", 8, 24), rest(18)),
            keys(rake(0, "linear", 98, 25), rake(1.8, "outsine", 8, -50), rake(6, "blow", 8, 20), rake(9, "outsine", 8, 24), down(18)))),
        // Flying Slash: off the right arm, off the left, held and let go
        Map.entry("supa_slash_r", new Track(
            keys(rest(0), cut(1.2, "outsine", 14, -56), cut(4, "blow", 14, 19), cut(7, "outsine", 14, 23), rest(14)),
            keys(down(0), down(14)))),
        Map.entry("supa_slash_l", new Track(
            keys(rest(0), again(rest(2), 2, "outsine", -0.10, 0.04, -0.06, 0.0), rest(9)),
            keys(down(0), cut(1.2, "outsine", 14, -56), cut(4, "blow", 14, 19), cut(7, "outsine", 14, 23), down(14)))),
        Map.entry("supa_draw", new Track(
            keys(rest(0), HELD), keys(down(0), down(5)), 1.0, 0.0)),
        Map.entry("supa_release", new Track(
            keys(at(0, "linear", HELD), swung(1.2, "outsine", 8, -62, EDGE, 0.40, -0.06), cut(4.2, "blow", 8, 19), cut(9, "outsine", 8, 23), rest(18)),
            keys(down(0), down(18)))),
        // Atomic Spar: the blades crossed before the face and ripped apart
        Map.entry("supa_spar", new Track(
            keys(rest(0), CROSSED, again(CROSSED, 4.2, "insine", -0.12, -0.05, 0.0, 0.0), cut(7, "blow", 338, 19), cut(11, "outsine", 338, 23), rest(20)),
            keys(down(0), CROSSED, again(CROSSED, 4.2, "insine", -0.12, -0.05, 0.0, 0.0), cut(7, "blow", 338, 19), cut(11, "outsine", 338, 23), down(20)))),
        // Spiral Hollow: both drills drawn back and driven ahead, side by side under the crosshair; the last thrust
        Map.entry("supa_drill", new Track(
            keys(rest(0), again(DRILLING, 3, "outsine", -0.55, 0.10, -0.05, 0.0), at(5, "outcubic", DRILLING)),
            keys(down(0), again(DRILLING, 3, "outsine", -0.55, 0.10, -0.05, 0.0), at(5, "outcubic", DRILLING)), 1.1, 0.0)),
        Map.entry("supa_drill_end", new Track(
            keys(at(0, "linear", DRILLING), again(DRILLING, 1.2, "outsine", -0.50, 0.12, 0.0, 0.0), again(DRILLING, 3.6, "blow", 0.14, -0.06, -0.03, 0.0),
                again(DRILLING, 8, "outsine", 0.11, -0.06, -0.03, 0.0), rest(16)),
            keys(at(0, "linear", DRILLING), again(DRILLING, 4, "outsine", -0.45, 0.16, -0.12, 0.0), down(12)))),
        // Atomic Spurt: the arms swung with the strides; the whirl
        Map.entry("supa_skate", new Track(
            keys(rest(0), BACK, at(13, "inoutsine", FORE), at(22, "inoutsine", BACK), at(31, "inoutsine", FORE), at(40, "inoutsine", BACK)),
            keys(down(0), at(4, "inoutsine", FORE), at(13, "inoutsine", BACK), at(22, "inoutsine", FORE), at(31, "inoutsine", BACK), at(40, "inoutsine", FORE)))),
        Map.entry("supa_stride", new Track(
            keys(at(0, "linear", BACK), at(9, "inoutsine", FORE), at(18, "inoutsine", BACK), at(27, "inoutsine", FORE), at(36, "inoutsine", BACK)),
            keys(at(0, "linear", FORE), at(9, "inoutsine", BACK), at(18, "inoutsine", FORE), at(27, "inoutsine", BACK), at(36, "inoutsine", FORE)), 0.0, 36.0)),
        Map.entry("supa_spin", new Track(
            keys(rest(0), cut(2, "outsine", 6, -54), cut(6.5, "blow", 6, 19), cut(10, "outsine", 6, 23), rest(18)),
            keys(down(0), cut(2, "outsine", 6, -54), cut(6.5, "blow", 6, 19), cut(10, "outsine", 6, 23), down(18)))),
        // Spider: drawn in behind both forearms, then opened out; let out: curled, then thrown wide
        Map.entry("supa_spider", new Track(
            keys(rest(0), SHUT, cut(7, "blow", 334, 19), cut(11, "outsine", 334, 23), rest(18)),
            keys(down(0), SHUT, cut(7, "blow", 334, 19), cut(11, "outsine", 334, 23), down(18)))),
        Map.entry("supa_burst", new Track(
            keys(rest(0), at(3, "outsine", CROSSED), cut(6, "blow", 20, 19), cut(10, "outsine", 20, 23), rest(18)),
            keys(down(0), at(3, "outsine", CROSSED), cut(6, "blow", 20, 19), cut(10, "outsine", 20, 23), down(18)))),
        // Sparkling Daisy: the blade held across the body for the run, drawn through them, still, let fall; and back
        Map.entry("supa_daisy", new Track(keys(rest(0), at(3, "outcubic", HELD)), keys(down(0), down(3)), 0.5, 0.0)),
        Map.entry("supa_daisy_cut", new Track(
            keys(at(0, "linear", HELD), cut(3, "blow", 4, 19), cut(13, "outsine", 4, 23), again(rest(16), 17, "inoutsine", -0.05, 0.06, -0.10, 0.0), rest(26)),
            keys(down(0), down(26)))),
        Map.entry("supa_daisy_back", new Track(
            keys(cut(0, "linear", 4, 23), cut(3, "inoutsine", 18, -56), cut(7.5, "blow", 18, 19), cut(14, "outsine", 18, 23), rest(24)),
            keys(down(0), down(24)))),
        // Spar Break: the blades cut across one after the other for as long as the body whirls, then stand out wide
        Map.entry("supa_break", new Track(whirl(true), whirl(false))),
        Map.entry("supa_break_end", new Track(
            keys(at(0, "linear", WIDE), again(WIDE, 4, "outsine", 0.05, 0.03, 0.02, 0.0), rest(14)),
            keys(at(0, "linear", WIDE), again(WIDE, 4, "outsine", 0.05, 0.03, 0.02, 0.0), down(14)))));

    /** The move of {@code clip}, null for none. */
    public static Track track(String clip) {
        return TRACKS.get(clip);
    }
}
