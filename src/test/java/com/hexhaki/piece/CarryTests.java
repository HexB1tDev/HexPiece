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

import com.hexhaki.piece.cosy.CarryArt;
import com.hexhaki.piece.cosy.CarryLines;
import com.hexhaki.piece.cosy.CarryScene;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.SeaTalk;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

/**
 * A partner in the player's arms (cosy/CarryScene): whatever their size and at every moment, their back and knees lie on the player's arms, no
 * arm goes through a head, no head through a body, nothing jumps from one tick to the next, and nothing else can be done meanwhile.
 */
public final class CarryTests {
    public static void main(String[] args) throws Exception {
        bodies(args.length > 0);
        smooth();
        feet();
        hearts();
        clip();
        lines();
        chest();
        wiring();
        nearer();
        will();
        Check.done("CarryTests");
    }

    /** The further down the player looks the nearer they are, to where no ground shows between the two; never a leap, nothing while looking ahead. */
    static void nearer() throws Exception {
        for (double half : new double[] {15.0, 30.0, 35.0, 45.0, 55.0}) {
            double was = 0.0;
            for (double down = -90.0; down <= 90.0; down += 0.5) {
                double by = CarryScene.nearer(down, half);
                Check.that(by >= was - 1.0E-9 && by - was < 0.03, "a little nearer with every degree: " + down + ", " + half + ": " + by);
                Check.that(down > -10.0 || by == 0.0 || half > 40.0, "nothing while they look up or ahead");
                if (down + half > 20.0 && by < 0.699) {
                    // the lower edge of the picture meets the one they hold, not the ground before their own feet
                    Check.that((0.40 - by) * Math.tan(Math.toRadians(down + half)) <= 0.50 + 1.0E-6 || down + half >= 90.0, "no ground between them at " + down);
                }
                was = by;
            }
            Check.that(CarryScene.nearer(89.0, half) <= 0.70, "never past them");
        }
        Check.that(CarryScene.up(0.0, -1.0) == 0.0 && CarryScene.up(100.0, -1.0) == 1.0 && CarryScene.up(100.0, 50.0) == 0.0, "only in the arms");
        String npc = "src/main/java/com/hexhaki/piece/npc/";
        for (String body : new String[] {"Child", "Civilian", "SeaFighter"}) {
            String src = Files.readString(Path.of(npc + body + ".java"));
            Check.that(src.contains("boolean m_6094_()") && src.contains("void m_6138_()"), body + ": held, it pushes nobody on, and is not pushed");
            Check.that(src.contains("new Glances.AtPlayer(this)") && src.contains("new Glances.About(this)") && !src.contains("new LookAtPlayerGoal("),
                body + ": no glance shakes the head of one lying in the sun");
        }
        Check.that(Files.readString(Path.of(npc + "Child.java")).contains("gesture != Gesture.CARRIED && !this.age().walks()"), "a baby is known to be held");
    }

    static double[] at(double time, double age, double gone, double kiss, double amount, boolean own, double[] size, double[] legs) {
        return at(time, age, gone, kiss, 0.0, 0.0, amount, own, size, legs);
    }

    static double[] at(double time, double age, double gone, double kiss, double close, double look, double amount, boolean own, double[] size, double[] legs) {
        double[] c = new double[CosyScene.CHANNELS];
        CarryScene.at(time, age, gone, kiss, close, look, time * 0.9, amount, own, 7, size[0], size[1], c, legs);
        return c;
    }

