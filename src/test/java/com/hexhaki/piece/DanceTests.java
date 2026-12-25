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
import com.hexhaki.piece.cosy.DanceScene;
import com.hexhaki.piece.cosy.DanceView;
import com.hexhaki.piece.dance.DanceGame;
import com.hexhaki.piece.dance.DanceLines;
import com.hexhaki.piece.dance.DanceMove;
import com.hexhaki.piece.dance.DanceSong;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.ui.DanceHudView;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The slow dance (dance/, cosy/DanceScene): with a partner of any size and in every move no arm goes through a head and no head through a
 * head, and nothing jumps; the songs can be played and danced; the game is fair, to a slow line too; everyone has something to say.
 */
public final class DanceTests {
    public static void main(String[] args) throws Exception {
        bodies(args.length > 0);
        steps();
        knees();
        songs();
        game();
        late();
        view();
        lines();
        wiring();
        Check.done("DanceTests");
    }

    static double end(DanceMove move) {
        return move.until(12);
    }

    static double[] at(double beats, DanceMove move, double age, double[] size, double[] legs) {
        double[] c = new double[CosyScene.CHANNELS];
        DanceScene.at(beats, move, age, end(move), 7, size[0], size[1], c, legs);
        return c;
    }

    static void bodies(boolean tell) {
        for (DanceMove move : DanceMove.values()) {
            Map<String, Double> worst = new TreeMap<>();
            Map<String, String> when = new TreeMap<>();
            for (double[] size : CosyTests.SIZES) {
                for (int b = 0; b < (move == DanceMove.NONE ? 1 : 6); b++) {
                    double last = move == DanceMove.NONE ? 30 * 12 : end(move) + DanceMove.OUT;
                    for (int age = 0; age <= last; age += 2) {
                        double beats = 6.0 + b + age / 12.0;
                        double[] c = at(beats, move, age, size, new double[CosyStand.LEGS]);
                        CosyTests.measure(c, size[2], "size " + size[1] + " beat " + b + " age " + age, worst, when);
                    }
                }
            }
            worst.keySet().removeIf(k -> k.startsWith("under the bed"));
            for (Map.Entry<String, Double> e : worst.entrySet()) {
                boolean good = e.getValue() <= most(move, e.getKey());
                if (tell) {
                    if (!good) {
                        System.out.printf("%-8s %5.2f %-44s %s%n", move, e.getValue(), e.getKey(), when.get(e.getKey()));
                    }
                } else {
                    Check.that(good, move + ": " + e.getKey() + " " + e.getValue() + " px, " + when.get(e.getKey()));
                }
            }
        }
    }

    /** As in bed (CosyTests.most). */
    static double most(DanceMove move, String what) {
        return CosyTests.most("DANCE HANDS", what);
    }

    /** From one tick to the next nothing of either of them jumps, through a whole song danced; the feet are never under the floor. */
    static void steps() {
        for (DanceSong song : DanceSong.values()) {
            DanceGame game = new DanceGame(song, DanceMove.LIFT, 0);
            double[] before = null;
            double[] stood = null;
            for (int t = 1; t <= song.ticks(); t++) {
                dance(game, t, DanceMove.LIFT, 0);
                double[] c = new double[CosyScene.CHANNELS];
                double[] legs = new double[CosyStand.LEGS];
                DanceScene.at((double) t / song.beat, game.move(), game.age(), game.end(), 7, 1.0, 0.9375, c, legs);
                for (int i = 0; i < c.length; i++) {
                    Check.that(Double.isFinite(c[i]), song + " " + t + ": a number for " + i);
                }
                for (int body : new int[] {CosyScene.ME, CosyScene.HEAD}) {
                    for (int i = 0; i < 3 && before != null; i++) {
                        Check.that(Math.abs(c[body + i] - before[body + i]) < 0.14, song + " " + t + ": a body jumps " + (c[body + i] - before[body + i]));
                    }
                }
                for (int leg = 0; leg < 4; leg++) {
                    Check.that(legs[leg * 6 + 2] > -0.03, song + " " + t + ": a foot under the floor, " + legs[leg * 6 + 2]);
                }
                Check.that(Math.abs(DanceScene.turning(song.beat, game.move(), game.age(), game.end())) < 9.0, song + ": they turn no faster than one can watch");
                before = c;
                stood = legs;
            }
            Check.that(stood != null, "danced");
        }
    }

