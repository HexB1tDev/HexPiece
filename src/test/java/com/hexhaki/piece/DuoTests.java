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
import com.hexhaki.piece.cosy.DuoScene;
import com.hexhaki.piece.cosy.DuoView;
import com.hexhaki.piece.cosy.SoloScene;
import com.hexhaki.piece.duo.Duo;
import com.hexhaki.piece.duo.DuoCues;
import com.hexhaki.piece.duo.DuoGame;
import com.hexhaki.piece.duo.DuoLines;
import com.hexhaki.piece.duo.DuoMove;
import com.hexhaki.piece.duo.DuoSpot;
import com.hexhaki.piece.duo.Solo;
import com.hexhaki.piece.family.ShipLife;
import com.hexhaki.piece.fleet.DecorCues;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.ui.DuoHudView;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * A partner at a ship's decorations (duo/, cosy/DuoScene, cosy/SoloScene): in every scene, move and size no arm goes through a head, every
 * elbow bends as one bends and nothing jumps, on either side; the game answers every key and loses nothing; the two find a place with floor
 * under both; everyone has something to say, briefly.
 */
public final class DuoTests {
    public static void main(String[] args) throws Exception {
        bodies(args.length > 0);
        solos(args.length > 0);
        moves();
        game();
        follows();
        spots();
        view();
        cues();
        lines();
        life();
        wiring();
        Check.done("DuoTests");
    }

    /** The game of {@code scene} begun, {@code move}'s key pressed and held for {@code hold} ticks. */
    static DuoGame begun(Duo scene, int side, DuoMove move) {
        DuoGame g = new DuoGame(scene, 7, side);
        for (int t = 0; t < DuoGame.INTRO + 6; t++) {
            g.tick();
        }
        if (move != DuoMove.NONE) {
            Check.that(g.press(move), scene + ": " + move + " begins");
            Check.that(g.move() == move, scene + ": " + move + " at once");
        }
        return g;
    }

    static void bodies(boolean tell) {
        for (Duo scene : Duo.values()) {
            for (int key = -1; key < Duo.LEAVE; key++) {
                DuoMove move = key < 0 ? DuoMove.NONE : scene.move(key);
                Map<String, Double> worst = new TreeMap<>();
                Map<String, String> when = new TreeMap<>();
                Map<String, Double> turning = new TreeMap<>();
                Map<String, String> then = new TreeMap<>();
                for (double[] size : CosyTests.SIZES) {
                    for (int side = tell ? 1 : -1; side <= 1; side += 2) {
                        DuoGame g = begun(scene, side, move);
                        for (int t = 0; t < 130; t++) {
                            // (into it from what they did before, and out of it)
                            boolean over = g.move() != DuoMove.NONE && (g.age() < DuoMove.IN || g.age() > g.end());
                            if (t % 2 == 0) {
                                double[] c = new double[CosyScene.CHANNELS];
                                DuoScene.at(g, 0.0, size[0], size[1], c, new double[CosyStand.LEGS]);
                                CosyTests.measure(c, size[2], "size " + size[1] + " side " + side + " tick " + t, over ? turning : worst, over ? then : when);
                            }
                            if (t == 70) {
                                g.let(move);
                            }
                            g.tick();
                        }
                    }
                }
                judge(scene + " " + move, "DUO HANDS", worst, when, tell);
                judge(scene + ">" + move, "DUO>", turning, then, tell);
            }
        }
    }

    /** As in bed (CosyTests.most); on the way from one thing to the next the sleeves of the two may brush, for a tick or two. */
    static double most(String where, String what) {
        return where.endsWith(">") && what.startsWith("arms") ? 4.8 : where.endsWith(">") && what.startsWith("body") ? 4.2 : where.endsWith(">") && what.equals("heads") ? 1.5
            : CosyTests.most(where, what);
    }

