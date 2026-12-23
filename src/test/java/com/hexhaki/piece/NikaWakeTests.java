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

import com.hexhaki.piece.gear.NikaWake;
import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.ConquerorStorm;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** The Nika fruit's awakening (gear/NikaWake, server/NikaAwakening, client/gear/NikaWakeFx, client/gear/RubberBody): its beats, its eyes, its camera, its rubber and its wiring. */
public final class NikaWakeTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");

    private NikaWakeTests() {
    }

    public static void main(String[] args) throws Exception {
        beats();
        song();
        rest();
        eyes();
        camera();
        rubber();
        strands();
        white();
        clips();
        wiring();
        Check.done("NikaWakeTests");
    }

    /** Five seconds on the ground, then the lightning, the rise, the crouch and the change, in that order. */
    static void beats() {
        Check.that(NikaWake.LANDS < NikaWake.FALL && NikaWake.SHUT == 100, "it lies five seconds with its eyes closing");
        Check.that(NikaWake.STRANDS.length == 5 && NikaWake.STRANDS[0] > NikaWake.SHUT && NikaWake.STRANDS[4] < NikaWake.RISE, "five strands, all while it stirs");
        Check.that(NikaWake.RISE < NikaWake.CROUCH && NikaWake.CROUCH < NikaWake.PUMPS[0] && NikaWake.PUMPS[1] < NikaWake.TURN
            && NikaWake.TURN < NikaWake.OVER, "up, crouched, the blood pumped, then the change");
        int last = -1;
        for (double[] beat : NikaWake.HEART) {
            Check.that(beat[0] > last && beat[0] == Math.rint(beat[0]) && beat[0] < NikaWake.CROUCH && beat[1] > 0.0 && beat[1] <= 1.2,
                "the heart beats on, each beat on its own tick: " + beat[0]);
            last = (int) beat[0];
        }
        // on its song: Gear 5 bursts out on its last great hit, and all that is on a beat is on one of the song's
        Check.that(NikaWake.SONG + NikaWake.SONG_HIT == NikaWake.TURN, "the burst on the song's last great hit");
        Check.that(NikaWake.SONG > NikaWake.FALL && NikaWake.SONG + NikaWake.SONG_LENGTH > NikaWake.OVER, "from the ground until past its end");
        for (int[] these : new int[][] {NikaWake.STRANDS, NikaWake.PUMPS, {NikaWake.CROUCH, NikaWake.TURN}}) {
            for (int at : these) {
                Check.that((at - NikaWake.SONG) % NikaWake.BEAT == 0, "on a beat of the song: " + at);
            }
        }
        for (int i = 0; i < NikaWake.HEART.length; i += 2) {
            Check.that((NikaWake.HEART[i][0] - NikaWake.SONG) % NikaWake.BEAT == 0, "the heart too: " + NikaWake.HEART[i][0]);
        }
        for (int at : NikaWake.STRANDS) {
            boolean beaten = false;
            for (double[] beat : NikaWake.HEART) {
                beaten |= beat[0] == at;
            }
            Check.that(beaten, "every strand breaks out on a beat: " + at);
        }
    }

    /** Everyone about hears its song, softer with distance, and it ends if the awakening does. */
    static void song() throws Exception {
        Check.that(NikaWake.songLoud(0) == 1.0F && NikaWake.songLoud(NikaWake.SONG_REACH) > 0.3F && NikaWake.songLoud(NikaWake.SONG_REACH * 1.3) == 0.0F
            && NikaWake.songLoud(Double.NaN) == 0.0F, "heard all through its reach");
        float last = 1.0F;
        for (double d = 0; d < NikaWake.SONG_REACH * 1.5; d += 2.0) {
            float now = NikaWake.songLoud(d);
            Check.that(now <= last && last - now < 0.06F, "softer with distance, never cut off: " + d);
            last = now;
        }
        String server = source("server/NikaAwakening.java");
        Check.that(server.contains("if (t == NikaWake.SONG) {\n            song(player, run, 0);") && server.contains("if (!whole) {\n            song(player, run, 1);"),
            "started on its tick, cut short with the awakening");
        Check.that(server.contains("for (ServerPlayer near : run.level.m_6907_())"), "everyone near, not only those who see the body");
        String sounds = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        int at = sounds.indexOf("\"" + com.hexhaki.piece.gear.GearSounds.SONG + "\": {");
        Check.that(at > 0 && sounds.substring(at, sounds.indexOf("\n  }", at)).matches("(?s).*piece/theme/gear5\",\\s*\"preload\": true.*"),
            "loaded beforehand: it starts on its tick");
        Check.that(java.nio.file.Files.size(java.nio.file.Path.of("src/main/resources/assets/hexhaki/sounds/piece/theme/gear5.ogg")) > 200_000, "its file");
    }

    /** Which deaths awaken the fruit: any out of Gear 5, once the five minutes after the last are over; the others end that rest. */
    static void rest() throws Exception {
        Check.that(NikaWake.REST == 5 * 60 * 20, "five minutes");
        Check.that(NikaWake.wakes(false, 0, false), "asleep or rested: the death awakens it");
        Check.that(!NikaWake.wakes(true, 0, false), "a death in Gear 5 is a death");
        Check.that(!NikaWake.wakes(false, 1, false) && !NikaWake.wakes(false, NikaWake.REST, false), "a death during the rest is a death");
        Check.that(!NikaWake.wakes(false, 0, true), "a death in the sea is a death");
        String server = source("server/NikaAwakening.java");
        Check.that(server.contains("priority = EventPriority.LOWEST)\n    public static void died(LivingDeathEvent event)"),
            "the rest ends after Gear 5's own end has written its own");
        Check.that(server.contains("+ NikaWake.REST);"), "five minutes from Gear 5's end");
    }

    /** Open as it dies, shut at the thump, two slow blinks each opening less, shut for good, then open on the view from outside. */
    static void eyes() {
        Check.that(NikaWake.lids(0) == 0.0 && NikaWake.lids(NikaWake.SHUT) == 1.0 && NikaWake.lids(NikaWake.OVER) == 0.0, "open, shut, open");
        int shuts = 0;
        int opens = 0;
        double widest = 1.0;
        double least = 1.0;
        double was = 0.0;
        boolean closed = false;
        for (double t = 0.0; t <= NikaWake.SHUT; t += 0.25) {
            double lids = NikaWake.lids(t);
            Check.that(lids >= 0.0 && lids <= 1.0, "lids within their reach at " + t);
            if (t > NikaWake.FALL) {
                Check.that(Math.abs(lids - was) < 0.06, "never a quick blink at " + t);
            }
            if (lids > 0.999 && !closed) {
                shuts++;
                closed = true;
                if (shuts > 1) {
                    Check.that(least >= widest - 1.0E-9 || shuts == 2, "each blink opens less than the one before it");
                    widest = least;
                }
                least = 1.0;
            } else if (lids < 0.9 && closed) {
                closed = false;
                opens++;
            }
            least = Math.min(least, lids);
            was = lids;
        }
        Check.that(shuts == 4 && opens == 3, "the thump, two slow blinks and the last closing: " + shuts + ", " + opens);
        double[] eye = new double[4];
        NikaWake.eye(0.0, eye);
        Check.that(eye[0] == 0.0 && Math.abs(eye[1] - 1.62) < 1.0E-9 && eye[2] == 0.0, "the eye begins where the player's own is");
        double[] before = eye.clone();
        for (double t = 0.05; t <= NikaWake.SHUT; t += 0.05) {
            NikaWake.eye(t, eye);
            Check.that(eye[1] > 0.3 && Math.abs(eye[2]) <= 96.0, "over the ground at " + t);
            Check.that(Math.abs(eye[0] - before[0]) + Math.abs(eye[1] - before[1]) < 0.12, "it moves without a jump at " + t);
            before = eye.clone();
        }
        Check.that(Math.abs(eye[2] + 88.0) < 0.5 && eye[0] > 0.8 && eye[0] < 1.3 && eye[1] < 0.5, "in the head of a body flat on its back, looking at the sky");
    }

    /** Never under the ground nor inside the body; handed back exactly where the player's own third person stands. */
    static void camera() {
        double[] cam = new double[3];
        double[] aim = new double[3];
        double[] was = null;
        for (double t = NikaWake.SHUT; t <= NikaWake.OVER; t += 0.1) {
            NikaWake.shot(t, cam, aim);
            double off = Math.hypot(Math.hypot(cam[0] - aim[0], cam[1] - aim[1]), cam[2] - aim[2]);
            Check.that(cam[1] > 0.4 && off > 2.3 && off < 7.0, "the camera stands clear at " + t + ": " + off);
            if (was != null) {
                double moved = Math.hypot(Math.hypot(cam[0] - was[0], cam[1] - was[1]), cam[2] - was[2]);
                Check.that(moved < 0.12, "it glides at " + t + ": " + moved);
            }
            was = cam.clone();
        }
        NikaWake.shot(NikaWake.OVER, cam, aim);
        Check.that(Math.abs(cam[0]) < 1.0E-6 && Math.abs(cam[1] - 1.62) < 1.0E-6 && Math.abs(cam[2] + 4.0) < 1.0E-6 && Math.abs(aim[1] - 1.62) < 1.0E-6,
            "it ends behind the body, where the player's own camera is");
        for (double t = NikaWake.SHUT; t < NikaWake.OVER; t++) {
            Check.that(NikaWake.shock(t) >= 0.0 && NikaWake.shock(t) <= 1.0, "a shake within its reach");
        }
    }

    /** The body itself outside its beats; rubber within them, never torn, never under the ground it lies on. */
    static void rubber() {
        for (double t : new double[] {0.0, 50.0, NikaWake.SHUT, NikaWake.TURN, NikaWake.OVER}) {
            double[] p = {0.3, 0.8, -0.4};
            NikaWake.warp(t, p);
            Check.that(p[0] == 0.3 && p[1] == 0.8 && p[2] == -0.4, "the body as it is at " + t);
        }
        double most = 0.0;
        double tallest = 0.0;
        double shortest = 9.0;
        for (double t = NikaWake.SHUT; t < NikaWake.TURN; t += 0.5) {
            boolean lying = t < NikaWake.RISE;
            for (double r = -0.9; r <= 0.9; r += 0.15) {
                for (double f = lying ? -2.0 : -0.4; f <= 0.4; f += 0.2) {
                    for (double u = 0.0; u <= (lying ? 0.4 : 1.9); u += 0.1) {
                        double[] p = {r, u, f};
                        double[] q = {r, u + 0.02, f + 0.02};
                        NikaWake.warp(t, p);
                        NikaWake.warp(t, q);
                        Check.that(Double.isFinite(p[0] + p[1] + p[2]) && p[1] >= -1.0E-9, "over the ground at " + t);
                        double apart = Math.hypot(Math.hypot(p[0] - q[0], p[1] - q[1]), p[2] - q[2]);
                        Check.that(apart < 0.16, "stretched, never torn at " + t + ": " + apart);
                        most = Math.max(most, Math.hypot(Math.hypot(p[0] - r, p[1] - u), p[2] - f));
                    }
                }
            }
            if (!lying) {
                double[] top = {0.0, 1.8, 0.0};
                NikaWake.warp(t, top);
                tallest = Math.max(tallest, top[1]);
                shortest = Math.min(shortest, top[1]);
            }
        }
        Check.that(most > 0.5 && most < 2.2, "it bends far, within reason: " + most);
        Check.that(tallest > 2.3 && shortest < 1.35, "pulled up tall, landing short: " + tallest + ", " + shortest);
        Check.that(NikaWake.flushed(NikaWake.CROUCH) == 0.0 && NikaWake.flushed(NikaWake.PUMPS[1] + 6) == 1.0 && NikaWake.flushed(NikaWake.OVER) == 0.0,
            "the blood comes with the pumps and goes with the change");
    }

    /** Gear 5's white spreads over the body and its clothes from the first pump on, never all at once, and is whole before the end. */
    static void white() throws Exception {
        Check.that(NikaWake.white(0) == 0.0F && NikaWake.white(NikaWake.PUMPS[0]) == 0.0F && NikaWake.white(NikaWake.OVER) == 1.0F, "none, then all");
        float last = 0.0F;
        for (double t = NikaWake.RISE; t <= NikaWake.OVER; t += 1.0) {
            float now = NikaWake.white(t);
            Check.that(now >= last && now - last < 0.03F, "a little more each tick, never a jump: " + t);
            last = now;
        }
        Check.that(NikaWake.white(NikaWake.TURN) > 0.4F && NikaWake.white(NikaWake.TURN) < 0.7F, "about half of it as Gear 5 bursts out");
        Check.that(NikaWake.whiteAlone(0) == 0.0F && NikaWake.whiteAlone(NikaWake.whiteOver()) == 1.0F, "a burst alone turns it white by itself");
        String fx = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/gear/NikaWakeFx.java"));
        Check.that(fx.contains("whole > 0.0F || t < NikaWake.TURN ? NikaWake.white(t) : 0.0F"), "Gear 5 ended early: no white left");
        String patch = java.nio.file.Files.readString(java.nio.file.Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("whiteHook(node);") && patch.contains("\"whitened\""), "the original's own answer goes through it");
    }

    /** One strand at a time: each is gone before the next breaks out. */
    static void strands() {
        for (int i = 0; i < NikaWake.STRANDS.length; i++) {
            double end = 0.0;
            var bolts = ConquerorStorm.blast(5.0, 2, -0.35, 77L * i + 5L, 0.8);
            Check.that(!bolts.isEmpty(), "a strand breaks out");
            for (Bolt bolt : bolts) {
                end = Math.max(end, bolt.end());
            }
            if (i + 1 < NikaWake.STRANDS.length) {
                Check.that(end <= NikaWake.STRANDS[i + 1] - NikaWake.STRANDS[i], "it is gone before the next: " + end);
            }
        }
    }

    static String clip(String name) throws Exception {
        try (InputStream in = NikaWakeTests.class.getClassLoader().getResourceAsStream("assets/hexhaki/player_animation/" + name + ".json")) {
            Check.that(in != null, name + " is there");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static void clips() throws Exception {
        String fallen = clip("nika_fallen");
        String wake = clip("nika_wake");
        Check.that(fallen.contains("\"nika_fallen\"") && wake.contains("\"nika_wake\""), "each clip under its own name");
        for (String json : new String[] {fallen, wake}) {
            for (String part : new String[] {"torso", "rightArm", "leftArm", "rightLeg", "leftLeg", "head"}) {
                Check.that(json.contains("\"" + part + "\""), "the whole body: " + part);
            }
        }
    }

    static String source(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }

    static void wiring() throws Exception {
        String server = source("server/NikaAwakening.java");
        for (String guard : new String[] {"LivingDeathEvent", "LivingAttackEvent", "LivingKnockBackEvent", "LivingChangeTargetEvent", "EntityMountEvent",
            "EntityPlaceEvent", "BreakEvent", "RightClickBlock", "RightClickItem", "EntityInteract", "AttackEntityEvent", "ItemTossEvent"}) {
            Check.that(server.contains(guard + " event)"), "the body is held against " + guard);
        }
        Check.that(server.contains("fallen(player) || drowned(player))) {") && server.contains("if (player.m_20069_()) {\n            return true;"),
            "a death in water is a death, and the fruit sleeps on");
        String client = source("client/gear/NikaWakeFx.java");
        Check.that(client.contains("take(pack.f_35975_)") && client.contains("put(pack.f_35975_, bare.armour)"), "the armour is left out of the picture and put back");
        Check.that(client.contains("if (run == null || BARE.containsKey(player))"), "never taken twice");
        Check.that(source("client/dragon/UoFx.java").contains("NikaWakeFx.accept(m)"), "the client is told");
        Check.that(source("client/dragon/DragonCamera.java").contains("NikaWakeFx.camera(entity, partial)"), "the camera is filmed");
        Check.that(source("client/BodyLock.java").contains("NikaWakeFx.holds()"), "the keys are held");
        Check.that(source("client/haki/DazeBlink.java").contains("NikaWakeFx.lids(partial)"), "the eyes close");
        Check.that(source("server/Powers.java").contains("NikaAwakening.quiet(player)"), "no power answers");
        Check.that(source("boss/BossGuard.java").contains("NikaAwakening.on(body)"), "no move takes hold of it");
        Check.that(source("server/RootServer.java").contains("NikaAwakening.sleep(player)"), "a fruit torn out sleeps again");
        java.util.regex.Matcher protocol = java.util.regex.Pattern.compile("PROTOCOL = \"(\\d+)\"").matcher(source("network/PieceNetwork.java"));
        Check.that(protocol.find() && Integer.parseInt(protocol.group(1)) >= 77, "an older client is told to update");
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("\"toggleGearFive\", \"(Lnet/minecraft/server/level/ServerPlayer;)V\"")
            && source("server/NikaAwakening.java").contains("return action == GearAction.GEAR_FIVE_TOGGLE && !GearData.flag(player, \"gear5\") || "),
            "no key brings Gear 5");
        String keys = source("client/gear/NikaKeys.java");
        Check.that(keys.indexOf("GEAR_FIVE_TOGGLE") > keys.indexOf("static void awake(Minecraft minecraft)")
            && !source("client/AbilityHud.java").contains("\"Gear 5\", ") && source("client/LogbookData.java").contains("\"Gear 5\", \"On death\""),
            "nor does any screen offer one");
        String mixins = Files.readString(Path.of("src/main/resources/hexpiece.mixins.json"));
        Check.that(mixins.contains("client.RubberBodyMixin"), "the body is drawn as rubber");
    }
}
