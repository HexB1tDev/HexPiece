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
        Check.done("PathPaceTests");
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
