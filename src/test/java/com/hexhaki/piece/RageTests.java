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
import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.RageArt;
import com.hexhaki.piece.haki.RageScene;
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.style.StyleShow;
import com.hexhaki.piece.ui.RageView;
import com.hexhaki.piece.ui.UiCanvas;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A death in the family and the Rage it leaves (haki/RageScene, RageArt, ui/RageView, server/Rage, client/haki/RageFx): its beats in order,
 * its camera whole and steady, its art sound at every tick, what it doubles, and everything it has to be told to.
 */
public final class RageTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    public static void main(String[] args) throws Exception {
        beats();
        camera();
        lightning();
        twitch();
        art();
        frame();
        clip();
        wiring();
        Check.done("RageTests");
    }

    static String source(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }

    static void beats() {
        int[] order = {0, RageScene.KNEES, RageScene.MEMORY, RageScene.GONE, RageScene.STILL, RageScene.SNAP, RageScene.SCREAM, RageScene.GATHER, RageScene.SURGE,
            RageScene.CALM, RageScene.LIFT, RageScene.JERK, RageScene.HOME, RageScene.OVER};
        for (int i = 1; i < order.length; i++) {
            Check.that(order[i] > order[i - 1], "each beat after the last: " + order[i]);
        }
        Check.that(RageScene.LASTS == 10 * 60 * 20 && RageScene.TWICE == 2.0, "ten minutes, twice");
        for (double t = 0.0; t <= RageScene.OVER; t += 0.5) {
            Check.that(RageScene.hushed(t) == t < RageScene.SNAP, "silent until it snaps");
            for (double k : new double[] {RageScene.memory(t), RageScene.wind(t), RageScene.lifted(t), RageScene.said(t), RageScene.bars(t), RageScene.cold(t),
                RageScene.black(t), RageScene.white(t), RageArt.there(t)}) {
                Check.that(k >= 0.0 && k <= 1.0001, "a share of itself at " + t + ": " + k);
            }
            Check.that(t >= RageScene.SCREAM || RageScene.wind(t) == 0.0 && RageScene.lifted(t) == 0.0, "nothing stirs before it breaks out");
        }
        Check.that(RageScene.memory(76) > 0.95 && RageArt.there(76) < 0.01, "they stand again where their body has gone");
        Check.that(RageScene.wind(RageScene.OVER) < 0.01 && RageScene.lifted(RageScene.OVER) < 0.01 && RageScene.bars(RageScene.OVER) < 0.01, "all of it is over at its end");
        for (double[] beat : RageScene.HEART) {
            Check.that(RageScene.hushed(beat[0]), "the heart is heard in the silence");
        }
    }

    static void camera() {
        double[] cam = new double[3];
        double[] aim = new double[3];
        double[] was = new double[3];
        for (double away : new double[] {0.0, 1.2, 2.6, 6.0, 24.0, 80.0}) {
            for (double t = 0.0; t <= RageScene.OVER; t += 0.25) {
                RageScene.camera(t, away, cam, aim);
                double far = Math.sqrt(cam[0] * cam[0] + (cam[1] - 1.0) * (cam[1] - 1.0) + cam[2] * cam[2]);
                for (int c = 0; c < 3; c++) {
                    Check.that(Double.isFinite(cam[c]) && Double.isFinite(aim[c]), "a place at " + t);
                }
                Check.that(far < 16.0, "never far from the player: " + far + " at " + t + ", " + away);
                Check.that(far > 0.7, "never inside the body: " + far + " at " + t + ", " + away);
                Check.that(cam[1] > 0.05, "never in the ground: " + cam[1] + " at " + t);
                Check.that(Math.abs(cam[0] - aim[0]) + Math.abs(cam[1] - aim[1]) + Math.abs(cam[2] - aim[2]) > 0.3, "it looks somewhere at " + t);
                System.arraycopy(cam, 0, was, 0, 3);
            }
        }
    }

    static void lightning() {
        for (int i = 0; i < RageScene.BOLTS.length; i++) {
            Check.that(RageScene.BOLTS[i][0] >= RageScene.SCREAM && RageScene.BOLTS[i][0] < RageScene.OVER, "only once it has broken out");
            Check.that(i == 0 || RageScene.BOLTS[i][0] > RageScene.BOLTS[i - 1][0], "in order");
            List<Bolt> one = RageScene.bolts(i, 2.6, 0.7, 41L);
            List<Bolt> two = RageScene.bolts(i, 2.6, 0.7, 41L);
            Check.that(!one.isEmpty() && one.size() == two.size() && java.util.Arrays.equals(one.get(0).points, two.get(0).points), "the same on every screen");
        }
    }

    static void twitch() {
        double[] out = new double[3];
        double[] again = new double[3];
        int moving = 0;
        int begun = 0;
        boolean before = false;
        for (int t = 0; t < RageScene.LASTS; t++) {
            boolean now = RageScene.twitch(77, 500000 + t + 0.5, out);
            if (now) {
                moving++;
                begun += before ? 0 : 1;
                Check.that(RageScene.twitch(77, 500000 + t + 0.5, again) && java.util.Arrays.equals(out, again), "the same twitch on every screen");
                Check.that(Math.abs(out[0]) < 20.0 && Math.abs(out[1]) < 12.0 && Math.abs(out[2]) < 22.0, "a head's own reach");
            }
            before = now;
        }
        Check.that(begun >= 25 && begun <= 75, "once in a while through ten minutes: " + begun);
        Check.that(moving < RageScene.LASTS / 10, "still most of the time: " + moving);
    }

    static void art() {
        int[] quads = {0, 0};
        FireMesh.Sink sink = (xyz, argb) -> {
            quads[0]++;
            for (double v : xyz) {
                Check.that(Double.isFinite(v) && Math.abs(v) < 60.0, "a light in its place: " + v);
            }
        };
        AstralArt.Skin skin = (xyz, uv, argb, nx, ny, nz) -> {
            quads[1]++;
            for (double v : xyz) {
                Check.that(Double.isFinite(v) && Math.abs(v) < 60.0, "a face in its place: " + v);
            }
        };
        float[][] pose = new float[8][8];
        for (double size : new double[] {0.5, 1.0}) {
            for (int t = 0; t <= RageScene.OVER; t++) {
                quads[0] = 0;
                quads[1] = 0;
                StyleShow.Place lies = new StyleShow.Place(0.3, -1.6, 4.0, Math.PI);
                StyleShow.Place stands = new StyleShow.Place(0.3, -1.6, 2.4 + RageArt.before(size), Math.PI);
                RageArt.lost(skin, lies, t, size, pose);
                RageArt.memory(skin, null, stands, t, size, pose);
                RageArt.memory(null, sink, stands, t, size, pose);
                RageArt.motes(sink, 0.3, -1.6, 4.0, Math.PI, 0.3, -1.6, 3.0, t, size, 9);
                RageArt.tears(sink, 0.3, -1.6, 2.4, 0.0, t, 9);
                RageArt.rocks(sink, 0.3, -1.6, 2.4, t, 0x7A6A55, 9);
                RageArt.wind(sink, 0.3, -1.6, 2.4, t, RageScene.wind(t), 9);
                RageArt.burst(sink, 0.3, -1.6, 2.4, t - RageScene.SCREAM, 0.7, 9);
                RageArt.burst(sink, 0.3, -1.6, 2.4, t - RageScene.SURGE, 1.0, 10);
                Check.that(quads[0] < 9000 && quads[1] < 400, "light enough for a phone at " + t + ": " + quads[0] + ", " + quads[1]);
                Check.that(t > 30 || quads[1] > 0, "the one it lost is seen at " + t);
                Check.that(t < RageScene.SCREAM + 3 || t > RageScene.CALM || quads[0] > 100, "the wind is seen at " + t);
            }
        }
    }

    static void frame() {
        int[] drawn = {0};
        UiCanvas canvas = new UiCanvas() {
            @Override
            public void fill(int x0, int y0, int x1, int y1, int argb) {
                drawn[0]++;
                Check.that(x0 >= 0 && y0 >= 0 && x1 <= 427 && y1 <= 240 && x1 > x0 && y1 > y0, "inside the view");
            }

            @Override
            public void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
                this.fill(x0, y0, x1, y1, top);
            }

            @Override
            public void text(String text, int x, int y, int argb, boolean shadow) {
                drawn[0]++;
                Check.that(argb >>> 24 >= 8, "the game draws a text of almost no alpha as a solid one");
                Check.that(x >= 0 && x + this.width(text) <= 427, "a line fits the narrowest view: " + text);
            }

            @Override
            public int width(String text) {
                return text.length() * 6;
            }

            @Override
            public void face(int x, int y, int size) {
            }

            @Override
            public void push() {
            }

            @Override
            public void translate(float x, float y) {
            }

            @Override
            public void scale(float factor) {
            }

            @Override
            public void pop() {
            }
        };
        Set<String> said = new HashSet<>();
        for (int who = 0; who < 3; who++) {
            for (int seed = 0; seed < 12; seed++) {
                String line = RageScene.line(who, seed);
                said.add(line);
                for (double t = 0.0; t <= RageScene.OVER; t += 1.0) {
                    RageView.paint(canvas, 427, 240, t, "Bartholomew the Shipwright", line);
                }
            }
        }
        Check.that(said.size() >= 15 && drawn[0] > 0, "each of them has words of their own: " + said.size());
        drawn[0] = 0;
        RageView.paint(canvas, 427, 240, RageScene.OVER, "", "");
        Check.that(drawn[0] == 0, "nothing is left on the screen");
    }

    static void clip() throws Exception {
        String clip = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/rage_grief.json"));
        Check.that(clip.contains("\"endTick\": " + RageScene.OVER) || clip.contains("\"endTick\":" + RageScene.OVER), "the clip is as long as the scene");
    }

    static void wiring() throws Exception {
        Check.that(source("client/dragon/UoFx.java").contains("RageFx.accept(m)"), "the client is told");
        Check.that(source("client/dragon/DragonCamera.java").contains("RageFx.camera(entity, partial)"), "the camera is filmed");
        String lock = source("client/BodyLock.java");
        Check.that(lock.contains("RageFx.holds()") && lock.contains("PhoenixFx.holds()") && lock.contains("return stunLeft > 0 || boundLeft > 0 || clash() || scene();")
            && lock.contains("boolean held = scene();"),
            "the keys are held through every scene");
        Check.that(source("server/Powers.java").contains("Rage.grieving(player)"), "no power answers");
        Check.that(source("boss/BossGuard.java").contains("Rage.grieving(body)"), "no move takes hold of it");
        Check.that(source("server/NikaAwakening.java").contains("on(body) || Rage.grieving(body)"), "nothing harms or moves it");
        for (String doubled : new String[] {"ProgressServer", "PvpDamage", "ConquerorRelease", "ConquerorGust"}) {
            Check.that(source("server/" + doubled + ".java").contains("Rage.times("), "doubled: " + doubled);
        }
        String server = source("server/Rage.java");
        Check.that(server.contains("Kin.of(player, body)") && server.contains("LivingDeathEvent"), "a death in the family begins it");
        Check.that(server.contains("List<ItemStack> getCurativeItems()"), "milk does not cure it");
        String client = source("client/haki/RageFx.java");
        Check.that(client.contains("minecraft.m_91104_()"), "it waits with a paused game");
        Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/mob_effect/rage.png")), "its icon");
        Check.that(Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json")).contains("\"effect.hexhaki.rage\": \"Rage\""), "its name");
    }
}
