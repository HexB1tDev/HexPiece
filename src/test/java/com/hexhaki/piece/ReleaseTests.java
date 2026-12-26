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
import com.hexhaki.piece.haki.ConquerorStun;
import com.hexhaki.piece.haki.GustArt;
import com.hexhaki.piece.haki.ReleaseArt;
import com.hexhaki.piece.haki.ReleaseRules;
import com.hexhaki.piece.haki.ReleaseView;
import java.nio.file.Files;
import java.nio.file.Path;

/** A held Conqueror's release: its front, how hard it throws and how far that carries, and what is drawn of it (haki/ReleaseRules, ReleaseArt). */
public final class ReleaseTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final int[] GROUND = {0x7FB238, 0x976D4D};

    private ReleaseTests() {
    }

    public static void main(String[] args) throws Exception {
        front();
        thrown();
        view();
        paced();
        filmed();
        dark();
        drawn();
        wired();
        alone();
        Check.done("ReleaseTests");
    }

    private static void front() {
        for (double radius : new double[] {8.0, 30.0, 96.0}) {
            Check.that(ReleaseRules.front(0.0, radius) == 0.0 && ReleaseRules.front(ReleaseRules.DRAWN, radius) == 0.0, "nothing goes out while the will is drawn in");
            Check.that(Math.abs(ReleaseRules.front(ReleaseRules.DRAWN + ReleaseRules.SWEEP, radius) - radius) < 1.0E-9, "the front stops at the radius");
            int before = 0;
            for (double d = 0.0; d <= radius * 1.5; d += radius / 40.0) {
                int at = ReleaseRules.arrives(d, radius);
                Check.that(at >= before && at >= ReleaseRules.DRAWN && at <= ReleaseRules.DRAWN + ReleaseRules.SWEEP, "the near ones first, nobody long after");
                Check.that(ReleaseRules.front(at, radius) >= Math.min(d, radius) - 1.0E-6, "never felled before the front is there");
                before = at;
            }
        }
        Check.that(ReleaseRules.arrives(0.0, 30.0) == ReleaseRules.DRAWN, "beside the releaser: at once");
    }

    private static void thrown() {
        double least = ReleaseRules.carries(ReleaseRules.force(0.04, 30.0, 30.0))[0];
        double most = ReleaseRules.carries(ReleaseRules.force(1.0, 0.0, 30.0))[0];
        Check.that(least >= 5.0 && most >= 18.0 && most <= 30.0, "thrown hard, not out of sight: " + least + " to " + most);
        double before = 0.0;
        for (double power = 0.0; power <= 1.0; power += 0.05) {
            double[] c = ReleaseRules.carries(ReleaseRules.force(power, 5.0, 30.0));
            Check.that(c[0] > before, "the fuller the charge the further");
            Check.that(c[1] < 1.6, "off their feet, never up into the sky: " + c[1]);
            Check.that(ReleaseRules.force(power, 25.0, 30.0) < ReleaseRules.force(power, 2.0, 30.0), "the nearer the harder");
            before = c[0];
        }
    }

    private static void view() {
        Check.that(ReleaseRules.STIRS > ConquerorStun.TAP_TICKS && ReleaseRules.fill(ConquerorStun.TAP_TICKS, 160.0) == 0.0, "a tap stirs nothing");
        Check.that(ReleaseRules.fill(160.0, 160.0) == 1.0 && ReleaseRules.fill(900.0, 160.0) == 1.0, "full as the charge is");
        Check.that(ReleaseRules.shake(1.0, 0.0, 30.0, 1.0) == 0.0 && ReleaseRules.shake(4.0, 0.0, 30.0, 1.0) > 1.0, "the blow comes with the front");
        Check.that(ReleaseRules.shake(30.0, 29.0, 30.0, 1.0) < 0.35 && ReleaseRules.shake(10.0, 60.0, 30.0, 1.0) == 0.0, "and dies away, and is not felt far off");
        for (double fill = 0.0; fill <= 1.0; fill += 0.1) {
            Check.that(Math.abs(ReleaseRules.opens(0.0, fill, fill) - ReleaseRules.narrows(fill)) < 1.0E-9, "the view does not jump as G is let go");
            for (double age = 0.0; age < 60.0; age += 0.5) {
                Check.that(Math.abs(ReleaseRules.opens(age, fill, fill)) < 0.25 && ReleaseRules.shake(age, 0.0, 30.0, fill) <= 3.3, "within what a view bears");
            }
        }
        Check.that(Math.abs(ReleaseRules.opens(60.0, 1.0, 1.0)) < 1.0E-3, "and it settles");
    }

    /** The scene's own time and the game's: the same as G is let go, slower once it goes off, and one the other's reverse. */
    private static void paced() {
        Check.that(ReleaseRules.scene(0.0) == 0.0 && ReleaseRules.scene(ReleaseRules.DRAWN) == ReleaseRules.DRAWN && ReleaseRules.ticks(ReleaseRules.DRAWN)
            == ReleaseRules.DRAWN, "the will is drawn in at once");
        double before = -1.0;
        for (int t = 0; t < 120; t++) {
            double at = ReleaseRules.scene(t);
            Check.that(at > before && at <= t, "time runs on, never faster than the game's");
            Check.that(ReleaseRules.ticks(at) == t, "told back: " + t + " as " + ReleaseRules.ticks(at));
            before = at;
        }
        Check.that(ReleaseRules.ticks(ReleaseRules.arrives(30.0, 30.0)) <= 20, "the furthest are felled within a second");
    }

    /** The film of a full release: what is in the picture, and that it stays the same however near the camera has to come. */
    private static void filmed() {
        for (double radius : new double[] {8.0, 30.0, 60.0}) {
            for (double yaw = -170.0; yaw < 180.0; yaw += 35.0) {
                double before = 0.0;
                for (double age = 0.0; age <= 60.0; age += 0.25) {
                    double[] s = ReleaseView.shot(age, radius, yaw, 0.0);
                    double far = Math.hypot(s[0], s[2]);
                    Check.that(far >= before - 1.0E-6 && far > 7.0 && s[1] > 2.0, "back and up, never nearer again: " + far);
                    before = far;
                    // whoever let it out is in the middle half of the picture, and faces it
                    double[] ahead = unit(s[3] - s[0], s[4] - s[1], s[5] - s[2]);
                    double[] body = unit(-s[0], ReleaseView.CHEST - s[1], -s[2]);
                    double off = Math.toDegrees(Math.acos(Math.min(1.0, ahead[0] * body[0] + ahead[1] * body[1] + ahead[2] * body[2])));
                    Check.that(off < s[6] * 0.25, "in the picture: " + off + " degrees off its middle");
                    double a = Math.toRadians(yaw);
                    Check.that((s[0] * -Math.sin(a) + s[2] * Math.cos(a)) / far > 0.98, "seen from ahead of them");
                }
                Check.that(before < 40.0, "and still near enough to be seen: " + before);
            }
        }
        for (double clear = 0.3; clear <= 1.0; clear += 0.1) {
            double wide = ReleaseView.fov(48.0, clear);
            Check.that(Math.abs(Math.tan(Math.toRadians(wide / 2.0)) * clear - Math.tan(Math.toRadians(24.0))) < 0.02 || wide > 95.9, "nearer, but as much in it");
        }
        double[] clear = new double[ReleaseView.turns()];
        java.util.Arrays.fill(clear, 1.0);
        Check.that(ReleaseView.choose(clear) == 0 && ReleaseView.turn(0) == 0.0, "from straight ahead where nothing is in the way");
        clear[0] = 0.4;
        Check.that(ReleaseView.choose(clear) == 1, "round a wall in front");
        java.util.Arrays.fill(clear, 0.1);
        Check.that(ReleaseView.choose(clear) == -1, "not at all in a hole");
        clear[5] = 0.5;
        Check.that(ReleaseView.choose(clear) == 5, "from where there is most room");
    }

    private static double[] unit(double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        return new double[] {x / l, y / l, z / l};
    }

    /** The day going dark: more and more as the charge fills, darkest as it goes off, day again before its last dust is gone. */
    private static void dark() {
        Check.that(ReleaseRules.gloom(0.0) == 0.0 && ReleaseRules.gloom(1.0) < ReleaseRules.dusk(0.0, 1.0) && ReleaseRules.dusk(0.0, 1.0) <= 0.5, "never night");
        double before = 1.0;
        for (double age = 0.0; age <= ReleaseRules.LIFE_FULL; age++) {
            double d = ReleaseRules.dusk(age, 1.0);
            Check.that(d <= before && before - d < 0.55, "it only gets lighter");
            before = d;
        }
        Check.that(before == 0.0 && ReleaseRules.dusk(ReleaseRules.LIFE, 0.0) == 0.0, "day again by its end");
        Check.that(ReleaseRules.dims(10.0, 30.0) == 1.0 && ReleaseRules.dims(45.0, 30.0) == 0.5 && ReleaseRules.dims(61.0, 30.0) == 0.0, "less from further off");
    }

    /** Nothing of the original's plays over it: its blast and puffs, its shakes, its cinematic, its aftershocks, its sign on each body. */
    private static void alone() throws Exception {
        String storm = Files.readString(SRC.resolve("client/haki/HakiStorm.java"));
        Check.that(storm.split("HakiBolts\\.bare\\(fx\\);", -1).length == 3 && storm.contains("charge >= FULL"), "a charge and a release: their lightning alone");
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        for (String row : new String[] {"\"impact\", \"(Lnet/minecraft/world/entity/Entity;F)V\"", "\"supreme\", \"(Lnet/minecraft/world/entity/Entity;)V\"",
            "CONQUEROR, \"hit\", 2}", "CONQUEROR, \"cinematic\", 1}"}) {
            Check.that(patch.contains(row), "the patch asks HexPiece: " + row);
        }
        String release = Files.readString(SRC.resolve("server/ConquerorRelease.java"));
        Check.that(!release.contains("scheduleAftershocks(player)") && !release.contains("HakiNetwork.to(player, message)")
            && release.contains("if (active(player) == null) {"), "no cinematic, no aftershocks, no puff on each body");
        Check.that(release.contains("ConquerorSounds.explode(player, power, false)"), "heard as an explosion the moment G is let go");
        String camera = Files.readString(SRC.resolve("client/haki/ReleaseCamera.java"));
        Check.that(camera.contains("CameraType.THIRD_PERSON_BACK") && camera.contains("m_92157_(saved)") && camera.contains("ClashCamera.intensity() <= 0.0"),
            "filmed in the third person, one's own camera back after it, never against the camera setting");
        String dragon = Files.readString(SRC.resolve("client/dragon/DragonCamera.java"));
        Check.that(dragon.contains("ReleaseCamera.position(entity, partial)") && dragon.contains("ReleaseCamera.filming()"), "asked by the camera's one hook");
    }

    private static int quads;

    private static final FireMesh.Sink SINK = (xyz, argb) -> {
        quads++;
        for (double v : xyz) {
            Check.that(!Double.isNaN(v) && Math.abs(v) < 400.0, "every corner is somewhere: " + v);
        }
    };

    private static void drawn() {
        double was = FireMesh.quality;
        FireMesh.quality = 1.0;
        int most = 0;
        for (double power : new double[] {0.1, 0.5, 1.0}) {
            for (double age = 0.0; age <= ReleaseRules.life(power) + 1.0; age += 0.5) {
                quads = 0;
                ReleaseArt.burst(SINK, 0.0, -1.6, 5.0, 1.2, age, 30.0, power, power, 160.0, 0xFF1A2E, 0, GROUND, true, 5);
                GustArt.releaseDust(SINK, 0.0, -1.6, 5.0, 30.0, power, age - ReleaseRules.DRAWN, 5);
                most = Math.max(most, quads);
                Check.that(quads > 0 || age > ReleaseRules.life(power) * 0.7, "something of it for as long as it lasts: " + power + " at " + age);
            }
        }
        Check.that(most < 12000, "within what a frame can bear: " + most);
        quads = 0;
        ReleaseArt.gather(SINK, 0.0, -1.6, 12.0, 1.2, 0.0, 5.0, 0xFF1A2E, GROUND, true, 5);
        Check.that(quads == 0, "nothing before the charge begins");
        int before = 0;
        for (double fill = 0.1; fill <= 1.0; fill += 0.3) {
            quads = 0;
            ReleaseArt.gather(SINK, 0.0, -1.6, 12.0, 1.2, fill, 40.0, 0xFF1A2E, GROUND, true, 5);
            int all = quads;
            quads = 0;
            ReleaseArt.gather(SINK, 0.0, -1.6, 12.0, 1.2, fill, 40.0, 0xFF1A2E, GROUND, false, 5);
            Check.that(all - quads >= before && all > quads, "more stones the fuller it is, and none over no ground");
            before = all - quads;
        }
        FireMesh.quality = was;
    }

    /** Who is thrown how: a release's bodies by server/Hurls, which breaks and passes nothing; a clash's loser alone through what is in the way. */
    private static void wired() throws Exception {
        String release = Files.readString(SRC.resolve("server/ConquerorRelease.java"));
        String hurls = Files.readString(SRC.resolve("server/Hurls.java"));
        Check.that(!release.contains("throwThrough") && release.contains("Hurls.hurl("), "a release throws nobody through anything");
        Check.that(Files.readString(SRC.resolve("server/ConquerorClash.java")).contains("throwThrough(clash.level, loser, winner,"), "a clash's loser still goes through walls");
        Check.that(!hurls.contains("m_6021_") && !hurls.contains("Scars") && !hurls.contains("Craters") && hurls.contains("m_6478_(MoverType.SELF"),
            "a thrown body is moved as it moves itself, stopped by what stops it, and breaks nothing");
        Check.that(hurls.contains("BossGuard.immovable(body)") && hurls.contains("ConquerorClash.spare(body"), "never a boss; no fall hurts it");
        Check.that(hurls.indexOf("body.m_20256_(new Vec3(0.0, Math.min(0.0") < hurls.indexOf("HURLS.put("), "nobody moves before the front is there");
        // whoever holds it stands tall: the back at its straightest when the will is fullest, never stooped
        String hold = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/conqueror_gear5_charge.json"));
        java.util.regex.Matcher beat = java.util.regex.Pattern.compile("\"tick\":(\\d+),\"easing\":\"\\w+\",\"body\":\\{\"bend\":(-?[\\d.]+)").matcher(hold);
        int beats = 0;
        while (beat.find()) {
            beats++;
            double bend = Double.parseDouble(beat.group(2));
            Check.that(bend < 16.0 && (Integer.parseInt(beat.group(1)) < 160 || bend < 1.0), "upright at tick " + beat.group(1) + ": " + bend);
        }
        Check.that(beats > 150, "a beat a tick");
        String falls = Files.readString(SRC.resolve("server/HakiFalls.java"));
        Check.that(falls.contains("ConquerorRelease.wait(body)") && falls.contains("!Hurls.flying(living)"), "felled as the front reaches them, and let fly");
        String fx = Files.readString(SRC.resolve("client/haki/ReleaseFx.java"));
        Check.that(fx.contains("ClashCamera.intensity()") && fx.contains("usedConfiguredFov()"), "the view is moved within the player's own settings");
    }
}
