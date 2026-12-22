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

import com.hexhaki.piece.gear.BoltArt;
import com.hexhaki.piece.gear.BoltClock;
import com.hexhaki.piece.gear.BoltShape;
import com.hexhaki.piece.gomu.GomuClock;
import java.nio.file.Files;
import java.nio.file.Path;

/** The storm's lightning in Gear 5's hands (gear/BoltClock, gear/BoltShape, gear/BoltArt, server/StormBolt, client/gear/BoltFx). */
public final class BoltTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final double STEP = 0.05;

    private BoltTests() {
    }

    public static void main(String[] args) throws Exception {
        shape();
        paths();
        turns();
        camera();
        aim();
        key();
        art();
        wiring();
        Check.done("BoltTests");
    }

    static BoltClock.Run run(long seed, double fx, double fz) {
        return new BoltClock.Run(seed, 100.5, 64.0, -40.5, 100.5 + fx, 64.0, -40.5 + fz);
    }

    /** The trunk stands on its foot, steps at most five blocks aside every sixteen, as the game's; bent, its two legs meet in the hands. */
    static void shape() {
        double[] a = new double[2];
        double[] b = new double[2];
        for (long seed = 1; seed < 60; seed++) {
            BoltShape bolt = new BoltShape(seed);
            bolt.middle(0.0, a);
            Check.that(Math.abs(a[0]) <= 5.0 && Math.abs(a[1]) <= 5.0, "it strikes within a step of its foot: " + a[0] + " " + a[1]);
            for (int i = 0; i < 8; i++) {
                bolt.middle(i * 16.0, a);
                bolt.middle(i * 16.0 + 16.0, b);
                Check.that(Math.abs(a[0] - b[0]) <= 5.001 && Math.abs(a[1] - b[1]) <= 5.001, "the game's own steps: " + seed + " " + i);
            }
            bolt.place(0, 20.0, a);
            bolt.middle(20.0, b);
            Check.that(Math.hypot(a[0] - b[0], a[1] - b[1]) < 1.0E-9, "untouched it is the game's own");
            for (double straight : new double[] {0.01, 0.3, 0.7, 1.0}) {
                bolt.bent(7.0, 26.0, -9.0, straight).sway(0.8, 2.0);
                bolt.place(0, 26.0, a);
                Check.that(Math.hypot(a[0] - 7.0, a[1] + 9.0) < 1.0E-6, "however far it is bent, it goes through the hands");
            }
            bolt.place(0, 0.0, a);
            bolt.place(0, 60.0, b);
            Check.that(Math.hypot(a[0], a[1]) < 1.0E-6 && Math.hypot(b[0], b[1]) < 1.0, "from its foot, and straight up again over it: " + b[0] + " " + b[1]);
        }
    }

    /** No leap on the way: the user's own place within what a server allows, the body on the bolt from the grab until it is let go of. */
    static void paths() {
        double[] was = new double[3];
        double[] at = new double[3];
        double[] hands = new double[3];
        double[] next = new double[3];
        double[] b = new double[8];
        double[] before = new double[8];
        for (int k = 0; k < 24; k++) {
            double a = k * Math.PI / 12.0;
            double far = 1.5 + k % 7;
            double release = k % 3 == 0 ? BoltClock.READY : k % 3 == 1 ? BoltClock.READY + 37 : BoltClock.MOST;
            BoltClock.Run r = run(k * 7919L, Math.cos(a) * far, Math.sin(a) * far);
            for (int pass = 0; pass < 2; pass++) {
                double end = pass == 0 ? release : release + 60.0;
                if (pass == 1) {
                    double down = k % 4 == 3 ? 20.0 : -30.0;
                    r.let(release, r.x + 60.0 * Math.sin(a), r.y + BoltClock.HIGH + down, r.z + 60.0 * Math.cos(a));
                    end = r.hit() + BoltClock.STAY;
                }
                double from = pass == 0 ? 0.0 : release;
                r.seat(from, was);
                r.body(from, before);
                for (double t = from; t <= end; t += STEP) {
                    r.seat(t, at);
                    double go = GearFiveTests.distance(at, was) / STEP;
                    Check.that(go < (t > release ? 9.5 : 4.5) || t == from, "its user's place is never too fast for a server: " + k + " at " + t + " " + go);
                    r.body(t, b);
                    double swung = GearFiveTests.distance(b, before) / STEP;
                    Check.that(swung < 24.0, "the body never leaps: " + k + " at " + t + " " + swung);
                    Check.that(Math.abs(b[3] * b[3] + b[4] * b[4] + b[5] * b[5] - 1.0) < 1.0E-6 && Math.abs(b[6] * b[6] + b[7] * b[7] - 1.0) < 1.0E-6,
                        "whole axes at " + t);
                    if (t >= BoltClock.GRAB && t < release) {
                        r.vertex(t, hands);
                        double off = GearFiveTests.distance(b, hands);
                        Check.that(off > 1.7 && off < BoltClock.LENGTH + 0.9, "hung from both hands: " + t + " " + off);
                    }
                    boolean swings = t > BoltClock.GRAB && t < BoltClock.GRAB + 9.0 || t > BoltClock.PULLED && t < BoltClock.SNAP;
                    if (t >= BoltClock.GRAB && t < release && !swings) {
                        Check.that(b[4] >= 0.0 && b[4] < 0.25, "the body straight out from the bolt, level: " + t + " " + b[4]);
                    }
                    if (t >= BoltClock.GRAB && t < release) {
                        double[] axes = BoltClock.axes(b);
                        Check.that(Math.abs(axes[7]) < 1.0E-6 && (swings || Math.abs(axes[1]) > 0.96), "one hand over the other, the chest ahead: " + t);
                    }
                    if (t >= BoltClock.READY && t < release - 0.05) {
                        r.vertex(t + 0.01, next);
                        double gx = next[0] - hands[0];
                        double gz = next[2] - hands[2];
                        Check.that((gx * b[6] + gz * b[7]) / Math.hypot(gx, gz) > 0.9, "facing the way it is carried: " + t);
                        Check.that(Math.hypot(b[0] - r.x, b[2] - r.z) > Math.hypot(hands[0] - r.x, hands[2] - r.z), "outside the bend: " + t);
                    }
                    Check.that(Math.sqrt(Math.pow(b[0] - at[0], 2) + Math.pow(b[1] - at[1], 2) + Math.pow(b[2] - at[2], 2)) < 26.0,
                        "drawn near enough its own place for client/gear/BoltFx");
                    System.arraycopy(at, 0, was, 0, 3);
                    System.arraycopy(b, 0, before, 0, 8);
                }
            }
            r.seat(r.hit(), at);
            Check.that(GearFiveTests.distance(at, new double[] {r.toX, r.toY, r.toZ}) < 2.0, "it lands where it was thrown");
            Check.that(r.holds(r.hit()) && !r.holds(r.hit() + BoltClock.STAY) && r.over() == r.hit() + BoltClock.AFTER, "let down after the blast");
        }
        double fast = 0.0;
        for (double s = 0.0; s <= BoltClock.WHIRL; s++) {
            Check.that(BoltClock.speed(s) >= fast && BoltClock.turned(s + 0.5) > BoltClock.turned(s), "faster and faster");
            fast = BoltClock.speed(s);
        }
        Check.that(BoltClock.power(BoltClock.SPIN) == 0.0 && BoltClock.power(BoltClock.MOST) == 1.0, "from nothing to full strength");
        Check.that(BoltClock.READY < BoltClock.MOST && BoltClock.reach(1.0) == 2.0 * BoltClock.reach(0.0), "a longer swing, a wider blast");
    }

    /** The turn handed to the drawing brings every axis onto the body's own. */
    static void turns() {
        for (int i = 0; i < 40; i++) {
            for (int j = 0; j <= 20; j++) {
                double a = i * Math.PI / 20.0;
                double lean = j * Math.PI / 20.0 * 0.98;
                for (int f = 0; f < 8; f++) {
                    double c = f * Math.PI / 4.0;
                    double[] axes = BoltClock.axes(new double[] {0, 0, 0, Math.sin(lean) * Math.cos(a), Math.cos(lean), Math.sin(lean) * Math.sin(a),
                        Math.cos(c), Math.sin(c)});
                    double[] turn = BoltClock.turn(axes);
                    for (int k = 0; k < 3; k++) {
                        double[] v = turned(turn, k);
                        for (int n = 0; n < 3; n++) {
                            Check.that(Math.abs(v[n] - axes[k * 3 + n]) < 1.0E-3, "axis " + k + " at " + i + " " + j + " " + f + ": " + v[n] + " " + axes[k * 3 + n]);
                        }
                    }
                }
            }
        }
    }

    /** Unit axis {@code k} turned (Rodrigues). */
    static double[] turned(double[] turn, int k) {
        double[] v = new double[3];
        v[k] = 1.0;
        double c = Math.cos(turn[0]);
        double s = Math.sin(turn[0]);
        double x = turn[1];
        double y = turn[2];
        double z = turn[3];
        double d = (x * v[0] + y * v[1] + z * v[2]) * (1.0 - c);
        return new double[] {v[0] * c + (y * v[2] - z * v[1]) * s + x * d, v[1] * c + (z * v[0] - x * v[2]) * s + y * d,
            v[2] * c + (x * v[1] - y * v[0]) * s + z * d};
    }

    /** The camera cuts only as the hands close on the bolt and open the view again; aiming, it looks straight along the look. */
    static void camera() {
        double[] cam = new double[3];
        double[] aim = new double[3];
        double[] was = new double[3];
        double lx = 0.36;
        double ly = -0.48;
        double lz = 0.8;
        BoltClock.Run r = run(5L, 5.0, 2.0);
        for (double t = 0.0; t < 200.0; t += STEP) {
            double back = r.camera(t, lx, ly, lz, cam, aim);
            Check.that(back == 0.0 && GearFiveTests.finite(cam) && GearFiveTests.finite(aim), "filmed all the way: " + t);
            boolean cut = Math.abs(t - (BoltClock.GRAB - 5)) < 0.1 || Math.abs(t - (BoltClock.GRAB + 7)) < 0.1 || t == 0.0;
            Check.that(cut || GearFiveTests.distance(cam, was) / STEP < 14.0, "no leap of the camera at " + t);
            System.arraycopy(cam, 0, was, 0, 3);
            if (t >= BoltClock.READY) {
                double d = GearFiveTests.distance(cam, aim);
                Check.that(Math.abs((aim[0] - cam[0]) / d - lx) < 1.0E-6 && Math.abs((aim[1] - cam[1]) / d - ly) < 1.0E-6, "along the look at " + t);
                r.sight(t, lx, ly, lz, aim);
                Check.that(GearFiveTests.distance(cam, aim) < 1.0E-6, "the sight begins where the camera stands");
            }
        }
        r.let(200.0, r.x + 30.0, r.y, r.z + 50.0);
        Check.that(r.camera(r.over(), lx, ly, lz, cam, aim) >= 1.0, "the player's own camera again at its end");
    }

    static void aim() {
        Check.that(BoltClock.aimed(30.0, 0.5, 0.6, 100.0) < BoltClock.aimed(30.0, 1.5, 0.6, 100.0), "the nearer the line the better");
        Check.that(BoltClock.aimed(30.0, 6.0, 0.6, 100.0) == Double.MAX_VALUE && BoltClock.aimed(60.0, 0.0, 0.6, 50.0) == Double.MAX_VALUE
            && BoltClock.aimed(2.0, 0.0, 0.6, 50.0) == Double.MAX_VALUE, "nobody far off it, behind a wall or at its beginning");
    }

    /** Rubber World's key: the storm answers only in a thunderstorm and only to a look turned to the sky. */
    static void key() {
        Check.that(BoltClock.calls(-90.0F, true) && BoltClock.calls(BoltClock.SKYWARD, true), "called with the look at the sky");
        Check.that(!BoltClock.calls(-90.0F, false) && !BoltClock.calls(-60.0F, true) && !BoltClock.calls(90.0F, true), "Rubber World otherwise");
    }

    /** Everything drawn is whole numbers of light, from every beat. */
    static void art() {
        int[] quads = new int[1];
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            quads[0]++;
            for (double v : xyz) {
                Check.that(Double.isFinite(v), "a corner nowhere");
            }
        };
        BoltClock.Run r = run(9L, 4.0, 4.0);
        BoltShape bolt = new BoltShape(9L);
        for (double age = 0.0; age < BoltClock.HANG; age += 9.7) {
            quads[0] = 0;
            BoltArt.waiting(sink, bolt, 5.0, -2.0, 7.0, age, BoltClock.HANG - age, 0.5);
            Check.that(age == 0.0 || quads[0] > 100, "the frozen bolt is seen for as long as it stands: " + age);
        }
        for (double t = 0.0; t < 260.0; t += 0.7) {
            if (t > 180.0 && !r.released()) {
                r.let(180.0, r.x + 40.0, r.y, r.z);
            }
            quads[0] = 0;
            BoltArt.swept(sink, r, t, 90.0, 80.0, -20.0, 1.0, 9);
            BoltArt.held(sink, r, bolt, t, 90.0, 80.0, -20.0, 1.0);
            BoltArt.flight(sink, r, t, 90.0, 80.0, -20.0, 9);
            Check.that(t > 180.0 || t == 0.0 || quads[0] > 100, "the bolt is seen in the hands: " + t);
            Check.that(quads[0] < 12000, "never more than a frame can take: " + quads[0]);
        }
    }

    static void wiring() throws Exception {
        Check.that(BoltClock.GONE <= GomuClock.LAST && BoltClock.FELL > GomuClock.STAR_OFF, "its messages are its own");
        String fx = source("client/dragon/UoFx.java");
        Check.that(fx.indexOf("BoltFx.accept(m)") > 0 && fx.indexOf("BoltFx.accept(m)") < fx.indexOf("GomuFx.accept(m)"),
            "handed on before the wider range that holds them");
        String camera = source("client/dragon/DragonCamera.java");
        Check.that(camera.contains("BoltFx.camera(entity, partial)") && camera.contains("BoltFx.filming()"), "filmed");
        Check.that(source("mixin/client/FarBodyMixin.java").contains("BoltFx.inOne(entity)"), "its body drawn however far from its place");
        String keys = source("client/gear/NikaKeys.java");
        Check.that(keys.contains("BoltClock.calls(") && keys.contains("GomuMoves.STORM_CALL"), "called on Rubber World's key");
        String server = source("server/StormBolt.java");
        Check.that(server.contains("body == player") && server.contains("event.setCanceled(true)") && server.contains("BOLTS.containsKey(player.m_20148_())"),
            "its caller is never struck, everyone else is");
        Check.that(server.contains("ConquerorAura.exploded(") && server.contains("LivingDeathEvent") && server.contains("PlayerLoggedOutEvent"),
            "the Conqueror's lightning out of the blast; ended by death and a log out");
        Check.that(source("server/NikaAwakening.java").contains("StormBolt.forget(player)"), "never into the awakening");
        String client = source("client/gear/BoltFx.java");
        Check.that(client.contains("CameraType.THIRD_PERSON_BACK") && !client.contains("m_92157_(CameraType.FIRST_PERSON)"), "in the third person");
        for (String clip : new String[] {"nika_bolt_leap", "nika_bolt_hold", "nika_bolt_dash", "nika_bolt_land"}) {
            Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json")) && server.contains('"' + clip + '"'), clip);
        }
    }

    static String source(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }
}
