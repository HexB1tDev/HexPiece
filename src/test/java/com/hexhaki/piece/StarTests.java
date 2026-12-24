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

import com.hexhaki.piece.cosy.CosyBed;
import com.hexhaki.piece.cosy.CosyGame;
import com.hexhaki.piece.cosy.CosyScene.Act;
import com.hexhaki.piece.cosy.CosyScene.Posture;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.stars.OwnStars;
import com.hexhaki.piece.stars.StarFigure;
import com.hexhaki.piece.stars.StarGame;
import com.hexhaki.piece.stars.StarLines;
import com.hexhaki.piece.stars.StarSky;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * The stars watched together (stars/): every figure is one stroke that can be drawn from either end, with no star in another's way; the
 * night goes on by itself and nothing in it can be lost; a wish counts only while its star falls; the couple's own figure is kept as it was
 * drawn; everything drawn is up in the sky; everybody has something to say.
 */
public final class StarTests {
    private StarTests() {
    }

    public static void main(String[] args) throws Exception {
        figures();
        night();
        slow();
        wishes();
        own();
        sky();
        lines();
        wiring();
        Check.done("StarTests");
    }

    static void figures() {
        for (StarFigure f : StarFigure.values()) {
            Set<Integer> joined = new HashSet<>();
            Set<String> drawn = new HashSet<>();
            for (int i = 0; i < f.path.length; i++) {
                joined.add(f.path[i]);
                if (i > 0) {
                    int a = Math.min(f.path[i], f.path[i - 1]);
                    int b = Math.max(f.path[i], f.path[i - 1]);
                    Check.that(a != b && drawn.add(a + "-" + b), f + ": no line drawn twice");
                }
            }
            Check.that(joined.size() == f.stars.length && f.stars.length >= 5, f + ": every star of it joined");
            for (double[] at : f.stars) {
                Check.that(Math.abs(at[0]) <= 1.0 && Math.abs(at[1]) <= 1.0, f + ": within its place");
            }
            for (int place = 0; place < 3; place++) {
                Check.that(StarSky.nearest(StarSky.figure(f, place)) > StarSky.GRAB * 1.6, f + ": its stars far enough apart for a hand, " + StarSky.nearest(StarSky.figure(f, place)));
                for (double[] at : StarSky.figure(f, place)) {
                    double up = Math.toDegrees(Math.asin(at[1]));
                    Check.that(up > 22.0 && up < 88.0, f + ": over the hills, " + up);
                }
            }
        }
    }

    /** Draws the figure shown, from its start or its end; the last of it said to be right. */
    static void trace(StarGame g, boolean back) {
        StarFigure f = g.figure();
        int n = f.path.length;
        for (int i = 0; i < n; i++) {
            int star = f.path[back ? n - 1 - i : i];
            for (int other = 0; other < f.stars.length; other++) {
                boolean goes = other == star || i == 0 && (other == f.path[0] || other == f.path[n - 1]) || i == 1 && f.path[0] == f.path[n - 1]
                    && (other == f.path[1] || other == f.path[n - 2]);
                if (!goes) {
                    Check.that(!g.trace(other), f + ": star " + other + " does not go on with it after " + i);
                }
            }
            Check.that(g.trace(star), f + ": star " + star + " goes on with it" + (back ? ", from its end" : ""));
        }
        Check.that(g.phase() == StarGame.Phase.TOLD, f + ": drawn");
    }

    static void night() {
        Set<StarFigure> seen = new HashSet<>();
        for (int seed = 0; seed < 60; seed++) {
            boolean own = seed % 2 == 0;
            StarGame g = new StarGame(seed * 977 + 3, own);
            List<StarGame.Event> events = new ArrayList<>();
            StarGame far = new StarGame(seed * 977 + 3, own);
            for (int t = 0; t < 4_000 && g.phase() != StarGame.Phase.FREE; t++) {
                g.tick();
                if (g.phase() == StarGame.Phase.TRACE && g.since() == 30) {
                    seen.add(g.figure());
                    trace(g, seed % 3 == 0);
                } else if (g.phase() == StarGame.Phase.DRAW && g.since() == 40) {
                    Check.that(!g.drawn(new byte[] {0, 1}) && !g.drawn(null) && g.drawn(new byte[] {0, 4, 8, 5}), "one of their own");
                }
                events.addAll(g.events());
                far.sync(g.phase(), g.since(), g.at(), g.index(), g.reached(), g.back(), g.shower(), g.wished());
                Check.that(far.figure() == g.figure() && far.next() == g.next() && far.wishing() == g.wishing() && far.falls(0.5).equals(g.falls(0.5)), "the same night on both sides");
            }
            Check.that(g.phase() == StarGame.Phase.FREE && events.stream().filter(e -> e == StarGame.Event.TRACED).count() == StarGame.ROUNDS, "three figures and a free sky");
            Check.that(events.contains(own ? StarGame.Event.REMEMBER : StarGame.Event.NAMED) && !events.contains(own ? StarGame.Event.DRAW : StarGame.Event.REMEMBER),
                "their own: named once, found again after");
            Check.that(events.contains(StarGame.Event.SHOWER) && events.contains(StarGame.Event.FREE), "the shower, and the end of it");
            int more = g.index();
            Check.that(g.another() && g.phase() == StarGame.Phase.SHOW && g.index() == more + 1 && !g.another(), "another one, one at a time");
        }
        Check.that(seen.size() == StarFigure.values().length, "every figure comes up on some night");
        Check.that(StarGame.dark(18_000L) && StarGame.dark(24_000L * 7 + 14_000L) && !StarGame.dark(6_000L) && !StarGame.dark(23_500L) && !StarGame.dark(12_000L), "stars at night");
    }

