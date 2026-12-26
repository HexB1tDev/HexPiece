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

import com.hexhaki.piece.mind.Danger;
import com.hexhaki.piece.mind.Dread;
import com.hexhaki.piece.mind.Fright;
import com.hexhaki.piece.mind.Fright.Place;
import com.hexhaki.piece.mind.Fright.Stage;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.mind.Nature;
import com.hexhaki.piece.mind.Nerve;
import com.hexhaki.piece.mind.Nerve.Stance;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.SeaLines;
import com.hexhaki.piece.npc.SeaTalk;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The sea's people think (package mind, server/Minds, server/Fear, npc/Wits): a killing sends each running by their own nature, into a
 * house, to its door for a look, out again and, some of them, back to whoever fell; a fighter weighs its foe before it fights; what was
 * seen is remembered and fades; and however large the crowd, no tick of the game pays more than its share.
 */
public final class MindTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    public static void main(String[] args) throws Exception {
        killing();
        noise();
        still();
        found();
        cornered();
        again();
        ends();
        room();
        turns();
        danger();
        nerve();
        settled();
        sides();
        dread();
        budget();
        clock();
        cost();
        lines();
        wired();
        Check.done("MindTests");
    }

    /** One who runs to a house 12 blocks off and does as they are told by {@link Fright}; what they fear stands at {@code foe} blocks. */
    private static List<Stage> live(SeaTalk.Temper temper, int how, boolean mourned, int ticks, double foe, boolean stays) {
        Fright fright = new Fright(Nature.of(temper), temper.ordinal() * 977 + 5);
        List<Stage> went = new ArrayList<>();
        Check.that(fright.alarm(how, foe, mourned, 0), temper + " takes fright");
        double run = 0;
        went.add(fright.stage());
        for (int now = 5; now <= ticks; now += 5) {
            Stage was = fright.stage();
            run += was == Stage.RUN ? 1.4 : 0.0;
            boolean in = run > 12.0;
            Place place = was == Stage.PEEK || was == Stage.MOURN ? Place.DOOR : how >= Fright.BLOWS && in ? Place.THERE
                : how >= Fright.BLOWS ? Place.WAY : Place.NONE;
            double far = stays || now < 400 ? foe + (in ? 12.0 : run) : Fright.GONE;
            boolean seen = far < 60.0 && (was == Stage.PEEK || was == Stage.START || was == Stage.RUN && !in || was == Stage.LOOK);
            Stage next = fright.step(new Fright.In(now, far, seen, false, false, place));
            if (next != was) {
                went.add(next);
            }
        }
        return went;
    }

    private static void killing() {
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            List<Stage> went = live(temper, Fright.DEATH, true, 6000, 8.0, false);
            Check.that(went.get(0) == Stage.START, temper + " stands rooted first: " + went);
            Check.that(went.get(1) == Stage.RUN, temper + " then runs: " + went);
            Check.that(went.contains(Stage.HIDE), temper + " hides: " + went);
            Check.that(went.indexOf(Stage.PEEK) > went.indexOf(Stage.HIDE), temper + " peeks out of hiding: " + went);
            Check.that(went.indexOf(Stage.OUT) > went.lastIndexOf(Stage.PEEK), temper + " comes out once the peek was quiet: " + went);
            Check.that(went.get(went.size() - 1) == Stage.CALM, temper + " is themselves again: " + went);
            Check.that(went.contains(Stage.MOURN) == Nature.of(temper).mourns(), temper + " goes back to whoever fell or not: " + went);
        }
        // the timid ones peek more often before they dare
        Check.that(count(live(SeaTalk.Temper.TIMID, Fright.DEATH, false, 9000, 8.0, false), Stage.PEEK)
            > count(live(SeaTalk.Temper.GRUFF, Fright.DEATH, false, 9000, 8.0, false), Stage.PEEK), "a timid one looks more often than a gruff one");
    }

    private static int count(List<Stage> went, Stage stage) {
        return (int) went.stream().filter(s -> s == stage).count();
    }

    /** A fight near by: out of its way, and watched from there; nobody hides from it. */
    private static void noise() {
        Fright fright = new Fright(Nature.of(SeaTalk.Temper.KIND), 3);
        fright.alarm(Fright.NOISE, 8.0, false, 0);
        double far = 8.0;
        Set<Stage> went = EnumSet.noneOf(Stage.class);
        for (int now = 5; now < 600; now += 5) {
            if (now < 200 && now % 30 == 0) {
                fright.alarm(Fright.NOISE, far, false, now);
            }
            far += fright.stage() == Stage.RUN ? 1.4 : 0.0;
            went.add(fright.step(new Fright.In(now, far, true, false, false, Place.NONE)));
        }
        Check.that(went.equals(EnumSet.of(Stage.RUN, Stage.LOOK, Stage.CALM)), "a fight is stepped away from and watched: " + went);
        Check.that(far > 15.0 && far < 24.0, "not far: " + far);
        Check.that(fright.stage() == Stage.CALM, "and forgotten once it is over");
    }

    /** What they fear stands in the street: nobody comes out while a peek still finds it. */
    private static void still() {
        List<Stage> went = live(SeaTalk.Temper.SHREWD, Fright.DEATH, false, 4000, 8.0, true);
        Check.that(count(went, Stage.PEEK) >= 2 && !went.contains(Stage.OUT), "they keep to the house while it is out there: " + went);
    }

    /** Found in hiding: up and away; no way out: on their knees. */
    private static void found() {
        for (boolean stuck : new boolean[] {false, true}) {
            Fright fright = new Fright(Nature.of(SeaTalk.Temper.SHY), 1);
            fright.alarm(Fright.DEATH, 10.0, false, 0);
            for (int now = 5; now <= 60; now += 5) {
                fright.step(new Fright.In(now, 14.0, false, false, false, Place.THERE));
            }
            Check.that(fright.stage() == Stage.HIDE, "in hiding");
            fright.step(new Fright.In(65, 4.0, true, true, stuck, Place.THERE));
            Check.that(fright.stage() == (stuck ? Stage.COWER : Stage.RUN), "found, stuck " + stuck + ": " + fright.stage());
        }
    }

    private static void cornered() {
        Fright fright = new Fright(Nature.of(SeaTalk.Temper.TIMID), 9);
        fright.alarm(Fright.BLOWS, 3.0, false, 0);
        Check.that(fright.stage() == Stage.RUN, "one so near is run from at once");
        fright.step(new Fright.In(5, 2.0, true, true, true, Place.NONE));
        Check.that(fright.stage() == Stage.COWER && fright.stage().afraid(), "in a corner they go down");
        for (int now = 10; now < 100; now += 5) {
            Check.that(fright.step(new Fright.In(now, 2.0, true, false, true, Place.NONE)) == Stage.COWER, "and stay down");
        }
        fright.step(new Fright.In(100, 9.0, true, false, false, Place.NONE));
        Check.that(fright.stage() == Stage.RUN, "let go, they run");
    }

    /** A second killing while they hide keeps them there; one on the way out sends them running again. */
    private static void again() {
        Fright fright = new Fright(Nature.of(SeaTalk.Temper.GRUFF), 4);
        fright.alarm(Fright.BLOWS, 9.0, false, 0);
        int now = 0;
        while (fright.stage() != Stage.OUT && now < 3000) {
            now += 5;
            fright.step(new Fright.In(now, 60.0, false, false, false, fright.stage() == Stage.PEEK ? Place.DOOR : Place.THERE));
        }
        Check.that(fright.stage() == Stage.OUT, "on the way out");
        Check.that(!fright.stage().afraid(), "one may be spoken to on the way out");
        Check.that(fright.alarm(Fright.DEATH, 9.0, false, now) && fright.stage() == Stage.RUN && fright.level() == Fright.DEATH, "worse than before: off again");
    }

    /** Whatever befalls them, nobody runs or hides for ever. */
    private static void ends() {
        java.util.Random random = new java.util.Random(12);
        for (int trial = 0; trial < 4000; trial++) {
            SeaTalk.Temper temper = SeaTalk.Temper.values()[random.nextInt(SeaTalk.Temper.values().length)];
            Fright fright = new Fright(Nature.of(temper), random.nextInt());
            fright.alarm(1 + random.nextInt(3), random.nextDouble() * 20, random.nextBoolean(), 0);
            int now = 0;
            for (; now < 1500; now += 5) { // a wild time
                if (random.nextInt(60) == 0) {
                    fright.alarm(1 + random.nextInt(3), random.nextDouble() * 20, random.nextBoolean(), now);
                }
                fright.step(new Fright.In(now, random.nextDouble() * 40, random.nextBoolean(), random.nextInt(4) == 0, random.nextInt(4) == 0,
                    Place.values()[random.nextInt(4)]));
            }
            int quiet = now + 9000;
            for (; now < quiet && fright.stage() != Stage.CALM; now += 5) { // then peace
                fright.step(new Fright.In(now, Fright.GONE, false, false, false, fright.stage() == Stage.RUN ? Place.THERE : Place.DOOR));
            }
            Check.that(fright.stage() == Stage.CALM, temper + " is calm in the end, was " + fright.stage());
        }
    }

    /**
     * A house 7 by 6 with a door in its front, a table, a bed and a wall between: everybody who comes in keeps down at a spot of their own, never by
     * the door, the first ones out of its sight, until there is no room left.
     */
    private static void room() {
        String[] plan = {
            "#########",
            "#b..#...#",
            "#b......#",
            "#...#...#",
            "#t......#",
            "#.......#",
            "####D####"};
        com.hexhaki.piece.mind.Room.Floor floor = (x, y, z) -> y == 64 && z >= 0 && z < plan.length && x >= 0 && x < plan[0].length() && plan[z].charAt(x) == '.';
        for (int seed = 0; seed < 40; seed++) {
            List<double[]> taken = new ArrayList<>();
            int[] at;
            while ((at = com.hexhaki.piece.mind.Room.pick(new int[] {4, 64, 5}, new int[] {4, 64, 6}, floor, taken, seed * 7919)) != null) {
                Check.that(floor.stands(at[0], at[1], at[2]), "on the floor of the house");
                Check.that(Math.hypot(at[0] - 4, at[2] - 6) >= 1.9, "never in the doorway");
                for (double[] other : taken) {
                    double off = Math.hypot(other[0] - at[0] - 0.5, other[2] - at[2] - 0.5);
                    Check.that(off >= com.hexhaki.piece.mind.Room.APART, "nobody inside another: " + off);
                }
                taken.add(new double[] {at[0] + 0.5, at[1], at[2] + 0.5});
            }
            Check.that(taken.size() >= 4 && taken.size() <= 14, "a house holds a handful: " + taken.size());
            for (int i = 0; i < 2; i++) { // (from the street one sees straight in: the column of the door, wider the deeper, but not past the wall)
                double[] one = taken.get(i);
                Check.that(Math.abs(one[0] - 4.5) > (6.5 - one[2]) * 0.6 || one[2] < 3.0, "the first ones are out of sight of the door: " + one[0] + " " + one[2]);
            }
        }
        Check.that(com.hexhaki.piece.mind.Room.pick(new int[] {4, 64, 5}, new int[] {4, 64, 6}, (x, y, z) -> x == 4 && z == 5 && y == 64, List.of(), 1) == null,
            "a cupboard is no hiding place");
    }

    /** Four in one house: one at a time at the door, and once the first is out the others follow, one after another. */
    private static void turns() {
        SeaTalk.Temper[] who = {SeaTalk.Temper.KIND, SeaTalk.Temper.CHATTY, SeaTalk.Temper.TIMID, SeaTalk.Temper.GRUFF};
        Fright[] all = new Fright[who.length];
        for (int i = 0; i < who.length; i++) {
            all[i] = new Fright(Nature.of(who[i]), i * 71 + 3);
            all[i].alarm(Fright.DEATH, 8.0, false, 0);
        }
        int[] looked = new int[who.length];
        int door = -1;
        int until = 0;
        int out = 0;
        int longest = 0;
        for (int now = 5; now < 4000; now += 5) {
            int peeking = 0;
            for (int i = 0; i < all.length; i++) {
                Stage was = all[i].stage();
                if (was == Stage.HIDE && door >= 0 && door != i && now < until) {
                    all[i].waits(now);
                }
                Stage next = all[i].step(new Fright.In(now, 60.0, false, false, false, was == Stage.PEEK ? Place.DOOR : Place.THERE));
                peeking += next == Stage.PEEK ? 1 : 0;
                if (next == Stage.PEEK) {
                    door = i;
                    until = now + 40;
                    looked[i]++;
                } else if (was == Stage.PEEK) {
                    door = -1;
                }
                if (next == Stage.OUT && was != Stage.OUT) {
                    out++;
                    longest = now;
                    int after = 30;
                    for (Fright other : all) {
                        other.called(now, after);
                        after += 45;
                    }
                }
            }
            Check.that(peeking <= 1, "one at a time at the door, not " + peeking);
        }
        Check.that(out == all.length, "all of them come out in the end: " + out);
        Check.that(longest < 1500, "and nobody is forgotten in there: " + longest);
        for (int i = 0; i < all.length; i++) {
            Check.that(looked[i] > 0, "each of them looks for themselves before stepping out");
        }
    }

    /** A player with the name of band {@code level} of {@code side} and the greatest of fruits. */
    private static double player(Faction side, int level, double health) {
        FruitRanks.Rank[] ranks = FruitRanks.Rank.values();
        return Danger.player(new Standing(side, Standing.least(level)), ranks[ranks.length - 1], false, false, 0.0, health);
    }

    private static void danger() {
        double nobody = Danger.player(Standing.NONE, null, false, false, 0.0, 1.0);
        double least = 0;
        for (int level = 0; level < 6; level++) {
            double of = player(Faction.PIRATE, level, 1.0);
            Check.that(of > least, "a greater name is more to reckon with: " + level);
            least = of;
        }
        FruitRanks.Rank[] ranks = FruitRanks.Rank.values();
        FruitRanks.Rank great = ranks[ranks.length - 1];
        Check.that(Danger.player(Standing.NONE, great, false, false, 0.0, 1.0) == nobody, "nobody knows of a drifter's fruit before it is seen");
        Check.that(Danger.player(Standing.NONE, great, true, false, 0.0, 1.0) > Danger.GREAT * 0.9, "once it is, they do");
        Check.that(Danger.player(Standing.NONE, great, true, true, 0.0, 1.0) > Danger.player(Standing.NONE, great, true, false, 0.0, 1.0),
            "and more in its great form");
        Check.that(Danger.player(Standing.NONE, null, false, false, 12.0, 1.0) > Danger.GREAT, "one who cut down a dozen is feared with no name at all");
        Check.that(player(Faction.PIRATE, 4, 0.2) < player(Faction.PIRATE, 4, 1.0) * 0.6, "a Yonko on the last legs gives a coward heart");
        double before = 0;
        for (double name : new double[] {0, 1, 2, 3, 4, 5}) {
            double of = Danger.fighter((int) name, 1.0, false, 1.0);
            Check.that(of > before, "a higher rank is more to reckon with");
            before = of;
        }
        Check.that(Danger.fighter(0, 1.0, true, 1.0) > Danger.fighter(0, 1.0, false, 1.0), "a gun counts");
        Check.that(Danger.fighter(2, 1.0, false, 0.2) < Danger.fighter(2, 1.0, false, 1.0), "and wounds");
        Check.that(Danger.LEGEND > Danger.WARLORD && Danger.WARLORD > Danger.fighter(5, 2.0, true, 1.0), "a warlord is worth more than any captain");
    }

    private static Stance meets(double own, double beside, double danger, SeaTalk.Temper temper, boolean comrades) {
        return Nerve.stance(Nerve.odds(own, beside, danger, temper), null, comrades, false, false);
    }

    private static void nerve() {
        double recruit = Danger.fighter(0, 1.0, true, 1.0);
        double officer = Danger.fighter(2, 1.0, true, 1.0);
        double captain = Danger.fighter(4, 1.0, true, 1.0);
        double yonko = player(Faction.PIRATE, 4, 1.0);
        for (SeaTalk.Temper temper : List.of(SeaTalk.Temper.DUTIFUL, SeaTalk.Temper.STERN, SeaTalk.Temper.EASY)) {
            Check.that(meets(recruit, 0, yonko, temper, false) == Stance.FLEE, "one Marine with a gun does not walk up to a Yonko: " + temper);
            Check.that(meets(recruit, 0, yonko, temper, true) == Stance.RALLY, "it goes for the others: " + temper);
            Check.that(meets(captain, 0, Danger.WARLORD, temper, true) != Stance.FIGHT, "nor a captain to a warlord: " + temper);
            Check.that(meets(recruit, 0, 3.0, temper, true) == Stance.FIGHT, "a nobody is fought: " + temper);
        }
        double squad = recruit * 4 + officer * 2 + captain * 2;
        Check.that(meets(captain, squad, yonko, SeaTalk.Temper.DUTIFUL, true) == Stance.HOLD || meets(captain, squad, yonko, SeaTalk.Temper.DUTIFUL, true)
            == Stance.FIGHT, "together they stand up even to that one");
        Check.that(meets(recruit, 0, yonko * 0.45, SeaTalk.Temper.STERN, false).ordinal() <= meets(recruit, 0, yonko, SeaTalk.Temper.STERN, false).ordinal(),
            "a wounded monster gives heart");
        Check.that(Nerve.stance(0.05, Stance.FLEE, false, true, true) == Stance.YIELD && Nerve.stance(0.05, Stance.FLEE, false, true, false)
            == Stance.FIGHT, "in a corner it gives itself up, or fights");
    }

    /** Odds that waver do not make anyone dither. */
    private static void settled() {
        Stance stance = null;
        int turns = 0;
        for (int i = 0; i < 200; i++) {
            Stance next = Nerve.stance(0.5 + 0.08 * Math.sin(i * 1.7), stance, false, false, false);
            turns += stance != null && next != stance ? 1 : 0;
            stance = next;
        }
        Check.that(turns <= 1, "it keeps to what it chose: " + turns);
    }

    private static void sides() {
        for (int of = 2; of <= 8; of++) {
            List<Double> at = new ArrayList<>();
            for (int i = 0; i < of; i++) {
                at.add(Nerve.side(i, of));
            }
            for (int i = 0; i < of; i++) {
                for (int j = i + 1; j < of; j++) {
                    double apart = Math.abs(Math.IEEEremainder(at.get(i) - at.get(j), Math.PI * 2));
                    Check.that(apart > 0.7, of + " round one foe: " + i + " and " + j + " stand " + apart + " apart");
                }
            }
        }
    }

    private static void dread() {
        double saw = Dread.more(0.0, Dread.KILLED);
        Check.that(saw >= Dread.SHUNS, "whoever saw a killing keeps away");
        Check.that(Dread.left(saw, 24000) < saw && Dread.left(saw, 24000) >= Dread.SHUNS, "the next day still");
        Check.that(Dread.left(saw, 5 * 24000) < Dread.WARY, "in a week it is nearly gone");
        Check.that(Dread.left(Dread.STRUCK, 0) < Dread.SHUNS, "one blow is not yet enough for it");
        double all = 0;
        for (int i = 0; i < 50; i++) {
            all = Dread.more(all, Dread.KILLED);
        }
        Check.that(all < 10.0, "there is an end to it: " + all);
    }

    /** Two hundred who all want a way at once: no tick pays more than its share, and all are served within a few seconds. */
    private static void budget() {
        MindBudget budget = new MindBudget();
        Set<Integer> waiting = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            waiting.add(i);
        }
        int now = 0;
        for (; !waiting.isEmpty() && now < 400; now++) {
            int paid = 0;
            for (int i = 0; i < 200; i++) {
                if (waiting.contains(i) && (now + i) % 5 == 0 && budget.take(MindBudget.Cost.PATH, now)) {
                    waiting.remove(i);
                    paid++;
                }
            }
            Check.that(paid <= MindBudget.Cost.PATH.perTick(), "no more than its share");
        }
        Check.that(waiting.isEmpty() && now <= 70, "a crowd of 200 is on its way within three and a half seconds: " + now);
    }

    /** The searches of a tick are timed: a slow one or a slow machine makes fewer of them, and only what was paid for counts. */
    private static void clock() {
        MindBudget budget = new MindBudget();
        long half = MindBudget.MOST_NANOS / 2;
        Check.that(budget.take(MindBudget.Cost.CHASE, 1), "the first is made");
        budget.begins(1000L);
        budget.ends(1000L + half + 1);
        budget.begins(5000L);
        budget.ends(5000L + 100 * half);
        Check.that(budget.take(MindBudget.Cost.CHASE, 1), "what nobody paid for costs nobody anything");
        budget.begins(0L);
        budget.ends(half);
        Check.that(!budget.take(MindBudget.Cost.CHASE, 1), "their time is up before their number is");
        Check.that(budget.take(MindBudget.Cost.PATH, 1), "the others have their own share");
        budget.ends(1L << 50);
        Check.that(budget.take(MindBudget.Cost.PATH, 1), "an end without a beginning counts for nothing");
        Check.that(budget.take(MindBudget.Cost.CHASE, 2), "the next tick begins anew");
        budget.waited(12, 50);
        budget.waited(3, 52);
        Check.that(budget.delay(52) == 10 && budget.delay(62) == 0 && budget.delay(40) == 0, "the longest wait, less the ticks since");
    }

    /** What a step itself costs: next to nothing. */
    private static void cost() {
        Fright[] crowd = new Fright[200];
        for (int i = 0; i < crowd.length; i++) {
            crowd[i] = new Fright(Nature.of(SeaTalk.Temper.values()[i % SeaTalk.Temper.values().length]), i);
        }
        long best = Long.MAX_VALUE;
        for (int round = 0; round < 40; round++) {
            for (Fright f : crowd) {
                f.alarm(Fright.DEATH, 9.0, false, round * 100000L);
            }
            long at = System.nanoTime();
            for (int now = 0; now < 1000; now += 5) {
                for (Fright f : crowd) {
                    f.step(new Fright.In(round * 100000L + now, 20.0, false, false, false, Place.THERE));
                }
            }
            best = Math.min(best, System.nanoTime() - at);
        }
        double tick = best / 1000.0 / 1.0e6;
        Check.that(tick < 0.05, "200 frightened people think for " + tick + " ms a tick");
    }

    private static void lines() throws Exception {
        for (String event : List.of("murder", "hush", "peek", "allclear", "mourn", "plead", "dread")) {
            Check.that(List.of(SeaLines.TOWN_EVENTS).contains(event), "the town has words for " + event);
            Check.that(HeartLines.words().contains(event), "and a partner their own for " + event);
        }
        for (String event : List.of("outmatched", "callhelp", "charge", "yield", "lost")) {
            Check.that(List.of(SeaLines.FIGHTER_EVENTS).contains(event), "the fighters have words for " + event);
        }
        for (Gesture gesture : List.of(Gesture.PANIC, Gesture.GLANCE, Gesture.HUDDLE, Gesture.PEEK, Gesture.COWER, Gesture.MOURN, Gesture.HANDS_UP, Gesture.CALL)) {
            Check.that(gesture.fright(), gesture + " is one of the frightened");
        }
    }

    private static String read(String file) throws Exception {
        return Files.readString(SRC.resolve(file));
    }

    /** The rules are what the bodies go by. */
    private static void wired() throws Exception {
        String minds = read("server/Minds.java");
        Check.that(minds.contains("LivingDeathEvent") && minds.contains("LivingHurtEvent"), "a killing and a blow are noticed");
        String fear = read("server/Fear.java");
        for (String cost : List.of("PATH", "PLACE")) {
            Check.that(fear.contains("MindBudget.Cost." + cost), "a frightened body pays for " + cost);
        }
        int paths = fear.split("m_26519_\\(|m_7864_\\(", -1).length - 1;
        int paid = fear.split("take\\(MindBudget.Cost.PATH", -1).length - 1;
        Check.that(paths <= paid, "no way is searched unpaid: " + paths + " searches, " + paid + " paid");
        for (String who : List.of("npc/Civilian.java", "npc/Child.java")) {
            Check.that(read(who).contains("this.fear().drives(level, now)"), who + " is moved by its fright");
        }
        String fighter = read("npc/SeaFighter.java");
        Check.that(fighter.contains("this.wits().drives(level, now, this.foe)") && fighter.contains("Minds.sees(this, other"),
            "a fighter weighs its foe, and only knows of one it sees");
        Check.that(read("server/SeaTalkServer.java").contains("Minds.shuns("), "whoever saw them kill has nothing to say to them");
    }
}