    static void judge(String name, String where, Map<String, Double> worst, Map<String, String> when, boolean tell) {
        worst.keySet().removeIf(k -> k.startsWith("under the bed"));
        for (Map.Entry<String, Double> e : worst.entrySet()) {
            boolean good = e.getValue() <= most(where, e.getKey());
            if (tell && !good) {
                System.out.printf("%-20s %5.2f %-44s %s%n", name, e.getValue(), e.getKey(), when.get(e.getKey()));
            } else if (!tell) {
                Check.that(good, name + ": " + e.getKey() + " " + e.getValue() + " px, " + when.get(e.getKey()));
            }
        }
    }

    /** What they do by themselves, at a piece near and far, low and high. */
    static void solos(boolean tell) {
        for (Solo what : Solo.values()) {
            Check.that(Solo.of(what.gesture) == what && (what.at == null ? what == Solo.OFFER || what == Solo.STORE || what == Solo.TIDY : Solo.of(what.at) == what) && what.gesture.solo() && !what.gesture.idle(), what + " is its gesture's and its piece's");
            Map<String, Double> worst = new TreeMap<>();
            Map<String, String> when = new TreeMap<>();
            for (double[] size : CosyTests.SIZES) {
                for (double[] place : new double[][] {{0.72, 0.92}, {0.0, 0.55}, {9.0, 0.55}, {0.0, 0.92}, {9.0, 0.92}, {0.0, 1.30}, {9.0, 1.30}}) {
                    double[] at = place;
                    if (what == Solo.PICK) {
                        at = new double[] {at[0] < 1.0 ? 0.36 : 0.54, 1.6 + 1.3 * (at[1] - 0.55)}; // (the fruit over them, near and far, low and high)
                    } else {
                        at[0] = Math.max(Solo.nearest(at[1]), Math.min(Solo.farthest(at[1]), at[0]));
                    }
                    CosyTests.Moves m = new CosyTests.Moves(what + " " + at[0] + "/" + at[1], 15.0);
                    for (int t = 0; t <= what.ticks(); t++) {
                        double[] c = new double[CosyScene.CHANNELS];
                        double[] legs = new double[CosyStand.LEGS];
                        SoloScene.at(what, t, 7, at[0], at[1], size[0], size[1], c, legs);
                        for (double v : c) {
                            Check.that(Double.isFinite(v), what + " " + t + ": numbers");
                        }
                        // (nobody else is in it)
                        CosyTests.Moves alone = m;
                        double[] one = c.clone();
                        DuoScene.moved(one, legs, CosyScene.ME, 40.0, 0.0, 0.0, 0.0);
                        if (tell) {
                            try {
                                alone.see(one, t);
                            } catch (Throwable failure) {
                                System.out.println(failure.getMessage());
                            }
                        } else {
                            alone.see(one, t);
                        }
                        CosyTests.measure(one, size[2], "size " + size[1] + " far " + at[0] + " high " + at[1] + " tick " + t, worst, when);
                    }
                }
            }
            worst.keySet().removeIf(k -> k.contains("my"));
            judge(what.toString(), "SOLO", worst, when, tell);
        }
        for (Gesture g : Gesture.values()) {
            Check.that(g.solo() == (Solo.of(g) != null), g + ": drawn at a piece or by its model");
        }
    }

