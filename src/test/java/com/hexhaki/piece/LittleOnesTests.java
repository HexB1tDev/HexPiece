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

import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.cosy.CradleScene;
import com.hexhaki.piece.family.ChildLines;
import com.hexhaki.piece.family.ChildPose;
import com.hexhaki.piece.family.ChildRules;
import com.hexhaki.piece.npc.Stature;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * A player's baby and toddler: they say nothing but their own few words, whatever is put in their mouths; however they sit, lie, are held
 * or waddle, no part of them jumps from one moment to the next, nor turns further than a body does; in the arms they are where the arms
 * are, and the way up and down is one smooth way.
 */
public final class LittleOnesTests {
    private LittleOnesTests() {
    }

    public static void main(String[] args) throws Exception {
        words();
        poses();
        cradle();
        asleep();
        wiring();
        Check.done("LittleOnesTests");
    }

    static void words() {
        for (ChildRules.Age age : ChildRules.Age.values()) {
            for (ChildLines.When when : ChildLines.When.values()) {
                Set<String> said = new HashSet<>();
                for (int roll = -20; roll < 60; roll++) {
                    String line = ChildLines.of(age, when, roll, "Dad");
                    if (age.talks()) {
                        Check.that(line.isEmpty(), age + " talks for itself");
                        continue;
                    }
                    Check.that(!line.isBlank() && line.length() <= 60 && !line.contains("{"), age + " " + when + ": " + line);
                    Check.that(!line.toLowerCase(Locale.ROOT).matches(".*(fight|warlord|bounty|haki|marine|pirate|village|berr).*"), "no talk of the seas: " + line);
                    Check.that(ChildLines.own(age, line, roll, "Dad").equals(line), age + ": its own words stay as they are: " + line);
                    said.add(line);
                }
                Check.that(age.talks() || !said.isEmpty(), age + " " + when + ": something to say");
            }
        }
        for (String grown : new String[] {"I want to fight you! Train me!", "A warlord? In our village?", "Good day, captain.", "When I grow up I'll be a pirate!"}) {
            for (int roll = 0; roll < 40; roll++) {
                for (ChildRules.Age age : new ChildRules.Age[] {ChildRules.Age.BABY, ChildRules.Age.TODDLER}) {
                    String line = ChildLines.own(age, grown, roll * 7919, "Mom");
                    Check.that(!line.equals(grown) && ChildLines.own(age, line, 0, "Mom").equals(line), age + ": never a grown one's line, but its own: " + line);
                }
                Check.that(ChildLines.own(ChildRules.Age.CHILD, grown, roll, "Mom").equals(grown), "a child says what it has to say");
            }
        }
        Check.that(ChildLines.own(ChildRules.Age.BABY, ChildLines.ASLEEP, 0, "Mom").equals(ChildLines.ASLEEP), "asleep is asleep");
    }

    interface At {
        void at(double t, int seed, float[] p);
    }

    static void poses() {
        steady("sitting", (t, seed, p) -> ChildPose.sits(t, seed, 0.0, p), 0.30, 1.9);
        steady("reaching up", (t, seed, p) -> ChildPose.sits(t, seed, 1.0, p), 0.12, 2.4);
        steady("reaching as it sits", (t, seed, p) -> ChildPose.sits(t, seed, 0.5 - 0.5 * Math.cos(t * 0.1), p), 0.40, 2.4);
        steady("held", (t, seed, p) -> ChildPose.held(t, seed, 0.0, p), 0.10, 2.0);
        steady("rocked", (t, seed, p) -> ChildPose.held(t, seed, CradleScene.rocks(t % CradleScene.ROCK), p), 0.35, 2.0);
        for (float limbs : new float[] {0.5F, 0.75F, 1.0F}) {
            steady("asleep, limbs " + limbs, (t, seed, p) -> ChildPose.lies(t, seed, limbs, p), 0.12, 2.6);
        }
        steady("waddling", (t, seed, p) -> ChildPose.waddles(t * 0.8, 0.5 + 0.5 * Math.sin(t * 0.02), 1.0, p), 0.40, 1.2);
        // its feet on the ground, its head a player's, whatever its limbs
        float[] at = new float[6];
        for (float limbs = 0.5F; limbs <= 1.0F; limbs += 0.05F) {
            ChildPose.lay(limbs, at);
            Check.near(at[5] + 12.0 * limbs, 24.0, 1e-4, "its feet on the ground");
            Check.near(at[1] + 12.0 * limbs, at[5], 1e-4, "its legs under its body");
            Check.near(at[0], at[1], 1e-4, "its head on its shoulders");
        }
        Check.near(ChildPose.little(0.5F), 1.0, 1e-6, "a baby all of a little one");
        Check.near(ChildPose.little(1.0F), 0.0, 1e-6, "a child none");
    }