    /**
     * The player's Conqueror's Haki with somebody in the arms: they press close as it gathers, look at what it did and are themselves again, with
     * no leap from one tick to the next; and it is the one power that answers, by its own key alone.
     */
    static void will() throws Exception {
        for (int how : new int[] {CarryScene.GUST, CarryScene.BURST}) {
            for (boolean own : new boolean[] {false, true}) {
                for (double[] size : CosyTests.SIZES) {
                    double close = 0.0;
                    double look = 0.0;
                    double most = 0.0;
                    double seen = 0.0;
                    double[] before = null;
                    int out = how == CarryScene.GUST ? 0 : 70;
                    for (int t = 0; t < 320; t++) {
                        int will = t < out ? CarryScene.GATHERS : t < out + CarryScene.AFTER ? how : CarryScene.CALM;
                        int since = will == CarryScene.GATHERS ? t : t - out;
                        close = CarryScene.eased(close, CarryScene.wantsClose(will, since));
                        look = CarryScene.eased(look, CarryScene.wantsLook(will, since));
                        most = Math.max(most, close);
                        seen = Math.max(seen, look);
                        double[] c = at(500 + t, 500 + t, -1, -1, close, look, 0.0, own, size, new double[CosyStand.LEGS]);
                        for (int part : new int[] {CosyScene.HEAD, CosyScene.RIGHT_HAND, CosyScene.LEFT_HAND, CosyScene.MY_RIGHT, CosyScene.MY_LEFT}) {
                            Check.that(before == null || Math.sqrt(sq(c[part] - before[part]) + sq(c[part + 1] - before[part + 1]) + sq(c[part + 2] - before[part + 2])) < 0.12,
                                "part " + part + " leaps as the Haki goes out, " + t);
                        }
                        for (int turn : new int[] {CosyScene.TURN, CosyScene.NOD, CosyScene.COCK}) {
                            Check.that(before == null || Math.abs(c[CosyScene.HEAD + turn] - before[CosyScene.HEAD + turn]) < 14.0, "no head snaps round, " + t);
                        }
                        if (how == CarryScene.BURST && t > 45 && t < out) {
                            Check.that(c[CosyScene.SHUT] > 0.5, "their eyes shut while it gathers");
                        }
                        before = c;
                    }
                    Check.that(how == CarryScene.GUST ? most > 0.3 && most < 0.7 : most > 0.95, "they press close: " + most);
                    Check.that(seen > 0.9, "they look at what it did: " + seen);
                    Check.that(close == 0.0 && look == 0.0, "and it is over: " + close + ", " + look);
                }
            }
        }
        String server = CosyTests.source("server/CarryServer.java");
        Check.that(CosyTests.source("server/PoseGuard.java").contains("CarryServer.carrying(player) && action != HakiAction.CONQUEROR_START && action != HakiAction.CONQUEROR_RELEASE"),
            "no other Haki answers with somebody in the arms");
        Check.that(CosyTests.source("server/RyouServer.java").contains("Powers.off(player) && !CarryServer.wills(player)"), "the Conqueror's does");
        String release = CosyTests.source("server/ConquerorRelease.java");
        Check.that(release.indexOf("if (CarryServer.carrying(player)) {") > 0
            && release.indexOf("if (CarryServer.carrying(player)) {") < release.indexOf("HakiServerController.animate(player, com.hexhaki.piece.haki.WillClips"), "no pose takes the arms from them");
        Check.that(release.contains("CarryServer.willed(player, radius, tapped);"), "whoever is carried knows of it");
        String clash = CosyTests.source("server/ConquerorClash.java");
        Check.that(clash.indexOf("CarryServer.shelters(other)") > 0 && clash.indexOf("CarryServer.shelters(other)") < clash.indexOf("clip(clash.a, \"conqueror_clash\", 4)"),
            "nobody is carried through a clash");
        String end = server.substring(server.indexOf("private static void end(Carry c"));
        Check.that(end.indexOf("free(player);") < end.indexOf("S2CCarry.over("), "the powers are back before the arms are empty: a charge goes on");
        Check.that(server.contains("Powers.back(player)") && !server.contains("Powers.set(player, false)"), "nothing cancels it");
        Check.that(CosyTests.source("network/PieceNetwork.java").contains("switched(power(C2SPowers::handle))"), "the switch is heard with somebody in the arms");
        String lock = CosyTests.source("client/BodyLock.java");
        Check.that(lock.contains("key != com.hexhaki.client.HakiKeys.CONQUEROR || !com.hexhaki.piece.client.cosy.CarryFx.ready()"), "the client lets its key through");
    }