    /** From one moment to the next nothing jumps and no elbow turns up, one move after another, from the first step to the last; no foot is under the floor. */
    static void moves() {
        for (Duo scene : Duo.values()) {
            for (int side = -1; side <= 1; side += 2) {
                DuoGame g = new DuoGame(scene, 11, side);
                CosyTests.Moves m = new CosyTests.Moves(scene + " " + side, 15.0);
                int over = 0;
                for (int t = 0; !g.over() && t < 900; t++) {
                    g.tick();
                    int turn = t / 62;
                    if (t % 62 == 20) {
                        g.press(scene.move(turn % Duo.LEAVE));
                    }
                    if (t % 62 == (turn % 2 == 0 ? 24 : 70)) {
                        g.let(scene.move(turn % Duo.LEAVE));
                    }
                    if (t == 800) {
                        g.leave();
                    }
                    double[] c = new double[CosyScene.CHANNELS];
                    double[] legs = new double[CosyStand.LEGS];
                    DuoScene.at(g, 0.0, 0.9375, 0.9375, c, legs);
                    m.see(c, t);
                    for (int leg = 0; leg < 4; leg++) {
                        Check.that(legs[leg * 6 + 2] > -0.03, scene + " " + t + ": a foot under the floor, " + legs[leg * 6 + 2]);
                    }
                    over = t;
                }
                Check.that(g.over() && over > 800, scene + ": it ends when it is ended");
            }
        }
        // on their way to their places
        double[] c = new double[CosyScene.CHANNELS];
        double[] legs = new double[CosyStand.LEGS];
        DuoGame g = begun(Duo.TEA, 1, DuoMove.NONE);
        DuoScene.at(g, 0.0, 1.0, 1.0, c, legs);
        double[] there = c.clone();
        DuoScene.moved(c, legs, CosyScene.ME, 0.0, 0.0, 0.0, 3.0);
        for (int i = 0; i < c.length; i++) {
            Check.that(Math.abs(c[i] - there[i]) < 1.0E-9, "not moved, not changed: " + i);
        }
        DuoScene.moved(c, legs, CosyScene.ME, 1.0, 0.5, 90.0, 3.0);
        Check.that(Math.abs(c[CosyScene.ME] - there[CosyScene.ME] - 1.0) < 1.0E-9 && Math.abs(c[CosyScene.ME + 1] - there[CosyScene.ME + 1] - 0.5) < 1.0E-9, "moved so far");
        double was = Math.hypot(there[CosyScene.MY_RIGHT] - there[CosyScene.ME], there[CosyScene.MY_RIGHT + 1] - there[CosyScene.ME + 1]);
        double is = Math.hypot(c[CosyScene.MY_RIGHT] - c[CosyScene.ME], c[CosyScene.MY_RIGHT + 1] - c[CosyScene.ME + 1]);
        Check.that(Math.abs(was - is) < 1.0E-9, "the hands come with the body");
    }

    static void game() {
        for (Duo scene : Duo.values()) {
            Set<DuoMove> all = new HashSet<>();
            for (int i = 0; i < Duo.LEAVE; i++) {
                all.add(scene.move(i));
            }
            Check.that(all.size() == Duo.LEAVE && !all.contains(DuoMove.NONE), scene + ": six different things to do");
            // whoever gives them what they wish for has their heart full in a few minutes, and nothing is ever lost
            DuoGame g = new DuoGame(scene, 3, 1);
            double before = 0.0;
            int granted = 0;
            int full = -1;
            for (int t = 0; t < 20 * 240; t++) {
                g.tick();
                for (DuoGame.Event e : g.events()) {
                    granted += e == DuoGame.Event.GRANTED ? 1 : 0;
                    full = e == DuoGame.Event.FULL ? t : full;
                }
                if (g.wish() != DuoMove.NONE && g.move() == DuoMove.NONE) {
                    Check.that(g.press(g.wish()), "a wish is one of the keys");
                    g.let(g.move());
                }
                Check.that(g.warmth() >= before, scene + ": nothing is lost");
                before = g.warmth();
            }
            Check.that(granted > 5 && full > 200 && full < 20 * 120, scene + ": a full heart in a minute or two of granted wishes: " + full);
            Check.that(!g.press(scene == Duo.TEA ? DuoMove.FEED : DuoMove.CLINK), "nothing that is not done here");
        }
        // hammering on the keys: always something of the scene, always within its time
        java.util.Random random = new java.util.Random(5);
        DuoGame g = new DuoGame(Duo.BREAD, 9, 1);
        for (int t = 0; t < 4000; t++) {
            DuoMove key = Duo.BREAD.move(random.nextInt(Duo.LEAVE));
            if (random.nextInt(4) == 0) {
                g.press(key);
            } else if (random.nextInt(3) == 0) {
                g.let(key);
            }
            g.tick();
            Check.that(g.mine() <= DuoGame.BITES && g.theirs() <= DuoGame.BITES && g.flags() >= 0 && g.flags() < 0x7FFF, "so many bites to a slice");
            Check.that(g.move() == DuoMove.NONE || g.age() <= Math.max(g.move().least, g.move().most) + DuoMove.OUT + 2, g.move() + " ends: " + g.age());
        }
        g.leave();
        Check.that(!g.press(DuoMove.KISS), "nothing more once it ends");
        for (int t = 0; t < DuoGame.OUTRO; t++) {
            g.tick();
        }
        Check.that(g.over(), "over");
    }

