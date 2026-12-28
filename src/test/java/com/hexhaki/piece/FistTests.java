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
package com.hexhaki.piece;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.fist.KingArt;
import com.hexhaki.piece.fist.KingRules;
import com.hexhaki.piece.fist.MeetArt;
import com.hexhaki.piece.fist.MeetCamera;
import com.hexhaki.piece.fist.MeetPath;
import com.hexhaki.piece.fist.MeetRules;
import com.hexhaki.piece.haki.HakiEnergy;
import com.hexhaki.piece.style.StyleRig;
import java.nio.file.Files;
import java.nio.file.Path;

/** Kingbreaker (fist/KingRules, fist/KingArt) and two fists meeting (fist/MeetRules, MeetPath, MeetCamera, MeetArt), and how they are wired. */
public final class FistTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    private FistTests() {
    }

    public static void main(String[] args) throws Exception {
        punch();
        cone();
        ground();
        strengths();
        tug();
        run();
        path();
        camera();
        art();
        clips();
        wiring();
        Check.done("FistTests");
    }

    /** A hold beats a tap, and each coat the one under it, in everything the punch does. */
    static void punch() {
        KingRules.Coat[] coats = KingRules.Coat.values();
        for (KingRules.Coat coat : coats) {
            Check.that(KingRules.damage(false, 1.0, coat) >= 2.0 * KingRules.damage(true, 0.0, coat), "held in full it deals twice a tap's at least: " + coat);
            Check.that(KingRules.damage(false, 0.0, coat) > KingRules.damage(true, 0.0, coat), "the shortest hold still deals more than a tap: " + coat);
            Check.that(KingRules.range(false, 0.0, coat) > KingRules.range(true, 0.0, coat) && KingRules.range(false, 1.0, coat) > KingRules.range(false, 0.0, coat),
                "a hold goes further, a full one furthest: " + coat);
            Check.that(KingRules.half(false, 1.0, coat) > KingRules.half(true, 0.0, coat) && KingRules.push(false, 1.0, coat) > KingRules.push(true, 0.0, coat),
                "and wider, and throws harder: " + coat);
        }
        for (int c = 1; c < coats.length; c++) {
            for (double charge = 0.0; charge <= 1.0; charge += 0.25) {
                for (boolean tap : new boolean[] {true, false}) {
                    Check.that(KingRules.damage(tap, charge, coats[c]) > KingRules.damage(tap, charge, coats[c - 1])
                        && KingRules.range(tap, charge, coats[c]) > KingRules.range(tap, charge, coats[c - 1])
                        && KingRules.half(tap, charge, coats[c]) > KingRules.half(tap, charge, coats[c - 1]), coats[c] + " deals more, further and wider than " + coats[c - 1]);
                }
            }
        }
        Check.that(KingRules.half(false, 1.0, KingRules.Coat.RYOU) < 45.0 && KingRules.range(false, 1.0, KingRules.Coat.RYOU) < 30.0, "a cone still, and within what is loaded");
        Check.that(KingRules.tapped(0) && KingRules.tapped(KingRules.TAP - 1) && !KingRules.tapped(KingRules.TAP), "a tap ends where the hold begins");
        Check.that(KingRules.charge(KingRules.TAP) == 0.0 && KingRules.charge(KingRules.FULL) == 1.0 && KingRules.charge(1000) == 1.0 && KingRules.charge(-5) == 0.0, "the charge from none to full");
        Check.that(KingRules.cooldown(true) < KingRules.cooldown(false) && KingRules.energy(true) < KingRules.energy(false), "a tap is back sooner and burns less");
        Check.that(KingRules.Coat.byCode(-3) == KingRules.Coat.BARE && KingRules.Coat.byCode(99) == KingRules.Coat.RYOU, "a code out of range is held to the coats there are");
        double near = KingRules.damageAt(40.0, 0.0, 16.0);
        Check.that(near == 40.0 && Math.abs(KingRules.damageAt(40.0, 16.0, 16.0) - 40.0 * (1.0 - KingRules.SPENT)) < 1e-9 && KingRules.damageAt(40.0, 99.0, 16.0) > 0.0, "it wears off along its way, never to nothing");
        double before = -1.0;
        for (double far = 0.0; far <= 16.0; far += 0.5) {
            double at = KingRules.arrives(far, 16.0);
            Check.that(at >= before && at >= 0.0 && at <= KingRules.BLOWN, "the force gets further with time: " + far);
            before = at;
        }
    }

    /** Whoever stands in the cone is under it, whoever stands beside or behind the user is not. */
    static void cone() {
        double range = 16.0;
        double half = 28.0;
        Check.that(KingRules.inside(0, 0, 10, 0, 0, 1, range, half, 0.3), "straight ahead");
        Check.that(!KingRules.inside(0, 0, -5, 0, 0, 1, range, half, 0.3), "never behind");
        Check.that(!KingRules.inside(5, 0, 0.5, 0, 0, 1, range, half, 0.3), "nor beside");
        Check.that(!KingRules.inside(0, 0, 17, 0, 0, 1, range, half, 0.3) && KingRules.inside(0, 0, 16.2, 0, 0, 1, range, half, 0.3), "nor past its reach, a body's own width allowed");
        double edge = 10.0 * Math.tan(Math.toRadians(half));
        Check.that(KingRules.inside(edge - 0.1, 0, 10, 0, 0, 1, range, half, 0.3) && !KingRules.inside(edge + 1.5, 0, 10, 0, 0, 1, range, half, 0.3), "its edge at " + edge);
        Check.that(KingRules.inside(0.2, -0.3, 0.1, 0, 0, 1, range, half, 0.3), "someone against the fist is under it");
        Check.that(!KingRules.inside(0, 0, 0.9, 0, 0, -1, range, half, 0.3), "the other way round, no");
    }

    /** The ground breaks before the user, never under the feet, and no deeper than the punch says. */
    static void ground() {
        int broken = 0;
        for (double along = -4.0; along <= 20.0; along += 0.5) {
            for (double across = -10.0; across <= 10.0; across += 0.5) {
                for (double noise = 0.0; noise <= 1.0; noise += 0.5) {
                    double d = KingRules.breaks(along, across, 16.0, 28.0, KingRules.HELD_DEEP, noise);
                    Check.that(Double.isFinite(d) && d >= 0.0 && d <= KingRules.HELD_DEEP * 1.46, "a sane depth at " + along + ", " + across);
                    Check.that(d == 0.0 || along >= 1.5 && along <= 16.0 * 0.66 + 1e-9, "only before the user and within two thirds of the reach: " + along);
                    broken += d > 0.0 ? 1 : 0;
                }
            }
        }
        Check.that(broken > 60, "it does break the floor (" + broken + ")");
        Check.that(KingRules.breaks(5.0, 0.0, 16.0, 28.0, KingRules.HELD_DEEP, 0.5) > KingRules.breaks(5.0, 0.0, 16.0, 28.0, KingRules.TAP_DEEP, 0.5), "a hold digs deeper than a tap");
    }

    /** What each side brings: no Haki the least, the coat, Ryou far over it; mastery and Legend ranks on top, in increments. */
    static void strengths() {
        Check.that(MeetRules.strength(MeetRules.NONE, 1000, 5.0) == 0, "without Haki there is nothing to bring");
        Check.that(MeetRules.strength(MeetRules.RYOU, 0, 0) > MeetRules.strength(MeetRules.ARMAMENT, 500, 0), "Ryou at its start is over a coat half mastered");
        int before = -1;
        for (int mastery = 0; mastery <= 1000; mastery += 50) {
            int s = MeetRules.strength(MeetRules.RYOU, mastery, 0);
            Check.that(s > before, "every step of mastery counts: " + mastery);
            before = s;
        }
        for (double legend = 0.0; legend <= 10.0; legend += 0.5) {
            int s = MeetRules.strength(MeetRules.RYOU, 1000, legend);
            Check.that(s >= before && s <= MeetRules.MOST, "every Legend rank counts: " + legend);
            before = s;
        }
        int none = 0;
        int coat = MeetRules.strength(MeetRules.ARMAMENT, 400, 0);
        int ryou = MeetRules.strength(MeetRules.RYOU, 400, 0);
        int king = MeetRules.strength(MeetRules.CONQUEROR, 400, 0);
        Check.that(none < coat && coat < ryou && ryou < king, "none, the coat, Ryou, the Conqueror's over it");
        for (int a : new int[] {none, coat, ryou, king, MeetRules.MOST}) {
            for (int b : new int[] {none, coat, ryou, king, MeetRules.MOST}) {
                double wa = MeetRules.weight(a, b);
                double wb = MeetRules.weight(b, a);
                Check.near(wa + wb, 2.0, 1e-9, "the two weights always make 2");
                Check.that(wa >= MeetRules.LEAST && (a <= b || wa > 1.0) && (a != b || wa == 1.0), "the stronger weighs more, even ones alike: " + a + " against " + b);
            }
        }
        double might = 0.0;
        for (int s = 0; s <= MeetRules.MOST; s += 200) {
            double m = MeetRules.might(s, s);
            Check.that(m >= might && m >= 0.25 && m <= 1.6, "the meeting grows with the two of them: " + s);
            might = m;
        }
        Check.that(MeetRules.blow(57.8, 20.0F) == 19.0F && MeetRules.blow(5.0, 20.0F) == 5.0F && MeetRules.blow(5.0, 0.5F) == 0.0F, "the winner's punch never takes the last of the loser's health");
    }

    /** Plays the tug out: who wins with these strengths and these taps a second (both steady), and how long it takes. */
    private static int[] play(int a, int b, double tapsA, double tapsB) {
        double v = 0.0;
        double carryA = 0.0;
        double carryB = 0.0;
        for (int t = 1; t <= MeetRules.GAME_MOST; t++) {
            carryA += tapsA / 20.0;
            carryB += tapsB / 20.0;
            int ta = (int) carryA;
            int tb = (int) carryB;
            carryA -= ta;
            carryB -= tb;
            v = MeetRules.step(v, ta, tb, a, b);
            int w = MeetRules.winner(v, t == MeetRules.GAME_MOST);
            if (w != 0) {
                return new int[] {w, t};
            }
        }
        return new int[] {0, MeetRules.GAME_MOST};
    }

    /** The tug: the faster hand wins at even strengths; the stronger Haki wins at even hands, sooner the further ahead it is; none at all can win, hard. */
    static void tug() {
        int coat = MeetRules.strength(MeetRules.ARMAMENT, 500, 0);
        int ryou = MeetRules.strength(MeetRules.RYOU, 500, 0);
        int legend = MeetRules.strength(MeetRules.RYOU, 1000, 5.0);
        Check.that(play(ryou, ryou, 8, 6)[0] == 1 && play(ryou, ryou, 6, 8)[0] == -1, "even strengths: the faster hand");
        Check.that(play(ryou, ryou, 7, 7)[0] == 0, "even in everything: a draw");
        Check.that(play(ryou, coat, 7, 7)[0] == 1 && play(coat, ryou, 7, 7)[0] == -1, "even hands: Ryou over the coat");
        int slow = play(ryou, coat, 7, 7)[1];
        int quick = play(legend, coat, 7, 7)[1];
        Check.that(quick < slow, "the further ahead, the sooner it is won (" + quick + " against " + slow + " ticks)");
        Check.that(play(coat, ryou, 11, 6)[0] == 1, "the coat still wins over Ryou with much the faster hand");
        Check.that(play(0, coat, 7, 7)[0] == -1 && play(0, coat, 9, 7)[0] == -1, "without Haki a hand as fast, or a little faster, loses");
        Check.that(play(0, coat, 13, 4)[0] == 1, "without Haki it can be won against a slow hand");
        Check.that(play(0, legend, 13, 7)[0] == -1, "never against a legend's who is awake");
        Check.that(play(ryou, ryou, 10, 0)[1] > 20, "nobody wins in a blink, even against nobody (" + play(ryou, ryou, 10, 0)[1] + " ticks)");
        Check.that(MeetRules.winner(0.4, false) == 0 && MeetRules.winner(0.4, true) == 1 && MeetRules.winner(-0.1, true) == -1 && MeetRules.winner(0.0, true) == 0, "time up: whoever is ahead");
        double v = 0.0;
        for (int i = 0; i < 500; i++) {
            v = MeetRules.step(v, 20, 0, legend, 0);
        }
        Check.that(v == 1.0, "the bar never leaves its ends");
    }

    /** The run: back, then in to the fists' touch, never past each other, never in a jump the eye would catch. */
    static void run() {
        for (double from : new double[] {0.8, 2.0, 4.0, 9.0}) {
            for (double back : new double[] {1.0, 2.5, 4.0, 9.0}) {
                if (back < from) {
                    continue;
                }
                int run = MeetRules.run(2.0 * back);
                Check.that(run >= MeetRules.RUN_LEAST && run <= MeetRules.RUN_MOST, "a run of a sane length");
                Check.near(MeetRules.out(0.0, from, back, run), from, 1e-9, "from where they stood");
                Check.near(MeetRules.out(MeetRules.GATHER, from, back, run), back, 1e-9, "to where they run from");
                Check.near(MeetRules.out(MeetRules.GATHER + run, from, back, run), MeetRules.REACH / 2.0, 1e-9, "to the fists' touch as the clock says");
                double last = from;
                for (double t = 0.0; t <= MeetRules.GATHER + run + 60; t += 0.25) {
                    double at = MeetRules.out(t, from, back, run);
                    Check.that(at >= MeetRules.REACH / 2.0 - 1e-9 || at >= from - 1e-9, "never past the other: " + at);
                    Check.that(Math.abs(at - last) < 0.55, "no jump at " + t + " (" + Math.abs(at - last) + ")");
                    last = at;
                }
            }
        }
        legs();
        Check.that(MeetRules.leap(0, 4) == 0.0 && MeetRules.leap(MeetRules.BACK, 4) == 0.0 && MeetRules.leap(MeetRules.BACK / 2.0, 4) > 0.3 && MeetRules.leap(MeetRules.BACK / 2.0, 0.1) == 0.0,
            "the leap back leaves the ground and comes down");
        for (double might = 0.25; might <= 1.6; might += 0.15) {
            // (server/Craters opens a rough ball, a tenth over its radius at most)
            Check.that(MeetRules.beyond(might) - MeetRules.crater(might) * 1.1 > -MeetRules.REACH / 2.0, "the winner stands at the hole's edge, never over it: " + might);
        }
        Check.that(MeetRules.faces(0, 0, 5, 0, 0, 1) && !MeetRules.faces(0, 0, 5, 0, 0, -1) && !MeetRules.faces(0, 0, 0, 0, 0, 1), "each has to look at the other");
    }

    /** The legs in time with the arms, whatever the walk was at: whole strides, the right leg behind as they coil and as the fists touch. */
    static void legs() {
        for (double gap : new double[] {2.0, 8.0, MeetRules.APART, 26.0}) {
            for (double at = 0.0; at < 30.0; at += 0.7) {
                int meets = MeetRules.meets(gap);
                double falls = MeetRules.falls(at);
                Check.that(falls >= -0.4 * MeetRules.WALK && falls <= 0.7 * MeetRules.WALK, "the leap crosses the legs once at the most: " + falls);
                double last = 0.0;
                for (int t = 1; t <= meets + 60; t++) {
                    double on = MeetRules.walked(t, meets, falls);
                    double wide = MeetRules.stride(t, meets, falls);
                    double before = 1.4 * Math.min(1.0, Math.abs(MeetRules.stride(t - 1, meets, falls)));
                    Check.that(on >= last - 0.45 && on - last <= 1.9, "the walk goes on evenly at " + t + " (" + (on - last) + ")");
                    // the leg as the game draws it at the tick's beginning is where the last tick left it
                    double leaps = Math.abs(Math.cos((at + last) * 0.6662) - Math.cos((at + on - wide) * 0.6662)) * before;
                    Check.that(leaps < 0.05, "no leg jumps at " + t + " (" + Math.toDegrees(leaps) + " degrees)");
                    if (t == MeetRules.GATHER || t == meets || t == meets + 40) {
                        Check.that(Math.cos((at + on) * 0.6662) > 0.98, "the right leg behind at " + t);
                    }
                    last = on;
                }
                Check.that(MeetRules.pace(meets - MeetRules.GATHER) >= 1.0, "a runner's strides");
            }
        }
        Check.that(MeetRules.stands(0.0) == MeetRules.STANCE && MeetRules.stands(MeetRules.BREAKS + MeetRules.AFTER) == 0.0, "the winner stands into his blow, and is straight again as the scene ends");
        // the eyes on the other from the leap to the end, the neck never further than a neck goes, never in a jump beside what the shoulders do
        int meets = MeetRules.meets(MeetRules.APART);
        double[] eyes = new double[2];
        for (boolean won : new boolean[] {true, false}) {
            for (double t = 0.0; t < meets + 100; t += 0.5) {
                double over = t - meets - 40.0;
                MeetRules.Beat beat = MeetRules.beat(t, meets, over, won);
                float[] trunk = StylePoser.sample(beat.clip(), (float) beat.tick())[StyleRig.BODY];
                MeetRules.eyes(trunk[3], trunk[4], trunk[6], t, over, eyes);
                Check.that(Math.abs(eyes[0]) <= 35.0 && Math.abs(eyes[1]) <= MeetRules.NECK, "a neck's own way at " + t);
                if (t >= MeetRules.BACK && over < MeetRules.BREAKS) {
                    Check.that(Math.abs(trunk[4] - eyes[1]) < 5.0, "the eyes stay on the other at " + t + " (" + (trunk[4] - eyes[1]) + " degrees off)");
                }
            }
            Check.that(eyes[0] == 0.0 && eyes[1] == 0.0, "looking where he likes again once it is over");
        }
    }

    /** The way both bodies are carried: facing each other, a fist's reach apart as they hold, on the ground under them, pushed with the bar. */
    static void path() {
        float[] flat = new float[MeetPath.HEIGHTS];
        float[] slope = new float[MeetPath.HEIGHTS];
        for (int k = 0; k < flat.length; k++) {
            flat[k] = 64.0F;
            slope[k] = 64.0F + k * 0.25F;
        }
        double c = Math.cos(0.7);
        double s = Math.sin(0.7);
        for (float[] heights : new float[][] {flat, slope}) {
            MeetPath p = new MeetPath(100.0, -40.0, c, s, 2.0, 4.0, MeetRules.REACH / 2.0, 2.0, 4.0, MeetRules.REACH / 2.0, MeetRules.run(8.0), heights);
            double[] a = new double[3];
            double[] b = new double[3];
            double[] was = null;
            for (double t = 0.0; t <= p.meets() + 80; t += 1.0) {
                double v = t < p.meets() + 20 ? 0.0 : Math.min(1.0, (t - p.meets() - 20) / 40.0);
                p.feet(true, t, v, a);
                p.feet(false, t, v, b);
                double gap = Math.hypot(b[0] - a[0], b[2] - a[2]);
                Check.that(gap >= MeetRules.REACH - 1e-6, "never inside each other at " + t + " (" + gap + ")");
                Check.that((b[0] - a[0]) * c + (b[2] - a[2]) * s > 0.0, "never past each other at " + t);
                Check.that(a[1] >= 63.99 && b[1] >= 63.99 && a[1] < 70.0 && b[1] < 70.0, "on their ground at " + t);
                if (t >= p.meets()) {
                    Check.near(gap, MeetRules.REACH, 1e-6, "fist to fist through the whole tug at " + t);
                }
                if (was != null) {
                    Check.that(Math.hypot(a[0] - was[0], a[2] - was[2]) < 1.4, "carried smoothly at " + t);
                }
                was = a.clone();
            }
            p.feet(true, p.meets(), 0.0, a);
            p.feet(true, p.meets() + 50, 1.0, b);
            Check.that((b[0] - a[0]) * c + (b[2] - a[2]) * s > 1.0, "the winner walks the loser back");
            double yaw = Math.toRadians(p.yaw(true));
            Check.that(-Math.sin(yaw) * c + Math.cos(yaw) * s > 0.999, "A faces B");
            yaw = Math.toRadians(p.yaw(false));
            Check.that(-Math.sin(yaw) * c + Math.cos(yaw) * s < -0.999, "B faces A");
        }
    }

    /** The clash is filmed in the third person: never inside a fighter, never a jump between two frames, the fists always before it. */
    static void camera() {
        double[] middle = {0.0, 65.3, 0.0};
        double[] line = {0.6, 0.0, 0.8};
        for (double gap : new double[] {4.0, 8.0, 14.0}) {
            for (double might : new double[] {0.25, 1.0, 1.6}) {
                int touch = MeetRules.meets(gap);
                double won = touch + 90.0;
                double[] eye = new double[3];
                double[] look = new double[3];
                double[] was = null;
                for (double t = 0.0; t <= won + MeetRules.BREAKS + MeetRules.AFTER; t += 0.25) {
                    double fov = MeetCamera.at(t, touch, t < won ? Double.NaN : won, middle, line, gap, might, eye, look);
                    Check.that(fov >= 50.0 && fov <= 75.0, "a calm field of view at " + t);
                    for (int i = 0; i < 3; i++) {
                        Check.that(Double.isFinite(eye[i]) && Double.isFinite(look[i]), "finite at " + t);
                    }
                    double off = Math.hypot(eye[0] * line[2] - eye[2] * line[0], eye[1] - middle[1]);
                    Check.that(off > 1.5, "beside the line they run on, so never inside either of them at " + t + " (" + off + ")");
                    if (was != null) {
                        double moved = Math.sqrt(Math.pow(eye[0] - was[0], 2) + Math.pow(eye[1] - was[1], 2) + Math.pow(eye[2] - was[2], 2));
                        Check.that(moved < 1.3, "no cut or jump at " + t + " (" + moved + ")");
                    }
                    was = eye.clone();
                }
            }
        }
    }

    /** The drawing's cost at its busiest, every number finite, nothing left when it is over. */
    static void art() {
        int[] count = {0};
        boolean[] finite = {true};
        FireMesh.Sink sink = (xyz, argb) -> {
            count[0]++;
            for (double v : xyz) {
                finite[0] &= Double.isFinite(v);
            }
        };
        int hold = 0;
        int punch = 0;
        int meet = 0;
        for (KingRules.Coat coat : KingRules.Coat.values()) {
            int rgb = KingArt.rgb(coat, 0xD23CFF);
            int core = KingArt.core(coat, 0x1A0626);
            for (double age = 0.0; age <= KingRules.LIFE + 4; age += 0.5) {
                count[0] = 0;
                KingArt.hold(sink, 1, 1.4, 3, 0.0, 0.6, 0.8, Math.min(1.0, age / 24.0), age * 2.0, coat, rgb, core, 9);
                hold = Math.max(hold, count[0]);
                count[0] = 0;
                KingArt.punch(sink, 0, 1.4, 1, 0, 0, 1, KingRules.range(false, 1.0, coat), KingRules.half(false, 1.0, coat), age, 1.0, rgb, core, 9);
                punch = Math.max(punch, count[0]);
                Check.that(age <= KingRules.LIFE || count[0] == 0, "nothing of the punch left after its life (" + count[0] + " quads at " + age + ")");
                KingArt.struck(sink, 0, 1, 9, 0, 0, 1, 1.8, age, rgb, core, 9);
            }
        }
        for (double might : new double[] {0.25, 1.0, 1.6}) {
            double last = 0.0;
            for (double age = 0.0; age <= 120.0; age += 1.0) {
                count[0] = 0;
                double v = Math.min(1.0, age / 100.0);
                MeetArt.held(sink, 0, 1.4, 4, 1, 0, 0, age, v, Math.max(0.0, (age - 100.0) / 20.0), might, 0xD23CFF, 0x1A0626, 0xFF3030, 0x100000, 9);
                MeetArt.floor(sink, 0, 0, 4, might, age, age < 100.0 ? -1.0 : age - 100.0, 9, null, null);
                meet = Math.max(meet, count[0]);
                double r = MeetArt.radius(age, might);
                Check.that(r >= 0.0 && r < 3.2 && (age < 8.0 || r > 0.8), "the sphere's size at " + age + " (" + r + ")");
                Check.that(age < 14.0 || Math.abs(r - last) < 0.45, "the sphere beats, never jumps, at " + age);
                last = r;
            }
        }
        // the leap, the launch and the charge of both, one of them close by, and nothing of it left once it is over
        int charge = 0;
        for (double might : new double[] {0.25, 1.0, 1.6}) {
            for (double t = 0.0; t <= MeetRules.GATHER + MeetArt.KICKS + 2; t += 0.5) {
                count[0] = 0;
                for (int side = 0; side < 2; side++) {
                    double z = side == 0 ? 2.6 : 14.0;
                    MeetArt.kick(sink, 0.4, -1.3, z, 0, 1, t - MeetRules.BACK, 0.35, might, 0xD23CFF, 0x1A0626, 40 + side);
                    MeetArt.kick(sink, 0.4, -1.3, z, 0, 1, t - MeetRules.GATHER, 1.0, might, 0xD23CFF, 0x1A0626, 50 + side);
                    if (t > MeetRules.GATHER && t < MeetRules.meets(MeetRules.APART)) {
                        MeetArt.wave(sink, 0.4, -1.3, z, 0, 1, (t - MeetRules.GATHER) / MeetRules.run(MeetRules.APART), t, might, 0xD23CFF, 0x1A0626, 9 + side);
                    }
                }
                charge = Math.max(charge, count[0]);
                Check.that(t < MeetRules.GATHER + MeetArt.KICKS || count[0] == 0, "no dust left at " + t + " (" + count[0] + ")");
            }
        }
        Check.that(charge < 5000, "a cheap charge: " + charge + " quads");
        Check.that(finite[0], "every corner finite");
        Check.that(hold < 1500 && punch < 5000 && meet < 5000, "cheap: a held fist " + hold + ", a punch " + punch + ", two fists " + meet + " quads");
        System.out.println("  quads at most: held " + hold + ", punch " + punch + ", meeting " + meet + ", charge " + charge);
    }

    /** The clips are there, and none of a player's keys a leg or the head. */
    static void clips() throws Exception {
        Path anims = Path.of("src/main/resources/assets/hexhaki/player_animation");
        for (String clip : new String[] {"fist_hold", "fist_tap", "fist_throw", "fist_gather", "fist_dash", "fist_swing", "fist_press", "fist_give", "fist_win"}) {
            Path file = anims.resolve(clip + ".json");
            Check.that(Files.exists(file), clip + " is there");
            String json = Files.readString(file);
            Check.that(!json.contains("\"rightLeg\"") && !json.contains("\"leftLeg\"") && !json.contains("\"head\""), clip + " leaves the legs and the head to the game");
        }
        int posed = 0;
        try (java.util.stream.Stream<Path> all = Files.list(anims)) {
            for (Path file : all.filter(f -> f.toString().endsWith(".json")).sorted().toList()) {
                String clip = file.getFileName().toString().replace(".json", "");
                if (StylePoser.posed(clip)) {
                    same(clip, Files.readString(file));
                    posed++;
                }
            }
        }
        Check.that(posed > 60, "every clip an effect follows the hand of is looked at (" + posed + ")");
        // against each other: neither fist leaves the middle, however they lean
        for (int t = 0; t < 300; t += 3) {
            double[] fist = StyleRig.limb(StylePoser.sample("fist_press", t), StyleRig.RIGHT_ARM, 0.0, 1.0, 0.0);
            Check.that(Math.abs(fist[1] - 1.27) < 0.06 && Math.abs(fist[2] - 0.71) < 0.06 && Math.abs(fist[0]) < 0.10, "the fist held at the middle at " + t + ": " + java.util.Arrays.toString(fist));
        }
        double[] hits = StyleRig.limb(StylePoser.sample("fist_swing", MeetRules.SWING), StyleRig.RIGHT_ARM, 0.0, 1.0, 0.0);
        Check.that(Math.abs(hits[1] - 1.27) < 0.06 && Math.abs(hits[2] - 0.71) < 0.06, "the swing ends where the fists meet: " + java.util.Arrays.toString(hits));
        // held: the hand up beside the ear, out to the right and behind the shoulder, further back the fuller it is
        double[] first = StyleRig.limb(StylePoser.sample("fist_hold", 9.0F), StyleRig.RIGHT_ARM, 0.0, 0.95, 0.0);
        double[] full = StyleRig.limb(StylePoser.sample("fist_hold", KingRules.FULL), StyleRig.RIGHT_ARM, 0.0, 0.95, 0.0);
        Check.that(first[1] > 1.45 && first[0] < -0.45 && first[2] < 0.0 && full[2] < first[2] - 0.05, "the fist cocked beside the ear: " + java.util.Arrays.toString(full));
    }

    /** The keyframes an effect finds the hand by are the ones the player plays: without them it is drawn on an arm that hangs. */
    private static void same(String clip, String json) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\{\\s*\"tick\":\\s*(\\d+),\\s*\"easing\":\\s*\"\\w+\",\\s*\"rightArm\":\\s*\\{\\s*\"(pitch|yaw|roll|bend)\":\\s*(-?[\\d.]+)").matcher(json);
        int keys = 0;
        while (m.find()) {
            float[][] pose = StylePoser.sample(clip, Integer.parseInt(m.group(1)));
            float is = pose[StyleRig.RIGHT_ARM][java.util.List.of("pitch", "yaw", "roll", "bend").indexOf(m.group(2)) + 3];
            Check.that(Math.abs(is - Double.parseDouble(m.group(3))) < 0.01, clip + ": " + m.group(2) + " at tick " + m.group(1) + " is " + m.group(3) + ", the effects have " + is);
            keys++;
        }
        Check.that(keys > 0 || !json.contains("\"rightArm\""), clip + ": its right arm's keyframes read");
    }

    /** The parts reach each other: the key, the wire, the camera, what a meeting stops, and what cannot strand anybody in it. */
    static void wiring() throws Exception {
        String style = Files.readString(SRC.resolve("server/StyleServer.java"));
        Check.that(style.contains("Kingbreaker.DOWN") && style.contains("Kingbreaker.UP"), "the key reaches the server");
        String net = Files.readString(SRC.resolve("network/PieceNetwork.java"));
        Check.that(net.contains("S2CFistClash"), "the meeting reaches the clients");
        String input = Files.readString(SRC.resolve("client/StyleInput.java"));
        Check.that(input.contains("Kingbreaker.DOWN") && input.contains("Kingbreaker.UP"), "pressed and let go, so a tap and a hold");
        String cam = Files.readString(SRC.resolve("client/dragon/DragonCamera.java"));
        Check.that(cam.contains("MeetFx.camera("), "the meeting has the camera");
        String lock = Files.readString(SRC.resolve("client/BodyLock.java"));
        Check.that(lock.contains("MeetFx"), "the taps go to the meeting and the feet stand still in it");
        Check.that(lock.contains("before = com.hexhaki.piece.client.fist.MeetFx.own("), "whoever is beaten in the first person gets up in it, never in the scene's camera");
        String meet = Files.readString(SRC.resolve("server/FistClash.java"));
        Check.that(meet.contains("if (!here(m, m.a) || !here(m, m.b) || age < 0) {") && meet.contains("!party.m_213877_() && party.m_9236_() == m.level")
            && meet.contains("ServerStoppingEvent"), "either of them dead, gone or in another world ends it at once");
        for (String clash : new String[] {"server/FistClash.java", "server/ConquerorClash.java"}) {
            String text = Files.readString(SRC.resolve(clash));
            Check.that(text.contains("if (phase == S2C" + (clash.contains("Fist") ? "FistClash" : "ConquerorClash") + ".GONE || "),
                "whoever is left hears that it is over though the other is out of the world: " + clash);
        }
        Check.that(HakiEnergy.coat(true, 0) > 0.0, "the coat it borrows burns energy like any other");
    }
}