    /** Held, walking, running and kissing, by any size: what is in what (CosyTests.measure). */
    static void bodies(boolean tell) {
        Map<String, Double> worst = new TreeMap<>();
        Map<String, String> when = new TreeMap<>();
        int moments = 0;
        for (double[] size : CosyTests.SIZES) {
            for (double amount : new double[] {0.0, 0.6, 1.0}) {
                for (int time = 0; time < 900; time += 5) {
                    int kiss = time % 200 < CarryScene.KISS ? time % 200 : -1;
                    double[] c = at(time, 100 + time, -1, kiss, amount, false, size, new double[CosyStand.LEGS]);
                    CosyTests.measure(c, size[2], "size " + size[1] + " time " + time + " kiss " + kiss + " amount " + amount, worst, when);
                    moments++;
                    if (kiss < 0 && time % 25 == 0) {
                        // pressed close and looking about, on the way there and back
                        for (double k : new double[] {0.35, 0.7, 1.0}) {
                            CosyTests.measure(at(time, 100 + time, -1, -1, k, 0.0, amount, false, size, new double[CosyStand.LEGS]), size[2],
                                "size " + size[1] + " time " + time + " close " + k + " amount " + amount, worst, when);
                            CosyTests.measure(at(time, 100 + time, -1, -1, 0.0, k, amount, false, size, new double[CosyStand.LEGS]), size[2],
                                "size " + size[1] + " time " + time + " look " + k + " amount " + amount, worst, when);
                            moments += 2;
                        }
                    }
                }
            }
        }
        worst.keySet().removeIf(k -> k.startsWith("under the bed"));
        for (Map.Entry<String, Double> e : worst.entrySet()) {
            boolean good = e.getValue() <= most(e.getKey());
            if (tell) {
                System.out.printf("%s %5.2f %-44s %s%n", good ? "  " : "!!", e.getValue(), e.getKey(), when.get(e.getKey()));
            } else {
                Check.that(good, e.getKey() + " " + e.getValue() + " px, " + when.get(e.getKey()));
            }
        }
        System.out.println(moments + " moments");
    }

    /** The most of each kind there may be (pixels of a body), as in bed; they lie against the player and on their arms, so cloth meets cloth. */
    static double most(String what) {
        return CosyTests.most("CARRY", what);
    }

    /** From one tick to the next nothing is anywhere else at once: up, held, kissing and down again. */
    static void smooth() {
        for (boolean own : new boolean[] {false, true}) {
            for (double[] size : CosyTests.SIZES) {
                double[] before = null;
                for (double t = 0.0; t <= 140.0 + CarryScene.DOWN; t += 0.5) {
                    double kiss = t >= 50 && t < 50 + CarryScene.KISS ? t - 50 : -1;
                    double[] c = at(t, t, t < 140 ? -1 : t - 140, kiss, 0.5, own, size, new double[CosyStand.LEGS]);
                    if (before != null) {
                        for (int part : new int[] {CosyScene.HEAD, CosyScene.RIGHT_HAND, CosyScene.LEFT_HAND, CosyScene.MY_RIGHT, CosyScene.MY_LEFT}) {
                            double far = Math.sqrt(sq(c[part] - before[part]) + sq(c[part + 1] - before[part + 1]) + sq(c[part + 2] - before[part + 2]));
                            Check.that(far < 0.2, "part " + part + " moves " + far + " blocks in half a tick at " + t + ", own " + own);
                        }
                    }
                    before = c;
                }
            }
        }
    }

    private static double sq(double a) {
        return a * a;
    }