    /** A player's own copy with the server's word a moment late looks the same, and makes up nothing by itself. */
    static void follows() {
        DuoGame server = new DuoGame(Duo.TEA, 21, 1);
        DuoGame own = new DuoGame(Duo.TEA, 21, 1).follows();
        for (int t = 0; t < 600; t++) {
            server.tick();
            own.tick();
            if (t % 90 == 40) {
                own.press(DuoMove.SIP);
                server.press(DuoMove.SIP);
            }
            if (t % 90 == 60) {
                own.let(DuoMove.SIP);
                server.let(DuoMove.SIP);
            }
            Check.that(own.move() == server.move() && own.age() == server.age(), "the same move, the same moment");
            Check.that(t % 10 == 0 || own.warmth() <= server.warmth(), "no heart of its own");
            if (t % 10 == 0) {
                own.heard(server.warmth(), server.wish(), server.waited());
                Check.that(own.wish() == server.wish() && Math.abs(own.wishLeft() - server.wishLeft()) < 1.0E-6, "the same wish");
            }
        }
        DuoGame late = new DuoGame(Duo.TEA, 21, 1).follows();
        late.put(server.since(), server.gone(), server.move(), server.age(), server.end(), server.flags(), server.warmth());
        Check.that(late.since() == server.since() && late.move() == server.move() && late.flags() == server.flags(), "whoever comes later sees the same");
    }

    /** A floor {@code room} blocks across round (0, 0), the piece in its middle with {@code body} blocks nobody stands in. */
    static DuoSpot.Floor floor(double west, double east, double north, double south, double body) {
        return new DuoSpot.Floor() {
            @Override
            public boolean at(double x, double z) {
                return x > west && x < east && z > north && z < south && Math.max(Math.abs(x), Math.abs(z)) > body;
            }

            @Override
            public boolean sees(double x, double z) {
                return true;
            }
        };
    }

