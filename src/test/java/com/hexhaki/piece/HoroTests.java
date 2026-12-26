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
import com.hexhaki.piece.horo.HoroArt;
import com.hexhaki.piece.horo.HoroSounds;
import com.hexhaki.piece.server.HoroMoves;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.function.DoubleConsumer;

/**
 * The Horo Horo no Mi: its clips stand upright and are its own, each beat on the tick the server lands it; a sound for each thing the ghosts
 * do, every one played; everything drawn is finite, light and gone when over; a ghost bends toward whom it is after, the same on both
 * sides, and never comes about; what clung to somebody gone goes on to the next; the giant swells before it goes off; a spirit back early
 * waits no longer for it.
 */
public final class HoroTests {
    private HoroTests() {
    }

    static int quads;
    static final FireMesh.Sink COUNTED = (xyz, argb) -> {
        quads++;
        for (double v : xyz) {
            if (Double.isNaN(v) || Double.isInfinite(v) || Math.abs(v) > 200.0) {
                throw new AssertionError("a corner at " + v);
            }
        }
    };

    static final String[] CLIPS = {"negative", "stream", "lower", "mini", "snap", "toku", "leave", "home", "network"};

    public static void main(String[] args) throws Exception {
        for (String clip : CLIPS) {
            Clips.upright("horo_" + clip, 1);
        }
        clips();
        sounds();
        light();
        faces();
        turns();
        moves();
        Check.done("HoroTests");
    }

    static String read(String name) throws Exception {
        return Files.readString(Path.of("src/main/java/com/hexhaki/piece/").resolve(name));
    }

    /** The body of the first method that begins with {@code from}. */
    static String method(String text, String from) {
        int a = text.indexOf(from);
        Check.that(a >= 0, "there is " + from);
        return text.substring(a, text.indexOf("\n    }\n", a));
    }