    /** Before and after they stand on the ground, the feet under them; held, the feet are well clear of it. */
    static void feet() {
        for (double[] size : CosyTests.SIZES) {
            double[] legs = new double[CosyStand.LEGS];
            double[] c = at(0, 0, -1, -1, 0, false, size, legs);
            double[] hips = new double[3];
            CosyScene.body(c, CosyScene.HEAD, 0.0, 12.0, 0.0, hips);
            Check.that(Math.abs(hips[0]) < 0.01 && Math.abs(hips[1] - CarryScene.BEFORE) < 0.01, "picked up from where they stood");
            Check.that(Math.abs(hips[2] - 12.0 / 16.0 * size[1]) < 0.01, "their hips at the height of their own legs: " + hips[2]);
            c = at(200, 200, CarryScene.DOWN, -1, 0, false, size, legs);
            CosyScene.body(c, CosyScene.HEAD, 0.0, 12.0, 0.0, hips);
            Check.that(Math.abs(hips[1] - CarryScene.BEFORE) < 0.01, "set down in front of the player");
            c = at(200, 200, -1, -1, 0, false, size, legs);
            Check.that(c[CosyScene.HEAD + 2] > 0.8 && legs[CosyStand.HERS + 2] > 0.2, "held clear of the ground");
        }
    }

    static void hearts() {
        for (boolean own : new boolean[] {false, true}) {
            int[] drawn = new int[1];
            for (int t = 0; t <= CarryScene.KISS + 4; t++) {
                double[] c = at(100, 100, -1, Math.min(t, CarryScene.KISS), 0, own, CosyTests.SIZES[1], new double[CosyStand.LEGS]);
                int before = drawn[0];
                CarryArt.draw((xyz, argb) -> {
                    drawn[0]++;
                    for (int i = 0; i < 12; i++) {
                        Check.that(Double.isFinite(xyz[i]) && Math.abs(xyz[i]) < 3.5, "a heart far away: " + xyz[i]);
                    }
                }, c, t, own, new double[] {0.0, 3.0, 1.6}, 5);
                Check.that(t < CarryScene.KISS || drawn[0] == before, "no heart left after the kiss");
            }
            Check.that(drawn[0] > 500, "hearts rise from a kiss");
        }
    }

    /** The player's clip: arms alone, so that they walk, look about and jump as ever, and it goes round. */
    static void clip() throws Exception {
        String clip = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/" + CarryScene.CLIP + ".json")).replaceAll("\\s", "");
        Check.that(clip.contains("\"isLoop\":true") || clip.contains("\"isLoop\":\"true\""), "the hold goes round");
        Check.that(clip.contains("\"leftArm\":{") && clip.contains("\"rightArm\":{"), "both arms hold");
        for (String part : new String[] {"head", "torso", "body", "leftLeg", "rightLeg"}) {
            Check.that(!clip.contains("\"" + part + "\":{"), "the hold leaves the " + part + " to the game");
        }
    }

