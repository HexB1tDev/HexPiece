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

import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.style.FootingRules;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.piece.style.Slot;
import com.hexhaki.piece.style.StyleMove;
import com.hexhaki.piece.sword.SwordMove;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** How a player takes the blows of the sea's fighters (style/FootingRules, server/Footing): no crowd of them ever holds one in place. */
public final class FootingTests {
    static final Path SERVER = Path.of("src/main/java/com/hexhaki/piece/server");

    public static void main(String[] args) throws Exception {
        ranks();
        crowds();
        wired();
        Check.done("FootingTests");
    }

    /** Every blow the sea's fighters have: its weight and how long it stuns. */
    static List<Object[]> blows() {
        List<Object[]> all = new ArrayList<>();
        for (StyleMove move : StyleMove.values()) {
            if (move.style() == FightingStyle.SIX_POWERS || move.style() == FightingStyle.BLACK_LEG) {
                for (Hit hit : move.hits()) {
                    all.add(new Object[] {hit.weight(), hit.stun()});
                }
            }
        }
        for (SwordMove move : SwordMove.values()) {
            for (SwordMove.Cut cut : move.cuts()) {
                all.add(new Object[] {cut.weight(), cut.stun()});
            }
        }
        return all;
    }

    /** A grunt never holds, stops or fells anybody; an officer never fells; a captain may; none of them does again at once. */
    static void ranks() {
        Check.that(blows().size() > 30, "the blows of the sea's fighters: " + blows().size());
        for (Object[] blow : blows()) {
            Hit.Weight weight = (Hit.Weight) blow[0];
            int stun = (Integer) blow[1];
            for (int rank = 0; rank <= 2; rank++) {
                for (boolean nudged : new boolean[] {false, true}) {
                    FootingRules.Taken firm = FootingRules.taken(rank, weight, stun, true, nudged);
                    Check.that(!firm.holds() && !firm.stops() && firm.stun() == 0 && firm.weight() == Hit.Weight.LIGHT, "nobody is held twice at once: rank " + rank);
                    Check.that(nudged ? firm.thrown() == 0.0 : firm.thrown() > 0.0 && firm.thrown() < 1.0, "pushed less, and not by every blow");
                }
                FootingRules.Taken taken = FootingRules.taken(rank, weight, stun, false, false);
                Check.that(taken.stun() <= (rank == 0 ? 0 : rank == 1 ? 8 : 14) && taken.stun() <= stun, "held for a moment at most: rank " + rank + " " + taken);
                Check.that(rank == 2 || !com.hexhaki.piece.style.BlowFeel.knocksDown(taken.weight()), "only a captain knocks a player off their feet: " + taken);
                Check.that(rank > 0 || !taken.holds() && !taken.stops(), "a grunt holds nobody: " + taken);
                FootingRules.Taken whole = FootingRules.whole(weight, stun);
                Check.that(whole.weight() == weight && whole.stun() == stun && whole.stops() && whole.thrown() == 1.0, "everybody else takes a blow whole");
            }
        }
        Check.that(FootingRules.spares(true, 0) && FootingRules.spares(true, 1) && !FootingRules.spares(true, 2) && !FootingRules.spares(true, -1)
            && !FootingRules.spares(false, 0), "a crowd's blows on a player do not add up; a captain's and everybody else's land as ever");
        Check.that(StyleMove.of(FightingStyle.SIX_POWERS, Slot.M1_1).hits()[0].stun() > 0, "(a Finger Pistol does stun)");
    }

    /** Crowds of every make, each fighter striking as fast as it can: how much of the time a player in their midst is held. */
    static void crowds() {
        Random random = new Random(29);
        List<Object[]> blows = blows();
        int[][] crowds = {{0}, {0, 0, 0}, {0, 0, 0, 0, 0, 0, 0}, {0, 0, 1}, {1, 1, 1, 1, 1}, {0, 0, 0, 1, 1, 2}, {2, 2, 2, 2}};
        for (int[] crowd : crowds) {
            int best = 0;
            for (int rank : crowd) {
                best = Math.max(best, rank);
            }
            long firm = 0;
            long nudged = -100;
            long until = 0;
            int held = 0;
            int pushes = 0;
            int ticks = 24_000;
            for (int now = 0; now < ticks; now++) {
                for (int rank : crowd) {
                    if (random.nextInt(6) != 0) {
                        continue;
                    }
                    Object[] blow = blows.get(random.nextInt(blows.size()));
                    FootingRules.Taken taken = FootingRules.taken(rank, (Hit.Weight) blow[0], (Integer) blow[1], now < firm, now - nudged < FootingRules.NUDGE_EVERY);
                    if (taken.holds()) {
                        Check.that(now >= until + FootingRules.GRACE || until == 0, "free for a while after every hold");
                        until = now + taken.lasts();
                        firm = until + FootingRules.GRACE;
                    }
                    if (taken.thrown() > 0.0) {
                        pushes += now - nudged < FootingRules.NUDGE_EVERY && !taken.stops() ? 1 : 0;
                        nudged = now;
                    }
                }
                held += now < until ? 1 : 0;
            }
            double share = held / (double) ticks;
            String who = java.util.Arrays.toString(crowd);
            Check.that(pushes == 0, who + ": one push at a time");
            Check.that(best > 0 || held == 0, who + ": grunts alone never hold a player (" + share + ")");
            Check.that(share < (best == 1 ? 0.1 : 0.45), who + ": held " + share + " of the time");
        }
    }

    /** Every blow of theirs goes by it, and a player's blow is not stopped by meeting a grunt's. */
    static void wired() throws Exception {
        for (String name : new String[] {"StyleCombat", "SwordServer", "GunShots"}) {
            String source = Files.readString(SERVER.resolve(name + ".java"));
            Check.that(source.contains("Footing.open(") && source.contains("Footing.meet(") && source.contains("met.land("), name + " asks how a blow is taken");
        }
        String clashes = Files.readString(SERVER.resolve("Clashes.java"));
        Check.that(clashes.indexOf("Footing.outmatched(user, other)") > 0 && clashes.indexOf("Footing.outmatched(user, other)") < clashes.indexOf("ClashRules.bladeWins(mine, blow)"),
            "a grunt's blow never stops a player's");
        Check.that(Files.readString(SERVER.resolve("Footing.java")).contains("by instanceof SeaFighter"), "bosses and players strike as ever");
    }
}
