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

import com.hexhaki.piece.haki.ConquerorClashRules;

import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.BoltMesh;
import com.hexhaki.piece.haki.BoltPainter;
import com.hexhaki.piece.haki.ConquerorBolts;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.DrawCrackle;
import com.hexhaki.piece.haki.SparkRules;
import com.hexhaki.piece.haki.Sphere;
import com.hexhaki.piece.haki.Jag;
import java.util.ArrayList;
import java.util.List;

/** 2.1.1: the Haki lightning's shapes (Jag) and the Conqueror's bolts keep the original's contract. */
public final class LightningTests {
    public static void main(String[] args) {
        jag();
        conqueror();
        bolts();
        mesh();
        painter();
        crackle();
        landing();
        storms();
        sphere();
        landings();
        tinted();
        stunFall();
        stunView();
        conquerorStun();
        conquerorMix();
        sparks();
        sparkRules();
        lightningSounds();
        culled();
        solid3d();
        lance();
        Check.done("LightningTests");
    }

    /** Lightning sparks off the body with a move alone: never by itself, nor with a pose, a step, a flight, a dodge, a blow taken or a kiss. */
    static void sparkRules() {
        for (String none : new String[] {"armament_activate", "acoc_activate", "observation_activate", "observation_dodge_left", "haki_knockdown_left", "haki_pain_clutch",
            "kiss_lips", "kiss_hands_her", "carry_hold", "cradle_hold", "gear5_stance", "gear5_run", "gear5_jump", "gear5_land", "gear5_bounce", "gear5_dodge_backflip",
            "nika_fallen", "light_idle", "light_walk", "light_fly", "pika_laser_end", "sword_draw", "sword_draw_yoru", "sword_sheathe", "sword_guard_mace", "sword_idle",
            "gun_reload", "rifle_walk", "ito_sky_swinging", "ito_sky_run", "phoenix_semi_hover", "supa_stride", "soru_ride", "style_black_leg_stance", "thragg_victim_haki",
            "rage_grief", "__clear__", ""}) {
            Check.that(!SparkRules.strikes(none), "no lightning off the body with " + none);
        }
        Check.that(!SparkRules.strikes(null), "no lightning off the body with no clip at all");
        for (String move : new String[] {"gura_punch", "gura_slam", "magu_erupt", "magu_punch", "pika_laser_charge", "pika_z_kick", "hie_ice_age", "mochi_punch_1", "mera_fist",
            "ito_sky_leap", "ito_slash_1", "phoenix_bullets", "supa_claw_1", "uo_blast_breath", "lucci_shigan", "gomu_jet_punch", "gear5_pistol", "gear5_don_gun_left",
            "style_brawler_meteor_throw", "sword_kesa", "sword_draw_cut", "sword_release", "soru_beam", "galaxy_release", "conqueror_release", "rifle_fire_2"}) {
            Check.that(SparkRules.strikes(move), "lightning with " + move);
        }
        String aura = read("src/main/java/com/hexhaki/piece/server/ConquerorAura.java");
        Check.that(aura.contains("if (!SparkRules.strikes(name) || !awakened(player)) {") && aura.split("SPARKS, Vec3", -1).length == 2 && !aura.contains("SubscribeEvent"),
            "only a move sparks: nothing on a clock of its own");
        Check.that(read("patch/PiecePatch.java").contains("RYOU_FX, \"zap\", 2}"), "no crackle heard at rest either");
    }

    /** What sparks off the Conqueror's user is the release's own lightning cut short: its thickness where it leaves the body, its burn. */
    static void sparks() {
        double least = 1.0E9;
        double most = 0.0;
        for (ConquerorStorm.Strand strand : ConquerorStorm.release(500, 5L, false)) {
            most = Math.max(most, strand.widths()[strand.widths().length / 4]);
            least = Math.min(least, strand.duration());
        }
        for (long seed = 0; seed < 60; seed++) {
            for (List<Bolt> bolts : List.of(com.hexhaki.piece.haki.ConquerorSparks.body(4, 1.8, 0.6, seed),
                com.hexhaki.piece.haki.ConquerorSparks.blade(new double[] {0, 1, 0}, new double[] {0, 1, 2}, 6, 0.0, seed))) {
                Check.that(bolts.size() >= 8 && bolts.size() <= 24, "a few bolts, each a body and its rim: " + bolts.size());
                double thick = 0.0;
                int burn = 0;
                for (Bolt bolt : bolts) {
                    burn = Math.max(burn, bolt.duration);
                    for (float w : bolt.widths) {
                        thick = Math.max(thick, w);
                    }
                }
                Check.that(thick > 0.1 && thick < 0.25 && thick < most * 1.5, "as thick as the release where it leaves the body: " + thick + ", " + most);
                Check.that(burn >= least - 2, "burning as long: " + burn + " of " + least);
            }
        }
    }

    static void jag() {
        double[] a = {0, 1, 0};
        double[] b = {6, 2, 1};
        for (int levels = 0; levels <= 3; levels++) {
            double[] path = Jag.path(a, b, levels, 0.2, 42L);
            Check.that(path.length == ((1 << levels) + 1) * 3, "a jag of " + levels + " levels has 2^levels + 1 points");
            Check.near(path[0], 0, 1e-12, "the bolt starts exactly at A");
            Check.near(path[path.length - 3], 6, 1e-12, "the bolt ends exactly at B");
            Check.near(path[path.length - 2], 2, 1e-12, "the bolt ends exactly at B (y)");
        }
        double[] one = Jag.path(a, b, 3, 0.2, 7L);
        double[] two = Jag.path(a, b, 3, 0.2, 7L);
        Check.that(java.util.Arrays.equals(one, two), "the same ends and seed give the same bolt (layers stay glued)");
        double[] other = Jag.path(a, b, 3, 0.2, 8L);
        Check.that(!java.util.Arrays.equals(one, other), "another seed gives another bolt");
        double length = Math.sqrt(36 + 1 + 1);
        for (int i = 0; i < one.length / 3; i++) {
            double t = i / (double) (one.length / 3 - 1);
            double[] onLine = {6 * t, 1 + t, t};
            double off = Math.sqrt(Math.pow(one[i * 3] - onLine[0], 2) + Math.pow(one[i * 3 + 1] - onLine[1], 2) + Math.pow(one[i * 3 + 2] - onLine[2], 2));
            Check.that(off < length * 0.45, "a crackled bolt never strays wildly from its line (point " + i + ": " + off + ")");
        }
        double[] straight = Jag.path(new double[] {0, 0, 0}, new double[] {0, 5, 0}, 2, 0.2, 3L);
        for (double value : straight) {
            Check.that(!Double.isNaN(value), "a vertical bolt is well defined");
        }
        Check.that(Jag.levels(0.2) == 0 && Jag.levels(1.0) == 1 && Jag.levels(3.0) == 2 && Jag.levels(9.0) == 3, "longer segments crackle more");
        Check.near(Jag.taper(0, 0.55), 1.0, 1e-9, "full width at the root");
        Check.near(Jag.taper(1, 0.55), 0.55, 1e-9, "thin at the tip");
        Check.that(Jag.taper(0.5, 0.55) < 1.0 && Jag.taper(0.5, 0.55) > 0.55, "the taper runs between");
        long s1 = Jag.seed(1, 2, 3, 4, 5, 6, 9);
        long s2 = Jag.seed(1.001, 2, 3, 4, 5, 6, 9);
        Check.that(s1 == s2, "ends within 1/64 of a block share a seed");
        Check.that(s1 != Jag.seed(4, 5, 6, 1, 2, 3, 9), "a reversed segment is another bolt");
    }

    /** 2.2.6: lightning laid on a player's body moves out onto the shell round it; what is outside stays where it is. */
    static void offBody() {
        double[] on = {0.1, 1.2, 0.0, 0.3, 0.6, 0.1, 5.0, 2.0, 0.0};
        double[] off = ConquerorBolts.offBody(on);
        Check.that(off != on && on[0] == 0.1, "a new array, the old one untouched");
        for (int i = 0; i < 2; i++) {
            Check.near(ConquerorBolts.through(off[i * 3], off[i * 3 + 1], off[i * 3 + 2]), 1.0, 1e-6, "on the shell");
        }
        Check.that(off[6] == 5.0 && off[7] == 2.0, "a point outside the shell stays");
        double[] free = {4, 1, 0, 6, 1, 0};
        Check.that(ConquerorBolts.offBody(free) == free, "nothing inside: the same array");
        double[] middle = ConquerorBolts.offBody(new double[] {0, ConquerorBolts.CENTRE, 0, 3, 1, 0});
        Check.that(!Double.isNaN(middle[1]) && middle[1] > ConquerorBolts.CENTRE, "the very middle goes up");
    }

    static void conqueror() {
        offBody();
        for (boolean dome : new boolean[] {false, true}) {
            for (float charge : new float[] {0.04F, 0.3F, 0.6F, 1.0F}) {
                for (int mastery : new int[] {0, 400, 1000}) {
                    double radius = 5.0 + (10.0 + 40.0 * mastery / 1000.0 - 5.0) * Math.max(0, Math.min(1, (charge - 0.04) / 0.96));
                    long seed = 1234L + mastery * 31L + (long) (charge * 100);
                    List<double[]> bolts = ConquerorBolts.generate(charge, mastery, seed, dome, radius);
                    List<double[]> again = ConquerorBolts.generate(charge, mastery, seed, dome, radius);
                    Check.that(bolts.size() == again.size(), "the bolts are a pure function of the seed (count)");
                    for (int i = 0; i < bolts.size(); i++) {
                        Check.that(java.util.Arrays.equals(bolts.get(i), again.get(i)), "the bolts are a pure function of the seed (shape)");
                    }
                    int mains = ConquerorBolts.count(charge, mastery, dome);
                    Check.that(bolts.size() >= mains, "at least the main bolts");
                    Check.that(dome ? mains >= 3 && mains <= 7 : mains >= 1 && mains <= 3, "main bolt count in range");
                    for (int i = 0; i < mains; i++) {
                        double[] bolt = bolts.get(i);
                        int points = bolt.length / 3;
                        Check.that(points >= 3 && points <= 2 * ConquerorBolts.MOST_POINTS - 1,
                            "a main bolt has 3.." + (2 * ConquerorBolts.MOST_POINTS - 1) + " points (" + points + ")");
                        double through = ConquerorBolts.through(bolt[0], bolt[1], bolt[2]);
                        boolean foot = Math.abs(bolt[1] - (ConquerorBolts.FLOOR + 0.15)) < 1e-9 && through <= 1.0 + 1e-9;
                        Check.that(through >= 0.95 && through <= 1.07 || foot,
                            "2.2.6: it starts on the shell round the body, never at the body (" + through + ")");
                        Check.that(Math.hypot(bolt[0], bolt[2]) >= 0.6 || bolt[1] >= 2.6,
                            "not in the player, nor just over the head (" + Math.hypot(bolt[0], bolt[2]) + ", " + bolt[1] + ")");
                        for (int p = 1; p < points; p++) {
                            Check.that(ConquerorBolts.through(bolt[p * 3], bolt[p * 3 + 1], bolt[p * 3 + 2]) >= 0.8,
                                "2.2.6: and never runs back through the body");
                        }
                        double tx = bolt[bolt.length - 3];
                        double ty = bolt[bolt.length - 2] - ConquerorBolts.CENTRE;
                        double tz = bolt[bolt.length - 1];
                        double tip = Math.sqrt(tx * tx + ty * ty + tz * tz);
                        boolean ground = bolt[bolt.length - 2] <= ConquerorBolts.FLOOR + 0.6;
                        Check.that(tip <= radius * 1.02 + 0.6 && (tip >= radius * 0.81 || ground && Math.hypot(tx, tz) >= radius * 0.3 - 1e-6),
                            "it reaches out to the sphere, or strikes down and runs out along the ground (" + tip + " of " + radius + ")");
                        for (int p = 0; p < points; p++) {
                            Check.that(bolt[p * 3 + 1] >= ConquerorBolts.FLOOR - 1e-9 && bolt[p * 3 + 1] <= ConquerorBolts.CENTRE + radius + 3.0,
                                "a bolt never goes under the ground (" + bolt[p * 3 + 1] + ")");
                            Check.that(!Double.isNaN(bolt[p * 3]) && !Double.isNaN(bolt[p * 3 + 1]) && !Double.isNaN(bolt[p * 3 + 2]), "no NaN");
                        }
                    }
                    for (int i = mains; i < bolts.size(); i++) {
                        double[] fork = bolts.get(i);
                        Check.that(fork.length >= 6, "a fork has at least two points");
                    }
                }
            }
        }
    }