    static void lines() {
        HeartLines lines = CarryLines.get();
        for (String word : CarryLines.WORDS) {
            for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
                java.util.Set<String> heard = new java.util.HashSet<>();
                for (int roll = 0; roll < 60; roll++) {
                    String line = lines.pick(word, temper.name(), roll, "Hex", 0);
                    heard.add(line);
                    Check.that(!line.isEmpty() && line.length() <= 120 && !line.contains("{") && !line.contains("%"), "a line for " + word + ", " + temper + ": " + line);
                }
                Check.that(heard.size() >= 3, "more than two lines for " + word + ", " + temper);
            }
        }
    }

    /** Carried, a grown woman's chest moves with the steps, the leaps and the turns of whoever carries her; nobody else's, and nothing past its bounds. */
    static void chest() throws Exception {
        com.hexhaki.piece.cosy.CosyBody.Figure still = new com.hexhaki.piece.cosy.CosyBody.Figure(1.0, 1.0, 1.5, 0.0, true);
        Check.that(still.rise() == 0.0F && still.aside() == 0.0F, "at rest unless something moves it");
        com.hexhaki.piece.cosy.CosyBody.Figure moved = still.swayed(new float[] {0.4F, -0.2F});
        Check.that(moved.rise() == 0.4F && moved.aside() == -0.2F && moved.chest() == still.chest() && moved.hips() == still.hips() && moved.slim(), "moved, the same body");
        double[] state = new double[4];
        float most = 0.0F;
        double before = com.hexhaki.piece.FemaleBody.gaitUp(0.0, 1.0);
        for (int i = 1; i <= 400; i++) { // carried at a walk, twenty seconds of it, four frames a tick
            double up = com.hexhaki.piece.FemaleBody.gaitUp(i * 0.25, 1.0);
            com.hexhaki.piece.FemaleBody.sway(state, up - before, 0.0, 0.25);
            before = up;
            most = Math.max(most, Math.abs(com.hexhaki.piece.FemaleBody.rise(state, 1.5F)));
        }
        Check.that(most > 0.03F && most < 1.5F, "a walk shows, and stays small: " + most);
        String fx = CosyTests.source("client/cosy/CarryFx.java");
        int little = fx.indexOf("if (run.little) {", fx.indexOf("private static void bodies("));
        int sway = fx.indexOf("FemaleFigure.sway(player, build.chest(), partial)");
        Check.that(little > 0 && sway > fx.indexOf("return;", little) && fx.lastIndexOf("if (build.woman()) {", sway) > little, "a grown woman's alone, by whoever carries her");
    }

    /** Nothing else is done with somebody in the arms, and it ends well however it ends. */
    static void wiring() throws Exception {
        // whoever is picked up in swimwear stays in it: drawn in it in somebody's arms, and nobody changes there
        String own = "src/main/java/com/hexhaki/piece/";
        String look = java.nio.file.Files.readString(java.nio.file.Path.of(own + "client/cosy/CarryFx.java"));
        Check.that(look.contains("CosyLook.worn(npc)") && look.contains("DuoFx.swimwear("), "the carried one drawn in what they go in");
        String sun = java.nio.file.Files.readString(java.nio.file.Path.of(own + "server/SunServer.java"));
        String watch = sun.substring(sun.indexOf("void watch(T mob"));
        Check.that(watch.indexOf("CarryServer.carried(mob)") > 0 && watch.indexOf("CarryServer.carried(mob)") < watch.indexOf("mob.swimwear(0)"),
            "nobody dresses in somebody's arms");
        Check.that(sun.contains("battle || mob.m_5803_() || CarryServer.carried(mob)"), "nor puts swimwear on there");
        Check.that(Gesture.CARRIED.together(), "nobody pushes them");
        Check.that(CosyTests.source("network/PieceNetwork.java").contains("CarryServer.carrying("), "no power's key is heard");
        Check.that(CosyTests.source("client/BodyLock.java").contains("CarryFx.holds()"), "no ability, no blow");
        for (String input : new String[] {"client/StyleInput.java", "client/gun/GunInput.java", "client/gun/GunAim.java"}) {
            Check.that(CosyTests.source(input).contains("CarryFx.holds()"), input + ": a click is for whoever is carried");
        }
        for (String held : new String[] {"client/sword/SwordLayer.java", "client/gun/GunLayer.java", "client/sword/SwordClient.java", "client/gun/GunClient.java",
            "mixin/client/FullHandsMixin.java"}) {
            Check.that(CosyTests.source(held).contains("CarryFx.full("), held + ": the hands hold nothing else");
        }
        for (String brain : new String[] {"npc/Civilian.java", "npc/SeaFighter.java"}) {
            Check.that(CosyTests.source(brain).contains("this.gesture() != Gesture.CARRIED && super.m_6087_()"), brain + ": in nobody's way");
        }
        Check.that(CosyTests.source("fleet/DeckHome.java").contains("CarryServer."), "a deck does not walk them out of the arms");
        String server = CosyTests.source("server/CarryServer.java");
        Check.that(server.contains("m_22118_(new AttributeModifier(WEIGHT") && server.contains("m_22120_(WEIGHT)"), "slower with somebody in the arms, and only then");
        Check.that(!server.contains("m_22125_("), "nothing of it is saved with the player");
        Check.that(server.contains("PlayerLoggedOutEvent") && server.contains("ServerStoppingEvent") && server.contains("PlayerLoggedInEvent"), "powers come back however it ends");
        Check.that(Files.readString(Path.of("src/main/resources/hexpiece.mixins.json")).contains("client.FullHandsMixin"), "the mixin is listed");
    }
}
