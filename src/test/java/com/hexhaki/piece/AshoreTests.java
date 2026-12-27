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

import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.family.Stroll;
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.npc.ShipLines;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.VaultPlan;
import com.hexhaki.piece.vault.Hints;
import com.hexhaki.piece.vault.Trials;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/** A player's family ashore with them (family/Stroll, server/Ashore), what they say (talk/ashore.txt), and their hints in a vault (vault/Hints). */
public final class AshoreTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final List<String> MOMENTS = List.of("along", "wait", "everyone", "home", "rest", "relic", "trial", "guardian", "felled");

    private AshoreTests() {
    }

    public static void main(String[] args) throws Exception {
        lines();
        places();
        runs();
        walk();
        behind();
        hints();
        talk();
        wired();
        Check.done("AshoreTests");
    }

    /** Everybody has something to say of every kind of place there is, and of every moment; no line twice. */
    private static void lines() throws Exception {
        ShipLines lines;
        try (var in = Files.newInputStream(Path.of("src/main/resources" + ShipLines.ASHORE))) {
            lines = ShipLines.read(in);
        }
        Set<String> words = new HashSet<>(MOMENTS);
        for (Find f : Find.values()) {
            words.add(f.key());
        }
        Set<String> tempers = new HashSet<>();
        for (SeaTalk.Temper t : SeaTalk.Temper.values()) {
            tempers.add(t.name().toLowerCase(Locale.ROOT));
        }
        Set<String> seen = new HashSet<>();
        for (ShipLines.Line line : lines.lines()) {
            Check.that(List.of("partner", "child", "grown").contains(line.who()) && words.contains(line.word()) && tempers.containsAll(line.tempers()), "known: " + line);
            Check.that(seen.add(line.text()), "no line twice: " + line.text());
            Check.that(!line.text().replace("{player}", "").contains("{") && line.text().length() <= 110, "short, and nothing left unfilled: " + line.text());
        }
        for (String word : words) {
            Check.that(lines.find("partner", word, "none").size() >= 2 && lines.find("child", word, "none").size() >= 2 && !lines.find("grown", word, "none").isEmpty(),
                "each of them has a word for " + word);
        }
        Check.that(lines.pick("child", "guardian", "none", 1, "Dad").contains("Dad") && lines.pick("child", "nothing", "none", 1, "Dad").isEmpty(), "their player by name");
    }

    /** Nobody ever has the place of another, or the player's, however they walk or stand. */
    private static void places() {
        Random r = new Random(4L);
        for (int k = 0; k < 4000; k++) {
            int grown = r.nextInt(4);
            int small = r.nextInt(6);
            double front = r.nextDouble() * 720.0 - 360.0;
            long now = r.nextInt(1 << 20);
            double vx = r.nextDouble() * 0.4 - 0.2;
            double vz = r.nextDouble() * 0.4 - 0.2;
            List<double[]> walks = new ArrayList<>();
            List<double[]> stands = new ArrayList<>();
            for (int i = 0; i < grown + small; i++) {
                boolean child = i >= grown;
                Stroll.Pace pace = !child ? Stroll.Pace.GROWN : r.nextBoolean() ? Stroll.Pace.CHILD : Stroll.Pace.TODDLER;
                walks.add(Stroll.walks(10.0, -4.0, vx, vz, front, pace, child ? i - grown : i, child && r.nextInt(3) == 0));
                stands.add(Stroll.stands(10.0, -4.0, front, pace, i, grown + small, 1000 + i * 17, now));
            }
            walks.add(new double[] {10.0 + vx * 9.0, -4.0 + vz * 9.0});
            stands.add(new double[] {10.0, -4.0});
            for (List<double[]> all : List.of(walks, stands)) {
                for (int i = 0; i < all.size(); i++) {
                    for (int j = 0; j < i; j++) {
                        Check.that(Math.hypot(all.get(i)[0] - all.get(j)[0], all.get(i)[1] - all.get(j)[1]) > Stroll.APART, "everyone a place of their own: " + grown + " and "
                            + small + " small, " + (all == walks ? "walking" : "standing"));
                    }
                    Check.that(Math.hypot(all.get(i)[0] - 10.0, all.get(i)[1] + 4.0) < 13.0, "and near the player");
                }
            }
        }
    }

    /** A child runs ahead now and then, and lets the others catch up; the way they face turns by and by. */
    private static void runs() {
        for (int id = 1; id < 60; id++) {
            int run = 0;
            int waits = 0;
            for (long now = 0; now < 24000; now++) {
                run += Stroll.runs(id, now) ? 1 : 0;
                waits += Stroll.lets(id, now, 3.0) ? 1 : 0;
                Check.that(!(Stroll.runs(id, now) && Stroll.lets(id, now, 3.0)), "it runs or it waits");
                Check.that(!Stroll.lets(id, now, 0.0), "nobody waits for those who are there");
            }
            Check.that(run > 700 && run < 5000 && waits > 0, "now and then: " + run);
        }
        double front = 0.0;
        for (int t = 0; t < 40; t++) {
            double next = Stroll.front(front, -0.2, 0.0);
            Check.that(Math.abs(Math.IEEEremainder(next - front, 360.0)) <= 5.0 + 1.0e-9, "no jump round");
            front = next;
        }
        Check.that(Math.abs(front - 90.0) < 1.0e-6, "west is where they go: " + front);
        Check.that(Stroll.front(33.0, 0.01, 0.01) == 33.0, "a step on the spot turns nobody");
    }

    /** Four of them with a player who strolls, turns, runs and stands, each as fast as the game lets them: beside the player all the way. */
    private static void walk() {
        double[] speeds = {CivilianRules.SPEED, Child.SPEED, Child.SPEED, Child.SPEED};
        Stroll.Pace[] paces = {Stroll.Pace.GROWN, Stroll.Pace.GROWN, Stroll.Pace.CHILD, Stroll.Pace.TODDLER};
        int[] place = {0, 1, 0, 1};
        for (int seed = 0; seed < 40; seed++) {
            Random r = new Random(seed);
            double[][] at = {{2, 0}, {-2, 0}, {0, -2}, {1, -3}};
            double[][] to = new double[4][];
            double[] haste = new double[4];
            long[] next = new long[4];
            double px = 0.0;
            double pz = 0.0;
            double vx = 0.0;
            double vz = 0.0;
            double front = 0.0;
            double yaw = 0.0;
            double sum = 0.0;
            int n = 0;
            for (int t = 0; t < 1600; t++) {
                double speed = t < 700 ? 0.2158 : t < 1100 ? 0.2806 : 0.0;
                yaw += t % 200 < 40 ? r.nextDouble() * 4.0 - 1.0 : 0.0;
                double a = Math.toRadians(yaw);
                double dx = -Math.sin(a) * speed;
                double dz = Math.cos(a) * speed;
                px += dx;
                pz += dz;
                vx += (dx - vx) * 0.25;
                vz += (dz - vz) * 0.25;
                front = Stroll.front(front, vx, vz);
                boolean walking = t < 1100 + Stroll.STANDS;
                for (int i = 0; i < 4; i++) {
                    int id = 300 + seed * 11 + i;
                    double[] spot = walking ? Stroll.walks(px, pz, vx, vz, front, paces[i], place[i], Stroll.runs(id, t) && speed > 0.0) : Stroll.stands(px, pz, front, paces[i], i, 4, id, t);
                    double off = Math.hypot(spot[0] - at[i][0], spot[1] - at[i][1]);
                    if (t >= next[i]) {
                        to[i] = spot;
                        haste[i] = Stroll.haste(off, Math.hypot(vx, vz));
                        next[i] = t + Stroll.searches(off, walking);
                    }
                    double step = speeds[i] * haste[i] * speeds[i] * haste[i] * 0.98 / 0.454; // (what the game makes of a body's speed on plain ground)
                    double gx = to[i][0] - at[i][0];
                    double gz = to[i][1] - at[i][1];
                    double l = Math.hypot(gx, gz);
                    if (l > 0.05) {
                        at[i][0] += gx / l * Math.min(l, step);
                        at[i][1] += gz / l * Math.min(l, step);
                    }
                    double away = Math.hypot(at[i][0] - px, at[i][1] - pz);
                    Check.that(away < (paces[i] == Stroll.Pace.CHILD ? 13.0 : 7.5), "never left behind: " + i + " is " + away + " away at " + t + ", walk " + seed);
                    if (paces[i] == Stroll.Pace.GROWN && t > 100 && t < 700) {
                        sum += away;
                        n++;
                    }
                }
            }
            Check.that(sum / n < 3.0, "beside the player, not after them: " + sum / n);
        }
    }

    private static void behind() {
        Check.that(Stroll.unseen(0.0, 1.0, 0.0, -5.0) && !Stroll.unseen(0.0, 1.0, 0.0, 5.0) && !Stroll.unseen(0.0, 1.0, 5.0, 5.0), "behind the back is out of sight");
        Check.that(!Stroll.brought(10.0, true) && Stroll.brought(20.0, true) && !Stroll.brought(20.0, false) && Stroll.brought(40.0, false), "brought up unseen, or when they are lost");
    }

    /** Whoever does what the hints say has every trial done, and every hint is a step nearer. */
    private static void hints() {
        for (long seed = 0; seed < 60; seed++) {
            for (VaultPlan.Trial trial : VaultPlan.Trial.values()) {
                int[] state = Trials.start(trial, seed);
                Trials.Did did = Trials.Did.NOTHING;
                for (int k = 0; k < 80 && did != Trials.Did.DONE; k++) {
                    int left = Hints.left(trial, seed, state);
                    Hints.Hint what = Hints.of(trial, seed, state, false);
                    Hints.Hint how = Hints.of(trial, seed, state, true);
                    Check.that(left > 0 && what != null && what.at() == null && how != null, trial + " is not done yet");
                    for (String words : new String[] {what.words(), how.words()}) {
                        Check.that(words.length() < 100 && words.endsWith(".") && Character.isUpperCase(words.charAt(0)) && !words.contains("null"), "one short sentence: " + words);
                    }
                    int thing = thing(trial, seed, state, how);
                    did = switch (trial) {
                        case KINGS -> Trials.Kings.turn(state, seed, thing);
                        case BELLS -> Trials.Bells.ring(state, seed, thing);
                        case STONES -> Trials.Stones.step(state, seed, thing);
                        case FIRES -> Trials.Fires.touch(state, thing);
                        default -> Trials.Mirrors.of(seed).turn(state, thing);
                    };
                    Check.that(did != Trials.Did.WRONG && did != Trials.Did.NOTHING, "a hint is never wrong: " + trial + ", " + how.words());
                    int now = Hints.left(trial, seed, state);
                    Check.that(trial == VaultPlan.Trial.KINGS ? now <= left : now == left - 1, trial + " is a step nearer: " + left + " to " + now);
                }
                Check.that(did == Trials.Did.DONE && Hints.left(trial, seed, state) == 0 && Hints.of(trial, seed, state, true) == null, trial + " done by the hints alone");
            }
        }
    }

    /** What the hint points at, or, for the first bell of a round, the first it names. */
    private static int thing(VaultPlan.Trial trial, long seed, int[] state, Hints.Hint hint) {
        List<int[]> all = new ArrayList<>();
        switch (trial) {
            case KINGS -> all.addAll(List.of(Trials.Kings.AT));
            case BELLS -> all.addAll(List.of(Trials.Bells.AT));
            case STONES -> {
                for (int p = 0; p < Trials.Stones.COLUMNS * Trials.Stones.ROWS; p++) {
                    all.add(new int[] {Trials.Stones.corner(p)[0] + 1, Trials.Stones.corner(p)[1] - 1});
                }
            }
            case FIRES -> {
                for (int i = 0; i < 9; i++) {
                    all.add(Trials.Fires.at(i));
                }
            }
            default -> {
                for (int node : Trials.Mirrors.of(seed).mirrors) {
                    all.add(Trials.Mirrors.at(node % Trials.Mirrors.N, node / Trials.Mirrors.N));
                }
            }
        }
        if (hint.at() == null) {
            Check.that(trial == VaultPlan.Trial.BELLS && state[1] == 0, "only a melody has nothing to point at");
            String named = hint.words().substring(hint.words().indexOf(": ") + 2).split("[,.]")[0];
            return List.of("far left", "near left", "near right", "far right").indexOf(named);
        }
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i)[0] == hint.at()[0] && all.get(i)[1] == hint.at()[1]) {
                return i;
            }
        }
        throw new AssertionError("nothing stands where " + trial + "'s hint points");
    }

    /** All of them asked at once, where there are others to ask. */
    private static void talk() {
        SeaTalk.Context come = with(SeaTalk.Context.COME);
        SeaTalk.Context wait = with(SeaTalk.Context.WAIT);
        Check.that(SeaTalk.choices(come).contains(SeaTalk.Choice.ALL_COME) && !SeaTalk.choices(come).contains(SeaTalk.Choice.ALL_WAIT), "everyone along");
        Check.that(SeaTalk.choices(wait).contains(SeaTalk.Choice.ALL_WAIT) && !SeaTalk.choices(wait).contains(SeaTalk.Choice.ALL_COME), "everyone waits");
        Check.that(!SeaTalk.choices(with(0)).contains(SeaTalk.Choice.ALL_COME) && !SeaTalk.choices(with(0)).contains(SeaTalk.Choice.ALL_WAIT), "nobody else to ask");
        Check.that(SeaTalk.answer(come, SeaTalk.Choice.ALL_COME).effect() == SeaTalk.Effect.ALL_COME && SeaTalk.answer(wait, SeaTalk.Choice.ALL_WAIT).effect() == SeaTalk.Effect.ALL_WAIT
            && SeaTalk.answer(wait, SeaTalk.Choice.ALL_COME).effect() == SeaTalk.Effect.NONE && SeaTalk.answer(with(0), SeaTalk.Choice.ALL_WAIT).effect() == SeaTalk.Effect.NONE,
            "each does what it says, where it was offered");
    }

    private static SeaTalk.Context with(int home) {
        return new SeaTalk.Context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.KIND, 0, true, "Mira", 7, SeaTalk.Trade.FARMER, Faction.PIRATE, 90, false, true,
            false, true, 0, false, false, true, new SeaTalk.Family(true, 2, false, true, -1.0, true, null), Standing.NONE, home);
    }

    private static void wired() throws Exception {
        String civilian = Files.readString(SRC.resolve("npc/Civilian.java"));
        String child = Files.readString(SRC.resolve("npc/Child.java"));
        for (String body : new String[] {civilian, child}) {
            Check.that(body.indexOf("Ashore.shelters") > 0 && body.indexOf("Ashore.shelters") < body.indexOf("Bonds.drives"), "out of the guardian's hall before anything else there is to fear");
            Check.that(body.contains("if (!com.hexhaki.piece.server.Ashore.walks(") && body.contains("Heels.step("), "the walk ashore, the old way aboard");
        }
        String ashore = Files.readString(SRC.resolve("server/Ashore.java"));
        Check.that(ashore.contains("Minds.take(MindBudget.Cost.PATH, now)") && ashore.contains("WorldMemory.of(new HashMap<>())"), "every search is paid for, and nothing outlives its world");
        Check.that(ashore.contains("double y = floor(level, spot[0], party.ground, spot[1]);") && ashore.contains("if (Double.isNaN(y))"), "nobody is sent where there is nothing to stand on");
        Check.that(Files.readString(SRC.resolve("npc/SeaFighter.java")).contains("FamilyServer.partnerOf(this).equals(this.leader) && com.hexhaki.piece.server.Ashore.walks("), "a partner who sails walks with them too");
        Check.that(Files.readString(SRC.resolve("npc/Guardian.java")).contains("!com.hexhaki.piece.server.Ashore.with(e)"), "its blows are not for them");
        // who is walked: a townsperson, a child or a partner who sails, each asking for itself; no boss is one of them, nor ever comes this way
        Set<String> walkers = new HashSet<>();
        List<Path> sources;
        try (java.util.stream.Stream<Path> all = Files.walk(SRC)) {
            sources = all.filter(f -> f.toString().endsWith(".java")).toList();
        }
        for (Path file : sources) {
            String src = Files.readString(file);
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("Ashore\\.walks\\((\\w+),").matcher(src);
            while (m.find()) {
                walkers.add(SRC.relativize(file) + " " + m.group(1));
            }
            Check.that(!src.contains("extends SeaFighter ") && !src.contains("extends Civilian ") && !src.contains("extends Child "), "nobody else is one of the three: " + file);
        }
        Check.that(walkers.equals(Set.of("npc/Civilian.java this", "npc/Child.java this", "npc/SeaFighter.java this")), "only they walk with a player: " + walkers);
        Check.that(Files.readString(SRC.resolve("server/RuinServer.java")).contains("Ashore.found(player, s.find.key()"), "every find is spoken of");
        String vault = Files.readString(SRC.resolve("server/VaultServer.java"));
        for (String word : new String[] {"trial", "guardian", "felled", "relic"}) {
            Check.that(vault.contains("Ashore.event(p, \"" + word + "\""), "and so is " + word);
        }
    }
}