    /** A knee points the way its body faces, whatever the move and however they turn in it: a leg never goes round its own way. */
    static void knees() {
        for (DanceMove move : DanceMove.values()) {
            double last = move == DanceMove.NONE ? 30 * 12 : end(move) + DanceMove.OUT;
            for (double age = 0.0; age <= last; age += 0.5) {
                double[] legs = new double[CosyStand.LEGS];
                double[] c = at(6.0 + age / 12.0, move, age, CosyTests.SIZES[0], legs);
                for (int leg = 0; leg < 4; leg++) {
                    int body = leg * 6 >= CosyStand.MINE ? CosyScene.ME : CosyScene.HEAD;
                    double[] o = new double[3];
                    double[] f = new double[3];
                    CosyScene.body(c, body, 0.0, 12.0, 0.0, o);
                    CosyScene.body(c, body, 0.0, 12.0, -1.0, f);
                    double faces = Math.hypot(f[0] - o[0], f[1] - o[1]);
                    double knee = Math.hypot(legs[leg * 6 + 3], legs[leg * 6 + 4]);
                    double same = ((f[0] - o[0]) * legs[leg * 6 + 3] + (f[1] - o[1]) * legs[leg * 6 + 4]) / faces / knee;
                    Check.that(same > 0.5, move + " at " + age + ": knee " + leg + " points " + Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, same)))) + " degrees off");
                }
            }
        }
    }

    /** The player's part at tick {@code t}, every move {@code off} ticks from its beat. */
    static void dance(DanceGame game, int t, DanceMove lead, int off) {
        while (game.at() < t) {
            game.tick();
        }
        if (game.next() < game.song.cues.size()) {
            DanceSong.Cue cue = game.song.cues.get(game.next());
            if (t == cue.beat() * game.song.beat + off) {
                Check.that(game.press(cue.move() == null ? lead : cue.move(), t), game.song + ": a move danced at " + t);
            }
        }
        if (game.holding() && game.age() >= game.end()) {
            Check.that(game.let(t), game.song + ": a move let go at " + t);
        }
    }

    static void songs() {
        for (DanceSong song : DanceSong.values()) {
            int last = -1;
            Check.that(!song.title.isEmpty() && song.ticks() > 40 * 20 && song.ticks() < 75 * 20, song + ": as long as a dance is, " + song.ticks() / 20 + " s");
            for (DanceSong.Note note : song.notes) {
                Check.that(note.key() >= 0 && note.key() <= 24 && note.tick() >= 0 && note.tick() < song.ticks() && note.loud() > 0.0F && note.loud() <= 1.0F, song + ": " + note);
                Check.that(note.pitch() >= 0.499F && note.pitch() <= 2.001F, song + ": a note the game can play");
            }
            boolean lead = false;
            Set<DanceMove> asked = new HashSet<>();
            for (DanceSong.Cue cue : song.cues) {
                Check.that(cue.beat() >= last, song + ": a move at beat " + cue.beat() + " before the last is over");
                Check.that(cue.beat() >= 6 && cue.beat() % 3 == 0, song + ": on the first beat of a measure, " + cue.beat());
                last = cue.beat() + cue.beats();
                lead |= cue.move() == null;
                asked.add(cue.move());
            }
            Check.that(last * song.beat <= song.finale() && last > 0, song + ": all is danced before the last dip");
            Check.that(lead && asked.contains(DanceMove.SWAY) && asked.contains(DanceMove.TWIRL) && asked.size() >= 5, song + ": the player leads once, and there is a bit of everything");
            Check.that(DanceMove.FINALE.beats <= DanceSong.LAST, song + ": time for a kiss");
        }
        for (int i = 1; i < DanceSong.values().length; i++) {
            Check.that(notesSorted(DanceSong.values()[i]) && notesSorted(DanceSong.values()[0]), "the notes come in their order");
        }
    }

    private static boolean notesSorted(DanceSong song) {
        for (int i = 1; i < song.notes.size(); i++) {
            if (song.notes.get(i).tick() < song.notes.get(i - 1).tick()) {
                return false;
            }
        }
        return true;
    }

    static DanceGame whole(DanceSong song, DanceMove favourite, DanceMove lead, int off, int slack) {
        DanceGame game = new DanceGame(song, favourite, slack);
        for (int t = 1; t <= song.ticks(); t++) {
            dance(game, t, lead, off);
        }
        return game;
    }

    static void game() {
        for (DanceSong song : DanceSong.values()) {
            DanceGame best = whole(song, DanceMove.DIP, DanceMove.DIP, 0, 0);
            Check.that(best.soFar() > 0.999 && best.grace() > 0.999 && best.best() == song.cues.size(), song + ": all just right fills every heart, " + best.soFar());
            Check.that(best.events().contains(DanceGame.Event.OVER) || best.at() == song.ticks(), song + ": it ends");
            DanceGame near = whole(song, DanceMove.DIP, DanceMove.SWAY, 5, 0);
            Check.that(near.soFar() > 0.4 && near.soFar() < DanceGame.GRAND, song + ": all of it a little late is a nice dance, not a grand one, " + near.soFar());
            DanceGame none = new DanceGame(song, DanceMove.DIP, 0);
            int missed = 0;
            boolean over = false;
            for (int t = 1; t <= song.ticks(); t++) {
                none.tick();
                for (DanceGame.Event e : none.events()) {
                    missed += e == DanceGame.Event.MISSED ? 1 : 0;
                    over |= e == DanceGame.Event.OVER;
                }
            }
            Check.that(missed == song.cues.size() && over && none.soFar() == 0.0, song + ": nothing danced, everything missed, and it still ends");
        }
        DanceGame game = new DanceGame(DanceSong.HARBOUR, DanceMove.CLOSE, 0);
        DanceSong.Cue first = DanceSong.HARBOUR.cues.get(0);
        int at = first.beat() * DanceSong.HARBOUR.beat;
        while (game.at() < at - 20) {
            game.tick();
        }
        Check.that(!game.press(first.move(), at - 20) && game.next() == 0, "far too soon is no move, and costs nothing");
        while (game.at() < at) {
            game.tick();
        }
        Check.that(!game.press(DanceMove.LIFT, at) && game.next() == 0, "the wrong key costs nothing either");
        Check.that(game.press(first.move(), at) && game.move() == first.move(), "the right one is danced");
        Check.that(!game.whisper(), "no whisper in the middle of it");
        for (double grace : new double[] {0.0, DanceGame.LOVELY, DanceGame.GRAND, 1.0}) {
            Check.that(!DanceHudView.verdict(grace).isEmpty(), "a word for " + grace);
        }
    }

    /** The same keys heard late, as over a slow line: worth what they were worth to the player, whatever the delay up to the slack. */
    static void late() {
        for (DanceSong song : DanceSong.values()) {
            for (int delay = 0; delay <= 10; delay += 2) {
                DanceGame mine = new DanceGame(song, DanceMove.LIFT, 0);
                DanceGame server = new DanceGame(song, DanceMove.LIFT, 12);
                TreeMap<Integer, Runnable> on = new TreeMap<>();
                for (int t = 1; t <= song.ticks(); t++) {
                    server.tick();
                    Runnable heard = on.remove(t);
                    if (heard != null) {
                        heard.run();
                    }
                    mine.tick();
                    if (mine.next() < song.cues.size() && mine.next() != 3) { // (the fourth is missed)
                        DanceSong.Cue cue = song.cues.get(mine.next());
                        int off = mine.next() % 3 * 2;
                        if (t == cue.beat() * song.beat + off) {
                            DanceMove move = cue.move() == null ? DanceMove.LIFT : cue.move();
                            int when = t;
                            mine.press(move, t);
                            String after = song + ": heard " + delay + " late";
                            on.put(t + delay + 1, () -> Check.that(server.press(move, when), after));
                        }
                    }
                    if (mine.holding() && mine.age() >= mine.end() - 3) {
                        int when = t;
                        mine.let(t);
                        on.put(t + delay + 1, () -> server.let(when));
                    }
                }
                Check.that(Math.abs(mine.soFar() - server.soFar()) < 1.0E-9 && mine.best() == server.best(), song + ", " + delay + " ticks late: " + mine.soFar() + " and " + server.soFar());
            }
        }
    }

    static void view() {
        double[] v = new double[4];
        for (DanceMove move : DanceMove.values()) {
            for (double k = 0.0; k <= 1.0; k += 0.25) {
                DanceView.at(500.0, 90.0, 400.0, move, k, 170.0, 90.0, v);
                Check.that(v[1] <= 65.0 && v[1] >= -12.0 && v[2] > 2.0 && v[2] < 5.0 && v[3] > 0.4 && v[3] < 1.6, move + ": the two of them in the picture");
            }
        }
    }

    static void lines() {
        HeartLines lines = DanceLines.get();
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            if (temper.speaker == SeaTalk.Speaker.CHILD) {
                Check.that(DanceMove.favourite(temper) == DanceMove.NONE, temper + ": a child dances this with nobody");
                continue;
            }
            Check.that(DanceMove.favourite(temper).key() >= 0, temper + ": has a favourite, and there is a key for it");
            for (String word : DanceLines.WORDS) {
                Set<String> heard = new HashSet<>();
                for (int roll = 0; roll < 80; roll++) {
                    String line = lines.pick(word, temper.name(), roll, "Hex", 0);
                    heard.add(line);
                    Check.that(!line.isEmpty() && line.length() <= 120 && !line.contains("{") && !line.contains("%"), "a line for " + word + ", " + temper + ": " + line);
                }
                Check.that(heard.size() >= 3, "more than two lines for " + word + ", " + temper);
            }
        }
    }

    /** Nothing else is done in the middle of a dance, nothing else moves either of them, and it ends well however it ends. */
    static void wiring() throws Exception {
        Check.that(CosyTests.source("network/PieceNetwork.java").contains("DanceServer.dancing("), "no power's key is heard");
        Check.that(CosyTests.source("client/BodyLock.java").contains("DanceFx.holds()"), "the body is the scene's");
        Check.that(CosyTests.source("client/dragon/DragonCamera.java").contains("DanceFx.camera("), "the camera is the scene's");
        for (String moves : new String[] {"server/RomanceActs.java", "fleet/DeckHome.java", "server/CosyServer.java", "server/CarryServer.java"}) {
            Check.that(CosyTests.source(moves).contains("DanceServer.dances("), moves + ": leaves the partner to the dance");
        }
        String server = CosyTests.source("server/DanceServer.java");
        Check.that(server.contains("PlayerLoggedOutEvent") && server.contains("ServerStoppingEvent") && server.contains("PlayerLoggedInEvent"), "powers come back however it ends");
        Check.that(List.of(SeaTalk.Choice.ROMANCE).contains(SeaTalk.Choice.DANCE), "it is on the romance page");
    }
}