    /** Every clip its own, played by the moves and by nothing else. */
    static void clips() throws Exception {
        String moves = read("server/HoroMoves.java");
        for (String clip : CLIPS) {
            Check.that(moves.contains("\"horo_" + clip + "\""), "horo_" + clip + " is played");
            Check.that(com.hexhaki.piece.client.PieceHooks.fruitClip("horo_" + clip), "horo_" + clip + " is on the fruit's own layer");
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("animate\\(player, \"([a-z_0-9]+)\"\\)").matcher(moves);
        while (m.find()) {
            Check.that(m.group(1).startsWith("horo_"), m.group(1) + " is one of its own");
        }
    }

    static void sounds() throws Exception {
        String moves = read("server/HoroMoves.java");
        int names = 0;
        for (Field field : HoroSounds.class.getFields()) {
            if (field.getType() == String.class) {
                names++;
                Object event = field.get(null);
                Check.that(Arrays.stream(HoroSounds.EVENTS).anyMatch(e -> e[0].equals(event) && e.length > 1), field.getName() + " has clips");
                Check.that(moves.split("HoroSounds\\." + field.getName() + ",", -1).length == 2, field.getName() + " is played in one place");
            }
        }
        Check.that(names == HoroSounds.EVENTS.length, "every sound named: " + names);
    }

    static int drawn(Runnable drawing) {
        quads = 0;
        drawing.run();
        return quads;
    }

    /** Heavier than {@code most} or never seen: a fault; and nothing is left of it at {@code to}, nor there before it begins. */
    static void light(String name, int most, double to, boolean ends, DoubleConsumer at) {
        int heaviest = 0;
        for (double age = 0.0; age <= to; age += 0.5) {
            double a = age;
            heaviest = Math.max(heaviest, drawn(() -> at.accept(a)));
        }
        Check.that(heaviest > 12 && heaviest <= most, name + ": " + heaviest + " pieces at the most (of " + most + ")");
        if (ends) {
            Check.that(drawn(() -> at.accept(to + 0.6)) + drawn(() -> at.accept(-1.0)) == 0, name + ": gone when over, nothing before it begins");
        }
    }

    static void light() {
        FireMesh.quality = 1.0;
        light("a Negative Hollow by the face", 420, 60, false, a -> HoroArt.ghost(COUNTED, 0.3, -0.2, 2, 0, 0, 1, HoroMoves.GHOST_SIZE, HoroArt.NEGATIVE, 0, 0, a, 1, 3));
        light("a Negative Hollow far off", 260, 60, false, a -> HoroArt.ghost(COUNTED, 0.3, -0.2, 24, 0, 0, -1, HoroMoves.GHOST_SIZE, HoroArt.NEGATIVE, 0, 0, a, 1, 3));
        light("a Mini Hollow clinging", 280, 60, false, a -> HoroArt.ghost(COUNTED, 0.3, -0.2, 5, 0, 0, -1, HoroMoves.MINI_SIZE, HoroArt.MINI, 1, 0, a, 1, 3));
        light("the Toku Hollow", 620, 60, false, a -> HoroArt.ghost(COUNTED, 0, 0.4, 5, 0, 0, -1, HoroMoves.TOKU_SIZE, HoroArt.TOKU, 0.35, a / 60, a, 1, 3));
        light("somebody passed through", 320, HoroArt.PASS_LIFE, true, a -> HoroArt.pass(COUNTED, 0, -0.5, 6, 0, 0, 1, 1.0, a, 3));
        light("a little ghost bursting", 950, HoroArt.POP_LIFE, true, a -> HoroArt.pop(COUNTED, 0, -0.5, 6, 1.0, a, 3));
        light("the giant going off", 4000, HoroArt.BOOM_LIFE, true, a -> HoroArt.boom(COUNTED, 0, 0, 12, HoroMoves.TOKU_RADIUS * 0.72, a, 3));
        light("a spirit leaving", 420, HoroArt.LEAVE_LIFE, true, a -> HoroArt.leave(COUNTED, 0, -0.6, 4, a, 3));
        light("a spirit home", 500, HoroArt.POP_LIFE, true, a -> HoroArt.home(COUNTED, 0, -0.6, 4, a, 3));
        light("the watchers' first look", 500, HoroArt.SENSE_LIFE, true, a -> HoroArt.sense(COUNTED, 0, -0.6, 0.2, 22, a, 3));
        light("despair over somebody", 400, 60, false, a -> HoroArt.gloom(COUNTED, 0, 0.2, 5, 0.6, 1.8, a, 0.5));
        Check.that(drawn(() -> HoroArt.gloom(COUNTED, 0, 0.2, 5, 0.6, 1.8, 80, 0.0)) == 0, "despair lifts");
        light("the thread to the body", 60, 60, false, a -> HoroArt.cord(COUNTED, 4, -1, 12, 0, 1, 3, a, 1, 3));
        double[] path = new double[27];
        for (int k = 0; k < 9; k++) {
            path[k * 3 + 2] = 6 - 0.6 * k;
        }
        light("the mist behind a ghost", 330, 60, false, a -> HoroArt.mist(COUNTED, path, 9, HoroMoves.GHOST_SIZE, a, 1, 3));
    }

    /** A ghost's face is drawn to whoever it looks at, not to whoever stands behind it; one right at the eye is not there. */
    static void faces() {
        for (int kind : new int[] {HoroArt.NEGATIVE, HoroArt.MINI, HoroArt.TOKU}) {
            int k = kind;
            int front = drawn(() -> HoroArt.ghost(COUNTED, 0, 0, 4, 0, 0, -1, 1, k, 0.5, 0, 9, 1, 3));
            int back = drawn(() -> HoroArt.ghost(COUNTED, 0, 0, 4, 0, 0, 1, 1, k, 0.5, 0, 9, 1, 3));
            Check.that(front > back + 20, "a face is seen from in front (" + front + " and " + back + " pieces)");
            Check.that(drawn(() -> HoroArt.ghost(COUNTED, 0, 0, 0.1, 0, 0, 1, 1, k, 0.5, 0, 9, 1, 3)) == 0, "nobody looks out through a face");
        }
    }

    /** A ghost bends toward whom it is after, keeps its pace, reaches somebody well off its line, and never comes about for a second pass. */
    static void turns() {
        double[] step = {0, 0, HoroMoves.GHOST_SPEED};
        double[] at = {0, 0, 0};
        double least = 100.0;
        for (int k = 0; k < HoroMoves.GHOST_FLIGHT; k++) {
            double[] was = step.clone();
            HoroArt.turn(step, 3.0 - at[0], 0.5 - at[1], 12.0 - at[2], HoroMoves.GHOST_TURN);
            double pace = Math.sqrt(step[0] * step[0] + step[1] * step[1] + step[2] * step[2]);
            Check.near(pace, HoroMoves.GHOST_SPEED, 1.0E-9, "it keeps its pace");
            double dot = (step[0] * was[0] + step[1] * was[1] + step[2] * was[2]) / pace / HoroMoves.GHOST_SPEED;
            Check.that(Math.acos(Math.min(1.0, dot)) <= HoroMoves.GHOST_TURN + 1.0E-6, "no sharper than it can turn");
            for (int a = 0; a < 3; a++) {
                at[a] += step[a];
            }
            least = Math.min(least, Math.sqrt(Math.pow(3.0 - at[0], 2) + Math.pow(0.5 - at[1], 2) + Math.pow(12.0 - at[2], 2)));
        }
        Check.that(least < 0.7, "somebody three blocks off its line is reached (" + least + ")");
        Check.that(at[2] > 20.0 && step[2] > 0.0, "gone through, it goes on");
        double[] past = {0, 0, 1};
        HoroArt.turn(past, 1, 0, -5, 0.5);
        Check.that(past[0] == 0.0 && past[2] == 1.0, "it does not come about");
        HoroArt.turn(past, 0, 0, 0, 0.5);
        Check.that(past[2] == 1.0, "nor stumble over whom it is in");
    }

    static void moves() throws Exception {
        String moves = read("server/HoroMoves.java");
        String client = read("client/horo/HoroFx.java");
        // both sides bend a ghost by the one rule
        Check.that(method(moves, "static Vec3 bent(").contains("HoroArt.turn(") && client.contains("HoroArt.turn(this.step"), "one rule for both sides");
        Check.that(client.contains("HoroMoves.GHOST_TURN") && client.contains("HoroMoves.TOKU_TURN"), "and one sharpness");
        // the little ones go on to the next one, burst one after another, and are not lost with their user
        String little = method(moves, "static void minisTick(");
        Check.that(little.contains("PikaMoves.foes(player, left, MINI_ON)") && little.contains("clings(player, m, left"), "what clung to somebody gone goes on to the next");
        String burst = method(moves, "static void burstMinis(");
        Check.that(burst.contains("MINI_EVERY * k") && burst.contains("here ? 0 : 1") && burst.contains("s.minis.clear()"), "they burst one after another, once");
        // the giant: touched, told or out of time, it swells first, and goes off once
        String drift = method(moves, "static void tokuTick(");
        Check.that(drift.contains("swell(player, t, now, TOKU_FUSE)") && drift.indexOf("t.off >= 0") < drift.indexOf("bent("), "it stops and swells before it goes off");
        Check.that(method(moves, "static void toku(").contains("Hulls.clip("), "never set down inside a wall");
        Check.that(method(moves, "static void swell(").contains("t.off >= 0 && t.off <= now + ticks"), "told again, it is not put off");
        // the spirit: its rest is counted from the return
        String end = method(moves, "static void astralEnd(");
        Check.that(end.contains("MoveRests.brief(player, HoroKit.ASTRAL") && end.contains("ProgressConfig.get().cooldowns"), "back early, it waits no longer");
        Check.that(HoroMoves.DESPAIR_TICKS > HoroMoves.DOWN_TICKS, "gloom outlasts the fall");
        Check.that(HoroMoves.TOKU_BLOWN <= 12, "the giant leaves the hands within the clip");
    }
}