    /** 2.1.5: a 3D bolt's shape and kinds. */
    static void bolts() {
        Check.that(Bolt.kindOf(0xEC050307) == Bolt.BODY, "the original's near-black beam is the bolt's body");
        Check.that(Bolt.kindOf(0xFFFF1433) == Bolt.CORE, "its red beam is the core");
        Check.that(Bolt.kindOf(0xFFFF7889) == Bolt.HEART, "its pale pink beam is the hot heart");
        Check.that(Bolt.kindOf(0x582A0008) == Bolt.AURA, "its faint crimson beam is an aura");
        Check.that(Bolt.kindOf(0xD23E5BFF) == Bolt.CORE && Bolt.kindOf(0xC260D9FF) == Bolt.CORE, "the Galaxy Fist's blue and cyan are cores");
        double[] a = {0, 1, 0};
        double[] b = {3, 2, 1};
        Bolt one = Bolt.crackled(a, b, 0.05F, 1.0F, 0xFFFF1433, 0, 14, 0.4F, 77L, 0.22);
        Bolt two = Bolt.crackled(a, b, 0.02F, 1.0F, 0xFFFF7889, 0, 14, 0.4F, 77L, 0.22);
        Check.that(java.util.Arrays.equals(one.points, two.points), "strokes on one segment with one seed crackle as one bolt");
        Check.near(one.points[0], 0, 1e-12, "a stroke starts exactly at A");
        Check.near(one.points[one.points.length - 3], 3, 1e-12, "a stroke ends exactly at B");
        double length = Math.sqrt(9 + 1 + 1);
        Check.that(length / (one.count() - 1) <= Bolt.PIECE + 1e-9 || one.count() - 1 == 1 << Bolt.MOST_LEVELS, "pieces no longer than PIECE");
        Check.near(one.widths[0], 0.05, 1e-6, "full width at the root");
        Check.near(one.widths[one.count() - 1], 0.05, 1e-6, "full width at the end: a chain stays joined");
        double[] here = new double[3];
        double[] there = new double[3];
        one.dancing(0, 6.0, here);
        Check.that(here[0] == one.points[0] && here[1] == one.points[1], "the ends never dance");
        one.dancing(3, 1.0, here);
        one.dancing(3, 1.9, there);
        Check.that(java.util.Arrays.equals(here, there), "the dance holds a shape for two ticks");
        one.dancing(3, 2.1, there);
        Check.that(!java.util.Arrays.equals(here, there), "and then takes a new one");
        Bolt pointed = one.pointed();
        Check.that(pointed.widths[pointed.count() - 1] < one.widths[one.count() - 1] * 0.3, "a free end comes to a point");
        Check.that(pointed.widths[pointed.count() - 1] == 0.0F, "2.2.6: a needle, not a square stub");
        Check.near(pointed.widths[0], one.widths[0], 1e-6, "but not at its root");
    }

    /** 2.1.5: the frame's geometry: every quad faces the eye, nothing out of its life, no NaN from any side. */
    static void mesh() {
        double[] a = {-1.5, 1.2, 4};
        double[] b = {1.5, 1.7, 4.4};
        List<Bolt> bolts = new ArrayList<>();
        BoltPainter.strokes(a, b, 0.176F, 0xEC050307, 14, 0, true, 9L, bolts);
        BoltPainter.strokes(a, b, 0.054F, 0xFFFF1433, 14, 0, true, 9L, bolts);
        BoltPainter.strokes(a, b, 0.014F, 0xFFFF7889, 12, 0, false, 9L, bolts);
        BoltPainter.strokes(a, b, 0.13F, 0x582A0008, 15, 0, false, 9L, bolts);
        double pixel = 2.0 * Math.tan(Math.toRadians(35)) / 1080;
        int[] counts = new int[2];
        for (Bolt bolt : bolts) {
            for (double age : new double[] {0.1, 0.5, 2, 5, 9, 13.9}) {
                BoltMesh.build(bolt, BoltMesh.Frame.at(0, 0, 0), age - bolt.delay, pixel, (glow, v, c) -> {
                    counts[glow ? 1 : 0]++;
                    for (double x : v) {
                        Check.that(!Double.isNaN(x) && !Double.isInfinite(x), "no NaN in a bolt's geometry");
                    }
                    Check.that(facing(v, 0, 1, 2) >= -1e-12 && facing(v, 0, 2, 3) >= -1e-12,
                        "both triangles of every quad face the eye (the batches cull back faces)");
                });
            }
            int[] none = {0};
            BoltMesh.build(bolt, BoltMesh.Frame.at(0, 0, 0), -0.5, pixel, (glow, v, c) -> none[0]++);
            BoltMesh.build(bolt, BoltMesh.Frame.at(0, 0, 0), bolt.duration + 0.5, pixel, (glow, v, c) -> none[0]++);
            Check.that(none[0] == 0, "nothing before a bolt strikes or after it is gone");
        }
        Check.that(counts[0] > 0 && counts[1] > 0, "a bolt has both ink and glow");
        // looking straight down a bolt
        Bolt end = Bolt.crackled(new double[] {0, 0, 2}, new double[] {0, 0, 6}, 0.05F, 1.0F, 0xFFFF1433, 0, 10, 0.2F, 3L, 0.0);
        BoltMesh.build(end, BoltMesh.Frame.at(0, 0, 0), 3, pixel, (glow, v, c) -> {
            for (double x : v) {
                Check.that(!Double.isNaN(x), "a bolt seen end-on is still well defined");
            }
        });
        // the strike: early on, only the root's part is drawn
        Bolt slow = Bolt.crackled(new double[] {-3, 0, 5}, new double[] {3, 0, 5}, 0.05F, 1.0F, 0xFFFF1433, 0, 20, 4.0F, 5L, 0.0);
        double[] reach = {-99};
        BoltMesh.build(slow, BoltMesh.Frame.at(0, 0, 0), 1.0, pixel, (glow, v, c) -> {
            if (!glow) {
                for (int k = 0; k < 4; k++) {
                    reach[0] = Math.max(reach[0], v[k * 3]);
                }
            }
        });
        Check.that(reach[0] < 0, "a quarter into its crawl the strike has not passed the middle (" + reach[0] + ")");
        // turned frames: XROT puts local +x where the entity faces
        double[] out = new double[3];
        BoltMesh.Frame.turned(0, 0, 0, Math.toRadians(-90.0 - 0.0)).getClass();
        double yaw = 90.0;
        BoltMesh.Frame frame = BoltMesh.Frame.turned(0, 0, 0, Math.toRadians(-90.0 - yaw));
        Bolt ahead = Bolt.crackled(new double[] {0, 1, 0}, new double[] {2, 1, 0}, 0.05F, 1.0F, 0xFFFF1433, 0, 10, 0.0F, 4L, 0.0);
        double[] far = {0, 0, 0};
        BoltMesh.build(ahead, frame, 2, pixel, (glow, v, c) -> {
            for (int k = 0; k < 4; k++) {
                if (Math.abs(v[k * 3]) > Math.abs(far[0])) {
                    far[0] = v[k * 3];
                    far[2] = v[k * 3 + 2];
                }
            }
        });
        Check.that(far[0] < -1.5 && Math.abs(far[2]) < 0.6, "an entity facing west (yaw 90) has its effect's +x to the west (" + far[0] + ", " + far[2] + ")");
    }

    /** 2.1.5: strokes of a beam, a chain's strike, free ends. */
    static void painter() {
        BoltPainter.Chain chain = new BoltPainter.Chain();
        double[] p0 = {0, 1, 0};
        double[] p1 = {2.6, 1.2, 0.4};
        double[] p2 = {5.1, 1.0, 1.0};
        List<Bolt> bolts = new ArrayList<>();
        float s0 = chain.start(p0, 0);
        BoltPainter.strokes(p0, p1, 0.05F, 0xFFFF1433, 14, s0, false, 1L, bolts);
        chain.land(p0, p1, s0, 14);
        float s1 = chain.start(p1, 0);
        Check.that(s1 > s0 && s1 <= s0 + 1.0F, "a piece that starts where another landed waits for it, not long (" + s1 + ")");
        BoltPainter.strokes(p1, p2, 0.05F, 0xFFFF1433, 14, s1, false, 1L, bolts);
        chain.land(p1, p2, s1, 14);
        Check.that(bolts.size() == 4, "a long-lived beam re-strikes once: two strokes each (" + bolts.size() + ")");
        Check.that(bolts.get(1).delay > bolts.get(0).delay && bolts.get(1).delay <= bolts.get(0).end(), "the re-strike lands as the first shape goes");
        BoltPainter.point(bolts);
        Check.that(bolts.get(0).widths[bolts.get(0).count() - 1] > 0.049F, "a joint inside a chain stays full");
        Bolt last = bolts.get(2);
        Check.that(last.widths[last.count() - 1] < 0.02F, "the chain's free end comes to a point");
        Check.that(BoltPainter.crawl(50, 30) <= 1.6F && BoltPainter.crawl(0.5, 30) >= 0.12F, "a strike is fast, never instant");
    }

    static double facing(double[] v, int i, int j, int k) {
        double ax = v[j * 3] - v[i * 3];
        double ay = v[j * 3 + 1] - v[i * 3 + 1];
        double az = v[j * 3 + 2] - v[i * 3 + 2];
        double bx = v[k * 3] - v[i * 3];
        double by = v[k * 3 + 1] - v[i * 3 + 1];
        double bz = v[k * 3 + 2] - v[i * 3 + 2];
        return -((ay * bz - az * by) * v[i * 3] + (az * bx - ax * bz) * v[i * 3 + 1] + (ax * by - ay * bx) * v[i * 3 + 2]);
    }

    /** 2.1.5: the Haki crackle off a katana. */
    static void crackle() {
        Check.that(DrawCrackle.set(5L, 3, 0.0, 1.28, Double.NaN, 0.0, 0xFFFF1433).isEmpty(), "no Haki strength, no crackle");
        List<Bolt> one = DrawCrackle.set(5L, 3, 0.0, 1.28, Double.NaN, 1.0, 0xFFFF1433);
        List<Bolt> two = DrawCrackle.set(5L, 3, 0.0, 1.28, Double.NaN, 1.0, 0xFFFF1433);
        Check.that(!one.isEmpty() && one.size() == two.size(), "a set is a pure function of its seed and window");
        for (int i = 0; i < one.size(); i++) {
            Check.that(java.util.Arrays.equals(one.get(i).points, two.get(i).points), "the same bolts every frame of the window");
        }
        Check.that(!DrawCrackle.set(5L, 4, 0.0, 1.28, Double.NaN, 1.0, 0xFFFF1433).isEmpty(), "every window has its set");
        boolean body = false;
        boolean edge = false;
        boolean other = false;
        for (Bolt bolt : one) {
            body |= bolt.kind == Bolt.BODY;
            edge |= bolt.kind == Bolt.EDGE;
            other |= bolt.kind != Bolt.BODY && bolt.kind != Bolt.EDGE;
            Check.that(bolt.end() <= DrawCrackle.WINDOW + DrawCrackle.LIFE + 2, "a crackle bolt burns briefly");
            for (int p = 0; p < bolt.count(); p++) {
                double y = bolt.points[p * 3 + 1];
                double off = Math.hypot(bolt.points[p * 3], bolt.points[p * 3 + 2]);
                Check.that(y > -0.2 && y < 1.5 && off < 0.4, "the crackle hugs the blade (" + y + ", " + off + ")");
            }
        }
        // 3.6.0 (the owner: "only 1 type and style of haki  model should be in use, THE CONQUEROR HAKI RELEASE"): the release's model
        Check.that(body && edge && !other, "the release's own model: a black body and its rim, nothing else");
        List<Bolt> mouth = DrawCrackle.set(9L, 1, 0.0, 0.3, 0.3, 1.0, 0xFFFF1433);
        boolean spark = false;
        for (Bolt bolt : mouth) {
            spark |= Math.abs(bolt.points[1] - 0.3) < 1e-9 && Math.hypot(bolt.points[bolt.points.length - 3], bolt.points[bolt.points.length - 1]) > 0.1;
        }
        Check.that(spark, "while the blade leaves the saya, sparks spit out of its mouth");
    }

    /** 2.1.6: a bolt striking the ground: the flash and the scorch. */
    static void landing() {
        int[] none = {0};
        BoltMesh.landing(0, -1.6, 3, -0.1, 0xFFFF1433, 1.0, 1.0, (glow, v, c) -> none[0]++);
        BoltMesh.landing(0, -1.6, 3, BoltMesh.SCORCH + 0.1, 0xFFFF1433, 1.0, 1.0, (glow, v, c) -> none[0]++);
        Check.that(none[0] == 0, "nothing before the strike or after the scorch is gone");
        int[] flash = {0, 0};
        double[] alpha = {0, 0};
        for (double age : new double[] {0.5, 30}) {
            int at = age < 1 ? 0 : 1;
            BoltMesh.landing(0.4, -1.6, 3, age, 0xFFFF1433, 1.0, 1.0, (glow, v, c) -> {
                Check.that(facing(v, 0, 1, 2) >= -1e-12 && facing(v, 0, 2, 3) >= -1e-12, "a strike's quads face the eye from above");
                if (glow) {
                    flash[at]++;
                } else {
                    alpha[at] = Math.max(alpha[at], ((c[0] >>> 24) & 255) / 255.0);
                }
            });
        }
        Check.that(flash[0] > 0 && flash[1] == 0, "the flash is brief");
        Check.that(alpha[0] > 0.6 && alpha[1] > 0 && alpha[1] < alpha[0] * 0.4, "the scorch lingers and fades (" + alpha[0] + ", " + alpha[1] + ")");
    }