    static void spots() {
        for (Duo scene : Duo.values()) {
            double[] off = DuoScene.partner(scene);
            boolean low = scene.stance == Duo.Stance.SEATED;
            double body = low ? -1.0 : 0.4;
            // open deck; against a wall behind it; in a corner
            DuoSpot.Floor[] floors = {floor(-9, 9, -9, 9, body), floor(-9, 9, -0.45, 9, body), floor(-0.45, 9, -0.45, 9, body)};
            for (int i = 0; i < floors.length; i++) {
                DuoSpot s = DuoSpot.find(scene, 0.0, 0.0, 1.2, 1.4, 140.0, 2.4, 2.0, off, floors[i]);
                Check.that(s != null, scene + ": a place for two, floor " + i);
                double[] q = s.partner(off);
                Check.that(low || floors[i].at(s.x, s.z) && floors[i].at(q[0], q[1]), scene + ": floor under both, " + i);
                Check.that(Math.hypot(s.x - 1.2, s.z - 1.4) <= DuoSpot.GOES + 1.0, scene + ": not far to go");
                double[] u = DuoSpot.ahead(s.yaw);
                double[] r = DuoSpot.right(s.yaw);
                double ahead = -s.x * u[0] - s.z * u[1];
                double right = -s.x * r[0] - s.z * r[1];
                if (scene.stance == Duo.Stance.BEHIND) {
                    Check.that(ahead > 0.6 && Math.abs(right) < 0.05, scene + ": both face it, " + ahead + " " + right);
                    Check.that(Math.hypot(q[0], q[1]) < Math.hypot(s.x, s.z), scene + ": the partner in front");
                } else if (scene.stance == Duo.Stance.FACE) {
                    Check.that(right * s.side < -0.4 && ahead > 0.0 && ahead < off[1], scene + ": it is beside the two of them, " + right + " side " + s.side);
                }
            }
            Check.that(low || DuoSpot.find(scene, 0.0, 0.0, 1.2, 1.4, 140.0, 2.4, 2.0, off, floor(-0.45, 0.45, -0.45, 0.45, 0.4)) == null, scene + ": no room, no scene");
        }
        // a wall between is not walked through if there is a place on this side of it
        DuoSpot.Floor wall = new DuoSpot.Floor() {
            @Override
            public boolean at(double x, double z) {
                return Math.max(Math.abs(x), Math.abs(z)) > 0.4 && !(Math.abs(z) < 0.2 && x > 0.4);
            }

            @Override
            public boolean sees(double x, double z) {
                return true;
            }
        };
        DuoSpot s = DuoSpot.find(Duo.TEA, 0.0, 0.0, 1.0, 0.6, 90.0, 1.6, 0.9, DuoScene.partner(Duo.TEA), wall);
        Check.that(s != null && (s.z > 0.2 || s.x < 0.4), "on their own side of a wall");
    }

    static void view() {
        double[] v = new double[4];
        for (Duo scene : Duo.values()) {
            for (int side = -1; side <= 1; side += 2) {
                double[] ways = DuoView.ways(scene, side);
                Check.that(ways.length >= 3, scene + ": more than one way to look at them");
                for (double way : ways) {
                    for (int key = -1; key < Duo.LEAVE; key++) {
                        DuoView.at(scene, 90.0, way, 200.0, key < 0 ? DuoMove.NONE : scene.move(key), 1.0, 120.0, 50.0, v);
                        Check.that(v[1] >= -15.0 && v[1] <= 75.0 && v[2] >= DuoView.NEAREST && v[2] < 5.0 && v[3] > 0.3 && v[3] < 1.7, scene + ": the two of them in the picture");
                    }
                }
            }
            Check.that(DuoView.worth(3.0, 3) > DuoView.worth(0.6, 0), scene + ": rather a free view than the first one");
        }
    }

    static void cues() {
        for (DuoMove move : DuoMove.values()) {
            heard(move.toString(), DuoCues.of(move), Math.max(1, move.least));
            for (int age = 0; age < 200; age++) {
                DecorCues.Cue on = DuoCues.again(move, age);
                Check.that(on == null || on.pitch() >= 0.5F && on.pitch() <= 2.0F && on.loud() > 0.0F && on.loud() <= 1.0F, move + "'s sound as it goes on");
            }
        }
        for (Solo what : Solo.values()) {
            heard(what.toString(), DuoCues.of(what), what.ticks());
        }
    }

    private static void heard(String name, List<DecorCues.Cue> cues, int end) {
        int last = 0;
        for (DecorCues.Cue cue : cues) {
            Check.that(cue.tick() >= last && cue.tick() <= end && cue.pitch() >= 0.5F && cue.pitch() <= 2.0F && cue.loud() > 0.0F && cue.loud() <= 1.0F, name + "'s sounds in order: " + cue);
            Check.that(cue.sound().matches("[a-z_]+(\\.[a-z_]+)+"), "a sound's name: " + cue.sound());
            last = cue.tick();
        }
    }

