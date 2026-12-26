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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.Check;

/** How often a creature thinks and looks for its way. */
public final class PathPaceTests {
    public static void main(String[] args) {
        // a hundred creatures made one after another: no tick has more than its share of their work
        int[] load = new int[20];
        for (int id = 1000; id < 1100; id++) {
            for (long now = 0; now < 20; now++) {
                load[(int) now] += PathPace.beat(now, id, 20) ? 1 : 0;
            }
        }
        for (int n : load) {
            Check.that(n == 5, "a crowd's work is spread evenly over the ticks: " + n);
        }
        Check.that(PathPace.beat(-3, 3, 20), "a clock below nought still has its beats");

        // a foe near and running: every NEAR ticks; far off, less often
        Check.that(searches(200, 4.0, true) == 200 / PathPace.NEAR, "near: every " + PathPace.NEAR + " ticks");
        Check.that(searches(240, 30.0, true) == 240 / PathPace.FAR, "far: every " + PathPace.FAR + " ticks");
        // nothing moves (no way there): seldom, but never given up
        int stuck = searches(1200, 4.0, false);
        Check.that(stuck >= 1200 / PathPace.MOST && stuck <= 1200 / PathPace.MOST + 6, "no way: once in " + PathPace.MOST + " ticks: " + stuck);

        // once the foe moves again it is after them within NEAR ticks
        PathPace pace = new PathPace();
        long now = 0;
        for (; now < 400; now++) {
            pace.due(now, 1, 2, 4.0, PathPace.NEAR);
        }
        long moved = now;
        while (!pace.due(now, 1, 3, 4.0, PathPace.NEAR)) {
            now++;
        }
        Check.that(now - moved < PathPace.NEAR, "the foe moved: found again at once: " + (now - moved));
        // the least gap asked for holds; a clock set back does not stop it
        PathPace slow = new PathPace();
        Check.that(slow.due(100, 1, 2, 1.0, 10) && !slow.due(109, 3, 4, 1.0, 10) && slow.due(110, 3, 4, 1.0, 10), "the least gap holds");
        Check.that(slow.due(5, 3, 4, 1.0, 10), "a clock set back is followed");
        // no way there: once in LOST ticks although the foe moves about, and at its own pace again once there is one
        PathPace roof = new PathPace();
        int tries = 0;
        for (long t = 0; t < 240; t++) {
            if (roof.due(t, 1, t, 4.0, PathPace.NEAR)) {
                roof.found(true);
                tries++;
            }
        }
        Check.that(tries == 240 / PathPace.LOST, "a foe out of reach is looked for less often: " + tries);
        roof.found(false);
        Check.that(roof.due(240 + PathPace.NEAR, 1, 999, 4.0, PathPace.NEAR), "and as ever once there is a way");

        // one that waited, then went about something else, comes back as one that has only just asked: nobody is held up for it
        PathPace back = new PathPace();
        Check.that(!back.served(10, false, 0) && back.waited(14) == 4 && !back.served(30, false, 0) && back.waited(31) == 21, "its wait is counted");
        Check.that(back.waited(2000) == 0 && !back.served(2000, false, 0) && back.waited(2003) == 3, "and forgotten once it asks no more");
        Check.that(back.served(2003, true, 0) && back.waited(2010) == 0, "and over once it is served");

        // alone, nothing is ever waited for; a landing party keeps close to its own pace; a crowd takes turns, none left out
        Check.that(crowd(1, 1) == PathPace.NEAR, "one alone at its own pace");
        int party = crowd(26, 1);
        Check.that(party <= 16, "26 after one foe: none waits long for its turn: " + party);
        int many = crowd(200, 1);
        Check.that(many <= 130, "200 of them take turns: " + many);
        int beats = crowd(200, 5);
        Check.that(beats <= 140, "also where each asks only on its own beat: " + beats);
        Check.done("PathPaceTests");
    }

    /** {@code n} creatures after a running foe on one budget, each asking every {@code every} ticks: the longest any goes without a search, once settled. */
    static int crowd(int n, int every) {
        com.hexhaki.piece.mind.MindBudget budget = new com.hexhaki.piece.mind.MindBudget();
        PathPace[] paces = new PathPace[n];
        long[] last = new long[n];
        for (int i = 0; i < n; i++) {
            paces[i] = new PathPace();
        }
        int worst = 0;
        int forced = 0;
        for (long now = 0; now < 1200; now++) {
            int searches = 0;
            for (int i = 0; i < n; i++) {
                if (now % every != i % every || !paces[i].ripe(now, i, now, 4.0, PathPace.NEAR)) {
                    continue;
                }
                int waited = paces[i].waited(now);
                budget.waited(waited, now);
                boolean left = budget.take(com.hexhaki.piece.mind.MindBudget.Cost.CHASE, now);
                if (paces[i].served(now, left, budget.delay(now))) {
                    paces[i].made(now, i, now);
                    searches++;
                    forced += left ? 0 : 1;
                    if (now > 300) {
                        worst = Math.max(worst, (int) (now - last[i]));
                    }
                    last[i] = now;
                }
            }
            Check.that(searches <= com.hexhaki.piece.mind.MindBudget.Cost.CHASE.perTick(), "no tick pays for a crowd: " + searches);
        }
        for (int i = 0; i < n; i++) {
            Check.that(1200 - last[i] <= 200, "none is forgotten");
        }
        System.out.println(n + " after one foe, asking every " + every + ": the longest without a search " + worst + " ticks, " + forced + " past the budget");
        return worst;
    }

    static int searches(int ticks, double distance, boolean moving) {
        PathPace pace = new PathPace();
        int n = 0;
        for (long now = 0; now < ticks; now++) {
            n += pace.due(now, 1, moving ? now : 2, distance, PathPace.NEAR) ? 1 : 0;
        }
        return n;
    }
}