    /** Whoever never draws a star is shown it again, helped, and has the whole night all the same. */
    static void slow() {
        StarGame g = new StarGame(5, false);
        List<StarGame.Event> events = new ArrayList<>();
        int t = 0;
        while (g.phase() != StarGame.Phase.FREE && t++ < 20_000) {
            g.tick();
            events.addAll(g.events());
        }
        Check.that(g.phase() == StarGame.Phase.FREE && events.contains(StarGame.Event.STUCK) && events.contains(StarGame.Event.HELPED), "nobody is left behind, " + t);
        Check.that(!events.contains(StarGame.Event.TRACED) && !events.contains(StarGame.Event.NAMED), "nor thanked for what they did not do");
    }

    static void wishes() {
        for (int seed = 0; seed < 40; seed++) {
            StarGame g = new StarGame(seed, true);
            int made = 0;
            int fell = 0;
            for (int t = 0; t < 1_500 && g.phase() != StarGame.Phase.SHOWER; t++) {
                g.tick();
                for (StarGame.Event e : g.events()) {
                    fell += e == StarGame.Event.FALLS ? 1 : 0;
                }
                int star = g.wishing();
                Check.that(!g.wish(-1, 12) && !g.wish(50, 12) && !g.wish(1_000, 12), "no wish on a star that is not falling");
                if (star >= 0) {
                    Check.that(g.wish(star, 0) && g.wishing() != star && !g.wish(star, 12), "one wish a star");
                    made++;
                }
                Check.that(g.falls(0.0).size() <= 1, "one at a time");
            }
            Check.that(made >= 3 && fell >= 3 && made <= 6, "now and then one falls: " + made + ", " + fell);
        }
    }

    static void own() {
        Random random = new Random(3L);
        for (int i = 0; i < 400; i++) {
            int seed = random.nextInt();
            Check.that(StarSky.nearest(StarSky.own(seed, true)) > StarSky.GRAB * 1.6, "nine stars far enough apart: " + StarSky.nearest(StarSky.own(seed, true)));
            byte[] path = new byte[OwnStars.MOST];
            int n = 0;
            for (int t = 0; t < 60 && n < path.length; t++) {
                int star = random.nextInt(OwnStars.STARS);
                if (OwnStars.joins(path, n, star)) {
                    path[n++] = (byte) star;
                }
            }
            byte[] stroke = java.util.Arrays.copyOf(path, n);
            Check.that(OwnStars.drawn(stroke), "every stroke the hand can make is one");
            OwnStars own = new OwnStars("The Two of Us", seed, stroke);
            OwnStars again = OwnStars.read(own.name(), seed, own.written());
            Check.that(again.there() && java.util.Arrays.equals(again.path(), stroke) && again.seed() == seed, "kept as it was drawn");
        }
        Check.that(!OwnStars.read("", 0, "").there() && !OwnStars.read("x", 1, "0101").there() && !OwnStars.read("x", 1, "0z12").there(), "nothing else is read as one");
    }