    /** 2.1.7: the full-power storm: far, but a few huge bolts (the owner: "too much lightning way too much"). */
    static void storm() {
        // 4.5.0: the hold: a tap-strength release a moment, more by its charge, a full one longest
        Check.that(ConquerorStorm.holdTicks(0.0F) == ConquerorStorm.HOLD_LEAST && ConquerorStorm.holdTicks(0.5F) > ConquerorStorm.HOLD_LEAST
            && ConquerorStorm.holdTicks(0.99F) < ConquerorStorm.HOLD_FULL && ConquerorStorm.holdTicks(1.0F) == ConquerorStorm.HOLD_FULL,
            "4.5.0: a release holds its releaser still, longer the fuller it is");
        Check.near(ConquerorStorm.reach(0), 60, 1e-9, "the storm reaches 60 blocks even at no mastery");
        Check.near(ConquerorStorm.reach(1000), 120, 1e-9, "and 120 at full mastery");
        for (int mastery : new int[] {0, 500, 1000}) {
            for (boolean supreme : new boolean[] {false, true}) {
                List<ConquerorStorm.Strand> strands = ConquerorStorm.release(mastery, 77L, supreme);
                List<ConquerorStorm.Strand> again = ConquerorStorm.release(mastery, 77L, supreme);
                Check.that(strands.size() == again.size(), "a storm is a pure function of its seed");
                double far = 0;
                int roots = 0;
                int restrikes = 0;
                for (int s = 0; s < strands.size(); s++) {
                    ConquerorStorm.Strand strand = strands.get(s);
                    Check.that(java.util.Arrays.equals(strand.points(), again.get(s).points()), "the same seed, the same storm (the server's fissures run under it)");
                    Check.that(strand.delay() >= 0 && strand.duration() > 4 && strand.count() >= 3, "every strand strikes, and burns a while");
                    for (int i = 0; i < strand.count(); i++) {
                        Check.that(strand.points()[i * 3 + 1] >= 0.0, "every point is a height above the ground");
                        Check.that(!Double.isNaN(strand.points()[i * 3]) && !Double.isNaN(strand.points()[i * 3 + 2]), "no NaN in a storm");
                        Check.that(strand.widths()[i] > 0 && strand.widths()[i] < 6, "a ribbon, not a wall (" + strand.widths()[i] + ")");
                        far = Math.max(far, Math.hypot(Math.hypot(strand.points()[i * 3], strand.points()[i * 3 + 1]), strand.points()[i * 3 + 2]));
                    }
                    double cx = strand.points()[0];
                    double cy = strand.points()[1] - ConquerorStorm.CHEST;
                    double cz = strand.points()[2];
                    if (Math.sqrt(cx * cx + cy * cy + cz * cz) <= 2.3) {
                        // 4.5.0: the first wave's bolts, and the re-strikes after it
                        if (strand.delay() < ConquerorStorm.WAVE_AT[1]) {
                            roots++;
                        } else {
                            restrikes++;
                        }
                        Check.that(strand.widths()[0] < strand.widths()[strand.count() / 3], "a bolt leaves the flash thin and swells");
                    }
                    if (strand.delay() >= ConquerorStorm.WAVE_AT[1]) {
                        for (double tear : strand.tear()) {
                            Check.that(tear == 0.0, "4.5.0: a re-strike stays in the air (the ground is torn once)");
                        }
                    }
                    Check.that(strand.speed() > ConquerorStorm.SPEED * 1.9, "4.5.0: the release's bolts race out twice as fast as before");
                    for (Bolt bolt : ConquerorStorm.bolts(strand)) {
                        Check.that(bolt.kind == Bolt.BODY || bolt.kind == Bolt.EDGE, "a strand is a black body and its rim");
                    }
                }
                double reach = ConquerorStorm.reach(mastery);
                Check.that(far > reach * 0.65 && far < reach * 1.1, "the storm spreads out to its reach (" + far + " of " + reach + ")");
                int most = ConquerorStorm.count(mastery) + (supreme ? 1 : 0);
                Check.that(roots >= 7 && roots <= most, "seven to " + most + " huge bolts out of the flash, over the whole sphere (" + roots + ")");
                // 5.5.3 (the owner: "less lag"): the later waves' fresh bolts 0.4 and 0.3 of the first's (were 0.55 and 0.45)
                Check.that(restrikes >= 4 && restrikes >= roots * 0.55 - 2 && restrikes <= roots * 0.8 + 4,
                    "4.5.0: and they strike again, twice, fewer each time (" + restrikes + " after " + roots + ")");
                float last = 0F;
                for (ConquerorStorm.Strand strand : strands) {
                    for (Bolt bolt : ConquerorStorm.bolts(strand)) {
                        last = Math.max(last, bolt.paced(com.hexhaki.piece.haki.ReleaseRules.PACE).end());
                    }
                }
                Check.that(last > 40F && last <= ConquerorStorm.HOLD_FULL, "the storm rages for more than two seconds, and the releaser "
                    + "is held still until its last bolt is gone (" + last + " of " + ConquerorStorm.HOLD_FULL + ")");
            }
        }
        // 2.2.5: the fissures run under the strands that tear along the ground, open as the strike reaches them, and are a V
        for (long seed : new long[] {3L, 77L, 1234L}) {
            List<ConquerorStorm.Strand> storm = ConquerorStorm.release(1000, seed, true);
            List<com.hexhaki.piece.haki.Fissure.Cut> cuts = com.hexhaki.piece.haki.Fissure.cuts(storm, seed);
            Check.that(!cuts.isEmpty(), "a full-power storm tears the ground (seed " + seed + ")");
            int last = -1;
            for (com.hexhaki.piece.haki.Fissure.Cut cut : cuts) {
                Check.that(cut.tick() >= last, "the cuts open in order");
                last = cut.tick();
                Check.that(cut.half() > 0.1 && cut.half() <= com.hexhaki.piece.haki.Fissure.HALF_WIDTH * 1.25 + 1e-9
                    && cut.depth() > 0.3 && cut.depth() <= com.hexhaki.piece.haki.Fissure.DEPTH * 1.2 + 1e-9, "a cut is a tear, not a crater");
                Check.near(Math.hypot(cut.nx(), cut.nz()), 1.0, 1e-9, "a cut's across is a unit");
                Check.that(com.hexhaki.piece.haki.Fissure.depthAt(cut, 0) >= com.hexhaki.piece.haki.Fissure.depthAt(cut, cut.half() * 0.7)
                    && com.hexhaki.piece.haki.Fissure.depthAt(cut, cut.half() * 1.01) == 0, "deepest in its middle, nothing past its sides");
                Check.that(Math.hypot(cut.x(), cut.z()) < ConquerorStorm.reach(1000) * 1.15, "within the storm's reach");
            }
            Check.that(last < 40, "every fissure is open within two seconds (" + last + " ticks)");
        }
        // HexGhoul's repair ledger: each position remembered once, back in its own time, deferred and finished
        com.hexhaki.piece.haki.ScarLedger<String> ledger = new com.hexhaki.piece.haki.ScarLedger<>();
        Check.that(ledger.record(1L, "stone", 100) && !ledger.record(1L, "air", 50), "a second tear never overwrites the first state");
        Check.that(ledger.record(2L, "dirt", 80), "another position");
        Check.that(ledger.poll(79) == null, "nothing due before its time");
        com.hexhaki.piece.haki.ScarLedger.Scar<String> first = ledger.poll(80);
        Check.that(first != null && first.original.equals("dirt"), "the earliest comes first");
        ledger.defer(first, 120, true);
        com.hexhaki.piece.haki.ScarLedger.Scar<String> second = ledger.poll(120);
        Check.that(second != null && second.original.equals("stone"), "a deferred one waits its turn");
        ledger.finish(second);
        Check.that(ledger.size() == 1 && ledger.contains(2L) && !ledger.contains(1L), "a finished one is gone");
        Check.that(ledger.poll(120).retries() == 1, "a deferral counted");
        // 3.8.1: a chunk section's torn blocks grow back in the same tick (one mesh rebuild a section)
        java.util.Set<Long> moments = new java.util.HashSet<>();
        for (int x = 32; x < 48; x += 3) {
            for (int y = -16; y < 0; y += 5) {
                for (int z = -48; z < -32; z += 7) {
                    long j = com.hexhaki.piece.haki.ScarLedger.sectionJitter(x, y, z, 200);
                    Check.that(j >= 0 && j < 200, "a section's moment within the span");
                    moments.add(j);
                }
            }
        }
        Check.that(moments.size() == 1, "every block of a section grows back at one moment");
        java.util.Set<Long> spread = new java.util.HashSet<>();
        for (int sx = 0; sx < 8; sx++) {
            for (int sz = 0; sz < 8; sz++) {
                spread.add(com.hexhaki.piece.haki.ScarLedger.sectionJitter(sx * 16 + 5, 64, sz * 16 + 9, 200));
            }
        }
        Check.that(spread.size() > 40, "sections close at their own moments, spread over the span (" + spread.size() + " of 64)");
        // 5.5.3 (the owner: "less lag"): at most 18 enormous bolts (was 25), seven at the least
        Check.that(ConquerorStorm.count(0) == 7 && ConquerorStorm.count(1000) == 18, "7 to 18 bolts by mastery");
        Check.that(BoltMesh.heavy(false, 12000) && BoltMesh.heavy(true, 7000) && !BoltMesh.heavy(true, 3000) && !BoltMesh.heavy(false, 7000),
            "a frame over the budget makes the next heavy, light again only well under it (no flicker between)");
        heavyStorm();
        conquerorClash();
        clashPortrait();
    }