    static void lines() {
        HeartLines lines = DuoLines.get();
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            if (temper.speaker == SeaTalk.Speaker.CHILD) {
                continue;
            }
            for (String word : DuoLines.WORDS) {
                Set<String> heard = new HashSet<>();
                for (int roll = 0; roll < 60; roll++) {
                    String line = lines.pick(word, temper.name(), roll, "Hex", 0);
                    heard.add(line);
                    Check.that(!line.isEmpty() && line.length() <= 60 && !line.contains("{") && !line.contains("%"), "a short line for " + word + ", " + temper + ": " + line);
                }
                Check.that(heard.size() >= 3, "more than two lines for " + word + ", " + temper);
            }
        }
        MenuTests.Measure c = new MenuTests.Measure();
        Set<Integer> icons = new HashSet<>();
        for (DuoMove move : DuoMove.values()) {
            Check.that(move == DuoMove.NONE || c.width(move.text) <= 62, move + ": its words fit under its key");
            Check.that(move == DuoMove.NONE || icons.add(move.icon) && move.icon < 24, move + ": a picture of its own");
        }
        for (Duo scene : Duo.values()) {
            Check.that(scene.with.endsWith(" ") && scene.with.length() <= 24, scene + ": the name follows");
        }
        for (DuoGame.Event e : DuoGame.Event.values()) {
            Check.that(DuoHudView.pop(e).length() <= 26, "a word, not a speech");
        }
    }

    static void life() {
        int hers = 0;
        int crew = 0;
        for (int spell = 0; spell < 400; spell++) {
            hers += ShipLife.uses(ShipLife.Doing.STROLL, spell, 77, false, true) ? 1 : 0;
            crew += ShipLife.uses(ShipLife.Doing.STROLL, spell, 77, false, false) ? 1 : 0;
            for (ShipLife.Doing d : new ShipLife.Doing[] {ShipLife.Doing.BED, ShipLife.Doing.BELOW, ShipLife.Doing.SUN}) {
                Check.that(!ShipLife.uses(d, spell, 77, false, true), d + " comes first");
            }
            Check.that(!ShipLife.uses(ShipLife.Doing.STROLL, spell, 77, true, false), "a child plays on");
        }
        Check.that(hers > 180 && hers < 300 && crew > 70 && crew < 170, "the partner most of all: " + hers + ", the crew now and then: " + crew + " of 400");
    }

    static void wiring() throws Exception {
        Check.that(CosyTests.source("network/PieceNetwork.java").contains("DuoServer.busy("), "no power's key is heard");
        Check.that(CosyTests.source("client/BodyLock.java").contains("DuoFx.holds()"), "the body is the scene's");
        Check.that(CosyTests.source("client/ChatLift.java").contains("DuoFx.holds()"), "the chat is over the keys");
        Check.that(CosyTests.source("client/dragon/DragonCamera.java").contains("DuoFx.camera("), "the camera is the scene's");
        for (String moves : new String[] {"server/RomanceActs.java", "fleet/DeckHome.java", "server/CosyServer.java", "server/CarryServer.java", "server/StareServer.java", "server/StarServer.java",
            "server/DanceServer.java"}) {
            Check.that(CosyTests.source(moves).contains("DuoServer.with("), moves + ": leaves the partner to it");
        }
        for (String renderer : new String[] {"client/npc/CivilianRenderer.java", "client/npc/SeaFighterRenderer.java"}) {
            Check.that(CosyTests.source(renderer).contains("SoloFx.draws("), renderer + ": whoever is at a piece is drawn at it");
        }
        String server = CosyTests.source("server/DuoServer.java");
        Check.that(server.contains("PlayerLoggedOutEvent") && server.contains("ServerStoppingEvent") && server.contains("PlayerLoggedInEvent"), "powers come back however it ends");
        Check.that(!server.contains("m_213846_") && !server.contains("m_5661_"), "never a word in the chat");
    }
}