    static void sky() {
        // the hand, however fast, passes over no star
        double[][] at = StarSky.figure(StarFigure.HEART, 0);
        double[] a = {Math.toDegrees(Math.atan2(at[1][0], at[1][2])), Math.toDegrees(Math.asin(at[1][1]))};
        Check.that(StarSky.under(at, a[0] - 9.0, a[1], a[0] + 9.0, a[1]) == 1 && StarSky.under(at, a[0], a[1] - 60.0, a[0] + 0.1, a[1] - 60.0) == -1, "over it, and nowhere near it");
        // everything drawn at any moment of a night is a number, before the eyes and above the ground
        StarSky.State s = new StarSky.State();
        StarGame g = new StarGame(21, false);
        s.game = g;
        s.own = new OwnStars("", 9, new byte[] {0, 1, 2, 5});
        s.stroke[0] = 3;
        s.stroke[1] = 7;
        s.drawing = true;
        int[] quads = new int[1];
        for (int t = 0; t < 2_600; t++) {
            g.tick();
            if (g.phase() == StarGame.Phase.TRACE && g.since() % 9 == 8) {
                g.trace(g.next());
            } else if (g.phase() == StarGame.Phase.DRAW) {
                s.joined = Math.min(2, g.since() / 20);
                if (g.since() == 90) {
                    g.drawn(new byte[] {0, 1, 2, 5});
                }
            }
            if (t % 7 != 0) {
                continue;
            }
            s.time = t;
            s.partial = 0.5;
            int before = quads[0];
            StarSky.draw((xyz, argb) -> {
                quads[0]++;
                for (int i = 0; i < 4; i++) {
                    double far = Math.sqrt(xyz[i * 3] * xyz[i * 3] + xyz[i * 3 + 1] * xyz[i * 3 + 1] + xyz[i * 3 + 2] * xyz[i * 3 + 2]);
                    Check.that(far > 2.9 && far < 4.2 || far > 280.0 && far < 355.0, "as far off as the sky is: " + far);
                }
            }, s, 300.0, 3.4);
            Check.that(quads[0] - before > 200 && quads[0] - before < 3_000, "a sky, and not too much of it: " + (quads[0] - before));
        }
        // the ground they lie on: the pillows over the two blocks at the head, the player's the left one
        for (int[] way : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            CosyBed bed = CosyBed.ground(10, 64.07, -4, way[0], way[1], 0);
            double[] p = new double[3];
            bed.place(-0.5, 0.0, 0.0, p);
            Check.that(Math.floor(p[0]) == 10 && Math.floor(p[2]) == -4 && Math.abs(p[1] - 64.07) < 1.0E-9, "the player's head over the first block");
            int[] right = CosyBed.right(way[0], way[1]);
            bed.place(0.5, 0.0, -1.0, p);
            Check.that(Math.floor(p[0]) == 10 + right[0] - way[0] && Math.floor(p[2]) == -4 + right[1] - way[1], "the partner's feet over the last");
        }
        // nothing is wished for while there are the stars to look at, and the evening is warmed all the same
        CosyGame cosy = new CosyGame(SeaTalk.Temper.KIND, Posture.BACK, 4L);
        cosy.calm();
        for (int t = 0; t < 4_000; t++) {
            cosy.tick();
            Check.that(cosy.want() == null, "no wishes of the bed's");
        }
        Check.that(cosy.begin(Act.HANDS) && cosy.lie(Posture.CHEST), "every touch as in bed");
        cosy.warms(25.0);
        Check.that(cosy.hearts() == 1 && cosy.events().contains(CosyGame.Event.HEART), "a heart for it");
    }

    static void lines() {
        HeartLines lines = StarLines.get();
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            if (temper.speaker == SeaTalk.Speaker.CHILD) {
                continue;
            }
            for (String word : StarLines.words()) {
                Set<String> heard = new HashSet<>();
                for (int roll = 0; roll < 80; roll++) {
                    String line = StarLines.about(lines.pick(word, temper.name(), roll, "Hex", 0), "The Little Ship", 7);
                    heard.add(line);
                    Check.that(!line.isEmpty() && line.length() <= 118 && !line.contains("{") && !line.contains("%"), "a line for " + word + ", " + temper + ": " + line);
                    Check.that(!word.equals("name") || line.length() <= 24, "a name short enough: " + line);
                }
                Check.that(heard.size() >= 3, "more than two lines for " + word + ", " + temper);
            }
        }
        Check.that(StarLines.about("That's {figure}. {figure}!", "The Gull", 5).equals("That's the Gull. The Gull!"), "a small word in the middle of a line");
    }

    static void wiring() throws Exception {
        Check.that(List.of(SeaTalk.Choice.ROMANCE).contains(SeaTalk.Choice.STARS), "it is on the romance page");
        String server = CosyTests.source("server/StarServer.java");
        Check.that(server.contains("LivingChangeTargetEvent") && server.contains("CosyServer.begins(") && server.contains("FleetServer.moored("), "nobody hunts them, no powers, at anchor");
        Check.that(CosyTests.source("server/CosyServer.java").contains("StarServer.over(") && CosyTests.source("server/LongingServer.java").contains("StarServer.start("),
            "the evening is the bed's own, and the partner asks for it");
        String client = CosyTests.source("client/cosy/CosyFx.java");
        int begins = client.indexOf("private static void begins(");
        Check.that(begins > 0 && !client.substring(begins, client.indexOf("\n    }", begins)).contains("HUD.said"), "the first word, there before the evening's first tick, is not wiped");
        String stars = CosyTests.source("client/cosy/StarFx.java");
        Check.that(stars.contains("this.rx = -z;") && stars.split("INK\\.ahead\\(", -1).length == 3 && !stars.contains("INK.rx"), "no figure is drawn as its mirror image");
    }
}
