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

import com.hexhaki.piece.progress.RecoveryRules;
import java.nio.file.Files;
import java.nio.file.Path;

/** A player's health between fights (progress/RecoveryRules, server/Recovery): when it comes back, how fast, and that no login cuts it down. */
public final class RecoveryTests {
    private static final long LONG_AGO = Long.MAX_VALUE;

    private RecoveryTests() {
    }

    /** Seconds from {@code from} to the whole bar, {@code fight} ticks after a fight at the start. */
    private static int seconds(double from, double most, double shown, long fight) {
        double health = from;
        for (int s = 1; s < 100_000; s++) {
            long since = fight == LONG_AGO ? LONG_AGO : fight + s * 20L;
            health += RecoveryRules.mends(health, most, shown, since, LONG_AGO);
            if (health >= most - 1.0E-6) {
                return s;
            }
        }
        return -1;
    }

    public static void main(String[] args) throws Exception {
        // never in a fight, nor right after a wound of any kind, nor for the dead or the whole
        for (long since = 0; since < RecoveryRules.CALM; since += 5) {
            Check.that(RecoveryRules.mends(20.0, 820.0, 1.0, since, LONG_AGO) == 0.0, "nothing " + since + " ticks after a blow");
        }
        Check.that(RecoveryRules.mends(20.0, 820.0, 1.0, LONG_AGO, RecoveryRules.WOUND - 1) == 0.0, "nor right after a fall or fire");
        Check.that(RecoveryRules.mends(0.0, 820.0, 1.0, LONG_AGO, LONG_AGO) == 0.0, "nor for the dead");
        Check.that(RecoveryRules.mends(820.0, 820.0, 1.0, LONG_AGO, LONG_AGO) == 0.0, "nor for the whole");
        // past the first twenty points, at every point of a long bar
        for (double h = 1.0; h < 820.0; h += 7.0) {
            Check.that(RecoveryRules.mends(h, 820.0, 1.0, RecoveryRules.CALM, LONG_AGO) >= 5.0, "a few points a second soon after a fight, at " + h);
            double fast = RecoveryRules.mends(h, 820.0, 1.0, RecoveryRules.REST, LONG_AGO);
            Check.that(fast == Math.min(50.0, 820.0 - h), "fifty a second at rest, at " + h + ": " + fast);
        }
        Check.that(RecoveryRules.REST == 1200, "at rest a minute after the last blow");
        int rested = seconds(20.0, 820.0, 1.0, LONG_AGO);
        Check.that(rested == 16, "from 20 to 820 at rest in sixteen seconds: " + rested);
        int short20 = seconds(1.0, 20.0, 1.0, LONG_AGO);
        Check.that(short20 >= 12 && short20 <= 20, "a short bar no faster than a long one: " + short20 + " s");
        // what the bar shows is what is fifty, however tough the health under it
        Check.near(RecoveryRules.mends(20.0, 410.0, 2.0, LONG_AGO, LONG_AGO) * 2.0, 50.0, 1.0E-9, "fifty as the bar shows it, twice as tough");
        Check.that(RecoveryRules.mends(819.5, 820.0, 1.0, LONG_AGO, LONG_AGO) <= 0.5, "never past the bar");
        // back in the world with what they left with
        Check.that(RecoveryRules.returns(640.0, 20.0, 820.0) == 640.0, "cut to twenty by the save, given back");
        Check.that(RecoveryRules.returns(900.0, 20.0, 820.0) == 820.0, "never past the bar");
        Check.that(RecoveryRules.returns(0.0, 20.0, 820.0) == 20.0 && RecoveryRules.returns(5.0, 12.0, 820.0) == 12.0, "never less than the save has");
        Check.that(RecoveryRules.returns(640.0, 0.0, 820.0) == 0.0, "the dead stay dead");
        String own = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/Recovery.java"));
        String progress = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/ProgressServer.java"));
        int in = progress.indexOf("public static void loggedIn(");
        String login = progress.substring(in, progress.indexOf("@SubscribeEvent", in));
        Check.that(login.indexOf("apply(player)") >= 0 && login.indexOf("apply(player)") < login.indexOf("Recovery.back(player)"),
            "the health is given back only once Vitality is on the player");
        Check.that(own.contains("FOUGHT.put(") && own.contains("LivingAttackEvent") && own.contains("receiveCanceled = true"),
            "a dodged or a blocked blow is a fight too");
        Check.done("RecoveryTests");
    }
}