    private static void steady(String what, At pose, double jump, double most) {
        float[] p = new float[ChildPose.PARTS * ChildPose.CHANNELS];
        float[] was = new float[p.length];
        for (int seed = -3; seed < 24; seed++) {
            for (int i = 0; i <= 2400; i++) {
                pose.at(i * 0.5, seed * 1013, p);
                for (int j = 0; j < p.length; j++) {
                    Check.that(!Float.isNaN(p[j]) && Math.abs(p[j]) <= most, what + ": no part turned further than a body does: " + p[j]);
                    if (i > 0) {
                        Check.that(Math.abs(p[j] - was[j]) < jump, what + ": no part jumps (" + j / ChildPose.CHANNELS + " by " + (p[j] - was[j]) + " at " + i * 0.5 + ", seed "
                            + seed + ")");
                    }
                }
                System.arraycopy(p, 0, was, 0, p.length);
            }
        }
    }

    static void cradle() {
        double[] at = new double[CradleScene.PLACE];
        double[] was = new double[CradleScene.PLACE];
        double[] c = new double[CosyScene.CHANNELS];
        for (boolean own : new boolean[] {false, true}) {
            for (double days : new double[] {0.0, 1.0, 2.0, 3.5, 4.9}) {
                for (boolean girl : new boolean[] {false, true}) {
                    double size = ChildRules.size(days) * Stature.height(girl);
                    for (int i = 0; i <= 800; i++) {
                        double t = i * 0.25;
                        double gone = t < 160.0 ? -1.0 : t - 160.0;
                        double rock = t >= 60.0 && t < 60.0 + CradleScene.ROCK ? t - 60.0 : -1.0;
                        CradleScene.at(t, t, gone, rock, t * 0.6, t > 110.0 ? 0.8 : 0.0, size, CradleScene.sit(days, Stature.height(girl)), own, 7, at, c);
                        for (int j = 0; j < at.length; j++) {
                            Check.that(!Double.isNaN(at[j]), "somewhere");
                            if (i > 0 && j < CradleScene.ROLL) {
                                Check.that(Math.abs(at[j] - was[j]) < 0.09, "no jump in the arms: " + (at[j] - was[j]) + " at " + t);
                            } else if (i > 0) {
                                Check.that(Math.abs(at[j] - was[j]) < 3.0, "nor a jerk: " + (at[j] - was[j]) + " at " + t);
                            }
                        }
                        System.arraycopy(at, 0, was, 0, at.length);
                        if (t > 20.0 && t < 60.0) {
                            double under = at[CradleScene.H] - c[CosyScene.MY_LEFT + 2];
                            Check.that(under > (own ? -0.24 : -0.08) && under < 0.14, "it sits on the player's hand: " + under);
                            Check.that(Math.abs(at[CradleScene.R] - c[CosyScene.MY_LEFT]) < 0.16, "over it");
                            Check.that(at[CradleScene.U] - 0.25 * size > 0.12, "before the player's chest, not in it");
                        }
                    }
                    Check.near(at[CradleScene.H], 0.0, 1e-6, "on the ground again");
                }
            }
        }
        Check.near(CradleScene.rocks(-1.0), 0.0, 1e-9, "not rocked");
        Check.near(CradleScene.rocks(CradleScene.ROCK), 0.0, 1e-9, "nor after it");
        Check.that(CradleScene.rocks(18.0) > 0.99, "rocked in between");
        double[] own = new double[CradleScene.PLACE];
        for (double days = 0.0; days < 5.0; days += 0.25) {
            double size = ChildRules.size(days) * Stature.MAN;
            CradleScene.at(100.0, 100.0, -1.0, -1.0, 0.0, 0.0, size, CradleScene.sit(days, Stature.MAN), true, 7, own, c);
            double top = own[CradleScene.H] + CradleScene.sit(days, Stature.MAN);
            Check.that(top < 1.57, "the way ahead stays in sight over its head (day " + days + "): " + top);
        }
        Check.that(CosyStand.LEGS > 0, "the frame is the standing scenes'");
    }

    /** In bed the top of its head is on the pillow and its feet on the bed, whatever its height. */
    static void asleep() {
        for (double days = 0.0; days <= 30.0; days += 0.5) {
            for (boolean girl : new boolean[] {false, true}) {
                double tall = ChildRules.height(days) * Stature.height(girl);
                Check.that(tall - 0.40 < 1.55, "it fits its bed (day " + days + "): " + tall);
            }
        }
    }

    /** What it says goes through its own few words wherever it is said, and it is born into a bed of its own. */
    static void wiring() throws Exception {
        String main = "src/main/java/com/hexhaki/piece/";
        Check.that(Files.readString(Path.of(main + "server/Bubbles.java")).contains("ChildLines.own("), "aloud");
        Check.that(Files.readString(Path.of(main + "server/SeaTalkServer.java")).contains("ChildLines.own("), "in the talk");
        Check.that(Files.readString(Path.of(main + "server/FamilyServer.java")).contains("ChildBeds.born("), "a bed from its first day");
        Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/player_animation/" + CradleScene.CLIP + ".json")), "the player's arms about it");
    }
}