    /**
     * The Conqueror's clash's tug of M1 taps (haki/ConquerorClashRules): weights by mastery, the stronger Haki's own press, equal taps
     * holding the bar, tapping winning, at most one tap a tick, time up to whoever is ahead and a draw only when dead even.
     */
    static void tug() {
        Check.near(com.hexhaki.piece.haki.ConquerorClashRules.weight(500, 500), 1.0, 1e-9, "even masteries weigh the same");
        double strong = com.hexhaki.piece.haki.ConquerorClashRules.weight(1000, 0);
        double weak = com.hexhaki.piece.haki.ConquerorClashRules.weight(0, 1000);
        Check.that(strong / weak > 5.0 && Math.abs(strong + weak - 2.0) < 1e-9, "a master's tap pushes far more than a novice's");
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.drift(1000, 0) > 0 && com.hexhaki.piece.haki.ConquerorClashRules.drift(0, 1000) < 0
            && com.hexhaki.piece.haki.ConquerorClashRules.drift(300, 300) == 0, "the stronger Haki presses on its own, even ones not at all");
        double v = 0;
        for (int t = 0; t < 100; t++) {
            v = com.hexhaki.piece.haki.ConquerorClashRules.step(v, t % 3 == 0 ? 1 : 0, t % 3 == 0 ? 1 : 0, 400, 400);
        }
        Check.near(v, 0.0, 1e-9, "equal taps at even masteries hold the bar");
        v = 0;
        int won = 0;
        int ticks = 0;
        while (won == 0 && ticks < 300) {
            v = com.hexhaki.piece.haki.ConquerorClashRules.step(v, ticks % 5 < 2 ? 1 : 0, 0, 400, 400);
            won = com.hexhaki.piece.haki.ConquerorClashRules.winner(v, false);
            ticks++;
        }
        Check.that(won == 1 && ticks <= 80, "tapping alone wins within 4 seconds (" + ticks + " ticks)");
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.counts(10, com.hexhaki.piece.haki.ConquerorClashRules.NEVER)
            && !com.hexhaki.piece.haki.ConquerorClashRules.counts(10, 10) && com.hexhaki.piece.haki.ConquerorClashRules.counts(11, 10),
            "the first tap counts; at most one a tick");
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.winner(0.2, true) == 1 && com.hexhaki.piece.haki.ConquerorClashRules.winner(-0.1, true) == -1
            && com.hexhaki.piece.haki.ConquerorClashRules.winner(0.0, true) == 0 && com.hexhaki.piece.haki.ConquerorClashRules.winner(0.5, false) == 0,
            "time up: whoever is ahead; dead even, a draw");
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.GAME_MOST == 300, "the taps go on at most 15 seconds");
        String fx = java.nio.file.Files.exists(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/haki/BattleOfWills.java")) ? "x" : "";
        Check.that(fx.isEmpty(), "the timing contest is gone: the clash is the tug of taps again");
    }


    /** 3.8.2: the Conqueror's Haki clash's rules and art (haki/ConquerorClashRules, haki/ClashArt). */
    /**
     * The clash cut-in's picture (client/haki/ClashPortrait): the winner's own skin on a clean player model in a set stance, never a
     * tint, rim or filter, nor how they look at that moment (their animation's bends cleared, their pose replaced); read from the source,
     * as the class draws through the game's renderer.
     */
    static void clashPortrait() {
        String src;
        try {
            src = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/haki/ClashPortrait.java"));
        } catch (java.io.IOException failure) {
            throw new java.io.UncheckedIOException(failure);
        }
        Check.that(src.contains("RenderType.m_110458_(player.m_108560_())"),
            "the picture is drawn with the player's own skin texture, cut out as the game draws a player");
        Check.that(src.contains("OverlayTexture.f_118083_,\n                1.0F, 1.0F, 1.0F, 1.0F);")
            && !java.util.regex.Pattern.compile("setShaderColor\\((?!1\\.0F, 1\\.0F, 1\\.0F, 1\\.0F\\))").matcher(src).find(),
            "in full colour: no tint, rim or filter (the model and the shader both at white)");
        Check.that(src.indexOf("clear(model, player);") > 0 && src.indexOf("clear(model, player);") < src.indexOf("pose(model, slim,"),
            "the shared model is cleared of the last body's clip before it is posed");
        Check.that(src.contains("animated.playerAnimator_prepForFirstPersonRender();") && src.contains("model.m_6973_(player, "),
            "cleared the animation library's own way: flagged, then one setupAnim drops its clip and bends");
        Check.that(src.contains("model.m_8009_(true);") && src.contains("model.f_102817_ = false;"),
            "every part shown, nothing crouched");
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("STANCE_(DARK|FRIENDLY) = \\{([^}]*)\\}").matcher(src);
        int stances = 0;
        while (m.find()) {
            stances++;
            String[] joints = m.group(2).split(",");
            Check.that(joints.length == 10, m.group(1) + ": ten joints (head x, y; arms and legs x, z)");
            for (String joint : joints) {
                float rad = Float.parseFloat(joint.trim().replace("F", ""));
                Check.that(Math.abs(rad) <= 1.0F, m.group(1) + ": every joint within a natural reach (" + joint.trim() + ")");
            }
        }
        Check.that(stances == 2, "a stance for the dark wills and one for the friendly");
        java.util.regex.Matcher turn = java.util.regex.Pattern.compile("TURN_(DARK|FRIENDLY) = (-?[\\d.]+)F").matcher(src);
        float[] turns = new float[2];
        int found = 0;
        while (turn.find()) {
            turns[turn.group(1).equals("DARK") ? 0 : 1] = Float.parseFloat(turn.group(2));
            found++;
        }
        Check.that(found == 2 && turns[0] * turns[1] < 0, "the two looks turned opposite ways");
        Check.that(Math.abs(turns[0]) >= 20 && Math.abs(turns[0]) <= 40 && Math.abs(turns[1]) >= 20 && Math.abs(turns[1]) <= 40,
            "turned three quarters, not side on");
    }

    static void conquerorClash() {
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.clashes(40, 40, 10, 20, 15), "two held 2 s within both radii clash");
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.clashes(40, 10, 18, 20, 4),
            "a release held 2 s that reaches a charge of half a second, however small its own radius: a clash, never one felled");
        Check.that(!com.hexhaki.piece.haki.ConquerorClashRules.clashes(39, 60, 10, 20, 15)
            && !com.hexhaki.piece.haki.ConquerorClashRules.clashes(60, 9, 10, 20, 15), "a release under 2 s, or a charge under half a second: no clash");
        Check.that(!com.hexhaki.piece.haki.ConquerorClashRules.clashes(60, 60, 21, 20, 25), "beyond the release's reach: no clash");
        String release;
        try {
            release = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/ConquerorRelease.java"));
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        int felled = release.indexOf("static boolean felled(");
        Check.that(felled > 0 && release.indexOf("ConquerorClash.held(other) > 0", felled) > felled
            && release.indexOf("ConquerorClash.held(other) > 0", felled) < release.indexOf("return body != source", felled),
            "a player charging their own Conqueror's Haki is never felled by another's release or gust: no ragdoll before a clash");
        // 6.2.6: valid and invalid initiation: hostile parties only, neither already in a clash
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.begins(40, 40, 10, 20, 15, true, false), "two hostile, held 2 s, in range: a clash");
        Check.that(!com.hexhaki.piece.haki.ConquerorClashRules.begins(40, 40, 10, 20, 15, false, false), "crewmates never clash their wills");
        Check.that(!com.hexhaki.piece.haki.ConquerorClashRules.begins(40, 40, 10, 20, 15, true, true), "one already in a clash: no second one");
        Check.that(!com.hexhaki.piece.haki.ConquerorClashRules.begins(39, 40, 10, 20, 15, true, false), "not held long enough: no clash");
        tug();
        Check.near(com.hexhaki.piece.haki.ConquerorClashRules.meeting(0), 0.5, 1e-9, "they meet in the middle at the start");
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.meeting(0.0) == 0.5 && com.hexhaki.piece.haki.ConquerorClashRules.meeting(0.9) == 0.5
            && com.hexhaki.piece.haki.ConquerorClashRules.meeting(-0.9) == 0.5, "4.7.1: the meeting point always the middle (the owner)");
        Check.near(com.hexhaki.piece.haki.ConquerorClashRules.bubble(20), 18, 1e-9, "the bubble holds both with room");
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.caught(16.5, 15) && !com.hexhaki.piece.haki.ConquerorClashRules.caught(17.5, 15),
            "the wind takes what comes near its skin");
        // a quarter more than the most a release fells for, and a blow
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.loserStun() == Math.round(1.25 * com.hexhaki.piece.haki.ConquerorStun.HOLD_MAX),
            "the loser's stun: a little more than a release's most");
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.loserStun(true) == com.hexhaki.piece.haki.ConquerorClashRules.PVP_STUN
            && com.hexhaki.piece.haki.ConquerorClashRules.loserStun(true) <= 60
            && com.hexhaki.piece.haki.ConquerorClashRules.loserStun(false) == com.hexhaki.piece.haki.ConquerorClashRules.loserStun(),
            "a player beaten by a player or a warlord is up within 3 seconds");
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.loserDamage(20.0F, 20.0F) == 6.0F
            && com.hexhaki.piece.haki.ConquerorClashRules.loserDamage(20.0F, 3.0F) == 2.0F
            && com.hexhaki.piece.haki.ConquerorClashRules.loserDamage(20.0F, 1.0F) == 0.0F, "the loser's blow: 30%, never to death");
        // the art: within a small budget, finite, every quad finite
        int[] quads = {0};
        boolean[] finite = {true};
        BoltMesh.Sink sink = (glow, xyz, argb) -> {
            quads[0]++;
            for (double x : xyz) {
                finite[0] &= Double.isFinite(x);
            }
        };
        for (double age = 0; age < 60; age += 7.3) {
            quads[0] = 0;
            com.hexhaki.piece.haki.ClashArt.bubble(new double[] {3, 0, 9}, 12, age, 1.0, sink);
            Check.that(quads[0] > 100 && quads[0] < 1200, "the clash's art stays within its budget (" + quads[0] + " quads)");
        }
        Check.that(finite[0], "the clash's art is finite");
        storms();
    }

    /** haki/WillArt: the storm between two wills, however far apart, however mighty, to its end. */
    private static void storms() {
        int[] quads = {0};
        boolean[] finite = {true};
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            quads[0]++;
            for (double x : xyz) {
                finite[0] &= Double.isFinite(x);
            }
        };
        int most = 0;
        for (double gap : new double[] {3.0, 5.0, 14.0, 40.0}) {
            for (double might : new double[] {0.0, 0.3, 1.0, 1.6}) {
                for (int won : new int[] {1, -1, 0}) {
                    for (int age = 0; age < 190; age += 3) {
                        double over = age >= 100 ? age - 100 : -1.0;
                        double burst = over >= 54.0 ? over - 54.0 : -1.0;
                        double v = Math.sin(age * 0.07);
                        double half = gap / 2.0;
                        com.hexhaki.piece.haki.WillArt.Scene s = new com.hexhaki.piece.haki.WillArt.Scene(2.0, 0.0, 9.0, 1.0, 0.0, 0.0, 1.0, 0.0,
                            new double[] {2.0 - half, -1.62, 9.0}, new double[] {2.0 + half, -1.62, 9.0}, half, 12.0, age, over >= 0.0 ? won : v, over >= 0.0 ? won : 0, over, burst, might,
                            0xFF1433, 0x120006, 0xFF4FC8, 0x3A1470, 7, age % 2 == 0 ? 0 : 1);
                        quads[0] = 0;
                        com.hexhaki.piece.haki.WillArt.draw(sink, s, new double[] {2.0, -1.62, 9.0}, null, null);
                        if (burst >= 0.0) {
                            com.hexhaki.piece.haki.WillArt.crater(sink, 2.0, -1.62, 9.0, 11.0, 1.0, burst, 7, null, null);
                        } else if (over < 0.0) {
                            Check.that(com.hexhaki.piece.haki.WillArt.radius(s) < Math.max(3.4, half * 1.35), "the storm stays between the two until one of them has won: gap " + gap + ", tick " + age);
                        }
                        most = Math.max(most, quads[0]);
                    }
                }
            }
        }
        Check.that(finite[0], "the storm is finite");
        Check.that(most > 1500 && most < 6500, "the storm stays within its budget (" + most + " quads)");
        // the ground never breaks at the feet of either, nor behind them
        for (double half : new double[] {2.5, 7.0, 17.0}) {
            Check.that(!com.hexhaki.piece.haki.WillArt.open(half, 0.0, 1.0, 0.0, half) && !com.hexhaki.piece.haki.WillArt.open(-half - 4.0, 1.5, 1.0, 0.0, half), "no slab at their feet or behind them");
            Check.that(com.hexhaki.piece.haki.WillArt.open(0.0, 0.0, 1.0, 0.0, half) && com.hexhaki.piece.haki.WillArt.open(half, 6.0, 1.0, 0.0, half), "the ground between them and beside them is free to break");
        }
        // its beats: the great lightning on each, quiet between, and the day dark over it and light again
        for (long age = 1; age < 300; age++) {
            double power = com.hexhaki.piece.haki.ConquerorClashRules.bolts(age, false);
            boolean beat = age >= com.hexhaki.piece.haki.ConquerorClashRules.INTRO && (age - com.hexhaki.piece.haki.ConquerorClashRules.INTRO) % com.hexhaki.piece.haki.ConquerorClashRules.BEAT == 0;
            Check.that(beat == (power > 2.0), "the great lightning falls on the storm's beats alone: tick " + age);
            double gloom = com.hexhaki.piece.haki.ConquerorClashRules.gloom(age, 1.6, -1.0);
            Check.that(gloom > 0.0 && gloom <= 0.5, "the day darkens, never to night");
        }
        Check.that(com.hexhaki.piece.haki.ConquerorClashRules.gloom(200.0, 1.6, 22.0) == 0.0, "and is itself again once the storm has burst");
    }

    /**
     * 3.8.1: a full release at mastery 1000 seen in third person at its peak: drawn heavy it keeps under two thirds of its quads, every
     * bolt drawn still (none lost), its first and last points where they were.
     */
    static void heavyStorm() {
        List<Bolt> bolts = new ArrayList<>();
        for (ConquerorStorm.Strand strand : ConquerorStorm.release(1000, 8L, true)) {
            bolts.addAll(ConquerorStorm.bolts(strand));
        }
        BoltMesh.light(-0.4, 0.8, 0.4);
        BoltMesh.Frame frame = BoltMesh.Frame.at(5, -4.5, 9);
        double pixel = 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0;
        // 4.5.0: its peak is now ticks 6 to 12 (its bolts race out twice as fast, and strike again after; it was 10 to 16)
        for (double t : new double[] {8, 12}) {
            int[] light = new int[bolts.size()];
            int[] heavy = new int[bolts.size()];
            for (int pass = 0; pass < 2; pass++) {
                BoltMesh.heavy = pass == 1;
                int[] into = pass == 0 ? light : heavy;
                for (int i = 0; i < bolts.size(); i++) {
                    int[] q = {0};
                    BoltMesh.build(bolts.get(i), frame, t - bolts.get(i).delay, pixel, 1.0, (g, v, c) -> q[0]++);
                    into[i] = q[0];
                }
            }
            BoltMesh.heavy = false;
            int a = 0;
            int b = 0;
            for (int i = 0; i < bolts.size(); i++) {
                a += light[i];
                b += heavy[i];
                Check.that(light[i] == 0 || heavy[i] > 0, "a heavy frame still draws every bolt");
            }
            // 5.5.3 (the owner: "less lag"): fewer bolts (7 to 18, ConquerorStorm.count below), fewer re-strikes and branches
            Check.that(a > 8000 && b < a * 0.67,
                "drawn heavy, the storm's peak takes under two thirds of its quads (" + a + " -> " + b + ")");
        }
        int[] keep = new int[bolts.get(0).count()];
        int n = BoltMesh.coarse(bolts.get(0), BoltMesh.Frame.at(5, -4.5, 9), 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0, keep);
        Check.that(keep[0] == 0 && keep[n - 1] == bolts.get(0).count() - 1 && n >= 2, "a coarse bolt keeps its ends");
        for (int i = 1; i < n; i++) {
            Check.that(keep[i] > keep[i - 1] && keep[i] - keep[i - 1] <= 8, "a coarse bolt goes on along its own points, at most 8 at a time");
        }
    }

    /** 2.1.8: the lightning goes out over the whole sphere, fresh every time, no blind spots. */
    /**
     * 2.4.5 (the owner: the release's lightning "feels like the lightning is going always to the same spot"): every bolt of a release
     * that comes down strikes the ground at its own place: round the player in its own sector (never two within a third of a sector),
     * out at 30..95 % of the radius, never at the feet; the storm's strands that come down strike at least three blocks out; another
     * release, other places.
     */
    static void landings() {
        double radius = 50.0;
        java.util.Map<Long, Integer> spots = new java.util.HashMap<>();
        int[][] cells = new int[12][3];
        int strikes = 0;
        for (long seed = 1; seed <= 200; seed++) {
            int mains = ConquerorBolts.count(1.0F, 1000, true);
            List<double[]> bolts = ConquerorBolts.generate(1.0F, 1000, seed * 1000003L, true, radius);
            List<Double> angles = new java.util.ArrayList<>();
            for (int i = 0; i < mains; i++) {
                double[] p = bolts.get(i);
                for (int k = 1; k < p.length / 3; k++) {
                    double out = Math.hypot(p[k * 3], p[k * 3 + 2]);
                    if (p[k * 3 + 1] <= ConquerorBolts.FLOOR + 1e-6 && out > 3.0) {
                        Check.that(out >= radius * ConquerorBolts.LAND_NEAR - 1e-6 && out <= radius * ConquerorBolts.LAND_FAR + 1e-6,
                            "a release's bolt strikes the ground 30..95 % of the radius out (" + out + ")");
                        angles.add(Math.atan2(p[k * 3 + 2], p[k * 3]));
                        spots.merge(Math.round(p[k * 3] / 4) * 100003L + Math.round(p[k * 3 + 2] / 4), 1, Integer::sum);
                        double turn = Math.atan2(p[k * 3 + 2], p[k * 3]) + Math.PI;
                        double share = (out / radius - ConquerorBolts.LAND_NEAR) / (ConquerorBolts.LAND_FAR - ConquerorBolts.LAND_NEAR);
                        cells[Math.min(11, (int) (turn / (Math.PI * 2.0) * 12))][Math.max(0, Math.min(2, (int) (share * 3)))]++;
                        strikes++;
                        break;
                    }
                }
            }
            for (int a = 0; a < angles.size(); a++) {
                for (int b = a + 1; b < angles.size(); b++) {
                    double d = Math.abs(Math.IEEEremainder(angles.get(a) - angles.get(b), Math.PI * 2.0));
                    Check.that(d >= Math.PI * 2.0 / angles.size() * 0.39, "two strikes of one release are never in the same spot ("
                        + Math.toDegrees(d) + " degrees apart)");
                }
            }
            for (ConquerorStorm.Strand strand : ConquerorStorm.release(1000, seed * 1000003L, true)) {
                double[] p = strand.points();
                if (Math.hypot(p[0], p[2]) > 2.6 || strand.tear()[0] > 0) {
                    continue; // a branch
                }
                for (int k = 0; k < strand.count(); k++) {
                    if (strand.tear()[k] > 0) {
                        Check.that(Math.hypot(p[k * 3], p[k * 3 + 2]) >= 3.0, "a strand that comes down strikes away from the feet");
                        break;
                    }
                }
            }
        }
        Check.that(strikes > 400, "releases strike the ground often (" + strikes + ")");
        for (int sector = 0; sector < 12; sector++) {
            for (int ring = 0; ring < 3; ring++) {
                Check.that(cells[sector][ring] > 0, "over many releases every way round and every distance is struck");
            }
        }
        int most = 0;
        for (int count : spots.values()) {
            most = Math.max(most, count);
        }
        Check.that(most < strikes * 0.03, "no place is struck again and again (" + most + " of " + strikes + ")");
    }

    static void sphere() {
        for (int n : new int[] {3, 8, 13}) {
            for (long seed = 0; seed < 40; seed++) {
                double[] d = Sphere.directions(n, new java.util.SplittableRandom(seed));
                for (int i = 0; i < n; i++) {
                    Check.near(Math.sqrt(d[i * 3] * d[i * 3] + d[i * 3 + 1] * d[i * 3 + 1] + d[i * 3 + 2] * d[i * 3 + 2]), 1.0, 1e-9, "unit directions");
                }
                if (n >= 8) {
                    // no blind spot: every direction of the sphere is near one of the set
                    double worst = 1.0;
                    for (int a = 0; a < 24; a++) {
                        for (int b = 1; b < 12; b++) {
                            double y = Math.cos(Math.PI * b / 12.0);
                            double r = Math.sin(Math.PI * b / 12.0);
                            double[] probe = {Math.cos(Math.PI * a / 12.0) * r, y, Math.sin(Math.PI * a / 12.0) * r};
                            double best = -1;
                            for (int i = 0; i < n; i++) {
                                best = Math.max(best, probe[0] * d[i * 3] + probe[1] * d[i * 3 + 1] + probe[2] * d[i * 3 + 2]);
                            }
                            worst = Math.min(worst, best);
                        }
                    }
                    Check.that(worst > Math.cos(Math.toRadians(n >= 13 ? 62 : 75)),
                        "no part of the sphere is left far from a bolt (" + Math.toDegrees(Math.acos(worst)) + " degrees with " + n + ")");
                }
            }
        }
        // fresh every time, and over many releases every part of the sphere is struck
        double[] one = Sphere.directions(8, new java.util.SplittableRandom(1));
        double[] two = Sphere.directions(8, new java.util.SplittableRandom(2));
        Check.that(!java.util.Arrays.equals(one, two), "another release, another set");
        boolean[] octants = new boolean[8];
        for (long seed = 0; seed < 30; seed++) {
            double[] d = Sphere.directions(5, new java.util.SplittableRandom(seed * 7919));
            for (int i = 0; i < 5; i++) {
                octants[(d[i * 3] > 0 ? 1 : 0) + (d[i * 3 + 1] > 0 ? 2 : 0) + (d[i * 3 + 2] > 0 ? 4 : 0)] = true;
            }
        }
        for (boolean octant : octants) {
            Check.that(octant, "every part of the sphere gets struck over a few releases");
        }
        // the Conqueror's bolts: up, level and down over releases
        boolean up = false;
        boolean down = false;
        for (long seed = 0; seed < 20; seed++) {
            for (double[] bolt : ConquerorBolts.generate(1.0F, 1000, seed, true, 50)) {
                double y = bolt[bolt.length - 2];
                up |= y > 20;
                down |= y <= ConquerorBolts.FLOOR + 0.6;
            }
        }
        Check.that(up && down, "the Conqueror's lightning goes up into the sky and down onto the ground");
    }

    /** 2.2.4: every Haki lightning in its owner's Ryou colour: the black body stays black, the rest takes the colour, alpha kept. */
    static void tinted() {
        double[] points = {0, 0, 0, 1, 1, 1};
        float[] widths = {0.1F, 0.1F};
        int ryou = 0x2E9BFF;
        Bolt body = new Bolt(points, widths, 0xF0060008, Bolt.BODY, 0, 5, 0, 1L, 0);
        Bolt dark = body.tinted(ryou);
        Check.that(Bolt.kindOf(dark.color) == Bolt.BODY && (dark.color >>> 24) == 0xF0, "the black body stays black (a body, its alpha kept)");
        Check.that((dark.color & 0xFF) > ((dark.color >> 16) & 0xFF), "with a hint of the Ryou colour (its edge light)");
        Bolt core = new Bolt(points, widths, 0xFFFF1E10, Bolt.CORE, 0, 5, 0, 1L, 0).tinted(ryou);
        Check.that(core.color == (0xFF000000 | ryou), "a red core becomes the Ryou colour");
        Bolt aura = new Bolt(points, widths, 0x582A0008, Bolt.AURA, 0, 5, 0, 1L, 0).tinted(ryou);
        Check.that(aura.color == (0x58000000 | ryou), "an aura takes the colour as faint as it was");
        Bolt heart = new Bolt(points, widths, 0xFFFFE0D0, Bolt.HEART, 0, 5, 0, 1L, 0).tinted(ryou);
        Check.that((heart.color >>> 24) == 0xFF && (heart.color & 0xFF) >= (ryou & 0xFF) && ((heart.color >> 16) & 0xFF) > ((ryou >> 16) & 0xFF),
            "a hot heart is the colour whitened");
        Check.that(core.points == points && core.seed == 1L, "the bolt itself is unchanged");
    }

    /**
     * The Conqueror's sounds: the mix's numbers, the release's explosion and the roar in sounds.json, and their clips.
     */
    static void conquerorMix() {
        Check.near(com.hexhaki.piece.haki.ConquerorMix.loudness(1F, false), 1.0, 1e-6, "a full release explodes at full loudness");
        Check.near(com.hexhaki.piece.haki.ConquerorMix.volume(1F, false), 4.0, 1e-6, "sent at 4: heard 64 blocks away");
        float last = 0F;
        for (int charge = 4; charge < 100; charge++) {
            float loud = com.hexhaki.piece.haki.ConquerorMix.loudness(charge / 100F, false);
            Check.that(loud >= last && loud < 1F, "a partial release explodes louder the more it was charged (" + charge + ")");
            Check.that(com.hexhaki.piece.haki.ConquerorMix.volume(charge / 100F, false) > 1F, "and is heard past 16 blocks (" + charge + ")");
            last = loud;
        }
        Check.that(com.hexhaki.piece.haki.ConquerorMix.loudness(1F, true) < com.hexhaki.piece.haki.ConquerorMix.loudness(0.04F, false),
            "a tap's explosion is the smallest");
        Check.that(com.hexhaki.piece.haki.ConquerorMix.pitch(1F, false) < com.hexhaki.piece.haki.ConquerorMix.pitch(0.5F, false)
            && com.hexhaki.piece.haki.ConquerorMix.pitch(0.5F, false) < com.hexhaki.piece.haki.ConquerorMix.pitch(0F, true),
            "the bigger the release, the deeper its explosion");
        String sounds = read("src/main/resources/assets/hexhaki/sounds.json");
        String explosion = entry(sounds, "\"" + com.hexhaki.piece.haki.ConquerorMix.EXPLOSION + "\"");
        // a held release goes off with an explosion, its thunder in the same clip: four of them, over before a shortest charge can follow
        java.io.File booms = new java.io.File("src/main/resources/assets/hexhaki/sounds/piece/release");
        for (int i = 1; i <= 4; i++) {
            Check.that(explosion.contains("\"hexhaki:piece/release/boom" + i + "\""), "the explosion plays boom " + i);
            double boom = oggSeconds(new java.io.File(booms, "boom" + i + ".ogg"));
            Check.that(boom > 3.0 && boom < 4.6, "boom " + i + " rolls away for a few seconds (" + boom + " s)");
        }
        Check.that(explosion.split("\"name\"", -1).length == 5, "and nothing else");
        Check.that(explosion.contains("\"volume\": " + (1.0 / com.hexhaki.piece.haki.ConquerorMix.SCALE)),
            "its sounds.json volume is 1 / SCALE (sent at SCALE x its loudness: reach, never louder)");
        for (String gender : new String[] {"male", "female"}) {
            String roar = entry(sounds, "\"piece.conqueror.rage_roar_" + gender + "\"");
            Check.that(roar.contains("\"volume\": 0.40625"), "the Rage's roar plays at 0.65 (" + gender + ")");
            Check.that(roar.contains("\"attenuation_distance\": 77"), "and fades over the same 77 blocks as before (" + gender + ")");
        }
        // the thunder of the original's strike and blast, wherever those are still played
        java.io.File owner = new java.io.File("src/main/resources/assets/hexhaki/sounds/piece/owner");
        for (int i = 1; i <= 4; i++) {
            Check.that(new java.io.File(owner, "conqueror_" + i + ".ogg").length() > 10_000, "the owner's boom " + i + " is there");
        }
        for (int i = 1; i <= 4; i++) {
            double boom = oggSeconds(new java.io.File(owner, "conqueror_" + i + ".ogg"));
            Check.that(boom > 2.5 && boom < 7.0, "the boom rolls away for a few seconds (" + boom + " s)");
        }
        // the original's charge sound (played five times a charge, each a second late) is silent; the charge is one held sound, a
        // build-up and then a loop
        Check.that(entry(sounds, "\"conqueror_charge\"").contains("\"sounds\": []"), "the original's charge event plays nothing");
        // the release is heard as its explosion alone: the original's release strike, full blast, rumble and snap are never replayed for
        // it (server/ConquerorSounds.pos); the held charge is one recording and its loop
        Check.that(!entry(sounds, "\"" + com.hexhaki.piece.haki.ConquerorMix.CHARGE + "\"").contains("piece/conqueror/web")
            && !entry(sounds, "\"" + com.hexhaki.piece.haki.ConquerorMix.CHARGE_HOLD + "\"").contains("piece/conqueror/web"),
            "the held charge's old web build-up and loop stay gone");
        Check.that(entry(sounds, "\"conqueror_supreme_rumble\"").contains("\"sounds\": []")
            && entry(sounds, "\"conqueror_supreme_snap\"").contains("\"sounds\": []"), "the full release's old rumble and snap are silent");
        Check.that(entry(sounds, "\"conqueror_release\"").contains("\"hexhaki:piece/owner/conqueror_1\"")
            && entry(sounds, "\"conqueror_supreme_blast\"").contains("\"hexhaki:piece/owner/conqueror_1\""),
            "the original's strike and blast, wherever else they are played, are the owner's Conqueror's");
        Check.that(com.hexhaki.piece.server.ConquerorAura.CHARGE > com.hexhaki.piece.server.ConquerorAura.BLADE
            && com.hexhaki.piece.server.ConquerorAura.CHARGE_END == com.hexhaki.piece.server.ConquerorAura.CHARGE + 1,
            "the charge's messages are the Conqueror's kinds (S2CUoFx: 80 and on)");
    }

    /**
     * 3.6.0 (the owner: "all lightning sounds are to change to new more bass boosted ones (get from the web) and be lowered in volume
     * (ONLY the lightning sounds), Full COnqueror on releasing should not play all the lightning sounds at once, just one").
     */
    static void lightningSounds() {
        String sounds = read("src/main/resources/assets/hexhaki/sounds.json");
        String[][] events = {
            {"armament_ambient_zap", "zap1", "zap2", "zap3"},
            {"last_stand_lightning", "thunder"},
        };
        java.io.File web = new java.io.File("src/main/resources/assets/hexhaki/sounds/piece/lightning/web");
        String credits = read(new java.io.File(web, "sources.txt").getPath());
        for (String[] event : events) {
            String entry = entry(sounds, "\"" + event[0] + "\"");
            int count = entry.split("\"name\"", -1).length - 1;
            Check.that(count == event.length - 1, event[0] + " plays only the new recordings (" + count + ")");
            for (int i = 1; i < event.length; i++) {
                Check.that(entry.contains("\"hexhaki:piece/lightning/web/" + event[i] + "\""), event[0] + " plays " + event[i]);
                Check.that(credits.contains(event[i] + ".ogg: ") && credits.contains("(CC0 1.0)"), event[i] + " is a credited CC0 recording");
            }
            java.util.regex.Matcher volume = java.util.regex.Pattern.compile("\"volume\": ([0-9.]+)").matcher(entry);
            int volumes = 0;
            while (volume.find()) {
                double v = Double.parseDouble(volume.group(1));
                Check.that(v > 0.3 && v < 0.8, event[0] + "'s recordings are lowered (" + v + ")");
                volumes++;
            }
            Check.that(volumes == event.length - 1, event[0] + ": every recording has its own lowered volume");
        }
        // the booms and every other sound keep theirs (the owner: "ONLY the lightning sounds")
        Check.that(entry(sounds, "\"" + com.hexhaki.piece.haki.ConquerorMix.EXPLOSION + "\"").contains("\"volume\": 0.25"),
            "the release's explosion is as loud as before");
        // 5.1.5 (the owner: "if a sound is playing, none other will play until this one finishes"): one Haki sound at a time
        int none = com.hexhaki.piece.haki.LightningGate.NONE;
        int zap = com.hexhaki.piece.haki.LightningGate.ZAP;
        int thunder = com.hexhaki.piece.haki.LightningGate.THUNDER;
        int bed = com.hexhaki.piece.haki.LightningGate.BED;
        int conqueror = com.hexhaki.piece.haki.LightningGate.CONQUEROR;
        Check.that(com.hexhaki.piece.haki.LightningGate.rank("hexhaki", "armament_ambient_zap") == zap
            && com.hexhaki.piece.haki.LightningGate.rank("hexhaki", "last_stand_lightning") == thunder
            && com.hexhaki.piece.haki.LightningGate.rank("hexhaki", "piece.conqueror.clash_wind") == bed, "the zap, the thunder, the clash ranked");
        int release = com.hexhaki.piece.haki.LightningGate.RELEASE;
        Check.that(com.hexhaki.piece.haki.LightningGate.rank("hexhaki", com.hexhaki.piece.haki.ConquerorMix.EXPLOSION) == release,
            "a release's explosion has a rank of its own");
        for (String event : new String[] {"conqueror_release", "conqueror_supreme_blast", com.hexhaki.piece.haki.ConquerorMix.CLASH_IMPACT,
            "piece.mace.thunder_bagua"}) {
            Check.that(com.hexhaki.piece.haki.LightningGate.rank("hexhaki", event) == conqueror, event + " is one of the Conqueror's");
        }
        // every Haki sound that sounds at all is ranked (none may play over another unseen)
        for (String event : new String[] {"armament_ambient_zap", "last_stand_lightning", "conqueror_release", "conqueror_supreme_blast",
            com.hexhaki.piece.haki.ConquerorMix.EXPLOSION, com.hexhaki.piece.haki.ConquerorMix.CLASH_IMPACT,
            com.hexhaki.piece.haki.ConquerorMix.CLASH_WIND, "piece.mace.thunder_bagua"}) {
            Check.that(entry(sounds, "\"" + event + "\"").contains("\"name\""), event + " sounds (so it is gated)");
        }
        for (String event : new String[] {com.hexhaki.piece.haki.ConquerorMix.CLASH_BANG, com.hexhaki.piece.haki.ConquerorMix.CLASH_CRACKLE,
            "conqueror_supreme_rumble", "conqueror_supreme_snap", "conqueror_charge"}) {
            Check.that(!entry(sounds, "\"" + event + "\"").contains("\"name\""), event + " stays silent");
        }
        // 5.1.8 (the owner: "this here is the charging conquers hockey new sound while you're holding G. Not when you release, not when
        // you tap G"): the charge held is the owner's own recording, its loop after it, heard only past a tap; never gated (a release
        // boom right after it is never held back by it)
        Check.that(entry(sounds, "\"" + com.hexhaki.piece.haki.ConquerorMix.CHARGE + "\"").contains("hexhaki:piece/owner/conqueror_charge\"")
            && entry(sounds, "\"" + com.hexhaki.piece.haki.ConquerorMix.CHARGE_HOLD + "\"").contains("hexhaki:piece/owner/conqueror_charge_hold\""),
            "the Conqueror's charge is the owner's recording, its hold its loop");
        Check.that(com.hexhaki.piece.haki.LightningGate.rank("hexhaki", com.hexhaki.piece.haki.ConquerorMix.CHARGE) == none
            && com.hexhaki.piece.haki.LightningGate.rank("hexhaki", com.hexhaki.piece.haki.ConquerorMix.CHARGE_HOLD) == none,
            "the charge never holds back the release");
        // 5.1.8 (the owner: "as soon as the fucking thing starts, is to play. And if it goes on for long enough, then the current one that
        // is already in place is the one that plays after. If not, then this is the final one"): the clash's opening above all; the
        // first collision, then the struggle, each wait for the one before it; the clash's end plays nothing over the opening
        int opening = com.hexhaki.piece.haki.LightningGate.OPENING;
        Check.that(com.hexhaki.piece.haki.LightningGate.rank("hexhaki", com.hexhaki.piece.haki.ConquerorMix.CLASH_OPEN) == opening
            && opening > conqueror, "the clash's opening is ranked above every Haki sound");
        Check.that(entry(sounds, "\"" + com.hexhaki.piece.haki.ConquerorMix.CLASH_OPEN + "\"").contains("hexhaki:piece/owner/haki_clash_open\""),
            "the clash's opening is the owner's recording");
        Check.that(com.hexhaki.piece.haki.LightningGate.decide(opening, conqueror) == com.hexhaki.piece.haki.LightningGate.Verdict.REPLACE
            && com.hexhaki.piece.haki.LightningGate.decide(opening, bed) == com.hexhaki.piece.haki.LightningGate.Verdict.REPLACE,
            "the clash's opening is never held back");
        for (int r : new int[] {zap, thunder, bed, conqueror, release}) {
            Check.that(com.hexhaki.piece.haki.LightningGate.decide(r, opening) == com.hexhaki.piece.haki.LightningGate.Verdict.SKIP,
                "nothing is laid over the clash's opening (" + r + ")");
        }
        Check.that(com.hexhaki.piece.haki.LightningGate.rank("minecraft", "conqueror_release") == none
            && com.hexhaki.piece.haki.LightningGate.rank("hexhaki", "piece.fleet.sailing") == none
            && com.hexhaki.piece.haki.LightningGate.rank("hexhaki", "piece.fist.haki_hit") == none, "no other sound is held back");
        java.util.function.BiFunction<Integer, Integer, com.hexhaki.piece.haki.LightningGate.Verdict> d =
            com.hexhaki.piece.haki.LightningGate::decide;
        com.hexhaki.piece.haki.LightningGate.Verdict play = com.hexhaki.piece.haki.LightningGate.Verdict.PLAY;
        com.hexhaki.piece.haki.LightningGate.Verdict skip = com.hexhaki.piece.haki.LightningGate.Verdict.SKIP;
        com.hexhaki.piece.haki.LightningGate.Verdict replace = com.hexhaki.piece.haki.LightningGate.Verdict.REPLACE;
        int[] ranks = {zap, thunder, bed, conqueror};
        for (int r : ranks) {
            Check.that(d.apply(r, none) == play, "a Haki sound plays when none does (" + r + ")");
            Check.that(d.apply(none, r) == play, "a sound that is not Haki always plays (" + r + ")");
            for (int under : ranks) {
                com.hexhaki.piece.haki.LightningGate.Verdict v = d.apply(r, under);
                Check.that(v != play, "never two Haki sounds at once (" + r + " over " + under + ")");
                Check.that(v == (r > under ? replace : skip), "a greater one takes its place, any other waits it out (" + r + " / " + under + ")");
            }
        }
        // every release is heard: over whatever plays of the rest, and in the place of another release still rolling away
        for (int under : new int[] {zap, thunder, bed, conqueror, release}) {
            Check.that(d.apply(release, under) == replace, "a release's explosion is never swallowed (over " + under + ")");
        }
        for (int r : ranks) {
            Check.that(d.apply(r, release) == skip, "and nothing less is laid over it (" + r + ")");
        }
        // a storm: a thunder for every landing, a zap for every spark, while the Conqueror's plays: not one more sound
        int playing = none;
        int heard = 0;
        int stopped = 0;
        int[] storm = {conqueror, thunder, thunder, zap, thunder, zap, zap, thunder, conqueror, thunder};
        for (int r : storm) {
            com.hexhaki.piece.haki.LightningGate.Verdict v = d.apply(r, playing);
            if (v != skip) {
                stopped += v == replace ? 1 : 0;
                playing = r;
                heard++;
            }
        }
        Check.that(heard == 1 && stopped == 0 && playing == conqueror, "a whole storm under the Conqueror's: one sound (" + heard + ")");
        Check.that(d.apply(conqueror, thunder) == replace && d.apply(conqueror, zap) == replace,
            "the release's boom is never lost under a thunder or a zap: it takes its place");
        Check.that(d.apply(bed, conqueror) == skip, "the clash's struggle waits for its opening to finish");
    }

    static String read(String path) {
        try {
            return new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(path)), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException failure) {
            Check.that(false, path + " unreadable");
            return "";
        }
    }

    /** The JSON object after {@code key} in {@code text} (to its closing brace at the same depth). */
    static String entry(String text, String key) {
        int at = text.indexOf(key);
        Check.that(at >= 0, key + " is in sounds.json");
        if (at < 0) {
            return "";
        }
        int open = text.indexOf('{', at);
        int depth = 0;
        for (int i = open; i < text.length(); i++) {
            char c = text.charAt(i);
            depth += c == '{' ? 1 : c == '}' ? -1 : 0;
            if (depth == 0) {
                return text.substring(open, i + 1);
            }
        }
        return text.substring(open);
    }

    /** An Ogg Vorbis file's length in seconds: its last page's granule position over the identification header's sample rate. */
    static double oggSeconds(java.io.File file) {
        try {
            byte[] b = java.nio.file.Files.readAllBytes(file.toPath());
            int vorbis = indexOf(b, new byte[] {1, 'v', 'o', 'r', 'b', 'i', 's'}, 0);
            long rate = (b[vorbis + 12] & 0xFFL) | (b[vorbis + 13] & 0xFFL) << 8 | (b[vorbis + 14] & 0xFFL) << 16 | (b[vorbis + 15] & 0xFFL) << 24;
            int last = -1;
            for (int i = indexOf(b, new byte[] {'O', 'g', 'g', 'S'}, 0); i >= 0; i = indexOf(b, new byte[] {'O', 'g', 'g', 'S'}, i + 1)) {
                last = i;
            }
            long granule = 0;
            for (int k = 7; k >= 0; k--) {
                granule = granule << 8 | (b[last + 6 + k] & 0xFFL);
            }
            return granule / (double) rate;
        } catch (java.io.IOException | RuntimeException failure) {
            Check.that(false, file + " unreadable: " + failure);
            return -1;
        }
    }

    static int indexOf(byte[] data, byte[] what, int from) {
        outer:
        for (int i = from; i <= data.length - what.length; i++) {
            for (int j = 0; j < what.length; j++) {
                if (data[i + j] != what[j]) {
                    continue outer;
                }
            }
            return i;
        }
        return -1;
    }

    /** 2.4.4 (the owner: a Haki stun makes any entity "actually fall down ... and stay stunned"): every body falls, lies, gets up. */
    /** How long the Conqueror's release fells for, by the hold, the same for every player; the clips it plays; the storm's strikes. */
    static void conquerorStun() {
        Check.that(com.hexhaki.piece.haki.ConquerorStun.TAP == 100, "a tap: 5 seconds");
        int shortest = Math.max(4, (int) Math.floor((com.hexhaki.piece.haki.ConquerorStun.TAP_TICKS + 1) * 0.625)); // the original's charge
        Check.that(com.hexhaki.piece.haki.ConquerorStun.held(shortest / 100F, 0) == 200, "the shortest hold: 10 seconds");
        Check.that(com.hexhaki.piece.haki.ConquerorStun.held(0.04F, 0) == 200, "never under 10 seconds");
        Check.that(com.hexhaki.piece.haki.ConquerorStun.held(1F, 100) == 400, "20 seconds at the longest hold");
        Check.that(com.hexhaki.piece.haki.ConquerorStun.held(1F, 4000) == 400, "never past the most, however long it is held");
        Check.that(com.hexhaki.piece.haki.ConquerorStun.held(0.6F, 400) == com.hexhaki.piece.haki.ConquerorStun.held(0.6F, 0), "time held counts at full charge only");
        int last = -1;
        // every tick of the hold, from just past a tap to the charge held full RAMP ticks: never shorter, never a jump over 3 ticks
        for (int ticks = com.hexhaki.piece.haki.ConquerorStun.TAP_TICKS + 1; ticks <= 160 + 120; ticks++) {
            int charge = Math.max(4, Math.min(100, (int) Math.floor(Math.min(ticks, 160) * 0.625)));
            int stun = com.hexhaki.piece.haki.ConquerorStun.held(charge / 100F, Math.max(0, ticks - 160));
            Check.that(stun >= last, "the longer G is held, the longer the stun (" + ticks + " ticks)");
            Check.that(last < 0 || stun - last <= 3, "the stun grows evenly (" + ticks + " ticks: " + last + " -> " + stun + ")");
            last = stun;
        }
        // the charge and the releases: every name it can play is a file (tools/conqueror_anims.py), upper body only
        for (String name : new String[] {"conqueror_gear5_charge", "supreme_conqueror_release", "conqueror_gear5_release"}) {
            Check.that(com.hexhaki.piece.haki.ConquerorStun.animation(name).equals(name), name + " is everyone's");
            java.io.File file = new java.io.File("src/main/resources/assets/hexhaki/player_animation/" + name + ".json");
            Check.that(file.isFile(), name + " exists");
            try {
                String text = new String(java.nio.file.Files.readAllBytes(file.toPath()), java.nio.charset.StandardCharsets.UTF_8);
                Check.that(!text.contains("Leg\""), name + ": the legs are left to the game");
            } catch (java.io.IOException failure) {
                Check.that(false, name + " unreadable");
            }
        }
        Check.that(com.hexhaki.piece.haki.ConquerorStun.animation("conqueror_tap_point").equals("conqueror_tap_stare"), "the tap is the stare");
        // the tap of whoever has no will yet keys no leg and of the head only its pitch: its turn is the look's (each will's own: WillPoseTests)
        try {
            String stare = new String(java.nio.file.Files.readAllBytes(new java.io.File(
                "src/main/resources/assets/hexhaki/player_animation/conqueror_tap_stare.json").toPath()), java.nio.charset.StandardCharsets.UTF_8);
            Check.that(!stare.contains("Leg\""), "the stare keys no leg");
            java.util.regex.Matcher head = java.util.regex.Pattern.compile("\"head\":\\{([^}]*)\\}").matcher(stare);
            int heads = 0;
            while (head.find()) {
                heads++;
                Check.that(head.group(1).contains("pitch") && !head.group(1).contains("yaw"), "the tap leaves the head's turn to the look");
            }
            Check.that(heads > 10, "the stare holds the gaze every beat");
            Check.that(stare.contains("\"endTick\": 36") || stare.contains("\"endTick\":36"), "the stare lasts 36 ticks");
        } catch (java.io.IOException failure) {
            Check.that(false, "conqueror_tap_stare unreadable");
        }
        // the gust: whoever's Conqueror's Haki is weaker is pushed back and stunned for 2 seconds, never hurt; its reach grows with mastery
        Check.that(com.hexhaki.piece.haki.GustRules.AT == 8, "the wind as the pose lets it out (tools/will_anims.py TAP_AT)");
        Check.that(com.hexhaki.piece.haki.GustRules.STUN == 40, "the weaker felled for 2 seconds");
        Check.that(com.hexhaki.piece.haki.GustRules.range(0) == com.hexhaki.piece.haki.GustRules.RANGE_LEAST
            && com.hexhaki.piece.haki.GustRules.range(1000) == com.hexhaki.piece.haki.GustRules.RANGE_MOST
            && com.hexhaki.piece.haki.GustRules.range(2000) == com.hexhaki.piece.haki.GustRules.RANGE_MOST, "its reach by mastery, capped");
        for (int m = 0; m < 1000; m += 50) {
            Check.that(com.hexhaki.piece.haki.GustRules.range(m + 50) > com.hexhaki.piece.haki.GustRules.range(m)
                && com.hexhaki.piece.haki.GustRules.push(m + 50) > com.hexhaki.piece.haki.GustRules.push(m), "more mastery, more reach and push");
        }
        Check.that(com.hexhaki.piece.haki.GustRules.inside(0, 0, 8, 0, 0, 1, 10, 0.3), "straight ahead: in");
        Check.that(!com.hexhaki.piece.haki.GustRules.inside(0, 0, -3, 0, 0, 1, 10, 0.3), "behind: out");
        Check.that(!com.hexhaki.piece.haki.GustRules.inside(0, 0, 12, 0, 0, 1, 10, 0.3), "past its reach: out");
        double edge = Math.toRadians(com.hexhaki.piece.haki.GustRules.HALF + 6.0);
        Check.that(!com.hexhaki.piece.haki.GustRules.inside(Math.sin(edge) * 9, 0, Math.cos(edge) * 9, 0, 0, 1, 10, 0.3),
            "a slim body far off, past the cone's edge: out");
        Check.that(com.hexhaki.piece.haki.GustRules.inside(Math.sin(edge) * 2, 0, Math.cos(edge) * 2, 0, 0, 1, 10, 0.6),
            "a wide body near, at the cone's edge: caught (better hits)");
        Check.that(com.hexhaki.piece.haki.GustRules.COOLDOWN == 160L && com.hexhaki.piece.server.ConquerorGust.COOLDOWN == 160L,
            "the tap's cooldown: 8 seconds (the stare's was 30)");
        Check.that(com.hexhaki.piece.server.ConquerorRelease.cooldown(4) == 80L && com.hexhaki.piece.server.ConquerorRelease.cooldown(100) == 480L
            && com.hexhaki.piece.server.ConquerorRelease.cooldown(52) == 280L, "a held release's cooldown: 4 to 24 seconds (was 10 to 60)");
        meeting();
        Check.near(com.hexhaki.piece.haki.GustArt.front(0.0), 0.0, 1e-9, "the wind's front starts at the face");
        Check.near(com.hexhaki.piece.haki.GustArt.front(1.0), 1.0, 1e-9, "and ends at its reach");
        Check.that(com.hexhaki.piece.haki.GustArt.front(0.3) > 0.5, "fast out, slowing");
        try {
            String release = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/ConquerorRelease.java"));
            String clash = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/ConquerorClash.java"));
            String gust = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/ConquerorGust.java"));
            for (String[] file : new String[][] {{"ConquerorRelease", release}, {"ConquerorClash", clash}, {"ConquerorGust", gust}}) {
                Check.that(!file[1].contains("m_6469_("), file[0] + ": the Conqueror's Haki hurts no one (no LivingEntity.hurt)");
                Check.that(!file[1].contains("ShipStrikes."), file[0] + ": nor any ship");
            }
            Check.that(release.contains("public static boolean hurt(LivingEntity body, DamageSource source, float amount) {\n        return false;"),
                "the original's release damage (applyConqueror's hurt) answered with nothing");
            Check.that(clash.contains("public static void fell(LivingFallEvent event)") && gust.contains("ConquerorClash.spare("),
                "falls after its throws and pushes spared");
            Check.that(!gust.contains("S2CUoFx(ConquerorAura.SKY") && !gust.contains("ConquerorAura.bolts(") && !gust.contains("HakiBolts"),
                "the gust throws no lightning");
            Check.that(!java.nio.file.Files.exists(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/ConquerorStare.java")),
                "the stare is gone (the gust in its place)");
        } catch (java.io.IOException failure) {
            Check.that(false, "the Conqueror's sources unreadable");
        }
        // the storm's strikes: a strand along the ground strikes a body on it, not one beside it nor one under it in the air
        java.util.List<com.hexhaki.piece.haki.ConquerorStorm.Strand> line = java.util.List.of(new com.hexhaki.piece.haki.ConquerorStorm.Strand(
            new double[] {0, 0.2, 0, 40, 0.2, 0}, new float[] {0.6F, 0.6F}, new double[] {1, 1}, 0F, 20, 40.0, 1L, com.hexhaki.piece.haki.ConquerorStorm.SPEED));
        Check.that(com.hexhaki.piece.haki.ConquerorStorm.strikes(line, 20, 0.3, 0, 1.8, 0.9), "a strand on the ground strikes a body on it");
        Check.that(!com.hexhaki.piece.haki.ConquerorStorm.strikes(line, 20, 4, 0, 1.8, 0.9), "not one four blocks to the side");
        Check.that(!com.hexhaki.piece.haki.ConquerorStorm.strikes(line, 50, 0, 0, 1.8, 0.9), "not one past its end");
        Check.that(!com.hexhaki.piece.haki.ConquerorStorm.strikes(line, 20, 0, 6, 7.8, 0.9), "not one flying high over it");
        int struck = 0;
        for (long seed = 1; seed <= 40; seed++) {
            java.util.List<com.hexhaki.piece.haki.ConquerorStorm.Strand> storm = com.hexhaki.piece.haki.ConquerorStorm.release(1000, seed, true);
            for (int a = 0; a < 36; a++) {
                double d = 25.0;
                struck += com.hexhaki.piece.haki.ConquerorStorm.strikes(storm, Math.cos(a * Math.PI / 18) * d, Math.sin(a * Math.PI / 18) * d, 0, 1.8,
                    0.9) ? 1 : 0;
            }
        }
        Check.that(struck > 0 && struck < 40 * 36, "the storm strikes some bodies round it and misses others (" + struck + " of " + 40 * 36 + ")");
    }

    /** 2.5.2: strokes wholly outside the view are not built; one in it, or round the eye, always is; a heart builds nothing. */
    static void culled() {
        Check.that(BoltMesh.seen(0, 0, -10, 1, 0, 0, -1), "straight ahead: seen");
        Check.that(!BoltMesh.seen(0, 0, 10, 1, 0, 0, -1), "straight behind: not built");
        Check.that(BoltMesh.seen(0, 0, 3, 5, 0, 0, -1), "behind but round the eye: seen");
        Check.that(BoltMesh.seen(10, 0, -1, 1, 0, 0, -1), "far to the side, a little ahead: seen (wider than any view)");
        Check.that(!BoltMesh.seen(10, 0, 4, 1, 0, 0, -1), "to the side and behind: not built");
        // every point a bolt is drawn at lies in its sphere, danced or not
        Bolt bolt = new Bolt(new double[] {0, 0, 0, 1, 2, 0, 3, 1, 1, 6, 0, 2}, new float[] {0.2F, 0.2F, 0.15F, 0.1F}, 0xFFFF0000, Bolt.CORE, 0F,
            12, 0F, 42L, 0.3);
        double[] b = bolt.bounds();
        double[] at = new double[3];
        for (double age = 0; age < 12; age += 0.5) {
            for (int i = 0; i < bolt.count(); i++) {
                bolt.dancing(i, age, at);
                double d = Math.sqrt(Math.pow(at[0] - b[0], 2) + Math.pow(at[1] - b[1], 2) + Math.pow(at[2] - b[2], 2));
                Check.that(d <= b[3], "a danced point stays inside the bolt's sphere");
            }
        }
        // 2.5.2: the dance made without a SplittableRandom a point a frame is exactly the one made with it
        java.util.Random draw = new java.util.Random(7);
        for (int trial = 0; trial < 2000; trial++) {
            long seed = draw.nextLong();
            int i = 1 + draw.nextInt(2);
            double age = draw.nextDouble() * 30;
            Bolt d = new Bolt(bolt.points, bolt.widths, bolt.color, bolt.kind, 0F, 12, 0F, seed, 0.3);
            d.dancing(i, age, at);
            long frame = (long) Math.floor(Math.max(0.0, age) / 2.0);
            java.util.SplittableRandom random = new java.util.SplittableRandom(seed * 0x9E3779B97F4A7C15L + i * 0x632BE59BD9B4E019L
                + frame * 0x85EBCA77C2B2AE63L);
            double px = d.points[(i + 1) * 3] - d.points[(i - 1) * 3];
            double py = d.points[(i + 1) * 3 + 1] - d.points[(i - 1) * 3 + 1];
            double pz = d.points[(i + 1) * 3 + 2] - d.points[(i - 1) * 3 + 2];
            double piece = Math.sqrt(px * px + py * py + pz * pz) * 0.5;
            double[] across = com.hexhaki.piece.haki.Jag.across(px, py, pz);
            double u = random.nextDouble(-1.0, 1.0) * 0.3 * piece;
            double v = random.nextDouble(-1.0, 1.0) * 0.3 * piece;
            Check.near(at[0], d.points[i * 3] + across[0] * u + across[3] * v, 1e-12, "the same dance (x)");
            Check.near(at[1], d.points[i * 3 + 1] + across[1] * u + across[4] * v, 1e-12, "the same dance (y)");
            Check.near(at[2], d.points[i * 3 + 2] + across[2] * u + across[5] * v, 1e-12, "the same dance (z)");
        }
        int[] quads = {0};
        BoltMesh.build(new Bolt(bolt.points, bolt.widths, 0xFFFFFFFF, Bolt.HEART, 0F, 12, 0F, 42L, 0.3), BoltMesh.Frame.at(0, 0, -5), 3, 0.001,
            (glow, xyz, argb) -> quads[0]++);
        Check.that(quads[0] == 0, "a heart builds nothing");
    }

    /** 2.5.1: a stunned player's own view goes over with them: to the sky backwards, the ground forwards, the world on its side sideways. */
    static void stunView() {
        double lie = com.hexhaki.piece.haki.StunFall.LIE;
        double deg = Math.toDegrees(lie);
        // facing +z (yaw 0): backwards is -z, forwards +z, their right is -x
        double[] back = com.hexhaki.piece.haki.StunFall.view(lie, 0, -1, 0);
        Check.near(back[1], -deg, 1e-9, "over backwards: looking up at the sky");
        Check.near(back[0], 0, 1e-9, "over backwards: not rolled");
        double[] front = com.hexhaki.piece.haki.StunFall.view(lie, 0, 1, 0);
        Check.near(front[1], deg, 1e-9, "over forwards: looking at the ground");
        double[] right = com.hexhaki.piece.haki.StunFall.view(lie, -1, 0, 0);
        Check.near(right[0], deg, 1e-9, "over to the right: rolled right");
        Check.near(right[1], 0, 1e-9, "over to the right: not tipped");
        // facing -x (yaw 90): their right is -z
        double[] turned = com.hexhaki.piece.haki.StunFall.view(lie, 0, -1, 90);
        Check.near(turned[0], deg, 1e-9, "the roll follows the way they faced as they fell");
        Check.near(com.hexhaki.piece.haki.StunFall.view(0, 0, -1, 0)[1], 0, 1e-12, "upright: the view as it is");
    }

    /**
     * A stunned body: a push lifts it a jump at most and never far off the ground, its limbs lie where they fall with nothing held up in the
     * air, and whatever it did is over: it thinks no more, lets go of a helm and a gun, and its eyes are shut.
     */
    static void stunned() {
        Check.that(com.hexhaki.piece.haki.StunFall.rise(3.0, 0.0) == com.hexhaki.piece.haki.StunFall.RISE
            && com.hexhaki.piece.haki.StunFall.rise(0.2, 1.0) == 0.2 && com.hexhaki.piece.haki.StunFall.rise(-1.0, 9.0) == -1.0,
            "a push lifts a stunned body no more than a jump would, and it may always fall");
        Check.that(com.hexhaki.piece.haki.StunFall.rise(0.4, com.hexhaki.piece.haki.StunFall.HIGH) == 0.0, "and never high");
        double y = 0.0;
        double up = 0.0;
        double top = 0.0;
        for (int t = 0; t < 200; t++) { // pushed up as hard as can be, tick after tick
            up = com.hexhaki.piece.haki.StunFall.rise(5.0, y);
            y += up;
            top = Math.max(top, y);
        }
        Check.that(top < com.hexhaki.piece.haki.StunFall.HIGH + com.hexhaki.piece.haki.StunFall.RISE, "no stun sends a body up into the sky: " + top);
        for (long seed = 0; seed < 300; seed++) {
            for (double aside = -1.0; aside <= 1.0; aside += 0.25) {
                float[][] p = com.hexhaki.piece.haki.StunFall.limp(seed, 1.0, aside);
                Check.that(p.length == 8 && p[0][7] == 0.0F && p[1][7] == 0.0F, "the body and the head are the fall's own");
                for (int part = 2; part < 6; part++) {
                    double out = part % 2 == 0 ? p[part][5] : -p[part][5];
                    Check.that(p[part][7] == 1.0F && Float.isFinite(p[part][3]) && out > -4.0 && out < 70.0, "its limbs lie where they fall");
                    boolean under = (part % 2 == 0) == (aside > 0.0);
                    Check.that(Math.abs(aside) < 1.0 || under || out <= 0.5, "on its side, nothing of it stands up in the air");
                }
            }
            Check.that(com.hexhaki.piece.haki.StunFall.limp(seed, 0.0, 0.0)[2][7] == 0.0F, "on its feet, its limbs are its own");
        }
        try {
            java.nio.file.Path src = java.nio.file.Path.of("src/main/java/com/hexhaki/piece");
            String falls = java.nio.file.Files.readString(src.resolve("server/HakiFalls.java"));
            for (String ends : new String[] {"body.m_8127_();", "body.m_5810_();", "Clashes.stop(body, now, false);", "CombatActions.cut(player);",
                "SwordServer.felled(player, now);", "fighter.felled(now);"}) {
                Check.that(falls.contains(ends), "going down ends whatever it did: " + ends);
            }
            Check.that(java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/hexpiece.mixins.json")).contains("\"MobMixin\"")
                && java.nio.file.Files.readString(src.resolve("mixin/MobMixin.java")).contains("HakiFalls.still("), "a mob that is down does not think");
            Check.that(java.nio.file.Files.readString(java.nio.file.Path.of("patch/PiecePatch.java")).contains("\"forcedConquerorStun\""),
                "the stun no longer stops a body dead every tick");
            for (String seen : new String[] {"SeaFighterRenderer", "CivilianRenderer", "ChildRenderer"}) {
                String drawn = java.nio.file.Files.readString(src.resolve("client/npc/" + seen + ".java"));
                Check.that(drawn.contains("Tumbles.out(") && drawn.contains("Tumbles.limp("), seen + ": its eyes shut, its limbs limp");
            }
            String ship = java.nio.file.Files.readString(src.resolve("fleet/FleetShip.java"));
            Check.that(ship.split("HakiFalls\\.helpless\\(", -1).length - 1 >= 6, "nobody who is down steers, mans or fires a ship");
            // a clash is between its two alone
            String warlord = java.nio.file.Files.readString(src.resolve("npc/Warlord.java"));
            Check.that(warlord.indexOf("WarlordHaki.tick(this") < warlord.indexOf("Dreadfall.watch(this"), "no star is called in a clash");
            Check.that(java.nio.file.Files.readString(src.resolve("server/Dreadfall.java")).contains("!ConquerorClash.busy(p)")
                && java.nio.file.Files.readString(src.resolve("npc/SeaFighter.java")).contains("ConquerorClash.busy(this.foe)"),
                "nobody else touches the two of a clash");
        } catch (java.io.IOException unread) {
            throw new IllegalStateException(unread);
        }
    }

    static void stunFall() {
        stunned();
        com.hexhaki.piece.haki.StunFall.Frame start = com.hexhaki.piece.haki.StunFall.at(0, 40, 1L);
        Check.that(start.angle() == 0 && start.slide() == 0, "upright the instant the stun lands");
        double last = -1;
        for (double t = 0; t <= com.hexhaki.piece.haki.StunFall.FALL_TICKS; t += 0.25) {
            double a = com.hexhaki.piece.haki.StunFall.at(t, 40, 1L).angle();
            Check.that(a >= last, "it falls over, never back, while it falls");
            last = a;
        }
        com.hexhaki.piece.haki.StunFall.Frame lying = com.hexhaki.piece.haki.StunFall.at(25, 40, 1L);
        Check.that(lying.angle() > Math.toRadians(70) && lying.angle() < Math.toRadians(95) && lying.flat() > 0.9,
            "it lies down, nearly flat, not through the ground");
        Check.that(lying.slide() > 0 && lying.slide() <= 0.5, "a small fall back: slid a little, not thrown");
        Check.that(Math.abs(lying.head()) > 0.2, "its head lolled to one side");
        for (double t = com.hexhaki.piece.haki.StunFall.FALL_TICKS + com.hexhaki.piece.haki.StunFall.SETTLE_TICKS; t < 40; t += 0.5) {
            Check.that(com.hexhaki.piece.haki.StunFall.at(t, 40, 7L).angle() > Math.toRadians(70), "it stays down while it is stunned");
        }
        Check.that(com.hexhaki.piece.haki.StunFall.at(40 + com.hexhaki.piece.haki.StunFall.GETUP_TICKS * 0.5, 40, 1L).angle() < lying.angle(),
            "it gets up once the stun is over");
        Check.that(com.hexhaki.piece.haki.StunFall.over(40 + com.hexhaki.piece.haki.StunFall.GETUP_TICKS, 40)
            && !com.hexhaki.piece.haki.StunFall.over(39, 40), "and is done once it is up");
        Check.that(com.hexhaki.piece.haki.StunFall.down(10) == com.hexhaki.piece.haki.StunFall.MIN_DOWN
            && com.hexhaki.piece.haki.StunFall.down(200) == 200, "down a while at least, longer for a longer stun");
        // the way it falls: mostly away from the user, some to a side, never toward the user; any way when no user is known
        int away = 0;
        int sideways = 0;
        for (int i = 0; i < 400; i++) {
            double r1 = (i % 20) / 20.0 + 0.01;
            double r2 = (i / 20) / 20.0 + 0.01;
            double[] d = com.hexhaki.piece.haki.StunFall.direction(0, 1, r1, r2);
            Check.near(Math.hypot(d[0], d[1]), 1.0, 1e-9, "a way on the ground");
            Check.that(d[1] > -0.35, "never back toward the one who let it out");
            if (d[1] > Math.cos(Math.toRadians(36))) {
                away++;
            } else {
                sideways++;
            }
        }
        Check.that(away > sideways * 2 && sideways > 0, "usually straight away, now and then to one side");
        double[] any = com.hexhaki.piece.haki.StunFall.direction(0, 0, 0.3, 0.6);
        Check.near(Math.hypot(any[0], any[1]), 1.0, 1e-9, "some way even when no one is known");
        for (long seed = 0; seed < 50; seed++) {
            for (double t = 0; t < 60; t += 0.5) {
                com.hexhaki.piece.haki.StunFall.Frame f = com.hexhaki.piece.haki.StunFall.at(t, 40, seed);
                Check.that(Double.isFinite(f.angle()) && f.angle() >= -1e-9 && f.angle() < Math.toRadians(95), "a fall no further than flat");
            }
        }
    }
    /**
     * 3.6.3 (the owner: "the conquerors haki is the 3d lightning ... make the lightning 3d once it for
     * all, all of it", and "the tip of the lightning has to be sharp"): the storm's rim stroke is one round lit tube (its quads shaded
     * across, not bands of one colour), its body stroke adds nothing under it, and every free end comes to a point.
     */
    static void solid3d() {
        com.hexhaki.piece.haki.HakiColour[] sets = com.hexhaki.piece.haki.HakiColour.values();
        for (com.hexhaki.piece.haki.HakiColour set : sets) {
            java.util.List<com.hexhaki.piece.haki.Bolt> blast = com.hexhaki.piece.haki.ConquerorStorm.blast(4.0, 10, -1.2, 14L, 1.0);
            int solid = 0;
            java.util.Set<Integer> shades = new java.util.HashSet<>();
            int bodies = 0;
            for (com.hexhaki.piece.haki.Bolt raw : blast) {
                com.hexhaki.piece.haki.Bolt bolt = raw.tinted(set.rim);
                double[] q = bolt.points.clone();
                for (int i = 0; i < q.length; i += 3) {
                    q[i + 2] += 6.0;
                }
                com.hexhaki.piece.haki.Bolt placed = new com.hexhaki.piece.haki.Bolt(q, bolt.widths, bolt.color, bolt.kind, bolt.delay,
                    bolt.duration, bolt.crawl, bolt.seed, bolt.dance);
                int[] count = {0};
                com.hexhaki.piece.haki.BoltMesh.build(placed, com.hexhaki.piece.haki.BoltMesh.Frame.at(0, -1.0, 0), 4.0, 0.0013, (glow, xyz, argb) -> {
                    if (!glow) {
                        count[0]++;
                        for (int c : argb) {
                            shades.add(c & 0xF0F0F0);
                        }
                    }
                });
                if (bolt.kind == com.hexhaki.piece.haki.Bolt.BODY) {
                    bodies += count[0];
                } else {
                    solid += count[0];
                }
                Check.that(bolt.widths[bolt.widths.length - 1] == 0.0F, set.display + ": a blast's bolt ends in a sharp point");
                Check.that(bolt.widths[0] == 0.0F, set.display + ": a blast's bolt leaves the blast as a point");
            }
            Check.that(solid > 60, set.display + ": the blast's bolts are built as tubes (" + solid + " quads)");
            Check.that(bodies == 0, set.display + ": the storm's body stroke is drawn whole by its rim stroke (nothing under it)");
            // 4.1.1 (the owner: "red with the core pure black (tubes still)"): its middle pure black, the red rising round its sides
            Check.that(!com.hexhaki.piece.haki.HakiColour.blackCore(set.rim) || shades.contains(0),
                set.display + ": the tubes' middle pure black");
            Check.that(shades.size() > (com.hexhaki.piece.haki.HakiColour.blackCore(set.rim) ? 8 : 12),
                set.display + ": the tubes are shaded round (" + shades.size() + " shades), not flat bands");
        }
        java.util.List<com.hexhaki.piece.haki.Bolt> strike = com.hexhaki.piece.haki.ConquerorStorm.strike(new double[] {0, 1, 0},
            new double[] {3, 2, 1}, 0.2F, 0.3F, 0xFF1A2E, 0, 6, 0, 9L);
        for (com.hexhaki.piece.haki.Bolt bolt : strike) {
            Check.that(bolt.widths[bolt.widths.length - 1] == 0.0F, "a strike (sparks, a style blow's crackle) ends in a sharp point");
        }
        java.util.List<com.hexhaki.piece.haki.Bolt> chained = com.hexhaki.piece.haki.ConquerorStorm.strike(new double[] {0, 1, 0},
            new double[] {3, 2, 1}, 0.2F, 0.3F, 0xFF1A2E, 0, 6, 0, 9L, false);
        Check.that(chained.get(0).widths[chained.get(0).widths.length - 1] > 0.0F, "a piece of a chain keeps its end full for the next");
        float[] w = com.hexhaki.piece.haki.ConquerorStorm.sharpen(new double[] {0, 0, 0, 1, 0, 0, 2, 0, 0, 3, 0, 0}, new float[] {0.4F, 0.4F, 0.4F, 0.4F},
            true, true);
        Check.that(w[0] == 0.0F && w[3] == 0.0F && w[1] > 0.0F && w[2] > 0.0F, "sharpen points both ends and keeps the middle");
    }

    /**
     * Gear 5's lightning lance: the same bolt as before, always blue whoever throws it (never the thrower's Haki colour), glowing as
     * thick as every will's lightning without the Will of Control's teal fade. Star Gun strikes one body only (server/StarGun).
     */
    static void lance() {
        int blue = com.hexhaki.piece.client.haki.LanceLightning.BLUE;
        Check.that((blue & 0xFF) == 0xFF && ((blue >> 16) & 0xFF) < 100, "the lance's lightning is blue");
        Check.that(com.hexhaki.piece.haki.HakiColour.thick(blue) && !com.hexhaki.piece.haki.HakiColour.fades(blue),
            "the lance's blue glows as thick as a will's, never fading to teal");
        for (Bolt bolt : ConquerorStorm.strike(new double[] {0, 0, 0}, new double[] {0, 0, 4}, 0.14F, 0.45F, blue, 0.0F, 8, 0.0F, 9L)) {
            Bolt tinted = bolt.tinted(blue);
            if (tinted.kind == Bolt.EDGE) {
                Check.that((tinted.color & 0xFFFFFF) == blue, "the lance's bolt is rimmed in its blue");
            }
        }
        try {
            String source = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/haki/LanceLightning.java"));
            Check.that(!source.contains("colorOf(") && !source.contains("nearestPlayer(") && source.contains("int color = BLUE;")
                && source.contains("ConquerorStorm.strike(a, b, w, 0.45F, color, 0.0F, 8, 0.0F, seed)"),
                "the lance keeps its bolt and never takes a player's Haki colour");
            String star = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/StarGun.java"));
            Check.that(star.contains("NikaRules.nearestFirst(") && star.contains("press(player, s, met.get(0), now)"), "Star Gun strikes the first body alone");
        } catch (java.io.IOException failure) {
            throw new AssertionError(failure);
        }
    }

    /** Two taps against each other meet between the two; no clash, nobody held. */
    private static void meeting() {
        for (double d : new double[] {1.5, 5.0, 12.0, 20.0, 30.0}) {
            Check.that(com.hexhaki.piece.haki.GustRules.meets(0, 0, d, 0, 0, 1, 16, 0, 0, -1, 16), "face to face " + d + " blocks apart: they meet");
            Check.that(!com.hexhaki.piece.haki.GustRules.meets(0, 0, d, 0, 0, 1, 16, 0, 0, 1, 16), "one blown at the other's back: no meeting");
            Check.that(!com.hexhaki.piece.haki.GustRules.meets(0, 0, d, 1, 0, 0, 16, 0, 0, -1, 16), "one blown aside: no meeting");
            for (double ahead = 0.0; ahead <= com.hexhaki.piece.haki.GustRules.MEET; ahead++) {
                double at = com.hexhaki.piece.haki.GustRules.meetsAt(ahead, d, 16, 16);
                int in = com.hexhaki.piece.haki.GustRules.meetsIn(ahead, d, 16, 16);
                Check.that(at >= 0.2 && at <= 0.8, "between the two, never in a face: " + at);
                Check.that(in >= 0 && in <= com.hexhaki.piece.haki.GustRules.BLOWN, "while they still blow: " + in);
                Check.that(ahead > 0.0 || Math.abs(at - 0.5) < 1.0E-9, "let out together: half way");
            }
        }
        Check.that(!com.hexhaki.piece.haki.GustRules.meets(0, 0, 40, 0, 0, 1, 16, 0, 0, -1, 16), "too far apart: no meeting");
        Check.that(com.hexhaki.piece.haki.GustRules.met(1000, 1000) > com.hexhaki.piece.haki.GustRules.met(0, 0)
            && com.hexhaki.piece.haki.GustRules.met(1000, 1000) < 5.0, "a small burst, bigger for stronger wills");
        double[] most = {0.0};
        for (double age = 0.0; age <= com.hexhaki.piece.haki.GustRules.MET_LIFE; age += 0.5) {
            int[] quads = {0};
            com.hexhaki.piece.haki.GustArt.met((xyz, argb) -> {
                quads[0]++;
                for (double v : xyz) {
                    Check.that(Double.isFinite(v) && Math.abs(v) < 60.0, "the burst drawn where it is");
                }
            }, 0, 0, 8, 0, 0, 1, 4.4, age, 0xFF2A2A, 0x0A0306, 0xFFD040, 0x5A3A00, 7);
            most[0] = Math.max(most[0], quads[0]);
        }
        Check.that(most[0] > 200 && most[0] < 9000, "its quads at most: " + most[0]);
    }
}
