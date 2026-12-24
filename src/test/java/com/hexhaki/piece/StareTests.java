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
import com.hexhaki.piece.cosy.StareScene;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.stare.StareGame;
import com.hexhaki.piece.stare.StareLines;
import com.hexhaki.piece.stare.StareMoment;
import com.hexhaki.piece.stare.StareTrick;
import com.hexhaki.piece.ui.StareHudView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * The staring contest (stare/): the same is played on both sides from the same; whoever pays attention wins, whoever does nothing loses;
 * every match comes to its end, whatever is pressed; the prizes; both bodies are always somewhere; everybody has something to say.
 */
public final class StareTests {
    private StareTests() {
    }

    public static void main(String[] args) throws Exception {
        tricks();
        same();
        fair();
        anything();
        prizes();
        scene();
        lines();
        wiring();
        Check.done("StareTests");
    }

    private static List<SeaTalk.Temper> tempers() {
        List<SeaTalk.Temper> all = new ArrayList<>();
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            if (temper.speaker != SeaTalk.Speaker.CHILD) {
                all.add(temper);
            }
        }
        return all;
    }

    static void tricks() {
        for (SeaTalk.Temper temper : tempers()) {
            StareTrick soft = StareTrick.soft(temper);
            StareTrick strong = StareTrick.strong(temper);
            Check.that(soft != strong && soft.key() >= 3 && soft.key() <= 5 && strong.key() >= 3 && strong.key() <= 5, temper + ": one weakness, one strength");
            Check.that(StareTrick.own(temper).theirs(), temper + ": a favourite trick of their own");
        }
        for (StareTrick trick : StareTrick.values()) {
            Check.that(trick == StareTrick.NONE || StareTrick.key(trick.key()) == trick, trick + ": found again by its key");
            Check.that(StareTrick.byOrdinal(trick.ordinal()) == trick, trick + ": as sent");
        }
        Check.that(StareTrick.byOrdinal(-1) != null && StareTrick.byOrdinal(99) != null && StareGame.Phase.byOrdinal(99) != null && StareGame.Prize.byOrdinal(-4) != null, "nonsense from afar is something all the same");
    }

    /** Two games fed the same end the same, tick for tick, whatever else happens in between. */
    static void same() {
        for (int i = 0; i < 60; i++) {
            SeaTalk.Temper temper = tempers().get(i % tempers().size());
            StareGame a = new StareGame(temper, 77L * i);
            StareGame b = new StareGame(temper, 77L * i);
            Random random = new Random(i);
            for (int t = 0; t < 3_000 && a.phase() != StareGame.Phase.OVER; t++) {
                byte off = (byte) Math.min(StareGame.FAR, random.nextInt(70));
                byte key = (byte) (random.nextInt(25) == 0 ? random.nextInt(6) : -1);
                a.tick(off, key);
                a.moment(new StareMoment()); // (looking changes nothing)
                b.tick(off, key);
                Check.that(a.phase() == b.phase() && a.since() == b.since() && a.wins() == b.wins() && a.theirWins() == b.theirWins() && a.theirs() == b.theirs()
                    && a.events().equals(b.events()) && a.ready() == b.ready(), "the same on both sides");
            }
        }
    }

    /** How a player plays a match: 0 nothing at all and the look wandering off, 1 with care, 2 as it comes. */
    private static boolean wins(SeaTalk.Temper temper, long seed, int how) {
        StareGame game = new StareGame(temper, seed);
        Random random = new Random(seed * 31 + 7);
        int own = 3;
        for (int t = 0; t < 12_000; t++) {
            if (game.phase() == StareGame.Phase.CHOOSE) {
                return true;
            }
            if (game.phase() == StareGame.Phase.PRIZE) {
                return false;
            }
            StareMoment m = game.moment(new StareMoment());
            int key = -1;
            if (how > 0 && game.phase() == StareGame.Phase.STARE) {
                int late = how == 1 ? 9 : 24;
                if (m.theirs != StareTrick.NONE && m.answer == 0) {
                    if (m.theirsAge == late) {
                        key = how == 2 && random.nextInt(7) == 0 ? random.nextInt(3) : m.theirs.key();
                    }
                } else if (game.ready() >= 1.0 && (how == 1 || random.nextInt(50) == 0)) {
                    key = own;
                    own = 3 + (own - 2) % 3;
                }
            }
            int off = how == 0 ? (int) (m.since * 0.6) : (int) ((how == 1 ? 10 : 35) + random.nextGaussian() * 20.0);
            game.tick(Math.max(0, Math.min(StareGame.FAR, off)), key);
        }
        throw new AssertionError("a match that never ends: " + temper);
    }

    static void fair() {
        int[] won = new int[3];
        int played = 0;
        for (SeaTalk.Temper temper : tempers()) {
            for (int i = 0; i < 60; i++) {
                played++;
                for (int how = 0; how < 3; how++) {
                    won[how] += wins(temper, i * 7919L + temper.ordinal(), how) ? 1 : 0;
                }
            }
        }
        Check.that(won[0] == 0, "nobody wins by looking away: " + won[0]);
        Check.that(won[1] > played * 0.85, "care wins: " + won[1] + " of " + played);
        Check.that(won[2] > played * 0.12 && won[2] < won[1], "and one who plays as it comes wins now and then: " + won[2] + " of " + played);
    }

    static void anything() {
        for (int i = 0; i < 80; i++) {
            Random random = new Random(900 + i);
            StareGame game = new StareGame(tempers().get(i % tempers().size()), i);
            int t = 0;
            for (; t < 40_000 && game.phase() != StareGame.Phase.OVER; t++) {
                int before = game.at();
                game.tick(random.nextInt(StareGame.FAR + 1), i % 4 == 0 ? -1 : random.nextInt(9) - 2);
                Check.that(game.at() == before + 1 || game.phase() == StareGame.Phase.OVER, "a tick is a tick");
                Check.that(game.wins() <= StareGame.ROUNDS && game.theirWins() <= StareGame.ROUNDS, "the best of three");
                Check.that(game.ready() >= 0.0 && game.ready() <= 1.0, "how ready one is");
            }
            Check.that(i % 4 == 0 ? game.phase() == StareGame.Phase.OVER : t > 0, "left alone, it ends by itself");
        }
        StareGame game = new StareGame(SeaTalk.Temper.KIND, 5L);
        for (int t = 0; t < 100; t++) {
            game.tick(0, -1);
        }
        game.tick(0, StareGame.STOP);
        Check.that(game.phase() == StareGame.Phase.OVER && game.events().contains(StareGame.Event.LEFT), "the player may give in at any time");
    }

    static void prizes() {
        for (StareGame.Prize prize : StareGame.Prize.values()) {
            int key = 0;
            while (StareGame.Prize.byOrdinal(key) != prize) {
                key++;
            }
            StareGame game = null;
            for (long seed = 0; seed < 400 && game == null; seed++) {
                StareGame g = new StareGame(SeaTalk.Temper.EASY, seed);
                for (int t = 0; t < 9_000 && g.phase() != StareGame.Phase.CHOOSE && g.phase() != StareGame.Phase.PRIZE; t++) {
                    StareMoment m = g.moment(new StareMoment());
                    boolean tried = m.theirs != StareTrick.NONE && m.answer == 0;
                    g.tick(5, tried ? m.theirsAge == 9 ? m.theirs.key() : -1 : g.ready() >= 1.0 ? 3 + t % 3 : -1);
                }
                game = g.phase() == StareGame.Phase.CHOOSE ? g : null;
            }
            Check.that(game != null, "a match won");
            game.tick(0, 5);
            Check.that(game.phase() == StareGame.Phase.CHOOSE, "no such prize");
            game.tick(0, key);
            Check.that(game.phase() == StareGame.Phase.PRIZE && game.prize() == prize && game.events().contains(StareGame.Event.PRIZE), prize + ": as chosen");
            int waits = 0;
            while (game.phase() == StareGame.Phase.PRIZE && waits++ < 400) {
                game.tick(0, -1);
            }
            Check.that(game.phase() == StareGame.Phase.AGAIN && game.matches() == 1, prize + ": and then, another?");
            game.tick(0, 0);
            Check.that(game.phase() == StareGame.Phase.READY && game.wins() == 0 && game.theirWins() == 0, "another, from nothing to nothing");
        }
    }

    /** Through whole matches both bodies stay where they sit, nothing of them jumps, and nothing is out of reach of a number. */
    static void scene() {
        double[] c = new double[CosyScene.CHANNELS];
        double[] legs = new double[CosyStand.LEGS];
        double[] was = new double[CosyScene.CHANNELS];
        for (SeaTalk.Temper temper : tempers()) {
            StareGame game = new StareGame(temper, temper.ordinal() * 5L);
            Random random = new Random(temper.ordinal());
            StareMoment m = new StareMoment();
            boolean first = true;
            for (int t = 0; t < 2_600 && game.phase() != StareGame.Phase.OVER; t++) {
                int key = random.nextInt(30) == 0 ? random.nextInt(6) : -1;
                game.tick(20, key);
                game.moment(m);
                for (int step = 0; step < 2; step++) {
                    double partial = step * 0.5;
                    StareScene.at(t + partial, m, partial, 77, 1.0, 1.0, c, legs);
                    for (int i = 0; i < CosyScene.CHANNELS; i++) {
                        Check.that(Double.isFinite(c[i]) && Math.abs(c[i]) < 400.0, temper + ": channel " + i + " at " + t);
                    }
                    for (double leg : legs) {
                        Check.that(Double.isFinite(leg), temper + ": the legs at " + t);
                    }
                    if (!first) {
                        double moved = Math.hypot(Math.hypot(c[CosyScene.HEAD] - was[CosyScene.HEAD], c[CosyScene.HEAD + 1] - was[CosyScene.HEAD + 1]), c[CosyScene.HEAD + 2] - was[CosyScene.HEAD + 2]);
                        Check.that(moved < 0.2, temper + ": their head does not jump (" + moved + " at " + t + ", " + m.phase + ")");
                    }
                    first = false;
                    System.arraycopy(c, 0, was, 0, was.length);
                    double lids = StareScene.lids(m, partial, t);
                    double wide = StareScene.view(m, partial);
                    Check.that(lids >= 0.0 && lids <= 1.0 && wide >= 40.0 && wide <= 70.0 && Math.abs(StareScene.roll(m, partial, t)) < 25.0, temper + ": the player's own eyes at " + t);
                }
            }
        }
        for (StareGame.Event what : StareGame.Event.values()) {
            Check.that(StareHudView.pop(what) != null, "something, or nothing, on the screen for " + what);
        }
    }

    static void lines() {
        HeartLines lines = StareLines.get();
        for (SeaTalk.Temper temper : tempers()) {
            for (String word : StareLines.WORDS) {
                Set<String> heard = new HashSet<>();
                for (int roll = 0; roll < 80; roll++) {
                    String line = lines.pick(word, temper.name(), roll, "Hex", 0).replace("{score}", "12 to 11");
                    heard.add(line);
                    Check.that(!line.isEmpty() && line.length() <= 118 && !line.contains("{"), "a line for " + word + ", " + temper + ": " + line);
                }
                Check.that(heard.size() >= 3, "more than two lines for " + word + ", " + temper);
            }
        }
    }

    static void wiring() throws Exception {
        Check.that(List.of(SeaTalk.Choice.ROMANCE).contains(SeaTalk.Choice.STARE), "it is on the romance page");
        String server = CosyTests.source("server/StareServer.java");
        for (String word : StareLines.WORDS) {
            boolean trick = word.equals("breeze") || word.equals("funny") || word.equals("sweet");
            Check.that(trick || server.contains("\"" + word + "\""), "said at some time: " + word);
        }
        Check.that(server.contains("Powers.set(player, true)") && server.contains("free(player)") && server.contains("PlayerLoggedOutEvent") && server.contains("ServerStoppingEvent"),
            "no powers in it, and all of them back after it");
        for (String other : new String[] {"DanceServer", "StarServer", "CosyServer", "CarryServer", "RomanceActs"}) {
            Check.that(CosyTests.source("server/" + other + ".java").contains("StareServer.staring(player)"), other + ": not in the middle of a staring contest");
        }
        Check.that(CosyTests.source("network/PieceNetwork.java").contains("StareServer.staring(") && CosyTests.source("client/BodyLock.java").contains("StareFx.holds()")
            && CosyTests.source("client/ChatLift.java").contains("StareFx.holds()") && CosyTests.source("fleet/DeckHome.java").contains("StareServer.stares(mob)"),
            "no power is heard, the body is the scene's, the chat is above it, nobody walks off");
        String client = CosyTests.source("client/cosy/StareFx.java");
        int begins = client.indexOf("private static void begins(");
        Check.that(begins > 0 && !client.substring(begins, client.indexOf("\n    }", begins)).contains("HUD.said"), "the first word, there before the first tick, is not wiped");
        Check.that(client.contains("inside() ? (int) Math.min(StareGame.FAR") && client.split("back\\(", -1).length == 5, "fair from beside them too, and the view chosen before comes back");
        Check.that(client.contains("game.phase() == StareGame.Phase.OVER) {\n            PieceNetwork.toServer("), "the server hears of the last tick at once");
    }
}
