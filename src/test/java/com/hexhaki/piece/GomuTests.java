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
import com.hexhaki.piece.gomu.GomuArm;
import com.hexhaki.piece.gomu.GomuArt;
import com.hexhaki.piece.gomu.GomuClock;
import com.hexhaki.piece.gomu.GomuScene;
import com.hexhaki.piece.gomu.GomuSwing;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The Nika fruit's base form (gomu/, server/GomuMoves, client/gomu/GomuFx): the moves' timing and ranges, the rubber arms and the bursts
 * whole and bounded, the Swing's body on its arm, the clips, and how it is wired in.
 */
public final class GomuTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    static final Path CLIPS = Path.of("src/main/resources/assets/hexhaki/player_animation");

    private GomuTests() {
    }

    public static void main(String[] args) throws Exception {
        jet();
        rocket();
        gatling();
        arms();
        hands();
        bursts();
        swinging();
        zipping();
        flung();
        clips();
        wiring();
        Check.done("GomuTests");
    }

    /** Jet Pistol: 10 blocks at a tap, 50 fully held; out, a moment held, back into the shoulder, its fist never jumping. */
    static void jet() {
        Check.that(GomuClock.range(GomuClock.charge(0)) == 10.0 && GomuClock.range(GomuClock.charge(GomuClock.JET_FULL)) == 50.0
            && GomuClock.range(GomuClock.charge(1000)) == 50.0, "jet: 10 to 50 blocks");
        for (double reach : new double[] {1.0, 4.0, 10.0, 30.0, 50.0}) {
            double whole = GomuClock.jet(reach);
            Check.that(whole < 32.0, "jet: over in time (" + whole + ")");
            Check.that(Math.abs(GomuClock.fist(GomuClock.out(reach) + 0.5, reach) - reach) < 1.0E-9, "jet: the fist all the way out at " + reach);
            Check.that(Math.abs(GomuClock.fist(whole, reach) - GomuClock.REST) < 0.02, "jet: the arm back at rest");
            double last = GomuClock.fist(0.0, reach);
            double speed = 0.0;
            for (double t = 0.05; t <= whole; t += 0.05) {
                double d = GomuClock.fist(t, reach);
                speed = Math.max(speed, Math.abs(d - last));
                Check.that(d > 0.2 && d <= reach + 0.3, "jet: the fist between the shoulder and its reach");
                last = d;
            }
            Check.that(speed < 1.6, "jet: the fist never jumps (" + speed + " blocks in a twentieth of a tick, reach " + reach + ")");
            Check.that(GomuClock.phase(0, reach) == 0 && GomuClock.phase(whole + 0.1, reach) == 4, "jet: its phases");
        }
        Check.that(GomuClock.size(1.0) > GomuClock.size(0.0) && GomuClock.size(1.0) < 1.0, "jet: a fuller punch, a bigger fist");
    }

    static void rocket() {
        Check.that(GomuClock.ROCKET_RANGE == 25.0, "rocket: 25 blocks");
        Check.that(GomuClock.reached(0, 25) == 0.0 && GomuClock.reached(GomuClock.grab(25), 25) == 1.0, "rocket: the hands reach the body");
        Check.that(GomuClock.ROCKET_RANGE / GomuClock.ROCKET_SPEED < GomuClock.ROCKET_MOST - 4, "rocket: time enough to cross its whole range");
    }

    static void gatling() {
        Check.that(GomuClock.GATLING_RANGE == 10.0, "gatling: 10 blocks");
        double[] o = new double[GomuClock.FLURRY_SIZE];
        double far = 0.0;
        for (double t = 0; t < 60; t += 0.25) {
            for (int i = 0; i < GomuClock.FISTS; i++) {
                GomuClock.flurry(i, t, 10.0, 5, -1.0, o);
                far = Math.max(far, o[0]);
                Check.that(o[0] <= 10.0 && o[3] < 0.5, "gatling: every hand within its reach");
            }
        }
        Check.that(far > 9.0, "gatling: the hands go the whole way (" + far + ")");
        for (int i = 0; i < GomuClock.FISTS; i++) {
            GomuClock.flurry(i, 40, 10.0, 5, GomuClock.GATLING_BACK, o);
            Check.that(o[4] <= 0.02, "gatling: every arm back once it is let go");
        }
    }

    static final int[] COUNT = new int[1];

    static void sound(double[] xyz, String what) {
        for (double v : xyz) {
            if (!Double.isFinite(v) || Math.abs(v) > 120.0) {
                throw new AssertionError(what + ": a corner nowhere: " + v);
            }
        }
        COUNT[0]++;
    }

    static GomuScene.Out out(String what) {
        GomuArm.Skin skin = (xyz, normals, uv, rgb) -> {
            sound(xyz, what);
            for (float v : uv) {
                if (v < 0.0F || v > 64.0F) {
                    throw new AssertionError(what + ": off the skin: " + v);
                }
            }
        };
        FireMesh.Sink sink = (xyz, argb) -> sound(xyz, what);
        return new GomuScene.Out() {
            @Override
            public GomuArm.Skin arm() {
                return skin;
            }

            @Override
            public GomuArm.Skin sleeve() {
                return skin;
            }

            @Override
            public FireMesh.Sink coat() {
                return sink;
            }
        };
    }

    /** The arms whole at every length, pressed, straight up and down too, and not too many faces. */
    static void arms() {
        double[] s = {0.3, 1.3, 0.0};
        double[][] ways = {{0, 0, 1}, {0, 1, 0}, {0, -1, 0}, {0.6, 0.48, -0.64}};
        double[] up = {0, 1, 0};
        GomuArm.Shape shape = new GomuArm.Shape();
        for (double[] w : ways) {
            for (double d : new double[] {GomuClock.PULLED, 0.6, GomuClock.REST, 3.0, 50.0}) {
                for (int detail = 0; detail < 3; detail++) {
                    double[] m = {s[0] + w[0] * d, s[1] + w[1] * d, s[2] + w[2] * d};
                    shape.wave = d > 1.0 ? 0.3 : 0.0;
                    COUNT[0] = 0;
                    GomuScene.limb(out("arm " + d), s, m, w[0], w[1], w[2], up, 0.4, 0.2, shape, detail == 1, detail == 2, detail * 0.5, 0xFF2A1A, detail);
                    Check.that(COUNT[0] > 40 && COUNT[0] < 30000, "arm: " + COUNT[0] + " faces at " + d + ", detail " + detail);
                }
            }
        }
        COUNT[0] = 0;
        GomuScene.gatling(out("gatling"), new double[] {-0.3, 1.3, 0}, new double[] {0.3, 1.3, 0}, new double[] {0, 1.6, 0}, new double[] {0, 0, 1},
            new double[] {-1, 0, 0}, up, 20, 10, 3, -1, false, 1.0, 0xFF2A1A, (xyz, argb) -> sound(xyz, "gatling"));
        Check.that(COUNT[0] > 1000 && COUNT[0] < 40000, "gatling: " + COUNT[0] + " faces");
        near();
    }

    /** The skin's places the Gatling's arms wear, in whole texels, as everyone else or as its own user sees it; every corner to {@code each}. */
    static java.util.Set<Long> worn(boolean near, double t, double reach, double coat, java.util.function.Consumer<double[]> each, java.util.Set<Integer> colours) {
        java.util.Set<Long> out = new java.util.TreeSet<>();
        GomuArm.Skin skin = (xyz, n, uv, rgb) -> {
            COUNT[0]++;
            sound(xyz, "gatling");
            for (int k = 0; k < 4; k++) {
                out.add((long) Math.round(uv[k * 2]) * 1000L + Math.round(uv[k * 2 + 1]));
                colours.add(rgb[k]);
                each.accept(new double[] {xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2]});
            }
        };
        GomuScene.Out arms = new GomuScene.Out() {
            @Override
            public GomuArm.Skin arm() {
                return skin;
            }

            @Override
            public GomuArm.Skin sleeve() {
                return null;
            }

            @Override
            public FireMesh.Sink coat() {
                return null;
            }
        };
        double[] look = {0, 0, 1};
        double[] side = {-1, 0, 0};
        double[] up = {0, 1, 0};
        if (near) {
            GomuScene.gatlingNear(arms, new double[3], look, side, up, t, reach, 3, -1, false, coat, 0, null);
        } else {
            GomuScene.gatling(arms, new double[] {-0.29, -0.33, 0}, new double[] {0.29, -0.33, 0}, new double[3], look, side, up, t, reach, 3, -1, false, coat, 0,
                null);
        }
        return out;
    }

    /**
     * The Gatling in the first person is the third person's: the same arms in the same skin, sleeve and hand, the same Armament on them; and
     * the middle of the view is open to aim by.
     */
    static void near() {
        for (double reach : new double[] {1.2, 3.0, 6.0, 10.0}) {
            for (double t = 6.0; t < 40.0; t += 0.7) {
                String when = " at " + t + ", " + reach + " blocks off";
                double[] beside = {0.0};
                COUNT[0] = 0;
                java.util.Set<Integer> own = new java.util.HashSet<>();
                java.util.Set<Long> seen = worn(true, t, reach, 1.0, p -> {
                    if (p[2] > 0.6) {
                        beside[0] = Math.max(beside[0], 0.015 - Math.hypot(p[0], p[1]) / p[2]);
                    }
                }, own);
                Check.that(COUNT[0] > 300 && COUNT[0] < 9000, "arms in the view" + when + ": " + COUNT[0]);
                Check.that(beside[0] <= 0.0, "the crosshair is clear" + when);
                java.util.Set<Integer> others = new java.util.HashSet<>();
                java.util.Set<Long> theirs = worn(false, t, reach, 1.0, p -> { }, others);
                java.util.Set<Long> strange = new java.util.TreeSet<>(seen);
                strange.removeAll(theirs);
                Check.that(reach < 3.0 || strange.isEmpty(), "the first person's arms wear what the third person's do" + when + ": " + strange);
                Check.that(own.contains(0x15151A) && others.contains(0x15151A), "the Armament's black on both" + when);
            }
        }
        Check.that(GomuArm.root == 1.0 && GomuArm.thickness == 1.0, "every other arm as it was");
    }

    /** The hand at the end of every arm is the player's own: the arm's last rows and its end, square, reaching where the blow lands. */
    static void hands() throws Exception {
        for (double r : new double[] {GomuClock.HAND, 0.3, 0.42, 0.7, 2.0}) {
            double half = GomuScene.hand(r);
            Check.that(half >= GomuArm.HAND && half <= GomuArm.HAND * 1.6 + 1.0E-9, "hand: never more than a little swollen (" + half + " at " + r + ")");
        }
        double[] e = {0, 1, 5};
        double[] f = {0, 0, 1};
        double[] u = {0, 1, 0};
        for (int k = 0; k < 8; k++) {
            boolean left = (k & 1) == 1;
            boolean slim = (k & 2) == 2;
            boolean outer = (k & 4) == 4;
            double[] far = {0, 0, 0};
            int[] faces = {0};
            GomuArm.hand((xyz, n, uv, rgb) -> {
                faces[0]++;
                for (int c = 0; c < 4; c++) {
                    far[0] = Math.max(far[0], Math.abs(xyz[c * 3]));
                    far[1] = Math.max(far[1], Math.abs(xyz[c * 3 + 1] - 1));
                    far[2] = Math.max(far[2], xyz[c * 3 + 2] - 5);
                    float u0 = left ? outer ? 48 : 32 : 40;
                    float v0 = left ? 48 : outer ? 32 : 16;
                    boolean end = uv[c * 2 + 1] <= v0 + 4;
                    Check.that(uv[c * 2] >= u0 && uv[c * 2] <= u0 + (slim ? 14 : 16) && uv[c * 2 + 1] >= v0 && uv[c * 2 + 1] <= v0 + 16
                        && (end || uv[c * 2 + 1] >= v0 + 12), "hand: off its own skin");
                }
            }, e, f, u, GomuArm.HAND, left, slim, outer, 0.0);
            double more = outer ? GomuArm.HAND * 0.125 : 0.0;
            Check.that(faces[0] == 5, "hand: four sides and its end");
            Check.near(far[0], GomuArm.HAND * (slim ? 0.75 : 1.0) + more, 1.0E-9, "hand: as wide as the player's");
            Check.near(far[1], GomuArm.HAND + more, 1.0E-9, "hand: as deep as the player's");
            Check.near(far[2], GomuArm.handLong(GomuArm.HAND) + more, 1.0E-9, "hand: as long as the player's");
        }
        for (String file : new String[] {"gomu/GomuScene.java", "gomu/GomuArm.java", "client/gomu/GomuFx.java", "gear/NikaGoof.java", "gear/NikaDawn.java"}) {
            String code = Files.readString(SRC.resolve(file));
            Check.that(!code.contains("BajrangHand") && !code.contains("BajrangArt.fist") && !code.contains("NikaArt.fist"),
                "hand: the modelled fist is the Bajrang Gun's alone (" + file + ")");
        }
    }

    static void bursts() {
        for (double age = 0; age < 20; age += 0.5) {
            COUNT[0] = 0;
            GomuArt.jab((xyz, argb) -> sound(xyz, "jab"), 0, 0, 5, 0, 0, 1, age, 0.3, 0, 7);
            Check.that(COUNT[0] < 1200 && (age <= GomuArt.JAB_LIFE || COUNT[0] == 0), "jab: cheap and over (" + COUNT[0] + ")");
            COUNT[0] = 0;
            GomuArt.turned((xyz, argb) -> sound(xyz, "turned"), 0, 0, 5, age, 7);
            Check.that(COUNT[0] < 12000 && (age <= GomuArt.TURN_LIFE || COUNT[0] == 0), "turned: cheap and over (" + COUNT[0] + ")");
            COUNT[0] = 0;
            GomuArt.bang((xyz, argb) -> sound(xyz, "bang"), 0, 0, 5, 0, 0, 1, age, 0.7, 0xFF2A1A, 7);
            Check.that(COUNT[0] < 12000 && (age <= GomuArt.BANG_LIFE || COUNT[0] == 0), "bang: over (" + COUNT[0] + ")");
        }
    }

    /** From the ground, a grip up ahead: lifted off, swung under it and up the other side, the arm never longer than it caught. */
    static void swinging() {
        double[] h = {0, 65.3, 0};
        double[] v = {0, 0, 0.2};
        double[] grip = {0, 78, 14};
        double gap = Math.sqrt(12.7 * 12.7 + 14 * 14);
        Check.that(GomuSwing.swings(h[1], grip[1]) && !GomuSwing.swings(h[1], h[1] + 0.5) && !GomuSwing.swings(h[1], h[1] - 6),
            "swing: only on a grip above");
        GomuSwing.caught(h, v, grip, true);
        double want = GomuSwing.wanted(gap, grip[1], 64.0);
        Check.that(grip[1] - want - GomuSwing.SHOULDER >= 64.0 + GomuSwing.CLEAR - 1.0E-9, "swing: its lowest point clear of the ground");
        double length = gap;
        double far = 0.0;
        double low = 1000.0;
        double top = 0.0;
        for (int t = 0; t < 120; t++) {
            length = GomuSwing.tighten(length, want, false);
            GomuSwing.swing(h, v, grip, length, 0, 1, false);
            double speed = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
            top = Math.max(top, speed);
            for (int k = 0; k < 3; k++) {
                h[k] += v[k];
            }
            if (h[1] < 65.3) {
                h[1] = 65.3; // the ground
                v[1] = Math.max(0.0, v[1]);
            }
            if (t > 24) {
                low = Math.min(low, h[1] - GomuSwing.SHOULDER);
            }
            far = Math.max(far, h[2]);
            double d = Math.sqrt((h[0] - grip[0]) * (h[0] - grip[0]) + (h[1] - grip[1]) * (h[1] - grip[1]) + (h[2] - grip[2]) * (h[2] - grip[2]));
            Check.that(d <= Math.max(length, 0) + 1.7, "swing: held by the arm (" + d + " of " + length + ")");
            Check.that(speed <= 1.61, "swing: never faster than the game allows");
        }
        Check.that(far > grip[2] + 5.0, "swing: carried past under the grip (" + far + ")");
        Check.that(low > 64.6, "swing: off the ground once under way (" + low + ")");
        Check.that(top > 0.75, "swing: fast (" + top + ")");
        Check.that(GomuSwing.tighten(10, 9.9, true) < 9.5 && GomuSwing.tighten(5, 9, false) == 5, "swing: the arm drawn in, never let out");
    }

    /** Straight to the grip, there within two seconds from its whole range, and up onto it. */
    static void zipping() {
        double[] h = {0, 65, 0};
        double[] v = {0, 0, 0};
        double[] grip = {20, 80, 40};
        int t = 0;
        while (!GomuSwing.zip(h, v, grip, ++t)) {
            Check.that(Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]) <= GomuSwing.ZIP_MOST + 1.0E-9, "zip: its speed");
            for (int k = 0; k < 3; k++) {
                h[k] += v[k];
            }
            Check.that(t < 40, "zip: there in time");
        }
        GomuSwing.arrive(v);
        Check.that(v[1] > 0.4, "zip: up onto the grip");
    }

    static void flung() {
        double[] v = {0, 0.6, 1.3};
        GomuSwing.fling(v);
        Check.that(v[2] > 1.4 && v[1] > 0.8 && Math.sqrt(v[1] * v[1] + v[2] * v[2]) <= GomuSwing.FLING_MOST + 1.0E-9, "fling: the swing's speed kept");
        double z = 0;
        double y = 0;
        for (int t = 0; t < 40 && y >= 0; t++) {
            GomuSwing.fly(v, 0, 0);
            z += v[2];
            y += v[1];
        }
        Check.that(z > 20.0, "fling: carried far (" + z + ")");
        for (int t = 0; t < 200; t++) {
            GomuSwing.fly(v, 0, 1);
        }
        Check.that(v[2] <= GomuSwing.FLING_MOST + 1.0E-9 && v[1] >= -2.2, "fling: bounded");
    }

    /** Every clip the server plays is there; none keys the head or a leg. */
    static void clips() throws Exception {
        String moves = Files.readString(SRC.resolve("server/GomuMoves.java"));
        for (String name : new String[] {"gomu_jet_wind", "gomu_jet_wind_left", "gomu_jet_punch", "gomu_jet_punch_left", "gomu_rocket", "gomu_rocket_hit",
            "gomu_gatling", "gomu_swing", "gomu_swing_left", "gomu_swing_off"}) {
            Check.that(moves.contains("\"" + name + "\""), "clips: " + name + " is played");
            String clip = Files.readString(CLIPS.resolve(name + ".json"));
            Check.that(!clip.contains("\"head\"") && !clip.contains("Leg\""), "clips: " + name + " leaves the head and the legs alone");
            boolean loop = name.contains("wind") || name.contains("gatling") || name.equals("gomu_swing") || name.equals("gomu_swing_left");
            Check.that(clip.contains("\"isLoop\": " + loop), "clips: " + name + (loop ? " goes round while held" : " ends"));
        }
    }

    static void wiring() throws Exception {
        String network = Files.readString(SRC.resolve("network/PieceNetwork.java"));
        Check.that(network.contains("registerMessage(78, C2SGomu.class") && network.contains("67 (6.9.1): the Nika"), "its keys told to the server");
        String fx = Files.readString(SRC.resolve("client/dragon/UoFx.java"));
        Check.that(fx.indexOf("client.gomu.GomuFx.accept(m)") > 0
            && fx.indexOf("client.gomu.GomuFx.accept(m)") < fx.indexOf("ConquerorAura.SPARKS"), "its effects routed before the catch-all");
        String shots = Files.readString(SRC.resolve("server/GunShots.java"));
        Check.that(shots.contains("GomuMoves.rubber(target)") && shots.contains("GomuMoves.bounced(target"), "bullets bounce back off the rubber");
        String moves = Files.readString(SRC.resolve("server/GomuMoves.java"));
        Check.that(moves.contains("ProjectileImpactEvent") && moves.contains("ConquerorAura.exploded(") && moves.contains("ConquerorAura.mixed("),
            "other mods' bullets too; the Conqueror's lightning on its blows");
        Check.that(moves.contains("Knockdowns.knocked(") && moves.contains("CrowdControl.hard("), "ragdolls with Haki, holds by the shared rules");
        String keys = Files.readString(SRC.resolve("client/gear/NikaKeys.java"));
        Check.that(!keys.contains("GearAction.PISTOL") && !keys.contains("COIL") && !keys.contains("f_92095_")
            && keys.indexOf("f_92096_") == keys.lastIndexOf("f_92096_"), "the clicks are the game's own");
        Check.that(keys.contains("haki(minecraft);") && keys.contains("HakiKeys.pressHaki(0);") && keys.contains("HakiKeys.releaseHaki(0);")
            && keys.contains("HakiKeys.toggles(open);"), "the Conqueror's Haki and Observation answer their keys in both forms");
        String n = Files.readString(SRC.resolve("client/FruitKeyN.java"));
        Check.that(n.contains("while (!com.hexhaki.client.devilfruit.GearClientState.hasFruit && PieceKeys.FRUIT_N.m_90859_())"),
            "N's presses are Star Gun's own: nothing takes them first");
        Check.that(GomuClock.MOVES == 6 && GomuClock.STAR == 4 && GomuClock.BAJRANG == 5 && moves.contains("static boolean rested("),
            "Star Gun and the Bajrang Gun show how long they rest, and their keys say it");
        for (String action : new String[] {"GEAR_FIVE_TOGGLE", "WHIP", "GIANT_START", "RUBBER_WORLD_START", "STAR_GUN"}) {
            Check.that(keys.contains("GearAction." + action), "Gear 5's " + action + " has its key");
        }
        Check.that(keys.contains("GomuMoves.DAWN") && keys.contains("GomuMoves.BAJRANG"), "Dawn Whip and the Bajrang Gun have theirs");
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("\"com/hexhaki/piece/gear/NikaRibbon\", \"build\", 1}"), "the ribbon's extra strand gone");
        Check.that(patch.contains("\"com/hexhaki/piece/server/NikaRules\", \"never\", 1}")
            && patch.contains("\"com/hexhaki/piece/server/StarGun\", \"start\"}"), "Gigante and Star Gun each on their own key");
        Check.that(Files.readString(SRC.resolve("server/CombatActions.java")).contains("GomuMoves.busy(player)"), "nothing else while an arm is out");
        for (String file : new String[] {"gomu/GomuArt.java", "gomu/GomuScene.java", "client/gomu/GomuFx.java"}) {
            Check.that(!Files.readString(SRC.resolve(file)).contains("impactLines"), "no black impact lines");
        }
    }
}
